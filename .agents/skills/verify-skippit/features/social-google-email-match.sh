# A visitor signs in with Google into an existing account only when the Google email is that account's confirmed email.
# touches: src/main/java/com/skippit/user/UserService.java src/main/java/com/skippit/user/UserRepository.java src/main/java/com/skippit/user/User.java src/main/java/com/skippit/security/rest/ConfirmRest.java src/main/java/com/skippit/user/PersonalSettingsRest.java src/main/java/com/skippit/security/service/AuthenticationService.java src/main/resources/db/migration/V8__user_confirmed_email.sql
# covers: POST /authentication/google/login
# expects: a Google login whose verified email is the confirmed email of a native account signs in that account and stores the Google id on it (AuthenticationService.java: findOrCreateSocialUser; UserService.java: findBySocial; ConfirmRest.java: put) -> Login by confirmed email
# expects: a Google login whose email belongs to a native account that was never confirmed registers a separate Google user and leaves the unconfirmed account alone (UserService.java: findBySocial) -> Skip an unconfirmed account
# expects: a Google login whose email a confirmed account set later in its settings, without confirming it, registers a separate Google user (UserService.java: findBySocial; PersonalSettingsRest.java: email) -> Skip a changed email
# expects: an unconfirmed user who changes their email in settings can no longer confirm with the link sent to the old address, so a Google login of the new address registers a separate Google user (PersonalSettingsRest.java: email; ConfirmRest.java: put; UserService.java: findBySocial) -> Skip an email changed before confirming
# expects: a Google login whose email is only another provider's email stored on an account registers a separate Google user (UserService.java: findBySocial) -> Skip a linked provider email
# shares: google-user: the one Google stub profile, whose id and email every Google login and link lands on

STUB_ID=100000000000000000001
STUB_EMAIL=google.user@example.test

drop_google_user() {
  db "update skp_user set google_id = null, google_email = null, status = 'DELETED', email = case when email is null then null else 'verify-social-google-email-match-gone-' || id || '@example.test' end where google_id = '$STUB_ID' or lower(email) = '$STUB_EMAIL'" > /dev/null
}
cleanup() {
  drop_google_user
  db "update skp_user set facebook_email = null where lower(facebook_email) = '$STUB_EMAIL' and email like 'verify-sgem-%'" > /dev/null
}
google_login_id() {
  api --json '{"authenticationCode":"verify-social-google-login-code"}' POST /authentication/google/login | tee "$EVIDENCE/$1.json" | jq -er .id_token.id
}
register_stub_email() {
  api --json "{\"email\":\"$STUB_EMAIL\",\"firstName\":\"Verify\",\"lastName\":\"social-google-login\",\"password\":\"Verify-pass-1\",\"passwordRepeat\":\"Verify-pass-1\",\"acceptTerms\":true,\"roles\":[\"role.user\"]}" POST /authentication/register > /dev/null
  db "select id from skp_user where lower(email) = '$STUB_EMAIL' and status <> 'DELETED'"
}
cleanup

step "Skip an unconfirmed account" "Someone registers the Google email with their own password and never confirms it; a Google login registers a separate Google user, and the unconfirmed account gets no Google id."
drop_google_user
squatter_id=$(register_stub_email)
test -n "$squatter_id"
test "$(db "select status from skp_user where id = $squatter_id")" = PENDING
google_id=$(google_login_id login-beside-unconfirmed)
row=$(db "select id, coalesce(google_id, '-'), coalesce(email, '-') from skp_user where id in ($squatter_id, $google_id) order by id")
printf 'unconfirmed account: %s\nGoogle login signed in user: %s\n%s\n' "$squatter_id" "$google_id" "$row" > "$EVIDENCE/unconfirmed-account.txt"
test "$google_id" != "$squatter_id"
test "$(db "select coalesce(google_id, '-') from skp_user where id = $squatter_id")" = -
test "$(db "select google_id from skp_user where id = $google_id")" = "$STUB_ID"
api --json "{\"grant_type\":\"password\",\"scope\":\"token idtoken\",\"username\":\"$STUB_EMAIL\",\"password\":\"Verify-pass-1\"}" POST /authentication/token | jq -e ".id_token.id == $squatter_id" > /dev/null

step "Skip a changed email" "A confirmed account changes its email to the Google email in its settings; a Google login registers a separate Google user and leaves that account without a Google id."
drop_google_user
renamed=verify-sgem-renamed-$$
renamed_id=$(account $renamed user)
api --as $renamed --json "{\"email\":\"$STUB_EMAIL\",\"password\":\"Verify-pass-1\"}" PUT /api/settings/personal/email > /dev/null
test "$(db "select email from skp_user where id = $renamed_id")" = "$STUB_EMAIL"
google_id=$(google_login_id login-beside-changed-email)
echo "changed-email account: $renamed_id, Google login signed in user: $google_id" > "$EVIDENCE/changed-email.txt"
test "$google_id" != "$renamed_id"
test "$(db "select coalesce(google_id, '-') from skp_user where id = $renamed_id")" = -

step "Skip an email changed before confirming" "An unconfirmed user changes their email to the Google email, then opens the confirmation link sent to the old address; the link answers 404, the account stays unconfirmed, and a Google login registers a separate Google user."
drop_google_user
early=verify-sgem-early-$$@example.test
registered=$(api --json "{\"email\":\"$early\",\"firstName\":\"Verify\",\"lastName\":\"social-google-login\",\"password\":\"Verify-pass-1\",\"passwordRepeat\":\"Verify-pass-1\",\"acceptTerms\":true,\"roles\":[\"role.user\"]}" POST /authentication/register)
early_id=$(db "select id from skp_user where email = '$early'")
old_token=$(db "select confirmation_token from skp_user where id = $early_id")
test -n "$old_token"
api --token "$(jq -er .access_token <<< "$registered")" --json "{\"email\":\"$STUB_EMAIL\",\"password\":\"Verify-pass-1\"}" PUT /api/settings/personal/email > /dev/null
api --expect 404 PUT "/authentication/confirm?token=$old_token" > "$EVIDENCE/confirm-after-change.json"
test "$(db "select status || '|' || coalesce(confirmed_email, '-') from skp_user where id = $early_id")" = "PENDING|-"
google_id=$(google_login_id login-beside-early-change)
echo "account that changed its email before confirming: $early_id, Google login signed in user: $google_id" > "$EVIDENCE/early-change.txt"
test "$google_id" != "$early_id"
test "$(db "select coalesce(google_id, '-') from skp_user where id = $early_id")" = -

step "Skip a linked provider email" "An account whose stored Facebook email is the Google email is not signed in by a Google login; a separate Google user is registered."
drop_google_user
linked=verify-sgem-linked-$$
linked_id=$(account $linked user)
db "update skp_user set facebook_email = '$STUB_EMAIL' where id = $linked_id" > /dev/null
google_id=$(google_login_id login-beside-linked-email)
echo "account with the Facebook email: $linked_id, Google login signed in user: $google_id" > "$EVIDENCE/linked-email.txt"
test "$google_id" != "$linked_id"
test "$(db "select coalesce(google_id, '-') from skp_user where id = $linked_id")" = -

step "Login by confirmed email" "A native account that confirmed the Google email is signed in by a Google login, and the Google id is stored on it."
drop_google_user
native_id=$(register_stub_email)
test -n "$native_id"
api PUT "/authentication/confirm?token=$(db "select confirmation_token from skp_user where id = $native_id")" > /dev/null
test "$(google_login_id third-login)" = "$native_id"
row=$(db "select google_id, google_email from skp_user where id = $native_id")
echo "$row" > "$EVIDENCE/native-row.txt"
test "$row" = "$STUB_ID|$STUB_EMAIL"
test "$(db "select count(*) from skp_user where google_id = '$STUB_ID'")" = 1
