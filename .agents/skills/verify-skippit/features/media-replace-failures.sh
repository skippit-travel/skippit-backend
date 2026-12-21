# Uploading a replacement photo swaps the old one, and a failed upload leaves the previous photo and every object untouched.
# touches: src/main/java/com/skippit/storage/UploadFacade.java src/main/java/com/skippit/storage/SkippitFileService.java src/main/java/com/skippit/storage/UploadRest.java
# touches: src/main/java/com/skippit/storage/SkippitFileRepository.java src/main/java/com/skippit/user/UserService.java src/main/java/com/skippit/user/UserRepository.java src/main/java/com/skippit/config/rest/RestControllerValidationHandler.java
# covers: POST /api/media
# alone: stops the object storage while one upload fails, which fails every other upload at that moment
# expects: a new profile photo replaces the previous one: the old row and its objects are removed and the new one is the only row (UploadFacade.java: writeToDatabase) -> Replace photo
# expects: parallel photo uploads by one user all succeed and leave exactly one photo, the last one saved, with the objects of the replaced ones removed before the uploads answer (UploadFacade.java: upload, writeToDatabase; UserService.java: findLockedById; SkippitFileService.java: deleteUserPhotos) -> Parallel replace
# expects: an upload replaces only the uploader's own photo, found through their account's details, and never the photo of a user whose details id equals the uploader's user id (UploadFacade.java: writeToDatabase; SkippitFileService.java: deleteUserPhotos) -> Own photo only
# expects: when removing a replaced photo's objects fails after the commit, the upload still answers 201, the failure is logged and the filename stays queued for the drain (UploadFacade.java: upload) -> Removal fails
# expects: a row that another transaction deleted before this one wrote it answers 409, not 404 (RestControllerValidationHandler.java: processStaleRow) -> not driven: it takes a second request landing between two statements of the first, and the photo upload no longer lets one land there
# expects: a replacement whose storage write fails answers an error, saves no row, keeps the previous photo and its objects, and writes no object (UploadFacade.java: upload) -> Storage write fails
# expects: processing and storage writes hold no database transaction (UploadFacade.java: upload) -> No open transaction
# expects: a database failure while saving the replacement keeps the previous photo and removes the objects just written (UploadFacade.java: upload) -> Database failure
# expects: an upload for an owner that does not exist answers 404 and removes the objects it wrote (UploadFacade.java: writeToDatabase, upload) -> Unknown owner
# expects: a CV, qualification or gallery upload is stored as an active file of the owner's skipper (UploadFacade.java: writeToDatabase) -> Upload types
# expects: an identity card is stored hidden (UploadFacade.java: writeToDatabase) -> Upload types
# expects: a company logo is stored without a user or skipper (UploadFacade.java: writeToDatabase) -> Upload types

work=""
pending=""
stopped=""
cleanup() {
  [[ -z "$stopped" ]] || docker start "$stopped" > /dev/null || true
  [[ -z "$pending" ]] || db "update skp_storage_deletion set content_type = '${pending#*|}' where filename = '${pending%%|*}'" > /dev/null || true
  db "delete from skp_file where original_filename like 'verify-media-replace-failures-%'" > /dev/null || true
  [[ -z "$work" ]] || rm -rf "$work"
}
cleanup
work=$(mktemp -d)

code() { curl -s -o /dev/null -w '%{http_code}' "$1"; }
upload() {
  local who=$1 type=$2 file=$3 mime=$4 name=$5
  shift 5
  api --as "$who" POST /api/media -F "uploadType=$type" -F "file=@$file;type=$mime;filename=verify-media-replace-failures-$name" "$@"
}

account verify-media-replace-failures-user user > /dev/null
account verify-media-replace-failures-admin admin > /dev/null
own_u=$(account verify-media-replace-failures-own-u user)
own_v=$(account verify-media-replace-failures-own-v user)
account verify-media-replace-failures-pending user > /dev/null
user_id=$(account verify-media-replace-failures-user)
details_id=$(db "select user_details_fk from skp_user where id = $user_id")
convert -size 120x80 xc:red "$work/first.jpg"
convert -size 120x80 xc:blue "$work/second.jpg"
convert -size 400x40 xc:green "$work/wide.jpg"
convert -size 5000x3500 gradient:red-blue "$work/huge.jpg"

step "Replace photo" "A user uploads a photo and then another; the first row and all its objects are gone and the second is the user's only photo."
first=$(upload verify-media-replace-failures-user USER "$work/first.jpg" image/jpeg first.jpg)
echo "$first" > "$EVIDENCE/first.json"
mapfile -t first_urls < <(jq -r '.original, .thumbnail, .small, .medium, .large' <<< "$first")
for url in "${first_urls[@]}"; do test "$(code "$url")" = 200; done
first_id=$(jq -er .id <<< "$first")
second=$(upload verify-media-replace-failures-user USER "$work/second.jpg" image/jpeg second.jpg)
echo "$second" > "$EVIDENCE/second.json"
second_id=$(jq -er .id <<< "$second")
test "$first_id" != "$second_id"
test "$(db "select count(*) from skp_file where id = $first_id")" = 0
test "$(db "select string_agg(id::text, ',') from skp_file where upload_type = 'USER' and user_details_fk = $details_id")" = "$second_id"
all_gone() { local url; for url in "$@"; do test "$(code "$url")" = 404 || return 1; done; }
wait_for 10 all_gone "${first_urls[@]}"
test "$(code "$(jq -er .original <<< "$second")")" = 200

step "Database failure" "An upload whose file name is 300 characters long fails when its row is saved; the answer is an error, the previous photo and its objects stay, and the objects just written are removed."
image-keys > "$work/before"
grep -Fq "$(basename "$(jq -er .original <<< "$second")")" "$work/before"
long=$(printf 'x%.0s' $(seq 300))
api --as verify-media-replace-failures-user --expect '5..' POST /api/media -F uploadType=USER -F "file=@$work/wide.jpg;type=image/jpeg;filename=$long.jpg" > "$EVIDENCE/database-failure-response.json"
test "$(db "select string_agg(id::text, ',') from skp_file where upload_type = 'USER' and user_details_fk = $details_id")" = "$second_id"
test "$(code "$(jq -er .original <<< "$second")")" = 200
test "$(code "$(jq -er .large <<< "$second")")" = 200
image-keys > "$work/after"
LC_ALL=C comm -13 "$work/before" "$work/after" > "$EVIDENCE/wide-objects.txt"
test ! -s "$EVIDENCE/wide-objects.txt"

step "Storage write fails" "The object storage is down while the user uploads a replacement; the answer is an error, no row is saved, the previous photo and its objects stay, and no object of the replacement exists once the storage is back."
storage=$(docker ps -q --filter "label=com.docker.compose.project=skippit-$VERIFY_RUN_ID" --filter label=com.docker.compose.service=minio)
test -n "$storage"
storage_ready() { curl -sf --max-time 3 -o /dev/null "http://127.0.0.1:$STORAGE_PORT/minio/health/ready"; }
rows_before=$(db "select count(*) from skp_file where original_filename like 'verify-media-replace-failures-%'")
stopped=$storage
docker stop "$storage" > /dev/null
api --as verify-media-replace-failures-user --expect '5..' POST /api/media -F uploadType=USER -F "file=@$work/wide.jpg;type=image/jpeg;filename=verify-media-replace-failures-storage-down.jpg" > "$EVIDENCE/storage-down-response.json"
docker start "$storage" > /dev/null
stopped=""
wait_for 30 storage_ready
test "$(db "select count(*) from skp_file where original_filename like 'verify-media-replace-failures-%'")" = "$rows_before"
test "$(db "select count(*) from skp_file where original_filename = 'verify-media-replace-failures-storage-down.jpg'")" = 0
test "$(db "select string_agg(id::text, ',') from skp_file where upload_type = 'USER' and user_details_fk = $details_id")" = "$second_id"
test "$(code "$(jq -er .original <<< "$second")")" = 200
test "$(code "$(jq -er .large <<< "$second")")" = 200
image-keys > "$work/after"
LC_ALL=C comm -13 "$work/before" "$work/after" > "$EVIDENCE/wide-objects-storage-down.txt"
test ! -s "$EVIDENCE/wide-objects-storage-down.txt"

step "Parallel replace" "The user sends 30 photo uploads at once; every one answers 201, the user is left with exactly one photo, the last one saved, and the replaced photos are already gone from storage."
for i in $(seq 30); do
  { if upload verify-media-replace-failures-user USER "$work/first.jpg" image/jpeg "parallel-$i.jpg" > "$work/parallel-$i.json" 2> "$work/parallel-$i.err"; then echo "HTTP 201"; else grep -o 'HTTP [0-9]*' "$work/parallel-$i.err" || echo failed; fi; } > "$work/parallel-$i.status" &
done
wait
cat "$work"/parallel-*.status | sort | uniq -c > "$EVIDENCE/parallel-statuses.txt"
left=$(db "select string_agg(id::text, ',') from skp_file where upload_type = 'USER' and user_details_fk = $details_id")
echo "photos left: $left" >> "$EVIDENCE/parallel-statuses.txt"
test "$(head -1 "$EVIDENCE/parallel-statuses.txt" | tr -s ' ')" = " 30 HTTP 201"
test "$(cat "$work"/parallel-*.json | jq -s "map(.id) | max")" = "$left"
mapfile -t replaced_urls < <(cat "$work"/parallel-*.json | jq -r --argjson left "$left" 'select(.id != $left) | .original, .large')
all_gone "${replaced_urls[@]}"
test "$(code "$(cat "$work"/parallel-*.json | jq -r --argjson left "$left" 'select(.id == $left) | .original')")" = 200

step "Own photo only" "Two users with a photo each swap their accounts' details rows; a new upload by the first replaces only the photo now on the first's details, and the second keeps the photo on theirs."
u_first=$(upload verify-media-replace-failures-own-u USER "$work/first.jpg" image/jpeg own-u-first.jpg | jq -er .id)
v_first=$(upload verify-media-replace-failures-own-v USER "$work/second.jpg" image/jpeg own-v-first.jpg | jq -er .id)
du=$(db "select user_details_fk from skp_user where id = $own_u")
dv=$(db "select user_details_fk from skp_user where id = $own_v")
db "begin; update skp_user set user_details_fk = null where id = $own_u; update skp_user set user_details_fk = $du where id = $own_v; update skp_user set user_details_fk = $dv where id = $own_u; commit" > /dev/null
u_next=$(upload verify-media-replace-failures-own-u USER "$work/second.jpg" image/jpeg own-u-next.jpg | jq -er .id)
{ echo "user $own_u now has details $dv, user $own_v now has details $du"
  echo "photos on $dv: $(db "select string_agg(id::text, ',') from skp_file where upload_type = 'USER' and user_details_fk = $dv")"
  echo "photos on $du: $(db "select string_agg(id::text, ',') from skp_file where upload_type = 'USER' and user_details_fk = $du")"; } > "$EVIDENCE/own-photo-only.txt"
test "$(db "select string_agg(id::text, ',') from skp_file where upload_type = 'USER' and user_details_fk = $dv")" = "$u_next"
test "$(db "select string_agg(id::text, ',') from skp_file where upload_type = 'USER' and user_details_fk = $du")" = "$u_first"
test "$(api --as verify-media-replace-failures-own-v GET /api/settings/image | jq -er .id)" = "$u_first"
test "$v_first" != "$u_next"

step "Removal fails" "Removing the replaced photo's objects fails after the commit; the upload still answers 201, the app logs that the deletion stays pending, and the filename stays queued for the drain."
started=$EPOCHSECONDS
old=$(upload verify-media-replace-failures-pending USER "$work/first.jpg" image/jpeg pending-old.jpg | jq -er .id)
old_name=$(db "select filename from skp_file where id = $old")
pending="$old_name|$(db "select content_type from skp_file where id = $old")"
db "insert into skp_storage_deletion(filename, content_type) values ('$old_name', 'INVALID')" > /dev/null
upload verify-media-replace-failures-pending USER "$work/second.jpg" image/jpeg pending-new.jpg > "$EVIDENCE/removal-fails-response.json"
test "$(db "select count(*) from skp_file where id = $old")" = 0
test "$(db "select count(*) from skp_storage_deletion where filename = '$old_name'")" = 1
server-errors.sh "$started" > "$EVIDENCE/removal-fails-errors.txt"
grep -q "Storage deletion remains pending for $old_name; the deletion drain retries it" "$EVIDENCE/removal-fails-errors.txt"

image-keys > "$work/before"
step "Unknown owner" "An admin uploads a user photo for an owner id that does not exist; the answer is 404, no row is saved and the objects just written are removed."
api --as verify-media-replace-failures-admin --expect 404 POST /api/media -F uploadType=USER -F owner=999999999 -F "file=@$work/wide.jpg;type=image/jpeg;filename=verify-media-replace-failures-ghost.jpg" > "$EVIDENCE/unknown-owner-response.json"
test "$(db "select count(*) from skp_file where original_filename = 'verify-media-replace-failures-ghost.jpg'")" = 0
image-keys > "$work/after"
LC_ALL=C comm -13 "$work/before" "$work/after" > "$EVIDENCE/wide-objects-ghost.txt"
test ! -s "$EVIDENCE/wide-objects-ghost.txt"

step "Upload types" "An admin uploads a CV, a qualification, a gallery image, an identity card and a company logo for an owner without a skipper; each row is stored with its type, the identity card hidden and the others active, none tied to a user."
for type in CV QUALIFICATION GALLERY IDENTITY_CARD; do
  upload verify-media-replace-failures-admin "$type" "$work/first.jpg" image/jpeg "$type.jpg" -F owner=999999999 > "$EVIDENCE/type-$type.json"
done
upload verify-media-replace-failures-admin COMPANY_LOGO "$work/first.jpg" image/jpeg COMPANY_LOGO.jpg -F owner=999999999 > "$EVIDENCE/type-COMPANY_LOGO.json"
rows=$(db "select upload_type || '=' || status || ':' || coalesce(product_fk::text, '-') || ':' || coalesce(user_details_fk::text, '-') from skp_file where original_filename like 'verify-media-replace-failures-%.jpg' and upload_type <> 'USER' order by upload_type")
echo "$rows" > "$EVIDENCE/type-rows.txt"
test "$rows" = "$(printf '%s\n' 'COMPANY_LOGO=ACTIVE:-:-' 'CV=ACTIVE:-:-' 'GALLERY=ACTIVE:-:-' 'IDENTITY_CARD=HIDDEN:-:-' 'QUALIFICATION=ACTIVE:-:-')"

step "No open transaction" "While a large image is being processed and its five objects are written, no database session of the app sits idle inside a transaction."
token=$(signin verify-media-replace-failures-user)
sampler_hits=0 samples=0
curl -s -o "$EVIDENCE/huge-response.json" -w '%{http_code}' -X POST -H "Origin: $VERIFY_ORIGIN" -H 'X-Skippit-Request: 1' -H "Authorization: Bearer $token" \
  -F uploadType=COMPANY_LOGO -F "file=@$work/huge.jpg;type=image/jpeg;filename=verify-media-replace-failures-huge.jpg" "$SKIPPIT_API_URL/api/media" > "$work/huge-status" &
upload_pid=$!
while kill -0 "$upload_pid" 2> /dev/null; do
  samples=$((samples + 1))
  hits=$(db "select count(*) from pg_stat_activity where datname = current_database() and pid <> pg_backend_pid() and state = 'idle in transaction' and now() - state_change > interval '400 milliseconds'")
  sampler_hits=$((sampler_hits + hits))
done
wait "$upload_pid"
echo "samples=$samples idle-in-transaction hits=$sampler_hits status=$(cat "$work/huge-status")" > "$EVIDENCE/transaction-samples.txt"
test "$(cat "$work/huge-status")" = 201
test "$samples" -ge 3
test "$sampler_hits" = 0
