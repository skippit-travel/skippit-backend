# A customer asks for a yacht and a skipper as one trip. It stands only once both accept, and until the one payment for both is charged, whatever ends one side ends the other.
# touches: local-stack/stubs/braintree/server.py src/main/java/com/skippit/booking/BookingService.java src/main/java/com/skippit/booking/Booking.java src/main/java/com/skippit/booking/BookingRepository.java src/main/java/com/skippit/booking/BookingsRest.java src/main/java/com/skippit/booking/CreateTripDto.java src/main/java/com/skippit/skipper/SkipperService.java src/main/java/com/skippit/yacht/YachtRest.java src/main/java/com/skippit/booking/CompanionBookingResponse.java src/main/java/com/skippit/booking/BookingDetailsResponse.java src/main/java/com/skippit/booking/AdminBookingResponse.java src/main/java/com/skippit/payment/CheckoutService.java src/main/java/com/skippit/payment/PaymentRequest.java src/main/java/com/skippit/payment/BraintreePaymentGateway.java src/main/java/com/skippit/payment/PayoutService.java src/main/java/com/skippit/booking/SupplierWorkflow.java src/main/java/com/skippit/booking/BookingRequestExpirer.java src/main/java/com/skippit/email/EmailFacade.java src/main/resources/db/migration/V35__single_trip_payment.sql src/main/resources/db/migration/V25__yacht_skipper_trips.sql
# covers: POST /api/bookings/trips, GET /api/product/yachts/{id}/skippers, GET /api/bookings/{bookingId}, GET /api/admin/bookings, PUT /api/bookings/{bookingId}/approve, PUT /api/bookings/{bookingId}/reject, PUT /api/bookings/{bookingId}/cancel, POST /api/payments/braintree/checkout, job BookingRequestExpirer.expireRequests, job BookingRequestExpirer.expireUnpaidApprovals
# expects: one request makes a pending booking of the yacht and one of the skipper for the same dates and guests, also when the skipper takes instant bookings; both bookings store the yacht's departure point and both get the message (BookingService.java: createTrip, request; BookingsRest.java: createTrip) -> Request
# expects: the customer gets one email, the admins and the skipper get the host's (BookingService.java: createTrip, announceRequest) -> Request
# expects: each booking names the other one, what it booked, its status and whether they end together, and the admin's list names it too (CompanionBookingResponse.java: from; BookingDetailsResponse.java: from; AdminBookingResponse.java: from) -> Request
# expects: one card pays for the trip: the first checkout of either side holds the sum of both totals once, under the yacht's booking, and both sides share it (CheckoutService.java: checkout, record; PaymentRequest.java: of; Booking.java: paymentSides) -> Both accept, Pay in between
# expects: an installed app that then pays the other side too gets a success and no second hold (CheckoutService.java: checkout) -> Both accept
# expects: the customer's details of either side say what the one payment comes to, and the skipper's owner does not see it (BookingDetailsResponse.java: from; Booking.java: total) -> Both accept
# expects: after the yacht side accepts, the yacht is only held at Nausys, no card is charged, the customer hears nothing, and the admin sees it held for the skipper's answer (BookingService.java: approve, settleApproval; SupplierWorkflow.java: observe, chargeable) -> Both accept
# expects: once the other side accepts too, the card is charged once for the whole trip, both sides are paid, the yacht is booked at Nausys, and the customer gets one email (BookingService.java: approve, settleApproval, confirmPayment; SupplierWorkflow.java: plan, captured) -> Both accept
# expects: the payouts list each owner's own share of the one payment, and only the yacht's after the skipper canceled (PayoutService.java: findAll; Booking.java: ownerShare) -> Both accept, Cancel after the charge
# expects: once the trip is charged, the skipper who cancels gives back only their share, as a partial refund, and the yacht stays booked (Booking.java: endsWithCompanion; BookingService.java: refund, totalRefund) -> Cancel after the charge
# expects: when the other side is canceled after a partial refund, a second refund gives back only what is still missing (BookingService.java: refund, totalRefund; BraintreePaymentGateway.java: refundOnce) -> Cancel after the charge
# expects: when both sides are canceled before the bank settles the charge, it is given back in one piece (BookingService.java: refund) -> Cancel after the charge
# expects: a trip both sides accepted without a card asks the customer to pay within 24 hours (BookingService.java: requestMissingPayment, requestPayment) -> Pay in between
# expects: a side that says no cancels the other one, voids the one hold once, releases its yacht at Nausys and tells its host (BookingService.java: changeStatus, emailHostsAfterCommit) -> One side refuses
# expects: the customer who cancels one side before both accepted cancels both (BookingService.java: cancel, changeStatus) -> Customer cancels
# expects: one side left unanswered for 24 hours cancels both, also when the other side accepted (BookingService.java: expireRequest, changeStatus) -> Unanswered
# expects: a trip needs a yacht with a marina and a skipper, both free on its dates, and someone who is not the skipper; a refused one books neither (BookingService.java: createTrip) -> Refuse
# expects: a trip whose skipper does not depart from the yacht's point, or whose crew member is not a skipper, answers 400 and books neither, also when the yacht's point is beside the skipper's area, when the skipper departs only from a sibling marina in the yacht's region, or when the skipper only cruises around it (BookingService.java: createTrip; GeographyService.java: requireCoveredPoint) -> Refuse
# expects: the overview of a yacht with a chosen skipper quotes the yacht and that skipper's price for the trip together, and refuses a skipper who cannot sail it (BookingService.java: yachtOverview, tripSkipper, skipperOffer; SkipperService.java: isEligibleForYachtTrip; Quote.java: Quote) -> Consent
# expects: a trip whose skipper's or yacht's price changed since the overview, whose quote was made without that skipper, or for another one answers 409 and books neither; a trip quote used to book the yacht alone answers 409; the customer reads the new price in a fresh overview and books at it (BookingService.java: createTrip, yachtTerms; Quote.java: sameTerms) -> Consent
# expects: a trip without guests answers 400 (CreateTripDto.java: CreateTripDto) -> Refuse
# expects: the skippers offered for a yacht's trip are the active skippers free on those days who depart from the yacht's point or an area above it, priced for the trip, without deckhands, skippers of a sibling marina, skippers who only cruise there, and the caller's own listing (SkipperService.java: findForYachtTrip, priced, departsFromAny; YachtRest.java: skippers) -> Eligible skippers
# expects: a yacht that comes with its own skipper is offered none, a trip the yacht cannot sail answers 404 and a region instead of a point 400 (SkipperService.java: findForYachtTrip) -> Eligible skippers
# shares: marketplace: Stub Breeze's June 2027 days and the stub's reservations

p=verify-trip-$$
adm=$p-adm cust=$p-cust own=$p-own
stub="http://localhost:$NAUSYS_STUB_PORT"
sid="" yid="" far="" deck="" sib="" cruise="" alt=""
mine="select b.id from skp_booking b join skp_user u on u.id = b.user_fk where u.email = '$cust@example.test'"

breeze=$(yacht nausys 4001)
test -n "$breeze"

cleanup() {
  curl -fsS -X POST "$stub/stub/reset" > /dev/null || true
  yacht nausys-occupancy > /dev/null || true
  convs=$(db "select conversation_fk from skp_booking where product_fk = ${sid:-0} and conversation_fk is not null" || true)
  db "delete from skp_nausys_reservation where booking_id in ($mine)" > /dev/null || true
  db "delete from skp_supplier_operation where booking_fk in ($mine); delete from skp_booking where id in ($mine)" > /dev/null || true
  for id in $sid $yid $far $deck $sib $cruise $alt; do search-product --delete "$id" || true; done
  for c in $convs; do conversation --delete "$c" || true; done
  search-product --delete-geo "$p" || true
}

account $adm admin > /dev/null
account $cust user > /dev/null
account $own business > /dev/null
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
refunds_of() { stub_cards refunds | jq -c --arg id "$1" '[.[] | select(.id == $id) | .amount]'; }
trip_is() { test "$(stored "$1" "$2")" = "$3"; }
nausys_shows() { test "$(at_nausys "$1")" = "[\"$2\"]"; }
due_moment() { details "$1" | jq -r .paymentDueAt; }
due_in_a_day() { for side in "$@"; do test "$(( ($(date -d "$(due_moment "$side")" +%s) - $(date +%s)) / 60 ))" -ge 1435; test "$(date -d "$(due_moment "$side")" +%s)" -le "$(date -d '+24 hours' +%s)"; done; }

step "Request" "The customer asks for Stub Breeze and a skipper who takes instant bookings, 5-7 June. Both bookings are pending and name each other, the skipper departs from the yacht's marina, the customer gets one email, and the admin and the skipper get the host's."
read -r y s <<< "$(trip "$breeze" 2027-06-05 2027-06-07)"
test "$(stored "$y" "$s")" = "$waiting $waiting"
test "$(db "select count(*) from skp_booking where id in ($y, $s) and date_from = '2027-06-05' and date_to = '2027-06-07' and guests = 4 and require_approval")" = 2
test "$(db "select string_agg(departure_fk::text, ' ') from skp_booking where id in ($y, $s)")" = "$marina $marina"
test "$(db "select m.content from msg_message m join skp_booking b on b.conversation_fk = m.conversation_fk where b.id = $s")" = "We arrive late on Saturday"
details "$y" > "$EVIDENCE/yacht-details.json"
jq -e --argjson s "$s" --argjson sid "$sid" '.companion == (.companion + {id: $s, bookStatus: "APPROVAL_PENDING", endsWithThisBooking: true}) and .companion.product.id == $sid' "$EVIDENCE/yacht-details.json" > /dev/null
details "$s" | jq -e --argjson y "$y" '.companion.id == $y and .companion.product.name == "Stub Breeze"' > /dev/null
row "$y" > "$EVIDENCE/admin-row.json"
jq -e --argjson s "$s" '.companionId == $s and .companionStatus == "APPROVAL_PENDING" and .message == "We arrive late on Saturday"' "$EVIDENCE/admin-row.json" > /dev/null
mail $adm@example.test "New Booking request" > /dev/null
mail $own@example.test "New Booking request" > /dev/null
mail $cust@example.test "Booking request" > /dev/null
test "$(emails $cust "Booking request")" = 1

step "Both accept" "The customer pays the yacht's side: one hold for the trip's total covers both. An installed app pays the skipper's side too and is told it worked, without a second hold. The admin accepts the yacht: Nausys holds it, and nothing else happens. The skipper accepts: the card is charged once, both sides are paid, Nausys books the yacht, the customer gets one email, and each owner is owed their own price."
pay "$y"
pay "$s"
one_sale "$y" "$s"
sales_of "$y" "$s" > "$EVIDENCE/one-sale.json"
test "$(db "select count(distinct braintree_id) || ' ' || count(braintree_id) from skp_booking where id in ($y, $s)")" = "1 2"
for side in $y $s; do details "$side" | jq -e --arg total "$(total "$y" "$s")" '(.paymentTotal / 100) == ($total | tonumber)' > /dev/null; done
api --as $own GET "/api/business/bookings/$s" | jq -e '.offer.total > 0 and .paymentTotal == null' > /dev/null
approve $adm "$y"
wait_for 10 nausys_shows 05.06.2027 OPTION
test "$(stored "$y" "$s")" = "$unpaid $waiting"
uncharged "$y"
row "$y" | jq -e '.cardAuthorized == true' > /dev/null
held_for_skipper() { row "$1" | tee "$EVIDENCE/held-for-skipper.json" | jq -e '.supplierProgress == "HELD" and (.supplierTask | contains("skipper"))' > /dev/null; }
wait_for 10 held_for_skipper "$y"
test "$(emails $cust "Booking request approved")" = 0
approve $own "$s"
wait_for 10 trip_is "$y" "$s" "$paid $paid"
test "$(times settles "$p-$y")" = 1
wait_for 10 nausys_shows 05.06.2027 RESERVATION
mail $cust@example.test "Booking request approved" > "$EVIDENCE/mail-approved.json"
test "$(emails $cust "Booking request approved")" = 1
details "$y" | jq -e '.companion.bookStatus == "APPROVED" and .companion.endsWithThisBooking == false' > /dev/null
owed() { api --as $adm GET /api/admin/payouts | jq -c --argjson y "$1" --argjson s "$2" '[.[] | select(.bookingId == $y or .bookingId == $s) | {bookingId, amount}] | sort_by(.bookingId)'; }
shares() { db "select json_agg(json_build_object('bookingId', id, 'amount', amount) order by id) from skp_booking where id in ($1)" | jq -c .; }
owed "$y" "$s" | tee "$EVIDENCE/payouts.json" | grep -qxF "$(shares "$y, $s")"

step "Cancel after the charge" "The skipper cancels their side of that trip: the yacht stays booked and paid, and once the bank settled the charge only the skipper's total is refunded; only the yacht's owner is still owed. Of another charged trip the customer cancels both sides before it settles: the charge is voided once and nothing is refunded. In a third the skipper cancels and is refunded, then the yacht is canceled too: a second refund gives back exactly the yacht's total."
api --as $own PUT /api/bookings/$s/cancel > /dev/null
test "$(stored "$y" "$s")" = "$paid CANCELED|PAYMENT_CONFIRMED"
stub_cards "settled/$p-$y" -X POST > /dev/null
refunded() { test "$(db "select count(*) from skp_booking where id in ($(IFS=,; echo "$*")) and refunded_at is not null")" = $#; }
wait_for 20 refunded "$s"
refunds_of "$p-$y" | tee "$EVIDENCE/partial-refund.json" | grep -qxF "[\"$(total "$s")\"]"
test "$(times voids "$p-$y")" = 0
test "$(db "select refund_amount is null and refunded_at is null from skp_booking where id = $y")" = t
test "$(owed "$y" "$s")" = "$(shares "$y")"
nausys_shows 05.06.2027 RESERVATION
read -r y s <<< "$(trip "$yid" 2027-06-05 2027-06-07)"
pay "$y"
approve $adm "$y"
approve $own "$s"
test "$(stored "$y" "$s")" = "$paid $paid"
api --as $cust PUT /api/bookings/$y/cancel > /dev/null
api --as $cust PUT /api/bookings/$s/cancel > /dev/null
wait_for 20 refunded "$y" "$s"
test "$(times voids "$p-$y") $(refunds_of "$p-$y")" = "1 []"
read -r y s <<< "$(trip "$yid" 2027-06-05 2027-06-07)"
pay "$y"
approve $adm "$y"
approve $own "$s"
stub_cards "settled/$p-$y" -X POST > /dev/null
api --as $own PUT /api/bookings/$s/cancel > /dev/null
wait_for 20 refunded "$s"
api --as $adm PUT /api/bookings/$y/cancel > /dev/null
wait_for 20 refunded "$y"
refunds_of "$p-$y" | tee "$EVIDENCE/two-refunds.json" | grep -qxF "[\"$(total "$s")\",\"$(total "$y")\"]"
test "$(owed "$y" "$s")" = '[]'

ended() { uncharged "$1"; test "$(times voids "$p-$1")" = 1; }

step "Pay in between" "The skipper accepts a second trip first. Only then does the customer give a card, from the skipper's side, and it is held for the whole trip. The admin accepts the yacht: Nausys books it and the card is charged. A third trip is accepted by both without a card: the customer has 24 hours, and pays."
read -r y s <<< "$(trip "$breeze" 2027-06-07 2027-06-09)"
approve $own "$s"
test "$(at_nausys 07.06.2027)" = '[]'
pay "$s"
one_sale "$y" "$s"
uncharged "$s"
test "$(stored "$y" "$s")" = "$waiting $unpaid"
approve $adm "$y"
wait_for 10 trip_is "$y" "$s" "$paid $paid"
test "$(times settles "$p-$s")" = 1
wait_for 10 nausys_shows 07.06.2027 RESERVATION
read -r y s <<< "$(trip "$yid" 2027-06-09 2027-06-10)"
approve $adm "$y"
test "$(db "select count(*) from skp_booking where id in ($y, $s) and payment_due_at is not null")" = 0
approve $own "$s"
test "$(stored "$y" "$s")" = "$unpaid $unpaid"
due_in_a_day "$y" "$s"
details "$s" | jq -e '.paymentDueAt != null and .companion.endsWithThisBooking and (.actions | index("PAY") != null)' > /dev/null
pay "$y"
test "$(stored "$y" "$s")" = "$paid $paid"
one_sale "$y" "$s"

step "One side refuses" "The admin accepts Stub Breeze and the skipper says no: the yacht is canceled too, the hold on the card is released once, Nausys gets it back, and the admin gets an email. Then the skipper accepts a trip whose yacht the admin refuses: the skipper's side is canceled too and the skipper gets the email."
read -r y s <<< "$(trip "$breeze" 2027-06-19 2027-06-21)"
pay "$y"
approve $adm "$y"
api --as $own PUT /api/bookings/$s/reject > /dev/null
test "$(stored "$y" "$s")" = "$canceled REJECTED|PAYMENT_PENDING"
ended "$y"
test "$(at_nausys 19.06.2027)" = '["STORNO"]'
mail $adm@example.test "A booking was canceled" > "$EVIDENCE/mail-canceled.json"
jq -e '.HTML | contains("The booking for 2027-06-19 to 2027-06-21 was canceled.")' "$EVIDENCE/mail-canceled.json" > /dev/null
read -r y s <<< "$(trip "$yid" 2027-06-19 2027-06-21)"
pay "$y"
approve $own "$s"
api --as $adm PUT /api/bookings/$y/reject > /dev/null
test "$(stored "$y" "$s")" = "REJECTED|PAYMENT_PENDING $canceled"
ended "$y"
mail $own@example.test "A booking was canceled" > /dev/null

step "Customer cancels" "The customer cancels the skipper's side of a trip nobody accepted yet, and of one the skipper accepted; then the skipper cancels one they accepted. The yacht's side is canceled too each time, and the card is not charged."
read -r y s <<< "$(trip "$yid" 2027-06-19 2027-06-21)"
pay "$y"
api --as $cust PUT /api/bookings/$s/cancel > /dev/null
test "$(stored "$y" "$s")" = "$canceled $canceled"
ended "$y"
for canceler in $cust $own; do
  read -r y s <<< "$(trip "$yid" 2027-06-19 2027-06-21)"
  pay "$y"
    approve $own "$s"
  api --as $canceler PUT /api/bookings/$s/cancel > /dev/null
  test "$(stored "$y" "$s")" = "$canceled $canceled"
  ended "$y"
done

step "Unanswered" "The admin accepts the yacht of a trip and the skipper does not answer for 25 hours: both sides are canceled."
read -r y s <<< "$(trip "$yid" 2027-06-21 2027-06-23)"
pay "$y"
approve $adm "$y"
db "update skp_booking set inserted_at = inserted_at - interval '25 hours' where id in ($y, $s)" > /dev/null
wait_for 20 eval 'test "$(stored "$y" "$s")" = "$canceled $canceled"'
ended "$y"

step "Refuse" "Trips with the two products swapped, an unknown yacht, a yacht without a marina or a side that is taken answer 404 (the taken skipper side with a real yacht quote), an expired quote 409, the skipper's own trip 403; one without guests, one with a yacht outside the skipper's departure area, one with a skipper who departs only from a sibling marina in the yacht's region, one with a skipper who only cruises around the yacht's region and one with a deckhand answer 400. None of them books anything."
far=$(search-product yacht $p-far --region $p-reg --location $p-far-marina --days 2027-06-01..2027-06-30:200)
deck=$(search-product skipper $p-deck --types DECKHAND --region Attica --days 2027-06-01..2027-06-30:100)
account $p-sib business > /dev/null
account $p-cruise business > /dev/null
sib=$(search-product skipper $p-sib --types SKIPPER --region Attica --location $p-sib-marina --days 2027-06-01..2027-06-30:100)
cruise=$(search-product skipper $p-cruise --types SKIPPER --region $p-reg --location $p-far-marina --days 2027-06-01..2027-06-30:100)
api --as $p-cruise --json "$(jq -nc --arg a "$(place ref Attica)" '{areas: [$a]}')" PUT /api/business/listings/skippers/$cruise/cruising-areas > /dev/null
count() { db "select count(*) from skp_booking where product_fk in ($breeze, $yid, $sid, $far, $deck, $sib, $cruise)"; }
before=$(count)
ask() { api --as "$1" --expect "$2" --json "$3" POST /api/bookings/trips > /dev/null; }
ask $cust 404 "$(trip_body "$sid" "$yid" 2027-06-20 2027-06-22)"
ask $cust 404 "$(trip_body 999999999 "$sid" 2027-06-20 2027-06-22)"
ask $cust 404 "$(trip_body "$yid" "$sid" 2027-06-05 2027-07-02)"
ask $cust 404 "$(trip_body "$yid" "$sid" 2027-06-30 2027-07-02)"
api --as $cust --expect 404 --json "$(trip_body "$yid" "$sid" 2027-06-07 2027-06-09 "$(yacht quote $cust "$yid" 2027-06-07 2027-06-09 4)")" POST /api/bookings/trips > "$EVIDENCE/trip-skipper-taken.json"
stale=$(yacht quote $cust "$yid" 2027-06-20 2027-06-22 4 "$sid")
db "update skp_quote set expires_at = now() - interval '1 minute' where id = '$stale'" > /dev/null
api --as $cust --expect 409 --json "$(trip_body "$yid" "$sid" 2027-06-20 2027-06-22 "$stale")" POST /api/bookings/trips > "$EVIDENCE/trip-stale-quote.json"
ask $own 403 "$(trip_body "$yid" "$sid" 2027-06-20 2027-06-22 "$(yacht quote $cust "$yid" 2027-06-20 2027-06-22 4 "$sid")")"
ask $cust 400 "$(trip_body "$yid" "$sid" 2027-06-20 2027-06-22 "$(yacht quote $cust "$yid" 2027-06-20 2027-06-22 4 "$sid")" | jq -c 'del(.guests)')"
ask $cust 400 "$(trip_body "$far" "$sid" 2027-06-20 2027-06-22 "$(yacht quote $cust "$far" 2027-06-20 2027-06-22 4)")"
ask $cust 400 "$(trip_body "$yid" "$deck" 2027-06-20 2027-06-22 "$(yacht quote $cust "$yid" 2027-06-20 2027-06-22 4)")"
api --as $cust --expect 400 --json "$(trip_body "$yid" "$sib" 2027-06-20 2027-06-22 "$(yacht quote $cust "$yid" 2027-06-20 2027-06-22 4)")" POST /api/bookings/trips > "$EVIDENCE/trip-sibling.json"
api --as $cust --expect 400 --json "$(trip_body "$yid" "$cruise" 2027-06-20 2027-06-22 "$(yacht quote $cust "$yid" 2027-06-20 2027-06-22 4)")" POST /api/bookings/trips > "$EVIDENCE/trip-cruising-only.json"
api --as $cust --expect 400 --json "$(trip_body "$far" "$sid" 2027-06-20 2027-06-22 "$(yacht quote $cust "$far" 2027-06-20 2027-06-22 4)")" POST /api/bookings/trips > "$EVIDENCE/trip-uncovered.json"
yacht departure "$yid" none > /dev/null
ask $cust 404 "$(trip_body "$yid" "$sid" 2027-06-20 2027-06-22)"
test "$(count)" = "$before"

step "Eligible skippers" "For the yacht's trip from its marina on 20-22 June the customer is offered the Attica skipper at the trip's price, and not the deckhand, the sibling marina's skipper or the cruising-only one; the skipper's owner is not offered their own listing; a yacht with its own skipper gets none, a point the yacht does not leave from 404 and a region 400."
yacht departure "$yid" "$(place ref "$p-marina" | cut -d: -f2)"
ours=$(jq -nc '[$ARGS.positional[]|tonumber]' --args "$sid" "$deck" "$sib" "$cruise")
offered() { api --as "$1" GET "/api/product/yachts/$yid/skippers?departure=$(place ref "$p-marina")&from=2027-06-20&to=2027-06-22&guests=4&size=100${2:-}"; }
offered $cust > "$EVIDENCE/eligible-skippers.json"
jq -e --argjson ours "$ours" --argjson sid "$sid" '[.content[] | select(.id as $i | $ours | index($i)) | {id, amount: .offer.amount, basis: .priceBasis}] == [{id: $sid, amount: 200, basis: "TRIP"}]' "$EVIDENCE/eligible-skippers.json" > /dev/null
offered $own | jq -e --argjson sid "$sid" 'all(.content[]; .id != $sid)' > /dev/null
db "update skp_yacht set charter_type = 'SKIPPERED' where id = $yid" > /dev/null
offered $cust | jq -e '.content == [] and .page.totalElements == 0' > /dev/null
db "update skp_yacht set charter_type = 'BAREBOAT' where id = $yid" > /dev/null
api --as $cust --expect 404 GET "/api/product/yachts/$yid/skippers?departure=$(place ref "Kos Marina")&from=2027-06-20&to=2027-06-22&guests=4" > /dev/null
api --as $cust --expect 400 GET "/api/product/yachts/$yid/skippers?departure=$(place ref Attica)&from=2027-06-20&to=2027-06-22&guests=4" > /dev/null

step "Consent" "The customer's overview of yacht for 27-29 June with the Attica skipper quotes the yacht and the skipper's 200 together, and a deckhand 404. The skipper raises those days to 150 a day: the trip with the old quote answers 409 quote.changed and books neither. A fresh overview shows 300. The yacht then raises those nights by 50: that quote answers 409 quote.changed and books neither, and the next overview shows the yacht at 500 with the skipper at 300; the trip books at both. A quote without the skipper, one for another skipper, and a trip quote used to book the yacht alone answer 409 and book nothing."
yacht departure "$yid" "$(place ref "$p-marina" | cut -d: -f2)"
account $p-alt business > /dev/null
alt=$(search-product skipper $p-alt --types SKIPPER --region Attica --days 2027-06-01..2027-06-30:100)
overview() { api --as $cust "${@:2}" GET "/api/bookings/overview?product=$yid&from=2027-06-27&to=2027-06-29&guests=4${1:+&skipper=$1}"; }
overview "$sid" > "$EVIDENCE/consent-overview.json"
jq -e '.skipperOffer.amount == 200 and .skipperOffer.total >= 200 and .offer.amount == 400 and (.quote.id | length) > 0' "$EVIDENCE/consent-overview.json" > /dev/null
overview "$deck" --expect 404 > /dev/null
overview "" | jq -e '.skipperOffer == null' > /dev/null
before=$(count)
old=$(jq -r .quote.id "$EVIDENCE/consent-overview.json")
db "update skp_availability_date set amount = 150 where date between '2027-06-27' and '2027-06-29' and availability_fk in (select id from skp_availability where product_fk = $sid)" > /dev/null
api --as $cust --expect 409 --json "$(trip_body "$yid" "$sid" 2027-06-27 2027-06-29 "$old")" POST /api/bookings/trips | tee "$EVIDENCE/consent-skipper-rate-changed.json" | jq -e 'tostring | contains("quote.changed")' > /dev/null
test "$(count)" = "$before"
overview "$sid" > "$EVIDENCE/consent-fresh-overview.json"
jq -e '.skipperOffer.amount == 300 and .offer.amount == 400' "$EVIDENCE/consent-fresh-overview.json" > /dev/null
db "update skp_availability_date set amount = amount + 50 where date between '2027-06-27' and '2027-06-28' and availability_fk in (select id from skp_availability where product_fk = $yid)" > /dev/null
api --as $cust --expect 409 --json "$(trip_body "$yid" "$sid" 2027-06-27 2027-06-29 "$(jq -r .quote.id "$EVIDENCE/consent-fresh-overview.json")")" POST /api/bookings/trips | tee "$EVIDENCE/consent-yacht-rate-changed.json" | jq -e 'tostring | contains("quote.changed")' > /dev/null
test "$(count)" = "$before"
overview "$sid" > "$EVIDENCE/consent-yacht-fresh-overview.json"
jq -e '.skipperOffer.amount == 300 and .offer.amount == 500' "$EVIDENCE/consent-yacht-fresh-overview.json" > /dev/null
api --as $cust --expect 409 --json "$(trip_body "$yid" "$sid" 2027-06-27 2027-06-29 "$(yacht quote $cust "$yid" 2027-06-27 2027-06-29 4)")" POST /api/bookings/trips > "$EVIDENCE/consent-solo-quote.json"
api --as $cust --expect 409 --json "$(trip_body "$yid" "$sid" 2027-06-27 2027-06-29 "$(yacht quote $cust "$yid" 2027-06-27 2027-06-29 4 "$alt")")" POST /api/bookings/trips > "$EVIDENCE/consent-other-skipper.json"
api --as $cust --expect 409 --json "$(jq -nc --argjson y "$yid" --arg q "$(yacht quote $cust "$yid" 2027-06-27 2027-06-29 4 "$sid")" '{product: $y, from: "2027-06-27", to: "2027-06-29", guests: 4, quote: $q}')" POST /api/bookings > "$EVIDENCE/consent-trip-quote-alone.json"
test "$(count)" = "$before"
read -r y s <<< "$(api --as $cust --expect 201 --json "$(trip_body "$yid" "$sid" 2027-06-27 2027-06-29 "$(jq -r .quote.id "$EVIDENCE/consent-yacht-fresh-overview.json")")" POST /api/bookings/trips | jq -er '"\(.yachtBookingId) \(.skipperBookingId)"')"
db "select product || ' ' || amount || ' ' || total from skp_booking where id in ($y, $s) order by product desc" | tee "$EVIDENCE/consent-booked.txt"
test "$(db "select amount from skp_booking where id = $s")" = 300
test "$(db "select amount from skp_booking where id = $y")" = 500
