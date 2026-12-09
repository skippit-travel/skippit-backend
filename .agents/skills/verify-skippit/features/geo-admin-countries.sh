# An admin lists, creates, changes and deletes the countries that regions, companies and listings refer to.
# touches: src/main/java/com/skippit/location/AdminCountriesRest.java src/main/java/com/skippit/location/LocationService.java src/main/java/com/skippit/location/TransformLocation.java
# covers: GET /api/admin/countries, POST /api/admin/countries, PUT /api/admin/countries/{countryId}, DELETE /api/admin/countries/{countryId}
# expects: only an admin may use the country routes: a business account and an anonymous caller get 403 (SecurityConfig: /api/admin/**) -> Refuse others
# expects: an admin lists the countries with their translated names (AdminCountriesRest.java: getCountries; LocationService.java: findAllCountries) -> List countries
# expects: an admin creates a country with every field, and the stored row and the response hold each one (AdminCountriesRest.java: postCountry; LocationService.java: saveCountry; TransformLocation.java: fromDto) -> Create country
# expects: a client-sent id is ignored on create and a new id is assigned (AdminCountriesRest.java: postCountry) -> Create country
# expects: the response name is the English translation (AdminCountryResponse.java: from) -> Create country
# expects: a country without an iso is refused with country.iso.null (AdminCountryDto: country.iso.null) -> Refuse bad country
# expects: a country without an English name is refused with country.nameTranslations.textEN.null (AdminCountryDto: country.nameTranslations.textEN.null) -> Refuse bad country
# expects: an admin changes every field of a country, the path id wins over a body id, and the changes are stored (AdminCountriesRest.java: putCountry; LocationService.java: updateCountry; TransformLocation.java: fromDto) -> Update country
# expects: updating a country that does not exist answers 404 (LocationService.java: updateCountry) -> Update missing country
# expects: a country that has regions cannot be deleted and answers 409 (AdminCountriesRest.java: deleteCountry; LocationService.java: hasRegionsForCountry) -> Refuse delete with regions
# expects: a country without regions is deleted, the row is gone and the others stay (AdminCountriesRest.java: deleteCountry; LocationService.java: hardDeleteCountry) -> Delete country
# expects: deleting a country that does not exist answers 2xx and changes nothing (LocationService.java: hardDeleteCountry) -> Delete missing country

admin=verify-geo-admin-countries-admin
prefix=verify-geo-admin-countries-

cleanup() {
  for id in $(db "select id from skp_region where name->>'textEN' like '${prefix}%'"); do
    api --as $admin DELETE /api/admin/regions/$id > /dev/null || true
  done
  for id in $(db "select id from skp_country where name->>'textEN' like '${prefix}%'"); do
    api --as $admin DELETE /api/admin/countries/$id > /dev/null || true
  done
}

account $admin admin > /dev/null
account verify-geo-admin-countries-business business > /dev/null
cleanup

step "Refuse others" "A business account and an anonymous caller get 403 on every country route."
api --as verify-geo-admin-countries-business --expect 403 GET /api/admin/countries > /dev/null
api --as verify-geo-admin-countries-business --expect 403 --json '{"iso":"ZZ","nameTranslations":{"textEN":"verify-geo-admin-countries-no"}}' POST /api/admin/countries > /dev/null
api --expect 403 GET /api/admin/countries > /dev/null
test "$(db "select count(*) from skp_country where name->>'textEN' like '${prefix}%'")" = 0

step "Create country" "An admin creates a country with every field and a stray id; a new id is assigned, and the response and the stored row hold each field."
created=$(api --as $admin --json '{"id":999999,"iso":"VA","code":"vac","name":"ignored","status":"HIDDEN","nameTranslations":{"textEN":"verify-geo-admin-countries-one","textEL":"verify-geo-admin-countries-ena"}}' POST /api/admin/countries)
echo "$created" > "$EVIDENCE/country-created.json"
id=$(jq -er .id <<< "$created")
test "$id" != 999999
jq -e '.status == "HIDDEN" and .iso == "VA" and .code == "vac" and .name == "verify-geo-admin-countries-one"
  and .nameTranslations.textEN == "verify-geo-admin-countries-one" and .nameTranslations.textEL == "verify-geo-admin-countries-ena"' <<< "$created" > /dev/null
row=$(db "select status, iso, code, name->>'textEN', name->>'textEL' from skp_country where id = $id")
echo "$row" > "$EVIDENCE/country-row.txt"
test "$row" = "HIDDEN|VA|vac|verify-geo-admin-countries-one|verify-geo-admin-countries-ena"
test "$(db "select count(*) from skp_country where id = 999999")" = 0

step "List countries" "An admin lists the countries; the new one is there with its translated name."
listed=$(api --as $admin GET /api/admin/countries)
echo "$listed" > "$EVIDENCE/country-list.json"
jq -e --argjson id "$id" 'map(select(.id == $id)) | length == 1 and .[0].iso == "VA" and .[0].nameTranslations.textEL == "verify-geo-admin-countries-ena"' <<< "$listed" > /dev/null

step "Refuse bad country" "A country without an iso, with a blank iso, or without an English name is refused with its error code, and nothing is stored."
bad=$(api --as $admin --expect 400 --json '{"nameTranslations":{"textEN":"verify-geo-admin-countries-noiso"}}' POST /api/admin/countries)
jq -e '.errors[0].code == "country.iso.null"' <<< "$bad" > /dev/null
bad=$(api --as $admin --expect 400 --json '{"iso":"  ","nameTranslations":{"textEN":"verify-geo-admin-countries-blankiso"}}' POST /api/admin/countries)
jq -e '.errors[0].code == "country.iso.null"' <<< "$bad" > /dev/null
bad=$(api --as $admin --expect 400 --json '{"iso":"ZZ","nameTranslations":{"textEL":"verify-geo-admin-countries-noen"}}' POST /api/admin/countries)
echo "$bad" > "$EVIDENCE/country-refused.json"
jq -e '.errors[0].code == "country.nameTranslations.textEN.null"' <<< "$bad" > /dev/null
test "$(db "select count(*) from skp_country where name->>'textEN' like '${prefix}%' or name->>'textEL' like '${prefix}%'")" = 1

step "Update country" "An admin changes every field with a different id in the body; the country at the path id changes, and the response and row show each change."
updated=$(api --as $admin --json "{\"id\":999998,\"iso\":\"VB\",\"code\":\"vbc\",\"status\":\"ACTIVE\",\"nameTranslations\":{\"textEN\":\"verify-geo-admin-countries-two\",\"textEL\":\"verify-geo-admin-countries-dyo\"}}" PUT /api/admin/countries/$id)
echo "$updated" > "$EVIDENCE/country-updated.json"
jq -e --argjson id "$id" '.id == $id and .status == "ACTIVE" and .iso == "VB" and .code == "vbc" and .name == "verify-geo-admin-countries-two"
  and .nameTranslations.textEL == "verify-geo-admin-countries-dyo"' <<< "$updated" > /dev/null
row=$(db "select status, iso, code, name->>'textEN', name->>'textEL' from skp_country where id = $id")
test "$row" = "ACTIVE|VB|vbc|verify-geo-admin-countries-two|verify-geo-admin-countries-dyo"
test "$(db "select count(*) from skp_country where id = 999998")" = 0

step "Update missing country" "Updating a country id that does not exist answers 404 and creates nothing."
api --as $admin --expect 404 --json '{"iso":"ZZ","nameTranslations":{"textEN":"verify-geo-admin-countries-ghost"}}' PUT /api/admin/countries/999997 > /dev/null
test "$(db "select count(*) from skp_country where id = 999997 or name->>'textEN' = 'verify-geo-admin-countries-ghost'")" = 0

step "Refuse delete with regions" "A country that has a region answers 409 on delete and stays."
region=$(api --as $admin --json "{\"code\":\"vrg\",\"country\":{\"id\":$id},\"nameTranslations\":{\"textEN\":\"verify-geo-admin-countries-region\"}}" POST /api/admin/regions | jq -er .id)
api --as $admin --expect 409 DELETE /api/admin/countries/$id > /dev/null
test "$(db "select count(*) from skp_country where id = $id")" = 1

step "Delete country" "After its region is removed the country is deleted; its row is gone and a neighbor country stays."
other=$(api --as $admin --json '{"iso":"VC","nameTranslations":{"textEN":"verify-geo-admin-countries-neighbor"}}' POST /api/admin/countries | jq -er .id)
api --as $admin DELETE /api/admin/regions/$region > /dev/null
api --as $admin DELETE /api/admin/countries/$id > /dev/null
test "$(db "select count(*) from skp_country where id = $id")" = 0
test "$(db "select count(*) from skp_country where id = $other")" = 1
after=$(api --as $admin GET /api/admin/countries)
jq -e --argjson id "$id" --argjson other "$other" 'map(.id) | (index($id) == null) and (index($other) != null)' <<< "$after" > /dev/null

step "Delete missing country" "Deleting a country id that does not exist answers 2xx and the neighbor country stays."
api --as $admin --expect 2.. DELETE /api/admin/countries/999996 > /dev/null
test "$(db "select count(*) from skp_country where id = $other")" = 1
