# A listing's status changes while someone else approves or edits it; the first change stays and the later one is refused or saved without undoing it.
# touches: src/main/java/com/skippit/skipper/SkipperService.java src/main/java/com/skippit/skipper/SkipperRepository.java src/main/java/com/skippit/listing/SkippersListingFacade.java src/main/java/com/skippit/listing/SkippersListingEditRest.java src/main/java/com/skippit/listing/AdminListingsSkippersRest.java src/main/java/com/skippit/storage/SkippitFileService.java src/main/java/com/skippit/storage/UploadFacade.java
# expects: approving a listing that another admin already rejected is refused (409) and keeps the rejection and its reason (SkipperService.java: changeStatus) -> Approve rejected listing
# expects: a draft, an active, a hidden and a deleted listing cannot be approved (409) (SkipperService.java: changeStatus) -> Approve other statuses
# expects: an admin may still set any listing to PENDING, DRAFT, HIDDEN, DISABLED, REJECTED or DELETED, and approve it once it is PENDING (SkipperService.java: changeStatus) -> Approve other statuses
# expects: an approval that overlaps a rejection waits for it and is then refused (409) (SkipperService.java: changeStatus) -> Approve during rejection
# expects: an owner's edit of one field that overlaps a rejection is saved and keeps the rejection and its reason (SkippersListingFacade.java: editBio, editLanguages, editAreas, editTags, editPhone, editBirth) -> Edit during rejection
# expects: a draft save, a new qualification, a qualification removal and a new company that overlap a submit change nothing and keep the listing PENDING (SkippersListingFacade.java: saveDraft, addQualification, deleteQualification, addCompany) -> Edit during submit
# expects: an owner's hide that overlaps an admin's status change is refused (403) and keeps the admin's status (SkippersListingFacade.java: changeStatus) -> Hide during status change
# expects: a submit whose second photo fails shows the admin no new ID photo (SkippersListingFacade.java: submitForReview; UploadFacade.java: writeToDatabase; SkippitFileService.java: findIdPhotos) -> Submit with broken photo

owner=verify-lrsc-$$-own
admin=verify-lrsc-$$-adm
base=/api/admin/listings/skippers
mine=/api/business/listings/skippers

cleanup() {
  db "update skp_product set status = 'DELETED' where user_fk in (select id from skp_user where email like 'verify-lrsc-$$-%')" > /dev/null || true
}

account "$admin" admin > /dev/null
id=$(skipper "$owner" --status PENDING)
img=$VERIFY_RUN_DIR/fixtures/skipper.jpg
meta='{"orientation":1}'
row() { db "select p.status, c.rejection_reason from skp_product p join skp_crew c on c.id = p.id where p.id = $id"; }
reset_to() { db "update skp_product set status = '$1' where id = $id; update skp_crew set rejection_reason = null where id = $id"; }
set_status() { api --as "$admin" PUT "$base/$id/status?status=$1" > /dev/null; }

change_until_someone_waits() {
  db "do \$\$
    declare give_up timestamptz := clock_timestamp() + interval '20 seconds';
    begin
      update skp_product set status = '$1' where id = $id;
      update skp_crew set rejection_reason = nullif('$2', '') where id = $id;
      while not exists (select from pg_locks where not granted and pg_backend_pid() = any(pg_blocking_pids(pid))) loop
        if clock_timestamp() > give_up then raise exception 'no request waited for listing $id'; end if;
        perform pg_sleep(0.02);
      end loop;
    end \$\$"
}
row_is_locked() { [[ -z $(db "select id from skp_product where id = $id for update skip locked") ]]; }

during() {
  local status=$1 reason=$2 change
  shift 2
  change_until_someone_waits "$status" "$reason" & change=$!
  wait_for 10 row_is_locked > /dev/null
  "$@" > /dev/null
  wait $change
}

step "Approve rejected listing" "One admin rejects the pending listing with a reason; another, whose page still shows it pending, approves it, gets 409, and the rejection and its reason stay."
api --as "$admin" --json '{"reason":"The ID photo is blurred."}' PUT $base/$id/reject > /dev/null
api --as "$admin" --expect 409 PUT "$base/$id/status?status=ACTIVE" > "$EVIDENCE/approve-rejected.json"
row | tee "$EVIDENCE/after-approve.txt" | grep -qx 'REJECTED|The ID photo is blurred.'

step "Approve other statuses" "The admin sets the listing to DRAFT, HIDDEN, DISABLED, REJECTED and DELETED, and gets 409 when approving each; from PENDING the approval works, and a second one gets 409."
for status in DRAFT HIDDEN DISABLED REJECTED DELETED; do
  set_status $status
  api --as "$admin" --expect 409 PUT "$base/$id/status?status=ACTIVE" > /dev/null
  test "$(row)" = "$status|"
done
set_status PENDING
set_status ACTIVE
test "$(row)" = "ACTIVE|"
api --as "$admin" --expect 409 PUT "$base/$id/status?status=ACTIVE" > /dev/null
test "$(row)" = "ACTIVE|"

step "Approve during rejection" "An approval arrives while a rejection is being saved; it waits, gets 409, and the rejection and its reason stay."
reset_to PENDING
during REJECTED 'Rejected first' api --as "$admin" --expect 409 PUT "$base/$id/status?status=ACTIVE"
test "$(row)" = "REJECTED|Rejected first"

step "Edit during rejection" "The owner edits the bio, languages, areas, tags, phone and birthday while a rejection is being saved; each edit answers OK and is stored, and the rejection and its reason stay."
kos=$(place ref Kos)
for edit in 'bio {"bio":"Edited meanwhile"}' 'languages {"languages":[{"id":2}]}' "departure-areas {\"areas\":[\"$kos\"]}" "cruising-areas {\"areas\":[\"$kos\"]}" \
  'tags {"tags":[{"id":3}]}' 'phone {"phone":{"dialCode":"+30","rawValue":"6999999999","value":"+306999999999"}}' 'birth {"birthday":"1980-02-03"}'; do
  reset_to PENDING
  during REJECTED "Kept for ${edit%% *}" api --as "$owner" --json "${edit#* }" PUT "$mine/$id/${edit%% *}"
  test "$(row)" = "REJECTED|Kept for ${edit%% *}"
done
api --as "$owner" GET $mine/$id > "$EVIDENCE/edited.json"
jq -e --arg kos "$kos" '.values | .bio == "Edited meanwhile" and [.languages[].id] == [2] and [.departureAreas[].ref] == [$kos] and [.cruisingAreas[].ref] == [$kos]
  and [.tags[].id] == [3] and .phone.rawValue == "6999999999" and .birthday == "1980-02-03"' "$EVIDENCE/edited.json" > /dev/null

step "Edit during submit" "While a submit is being saved, the owner saves the draft, adds and removes a qualification and uploads a logo for a new company; the listing stays PENDING with its bio, qualification and company."
content() { db "select c.bio, c.company_fk, (select string_agg(a.id::text, ',') from skp_crew_qualification_assoc a where a.crew_fk = c.id) from skp_crew c where c.id = $id"; }
before=$(content)
qualification=$(jq -r '.values.qualifications[0].id' "$EVIDENCE/edited.json")
draft=$(jq -c '.values | {step, bio: "Overwritten", company: {id: .company.id}}' "$EVIDENCE/edited.json")
reset_to REJECTED
during PENDING '' api --as "$owner" --expect 404 --json "$draft" PUT $mine/$id
test "$(row)" = "PENDING|"
reset_to REJECTED
during PENDING '' api --as "$owner" --expect 409 POST $mine/$id/qualifications -F "file=@$img;type=image/jpeg" -F "meta=$meta" -F qualification=2
test "$(row)" = "PENDING|"
reset_to REJECTED
during PENDING '' api --as "$owner" DELETE $mine/$id/qualifications/$qualification
test "$(row)" = "PENDING|"
reset_to REJECTED
during PENDING '' api --as "$owner" --expect 409 POST /api/companies/logo -F "file=@$img;type=image/jpeg" -F "meta=$meta" -F "crewId=$id"
test "$(row)" = "PENDING|"
test "$(content)" = "$before"

step "Hide during status change" "The owner hides the active listing while an admin sets it to DRAFT; the owner gets 403 and the listing stays DRAFT."
reset_to ACTIVE
during DRAFT '' api --as "$owner" --expect 403 --json '{"status":"HIDDEN"}' PUT $mine/$id/status
test "$(row)" = "DRAFT|"

step "Submit with broken photo" "The owner submits with a good front photo and a back file that is no image; it gets 400, and the admin still sees only the two photos of the earlier submit."
id_photos() { api --as "$admin" GET $base/$id | jq -c '[.idPhotos[].id]'; }
earlier=$(id_photos)
test "$(jq length <<< "$earlier")" = 2
echo not an image > "$VERIFY_DIR/broken.jpg"
api --as "$owner" --expect 400 POST $mine/$id -F "frontFile=@$img;type=image/jpeg" -F "frontMeta=$meta" -F "backFile=@$VERIFY_DIR/broken.jpg;type=image/jpeg" -F "backMeta=$meta" > /dev/null
test "$(row)" = "DRAFT|"
test "$(db "select count(*) from skp_file where product_fk = $id and upload_type = 'IDENTITY_CARD'")" = 3
id_photos | tee "$EVIDENCE/admin-id-photos.json" | grep -qxF "$earlier"
