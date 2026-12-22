# A trip of a yacht and a skipper whose one payment goes wrong: the card is refused, nobody pays in time, the reply is lost, or the hold runs out. Trips stored with a payment per side keep working.
# touches: src/main/java/com/skippit/email/EmailEvent.java src/main/resources/application.yml local-stack/stubs/braintree/server.py src/main/java/com/skippit/booking/BookingService.java src/main/java/com/skippit/booking/Booking.java src/main/java/com/skippit/booking/BookingRepository.java src/main/java/com/skippit/booking/BookingsRest.java src/main/java/com/skippit/booking/CreateTripDto.java src/main/java/com/skippit/skipper/SkipperService.java src/main/java/com/skippit/yacht/YachtRest.java src/main/java/com/skippit/booking/CompanionBookingResponse.java src/main/java/com/skippit/booking/BookingDetailsResponse.java src/main/java/com/skippit/booking/AdminBookingResponse.java src/main/java/com/skippit/payment/CheckoutService.java src/main/java/com/skippit/payment/PaymentRequest.java src/main/java/com/skippit/payment/BraintreePaymentGateway.java src/main/java/com/skippit/payment/PayoutService.java src/main/java/com/skippit/booking/SupplierWorkflow.java src/main/java/com/skippit/booking/BookingRequestExpirer.java src/main/java/com/skippit/email/EmailFacade.java src/main/resources/db/migration/V35__single_trip_payment.sql src/main/resources/db/migration/V25__yacht_skipper_trips.sql
# covers: POST /api/payments/braintree/checkout, PUT /api/bookings/{bookingId}/approve, PUT /api/bookings/{bookingId}/cancel, PUT /api/bookings/{bookingId}/reject, GET /api/bookings/{bookingId}, GET /api/admin/bookings, POST /api/admin/bookings/{bookingId}/supplier-check, job BookingRequestExpirer.expireUnpaidApprovals
# expects: a card that cannot be charged leaves nobody paid: the hold is released once, both sides wait for another card for 24 hours, the customer gets an email with the deadline and a link to the booking and a push for each side, and both hosts one saying why; the next card pays for both and everybody hears it (BookingService.java: requestPayment, confirmPayment; SupplierWorkflow.java: captured; EmailFacade.java: sendBookingPaymentDue, sendBookingPaymentDueBusiness, sendBookingPaidBusiness, athensTime; PushNotifier.java: bookingChanged) -> Card refused
# expects: a refused hold that cannot be released either is not taken over by the next checkout (BraintreePaymentGateway.java: paysFor) -> Card refused
# expects: a trip not paid within those 24 hours is canceled on both sides and its yacht released (BookingRequestExpirer.java: expireUnpaidApprovals; CheckoutService.java: expireUnpaidApproval; BookingRepository.java: findOverduePaymentIds; Booking.java: isPaymentOverdue; BookingService.java: expirePayment) -> Not paid in time
# expects: a payment whose reply was lost still pays the trip at the deadline, and is given back when the customer cancels instead (CheckoutService.java: recordEarlierOr; BookingService.java: returnLostPayment, refundLateCapture) -> Lost replies
# expects: a capture that gets no answer keeps the hold, and the recovery job charges it on a later pass (SupplierWorkflow.java: captured; BraintreePaymentGateway.java: chargeHeld) -> Card refused
# expects: a trip whose charter company has not confirmed 6 days after the card was held is canceled on both sides and the hold released (SupplierWorkflow.java: outlastsCardHold, endBeforeCardHold) -> Charter company too slow
# expects: a trip both sides accepted but that is not charged yet still ends as one (Booking.java: endsWithCompanion) -> Charter company too slow
# expects: a trip stored with a payment per side is charged, refunded and paid out per side; an installed app still pays its missing side alone; a skipper's card that is refused after the yacht was charged asks for that share alone, and unpaid it cancels only the skipper (BookingService.java: settleApproval, requestPayment, refund; SupplierWorkflow.java: companionCapture; Booking.java: paymentSides) -> Two payments from before
# shares: marketplace: Stub Breeze's June 2027 days and the stub's reservations

p=verify-ptf-$$
adm=$p-adm cust=$p-cust own=$p-own
stub="http://localhost:$NAUSYS_STUB_PORT"
sid="" yid="" phone=""
mine="select b.id from skp_booking b join skp_user u on u.id = b.user_fk where u.email = '$cust@example.test'"

breeze=$(yacht nausys 4001)
test -n "$breeze"

cleanup() {
  db "delete from skp_push_device where token = '$phone'" > /dev/null || true
  curl -fsS -X POST "$stub/stub/reset" > /dev/null || true
  yacht nausys-occupancy > /dev/null || true
  convs=$(db "select conversation_fk from skp_booking where product_fk = ${sid:-0} and conversation_fk is not null" || true)
  db "delete from skp_nausys_reservation where booking_id in ($mine)" > /dev/null || true
  db "delete from skp_supplier_operation where booking_fk in ($mine); delete from skp_booking where id in ($mine)" > /dev/null || true
  for id in $sid $yid; do search-product --delete "$id" || true; done
  for c in $convs; do conversation --delete "$c" || true; done
  search-product --delete-geo "$p" || true
}

account $adm admin > /dev/null
account $cust user > /dev/null
account $own business > /dev/null
phone="ExponentPushToken[$p-cust]"
api --as $cust --expect 204 --json "$(jq -nc --arg t "$phone" '{token: $t}')" POST /api/push-devices > /dev/null
curl -fsS -X POST "$stub/stub/reset" > /dev/null
yacht nausys-occupancy > /dev/null
sid=$(search-product skipper $own --types SKIPPER --region Attica --days 2027-06-01..2027-06-30:100)
yid=$(search-product yacht $p-yacht --region Attica --location $p-marina --days 2027-06-01..2027-06-30:200)
marina=$(yacht marina "$breeze")
test "$marina" = "$(place ref "Alimos Marina" | cut -d: -f2)"
db "update skp_availability set require_approval = false where product_fk = $sid" > /dev/null

unknown_quote=00000000-0000-0000-0000-000000000000
trip_body() { jq -nc --argjson y "$1" --argjson s "$2" --arg f "$3" --arg t "$4" --arg q "${5:-$unknown_quote}" '{yacht: $y, skipper: $s, from: $f, to: $t, guests: 4, quote: $q, message: "We arrive late on Saturday"}'; }
trip() { api --as $cust --expect 201 --json "$(trip_body "$1" "$sid" "$2" "$3" "$(yacht quote $cust "$1" "$2" "$3" 4 "$sid")")" POST /api/bookings/trips | jq -er '"\(.yachtBookingId) \(.skipperBookingId)"'; }
pay() { api --as $cust POST "/api/payments/braintree/checkout?bookingId=$1&nonce=stub-tx-${2:-$p-$1}" > /dev/null; }
approve() { api --as "$1" "${@:3}" PUT "/api/bookings/$2/approve" > /dev/null; }
stored() { db "select string_agg(book_status || '|' || payment_status, ' ' order by product desc) from skp_booking where id in ($1, $2)"; }
details() { api --as $cust GET "/api/bookings/$1"; }
row() { api --as $adm GET /api/admin/bookings | jq -ec --argjson id "$1" '.[] | select(.id == $id)'; }
at_nausys() { curl -fsS "$stub/stub/reservations" | jq -c --arg from "$1" '[.[] | select(.from == $from) | .reservationStatus]'; }
card() { curl -sf "localhost:$BRAINTREE_STUB_PORT/$1" | jq -e --arg id "${3:-$p-$2}" 'index($id) != null' > /dev/null; }
uncharged() { for id in "$@"; do if card settles "$id"; then echo "the card of booking $id was charged" >&2; return 1; fi; done; }
emails() { curl -sS --max-time 10 -G "$SKIPPIT_MAIL_UI_URL/api/v1/search" --data-urlencode "query=to:\"$1@example.test\" subject:\"$2\"" | jq .messages_count; }
waiting="APPROVAL_PENDING|PAYMENT_PENDING"
canceled="CANCELED|PAYMENT_PENDING"
paid="APPROVED|PAYMENT_CONFIRMED"
unpaid="APPROVED|PAYMENT_PENDING"
stub_cards() { curl -sf "localhost:$BRAINTREE_STUB_PORT/$1" "${@:2}"; }
times() { stub_cards "$1" | jq --arg id "$2" '[.[] | select(. == $id)] | length'; }
euros() { awk '{ printf "%.2f", $1 / 100 }'; }
total() { db "select sum(total) from skp_booking where id in ($(IFS=,; echo "$*"))" | euros; }
sales_of() { stub_cards sales | jq -c --arg y "$1" --arg s "$2" '[.[] | select(.orderId == $y or .orderId == $s) | {orderId, amount}]'; }
one_sale() { test "$(sales_of "$1" "$2")" = "[{\"orderId\":\"$1\",\"amount\":\"$(total "$1" "$2")\"}]"; }
trip_is() { test "$(stored "$1" "$2")" = "$3"; }
nausys_shows() { test "$(at_nausys "$1")" = "[\"$2\"]"; }
due_moment() { details "$1" | jq -r .paymentDueAt; }
due_in_a_day() { for side in "$@"; do test "$(( ($(date -d "$(due_moment "$side")" +%s) - $(date +%s)) / 60 ))" -ge 1435; test "$(date -d "$(due_moment "$side")" +%s)" -le "$(date -d '+24 hours' +%s)"; done; }
overdue() { db "update skp_booking set payment_due_at = payment_due_at - interval '24 hours 1 minute' where id in ($1, $2)" > /dev/null; }
owed() { api --as $adm GET /api/admin/payouts | jq -c --argjson y "$1" --argjson s "$2" '[.[] | select(.bookingId == $y or .bookingId == $s) | {bookingId, amount}] | sort_by(.bookingId)'; }
shares() { db "select json_agg(json_build_object('bookingId', id, 'amount', amount) order by id) from skp_booking where id in ($1)" | jq -c .; }
refunded() { test "$(db "select count(*) from skp_booking where id in ($(IFS=,; echo "$*")) and refunded_at is not null")" = $#; }
told_to_pay() { curl -sS --max-time 10 "localhost:$EXPO_STUB_PORT/stub/sent" | jq -c --arg t "$phone" --argjson y "$1" --argjson s "$2" '[.[].message | select(.to == $t and (.data.bookingId == $y or .data.bookingId == $s)) | {title, id: .data.bookingId, status: .data.status}] | sort_by(.id)' | tee "$EVIDENCE/payment-due-push.json" | jq -e --argjson y "$1" --argjson s "$2" '. == [{title: "Booking waits for payment", id: $y, status: "APPROVED"}, {title: "Booking waits for payment", id: $s, status: "APPROVED"}]' > /dev/null; }
ended() { uncharged "$1"; test "$(times voids "$p-$1")" = 1; }

step "Card refused" "Both sides of a local trip accept, but the card cannot be charged and its hold cannot be released either: nobody is paid, both sides wait 24 hours for another card, and the customer and both hosts get an email that says so, and the customer's phone a push for each side. The next card is sold afresh, charged for the whole trip, and the hosts hear that it is paid. The same happens for a Nausys trip, which stays held meanwhile. For 24-26 June the first capture gets no answer: the hold is kept and the recovery job charges it later, without a void."
read -r y s <<< "$(trip "$yid" 2027-06-10 2027-06-12)"
pay "$y" stubfail-$y
approve $own "$s"
approve $adm "$y"
wait_for 10 told_to_pay "$y" "$s"
test "$(stored "$y" "$s")" = "$unpaid $unpaid"
due_in_a_day "$y" "$s"
test "$(db "select count(*) from skp_booking where id in ($y, $s) and failed_braintree_id = 'stubfail-$y'")" = 2
test "$(times voids "stubfail-$y")" = 1
details "$y" | tee "$EVIDENCE/card-refused-details.json" | jq -e '(.paymentDueAt | endswith("Z")) and .bookStatus == "APPROVED" and .paymentStatus == "PAYMENT_PENDING" and .companion.endsWithThisBooking' > /dev/null
row "$y" | jq -e '.paymentDueAt != null' > /dev/null
deadline=$(TZ=Europe/Athens date -d "$(due_moment "$y")" '+%-d %B %Y, %H:%M')
mails_naming() { curl -sS --max-time 10 -G "$SKIPPIT_MAIL_UI_URL/api/v1/search" --data-urlencode "query=to:\"$1@example.test\" subject:\"$2\"" | jq -r '.messages[].ID' | while read -r id; do curl -sS "$SKIPPIT_MAIL_UI_URL/api/v1/message/$id" | jq -r --arg text "$3" '.HTML | select(contains($text))'; done | grep .; }
wait_for 10 mails_naming $cust "Your booking still has to be paid" "/trips/$y\"" > "$EVIDENCE/mail-payment-due.html"
mails_naming $cust "Your booking still has to be paid" "$(date -d 2027-06-10 '+%-d %B %Y') to 12 June 2027 was accepted, but we could not charge a card for it" > /dev/null
grep -qF "$deadline" "$EVIDENCE/mail-payment-due.html"
wait_for 10 mails_naming $own "A booking waits for the customer's payment" "10 June 2027 to 12 June 2027" > "$EVIDENCE/mail-payment-due-owner.html"
wait_for 10 mails_naming $adm "A booking waits for the customer's payment" "10 June 2027 to 12 June 2027" > /dev/null
pay "$y"
test "$(stored "$y" "$s")" = "$paid $paid"
test "$(sales_of "$y" "$s" | jq length)" = 2
at_braintree() { stub_cards transactions | jq -e --arg id "$1" --arg s "$2" 'any(.[]; .id == $id and .status == $s)' > /dev/null; }
at_braintree "$p-$y" submitted_for_settlement
test "$(db "select count(*) from skp_booking where id in ($y, $s) and payment_due_at is null")" = 2
wait_for 10 mails_naming $own "The customer paid the booking" "10 June 2027 to 12 June 2027" > /dev/null
wait_for 10 mails_naming $adm "The customer paid the booking" "10 June 2027 to 12 June 2027" > /dev/null
read -r y s <<< "$(trip "$breeze" 2027-06-12 2027-06-13)"
pay "$y" stubnosettle-$y
approve $adm "$y"
approve $own "$s"
held_again() { row "$1" | jq -e '.supplierProgress == "HELD" and (.supplierTask | contains("pay again"))' > /dev/null; }
wait_for 10 held_again "$y"
test "$(stored "$y" "$s")" = "$unpaid $unpaid"
test "$(times voids "stubnosettle-$y")" = 1
nausys_shows 12.06.2027 OPTION
pay "$s"
wait_for 10 trip_is "$y" "$s" "$paid $paid"
wait_for 10 nausys_shows 12.06.2027 RESERVATION
read -r y s <<< "$(trip "$breeze" 2027-06-24 2027-06-26)"
pay "$y" stubflaky-$y
approve $adm "$y"
approve $own "$s"
wait_for 20 trip_is "$y" "$s" "$paid $paid"
test "$(times settles "stubflaky-$y") $(times voids "stubflaky-$y")" = "2 0"

step "Not paid in time" "The card of a Nausys trip is refused and the customer lets the 24 hours pass (moved back in the database): both sides are canceled, Nausys gets the yacht back, and the customer and the skipper are told."
read -r y s <<< "$(trip "$breeze" 2027-06-13 2027-06-15)"
pay "$y" stubnosettle-$y
approve $adm "$y"
approve $own "$s"
wait_for 10 held_again "$y"
overdue "$y" "$s"
wait_for 20 trip_is "$y" "$s" "$canceled $canceled"
wait_for 10 nausys_shows 13.06.2027 STORNO
uncharged_again() { test "$(sales_of "$1" "$2" | jq length)" = 1; }
uncharged_again "$y" "$s"
wait_for 10 mails_naming $own "A booking was canceled" "2027-06-13 to 2027-06-15" > /dev/null
mail $cust@example.test "Booking canceled" > /dev/null

step "Lost replies" "The customer pays an accepted trip again after a refused card, but the reply is lost. At the deadline the payment is found and the trip stands. In another trip the customer cancels after the lost reply: both sides end and the whole charge is given back. In a third, still waiting for answers, the lost hold is released."
lose() { api --as $cust --expect 500 POST "/api/payments/braintree/checkout?bookingId=$1&nonce=stub-lost-stub-tx-$p-$1" > /dev/null; }
for after in deadline cancel; do
  read -r y s <<< "$(trip "$yid" 2027-06-13 2027-06-15)"
  approve $own "$s"
  approve $adm "$y"
  lose "$y"
  test "$(stored "$y" "$s")" = "$unpaid $unpaid"
  if [[ $after == deadline ]]; then
    overdue "$y" "$s"
    wait_for 20 trip_is "$y" "$s" "$paid $paid"
    one_sale "$y" "$s"
    api --as $adm PUT /api/bookings/$y/cancel > /dev/null
    api --as $adm PUT /api/bookings/$s/cancel > /dev/null
  else
    api --as $cust PUT /api/bookings/$s/cancel > /dev/null
    test "$(stored "$y" "$s")" = "CANCELED|PAYMENT_CONFIRMED CANCELED|PAYMENT_CONFIRMED"
  fi
  wait_for 20 refunded "$y" "$s"
  test "$(times voids "$p-$y")" = 1
done
read -r y s <<< "$(trip "$yid" 2027-06-13 2027-06-15)"
lose "$y"
api --as $own PUT /api/bookings/$s/reject > /dev/null
test "$(stored "$y" "$s")" = "$canceled REJECTED|PAYMENT_PENDING"
ended "$y"

step "Charter company too slow" "Stub Breeze's company now approves options itself. Both sides accept a paid trip for 15-16 June and the company does not answer: 6 days after the card was held (moved back in the database) both sides are canceled, the hold is released once and Nausys gets the yacht back. In a trip for 16-17 June in the same state the skipper cancels: the yacht's side ends too."
curl -fsS -X POST "$stub/stub/unapproved" > /dev/null
awaiting() { row "$1" | jq -e '.supplierProgress == "AWAITING_APPROVAL"' > /dev/null; }
read -r y s <<< "$(trip "$breeze" 2027-06-15 2027-06-16)"
pay "$y"
approve $adm "$y"
approve $own "$s"
wait_for 10 awaiting "$y"
db "update skp_booking set payment_held_at = payment_held_at - interval '5 days 23 hours' where id in ($y, $s)" > /dev/null
api --as $adm POST "/api/admin/bookings/$y/supplier-check" | jq -e '.supplierProgress == "AWAITING_APPROVAL"' > /dev/null
db "update skp_booking set payment_held_at = payment_held_at - interval '1 hour' where id in ($y, $s)" > /dev/null
wait_for 20 trip_is "$y" "$s" "$canceled $canceled"
row "$y" | tee "$EVIDENCE/too-slow-row.json" | jq -e '.supplierTask | contains("card ran out")' > /dev/null
ended "$y"
wait_for 10 nausys_shows 15.06.2027 STORNO
read -r y s <<< "$(trip "$breeze" 2027-06-16 2027-06-17)"
pay "$y"
approve $adm "$y"
approve $own "$s"
wait_for 10 awaiting "$y"
details "$s" | jq -e '.companion.endsWithThisBooking' > /dev/null
api --as $own PUT /api/bookings/$s/cancel > /dev/null
test "$(stored "$y" "$s")" = "$canceled $canceled"
ended "$y"
wait_for 10 nausys_shows 16.06.2027 STORNO
curl -fsS -X POST "$stub/stub/reset" > /dev/null
yacht nausys-occupancy > /dev/null

step "Two payments from before" "Trips stored with a hold per side, as the app made them before. One is accepted: each hold is charged for its own total, and the skipper who cancels gets only that one refunded. In the second an installed app pays the missing skipper's side: a hold of that side's total only. In the third the skipper's hold is refused after the yacht was charged: only the skipper's share is asked for again, and unpaid it cancels only the skipper."
hold_alone() {
  curl -fsS -X POST "localhost:$BRAINTREE_STUB_PORT/merchants/verify/transactions" -d "<transaction><amount>$(total "$1")</amount><orderId>$1</orderId><paymentMethodNonce>stub-tx-$2</paymentMethodNonce></transaction>" > /dev/null
  db "update skp_booking set braintree_id = '$2' where id = $1" > /dev/null
}
read -r y s <<< "$(trip "$yid" 2027-06-15 2027-06-16)"
hold_alone "$y" "$p-$y"
hold_alone "$s" "$p-$s"
approve $own "$s"
approve $adm "$y"
test "$(stored "$y" "$s")" = "$paid $paid"
test "$(times settles "$p-$y") $(times settles "$p-$s")" = "1 1"
test "$(owed "$y" "$s")" = "$(shares "$y, $s")"
api --as $own PUT /api/bookings/$s/cancel > /dev/null
wait_for 20 refunded "$s"
test "$(times voids "$p-$y") $(times voids "$p-$s")" = "0 1"
read -r y s <<< "$(trip "$breeze" 2027-06-17 2027-06-18)"
hold_alone "$y" "$p-$y"
pay "$s"
sales_of "$y" "$s" | jq -e --arg s "$s" --arg amount "$(total "$s")" '.[1] == {orderId: $s, amount: $amount}' > /dev/null
approve $adm "$y"
approve $own "$s"
wait_for 20 trip_is "$y" "$s" "$paid $paid"
test "$(times settles "$p-$y") $(times settles "$p-$s")" = "1 1"
read -r y s <<< "$(trip "$yid" 2027-06-18 2027-06-19)"
hold_alone "$y" "$p-$y"
hold_alone "$s" "stubnosettle-$s"
approve $own "$s"
approve $adm "$y"
test "$(stored "$y" "$s")" = "$paid $unpaid"
details "$s" | jq -e '.paymentDueAt != null and .paymentTotal == .offer.total and (.companion.endsWithThisBooking | not)' > /dev/null
overdue "$s" "$s"
wait_for 20 trip_is "$y" "$s" "$paid $canceled"

