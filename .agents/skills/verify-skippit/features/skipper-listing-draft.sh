# A business user creates a skipper listing draft, saves it step by step with validation feedback, and submits it for review.
# shares: marketplace: uses the image bucket that media-upload checks for orphan objects
# touches: src/main/java/com/skippit/listing/SkippersListingRest.java src/main/java/com/skippit/listing/SkippersListingFacade.java
# touches: src/main/java/com/skippit/listing/SkipperListingDto.java src/main/java/com/skippit/skipper/TransformSkipper.java
# covers: POST /api/business/listings/skippers, PUT /api/business/listings/skippers/{skipperId}, POST /api/business/listings/skippers/{skipperId}
# expects: creating a draft returns the new skipper id, stores a DRAFT skipper with its availability row, and turns the user into a business user (SkippersListingRest.java: create, SkippersListingFacade.java: createDraft) -> Create draft
# expects: a user who already has a skipper is refused a second draft with 400 (SkippersListingRest.java: create, SkippersListingFacade.java: createDraft) -> Refuse second draft
# expects: a fresh draft at STEP_0 saves with no violations (SkippersListingRest.java: saveDraft, SkippersListingFacade.java: validate) -> Fresh draft has no violations
# expects: saving at STEP_1 returns the stored values and the violations of the types group and STEP_1 only, each with its message (SkippersListingRest.java: saveDraft, SkippersListingFacade.java: validate, SkippersListingFacade.java: putViolations) -> Step 1 violations
# expects: saving at STEP_4 returns the violations of every step up to it with their messages: min, max, null, not.adult, invalid phone (SkippersListingFacade.java: validate, SkippersListingFacade.java: putViolations) -> All step violations
# expects: a complete draft saves with an empty errors object, stores every field, creates the company as a draft and renames the user (SkippersListingRest.java: saveDraft, SkippersListingFacade.java: saveDraft, SkippersListingFacade.java: validate) -> Save full draft
# expects: a draft stores its departure and cruising areas as place refs and reads them back with names in the requested locale; a later save without them keeps them (SkippersListingFacade.java: saveDraft, getListing; TransformSkipper.java: toListingDto) -> Save full draft, Step never goes back
# expects: a draft with an unknown place is refused with 400 and changes nothing (SkippersListingFacade.java: saveDraft; GeographyService.java: validateSelection) -> Refuse unknown place
# expects: the saved step never moves back to an earlier one (SkippersListingFacade.java: saveDraft) -> Step never goes back
# expects: saving a draft company again by its id updates that company without creating another (SkippersListingFacade.java: saveDraft) -> Update draft company
# expects: saving with an already active company of the user links it and leaves it unchanged (SkippersListingFacade.java: saveDraft) -> Keep active company
# expects: saving with a company id of another user is refused with 404 (SkippersListingRest.java: saveDraft, SkippersListingFacade.java: saveDraft) -> Refuse foreign company
# expects: saving a skipper id that does not exist or belongs to another user is refused with 404 (SkippersListingRest.java: saveDraft, SkippersListingFacade.java: saveDraft) -> Refuse foreign draft
# expects: submitting a skipper id that is not the caller's draft or rejected listing is refused with 406 and "wrong state of status" (SkippersListingRest.java: submitForReview, SkippersListingFacade.java: submitForReview) -> Refuse wrong state
# expects: submitting without the front and back files is refused with 400 (SkippersListingRest.java: submitForReview) -> Refuse missing files
# expects: submitting an incomplete draft is refused with 406 and the violations of every step (SkippersListingRest.java: submitForReview, SkippersListingFacade.java: submitForReview) -> Refuse incomplete draft
# expects: submitting a complete draft answers 200, sets the skipper PENDING, stores the two hidden identity card files and activates the draft company (SkippersListingRest.java: submitForReview, SkippersListingFacade.java: submitForReview) -> Submit for review
# expects: after submitting, the skipper is no longer a draft: saving it again gives 404 and submitting it again gives 406 (SkippersListingFacade.java: saveDraft, SkippersListingFacade.java: submitForReview) -> Locked after submit

sfx=$(date +%s | tail -c 7)
owner=verify-skipper-listing-draft-o$sfx
other=verify-skipper-listing-draft-t$sfx
base=/api/business/listings/skippers
ocid="" acid="" qid=""
png=$EVIDENCE/p.png
base64 -d > "$png" <<< iVBORw0KGgoAAAANSUhEUgAAAZAAAADIAQMAAAD82yWhAAAAIGNIUk0AAHomAACAhAAA+gAAAIDoAAB1MAAA6mAAADqYAAAXcJy6UTwAAAAGUExURf8AAP///0EdNBEAAAABYktHRAH/Ai3eAAAAB3RJTUUH6gwJBDIS2jO9KgAAACFJREFUaN7twTEBAAAAwqD1T20ND6AAAAAAAAAAAACAFwMn2AABnEBoEQAAAABJRU5ErkJggg==


company_json() {
  jq -nc --argjson c "$country" --arg brand "$1" '{registeredName:"Verify Ltd", brandName:$brand, country:{id:$c}, state:"Attica", city:"Athens", zip:"10431",
    address:"1 Harbour Road", address2:"Floor 2", phone:{dialCode:"+30", rawValue:"2101234567", value:"+302101234567"}, email:"company@example.test",
    vatCode:"EL", vatNumber:"123456789", directorName:"Dina Director", website:"https://example.test"}'
}

put_listing() {
  local id=$2 expect=${4:-2..}
  api --as "$1" --expect "$expect" --json "$(jq -nc --argjson q "${qid:-null}" --argjson x "$3" '(if $q then {qualifications:[{id:$q}]} else {} end) + $x')" PUT "$base/$id"
}

submit() {
  api --as "$1" --expect "$3" POST "$base/$2" -F "frontFile=@$png;type=image/png" -F "backFile=@$png;type=image/png" \
    -F 'frontMeta={"orientation":1}' -F 'backMeta={"orientation":1}'
}

country=$(country verify-skipper-listing-draft-greece)
account "$owner" user > /dev/null
account "$other" user > /dev/null
uid=$(account "$owner")

step "Create draft" "The owner creates a draft: an id comes back, the skipper is DRAFT with an availability row, and the user gained the business role."
test "$(db "select count(*) from skp_user_role_assoc where user_fk = $uid and role_fk = 2")" = 0
id=$(api --as "$owner" POST "$base" | tee "$EVIDENCE/create.json" | jq -er .id)
test "$(db "select status || '|' || discriminator from skp_product where id = $id and user_fk = $uid")" = "DRAFT|SKIPPER"
test "$(db "select count(*) from skp_availability where product_fk = $id")" = 1
test "$(db "select count(*) from skp_user_role_assoc where user_fk = $uid and role_fk = 2")" = 1

step "Refuse second draft" "Creating another draft for the same user answers 400 and adds no skipper."
api --as "$owner" --expect 400 POST "$base" > /dev/null
test "$(db "select count(*) from skp_product where user_fk = $uid and discriminator = 'SKIPPER'")" = 1

step "Fresh draft has no violations" "Another user creates a draft and saves an empty body; the draft stays at STEP_0 and errors is empty."
oid=$(api --as "$other" POST "$base" | jq -er .id)
res=$(api --as "$other" --json '{}' PUT "$base/$oid")
echo "$res" > "$EVIDENCE/step0.json"
jq -e --argjson id "$oid" '.values.id == $id and .values.status == "DRAFT" and .values.step == "STEP_0" and .errors == {}' <<< "$res" > /dev/null

step "Step 1 violations" "Saving STEP_1 with a one-letter first name returns only the types and STEP_1 violations, each with its message."
res=$(put_listing "$owner" "$id" '{"step":"STEP_1","firstName":"A"}' | tee "$EVIDENCE/step1.json")
jq -e '.values.step == "STEP_1" and .values.firstName == "A"
  and (.errors | keys == ["STEP_1","types"])
  and .errors.types.types == "null"
  and .errors.STEP_1.firstName == "min" and .errors.STEP_1.phone == "null" and .errors.STEP_1.birthday == "null" and .errors.STEP_1.languages == "null"' <<< "$res" > /dev/null

uphoto=$(api --as "$owner" POST /api/media -F uploadType=USER -F 'meta={"orientation":1}' -F "file=@$png;type=image/png" | jq -er .id)
gphoto=$(api --as "$owner" POST /api/media -F uploadType=GALLERY -F "owner=$id" -F 'meta={"orientation":1}' -F "file=@$png;type=image/png" | jq -er .id)
qid=$(api --as "$owner" POST "$base/$id/qualifications" -F qualification=1 -F 'meta={"orientation":1}' -F "file=@$png;type=image/png" | jq -er '.[0].id')
rid=$(place ref Cyclades)
cruise=$(place ref "Kos Marina")

step "All step violations" "Saving STEP_4 with a too long bio, an under-age birthday and a bad phone returns every step's violations with the right messages."
longbio=$(printf 'b%.0s' $(seq 1 1501))
res=$(put_listing "$owner" "$id" "$(jq -nc --arg bio "$longbio" '{step:"STEP_4", bio:$bio, birthday:"2020-01-01", phone:{dialCode:"+30", rawValue:"123", value:"123"}}')" | tee "$EVIDENCE/step4-violations.json")
jq -e '.values.step == "STEP_4"
  and (.errors | keys == ["STEP_1","STEP_2","STEP_3","STEP_4","types"])
  and .errors.types.types == "null"
  and .errors.STEP_1.birthday == "not.adult" and .errors.STEP_1.phone == "invalid" and .errors.STEP_1.firstName == "min" and .errors.STEP_1.languages == "null"
  and .errors.STEP_2.bio == "max" and .errors.STEP_2.departureAreas == "null" and (.errors.STEP_2 | has("userPhoto") | not) and (.errors.STEP_2 | has("galleryPhotos") | not)
  and .errors.STEP_3.licenceTypes == "null" and (.errors.STEP_3 | has("qualifications") | not)
  and .errors.STEP_4.company == "null"' <<< "$res" > /dev/null

step "Save full draft" "Saving every field returns empty errors; the read-back and the stored rows show each value, the draft company and the new name."
full=$(jq -nc --arg r "$rid" --arg c "$cruise" --argjson company "$(company_json 'Verify Brand')" '{step:"STEP_4", firstName:"Probe", lastName:"Skipper", bio:"Sails the Aegean.", birthday:"1985-03-04",
  phone:{dialCode:"+30", rawValue:"6912345678", value:"+306912345678"}, types:["SKIPPER"], licenceTypes:["SAILBOAT","POWERBOAT"], languages:[{id:1},{id:2}],
  departureAreas:[$r], cruisingAreas:[$c], company:$company}')
res=$(put_listing "$owner" "$id" "$full" | tee "$EVIDENCE/full.json")
jq -e --argjson id "$id" --arg r "$rid" --arg c "$cruise" --argjson q "$qid" --argjson up "$uphoto" --argjson gp "$gphoto" '.errors == {}
  and .values.id == $id and .values.status == "DRAFT" and .values.step == "STEP_4" and .values.firstName == "Probe" and .values.lastName == "Skipper"
  and .values.bio == "Sails the Aegean." and .values.birthday == "1985-03-04" and .values.phone.dialCode == "+30" and .values.phone.rawValue == "6912345678"
  and .values.types == ["SKIPPER"] and (.values.licenceTypes | sort) == ["POWERBOAT","SAILBOAT"] and ([.values.languages[].id] | sort) == [1,2]
  and [.values.departureAreas[].ref] == [$r] and .values.departureAreas[0].name == "Cyclades" and [.values.cruisingAreas[].ref] == [$c] and [.values.qualifications[].id] == [$q] and .values.userPhoto.id == $up and [.values.galleryPhotos[].id] == [$gp]
  and .values.company.status == "DRAFT" and .values.company.brandName == "Verify Brand" and .values.company.registeredName == "Verify Ltd" and .values.company.country.id == '"$country"'
  and .values.company.state == "Attica" and .values.company.city == "Athens" and .values.company.zip == "10431" and .values.company.address == "1 Harbour Road"
  and .values.company.address2 == "Floor 2" and .values.company.email == "company@example.test" and .values.company.vatCode == "EL" and .values.company.vatNumber == "123456789"
  and .values.company.directorName == "Dina Director" and .values.company.website == "https://example.test" and .values.company.phone.rawValue == "2101234567"' <<< "$res" > /dev/null
cid=$(jq -er .values.company.id <<< "$res")
test "$(db "select bio || '|' || birthday::date || '|' || phone_dial_code || '|' || phone_raw_value || '|' || company_fk from skp_crew where id = $id")" = "Sails the Aegean.|1985-03-04|+30|6912345678|$cid"
test "$(db "select status || '|' || brand_name || '|' || user_fk || '|' || country_fk from skp_company_details where id = $cid")" = "DRAFT|Verify Brand|$uid|$country"
test "$(db "select d.first_name || '|' || d.last_name from skp_user u join skp_user_details d on d.id = u.user_details_fk where u.id = $uid")" = "Probe|Skipper"

step "Step never goes back" "Saving with step STEP_1 after STEP_4 keeps the stored step at STEP_4 and, sent without areas, keeps both area lists; read in Greek they carry Greek names."
res=$(put_listing "$owner" "$id" '{"step":"STEP_1"}')
jq -e --arg r "$rid" --arg c "$cruise" '.values.step == "STEP_4" and [.values.departureAreas[].ref] == [$r] and [.values.cruisingAreas[].ref] == [$c]' <<< "$res" > /dev/null
test "$(db "select step from skp_crew where id = $id")" = STEP_4
api --as "$owner" GET "$base/$id?locale=el" | tee "$EVIDENCE/listing-el.json" | jq -e '.values.departureAreas[0].name == "Κυκλάδες" and .values.cruisingAreas[0].ancestors[0] == "Κως"' > /dev/null

step "Refuse unknown place" "Saving the draft with an unknown departure area is refused with 400 and the stored areas stay."
put_listing "$owner" "$id" '{"departureAreas":["place:999999999"]}' 400 > /dev/null
test "$(db "select count(*) from skp_crew_area where crew_fk = $id")" = 2

step "Update draft company" "Saving with the draft company's id and a new brand name changes that company; the user still has one draft company."
res=$(put_listing "$owner" "$id" "$(jq -nc --argjson company "$(company_json 'Verify Brand Two')" --argjson cid "$cid" '{company: ($company + {id:$cid})}')")
jq -e --argjson cid "$cid" '.errors == {} and .values.company.id == $cid and .values.company.brandName == "Verify Brand Two"' <<< "$res" > /dev/null
test "$(db "select count(*) from skp_company_details where user_fk = $uid")" = 1
test "$(db "select brand_name from skp_company_details where id = $cid")" = "Verify Brand Two"

step "Keep active company" "Saving with an active company of the user links it unchanged; saving the draft company again relinks the draft."
acid=$(api --as "$owner" --json "$(company_json 'Verify Active Brand')" POST /api/companies | jq -er .id)
test "$(db "select status from skp_company_details where id = $acid")" = ACTIVE
res=$(put_listing "$owner" "$id" "$(jq -nc --argjson acid "$acid" '{company:{id:$acid, brandName:"Changed By Draft Save", city:"Elsewhere"}}')")
jq -e --argjson acid "$acid" '.values.company.id == $acid' <<< "$res" > /dev/null
test "$(db "select company_fk from skp_crew where id = $id")" = "$acid"
test "$(db "select status || '|' || brand_name || '|' || city from skp_company_details where id = $acid")" = "ACTIVE|Verify Active Brand|Athens"
put_listing "$owner" "$id" "$(jq -nc --argjson company "$(company_json 'Verify Brand Two')" --argjson cid "$cid" '{company: ($company + {id:$cid})}')" > /dev/null
test "$(db "select company_fk from skp_crew where id = $id")" = "$cid"

step "Refuse foreign company" "Saving with a company id that belongs to another user answers 404 and leaves the draft's company alone."
ocid=$(api --as "$other" --json "$(company_json 'Verify Other Brand')" POST /api/companies | jq -er .id)
put_listing "$owner" "$id" "$(jq -nc --argjson ocid "$ocid" '{company:{id:$ocid}}')" 404 > /dev/null
test "$(db "select company_fk from skp_crew where id = $id")" = "$cid"

step "Refuse foreign draft" "Saving another user's skipper id, and an id that does not exist, both answer 404."
api --as "$owner" --expect 404 --json '{"bio":"stolen"}' PUT "$base/$oid" > /dev/null
api --as "$owner" --expect 404 --json '{"bio":"missing"}' PUT "$base/999999999" > /dev/null
test "$(db "select coalesce(bio, '') from skp_crew where id = $oid")" = ""

step "Refuse wrong state" "Submitting another user's skipper id and an id that does not exist both answer 406 with the wrong-state message."
for target in "$oid" 999999999; do
  res=$(submit "$owner" "$target" 406)
  jq -e '.status == "wrong state of status"' <<< "$res" > /dev/null
done
test "$(db "select status from skp_product where id = $oid")" = DRAFT

step "Refuse missing files" "Submitting without the front and back files answers 400."
api --as "$owner" --expect 400 POST "$base/$id" -F 'frontMeta={"orientation":1}' > /dev/null
test "$(db "select status from skp_product where id = $id")" = DRAFT

step "Refuse incomplete draft" "Submitting the other user's empty draft answers 406 with the violations of every step and stores no file."
res=$(submit "$other" "$oid" 406 | tee "$EVIDENCE/incomplete.json")
jq -e '(.| keys == ["STEP_1","STEP_2","STEP_3","STEP_4","types"]) and .types.types == "null" and .STEP_1.phone == "null" and (.STEP_1 | has("firstName") | not) and .STEP_2.bio == "null"
  and .STEP_3.licenceTypes == "null" and .STEP_4.company == "null"' <<< "$res" > /dev/null
test "$(db "select status from skp_product where id = $oid")" = DRAFT
test "$(db "select count(*) from skp_file where product_fk = $oid")" = 0

step "Submit for review" "Submitting the complete draft answers 200; the skipper is PENDING, two hidden identity cards are stored and the draft company is active."
test "$(db "select status from skp_company_details where id = $cid")" = DRAFT
submit "$owner" "$id" 200 > /dev/null
test "$(db "select status from skp_product where id = $id")" = PENDING
test "$(db "select count(*) from skp_file where product_fk = $id and upload_type = 'IDENTITY_CARD' and status = 'HIDDEN'")" = 2
test "$(db "select status from skp_company_details where id = $cid")" = ACTIVE
res=$(api --as "$owner" GET "$base/$id")
echo "$res" > "$EVIDENCE/after-submit.json"
jq -e '.values.status == "PENDING" or .status == "PENDING"' <<< "$res" > /dev/null

step "Locked after submit" "Saving the submitted skipper answers 404 and submitting it again answers 406 with the wrong-state message."
api --as "$owner" --expect 404 --json '{"bio":"changed after submit"}' PUT "$base/$id" > /dev/null
res=$(submit "$owner" "$id" 406)
jq -e '.status == "wrong state of status"' <<< "$res" > /dev/null
test "$(db "select bio from skp_crew where id = $id")" = "Sails the Aegean."
test "$(db "select count(*) from skp_file where product_fk = $id and upload_type = 'IDENTITY_CARD'")" = 2
