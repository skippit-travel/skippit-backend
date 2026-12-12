# A skipper edits the languages, departure areas, cruising areas and tags of their listing one list at a time; each list is replaced as a whole.
# touches: src/main/java/com/skippit/listing/SkippersListingEditRest.java src/main/java/com/skippit/listing/SkippersListingFacade.java src/main/java/com/skippit/config/rest/RestControllerValidationHandler.java src/main/java/com/skippit/skipper/SkipperService.java src/main/java/com/skippit/skipper/Skipper.java src/main/java/com/skippit/location/GeographyService.java src/main/java/com/skippit/listing/SkipperAreasEditDto.java
# covers: PUT /api/business/listings/skippers/{id}/languages, PUT /api/business/listings/skippers/{id}/departure-areas, PUT /api/business/listings/skippers/{id}/cruising-areas, PUT /api/business/listings/skippers/{id}/tags
# expects: the owner saves languages and reading the listing back shows them, stored in the crew-language rows (SkippersListingEditRest.java: editLanguages; SkippersListingFacade.java: editLanguages) -> Save languages
# expects: the owner saves departure areas at any level (country, region, marina) and reading the listing back shows them with their kind and ancestors, stored as one crew-area row each and not expanded to the places below (SkippersListingEditRest.java: editDepartureAreas; SkippersListingFacade.java: editAreas; SkipperService.java: replaceAreas) -> Save areas
# expects: reading the listing back lists the areas in the order they were added (Skipper.java: areas) -> Save areas
# expects: the owner saves cruising areas, kept apart from the departure areas (SkippersListingEditRest.java: editCruisingAreas; Skipper.java: replaceAreas) -> Save areas
# expects: the owner saves tags and reading the listing back shows them, stored in the crew-tag rows (SkippersListingEditRest.java: editTags; SkippersListingFacade.java: editTags) -> Save tags
# expects: a second save replaces the whole list instead of adding to it, for languages, both area lists and tags, and an area saved again keeps its row (SkippersListingFacade.java: editLanguages, editAreas, editTags; Skipper.java: replaceAreas) -> Replace lists
# expects: an empty cruising area list clears it, while an empty departure area list is refused (SkippersListingFacade.java: editAreas) -> Replace lists, Refuse empty lists
# expects: a missing list, or one with a null entry, is refused with 400 and the stored list is left alone; for languages and tags also an empty list and an entry without an id, for areas a malformed ref (SkipperLanguagesEditDto.java: SkipperLanguagesEditDto, SkipperAreasEditDto.java: SkipperAreasEditDto, SkipperTagsEditDto.java: SkipperTagsEditDto) -> Refuse empty lists
# expects: a caller who does not own the listing, or a listing id that does not exist, gets 400 and the lists stay unchanged; an anonymous caller gets 403 (SkippersListingEditRest.java: editLanguages, editDepartureAreas, editCruisingAreas, editTags; SkippersListingFacade.java: editLanguages, editAreas, editTags) -> Refuse others
# expects: a deleted listing can no longer be edited, 400 (SkippersListingFacade.java: editLanguages, editAreas, editTags) -> Refuse deleted
# expects: a language or tag id that does not exist, and an unknown or disabled place, are refused with 400, not a server error, and the stored list is left alone (SkippersListingFacade.java: editLanguages, editTags; RestControllerValidationHandler.java: processUnknownReference; GeographyService.java: validateSelection) -> Refuse unknown ids
# expects: a place disabled after the owner chose it may stay in the list when it is saved again (GeographyService.java: validateSelection) -> Keep disabled choice

p=verify-listing-fields-lists
owner=$p-owner
other=$p-other
gone=$p-gone
sid="" sid2=""
cleanup() {
  for s in $sid $sid2; do db "delete from skp_crew_area where crew_fk = $s; update skp_product set status = 'DELETED' where id = $s" > /dev/null || true; done
  search-product --delete-geo "$p" || true
}

account $owner business > /dev/null
account $other business > /dev/null
account $gone business > /dev/null
sid=$(api --as $owner POST /api/business/listings/skippers | jq -er .id)
greece=$(place greece)
cyclades=$(place ref Cyclades)
kos=$(place ref "Kos Marina")
rhodes=$(place ref "Rhodes")
db "insert into skp_place (id, inserted_at, updated_at, status, kind, country_fk, name) values (nextval('skp_place_seq'), now(), now(), 'ACTIVE', 'REGION', ${greece#country:}, '{\"textEN\":\"$p-region\"}')" > /dev/null
mine=$(place ref $p-region)
base=/api/business/listings/skippers/$sid
read_back() { api --as $owner GET $base | jq -c ".values.$1 | map(.id) | sort"; }
areas_back() { api --as $owner GET $base | jq -c ".values.$1 // [] | map(.ref) | sort"; }
rows() { db "select coalesce(string_agg($2::text, ',' order by $2), '') from $1 where crew_fk = $sid"; }
area_rows() { db "select coalesce(string_agg(coalesce('country:' || country_fk, 'place:' || place_fk), ',' order by coalesce('country:' || country_fk, 'place:' || place_fk)), '') from skp_crew_area where crew_fk = $sid and purpose = '$1'"; }
sorted() { printf '%s\n' "$@" | sort | paste -sd, -; }
refs() { jq -nc '$ARGS.positional | sort' --args "$@"; }
areas() { jq -nc '{areas: $ARGS.positional}' --args "$@"; }

step "Save languages" "The owner saves two languages; the listing and the crew-language rows show exactly those two."
api --as $owner --json '{"languages":[{"id":2},{"id":55}]}' PUT $base/languages > /dev/null
test "$(read_back languages)" = "[2,55]"
test "$(rows skp_crew_language_assoc language_fk)" = "2,55"
api --as $owner GET $base > "$EVIDENCE/listing-languages.json"

step "Save areas" "The owner departs from Greece, the Cyclades and Kos Marina, and cruises around Rhodes; the listing shows both lists with kinds and ancestors, in the order they were added, also when several new ones are saved at once in any order, and there is one crew-area row per choice."
api --as $owner --json "$(areas "$greece" "$cyclades" "$kos")" PUT $base/departure-areas > /dev/null
api --as $owner --json "$(areas "$rhodes")" PUT $base/cruising-areas > /dev/null
api --as $owner GET $base > "$EVIDENCE/listing-areas.json"
test "$(jq -c '.values.departureAreas | map(.ref)' "$EVIDENCE/listing-areas.json")" = "$(jq -nc '$ARGS.positional' --args "$greece" "$cyclades" "$kos")"
jq -e '.values.departureAreas | any(.[]; .name == "Kos Marina" and .kind == "DEPARTURE_POINT" and .ancestors == ["Kos", "Dodecanese", "Greece"])
  and any(.[]; .kind == "COUNTRY" and .name == "Greece")' "$EVIDENCE/listing-areas.json" > /dev/null
test "$(areas_back cruisingAreas)" = "$(refs "$rhodes")"
test "$(area_rows DEPARTURE)" = "$(sorted "$greece" "$cyclades" "$kos")"
test "$(area_rows CRUISING)" = "$rhodes"
for order in "$kos $cyclades $greece" "$cyclades $greece $kos" "$greece $kos $cyclades" "$greece $cyclades $kos"; do
  api --as $owner --json "$(areas "$rhodes")" PUT $base/departure-areas > /dev/null
  api --as $owner --json "$(areas $order)" PUT $base/departure-areas > /dev/null
  test "$(api --as $owner GET $base | jq -c '.values.departureAreas | map(.ref)')" = "$(jq -nc '$ARGS.positional' --args $order)"
done

step "Save tags" "The owner saves two tags; the listing and the crew-tag rows show exactly those two."
api --as $owner --json '{"tags":[{"id":1,"title":"Party"},{"id":4}]}' PUT $base/tags > /dev/null
test "$(read_back tags)" = "[1,4]"
test "$(rows skp_crew_tag_assoc tag_fk)" = "1,4"
api --as $owner GET $base > "$EVIDENCE/listing-tags.json"

step "Replace lists" "Saving a shorter, different list for each list replaces the old one, an area saved again keeps its row, and an empty cruising list clears it."
kos_row=$(db "select id from skp_crew_area where crew_fk = $sid and place_fk = ${kos#place:}")
api --as $owner --json '{"languages":[{"id":1}]}' PUT $base/languages > /dev/null
api --as $owner --json "$(areas "$kos" "$mine")" PUT $base/departure-areas > /dev/null
api --as $owner --json "$(areas)" PUT $base/cruising-areas > /dev/null
api --as $owner --json '{"tags":[{"id":3}]}' PUT $base/tags > /dev/null
test "$(read_back languages)" = "[1]"
test "$(areas_back departureAreas)" = "$(refs "$kos" "$mine")"
test "$(areas_back cruisingAreas)" = "[]"
test "$(read_back tags)" = "[3]"
test "$(rows skp_crew_language_assoc language_fk)" = "1"
test "$(area_rows DEPARTURE)" = "$(sorted "$kos" "$mine")"
test "$(area_rows CRUISING)" = ""
test "$(db "select id from skp_crew_area where crew_fk = $sid and place_fk = ${kos#place:}")" = "$kos_row"
test "$(rows skp_crew_tag_assoc tag_fk)" = "3"

step "Refuse empty lists" "A missing list and a null entry are refused with 400 and the code null for each list, as are an empty list and an entry without an id for languages and tags; an empty departure list and a malformed ref are refused too; the stored lists stay."
for kind in languages tags; do
  for body in "{\"$kind\":[]}" '{}' "{\"$kind\":[null]}" "{\"$kind\":[{}]}"; do
    api --as $owner --expect 400 --json "$body" PUT $base/$kind | tee "$EVIDENCE/empty-$kind.json" | jq -e '.errors[0].code == "null"' > /dev/null
  done
done
for kind in departure-areas cruising-areas; do
  for body in '{}' '{"areas":[null]}'; do
    api --as $owner --expect 400 --json "$body" PUT $base/$kind | tee "$EVIDENCE/empty-$kind.json" | jq -e '.errors[0].code == "null"' > /dev/null
  done
  api --as $owner --expect 400 --json '{"areas":["Kos"]}' PUT $base/$kind > /dev/null
done
api --as $owner --expect 400 --json "$(areas)" PUT $base/departure-areas > /dev/null
test "$(read_back languages)" = "[1]"
test "$(areas_back departureAreas)" = "$(refs "$kos" "$mine")"
test "$(read_back tags)" = "[3]"

step "Refuse others" "Another business account and an unknown listing id get 400 and change nothing; an anonymous call gets 403."
for kind in languages departure-areas cruising-areas tags; do
  case $kind in
    languages) body='{"languages":[{"id":53}]}' ;;
    tags) body='{"tags":[{"id":2}]}' ;;
    *) body=$(areas "$cyclades") ;;
  esac
  api --as $other --expect 400 --json "$body" PUT $base/$kind > /dev/null
  api --as $owner --expect 400 --json "$body" PUT /api/business/listings/skippers/999999999/$kind > /dev/null
  api --expect 403 --json "$body" PUT $base/$kind > /dev/null
done
test "$(read_back languages)" = "[1]"
test "$(areas_back departureAreas)" = "$(refs "$kos" "$mine")"
test "$(areas_back cruisingAreas)" = "[]"
test "$(read_back tags)" = "[3]"

step "Refuse deleted" "After a listing is deleted, its owner cannot edit it: languages, both area lists and tags are each refused with 400."
sid2=$(api --as $gone POST /api/business/listings/skippers | jq -er .id)
db "update skp_product set status = 'DELETED' where id = $sid2" > /dev/null
for kind in languages departure-areas cruising-areas tags; do
  case $kind in
    languages) body='{"languages":[{"id":1}]}' ;;
    tags) body='{"tags":[{"id":1}]}' ;;
    *) body=$(areas "$cyclades") ;;
  esac
  api --as $gone --expect 400 --json "$body" PUT /api/business/listings/skippers/$sid2/$kind > /dev/null
done

step "Refuse unknown ids" "A language id, a tag id and an unknown place do not exist and are refused with 400, as is a disabled place nobody chose; the stored lists stay."
for kind in languages tags; do
  api --as $owner --expect 400 --json "{\"$kind\":[{\"id\":999999999}]}" PUT $base/$kind > "$EVIDENCE/unknown-$kind.json"
done
api --as $owner --expect 400 --json "$(areas place:999999999)" PUT $base/departure-areas > "$EVIDENCE/unknown-departure-areas.json"
db "update skp_place set status = 'DISABLED' where id = ${mine#place:}" > /dev/null
api --as $owner --expect 400 --json "$(areas "$mine")" PUT $base/cruising-areas > /dev/null
test "$(read_back languages)" = "[1]"
test "$(areas_back departureAreas)" = "$(refs "$kos" "$mine")"
test "$(areas_back cruisingAreas)" = "[]"
test "$(read_back tags)" = "[3]"

step "Keep disabled choice" "With the owner's own region disabled since they chose it, saving the departure list again with it and another area is accepted, and both stay."
api --as $owner --json "$(areas "$mine" "$cyclades")" PUT $base/departure-areas > /dev/null
test "$(areas_back departureAreas)" = "$(refs "$mine" "$cyclades")"
