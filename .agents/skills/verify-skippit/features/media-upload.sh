# A signed-in user uploads photos and documents for their profile, company logo or skipper listing, and anyone can download every size.
# touches: src/main/java/com/skippit/security/model/AuthUser.java src/main/java/com/skippit/skipper/SkipperService.java src/main/java/com/skippit/storage/UploadFacade.java src/main/java/com/skippit/storage/UploadRest.java
# covers: POST /api/media
# expects: every upload category stores five decodable image variants, each scaled one at most as wide as its size, twice as wide as tall, with the right edge colour kept (MediaProcessor.java: prepare) -> Upload every category
# expects: a real HTTP upload of every category answers 201, anonymous downloads of every size (or the PDF url) give 200 with bytes, and an identity card is stored DRAFT until its listing is submitted (UploadRest.java: upload) -> Upload every category
# expects: an upload without an owner belongs to the caller, answers 201 with an image response for images and a document response with a url for PDFs (UploadRest.java: upload) -> Upload every category
# expects: a skipper owner uploads a CV, gallery, qualification and identity card for their skipper, which are stored on that product (UploadRest.java: canUploadFor, upload; UploadFacade.java: writeToDatabase; SkipperService.java: isOwner) -> Upload every category
# expects: a USER upload replaces the previous profile photo, leaving one stored photo (UploadFacade.java: writeToDatabase) -> Replace profile photo
# expects: a company logo upload is stored with neither a user nor a product (UploadFacade.java: writeToDatabase; UploadRest.java: canUploadFor) -> Upload every category
# expects: an empty or missing file is refused with 400 (UploadRest.java: upload) -> Refuse bad files
# expects: a content type outside PDF, DOC, DOCX, JPEG, PJPEG and PNG is refused with 400 (UploadRest.java: upload) -> Refuse bad files
# expects: an unknown upload type is refused with 400 (UploadRest.java: upload) -> Refuse bad files
# expects: an upload with meta orientation is accepted (UploadRest.java: upload) -> Upload every category
# expects: a user uploading a USER photo for another user, or a skipper file for a skipper they do not own, a missing skipper or a deleted skipper of their own, is refused with 404 and stores nothing (UploadRest.java: canUploadFor, upload; SkipperService.java: isOwner) -> Refuse foreign owners
# expects: an admin uploads any category for any owner, a USER photo for another user shows on that user and a skipper file for a missing skipper stores no product (AuthUser.java: isAdmin; UploadRest.java: canUploadFor; UploadFacade.java: writeToDatabase) -> Admin uploads for others
# expects: an admin USER upload for a missing user is refused with 404 and stores no row (UploadFacade.java: writeToDatabase, upload) -> Admin uploads for others
# expects: an anonymous caller is refused with 403 (UploadRest.java: upload) -> Refuse foreign owners
# expects: the objects of a failed database write are removed from storage (UploadFacade.java: upload) -> Failed save leaves no objects
# shares: marketplace: compares the bucket before and after an upload to detect orphan objects

tmp=$(mktemp -d)
ids=()
owner=verify-media-upload-owner
other=verify-media-upload-other
admin=verify-media-upload-admin
sk=""
cleanup() {
  [[ -n "$sk" ]] && db "update skp_product set status = 'DELETED' where id = $sk" > /dev/null || true
  ((${#ids[@]})) && db "delete from skp_file where id in ($(IFS=,; echo "${ids[*]}"))" > /dev/null || true
  rm -rf "$tmp"
}

owner_id=$(account $owner business)
other_id=$(account $other user)
admin_id=$(account $admin admin)
convert -size 400x200 xc:'rgb(255,0,0)' "$tmp/photo.png"
convert -size 100x100 xc:red "$tmp/photo.jpg"
printf '%%PDF-1.4\nverify-media-upload\n' > "$tmp/cv.pdf"
echo plain > "$tmp/note.txt"
: > "$tmp/empty.png"
sk=$(api --as $owner POST /api/business/listings/skippers | jq -er .id)

upload() { # <account> <type> <file> <content type> [extra curl args]
  local who=$1 type=$2 file=$3 ctype=$4
  shift 4
  api --as "$who" POST /api/media -F "uploadType=$type" -F "file=@$file;type=$ctype" "$@"
}
fetch_ok() { curl -sS --fail --max-time 20 -o "$2" "$1" && test -s "$2"; }
check_variants() { # <response json> <name>
  local resp=$1 name=$2 size w h red
  for size in original thumbnail small medium large; do
    fetch_ok "$(jq -er ".$size" <<< "$resp")" "$tmp/$name-$size.jpg"
    read -r w h red <<< "$(identify -format '%w %h %[fx:int(255*p{w-1,0}.r)]' "$tmp/$name-$size.jpg")"
    echo "$name $size $w $h $red" >> "$EVIDENCE/variants.txt"
    test "$red" -gt 240
    case $size in
      thumbnail) test "$w" -le 160 ;;
      small) test "$w" -le 320 ;;
      medium) test "$w" -le 960 ;;
      large) test "$w" -le 1440 ;;
    esac
    [[ $size == original ]] || test "$w" -eq $((2 * h))
  done
}

step "Upload every category" "The owner uploads a profile photo, a company logo, a CV, a gallery photo, a qualification and an identity card; each answers 201, every size downloads, and the rows hold the right owner and status."
resp=$(upload $owner USER "$tmp/photo.png" image/png -F 'meta={"orientation":1}')
echo "$resp" > "$EVIDENCE/user.json"
ids+=("$(jq -er .id <<< "$resp")")
jq -e '.uploadType == "USER"' <<< "$resp" > /dev/null
check_variants "$resp" user
test "$(db "select upload_type || '|' || status || '|' || (user_details_fk = (select user_details_fk from skp_user where id = $owner_id))::text || '|' || coalesce(product_fk::text, '') from skp_file where id = ${ids[-1]}")" = "USER|ACTIVE|true|"
resp=$(upload $owner COMPANY_LOGO "$tmp/photo.png" image/png)
echo "$resp" > "$EVIDENCE/company-logo.json"
ids+=("$(jq -er .id <<< "$resp")")
jq -e '.uploadType == "COMPANY_LOGO"' <<< "$resp" > /dev/null
check_variants "$resp" logo
test "$(db "select upload_type || '|' || coalesce(user_details_fk::text, '') || '|' || coalesce(product_fk::text, '') from skp_file where id = ${ids[-1]}")" = "COMPANY_LOGO||"
resp=$(upload $owner CV "$tmp/cv.pdf" application/pdf --form-string owner=$sk)
echo "$resp" > "$EVIDENCE/cv.json"
ids+=("$(jq -er .id <<< "$resp")")
jq -e '.uploadType == "CV" and (.url | endswith(".pdf"))' <<< "$resp" > /dev/null
fetch_ok "$(jq -er .url <<< "$resp")" "$tmp/cv-download.pdf"
grep -q verify-media-upload "$tmp/cv-download.pdf"
test "$(db "select upload_type || '|' || product_fk from skp_file where id = ${ids[-1]}")" = "CV|$sk"
for type in GALLERY QUALIFICATION IDENTITY_CARD; do
  resp=$(upload $owner $type "$tmp/photo.png" image/png --form-string owner=$sk)
  echo "$resp" > "$EVIDENCE/$type.json"
  ids+=("$(jq -er .id <<< "$resp")")
  jq -e --arg t $type '.uploadType == $t' <<< "$resp" > /dev/null
  check_variants "$resp" "$type"
  expected=ACTIVE
  [[ $type == IDENTITY_CARD ]] && expected=DRAFT
  test "$(db "select upload_type || '|' || status || '|' || product_fk from skp_file where id = ${ids[-1]}")" = "$type|$expected|$sk"
done
resp=$(upload $owner GALLERY "$tmp/photo.jpg" image/jpeg --form-string owner=$sk)
ids+=("$(jq -er .id <<< "$resp")")
jq -e '.uploadType == "GALLERY"' <<< "$resp" > /dev/null
resp=$(upload $owner GALLERY "$tmp/photo.jpg" image/pjpeg --form-string owner=$sk)
ids+=("$(jq -er .id <<< "$resp")")
jq -e '.uploadType == "GALLERY"' <<< "$resp" > /dev/null

step "Replace profile photo" "The owner uploads a second profile photo; only that photo is stored for them and the profile photo endpoint returns it."
first_user=${ids[0]}
resp=$(upload $owner USER "$tmp/photo.jpg" image/jpeg)
ids+=("$(jq -er .id <<< "$resp")")
echo "$resp" > "$EVIDENCE/user-replaced.json"
test "$(db "select count(*) from skp_file where upload_type = 'USER' and user_details_fk = (select user_details_fk from skp_user where id = $owner_id)")" = 1
test "$(db "select id from skp_file where upload_type = 'USER' and user_details_fk = (select user_details_fk from skp_user where id = $owner_id)")" = "${ids[-1]}"
test -z "$(db "select id from skp_file where id = $first_user")"
test "$(api --as $owner GET /api/settings/image | jq -er .id)" = "${ids[-1]}"

step "Refuse bad files" "An empty file, a missing file, a text file and an unknown upload type all get 400 and store nothing."
before=$(db "select count(*) from skp_file where product_fk = $sk or user_details_fk = (select user_details_fk from skp_user where id = $owner_id)")
api --as $owner --expect 400 POST /api/media -F uploadType=USER -F "file=@$tmp/empty.png;type=image/png" > /dev/null
api --as $owner --expect 400 POST /api/media -F uploadType=USER > /dev/null
api --as $owner --expect 400 POST /api/media -F uploadType=USER -F "file=@$tmp/note.txt;type=text/plain" > /dev/null
api --as $owner --expect 400 POST /api/media -F uploadType=NOPE -F "file=@$tmp/photo.png;type=image/png" > /dev/null
test "$(db "select count(*) from skp_file where product_fk = $sk or user_details_fk = (select user_details_fk from skp_user where id = $owner_id)")" = "$before"

step "Refuse foreign owners" "Another user, and the owner after the skipper is deleted, get 404 for a USER photo of someone else and for skipper files; an anonymous caller gets 403; nothing is stored."
count=$(db "select count(*) from skp_file where product_fk = $sk or user_details_fk = (select user_details_fk from skp_user where id = $owner_id)")
api --as $other --expect 404 POST /api/media -F uploadType=USER -F "owner=$owner_id" -F "file=@$tmp/photo.png;type=image/png" > /dev/null
for type in CV GALLERY QUALIFICATION IDENTITY_CARD; do
  api --as $other --expect 404 POST /api/media -F uploadType=$type -F "owner=$sk" -F "file=@$tmp/photo.png;type=image/png" > /dev/null
  api --as $other --expect 404 POST /api/media -F uploadType=$type -F "owner=999999999" -F "file=@$tmp/photo.png;type=image/png" > /dev/null
done
api --expect 403 POST /api/media -F uploadType=USER -F "file=@$tmp/photo.png;type=image/png" > /dev/null
test "$(db "select count(*) from skp_file where product_fk = $sk or user_details_fk = (select user_details_fk from skp_user where id = $owner_id)")" = "$count"
db "update skp_product set status = 'DELETED' where id = $sk" > /dev/null
api --as $owner --expect 404 POST /api/media -F uploadType=GALLERY -F "owner=$sk" -F "file=@$tmp/photo.png;type=image/png" > /dev/null
test "$(db "select count(*) from skp_file where product_fk = $sk or user_details_fk = (select user_details_fk from skp_user where id = $owner_id)")" = "$count"

step "Admin uploads for others" "An admin uploads a USER photo for the other user, a CV for a skipper that does not exist and a logo; the other user sees the photo, the CV has no product; a USER photo for a missing user gets 404 and stores no row."
resp=$(upload $admin USER "$tmp/photo.png" image/png --form-string owner=$other_id)
ids+=("$(jq -er .id <<< "$resp")")
test "$(api --as $other GET /api/settings/image | jq -er .id)" = "${ids[-1]}"
test "$(db "select user_details_fk = (select user_details_fk from skp_user where id = $other_id) from skp_file where id = ${ids[-1]}")" = t
resp=$(upload $admin CV "$tmp/cv.pdf" application/pdf --form-string owner=999999999)
ids+=("$(jq -er .id <<< "$resp")")
test "$(db "select coalesce(product_fk::text, 'none') from skp_file where id = ${ids[-1]}")" = none
resp=$(upload $admin COMPANY_LOGO "$tmp/photo.png" image/png)
ids+=("$(jq -er .id <<< "$resp")")
before=$(db "select count(*) from skp_file where upload_type = 'USER' and user_details_fk is null")
api --as $admin --expect 404 POST /api/media -F uploadType=USER -F "owner=999999999" -F "file=@$tmp/photo.png;type=image/png" > /dev/null
test "$(db "select count(*) from skp_file where upload_type = 'USER' and user_details_fk is null")" = "$before"

step "Failed save leaves no objects" "A 300-character filename fails at database save. No new row or object remains."
image-keys > "$tmp/before"
grep -Fq "$(basename "$(jq -er .original <<< "$resp")")" "$tmp/before"
long=$(printf 'x%.0s' $(seq 300))
api --as $owner --expect '5..' POST /api/media -F uploadType=USER -F "file=@$tmp/photo.jpg;type=image/jpeg;filename=$long.jpg" > "$EVIDENCE/failed-save-response.json"
test "$(db "select count(*) from skp_file where original_filename = '$long.jpg'")" = 0
image-keys > "$tmp/after"
LC_ALL=C comm -13 "$tmp/before" "$tmp/after" > "$EVIDENCE/failed-save-objects.txt"
test ! -s "$EVIDENCE/failed-save-objects.txt"
