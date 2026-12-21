# The storage deletion queue empties itself: queued files lose their objects and rows, and one bad row never blocks the rest.
# shares: marketplace: uses the image bucket that media-upload checks for orphan objects
# touches: src/main/java/com/skippit/storage/StorageDeletionDrain.java src/main/java/com/skippit/storage/StorageDeletionService.java src/main/java/com/skippit/storage/StorageDeletionListener.java src/main/java/com/skippit/storage/UploadFacade.java src/main/java/com/skippit/storage/SkippitFileService.java src/main/resources/db/migration/V3__storage_deletion.sql
# covers: job StorageDeletionDrain.drain, DELETE /api/media/{id}
# expects: the drain removes every queued file's objects and its queue row, each file in its own committed transaction (StorageDeletionDrain.java: drain; StorageDeletionService.java: deletePending) -> Drain queue
# expects: a queued row that cannot be deleted stays queued, the files after it are still deleted, and the drain fails with the count of failed files (StorageDeletionDrain.java: drain) -> Bad row stays
# expects: a row queued by a file deletion whose object cleanup did not happen is retried later by the drain, which removes its objects and queue row (StorageDeletionDrain.java: drain) -> Drain queue
# expects: deleting a photo commits the row removal first, then removes the objects and leaves nothing queued (StorageDeletionListener.java: removed; StorageDeletionService.java: deletePending) -> Delete photo
# expects: a failed object deletion right after the commit leaves the filename queued (StorageDeletionListener.java: removed) -> Failed delete stays queued
# expects: a user deletes their own profile photo, and the row and its objects are gone and GET /api/settings/image is empty, even when their account's details id differs from their user id, as it does for accounts registered while others register (SkippitFileService.java: deleteForOwner; UploadFacade.java: delete) -> Delete own user photo

work=""
bad=verify-media-deletion-drain-bad
long=$(printf '%0252d' 0 | tr 0 a)
cleanup() {
  db "delete from skp_storage_deletion where filename = '$bad'" > /dev/null || true
  db "delete from skp_storage_deletion where filename = '$long'" > /dev/null || true
  db "delete from skp_file where original_filename like 'verify-media-deletion-drain-%'" > /dev/null || true
  [[ -z "$work" ]] || rm -rf "$work"
}
cleanup
work=$(mktemp -d)
started=$EPOCHSECONDS

code() { curl -s -o /dev/null -w '%{http_code}' "$1"; }
all_gone() { local url; for url in "$@"; do test "$(code "$url")" = 404 || return 1; done; }

account verify-media-deletion-drain-user user > /dev/null
owner=verify-mdd-biz
owner_id=$(account $owner business)
skipper=$(db "select id from skp_product where user_fk = $owner_id and status <> 'DELETED' order by id limit 1")
[[ -n "$skipper" ]] || skipper=$(api --as $owner POST /api/business/listings/skippers | jq -er .id)
account verify-media-deletion-drain-admin admin > /dev/null
convert -size 120x80 xc:green "$work/img.jpg"
printf 'verify drain pdf' > "$work/doc.pdf"
convert -size 120x80 xc:orange "$work/photo.jpg"

step "Queue files" "An image and a PDF are uploaded and fetchable; deleting their rows queues both filenames, and a row that cannot be deleted is queued beside them."
img=$(api --as verify-media-deletion-drain-user POST /api/media -F uploadType=COMPANY_LOGO -F "file=@$work/img.jpg;type=image/jpeg;filename=verify-media-deletion-drain-img.jpg")
pdf=$(api --as verify-media-deletion-drain-admin POST /api/media -F uploadType=CV -F owner=999999999 -F "file=@$work/doc.pdf;type=application/pdf;filename=verify-media-deletion-drain-doc.pdf")
echo "$img" > "$EVIDENCE/upload-image.json"
echo "$pdf" > "$EVIDENCE/upload-pdf.json"
mapfile -t urls < <(jq -r '.original, .thumbnail, .small, .medium, .large' <<< "$img"; jq -r .url <<< "$pdf")
test "${#urls[@]}" = 6
for url in "${urls[@]}"; do test "$(code "$url")" = 200; done
img_id=$(jq -er .id <<< "$img")
pdf_id=$(jq -er .id <<< "$pdf")
img_name=$(db "select filename from skp_file where id = $img_id")
pdf_name=$(db "select filename from skp_file where id = $pdf_id")
test -n "$img_name" -a -n "$pdf_name"
db "insert into skp_storage_deletion(filename, content_type) values ('$bad', 'INVALID')" > /dev/null
db "delete from skp_file where id in ($img_id, $pdf_id)" > /dev/null

step "Drain queue" "Within the shortened drain interval both queued files lose their queue rows and all their objects (five image sizes, one PDF)."
queue_empty() { test "$(db "select count(*) from skp_storage_deletion where filename in ('$img_name', '$pdf_name')")" = 0; }
wait_for 30 queue_empty
wait_for 30 all_gone "${urls[@]}"
{ echo "queued rows left for the two files: $(db "select count(*) from skp_storage_deletion where filename in ('$img_name', '$pdf_name')")"; printf '%s\n' "${urls[@]}"; } > "$EVIDENCE/drained.txt"

step "Bad row stays" "The row with an unknown content type is still queued after the others were deleted, and the app logged the failure count."
test "$(db "select count(*) from skp_storage_deletion where filename = '$bad'")" = 1
logged() { server-errors.sh "$started" | grep -q 'failed files'; }
wait_for 30 logged
server-errors.sh "$started" > "$EVIDENCE/drain-errors.txt"
grep -q "Storage deletion remains pending for $bad" "$EVIDENCE/drain-errors.txt"

step "Delete photo" "A skipper's owner deletes a gallery photo; the row is gone at once, nothing is queued for it, and every object of it answers 404."
photo=$(api --as $owner POST /api/media -F uploadType=GALLERY -F owner=$skipper -F 'meta={"orientation":1}' -F "file=@$work/photo.jpg;type=image/jpeg;filename=verify-media-deletion-drain-photo.jpg")
echo "$photo" > "$EVIDENCE/photo.json"
mapfile -t photo_urls < <(jq -r '.original, .thumbnail, .small, .medium, .large' <<< "$photo")
for url in "${photo_urls[@]}"; do test "$(code "$url")" = 200; done
photo_id=$(jq -er .id <<< "$photo")
photo_name=$(db "select filename from skp_file where id = $photo_id")
api --as $owner DELETE "/api/media/$photo_id" > /dev/null
test "$(db "select count(*) from skp_file where id = $photo_id")" = 0
photo_queue_empty() { test "$(db "select count(*) from skp_storage_deletion where filename = '$photo_name'")" = 0; }
wait_for 10 photo_queue_empty
wait_for 10 all_gone "${photo_urls[@]}"

step "Delete own user photo" "A user whose details id differs from their user id deletes their own profile photo; the row is gone and the profile photo endpoint is empty."
a=$(account verify-mdd-swap-a user)
b=$(account verify-mdd-swap-b user)
if [[ "$(db "select user_details_fk from skp_user where id = $a")" == "$a" ]]; then
  db "begin; update skp_user set user_details_fk = null where id = $a; update skp_user set user_details_fk = $a where id = $b; update skp_user set user_details_fk = $(db "select user_details_fk from skp_user where id = $b") where id = $a; commit" > /dev/null
fi
test "$(db "select user_details_fk <> id from skp_user where id = $a")" = t
mine=$(api --as verify-mdd-swap-a POST /api/media -F uploadType=USER -F 'meta={"orientation":1}' -F "file=@$work/photo.jpg;type=image/jpeg;filename=verify-media-deletion-drain-mine.jpg" | jq -er .id)
api --as verify-mdd-swap-a DELETE "/api/media/$mine" > /dev/null
test "$(db "select count(*) from skp_file where id = $mine")" = 0
test "$(api --as verify-mdd-swap-a GET /api/settings/image)" = '{}'

step "Failed delete stays queued" "A skipper's owner deletes a file whose 252-character name S3 refuses to delete; the row is gone at once, the filename stays queued, and the app logged the failed deletion right after the commit and again from the drain."
long_id=$(db "insert into skp_file(id, filename, original_filename, content_type, upload_type, product_fk, status) values (nextval('skp_file_seq'), '$long', 'verify-media-deletion-drain-long.jpg', 'JPEG', 'GALLERY', $skipper, 'ACTIVE') returning id" | head -n 1)
test -n "$long_id"
failed_since=$EPOCHSECONDS
api --as $owner DELETE "/api/media/$long_id" > /dev/null
test "$(db "select count(*) from skp_file where id = $long_id")" = 0
test "$(db "select content_type from skp_storage_deletion where filename = '$long'")" = JPEG
logged_after_commit() { server-errors.sh "$failed_since" | grep -q "StorageDeletionListener .*Storage deletion remains pending for $long"; }
logged_by_drain() { server-errors.sh "$failed_since" | grep -q "StorageDeletionDrain .*Storage deletion remains pending for $long"; }
wait_for 30 logged_after_commit
wait_for 30 logged_by_drain
server-errors.sh "$failed_since" > "$EVIDENCE/failed-delete.txt"
grep -q 'S3Exception: Object name contains unsupported characters' "$EVIDENCE/failed-delete.txt"
test "$(db "select count(*) from skp_storage_deletion where filename = '$long'")" = 1
