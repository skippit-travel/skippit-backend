# An admin moves a Nausys yacht's bookings to Skippit's own calendar: sales stop until the admin resumes them, old quotes are refused, earlier bookings keep their nights and still act through Nausys.
# touches: src/main/java/com/skippit/yacht/YachtListingService.java src/main/java/com/skippit/yacht/AdminYachtsRest.java src/main/java/com/skippit/yacht/Yacht.java src/main/java/com/skippit/yacht/YachtOffers.java src/main/java/com/skippit/booking/BookingService.java src/main/java/com/skippit/booking/Quote.java src/main/java/com/skippit/provider/YachtSupply.java src/main/java/com/skippit/provider/YachtImporter.java src/main/java/com/skippit/nausys/NausysBookingProvider.java
# covers: PUT /api/admin/yachts/{yachtId}, POST /api/admin/yachts/{yachtId}/references, POST /api/admin/yachts/{yachtId}/resume, GET /api/bookings/overview, POST /api/bookings, PUT /api/bookings/{bookingId}/cancel, POST /api/admin/bookings/{bookingId}/supplier-check
# expects: changing a listing's booking source pauses its sales and raises its source version: it leaves search and its trips cannot be quoted or booked (AdminYachtsRest.java: put, link; YachtListingService.java: update, link; Yacht.java: isSellable; YachtOffers.java: find) -> Switch the booking source
# expects: once resumed, a quote from before the switch answers 409 quote.changed, the nights of an earlier booking stay taken, and a new booking goes through the new source without a Nausys call (BookingService.java: yachtTerms; Quote.java: sameTerms; YachtSupply.java: provider) -> Resume on the local calendar
# expects: a booking made before the switch still acts through Nausys: an admin's check reads its option there, and canceling it releases the option there (YachtSupply.java: provider, check, release; NausysBookingProvider.java: check, release) -> Earlier booking stays with Nausys
# expects: switching back to Nausys may resume only once Nausys blocks every later booking made through another source (AdminYachtsRest.java: resume; YachtListingService.java: resume) -> Switch back
# expects: a yacht Nausys books always needs approval, even when its listing still says instant booking from a local source (BookingService.java: yachtOverview, request; YachtSupply.java: books) -> Switch back
# shares: nausys-data: Stub Breeze's source, its June 2027 days and the stub's reservations

p=verify-yacht-switch-$$
adm=$p-adm cust=$p-cust other=$p-other
conn=""
breeze=$(yacht nausys 4001)
test -n "$breeze"
nausys=$(yacht nausys-connection)
mine="select b.id from skp_booking b join skp_user u on u.id = b.user_fk where u.email in ('$cust@example.test', '$other@example.test')"
stub="http://localhost:$NAUSYS_STUB_PORT"

cleanup() {
  db "update skp_availability set require_approval = true where product_fk = $breeze" > /dev/null || true
  db "update skp_yacht set booking_connection_fk = $nausys, specs_connection_fk = $nausys, presentation_connection_fk = $nausys, paused = null where id = $breeze" > /dev/null || true
  curl -fsS -X POST "$stub/stub/reset" > /dev/null || true
  api --as $adm POST /api/admin/nausys/sync/reservations > /dev/null || true
  db "delete from skp_nausys_reservation where booking_id in ($mine)" > /dev/null || true
  db "delete from skp_booking where id in ($mine)" > /dev/null || true
  [[ -z "$conn" ]] || yacht forget "$conn" || true
}

account $adm admin > /dev/null
account $cust user > /dev/null
account $other user > /dev/null
curl -fsS -X POST "$stub/stub/reset" > /dev/null
api --as $adm POST /api/admin/nausys/sync/reservations > /dev/null
booking_calls() { curl -fsS "$stub/stub/calls" | jq '[to_entries[] | select(.key | startswith("booking/")) | .value] | add // 0'; }
at_nausys() { curl -fsS "$stub/stub/reservations" | jq -c --arg from "$1" '[.[] | select(.from == $from) | .reservationStatus]'; }
listing() { api --as $adm GET /api/admin/yachts | jq --argjson id "$breeze" '.[] | select(.id == $id)'; }
source_to() { api --as $adm --json "$(listing | jq -c --argjson s "$1" '{status, manager, owner, charterType, maxPersons, specsSource, presentationSource, bookingSource: $s}')" PUT /api/admin/yachts/$breeze; }
request() { jq -nc --argjson y "$breeze" --arg f "$1" --arg t "$2" --arg q "$3" '{product: $y, from: $f, to: $t, guests: 4, quote: $q}'; }
overview() { api --as "$1" "${@:4}" GET "/api/bookings/overview?product=$breeze&from=$2&to=$3&guests=4"; }

step "Switch the booking source" "The customer's request for 5-12 June is approved, so Nausys holds an option, and another customer takes a quote for 15-22 June. The admin links Stub Breeze to a local connection and makes it the booking source: sales pause and the source version rises, Stub Breeze leaves search, and the quote's trip can be neither quoted nor booked."
first=$(api --as $cust --expect 201 --json "$(request 2027-06-05 2027-06-12 "$(yacht quote $cust "$breeze" 2027-06-05 2027-06-12 4)")" POST /api/bookings | jq -er .bookingId)
api --as $adm PUT /api/bookings/$first/approve | jq -e '.bookStatus == "APPROVED"' > /dev/null
test "$(at_nausys 05.06.2027)" = '["OPTION"]'
early=$(yacht quote $other "$breeze" 2027-06-15 2027-06-22 4)
before=$(listing | jq .bookingSourceVersion)
conn=$(yacht connection $adm LOCAL "$p")
api --as $adm --json "$(jq -nc --argjson c "$conn" --arg k "$p-breeze" '{connection: $c, scope: "", key: $k}')" POST /api/admin/yachts/$breeze/references > /dev/null
source_to "$conn" > "$EVIDENCE/switched.json"
jq -e --argjson c "$conn" --argjson n "$nausys" --argjson v "$before" '.bookingSource == $c and .specsSource == $n and .paused == "SOURCE_SWITCH"
  and .bookingSourceVersion == $v + 1 and (.sellable | not)' "$EVIDENCE/switched.json" > /dev/null
api GET "/api/search/yachts?size=100&place=$(place ref Athens)" | jq -e --argjson id "$breeze" 'all(.content[]; .id != $id)' > /dev/null
overview $other 2027-06-15 2027-06-22 --expect 404 > /dev/null
api --as $other --expect 404 --json "$(request 2027-06-15 2027-06-22 "$early")" POST /api/bookings > /dev/null

step "Resume on the local calendar" "The admin resumes sales. The quote from before the switch answers 409 quote.changed, 5-12 June stays taken, and a fresh quote for 15-22 June books through the local connection with no Nausys call, also when the admin approves it."
api --as $adm POST /api/admin/yachts/$breeze/resume | jq -e '.paused == null and .sellable' > /dev/null
api --as $other --expect 409 --json "$(request 2027-06-15 2027-06-22 "$early")" POST /api/bookings | jq -c '{status, message}' > "$EVIDENCE/old-quote.json"
jq -e '.message | contains("quote.changed")' "$EVIDENCE/old-quote.json" > /dev/null
overview $other 2027-06-05 2027-06-12 --expect 404 > /dev/null
calls=$(booking_calls)
second=$(api --as $other --expect 201 --json "$(request 2027-06-15 2027-06-22 "$(yacht quote $other "$breeze" 2027-06-15 2027-06-22 4)")" POST /api/bookings | jq -er .bookingId)
api --as $adm PUT /api/bookings/$second/approve | jq -e '.bookStatus == "APPROVED"' > /dev/null
test "$(db "select booking_connection_fk from skp_booking where id = $second")" = "$conn"
test "$(booking_calls)" = "$calls"
echo "Nausys booking calls before $calls, after $(booking_calls)" > "$EVIDENCE/local-calls.txt"

step "Earlier booking stays with Nausys" "The 5-12 June booking still names Nausys: the admin's check reads its option there, and when the customer cancels it Nausys releases the option."
test "$(db "select booking_connection_fk from skp_booking where id = $first")" = "$nausys"
api --as $adm POST /api/admin/bookings/$first/supplier-check | tee "$EVIDENCE/old-check.json" | jq -e '.status == "HELD" and (.reference | length > 0)' > /dev/null
api --as $cust PUT /api/bookings/$first/cancel > /dev/null
test "$(at_nausys 05.06.2027)" = '["STORNO"]'

step "Switch back" "The admin makes Nausys the booking source again. Resuming answers 409 while the local 15-22 June booking is not blocked at Nausys; once that booking is canceled, sales resume through Nausys. Although the listing still says instant booking, its overview, a new request and the answer to it need approval, since Nausys must hold the yacht first."
source_to "$nausys" | jq -e '.paused == "SOURCE_SWITCH"' > /dev/null
api --as $adm --expect 409 POST /api/admin/yachts/$breeze/resume | jq -c '{status, message}' > "$EVIDENCE/resume-refused.json"
jq -e --arg b "$second" '.message | contains($b)' "$EVIDENCE/resume-refused.json" > /dev/null
api --as $other PUT /api/bookings/$second/cancel > /dev/null
api --as $adm POST /api/admin/yachts/$breeze/resume | jq -e --argjson n "$nausys" '.paused == null and .sellable and .bookingSource == $n' > /dev/null
db "update skp_availability set require_approval = false where product_fk = $breeze" > /dev/null
overview $cust 2027-06-15 2027-06-22 | jq -e '.requireApproval == true' > /dev/null
third=$(api --as $cust --expect 201 --json "$(request 2027-06-15 2027-06-22 "$(yacht quote $cust "$breeze" 2027-06-15 2027-06-22 4)")" POST /api/bookings | tee "$EVIDENCE/approval-created.json" | jq -er 'select(.requireApproval == true) | .bookingId')
test "$(db "select require_approval || ':' || book_status from skp_booking where id = $third")" = "true:APPROVAL_PENDING"
