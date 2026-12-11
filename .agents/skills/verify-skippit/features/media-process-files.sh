# An upload becomes stored media: images are rotated and resized into five variants, documents keep their bytes, every upload gets its own url, and a corrupt image is refused.
# touches: src/main/java/com/skippit/storage/UploadFacade.java src/main/java/com/skippit/storage/MediaProcessor.java src/main/java/com/skippit/storage/TransformFile.java src/main/java/com/skippit/storage/MediaKeys.java src/main/java/com/skippit/storage/MediaUrls.java src/main/java/com/skippit/storage/FileResponse.java
# covers: POST /api/media
# expects: a JPEG with orientation 6 is stored rotated 90 degrees (src/test/java/com/skippit/storage/MediaProcessorTest.java: rotatesJpeg; MediaProcessor.java: prepare) -> Orientation
# expects: orientation 8 rotates the stored image by -90 degrees (MediaProcessor.java: prepare) -> Orientation
# expects: orientation 3 rotates the stored image by 180 degrees (MediaProcessor.java: prepare) -> Orientation
# expects: orientation 1, or no metadata at all, keeps the image as it was sent (MediaProcessor.java: prepare) -> Orientation
# expects: an image is stored as five JPEG variants (original and four sizes) and answered with a url for each (MediaProcessor.java: variants; FileResponse.java: from) -> Variants
# expects: a PNG is stored as JPEG on a white background and ignores the orientation metadata (MediaProcessor.java: prepare; TransformFile.java: get) -> PNG
# expects: a PDF keeps its bytes and its extension, is stored as one object, and is answered with its url (src/test/java/com/skippit/storage/MediaProcessorTest.java: documentsKeepTheirBytesAndActualExtension; MediaProcessor.java: prepare) -> Documents
# expects: a DOC keeps its bytes and its extension, is stored as one object, and is answered with its url (src/test/java/com/skippit/storage/MediaProcessorTest.java: documentsKeepTheirBytesAndActualExtension; MediaProcessor.java: prepare) -> Documents
# expects: a DOCX keeps its bytes and its extension, is stored as one object, and is answered with its url (src/test/java/com/skippit/storage/MediaProcessorTest.java: documentsKeepTheirBytesAndActualExtension; MediaProcessor.java: prepare) -> Documents
# expects: every upload gets its own url under the configured public media url, so uploading the same file twice never overwrites the first (src/test/java/com/skippit/storage/MediaProcessorTest.java: mediaUrlInstancesCannotOverwriteEachOther; TransformFile.java: get) -> Unique urls
# expects: a corrupt image is refused with 400 before anything is stored: no row is saved (MediaProcessor.java: decode; src/test/java/com/skippit/storage/MediaProcessorTest.java: corruptImageFailsBeforeObjectsAreWritten; UploadFacade.java: upload) -> Corrupt image

work=""
cleanup() {
  db "delete from skp_file where original_filename like 'verify-media-process-files-%'" > /dev/null || true
  [[ -z "$work" ]] || rm -rf "$work"
}
cleanup
work=$(mktemp -d)

code() { curl -s -o /dev/null -w '%{http_code}' "$1"; }
upload() {
  local who=$1 type=$2 file=$3 mime=$4 name=$5
  shift 5
  api --as "$who" POST /api/media -F "uploadType=$type" -F "file=@$file;type=$mime;filename=verify-media-process-files-$name" "$@"
}
side() {
  local px r g b
  px=$(convert "$1" -depth 8 -format "%[pixel:p{$2,$3}]" info:)
  IFS='(,)' read -r _ r g b _ <<< "$px"
  if ((r > 150 && b < 100)); then echo R; elif ((b > 150 && r < 100)); then echo B; else echo "?$px"; fi
}
dims() { identify -format '%wx%h' "$1"; }

account verify-media-process-files-user user > /dev/null
account verify-media-process-files-admin admin > /dev/null
convert -size 150x600 xc:red -size 150x600 xc:blue +append "$work/lr.jpg"

step "Orientation" "A 300x600 image, red on its left half and blue on its right, is uploaded with orientation 6, 8, 3, 1 and without metadata; each stored original is turned as the orientation says."
for o in 6 8 3 1 none; do
  args=()
  [[ "$o" == none ]] || args=(-F "meta={\"orientation\":$o}")
  out=$(upload verify-media-process-files-user COMPANY_LOGO "$work/lr.jpg" image/jpeg "o$o.jpg" "${args[@]}")
  echo "$out" > "$EVIDENCE/upload-o$o.json"
  curl -sf -o "$work/o$o.jpg" "$(jq -er .original <<< "$out")"
done
test "$(dims "$work/o6.jpg")" = 600x300
test "$(side "$work/o6.jpg" 300 40)" = R
test "$(side "$work/o6.jpg" 300 260)" = B
test "$(dims "$work/o8.jpg")" = 600x300
test "$(side "$work/o8.jpg" 300 40)" = B
test "$(side "$work/o8.jpg" 300 260)" = R
test "$(dims "$work/o3.jpg")" = 300x600
test "$(side "$work/o3.jpg" 40 300)" = B
test "$(side "$work/o3.jpg" 260 300)" = R
for o in 1 none; do
  test "$(dims "$work/o$o.jpg")" = 300x600
  test "$(side "$work/o$o.jpg" 40 300)" = R
  test "$(side "$work/o$o.jpg" 260 300)" = B
done

step "Variants" "The orientation 6 upload answers five urls; each fetches a JPEG, and the row stores the JPEG type."
out=$(cat "$EVIDENCE/upload-o6.json")
jq -e '.id and .uploadType == "COMPANY_LOGO" and (.original | endswith(".jpg")) and (.thumbnail | endswith("--160.jpg")) and (.small | endswith("--320.jpg")) and (.medium | endswith("--960.jpg")) and (.large | endswith("--1440.jpg"))' <<< "$out" > /dev/null
for variant in original thumbnail small medium large; do
  curl -sf -o "$work/v-$variant.jpg" "$(jq -er ".$variant" <<< "$out")"
  test "$(identify -format '%m' "$work/v-$variant.jpg")" = JPEG
  echo "$variant $(dims "$work/v-$variant.jpg")" >> "$EVIDENCE/variants.txt"
done
test "$(db "select content_type || '|' || original_content_type from skp_file where id = $(jq -er .id <<< "$out")")" = "JPEG|JPEG"

step "PNG" "A PNG with a transparent corner, uploaded with orientation 6, is stored as an unrotated JPEG whose transparent corner is white."
convert -size 100x60 xc:none -fill red -draw 'circle 50,30 50,5' "$work/t.png"
out=$(upload verify-media-process-files-user COMPANY_LOGO "$work/t.png" image/png t.png -F 'meta={"orientation":6}')
echo "$out" > "$EVIDENCE/upload-png.json"
jq -e '(.original | endswith(".jpg")) and (.thumbnail | endswith("--160.jpg"))' <<< "$out" > /dev/null
curl -sf -o "$work/t.jpg" "$(jq -er .original <<< "$out")"
test "$(identify -format '%m %wx%h' "$work/t.jpg")" = "JPEG 100x60"
px=$(convert "$work/t.jpg" -depth 8 -format '%[pixel:p{3,3}]' info:)
echo "$px" > "$EVIDENCE/png-corner.txt"
IFS='(,)' read -r _ r g b _ <<< "$px"
test "$r" -gt 240 -a "$g" -gt 240 -a "$b" -gt 240
test "$(db "select content_type || '|' || original_content_type from skp_file where id = $(jq -er .id <<< "$out")")" = "JPEG|PNG"

step "Documents" "An admin uploads a PDF, a DOC and a DOCX as a CV; each keeps its bytes and extension and is the only object under its name."
for spec in pdf:application/pdf doc:application/msword docx:application/vnd.openxmlformats-officedocument.wordprocessingml.document; do
  ext=${spec%%:*} mime=${spec#*:}
  printf 'verify-media-process-files %s bytes\n' "$ext" > "$work/d.$ext"
  out=$(upload verify-media-process-files-admin CV "$work/d.$ext" "$mime" "d.$ext" -F owner=999999999)
  echo "$out" > "$EVIDENCE/upload-$ext.json"
  url=$(jq -er .url <<< "$out")
  jq -e --arg ext "$ext" '.id and .filename and .uploadType == "CV" and (.url | contains("/docs/")) and (.url | endswith("." + $ext))' <<< "$out" > /dev/null
  curl -sf -o "$work/back.$ext" "$url"
  cmp "$work/d.$ext" "$work/back.$ext"
  name=$(jq -er .filename <<< "$out")
  listing=$(curl -sf -G "$SKIPPIT_MEDIA_URL/" --data-urlencode list-type=2 --data-urlencode "prefix=docs/${name:0:1}/${name:1:1}/${name:2:1}/$name")
  echo "$listing" > "$EVIDENCE/listing-$ext.xml"
  test "$(grep -o '<Key>' <<< "$listing" | wc -l)" = 1
  test "$(db "select content_type || '|' || original_content_type from skp_file where filename = '$name'")" = "$(tr a-z A-Z <<< "$ext")|$(tr a-z A-Z <<< "$ext")"
done

step "Unique urls" "The same image uploaded twice answers two different urls under the media base url, and each url still serves its own upload."
convert -size 90x60 xc:purple "$work/same.jpg"
first=$(upload verify-media-process-files-user COMPANY_LOGO "$work/same.jpg" image/jpeg same.jpg)
second=$(upload verify-media-process-files-user COMPANY_LOGO "$work/same.jpg" image/jpeg same.jpg)
echo "$first" > "$EVIDENCE/same-1.json"
echo "$second" > "$EVIDENCE/same-2.json"
first_url=$(jq -er .original <<< "$first")
second_url=$(jq -er .original <<< "$second")
test "$first_url" != "$second_url"
test "$(jq -er .id <<< "$first")" != "$(jq -er .id <<< "$second")"
[[ "$first_url" == "$SKIPPIT_MEDIA_URL/"* && "$second_url" == "$SKIPPIT_MEDIA_URL/"* ]]
test "$(code "$first_url")" = 200
test "$(code "$second_url")" = 200

step "Corrupt image" "A file that claims to be a JPEG but is not an image is refused with 400, and no row is saved for it."
printf 'x' > "$work/broken.jpg"
api --as verify-media-process-files-user --expect 400 POST /api/media -F uploadType=COMPANY_LOGO -F "file=@$work/broken.jpg;type=image/jpeg;filename=verify-media-process-files-broken.jpg" > "$EVIDENCE/corrupt-response.json"
test "$(db "select count(*) from skp_file where original_filename = 'verify-media-process-files-broken.jpg'")" = 0
