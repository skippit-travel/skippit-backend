# Anyone reads the active countries, regions, locations, area groups and areas in a chosen language, without signing in.
# touches: src/main/java/com/skippit/location/LocationService.java src/main/java/com/skippit/reference/CommonsRest.java
# covers: GET /api/commons/countries, GET /api/commons/regions, GET /api/commons/locations, GET /api/commons/area-groups, GET /api/commons/areas
# expects: only active countries are listed, a hidden country is left out (CommonsRest.java: getCountries; LocationService.java: findAllActiveCountries) -> Countries
# expects: countries are named in the requested locale (CommonsRest.java: getCountries; LocationService.java: findAllActiveCountries) -> Countries in Greek
# expects: countries are named in English when no locale is given (CommonsRest.java: getCountries) -> Countries
# expects: a locale the app has no translation for gives the English country name (LocationService.java: findAllActiveCountries) -> Countries in an unknown locale
# expects: only active regions are listed, a hidden region is left out (CommonsRest.java: getRegions; LocationService.java: findAllActiveRegions) -> Regions
# expects: regions and their country are named in the requested locale (CommonsRest.java: getRegions; LocationService.java: findAllActiveRegions) -> Regions in Greek
# expects: regions are named in English when no locale is given (CommonsRest.java: getRegions) -> Regions
# expects: only active locations are listed, a hidden location is left out (CommonsRest.java: getLocations; LocationService.java: findAllActiveLocationTeasers) -> Locations
# expects: a location is a teaser with only id, code and name, in the requested locale (CommonsRest.java: getLocations; LocationService.java: findAllActiveLocationTeasers) -> Locations, Locations in Greek
# expects: locations are named in English when no locale is given (CommonsRest.java: getLocations) -> Locations
# expects: only active area groups are listed, a hidden group is left out, each with its id and code (CommonsRest.java: getAreaGroups) -> Area groups
# expects: only active areas are listed, a hidden area is left out, each with its group (CommonsRest.java: getAreas) -> Areas
# expects: areas with an order come before areas without one (CommonsRest.java: getAreas) -> Area order
# expects: areas are sorted by order, lowest first (CommonsRest.java: getAreas) -> Area order
# expects: areas with the same order are sorted by code (CommonsRest.java: getAreas) -> Area order
# expects: areas without an order are sorted by code (CommonsRest.java: getAreas) -> Area order
# expects: all five lists answer without a token (CommonsRest.java: getCountries, getRegions, getLocations, getAreaGroups, getAreas) -> Read without signing in

p=verify-commons-geography
admin=$p-admin
c_on="" c_off="" r_on="" r_off="" l_on="" l_off="" g_on="" g_off="" areas=""

cleanup() {
  for id in $areas; do api --as $admin DELETE /api/admin/areas/$id > /dev/null || true; done
  for id in $g_on $g_off; do api --as $admin DELETE /api/admin/area-groups/$id > /dev/null || true; done
  for id in $l_on $l_off; do api --as $admin DELETE /api/admin/locations/$id > /dev/null || true; done
  for id in $r_on $r_off; do api --as $admin DELETE /api/admin/regions/$id > /dev/null || true; done
  for id in $c_on $c_off; do api --as $admin DELETE /api/admin/countries/$id > /dev/null || true; done
}

account $admin admin > /dev/null

post() { api --as $admin --json "$2" POST "$1" | jq -er .id; }
named() { jq -nc --arg n "$1" --arg s "$2" --arg c "$3" --argjson extra "$4" '{status: $s, code: $c, nameTranslations: {textEN: $n, textEL: ($n + "-el")}} + $extra'; }

c_on=$(post /api/admin/countries "$(named $p-country-on ACTIVE $p-country-on '{"iso":"VG"}')")
c_off=$(post /api/admin/countries "$(named $p-country-off HIDDEN $p-country-off '{"iso":"VH"}')")
r_on=$(post /api/admin/regions "$(named $p-region-on ACTIVE $p-region-on "{\"country\":{\"id\":$c_on}}")")
r_off=$(post /api/admin/regions "$(named $p-region-off HIDDEN $p-region-off "{\"country\":{\"id\":$c_on}}")")
l_on=$(post /api/admin/locations "$(named $p-location-on ACTIVE $p-location-on "{\"latitude\":37.5,\"longitude\":23.4,\"region\":{\"id\":$r_on}}")")
l_off=$(post /api/admin/locations "$(named $p-location-off HIDDEN $p-location-off "{\"latitude\":38.5,\"longitude\":24.4,\"region\":{\"id\":$r_on}}")")
g_on=$(post /api/admin/area-groups "{\"status\":\"ACTIVE\",\"code\":\"$p-group-on\"}")
g_off=$(post /api/admin/area-groups "{\"status\":\"HIDDEN\",\"code\":\"$p-group-off\"}")
area() {
  local id
  id=$(post /api/admin/areas "$(jq -nc --arg c "$p-area-$1" --arg s "$2" --argjson o "$3" --argjson g "$g_on" '{status: $s, code: $c, keywords: "verify", isPort: true, areaGroup: {id: $g}} + (if $o == null then {} else {order: $o} end)')")
  areas="$areas $id"
}
area n2 ACTIVE null
area n1 ACTIVE null
area b ACTIVE 910002
area a ACTIVE 910002
area z ACTIVE 910001
area off HIDDEN 910000

step "Countries" "Listing the countries gives the active one with its English name and iso, and not the hidden one."
countries=$(api GET /api/commons/countries)
echo "$countries" > "$EVIDENCE/countries.json"
jq -e --argjson on "$c_on" --argjson off "$c_off" --arg n "$p-country-on" \
  '([.[]|select(.id == $on)] | length == 1 and .[0].name == $n and .[0].iso == "VG" and .[0].code == $n) and all(.[]; .id != $off)' <<< "$countries" > /dev/null

step "Countries in Greek" "With locale=el the active country is named in Greek."
api GET '/api/commons/countries?locale=el' | tee "$EVIDENCE/countries-el.json" \
  | jq -e --argjson on "$c_on" --arg n "$p-country-on-el" '[.[]|select(.id == $on)] | length == 1 and .[0].name == $n' > /dev/null

step "Countries in an unknown locale" "With a locale without translations the country keeps its English name."
api GET '/api/commons/countries?locale=zz' \
  | jq -e --argjson on "$c_on" --arg n "$p-country-on" '[.[]|select(.id == $on)] | length == 1 and .[0].name == $n' > /dev/null

step "Regions" "Listing the regions gives the active one with its English name and country, and not the hidden one."
regions=$(api GET /api/commons/regions)
echo "$regions" > "$EVIDENCE/regions.json"
jq -e --argjson on "$r_on" --argjson off "$r_off" --argjson c "$c_on" --arg n "$p-region-on" --arg cn "$p-country-on" \
  '([.[]|select(.id == $on)] | length == 1 and .[0].name == $n and .[0].code == $n and .[0].country.id == $c and .[0].country.name == $cn) and all(.[]; .id != $off)' <<< "$regions" > /dev/null

step "Regions in Greek" "With locale=el the region and its country are named in Greek."
api GET '/api/commons/regions?locale=el' | tee "$EVIDENCE/regions-el.json" \
  | jq -e --argjson on "$r_on" --arg n "$p-region-on-el" --arg cn "$p-country-on-el" \
    '[.[]|select(.id == $on)] | length == 1 and .[0].name == $n and .[0].country.name == $cn' > /dev/null

step "Locations" "Listing the locations gives the active one as a teaser (id, code, name), and not the hidden one."
locations=$(api GET /api/commons/locations)
echo "$locations" > "$EVIDENCE/locations.json"
jq -e --argjson on "$l_on" --argjson off "$l_off" --arg n "$p-location-on" \
  '([.[]|select(.id == $on)] | length == 1 and .[0].name == $n and .[0].code == $n and (.[0]|keys|sort) == ["code","id","name"]) and all(.[]; .id != $off)' <<< "$locations" > /dev/null

step "Locations in Greek" "With locale=el the location is named in Greek and is still a teaser."
api GET '/api/commons/locations?locale=el' | tee "$EVIDENCE/locations-el.json" \
  | jq -e --argjson on "$l_on" --arg n "$p-location-on-el" '[.[]|select(.id == $on)] | length == 1 and .[0].name == $n and (.[0]|keys|sort) == ["code","id","name"]' > /dev/null

step "Area groups" "Listing the area groups gives the active one with its id and code, and not the hidden one."
groups=$(api GET /api/commons/area-groups)
echo "$groups" > "$EVIDENCE/area-groups.json"
jq -e --argjson on "$g_on" --argjson off "$g_off" --arg n "$p-group-on" \
  '([.[]|select(.id == $on)] | length == 1 and .[0].code == $n and (.[0]|keys|sort) == ["code","id"]) and all(.[]; .id != $off)' <<< "$groups" > /dev/null

step "Areas" "Listing the areas gives the active ones with their group, and not the hidden one."
areas_json=$(api GET /api/commons/areas)
echo "$areas_json" > "$EVIDENCE/areas.json"
jq -e --argjson g "$g_on" --arg p "$p-area-" \
  '([.[]|select(.code|startswith($p))] | length == 5 and all(.[]; .areaGroup.id == $g and .isPort == true and .keywords == "verify")) and all(.[]; .code != ($p + "off"))' <<< "$areas_json" > /dev/null

step "Area order" "Among the recipe's areas: ordered before unordered, lowest order first, equal orders and no orders by code."
codes=$(jq -c --arg p "$p-area-" '[.[]|select(.code|startswith($p))|.code|ltrimstr($p)]' <<< "$areas_json")
echo "$codes" > "$EVIDENCE/area-order.json"
jq -e '. == ["z","a","b","n1","n2"]' <<< "$codes" > /dev/null

step "Read without signing in" "All five lists answer 200 with no token."
for path in countries regions locations area-groups areas; do
  api --expect 200 GET /api/commons/$path > /dev/null
done
