# A signed-in user reads their profile photo, or an empty answer when they have none.
# touches: src/main/java/com/skippit/user/UserPhotoRest.java src/main/java/com/skippit/user/UserService.java
# covers: GET /api/settings/image
# expects: a user without a photo gets an empty image answer (UserPhotoRest.java: get; UserService.java: findPhoto) -> Read empty photo
# expects: a user with a photo gets its id and every image size url, and a newer upload replaces it (UserPhotoRest.java: get; UserService.java: findPhoto) -> Read photo, Read replaced photo
# expects: each user reads only their own photo (UserPhotoRest.java: get; UserService.java: findPhoto) -> Read photo
# expects: an anonymous caller is refused with 403 (UserPhotoRest.java: get) -> Refuse anonymous
# expects: a token whose user no longer exists is refused with 403, before the controller runs, so the 404 of UserPhotoRest.java: get cannot be reached through the API (CurrentUserService.java: getAuthUser) -> Refuse missing user

tmp=$(mktemp -d)
ids=()
cleanup() {
  db "update skp_user set email = '$c@example.test' where id = $cid" > /dev/null || true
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

step "Refuse missing user" "A token whose account no longer exists is refused with 403."
tokc=$(signin $c)
db "update skp_user set email = '$c-gone@example.test' where id = $cid" > /dev/null
api --token "$tokc" --expect 403 GET /api/settings/image > /dev/null
