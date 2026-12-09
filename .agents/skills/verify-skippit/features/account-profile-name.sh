# A signed-in user reads their personal settings and changes their first and last name, getting fresh tokens that carry the new name.
# touches: src/main/java/com/skippit/user/PersonalSettingsRest.java src/main/java/com/skippit/user/UserFacade.java src/main/java/com/skippit/user/UserService.java src/main/java/com/skippit/security/service/AuthenticationService.java
# covers: GET /api/settings/personal, PUT /api/settings/personal/name
# expects: a signed-in user reads their email, first and last name and the date the password last changed (PersonalSettingsRest.java: settings; UserService.java: findSettings) -> Read settings
# expects: a caller without a token is refused the settings and the rename (403, the app's Http403ForbiddenEntryPoint) -> Refuse anonymous
# expects: a first and a last name are stored and the settings read back with them (PersonalSettingsRest.java: name; UserFacade.java: updateName) -> Rename
# expects: a rename answers with a fresh token whose id token carries the new name, and the new token works (PersonalSettingsRest.java: name; AuthenticationService.java: generateJWTResponse) -> Rename
# expects: an empty or a one-letter name is refused with the field's error code (PersonalSettingsRest.java: name) -> Refuse bad names
# expects: names with only blanks are accepted but change nothing (UserFacade.java: updateName) -> Blank names change nothing
# expects: a missing name is refused (PersonalSettingsRest.java: name) -> Refuse bad names

cleanup() { account --delete verify-account-profile-name-user > /dev/null 2>&1 || true; }

account verify-account-profile-name-user user > /dev/null
user=verify-account-profile-name-user
db "update skp_user_details set first_name = 'Verify', last_name = 'verify-account-profile-name-user' where id = (select user_details_fk from skp_user where email = 'verify-account-profile-name-user@example.test')" > /dev/null

step "Read settings" "The user reads their settings: email, first name, last name and the password date are there."
settings=$(api --as $user GET /api/settings/personal)
echo "$settings" > "$EVIDENCE/settings-before.json"
jq -e '.email == "verify-account-profile-name-user@example.test" and .firstName == "Verify" and (.lastName | type) == "string" and (.passwordLastChanged | test("^[0-9]{4}-[0-9]{2}-[0-9]{2}$"))' <<< "$settings" > /dev/null

step "Refuse anonymous" "A caller without a token gets 403 for reading and renaming."
api --expect 403 GET /api/settings/personal > /dev/null
api --expect 403 --json '{"firstName":"Anon","lastName":"Anon"}' PUT /api/settings/personal/name > /dev/null

step "Refuse bad names" "Empty, one-letter and missing names are refused with 400 and error codes; the stored name stays."
empty=$(api --as $user --expect 400 --json '{"firstName":"","lastName":""}' PUT /api/settings/personal/name)
echo "$empty" > "$EVIDENCE/refused-empty.json"
jq -e '[.errors[].code] | (index("null") != null) and (index("min") != null)' <<< "$empty" > /dev/null
short=$(api --as $user --expect 400 --json '{"firstName":"A","lastName":"B"}' PUT /api/settings/personal/name)
jq -e '[.errors[].code] | all(. == "min") and length == 2' <<< "$short" > /dev/null
missing=$(api --as $user --expect 400 --json '{"firstName":"Zed"}' PUT /api/settings/personal/name)
jq -e '[.errors[].code] | index("null") != null' <<< "$missing" > /dev/null
test "$(db "select d.first_name from skp_user u join skp_user_details d on d.id = u.user_details_fk where u.email = 'verify-account-profile-name-user@example.test'")" = "Verify"

step "Rename" "The user saves a new first and last name; the answer carries a token whose id token shows the new name, the settings and the stored row show it, and the new token works."
renamed=$(api --as $user --json '{"firstName":"Zephyrine","lastName":"Quillfeather"}' PUT /api/settings/personal/name)
echo "$renamed" | jq 'del(.access_token)' > "$EVIDENCE/rename-response.json"
jq -e '.token_type == "Bearer" and (.access_token | length) > 20 and .id_token.name == "Zephyrine Q."' <<< "$renamed" > /dev/null
newtoken=$(jq -er .access_token <<< "$renamed")
after=$(api --token "$newtoken" GET /api/settings/personal)
echo "$after" > "$EVIDENCE/settings-after.json"
jq -e '.firstName == "Zephyrine" and .lastName == "Quillfeather"' <<< "$after" > /dev/null
row=$(db "select d.first_name, d.last_name from skp_user u join skp_user_details d on d.id = u.user_details_fk where u.email = 'verify-account-profile-name-user@example.test'")
echo "$row" > "$EVIDENCE/row.txt"
test "$row" = "Zephyrine|Quillfeather"

step "Blank names change nothing" "Names made only of blanks are accepted and the stored names stay the same."
api --as $user --json '{"firstName":"   ","lastName":"   "}' PUT /api/settings/personal/name > /dev/null
kept=$(api --as $user GET /api/settings/personal)
echo "$kept" > "$EVIDENCE/settings-kept.json"
jq -e '.firstName == "Zephyrine" and .lastName == "Quillfeather"' <<< "$kept" > /dev/null
