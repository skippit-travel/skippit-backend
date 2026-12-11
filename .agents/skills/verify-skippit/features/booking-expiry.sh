# A booking request nobody answers within 24 hours expires: it is canceled, the card hold is released, the dates open again, and the customer and the owner get an email.
# touches: src/main/java/com/skippit/booking/BookingRequestExpirer.java src/main/java/com/skippit/booking/BookingService.java src/main/java/com/skippit/booking/Booking.java src/main/java/com/skippit/booking/BookingRepository.java src/main/java/com/skippit/email/EmailFacade.java src/main/java/com/skippit/config/SkippitProperties.java src/main/resources/db/migration/V17__booking_cancel_and_expiry_emails.sql
# covers: job BookingRequestExpirer.expireRequests
# expects: a request unanswered for more than 24 hours is canceled, its card hold voided and its dates free again, and the customer and the owner each get an email (BookingRequestExpirer.java: expireRequests; BookingService.java: expireRequest) -> Expire
# expects: a request younger than 24 hours, an approved one, a paid one and one that needs no approval stay as they are (BookingRepository.java: findUnansweredRequestIds; Booking.java: isUnansweredRequest) -> Expire
# expects: a request that should have expired more than a day ago is canceled without an email (BookingService.java: expireRequest) -> Expire silently

p=verify-book-expiry-$$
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
is_canceled() { test "$(status_of "$1")" = CANCELED; }
emails() { curl -sS --max-time 10 -G "$SKIPPIT_MAIL_UI_URL/api/v1/search" --data-urlencode "query=to:\"$1@example.test\" subject:\"Booking request expired\"" | jq .messages_count; }

step "Expire" "Of five requests made 25 hours ago, only the unanswered one is canceled: its card hold is voided, its dates can be booked again, and the customer and the owner get an email. An approved, a paid and an instant one stay, and so does one made 23 hours ago."
old=$(book $ca 2027-06-01 2027-06-03)
api --as $ca POST "/api/payments/braintree/checkout?bookingId=$old&nonce=stub-tx-$p" > /dev/null
young=$(book $ca 2027-06-04 2027-06-06)
approved=$(book $ca 2027-06-07 2027-06-09)
api --as $own PUT /api/bookings/$approved/approve > /dev/null
paid=$(book $ca 2027-06-10 2027-06-12)
instant=$(book $ca 2027-06-13 2027-06-15)
db "update skp_booking set payment_status = 'PAYMENT_CONFIRMED' where id = $paid; update skp_booking set require_approval = false where id = $instant" > /dev/null
db "update skp_booking set inserted_at = inserted_at - case when id = $young then interval '23 hours' else interval '25 hours' end where id in ($old, $young, $approved, $paid, $instant)" > /dev/null
wait_for 20 is_canceled "$old"
wait_for 10 eval 'curl -sf "localhost:$BRAINTREE_STUB_PORT/voids" | jq -e --arg id "$p" "index(\$id) != null" > /dev/null'
mail $ca@example.test "Booking request expired" > "$EVIDENCE/mail-customer.json"
mail $own@example.test "Booking request expired" > "$EVIDENCE/mail-owner.json"
jq -e '.HTML | contains("The booking request for 2027-06-01 to 2027-06-03 got no answer within 24 hours")' "$EVIDENCE/mail-customer.json" > /dev/null
book $cb 2027-06-01 2027-06-03 > /dev/null
db "select id, book_status, payment_status from skp_booking where id in ($old, $young, $approved, $paid, $instant) order by id" > "$EVIDENCE/rows.txt"
test "$(status_of $young)|$(status_of $approved)|$(status_of $paid)|$(status_of $instant)" = "APPROVAL_PENDING|APPROVED|APPROVAL_PENDING|APPROVAL_PENDING"
test "$(emails $ca)" = 1

step "Expire silently" "A request made three days ago is canceled and its customer gets no email, also after a later request of another customer has expired with one."
dead=$(book $cb 2027-06-20 2027-06-22)
db "update skp_booking set inserted_at = inserted_at - interval '3 days' where id = $dead" > /dev/null
wait_for 20 is_canceled "$dead"
marker=$(book $ca 2027-06-23 2027-06-25)
db "update skp_booking set inserted_at = inserted_at - interval '25 hours' where id = $marker" > /dev/null
wait_for 20 eval 'test "$(emails $ca)" = 2'
test "$(emails $cb)" = 0
