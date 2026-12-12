# Anyone reads the address countries and searches the open places by name in English or Greek, without signing in.
# touches: src/main/java/com/skippit/reference/CommonsRest.java src/main/java/com/skippit/location/PlacesRest.java src/main/java/com/skippit/location/GeographyService.java src/main/java/com/skippit/location/PlaceTree.java src/main/java/com/skippit/location/PlaceRepository.java src/main/resources/db/migration/V28__shared_geography.sql
# covers: GET /api/commons/countries, GET /api/places, GET /api/places/{ref}
# expects: the address countries are the active ones, a market-closed country among them, and a hidden one is left out (CommonsRest.java: getCountries; GeographyService.java: findAddressCountries) -> Countries
# expects: countries are named in the requested locale, and in English without a locale or with one the app has no translation for (GeographyService.java: findAddressCountries) -> Countries
# expects: Greece is seeded with its regions, destinations and marinas, and a name search finds a destination and its marina with their ancestors (V28__shared_geography.sql; PlaceTree.java: search) -> Search names
# expects: a search matches aliases, Greek names, text without accents and words of the ancestors, and ranks an exact name first (PlaceTree.java: search, rank, normalize) -> Search names
# expects: with locale=el the places and their ancestors are named in Greek (PlaceTree.java: response) -> Search in Greek
# expects: a disabled place, the places below a disabled place, and the places of a country whose market is closed are left out (GeographyService.java: search; PlaceTree.java: isOpen) -> Closed places
# expects: product=YACHT keeps the country and the places that hold an active yacht's departure point (GeographyService.java: search; PlaceRepository.java: findActiveYachtDepartureIds) -> Only where products are
# expects: product=SKIPPER keeps the places a skipper's departure area contains or lies in, and not a sibling point of the one the skipper departs from (GeographyService.java: search; PlaceRepository.java: findActiveCrewDepartureScopes; PlaceTree.java: scopesMatching) -> Only where products are
# expects: setup=true lists every open place whatever the products (GeographyService.java: search) -> Only where products are
# expects: one open place or country is read by its ref with its kind and ancestors, in Greek with locale=el; a disabled, closed or unknown ref answers 404 and a malformed one 400 (PlacesRest.java: get; GeographyService.java: findOpen) -> Read one place
# expects: both lists and a single place answer without a token (CommonsRest.java: getCountries; PlacesRest.java: search, get) -> Read without signing in

p=verify-commons-geography
admin=$p-admin
land="" hidden="" yacht="" skipper=""

cleanup() {
  [[ -z "$yacht$skipper" ]] || search-product --delete $yacht $skipper || true
  for id in $(db "select id from skp_place where name->>'textEN' like '$p-%' order by parent_fk is null, id desc"); do api --as $admin DELETE /api/admin/places/$id > /dev/null || true; done
}

account $admin admin > /dev/null
cleanup
country_body() { jq -nc --arg n "$1" --arg s "$2" --arg iso "$3" --argjson m "$4" '{status: $s, iso: $iso, nameTranslations: {textEN: $n, textEL: ($n + "-el")}, marketEnabled: $m}'; }
land=$(country $p-land)
land_iso=$(db "select iso from skp_country where id = $land")
api --as $admin --json "$(country_body $p-land ACTIVE "$land_iso" true)" PUT /api/admin/countries/$land > /dev/null
closed=$(country $p-closed)
hidden=$(country $p-hidden)
api --as $admin --json "$(country_body $p-hidden HIDDEN "$(db "select iso from skp_country where id = $hidden")" false)" PUT /api/admin/countries/$hidden > /dev/null
place_body() { jq -nc --arg n "$1" --arg k "$2" --arg parent "$3" --arg s "${4:-ACTIVE}" '{status: $s, kind: $k, parent: $parent, nameTranslations: {textEN: $n, textEL: ($n + "-ελ")}, aliases: [($n + "-alias")]}'; }
new_place() { api --as $admin --json "$(place_body "$@")" POST /api/admin/places | jq -er .ref; }
region=$(new_place $p-region REGION country:$land)
port_a=$(new_place $p-port-a DEPARTURE_POINT "$region")
port_b=$(new_place $p-port-b DEPARTURE_POINT "$region")
port_off=$(new_place $p-port-off DEPARTURE_POINT "$region" DISABLED)
quiet=$(new_place $p-quiet REGION country:$land DISABLED)
below_quiet=$(new_place $p-below-quiet DEPARTURE_POINT "$quiet")
elsewhere=$(new_place $p-elsewhere REGION country:$closed)
yacht=$(search-product yacht $p-yacht)
db "update skp_yacht set departure_fk = ${port_a#place:} where id = $yacht" > /dev/null
skipper=$(search-product skipper $p-owner)
db "update skp_crew_area set country_fk = null, place_fk = ${port_a#place:} where crew_fk = $skipper" > /dev/null
refs() { jq -c '[.[].ref]' "$EVIDENCE/last.json"; }
search() { api GET "/api/places?$1" > "$EVIDENCE/last.json"; }

step "Countries" "The address countries hold the active ones, the market-closed one too, but not the hidden one; they are named in Greek with locale=el and in English with an unknown locale."
countries=$(api GET /api/commons/countries)
echo "$countries" > "$EVIDENCE/countries.json"
jq -e --argjson land "$land" --argjson closed "$closed" --argjson hidden "$hidden" --arg n "$p-land" \
  '(map(.id) | index($land) != null and index($closed) != null and index($hidden) == null)
   and (map(select(.id == $land))[0].name == $n) and any(.[]; .iso == "GR" and .name == "Greece")' <<< "$countries" > /dev/null
api GET '/api/commons/countries?locale=el' | tee "$EVIDENCE/countries-el.json" \
  | jq -e --argjson land "$land" --arg n "$p-land-el" 'any(.[]; .id == $land and .name == $n) and any(.[]; .iso == "GR" and .name == "Ελλάδα")' > /dev/null
api GET '/api/commons/countries?locale=zz' | jq -e --argjson land "$land" --arg n "$p-land" 'any(.[]; .id == $land and .name == $n)' > /dev/null

step "Search names" "Searching Kos lists the destination Kos first, then Kos Marina with Kos, Dodecanese and Greece above it; the old spelling Kalimnos, the Greek name without accents and a word of an ancestor all find their place."
search "q=Kos"
cp "$EVIDENCE/last.json" "$EVIDENCE/search-kos.json"
jq -e '.[0].name == "Kos" and .[0].kind == "DESTINATION" and .[0].ancestors == ["Dodecanese", "Greece"]
  and any(.[]; .name == "Kos Marina" and .kind == "DEPARTURE_POINT" and .ancestors == ["Kos", "Dodecanese", "Greece"] and (.ref | test("^place:[0-9]+$")))' "$EVIDENCE/last.json" > /dev/null
search "q=Kalimnos"
jq -e '.[0].name == "Kalymnos"' "$EVIDENCE/last.json" > /dev/null
search "q=%CE%BA%CE%B1%CE%BB%CF%85%CE%BC%CE%BD%CE%BF%CF%82"
jq -e '.[0].name == "Kalymnos"' "$EVIDENCE/last.json" > /dev/null
search "q=marina%20dodecanese"
jq -e 'any(.[]; .name == "Kos Marina") and any(.[]; .name == "Rhodes Marina") and all(.[]; .kind == "DEPARTURE_POINT")' "$EVIDENCE/last.json" > /dev/null
search "q=$p-port-a-alias"
jq -e --arg a "$port_a" '.[0].ref == $a' "$EVIDENCE/last.json" > /dev/null

step "Search in Greek" "With locale=el Kos Marina and the places above it are named in Greek."
search "q=Kos%20Marina&locale=el"
cp "$EVIDENCE/last.json" "$EVIDENCE/search-el.json"
jq -e '.[0].name == "Μαρίνα Κω" and .[0].ancestors == ["Κως", "Δωδεκάνησα", "Ελλάδα"]' "$EVIDENCE/last.json" > /dev/null

step "Closed places" "The search lists the open places of the new country, and not its disabled point, the point under its disabled region, nor the region of the market-closed country."
search "q=$p&setup=true"
cp "$EVIDENCE/last.json" "$EVIDENCE/search-closed.json"
test "$(refs | jq -c 'sort')" = "$(jq -nc --args '$ARGS.positional | sort' "country:$land" "$region" "$port_a" "$port_b")"

step "Only where products are" "For yachts only the country, region and point that hold the yacht are listed; for skippers only those around the point the skipper departs from, not its sibling; setup lists all four."
search "q=$p&product=YACHT"
test "$(refs | jq -c 'sort')" = "$(jq -nc --args '$ARGS.positional | sort' "country:$land" "$region" "$port_a")"
search "q=$p&product=SKIPPER"
cp "$EVIDENCE/last.json" "$EVIDENCE/search-skipper.json"
test "$(refs | jq -c 'sort')" = "$(jq -nc --args '$ARGS.positional | sort' "country:$land" "$region" "$port_a")"
search "q=$p&product=YACHT&setup=true"
test "$(refs | jq -c 'length')" = 4

step "Read one place" "Kos Marina is read by its ref with its ancestors, in Greek with locale=el, and so is an open country; the disabled point, the region of the closed market and an unknown ref answer 404, and a malformed ref 400."
kos=$(api GET "/api/places?q=Kos%20Marina" | jq -er '.[0].ref')
api GET "/api/places/$kos" | tee "$EVIDENCE/place-kos.json" | jq -e --arg r "$kos" '.ref == $r and .name == "Kos Marina" and .kind == "DEPARTURE_POINT" and .ancestors == ["Kos", "Dodecanese", "Greece"]' > /dev/null
api GET "/api/places/$kos?locale=el" | jq -e '.name == "Μαρίνα Κω"' > /dev/null
api GET "/api/places/country:$land" | jq -e --arg n "$p-land" '.name == $n and .ancestors == []' > /dev/null
for ref in "$port_off" "$below_quiet" "$elsewhere" place:999999999; do api --expect 404 GET "/api/places/$ref" > /dev/null; done
api --expect 400 GET /api/places/nowhere > /dev/null

step "Read without signing in" "Both lists and a single place answer 200 without a token."
for path in /api/commons/countries "/api/places?q=Kos" "/api/places/$kos"; do
  api --expect 200 GET "$path" > /dev/null
done
