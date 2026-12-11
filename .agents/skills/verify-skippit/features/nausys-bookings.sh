# When an admin approves a request for a Nausys yacht, Skippit holds it at Nausys, charges the customer and books it there.
# touches: src/main/java/com/skippit/payment/CheckoutService.java src/main/java/com/skippit/nausys/NausysBookingService.java src/main/java/com/skippit/nausys/NausysReservationService.java src/main/java/com/skippit/nausys/NausysReservation.java src/main/java/com/skippit/nausys/NausysClient.java src/main/java/com/skippit/booking/BookingService.java src/main/java/com/skippit/booking/AdminBookingsRest.java src/main/java/com/skippit/booking/AdminBookingResponse.java src/main/resources/db/migration/V24__nausys_reservations.sql local-stack/stubs/nausys/server.py
# covers: PUT /api/bookings/{bookingId}/approve, PUT /api/bookings/{bookingId}/reject, PUT /api/bookings/{bookingId}/cancel, POST /api/admin/bookings/{bookingId}/nausys-booking, GET /api/admin/bookings
# expects: approving a paid request holds the yacht, charges the card and books it at Nausys under the customer's name and dates (BookingService.java: approve, holdYachtAndCapturePayment; NausysBookingService.java: hold, confirm) -> Approve a paid request
# expects: the admin's list says that approving books at Nausys and shows what Nausys holds (AdminBookingResponse.java: from) -> Approve a paid request
# expects: a yacht Nausys refuses answers 424: the booking stays pending and the card is not charged (NausysBookingService.java: hold, request) -> Refused by Nausys
# expects: a Nausys price above what the customer pays for the yacht is refused (NausysBookingService.java: refuseIfDifferent) -> Refused by Nausys
# expects: a card that cannot be charged releases the option at Nausys (BookingService.java: holdYachtAndCapturePayment, releaseYacht) -> Card refused
# expects: approving an unpaid request only holds the yacht, and canceling it releases the option (BookingService.java: approve, changeStatus; NausysBookingService.java: release) -> Unpaid request
# expects: a customer who pays after the approval turns the option into a reservation (BookingService.java: confirmYachtIfPaid, confirmYacht) -> Paid after approval
# expects: when the last step fails, the booking stays approved and paid with its option, and an admin books it again by hand (BookingService.java: bookAtNausys) -> Book again
# expects: a booking whose answer was lost is not booked twice (NausysBookingService.java: findHeld) -> Book again
# expects: an option whose answer was lost is found again: booked on the next approval, or released (NausysBookingService.java: hold, findHeld, release) -> Lost option
# expects: when the option lapsed, a customer who pays gets a new one first, and is not charged when Nausys refuses it (CheckoutService.java: checkout, pay; NausysBookingService.java: holdAgain, findHeld) -> Lapsed option
# expects: a payment whose answer was lost is recorded on the next try, even when Nausys no longer holds the yacht (CheckoutService.java: checkout, pay) -> Lost payment
# expects: only an admin books at Nausys, and only an approved and paid booking of a Nausys yacht (AdminBookingsRest.java: bookAtNausys; BookingService.java: bookAtNausys) -> Refuse others
# expects: with the setting off nothing is sent to Nausys (NausysBookingService.java: books) -> not driven: the setting is read once at startup, and the run has it on for its other steps
# shares: nausys-data: the stub's reservations and switches, and the days of its yachts

p=verify-nausys-book-$$
adm=$p-adm cust=$p-cust own=$p-own
stub="http://localhost:$NAUSYS_STUB_PORT"
other=""
post_stub() { curl -fsS -X POST "$stub/stub/$1" --data "${2:-}" > /dev/null; }

cleanup() {
  post_stub reset || true
  api --as $adm POST /api/admin/nausys/sync/reservations > /dev/null || true
  db "delete from skp_nausys_reservation where booking_id in (select b.id from skp_booking b join skp_user u on u.id = b.user_fk where u.email = '$cust@example.test'); delete from skp_booking where user_fk = (select id from skp_user where email = '$cust@example.test')" > /dev/null || true
  [[ -z "$other" ]] || search-product --delete "$other" || true
}

account $adm admin > /dev/null
account $cust user > /dev/null
breeze=$(db "select id from skp_product where external_source = 'NAUSYS' and external_source_id = '4001'")
test -n "$breeze"
post_stub reset
api --as $adm POST /api/admin/nausys/sync/reservations > /dev/null

book() { api --as $cust --expect 201 --json "$(jq -nc --argjson p "$breeze" --arg f "$1" --arg t "$2" '{product: $p, from: $f, to: $t, guests: 4}')" POST /api/bookings | jq -er .bookingId; }
pay() { api --as $cust POST "/api/payments/braintree/checkout?bookingId=$1&nonce=stub-tx-${2:-nb-$$-$1}" > /dev/null; }
approve() { api --as $adm "${@:2}" PUT "/api/bookings/$1/approve"; }
row() { api --as $adm GET /api/admin/bookings | jq -ec --argjson id "$1" '.[] | select(.id == $id)'; }
stored() { db "select book_status, payment_status from skp_booking where id = $1"; }
at_nausys() { curl -fsS "$stub/stub/reservations" | jq -c --arg from "$1" '[.[] | select(.from == $from) | .reservationStatus]'; }
settled() { curl -sf "localhost:$BRAINTREE_STUB_PORT/settles" | jq -e --arg id "nb-$$-$1" 'index($id) != null' > /dev/null; }

step "Approve a paid request" "The customer gives a card for 5-7 June and the admin approves. Nausys holds a reservation in the customer's name for those days, the card is charged, and the admin's list shows the reservation."
a=$(book 2027-06-05 2027-06-07)
pay "$a"
row "$a" | jq -e '.booksAtNausys == true and (has("nausysReservation") | not)' > /dev/null
approve "$a" > /dev/null
test "$(stored "$a")" = "APPROVED|PAYMENT_CONFIRMED"
settled "$a"
curl -fsS "$stub/stub/reservations" > "$EVIDENCE/at-nausys.json"
name=$(db "select d.first_name || '|' || d.last_name from skp_user u join skp_user_details d on d.id = u.user_details_fk where u.email = '$cust@example.test'")
jq -e --arg name "$name" --arg email "$cust@example.test" 'length == 1 and (.[0] | .yachtId == 4001 and .from == "05.06.2027" and .to == "07.06.2027" and .reservationStatus == "RESERVATION"
  and (.client.name + "|" + .client.surname) == $name and .client.email == $email)' "$EVIDENCE/at-nausys.json" > /dev/null
row "$a" > "$EVIDENCE/admin-row.json"
jq -e --argjson id "$(jq '.[0].id' "$EVIDENCE/at-nausys.json")" '.nausysReservation.id == $id and .nausysReservation.status == "RESERVATION"' "$EVIDENCE/admin-row.json" > /dev/null

step "Refused by Nausys" "Nausys refuses the option, then asks more than the customer pays: both approvals answer 424, the request stays pending, its card is not charged, and nothing is held."
b=$(book 2027-06-07 2027-06-09)
pay "$b"
post_stub fail/booking/v6/createOption
approve "$b" --expect 424 > "$EVIDENCE/refused.json"
post_stub pass/booking/v6/createOption
post_stub price/400.01
approve "$b" --expect 424 > /dev/null
test "$(stored "$b")" = "APPROVAL_PENDING|PAYMENT_PENDING"
if settled "$b"; then echo "the card was charged" >&2; exit 1; fi
test "$(at_nausys 07.06.2027)" = '["INFO","INFO"]'
post_stub price/400.00
approve "$b" > /dev/null
test "$(at_nausys 07.06.2027)" = '["INFO","INFO","RESERVATION"]'

step "Card refused" "The card of the next request cannot be charged: the approval answers 502, the request stays pending, and the option at Nausys is released."
c=$(book 2027-06-09 2027-06-11)
pay "$c" stubfail
approve "$c" --expect 502 > /dev/null
test "$(stored "$c")" = "APPROVAL_PENDING|PAYMENT_PENDING"
test "$(at_nausys 09.06.2027)" = '["STORNO"]'

step "Unpaid request" "The admin approves a request without a card: Nausys only holds an option. The customer cancels and the option is released."
d=$(book 2027-06-11 2027-06-13)
approve "$d" > /dev/null
test "$(at_nausys 11.06.2027)" = '["OPTION"]'
row "$d" | tee "$EVIDENCE/option-row.json" | jq -e '.nausysReservation.status == "OPTION" and .nausysReservation.optionTill == "01.06.2027 23:59"' > /dev/null
api --as $cust PUT /api/bookings/$d/cancel > /dev/null
test "$(at_nausys 11.06.2027)" = '["STORNO"]'

step "Paid after approval" "The admin approves a request without a card, so Nausys holds an option. The customer pays and the option becomes a reservation."
l=$(book 2027-06-23 2027-06-25)
approve "$l" > /dev/null
test "$(at_nausys 23.06.2027)" = '["OPTION"]'
pay "$l"
test "$(stored "$l")" = "APPROVED|PAYMENT_CONFIRMED"
test "$(at_nausys 23.06.2027)" = '["RESERVATION"]'

step "Lost option" "Nausys makes the option but its answer is lost, so the approval answers 424. Approving again finds that option and books it. The option of another such request is released when the admin rejects it."
post_stub drop/booking/v6/createOption
j=$(book 2027-06-19 2027-06-21)
pay "$j"
approve "$j" --expect 424 > /dev/null
k=$(book 2027-06-21 2027-06-23)
approve "$k" --expect 424 > /dev/null
test "$(at_nausys 21.06.2027)" = '["OPTION"]'
post_stub pass/booking/v6/createOption
approve "$j" > /dev/null
test "$(at_nausys 19.06.2027)" = '["RESERVATION"]'
api --as $adm PUT /api/bookings/$k/reject > /dev/null
test "$(at_nausys 21.06.2027)" = '["STORNO"]'

step "Book again" "Nausys books the yacht but its answer is lost: the booking is approved and paid and the list shows the option. The admin books again: while Nausys cannot say what it holds, nothing changes; then the list shows the one reservation."
e=$(book 2027-06-13 2027-06-15)
pay "$e"
post_stub drop/booking/v6/createBooking
approve "$e" > /dev/null
test "$(stored "$e")" = "APPROVED|PAYMENT_CONFIRMED"
row "$e" | jq -e '.nausysReservation.status == "OPTION"' > /dev/null
post_stub pass/booking/v6/createBooking
post_stub fail/yachtReservation/v6/reservations
api --as $adm --expect 424 POST /api/admin/bookings/$e/nausys-booking > /dev/null
post_stub pass/yachtReservation/v6/reservations
test "$(at_nausys 13.06.2027)" = '["RESERVATION"]'
api --as $adm POST /api/admin/bookings/$e/nausys-booking > /dev/null
row "$e" | jq -e '.nausysReservation.status == "RESERVATION"' > /dev/null
test "$(at_nausys 13.06.2027)" = '["RESERVATION"]'
f=$(book 2027-06-15 2027-06-17)
pay "$f"
post_stub fail/booking/v6/createBooking
approve "$f" > /dev/null
api --as $adm --expect 424 POST /api/admin/bookings/$f/nausys-booking > /dev/null
test "$(at_nausys 15.06.2027)" = '["OPTION"]'
post_stub pass/booking/v6/createBooking
api --as $adm POST /api/admin/bookings/$f/nausys-booking > /dev/null
test "$(at_nausys 15.06.2027)" = '["RESERVATION"]'

step "Lapsed option" "The option of an approved, unpaid booking lapses at Nausys. While another agency has the yacht, paying answers 424 and charges nothing. Once the yacht is free, paying holds it again and books it."
g=$(book 2027-06-17 2027-06-19)
approve "$g" > /dev/null
post_stub "lapse/$(row "$g" | jq .nausysReservation.id)"
post_stub fail/booking/v6/createOption
api --as $cust --expect 424 POST "/api/payments/braintree/checkout?bookingId=$g&nonce=stub-tx-nb-$$-$g" > /dev/null
test "$(stored "$g")" = "APPROVED|PAYMENT_PENDING"
curl -sf "localhost:$BRAINTREE_STUB_PORT/sales" | jq -e --arg n "stub-tx-nb-$$-$g" 'any(.[]; .nonce == $n) | not' > /dev/null
post_stub pass/booking/v6/createOption
pay "$g"
test "$(stored "$g")" = "APPROVED|PAYMENT_CONFIRMED"
test "$(at_nausys 17.06.2027)" = '["STORNO","INFO","RESERVATION"]'
row "$g" | jq -e '.nausysReservation.status == "RESERVATION"' > /dev/null

step "Refuse others" "The customer may not book at Nausys; a pending request, an unpaid one and a booking of a yacht that is not from Nausys answer 409, and an unknown one 404."
h=$(book 2027-06-21 2027-06-23)
api --as $cust --expect 403 POST /api/admin/bookings/$g/nausys-booking > /dev/null
api --as $adm --expect 409 POST /api/admin/bookings/$h/nausys-booking > /dev/null
approve "$h" > /dev/null
api --as $adm --expect 409 POST /api/admin/bookings/$h/nausys-booking > /dev/null
other=$(search-product yacht $p --days 2027-06-01..2027-06-30:100)
i=$(search-product booking "$other" $cust 2027-06-02 2027-06-03 APPROVED)
api --as $adm --expect 409 POST /api/admin/bookings/$i/nausys-booking > /dev/null
api --as $adm --expect 404 POST /api/admin/bookings/999999999/nausys-booking > /dev/null
row "$i" | jq -e '.booksAtNausys == false' > /dev/null

step "Lost payment" "The customer pays the last booking and the answer is lost, then its option lapses and Nausys refuses a new one. Paying again still records the payment, with no second sale, and the admin books the yacht once it is free."
api --as $cust --expect 500 POST "/api/payments/braintree/checkout?bookingId=$h&nonce=stub-lost-stub-tx-nb-$$-$h" > /dev/null
post_stub "lapse/$(row "$h" | jq .nausysReservation.id)"
post_stub fail/booking/v6/createOption
pay "$h" "nb-$$-again"
test "$(stored "$h")" = "APPROVED|PAYMENT_CONFIRMED"
curl -sf "localhost:$BRAINTREE_STUB_PORT/sales" | jq -e --arg n "stub-tx-nb-$$-again" 'any(.[]; .nonce == $n) | not' > /dev/null
post_stub pass/booking/v6/createOption
api --as $adm POST /api/admin/bookings/$h/nausys-booking > /dev/null
row "$h" | jq -e '.nausysReservation.status == "RESERVATION"' > /dev/null
