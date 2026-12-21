# Owners' proofs of ownership live only in the private bucket: the owner and staff download them through the review endpoints, while anonymous callers, other owners and direct storage reads get nothing, and deletions, failed attaches and retried deletions leave no copy anywhere.
# touches: src/main/java/com/skippit/storage/S3ObjectStorage.java src/main/java/com/skippit/storage/StorageProperties.java src/main/java/com/skippit/storage/UploadType.java src/main/java/com/skippit/storage/UploadFacade.java src/main/java/com/skippit/storage/StorageDeletionService.java src/main/java/com/skippit/storage/StorageDeletionDrain.java src/main/java/com/skippit/storage/StorageDeletionListener.java
# touches: src/main/java/com/skippit/yacht/OwnershipReviewService.java src/main/java/com/skippit/yacht/OwnerYachtReviewsRest.java src/main/java/com/skippit/yacht/AdminYachtReviewsRest.java src/main/resources/db/migration/V33__storage_deletion_upload_type.sql src/main/resources/application-dev.yml local-stack/compose.yaml
# covers: POST /api/business/yacht-reviews/{reviewId}/proofs, DELETE /api/business/yacht-reviews/{reviewId}/proofs/{fileId}, GET /api/business/yacht-reviews/{reviewId}/proofs/{fileId}, GET /api/admin/yacht-reviews/{reviewId}/proofs/{fileId}
# expects: a PDF proof and an image proof with its four resized variants are written to the private bucket only, never to the public bucket, and no response names a storage key (UploadFacade.java: upload; S3ObjectStorage.java: putPrivate; UploadType.java: isStoredPrivately) -> Store privately
# expects: the owner and staff download each proof byte for byte with no-store, while an anonymous caller, another owner and a direct anonymous storage read of every exact key are refused, and the yacht's public photo stays readable; the generic media delete cannot remove a proof (OwnershipReviewService.java: ownerProof, adminProof, proof; S3ObjectStorage.java: getPrivate; UploadFacade.java: delete) -> Read proofs
# expects: deleting a proof removes every private object and its queue row (OwnershipReviewService.java: deleteProof; StorageDeletionListener.java: removed; StorageDeletionService.java: deletePending; S3ObjectStorage.java: deletePrivate) -> Delete a proof
# expects: a proof whose review closes while it uploads is refused, and the objects it already wrote are removed from the private bucket (OwnershipReviewService.java: addProof; UploadFacade.java: upload) -> Failed attach
# expects: a queued proof deletion whose file row is already gone is retried by the drain against the private bucket and never touches the public one (StorageDeletionDrain.java: drain; StorageDeletionService.java: deletePending) -> Retry a deletion
# shares: marketplace: the private bucket's ownership proofs, which the owner-yacht features also upload while this one compares the bucket's keys before and after

p=vops-$$
own=$p-own other=$p-other adm=$p-adm
files=$(mktemp -d)
yid="" decoy=""
proofs=skippit-proofs
media_bucket=skippit-media
store="http://localhost:$STORAGE_PORT"

cleanup() {
  [[ -z "$decoy" ]] || s3 DELETE "$media_bucket/$decoy" > /dev/null || true
  [[ -z "$yid" ]] || db "update skp_product set status = 'DELETED' where id = $yid; update skp_yacht set is_current = false where id = $yid" > /dev/null || true
  rm -rf "$files"
}
s3() { curl -s --aws-sigv4 "aws:amz:us-east-1:s3" -u "skippit-local:skippit-local-secret" -X "$1" "$store/$2" "${@:3}"; }
keys() { s3 GET "$1?list-type=2&max-keys=1000${2:+&prefix=$2}" | grep -o '<Key>[^<]*</Key>' | sed 's/<[^>]*>//g' | sort; }
code() { curl -s -o /dev/null -w '%{http_code}' "$@"; }
filename() { db "select filename from skp_file where id = $1"; }
private_keys_of() { keys $proofs | grep -F -- "/$1" || true; }
none_left() { test -z "$(private_keys_of "$1")"; }
private_unchanged() { test "$(keys $proofs)" = "$1"; }
file_table_locked() { test "$(db "select count(*) from pg_locks l join pg_class c on c.oid = l.relation where c.relname = 'skp_file' and l.mode = 'ShareLock' and l.granted")" = 1; }
new_private_keys() { keys $proofs | comm -13 <(echo "$1") - > "$files/written"; test "$(grep -c . "$files/written")" = "$2"; }
dequeued() { test -z "$(db "select filename from skp_storage_deletion where filename = '$1'")"; }

account $own business > /dev/null
account $other business > /dev/null
account $adm admin > /dev/null
printf '%%PDF-1.4\nregistration of %s\n%%%%EOF\n' "$p" > "$files/registration.pdf"
convert -size 640x480 xc:navy -fill white -draw "rectangle 40,40 600,440" "$files/deed.png"
yid=$(api --as $own POST /api/business/listings/yachts | jq -er .id)
review=$(api --as $own GET /api/business/listings/yachts/$yid | jq -er .review.id)
photo=$(api --as $own POST /api/business/listings/yachts/$yid/photos -F "file=@$files/deed.png;type=image/png" | jq -er '.photos[0].image.original')

step "Store privately" "The owner uploads a registration PDF and a deed photo as proofs: the PDF and the photo with its four resized variants are in the private bucket and nowhere in the public one, and neither the owner's nor the admin's view names a storage key."
pdf=$(api --as $own POST /api/business/yacht-reviews/$review/proofs -F "file=@$files/registration.pdf;type=application/pdf;filename=registration.pdf" | jq -er '.proofs[0].id')
api --as $own POST /api/business/yacht-reviews/$review/proofs -F "file=@$files/deed.png;type=image/png;filename=deed.png" > "$EVIDENCE/owner-review.json"
image=$(jq -er '.proofs[1].id' "$EVIDENCE/owner-review.json")
pdf_name=$(filename $pdf) image_name=$(filename $image)
mapfile -t pdf_keys < <(private_keys_of "$pdf_name")
mapfile -t image_keys < <(private_keys_of "$image_name")
test ${#pdf_keys[@]} = 1
test ${#image_keys[@]} = 5
printf '%s\n' "${pdf_keys[@]}" "${image_keys[@]}" | sed -E 's/[a-f0-9-]{36}/<filename>/' > "$EVIDENCE/private-key-shapes.txt"
for key in "${pdf_keys[@]}" "${image_keys[@]}"; do test "$(s3 GET "$proofs/$key" -o /dev/null -w '%{http_code}')" = 200; done
test -z "$(keys $media_bucket | grep -F -e "$pdf_name" -e "$image_name")"
api --as $adm GET /api/admin/yacht-reviews/$review > "$EVIDENCE/admin-review.json"
for body in "$EVIDENCE/owner-review.json" "$EVIDENCE/admin-review.json"; do
  if grep -q -F -e "$pdf_name" -e "$image_name" -e "$proofs" "$body"; then false; fi
done

step "Read proofs" "The owner and the admin download both proofs byte for byte with no-store; an anonymous caller gets 403, another owner 404, and an anonymous read of every exact key answers 403 in the private bucket and 404 in the public one, the yacht's public photo is readable, and the generic media delete leaves a proof in place."
api --as $own GET /api/business/yacht-reviews/$review/proofs/$pdf -D "$files/owner-headers" | cmp - "$files/registration.pdf"
api --as $adm GET /api/admin/yacht-reviews/$review/proofs/$pdf -D "$files/admin-headers" | cmp - "$files/registration.pdf"
grep -qi '^cache-control: no-store' "$files/owner-headers"
grep -qi '^cache-control: no-store' "$files/admin-headers"
original=$(printf '%s\n' "${image_keys[@]}" | grep -v -- '--')
api --as $own GET /api/business/yacht-reviews/$review/proofs/$image | cmp - <(s3 GET "$proofs/$original")
api --as $adm GET /api/admin/yacht-reviews/$review/proofs/$image | cmp - <(s3 GET "$proofs/$original")
for id in $pdf $image; do
  api --expect 403 GET /api/business/yacht-reviews/$review/proofs/$id > /dev/null
  api --as $other --expect 404 GET /api/business/yacht-reviews/$review/proofs/$id > /dev/null
  api --as $own --expect 403 GET /api/admin/yacht-reviews/$review/proofs/$id > /dev/null
done
for key in "${pdf_keys[@]}" "${image_keys[@]}"; do
  echo "$(code "$store/$proofs/$key") $(code "$SKIPPIT_MEDIA_URL/$key")"
done > "$EVIDENCE/anonymous-reads.txt"
if grep -v -x '403 404' "$EVIDENCE/anonymous-reads.txt"; then false; fi
test "$(code "$photo")" = 200
api --as $own DELETE /api/media/$pdf > /dev/null
api --as $own GET /api/business/yacht-reviews/$review/proofs/$pdf | cmp - "$files/registration.pdf"
test "$(s3 GET "$proofs/${pdf_keys[0]}" -o /dev/null -w '%{http_code}')" = 200

step "Delete a proof" "The owner deletes the deed photo: its five private objects and its file row are gone and nothing waits in the deletion queue, while the PDF stays readable."
api --as $own DELETE /api/business/yacht-reviews/$review/proofs/$image | jq -e '[.proofs[].name] == ["registration.pdf"]' > /dev/null
wait_for 30 none_left "$image_name"
test -z "$(db "select id from skp_file where filename = '$image_name'")"
test -z "$(db "select filename from skp_storage_deletion where filename = '$image_name'")"
api --as $own GET /api/business/yacht-reviews/$review/proofs/$pdf | cmp - "$files/registration.pdf"

step "Failed attach" "The review closes for proofs while a proof photo uploads: the upload has written its five objects to the private bucket when its file row may be saved, then answers 409, and those objects and the row are removed again."
before=$(keys $proofs)
files_before=$(db "select count(*) from skp_file where upload_type = 'OWNERSHIP_PROOF'")
db "begin; lock table skp_file in share mode; select pg_sleep(3); update skp_ownership_review set state = 'PENDING' where id = $review; commit" > /dev/null &
closer=$!
wait_for 10 file_table_locked
api --as $own --expect 409 POST /api/business/yacht-reviews/$review/proofs -F "file=@$files/deed.png;type=image/png;filename=late.png" > "$files/refused.json" &
upload=$!
wait_for 10 new_private_keys "$before" 5
wait $upload
wait $closer
db "update skp_ownership_review set state = 'DRAFT' where id = $review" > /dev/null
jq -e '.message | contains("cannot change")' "$files/refused.json" > /dev/null
mapfile -t written < "$files/written"
wait_for 30 private_unchanged "$before"
test "$(db "select count(*) from skp_file where upload_type = 'OWNERSHIP_PROOF'")" = "$files_before"
late=$(sed -E 's#.*/([^/]+)\.jpg$#\1#; s#--[0-9]+$##' "$files/written" | sort -u)
test "$(grep -c . <<< "$late")" = 1
test -z "$(keys $media_bucket | grep -F -- "$late")"
dequeued "$late"
echo "objects written while the row waited, then removed: ${#written[@]}" > "$EVIDENCE/failed-attach.txt"

step "Retry a deletion" "A proof's objects whose file row is already gone wait in the deletion queue, with a public object of the same key beside them; the drain removes the private objects and the queue row and leaves the public object alone."
orphan=$(uuidgen)
orphan_key="docs/${orphan:0:1}/${orphan:1:1}/${orphan:2:1}/$orphan.pdf"
s3 PUT "$proofs/$orphan_key" --data-binary @"$files/registration.pdf" -H 'Content-Type: application/pdf' > /dev/null
s3 PUT "$media_bucket/$orphan_key" --data-binary @"$files/registration.pdf" -H 'Content-Type: application/pdf' > /dev/null
decoy=$orphan_key
db "insert into skp_storage_deletion (filename, content_type, upload_type) values ('$orphan', 'PDF', 'OWNERSHIP_PROOF')" > /dev/null
wait_for 30 dequeued "$orphan"
test "$(s3 GET "$proofs/$orphan_key" -o /dev/null -w '%{http_code}')" = 404
test "$(code "$SKIPPIT_MEDIA_URL/$orphan_key")" = 200
