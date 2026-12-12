# Anyone reads the reference lists (locales, crew types, licences, languages, tags) and the combined commons bundle, without signing in.
# touches: src/main/java/com/skippit/reference/CommonsLocalesRest.java src/main/java/com/skippit/reference/CommonsRest.java
# covers: GET /api/commons/locales, GET /api/commons, GET /api/commons/crew-types, GET /api/commons/licences, GET /api/commons/languages, GET /api/commons/tags
# expects: the supported locales are English and Greek (CommonsLocalesRest.java: get) -> Locales
# expects: the crew types are SKIPPER, DECKHAND and HOSTESS, in that order (CommonsRest.java: getCrewTypes) -> Crew types
# expects: licences lists the active qualifications of every type, each with id, title, country and type, and leaves out a hidden one (CommonsRest.java: getLicences) -> Licences
# expects: languages lists the active languages with id, iso, code and description, and leaves out a disabled one (CommonsRest.java: getLanguages) -> Languages
# expects: tags lists the active tags with id and title, and leaves out a hidden one (CommonsRest.java: getTags) -> Tags
# expects: the bundle holds the crew types SKIPPER, DECKHAND and HOSTESS (CommonsRest.java: get) -> Bundle lists
# expects: the bundle holds the active qualifications and not a hidden one (CommonsRest.java: get) -> Bundle lists
# expects: the bundle holds the active languages and not a disabled one (CommonsRest.java: get) -> Bundle lists
# expects: the bundle holds the active tags and not a hidden one (CommonsRest.java: get) -> Bundle lists
# expects: the bundle holds the active address countries, named in the requested locale, English by default, and no other geography (CommonsRest.java: get) -> Bundle geography, Bundle in Greek
# expects: the bundle leaves out a hidden country (CommonsRest.java: get) -> Bundle geography
# expects: the locales, the crew types, the licences, the languages, the tags and the bundle answer without a token (CommonsLocalesRest.java: get, CommonsRest.java: get, getCrewTypes, getLicences, getLanguages, getTags) -> Read without signing in

p=verify-commons-reference-lists
admin=$p-admin
run=$(date +%s%N)
q_on="" q_gen="" q_off="" l_on="" l_off="" t_on="" t_off="" c_on="" c_off=""

cleanup() {
  for id in $c_on $c_off; do api --as $admin DELETE /api/admin/countries/$id > /dev/null || true; done
  for id in $t_on $t_off; do api --as $admin DELETE /api/admin/tags/$id > /dev/null || true; done
  for id in $l_on $l_off; do api --as $admin DELETE /api/admin/languages/$id > /dev/null || true; done
  for id in $q_on $q_gen $q_off; do api --as $admin DELETE /api/admin/qualifications/$id > /dev/null || true; done
}

account $admin admin > /dev/null

post() { api --as $admin --json "$2" POST "$1" | jq -er .id; }
named() { jq -nc --arg n "$1" --arg s "$2" --arg c "$3" --argjson extra "$4" '{status: $s, code: $c, nameTranslations: {textEN: $n, textEL: ($n + "-el")}} + $extra'; }

q_on=$(post /api/admin/qualifications "{\"status\":\"ACTIVE\",\"title\":\"$p-licence-on\",\"country\":\"GR\",\"type\":\"LICENCE\"}")
q_gen=$(post /api/admin/qualifications "{\"status\":\"ACTIVE\",\"title\":\"$p-generic-on\",\"country\":\"CY\",\"type\":\"GENERIC\"}")
q_off=$(post /api/admin/qualifications "{\"status\":\"HIDDEN\",\"title\":\"$p-licence-off\",\"country\":\"GR\",\"type\":\"LICENCE\"}")
l_on=$(post /api/admin/languages "{\"status\":\"ACTIVE\",\"iso\":\"ZY\",\"code\":\"$p-lang-on\",\"description\":\"$p-lang-on-text\"}")
l_off=$(post /api/admin/languages "{\"status\":\"DISABLED\",\"iso\":\"ZZ\",\"code\":\"$p-lang-off\",\"description\":\"$p-lang-off-text\"}")
t_on=$(post /api/admin/tags "{\"status\":\"ACTIVE\",\"title\":\"$p-tag-on-$run\"}")
t_off=$(post /api/admin/tags "{\"status\":\"HIDDEN\",\"title\":\"$p-tag-off-$run\"}")
c_on=$(country $p-country-on)
c_off=$(country $p-country-off)
api --as $admin --json "$(named $p-country-on ACTIVE $p-country-on "{\"iso\":\"$(db "select iso from skp_country where id = $c_on")\"}")" PUT /api/admin/countries/$c_on > /dev/null
api --as $admin --json "$(named $p-country-off HIDDEN $p-country-off "{\"iso\":\"$(db "select iso from skp_country where id = $c_off")\"}")" PUT /api/admin/countries/$c_off > /dev/null

step "Locales" "The locales list is English then Greek."
api GET /api/commons/locales | tee "$EVIDENCE/locales.json" | jq -e '. == ["en","el"]' > /dev/null

step "Crew types" "The crew types are SKIPPER, DECKHAND, HOSTESS."
api GET /api/commons/crew-types | tee "$EVIDENCE/crew-types.json" | jq -e '. == ["SKIPPER","DECKHAND","HOSTESS"]' > /dev/null

step "Licences" "Licences lists the active qualifications of both types with their fields, and not the hidden one."
licences=$(api GET /api/commons/licences)
echo "$licences" > "$EVIDENCE/licences.json"
jq -e --argjson on "$q_on" --argjson gen "$q_gen" --argjson off "$q_off" --arg p "$p" \
  '([.[]|select(.id == $on)] | length == 1 and .[0] == {id: $on, title: ($p + "-licence-on"), country: "GR", type: "LICENCE"})
   and ([.[]|select(.id == $gen)] | length == 1 and .[0] == {id: $gen, title: ($p + "-generic-on"), country: "CY", type: "GENERIC"})
   and all(.[]; .id != $off)' <<< "$licences" > /dev/null

step "Languages" "Languages lists the active language with its fields, and not the disabled one."
languages=$(api GET /api/commons/languages)
echo "$languages" > "$EVIDENCE/languages.json"
jq -e --argjson on "$l_on" --argjson off "$l_off" --arg p "$p" \
  '([.[]|select(.id == $on)] | length == 1 and .[0] == {id: $on, iso: "ZY", code: ($p + "-lang-on"), description: ($p + "-lang-on-text")}) and all(.[]; .id != $off)' <<< "$languages" > /dev/null

step "Tags" "Tags lists the active tag with its title, and not the hidden one."
tags=$(api GET /api/commons/tags)
echo "$tags" > "$EVIDENCE/tags.json"
jq -e --argjson on "$t_on" --argjson off "$t_off" --arg p "$p" --arg run "$run" \
  '([.[]|select(.id == $on)] | length == 1 and .[0] == {id: $on, title: ($p + "-tag-on-" + $run)}) and all(.[]; .id != $off)' <<< "$tags" > /dev/null

step "Bundle lists" "The bundle holds the crew types, and the active qualifications, languages and tags, without the hidden ones."
bundle=$(api GET /api/commons)
echo "$bundle" > "$EVIDENCE/bundle.json"
jq -e '.crewTypes == ["SKIPPER","DECKHAND","HOSTESS"]' <<< "$bundle" > /dev/null
jq -e --argjson on "$q_on" --argjson gen "$q_gen" --argjson off "$q_off" \
  '([.qualifications[]|select(.id == $on or .id == $gen)] | length == 2) and all(.qualifications[]; .id != $off)' <<< "$bundle" > /dev/null
jq -e --argjson on "$l_on" --argjson off "$l_off" '([.languages[]|select(.id == $on)] | length == 1) and all(.languages[]; .id != $off)' <<< "$bundle" > /dev/null
jq -e --argjson on "$t_on" --argjson off "$t_off" '([.tags[]|select(.id == $on)] | length == 1) and all(.tags[]; .id != $off)' <<< "$bundle" > /dev/null

step "Bundle geography" "The bundle holds the active country in English, not the hidden one, and no regions, locations or area groups."
jq -e --argjson c "$c_on" --argjson co "$c_off" --arg p "$p" \
  '([.countries[]|select(.id == $c)] | length == 1 and .[0].name == ($p + "-country-on")) and all(.countries[]; .id != $co)
   and (has("regions") or has("locations") or has("areaGroups") | not)' <<< "$bundle" > /dev/null

step "Bundle in Greek" "With locale=el the bundle names the country in Greek."
api GET '/api/commons?locale=el' | tee "$EVIDENCE/bundle-el.json" \
  | jq -e --argjson c "$c_on" --arg p "$p" '[.countries[]|select(.id == $c)] | .[0].name == ($p + "-country-on-el")' > /dev/null

step "Read without signing in" "The locales, crew types, licences, languages, tags and bundle answer 200 with no token."
for path in /api/commons/locales /api/commons/crew-types /api/commons/licences /api/commons/languages /api/commons/tags /api/commons; do
  api --expect 200 GET $path > /dev/null
done
