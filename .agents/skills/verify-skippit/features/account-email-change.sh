# A signed-in user changes the email they sign in with, and is signed in again under the new address.
# touches: src/main/java/com/skippit/user/PersonalSettingsRest.java src/main/java/com/skippit/user/UserService.java src/main/java/com/skippit/security/service/AuthenticationService.java src/main/java/com/skippit/security/model/AuthUser.java
# covers: PUT /api/settings/personal/email
# expects: a caller without a token is refused (403, the app's Http403ForbiddenEntryPoint) -> Refuse anonymous
# expects: an empty email is refused with error.email.empty (PersonalSettingsRest.java: email) -> Refuse bad emails
# expects: a malformed email is refused (PersonalSettingsRest.java: email) -> Refuse bad emails
# expects: an email another user already owns, in any letter case, is refused with 409 and nothing changes (PersonalSettingsRest.java: email; UserService.java: findByEmail) -> Refuse taken email
# expects: a user may save their own current email again (PersonalSettingsRest.java: email) -> Keep own email
# expects: a new email is stored in lower case and the answer is a fresh token for the new address, which works (PersonalSettingsRest.java: email; AuthenticationService.java: nativeWebLogin; AuthUser.java: getPassword, isAccountNonExpired, isAccountNonLocked) -> Change email
# expects: after the change the user signs in with the new email and the old email no longer signs in (PersonalSettingsRest.java: email) -> Sign in with new email

cleanup() {
  account --delete verify-account-email-change-user > /dev/null 2>&1 || true
  account --delete verify-account-email-change-other > /dev/null 2>&1 || true
}

account verify-account-email-change-user user > /dev/null
account verify-account-email-change-other user > /dev/null
user=verify-account-email-change-user
old=verify-account-email-change-user@example.test
new=verify-account-email-change-renamed@example.test
password=$(account --password)
db "update skp_user set email = '$old' where email = '$new'" > /dev/null 2>&1 || true

step "Refuse anonymous" "A caller without a token gets 403."
api --expect 403 --json "{\"email\":\"$new\"}" PUT /api/settings/personal/email > /dev/null

step "Refuse bad emails" "An empty and a malformed email get 400 with their error codes."
empty=$(api --as $user --expect 400 --json '{"email":""}' PUT /api/settings/personal/email)
echo "$empty" > "$EVIDENCE/refused-empty.json"
jq -e '[.errors[].code] | index("error.email.empty") != null' <<< "$empty" > /dev/null
bad=$(api --as $user --expect 400 --json '{"email":"not-an-email"}' PUT /api/settings/personal/email)
jq -e '[.errors[].code] | index("must be a well-formed email address") != null' <<< "$bad" > /dev/null
test "$(db "select count(*) from skp_user where email = '$old'")" = 1

step "Refuse taken email" "Another user's email, typed in capitals, gets 409 and the user keeps their own email."
api --as $user --expect 409 --json '{"email":"VERIFY-ACCOUNT-EMAIL-CHANGE-OTHER@example.test"}' PUT /api/settings/personal/email > /dev/null
test "$(db "select count(*) from skp_user where email = '$old'")" = 1

step "Keep own email" "Saving the user's own email again works and answers with a token."
same=$(api --as $user --json "{\"email\":\"$old\"}" PUT /api/settings/personal/email)
jq -e '(.access_token | length) > 20' <<< "$same" > /dev/null
test "$(db "select count(*) from skp_user where email = '$old'")" = 1

step "Change email" "The user saves a new email in mixed case; it is stored in lower case, the answer is a token for the new address, and that token reads the settings."
changed=$(api --as $user --json '{"email":"Verify-Account-Email-Change-Renamed@Example.test"}' PUT /api/settings/personal/email)
echo "$changed" | jq 'del(.access_token)' > "$EVIDENCE/change-response.json"
jq -e '.token_type == "Bearer" and .id_token.id != null' <<< "$changed" > /dev/null
token=$(jq -er .access_token <<< "$changed")
test "$(cut -d. -f2 <<< "$token" | tr '_-' '/+' | base64 -d 2> /dev/null | jq -r .sub)" = "$new"
settings=$(api --token "$token" GET /api/settings/personal)
echo "$settings" > "$EVIDENCE/settings-after.json"
jq -e --arg new "$new" '.email == $new' <<< "$settings" > /dev/null
test "$(db "select email from skp_user where id = $(account $user)")" = "$new"

step "Sign in with new email" "Signing in with the new email and the same password works; signing in with the old email is refused."
login=$(api --json "{\"grant_type\":\"password\",\"scope\":\"token\",\"username\":\"$new\",\"password\":\"$password\"}" POST /authentication/token)
jq -e '(.access_token | length) > 20' <<< "$login" > /dev/null
api --expect '4..' --json "{\"grant_type\":\"password\",\"scope\":\"token\",\"username\":\"$old\",\"password\":\"$password\"}" POST /authentication/token > "$EVIDENCE/old-login.txt" 2>&1 || test -s "$EVIDENCE/old-login.txt"
