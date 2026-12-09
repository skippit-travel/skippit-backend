# A customer pays a booking through Braintree: gets a client token, authorizes or pays and settles a booking, and settles an authorized one.
# touches: src/main/java/com/skippit/payment/BrainTreeRest.java src/main/java/com/skippit/payment/BraintreeProperties.java src/main/java/com/skippit/booking/BookingService.java src/main/java/com/skippit/booking/BookingsRest.java src/main/java/com/skippit/booking/Booking.java src/main/java/com/skippit/booking/Cancellation.java src/main/java/com/skippit/settings/SkippitSettingsService.java
# covers: GET /api/payments/braintree/client_token, POST /api/payments/braintree/checkout, POST /api/payments/braintree/checkout/settle
# expects: a signed-in user gets a Braintree client token from the configured gateway (BrainTreeRest.java: generateClientToken, getGateway; BraintreeProperties.java: BraintreeProperties) -> Client token
# expects: an anonymous caller is refused the client token, checkout and settle (403) (BrainTreeRest.java: generateClientToken, checkOut) -> Refuse anonymous
# expects: the overview of a low-season stay is not high season and its refund dates come from the low-season windows (BookingService.java: overview, isHighSeason, cancellation) -> Overview
# expects: a stay starting on the first day of the high season is high season with the high-season refund windows (BookingService.java: isHighSeason, cancellation) -> Overview
# expects: the overview of dates with no availability answers 404 (BookingService.java: overview) -> Overview
# expects: the overview with an unknown departure code answers without a departure location (BookingService.java: overview) -> Overview
# expects: creating a booking stores it as active, approval pending and payment pending with its offer, season flag and refund dates, and answers bookingId, skipPayment and requireApproval (BookingService.java: create, isHighSeason, cancellation) -> Create bookings
# expects: a successful checkout without settling stores the Braintree transaction id and leaves the payment pending (BrainTreeRest.java: checkOut) -> Authorize payment
# expects: settling an authorized booking confirms its payment and answers 200 (BrainTreeRest.java: checkOut) -> Settle authorized
# expects: a successful checkout with settle=true stores the transaction id and confirms the payment (BrainTreeRest.java: checkOut) -> Pay and settle
# expects: a declined sale returns the unsuccessful result and leaves the booking untouched (BrainTreeRest.java: checkOut) -> Declined payment
# expects: a settlement Braintree refuses answers 500 and leaves the payment pending (BrainTreeRest.java: checkOut) -> Declined payment
# expects: checkout and settle of an unknown booking answer 404 (BrainTreeRest.java: checkOut) -> Refuse bad calls
# expects: checkout without a nonce or without settle, and settle without a booking id, answer 400 (BrainTreeRest.java: checkOut) -> Refuse bad calls
# known failure: Declined payment
# alone: saves the one skp_settings row (high season dates and refund windows) that every booking and price reads

settings_before=""
prefix=verify-payment-braintree-checkout
cleanup() {
  db "delete from skp_booking where user_fk in (select id from skp_user where email like '$prefix-%')" > /dev/null || true
  [[ -n "$settings_before" ]] || return 0
  id=$(db "select id from skp_settings order by id limit 1")
  api --as $prefix-ad --json "$(jq -c --argjson id "${id:-null}" '. + {id: $id}' <<< "$settings_before")" PUT /api/admin/settings > /dev/null
}

cleanup
customer=$prefix-cu
admin=$prefix-ad
account $customer user > /dev/null
account $admin admin > /dev/null
product=$(db "select id from skp_yacht order by id limit 1")
stub_transaction=stubtx01
row_sql() { db "select book_status, payment_status, coalesce(braintree_id, ''), is_high_season, status from skp_booking where id = $1"; }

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
row=$(db "select status, book_status, payment_status, is_high_season, guests, require_approval, date_from::date, date_to::date, full_refund_date::date, partial_refund_date::date, product_fk, braintree_id is null from skp_booking where id = $low_id")
echo "$row" > "$EVIDENCE/booking-low-row.txt"
test "$row" = "ACTIVE|APPROVAL_PENDING|PAYMENT_PENDING|f|3|t|2027-06-07|2027-06-08|2027-04-27|2027-05-17|$product|t"
row=$(db "select is_high_season, full_refund_date::date, partial_refund_date::date from skp_booking where id = $high_id")
echo "$row" > "$EVIDENCE/booking-high-row.txt"
test "$row" = "t|2027-04-07|2027-04-27"

step "Authorize payment" "Checkout with settle=false succeeds; the booking keeps payment pending and stores the transaction id."
result=$(api --as $customer --json '{}' POST "/api/payments/braintree/checkout?bookingId=$low_id&nonce=fake-valid-nonce&settle=false")
echo "$result" > "$EVIDENCE/checkout-authorize.json"
jq -e --arg id $stub_transaction '.success == true and .target.id == $id' <<< "$result" > /dev/null
echo "$(row_sql "$low_id")" > "$EVIDENCE/authorized-row.txt"
test "$(row_sql "$low_id")" = "APPROVAL_PENDING|PAYMENT_PENDING|$stub_transaction|f|ACTIVE"

step "Settle authorized" "Settling the authorized booking answers 200 and confirms its payment."
settled=$(api --as $customer POST "/api/payments/braintree/checkout/settle?bookingId=$low_id")
echo "$settled" > "$EVIDENCE/settle.json"
test "$settled" = '"OK"'
test "$(row_sql "$low_id")" = "APPROVAL_PENDING|PAYMENT_CONFIRMED|$stub_transaction|f|ACTIVE"

step "Pay and settle" "Checkout with settle=true succeeds; the booking stores the transaction id and its payment is confirmed."
result=$(api --as $customer POST "/api/payments/braintree/checkout?bookingId=$high_id&nonce=fake-valid-nonce&settle=true")
echo "$result" > "$EVIDENCE/checkout-settle.json"
jq -e '.success == true' <<< "$result" > /dev/null
test "$(row_sql "$high_id")" = "APPROVAL_PENDING|PAYMENT_CONFIRMED|$stub_transaction|t|ACTIVE"

step "Declined payment" "A declined sale returns an unsuccessful result and leaves the booking untouched; a refused settlement answers 500 and keeps the payment pending."
result=$(api --as $customer POST "/api/payments/braintree/checkout?bookingId=$declined_id&nonce=stub-declined-nonce&settle=true")
echo "$result" > "$EVIDENCE/checkout-declined.json"
jq -e '.success == false and .target == null' <<< "$result" > /dev/null
test "$(row_sql "$declined_id")" = "APPROVAL_PENDING|PAYMENT_PENDING||f|ACTIVE"
db "update skp_booking set braintree_id = 'stubfail' where id = $declined_id" > /dev/null
api --as $customer --expect "[0-9]+" POST "/api/payments/braintree/checkout/settle?bookingId=$declined_id" > "$EVIDENCE/settle-refused.txt"
test "$(row_sql "$declined_id")" = "APPROVAL_PENDING|PAYMENT_PENDING|stubfail|f|ACTIVE"
api --as $customer --expect 500 POST "/api/payments/braintree/checkout/settle?bookingId=$declined_id" > /dev/null

step "Refuse bad calls" "An unknown booking answers 404, and a missing nonce, settle flag or booking id answers 400."
api --as $customer --expect 404 POST '/api/payments/braintree/checkout?bookingId=999999999&nonce=fake-valid-nonce&settle=true' > /dev/null
api --as $customer --expect 404 POST '/api/payments/braintree/checkout/settle?bookingId=999999999' > /dev/null
api --as $customer --expect 400 POST "/api/payments/braintree/checkout?bookingId=$low_id&settle=true" > /dev/null
api --as $customer --expect 400 POST "/api/payments/braintree/checkout?bookingId=$low_id&nonce=fake-valid-nonce" > /dev/null
api --as $customer --expect 400 POST /api/payments/braintree/checkout/settle > /dev/null
