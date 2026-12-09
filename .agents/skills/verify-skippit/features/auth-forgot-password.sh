# A user who forgot the password asks for a reset link by email, sets a new password with it, and old sessions end.
# touches: src/main/java/com/skippit/security/rest/ForgotPasswordRest.java src/main/java/com/skippit/user/UserService.java src/main/java/com/skippit/email/EmailFacade.java
# covers: POST /authentication/forgot, PUT /authentication/forgot
# expects: asking for a reset stores a token valid for one hour and mails a link to the frontend's change page with the token (ForgotPasswordRest.java: forgotPassword; EmailFacade.java: sendForgotPassword) -> Ask for reset
# expects: asking for an unknown email answers 200 and sends nothing (ForgotPasswordRest.java: forgotPassword) -> Unknown email
# expects: a change request without a token is refused with 400 (ForgotPasswordRest.java: forgotPasswordChange) -> Refuse bad change
# expects: an unknown token is refused with 404 (ForgotPasswordRest.java: forgotPasswordChange; UserService.java: findByForgotPasswordToken) -> Refuse bad change
# expects: an expired token is refused with 404 (ForgotPasswordRest.java: forgotPasswordChange) -> Refuse bad change
# expects: a new password that is too short is refused with 400 and its codes (ForgotPasswordRest.java: forgotPasswordChange) -> Refuse bad change
# expects: a new password that differs from the repeat is refused with 400 and the token stays valid (ForgotPasswordRest.java: forgotPasswordChange) -> Refuse bad change
# expects: a valid change sets the new password, clears the token and its expiry, ends the user's refresh tokens and mails Password changed (ForgotPasswordRest.java: forgotPasswordChange; EmailFacade.java: sendPasswordChanged) -> Change password
# expects: after the change the old password no longer signs in, the new one does, and the token cannot be used again (ForgotPasswordRest.java: forgotPasswordChange) -> Change password

P=verify-auth-forgot-password
user=$P-u$RANDOM
cleanup() {
  db "delete from skp_refresh_token where user_fk in (select id from skp_user where email like '$user@%'); delete from skp_user_role_assoc where user_fk in (select id from skp_user where email like '$user@%'); with u as (delete from skp_user where email like '$user@%' returning user_details_fk) delete from skp_user_details where id in (select user_details_fk from u)" > /dev/null
}

id=$(account "$user" user)
email=$user@example.test
mine() { db "select forgot_password_token is not null, forgot_password_token_expires_at is not null from skp_user where id = $id"; }
forgot() { api --expect 200 --json "$1" POST /authentication/forgot > /dev/null; }
change() { api --expect "$1" --json "$2" PUT /authentication/forgot; }
login() { api --expect "$1" --json "{\"grant_type\":\"password\",\"scope\":\"token\",\"username\":\"$email\",\"password\":\"$2\"}" POST /authentication/token; }

step "Ask for reset" "Posting the account's email answers 200, stores a token expiring in about an hour, and mails a reset link to the frontend's change page."
forgot "$email"
row=$(db "select forgot_password_token, round(extract(epoch from forgot_password_token_expires_at - now()) / 60) from skp_user where id = $id")
echo "$row" > "$EVIDENCE/forgot-row.txt"
token=${row%%|*}
test -n "$token"
minutes=${row##*|}
test "$minutes" -ge 58 -a "$minutes" -le 60
mail "$email" 'Forgot Password' > "$EVIDENCE/forgot-mail.json"
jq -e '.Text | startswith("Dear Verify,")' "$EVIDENCE/forgot-mail.json" > /dev/null
jq -e --arg t "$token" '.Text | test("http://localhost:[0-9]+/auth/forgot/change\\?token=" + $t)' "$EVIDENCE/forgot-mail.json" > /dev/null

step "Unknown email" "Asking for a reset for an email nobody owns answers 200 and sends no mail."
unknown=$P-nobody@example.test
forgot "$unknown"
forgot "$email"
wait_for 20 test "$(curl -sS --max-time 10 -G "$SKIPPIT_MAIL_UI_URL/api/v1/search" --data-urlencode "query=to:\"$email\" subject:\"Forgot Password\"" | jq .messages_count)" = 2
test "$(curl -sS --max-time 10 -G "$SKIPPIT_MAIL_UI_URL/api/v1/search" --data-urlencode "query=to:\"$unknown\"" | jq .messages_count)" = 0

token=$(db "select forgot_password_token from skp_user where id = $id")

step "Refuse bad change" "A change without token, with an unknown or expired token, with a short password or a wrong repeat is refused and the real token stays valid."
change 400 '{"passwordNew":"Newpass-123","passwordRepeat":"Newpass-123"}' > /dev/null
change 404 '{"token":"verify-auth-forgot-password-none","passwordNew":"Newpass-123","passwordRepeat":"Newpass-123"}' > /dev/null
change 400 "{\"token\":\"$token\",\"passwordNew\":\"abc\",\"passwordRepeat\":\"abc\"}" > "$EVIDENCE/short.json"
for code in error.passwd.length error.passwd.repeat.length; do
  jq -e --arg c "$code" '[.errors[].code] | index($c) != null' "$EVIDENCE/short.json" > /dev/null
done
change 400 "{\"token\":\"$token\",\"passwordNew\":\"Newpass-123\",\"passwordRepeat\":\"Newpass-124\"}" > /dev/null
db "update skp_user set forgot_password_token_expires_at = now() - interval '1 minute' where id = $id" > /dev/null
change 404 "{\"token\":\"$token\",\"passwordNew\":\"Newpass-123\",\"passwordRepeat\":\"Newpass-123\"}" > /dev/null
db "update skp_user set forgot_password_token_expires_at = now() + interval '1 hour' where id = $id" > /dev/null
login 403 Newpass-123 > /dev/null
test "$(mine)" = 't|t'

step "Change password" "A valid change answers 200, clears the token, ends refresh tokens and mails Password changed; the new password signs in, the old one and the token no longer work."
test "$(db "select count(*) from skp_refresh_token where user_fk = $id")" -ge 1
change 200 "{\"token\":\"$token\",\"passwordNew\":\"Newpass-123\",\"passwordRepeat\":\"Newpass-123\"}" > /dev/null
test "$(db "select (forgot_password_token is null) || '|' || (forgot_password_token_expires_at is null) from skp_user where id = $id")" = 'true|true'
test "$(db "select count(*) from skp_refresh_token where user_fk = $id")" = 0
mail "$email" 'Password changed' > "$EVIDENCE/changed-mail.json"
jq -e '.Text | test("successfully changed")' "$EVIDENCE/changed-mail.json" > /dev/null
login 403 Verify-pass-1 > /dev/null
login 200 Newpass-123 | jq -e '.token_type == "Bearer"' > /dev/null
change 404 "{\"token\":\"$token\",\"passwordNew\":\"Another-pass-1\",\"passwordRepeat\":\"Another-pass-1\"}" > /dev/null
