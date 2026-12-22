# A business user uploads, replaces and removes a company logo, with or without attaching the new company to their skipper listing.
# shares: marketplace: uses the image bucket that media-upload checks for orphan objects
# touches: src/main/java/com/skippit/company/CompanyDetailsFacade.java src/main/java/com/skippit/company/CompanyDetailsRest.java src/main/java/com/skippit/listing/SkippersListingFacade.java src/main/java/com/skippit/storage/MediaUrls.java
# touches: src/main/java/com/skippit/company/CompanyDetailsService.java src/main/java/com/skippit/company/TransformCompanyDetails.java
# covers: POST /api/companies/logo, POST /api/companies/{id}/logo, DELETE /api/companies/{id}/logo
# expects: a logo uploaded without a skipper creates a DRAFT company owned by the caller, with the logo stored and its public image URLs returned (CompanyDetailsRest.java: uploadLogo; CompanyDetailsFacade.java: createCompanyAndUploadLogo; MediaUrls.java: url) -> Upload logo
# expects: a logo uploaded with the caller's own crewId attaches the new company to that skipper and moves the listing to STEP_4 (CompanyDetailsRest.java: uploadLogo; SkippersListingFacade.java: requireEditable, addCompany) -> Attach to skipper
# expects: a crewId the caller does not own, or that does not exist, is refused with 404 and no company is created (CompanyDetailsRest.java: uploadLogo; SkippersListingFacade.java: requireEditable) -> Refuse foreign skipper
# expects: a logo uploaded with the crewId of a listing that is pending, active or hidden is refused with 409, creates no company and keeps the listing's company; a rejected listing takes the new one (CompanyDetailsRest.java: uploadLogo; SkippersListingFacade.java: requireEditable, addCompany) -> Keep submitted company
# expects: a logo uploaded to an own company replaces its logo and returns the new image (CompanyDetailsRest.java: uploadLogo; CompanyDetailsFacade.java: uploadLogo) -> Replace logo
# expects: the replaced logo's old file is removed from the database and from storage (CompanyDetailsFacade.java: uploadLogo) -> Replace logo
# expects: uploading a logo to another user's or a missing company is refused with 404 and leaves its logo alone (CompanyDetailsRest.java: uploadLogo; CompanyDetailsFacade.java: uploadLogo) -> Refuse foreign company
# expects: a logo upload without meta is refused with 400 (CompanyDetailsRest.java: uploadLogo) -> Refuse missing meta
# expects: a logo upload whose file is not an image, by its type or by its content, is refused with 400, creates no company and leaves the old logo (CompanyDetailsFacade.java: createCompanyAndUploadLogo, uploadLogo, storeLogo; MediaProcessor.java: decode) -> Refuse non-image
# expects: deleting a logo clears the company's reference and deletes the file row and its stored objects (CompanyDetailsRest.java: deleteLogo; CompanyDetailsFacade.java: deleteLogo) -> Delete logo
# expects: deleting the logo of a company that has none still answers OK (CompanyDetailsFacade.java: deleteLogo) -> Delete logo again
# expects: deleting the logo of another user's or a missing company is refused with 404 and leaves the logo (CompanyDetailsRest.java: deleteLogo; CompanyDetailsFacade.java: deleteLogo) -> Refuse foreign delete
# expects: a company save ignores the logo in its body: a new company gets no logo even when the body names another skipper's identity card file, and the response never shows that file (CompanyDetailsService.java: createUpdate; TransformCompanyDetails.java: fromDto) -> Ignore logo in company save
# expects: updating a company keeps its stored logo, whether the body leaves the logo out or names another file (CompanyDetailsService.java: createUpdate) -> Ignore logo in company save
# expects: deleting the logo of a company saved with another skipper's identity card file id leaves that file in place (CompanyDetailsFacade.java: deleteLogo) -> Ignore logo in company save
# expects: a skipper draft save ignores the company logo in its body: a new draft company gets no logo and an own draft company keeps its stored logo (SkippersListingFacade.java: saveDraft; TransformCompanyDetails.java: fromDto) -> Ignore logo in draft save
# expects: the owner reads the name of their skipper listing, and another user is refused with 403 (SkippersListingFacade.java: getName) -> Read skipper name
# expects: the public image base URL must be an absolute HTTP(S) URL without query, fragment or credentials, or the app refuses to start (MediaUrls.java: MediaUrls) -> Refuse bad public URL

owner=verify-company-logo-owner-$$
other=verify-company-logo-other-$$
pids=()
cleanup() {
  kill "${pids[@]}" 2> /dev/null || true
  db "update skp_crew set company_fk = null where company_fk in (select id from skp_company_details where user_fk in (select id from skp_user where email like 'verify-company-logo-%'))" || true
  db "delete from skp_company_details where user_fk in (select id from skp_user where email like 'verify-company-logo-%')" || true
}
logo=$EVIDENCE/verify-company-logo.jpg
convert -size 200x120 gradient:red-blue "$logo"
meta='{"orientation":1}'
gone() { [[ $(curl -s -o /dev/null -w '%{http_code}' "$1") == 404 ]]; }

account $owner business > /dev/null
account $other business > /dev/null
owner_id=$(account $owner)
skipper=$(api --as $owner POST /api/business/listings/skippers | jq -er .id)

step "Upload logo" "The owner uploads a logo without a skipper; a DRAFT company with that logo is created and its image URLs answer."
resp=$(api --as $owner POST /api/companies/logo -F "file=@$logo" -F "meta=$meta")
echo "$resp" > "$EVIDENCE/upload.json"
company=$(jq -er .id <<< "$resp")
logo_id=$(jq -er .logo.id <<< "$resp")
jq -e --arg base "$SKIPPIT_MEDIA_URL/images/" '.status == "DRAFT" and .logo.uploadType == "COMPANY_LOGO"
  and (.logo.original | startswith($base)) and (.logo.thumbnail | startswith($base)) and (.logo.large | startswith($base))' <<< "$resp" > /dev/null
test "$(curl -s -o /dev/null -w '%{http_code}' "$(jq -r .logo.original <<< "$resp")")" = 200
test "$(db "select status, user_fk, logo_fk from skp_company_details where id = $company")" = "DRAFT|$owner_id|$logo_id"
test "$(db "select upload_type from skp_file where id = $logo_id")" = "COMPANY_LOGO"
api --as $owner GET /api/companies/$company | jq -e --argjson logo "$logo_id" '.logo.id == $logo' > /dev/null

step "Attach to skipper" "The owner uploads a logo with their own crewId; the new company is linked to the skipper and the listing moves to STEP_4."
resp=$(api --as $owner POST /api/companies/logo -F "file=@$logo" -F "meta=$meta" -F "crewId=$skipper")
echo "$resp" > "$EVIDENCE/upload-crew.json"
crew_company=$(jq -er .id <<< "$resp")
crew_logo=$(jq -er .logo.id <<< "$resp")
test "$crew_company" != "$company"
test "$(db "select company_fk from skp_crew where id = $skipper")" = "$crew_company"
test "$(db "select step from skp_crew where id = $skipper")" = "STEP_4"
api --as $owner GET /api/business/listings/skippers/$skipper | jq -e --argjson c "$crew_company" '.values.step == "STEP_4" and .values.company.id == $c' > /dev/null

step "Refuse foreign skipper" "Another user's crewId and a missing crewId both get 404 and create no company."
before=$(db "select count(*) from skp_company_details where user_fk = (select id from skp_user where email = '$other@example.test')")
api --as $other --expect 404 POST /api/companies/logo -F "file=@$logo" -F "meta=$meta" -F "crewId=$skipper" > /dev/null
api --as $other --expect 404 POST /api/companies/logo -F "file=@$logo" -F "meta=$meta" -F "crewId=999999999" > /dev/null
test "$(db "select count(*) from skp_company_details where user_fk = (select id from skp_user where email = '$other@example.test')")" = "$before"
test "$(db "select company_fk from skp_crew where id = $skipper")" = "$crew_company"

step "Read skipper name" "The owner reads the listing's name; another user gets 403."
test -n "$(api --as $owner GET /api/business/listings/skippers/$skipper/name)"
api --as $other --expect 403 GET /api/business/listings/skippers/$skipper/name > /dev/null

step "Replace logo" "The owner uploads a new logo to the company; the company shows the new image and the old file is removed from the database and storage."
old_url=$(api --as $owner GET /api/companies/$company | jq -er .logo.original)
resp=$(api --as $owner POST /api/companies/$company/logo -F "file=@$logo" -F "meta=$meta")
echo "$resp" > "$EVIDENCE/replace.json"
new_id=$(jq -er .id <<< "$resp")
test "$new_id" != "$logo_id"
jq -e --arg base "$SKIPPIT_MEDIA_URL/images/" '.uploadType == "COMPANY_LOGO" and (.original | startswith($base))' <<< "$resp" > /dev/null
test "$(db "select logo_fk from skp_company_details where id = $company")" = "$new_id"
api --as $owner GET /api/companies/$company | jq -e --argjson id "$new_id" '.logo.id == $id' > /dev/null
wait_for 20 test "$(db "select count(*) from skp_file where id = $logo_id")" = 0
wait_for 20 gone "$old_url"

step "Refuse foreign company" "Another user, and a missing company id, get 404 for a logo upload and the logo stays."
api --as $other --expect 404 POST /api/companies/$company/logo -F "file=@$logo" -F "meta=$meta" > /dev/null
api --as $owner --expect 404 POST /api/companies/999999999/logo -F "file=@$logo" -F "meta=$meta" > /dev/null
test "$(db "select logo_fk from skp_company_details where id = $company")" = "$new_id"

step "Refuse foreign delete" "Another user, and a missing company id, get 404 when deleting a logo; the logo stays."
api --as $other --expect 404 DELETE /api/companies/$company/logo > /dev/null
api --as $owner --expect 404 DELETE /api/companies/999999999/logo > /dev/null
test "$(db "select logo_fk from skp_company_details where id = $company")" = "$new_id"

step "Keep submitted company" "The owner of a listing that is PENDING, ACTIVE and HIDDEN uploads a logo with its crewId; each gets 409, no company is created and the listing keeps its company. Once REJECTED it takes the new company."
submitted=$(skipper $other --status PENDING)
companies_of_other() { db "select c.company_fk, (select count(*) from skp_company_details d where d.user_fk = p.user_fk) from skp_crew c join skp_product p on p.id = c.id where c.id = $submitted"; }
before=$(companies_of_other)
for status in PENDING ACTIVE HIDDEN; do
  db "update skp_product set status = '$status' where id = $submitted" > /dev/null
  api --as $other --expect 409 POST /api/companies/logo -F "file=@$logo" -F "meta=$meta" -F "crewId=$submitted" > "$EVIDENCE/logo-$status.json"
  test "$(companies_of_other)" = "$before"
done
db "update skp_product set status = 'REJECTED' where id = $submitted" > /dev/null
replacement=$(api --as $other POST /api/companies/logo -F "file=@$logo" -F "meta=$meta" -F "crewId=$submitted" | jq -er .id)
test "$(db "select company_fk from skp_crew where id = $submitted")" = "$replacement"

step "Ignore logo in company save" "The owner saves companies naming another skipper's identity card file as logo; no company takes that file, the own logo stays, and a logo delete leaves the identity card."
victim_skipper=$(skipper $other --status PENDING)
victim_file=$(db "select min(id) from skp_file where product_fk = $victim_skipper and upload_type = 'IDENTITY_CARD'")
test -n "$victim_file"
resp=$(api --as $owner --expect 201 --json "{\"registeredName\":\"verify-company-logo-steal\",\"logo\":{\"id\":$victim_file}}" POST /api/companies)
echo "$resp" > "$EVIDENCE/save-foreign-logo.json"
stolen=$(jq -er .id <<< "$resp")
jq -e '.logo == null' <<< "$resp" > /dev/null
test "$(db "select coalesce(logo_fk::text, 'none') from skp_company_details where id = $stolen")" = none
resp=$(api --as $owner --json "{\"id\":$company,\"registeredName\":\"verify-company-logo-own\",\"logo\":{\"id\":$victim_file}}" PUT /api/companies)
echo "$resp" > "$EVIDENCE/update-foreign-logo.json"
jq -e --argjson id "$new_id" '.logo.id == $id' <<< "$resp" > /dev/null
resp=$(api --as $owner --json "{\"id\":$company,\"registeredName\":\"verify-company-logo-own\"}" PUT /api/companies)
jq -e --argjson id "$new_id" '.logo.id == $id' <<< "$resp" > /dev/null
test "$(db "select logo_fk from skp_company_details where id = $company")" = "$new_id"
api --as $owner DELETE /api/companies/$stolen/logo > /dev/null
test "$(db "select count(*) from skp_file where id = $victim_file and product_fk = $victim_skipper")" = 1

step "Ignore logo in draft save" "The owner saves the skipper draft naming another skipper's identity card file as logo, with a new and with its own draft company; neither takes that file and the draft company keeps its logo."
draft() { api --as $owner --json "$1" PUT /api/business/listings/skippers/$skipper; }
resp=$(draft "{\"firstName\":\"Verifyfirst\",\"lastName\":\"Verifylast\",\"company\":{\"registeredName\":\"verify-company-logo-draft\",\"logo\":{\"id\":$victim_file}}}")
echo "$resp" > "$EVIDENCE/draft-new-foreign-logo.json"
jq -e '.values.company.id != null and .values.company.logo == null' <<< "$resp" > /dev/null
resp=$(draft "{\"firstName\":\"Verifyfirst\",\"lastName\":\"Verifylast\",\"company\":{\"id\":$crew_company,\"registeredName\":\"verify-company-logo-draft\",\"logo\":{\"id\":$victim_file}}}")
echo "$resp" > "$EVIDENCE/draft-own-foreign-logo.json"
jq -e --argjson c "$crew_company" --argjson l "$crew_logo" '.values.company.id == $c and .values.company.logo.id == $l' <<< "$resp" > /dev/null
test "$(db "select logo_fk from skp_company_details where id = $crew_company")" = "$crew_logo"
test "$(db "select count(*) from skp_file where id = $victim_file and product_fk = $victim_skipper")" = 1

step "Delete logo" "The owner deletes the logo; the company has no logo, the file row is gone and the stored objects answer 404."
url=$(api --as $owner GET /api/companies/$company | jq -er .logo.original)
test "$(curl -s -o /dev/null -w '%{http_code}' "$url")" = 200
api --as $owner DELETE /api/companies/$company/logo > /dev/null
api --as $owner GET /api/companies/$company | jq -e '.logo == null and .id != null' > /dev/null
test "$(db "select coalesce(logo_fk::text, 'none') from skp_company_details where id = $company")" = none
test "$(db "select count(*) from skp_file where id = $new_id")" = 0
wait_for 20 gone "$url"
wait_for 20 gone "${url%.jpg}--160.jpg"
api --as $owner GET /api/companies/$crew_company | jq -e '.logo.id != null' > /dev/null

step "Delete logo again" "The owner deletes the logo of the company that has none; the call still succeeds."
api --as $owner --expect 200 DELETE /api/companies/$company/logo > /dev/null

step "Refuse missing meta" "A logo upload without meta gets 400."
api --as $owner --expect 400 POST /api/companies/logo -F "file=@$logo" > "$EVIDENCE/missing-meta.json"
api --as $owner --expect 400 POST /api/companies/$company/logo -F "file=@$logo" > /dev/null

step "Refuse non-image" "A text file, a text file that claims to be a JPEG or a PNG, a JPEG cut off in its header and a PDF all get 400, for a new company and for an existing one; no company is created and the old logo stays."
owned() { db "select id, coalesce(logo_fk::text, 'none') from skp_company_details where user_fk = $owner_id order by id"; }
before=$(owned)
echo not an image > "$EVIDENCE/not-an-image.txt"
head -c 100 "$logo" > "$EVIDENCE/cut.jpg"
for file in "not-an-image.txt;type=image/jpeg" "not-an-image.txt;type=image/png" "not-an-image.txt;type=text/plain" "not-an-image.txt;type=application/pdf" "cut.jpg;type=image/jpeg"; do
  for path in logo $crew_company/logo; do
    api --as $owner --expect 400 POST /api/companies/$path -F "file=@$EVIDENCE/$file" -F "meta=$meta" > "$EVIDENCE/non-image.json"
  done
done
test "$(owned)" = "$before"

step "Refuse bad public URL" "A second backend started with a public image URL that is not an absolute HTTP(S) base URL (another scheme, no scheme, a query, a fragment, credentials) exits at startup and says so; it never starts serving."
./mvnw -q -DskipTests compile dependency:build-classpath -DincludeScope=runtime "-Dmdep.outputFile=$EVIDENCE/classpath"
bad_urls=('ftp://localhost:9000/skippit-media' '/skippit-media' 'http://localhost:9000/skippit-media?size=1' 'http://localhost:9000/skippit-media#top' 'http://user:secret@localhost:9000/skippit-media')
for n in "${!bad_urls[@]}"; do
  (
    while IFS= read -r line; do export "$line"; done < "$VERIFY_RUN_DIR/stack.env"
    export SKIPPIT_STORAGE_PUBLICURL=${bad_urls[$n]}
    exec timeout 90 java -Dspring.devtools.restart.enabled=false -Xmx384m -XX:TieredStopAtLevel=1 -XX:+UseSerialGC -cp "target/classes:$(cat "$EVIDENCE/classpath")" \
      com.skippit.SkippitBackendApplication --spring.profiles.active=dev --server.address=127.0.0.1 --server.port=0 --management.server.port=-1 --spring.datasource.hikari.maximum-pool-size=5
  ) > "$EVIDENCE/bad-url-$n.log" 2>&1 &
  pids+=($!)
done
for n in "${!bad_urls[@]}"; do
  wait "${pids[$n]}" && status=0 || status=$?
  unset 'pids[n]'
  test "$status" = 1
  grep -q 'skippit.storage.public-url must be an absolute HTTP(S) base URL' "$EVIDENCE/bad-url-$n.log"
  if grep -q 'Started SkippitBackendApplication' "$EVIDENCE/bad-url-$n.log"; then false; fi
done
