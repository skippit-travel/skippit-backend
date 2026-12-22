# A customer books a yacht, alone or with a skipper, only for as many guests as it takes and on its check-in and check-out days, which can differ by season.
# touches: src/main/java/com/skippit/booking/BookingService.java src/main/java/com/skippit/yacht/YachtOffers.java src/main/java/com/skippit/yacht/YachtSchedule.java
# expects: the overview, a booking and a trip with a skipper for more guests than the yacht takes answer 404 and store nothing, also with a quote for fewer guests; as many as it takes are quoted (BookingService.java: yachtOverview, create, createTrip, chosenOffer; YachtOffers.java: fits) -> Too many guests
# expects: the overview, a booking and a trip that start or end on a day the yacht is not handed over answer 404 and store nothing, also with a quote for valid days (BookingService.java: yachtOverview, create, createTrip, chosenOffer; YachtOffers.java: departsWithin) -> Wrong days
# expects: each season keeps its own check-in and check-out days, in the details, the calendar and the quotes (YachtOffers.java: departsWithin, calendar; YachtDepartureResponse.java: from) -> Two seasons
# expects: a yacht without a guest limit or check-in days is booked for any number of guests on any day (YachtOffers.java: fits, departsWithin) -> No limits
# shares: marketplace: reads the site-wide pricing and payment settings

p=verify-yacht-limits
cust=$p-cust own=$p-own
sid="" limited="" open=""
cleanup() {
  convs=$(db "select conversation_fk from skp_booking where product_fk = ${sid:-0} and conversation_fk is not null" || true)
  search-product --delete $sid $limited $open || true
  for c in $convs; do conversation --delete "$c" || true; done
}

account $cust user > /dev/null
account $own business > /dev/null
sid=$(search-product skipper $own --types SKIPPER --region Attica --days 2027-06-01..2027-07-31:100)
limited=$(search-product yacht $p-limited --max-persons 4 --days 2027-06-01..2027-07-31:200)
open=$(search-product yacht $p-open --days 2027-06-01..2027-07-31:200)
db "update skp_yacht_schedule set valid_to = '2027-07-01' where yacht_fk = $limited;
  insert into skp_yacht_schedule (id, inserted_at, updated_at, status, yacht_fk, departure_fk, return_fk, time_zone, valid_from)
    select nextval('skp_yacht_schedule_seq'), now(), now(), 'ACTIVE', yacht_fk, departure_fk, return_fk, time_zone, '2027-07-01' from skp_yacht_schedule where yacht_fk = $limited;
  insert into skp_yacht_schedule_check_in_day (schedule_fk, day) select id, case when valid_from is null then 'SATURDAY' else 'WEDNESDAY' end from skp_yacht_schedule where yacht_fk = $limited;
  insert into skp_yacht_schedule_check_out_day (schedule_fk, day) select id, case when valid_from is null then 'SATURDAY' else 'WEDNESDAY' end from skp_yacht_schedule where yacht_fk = $limited" > /dev/null

quote=$(yacht quote $cust "$limited" 2027-06-12 2027-06-19 4)
refused() {
  local from=$1 to=$2 guests=$3 body
  body=$(jq -nc --argjson y "$limited" --argjson s "$sid" --arg f "$from" --arg t "$to" --argjson g "$guests" --arg q "$quote" '{product: $y, yacht: $y, skipper: $s, from: $f, to: $t, guests: $g, quote: $q}')
  echo "$from $to for $guests"
  api --as $cust --expect 404 GET "/api/bookings/overview?product=$limited&from=$from&to=$to&guests=$guests" | jq -c '{overview: .message}'
  api --as $cust --expect 404 --json "$(jq -c 'del(.yacht, .skipper)' <<< "$body")" POST /api/bookings | jq -c '{booking: .message}'
  api --as $cust --expect 404 --json "$(jq -c 'del(.product)' <<< "$body")" POST /api/bookings/trips | jq -c '{trip: .message}'
}
none_stored() { test "$(db "select count(*) from skp_booking where product_fk in ($limited, $sid)")" = 0; }

step "Too many guests" "A yacht for four is quoted for four guests from Saturday 12 to Saturday 19 June. For five, its overview, a booking and a trip with a skipper that send that quote answer 404, and nothing is stored."
refused 2027-06-12 2027-06-19 5 | tee "$EVIDENCE/too-many-guests.txt"
none_stored

step "Wrong days" "In June the yacht is handed over on Saturdays only: a trip that starts on a Sunday, and one that ends on a Friday, are refused the same way."
{ refused 2027-06-13 2027-06-19 4; refused 2027-06-12 2027-06-18 4; } | tee "$EVIDENCE/wrong-days.txt"
none_stored

step "Two seasons" "From July the same yacht is handed over on Wednesdays. The details list both seasons, the calendar offers Saturdays in June and Wednesdays in July, 7 to 14 July is quoted and Saturday 10 to 17 July refused."
api GET "/api/product/yachts/$limited" | jq -c '[.departures[] | {validFrom, validTo, checkInDays, checkOutDays}]' | tee "$EVIDENCE/seasons.json" \
  | jq -e '. == [{validFrom: null, validTo: "2027-07-01", checkInDays: ["SATURDAY"], checkOutDays: ["SATURDAY"]}, {validFrom: "2027-07-01", validTo: null, checkInDays: ["WEDNESDAY"], checkOutDays: ["WEDNESDAY"]}]' > /dev/null
api GET "/api/product/yachts/$limited/calendar?departure=$(place ref "Alimos Marina")" | tee "$EVIDENCE/calendar.json" \
  | jq -e '.arrivals == ["2027-06-05", "2027-06-12", "2027-06-19", "2027-07-07", "2027-07-14", "2027-07-21"]' > /dev/null
yacht quote $cust "$limited" 2027-07-07 2027-07-14 4 > /dev/null
refused 2027-07-10 2027-07-17 4 > "$EVIDENCE/wrong-season.txt"

step "No limits" "A yacht with no guest limit and no check-in days is booked for 40 guests from a Sunday to a Tuesday."
api --as $cust --expect 201 --json "$(jq -nc --argjson y "$open" --arg q "$(yacht quote $cust "$open" 2027-06-13 2027-06-15 40)" '{product: $y, from: "2027-06-13", to: "2027-06-15", guests: 40, quote: $q}')" POST /api/bookings > /dev/null
test "$(db "select guests from skp_booking where product_fk = $open")" = 40
