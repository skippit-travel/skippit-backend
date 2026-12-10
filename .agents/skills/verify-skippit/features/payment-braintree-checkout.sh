# A customer pays their own booking through Braintree: gets a client token, authorizes or pays and settles a booking for its total, and settles an authorized one.
# touches: src/main/java/com/skippit/payment/BrainTreeRest.java src/main/java/com/skippit/payment/BraintreeService.java src/main/java/com/skippit/payment/BraintreeProperties.java src/main/java/com/skippit/booking/BookingRepository.java local-stack/stubs/braintree/server.py src/main/java/com/skippit/booking/BookingService.java src/main/java/com/skippit/booking/BookingsRest.java src/main/java/com/skippit/booking/Booking.java src/main/java/com/skippit/booking/Cancellation.java src/main/java/com/skippit/settings/SkippitSettingsService.java
# covers: GET /api/payments/braintree/client_token, POST /api/payments/braintree/checkout, POST /api/payments/braintree/checkout/settle
# expects: a signed-in user gets a Braintree client token from the configured gateway (BraintreeService.java: clientToken, gateway; BraintreeProperties.java: gatewayEnvironment) -> Client token
# expects: the prod profile talks to Braintree's production environment, other profiles to the sandbox (BraintreeProperties.java: gatewayEnvironment) -> not driven: the run only reaches the Braintree stub, and production needs real production credentials
# expects: an anonymous caller is refused the client token, checkout and settle (403) (BrainTreeRest.java: generateClientToken, checkOut, settle) -> Refuse anonymous
# expects: the overview of a low-season stay is not high season and its refund dates come from the low-season windows (BookingService.java: overview, isHighSeason, cancellation) -> Overview
# expects: a stay starting on the first day of the high season is high season with the high-season refund windows (BookingService.java: isHighSeason, cancellation) -> Overview
# expects: the overview of dates with no availability answers 404 (BookingService.java: overview) -> Overview
# expects: the overview with an unknown departure code answers without a departure location (BookingService.java: overview) -> Overview
# expects: creating a booking stores it as active, approval pending and payment pending with its offer, season flag and refund dates, and answers bookingId, skipPayment and requireApproval (BookingService.java: create, isHighSeason, cancellation) -> Create bookings
# expects: checkout and settle of another user's booking answer 404, charge nothing and leave the booking untouched (BraintreeService.java: checkout, settle, lockedCustomerBooking) -> Refuse another user's booking
# expects: a successful checkout without settling charges the booking's offer total under the booking id as order id, stores the Braintree transaction id and leaves the payment pending (BraintreeService.java: checkout) -> Authorize payment
# expects: a sale whose booking update then fails to commit is voided at Braintree and the booking stays unpaid (BraintreeService.java: voidIfRolledBack, afterCompletion) -> Void when the save fails
# expects: a checkout of a booking that already has a transaction answers 409 and charges nothing (BraintreeService.java: checkout) -> Refuse a second payment
# expects: settling an authorized booking confirms its payment and answers 200 (BraintreeService.java: settle) -> Settle authorized
# expects: settling a booking whose payment is already confirmed answers 409 (BraintreeService.java: settle) -> Settle authorized
# expects: a successful checkout with settle=true charges the offer total, stores the transaction id and confirms the payment (BraintreeService.java: checkout) -> Pay and settle
# expects: a checkout sent while another checkout of the same booking waits on Braintree answers 409 at once and charges nothing (BraintreeService.java: checkout, lockedCustomerBooking; BookingRepository.java: findLockedByIdAndUserId) -> Double submit
# expects: approving a booking while its checkout waits on Braintree keeps both the approval and the stored transaction (BookingService.java: changeStatus; BookingRepository.java: findForUpdateById) -> Approve during checkout
# expects: a checkout of a rejected booking answers 409 and charges nothing (BraintreeService.java: checkout) -> Refuse an unpayable booking
# expects: settling a booking with no transaction answers 409 (BraintreeService.java: settle) -> Refuse an unpayable booking
# expects: a declined sale answers 402 and leaves the booking untouched (BraintreeService.java: checkout) -> Declined payment
# expects: a settlement Braintree refuses answers 402 and leaves the payment pending (BraintreeService.java: settle) -> Declined payment
# expects: checkout and settle of an unknown booking answer 404, and the checkout charges nothing (BraintreeService.java: checkout, settle) -> Refuse bad calls
# expects: checkout without a nonce or without settle, and settle without a booking id, answer 400 (BrainTreeRest.java: checkOut, settle) -> Refuse bad calls
# alone: saves the one skp_settings row (high season dates and refund windows) that every booking and price reads

settings_before=""
prefix=verify-payment-braintree-checkout
cleanup() {
  db "drop trigger if exists verify_pbc_fail_save on skp_booking; drop function if exists verify_pbc_fail_save()" > /dev/null || true
  db "delete from skp_booking where user_fk in (select id from skp_user where email like '$prefix-%')" > /dev/null || true
  [[ -n "$settings_before" ]] || return 0
  id=$(db "select id from skp_settings order by id limit 1")
  api --as $prefix-ad --json "$(jq -c --argjson id "${id:-null}" '. + {id: $id}' <<< "$settings_before")" PUT /api/admin/settings > /dev/null
}

cleanup
customer=$prefix-cu
admin=$prefix-ad
other=$prefix-ot
account $customer user > /dev/null
account $admin admin > /dev/null
account $other user > /dev/null
product=$(db "select id from skp_yacht order by id limit 1")
stub_transaction=stubtx01
row_sql() { db "select book_status, payment_status, coalesce(braintree_id, ''), is_high_season, status from skp_booking where id = $1"; }
nonce() { echo "verify-pbc-$$-$RANDOM-$1"; }
sales() { curl -sf "localhost:$BRAINTREE_STUB_PORT/sales" | jq -c --arg n "$1" '[.[] | select(.nonce == $n) | .amount]'; }
total_of() { db "select total from skp_booking where id = $1" | awk '{ printf "%.2f", $1 / 100 }'; }
checkout() { api --as "$1" --expect "$2" POST "/api/payments/braintree/checkout?bookingId=$3&nonce=$4&settle=$5"; }
sale_received() { test "$(sales "$1")" != "[]"; }
booking_lock_waits() { test "$(db "select count(*) from pg_stat_activity where wait_event_type = 'Lock' and query like '%skp_booking%'")" -ge 1; }

step "Client token" "A signed-in user asks for a client token and gets the gateway's token."
token=$(api --as $customer GET /api/payments/braintree/client_token)
echo "$token" > "$EVIDENCE/client-token.txt"
test "$token" = "stub-client-token"

step "Refuse anonymous" "A caller without a token gets 403 for the client token, checkout and settle."
api --expect 403 GET /api/payments/braintree/client_token > /dev/null
api --expect 403 POST '/api/payments/braintree/checkout?bookingId=1&nonce=fake-valid-nonce&settle=true' > /dev/null
api --expect 403 POST '/api/payments/braintree/checkout/settle?bookingId=1' > /dev/null

step "Overview" "With known season dates and refund windows, the overview of a low-season and a first-day-of-high-season stay shows each season's refund dates; unavailable dates answer 404."
settings_before=$(api --as $admin GET /api/admin/settings)
id=$(db "select id from skp_settings order by id limit 1")
settings=$(jq -nc --argjson id "${id:-null}" '{id: $id, vat: 13, commission: 7, commissionType: "FIXED", skipPayment: false, highSeasonDateFrom: "2027-06-15", highSeasonDateTo: "2027-09-15",
  lowSeasonFullRefundDays: 41, lowSeasonPartialRefundDays: 21, highSeasonFullRefundDays: 71, highSeasonPartialRefundDays: 51}')
api --as $admin --json "$settings" PUT /api/admin/settings > /dev/null
low=$(api --as $customer GET "/api/bookings/overview?product=$product&from=2027-06-07&to=2027-06-09&guests=2")
echo "$low" > "$EVIDENCE/overview-low.json"
jq -e '.isHighSeason == false and .requireApproval == true and .cancellation.fullRefundDate == "2027-04-27" and .cancellation.partialRefundDate == "2027-05-17"
  and .offer.vat != null and .offer.commission == 7 and .offer.total > .offer.amount and .requestParams.guests == 2 and .product.id == '"$product" <<< "$low" > /dev/null
high=$(api --as $customer GET "/api/bookings/overview?product=$product&from=2027-06-15&to=2027-06-17&guests=2")
echo "$high" > "$EVIDENCE/overview-high.json"
jq -e '.isHighSeason == true and .cancellation.fullRefundDate == "2027-04-05" and .cancellation.partialRefundDate == "2027-04-25"' <<< "$high" > /dev/null
unknown=$(api --as $customer GET "/api/bookings/overview?product=$product&from=2027-06-07&to=2027-06-09&departure=verify-payment-no-such-code")
jq -e '.requestParams.location == null' <<< "$unknown" > /dev/null
api --as $customer --expect 404 GET "/api/bookings/overview?product=$product&from=2030-01-01&to=2030-01-03&guests=2" > /dev/null

step "Create bookings" "The customer books three stays; each answers bookingId, and the rows are active, approval pending, payment pending with the season flag and refund dates of their start day."
create() { api --as $customer --expect 201 --json "{\"product\":$product,\"from\":\"$1\",\"to\":\"$2\",\"guests\":3}" POST /api/bookings; }
low_created=$(create 2027-06-07 2027-06-09)
echo "$low_created" > "$EVIDENCE/booking-low.json"
jq -e '.bookingId != null and .skipPayment == false and .requireApproval == true' <<< "$low_created" > /dev/null
low_id=$(jq -r .bookingId <<< "$low_created")
high_id=$(create 2027-06-17 2027-06-19 | jq -r .bookingId)
declined_id=$(create 2027-06-11 2027-06-13 | jq -r .bookingId)
double_id=$(create 2027-06-21 2027-06-23 | jq -r .bookingId)
rejected_id=$(create 2027-06-23 2027-06-25 | jq -r .bookingId)
approved_id=$(create 2027-06-19 2027-06-21 | jq -r .bookingId)
void_id=$(create 2027-06-05 2027-06-07 | jq -r .bookingId)
row=$(db "select status, book_status, payment_status, is_high_season, guests, require_approval, date_from::date, date_to::date, full_refund_date::date, partial_refund_date::date, product_fk, braintree_id is null from skp_booking where id = $low_id")
echo "$row" > "$EVIDENCE/booking-low-row.txt"
test "$row" = "ACTIVE|APPROVAL_PENDING|PAYMENT_PENDING|f|3|t|2027-06-07|2027-06-09|2027-04-27|2027-05-17|$product|t"
row=$(db "select is_high_season, full_refund_date::date, partial_refund_date::date from skp_booking where id = $high_id")
echo "$row" > "$EVIDENCE/booking-high-row.txt"
test "$row" = "t|2027-04-07|2027-04-27"

step "Refuse another user's booking" "Another user's checkout and settle of the customer's booking answer 404; Braintree gets no sale and the booking is untouched."
n=$(nonce other)
checkout $other 404 "$low_id" "$n" true > "$EVIDENCE/checkout-other.json"
test "$(sales "$n")" = "[]"
api --as $other --expect 404 POST "/api/payments/braintree/checkout/settle?bookingId=$low_id" > /dev/null
test "$(row_sql "$low_id")" = "APPROVAL_PENDING|PAYMENT_PENDING||f|ACTIVE"

step "Authorize payment" "Checkout with settle=false charges the booking's total; the booking keeps payment pending and stores the transaction id."
n=$(nonce authorize)
total=$(total_of "$low_id")
result=$(checkout $customer 200 "$low_id" "$n" false)
echo "$result" > "$EVIDENCE/checkout-authorize.json"
jq -e --arg id $stub_transaction --argjson total "$total" '.success == true and .target.id == $id and .target.amount == $total' <<< "$result" > /dev/null
curl -sf "localhost:$BRAINTREE_STUB_PORT/sales" | jq -c --arg n "$n" '[.[] | select(.nonce == $n)]' | tee "$EVIDENCE/sale-authorize.json" | jq -e --arg total "$total" --arg order "$low_id" '. == [{nonce: .[0].nonce, amount: $total, orderId: $order}]' > /dev/null
echo "$(row_sql "$low_id")" > "$EVIDENCE/authorized-row.txt"
test "$(row_sql "$low_id")" = "APPROVAL_PENDING|PAYMENT_PENDING|$stub_transaction|f|ACTIVE"

step "Refuse a second payment" "A second checkout of the authorized booking answers 409 and Braintree gets no sale."
n=$(nonce second)
checkout $customer 409 "$low_id" "$n" true > /dev/null
test "$(sales "$n")" = "[]"
test "$(row_sql "$low_id")" = "APPROVAL_PENDING|PAYMENT_PENDING|$stub_transaction|f|ACTIVE"

step "Settle authorized" "Settling the authorized booking answers 200 and confirms its payment."
settled=$(api --as $customer POST "/api/payments/braintree/checkout/settle?bookingId=$low_id")
echo "$settled" > "$EVIDENCE/settle.json"
test "$settled" = '"OK"'
test "$(row_sql "$low_id")" = "APPROVAL_PENDING|PAYMENT_CONFIRMED|$stub_transaction|f|ACTIVE"
api --as $customer --expect 409 POST "/api/payments/braintree/checkout/settle?bookingId=$low_id" > /dev/null

step "Pay and settle" "Checkout with settle=true charges the booking's total; the booking stores the transaction id and its payment is confirmed."
n=$(nonce settle)
total=$(total_of "$high_id")
result=$(checkout $customer 200 "$high_id" "$n" true)
echo "$result" > "$EVIDENCE/checkout-settle.json"
jq -e --argjson total "$total" '.success == true and .target.amount == $total' <<< "$result" > /dev/null
sales "$n" | jq -e --arg total "$total" '. == [$total]' > /dev/null
test "$(row_sql "$high_id")" = "APPROVAL_PENDING|PAYMENT_CONFIRMED|$stub_transaction|t|ACTIVE"

step "Double submit" "A second checkout sent while the first is held at Braintree answers 409 at once; the booking is charged once."
a=$(nonce stub-held-double)
b=$(nonce double-second)
checkout $customer 200 "$double_id" "$a" true > /dev/null & first=$!
wait_for 10 sale_received "$a"
api --as $customer --expect 409 --max-time 10 POST "/api/payments/braintree/checkout?bookingId=$double_id&nonce=$b&settle=true" > "$EVIDENCE/double-submit-second.json"
curl -sf -X POST "localhost:$BRAINTREE_STUB_PORT/release/$a" > /dev/null
wait $first
charges=$(jq -n --argjson a "$(sales "$a")" --argjson b "$(sales "$b")" '$a + $b')
echo "$charges" > "$EVIDENCE/double-submit-sales.json"
jq -e --arg total "$(total_of "$double_id")" '. == [$total]' <<< "$charges" > /dev/null
test "$(row_sql "$double_id")" = "APPROVAL_PENDING|PAYMENT_CONFIRMED|$stub_transaction|t|ACTIVE"

step "Approve during checkout" "An admin approves a booking while its checkout is held at Braintree; after the checkout answers, the booking is approved, paid and keeps its transaction id."
held=$(nonce stub-held-sale)
checkout $customer 200 "$approved_id" "$held" true > /dev/null & paying=$!
wait_for 10 sale_received "$held"
api --as $admin PUT "/api/bookings/$approved_id/approve" > /dev/null & approving=$!
wait_for 10 booking_lock_waits
curl -sf -X POST "localhost:$BRAINTREE_STUB_PORT/release/$held" > /dev/null
wait $paying
wait $approving
row_sql "$approved_id" | tee "$EVIDENCE/approve-during-checkout-row.txt" | grep -qx "APPROVED|PAYMENT_CONFIRMED|$stub_transaction|t|ACTIVE"

step "Void when the save fails" "A database trigger refuses the booking update after Braintree accepted the sale; checkout answers 500, the sale is voided at Braintree and the booking stays unpaid."
db "create function verify_pbc_fail_save() returns trigger language plpgsql as \$\$ begin if new.braintree_id = 'stubcommitfail' then raise exception 'verify: refuse booking save'; end if; return new; end \$\$" > /dev/null
db "create trigger verify_pbc_fail_save before update on skp_booking for each row execute function verify_pbc_fail_save()" > /dev/null
checkout $customer 500 "$void_id" "$(nonce stub-commitfail-sale)" true > /dev/null
curl -sf "localhost:$BRAINTREE_STUB_PORT/voids" | tee "$EVIDENCE/voids.json" | jq -e 'index("stubcommitfail") != null' > /dev/null
row_sql "$void_id" | tee "$EVIDENCE/void-row.txt" | grep -qx "APPROVAL_PENDING|PAYMENT_PENDING||f|ACTIVE"
db "drop trigger verify_pbc_fail_save on skp_booking; drop function verify_pbc_fail_save()" > /dev/null

step "Refuse an unpayable booking" "A checkout of a rejected booking answers 409 and charges nothing; settling a booking with no transaction answers 409."
db "update skp_booking set book_status = 'REJECTED' where id = $rejected_id" > /dev/null
n=$(nonce rejected)
checkout $customer 409 "$rejected_id" "$n" true > /dev/null
test "$(sales "$n")" = "[]"
api --as $customer --expect 409 POST "/api/payments/braintree/checkout/settle?bookingId=$declined_id" > /dev/null

step "Declined payment" "A declined sale answers 402 and leaves the booking untouched; a refused settlement answers 402 and keeps the payment pending."
checkout $customer 402 "$declined_id" "$(nonce stub-declined-nonce)" true > "$EVIDENCE/checkout-declined.json"
test "$(row_sql "$declined_id")" = "APPROVAL_PENDING|PAYMENT_PENDING||f|ACTIVE"
db "update skp_booking set braintree_id = 'stubfail' where id = $declined_id" > /dev/null
api --as $customer --expect 402 POST "/api/payments/braintree/checkout/settle?bookingId=$declined_id" > "$EVIDENCE/settle-refused.json"
test "$(row_sql "$declined_id")" = "APPROVAL_PENDING|PAYMENT_PENDING|stubfail|f|ACTIVE"

step "Refuse bad calls" "An unknown booking answers 404 and charges nothing, and a missing nonce, settle flag or booking id answers 400."
n=$(nonce unknown)
checkout $customer 404 999999999 "$n" true > /dev/null
test "$(sales "$n")" = "[]"
api --as $customer --expect 404 POST '/api/payments/braintree/checkout/settle?bookingId=999999999' > /dev/null
api --as $customer --expect 400 POST "/api/payments/braintree/checkout?bookingId=$low_id&settle=true" > /dev/null
api --as $customer --expect 400 POST "/api/payments/braintree/checkout?bookingId=$low_id&nonce=fake-valid-nonce" > /dev/null
api --as $customer --expect 400 POST /api/payments/braintree/checkout/settle > /dev/null
