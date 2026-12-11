# A business owner attaches qualification documents to a draft skipper listing and removes them again.
# touches: src/main/java/com/skippit/listing/SkippersListingFacade.java src/main/java/com/skippit/listing/SkippersListingRest.java
# covers: POST /api/business/listings/skippers/{skipperId}/qualifications, DELETE /api/business/listings/skippers/{skipperId}/qualifications/{id}
# expects: an owner uploads a qualification photo with its qualification and note to a draft listing and gets every qualification of the listing back (SkippersListingRest.java: addQualification; SkippersListingFacade.java: addQualification) -> Add qualification
# expects: the qualification is stored with its type, note and photo, and the photo is served from media storage (SkippersListingFacade.java: addQualification) -> Add qualification
# expects: a second upload is added to the first and both come back (SkippersListingFacade.java: addQualification) -> Add second qualification
# expects: uploading to a listing that is neither a draft nor rejected, another owner's or a missing one stores nothing and answers an empty list (SkippersListingFacade.java: addQualification) -> Ignore uploads to others
# expects: a conflict (409) when the draft stops being a draft between the check and the save (SkippersListingFacade.java: addQualification) -> not driven: it needs a second request landing between two statements of the first
# expects: deleting a qualification of a listing that is neither a draft nor rejected, another owner's or a missing one does nothing (SkippersListingFacade.java: deleteQualification) -> Ignore deletes of others
# expects: an owner removes a qualification and its stored photo from a draft listing and the others stay (SkippersListingRest.java: deleteQualification; SkippersListingFacade.java: deleteQualification) -> Delete qualification

owner=verify-skl-qual-$$-own
other=verify-skl-qual-$$-oth
base=/api/business/listings/skippers

cleanup() {
  db "update skp_product set status = 'DELETED' where user_fk in (select id from skp_user where email like 'verify-skl-qual-$$-%')" > /dev/null || true
}

account "$owner" business > /dev/null
account "$other" business > /dev/null
draft=$(api --as "$owner" POST $base | jq -er .id)
foreign=$(api --as "$other" POST $base | jq -er .id)
convert -size 24x24 xc:red "$EVIDENCE/qualification.jpg"

step "Add qualification" "The owner uploads a photo with qualification 3 and a note to the draft; the response lists it, the row is stored and the photo URL is served."
added=$(api --as "$owner" POST $base/"$draft"/qualifications -F "file=@$EVIDENCE/qualification.jpg;type=image/jpeg" -F 'meta={"orientation":1}' -F qualification=3 -F other=verify-note-one)
echo "$added" > "$EVIDENCE/added.json"
jq -e '(. | length) == 1 and .[0].qualification.id == 3 and .[0].other == "verify-note-one" and .[0].photo.uploadType == "QUALIFICATION" and (.[0].photo.original | length) > 0' <<< "$added" > /dev/null
first=$(jq -er '.[0].id' <<< "$added")
row=$(db "select a.crew_fk, a.qualification_fk, a.other, f.id is not null from skp_crew_qualification_assoc a left join skp_file f on f.id = a.photo_fk where a.id = $first")
echo "$row" > "$EVIDENCE/row.txt"
test "$row" = "$draft|3|verify-note-one|t"
curl -sS --fail --max-time 20 -o /dev/null "$(jq -er '.[0].photo.original' <<< "$added")"

step "Add second qualification" "A second upload with qualification 1 is added: both come back, the first one unchanged."
both=$(api --as "$owner" POST $base/"$draft"/qualifications -F "file=@$EVIDENCE/qualification.jpg;type=image/jpeg" -F 'meta={"orientation":1}' -F qualification=1 -F other=verify-note-two)
echo "$both" > "$EVIDENCE/both.json"
jq -e --argjson first "$first" '(. | length) == 2 and ([.[] | select(.id == $first and .qualification.id == 3 and .other == "verify-note-one")] | length) == 1 and ([.[] | select(.qualification.id == 1 and .other == "verify-note-two")] | length) == 1' <<< "$both" > /dev/null
second=$(jq -er --argjson first "$first" '.[] | select(.id != $first) | .id' <<< "$both")
test "$(db "select count(*) from skp_crew_qualification_assoc where crew_fk = $draft")" = 2

step "Ignore uploads to others" "An upload to another owner's listing or a missing id answers an empty list and stores nothing; so does an upload to the owner's own listing once it is ACTIVE."
for id in "$foreign" 999999999; do
  test "$(api --as "$owner" POST $base/"$id"/qualifications -F "file=@$EVIDENCE/qualification.jpg;type=image/jpeg" -F 'meta={"orientation":1}' -F qualification=3)" = "[]"
done
test "$(db "select count(*) from skp_crew_qualification_assoc where crew_fk = $foreign")" = 0
db "update skp_product set status = 'ACTIVE' where id = $draft" > /dev/null
test "$(api --as "$owner" POST $base/"$draft"/qualifications -F "file=@$EVIDENCE/qualification.jpg;type=image/jpeg" -F 'meta={"orientation":1}' -F qualification=3)" = "[]"
test "$(db "select count(*) from skp_crew_qualification_assoc where crew_fk = $draft")" = 2

step "Ignore deletes of others" "Deleting a qualification as another owner, from a listing that is ACTIVE, or from a missing id answers 200 and removes nothing."
api --as "$other" DELETE $base/"$draft"/qualifications/"$first" > /dev/null
api --as "$owner" DELETE $base/"$draft"/qualifications/"$first" > /dev/null
api --as "$owner" DELETE $base/999999999/qualifications/"$first" > /dev/null
test "$(db "select count(*) from skp_crew_qualification_assoc where crew_fk = $draft")" = 2
db "update skp_product set status = 'DRAFT' where id = $draft" > /dev/null

step "Delete qualification" "The owner deletes the first qualification from the draft: it leaves the listing, the second and its photo stay, and the row and the stored photo of the first are gone."
api --as "$owner" DELETE $base/"$draft"/qualifications/"$first" > /dev/null
rest=$(api --as "$owner" GET $base/"$draft" | jq -c '[.values.qualifications[].id]')
echo "$rest" > "$EVIDENCE/rest.json"
test "$rest" = "[$second]"
test "$(db "select count(*) from skp_crew_qualification_assoc where id = $first")" = 0
photo_gone() { test "$(curl -s -o /dev/null -w '%{http_code}' "$(jq -er '.[0].photo.original' <<< "$added")")" = 404; }
wait_for 30 photo_gone
curl -sS --fail --max-time 20 -o /dev/null "$(jq -er --argjson second "$second" '.[] | select(.id == $second) | .photo.original' <<< "$both")"
