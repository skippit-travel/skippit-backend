# An admin lists, creates, changes and deletes the locations (marinas) that listings refer to, with their optional Nausys mapping.
# touches: src/main/java/com/skippit/location/AdminLocationsRest.java src/main/java/com/skippit/location/LocationService.java src/main/java/com/skippit/location/TransformLocation.java
# covers: GET /api/admin/locations, POST /api/admin/locations, PUT /api/admin/locations/{locationId}, DELETE /api/admin/locations/{locationId}
# expects: only an admin may use the location routes: a business account and an anonymous caller get 403 (SecurityConfig: /api/admin/**) -> Refuse others
# expects: an admin creates a location with every field and a Nausys mapping; the response and the stored location and mapping rows hold each one (AdminLocationsRest.java: postLocation; LocationService.java: createLocation; TransformLocation.java: fromDto, newLocationMapping) -> Create location
# expects: a client-sent id is ignored on create and a new id is assigned (AdminLocationsRest.java: postLocation) -> Create location
# expects: a location created without a mapping has no mapping row and no mapping in the response (LocationService.java: createLocation) -> Create without mapping
# expects: an admin lists the locations with their region and country (AdminLocationsRest.java: getLocations; LocationService.java: findAllLocations) -> List locations
# expects: a location without a region is refused with location.region.id.null (AdminLocationDto: location.region.id.null) -> Refuse bad location
# expects: a location without an English name is refused with location.nameTranslations.textEN.null (AdminLocationDto: location.nameTranslations.textEN.null) -> Refuse bad location
# expects: a mapping without externalLocationId or without source is refused with its error code (LocationMappingDto: location.nausysLocationMapping.externalLocationId.null, location.nausysLocationMapping.source.null) -> Refuse bad location
# expects: a location whose region does not exist is refused with 400 (LocationService.java: createLocation) -> Refuse bad location
# expects: an admin changes every field of a location, including its region, and the path id wins over a body id (AdminLocationsRest.java: putLocation; LocationService.java: updateLocation; TransformLocation.java: fromDto) -> Add mapping on update
# expects: updating a location with a mapping gives it a mapping when it had none (LocationService.java: updateLocation; TransformLocation.java: newLocationMapping) -> Add mapping on update
# expects: updating a location with a new externalLocationId changes its existing mapping and creates no second one (LocationService.java: updateLocation) -> Change mapping on update
# expects: updating a location with the externalLocationId it already has keeps its mapping (LocationService.java: updateLocation) -> Keep mapping on update
# expects: updating a location that does not exist answers 404 (LocationService.java: updateLocation) -> Update missing location
# expects: deleting a location removes its mapping and the location, and leaves its neighbor (AdminLocationsRest.java: deleteLocation; LocationService.java: deleteLocation) -> Delete location
# expects: deleting a location that does not exist answers 2xx and changes nothing (LocationService.java: deleteLocation) -> Delete missing location

admin=verify-geo-admin-locations-admin
prefix=verify-geo-admin-locations-

cleanup() {
  for id in $(db "select id from skp_location where name->>'textEN' like '${prefix}%'"); do
    api --as $admin DELETE /api/admin/locations/$id > /dev/null || true
  done
  for id in $(db "select id from skp_region where name->>'textEN' like '${prefix}%'"); do
    api --as $admin DELETE /api/admin/regions/$id > /dev/null || true
  done
  for id in $(db "select id from skp_country where name->>'textEN' like '${prefix}%'"); do
    api --as $admin DELETE /api/admin/countries/$id > /dev/null || true
  done
}

account $admin admin > /dev/null
account verify-geo-admin-locations-business business > /dev/null
cleanup

country=$(api --as $admin --json "{\"iso\":\"VL\",\"nameTranslations\":{\"textEN\":\"${prefix}country\"}}" POST /api/admin/countries | jq -er .id)
region_a=$(api --as $admin --json "{\"code\":\"vla\",\"country\":{\"id\":$country},\"nameTranslations\":{\"textEN\":\"${prefix}region-a\"}}" POST /api/admin/regions | jq -er .id)
region_b=$(api --as $admin --json "{\"code\":\"vlb\",\"country\":{\"id\":$country},\"nameTranslations\":{\"textEN\":\"${prefix}region-b\"}}" POST /api/admin/regions | jq -er .id)
ext=$((700000000 + RANDOM * 10000 + RANDOM % 10000))
ext2=$((ext + 1))

step "Refuse others" "A business account and an anonymous caller get 403 on every location route."
api --as verify-geo-admin-locations-business --expect 403 GET /api/admin/locations > /dev/null
api --as verify-geo-admin-locations-business --expect 403 --json "{\"region\":{\"id\":$region_a},\"nameTranslations\":{\"textEN\":\"${prefix}no\"}}" POST /api/admin/locations > /dev/null
api --expect 403 GET /api/admin/locations > /dev/null
test "$(db "select count(*) from skp_location where name->>'textEN' like '${prefix}%'")" = 0

step "Create location" "An admin creates a location with every field, a Nausys mapping and a stray id; a new id is assigned, and the response and the stored rows hold each field."
created=$(api --as $admin --json "{\"id\":999999,\"code\":\"vlc\",\"name\":\"ignored\",\"status\":\"HIDDEN\",\"latitude\":37.5,\"longitude\":23.25,\"region\":{\"id\":$region_a},\"nameTranslations\":{\"textEN\":\"${prefix}one\",\"textEL\":\"${prefix}ena\"},\"nausysLocationMapping\":{\"externalLocationId\":$ext,\"source\":\"NAUSYS\"}}" POST /api/admin/locations)
echo "$created" > "$EVIDENCE/location-created.json"
id=$(jq -er .id <<< "$created")
test "$id" != 999999
jq -e --argjson region "$region_a" --argjson country "$country" --argjson ext "$ext" '.status == "HIDDEN" and .code == "vlc" and .name == "verify-geo-admin-locations-one"
  and .latitude == 37.5 and .longitude == 23.25 and .region.id == $region and .region.country.id == $country
  and .nameTranslations.textEL == "verify-geo-admin-locations-ena"
  and .nausysLocationMapping.externalLocationId == $ext and .nausysLocationMapping.source == "NAUSYS"' <<< "$created" > /dev/null
row=$(db "select status, code, latitude, longitude, region_fk, name->>'textEN', name->>'textEL' from skp_location where id = $id")
echo "$row" > "$EVIDENCE/location-row.txt"
test "$row" = "HIDDEN|vlc|37.5|23.25|$region_a|${prefix}one|${prefix}ena"
test "$(db "select external_location_id || '|' || source from skp_location_mapping where location_fk = $id")" = "$ext|NAUSYS"
test "$(db "select count(*) from skp_location where id = 999999")" = 0

step "Create without mapping" "An admin creates a location without a mapping; the response has none and no mapping row is stored."
plain=$(api --as $admin --json "{\"region\":{\"id\":$region_a},\"nameTranslations\":{\"textEN\":\"${prefix}plain\"}}" POST /api/admin/locations)
plain_id=$(jq -er .id <<< "$plain")
jq -e '(has("nausysLocationMapping") | not) and .name == "verify-geo-admin-locations-plain"' <<< "$plain" > /dev/null
test "$(db "select count(*) from skp_location_mapping where location_fk = $plain_id")" = 0

step "List locations" "An admin lists the locations; the new one is there with its region and country."
listed=$(api --as $admin GET /api/admin/locations)
echo "$listed" > "$EVIDENCE/location-list.json"
jq -e --argjson id "$id" --argjson plain "$plain_id" --argjson region "$region_a" 'map(.id) as $ids | ($ids | index($id) != null and index($plain) != null)
  and (map(select(.id == $id))[0].region.id == $region)' <<< "$listed" > /dev/null

step "Refuse bad location" "A location without a region, without an English name, with an incomplete mapping, or with an unknown region is refused with its error, and nothing is stored."
bad=$(api --as $admin --expect 400 --json "{\"nameTranslations\":{\"textEN\":\"${prefix}noregion\"}}" POST /api/admin/locations)
jq -e '.errors[0].code == "location.region.id.null"' <<< "$bad" > /dev/null
bad=$(api --as $admin --expect 400 --json "{\"region\":{\"id\":$region_a}}" POST /api/admin/locations)
jq -e '.errors[0].code == "location.nameTranslations.textEN.null"' <<< "$bad" > /dev/null
bad=$(api --as $admin --expect 400 --json "{\"region\":{\"id\":$region_a},\"nameTranslations\":{\"textEN\":\"${prefix}noext\"},\"nausysLocationMapping\":{\"source\":\"NAUSYS\"}}" POST /api/admin/locations)
jq -e '.errors[0].code == "location.nausysLocationMapping.externalLocationId.null"' <<< "$bad" > /dev/null
bad=$(api --as $admin --expect 400 --json "{\"region\":{\"id\":$region_a},\"nameTranslations\":{\"textEN\":\"${prefix}nosource\"},\"nausysLocationMapping\":{\"externalLocationId\":$ext2}}" POST /api/admin/locations)
jq -e '.errors[0].code == "location.nausysLocationMapping.source.null"' <<< "$bad" > /dev/null
api --as $admin --expect 400 --json "{\"region\":{\"id\":999999},\"nameTranslations\":{\"textEN\":\"${prefix}ghostregion\"}}" POST /api/admin/locations > "$EVIDENCE/location-unknown-region.txt"
test "$(db "select count(*) from skp_location where name->>'textEN' like '${prefix}%'")" = 2

step "Add mapping on update" "An admin updates the location without a mapping, changing every field, its region and adding a mapping, with a different id in the body; the location at the path id changes and gets the mapping."
updated=$(api --as $admin --json "{\"id\":999998,\"code\":\"vld\",\"status\":\"ACTIVE\",\"latitude\":38.75,\"longitude\":24.5,\"region\":{\"id\":$region_b},\"nameTranslations\":{\"textEN\":\"${prefix}plain-two\",\"textEL\":\"${prefix}plain-dyo\"},\"nausysLocationMapping\":{\"externalLocationId\":$ext2,\"source\":\"NAUSYS\"}}" PUT /api/admin/locations/$plain_id)
echo "$updated" > "$EVIDENCE/location-updated.json"
jq -e --argjson id "$plain_id" --argjson region "$region_b" --argjson ext "$ext2" '.id == $id and .status == "ACTIVE" and .code == "vld" and .name == "verify-geo-admin-locations-plain-two"
  and .latitude == 38.75 and .longitude == 24.5 and .region.id == $region and .nameTranslations.textEL == "verify-geo-admin-locations-plain-dyo"
  and .nausysLocationMapping.externalLocationId == $ext and .nausysLocationMapping.source == "NAUSYS"' <<< "$updated" > /dev/null
row=$(db "select status, code, latitude, longitude, region_fk, name->>'textEN', name->>'textEL' from skp_location where id = $plain_id")
test "$row" = "ACTIVE|vld|38.75|24.5|$region_b|${prefix}plain-two|${prefix}plain-dyo"
test "$(db "select external_location_id || '|' || source from skp_location_mapping where location_fk = $plain_id")" = "$ext2|NAUSYS"
test "$(db "select count(*) from skp_location where id = 999998")" = 0

step "Change mapping on update" "An admin updates the first location with a new externalLocationId; its mapping holds the new id and there is still one mapping row."
ext3=$((ext + 2))
changed=$(api --as $admin --json "{\"code\":\"vlc\",\"status\":\"HIDDEN\",\"latitude\":37.5,\"longitude\":23.25,\"region\":{\"id\":$region_a},\"nameTranslations\":{\"textEN\":\"${prefix}one\"},\"nausysLocationMapping\":{\"externalLocationId\":$ext3,\"source\":\"NAUSYS\"}}" PUT /api/admin/locations/$id)
echo "$changed" > "$EVIDENCE/location-mapping-changed.json"
test "$(db "select count(*) from skp_location_mapping where location_fk = $id")" = 1
jq -e --argjson ext "$ext3" '.nausysLocationMapping.externalLocationId == $ext' <<< "$changed" > /dev/null
test "$(db "select external_location_id from skp_location_mapping where location_fk = $id")" = "$ext3"

step "Keep mapping on update" "An admin updates the first location again with the same externalLocationId and a new code; the code changes and its one mapping row stays."
kept=$(jq -c --argjson region "$region_a" '{code: "vlk", status, latitude, longitude, region: {id: $region}, nameTranslations, nausysLocationMapping}' <<< "$changed")
api --as $admin --json "$kept" PUT /api/admin/locations/$id > "$EVIDENCE/location-mapping-kept.json"
jq -e --argjson ext "$ext3" '.code == "vlk" and .nausysLocationMapping.externalLocationId == $ext' "$EVIDENCE/location-mapping-kept.json" > /dev/null
test "$(db "select external_location_id from skp_location_mapping where location_fk = $id")" = "$ext3"

step "Update missing location" "Updating a location id that does not exist answers 404 and creates nothing."
api --as $admin --expect 404 --json "{\"region\":{\"id\":$region_a},\"nameTranslations\":{\"textEN\":\"${prefix}ghost\"}}" PUT /api/admin/locations/999997 > /dev/null
test "$(db "select count(*) from skp_location where id = 999997 or name->>'textEN' = '${prefix}ghost'")" = 0

step "Delete location" "An admin deletes the first location; it and its mapping are gone, and the other location stays."
api --as $admin DELETE /api/admin/locations/$id > /dev/null
test "$(db "select count(*) from skp_location where id = $id")" = 0
test "$(db "select count(*) from skp_location_mapping where location_fk = $id")" = 0
test "$(db "select count(*) from skp_location where id = $plain_id")" = 1
after=$(api --as $admin GET /api/admin/locations)
jq -e --argjson id "$id" --argjson plain "$plain_id" 'map(.id) | (index($id) == null) and (index($plain) != null)' <<< "$after" > /dev/null

step "Delete missing location" "Deleting a location id that does not exist answers 2xx and the other location stays."
api --as $admin --expect 2.. DELETE /api/admin/locations/999996 > /dev/null
test "$(db "select count(*) from skp_location where id = $plain_id")" = 1
