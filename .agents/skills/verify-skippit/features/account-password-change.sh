# A signed-in user changes their password with their old one, and signs in with the new one.
# touches: src/main/java/com/skippit/user/PersonalSettingsRest.java src/main/java/com/skippit/user/ChangePasswordDto.java src/main/java/com/skippit/user/RefreshTokenService.java src/main/java/com/skippit/user/UserFacade.java
# covers: PUT /api/settings/personal/password
# expects: an anonymous caller is refused the password change (403, the app's Http403ForbiddenEntryPoint) -> Refuse anonymous
# expects: a missing old password is refused with error.passwd.null (PersonalSettingsRest.java: password) -> Refuse bad input
# expects: a missing new password is refused with error.passwd.null (PersonalSettingsRest.java: password) -> Refuse bad input
# expects: a new password under 8 characters is refused with error.passwd.length (PersonalSettingsRest.java: password) -> Refuse bad input
# expects: a missing repeated password is refused with error.passwd.repeat.null (PersonalSettingsRest.java: password) -> Refuse bad input
# expects: a repeated password under 8 characters is refused with error.passwd.repeat.length (PersonalSettingsRest.java: password) -> Refuse bad input
# expects: a refused change leaves the stored password unchanged (PersonalSettingsRest.java: password) -> Refuse bad input
# expects: a repeated password that differs from the new one is refused with 400 and nothing is saved (PersonalSettingsRest.java: password) -> Refuse mismatched repeat
# expects: a wrong old password is refused with 400 error.password.change.old.not.match and nothing is saved (PersonalSettingsRest.java: password) -> Refuse wrong old password
# expects: a correct old password saves the new password hash and today's password_last_changed (PersonalSettingsRest.java: password; UserFacade.java: changePassword) -> Change password
# expects: a change answers a fresh login: access token, id token and a new refresh cookie (PersonalSettingsRest.java: password; UserFacade.java: changePassword) -> Change password
# expects: a change ends the user's other sessions: their refresh tokens are deleted and refused, and only the change's new refresh cookie remains (UserFacade.java: changePassword; RefreshTokenService.java: deleteByUserId) -> End other sessions
# expects: after a change the new password signs in and the old one is refused (PersonalSettingsRest.java: password) -> Sign in with new password

P=verify-account-password-change
user=$P-u$RANDOM
wrong_user=$P-w$RANDOM
cleanup() {
  db "delete from skp_refresh_token where user_fk in (select id from skp_user where email in ('$user@example.test', '$wrong_user@example.test')); delete from skp_user_role_assoc where user_fk in (select id from skp_user where email in ('$user@example.test', '$wrong_user@example.test')); with u as (delete from skp_user where email in ('$user@example.test', '$wrong_user@example.test') returning user_details_fk) delete from skp_user_details where id in (select user_details_fk from u)" > /dev/null
}

old=$(account --password)
new='Verify-new-pass-2'
account "$user" user > /dev/null
account "$wrong_user" user > /dev/null
email=$user@example.test
body() { jq -nc --arg o "$1" --arg n "$2" --arg r "$3" '{passwordOld: $o, passwordNew: $n, passwordRepeat: $r}'; }
token_status() {
  curl -s -o /dev/null -w '%{http_code}' -X POST -H "Origin: $VERIFY_ORIGIN" -H 'X-Skippit-Request: 1' -H 'Content-Type: application/json' \
    --data-binary "{\"grant_type\":\"password\",\"scope\":\"token\",\"username\":\"$1\",\"password\":\"$2\"}" "$SKIPPIT_API_URL/authentication/token"
}
cookie_of() { grep -i '^set-cookie: refresh_token=' "$1" | tr -d '\r' | sed -E 's/^[^=]*=([^;]*).*/\1/'; }
refresh_body='{"grant_type":"refresh_token","scope":"token"}'

step "Refuse anonymous" "A caller without a token gets 403 for the password change."
api --expect 403 --json "$(body "$old" "$new" "$new")" PUT /api/settings/personal/password > /dev/null

step "Refuse bad input" "Each missing or too short field is refused with 400 and its error code, and the stored hash stays the same."
hash_before=$(db "select password from skp_user where email = '$email'")
expect_error() {
  out=$(api --as "$user" --expect 400 --json "$1" PUT /api/settings/personal/password)
  echo "$out" >> "$EVIDENCE/validation.json"
  jq -e --arg code "$2" '[.errors[].code] | index($code) != null' <<< "$out" > /dev/null
}
expect_error "$(jq -nc --arg n "$new" '{passwordNew: $n, passwordRepeat: $n}')" error.passwd.null
expect_error "$(jq -nc --arg o "$old" --arg n "$new" '{passwordOld: $o, passwordRepeat: $n}')" error.passwd.null
expect_error "$(body "$old" short short)" error.passwd.length
expect_error "$(jq -nc --arg o "$old" --arg n "$new" '{passwordOld: $o, passwordNew: $n}')" error.passwd.repeat.null
expect_error "$(body "$old" "$new" short)" error.passwd.repeat.length
test "$(db "select password from skp_user where email = '$email'")" = "$hash_before"

step "Refuse mismatched repeat" "A repeated password that differs from the new one is refused with 400 and the stored hash stays the same."
api --as "$user" --expect 400 --json "$(body "$old" "$new" Verify-other-pass-3)" PUT /api/settings/personal/password > "$EVIDENCE/mismatched-repeat.json"
test "$(db "select password from skp_user where email = '$email'")" = "$hash_before"

step "Change password" "With the correct old password, the change answers a login and stores a new hash and today's date."
api --json "{\"grant_type\":\"password\",\"scope\":\"token\",\"username\":\"$email\",\"password\":\"$old\"}" POST /authentication/token -D "$EVIDENCE/other-session.h" > /dev/null
other_cookie=$(cookie_of "$EVIDENCE/other-session.h")
test -n "$other_cookie"
curl -s -D "$EVIDENCE/change-headers.txt" -o "$EVIDENCE/change-body.json" -X PUT -H "Origin: $VERIFY_ORIGIN" -H 'X-Skippit-Request: 1' -H 'Content-Type: application/json' \
  -H "Authorization: Bearer $(signin "$user")" --data-binary "$(body "$old" "$new" "$new")" "$SKIPPIT_API_URL/api/settings/personal/password"
head -1 "$EVIDENCE/change-headers.txt" | grep -q ' 200'
grep -qi '^set-cookie: refresh_token=' "$EVIDENCE/change-headers.txt"
jq -e '.token_type == "Bearer" and (.access_token | length) > 20 and .id_token.id != null' "$EVIDENCE/change-body.json" > /dev/null
test "$(db "select password <> '$hash_before' and password_last_changed = (now() at time zone 'utc')::date from skp_user where email = '$email'")" = t

step "End other sessions" "The other session's refresh token is gone and refused with 404, and the change's new refresh cookie is the user's only one and refreshes."
new_cookie=$(cookie_of "$EVIDENCE/change-headers.txt")
test "$(db "select string_agg(t.token, ',') from skp_refresh_token t join skp_user u on u.id = t.user_fk where u.email = '$email'")" = "$new_cookie"
api --expect 404 --json "$refresh_body" POST /authentication/refresh -b "refresh_token=$other_cookie" | tee "$EVIDENCE/other-session-refresh.json" | jq -e '.error == "REFRESH_TOKEN_NOT_FOUND"' > /dev/null
api --json "$refresh_body" POST /authentication/refresh -b "refresh_token=$new_cookie" | jq -e '(.access_token | length) > 20' > /dev/null

step "Sign in with new password" "The new password signs in (200) and the old one is refused."
test "$(token_status "$email" "$new")" = 200
code=$(token_status "$email" "$old")
echo "old password sign-in: $code" > "$EVIDENCE/old-password-signin.txt"
test "$code" != 200

step "Refuse wrong old password" "A wrong old password is refused with 400 error.password.change.old.not.match and the stored hash stays the same."
wrong=$wrong_user@example.test
wrong_hash=$(db "select password from skp_user where email = '$wrong'")
status=$(curl -s -o "$EVIDENCE/wrong-old.json" -w '%{http_code}' -X PUT -H "Origin: $VERIFY_ORIGIN" -H 'X-Skippit-Request: 1' -H 'Content-Type: application/json' \
  -H "Authorization: Bearer $(signin "$wrong_user")" --data-binary "$(body Wrong-old-pass-9 "$new" "$new")" "$SKIPPIT_API_URL/api/settings/personal/password")
test "$status" = 400
jq -e '.errors[0].code == "error.password.change.old.not.match" or .error == "error.password.change.old.not.match" or (tostring | contains("error.password.change.old.not.match"))' "$EVIDENCE/wrong-old.json" > /dev/null
test "$(db "select password from skp_user where email = '$wrong'")" = "$wrong_hash"
