# Anyone opens a yacht's public details page.
# touches: src/main/java/com/skippit/yacht/YachtRest.java src/main/java/com/skippit/yacht/YachtService.java src/main/java/com/skippit/yacht/YachtDetailsResponse.java src/main/java/com/skippit/common/Translation.java src/main/java/com/skippit/location/PlaceTree.java
# covers: GET /api/product/yachts/{id}
# expects: an anonymous caller reads a yacht's details: its name, size, tanks, berths, check-in times and days, model, sail and steering type, equipment (YachtRest.java: get; YachtService.java: findDetails) -> Read details
# expects: the optional from and to dates are accepted and leave the details the same (YachtRest.java: get) -> Dates accepted
# expects: the details name the yacht's departure point with its destination, region and country (YachtService.java: findDetails; PlaceTree.java: response) -> Read details
# expects: with locale=el the departure point and its ancestors are named in Greek, and a name without Greek stays English (YachtRest.java: get; Translation.java: get) -> Read in Greek
# expects: a yacht whose departure point, or a place above it, is disabled, and a yacht with no departure point, give 404 (YachtService.java: findDetails; PlaceTree.java: isOpenPoint) -> Closed departure
# expects: a date that is not ISO is refused (400) (YachtRest.java: get) -> Bad date
# expects: an unknown yacht id gives 404, and so does the id of a skipper (YachtRest.java: get; YachtService.java: findDetails) -> Unknown id

p=verify-pp-yacht
greek="" skipper=""
cleanup() {
  search-product --delete $greek $skipper || true
  search-product --delete-geo "$p" || true
}
account $p-owner business > /dev/null

yacht=$(db "select id from skp_product where discriminator = 'YACHT' and external_source_id = '4001' order by id limit 1")
test -n "$yacht"
skipper=$(search-product skipper $p-owner)
status_of() { curl -s -o /dev/null -w '%{http_code}' -H 'X-Skippit-Request: 1' "$SKIPPIT_API_URL$1"; }

step "Read details" "An anonymous caller opens the Nausys stub yacht and sees its name, dimensions, times, model, sail type, steering type and equipment."
body=$(api GET /api/product/yachts/$yacht)
echo "$body" > "$EVIDENCE/yacht.json"
jq -e --argjson id "$yacht" '.id == $id and .type == "YACHT" and .name == "Stub Breeze" and .draught == 2.0 and .enginePower == 40.0
  and .fuelTank == 150 and .waterTank == 300 and .wc == 2 and .cabins == 3 and .berths == 8 and .maxPersons == 8
  and .checkInTime == "17:00:00" and .checkOutTime == "09:00:00" and .checkInDays == ["SATURDAY"] and .checkOutDays == ["SATURDAY"]
  and .model.name == "Stub 40" and .model.builder.name == "Stub Yachts" and .model.category.name == "Sailing yacht"
  and .sailType.name == "Full batten" and .steeringType.name == "Wheel" and .equipment[0].name == "GPS"
  and .departure.name == "Alimos Marina" and .departure.kind == "DEPARTURE_POINT" and .departure.ancestors == ["Athens", "Attica", "Greece"]' <<< "$body" > /dev/null
signed=$(api --as $p-owner GET /api/product/yachts/$yacht)
test "$signed" = "$body"

step "Dates accepted" "The same request with from and to dates returns the same details."
with_dates=$(api GET "/api/product/yachts/$yacht?from=2027-06-05&to=2027-06-12")
echo "$with_dates" > "$EVIDENCE/yacht-dates.json"
test "$with_dates" = "$body"

step "Read in Greek" "With locale=el the yacht's marina and the places above it have their Greek names, and a region without a Greek name stays English. Without a locale they are English."
api GET "/api/product/yachts/$yacht?locale=el" > "$EVIDENCE/yacht-el.json"
jq -e '.departure.name == "Μαρίνα Αλίμου" and .departure.ancestors == ["Αθήνα", "Αττική", "Ελλάδα"]' "$EVIDENCE/yacht-el.json" > /dev/null
greek=$(search-product yacht $p-greek --region $p-reg --location $p-loc)
db "update skp_place set name = '{\"textEN\":\"$p-loc\",\"textEL\":\"Βεριφάι\"}' where name->>'textEN' = '$p-loc'; update skp_yacht set (model_fk, images) = (select model_fk, images from skp_yacht where id = $yacht) where id = $greek" > /dev/null
api GET "/api/product/yachts/$greek?locale=el" | jq -e --arg reg "$p-reg" '.departure.name == "Βεριφάι" and .departure.ancestors == [$reg, "Ελλάδα"]' > /dev/null
api GET "/api/product/yachts/$greek" | jq -e --arg loc "$p-loc" '.departure.name == $loc' > /dev/null

step "Closed departure" "When the yacht's region is disabled, or the yacht has no departure point, its details answer 404; with the region active again they are back."
db "update skp_place set status = 'DISABLED' where name->>'textEN' = '$p-reg'" > /dev/null
test "$(status_of /api/product/yachts/$greek)" = 404
db "update skp_place set status = 'ACTIVE' where name->>'textEN' = '$p-reg'" > /dev/null
test "$(status_of /api/product/yachts/$greek)" = 200
db "update skp_yacht set departure_fk = null where id = $greek" > /dev/null
test "$(status_of /api/product/yachts/$greek)" = 404

step "Bad date" "A from date that is not an ISO date gets 400."
test "$(status_of "/api/product/yachts/$yacht?from=garbage")" = 400
test "$(status_of "/api/product/yachts/$yacht?to=12-06-2027")" = 400

step "Unknown id" "A yacht id that does not exist and the id of a skipper both get 404."
test "$(status_of /api/product/yachts/999999999)" = 404
test "$(status_of /api/product/yachts/$skipper)" = 404
