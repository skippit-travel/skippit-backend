# An admin rejects a skipper listing with a reason; its owner reads the reason, fixes the listing and submits it again.
# touches: src/main/java/com/skippit/storage/SkippitFileService.java src/main/java/com/skippit/storage/SkippitFileRepository.java src/main/java/com/skippit/listing/AdminListingsSkippersRest.java src/main/java/com/skippit/listing/SkipperRejectDto.java src/main/java/com/skippit/listing/SkippersListingFacade.java src/main/java/com/skippit/listing/SkippersListingRest.java src/main/java/com/skippit/skipper/Skipper.java src/main/java/com/skippit/skipper/SkipperService.java src/main/java/com/skippit/skipper/SkipperRepository.java src/main/java/com/skippit/listing/SkipperListingDto.java src/main/java/com/skippit/skipper/TransformSkipper.java src/main/resources/db/migration/V20__listing_rejection_reason.sql
# covers: PUT /api/admin/listings/skippers/{skipperId}/reject
# expects: a rejection without a reason, with a blank one or with one over 1000 characters is refused (400) and the listing stays PENDING (AdminListingsSkippersRest.java: reject) -> Refuse bad reason
# expects: a non-admin account and a caller without a token cannot reject a listing (403) (AdminListingsSkippersRest.java: reject) -> Refuse others
# expects: rejecting a missing skipper id gives 404 (SkipperService.java: reject) -> Refuse missing id
# expects: rejecting a pending listing sets it REJECTED and stores the reason without its outer spaces (AdminListingsSkippersRest.java: reject; SkipperService.java: reject) -> Reject with reason
# expects: the owner and the admin read the reason of a rejected listing (TransformSkipper.java: toListingDto) -> Reject with reason
# expects: a listing that is not PENDING cannot be rejected (409) and keeps its reason (SkipperService.java: reject) -> Refuse second rejection
# expects: the owner edits a rejected listing, which stays REJECTED and keeps its reason (SkippersListingFacade.java: saveDraft, findEditable) -> Edit rejected listing
# expects: the owner adds and removes a qualification of a rejected listing (SkippersListingFacade.java: addQualification, deleteQualification) -> Edit rejected listing
# expects: submitting a rejected listing again makes it PENDING and clears the reason (SkippersListingFacade.java: submitForReview) -> Submit again
# expects: after a second submit the admin sees only the new ID photos, front first (SkippersListingFacade.java: submitForReview; SkippitFileService.java: submitIdPhotos) -> Submit again
# expects: two submits of one listing at the same moment leave it with the two ID photos of the submit that succeeded (SkippersListingFacade.java: submitForReview; SkipperRepository.java: lockById; SkippitFileService.java: findIdPhotos) -> Submit twice at once
# expects: an admin who sets another status clears the reason, and one who sets REJECTED again keeps it (SkipperService.java: changeStatus) -> Set another status

owner=verify-lrrr-$$-own
admin=verify-lrrr-$$-adm
base=/api/admin/listings/skippers
mine=/api/business/listings/skippers

cleanup() {
  db "update skp_product set status = 'DELETED' where user_fk in (select id from skp_user where email like 'verify-lrrr-$$-%')" > /dev/null || true
}

account "$admin" admin > /dev/null
id=$(skipper "$owner" --status PENDING)
img=$VERIFY_RUN_DIR/fixtures/skipper.jpg
row() { db "select p.status, c.rejection_reason from skp_product p join skp_crew c on c.id = p.id where p.id = $id"; }
owner_reason() { api --as "$owner" GET $mine/$id | jq -r '.values.rejectionReason'; }
admin_reason() { api --as "$admin" GET $base/$id | jq -r '.rejectionReason'; }

step "Refuse bad reason" "The admin rejects with no reason, a blank one and one of 1001 characters; each gets 400 and the listing stays PENDING with no reason."
long=$(jq -nc '{reason: ("x" * 1001)}')
for body in '{}' '{"reason":"   "}' "$long"; do
  api --as "$admin" --expect 400 --json "$body" PUT $base/$id/reject > /dev/null
done
test "$(row)" = "PENDING|"
test "$(owner_reason)" = null

step "Refuse others" "The listing's owner and a caller with no token get 403 and the listing stays PENDING."
api --as "$owner" --expect 403 --json '{"reason":"no"}' PUT $base/$id/reject > /dev/null
api --expect 403 --json '{"reason":"no"}' PUT $base/$id/reject > /dev/null
test "$(row)" = "PENDING|"

step "Refuse missing id" "The admin rejects a skipper id that does not exist and gets 404."
api --as "$admin" --expect 404 --json '{"reason":"no"}' PUT $base/999999999/reject > /dev/null

step "Reject with reason" "The admin rejects the pending listing with a reason; the answer says REJECTED, the trimmed reason is stored, and both the owner and the admin read it."
api --as "$admin" --json '{"reason":"  The ID photo is blurred.\nPlease take a new one. "}' PUT $base/$id/reject | tee "$EVIDENCE/rejected.json" | jq -e '.status == "REJECTED"' > /dev/null
reason=$'The ID photo is blurred.\nPlease take a new one.'
test "$(db "select rejection_reason from skp_crew where id = $id")" = "$reason"
api --as "$owner" GET $mine/$id > "$EVIDENCE/owner-reads.json"
jq -e '.values.status == "REJECTED"' "$EVIDENCE/owner-reads.json" > /dev/null
test "$(owner_reason)" = "$reason"
test "$(admin_reason)" = "$reason"

step "Refuse second rejection" "The admin rejects the rejected listing again and gets 409; the first reason stays."
api --as "$admin" --expect 409 --json '{"reason":"Another reason"}' PUT $base/$id/reject > /dev/null
test "$(owner_reason)" = "$reason"

step "Edit rejected listing" "The owner adds a second qualification, then removes it, and saves a new bio; the listing keeps the new values, stays REJECTED and keeps its reason."
qualification=$(jq -r '.values.qualifications[0].id' "$EVIDENCE/owner-reads.json")
added=$(api --as "$owner" POST $mine/$id/qualifications -F "file=@$img;type=image/jpeg" -F 'meta={"orientation":1}' -F qualification=2 | jq -er --argjson q "$qualification" '[.[].id | select(. != $q)] | first')
test "$(db "select count(*) from skp_crew_qualification_assoc where crew_fk = $id")" = 2
api --as "$owner" DELETE $mine/$id/qualifications/$added > /dev/null
test "$(db "select count(*) from skp_crew_qualification_assoc where crew_fk = $id")" = 1
dto=$(jq -c '.values | {step, bio: "A better bio", qualifications: [.qualifications[] | {id}], company: {id: .company.id}}' "$EVIDENCE/owner-reads.json")
api --as "$owner" --json "$dto" PUT $mine/$id > "$EVIDENCE/owner-saves.json"
jq -e --arg reason "$reason" '.errors == {} and .values.status == "REJECTED" and .values.bio == "A better bio" and .values.rejectionReason == $reason' "$EVIDENCE/owner-saves.json" > /dev/null

old_photos=$(api --as "$admin" GET $base/$id | jq -c '[.idPhotos[].id]')
step "Submit again" "The owner submits the rejected listing with new ID photos; it is PENDING, neither the owner nor the admin reads a reason, and the admin sees the two new photos only."
api --as "$owner" POST $mine/$id -F "frontFile=@$img;type=image/jpeg" -F 'frontMeta={"orientation":1}' -F "backFile=@$img;type=image/jpeg" -F 'backMeta={"orientation":1}' > /dev/null
row | tee "$EVIDENCE/resubmitted.txt" | grep -qx 'PENDING|'
test "$(owner_reason)" = null
test "$(admin_reason)" = null
new_photos=$(db "select id from skp_file where product_fk = $id and upload_type = 'IDENTITY_CARD' and id > $(jq max <<< "$old_photos") order by id" | jq -sc .)
test "$(jq length <<< "$new_photos")" = 2
test "$(api --as "$admin" GET $base/$id | jq -c '[.idPhotos[].id]')" = "$new_photos"

step "Submit twice at once" "The admin rejects the listing again and the owner sends two submits at the same moment, five times over; each time the listing is PENDING and the admin sees one front and one back photo."
submit() { api --as "$owner" --expect '200|406|409' POST $mine/$id -F "frontFile=@$img;type=image/jpeg" -F 'frontMeta={"orientation":1}' -F "backFile=@$img;type=image/jpeg" -F 'backMeta={"orientation":1}' > /dev/null; }
for attempt in 1 2 3 4 5; do
  api --as "$admin" --json '{"reason":"Once more"}' PUT $base/$id/reject > /dev/null
  submit & first=$!
  submit & second=$!
  wait $first
  wait $second
  test "$(row)" = "PENDING|"
  api --as "$admin" GET $base/$id | jq -e '.idPhotos | length == 2' > /dev/null
done

step "Set another status" "The admin rejects the listing once more and then sets it to REJECTED, which keeps the reason, and to DRAFT, which removes it."
api --as "$admin" --json '{"reason":"Still blurred"}' PUT $base/$id/reject > /dev/null
test "$(row)" = "REJECTED|Still blurred"
api --as "$admin" PUT "$base/$id/status?status=REJECTED" > /dev/null
test "$(row)" = "REJECTED|Still blurred"
api --as "$admin" PUT "$base/$id/status?status=DRAFT" > /dev/null
test "$(row)" = "DRAFT|"
