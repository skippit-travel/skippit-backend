# An admin builds the place hierarchy below a country (regions, destinations, departure points), links points to Nausys, and is kept from moving or deleting places in use.
# touches: src/main/java/com/skippit/location/AdminPlacesRest.java src/main/java/com/skippit/location/AdminGeographyService.java src/main/java/com/skippit/location/AdminPlaceDto.java src/main/java/com/skippit/location/AdminPlaceResponse.java src/main/java/com/skippit/location/PlaceKind.java src/main/java/com/skippit/location/PlaceRepository.java src/main/resources/db/migration/V28__shared_geography.sql
# covers: GET /api/admin/places, POST /api/admin/places, PUT /api/admin/places/{placeId}, DELETE /api/admin/places/{placeId}
# expects: only an admin may use the place routes: a business account and an anonymous caller get 403 (SecurityConfig: /api/admin/**) -> Refuse others
# expects: an admin creates a region under a country, a destination under the region and a departure point under the destination, each with names, aliases and coordinates; a client-sent id is ignored and the rows hold each field (AdminPlacesRest.java: postPlace; AdminGeographyService.java: savePlace) -> Create places
# expects: a departure point may sit directly under a region (PlaceKind.java: allowedParents) -> Create places
# expects: a departure point links to a Nausys location, stored as its mapping (AdminGeographyService.java: savePlace; PlaceRepository.java: insertNausysMapping) -> Create places
# expects: an admin lists the places with their ref, parent, English ancestors, Nausys location, whether they are open, and what uses them (AdminPlacesRest.java: getPlaces; AdminGeographyService.java: findPlaces, placeResponse) -> List places
# expects: a place moved under itself is refused with 400 (AdminGeographyService.java: savePlace) -> Refuse bad places
# expects: a place under a parent its kind may not have, a country kind, a status other than ACTIVE or DISABLED, one coordinate alone and an unknown parent are refused with 400 (AdminGeographyService.java: savePlace) -> Refuse bad places
# expects: a missing English name, a malformed parent, a blank alias and an out-of-range latitude are refused with their error codes (AdminPlaceDto.java: AdminPlaceDto) -> Refuse bad places
# expects: a Nausys location on a place that is not a departure point is refused with 400 (AdminGeographyService.java: savePlace) -> Refuse bad places
# expects: a second place with the same English name under the same parent, and a Nausys location another place links to, are refused with 409 (AdminGeographyService.java: savePlace) -> Refuse duplicates
# expects: renaming a place keeps its id and its ref, so crew areas, yachts and bookings keep pointing at it; a new Nausys location replaces the old mapping (AdminGeographyService.java: savePlace) -> Update place
# expects: the list counts the crew, yachts and upcoming bookings that use a place and the places below it (AdminGeographyService.java: usage, impact) -> Guard places in use
# expects: moving a place that crew, yachts, bookings or child places use, or changing its kind, is refused with 409; an unused place moves (AdminGeographyService.java: savePlace, hasDependents) -> Guard places in use
# expects: deleting a place with child places, crew areas, a yacht or bookings is refused with 409 (AdminGeographyService.java: deletePlace, hasDependents) -> Guard places in use
# expects: deleting an unused place removes it and its Nausys mapping; updating or deleting a missing place answers 404 (AdminGeographyService.java: deletePlace, savePlace) -> Delete place

p=verify-geo-admin-places
admin=$p-admin cust=$p-cust
skipper="" yacht=""

cleanup() {
  [[ -z "$skipper$yacht" ]] || search-product --delete $skipper $yacht || true
  for id in $(db "select id from skp_place where name->>'textEN' like '$p-%' order by parent_fk is null, id desc"); do
    api --as $admin DELETE /api/admin/places/$id > /dev/null || true
  done
}

account $admin admin > /dev/null
account $p-business business > /dev/null
account $cust user > /dev/null
cleanup
greece=$(place greece)
body() {
  local extra=${4:-}
  jq -nc --arg n "$1" --arg k "$2" --arg parent "$3" --argjson extra "${extra:-null}" '{status: "ACTIVE", kind: $k, parent: $parent, nameTranslations: {textEN: $n, textEL: ($n + "-el")}} + ($extra // {})'
}
post() { api --as $admin --json "$(body "$@")" POST /api/admin/places; }
listed() { api --as $admin GET /api/admin/places | jq -ec --argjson id "$1" '.[] | select(.id == $id)'; }
id_of() { echo "${1#place:}"; }
ext=$((900000 + $$ % 90000))

step "Refuse others" "A business account and an anonymous caller get 403 on every place route, and nothing is stored."
api --as $p-business --expect 403 GET /api/admin/places > /dev/null
api --as $p-business --expect 403 --json "$(body $p-nobody REGION "$greece")" POST /api/admin/places > /dev/null
api --expect 403 GET /api/admin/places > /dev/null
api --expect 403 --json "$(body $p-nobody REGION "$greece")" PUT /api/admin/places/1 > /dev/null
api --expect 403 DELETE /api/admin/places/1 > /dev/null
test "$(db "select count(*) from skp_place where name->>'textEN' like '$p-%'")" = 0

step "Create places" "An admin creates a region with a stray id, a destination under it, a point under the destination linked to a Nausys location, and a point straight under the region; the responses and rows hold each field."
created=$(post $p-region REGION "$greece" '{"id":999999,"aliases":["  verify-region-alias  "],"latitude":36.9,"longitude":27.1}')
echo "$created" > "$EVIDENCE/region-created.json"
region=$(jq -er .ref <<< "$created")
test "$(id_of "$region")" != 999999
jq -e --arg g "$greece" --arg n "$p-region" '.kind == "REGION" and .status == "ACTIVE" and .parent == $g and .name == $n and .ancestors == ["Greece"]
  and .nameTranslations.textEL == ($n + "-el") and .aliases == ["verify-region-alias"] and .latitude == 36.9 and .longitude == 27.1 and .open == true' <<< "$created" > /dev/null
destination=$(post $p-town DESTINATION "$region" | jq -er .ref)
point_json=$(post $p-port DEPARTURE_POINT "$destination" "{\"nausysLocationId\":$ext,\"latitude\":36.8,\"longitude\":27.2}")
echo "$point_json" > "$EVIDENCE/point-created.json"
point=$(jq -er .ref <<< "$point_json")
jq -e --arg d "$destination" --arg n "$p-town" --arg r "$p-region" --argjson ext "$ext" '.kind == "DEPARTURE_POINT" and .parent == $d and .ancestors == [$n, $r, "Greece"] and .nausysLocationId == $ext' <<< "$point_json" > /dev/null
direct=$(post $p-direct DEPARTURE_POINT "$region" | jq -er .ref)
row=$(db "select status, kind, parent_fk, parent_kind, name->>'textEL', aliases::text, latitude, longitude from skp_place where id = $(id_of "$region")")
echo "$row" > "$EVIDENCE/region-row.txt"
test "$row" = "ACTIVE|REGION|||$p-region-el|[\"verify-region-alias\"]|36.9|27.1"
test "$(db "select parent_fk || '|' || parent_kind from skp_place where id = $(id_of "$direct")")" = "$(id_of "$region")|REGION"
test "$(db "select external_location_id || '|' || source from skp_place_mapping where place_fk = $(id_of "$point")")" = "$ext|NAUSYS"

step "List places" "The list holds the new places with their parents and ancestors, and the seeded Kos Marina."
all=$(api --as $admin GET /api/admin/places)
echo "$all" > "$EVIDENCE/places.json"
jq -e --arg p "$point" --arg d "$destination" '(map(select(.ref == $p))[0] | .parent == $d and .open == true and .impact == {places: 0, crew: 0, yachts: 0, upcomingBookings: 0})
  and any(.[]; .name == "Kos Marina" and .ancestors == ["Kos", "Dodecanese", "Greece"])' <<< "$all" > /dev/null

step "Refuse bad places" "An unused region moved under itself or under its own destination, wrong parent kinds, a country kind, a HIDDEN status, one coordinate, an unknown parent, a Nausys location on a region, and missing or malformed fields are refused, and nothing is stored."
for bad in "$(body $p-bad REGION "$region")" "$(body $p-bad DESTINATION "$greece")" "$(body $p-bad DEPARTURE_POINT "$point")" \
  "$(body $p-bad COUNTRY "$greece")" "$(body $p-bad REGION "$greece" '{"status":"HIDDEN"}')" "$(body $p-bad REGION "$greece" '{"latitude":36.0}')" \
  "$(body $p-bad REGION place:999999999)" "$(body $p-bad REGION country:999999999)" "$(body $p-bad REGION "$greece" '{"nausysLocationId":1}')"; do
  api --as $admin --expect 400 --json "$bad" POST /api/admin/places > "$EVIDENCE/refused.json"
done
code() { api --as $admin --expect 400 --json "$1" POST /api/admin/places | jq -r '.errors[0].code'; }
test "$(code "$(body $p-bad REGION "$greece" | jq -c 'del(.nameTranslations.textEN)')")" = place.nameTranslations.textEN.null
test "$(code "$(body $p-bad REGION greece)")" = place.parent.invalid
test "$(code "$(body $p-bad REGION "$greece" '{"aliases":[" "]}')")" = place.aliases.blank
test "$(code "$(body $p-bad REGION "$greece" '{"latitude":95,"longitude":20}')")" = place.latitude.invalid
test "$(db "select count(*) from skp_place where name->>'textEN' = '$p-bad'")" = 0
lone=$(api --as $admin --json "$(body $p-lone REGION "$greece")" POST /api/admin/places | jq -er .ref)
api --as $admin --expect 400 --json "$(body $p-lone DESTINATION "$lone")" PUT /api/admin/places/${lone#place:} > "$EVIDENCE/own-parent.json"
lone_child=$(api --as $admin --json "$(body $p-lone-child DESTINATION "$lone")" POST /api/admin/places | jq -er .ref)
api --as $admin --expect 400 --json "$(body $p-lone DESTINATION "$lone_child")" PUT /api/admin/places/${lone#place:} > "$EVIDENCE/cycle.json"
jq -e '.message == "A place cannot sit under itself"' "$EVIDENCE/cycle.json" > /dev/null
test "$(db "select kind || '|' || coalesce(parent_fk::text, '') from skp_place where id = ${lone#place:}")" = "REGION|"

step "Refuse duplicates" "A second region with the same English name in another case, and a point linked to a Nausys location another point has, get 409."
api --as $admin --expect 409 --json "$(body "$(tr a-z A-Z <<< $p-region)" REGION "$greece")" POST /api/admin/places > /dev/null
api --as $admin --expect 409 --json "$(body $p-twin DEPARTURE_POINT "$region" "{\"nausysLocationId\":$ext}")" POST /api/admin/places > /dev/null
test "$(db "select count(*) from skp_place where name->>'textEN' = '$p-twin'")" = 0

step "Update place" "Renaming the point and moving its Nausys link keep its id; the old mapping is replaced; a missing place answers 404."
renamed=$(api --as $admin --json "$(body $p-port-renamed DEPARTURE_POINT "$destination" "{\"id\":999998,\"nausysLocationId\":$((ext + 1)),\"aliases\":[\"verify-old-name\"]}")" PUT /api/admin/places/$(id_of "$point"))
echo "$renamed" > "$EVIDENCE/point-renamed.json"
jq -e --arg p "$point" --arg n "$p-port-renamed" '.ref == $p and .name == $n and .aliases == ["verify-old-name"]' <<< "$renamed" > /dev/null
test "$(db "select string_agg(external_location_id::text, ',') from skp_place_mapping where place_fk = $(id_of "$point")")" = "$((ext + 1))"
api --as $admin --expect 404 --json "$(body $p-ghost REGION "$greece")" PUT /api/admin/places/999999997 > /dev/null

step "Guard places in use" "A skipper departs from the region, a yacht from the point and a customer books it; the list counts them, moving the point or changing its kind gets 409, deleting the region, the destination or the point gets 409, and an unused point moves."
skipper=$(search-product skipper $p-owner --region $p-region --days 2027-06-01..2027-06-30:100)
yacht=$(search-product yacht $p-yacht --days 2027-06-01..2027-06-30:100)
yacht departure "$yacht" "$(id_of "$point")"
api --as $cust --expect 201 --json "$(jq -nc --argjson y "$yacht" --arg q "$(yacht quote $cust "$yacht" 2027-06-10 2027-06-12 2)" '{product: $y, from: "2027-06-10", to: "2027-06-12", guests: 2, quote: $q}')" POST /api/bookings > /dev/null
listed "$(id_of "$region")" > "$EVIDENCE/region-impact.json"
jq -e '.impact == {places: 3, crew: 1, yachts: 1, upcomingBookings: 1}' "$EVIDENCE/region-impact.json" > /dev/null
listed "$(id_of "$point")" | jq -e '.impact == {places: 0, crew: 0, yachts: 1, upcomingBookings: 1}' > /dev/null
api --as $admin --expect 409 --json "$(body $p-port-renamed DEPARTURE_POINT "$region")" PUT /api/admin/places/$(id_of "$point") > /dev/null
api --as $admin --expect 409 --json "$(body $p-town DEPARTURE_POINT "$region")" PUT /api/admin/places/$(id_of "$destination") > /dev/null
for ref in "$region" "$destination" "$point"; do api --as $admin --expect 409 DELETE /api/admin/places/$(id_of "$ref") > /dev/null; done
test "$(db "select parent_fk from skp_place where id = $(id_of "$point")")" = "$(id_of "$destination")"
api --as $admin --json "$(body $p-direct DEPARTURE_POINT "$destination")" PUT /api/admin/places/$(id_of "$direct") | jq -e --arg d "$destination" '.parent == $d' > /dev/null

step "Delete place" "Deleting the unused point removes it; a missing place answers 404, and its neighbors stay."
db "insert into skp_place_mapping (place_fk, external_location_id, source) values ($(id_of "$direct"), $((ext + 2)), 'NAUSYS')" > /dev/null
api --as $admin DELETE /api/admin/places/$(id_of "$direct") > /dev/null
test "$(db "select count(*) from skp_place where id = $(id_of "$direct")")" = 0
test "$(db "select count(*) from skp_place_mapping where external_location_id = $((ext + 2))")" = 0
api --as $admin --expect 404 DELETE /api/admin/places/999999996 > /dev/null
test "$(db "select count(*) from skp_place where id in ($(id_of "$point"), $(id_of "$destination"))")" = 2
