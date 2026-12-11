# A skipper edits the languages, working regions and tags of their listing one list at a time; each list is replaced as a whole.
# touches: src/main/java/com/skippit/listing/SkippersListingEditRest.java src/main/java/com/skippit/listing/SkippersListingFacade.java
# covers: PUT /api/business/listings/skippers/{id}/languages, PUT /api/business/listings/skippers/{id}/regions, PUT /api/business/listings/skippers/{id}/tags
# expects: the owner saves languages and reading the listing back shows them, stored in the crew-language rows (SkippersListingEditRest.java: editLanguages; SkippersListingFacade.java: editLanguages) -> Save languages
# expects: the owner saves working regions and reading the listing back shows them, stored in the crew-region rows (SkippersListingEditRest.java: editRegions; SkippersListingFacade.java: editRegions) -> Save regions
# expects: the owner saves tags and reading the listing back shows them, stored in the crew-tag rows (SkippersListingEditRest.java: editTags; SkippersListingFacade.java: editTags) -> Save tags
# expects: a second save replaces the whole list instead of adding to it, for languages, regions and tags (SkippersListingFacade.java: editLanguages, editRegions, editTags) -> Replace lists
# expects: an empty or missing list, or one with a null entry or an entry without an id, is refused with 400 and the stored list is left alone, for languages, regions and tags (SkipperLanguagesEditDto.java: SkipperLanguagesEditDto, SkipperRegionsEditDto.java: SkipperRegionsEditDto, SkipperTagsEditDto.java: SkipperTagsEditDto) -> Refuse empty lists
# expects: a caller who does not own the listing, or a listing id that does not exist, gets 400 and the lists stay unchanged; an anonymous caller gets 403 (SkippersListingEditRest.java: editLanguages, editRegions, editTags; SkippersListingFacade.java: editLanguages, editRegions, editTags) -> Refuse others
# expects: a deleted listing can no longer be edited, 400 (SkippersListingFacade.java: editLanguages, editRegions, editTags) -> Refuse deleted
# expects: a region or tag id that does not exist is refused with 400, not a server error (SkippersListingFacade.java: editRegions, editTags) -> Refuse unknown ids
# known failure: Refuse unknown ids

p=verify-listing-fields-lists
owner=$p-owner
other=$p-other
gone=$p-gone
sid="" sid2="" rids=()
cleanup() {
  for s in $sid $sid2; do db "update skp_product set status = 'DELETED' where id = $s" > /dev/null || true; done
  for r in "${rids[@]}"; do
    db "delete from skp_crew_region_assoc where region_fk = $r" > /dev/null || true
    api --as verify-fixtures DELETE /api/admin/regions/$r > /dev/null || true
  done
}

account $owner business > /dev/null
account $other business > /dev/null
account $gone business > /dev/null
sid=$(api --as $owner POST /api/business/listings/skippers | jq -er .id)
cid=$(country $p-greece)
for n in 1 2; do
  rids+=("$(api --as verify-fixtures --json "{\"code\":\"VL$n\",\"nameTranslations\":{\"textEN\":\"$p-region-$n\",\"textEL\":\"$p-region-$n\"},\"country\":{\"id\":$cid}}" POST /api/admin/regions | jq -er .id)")
done
base=/api/business/listings/skippers/$sid
read_back() { api --as $owner GET $base | jq -c ".values.$1 | map(.id) | sort"; }
rows() { db "select coalesce(string_agg($2::text, ',' order by $2), '') from $1 where crew_fk = $sid"; }

step "Save languages" "The owner saves two languages; the listing and the crew-language rows show exactly those two."
api --as $owner --json '{"languages":[{"id":2},{"id":55}]}' PUT $base/languages > /dev/null
test "$(read_back languages)" = "[2,55]"
test "$(rows skp_crew_language_assoc language_fk)" = "2,55"
api --as $owner GET $base > "$EVIDENCE/listing-languages.json"

step "Save regions" "The owner saves two working regions; the listing and the crew-region rows show exactly those two."
api --as $owner --json "{\"regions\":[{\"id\":${rids[0]},\"country\":{\"id\":$cid}},{\"id\":${rids[1]},\"country\":{\"id\":$cid}}]}" PUT $base/regions > /dev/null
test "$(read_back regions)" = "[${rids[0]},${rids[1]}]"
test "$(rows skp_crew_region_assoc region_fk)" = "${rids[0]},${rids[1]}"
api --as $owner GET $base > "$EVIDENCE/listing-regions.json"

step "Save tags" "The owner saves two tags; the listing and the crew-tag rows show exactly those two."
api --as $owner --json '{"tags":[{"id":1,"title":"Party"},{"id":4}]}' PUT $base/tags > /dev/null
test "$(read_back tags)" = "[1,4]"
test "$(rows skp_crew_tag_assoc tag_fk)" = "1,4"
api --as $owner GET $base > "$EVIDENCE/listing-tags.json"

step "Replace lists" "Saving a shorter, different list for each of the three lists replaces the old one; nothing of the old list remains."
api --as $owner --json '{"languages":[{"id":1}]}' PUT $base/languages > /dev/null
api --as $owner --json "{\"regions\":[{\"id\":${rids[1]},\"country\":{\"id\":$cid}}]}" PUT $base/regions > /dev/null
api --as $owner --json '{"tags":[{"id":3}]}' PUT $base/tags > /dev/null
test "$(read_back languages)" = "[1]"
test "$(read_back regions)" = "[${rids[1]}]"
test "$(read_back tags)" = "[3]"
test "$(rows skp_crew_language_assoc language_fk)" = "1"
test "$(rows skp_crew_region_assoc region_fk)" = "${rids[1]}"
test "$(rows skp_crew_tag_assoc tag_fk)" = "3"

step "Refuse empty lists" "An empty list, a missing list, a null entry and an entry without an id are refused with 400 and the code null for each of the three lists; the stored lists stay."
for kind in languages regions tags; do
  for body in "{\"$kind\":[]}" '{}' "{\"$kind\":[null]}" "{\"$kind\":[{}]}"; do
    api --as $owner --expect 400 --json "$body" PUT $base/$kind | tee "$EVIDENCE/empty-$kind.json" | jq -e '.errors[0].code == "null"' > /dev/null
  done
done
test "$(read_back languages)" = "[1]"
test "$(read_back regions)" = "[${rids[1]}]"
test "$(read_back tags)" = "[3]"

step "Refuse others" "Another business account and an unknown listing id get 400 and change nothing; an anonymous call gets 403."
for kind in languages regions tags; do
  case $kind in
    languages) body='{"languages":[{"id":53}]}' ;;
    regions) body="{\"regions\":[{\"id\":${rids[0]},\"country\":{\"id\":$cid}}]}" ;;
    tags) body='{"tags":[{"id":2}]}' ;;
  esac
  api --as $other --expect 400 --json "$body" PUT $base/$kind > /dev/null
  api --as $owner --expect 400 --json "$body" PUT /api/business/listings/skippers/999999999/$kind > /dev/null
  api --expect 403 --json "$body" PUT $base/$kind > /dev/null
done
test "$(read_back languages)" = "[1]"
test "$(read_back regions)" = "[${rids[1]}]"
test "$(read_back tags)" = "[3]"

step "Refuse deleted" "After a listing is deleted, its owner cannot edit it:, languages, regions and tags are each refused with 400."
sid2=$(api --as $gone POST /api/business/listings/skippers | jq -er .id)
db "update skp_product set status = 'DELETED' where id = $sid2" > /dev/null
for kind in languages regions tags; do
  case $kind in
    languages) body='{"languages":[{"id":1}]}' ;;
    regions) body="{\"regions\":[{\"id\":${rids[0]},\"country\":{\"id\":$cid}}]}" ;;
    tags) body='{"tags":[{"id":1}]}' ;;
  esac
  api --as $gone --expect 400 --json "$body" PUT /api/business/listings/skippers/$sid2/$kind > /dev/null
done

step "Refuse unknown ids" "A region id and a tag id that do not exist are refused with 400; the stored lists stay."
api --as $owner --expect '.*' --json "{\"regions\":[{\"id\":999999999,\"country\":{\"id\":$cid}}]}" PUT $base/regions > /dev/null
region_status=$(head -1 "$VERIFY_DIR/last-response")
api --as $owner --expect '.*' --json '{"tags":[{"id":999999999}]}' PUT $base/tags > /dev/null
tag_status=$(head -1 "$VERIFY_DIR/last-response")
printf '%s\n%s\n' "$region_status" "$tag_status" > "$EVIDENCE/unknown-ids.txt"
test "$(read_back regions)" = "[${rids[1]}]"
test "$(read_back tags)" = "[3]"
grep -q -- '-> 400$' <<< "$region_status"
grep -q -- '-> 400$' <<< "$tag_status"
