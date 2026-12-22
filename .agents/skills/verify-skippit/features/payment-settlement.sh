# A card payment the bank refuses after checkout stops counting as paid: the admins hear of it, and an owner's payout is due only once the payment is settled.
# shares: marketplace: reads the site-wide payout delay and payment settings
# touches: src/main/java/com/skippit/booking/PaymentSettlementChecker.java src/main/java/com/skippit/booking/BookingService.java src/main/java/com/skippit/booking/BookingRepository.java src/main/java/com/skippit/booking/Booking.java src/main/java/com/skippit/booking/PaymentStatus.java src/main/java/com/skippit/booking/AdminBookingResponse.java src/main/java/com/skippit/payment/BraintreePaymentGateway.java src/main/java/com/skippit/payment/PaymentState.java src/main/java/com/skippit/payment/PayoutService.java src/main/java/com/skippit/email/EmailFacade.java src/main/resources/db/migration/V36__payment_settlement.sql local-stack/stubs/braintree/server.py
# covers: job PaymentSettlementChecker.checkSettlements
# expects: a payment refused at settlement makes its booking unpaid, for the admin and the customer, and one Braintree does not know holds up no other check (PaymentSettlementChecker.java: checkSettlements; BookingService.java: checkSettlement, failPayment; BookingRepository.java: findUnsettledPaymentIds; BraintreePaymentGateway.java: state) -> Declined
# expects: the owner's payout for it is no longer listed and cannot be marked as paid (409) (PayoutService.java: findAll, markPaid; Booking.java: ownerShare) -> Declined
# expects: every admin gets one email that names the booking and its dates (EmailFacade.java: sendBookingPaymentFailed) -> Declined
# expects: canceling a booking whose payment failed refunds nothing (BookingService.java: returnPayment) -> Cancel after decline
# expects: a payout whose day has come is not due, and cannot be marked as paid (409), until the payment is settled (PayoutService.java: isDue; Booking.java: awaitsSettlement) -> Settled
# expects: both bookings of one payment fail together, with one email that names both (BookingService.java: checkSettlement; BookingRepository.java: lockByPayment) -> Shared payment
# expects: a partial refund waits for the settlement, and one of a payment that fails is dropped without telling the customer of a refund (Booking.java: awaitsRefund; BookingService.java: failPayment) -> Refund of a failed payment
# expects: a trip side canceled for its whole price waits for the settlement of the payment it shares; when that fails, both sides fail and the customer hears of no refund (Booking.java: awaitsSettlement, paymentSides) -> One side of a shared payment canceled
# expects: a booking canceled for its whole price whose payment turns out refused fails too, and the customer hears of no refund (BookingService.java: refund, failPayment; BraintreePaymentGateway.java: wasRefused) -> Full refund of a failed payment
# expects: a sale voided to refund the whole price does not count as a failed payment (Booking.java: awaitsSettlement; BookingRepository.java: findUnsettledPaymentIds) -> Voided by a refund

p=vps-$$
own=$p-own ca=$p-ca adm=$p-adm
sid=""

cleanup() {
  convs=$(db "select conversation_fk from skp_booking where product_fk = ${sid:-0} and conversation_fk is not null" || true)
  [[ -z "$sid" ]] || search-product --delete "$sid" || true
  for c in $convs; do conversation --delete "$c" || true; done
  search-product --delete-geo "$p" || true
}

account $own business > /dev/null
account $ca user > /dev/null
account $adm admin > /dev/null
sid=$(search-product skipper $own --region $p-reg --location $p-loc --days 2027-06-01..2027-06-30:20000 --instant)
loc=$(place ref $p-loc)
today=$(TZ=Europe/Athens date +%F)
day() { date -d "$today $1 days" +%F; }
tx() { echo "$p-$1"; }
paid() {
  local id
  id=$(api --as $ca --expect 201 --json "$(jq -nc --argjson p "$sid" --arg f "2027-06-$1" --arg t "2027-06-$2" --arg d "$loc" '{product: $p, from: $f, to: $t, guests: 2, departure: $d}')" POST /api/bookings | jq -er .bookingId)
  api --as $ca POST "/api/payments/braintree/checkout?bookingId=$id&nonce=stub-tx-$3" > /dev/null
  echo "$id"
}
ended() { db "update skp_booking set date_from = '$(day "$2")', date_to = '$(day "$3")' where id = $1" > /dev/null; }
policy() { db "update skp_booking set full_refund_date = '$(day "$2")', partial_refund_date = '$(day "$3")' where id = $1" > /dev/null; }
stub() { curl -sf "localhost:$BRAINTREE_STUB_PORT/$1" "${@:2}"; }
has_status() { test "$(db "select payment_status from skp_booking where id = $1")" = "$2"; }
payout() { api --as $adm GET /api/admin/payouts | jq -c --argjson b "$1" '[.[] | select(.bookingId == $b) | {bookingId, amount, due, dueDate}]'; }
pay() { api --as $adm --expect "$2" --json '{"amount":40000}' PUT "/api/admin/payouts/$1" > /dev/null; }
details() { api --as $ca GET "/api/bookings/$1"; }
emails() { curl -fsS -G "$SKIPPIT_MAIL_UI_URL/api/v1/search" --data-urlencode "query=to:\"$1@example.test\" subject:\"$2\"" | jq .messages_count; }

step "Declined" "A booking is paid and its trip has ended; the bank then refuses the payment at settlement. The admin and the customer see it as failed, the payout is gone, marking it as paid answers 409, and the admin gets an email that names the booking. A payment Braintree does not know stays as it is and holds up no other."
unknown=$(paid 28 30 "$(tx unknown)")
db "update skp_booking set braintree_id = '$(tx absent)' where id = $unknown" > /dev/null
declined=$(paid 01 03 "$(tx declined)")
ended "$declined" -5 -3
stub "declined/$(tx declined)" -X POST > /dev/null
wait_for 20 has_status "$declined" PAYMENT_FAILED
has_status "$unknown" PAYMENT_CONFIRMED
api --as $adm GET /api/admin/bookings | jq -c --argjson b "$declined" '.[] | select(.id == $b) | {id, bookStatus, paymentStatus}' | tee "$EVIDENCE/declined-booking.json" | jq -e '.bookStatus == "APPROVED" and .paymentStatus == "PAYMENT_FAILED"' > /dev/null
details "$declined" | jq -e '.paymentStatus == "PAYMENT_FAILED" and (.actions | index("PAY") == null)' > /dev/null
payout "$declined" | tee "$EVIDENCE/declined-payout.json" | jq -e '. == []' > /dev/null
pay "$declined" 409
mail $adm@example.test "A booking's payment failed" > "$EVIDENCE/mail-declined.json"
jq -e --arg b "$declined" --arg from "$(day -5)" --arg to "$(day -3)" '.HTML | contains($b) and contains($from) and contains($to)' "$EVIDENCE/mail-declined.json" > /dev/null

step "Cancel after decline" "The admin cancels the booking whose payment failed; nothing is refunded or voided."
api --as $adm PUT "/api/bookings/$declined/cancel" > /dev/null
test "$(db "select book_status, payment_status, refund_amount is null from skp_booking where id = $declined")" = "CANCELED|PAYMENT_FAILED|t"
stub refunds | jq -e --arg id "$(tx declined)" 'all(.[]; .id != $id)' > /dev/null
stub voids | jq -e --arg id "$(tx declined)" 'index($id) == null' > /dev/null

step "Settled" "A trip ended and its payment is not settled yet: the payout is listed but not due, and marking it as paid answers 409. Once Braintree settles the payment, it is due and can be marked."
settled=$(paid 04 06 "$(tx settled)")
ended "$settled" -9 -7
payout "$settled" | tee "$EVIDENCE/unsettled-payout.json" | jq -e '.[0].due == false and .[0].amount == 40000' > /dev/null
pay "$settled" 409
stub "settled/$(tx settled)" -X POST > /dev/null
is_due() { payout "$settled" | jq -e '.[0].due' > /dev/null; }
wait_for 20 is_due
payout "$settled" > "$EVIDENCE/settled-payout.json"
has_status "$settled" PAYMENT_CONFIRMED
pay "$settled" 200

step "Shared payment" "Two bookings are paid with one payment, which the bank refuses; both fail, and the admin gets one email that names both."
yacht=$(paid 07 09 "$(tx shared)")
skipper=$(paid 10 12 "$(tx other)")
db "update skp_booking set braintree_id = '$(tx shared)' where id = $skipper" > /dev/null
before=$(emails $adm "payment failed")
stub "declined/$(tx shared)" -X POST > /dev/null
wait_for 20 has_status "$yacht" PAYMENT_FAILED
has_status "$skipper" PAYMENT_FAILED
names_both() { mail $adm@example.test "A booking's payment failed" | tee "$EVIDENCE/mail-shared.json" | jq -e --arg a "$yacht" --arg b "$skipper" '.HTML | contains($a + ", " + $b)' > /dev/null; }
wait_for 20 names_both
test "$(emails $adm "payment failed")" = $((before + 1))

step "Refund of a failed payment" "The customer cancels for half the money back and the bank then refuses the payment; the refund is dropped, Braintree is asked for none and the customer hears of none. Another half refund goes out once its payment is settled."
half=$(paid 13 15 "$(tx half)")
control=$(paid 16 18 "$(tx control)")
for id in $half $control; do
  policy "$id" -1 +5
  api --as $ca PUT "/api/bookings/$id/cancel" > /dev/null
done
details "$half" | jq -e '.refundAmount == 27280 and .refundedAt == null' > /dev/null
stub "declined/$(tx half)" -X POST > /dev/null
wait_for 20 has_status "$half" PAYMENT_FAILED
stub "settled/$(tx control)" -X POST > /dev/null
refunded() { test -n "$(db "select refunded_at from skp_booking where id = $1 and refunded_at is not null")"; }
wait_for 20 refunded "$control"
mail $ca@example.test "Your refund is on its way" > /dev/null
test "$(emails $ca "Your refund is on its way")" = 1
test "$(db "select refund_amount is null and refunded_at is null from skp_booking where id = $half")" = t
stub refunds | jq -c --arg p "$p" '[.[] | select(.id | startswith($p))]' | tee "$EVIDENCE/refunds.json" | jq -e --arg id "$(tx control)" '. == [{id: $id, amount: "272.80"}]' > /dev/null

failure_names() { mail $adm@example.test "A booking's payment failed" | jq -e --arg ids "$1" '.HTML | contains("booking " + $ids + " (")' > /dev/null; }
states() { db "select string_agg(book_status || '|' || payment_status || '|' || coalesce(refund_amount::text, '') || '|' || (refunded_at is not null), ' ' order by id) from skp_booking where id in ($1)"; }

step "One side of a shared payment canceled" "The yacht and the skipper of a trip share one payment and the host cancels one side for its whole price: Braintree gets no void and no refund while the payment is unsettled. The bank then refuses it; both sides fail, the admin gets one email that names both and the customer hears of no refund."
told=$(emails $ca "Your refund is on its way")
kept=$(paid 04 06 "$(tx trip)")
canceled=$(paid 13 15 "$(tx side)")
db "update skp_booking set braintree_id = '$(tx trip)' where id = $canceled; update skp_booking set companion_fk = $canceled where id = $kept; update skp_booking set companion_fk = $kept where id = $canceled" > /dev/null
api --as $own PUT "/api/bookings/$canceled/cancel" > /dev/null
probe=$(paid 01 03 "$(tx probe)")
api --as $own PUT "/api/bookings/$probe/cancel" > /dev/null
wait_for 20 refunded "$probe"
told_once() { test "$(emails $ca "Your refund is on its way")" = $((told + 1)); }
wait_for 20 told_once
test "$(states "$kept, $canceled")" = "APPROVED|PAYMENT_CONFIRMED||false CANCELED|PAYMENT_CONFIRMED|54560|false"
stub "declined/$(tx trip)" -X POST > /dev/null
wait_for 20 has_status "$canceled" PAYMENT_FAILED
states "$kept, $canceled" | tee "$EVIDENCE/trip-side.txt" | grep -qxF "APPROVED|PAYMENT_FAILED||false CANCELED|PAYMENT_FAILED||false"
wait_for 20 failure_names "$kept, $canceled"
{ stub voids; stub refunds | jq -c 'map(.id)'; } | jq -es --arg id "$(tx trip)" 'all(.[]; index($id) == null)' > /dev/null
told_once

step "Full refund of a failed payment" "The host cancels a booking for its whole price, but Braintree does not take the void; the bank then refuses the payment. The booking fails, the admin hears of it and the customer hears of no refund."
refused=$(paid 16 18 "stubfail-$p")
api --as $own PUT "/api/bookings/$refused/cancel" > /dev/null
tried_void() { stub voids | jq -e --arg id "stubfail-$p" 'index($id) != null' > /dev/null; }
wait_for 20 tried_void
stub "declined/stubfail-$p" -X POST > /dev/null
wait_for 20 failure_names "$refused"
states "$refused" | tee "$EVIDENCE/full-refund-failed.txt" | grep -qxF "CANCELED|PAYMENT_FAILED||false"
told_once

step "Voided by a refund" "The customer cancels for all the money back, which voids the sale; the booking keeps its refund and does not turn into a failed payment, also after a later payment failed."
whole=$(paid 19 21 "$(tx whole)")
policy "$whole" +10 +20
api --as $ca PUT "/api/bookings/$whole/cancel" > /dev/null
wait_for 20 refunded "$whole"
later=$(paid 22 24 "$(tx later)")
stub "declined/$(tx later)" -X POST > /dev/null
wait_for 20 has_status "$later" PAYMENT_FAILED
test "$(db "select payment_status, refund_amount from skp_booking where id = $whole")" = "PAYMENT_CONFIRMED|54560"
stub voids | jq -e --arg id "$(tx whole)" 'index($id) != null' > /dev/null
