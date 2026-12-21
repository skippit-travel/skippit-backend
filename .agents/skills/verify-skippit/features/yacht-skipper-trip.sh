# A customer asks for a yacht and a skipper as one trip. It stands only once both accept, and until then whatever ends one side ends the other.
# touches: local-stack/stubs/braintree/server.py src/main/java/com/skippit/booking/BookingService.java src/main/java/com/skippit/booking/Booking.java src/main/java/com/skippit/booking/BookingRepository.java src/main/java/com/skippit/booking/BookingsRest.java src/main/java/com/skippit/booking/CreateTripDto.java src/main/java/com/skippit/skipper/SkipperService.java src/main/java/com/skippit/yacht/YachtRest.java src/main/java/com/skippit/booking/CompanionBookingResponse.java src/main/java/com/skippit/booking/BookingDetailsResponse.java src/main/java/com/skippit/booking/AdminBookingResponse.java src/main/java/com/skippit/payment/CheckoutService.java src/main/resources/db/migration/V25__yacht_skipper_trips.sql
# covers: POST /api/bookings/trips, GET /api/product/yachts/{id}/skippers, GET /api/bookings/{bookingId}, GET /api/admin/bookings, PUT /api/bookings/{bookingId}/approve, PUT /api/bookings/{bookingId}/reject, PUT /api/bookings/{bookingId}/cancel, POST /api/payments/braintree/checkout, job BookingRequestExpirer.expireRequests
# expects: one request makes a pending booking of the yacht and one of the skipper for the same dates and guests, also when the skipper takes instant bookings; both bookings store the yacht's departure point and both get the message (BookingService.java: createTrip, request; BookingsRest.java: createTrip) -> Request
# expects: the customer gets one email, the admins and the skipper get the host's (BookingService.java: createTrip, announceRequest) -> Request
# expects: each booking names the other one, what it booked, its status and whether they end together, and the admin's list names it too (CompanionBookingResponse.java: from; BookingDetailsResponse.java: from; AdminBookingResponse.java: from) -> Request
# expects: after the yacht side accepts, the yacht is only held at Nausys, no card is charged, the customer hears nothing, and the admin sees it held for the skipper's answer (BookingService.java: approve, settleApproval; SupplierWorkflow.java: observe, chargeable) -> Both accept
# expects: once the other side accepts too, the yacht's card is captured, the yacht is booked at Nausys, then the skipper's card is captured, and the customer gets one email (BookingService.java: approve, settleApproval; SupplierWorkflow.java: plan, companionCapture) -> Both accept
# expects: a skipper's card given before a Nausys yacht is booked is only authorized, and is captured once the customer pays the yacht and Nausys books it (Booking.java: awaitsApproval; CheckoutService.java: checkout; SupplierWorkflow.java: companionCapture) -> Pay in between
# expects: a Nausys yacht whose card cannot be captured stays held for another card, and the skipper's card is not charged (SupplierWorkflow.java: captured) -> Cards refused
# expects: a skipper whose card cannot be charged leaves the trip approved when the yacht is paid, so that the customer can give another card, and otherwise refuses the last approval with 502 (BookingService.java: settleApproval) -> Cards refused
# expects: a skipper's capture that gets no answer after the Nausys yacht is booked keeps the authorization, and the recovery job captures it on a later pass (SupplierWorkflow.java: captureOnce, companionCapture; BookingRepository.java: findIdsWithSupplierWork) -> Cards refused
# expects: a side that says no cancels the other one, voids its card, releases its yacht at Nausys and tells its host (BookingService.java: changeStatus, emailHostsAfterCommit) -> One side refuses
# expects: the customer who cancels one side before both accepted cancels both (BookingService.java: cancel, changeStatus) -> Customer cancels
# expects: one side left unanswered for 24 hours cancels both, also when the other side accepted (BookingService.java: expireRequest, changeStatus) -> Unanswered
# expects: once both accepted, canceling one side leaves the other (Booking.java: isUndecidedTrip) -> Cancel after both accepted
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

step "Both accept" "The customer gives a card for each side. The admin accepts the yacht: Nausys holds it, and nothing else happens. The skipper accepts: both cards are charged, Nausys books the yacht, and the customer gets one email."
pay "$y"
pay "$s"
approve $adm "$y"
test "$(stored "$y" "$s")" = "APPROVED|PAYMENT_PENDING $waiting"
test "$(at_nausys 05.06.2027)" = '["OPTION"]'
uncharged "$y" "$s"
row "$y" | jq -e '.cardAuthorized == true' > /dev/null
row "$y" | tee "$EVIDENCE/held-for-skipper.json" | jq -e '.supplierProgress == "HELD" and (.supplierTask | contains("skipper"))' > /dev/null
test "$(emails $cust "Booking request approved")" = 0
approve $own "$s"
trip_is() { test "$(stored "$1" "$2")" = "$3"; }
wait_for 10 trip_is "$y" "$s" "$paid $paid"
card settles "$y"
card settles "$s"
test "$(at_nausys 05.06.2027)" = '["RESERVATION"]'
mail $cust@example.test "Booking request approved" > "$EVIDENCE/mail-approved.json"
test "$(emails $cust "Booking request approved")" = 1
details "$y" | jq -e '.companion.bookStatus == "APPROVED" and .companion.endsWithThisBooking == false' > /dev/null

step "Cancel after both accepted" "The skipper cancels their side of that trip: the yacht stays booked and paid."
api --as $own PUT /api/bookings/$s/cancel > /dev/null
test "$(stored "$y" "$s")" = "$paid CANCELED|PAYMENT_CONFIRMED"
test "$(at_nausys 05.06.2027)" = '["RESERVATION"]'

ended() { uncharged "$@"; for id in "$@"; do card voids "$id"; done; }

step "Pay in between" "The skipper accepts a second trip first. Only then does the customer give a card for the skipper, and it is not charged. The admin accepts the yacht without a card: Nausys holds it and the skipper's card waits. Once the customer pays the yacht, Nausys books it and both cards are charged."
read -r y s <<< "$(trip "$breeze" 2027-06-07 2027-06-09)"
approve $own "$s"
test "$(at_nausys 07.06.2027)" = '[]'
pay "$s"
uncharged "$s"
test "$(stored "$y" "$s")" = "$waiting APPROVED|PAYMENT_PENDING"
approve $adm "$y"
wait_for 10 bash -c "test \"\$(curl -fsS $stub/stub/reservations | jq -c '[.[] | select(.from == \"07.06.2027\") | .reservationStatus]')\" = '[\"OPTION\"]'"
uncharged "$s"
test "$(stored "$y" "$s")" = "APPROVED|PAYMENT_PENDING APPROVED|PAYMENT_PENDING"
pay "$y"
wait_for 10 trip_is "$y" "$s" "$paid $paid"
card settles "$s"
test "$(at_nausys 07.06.2027)" = '["RESERVATION"]'

step "Cards refused" "The Nausys yacht's card cannot be captured once both sides accept: Nausys still holds the yacht for another card and the skipper's card is not charged; canceling the yacht releases it. In another trip the skipper's card cannot be charged: the trip is approved, the yacht is paid, and the customer pays the skipper with another card. When the local yacht is not paid either, the last approval answers 502. In a Stub Breeze trip for 24-26 June the skipper's first capture gets no answer after Nausys books the yacht: the authorization is kept and the recovery job captures it later, without a void."
read -r y s <<< "$(trip "$breeze" 2027-06-10 2027-06-12)"
pay "$y" stubnosettle-$y
pay "$s"
approve $adm "$y"
approve $own "$s"
held_again() { row "$1" | jq -e '.supplierProgress == "HELD" and (.supplierTask | contains("pay again"))' > /dev/null; }
wait_for 10 held_again "$y"
test "$(stored "$y" "$s")" = "APPROVED|PAYMENT_PENDING APPROVED|PAYMENT_PENDING"
uncharged "$s"
test "$(at_nausys 10.06.2027)" = '["OPTION"]'
api --as $cust PUT /api/bookings/$y/cancel > /dev/null
wait_for 10 bash -c "test \"\$(curl -fsS $stub/stub/reservations | jq -c '[.[] | select(.from == \"10.06.2027\") | .reservationStatus]')\" = '[\"STORNO\"]'"
api --as $cust PUT /api/bookings/$s/cancel > /dev/null
read -r y s <<< "$(trip "$yid" 2027-06-10 2027-06-12)"
pay "$y"
pay "$s" stubnosettle-$s
approve $own "$s"
approve $adm "$y"
test "$(stored "$y" "$s")" = "$paid APPROVED|PAYMENT_PENDING"
card voids "$s" stubnosettle-$s
card settles "$y"
pay "$s"
test "$(stored "$y" "$s")" = "$paid $paid"
read -r y s <<< "$(trip "$yid" 2027-06-20 2027-06-22)"
pay "$s" stubnosettle-unpaid-$s
approve $adm "$y"
approve $own "$s" --expect 502
test "$(stored "$y" "$s")" = "APPROVED|PAYMENT_PENDING $waiting"
api --as $cust PUT /api/bookings/$s/cancel > /dev/null
read -r y s <<< "$(trip "$breeze" 2027-06-24 2027-06-26)"
pay "$y"
pay "$s" stubflaky-$s
approve $adm "$y"
approve $own "$s"
wait_for 20 trip_is "$y" "$s" "$paid $paid"
test "$(curl -sf "localhost:$BRAINTREE_STUB_PORT/settles" | jq --arg id "stubflaky-$s" '[.[] | select(. == $id)] | length')" = 2
! card voids "$s" stubflaky-$s
db "select kind || ' ' || state from skp_supplier_operation where booking_fk = $y order by inserted_at" | tee "$EVIDENCE/skipper-capture-retried.txt"

step "One side refuses" "The admin accepts Stub Breeze and the skipper says no: the yacht is canceled too, both cards are given back uncharged, Nausys gets it back, and the admin gets an email. Then the skipper accepts a trip whose yacht the admin refuses: the skipper's side is canceled too and the skipper gets the email."
read -r y s <<< "$(trip "$breeze" 2027-06-13 2027-06-15)"
pay "$y"
pay "$s"
approve $adm "$y"
api --as $own PUT /api/bookings/$s/reject > /dev/null
test "$(stored "$y" "$s")" = "$canceled REJECTED|PAYMENT_PENDING"
ended "$y" "$s"
test "$(at_nausys 13.06.2027)" = '["STORNO"]'
mail $adm@example.test "A booking was canceled" > "$EVIDENCE/mail-canceled.json"
jq -e '.HTML | contains("The booking for 2027-06-13 to 2027-06-15 was canceled.")' "$EVIDENCE/mail-canceled.json" > /dev/null
read -r y s <<< "$(trip "$yid" 2027-06-13 2027-06-15)"
pay "$y"
pay "$s"
approve $own "$s"
api --as $adm PUT /api/bookings/$y/reject > /dev/null
test "$(stored "$y" "$s")" = "REJECTED|PAYMENT_PENDING $canceled"
ended "$y" "$s"
mail $own@example.test "A booking was canceled" > /dev/null

step "Customer cancels" "The customer cancels the skipper's side of a trip nobody accepted yet, and of one the skipper accepted; then the skipper cancels one they accepted. The yacht's side is canceled too each time, and neither card is charged."
read -r y s <<< "$(trip "$yid" 2027-06-13 2027-06-15)"
pay "$y"
pay "$s"
api --as $cust PUT /api/bookings/$s/cancel > /dev/null
test "$(stored "$y" "$s")" = "$canceled $canceled"
ended "$y" "$s"
for canceler in $cust $own; do
  read -r y s <<< "$(trip "$yid" 2027-06-13 2027-06-15)"
  pay "$y"
  pay "$s"
  approve $own "$s"
  api --as $canceler PUT /api/bookings/$s/cancel > /dev/null
  test "$(stored "$y" "$s")" = "$canceled $canceled"
  ended "$y" "$s"
done

step "Unanswered" "The admin accepts the yacht of a trip and the skipper does not answer for 25 hours: both sides are canceled."
read -r y s <<< "$(trip "$yid" 2027-06-16 2027-06-18)"
pay "$y"
pay "$s"
approve $adm "$y"
db "update skp_booking set inserted_at = inserted_at - interval '25 hours' where id in ($y, $s)" > /dev/null
wait_for 20 eval 'test "$(stored "$y" "$s")" = "$canceled $canceled"'
ended "$y" "$s"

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
