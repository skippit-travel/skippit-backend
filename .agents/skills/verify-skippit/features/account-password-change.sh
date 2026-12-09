# A signed-in user changes their password with their old one, and signs in with the new one.
# touches: src/main/java/com/skippit/user/PersonalSettingsRest.java src/main/java/com/skippit/user/ChangePasswordDto.java
# covers: PUT /api/settings/personal/password
# expects: an anonymous caller is refused the password change (403, the app's Http403ForbiddenEntryPoint) -> Refuse anonymous
# expects: a missing old password is refused with error.passwd.null (PersonalSettingsRest.java: password) -> Refuse bad input
# expects: a missing new password is refused with error.passwd.null (PersonalSettingsRest.java: password) -> Refuse bad input
# expects: a new password under 8 characters is refused with error.passwd.length (PersonalSettingsRest.java: password) -> Refuse bad input
# expects: a missing repeated password is refused with error.passwd.repeat.null (PersonalSettingsRest.java: password) -> Refuse bad input
# expects: a repeated password under 8 characters is refused with error.passwd.repeat.length (PersonalSettingsRest.java: password) -> Refuse bad input
# expects: a refused change leaves the stored password unchanged (PersonalSettingsRest.java: password) -> Refuse bad input
# expects: a wrong old password is refused with 400 error.password.change.old.not.match and nothing is saved (PersonalSettingsRest.java: password) -> Refuse wrong old password
# expects: a correct old password saves the new password hash and today's password_last_changed (PersonalSettingsRest.java: password) -> Change password
# expects: a change answers a fresh login: access token, id token and a new refresh cookie (PersonalSettingsRest.java: password) -> Change password
# expects: after a change the new password signs in and the old one is refused (PersonalSettingsRest.java: password) -> Sign in with new password
# known failure: Refuse wrong old password

cleanup() {
  account --delete verify-account-password-change-user > /dev/null 2>&1 || true
  account --delete verify-account-password-change-wrong > /dev/null 2>&1 || true
}

old=$(account --password)
new='Verify-new-pass-2'
account verify-account-password-change-user user > /dev/null
account verify-account-password-change-wrong user > /dev/null
email=verify-account-password-change-user@example.test
body() { jq -nc --arg o "$1" --arg n "$2" --arg r "$3" '{passwordOld: $o, passwordNew: $n, passwordRepeat: $r}'; }
token_status() {
  curl -s -o /dev/null -w '%{http_code}' -X POST -H "Origin: $VERIFY_ORIGIN" -H 'X-Skippit-Request: 1' -H 'Content-Type: application/json' \
    --data-binary "{\"grant_type\":\"password\",\"scope\":\"token\",\"username\":\"$1\",\"password\":\"$2\"}" "$SKIPPIT_API_URL/authentication/token"
}

step "Refuse anonymous" "A caller without a token gets 403 for the password change."
api --expect 403 --json "$(body "$old" "$new" "$new")" PUT /api/settings/personal/password > /dev/null

step "Refuse bad input" "Each missing or too short field is refused with 400 and its error code, and the stored hash stays the same."
hash_before=$(db "select password from skp_user where email = '$email'")
expect_error() {
  out=$(api --as verify-account-password-change-user --expect 400 --json "$1" PUT /api/settings/personal/password)
  echo "$out" >> "$EVIDENCE/validation.json"
  jq -e --arg code "$2" '[.errors[].code] | index($code) != null' <<< "$out" > /dev/null
}
expect_error "$(jq -nc --arg n "$new" '{passwordNew: $n, passwordRepeat: $n}')" error.passwd.null
expect_error "$(jq -nc --arg o "$old" --arg n "$new" '{passwordOld: $o, passwordRepeat: $n}')" error.passwd.null
expect_error "$(body "$old" short short)" error.passwd.length
expect_error "$(jq -nc --arg o "$old" --arg n "$new" '{passwordOld: $o, passwordNew: $n}')" error.passwd.repeat.null
expect_error "$(body "$old" "$new" short)" error.passwd.repeat.length
test "$(db "select password from skp_user where email = '$email'")" = "$hash_before"

step "Change password" "With the correct old password, the change answers a login and stores a new hash and today's date."
curl -s -D "$EVIDENCE/change-headers.txt" -o "$EVIDENCE/change-body.json" -X PUT -H "Origin: $VERIFY_ORIGIN" -H 'X-Skippit-Request: 1' -H 'Content-Type: application/json' \
  -H "Authorization: Bearer $(signin verify-account-password-change-user)" --data-binary "$(body "$old" "$new" "$new")" "$SKIPPIT_API_URL/api/settings/personal/password"
head -1 "$EVIDENCE/change-headers.txt" | grep -q ' 200'
grep -qi '^set-cookie: refresh_token=' "$EVIDENCE/change-headers.txt"
jq -e '.token_type == "Bearer" and (.access_token | length) > 20 and .id_token.id != null' "$EVIDENCE/change-body.json" > /dev/null
test "$(db "select password <> '$hash_before' and password_last_changed = (now() at time zone 'utc')::date from skp_user where email = '$email'")" = t

step "Sign in with new password" "The new password signs in (200) and the old one is refused."
test "$(token_status "$email" "$new")" = 200
code=$(token_status "$email" "$old")
echo "old password sign-in: $code" > "$EVIDENCE/old-password-signin.txt"
test "$code" != 200

step "Refuse wrong old password" "A wrong old password is refused with 400 error.password.change.old.not.match and the stored hash stays the same."
wrong=verify-account-password-change-wrong@example.test
wrong_hash=$(db "select password from skp_user where email = '$wrong'")
status=$(curl -s -o "$EVIDENCE/wrong-old.json" -w '%{http_code}' -X PUT -H "Origin: $VERIFY_ORIGIN" -H 'X-Skippit-Request: 1' -H 'Content-Type: application/json' \
  -H "Authorization: Bearer $(signin verify-account-password-change-wrong)" --data-binary "$(body Wrong-old-pass-9 "$new" "$new")" "$SKIPPIT_API_URL/api/settings/personal/password")
test "$status" = 400
jq -e '.errors[0].code == "error.password.change.old.not.match" or .error == "error.password.change.old.not.match" or (tostring | contains("error.password.change.old.not.match"))' "$EVIDENCE/wrong-old.json" > /dev/null
test "$(db "select password from skp_user where email = '$wrong'")" = "$wrong_hash"
