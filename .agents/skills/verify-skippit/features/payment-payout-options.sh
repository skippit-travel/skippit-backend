# A signed-in user lists, adds and removes their own bank-account payout options.
# touches: src/main/java/com/skippit/payment/PayoutOptionRest.java src/main/java/com/skippit/payment/PayoutOptionService.java src/main/java/com/skippit/payment/PayoutOptionDto.java src/main/java/com/skippit/payment/TransformPayoutOption.java src/main/java/com/skippit/payment/PayoutOption.java src/main/java/com/skippit/payment/PayoutOptionResponse.java src/main/java/com/skippit/payment/PayoutOptionRepository.java src/main/java/com/skippit/security/model/AuthUser.java src/main/java/com/skippit/security/utils/CurrentUser.java
# covers: GET /api/settings/payouts, POST /api/settings/payouts, DELETE /api/settings/payouts/{id}
# expects: a new account has no payout options, and an anonymous caller is refused (403) (PayoutOptionRest.java: get; PayoutOptionService.java: findAllByUserId) -> List empty, Refuse anonymous
# expects: a user adds a bank account and gets 201 with the stored fields, surrounding spaces stripped (PayoutOptionRest.java: post; PayoutOptionService.java: createPayout; TransformPayoutOption.java: fromDto) -> Add payout option
# expects: the stored option belongs to the caller whose token made the request, and another user does not see it (AuthUser.java: AuthUser; CurrentUser.java: CurrentUser; PayoutOptionService.java: findAllByUserId) -> Add payout option, Other user
# expects: a missing type is refused (400) (PayoutOptionDto.java: PayoutOptionDto) -> Refuse invalid
# expects: an unknown payout type is refused (400) (PayoutOptionDto.java: PayoutOptionDto) -> Refuse invalid
# expects: an empty holder name is refused (400) (PayoutOptionDto.java: PayoutOptionDto) -> Refuse invalid
# expects: an empty bank name is refused (400) (PayoutOptionDto.java: PayoutOptionDto) -> Refuse invalid
# expects: an empty swift code is refused (400) (PayoutOptionDto.java: PayoutOptionDto) -> Refuse invalid
# expects: an empty IBAN is refused (400) (PayoutOptionDto.java: PayoutOptionDto) -> Refuse invalid
# expects: an invalid IBAN is refused (400, "IBAN is not valid") (PayoutOptionDto.java: PayoutOptionDto) -> Refuse invalid
# expects: a user deletes their own option; it leaves the list and the row is soft-deleted (PayoutOptionRest.java: delete; PayoutOptionService.java: deleteForUser, findAllByUserId) -> Delete own
# expects: deleting an option of another user or an unknown id answers 404 and keeps the option (PayoutOptionService.java: deleteForUser) -> Delete refused
# expects: deleting an option that was already deleted answers 200 again, since the lookup ignores the status (PayoutOptionService.java: deleteForUser) -> Delete own
# expects: an anonymous caller cannot add or delete an option (403) (PayoutOptionRest.java: post, delete) -> Refuse anonymous

cleanup() { db "delete from skp_payout_option where user_fk in (select id from skp_user where email like 'verify-payment-payout-options-%')" > /dev/null || true; }

cleanup
owner=verify-payment-payout-options-owner
other=verify-payment-payout-options-other
owner_id=$(account $owner user)
account $other user > /dev/null
iban=GR1601101250000000012300695

step "List empty" "A new account lists its payout options and gets an empty list."
test "$(api --as $owner GET /api/settings/payouts)" = "[]"

step "Refuse anonymous" "A caller without a token gets 403 for list, add and delete."
api --expect 403 GET /api/settings/payouts > /dev/null
api --expect 403 --json "{\"type\":\"BANK_ACCOUNT\",\"holderName\":\"A\",\"bankName\":\"B\",\"swift\":\"S\",\"iban\":\"$iban\"}" POST /api/settings/payouts > /dev/null
api --expect 403 DELETE /api/settings/payouts/1 > /dev/null

step "Add payout option" "The owner adds a bank account with padded fields; 201 returns the stripped values, the list and the row show them."
body=$(jq -nc --arg iban "  $iban " '{type: "BANK_ACCOUNT", holderName: "  Verify Holder ", bankName: " Verify Bank  ", swift: " VRFYGRAA ", iban: $iban}')
created=$(api --as $owner --expect 201 --json "$body" POST /api/settings/payouts)
echo "$created" > "$EVIDENCE/payout-created.json"
jq -e --arg iban "$iban" '.id != null and .type == "BANK_ACCOUNT" and .holderName == "Verify Holder" and .bankName == "Verify Bank" and .swift == "VRFYGRAA" and .iban == $iban' <<< "$created" > /dev/null
payout_id=$(jq -r .id <<< "$created")
listed=$(api --as $owner GET /api/settings/payouts)
echo "$listed" > "$EVIDENCE/payout-list.json"
jq -e --argjson id "$payout_id" 'length == 1 and .[0].id == $id and .[0].holderName == "Verify Holder" and .[0].bankName == "Verify Bank" and .[0].swift == "VRFYGRAA"' <<< "$listed" > /dev/null
row=$(db "select type, holder_name, bank_name, swift, iban, user_fk from skp_payout_option where id = $payout_id")
echo "$row" > "$EVIDENCE/payout-row.txt"
test "$row" = "BANK_ACCOUNT|Verify Holder|Verify Bank|VRFYGRAA|$iban|$owner_id"

step "Other user" "A second account lists its options and does not see the owner's."
test "$(api --as $other GET /api/settings/payouts)" = "[]"

step "Refuse invalid" "Each invalid body gets 400; the IBAN check names its message; nothing is stored."
valid=$(jq -nc --arg iban "$iban" '{type: "BANK_ACCOUNT", holderName: "H", bankName: "B", swift: "S", iban: $iban}')
for change in 'del(.type)' '.type = "CARD"' '.holderName = ""' '.bankName = ""' '.swift = ""' '.iban = ""'; do
  api --as $owner --expect 400 --json "$(jq -c "$change" <<< "$valid")" POST /api/settings/payouts > /dev/null
done
invalid=$(api --as $owner --expect 400 --json "$(jq -c '.iban = "GR00-not-an-iban"' <<< "$valid")" POST /api/settings/payouts)
echo "$invalid" > "$EVIDENCE/payout-invalid-iban.json"
jq -e 'any(.errors[]; .code == "IBAN is not valid")' <<< "$invalid" > /dev/null
test "$(db "select count(*) from skp_payout_option where user_fk = $owner_id")" = 1

step "Delete refused" "Another user, and an unknown id, get 404 when deleting the owner's option; the option stays listed."
api --as $other --expect 404 DELETE /api/settings/payouts/$payout_id > /dev/null
api --as $owner --expect 404 DELETE /api/settings/payouts/999999999 > /dev/null
jq -e --argjson id "$payout_id" 'length == 1 and .[0].id == $id' <<< "$(api --as $owner GET /api/settings/payouts)" > /dev/null

step "Delete own" "The owner deletes the option; the list is empty, the row is kept with another status, a second delete answers 200 again."
before_status=$(db "select status from skp_payout_option where id = $payout_id")
second=$(api --as $owner --json "$valid" --expect 201 POST /api/settings/payouts | jq -r .id)
api --as $owner DELETE /api/settings/payouts/$payout_id > /dev/null
listed=$(api --as $owner GET /api/settings/payouts)
echo "$listed" > "$EVIDENCE/payout-list-after-delete.json"
jq -e --argjson id "$second" 'length == 1 and .[0].id == $id' <<< "$listed" > /dev/null
after_status=$(db "select status from skp_payout_option where id = $payout_id")
echo "$before_status -> $after_status" > "$EVIDENCE/payout-status.txt"
test -n "$after_status" -a "$after_status" != "$before_status"
api --as $owner DELETE /api/settings/payouts/$payout_id > /dev/null
