# A business user creates, updates and deletes their companies, and a skipper draft saves a company through its listing.
# touches: src/main/java/com/skippit/company/CompanyDetailsRest.java src/main/java/com/skippit/company/CompanyDetailsService.java src/main/java/com/skippit/listing/SkippersListingFacade.java
# covers: POST /api/companies, PUT /api/companies, DELETE /api/companies/{id}
# expects: a company is created ACTIVE with every field stored, text fields trimmed, and answered with 201 (CompanyDetailsRest.java: post; CompanyDetailsService.java: createUpdate) -> Create company
# expects: creating a company ignores an id in the body: a new company is stored and the one with that id keeps its values (CompanyDetailsRest.java: post; CompanyDetailsService.java: createUpdate) -> Ignore id on create
# expects: a company whose phone has no value is refused with 400 (CompanyDetailsRest.java: post) -> Refuse invalid phone
# expects: a company with a country id that does not exist is refused with 400 and nothing is stored, when it is created, updated or saved through a skipper draft (CompanyDetailsService.java: createUpdate, save; SkippersListingFacade.java: saveDraft) -> Refuse unknown country
# expects: an own company is updated with every field replaced, a field left out is cleared, and the status is always ACTIVE (CompanyDetailsRest.java: put; CompanyDetailsService.java: createUpdate) -> Update company
# expects: a PUT without an id creates a new ACTIVE company (CompanyDetailsRest.java: put; CompanyDetailsService.java: createUpdate) -> Put without id
# expects: updating another user's or a missing company is refused with 404 and changes nothing (CompanyDetailsRest.java: put; CompanyDetailsService.java: createUpdate) -> Refuse foreign update
# expects: deleting an own company answers OK and marks it DELETED (CompanyDetailsRest.java: delete; CompanyDetailsService.java: deleteForUser) -> Delete company
# expects: deleting another user's or a missing company is refused with 404 and leaves it ACTIVE (CompanyDetailsRest.java: delete; CompanyDetailsService.java: deleteForUser) -> Refuse foreign delete
# expects: saving a skipper draft stores the user's first and last name and links a new company built from the body when it has no id, DRAFT whatever status the body asks for (SkippersListingFacade.java: saveDraft) -> Draft with new company
# expects: saving a skipper draft with the id of an own DRAFT company updates that company in place (SkippersListingFacade.java: saveDraft) -> Draft with draft company
# expects: saving a skipper draft with the id of an own ACTIVE company only links it and leaves it unchanged (SkippersListingFacade.java: saveDraft) -> Draft with active company
# expects: saving a skipper draft with another user's or a missing company id is refused with 404 (SkippersListingFacade.java: saveDraft) -> Refuse draft with foreign company
# expects: saving a draft of another user's skipper is refused with 404 (SkippersListingFacade.java: saveDraft) -> Refuse draft of foreign skipper
# expects: saving a skipper that is no longer a DRAFT is refused with 404 (SkippersListingFacade.java: saveDraft) -> Refuse draft of submitted skipper
# expects: an owner deletes their skipper listing, another user is refused with 404 (SkippersListingFacade.java: delete) -> Delete skipper

owner=verify-company-manage-owner-$$
other=verify-company-manage-other-$$
cleanup() {
  db "update skp_crew set company_fk = null where company_fk in (select id from skp_company_details where user_fk in (select id from skp_user where email like 'verify-company-manage-%'))" || true
  db "delete from skp_company_details where user_fk in (select id from skp_user where email like 'verify-company-manage-%')" || true
}

account $owner business > /dev/null
account $other business > /dev/null
country=$(country verify-company-manage-greece)
body=$(jq -nc --argjson c "$country" '{registeredName: "  verify-company-manage-reg  ", brandName: " Brand One ", country: {id: $c}, state: "Attica", city: " Athens ", zip: "10431",
  address: "1 Main St", address2: "Floor 2", phone: {dialCode: "+30", rawValue: "2101234567", value: "+302101234567"}, email: "one@example.test",
  vatCode: "EL", vatNumber: "123456789", directorName: "Pat Director", website: "https://one.example.test"}')

step "Create company" "The owner creates a company with every field; it answers 201, ACTIVE, with trimmed text, and the row stores each value."
resp=$(api --as $owner --expect 201 --json "$body" POST /api/companies)
echo "$resp" > "$EVIDENCE/create.json"
company=$(jq -er .id <<< "$resp")
jq -e --argjson c "$country" '.status == "ACTIVE" and .registeredName == "verify-company-manage-reg" and .brandName == "Brand One" and .country.id == $c and .state == "Attica"
  and .city == "Athens" and .zip == "10431" and .address == "1 Main St" and .address2 == "Floor 2" and .phone.dialCode == "+30" and .phone.rawValue == "2101234567"
  and .phone.value == "+302101234567" and .email == "one@example.test" and .vatCode == "EL" and .vatNumber == "123456789" and .directorName == "Pat Director"
  and .website == "https://one.example.test"' <<< "$resp" > /dev/null
test "$(db "select status, registered_name, brand_name, country_fk, state, city, zip, address, address2, phone_dial_code, phone_raw_value, phone_value, email, vat_code, vat_number, director_name, website, user_fk = $(account $owner) from skp_company_details where id = $company")" = "ACTIVE|verify-company-manage-reg|Brand One|$country|Attica|Athens|10431|1 Main St|Floor 2|+30|2101234567|+302101234567|one@example.test|EL|123456789|Pat Director|https://one.example.test|t"

step "Ignore id on create" "A POST with the id of an existing company in the body creates another company, and the existing one keeps its name."
second=$(api --as $owner --expect 201 --json "$(jq -c --argjson i "$company" '.id = $i | .registeredName = "verify-company-manage-second"' <<< "$body")" POST /api/companies | jq -er .id)
test "$second" != "$company"
test "$(db "select registered_name from skp_company_details where id = $company")" = verify-company-manage-reg
test "$(db "select registered_name from skp_company_details where id = $second")" = verify-company-manage-second
before=$(db "select count(*) from skp_company_details where user_fk = $(account $owner)")

step "Refuse invalid phone" "A company whose phone has no value gets 400 and creates nothing."
api --as $owner --expect 400 --json "$(jq -c '.phone = {dialCode: "+30", rawValue: "2101234567"}' <<< "$body")" POST /api/companies > /dev/null
test "$(db "select count(*) from skp_company_details where user_fk = $(account $owner)")" = "$before"

step "Update company" "The owner updates the company with new values, a field left out and a DRAFT status; every value changes, the field is cleared and the status stays ACTIVE."
changed=$(jq -nc --argjson i "$company" --argjson c "$country" '{id: $i, status: "DRAFT", registeredName: "verify-company-manage-reg-2", brandName: "Brand Two", country: {id: $c}, state: "Achaia", city: "Patras", zip: "26221",
  address: "2 Side St", address2: "Floor 9", phone: {dialCode: "+30", rawValue: "2610123456", value: "+302610123456"}, email: "two@example.test",
  vatCode: "EL", vatNumber: "987654321", directorName: "Sam Director"}')
api --as $owner --json "$changed" PUT /api/companies > "$EVIDENCE/update.json"
api --as $owner GET /api/companies/$company | jq -e '.id != null and .status == "ACTIVE" and .registeredName == "verify-company-manage-reg-2" and .brandName == "Brand Two" and .state == "Achaia" and .city == "Patras"
  and .zip == "26221" and .address == "2 Side St" and .address2 == "Floor 9" and .phone.value == "+302610123456" and .email == "two@example.test" and .vatNumber == "987654321"
  and .directorName == "Sam Director" and .website == null' > /dev/null
test "$(db "select status, city, coalesce(website, 'none') from skp_company_details where id = $company")" = "ACTIVE|Patras|none"
test "$(db "select count(*) from skp_company_details where user_fk = $(account $owner)")" = "$((before))"

step "Put without id" "A PUT with no id creates a new ACTIVE company of the owner."
resp=$(api --as $owner --json '{"registeredName":"verify-company-manage-put","city":"Volos"}' PUT /api/companies)
echo "$resp" > "$EVIDENCE/put-new.json"
put_company=$(jq -er .id <<< "$resp")
test "$put_company" != "$company"
test "$(db "select status, city, user_fk = $(account $owner) from skp_company_details where id = $put_company")" = "ACTIVE|Volos|t"

step "Refuse foreign update" "Another user, and a missing id, get 404 when updating the company; the company stays as it was."
api --as $other --expect 404 --json "$(jq -c '.registeredName = "verify-company-manage-hijack"' <<< "$changed")" PUT /api/companies > /dev/null
api --as $owner --expect 404 --json '{"id":999999999,"city":"Nowhere"}' PUT /api/companies > /dev/null
test "$(db "select registered_name from skp_company_details where id = $company")" = "verify-company-manage-reg-2"
test "$(db "select count(*) from skp_company_details where user_fk = $(account $other)")" = 0

step "Refuse foreign delete" "Another user, and a missing id, get 404 when deleting the company; it stays ACTIVE."
api --as $other --expect 404 DELETE /api/companies/$company > /dev/null
api --as $owner --expect 404 DELETE /api/companies/999999999 > /dev/null
test "$(db "select status from skp_company_details where id = $company")" = ACTIVE

step "Delete company" "The owner deletes the put-created company; it answers OK and the row is marked DELETED while the other company stays ACTIVE."
api --as $owner DELETE /api/companies/$put_company > /dev/null
test "$(db "select status from skp_company_details where id = $put_company")" = DELETED
test "$(db "select status from skp_company_details where id = $company")" = ACTIVE

skipper=$(api --as $owner POST /api/business/listings/skippers | jq -er .id)
draft() { api --as "$1" --expect "${3:-2..}" --json "$2" PUT /api/business/listings/skippers/$skipper; }

step "Draft with new company" "The owner saves the skipper draft with names and a company that has no id and asks to be ACTIVE; the names are stored and a new DRAFT company is linked."
resp=$(draft $owner '{"firstName":"Verifyfirst","lastName":"Verifylast","company":{"status":"ACTIVE","registeredName":"verify-company-manage-draft-new","city":"Corfu"}}')
echo "$resp" > "$EVIDENCE/draft-new.json"
new_company=$(jq -er .values.company.id <<< "$resp")
jq -e '.values.firstName == "Verifyfirst" and .values.lastName == "Verifylast" and .values.company.status == "DRAFT" and .values.company.city == "Corfu"' <<< "$resp" > /dev/null
test "$(db "select company_fk from skp_crew where id = $skipper")" = "$new_company"
test "$(db "select status, registered_name, user_fk = $(account $owner) from skp_company_details where id = $new_company")" = "DRAFT|verify-company-manage-draft-new|t"
test "$(db "select first_name, last_name from skp_user_details where id = (select user_details_fk from skp_user where id = $(account $owner))")" = "Verifyfirst|Verifylast"

step "Draft with draft company" "The owner saves the draft with the DRAFT company's id and new values; that company is updated in place."
resp=$(draft $owner "{\"firstName\":\"Verifyfirst\",\"lastName\":\"Verifylast\",\"company\":{\"id\":$new_company,\"registeredName\":\"verify-company-manage-draft-two\",\"city\":\"Rhodes\"}}")
echo "$resp" > "$EVIDENCE/draft-draft.json"
jq -e --argjson c "$new_company" '.values.company.id == $c and .values.company.city == "Rhodes"' <<< "$resp" > /dev/null
test "$(db "select registered_name, city, status from skp_company_details where id = $new_company")" = "verify-company-manage-draft-two|Rhodes|DRAFT"

step "Draft with active company" "The owner saves the draft with an ACTIVE company's id and different values; the company is linked and keeps its stored values."
resp=$(draft $owner "{\"firstName\":\"Verifyfirst\",\"lastName\":\"Verifylast\",\"company\":{\"id\":$company,\"city\":\"Ignored\"}}")
echo "$resp" > "$EVIDENCE/draft-active.json"
jq -e --argjson c "$company" '.values.company.id == $c and .values.company.status == "ACTIVE" and .values.company.city == "Patras"' <<< "$resp" > /dev/null
test "$(db "select company_fk from skp_crew where id = $skipper")" = "$company"
test "$(db "select city, status from skp_company_details where id = $company")" = "Patras|ACTIVE"

step "Refuse draft with foreign company" "Saving the draft with another user's company id and with a missing id gets 404."
other_company=$(api --as $other --json '{"registeredName":"verify-company-manage-foreign"}' POST /api/companies | jq -er .id)
draft $owner "{\"firstName\":\"Verifyfirst\",\"lastName\":\"Verifylast\",\"company\":{\"id\":$other_company}}" 404 > /dev/null
draft $owner '{"firstName":"Verifyfirst","lastName":"Verifylast","company":{"id":999999999}}' 404 > /dev/null
test "$(db "select company_fk from skp_crew where id = $skipper")" = "$company"

step "Refuse draft of foreign skipper" "Another user saving the owner's skipper draft gets 404."
draft $other '{"firstName":"Verifyfirst","lastName":"Verifylast"}' 404 > /dev/null

step "Refuse draft of submitted skipper" "Once the skipper is no longer a DRAFT, saving it gets 404."
db "update skp_product set status = 'PENDING' where id = $skipper" > /dev/null
draft $owner '{"firstName":"Verifyfirst","lastName":"Verifylast"}' 404 > /dev/null
db "update skp_product set status = 'DRAFT' where id = $skipper" > /dev/null

step "Refuse unknown country" "A company with a country id that does not exist gets 400 when it is created, updated or saved through the skipper draft, and nothing is stored."
owned="select id, updated_at from skp_company_details where user_fk = $(account $owner) order by id"
before=$(db "$owned")
unknown=$(jq -c '.country = {id: 999999999}' <<< "$body")
api --as $owner --expect 400 --json "$unknown" POST /api/companies > "$EVIDENCE/unknown-country.json"
api --as $owner --expect 400 --json "$(jq -c --argjson i "$new_company" '.id = $i' <<< "$unknown")" PUT /api/companies > /dev/null
draft $owner "$(jq -c '{firstName: "Verifyfirst", lastName: "Verifylast", company: .}' <<< "$unknown")" 400 > /dev/null
test "$(db "$owned")" = "$before"

step "Delete skipper" "The owner deletes the skipper listing and another user gets 404."
api --as $other --expect 404 DELETE /api/business/listings/skippers/$skipper > /dev/null
api --as $owner DELETE /api/business/listings/skippers/$skipper > /dev/null
test "$(db "select status from skp_product where id = $skipper")" = DELETED
