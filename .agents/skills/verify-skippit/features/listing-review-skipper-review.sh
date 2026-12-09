# An admin lists skipper listings, opens one with its ID photos and media, and changes its status.
# touches: src/main/java/com/skippit/listing/AdminListingsSkippersRest.java src/main/java/com/skippit/skipper/SkipperService.java src/main/java/com/skippit/storage/SkippitFile.java src/main/java/com/skippit/storage/SkippitFileService.java src/main/java/com/skippit/storage/TransformFile.java
# covers: GET /api/admin/listings/skippers, GET /api/admin/listings/skippers/{skipperId}, PUT /api/admin/listings/skippers/{skipperId}/status
# expects: an admin lists every skipper listing as a summary with id, status, step, types, owner email and name, bio, phone and birthday (AdminListingsSkippersRest.java: get; SkipperService.java: findAllSummaries) -> List listings
# expects: an admin opens a listing and gets its values with the owner's media (AdminListingsSkippersRest.java: get; SkipperService.java: findAdminListing) -> Open listing
# expects: the opened listing carries its ID photos as image entries with the original, thumbnail, small, medium and large URLs, and each URL serves the stored image (AdminListingsSkippersRest.java: get; SkippitFileService.java: findIdPhotos; TransformFile.java: toImage, getImageUrl; SkippitFile.java: getImagesTypes) -> Open listing
# expects: a listing without ID photos opens with no ID photos (AdminListingsSkippersRest.java: get) -> Open draft listing
# expects: opening a missing skipper id gives 404 (AdminListingsSkippersRest.java: get; SkipperService.java: findAdminListing) -> Refuse missing id
# expects: an admin changes a listing's status and gets the updated summary, and the status is stored (AdminListingsSkippersRest.java: status; SkipperService.java: changeStatus) -> Change status
# expects: changing the status of a missing skipper id gives 404 (AdminListingsSkippersRest.java: status; SkipperService.java: changeStatus) -> Refuse missing id
# expects: a status that is missing or not a known value is refused (400) (AdminListingsSkippersRest.java: status) -> Refuse bad status
# expects: a non-admin account and a caller without a token get 403 on the list, the detail and the status change (AdminListingsSkippersRest.java: get, status) -> Refuse others
# expects: converting a stored file to a document or plain file entry (TransformFile.java: toDto, toDocDto, toFileDto; SkippitFile.java: getDocumentTypes) -> not driven: no admin listing route calls toDto; the ID photos always go through toImage

owner=verify-lrsr-$$-own
draft=verify-lrsr-$$-drf
admin=verify-lrsr-$$-adm
other=verify-lrsr-$$-oth
base=/api/admin/listings/skippers

cleanup() {
  db "update skp_product set status = 'DELETED' where user_fk in (select id from skp_user where email like 'verify-lrsr-$$-%')" > /dev/null || true
}

account "$admin" admin > /dev/null
account "$other" business > /dev/null
id=$(skipper "$owner" --status PENDING)
draft_id=$(api --as "$draft" POST /api/business/listings/skippers 2> /dev/null | jq -er .id || { account "$draft" business > /dev/null; api --as "$draft" POST /api/business/listings/skippers | jq -er .id; })

step "List listings" "An admin lists the skipper listings; the pending fixture shows with id, status, step, type, owner email, name, bio, phone and birthday."
list=$(api --as "$admin" GET $base)
echo "$list" > "$EVIDENCE/list.json"
jq -e --argjson id "$id" --arg email "$owner@example.test" '.[] | select(.id == $id)
  | .status == "PENDING" and .step == "STEP_4" and .types == ["SKIPPER"] and .email == $email and .name == "Verify S."
  and (.bio | startswith("Skipper fixture of")) and .phone.value == "+306912345678" and .birthday == "1985-05-05"' <<< "$list" > /dev/null
jq -e --argjson id "$draft_id" 'any(.[]; .id == $id)' <<< "$list" > /dev/null

step "Open listing" "An admin opens the listing; it has its values, the owner's photos and two ID photos with five URLs each that serve the stored image."
detail=$(api --as "$admin" GET $base/$id)
echo "$detail" > "$EVIDENCE/detail.json"
jq -e --argjson id "$id" '.id == $id and .status == "PENDING" and .firstName == "Verify" and .lastName == "Skipper" and .step == "STEP_4"
  and .userPhoto.id != null and (.galleryPhotos | length) == 1
  and (.idPhotos | length) == 2 and all(.idPhotos[]; .uploadType == "IDENTITY_CARD" and (.original and .thumbnail and .small and .medium and .large | type) == "string")' <<< "$detail" > /dev/null
for key in original thumbnail small medium large; do
  url=$(jq -er ".idPhotos[0].$key" <<< "$detail")
  test "$(curl -sS --max-time 20 -o /dev/null -w '%{http_code} %{content_type}' "$url")" = "200 image/jpeg"
done > "$EVIDENCE/id-photo-urls.txt"
test "$(db "select count(*) from skp_file where product_fk = $id and upload_type = 'IDENTITY_CARD'")" = 2

step "Open draft listing" "An admin opens a draft that has no ID photos; it opens and carries no ID photos."
draft_detail=$(api --as "$admin" GET $base/$draft_id)
echo "$draft_detail" > "$EVIDENCE/draft-detail.json"
jq -e --argjson id "$draft_id" '.id == $id and ((.idPhotos // []) | length) == 0' <<< "$draft_detail" > /dev/null

step "Change status" "An admin approves the pending listing, then hides it; each answer is the updated summary, the stored status follows and the list shows it."
approved=$(api --as "$admin" PUT "$base/$id/status?status=ACTIVE")
echo "$approved" > "$EVIDENCE/status-active.json"
jq -e --argjson id "$id" '.id == $id and .status == "ACTIVE" and .name == "Verify S."' <<< "$approved" > /dev/null
test "$(db "select status from skp_product where id = $id")" = ACTIVE
hidden=$(api --as "$admin" PUT "$base/$id/status?status=HIDDEN")
echo "$hidden" > "$EVIDENCE/status-hidden.json"
jq -e --argjson id "$id" '.id == $id and .status == "HIDDEN"' <<< "$hidden" > /dev/null
test "$(db "select status from skp_product where id = $id")" = HIDDEN
api --as "$admin" GET $base | jq -e --argjson id "$id" '.[] | select(.id == $id) | .status == "HIDDEN"' > /dev/null
api --as "$admin" GET $base/$id | jq -e '.status == "HIDDEN"' > /dev/null

step "Refuse missing id" "A skipper id that does not exist gets 404 on the detail and on the status change."
api --as "$admin" --expect 404 GET $base/999999999 > /dev/null
api --as "$admin" --expect 404 PUT "$base/999999999/status?status=ACTIVE" > /dev/null

step "Refuse bad status" "A status change with no status or an unknown status gets 400, and the stored status stays."
api --as "$admin" --expect 400 PUT "$base/$id/status" > /dev/null
api --as "$admin" --expect 400 PUT "$base/$id/status?status=NOT_A_STATUS" > /dev/null
test "$(db "select status from skp_product where id = $id")" = HIDDEN

step "Refuse others" "A business account and a caller with no token get 403 on the list, the detail and the status change; the status stays."
api --as "$other" --expect 403 GET $base > /dev/null
api --as "$other" --expect 403 GET $base/$id > /dev/null
api --as "$other" --expect 403 PUT "$base/$id/status?status=ACTIVE" > /dev/null
api --expect 403 GET $base > /dev/null
api --expect 403 GET $base/$id > /dev/null
api --expect 403 PUT "$base/$id/status?status=ACTIVE" > /dev/null
test "$(db "select status from skp_product where id = $id")" = HIDDEN
