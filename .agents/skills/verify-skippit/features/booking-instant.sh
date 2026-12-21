# A customer books a listing whose owner takes instant bookings: the payment confirms it without the owner's approval, and an unpaid one gives its dates back after 30 minutes.
# shares: marketplace: reads the site-wide pricing and payment settings
# touches: src/main/java/com/skippit/booking/BookingRequestExpirer.java src/main/java/com/skippit/booking/BookingService.java src/main/java/com/skippit/booking/Booking.java src/main/java/com/skippit/booking/BookingRepository.java src/main/java/com/skippit/booking/BookingsSpecs.java src/main/java/com/skippit/payment/CheckoutService.java src/main/java/com/skippit/payment/BraintreePaymentGateway.java src/main/java/com/skippit/push/PushNotifier.java src/main/java/com/skippit/email/EmailFacade.java src/main/java/com/skippit/config/SkippitProperties.java src/main/resources/db/migration/V19__instant_booking.sql
# covers: job BookingRequestExpirer.expireUnpaidInstantBookings
# expects: an unpaid instant booking asks nobody for approval: it sends no email or push, and the owner's pending list leaves it out (BookingService.java: create; BookingsSpecs.java: pendingApproval) -> Book
# expects: the booking's details, the lists of the customer, the owner and the admin, and the conversation carry requireApproval (BookingDetailsResponse.java: from; BookingResponse.java: from; AdminBookingResponse.java: from; ConversationBookingResponse.java: from) -> Book
# expects: an unpaid instant booking can be neither approved nor rejected (409) (BookingService.java: changeStatus) -> Book
# expects: the owner hears nothing of an instant booking its customer cancels before paying (BookingService.java: cancel) -> Cancel before paying
# expects: paying approves the booking, the customer and the owner each get an email and a push that it is confirmed, and the owner sees it as upcoming (CheckoutService.java: record; BookingService.java: confirmInstant; PushNotifier.java: bookingChanged; EmailFacade.java: sendInstantBookingUser, sendInstantBookingBusiness) -> Pay
# expects: an instant booking unpaid for 30 minutes is canceled, its dates can be booked again, its customer gets an email and a push, and its owner neither (BookingRequestExpirer.java: expireUnpaidInstantBookings; BookingService.java: expireUnpaidInstant; EmailFacade.java: sendInstantBookingExpired) -> Expire
# expects: an instant booking unpaid for less, a paid one and a request that waits for approval stay (BookingRepository.java: findUnpaidInstantIds; Booking.java: isUnpaidInstant) -> Expire
# expects: an instant booking that should have expired more than a day ago is canceled without an email (BookingService.java: expiredLongAgo) -> Expire
# expects: a booking whose payment is under way when its time runs out is confirmed, not canceled (CheckoutService.java: expireUnpaidInstant; BookingService.java: findUnpaidInstantForUpdate) -> Pay at the last moment
# expects: a booking whose payment went through at Braintree but whose reply was lost is confirmed instead of canceled (CheckoutService.java: expireUnpaidInstant; BraintreePaymentGateway.java: findEarlier) -> Lost reply
# expects: a booking whose lost payment Braintree still processes stays as it is (CheckoutService.java: expireUnpaidInstant; BraintreePaymentGateway.java: findEarlier) -> Lost reply

p=verify-book-instant-$$
own=$p-own ca=$p-ca cb=$p-cb adm=$p-ad
sid=""

cleanup() {
  db "delete from skp_push_device where token like '%$p-%'" > /dev/null || true
  convs=$(db "select conversation_fk from skp_booking where product_fk = ${sid:-0} and conversation_fk is not null" || true)
  [[ -z "$sid" ]] || search-product --delete "$sid" || true
  for c in $convs; do conversation --delete "$c" || true; done
  search-product --delete-geo "$p" || true
}

account $own business > /dev/null
account $ca user > /dev/null
account $cb user > /dev/null
account $adm admin > /dev/null
push_owner="ExponentPushToken[$p-own]" push_customer="ExponentPushToken[$p-ca]"
api --as $own --expect 204 --json "{\"token\":\"$push_owner\"}" POST /api/push-devices > /dev/null
api --as $ca --expect 204 --json "{\"token\":\"$push_customer\"}" POST /api/push-devices > /dev/null
sid=$(search-product skipper $own --region $p-reg --location $p-loc --days 2027-06-01..2027-06-30:100 --instant)
loc=$(place ref $p-loc)
book() { api --as "$1" --expect 201 --json "$(jq -nc --argjson p "$sid" --arg f "$2" --arg t "$3" --arg d "$loc" '{product: $p, from: $f, to: $t, guests: 2, departure: $d}')" POST /api/bookings | jq -er .bookingId; }
pay() { api --as $ca --expect "$1" POST "/api/payments/braintree/checkout?bookingId=$2&nonce=$3"; }
row() { db "select book_status, payment_status, coalesce(braintree_id, '') from skp_booking where id = $1"; }
age() { db "update skp_booking set inserted_at = inserted_at - interval '$2' where id = $1" > /dev/null; }
is_canceled() { test "$(row "$1")" = "CANCELED|PAYMENT_PENDING|"; }
is_confirmed() { test "$(row "$1")" = "APPROVED|PAYMENT_CONFIRMED|$2"; }
mails_to() { curl -sS --max-time 10 -G "$SKIPPIT_MAIL_UI_URL/api/v1/search" --data-urlencode "query=to:\"$1@example.test\"" | jq '[.messages[].Subject | select(. != "Verify email")] | sort' -c; }
pushes_to() { curl -sS --max-time 10 "localhost:$EXPO_STUB_PORT/stub/sent" | jq -c --arg t "$1" '[.[].message | select(.to == $t) | {title, status: .data.status, bookingId: .data.bookingId}]'; }
stub() { curl -sf "localhost:$BRAINTREE_STUB_PORT/$1" "${@:2}"; }
sold() { stub sales | jq -e --arg n "$1" 'any(.[]; .nonce == $n)' > /dev/null; }
owner_list() { api --as $own GET "/api/business/bookings?quickFilter=$1&size=50" | jq -c '[.content[].id]'; }

step "Book" "The customer books the instant listing: the booking waits for its payment, every answer about it says no approval is required, the owner's pending list leaves it out, and neither the owner nor the admin can approve or reject it."
bid=$(book $ca 2027-06-01 2027-06-03)
test "$(row "$bid")" = "APPROVAL_PENDING|PAYMENT_PENDING|"
conv=$(db "select conversation_fk from skp_booking where id = $bid")
{
  api --as $ca GET /api/bookings/$bid
  api --as $ca GET /api/user/bookings | jq --argjson b "$bid" '.content[] | select(.id == $b)'
  api --as $own GET "/api/business/bookings?quickFilter=all" | jq --argjson b "$bid" '.content[] | select(.id == $b)'
  api --as $adm GET /api/admin/bookings | jq --argjson b "$bid" '.[] | select(.id == $b)'
  api --as $ca GET /api/conversations/$conv | jq .booking
} | jq -s . > "$EVIDENCE/unpaid.json"
jq -e 'map(.requireApproval) == [false, false, false, false, false]' "$EVIDENCE/unpaid.json" > /dev/null
test "$(owner_list pending)" = "[]"
for decision in approve reject; do
  api --as $own --expect 409 PUT /api/bookings/$bid/$decision > /dev/null
  api --as $adm --expect 409 PUT /api/bookings/$bid/$decision > /dev/null
done
test "$(row "$bid")" = "APPROVAL_PENDING|PAYMENT_PENDING|"

step "Cancel before paying" "The customer books other dates and cancels before paying; the customer gets the canceled email."
dropped=$(book $ca 2027-06-04 2027-06-06)
api --as $ca PUT /api/bookings/$dropped/cancel | jq -e '.bookStatus == "CANCELED"' > /dev/null
mail $ca@example.test "Booking canceled" > /dev/null

step "Pay" "The customer pays: the booking is approved and paid, the customer and the owner get the confirmed emails and pushes, and the owner's one email and one push of this recipe are about it."
pay 200 "$bid" "stub-tx-$p-paid" > /dev/null
is_confirmed "$bid" "$p-paid"
api --as $ca GET /api/bookings/$bid > "$EVIDENCE/paid.json"
jq -e '.bookStatus == "APPROVED" and .paymentStatus == "PAYMENT_CONFIRMED"' "$EVIDENCE/paid.json" > /dev/null
mail $ca@example.test "Your booking is confirmed" | tee "$EVIDENCE/mail-customer.json" | jq -e '.HTML | contains("Your booking for 2027-06-01 to 2027-06-03 is confirmed.")' > /dev/null
mail $own@example.test "You have a new booking" | tee "$EVIDENCE/mail-owner.json" | jq -e '.HTML | contains("A customer booked you for 2027-06-01 to 2027-06-03.")' > /dev/null
pushed() { pushes_to "$push_owner" | tee "$EVIDENCE/push-owner.json" | jq -e --argjson b "$bid" '. == [{title: "Booking confirmed", status: "APPROVED", bookingId: $b}]' > /dev/null; }
wait_for 20 pushed
push_confirmed() { pushes_to "$push_customer" | jq -e --argjson b "$bid" '. == [{title: "Booking confirmed", status: "APPROVED", bookingId: $b}]' > /dev/null; }
wait_for 20 push_confirmed
test "$(mails_to $own)" = '["You have a new booking"]'
test "$(mails_to $ca)" = '["Booking canceled","Your booking is confirmed"]'
test "$(owner_list upcoming)" = "[$bid]"

step "Expire" "Of five bookings, the instant one unpaid for 31 minutes is canceled with an email and a push to its customer alone, and its dates can be booked again; one unpaid for two days is canceled without an email; one unpaid for 29 minutes, the paid one and a request stay."
late=$(book $ca 2027-06-04 2027-06-06)
young=$(book $ca 2027-06-07 2027-06-09)
dead=$(book $cb 2027-06-10 2027-06-12)
asked=$(book $cb 2027-06-13 2027-06-15)
db "update skp_booking set require_approval = true where id = $asked" > /dev/null
for id in $bid $asked; do age $id '31 minutes'; done
age $young '29 minutes'
age $dead '2 days'
age $late '31 minutes'
wait_for 20 is_canceled "$late"
wait_for 20 is_canceled "$dead"
mail $ca@example.test "Your booking was not paid in time" | tee "$EVIDENCE/mail-expired.json" | jq -e '.HTML | contains("Your booking for 2027-06-04 to 2027-06-06 was not paid within 30 minutes")' > /dev/null
push_expired() { pushes_to "$push_customer" | tee "$EVIDENCE/push-customer.json" | jq -e --argjson b "$late" '.[1:] == [{title: "Booking canceled", status: "CANCELED", bookingId: $b}]' > /dev/null; }
wait_for 20 push_expired
book $cb 2027-06-04 2027-06-06 > /dev/null
db "select id, book_status, payment_status, require_approval from skp_booking where id in ($late, $young, $dead, $asked, $bid) order by id" > "$EVIDENCE/rows.txt"
test "$(row $young)|$(row $asked)" = "APPROVAL_PENDING|PAYMENT_PENDING||APPROVAL_PENDING|PAYMENT_PENDING|"
is_confirmed "$bid" "$p-paid"
test "$(mails_to $own)" = '["You have a new booking"]'
pushed
test "$(mails_to $cb)" = "[]"

step "Pay at the last moment" "The customer pays 10 seconds before the 30 minutes end and Braintree takes longer than that to answer; the expiry waits for the payment, which confirms the booking."
last=$(book $ca 2027-06-16 2027-06-18)
age $last '29 minutes 50 seconds'
held=stub-held-stub-tx-$p-last
pay 200 "$last" "$held" > /dev/null & paying=$!
wait_for 10 sold "$held"
expiry_waits() { test "$(db "select count(*) from pg_stat_activity where wait_event_type = 'Lock' and query like '%skp_booking%'")" -ge 1; }
wait_for 20 expiry_waits
stub "release/$held" -X POST > /dev/null
wait $paying
row "$last" | tee "$EVIDENCE/last-moment-row.txt"
is_confirmed "$last" "$p-last"

step "Lost reply" "Two unpaid bookings are past 30 minutes and Braintree charged both without its replies arriving: the one it settled is confirmed with that charge, and the one it still processes stays, also after another unpaid booking expired."
lost=$(book $ca 2027-06-19 2027-06-21)
processing=$(book $ca 2027-06-22 2027-06-24)
pay 500 "$lost" "stub-lost-stub-tx-$p-lost" > /dev/null
pay 500 "$processing" "stub-lost-processing-stub-tx-$p-processing" > /dev/null
age $processing '31 minutes'
age $lost '31 minutes'
wait_for 20 is_confirmed "$lost" "$p-lost"
marker=$(book $cb 2027-06-25 2027-06-27)
age $marker '31 minutes'
wait_for 20 is_canceled "$marker"
test "$(row "$processing")" = "APPROVAL_PENDING|PAYMENT_PENDING|"
stub transactions | jq -c --arg l "$lost" '[.[] | select(.orderId == $l)]' | tee "$EVIDENCE/lost-reply-sales.json" | jq -e 'length == 1 and .[0].status == "submitted_for_settlement"' > /dev/null
