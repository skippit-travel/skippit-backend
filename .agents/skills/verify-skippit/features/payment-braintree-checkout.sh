# A customer pays their own booking through Braintree for its total: the card is authorized while the booking waits for approval, captured when it is approved, and voided when it is rejected or canceled.
# touches: src/main/java/com/skippit/payment/BrainTreeRest.java src/main/java/com/skippit/payment/CheckoutService.java src/main/java/com/skippit/payment/BraintreePaymentGateway.java src/main/java/com/skippit/payment/BraintreeConfig.java src/main/java/com/skippit/payment/BraintreeProperties.java src/main/java/com/skippit/booking/BookingRepository.java local-stack/stubs/braintree/server.py src/main/java/com/skippit/booking/BookingService.java src/main/java/com/skippit/booking/BookingsRest.java src/main/java/com/skippit/booking/Booking.java src/main/java/com/skippit/booking/Cancellation.java src/main/java/com/skippit/settings/SkippitSettingsService.java
# covers: GET /api/payments/braintree/client_token, POST /api/payments/braintree/checkout, PUT /api/bookings/{bookingId}/approve, PUT /api/bookings/{bookingId}/reject, PUT /api/bookings/{bookingId}/cancel
# expects: a signed-in user gets a Braintree client token from the configured gateway (BraintreePaymentGateway.java: clientToken; BraintreeConfig.java: braintreeGateway; BraintreeProperties.java: gatewayEnvironment) -> Client token
# expects: the prod profile talks to Braintree's production environment, other profiles to the sandbox (BraintreeProperties.java: gatewayEnvironment) -> not driven: the run only reaches the Braintree stub, and production needs real production credentials
# expects: an anonymous caller is refused the client token and checkout (403) (BrainTreeRest.java: generateClientToken, checkOut) -> Refuse anonymous
# expects: the overview of a low-season stay is not high season and its refund dates come from the low-season windows (BookingService.java: overview, isHighSeason, cancellation) -> Overview
# expects: a stay starting on the first day of the high season is high season with the high-season refund windows (BookingService.java: isHighSeason, cancellation) -> Overview
# expects: the overview of dates with no availability answers 404 (BookingService.java: overview) -> Overview
# expects: creating a booking stores it as active, approval pending and payment pending with its offer, season flag and refund dates, and answers bookingId, skipPayment and requireApproval (BookingService.java: create, isHighSeason, cancellation) -> Create bookings
# expects: checkout of another user's booking answers 404, charges nothing and leaves the booking untouched (CheckoutService.java: checkout, lockedCustomerBooking) -> Refuse another user's booking
# expects: checkout of a booking that waits for approval only authorizes the card, even when the client sends settle=true, for the booking's offer total under the booking id as order id, stores the transaction id, leaves the payment pending and answers nothing about the transaction (CheckoutService.java: checkout; BraintreePaymentGateway.java: sell; BrainTreeRest.java: checkOut; Booking.java: awaitsApproval) -> Authorize payment
# expects: a checkout of a booking that already has a transaction answers 409 and charges nothing (CheckoutService.java: checkout) -> Refuse a second payment
# expects: approving a booking with an authorized payment submits it for settlement and confirms the payment (BookingService.java: settleApproval, collectPayment) -> Approve captures
# expects: when Braintree refuses the capture, the approval stands without a payment, the hold is released, and the customer has 24 hours to pay with another card, which is charged at once (BookingService.java: collectPayment, requestPayment; BraintreePaymentGateway.java: chargeHeld; CheckoutService.java: checkout) -> Capture refused
# expects: an approved booking whose customer does not use another card within those 24 hours is canceled (BookingRequestExpirer.java: expireUnpaidApprovals; CheckoutService.java: expireUnpaidApproval; BookingService.java: expirePayment) -> Capture refused
# expects: when Braintree does not answer the capture, the approval answers 502, the booking stays approval pending with its hold, and approving again charges it (BookingService.java: collectPayment; BraintreePaymentGateway.java: chargeHeld) -> Capture unanswered
# expects: when Braintree refuses the void, the rejection still goes through and the app logs the refused void (BookingService.java: voidPayment; BraintreePaymentGateway.java: release, succeed) -> Void refused
# expects: rejecting a booking with an authorized payment voids the transaction and captures nothing (BookingService.java: reject, voidPayment) -> Reject voids
# expects: canceling a booking with an authorized payment voids the transaction and captures nothing (BookingService.java: cancel, voidPayment) -> Cancel voids
# expects: canceling a booking whose payment is captured keeps the payment confirmed and gives the money back (BookingService.java: cancel, returnWholePayment, refund) -> Cancel captured
# expects: checkout of a booking that skips approval settles at once for its total, confirms the payment and approves the booking (CheckoutService.java: checkout, record; BraintreePaymentGateway.java: sell; Booking.java: awaitsApproval) -> Pay and settle
# expects: while the settings skip payment, a booking that needs no approval is approved as soon as it is made (BookingService.java: create, confirmInstant) -> Skip payment
# expects: approving a booking without a payment captures nothing, and its later checkout settles at once (BookingService.java: settleApproval, collectPayment; CheckoutService.java: checkout) -> Pay and settle
# expects: a checkout sent while another checkout of the same booking waits on Braintree answers 409 at once and charges nothing (CheckoutService.java: checkout, lockedCustomerBooking; BookingRepository.java: lockTripWithoutWaiting) -> Double submit
# expects: approving a booking while its checkout waits on Braintree waits for the checkout, then captures its payment (BookingService.java: changeStatus, collectPayment; BookingRepository.java: findForUpdateById) -> Status change during checkout
# expects: rejecting a booking while its checkout waits on Braintree waits for the checkout, then voids its payment (BookingService.java: changeStatus, voidPayment; BookingRepository.java: findForUpdateById) -> Status change during checkout
# expects: a sale whose booking update then fails to commit is voided at Braintree and the booking stays unpaid (CheckoutService.java: releaseIfRolledBack, afterCompletion) -> Void when the save fails
# expects: a declined sale answers 402 and leaves the booking untouched (BraintreePaymentGateway.java: sell) -> Declined payment
# expects: checkout of an unknown booking answers 404 and charges nothing (CheckoutService.java: checkout) -> Refuse bad calls
# expects: checkout of a rejected or canceled booking answers 409 and charges nothing (CheckoutService.java: checkout, isPayable) -> Refuse bad calls
# expects: checkout without a nonce answers 400 (BrainTreeRest.java: checkOut) -> Refuse bad calls
# shares: marketplace: saves the one skp_settings row (high season dates and refund windows) that every booking and price reads

settings_before=""
own_yacht="" product=""
prefix=verify-payment-braintree-checkout
cleanup() {
  db "drop trigger if exists verify_pbc_fail_save on skp_booking; drop function if exists verify_pbc_fail_save()" > /dev/null || true
  db "delete from skp_booking where user_fk in (select id from skp_user where email like '$prefix-%')" > /dev/null || true
  [[ -z "$own_yacht" ]] || search-product --delete "$own_yacht" || true
  [[ -z "$product" ]] || search-product --delete "$product" || true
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
account $prefix-own business > /dev/null
product=$(search-product yacht $prefix-approval --days 2027-06-01..2027-06-30:100)
row_sql() { db "select book_status, payment_status, coalesce(braintree_id, ''), is_high_season, status from skp_booking where id = $1"; }
tx() { echo "vpbc-$$-$1"; }
nonce() { echo "stub-tx-$(tx "$1")"; }
stub() { curl -sf "localhost:$BRAINTREE_STUB_PORT/$1" "${@:2}"; }
sales() { stub sales | jq -c --arg n "$1" '[.[] | select(.nonce == $n) | .amount]'; }
settled() { stub settles | jq -e --arg id "$1" 'index($id) != null' > /dev/null; }
voided() { stub voids | jq -e --arg id "$1" 'index($id) != null' > /dev/null; }
at_braintree() { stub transactions | jq -e --arg id "$1" --arg s "$2" 'any(.[]; .id == $id and .status == $s)' > /dev/null; }
total_of() { db "select total from skp_booking where id = $1" | awk '{ printf "%.2f", $1 / 100 }'; }
checkout() { api --as "$1" --expect "$2" POST "/api/payments/braintree/checkout?bookingId=$3&nonce=$4&settle=true"; }
sale_received() { test "$(sales "$1")" != "[]"; }
booking_lock_waits() { test "$(db "select count(*) from pg_stat_activity where wait_event_type = 'Lock' and query like '%skp_booking%'")" -ge 1; }

step "Client token" "A signed-in user asks for a client token and gets the gateway's token."
token=$(api --as $customer GET /api/payments/braintree/client_token)
echo "$token" > "$EVIDENCE/client-token.txt"
base64 -d <<< "$token" | jq -e '.version == 2 and .authorizationFingerprint == "stub-authorization-fingerprint"' > /dev/null

step "Refuse anonymous" "A caller without a token gets 403 for the client token and checkout."
api --expect 403 GET /api/payments/braintree/client_token > /dev/null
api --expect 403 POST '/api/payments/braintree/checkout?bookingId=1&nonce=fake-valid-nonce' > /dev/null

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
api --as $customer --expect 404 GET "/api/bookings/overview?product=$product&from=2030-01-01&to=2030-01-03&guests=2" > /dev/null

step "Create bookings" "The customer books several stays; each answers bookingId, and the rows are active, approval pending, payment pending with the season flag and refund dates of their start day."
create() { api --as $customer --expect 201 --json "{\"product\":$product,\"from\":\"$1\",\"to\":\"$2\",\"guests\":3,\"quote\":\"$(yacht quote $customer $product "$1" "$2" 3)\"}" POST /api/bookings; }
low_created=$(create 2027-06-07 2027-06-09)
echo "$low_created" > "$EVIDENCE/booking-low.json"
jq -e '.bookingId != null and .skipPayment == false and .requireApproval == true' <<< "$low_created" > /dev/null
low_id=$(jq -r .bookingId <<< "$low_created")
high_id=$(create 2027-06-17 2027-06-19 | jq -r .bookingId)
declined_id=$(create 2027-06-11 2027-06-13 | jq -r .bookingId)
double_id=$(create 2027-06-21 2027-06-23 | jq -r .bookingId)
during_approve_id=$(create 2027-06-19 2027-06-21 | jq -r .bookingId)
during_reject_id=$(create 2027-06-24 2027-06-26 | jq -r .bookingId)
void_id=$(create 2027-06-05 2027-06-07 | jq -r .bookingId)
refused_id=$(create 2027-06-09 2027-06-11 | jq -r .bookingId)
unpaid_id=$(create 2027-06-01 2027-06-03 | jq -r .bookingId)
unvoided_id=$(create 2027-06-03 2027-06-05 | jq -r .bookingId)
silent_id=$(create 2027-06-26 2027-06-28 | jq -r .bookingId)
reject_id=$(create 2027-06-13 2027-06-15 | jq -r .bookingId)
cancel_id=$(create 2027-06-23 2027-06-24 | jq -r .bookingId)
row=$(db "select status, book_status, payment_status, is_high_season, guests, require_approval, date_from::date, date_to::date, full_refund_date::date, partial_refund_date::date, product_fk, braintree_id is null from skp_booking where id = $low_id")
echo "$row" > "$EVIDENCE/booking-low-row.txt"
test "$row" = "ACTIVE|APPROVAL_PENDING|PAYMENT_PENDING|f|3|t|2027-06-07|2027-06-09|2027-04-27|2027-05-17|$product|t"
row=$(db "select is_high_season, full_refund_date::date, partial_refund_date::date from skp_booking where id = $high_id")
echo "$row" > "$EVIDENCE/booking-high-row.txt"
test "$row" = "t|2027-04-07|2027-04-27"

step "Refuse another user's booking" "Another user's checkout of the customer's booking answers 404; Braintree gets no sale and the booking is untouched."
n=$(nonce other)
checkout $other 404 "$low_id" "$n" > "$EVIDENCE/checkout-other.json"
test "$(sales "$n")" = "[]"
test "$(row_sql "$low_id")" = "APPROVAL_PENDING|PAYMENT_PENDING||f|ACTIVE"

step "Authorize payment" "Checkout of a booking that waits for approval, sent with settle=true as the payment page did, only authorizes the booking's total; the booking keeps payment pending and stores the transaction id."
n=$(nonce approve)
total=$(total_of "$low_id")
checkout $customer 200 "$low_id" "$n" > "$EVIDENCE/checkout-authorize.txt"
test ! -s "$EVIDENCE/checkout-authorize.txt"
at_braintree "$(tx approve)" authorized
stub sales | jq -c --arg n "$n" '[.[] | select(.nonce == $n)]' | tee "$EVIDENCE/sale-authorize.json" | jq -e --arg total "$total" --arg order "$low_id" '. == [{nonce: .[0].nonce, amount: $total, orderId: $order}]' > /dev/null
row_sql "$low_id" > "$EVIDENCE/authorized-row.txt"
test "$(row_sql "$low_id")" = "APPROVAL_PENDING|PAYMENT_PENDING|$(tx approve)|f|ACTIVE"
if settled "$(tx approve)"; then echo "the authorized payment was captured before approval" >&2; exit 1; fi

step "Refuse a second payment" "A second checkout of the authorized booking answers 409 and Braintree gets no sale."
n=$(nonce second)
checkout $customer 409 "$low_id" "$n" > /dev/null
test "$(sales "$n")" = "[]"
test "$(row_sql "$low_id")" = "APPROVAL_PENDING|PAYMENT_PENDING|$(tx approve)|f|ACTIVE"

step "Approve captures" "Approving the authorized booking submits its transaction for settlement and confirms the payment."
api --as $admin PUT "/api/bookings/$low_id/approve" > "$EVIDENCE/approve.json"
row_sql "$low_id" > "$EVIDENCE/approved-row.txt"
test "$(row_sql "$low_id")" = "APPROVED|PAYMENT_CONFIRMED|$(tx approve)|f|ACTIVE"
settled "$(tx approve)"

step "Capture refused" "When Braintree refuses the capture the booking is approved but unpaid, its hold is released and the customer gets 24 hours and an email. Another card is charged at once. A second booking in that state is canceled when the 24 hours pass (moved back in the database)."
due() { api --as $customer GET "/api/bookings/$1" | jq -er .paymentDueAt; }
refuse_card() {
  checkout $customer 200 "$1" "stub-tx-$2" > /dev/null
  api --as $admin PUT "/api/bookings/$1/approve" > /dev/null
  test "$(row_sql "$1")" = "APPROVED|PAYMENT_PENDING||f|ACTIVE"
  voided "$2"
  test "$(( ($(date -d "$(due "$1")" +%s) - $(date +%s)) / 60 ))" -ge 1435
}
refuse_card "$refused_id" "stubnosettle-$(tx refused)"
api --as $customer GET "/api/bookings/$refused_id" > "$EVIDENCE/capture-refused.json"
mail $customer@example.test "Your booking still has to be paid" > /dev/null
checkout $customer 200 "$refused_id" "$(nonce refused-again)" > /dev/null
test "$(row_sql "$refused_id")" = "APPROVED|PAYMENT_CONFIRMED|$(tx refused-again)|f|ACTIVE"
at_braintree "$(tx refused-again)" submitted_for_settlement
refuse_card "$unpaid_id" "stubnosettle-$(tx unpaid)"
db "update skp_booking set payment_due_at = payment_due_at - interval '24 hours 1 minute' where id = $unpaid_id" > /dev/null
gone() { test "$(row_sql "$1")" = "CANCELED|PAYMENT_PENDING||f|ACTIVE"; }
wait_for 10 gone "$unpaid_id"

step "Capture unanswered" "Braintree does not answer the capture: the approval answers 502 and the booking keeps waiting with its hold. Approving again charges it."
checkout $customer 200 "$silent_id" "stub-tx-stubflaky-$(tx silent)" > /dev/null
api --as $admin --expect 502 PUT "/api/bookings/$silent_id/approve" > "$EVIDENCE/approve-unanswered.txt"
test "$(row_sql "$silent_id")" = "APPROVAL_PENDING|PAYMENT_PENDING|stubflaky-$(tx silent)|t|ACTIVE"
api --as $admin PUT "/api/bookings/$silent_id/approve" > /dev/null
test "$(row_sql "$silent_id")" = "APPROVED|PAYMENT_CONFIRMED|stubflaky-$(tx silent)|t|ACTIVE"
if voided "stubflaky-$(tx silent)"; then echo "the unanswered payment was voided" >&2; exit 1; fi

step "Void refused" "When Braintree refuses the void the rejection still goes through."
checkout $customer 200 "$unvoided_id" stub-tx-stubfail > /dev/null
at_braintree stubfail authorized
api --as $admin PUT "/api/bookings/$unvoided_id/reject" > "$EVIDENCE/reject-void-refused.json"
test "$(row_sql "$unvoided_id")" = "REJECTED|PAYMENT_PENDING|stubfail|f|ACTIVE"
voided stubfail

step "Reject voids" "Rejecting an authorized booking voids its transaction; the booking is rejected and nothing is captured."
checkout $customer 200 "$reject_id" "$(nonce reject)" > /dev/null
at_braintree "$(tx reject)" authorized
api --as $admin PUT "/api/bookings/$reject_id/reject" > /dev/null
row_sql "$reject_id" > "$EVIDENCE/rejected-row.txt"
test "$(row_sql "$reject_id")" = "REJECTED|PAYMENT_PENDING|$(tx reject)|f|ACTIVE"
voided "$(tx reject)"
if settled "$(tx reject)"; then echo "the rejected payment was captured" >&2; exit 1; fi

step "Cancel voids" "Canceling an authorized booking voids its transaction; the booking is canceled and nothing is captured."
checkout $customer 200 "$cancel_id" "$(nonce cancel)" > /dev/null
at_braintree "$(tx cancel)" authorized
api --as $admin PUT "/api/bookings/$cancel_id/cancel" > /dev/null
test "$(row_sql "$cancel_id")" = "CANCELED|PAYMENT_PENDING|$(tx cancel)|t|ACTIVE"
voided "$(tx cancel)"
if settled "$(tx cancel)"; then echo "the canceled payment was captured" >&2; exit 1; fi

step "Cancel captured" "An admin cancels the approved and captured booking; the payment stays confirmed and its transaction, not settled yet, is voided."
api --as $admin PUT "/api/bookings/$low_id/cancel" > /dev/null
test "$(row_sql "$low_id")" = "CANCELED|PAYMENT_CONFIRMED|$(tx approve)|f|ACTIVE"
wait_for 20 voided "$(tx approve)"

step "Pay and settle" "Checkout of a booking that skips approval, and of a booking approved before payment, settles the booking's total at once and confirms the payment; both end approved."
own_yacht=$(search-product yacht $prefix-own --days 2027-06-01..2027-06-30:100 --instant)
direct_id=$(api --as $customer --expect 201 --json "{\"product\":$own_yacht,\"from\":\"2027-06-07\",\"to\":\"2027-06-09\",\"guests\":2,\"quote\":\"$(yacht quote $customer $own_yacht 2027-06-07 2027-06-09 2)\"}" POST /api/bookings | jq -r .bookingId)
test "$(db "select require_approval from skp_booking where id = $direct_id")" = "f"
n=$(nonce direct)
checkout $customer 200 "$direct_id" "$n" > /dev/null
at_braintree "$(tx direct)" submitted_for_settlement
sales "$n" | jq -e --arg total "$(total_of "$direct_id")" '. == [$total]' > /dev/null
test "$(row_sql "$direct_id")" = "APPROVED|PAYMENT_CONFIRMED|$(tx direct)|f|ACTIVE"
api --as $admin PUT "/api/bookings/$high_id/approve" > /dev/null
test "$(row_sql "$high_id")" = "APPROVED|PAYMENT_PENDING||t|ACTIVE"
checkout $customer 200 "$high_id" "$(nonce late)" > /dev/null
at_braintree "$(tx late)" submitted_for_settlement
test "$(row_sql "$high_id")" = "APPROVED|PAYMENT_CONFIRMED|$(tx late)|t|ACTIVE"

step "Skip payment" "While the settings skip payment, the customer books the yacht that needs no approval; the booking is approved at once and stays unpaid."
api --as $admin --json "$(jq -c '.skipPayment = true' <<< "$settings")" PUT /api/admin/settings > /dev/null
skipped=$(api --as $customer --expect 201 --json "{\"product\":$own_yacht,\"from\":\"2027-06-10\",\"to\":\"2027-06-12\",\"guests\":2,\"quote\":\"$(yacht quote $customer $own_yacht 2027-06-10 2027-06-12 2)\"}" POST /api/bookings)
echo "$skipped" > "$EVIDENCE/skip-payment.json"
jq -e '.skipPayment == true' <<< "$skipped" > /dev/null
test "$(row_sql "$(jq -r .bookingId <<< "$skipped")")" = "APPROVED|PAYMENT_PENDING||f|ACTIVE"
api --as $admin --json "$settings" PUT /api/admin/settings > /dev/null

step "Double submit" "A second checkout sent while the first is held at Braintree answers 409 at once; the booking is authorized once."
a=$(nonce stub-held-double)
b=$(nonce double-second)
checkout $customer 200 "$double_id" "$a" > /dev/null & first=$!
wait_for 10 sale_received "$a"
api --as $customer --expect 409 --max-time 10 POST "/api/payments/braintree/checkout?bookingId=$double_id&nonce=$b" > "$EVIDENCE/double-submit-second.json"
stub "release/$a" -X POST > /dev/null
wait $first
charges=$(jq -n --argjson a "$(sales "$a")" --argjson b "$(sales "$b")" '$a + $b')
echo "$charges" > "$EVIDENCE/double-submit-sales.json"
jq -e --arg total "$(total_of "$double_id")" '. == [$total]' <<< "$charges" > /dev/null
test "$(row_sql "$double_id")" = "APPROVAL_PENDING|PAYMENT_PENDING|$(tx stub-held-double)|t|ACTIVE"

step "Status change during checkout" "An admin approves one booking and rejects another while their checkout is held at Braintree; each waits for its checkout, then the approved payment is captured and the rejected one is voided."
during() {
  local held
  held=$(nonce "stub-held-$2")
  checkout $customer 200 "$1" "$held" > "$EVIDENCE/checkout-during-$2.json" & local paying=$!
  wait_for 10 sale_received "$held"
  api --as $admin PUT "/api/bookings/$1/$2" > /dev/null & local changing=$!
  wait_for 10 booking_lock_waits
  stub "release/$held" -X POST > /dev/null
  wait $paying
  wait $changing
}
during "$during_approve_id" approve
row_sql "$during_approve_id" | tee "$EVIDENCE/during-approve-row.txt" | grep -qx "APPROVED|PAYMENT_CONFIRMED|$(tx stub-held-approve)|t|ACTIVE"
settled "$(tx stub-held-approve)"
during "$during_reject_id" reject
row_sql "$during_reject_id" | tee "$EVIDENCE/during-reject-row.txt" | grep -qx "REJECTED|PAYMENT_PENDING|$(tx stub-held-reject)|t|ACTIVE"
voided "$(tx stub-held-reject)"

step "Void when the save fails" "A database trigger refuses the booking update after Braintree accepted the sale; checkout answers 500, the sale is voided at Braintree and the booking stays unpaid."
db "create function verify_pbc_fail_save() returns trigger language plpgsql as \$\$ begin if new.braintree_id = 'stubcommitfail' then raise exception 'verify: refuse booking save'; end if; return new; end \$\$" > /dev/null
db "create trigger verify_pbc_fail_save before update on skp_booking for each row execute function verify_pbc_fail_save()" > /dev/null
checkout $customer 500 "$void_id" "$(nonce stub-commitfail-sale)" > /dev/null
stub voids | tee "$EVIDENCE/voids.json" | jq -e 'index("stubcommitfail") != null' > /dev/null
row_sql "$void_id" | tee "$EVIDENCE/void-row.txt" | grep -qx "APPROVAL_PENDING|PAYMENT_PENDING||f|ACTIVE"
db "drop trigger verify_pbc_fail_save on skp_booking; drop function verify_pbc_fail_save()" > /dev/null

step "Declined payment" "A declined sale answers 402 and leaves the booking untouched."
checkout $customer 402 "$declined_id" "$(nonce stub-declined-nonce)" > "$EVIDENCE/checkout-declined.json"
test "$(row_sql "$declined_id")" = "APPROVAL_PENDING|PAYMENT_PENDING||f|ACTIVE"

step "Refuse bad calls" "An unknown booking answers 404, a rejected or canceled booking answers 409, neither is charged, and a missing nonce answers 400."
n=$(nonce unknown)
checkout $customer 404 999999999 "$n" > /dev/null
test "$(sales "$n")" = "[]"
n=$(nonce late-reject)
checkout $customer 409 "$reject_id" "$n" > /dev/null
test "$(sales "$n")" = "[]"
n=$(nonce late-cancel)
checkout $customer 409 "$cancel_id" "$n" > /dev/null
test "$(sales "$n")" = "[]"
test "$(row_sql "$reject_id")" = "REJECTED|PAYMENT_PENDING|$(tx reject)|f|ACTIVE"
api --as $customer --expect 400 POST "/api/payments/braintree/checkout?bookingId=$declined_id" > /dev/null
