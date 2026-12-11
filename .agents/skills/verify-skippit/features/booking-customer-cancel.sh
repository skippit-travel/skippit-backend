# A customer cancels their own booking until it is paid or its check-in day comes: the card hold is released, the dates open again and the owner is told.
# touches: src/main/java/com/skippit/booking/BookingService.java src/main/java/com/skippit/booking/Booking.java src/main/java/com/skippit/booking/BookingRepository.java src/main/java/com/skippit/booking/BookingsRest.java src/main/java/com/skippit/booking/BookingDetailsResponse.java src/main/java/com/skippit/email/EmailFacade.java src/main/resources/db/migration/V17__booking_cancel_and_expiry_emails.sql
# covers: PUT /api/bookings/{bookingId}/cancel, GET /api/bookings/{bookingId}
# expects: the customer cancels a pending request: its card hold is voided, its dates can be booked again, and the customer and the owner each get an email (BookingService.java: cancel, voidPayment; EmailFacade.java: sendBookingCanceledBusiness) -> Cancel request
# expects: the customer cancels an approved booking that is not paid yet (Booking.java: isCancelableByCustomer) -> Cancel approved
# expects: the booking's details say whether the customer can cancel it (BookingDetailsResponse.java: customerCanCancel) -> Cancel request, Refuse
# expects: a paid booking, one that starts today and one already canceled answer the customer 409 and stay as they were (Booking.java: isCancelableByCustomer) -> Refuse
# expects: another customer gets 404 and an anonymous caller 403 (BookingService.java: cancel) -> Refuse

p=verify-book-cancel-$$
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
sid=$(search-product skipper $own --region $p-reg --location $p-loc --days 2027-06-01..2027-06-30:100)
db "update skp_availability set require_approval = true where product_fk = $sid" > /dev/null
loc=$(db "select id from skp_location where code = '$p-loc'")
book() { api --as "$1" --expect 201 --json "$(jq -nc --argjson p "$sid" --arg f "$2" --arg t "$3" --argjson d "$loc" '{product: $p, from: $f, to: $t, guests: 2, departure: $d}')" POST /api/bookings | jq -er .bookingId; }
status_of() { db "select book_status from skp_booking where id = $1"; }
pay() { api --as $ca POST "/api/payments/braintree/checkout?bookingId=$1&nonce=stub-tx-$p-$1" > /dev/null; }

step "Cancel request" "A customer whose card is held for a pending request cancels it: the hold is voided, another customer books the same dates, and both the customer and the owner get an email."
a=$(book $ca 2027-06-02 2027-06-04)
pay "$a"
api --as $ca GET /api/bookings/$a | jq -e '.customerCanCancel == true' > /dev/null
api --as $ca PUT /api/bookings/$a/cancel > "$EVIDENCE/cancel.json"
jq -e '.bookStatus == "CANCELED"' "$EVIDENCE/cancel.json" > /dev/null
test "$(status_of $a)" = CANCELED
curl -sf "localhost:$BRAINTREE_STUB_PORT/voids" | jq -e --arg id "$p-$a" 'index($id) != null' > /dev/null
book $cb 2027-06-02 2027-06-04 > /dev/null
mail $ca@example.test "Booking canceled" > "$EVIDENCE/mail-customer.json"
mail $own@example.test "A customer canceled a booking" > "$EVIDENCE/mail-owner.json"
jq -e '.HTML | contains("The customer canceled the booking for 2027-06-02 to 2027-06-04.")' "$EVIDENCE/mail-owner.json" > /dev/null

step "Cancel approved" "The owner approves a request that has no payment yet, and the customer cancels it."
b=$(book $ca 2027-06-08 2027-06-10)
api --as $own PUT /api/bookings/$b/approve > /dev/null
api --as $ca PUT /api/bookings/$b/cancel > /dev/null
test "$(status_of $b)" = CANCELED

step "Refuse" "A paid booking, one that starts today and a canceled one answer the customer 409; another customer gets 404, an anonymous caller 403, and nothing changes."
c=$(book $ca 2027-06-14 2027-06-16)
pay "$c"
api --as $own PUT /api/bookings/$c/approve > /dev/null
api --as $ca GET /api/bookings/$c | jq -e '.paymentStatus == "PAYMENT_CONFIRMED" and .customerCanCancel == false' > /dev/null
today=$(TZ=Europe/Athens date +%F)
started=$(search-product booking "$sid" $ca "$today" "$(date -d "$today + 2 days" +%F)" APPROVED ACTIVE PAYMENT_PENDING)
for id in $c $started $a; do
  before=$(status_of $id)
  api --as $ca --expect 409 PUT /api/bookings/$id/cancel > /dev/null
  test "$(status_of $id)" = "$before"
done
d=$(book $ca 2027-06-20 2027-06-22)
api --as $cb --expect 404 PUT /api/bookings/$d/cancel > /dev/null
api --expect 403 PUT /api/bookings/$d/cancel > /dev/null
test "$(status_of $d)" = APPROVAL_PENDING
