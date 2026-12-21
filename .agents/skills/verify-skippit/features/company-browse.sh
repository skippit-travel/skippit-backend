# A business user lists their companies, opens one and reads its name, and nobody else can see them.
# shares: marketplace: uses the image bucket that media-upload checks for orphan objects
# touches: src/main/java/com/skippit/company/CompanyDetails.java src/main/java/com/skippit/company/CompanyDetailsRest.java src/main/java/com/skippit/company/CompanyDetailsService.java src/main/java/com/skippit/security/utils/CurrentUser.java
# covers: GET /api/companies, GET /api/companies/{id}, GET /api/companies/{id}/name
# expects: a user without companies gets an empty list (CompanyDetailsRest.java: get; CompanyDetailsService.java: getAllForUser) -> List companies
# expects: the list holds only the caller's own companies, each with its fields (CompanyDetailsRest.java: get; CompanyDetailsService.java: getAllForUser) -> List companies
# expects: the status filter returns only companies with that status, and an unknown status is refused with 400 (CompanyDetailsRest.java: get; CompanyDetailsService.java: getAllForUser) -> Filter by status
# expects: an owner reads one company with every field (CompanyDetailsService.java: findOneByIdAndUserId, CompanyDetailsService.java: findResponseByIdAndUserId) -> Read company
# expects: another user's and a missing company answer 404 when read (CompanyDetailsService.java: findOneByIdAndUserId, CompanyDetailsService.java: findResponseByIdAndUserId) -> Refuse foreign read
# expects: a company's name is its registered name (CompanyDetailsRest.java: getName; CompanyDetails.java: getName) -> Read name
# expects: a company without a registered name is called "Company #<id>" (CompanyDetails.java: getName) -> Read name
# expects: another user's and a missing company answer 404 for the name (CompanyDetailsRest.java: getName; CompanyDetailsService.java: findOneByIdAndUserId) -> Refuse foreign name
# expects: a caller without a token is refused with 403 on every company read (CurrentUser.java: CurrentUser) -> Refuse anonymous

owner=verify-company-browse-owner
other=verify-company-browse-other
empty=verify-company-browse-empty
cleanup() {
  db "delete from skp_company_details where user_fk in (select id from skp_user where email like 'verify-company-browse-%')" || true
}

account $owner business > /dev/null
account $other business > /dev/null
account $empty business > /dev/null
country=$(country verify-company-browse-greece)
full=$(jq -nc --argjson c "$country" '{registeredName: "verify-company-browse-reg", brandName: "Brand", country: {id: $c}, state: "Attica", city: "Athens", zip: "10431", address: "1 Main St",
  address2: "Floor 2", phone: {dialCode: "+30", rawValue: "2101234567", value: "+302101234567"}, email: "b@example.test", vatCode: "EL", vatNumber: "123456789", directorName: "Pat", website: "https://b.example.test"}')
active=$(api --as $owner --json "$full" POST /api/companies | jq -er .id)
nameless=$(api --as $owner --json '{"registeredName":"   "}' POST /api/companies | jq -er .id)
logo=$EVIDENCE/verify-company-browse.jpg
convert -size 100x60 gradient:green-white "$logo"
draft=$(api --as $owner POST /api/companies/logo -F "file=@$logo" -F 'meta={"orientation":1}' | jq -er .id)
foreign=$(api --as $other --json '{"registeredName":"verify-company-browse-foreign"}' POST /api/companies | jq -er .id)

step "List companies" "The owner lists three companies and no one else's; a user without companies gets an empty list."
list=$(api --as $owner GET /api/companies)
echo "$list" > "$EVIDENCE/list.json"
jq -e --argjson a "$active" --argjson n "$nameless" --argjson d "$draft" 'length == 3 and ([.[].id] | sort) == ([$a, $n, $d] | sort)
  and (.[] | select(.id == $a) | .registeredName == "verify-company-browse-reg" and .status == "ACTIVE")' <<< "$list" > /dev/null
test "$(api --as $empty GET /api/companies)" = "[]"

step "Filter by status" "Filtering by ACTIVE and by DRAFT returns only those companies; an unknown status gets 400."
jq -e --argjson a "$active" --argjson n "$nameless" 'length == 2 and ([.[].id] | sort) == ([$a, $n] | sort) and all(.status == "ACTIVE")' <<< "$(api --as $owner GET '/api/companies?status=ACTIVE')" > /dev/null
jq -e --argjson d "$draft" 'length == 1 and .[0].id == $d and .[0].status == "DRAFT" and .[0].logo.id != null' <<< "$(api --as $owner GET '/api/companies?status=DRAFT')" > /dev/null
test "$(api --as $owner GET '/api/companies?status=HIDDEN')" = "[]"
api --as $owner --expect 400 GET '/api/companies?status=BOGUS' > /dev/null

step "Read company" "The owner opens one company; every stored field is returned."
iso=$(db "select iso from skp_country where id = $country")
resp=$(api --as $owner GET /api/companies/$active)
echo "$resp" > "$EVIDENCE/company.json"
jq -e --argjson a "$active" --argjson c "$country" --arg iso "$iso" '.id == $a and .status == "ACTIVE" and .registeredName == "verify-company-browse-reg" and .brandName == "Brand" and .country.id == $c
  and .country.iso == $iso and .state == "Attica" and .city == "Athens" and .zip == "10431" and .address == "1 Main St" and .address2 == "Floor 2"
  and .phone.dialCode == "+30" and .phone.value == "+302101234567" and .email == "b@example.test" and .vatCode == "EL" and .vatNumber == "123456789"
  and .directorName == "Pat" and .website == "https://b.example.test"' <<< "$resp" > /dev/null

step "Refuse foreign read" "Another user's company and a missing company both answer 404."
api --as $owner --expect 404 GET /api/companies/$foreign > /dev/null
api --as $other --expect 404 GET /api/companies/$active > /dev/null
api --as $owner --expect 404 GET /api/companies/999999999 > /dev/null

step "Read name" "The name of a company is its registered name, or Company #<id> when it has none."
test "$(api --as $owner GET /api/companies/$active/name)" = "verify-company-browse-reg"
test "$(api --as $owner GET /api/companies/$nameless/name)" = "Company #$nameless"
test "$(api --as $owner GET /api/companies/$draft/name)" = "Company #$draft"

step "Refuse foreign name" "Another user's company and a missing company both answer 404 for the name."
api --as $owner --expect 404 GET /api/companies/$foreign/name > /dev/null
api --as $other --expect 404 GET /api/companies/$active/name > /dev/null
api --as $owner --expect 404 GET /api/companies/999999999/name > /dev/null

step "Refuse anonymous" "Without a token the list, a company and its name all answer 403."
api --expect 403 GET /api/companies > /dev/null
api --expect 403 GET /api/companies/$active > /dev/null
api --expect 403 GET /api/companies/$active/name > /dev/null
