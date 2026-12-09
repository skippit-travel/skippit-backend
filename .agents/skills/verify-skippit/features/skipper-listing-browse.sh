# A business owner lists their skipper listings, opens one, and reads its name and status; other owners' listings stay out of reach.
# touches: src/main/java/com/skippit/listing/SkippersListingFacade.java src/main/java/com/skippit/listing/SkippersListingRest.java
# covers: GET /api/business/listings/skippers, GET /api/business/listings/skippers/{skipperId}, GET /api/business/listings/skippers/{skipperId}/name, GET /api/business/listings/skippers/{skipperId}/status
# expects: an owner lists their own skipper listings as teasers with id, status and name (SkippersListingRest.java: getListings; SkippersListingFacade.java: getListings) -> List listings
# expects: another owner's listings are not in the list, and a caller without a token is refused (403) (SkippersListingFacade.java: getListings) -> List listings
# expects: the list is paged by page and size and sorted by insertedAt ascending unless sort says otherwise (SkippersListingRest.java: getListings) -> Page and sort
# expects: an owner opens a listing and gets its values and the validation errors (SkippersListingRest.java: get; SkippersListingFacade.java: getListing) -> Open listing
# expects: opening an id that is missing or another owner's gives a blank new draft instead of the listing (SkippersListingFacade.java: getListing) -> Open foreign listing
# expects: an owner reads the listing's name (SkippersListingRest.java: getName; SkippersListingFacade.java: getName) -> Read name and status
# expects: the name of a missing or another owner's listing is refused (403) (SkippersListingFacade.java: getName) -> Refuse foreign name and status
# expects: an owner reads the listing's status (SkippersListingRest.java: getStatus; SkippersListingFacade.java: getStatus) -> Read name and status
# expects: the status of a missing or another owner's listing is refused (403) (SkippersListingFacade.java: getStatus) -> Refuse foreign name and status

owner=verify-skl-browse-$$-own
other=verify-skl-browse-$$-oth
base=/api/business/listings/skippers

second=""
cleanup() {
  [[ -z "$second" ]] || search-product --delete "$second" || true
  db "update skp_product set status = 'DELETED' where user_fk in (select id from skp_user where email like 'verify-skl-browse-$$-%')" > /dev/null || true
}

account "$owner" business > /dev/null
account "$other" business > /dev/null
first=$(api --as "$owner" POST $base | jq -er .id)
second=$(search-product skipper "$owner" --status HIDDEN)
foreign=$(api --as "$other" POST $base | jq -er .id)

step "List listings" "The owner lists their skippers: the draft and the hidden listing show with id and status, the other owner's does not, and no token gets 403."
list=$(api --as "$owner" GET $base)
echo "$list" > "$EVIDENCE/list.json"
jq -e --argjson a "$first" --argjson b "$second" --argjson c "$foreign" '
  .page.totalElements == 2 and ([.content[].id] == [$a, $b]) and ([.content[].status] == ["DRAFT", "HIDDEN"])
  and ([.content[].id] | index($c)) == null' <<< "$list" > /dev/null
api --expect 403 GET $base > /dev/null

step "Page and sort" "Page size 1 returns one listing per page, and sort=insertedAt:DESC reverses the default ascending order."
page0=$(api --as "$owner" GET "$base?page=0&size=1")
page1=$(api --as "$owner" GET "$base?page=1&size=1")
desc=$(api --as "$owner" GET "$base?sort=insertedAt:DESC")
echo "$page0 $page1 $desc" > "$EVIDENCE/pages.json"
jq -e --argjson a "$first" '.content | length == 1 and .[0].id == $a' <<< "$page0" > /dev/null
jq -e --argjson b "$second" '.content | length == 1 and .[0].id == $b' <<< "$page1" > /dev/null
jq -e '.page.totalPages == 2' <<< "$page1" > /dev/null
jq -e --argjson a "$first" --argjson b "$second" '[.content[].id] == [$b, $a]' <<< "$desc" > /dev/null

step "Open listing" "The owner opens a draft: values carry its id, DRAFT status, first step and the owner's email, and errors is an object."
opened=$(api --as "$owner" GET $base/"$first")
echo "$opened" > "$EVIDENCE/opened.json"
jq -e --argjson a "$first" --arg email "$owner@example.test" '
  .values.id == $a and .values.status == "DRAFT" and .values.step == "STEP_0" and .values.email == $email and (.errors | type) == "object"' <<< "$opened" > /dev/null

step "Open foreign listing" "Opening another owner's listing, or an id that does not exist, answers a blank new draft with no id, never the other owner's values."
for id in "$foreign" 999999999; do
  blank=$(api --as "$owner" GET $base/"$id")
  echo "$blank" >> "$EVIDENCE/blank.json"
  jq -e --arg email "$owner@example.test" '.values.id == null and .values.status == "DRAFT" and .values.email == $email and (.errors | type) == "object"' <<< "$blank" > /dev/null
done

step "Read name and status" "The owner reads the listing's name and status; the name equals the one the opened listing shows and the status is DRAFT."
name=$(api --as "$owner" GET $base/"$first"/name)
status=$(api --as "$owner" GET $base/"$first"/status)
echo "$name $status" > "$EVIDENCE/name-status.txt"
test "$name" = "$(jq -r .values.name <<< "$opened")"
test "$name" = "Verify v."
test "$status" = '"DRAFT"'

step "Refuse foreign name and status" "Name and status of another owner's listing or of a missing id are refused with 403."
for id in "$foreign" 999999999; do
  api --as "$owner" --expect 403 GET $base/"$id"/name > /dev/null
  api --as "$owner" --expect 403 GET $base/"$id"/status > /dev/null
done
