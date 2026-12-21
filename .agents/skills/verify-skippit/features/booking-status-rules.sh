# A booking only moves from pending to approved, rejected or canceled, or from approved to canceled, and two requests never hold the same dates.
# shares: marketplace: reads the site-wide pricing and payment settings
# touches: src/main/java/com/skippit/booking/BookingService.java src/main/java/com/skippit/booking/BookStatus.java src/main/java/com/skippit/booking/BookingRepository.java src/main/java/com/skippit/booking/Booking.java src/main/java/com/skippit/product/ProductService.java src/main/java/com/skippit/product/ProductRepository.java src/main/java/com/skippit/payment/CheckoutService.java src/main/java/com/skippit/payment/BraintreePaymentGateway.java src/main/resources/db/migration/V14__booking_overlap_constraint.sql
# covers: POST /api/bookings, PUT /api/bookings/{bookingId}/approve, PUT /api/bookings/{bookingId}/reject, PUT /api/bookings/{bookingId}/cancel, POST /api/payments/braintree/checkout
# expects: a canceled booking cannot be approved, rejected or canceled again (409), so its reopened dates stay with the next customer (BookingService.java: changeStatus, BookStatus.java: canChangeTo) -> Canceled stays canceled
# expects: a rejected booking cannot be approved or canceled (409) (BookingService.java: changeStatus, BookStatus.java: canChangeTo) -> Rejected stays rejected
# expects: an approved booking cannot be rejected or approved again (409), but can still be canceled (BookingService.java: changeStatus, BookStatus.java: canChangeTo) -> Approved booking
# expects: parallel requests for the same dates store one booking and refuse the rest with 404 (BookingService.java: create, ProductService.java: lockForBooking) -> Parallel requests
# expects: a booking may start on the day another one ends, and the database refuses a pending or approved booking that shares a night with another one of the same product (V14__booking_overlap_constraint.sql: skp_booking_no_overlap) -> Database refuses overlaps
# expects: an old booking that overlaps an approved or paid one cannot be approved or paid (409, nothing charged) until the other is canceled (BookingService.java: refuseIfDatesTaken, changeStatus; BookingRepository.java: findOverlappingForUpdate; Booking.java: isApprovedOrPaid; CheckoutService.java: checkout) -> Old double booking
# expects: a parallel approve and reject of one pending booking let only one through, the other gets 409 (BookingService.java: changeStatus, BookingRepository.java: findForUpdateByIdAndHostId) -> Parallel decisions

p=verify-booking-rules
own=$p-own ca=$p-ca cb=$p-cb
sid=""

cleanup() {
  convs=$(db "select conversation_fk from skp_booking where product_fk = ${sid:-0} and conversation_fk is not null" || true)
  [[ -z "$sid" ]] || search-product --delete "$sid" || true
  for c in $convs; do conversation --delete "$c" || true; done
  search-product --delete-geo "$p" || true
}

account $own business > /dev/null
account $ca user > /dev/null
account $cb user > /dev/null
signin $own > /dev/null
signin $ca > /dev/null
signin $cb > /dev/null
sid=$(search-product skipper $own --region $p-reg --location $p-loc --days 2027-06-01..2027-06-30:100)
loc=$(place ref $p-loc)
body() { jq -nc --argjson p "$sid" --arg f "$1" --arg t "$2" --arg d "$loc" '{product: $p, from: $f, to: $t, guests: 2, departure: $d}'; }
book() { api --as "$1" --expect 201 --json "$(body "$2" "$3")" POST /api/bookings | jq -er .bookingId; }
status_of() { db "select book_status from skp_booking where id = $1"; }

step "Canceled stays canceled" "The owner cancels A's booking, B books the reopened dates, and approving, rejecting or canceling A again answers 409 while A stays canceled and B pending."
a=$(book $ca 2027-06-02 2027-06-04)
api --as $own PUT /api/bookings/$a/cancel > /dev/null
b=$(book $cb 2027-06-02 2027-06-04)
api --as $own --expect 409 PUT /api/bookings/$a/approve > "$EVIDENCE/a-approve-409.json"
api --as $own --expect 409 PUT /api/bookings/$a/reject > "$EVIDENCE/a-reject-409.json"
api --as $own --expect 409 PUT /api/bookings/$a/cancel > "$EVIDENCE/a-cancel-409.json"
db "select id, book_status, date_from::date, date_to::date from skp_booking where id in ($a, $b) order by id" > "$EVIDENCE/reopened-dates.txt"
test "$(status_of $a)|$(status_of $b)" = "CANCELED|APPROVAL_PENDING"

step "Approved booking" "The owner approves B; rejecting or approving it again answers 409 and it stays approved, then canceling it works."
api --as $own PUT /api/bookings/$b/approve > /dev/null
api --as $own --expect 409 PUT /api/bookings/$b/reject > "$EVIDENCE/b-reject-409.json"
api --as $own --expect 409 PUT /api/bookings/$b/approve > "$EVIDENCE/b-approve-409.json"
test "$(status_of $b)" = APPROVED
api --as $own PUT /api/bookings/$b/cancel > "$EVIDENCE/b-cancel.json"
jq -e '.bookStatus == "CANCELED"' "$EVIDENCE/b-cancel.json" > /dev/null

step "Rejected stays rejected" "The owner rejects a pending booking; approving or canceling it answers 409 and it stays rejected."
c=$(book $ca 2027-06-10 2027-06-12)
api --as $own PUT /api/bookings/$c/reject > /dev/null
api --as $own --expect 409 PUT /api/bookings/$c/approve > "$EVIDENCE/c-approve-409.json"
api --as $own --expect 409 PUT /api/bookings/$c/cancel > "$EVIDENCE/c-cancel-409.json"
test "$(status_of $c)" = REJECTED

step "Parallel requests" "Eight requests for the same dates sent at once store exactly one booking; the others answer 404."
mkdir -p "$EVIDENCE/parallel"
for i in 1 2 3 4 5 6 7 8; do
  who=$ca; ((i % 2)) && who=$cb
  api --as $who --expect '201|404' --json "$(body 2027-06-20 2027-06-22)" POST /api/bookings > "$EVIDENCE/parallel/$i.json" &
done
wait
grep -l bookingId "$EVIDENCE"/parallel/*.json > "$EVIDENCE/parallel-created.txt" || true
db "select id, user_fk, book_status from skp_booking where product_fk = $sid and date_from::date = '2027-06-20' order by id" > "$EVIDENCE/parallel-rows.txt"
test "$(wc -l < "$EVIDENCE/parallel-created.txt")" -eq 1
test "$(db "select count(*) from skp_booking where product_fk = $sid and date_from::date = '2027-06-20'")" = 1

step "Database refuses overlaps" "With 20 to 22 June booked, a request for 22 to 24 June is stored; rows inserted straight into the database for 21 to 23 June are refused while pending or approved, and a canceled one is stored but cannot become approved."
api --as $ca --expect 201 --json "$(body 2027-06-22 2027-06-24)" POST /api/bookings > "$EVIDENCE/back-to-back-201.json"
for status in APPROVAL_PENDING APPROVED; do
  if search-product booking "$sid" $cb 2027-06-21 2027-06-23 $status > /dev/null 2> "$EVIDENCE/overlap-$status.txt"; then false; fi
  grep -q 'conflicting key value violates exclusion constraint "skp_booking_no_overlap"' "$EVIDENCE/overlap-$status.txt"
done
free=$(search-product booking "$sid" $cb 2027-06-21 2027-06-23 CANCELED)
if db "update skp_booking set book_status = 'APPROVED' where id = $free" > /dev/null 2> "$EVIDENCE/overlap-reopened.txt"; then false; fi
grep -q skp_booking_no_overlap "$EVIDENCE/overlap-reopened.txt"
test "$(status_of $free)" = CANCELED

step "Old double booking" "Three bookings for 20 to 22, 21 to 23 and 22 to 24 June overlap, as before the database refused that. With the first approved, the second answers 409 to approve and to checkout and charges nothing. With the first canceled, the second is approved and paid, and the third answers 409."
first=$(db "select id from skp_booking where product_fk = $sid and date_from::date = '2027-06-20'")
old=$free nonce=stub-old-double-$free
third=$(jq -r .bookingId "$EVIDENCE/back-to-back-201.json")
db "update skp_booking set book_status = 'APPROVAL_PENDING', payment_status = 'PAYMENT_PENDING', overlaps_other_booking = true where id = $old" > /dev/null
pay() { api --as $cb --expect "$1" POST "/api/payments/braintree/checkout?bookingId=$old&nonce=$nonce"; }
sales() { curl -sS "localhost:$BRAINTREE_STUB_PORT/sales" | jq --arg n "$nonce" 'map(select(.nonce == $n)) | length'; }
api --as $own PUT /api/bookings/$first/approve > /dev/null
api --as $own --expect 409 PUT /api/bookings/$old/approve > "$EVIDENCE/old-approve-409.json"
pay 409 > "$EVIDENCE/old-checkout-409.json"
test "$(sales)" = 0
test "$(status_of $old)" = APPROVAL_PENDING
api --as $own PUT /api/bookings/$first/cancel > /dev/null
api --as $own PUT /api/bookings/$old/approve > "$EVIDENCE/old-approve.json"
jq -e '.bookStatus == "APPROVED"' "$EVIDENCE/old-approve.json" > /dev/null
pay 200 > "$EVIDENCE/old-checkout.json"
test "$(sales)" = 1
api --as $own --expect 409 PUT /api/bookings/$third/approve > "$EVIDENCE/third-approve-409.json"

step "Parallel decisions" "An approve and a reject of the same pending booking sent at once: one answers 200, the other 409, and the row holds the winner."
d=$(book $ca 2027-06-25 2027-06-27)
api --as $own --expect '200|409' PUT /api/bookings/$d/approve > "$EVIDENCE/race-approve.json" &
api --as $own --expect '200|409' PUT /api/bookings/$d/reject > "$EVIDENCE/race-reject.json" &
wait
jq -es 'map(has("bookStatus")) | sort == [false, true]' "$EVIDENCE/race-approve.json" "$EVIDENCE/race-reject.json" > /dev/null
winner=$(jq -rs 'map(select(.bookStatus)) | .[0].bookStatus' "$EVIDENCE/race-approve.json" "$EVIDENCE/race-reject.json")
test "$(status_of $d)" = "$winner"
