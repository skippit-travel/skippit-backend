# Anyone opens a yacht's public details page.
# touches: src/main/java/com/skippit/yacht/YachtRest.java src/main/java/com/skippit/yacht/YachtService.java
# covers: GET /api/product/yachts/{id}
# expects: an anonymous caller reads a yacht's details: its name, size, tanks, berths, check-in times and days, model, sail and steering type, equipment (YachtRest.java: get; YachtService.java: findDetails) -> Read details
# expects: the optional from and to dates are accepted and leave the details the same (YachtRest.java: get) -> Dates accepted
# expects: a date that is not ISO is refused (400) (YachtRest.java: get) -> Bad date
# expects: an unknown yacht id gives 404, and so does the id of a skipper (YachtRest.java: get; YachtService.java: findDetails) -> Unknown id

p=verify-pp-yacht
account $p-owner business > /dev/null

yacht=$(db "select id from skp_product where discriminator = 'YACHT' and external_source_id = '4001' order by id limit 1")
test -n "$yacht"
skipper=$(db "select id from skp_product where discriminator = 'SKIPPER' order by id limit 1")
status_of() { curl -s -o /dev/null -w '%{http_code}' -H 'X-Skippit-Request: 1' "$SKIPPIT_API_URL$1"; }

step "Read details" "An anonymous caller opens the Nausys stub yacht and sees its name, dimensions, times, model, sail type, steering type and equipment."
body=$(api GET /api/product/yachts/$yacht)
echo "$body" > "$EVIDENCE/yacht.json"
jq -e --argjson id "$yacht" '.id == $id and .type == "YACHT" and .name == "Stub Breeze" and .draught == 2.0 and .enginePower == 40.0
  and .fuelTank == 150 and .waterTank == 300 and .wc == 2 and .cabins == 3 and .berths == 8 and .maxPersons == 8
  and .checkInTime == "17:00:00" and .checkOutTime == "09:00:00" and .checkInDays == ["SATURDAY"] and .checkOutDays == ["SATURDAY"]
  and .model.name == "Stub 40" and .model.builder.name == "Stub Yachts" and .model.category.name == "Sailing yacht"
  and .sailType.name == "Full batten" and .steeringType.name == "Wheel" and .equipment[0].name == "GPS"' <<< "$body" > /dev/null
signed=$(api --as $p-owner GET /api/product/yachts/$yacht)
test "$signed" = "$body"

step "Dates accepted" "The same request with from and to dates returns the same details."
with_dates=$(api GET "/api/product/yachts/$yacht?from=2027-06-05&to=2027-06-12")
echo "$with_dates" > "$EVIDENCE/yacht-dates.json"
test "$with_dates" = "$body"

step "Bad date" "A from date that is not an ISO date gets 400."
test "$(status_of "/api/product/yachts/$yacht?from=garbage")" = 400
test "$(status_of "/api/product/yachts/$yacht?to=12-06-2027")" = 400

step "Unknown id" "A yacht id that does not exist and the id of a skipper both get 404."
test "$(status_of /api/product/yachts/999999999)" = 404
test -n "$skipper"
test "$(status_of /api/product/yachts/$skipper)" = 404
