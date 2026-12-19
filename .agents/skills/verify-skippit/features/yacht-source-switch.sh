# An admin moves a Nausys yacht's bookings to Skippit's own calendar and back: sales stop until the admin confirms the old channel is settled and the new source blocks every commitment, old quotes are refused, earlier bookings keep their nights and still act through Nausys.
# touches: src/main/java/com/skippit/yacht/YachtListingService.java src/main/java/com/skippit/yacht/AdminYachtsRest.java src/main/java/com/skippit/yacht/ResumeYachtDto.java src/main/java/com/skippit/yacht/BookingSourceSwitch.java src/main/java/com/skippit/yacht/VesselOccupancyRepository.java src/main/java/com/skippit/yacht/Yacht.java src/main/java/com/skippit/yacht/YachtOffers.java src/main/java/com/skippit/booking/BookingService.java src/main/java/com/skippit/booking/Quote.java src/main/java/com/skippit/provider/ProviderConnection.java src/main/java/com/skippit/provider/ProviderConnectionService.java src/main/java/com/skippit/provider/YachtSupply.java src/main/java/com/skippit/provider/YachtImporter.java src/main/java/com/skippit/nausys/NausysOccupancy.java src/main/java/com/skippit/nausys/NausysOccupancyStore.java src/main/java/com/skippit/nausys/NausysBookingProvider.java
# covers: PUT /api/admin/yachts/{yachtId}, POST /api/admin/yachts/{yachtId}/references, POST /api/admin/yachts/{yachtId}/resume, POST /api/admin/yacht-connections/{connectionId}/occupancy, GET /api/bookings/overview, POST /api/bookings, PUT /api/bookings/{bookingId}/cancel, POST /api/admin/bookings/{bookingId}/supplier-check
# expects: changing a listing's booking source pauses its sales and raises its source version: it leaves search and its trips cannot be quoted or booked (AdminYachtsRest.java: put, link; YachtListingService.java: update, link; Yacht.java: isSellable; YachtOffers.java: find) -> Switch the booking source
# expects: resuming needs the admin's confirmation of the paused switch's version, that the old channel is closed or shares the calendar, and that every commitment is reconciled; a bare, negative or stale one is refused and the listing stays paused (AdminYachtsRest.java: resume; ResumeYachtDto.java: ResumeYachtDto; YachtListingService.java: resume) -> Resume needs a confirmation, Switch back
# expects: a source that still reads a Nausys calendar must have read it since the switch, and one whose read fails cannot take the yacht's sales back (YachtListingService.java: resume; ProviderConnection.java: readCalendarSince; NausysOccupancy.java: refresh; NausysOccupancyStore.java: recordRead) -> Resume needs a confirmation, Switch back
# expects: once resumed, a quote from before the switch answers 409 quote.changed, the nights of an earlier booking and the dates Nausys sold elsewhere stay taken, and a new booking goes through the new source without a Nausys call (BookingService.java: yachtTerms; Quote.java: sameTerms; YachtSupply.java: provider; YachtOffers.java: find) -> Resume on the local calendar
# expects: the confirmation is recorded with its admin, time, version, old and new source (YachtListingService.java: update, resume; BookingSourceSwitch.java: BookingSourceSwitch) -> Resume on the local calendar, Switch back
# expects: a booking made before the switch still acts through Nausys: an admin's check reads its option there, and canceling it releases the option there (YachtSupply.java: provider, lookup, release; NausysBookingProvider.java: lookup, release) -> Earlier booking stays with Nausys
# expects: switching back to Nausys may resume only once Nausys blocks every later commitment made elsewhere, also across adjacent periods, and a second change during the pause keeps the source that sold before it (YachtListingService.java: update, resume; VesselOccupancyRepository.java: findOfVesselEndingAfter) -> Switch back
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
  db "delete from skp_booking_source_switch where yacht_fk = $breeze" > /dev/null || true
  curl -fsS -X POST "$stub/stub/reset" > /dev/null || true
  yacht nausys-occupancy > /dev/null || true
  db "delete from skp_nausys_reservation where booking_id in ($mine)" > /dev/null || true
  db "delete from skp_supplier_operation where booking_fk in ($mine); delete from skp_booking where id in ($mine)" > /dev/null || true
  [[ -z "$conn" ]] || yacht forget "$conn" || true
}

account $adm admin > /dev/null
account $cust user > /dev/null
account $other user > /dev/null
curl -fsS -X POST "$stub/stub/reset" > /dev/null
yacht nausys-occupancy > /dev/null
sync() { api --as $adm "$@" POST "/api/admin/yacht-connections/$nausys/occupancy" > /dev/null; }
reserve() { curl -fsS -X POST "$stub/stub/reserve" -H 'Content-Type: application/json' -d "$(jq -nc --arg f "$1" --arg t "$2" '{yachtId: 4001, from: $f, to: $t}')" > /dev/null; }
confirm() { jq -nc --argjson v "$1" --arg o "${2:-CLOSED}" --argjson r "${3:-true}" '{bookingSourceVersion: $v, oldChannel: $o, commitmentsReconciled: $r}'; }
resume() { api --as $adm "${@:2}" --json "$1" POST /api/admin/yachts/$breeze/resume; }
switch_row() { db "select coalesce(from_connection_fk::text, 'local') || '>' || coalesce(to_connection_fk::text, 'local') || ' v' || version || ' ' || coalesce(old_channel, '-') || ' ' || coalesce((select email from skp_user where id = acknowledged_by_fk), '-') || ' ' || (acknowledged_at is not null)
  from skp_booking_source_switch where yacht_fk = $breeze order by id desc limit 1"; }
pending() { db "select switched_at from skp_booking_source_switch where yacht_fk = $breeze and acknowledged_at is null"; }
move_switch() { db "update skp_booking_source_switch set switched_at = '$1' where yacht_fk = $breeze and acknowledged_at is null" > /dev/null; }
booking_calls() { curl -fsS "$stub/stub/calls" | jq '[to_entries[] | select(.key | startswith("booking/")) | .value] | add // 0'; }
at_nausys() { curl -fsS "$stub/stub/reservations" | jq -c --arg from "$1" '[.[] | select(.from == $from) | .reservationStatus]'; }
listing() { api --as $adm GET /api/admin/yachts | jq --argjson id "$breeze" '.[] | select(.id == $id)'; }
source_to() { api --as $adm --json "$(listing | jq -c --argjson s "$1" '{status, manager, owner, charterType, maxPersons, specsSource, presentationSource, bookingSource: $s}')" PUT /api/admin/yachts/$breeze; }
request() { jq -nc --argjson y "$breeze" --arg f "$1" --arg t "$2" --arg q "$3" '{product: $y, from: $f, to: $t, guests: 4, quote: $q}'; }
overview() { api --as "$1" "${@:4}" GET "/api/bookings/overview?product=$breeze&from=$2&to=$3&guests=4"; }

step "Switch the booking source" "The customer's request for 5-12 June is approved, so Nausys holds an option, Nausys sells 22-29 June elsewhere, and another customer takes a quote for 15-22 June. The admin links Stub Breeze to a local connection and makes it the booking source: sales pause and the source version rises, Stub Breeze leaves search, and the quote's trip can be neither quoted nor booked."
first=$(api --as $cust --expect 201 --json "$(request 2027-06-05 2027-06-12 "$(yacht quote $cust "$breeze" 2027-06-05 2027-06-12 4)")" POST /api/bookings | jq -er .bookingId)
api --as $adm PUT /api/bookings/$first/approve | jq -e '.bookStatus == "APPROVED"' > /dev/null
test "$(at_nausys 05.06.2027)" = '["OPTION"]'
reserve 22.06.2027 29.06.2027
sync
test "$(db "select count(*) from skp_vessel_occupancy o join skp_yacht y on y.vessel_fk = o.vessel_fk where y.id = $breeze and o.connection_fk = $nausys and o.date_from = '2027-06-22'")" = 1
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

step "Resume needs a confirmation" "Resuming with no confirmation, with commitments not reconciled, with an unknown state of the old channel, or with the version from before the switch is refused. A proper confirmation is refused too while Nausys, which still reads Stub Breeze's calendar, has not read it since the switch: the stack reads it every few seconds, so the recorded switch is moved an hour ahead of every read. The listing stays paused and nothing is recorded as confirmed."
version=$(listing | jq .bookingSourceVersion)
switched=$(pending)
move_switch "$(db "select timestamp '$switched' + interval '1 hour'")"
{
  api --as $adm --expect 400 POST /api/admin/yachts/$breeze/resume | jq -c 'del(.trace, .timestamp)'
  resume "$(confirm "$version" CLOSED false)" --expect 400 | jq -c 'del(.trace, .timestamp)'
  resume "$(jq -nc --argjson v "$version" '{bookingSourceVersion: $v, oldChannel: "OPEN", commitmentsReconciled: true}')" --expect 400 | jq -c 'del(.trace, .timestamp)'
  resume "$(confirm "$before")" --expect 409 | jq -c '{status, message}'
  resume "$(confirm "$version")" --expect 409 | jq -c '{status, message}'
} | tee "$EVIDENCE/resume-refusals.txt" > /dev/null
move_switch "$switched"
# the app hides the reasons of its refusals (Spring's default error body has no message): tell them apart by status and state
test "$(jq -s -c 'map(.status // "validation")' "$EVIDENCE/resume-refusals.txt")" = '[400,"validation",400,409,409]'
grep -q '"code":"must be true"' "$EVIDENCE/resume-refusals.txt"
test "$version" != "$before"
test "$(db "select count(*) from skp_booking_source_switch where yacht_fk = $breeze and acknowledged_at is null and version = $version")" = 1
test "$(db "select count(*) from skp_provider_connection where id = $nausys and (read_at is null or read_at < '$switched'::timestamp + interval '1 hour')")" = 1
listing | jq -e '.paused == "SOURCE_SWITCH" and (.sellable | not)' > /dev/null
test "$(switch_row)" = "$nausys>$conn v$version - - false"

step "Resume on the local calendar" "Nausys reads its calendar again and the admin confirms the switch: Nausys is closed for new sales and every commitment is reconciled. Sales resume and the confirmation is recorded with the admin, the version and both sources. The quote from before the switch answers 409 quote.changed, 5-12 June and the 22-29 June Nausys sold elsewhere stay taken, and a fresh quote for 15-22 June books through the local connection with no Nausys call, also when the admin approves it."
sync
resume "$(confirm "$version")" | jq -e '.paused == null and .sellable' > /dev/null
switch_row | tee "$EVIDENCE/local-confirmation.txt"
test "$(cat "$EVIDENCE/local-confirmation.txt")" = "$nausys>$conn v$version CLOSED $adm@example.test true"
api --as $other --expect 409 --json "$(request 2027-06-15 2027-06-22 "$early")" POST /api/bookings | jq -c '{status, message}' > "$EVIDENCE/old-quote.json"
jq -e '.message | contains("quote.changed")' "$EVIDENCE/old-quote.json" > /dev/null
overview $other 2027-06-05 2027-06-12 --expect 404 > /dev/null
overview $other 2027-06-22 2027-06-29 --expect 404 > /dev/null
calls=$(booking_calls)
second=$(api --as $other --expect 201 --json "$(request 2027-06-15 2027-06-22 "$(yacht quote $other "$breeze" 2027-06-15 2027-06-22 4)")" POST /api/bookings | jq -er .bookingId)
api --as $adm PUT /api/bookings/$second/approve | jq -e '.bookStatus == "APPROVED"' > /dev/null
test "$(db "select booking_connection_fk from skp_booking where id = $second")" = "$conn"
test "$(booking_calls)" = "$calls"
echo "Nausys booking calls before $calls, after $(booking_calls)" > "$EVIDENCE/local-calls.txt"

step "Earlier booking stays with Nausys" "The 5-12 June booking still names Nausys: the admin's check reads its option there, and when the customer cancels it Nausys releases the option."
test "$(db "select booking_connection_fk from skp_booking where id = $first")" = "$nausys"
api --as $adm POST /api/admin/bookings/$first/supplier-check | tee "$EVIDENCE/old-check.json" | jq -e '.supplier.status == "HELD" and (.supplier.reference | length > 0)' > /dev/null
api --as $cust PUT /api/bookings/$first/cancel > /dev/null
test "$(at_nausys 05.06.2027)" = '["STORNO"]'

step "Switch back" "The admin makes Nausys the booking source again, changes it once more to the local connection and back while sales stay paused, so a confirmation of the first change is stale. Nausys must have read its calendar since the last change (the recorded switch is moved ahead of the stack's frequent reads to show it), and a failed read keeps it from taking the sales back. Resuming answers 409 while Nausys does not block the local 15-22 June booking, also once it blocks only 15-18 June; once Nausys also blocks 18-22 June, the admin confirms that Nausys shares the calendar and sales resume through Nausys. Although the listing still says instant booking, its overview, a new request and the answer to it need approval, since Nausys must hold the yacht first."
stale=$(source_to "$nausys" | jq -e 'select(.paused == "SOURCE_SWITCH") | .bookingSourceVersion')
source_to "$conn" > /dev/null
version=$(source_to "$nausys" | jq -e 'select(.paused == "SOURCE_SWITCH") | .bookingSourceVersion')
test "$version" = $((stale + 2))
test "$(switch_row)" = "$conn>$nausys v$version - - false"
switched=$(pending)
move_switch "$(db "select timestamp '$switched' + interval '1 hour'")"
{
  resume "$(confirm "$stale" SHARES_CALENDAR)" --expect 409 | jq -c '{status, message}'
  resume "$(confirm "$version" SHARES_CALENDAR)" --expect 409 | jq -c '{status, message}'
  move_switch "$switched"
  curl -fsS -X POST "$stub/stub/fail/yachtReservation/v6/occupancy/1001" > /dev/null
  sync
  resume "$(confirm "$version" SHARES_CALENDAR)" --expect 409 | jq -c '{status, message}'
  curl -fsS -X POST "$stub/stub/pass/yachtReservation/v6/occupancy/1001" > /dev/null
  sync
  resume "$(confirm "$version" SHARES_CALENDAR)" --expect 409 | jq -c '{status, message}'
  reserve 15.06.2027 18.06.2027
  sync
  resume "$(confirm "$version" SHARES_CALENDAR)" --expect 409 | jq -c '{status, message}'
} | tee "$EVIDENCE/resume-refused.txt" > /dev/null
# the app hides the reasons of its refusals: five 409s, and the switch still waits for exactly this version
test "$(jq -s -c 'map(.status)' "$EVIDENCE/resume-refused.txt")" = '[409,409,409,409,409]'
test "$(db "select count(*) from skp_booking_source_switch where yacht_fk = $breeze and acknowledged_at is null and version = $version")" = 1
test "$(listing | jq -r .paused)" = SOURCE_SWITCH
reserve 18.06.2027 22.06.2027
sync
resume "$(confirm "$version" SHARES_CALENDAR)" | jq -e --argjson n "$nausys" '.paused == null and .sellable and .bookingSource == $n' > /dev/null
switch_row | tee "$EVIDENCE/nausys-confirmation.txt"
test "$(cat "$EVIDENCE/nausys-confirmation.txt")" = "$conn>$nausys v$version SHARES_CALENDAR $adm@example.test true"
test "$(db "select booking_connection_fk || ' ' || book_status from skp_booking where id = $second")" = "$conn APPROVED"
db "update skp_availability set require_approval = false where product_fk = $breeze" > /dev/null
overview $cust 2027-06-05 2027-06-12 | jq -e '.requireApproval == true' > /dev/null
third=$(api --as $cust --expect 201 --json "$(request 2027-06-05 2027-06-12 "$(yacht quote $cust "$breeze" 2027-06-05 2027-06-12 4)")" POST /api/bookings | tee "$EVIDENCE/approval-created.json" | jq -er 'select(.requireApproval == true) | .bookingId')
test "$(db "select require_approval || ':' || book_status from skp_booking where id = $third")" = "true:APPROVAL_PENDING"
