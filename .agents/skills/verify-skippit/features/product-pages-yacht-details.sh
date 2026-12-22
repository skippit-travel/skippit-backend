# Anyone opens a yacht's public details page, sees where and when it departs, and the trips and calendar its departures offer.
# shares: marketplace: reads the site-wide pricing and payment settings
# touches: src/main/java/com/skippit/yacht/YachtRest.java src/main/java/com/skippit/yacht/YachtService.java src/main/java/com/skippit/yacht/YachtDetailsResponse.java src/main/java/com/skippit/yacht/YachtDepartureResponse.java src/main/java/com/skippit/yacht/YachtTripResponse.java src/main/java/com/skippit/yacht/YachtCalendarResponse.java src/main/java/com/skippit/yacht/YachtOffers.java src/main/java/com/skippit/yacht/YachtPhotos.java src/main/java/com/skippit/yacht/Vessel.java src/main/java/com/skippit/yacht/YachtSchedule.java src/main/java/com/skippit/common/Translation.java src/main/java/com/skippit/location/PlaceTree.java src/main/java/com/skippit/yacht/YachtModelResponse.java
# covers: GET /api/product/yachts/{id}, GET /api/product/yachts/{id}/calendar
# expects: an anonymous caller reads a yacht's details: its boat's name, size, tanks, berths, charter type, boat type, model, sail and steering type, equipment, and each upcoming departure with its return point, season, check-in and check-out days and times (YachtRest.java: get; YachtService.java: findDetails; YachtDetailsResponse.java: from; YachtDepartureResponse.java: from) -> Read details
# expects: the details list the supplier's remote photos after any uploaded ones (YachtPhotos.java: all) -> Read details
# expects: with from and to dates the yacht can be booked for, the details add the trip at each matching departure with its offer and are otherwise the same; dates it cannot be booked for, or more guests than it holds, add no trip (YachtService.java: findDetails; YachtOffers.java: matches; YachtTripResponse.java: from) -> Dates accepted
# expects: the details name the yacht's departure point with its destination, region and country (YachtService.java: findDetails; PlaceTree.java: response) -> Read details
# expects: with locale=el the departure point and its ancestors are named in Greek, and a name without Greek stays English (YachtRest.java: get; Translation.java: get) -> Read in Greek
# expects: a yacht whose departure point, or a place above it, is disabled, a yacht with no stay it can sail ahead, and a yacht with no departure point, give 404 in the details, and the calendar refuses the closed point with 400 (YachtService.java: findDetails, calendar; YachtOffers.java: upcoming; PlaceTree.java: isOpenPoint) -> Closed departure
# expects: a yacht that departs from one marina until a date and another after it lists both departures, and a trip after that date is offered only from the second (YachtOffers.java: upcoming, matches) -> Two seasons
# expects: the calendar of a departure lists the free arrival days its check-in days allow, and for a chosen arrival the returns its check-out days, minimum stay and weekly rates allow, as check-out dates (YachtRest.java: calendar; YachtOffers.java: calendar, returns, allows) -> Calendar
# expects: the calendar needs a departure point: without one, or with a region, it answers 400 (YachtService.java: calendar; GeographyService.java: requireOpenPoint) -> Calendar
# expects: a yacht whose model is unknown, or whose model has no category or builder, still answers 200 in the details and the search, without the missing part (YachtDetailsResponse.java: from; YachtModelResponse.java: from; YachtCategoryResponse.java: from; YachtSearchResultResponse.java: from) -> Unknown model
# expects: a date that is not ISO is refused (400) (YachtRest.java: get) -> Bad date
# expects: an unknown yacht id gives 404, and so does the id of a skipper (YachtRest.java: get; YachtService.java: findDetails) -> Unknown id

p=verify-pp-yacht
greek="" skipper="" unknown=""
cleanup() {
  search-product --delete $greek $skipper $unknown || true
  search-product --delete-category "$p" || true
  search-product --delete-geo "$p" || true
}
account $p-owner business > /dev/null

yacht=$(yacht nausys 4001)
test -n "$yacht"
skipper=$(search-product skipper $p-owner)
status_of() { curl -s -o /dev/null -w '%{http_code}' -H 'X-Skippit-Request: 1' "$SKIPPIT_API_URL$1"; }

step "Read details" "An anonymous caller opens the Nausys stub yacht and sees its name, dimensions, charter and boat type, model, sail type, steering type, equipment and its departure from Alimos with its times and days."
body=$(api GET /api/product/yachts/$yacht)
echo "$body" > "$EVIDENCE/yacht.json"
jq -e --argjson id "$yacht" --arg port "$NAUSYS_STUB_PORT" '.id == $id and .type == "YACHT" and .name == "Stub Breeze" and .draught == 2.0 and .enginePower == 40.0
  and .fuelTank == 150 and .waterTank == 300 and .wc == 2 and .cabins == 3 and .berths == 8 and .maxPersons == 8
  and .charterType == "BAREBOAT" and .category.name == "Sailing yacht"
  and ([.images[].original] == ["http://localhost:\($port)/skippit-media/nausys/4001/main.png", "http://localhost:\($port)/skippit-media/nausys/4001/deck.png"])
  and .model.name == "Stub 40" and .model.builder.name == "Stub Yachts" and .model.category.name == "Sailing yacht"
  and .sailType.name == "Full batten" and .steeringType.name == "Wheel" and .equipment[0].name == "GPS"
  and (.departures | length) == 1 and (.departures[0] | .checkInTime == "17:00:00" and .checkOutTime == "09:00:00"
    and (.checkInDays | length) == 7 and (.checkOutDays | length) == 7 and .returnPoint.name == "Alimos Marina"
    and .departure.name == "Alimos Marina" and .departure.kind == "DEPARTURE_POINT" and .departure.ancestors == ["Athens", "Attica", "Greece"])
  and has("trips") == false' <<< "$body" > /dev/null
signed=$(api --as $p-owner GET /api/product/yachts/$yacht)
test "$signed" = "$body"

step "Dates accepted" "With priced dates the details add the trip from Alimos with its offer and times and are otherwise the same; with dates past its prices and season, or nine guests, they carry no trip."
priced() { with_dates=$(api GET "/api/product/yachts/$yacht?from=2027-05-15&to=2027-05-22&guests=2") && jq -e 'has("trips")' <<< "$with_dates"; }
# the offer is hidden until Skippit has read the supplier's calendar for the year (stale after 20 s)
yacht nausys-occupancy > /dev/null
wait_for 20 priced > /dev/null
echo "$with_dates" > "$EVIDENCE/yacht-dates.json"
jq -e '.trips == [{departure: .departures[0].departure, returnPoint: .departures[0].returnPoint, checkInTime: "17:00:00", checkOutTime: "09:00:00", offer: {amount: 140000, commission: 14000, vat: 36960, total: 190960}}]' <<< "$with_dates" > /dev/null
test "$(jq -S 'del(.trips)' <<< "$with_dates")" = "$(jq -S . <<< "$body")"
test "$(api GET "/api/product/yachts/$yacht?from=2028-02-05&to=2028-02-12" | jq -S .)" = "$(jq -S . <<< "$body")"
test "$(api GET "/api/product/yachts/$yacht?from=2027-05-15&to=2027-05-22&guests=9" | jq -S .)" = "$(jq -S . <<< "$body")"

step "Two seasons" "Stub Drift departs from Alimos until 1 July 2027 and from Kos Marina after it: both departures are listed, and a July week is offered only from Kos."
drift=$(yacht nausys 4003)
api GET "/api/product/yachts/$drift?from=2027-07-03&to=2027-07-10&guests=2" > "$EVIDENCE/two-seasons.json"
jq -e '[.departures[] | {d: .departure.name, validTo}] == [{d: "Alimos Marina", validTo: "2027-07-01"}, {d: "Kos Marina", validTo: "2028-01-01"}]
  and [.trips[].departure.name] == ["Kos Marina"]' "$EVIDENCE/two-seasons.json" > /dev/null

step "Calendar" "Stub Gale takes check-ins on Saturdays only: its Alimos calendar lists only Saturdays as arrivals and, for one, Saturday check-outs a week apart; Stub Breeze offers every day; without a departure, or with a region, the calendar answers 400."
gale=$(yacht nausys 4002)
alimos=$(place ref "Alimos Marina")
api GET "/api/product/yachts/$gale/calendar?departure=$alimos&from=2027-06-05" > "$EVIDENCE/calendar-gale.json"
jq -e '(.arrivals | length) > 0 and all(.arrivals[]; strptime("%Y-%m-%d") | mktime | strftime("%A") == "Saturday")
  and .returns[0:2] == ["2027-06-12", "2027-06-19"] and all(.returns[]; strptime("%Y-%m-%d") | mktime | strftime("%A") == "Saturday")' "$EVIDENCE/calendar-gale.json" > /dev/null
api GET "/api/product/yachts/$yacht/calendar?departure=$alimos&from=2027-02-05" | jq -e '.returns[0:2] == ["2027-02-06", "2027-02-07"] and (.arrivals | index("2027-02-07")) != null' > /dev/null
api --expect 400 GET "/api/product/yachts/$yacht/calendar" > /dev/null
api --expect 400 GET "/api/product/yachts/$yacht/calendar?departure=$(place ref Attica)" > /dev/null

step "Read in Greek" "With locale=el the yacht's marina and the places above it have their Greek names, and a region without a Greek name stays English. Without a locale they are English."
api GET "/api/product/yachts/$yacht?locale=el" > "$EVIDENCE/yacht-el.json"
jq -e '.departures[0].departure.name == "Μαρίνα Αλίμου" and .departures[0].departure.ancestors == ["Αθήνα", "Αττική", "Ελλάδα"]' "$EVIDENCE/yacht-el.json" > /dev/null
greek=$(search-product yacht $p-greek --region $p-reg --location $p-loc --days 2027-06-01..2027-06-30:100)
db "update skp_place set name = '{\"textEN\":\"$p-loc\",\"textEL\":\"Βεριφάι\"}' where name->>'textEN' = '$p-loc'; update skp_vessel set model_fk = (select v.model_fk from skp_vessel v join skp_yacht y on y.vessel_fk = v.id where y.id = $yacht) where id = (select vessel_fk from skp_yacht where id = $greek); update skp_yacht set images = (select images from skp_yacht where id = $yacht) where id = $greek" > /dev/null
api GET "/api/product/yachts/$greek?locale=el" | jq -e --arg reg "$p-reg" '.departures[0].departure.name == "Βεριφάι" and .departures[0].departure.ancestors == [$reg, "Ελλάδα"]' > /dev/null
api GET "/api/product/yachts/$greek" | jq -e --arg loc "$p-loc" '.departures[0].departure.name == $loc' > /dev/null

step "Closed departure" "When the yacht's region is disabled, when it has no free priced night ahead, or the yacht has no departure point, its details answer 404 and its calendar refuses the point with 400; with the region active again they are back."
db "update skp_place set status = 'DISABLED' where name->>'textEN' = '$p-reg'" > /dev/null
test "$(status_of /api/product/yachts/$greek)" = 404
test "$(status_of "/api/product/yachts/$greek/calendar?departure=$(place ref $p-loc)")" = 400
db "update skp_place set status = 'ACTIVE' where name->>'textEN' = '$p-reg'" > /dev/null
test "$(status_of /api/product/yachts/$greek)" = 200
db "update skp_availability_date set date = date - interval '2 years' where availability_fk in (select id from skp_availability where product_fk = $greek)" > /dev/null
test "$(status_of /api/product/yachts/$greek)" = 404
yacht departure "$greek" none
test "$(status_of /api/product/yachts/$greek)" = 404

step "Unknown model" "A yacht whose model has no builder, then no category either, and then no model at all still opens, without the missing parts, and stays in the search."
unknown=$(search-product yacht $p-unknown --category $p-type --days 2027-06-01..2027-06-30:100)
model=$(db "select v.model_fk from skp_vessel v join skp_yacht y on y.vessel_fk = v.id where y.id = $unknown")
parts() {
  api GET "/api/search/yachts?size=100&from=2027-06-05&to=2027-06-12" | jq -e --argjson id "$unknown" 'any(.content[]; .id == $id)' > /dev/null
  api GET "/api/product/yachts/$unknown" | jq -c '{name, category: .category.name, model: (.model | if . == null then null else {category: .category.name, builder} end)}' | tee -a "$EVIDENCE/unknown-model.jsonl"
}
db "update ycht_model set builder_fk = null where id = $model" > /dev/null
parts | jq -e --arg n "$p" '. == {name: ($n + "-unknown"), category: ($n + "-type"), model: {category: ($n + "-type"), builder: null}}' > /dev/null
db "update ycht_model set category_fk = null where id = $model" > /dev/null
parts | jq -e '.category == null and .model == {category: null, builder: null}' > /dev/null
db "update skp_vessel set model_fk = null where model_fk = $model; delete from ycht_model where id = $model" > /dev/null
parts | jq -e '.category == null and .model == null' > /dev/null

step "Bad date" "A from date that is not an ISO date gets 400."
test "$(status_of "/api/product/yachts/$yacht?from=garbage")" = 400
test "$(status_of "/api/product/yachts/$yacht?to=12-06-2027")" = 400

step "Unknown id" "A yacht id that does not exist and the id of a skipper both get 404."
test "$(status_of /api/product/yachts/999999999)" = 404
test "$(status_of /api/product/yachts/$skipper)" = 404
