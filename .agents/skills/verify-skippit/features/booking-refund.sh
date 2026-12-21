# A paid booking that is canceled or rejected gives the customer their money back: all of it when the host or an admin ends it, and what the cancellation policy says when the customer does.
# shares: marketplace: reads the site-wide pricing and payment settings
# touches: src/main/java/com/skippit/booking/BookingService.java src/main/java/com/skippit/booking/BookingRefunder.java src/main/java/com/skippit/booking/Booking.java src/main/java/com/skippit/booking/Cancellation.java src/main/java/com/skippit/booking/CancellationResponse.java src/main/java/com/skippit/booking/BookingRepository.java src/main/java/com/skippit/booking/BookingDetailsResponse.java src/main/java/com/skippit/booking/AdminBookingResponse.java src/main/java/com/skippit/payment/BraintreePaymentGateway.java src/main/java/com/skippit/email/EmailFacade.java src/main/resources/db/migration/V21__booking_refunds.sql local-stack/stubs/braintree/server.py
# covers: job BookingRefunder.refundBookings, PUT /api/bookings/{bookingId}/cancel, PUT /api/bookings/{bookingId}/reject, GET /api/bookings/{bookingId}, GET /api/admin/bookings
# expects: a paid booking's details say what the customer would get back today: everything up to and on the full refund date, half up to and on the partial refund date, nothing after it (Cancellation.java: refund; Booking.java: customerRefund; BookingDetailsResponse.java: from) -> Amount shown
# expects: a new booking stores the partial refund percent of the settings and shows it with its policy (BookingService.java: cancellation; CancellationResponse.java: from) -> Amount shown
# expects: a customer who cancels in time gets everything back: the sale is voided at Braintree while it is not settled, the booking says what was refunded and when, and the customer gets one email (BookingService.java: cancel, refund; BookingRefunder.java: refundBookings; BraintreePaymentGateway.java: refundOnce; EmailFacade.java: sendBookingRefunded) -> Full refund
# expects: a partial refund waits until Braintree has settled the sale, and is then sent once (BraintreePaymentGateway.java: refundOnce; BookingRepository.java: findAwaitingRefundIds) -> Partial refund
# expects: a customer who cancels after the partial refund date gets nothing back and Braintree is not asked for anything (BookingService.java: cancel) -> No refund
# expects: the host who cancels, and an admin who rejects, give everything back even after the refund dates (BookingService.java: reject, cancel, returnWholePayment) -> Host and admin
# expects: the host cannot cancel a paid trip that has ended (409) (BookingService.java: cancel; Booking.java: isPaidAndEnded) -> Host and admin
# expects: the admin's list says what was refunded and when (AdminBookingResponse.java: from) -> Host and admin
# expects: a sale Braintree has already refunded, as when its reply was lost, is not refunded again, and after a smaller earlier refund only the rest is sent (BraintreePaymentGateway.java: refundOnce, refundedAmount) -> Refunded before
# expects: a refund Braintree refuses stays due and is tried again, and holds up no other refund (BookingRefunder.java: refundBookings; BraintreePaymentGateway.java: succeed) -> Refused refund

p=vbr-$$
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
policy() { db "update skp_booking set full_refund_date = '$(day "$2")', partial_refund_date = '$(day "$3")' where id = $1" > /dev/null; }
details() { api --as $ca GET "/api/bookings/$1"; }
stub() { curl -sf "localhost:$BRAINTREE_STUB_PORT/$1" "${@:2}"; }
refunds_of() { stub refunds | jq -c --arg id "$1" '[.[] | select(.id == $id) | .amount]'; }
voids_of() { stub voids | jq -c --arg id "$1" '[.[] | select(. == $id)] | length'; }
refunded() { test -n "$(db "select refunded_at from skp_booking where id = $1 and refunded_at is not null")"; }
refund_row() { db "select book_status, payment_status, refund_amount, refunded_at is not null from skp_booking where id = $1"; }

step "Amount shown" "The details of a paid booking show what canceling gives back today: 545.60 on the full refund date, 272.80 the day after and on the partial refund date, 0 the day after that."
full=$(paid 01 03 "$(tx full)")
details "$full" | jq -e '.offer.total == 54560 and (.actions | index("CANCEL") != null) and .cancellationRefund == 54560 and .cancellation.partialRefundPercent == 50 and .refundAmount == null' > /dev/null
for dates in "+0 +30 54560" "-1 +30 27280" "-30 +0 27280" "-30 -1 0"; do
  read -r full_date partial_date amount <<< "$dates"
  policy "$full" "$full_date" "$partial_date"
  details "$full" | tee -a "$EVIDENCE/amount-shown.jsonl" | jq -e --argjson a "$amount" '(.actions | index("CANCEL") != null) and .cancellationRefund == $a' > /dev/null
done

step "Full refund" "The customer cancels in time; the unsettled sale is voided, the booking says 545.60 was refunded and the customer gets one email about it."
policy "$full" +10 +20
api --as $ca PUT "/api/bookings/$full/cancel" > /dev/null
wait_for 20 refunded "$full"
test "$(refund_row "$full")" = "CANCELED|PAYMENT_CONFIRMED|54560|t"
test "$(voids_of "$(tx full)")" = 1
test "$(refunds_of "$(tx full)")" = "[]"
details "$full" | tee "$EVIDENCE/full-refund.json" | jq -e '(.actions | index("CANCEL") == null) and .cancellationRefund == null and .refundAmount == 54560 and .refundedAt != null' > /dev/null
mail $ca@example.test "Your refund is on its way" > "$EVIDENCE/mail-refund.json"
jq -e '.HTML | contains("We refunded €545.60 for your booking from 2027-06-01 to 2027-06-03.")' "$EVIDENCE/mail-refund.json" > /dev/null

step "Partial refund" "The customer cancels a day too late for a full refund; 272.80 is due but waits while the sale is unsettled, and Braintree is asked for it once when it settles."
half=$(paid 04 06 "$(tx half)")
other=$(paid 07 09 "$(tx other)")
policy "$half" -1 +5
api --as $ca PUT "/api/bookings/$half/cancel" > /dev/null
api --as $own PUT "/api/bookings/$other/cancel" > /dev/null
wait_for 20 refunded "$other"
test "$(refund_row "$half")" = "CANCELED|PAYMENT_CONFIRMED|27280|f"
test "$(refunds_of "$(tx half)") $(voids_of "$(tx half)")" = "[] 0"
stub "settled/$(tx half)" -X POST > /dev/null
wait_for 20 refunded "$half"
refunds_of "$(tx half)" | tee "$EVIDENCE/partial-refund.json" | grep -qx '\["272.80"\]'
test "$(voids_of "$(tx half)")" = 0

step "No refund" "The customer cancels after the partial refund date; the refund is 0 and Braintree gets no refund and no void."
none=$(paid 10 12 "$(tx none)")
stub "settled/$(tx none)" -X POST > /dev/null
policy "$none" -30 -1
api --as $ca PUT "/api/bookings/$none/cancel" > /dev/null
test "$(refund_row "$none")" = "CANCELED|PAYMENT_CONFIRMED|0|f"
details "$none" | jq -e '.refundAmount == 0 and .refundedAt == null' > /dev/null

step "Host and admin" "A host who cancels a trip that ended yesterday gets 409. After both refund dates the host cancels one that ends today and an admin rejects another, set back to pending; both give all 545.60 back, and the admin's list says so."
host=$(paid 13 15 "$(tx host)")
admin=$(paid 16 18 "$(tx admin)")
db "update skp_booking set book_status = 'APPROVAL_PENDING' where id = $admin" > /dev/null
for name in host admin; do
  stub "settled/$(tx $name)" -X POST > /dev/null
  policy "${!name}" -30 -1
done
dates() { db "update skp_booking set date_from = '$(day -5)', date_to = '$(day "$1")' where id = $host" > /dev/null; }
dates -1
api --as $own --expect 409 PUT "/api/bookings/$host/cancel" > /dev/null
dates +0
api --as $own PUT "/api/bookings/$host/cancel" > /dev/null
api --as $adm PUT "/api/bookings/$admin/reject" > /dev/null
for name in host admin; do
  wait_for 20 refunded "${!name}"
  test "$(refunds_of "$(tx $name)")" = '["545.60"]'
done
test "$(refund_row "$host") $(refund_row "$admin")" = "CANCELED|PAYMENT_CONFIRMED|54560|t REJECTED|PAYMENT_CONFIRMED|54560|t"
test "$(refunds_of "$(tx none)") $(voids_of "$(tx none)")" = "[] 0"
api --as $adm GET /api/admin/bookings | jq -c --argjson a "$host" --argjson b "$full" '[.[] | select(.id == $a or .id == $b) | {id, refundAmount, refundedAt}]' | tee "$EVIDENCE/admin-list.json" | jq -e 'length == 2 and all(.[]; .refundAmount == 54560 and .refundedAt != null)' > /dev/null

step "Refunded before" "Braintree already refunded the sale of a booking that is then canceled; the booking counts as refunded and Braintree is not asked again. After an earlier refund of 10.00 it is asked for the other 535.60."
before=$(paid 19 21 "$(tx before)")
goodwill=$(paid 28 30 "$(tx goodwill)")
stub "settled/$(tx before)" -X POST > /dev/null
stub "settled/$(tx goodwill)" -X POST > /dev/null
stub "refund/$(tx before)" -X POST > /dev/null
stub "refund/$(tx goodwill)" -d '<amount>10.00</amount>' > /dev/null
api --as $own PUT "/api/bookings/$before/cancel" > /dev/null
api --as $own PUT "/api/bookings/$goodwill/cancel" > /dev/null
wait_for 20 refunded "$before"
wait_for 20 refunded "$goodwill"
test "$(refunds_of "$(tx goodwill)")" = '["535.60"]'
test "$(refunds_of "$(tx before)")" = "[]"

step "Refused refund" "Braintree refuses one refund; it stays due and is asked for again, while a later one goes through."
refused=$(paid 22 24 "stubfail-$p")
later=$(paid 25 27 "$(tx later)")
stub "settled/stubfail-$p" -X POST > /dev/null
api --as $own PUT "/api/bookings/$refused/cancel" > /dev/null
api --as $own PUT "/api/bookings/$later/cancel" > /dev/null
wait_for 20 refunded "$later"
asked_twice() { test "$(refunds_of "stubfail-$p" | jq length)" -ge 2; }
wait_for 20 asked_twice
test "$(refund_row "$refused")" = "CANCELED|PAYMENT_CONFIRMED|54560|f"
