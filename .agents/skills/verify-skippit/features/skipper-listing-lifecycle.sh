# A business owner hides and shows a live skipper listing and deletes it.
# touches: src/main/java/com/skippit/listing/SkippersListingFacade.java src/main/java/com/skippit/listing/SkippersListingRest.java
# covers: PUT /api/business/listings/skippers/{skipperId}/status, DELETE /api/business/listings/skippers/{skipperId}
# expects: an owner hides an active listing and shows it again, and the stored status follows (SkippersListingRest.java: changeStatus; SkippersListingFacade.java: changeStatus) -> Hide and show
# expects: a status other than ACTIVE or HIDDEN, a status that is not text, or no status is refused (400) (SkippersListingRest.java: changeStatus) -> Refuse bad status
# expects: a listing that is not ACTIVE or HIDDEN, such as a draft, cannot change status (403) (SkippersListingFacade.java: changeStatus) -> Refuse draft and foreign
# expects: a missing or another owner's listing cannot change status (403) (SkippersListingFacade.java: changeStatus) -> Refuse draft and foreign
# expects: an owner deletes their listing, which is marked DELETED and leaves the list (SkippersListingRest.java: delete; SkippersListingFacade.java: delete) -> Delete listing
# expects: deleting a missing or another owner's listing answers 404 (SkippersListingRest.java: delete; SkippersListingFacade.java: delete) -> Delete listing
# known failure: Delete listing

owner=verify-skl-life-$$-own
other=verify-skl-life-$$-oth
drafter=verify-skl-life-$$-dra
base=/api/business/listings/skippers

live="" foreign=""
cleanup() {
  [[ -z "$live$foreign" ]] || search-product --delete $live $foreign || true
  db "update skp_product set status = 'DELETED' where user_fk in (select id from skp_user where email like 'verify-skl-life-$$-%')" > /dev/null || true
}

account "$owner" business > /dev/null
account "$other" business > /dev/null
account "$drafter" business > /dev/null
live=$(search-product skipper "$owner")
foreign=$(search-product skipper "$other")
draft=$(api --as "$drafter" POST $base | jq -er .id)

step "Hide and show" "The owner hides the active listing, then shows it again; the status read and the stored row follow each change."
api --as "$owner" --json '{"status":"HIDDEN"}' PUT $base/"$live"/status > /dev/null
test "$(api --as "$owner" GET $base/"$live"/status)" = '"HIDDEN"'
test "$(db "select status from skp_product where id = $live")" = HIDDEN
api --as "$owner" --json '{"status":"ACTIVE"}' PUT $base/"$live"/status > /dev/null
test "$(api --as "$owner" GET $base/"$live"/status)" = '"ACTIVE"'
test "$(db "select status from skp_product where id = $live")" = ACTIVE

step "Refuse bad status" "A status the owner may not set (PENDING, DRAFT, DELETED, an unknown word), a number, or a body with no status gets 400 and the status stays."
for body in '{"status":"PENDING"}' '{"status":"DRAFT"}' '{"status":"DELETED"}' '{"status":"NOPE"}' '{"status":1}' '{}'; do
  api --as "$owner" --expect 400 --json "$body" PUT $base/"$live"/status > /dev/null
done
test "$(db "select status from skp_product where id = $live")" = ACTIVE

step "Refuse draft and foreign" "A draft, another owner's listing and a missing id all get 403 when asked to hide them, and nothing changes."
api --as "$drafter" --expect 403 --json '{"status":"HIDDEN"}' PUT $base/"$draft"/status > /dev/null
api --as "$owner" --expect 403 --json '{"status":"HIDDEN"}' PUT $base/"$foreign"/status > /dev/null
api --as "$owner" --expect 403 --json '{"status":"HIDDEN"}' PUT $base/999999999/status > /dev/null
test "$(db "select status from skp_product where id = $draft")" = DRAFT
test "$(db "select status from skp_product where id = $foreign")" = ACTIVE

step "Delete listing" "The owner deletes the listing: the row is marked DELETED and the list no longer has it; deleting another owner's or a missing listing answers 404."
api --as "$owner" DELETE $base/"$live" > /dev/null
test "$(db "select status from skp_product where id = $live")" = DELETED
api --as "$owner" GET $base | jq -e --argjson id "$live" '([.content[].id] | index($id)) == null' > /dev/null
api --as "$owner" --expect 404 DELETE $base/"$foreign" > /dev/null
api --as "$owner" --expect 404 DELETE $base/999999999 > /dev/null
test "$(db "select status from skp_product where id = $foreign")" = ACTIVE
