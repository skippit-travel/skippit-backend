# A customer whose payment went through at Braintree, but whose answer got lost on the way, pays again and is not charged twice.
# shares: marketplace: reads the site-wide pricing and payment settings
# touches: src/main/java/com/skippit/payment/CheckoutService.java src/main/java/com/skippit/payment/BraintreePaymentGateway.java src/main/java/com/skippit/payment/BrainTreeRest.java src/main/java/com/skippit/booking/BookingService.java local-stack/stubs/braintree/server.py
# covers: POST /api/payments/braintree/checkout, PUT /api/bookings/{bookingId}/cancel, PUT /api/bookings/{bookingId}/reject, job BookingRequestExpirer.expireRequests
# expects: a checkout whose answer from Braintree is lost fails and leaves the booking unpaid, though the card is charged (CheckoutService.java: checkout; BraintreePaymentGateway.java: sell) -> Lose the reply
# expects: paying again takes over the sale Braintree already holds instead of selling twice, and answers 200 with an empty body (CheckoutService.java: checkout; BraintreePaymentGateway.java: findEarlier; BrainTreeRest.java: checkOut) -> Pay again
# expects: the sale taken over is voided when the booking is rejected (BookingService.java: voidPayment) -> Reject after paying again
# expects: paying again for a booking that skips approval confirms the payment and the booking without capturing it twice (CheckoutService.java: checkout) -> Pay again without approval
# expects: paying again after the owner approved captures the sale taken over and confirms the payment (CheckoutService.java: checkout; BookingService.java: confirmPayment) -> Pay again after approval
# expects: when Braintree refuses to capture the sale taken over, the checkout answers 502 and voids it (CheckoutService.java: checkout, releaseIfRolledBack) -> Capture refused
# expects: a lost sale Braintree is still processing answers 503 and charges nothing (BraintreePaymentGateway.java: findEarlier) -> Still processing
# expects: a voided or refunded sale is not taken over and the customer pays (BraintreePaymentGateway.java: paysFor) -> Sales that do not count
# expects: a sale for another amount, or from before the booking was made, is not taken over and the customer pays (BraintreePaymentGateway.java: paysFor) -> Sales that do not count
# expects: a hold whose reply was lost is released when the customer cancels, the owner rejects, or nobody answers within 24 hours (BookingService.java: returnLostPayment) -> End after a lost reply
# expects: a charge whose reply was lost is given back in full when the customer cancels, and the customer is told (BookingService.java: returnLostPayment, refund) -> End after a lost reply

p=verify-payment-lost-reply
yacht=""
cleanup() {
  db "delete from skp_booking where user_fk in (select id from skp_user where email like '$p-%')" > /dev/null || true
  [[ -z "$yacht" ]] || search-product --delete "$yacht" || true
}

cleanup
customer=$p-cu admin=$p-ad
account $customer user > /dev/null
account $admin admin > /dev/null
yacht=$(search-product yacht $p-yacht --days 2027-06-01..2027-07-31:100)
book() {
  local id from to
  from=$(date -d "2027-06-01 +$1 days" +%F) to=$(date -d "2027-06-01 +$(($1 + 2)) days" +%F)
  id=$(api --as $customer --expect 201 --json "{\"product\":$yacht,\"from\":\"$from\",\"to\":\"$to\",\"guests\":2,\"quote\":\"$(yacht quote $customer $yacht "$from" "$to" 2)\"}" POST /api/bookings | jq -er .bookingId)
  db "update skp_booking set require_approval = $2 where id = $id" > /dev/null
  echo "$id"
}
tx() { echo "vplr-$$-$1"; }
stub() { curl -sf "localhost:$BRAINTREE_STUB_PORT/$1" "${@:2}"; }
pay() { api --as $customer --expect "$1" POST "/api/payments/braintree/checkout?bookingId=$2&nonce=$3"; }
lose() { pay 500 "$1" "stub-${3:-lost}-stub-tx-$(tx "$2")" > /dev/null; }
row() { db "select book_status, payment_status, coalesce(braintree_id, '') from skp_booking where id = $1"; }
held() { stub transactions | jq -c --arg b "$1" '[.[] | select(.orderId == $b) | [.id, .status]]'; }
holds() { held "$1" | tee "$EVIDENCE/braintree-$1.json" | jq -e --arg id "$2" --arg s "$3" '. == [[$id, $s]]' > /dev/null; }

step "Lose the reply" "Braintree authorizes the sale but its answer is lost; checkout answers 500, Braintree holds one sale and the booking is unpaid."
asked=$(book 0 true)
lose "$asked" asked
holds "$asked" "$(tx asked)" authorized
test "$(row "$asked")" = "APPROVAL_PENDING|PAYMENT_PENDING|"

step "Pay again" "Paying again with a new nonce answers 200 with an empty body; Braintree still holds only the first sale, and the booking now has it."
pay 200 "$asked" "stub-tx-$(tx asked-again)" > "$EVIDENCE/pay-again-body.txt"
holds "$asked" "$(tx asked)" authorized
row "$asked" | tee "$EVIDENCE/pay-again-row.txt" | grep -qx "APPROVAL_PENDING|PAYMENT_PENDING|$(tx asked)"
test ! -s "$EVIDENCE/pay-again-body.txt"

step "Reject after paying again" "Rejecting that booking voids the sale it took over."
api --as $admin PUT "/api/bookings/$asked/reject" > /dev/null
holds "$asked" "$(tx asked)" voided

step "Pay again without approval" "The same loss on a booking that settles at once: paying again confirms the payment, with one sale and no second capture."
direct=$(book 3 false)
lose "$direct" direct
holds "$direct" "$(tx direct)" submitted_for_settlement
pay 200 "$direct" "stub-tx-$(tx direct-again)" > /dev/null
holds "$direct" "$(tx direct)" submitted_for_settlement
test "$(row "$direct")" = "APPROVED|PAYMENT_CONFIRMED|$(tx direct)"
stub settles | jq -e --arg id "$(tx direct)" 'index($id) == null' > /dev/null

step "Pay again after approval" "The owner approves between the lost sale and the second payment; paying again captures the one sale and confirms the payment."
approved=$(book 6 true)
lose "$approved" approved
api --as $admin PUT "/api/bookings/$approved/approve" > /dev/null
pay 200 "$approved" "stub-tx-$(tx approved-again)" > /dev/null
holds "$approved" "$(tx approved)" submitted_for_settlement
test "$(row "$approved")" = "APPROVED|PAYMENT_CONFIRMED|$(tx approved)"

step "Capture refused" "Braintree refuses to capture the sale taken over; checkout answers 502, voids it and leaves the booking unpaid."
refused=$(book 9 true)
pay 500 "$refused" stub-lost-stub-tx-stubfail > /dev/null
api --as $admin PUT "/api/bookings/$refused/approve" > /dev/null
pay 502 "$refused" "stub-tx-$(tx refused-again)" > /dev/null
holds "$refused" stubfail authorized
test "$(row "$refused")" = "APPROVED|PAYMENT_PENDING|"
stub voids | jq -e 'index("stubfail") != null' > /dev/null

step "Still processing" "Braintree is still processing the lost sale; paying again answers 503, and Braintree gets no second sale."
processing=$(book 12 true)
lose "$processing" processing lost-processing
pay 503 "$processing" "stub-tx-$(tx processing-again)" > "$EVIDENCE/still-processing.json"
holds "$processing" "$(tx processing)" authorizing
test "$(row "$processing")" = "APPROVAL_PENDING|PAYMENT_PENDING|"

step "Sales that do not count" "A sale that was voided, refunded, for another amount, or older than the booking does not pay for it: each booking is charged for real."
sells_again() {
  pay 200 "$1" "stub-tx-$(tx "$2-again")" > /dev/null
  held "$1" | tee "$EVIDENCE/braintree-$2.json" | jq -e --arg a "$(tx "$2")" --arg b "$(tx "$2-again")" 'map(.[0]) == [$a, $b]' > /dev/null
  test "$(row "$1")" = "APPROVAL_PENDING|PAYMENT_PENDING|$(tx "$2-again")"
}
voided=$(book 15 true)
lose "$voided" voided
stub "merchants/any/transactions/$(tx voided)/void" -X PUT > /dev/null
sells_again "$voided" voided
refunded=$(book 18 true)
lose "$refunded" refunded
stub "refund/$(tx refunded)" -X POST > /dev/null
sells_again "$refunded" refunded
amount=$(book 21 true)
lose "$amount" amount
db "update skp_booking set total = total + 1 where id = $amount" > /dev/null
sells_again "$amount" amount
older=$(book 24 true)
lose "$older" older
db "update skp_booking set inserted_at = inserted_at + interval '3 days' where id = $older" > /dev/null
sells_again "$older" older

step "End after a lost reply" "The customer loses the reply and does not pay again. Canceling, rejecting and 24 hours without an answer (moved back in the database) each release the hold. An approved booking that was charged gives the whole charge back when the customer cancels."
ended() { test "$(row "$1")" = "CANCELED|PAYMENT_PENDING|$2"; }
quit=$(book 27 true)
lose "$quit" quit
api --as $customer PUT "/api/bookings/$quit/cancel" > /dev/null
holds "$quit" "$(tx quit)" voided
ended "$quit" "$(tx quit)"
denied=$(book 30 true)
lose "$denied" denied
api --as $admin PUT "/api/bookings/$denied/reject" > /dev/null
holds "$denied" "$(tx denied)" voided
silent=$(book 33 true)
lose "$silent" silent
db "update skp_booking set inserted_at = inserted_at - interval '25 hours' where id = $silent" > /dev/null
wait_for 10 ended "$silent" "$(tx silent)"
holds "$silent" "$(tx silent)" voided
charged=$(book 36 true)
api --as $admin PUT "/api/bookings/$charged/approve" > /dev/null
lose "$charged" charged
holds "$charged" "$(tx charged)" submitted_for_settlement
api --as $customer PUT "/api/bookings/$charged/cancel" > /dev/null
test "$(row "$charged")" = "CANCELED|PAYMENT_CONFIRMED|$(tx charged)"
given_back() { db "select refund_amount = total and refunded_at is not null from skp_booking where id = $1" | grep -qx t; }
wait_for 20 given_back "$charged"
holds "$charged" "$(tx charged)" voided
