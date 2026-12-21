# An admin lists, creates, changes and deletes the countries used for addresses, and opens or closes a country's marketplace.
# shares: marketplace: reads the site-wide pricing and payment settings
# touches: src/main/java/com/skippit/location/AdminCountriesRest.java src/main/java/com/skippit/location/AdminGeographyService.java src/main/java/com/skippit/location/AdminCountryDto.java src/main/java/com/skippit/location/AdminCountryResponse.java src/main/java/com/skippit/location/Country.java src/main/java/com/skippit/location/PlaceTree.java src/main/java/com/skippit/booking/BookingService.java
# covers: GET /api/admin/countries, POST /api/admin/countries, PUT /api/admin/countries/{countryId}, DELETE /api/admin/countries/{countryId}
# expects: only an admin may use the country routes: a business account and an anonymous caller get 403 (SecurityConfig: /api/admin/**) -> Refuse others
# expects: an admin lists the countries with their translated names, market switch, what uses them and their companies; Greece is seeded with its market open (AdminCountriesRest.java: getCountries; AdminGeographyService.java: findCountries) -> List countries
# expects: an admin creates a country with every field; the iso is stored upper-cased, a client-sent id is ignored, and the stored row and the response hold each field (AdminCountriesRest.java: postCountry; AdminGeographyService.java: saveCountry) -> Create country
# expects: the response name is the English translation (AdminCountryResponse.java: from) -> Create country
# expects: a country without an iso, with an iso that is not two letters, or without an English name is refused with its error code (AdminCountryDto.java: AdminCountryDto) -> Refuse bad country
# expects: an iso another country has is refused with 409, also in another case (AdminGeographyService.java: saveCountry) -> Refuse bad country
# expects: an admin changes every field of a country, the path id wins over a body id, and the changes are stored (AdminCountriesRest.java: putCountry; AdminGeographyService.java: saveCountry) -> Update country
# expects: updating or deleting a country that does not exist answers 404 (AdminGeographyService.java: saveCountry, deleteCountry) -> Update missing country, Delete country
# expects: a country that has places cannot be deleted and answers 409 (AdminGeographyService.java: deleteCountry) -> Refuse delete in use
# expects: a country without places, crew areas or companies is deleted, the row is gone and the others stay (AdminCountriesRest.java: deleteCountry; AdminGeographyService.java: deleteCountry) -> Delete country
# expects: closing a country's market keeps it among the address countries and hides its places from place search, crew search and a new overview, while an earlier booking still shows its departure (Country.java: isOpenMarket; PlaceTree.java: isOpen; BookingViews.java: departure) -> Close market

admin=verify-geo-admin-countries-admin
p=verify-geo-admin-countries
prefix=$p-
cust=$p-cust
skipper=""

cleanup() {
  [[ -z "$skipper" ]] || search-product --delete $skipper || true
  for id in $(db "select id from skp_place where name->>'textEN' like '${prefix}%' order by parent_fk is null, id desc"); do
    api --as $admin DELETE /api/admin/places/$id > /dev/null || true
  done
  for id in $(db "select id from skp_country where name->>'textEN' like '${prefix}%'"); do
    api --as $admin DELETE /api/admin/countries/$id > /dev/null || true
  done
}

account $admin admin > /dev/null
account $p-business business > /dev/null
account $cust user > /dev/null
cleanup
free_iso() { local taken; taken=$(db "select iso from skp_country"); for a in Q Z; do for b in $(printf '%s\n' {A..Z} | shuf); do grep -qx "$a$b" <<< "$taken" || { echo "$a$b"; return; }; done; done; }
iso1=$(free_iso)

step "Refuse others" "A business account and an anonymous caller get 403 on every country route."
api --as $p-business --expect 403 GET /api/admin/countries > /dev/null
api --as $p-business --expect 403 --json "{\"iso\":\"$iso1\",\"nameTranslations\":{\"textEN\":\"${prefix}no\"}}" POST /api/admin/countries > /dev/null
api --expect 403 GET /api/admin/countries > /dev/null
test "$(db "select count(*) from skp_country where name->>'textEN' like '${prefix}%'")" = 0

step "Create country" "An admin creates a country with every field, a lower-case iso and a stray id; a new id is assigned, the iso is upper-cased, and the response and the stored row hold each field."
lower=$(tr A-Z a-z <<< "$iso1")
created=$(api --as $admin --json "{\"id\":999999,\"iso\":\"$lower\",\"code\":\"vac\",\"name\":\"ignored\",\"status\":\"HIDDEN\",\"marketEnabled\":true,\"nameTranslations\":{\"textEN\":\"${prefix}one\",\"textEL\":\"${prefix}ena\"}}" POST /api/admin/countries)
echo "$created" > "$EVIDENCE/country-created.json"
id=$(jq -er .id <<< "$created")
test "$id" != 999999
jq -e --arg iso "$iso1" --arg p "$prefix" '.status == "HIDDEN" and .iso == $iso and .code == "vac" and .name == ($p + "one") and .marketEnabled == true
  and .nameTranslations.textEN == ($p + "one") and .nameTranslations.textEL == ($p + "ena") and .impact == {places: 0, crew: 0, yachts: 0, upcomingBookings: 0}' <<< "$created" > /dev/null
row=$(db "select status, iso, code, market_enabled, name->>'textEN', name->>'textEL' from skp_country where id = $id")
echo "$row" > "$EVIDENCE/country-row.txt"
test "$row" = "HIDDEN|$iso1|vac|t|${prefix}one|${prefix}ena"

step "List countries" "An admin lists the countries; the new one is there with its translated name, and Greece is there with its market open."
listed=$(api --as $admin GET /api/admin/countries)
echo "$listed" > "$EVIDENCE/country-list.json"
jq -e --argjson id "$id" --arg p "$prefix" '(map(select(.id == $id)) | length == 1 and .[0].nameTranslations.textEL == ($p + "ena"))
  and any(.[]; .iso == "GR" and .marketEnabled == true and .impact.places > 50)' <<< "$listed" > /dev/null

step "Refuse bad country" "A country without an iso, with a blank, three-letter or taken iso, or without an English name is refused, and nothing more is stored."
code() { api --as $admin --expect 400 --json "$1" POST /api/admin/countries | jq -r '[.errors[].code] | sort | join(" ")'; }
test "$(code "{\"nameTranslations\":{\"textEN\":\"${prefix}noiso\"}}")" = country.iso.null
test "$(code "{\"iso\":\"  \",\"nameTranslations\":{\"textEN\":\"${prefix}blankiso\"}}")" = "country.iso.invalid country.iso.null"
test "$(code "{\"iso\":\"GRC\",\"nameTranslations\":{\"textEN\":\"${prefix}longiso\"}}")" = country.iso.invalid
bad=$(api --as $admin --expect 400 --json "{\"iso\":\"$(free_iso)\",\"nameTranslations\":{\"textEL\":\"${prefix}noen\"}}" POST /api/admin/countries)
echo "$bad" > "$EVIDENCE/country-refused.json"
jq -e '.errors[0].code == "country.nameTranslations.textEN.null"' <<< "$bad" > /dev/null
api --as $admin --expect 409 --json "{\"iso\":\"gr\",\"nameTranslations\":{\"textEN\":\"${prefix}greece-again\"}}" POST /api/admin/countries > /dev/null
test "$(db "select count(*) from skp_country where name->>'textEN' like '${prefix}%' or name->>'textEL' like '${prefix}%'")" = 1

step "Update country" "An admin changes every field with a different id in the body; the country at the path id changes, and the response and row show each change."
iso2=$(free_iso)
updated=$(api --as $admin --json "{\"id\":999998,\"iso\":\"$iso2\",\"code\":\"vbc\",\"status\":\"ACTIVE\",\"marketEnabled\":false,\"nameTranslations\":{\"textEN\":\"${prefix}two\",\"textEL\":\"${prefix}dyo\"}}" PUT /api/admin/countries/$id)
echo "$updated" > "$EVIDENCE/country-updated.json"
jq -e --argjson id "$id" --arg iso "$iso2" --arg p "$prefix" '.id == $id and .status == "ACTIVE" and .iso == $iso and .code == "vbc" and .marketEnabled == false and .name == ($p + "two")' <<< "$updated" > /dev/null
test "$(db "select status, iso, code, market_enabled, name->>'textEN', name->>'textEL' from skp_country where id = $id")" = "ACTIVE|$iso2|vbc|f|${prefix}two|${prefix}dyo"

step "Update missing country" "Updating a country id that does not exist answers 404 and creates nothing."
api --as $admin --expect 404 --json "{\"iso\":\"$(free_iso)\",\"nameTranslations\":{\"textEN\":\"${prefix}ghost\"}}" PUT /api/admin/countries/999997 > /dev/null
test "$(db "select count(*) from skp_country where id = 999997 or name->>'textEN' = '${prefix}ghost'")" = 0

step "Close market" "With the country's market open, a skipper departs from a marina there and a customer books it; once the admin closes the market, the impact names them, the country stays an address country, its places leave place search, crew search and new overviews, and the booking still shows its departure."
market() { api --as $admin --json "{\"iso\":\"$iso2\",\"status\":\"ACTIVE\",\"marketEnabled\":$1,\"nameTranslations\":{\"textEN\":\"${prefix}two\"}}" PUT /api/admin/countries/$id; }
market true > /dev/null
region=$(api --as $admin --json "{\"status\":\"ACTIVE\",\"kind\":\"REGION\",\"parent\":\"country:$id\",\"nameTranslations\":{\"textEN\":\"${prefix}region\"}}" POST /api/admin/places | jq -er .ref)
marina=$(api --as $admin --json "{\"status\":\"ACTIVE\",\"kind\":\"DEPARTURE_POINT\",\"parent\":\"$region\",\"nameTranslations\":{\"textEN\":\"${prefix}marina\"}}" POST /api/admin/places | jq -er .ref)
skipper=$(search-product skipper $p-owner --days 2027-06-01..2027-06-30:100)
db "update skp_crew_area set country_fk = $id where crew_fk = $skipper" > /dev/null
booking=$(api --as $cust --expect 201 --json "$(jq -nc --argjson s "$skipper" --arg d "$marina" '{product: $s, from: "2027-06-10", to: "2027-06-12", guests: 2, departure: $d}')" POST /api/bookings | jq -er .bookingId)
api GET "/api/search/crew?size=100&from=2027-06-14&to=2027-06-16&place=$region" | jq -e --argjson s "$skipper" 'any(.content[]; .id == $s)' > /dev/null
closed=$(market false)
echo "$closed" > "$EVIDENCE/market-closed.json"
jq -e '.marketEnabled == false and .impact == {places: 2, crew: 1, yachts: 0, upcomingBookings: 1}' <<< "$closed" > /dev/null
api GET /api/commons/countries | jq -e --argjson id "$id" 'any(.[]; .id == $id)' > /dev/null
api GET "/api/places?q=${prefix}&setup=true" | jq -e 'length == 0' > /dev/null
api GET "/api/search/crew?size=100&from=2027-06-14&to=2027-06-16&place=$region" | jq -e '.content == []' > /dev/null
api GET "/api/search/crew?size=100&from=2027-06-14&to=2027-06-16" | jq -e --argjson s "$skipper" 'all(.content[]; .id != $s)' > /dev/null
api --as $cust --expect 400 GET "/api/bookings/overview?product=$skipper&from=2027-06-14&to=2027-06-16&departure=$marina" > /dev/null
api --as $cust GET "/api/bookings/$booking" > "$EVIDENCE/booking-after-close.json"
jq -e --arg m "$marina" --arg n "${prefix}marina" '.departure.ref == $m and .departure.name == $n' "$EVIDENCE/booking-after-close.json" > /dev/null

step "Refuse delete in use" "The country that has places answers 409 on delete and stays."
api --as $admin --expect 409 DELETE /api/admin/countries/$id > /dev/null
test "$(db "select count(*) from skp_country where id = $id")" = 1

step "Delete country" "Once its booking, skipper and places are gone the country is deleted; its row is gone, a neighbor stays, and a missing id answers 404."
other=$(api --as $admin --json "{\"iso\":\"$(free_iso)\",\"nameTranslations\":{\"textEN\":\"${prefix}neighbor\"}}" POST /api/admin/countries | jq -er .id)
search-product --delete $skipper
skipper=""
api --as $admin DELETE /api/admin/places/${marina#place:} > /dev/null
api --as $admin DELETE /api/admin/places/${region#place:} > /dev/null
api --as $admin DELETE /api/admin/countries/$id > /dev/null
test "$(db "select count(*) from skp_country where id = $id")" = 0
test "$(db "select count(*) from skp_country where id = $other")" = 1
api --as $admin --expect 404 DELETE /api/admin/countries/999996 > /dev/null
test "$(db "select count(*) from skp_country where id = $other")" = 1
