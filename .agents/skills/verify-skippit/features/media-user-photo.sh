# A signed-in user reads their profile photo, or an empty answer when they have none.
# shares: marketplace: uses the image bucket that media-upload checks for orphan objects
# touches: src/main/java/com/skippit/user/UserPhotoRest.java src/main/java/com/skippit/user/UserService.java src/main/java/com/skippit/storage/UploadFacade.java src/main/java/com/skippit/storage/SkippitFileService.java
# covers: GET /api/settings/image
# expects: a user without a photo gets an empty image answer (UserPhotoRest.java: get; UserService.java: findPhoto) -> Read empty photo
# expects: a user with a photo gets its id and every image size url, and a newer upload replaces it (UserPhotoRest.java: get; UserService.java: findPhoto) -> Read photo, Read replaced photo
# expects: each user reads only their own photo (UserPhotoRest.java: get; UserService.java: findPhoto) -> Read photo
# expects: an upload replaces only the uploader's own photo, also when user ids and user details ids differ (UploadFacade.java: writeToDatabase; SkippitFileService.java: deleteUserPhotos) -> Keep other user's photo
# expects: an anonymous caller is refused with 403 (UserPhotoRest.java: get) -> Refuse anonymous
# expects: a token whose user was deleted is refused with 403, before the controller runs, so the 404 of UserPhotoRest.java: get cannot be reached through the API (CurrentUserService.java: getAuthUser) -> Refuse deleted user

tmp=$(mktemp -d)
ids=()
swapped=""
cleanup() {
  db "update skp_user set status = 'ACTIVE' where id = $cid" > /dev/null || true
  [[ -n "$swapped" ]] && db "update skp_user set user_details_fk = case id when $upid then $updet when $vid then $vdet end where id in ($upid, $vid)" > /dev/null || true
  ((${#ids[@]})) && db "delete from skp_file where id in ($(IFS=,; echo "${ids[*]}"))" > /dev/null || true
  rm -rf "$tmp"
}
a=verify-media-user-photo-a
b=verify-media-user-photo-b
c=verify-media-user-photo-c
account $a user > /dev/null
account $b user > /dev/null
cid=$(account $c user)
convert -size 200x100 xc:green "$tmp/a.png"
convert -size 100x100 xc:red "$tmp/b.jpg"

step "Read empty photo" "A user who never uploaded a photo gets 200 and an empty object."
test "$(api --as $a GET /api/settings/image)" = '{}'

step "Read photo" "After uploading, the user reads the photo's id, uploadType and all five urls; the other user still has none."
up=$(api --as $a POST /api/media -F uploadType=USER -F "file=@$tmp/a.png;type=image/png")
ids+=("$(jq -er .id <<< "$up")")
got=$(api --as $a GET /api/settings/image)
echo "$got" > "$EVIDENCE/photo.json"
jq -e --argjson id "${ids[-1]}" '.id == $id and .uploadType == "USER" and (.original | endswith(".jpg")) and (.thumbnail | contains("--160")) and (.small | contains("--320")) and (.medium | contains("--960")) and (.large | contains("--1440"))' <<< "$got" > /dev/null
test "$(curl -s -o /dev/null -w '%{http_code}' "$(jq -er .original <<< "$got")")" = 200
test "$(api --as $b GET /api/settings/image)" = '{}'

step "Read replaced photo" "A second upload replaces the photo; the endpoint returns the new id and urls."
up2=$(api --as $a POST /api/media -F uploadType=USER -F "file=@$tmp/b.jpg;type=image/jpeg")
ids+=("$(jq -er .id <<< "$up2")")
got2=$(api --as $a GET /api/settings/image)
echo "$got2" > "$EVIDENCE/photo-replaced.json"
test "$(jq -er .id <<< "$got2")" = "${ids[-1]}"
test "$(jq -er .original <<< "$got2")" != "$(jq -er .original <<< "$got")"

step "Refuse anonymous" "A caller without a token gets 403."
api --expect 403 GET /api/settings/image > /dev/null

step "Refuse deleted user" "A token whose account was deleted is refused with 403."
tokc=$(signin $c)
db "update skp_user set status = 'DELETED' where id = $cid" > /dev/null
api --token "$tokc" --expect 403 GET /api/settings/image > /dev/null

step "Keep other user's photo" "Two users whose user ids and user details ids differ each have a photo; a new upload by one replaces only their own photo, and the other keeps theirs."
upid=$(account verify-mup-$$-up user)
vid=$(account verify-mup-$$-victim user)
updet=$(db "select user_details_fk from skp_user where id = $upid")
vdet=$(db "select user_details_fk from skp_user where id = $vid")
ids+=("$(api --as verify-mup-$$-up POST /api/media -F uploadType=USER -F "file=@$tmp/a.png;type=image/png" | jq -er .id)")
ids+=("$(api --as verify-mup-$$-victim POST /api/media -F uploadType=USER -F "file=@$tmp/a.png;type=image/png" | jq -er .id)")
db "update skp_user set user_details_fk = case id when $upid then $vdet when $vid then $updet end where id in ($upid, $vid)" > /dev/null
swapped=1
victim=$(api --as verify-mup-$$-victim GET /api/settings/image)
victim_photo=$(jq -er .id <<< "$victim")
ids+=("$(api --as verify-mup-$$-up POST /api/media -F uploadType=USER -F "file=@$tmp/b.jpg;type=image/jpeg" | jq -er .id)")
db "select u.id as user_id, u.user_details_fk, f.id as file_id from skp_user u left join skp_file f on f.user_details_fk = u.user_details_fk where u.id in ($upid, $vid) order by u.id, f.id" > "$EVIDENCE/swapped-ids-photos.txt"
test "$(api --as verify-mup-$$-victim GET /api/settings/image | jq -er .id)" = "$victim_photo"
test "$(curl -s -o /dev/null -w '%{http_code}' "$(jq -er .original <<< "$victim")")" = 200
test "$(api --as verify-mup-$$-up GET /api/settings/image | jq -er .id)" = "${ids[-1]}"
test "$(db "select string_agg(id::text, ',') from skp_file where user_details_fk = $vdet")" = "${ids[-1]}"
