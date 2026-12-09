# An admin lists, creates, edits and deletes regions (a named part of a country that locations belong to).
# touches: src/main/java/com/skippit/location/AdminRegionsRest.java src/main/java/com/skippit/location/LocationService.java src/main/java/com/skippit/location/TransformLocation.java
# covers: GET /api/admin/regions, POST /api/admin/regions, PUT /api/admin/regions/{regionId}, DELETE /api/admin/regions/{regionId}
# expects: a non-admin account and an anonymous caller are refused every region route with 403 (AdminRegionsRest.java: getRegions, postRegion, putRegion, deleteRegion) -> Refuse others
# expects: an admin creates a region with code, status, every translation and a country, and the response and stored row show each field (AdminRegionsRest.java: postRegion; LocationService.java: createRegion; TransformLocation.java: fromDto) -> Create region
# expects: the region's country is read from country.id, and the response shows that country's iso and name (TransformLocation.java: getCountry; LocationService.java: createRegion) -> Create region
# expects: a body id is ignored when creating, so a second region is added and the first stays unchanged (AdminRegionsRest.java: postRegion) -> Ignore body id
# expects: a region without an English name is refused with region.nameTranslations.textEN.null (AdminRegionsRest.java: postRegion) -> Refuse invalid create
# expects: a region without country.id is refused with region.country.id.null (AdminRegionsRest.java: postRegion) -> Refuse invalid create
# expects: a region whose country does not exist is refused with 400 (LocationService.java: createRegion) -> Refuse invalid create
# expects: the list shows every region with its country and translations (AdminRegionsRest.java: getRegions; LocationService.java: findAllRegions) -> List regions
# expects: an admin changes every field of a region, and the list and stored row show the new values (AdminRegionsRest.java: putRegion; LocationService.java: updateRegion; TransformLocation.java: fromDto) -> Update region
# expects: a region moves to another country when country.id changes (LocationService.java: updateRegion; TransformLocation.java: getCountry) -> Update region
# expects: the path id wins over the body id when updating (AdminRegionsRest.java: putRegion) -> Update region
# expects: updating an unknown region gives 404 (LocationService.java: updateRegion) -> Refuse invalid update
# expects: an update without an English name or without country.id is refused (AdminRegionsRest.java: putRegion) -> Refuse invalid update
# expects: a region that has locations cannot be deleted and answers 409 (AdminRegionsRest.java: deleteRegion; LocationService.java: hasLocationsForRegion) -> Delete refused with locations
# expects: a region without locations is deleted for good, row and list entry (AdminRegionsRest.java: deleteRegion; LocationService.java: hardDeleteRegion) -> Delete region
# expects: deleting an unknown region id answers 200 and changes nothing (LocationService.java: hardDeleteRegion) -> Delete region

p=verify-geo-admin-regions-
cleanup() {
  db "delete from skp_location where region_fk in (select id from skp_region where code like '${p}%')" > /dev/null || true
  db "delete from skp_region where code like '${p}%'" > /dev/null || true
}
cleanup

admin=${p}admin
account $admin admin > /dev/null
account ${p}business business > /dev/null
greece=$(country ${p}greece)
italy=$(country ${p}italy)

step "Refuse others" "A business account and a caller without a token get 403 on all four region routes."
body=$(jq -nc --argjson c "$greece" --arg code "${p}refused" '{code: $code, nameTranslations: {textEN: "Refused"}, country: {id: $c}}')
for who in "--as ${p}business" ""; do
  api $who --expect 403 GET /api/admin/regions > /dev/null
  api $who --expect 403 --json "$body" POST /api/admin/regions > /dev/null
  api $who --expect 403 --json "$body" PUT /api/admin/regions/1 > /dev/null
  api $who --expect 403 DELETE /api/admin/regions/1 > /dev/null
done
test "$(db "select count(*) from skp_region where code = '${p}refused'")" = 0

step "Create region" "An admin creates a region with every field; the response and the stored row show each value."
create=$(jq -nc --argjson c "$greece" --arg code "${p}crete" '{code: $code, status: "ACTIVE",
  nameTranslations: {textEN: "Verify Crete", textEL: "Κρήτη", textDE: "Kreta", textHR: "Kreta", textIT: "Creta", textFR: "Crète"}, country: {id: $c}}')
r1=$(api --as $admin --json "$create" POST /api/admin/regions)
echo "$r1" > "$EVIDENCE/region-created.json"
id1=$(jq -er .id <<< "$r1")
jq -e --argjson c "$greece" --arg code "${p}crete" '.status == "ACTIVE" and .code == $code and .name == "Verify Crete"
  and .nameTranslations.textEN == "Verify Crete" and .nameTranslations.textEL == "Κρήτη" and .nameTranslations.textDE == "Kreta"
  and .nameTranslations.textHR == "Kreta" and .nameTranslations.textIT == "Creta" and .nameTranslations.textFR == "Crète"
  and .country.id == $c and .country.iso == "GR" and .country.name == "verify-geo-admin-regions-greece"' <<< "$r1" > /dev/null
row=$(db "select status, code, name->>'textEN', name->>'textEL', name->>'textFR', country_fk from skp_region where id = $id1")
echo "$row" > "$EVIDENCE/region-row.txt"
test "$row" = "ACTIVE|${p}crete|Verify Crete|Κρήτη|Crète|$greece"

step "Ignore body id" "A create whose body carries the first region's id adds a second region and leaves the first as it was."
second=$(jq -nc --argjson id "$id1" --argjson c "$greece" --arg code "${p}rhodes" '{id: $id, code: $code, status: "ACTIVE", nameTranslations: {textEN: "Verify Rhodes"}, country: {id: $c}}')
r2=$(api --as $admin --json "$second" POST /api/admin/regions)
id2=$(jq -er .id <<< "$r2")
test "$id2" != "$id1"
test "$(db "select code from skp_region where id = $id1")" = "${p}crete"
test "$(db "select code from skp_region where id = $id2")" = "${p}rhodes"

step "Refuse invalid create" "A region without an English name, without country.id, or with an unknown country is refused with 400 and nothing is stored."
bad=$(api --as $admin --expect 400 --json "$(jq -nc --argjson c "$greece" --arg code "${p}noname" '{code: $code, nameTranslations: {textEL: "Χωρίς"}, country: {id: $c}}')" POST /api/admin/regions)
echo "$bad" > "$EVIDENCE/refused-no-name.json"
jq -e '.errors[0].code == "region.nameTranslations.textEN.null"' <<< "$bad" > /dev/null
bad=$(api --as $admin --expect 400 --json "$(jq -nc --arg code "${p}nocountry" '{code: $code, nameTranslations: {textEN: "No country"}}')" POST /api/admin/regions)
echo "$bad" > "$EVIDENCE/refused-no-country.json"
jq -e '.errors[0].code == "region.country.id.null"' <<< "$bad" > /dev/null
api --as $admin --expect 400 --json "$(jq -nc --arg code "${p}ghost" '{code: $code, nameTranslations: {textEN: "Ghost country"}, country: {id: 999999999}}')" POST /api/admin/regions > /dev/null
test "$(db "select count(*) from skp_region where code in ('${p}noname', '${p}nocountry', '${p}ghost')")" = 0

step "List regions" "The list contains both created regions with country and translations."
list=$(api --as $admin GET /api/admin/regions)
echo "$list" | jq --arg p "$p" '[.[] | select(.code | startswith($p))]' > "$EVIDENCE/regions-list.json"
jq -e --argjson id1 "$id1" --argjson id2 "$id2" --argjson c "$greece" '[.[] | select(.id == $id1 or .id == $id2)] | length == 2
  and (map(select(.id == $id1))[0] | .name == "Verify Crete" and .country.id == $c and .nameTranslations.textDE == "Kreta")' <<< "$list" > /dev/null

step "Update region" "An admin changes every field and the country; the list and the stored row show the new values, and the path id wins over the body id."
update=$(jq -nc --argjson wrong "$id2" --argjson c "$italy" --arg code "${p}sicily" '{id: $wrong, code: $code, status: "HIDDEN",
  nameTranslations: {textEN: "Verify Sicily", textEL: "Σικελία", textIT: "Sicilia", textES: "Sicilia"}, country: {id: $c}}')
upd=$(api --as $admin --json "$update" PUT /api/admin/regions/$id1)
echo "$upd" > "$EVIDENCE/region-updated.json"
jq -e --argjson id1 "$id1" --argjson c "$italy" --arg code "${p}sicily" '.id == $id1 and .status == "HIDDEN" and .code == $code and .name == "Verify Sicily"
  and .nameTranslations.textEL == "Σικελία" and .nameTranslations.textIT == "Sicilia" and .nameTranslations.textES == "Sicilia"
  and .nameTranslations.textDE == null and .country.id == $c and .country.iso == "IT"' <<< "$upd" > /dev/null
list=$(api --as $admin GET /api/admin/regions)
jq -e --argjson id1 "$id1" --argjson c "$italy" '(.[] | select(.id == $id1)) | .name == "Verify Sicily" and .country.id == $c' <<< "$list" > /dev/null
row=$(db "select status, code, name->>'textEN', name->>'textDE', country_fk from skp_region where id = $id1")
echo "$row" > "$EVIDENCE/region-row-updated.txt"
test "$row" = "HIDDEN|${p}sicily|Verify Sicily||$italy"
test "$(db "select code from skp_region where id = $id2")" = "${p}rhodes"

step "Refuse invalid update" "An unknown region id gives 404; a body without an English name or without country.id gives 400; the stored region stays unchanged."
ok=$(jq -nc --argjson c "$greece" '{code: "verify-geo-admin-regions-ghost", nameTranslations: {textEN: "Ghost"}, country: {id: $c}}')
api --as $admin --expect 404 --json "$ok" PUT /api/admin/regions/999999999 > /dev/null
bad=$(api --as $admin --expect 400 --json "$(jq -nc --argjson c "$greece" '{code: "x", nameTranslations: {textEL: "Χωρίς"}, country: {id: $c}}')" PUT /api/admin/regions/$id1)
jq -e '.errors[0].code == "region.nameTranslations.textEN.null"' <<< "$bad" > /dev/null
bad=$(api --as $admin --expect 400 --json '{"code":"x","nameTranslations":{"textEN":"No country"}}' PUT /api/admin/regions/$id1)
jq -e '.errors[0].code == "region.country.id.null"' <<< "$bad" > /dev/null
test "$(db "select code from skp_region where id = $id1")" = "${p}sicily"

step "Delete refused with locations" "A region that has a location cannot be deleted: 409, and the region and the location remain."
loc=$(api --as $admin --json "$(jq -nc --argjson r "$id1" --arg code "${p}marina" '{code: $code, status: "ACTIVE", latitude: 37.5, longitude: 15.1, nameTranslations: {textEN: "Verify Marina"}, region: {id: $r}}')" POST /api/admin/locations)
echo "$loc" > "$EVIDENCE/location-created.json"
locid=$(jq -er .id <<< "$loc")
api --as $admin --expect 409 DELETE /api/admin/regions/$id1 > /dev/null
test "$(db "select count(*) from skp_region where id = $id1")" = 1
test "$(db "select count(*) from skp_location where id = $locid")" = 1

step "Delete region" "After the location is deleted the region is deleted for good: row and list entry are gone, its neighbor stays; an unknown id answers 200."
api --as $admin DELETE /api/admin/locations/$locid > /dev/null
api --as $admin DELETE /api/admin/regions/$id1 > /dev/null
test "$(db "select count(*) from skp_region where id = $id1")" = 0
list=$(api --as $admin GET /api/admin/regions)
jq -e --argjson id1 "$id1" --argjson id2 "$id2" '([.[] | select(.id == $id1)] | length == 0) and ([.[] | select(.id == $id2)] | length == 1)' <<< "$list" > /dev/null
api --as $admin --expect 200 DELETE /api/admin/regions/999999999 > /dev/null
test "$(db "select count(*) from skp_region where id = $id2")" = 1
