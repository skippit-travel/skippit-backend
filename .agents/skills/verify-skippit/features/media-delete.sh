# A user removes their own profile photo or a file of their own skipper listing, and cannot remove anyone else's.
# shares: marketplace: uses the image bucket that media-upload checks for orphan objects
# touches: src/main/java/com/skippit/storage/UploadFacade.java src/main/java/com/skippit/storage/UploadRest.java src/main/java/com/skippit/storage/SkippitFileService.java
# covers: DELETE /api/media/{id}
# expects: another user's delete of a profile photo or a skipper file answers 200, keeps the row and keeps the objects downloadable (UploadRest.java: deletePhoto; UploadFacade.java: delete) -> Refuse other users
# expects: a skipper's owner deletes a file of their skipper, and its row and every stored object are gone (UploadRest.java: deletePhoto; UploadFacade.java: delete) -> Delete skipper file
# expects: a user deletes their own profile photo and not another user's, also when user ids and user details ids differ (UploadFacade.java: delete; SkippitFileService.java: deleteForOwner) -> Delete own photo
# expects: a delete of an id that does not exist, or of a file with neither user nor product, answers 200 and changes nothing (UploadRest.java: deletePhoto; UploadFacade.java: delete) -> Delete missing and ownerless
# expects: a delete rolled back after the row was removed keeps the row and the objects (UploadFacade.java: delete) -> Roll back delete

tmp=$(mktemp -d)
ids=()
owner=verify-media-delete-owner
other=verify-media-delete-other
sk=""
swapped=""
cleanup() {
  db "drop trigger if exists verify_media_delete_rollback on skp_file" > /dev/null || true
  db "drop function if exists verify_media_delete_rollback()" > /dev/null || true
  [[ -n "$swapped" ]] && db "update skp_user set user_details_fk = case id when $mid then $mdet when $oid then $odet end where id in ($mid, $oid)" > /dev/null || true
  [[ -n "$sk" ]] && db "update skp_product set status = 'DELETED' where id = $sk" > /dev/null || true
  ((${#ids[@]})) && db "delete from skp_file where id in ($(IFS=,; echo "${ids[*]}"))" > /dev/null || true
  rm -rf "$tmp"
}
code() { curl -s -o /dev/null -w '%{http_code}' "$1"; }
all_gone() { local url; for url in "$@"; do test "$(code "$url")" = 404 || return 1; done; }
exists() { test -n "$(db "select id from skp_file where id = $1")"; }

account $owner business > /dev/null
account $other user > /dev/null
convert -size 200x100 xc:blue "$tmp/photo.png"
sk=$(api --as $owner POST /api/business/listings/skippers | jq -er .id)
photo=$(api --as $owner POST /api/media -F uploadType=USER -F "file=@$tmp/photo.png;type=image/png")
gallery=$(api --as $owner POST /api/media -F uploadType=GALLERY -F "owner=$sk" -F "file=@$tmp/photo.png;type=image/png")
logo=$(api --as $owner POST /api/media -F uploadType=COMPANY_LOGO -F "file=@$tmp/photo.png;type=image/png")
photo_id=$(jq -er .id <<< "$photo")
gallery_id=$(jq -er .id <<< "$gallery")
logo_id=$(jq -er .id <<< "$logo")
ids+=("$photo_id" "$gallery_id" "$logo_id")
mapfile -t photo_urls < <(jq -r '.original, .thumbnail, .small, .medium, .large' <<< "$photo")
mapfile -t gallery_urls < <(jq -r '.original, .thumbnail, .small, .medium, .large' <<< "$gallery")
mapfile -t logo_urls < <(jq -r '.original, .thumbnail, .small, .medium, .large' <<< "$logo")
for url in "${photo_urls[@]}" "${gallery_urls[@]}" "${logo_urls[@]}"; do test "$(code "$url")" = 200; done

step "Refuse other users" "Another user deletes the owner's profile photo and the owner's skipper file; both answer 200 but the rows and every object stay."
api --as $other DELETE /api/media/$photo_id > /dev/null
api --as $other DELETE /api/media/$gallery_id > /dev/null
exists $photo_id
exists $gallery_id
for url in "${photo_urls[@]}" "${gallery_urls[@]}"; do test "$(code "$url")" = 200; done
test "$(api --as $owner GET /api/settings/image | jq -er .id)" = "$photo_id"

step "Delete skipper file" "The skipper's owner deletes the gallery file of their listing; the row and every object are gone, and the profile photo stays."
api --as $owner DELETE /api/media/$gallery_id > /dev/null
wait_for 30 all_gone "${gallery_urls[@]}"
if exists $gallery_id; then false; fi
exists $photo_id
exists $logo_id

step "Delete missing and ownerless" "The owner deletes an id that does not exist and a company logo that has no owner link; both answer 200 and the logo stays."
api --as $owner DELETE /api/media/999999999 > /dev/null
api --as $owner DELETE /api/media/$logo_id > /dev/null
exists $logo_id
for url in "${logo_urls[@]}"; do test "$(code "$url")" = 200; done

step "Delete own photo" "Two users whose user ids and user details ids differ each have a photo; one deletes the other's photo, which stays, then deletes their own, which is gone."
mid=$(account verify-mdel-$$-me user)
oid=$(account verify-mdel-$$-other user)
mdet=$(db "select user_details_fk from skp_user where id = $mid")
odet=$(db "select user_details_fk from skp_user where id = $oid")
moved_to_other=$(api --as verify-mdel-$$-me POST /api/media -F uploadType=USER -F "file=@$tmp/photo.png;type=image/png" | jq -er .id)
moved_to_me=$(api --as verify-mdel-$$-other POST /api/media -F uploadType=USER -F "file=@$tmp/photo.png;type=image/png" | jq -er .id)
ids+=("$moved_to_other" "$moved_to_me")
db "update skp_user set user_details_fk = case id when $mid then $odet when $oid then $mdet end where id in ($mid, $oid)" > /dev/null
swapped=1
api --as verify-mdel-$$-me DELETE /api/media/$moved_to_other > /dev/null
exists $moved_to_other
api --as verify-mdel-$$-me DELETE /api/media/$moved_to_me > /dev/null
if exists $moved_to_me; then false; fi
test "$(api --as verify-mdel-$$-other GET /api/settings/image | jq -er .id)" = "$moved_to_other"

step "Roll back delete" "A database trigger fails the commit of one gallery file's delete; the owner's delete answers an error, the row and every object stay and nothing is queued for deletion; without the trigger the same delete removes them."
kept=$(api --as $owner POST /api/media -F uploadType=GALLERY -F "owner=$sk" -F "file=@$tmp/photo.png;type=image/png")
kept_id=$(jq -er .id <<< "$kept")
ids+=("$kept_id")
mapfile -t kept_urls < <(jq -r '.original, .thumbnail, .small, .medium, .large' <<< "$kept")
for url in "${kept_urls[@]}"; do test "$(code "$url")" = 200; done
kept_name=$(db "select filename from skp_file where id = $kept_id")
db 'create or replace function verify_media_delete_rollback() returns trigger language plpgsql as $$ begin raise exception '"'verify rollback'"'; end $$' > /dev/null
db "create constraint trigger verify_media_delete_rollback after delete on skp_file deferrable initially deferred for each row when (old.id = $kept_id) execute function verify_media_delete_rollback()" > /dev/null
api --as $owner --expect 5.. DELETE /api/media/$kept_id > "$EVIDENCE/rolled-back-delete.json"
exists $kept_id
for url in "${kept_urls[@]}"; do test "$(code "$url")" = 200; done
test "$(db "select count(*) from skp_storage_deletion where filename = '$kept_name'")" = 0
db "drop trigger verify_media_delete_rollback on skp_file" > /dev/null
api --as $owner DELETE /api/media/$kept_id > /dev/null
wait_for 30 all_gone "${kept_urls[@]}"
if exists $kept_id; then false; fi
