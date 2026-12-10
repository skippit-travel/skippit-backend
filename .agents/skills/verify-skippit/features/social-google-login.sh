# A visitor starts a Google sign-in from the consent URL and signs in, or is registered, with the Google profile.
# touches: src/main/java/com/skippit/security/model/AuthUser.java src/main/java/com/skippit/user/RegisterService.java src/main/java/com/skippit/user/UserService.java src/main/resources/db/migration/V7__unique_social_ids.sql src/main/java/com/skippit/security/rest/GoogleRest.java src/main/java/com/skippit/security/service/SocialAuthService.java src/main/java/com/skippit/security/service/AuthenticationService.java
# touches: src/main/java/com/skippit/security/service/CurrentUserService.java src/main/java/com/skippit/security/service/CustomUserDetailsService.java
# covers: POST /authentication/google/url, POST /authentication/google/login, GET /api/settings/personal, POST /authentication/google/link
# expects: the Google consent URL carries the browser state, for the login and the link context (src/test/java/com/skippit/security/rest/SocialCallbackTest.java: googleUrlCarriesTheBrowserState; GoogleRest.java: url) -> Consent URL
# expects: a state that is missing or not 43 URL-safe characters, a missing or unknown context are refused with 400 (GoogleRest.java: url) -> Refuse bad url requests
# expects: the first Google login registers an active user from the Google profile, keeps only self-assignable roles, and returns a token whose subject is the profile email (GoogleRest.java: google, callGoogle; SocialAuthService.java: Profile, login; AuthUser.java: getUsername) -> First login registers
# expects: a second Google login signs in the same user and registers no second one (SocialAuthService.java: login; AuthenticationService.java: findOrCreateSocialUser) -> Second login
# expects: a Google user's token acts on that user's own account, found by the token's user id, also when another account has the Google email as its main email (CurrentUserService.java: getAuthUser; CustomUserDetailsService.java: loadUserById) -> Use the app
# expects: a Google user who links Google again updates their own account, found by id, and never the account whose main email is the Google email (SocialAuthService.java: link; UserService.java: updateUserSocialDetails) -> Use the app
# expects: the token of a disabled user is refused with 403 (CustomUserDetailsService.java: createAuthUser) -> Refuse a disabled user
# expects: a Google login whose verified email belongs to a native account signs in that account and stores the Google id on it (AuthenticationService.java: findOrCreateSocialUser) -> Login by verified email
# expects: simultaneous first Google logins of one profile all sign in the same single user, each with one refresh cookie for that user, and later logins keep working (SocialAuthService.java: login, findOrCreateUser; AuthenticationService.java: findOrCreateSocialUser; RegisterService.java: createSocialUser) -> Simultaneous first logins
# expects: a Google login whose profile Google refuses answers 404 social.google.user.not.found (SocialAuthService.java: login) -> Refuse a refused profile
# shares: google-user: the one Google stub profile, whose id and email every Google login and link lands on

STUB_ID=100000000000000000001
STUB_EMAIL=google.user@example.test
state=$(printf 'A%.0s' {1..43})

drop_google_user() {
  db "update skp_user set google_id = null, google_email = null, status = 'DELETED', email = case when email is null then null else 'verify-social-google-login-gone-' || id || '@example.test' end where google_id = '$STUB_ID' or lower(email) = '$STUB_EMAIL'" > /dev/null
}
cleanup() { drop_google_user; }
cleanup

step "Consent URL" "The login and link consent URLs point at Google's authorization page and carry the browser state."
login_url=$(api --expect 200 POST "/authentication/google/url?context=login&state=$state")
link_url=$(api --expect 200 POST "/authentication/google/url?context=link&state=$state")
printf '%s\n%s\n' "$login_url" "$link_url" > "$EVIDENCE/consent-urls.txt"
grep -q "/o/oauth2/v2/auth?response_type=code&client_id=" <<< "$login_url"
grep -q "state=$state\$" <<< "$login_url"
grep -q "redirect_uri=http%3A%2F%2Flocalhost%3A3000%2Fauth%2Flogin%2Fgoogle&" <<< "$login_url"
grep -q "state=$state\$" <<< "$link_url"
grep -q "redirect_uri=http%3A%2F%2Flocalhost%3A3000%2Fauth%2Flink%2Fgoogle&" <<< "$link_url"
test "$login_url" != "$link_url"

step "Refuse bad url requests" "A short state, a missing state, an unknown context and a missing context all get 400."
api --expect 400 POST "/authentication/google/url?context=login&state=short" > /dev/null
api --expect 400 POST "/authentication/google/url?context=login&state=${state}A" > /dev/null
api --expect 400 POST "/authentication/google/url?context=login&state=${state:0:42}!" > /dev/null
api --expect 400 POST "/authentication/google/url?context=login" > /dev/null
api --expect 400 POST "/authentication/google/url?context=other&state=$state" > /dev/null
api --expect 400 POST "/authentication/google/url?state=$state" > /dev/null

step "First login registers" "A Google login with no matching user registers one from the profile, with the business role only, and returns a token for the profile email."
first=$(api --json '{"authenticationCode":"verify-social-google-login-code","roles":["role.business","role.admin"]}' POST /authentication/google/login)
echo "$first" > "$EVIDENCE/first-login.json"
jq -e '.token_type == "Bearer" and .scope == "token idtoken" and (.access_token | length) > 20 and .id_token.name == "Gina G." and .id_token.accountComplete == false' <<< "$first" > /dev/null
claims=$(cut -d. -f2 <<< "$(jq -er .access_token <<< "$first")" | tr '_-' '/+' | { base64 -d 2> /dev/null || true; })
echo "$claims" > "$EVIDENCE/first-login-claims.json"
jq -e --arg email "$STUB_EMAIL" '.sub == $email and .authorities == "BUSINESS_AUTHORITY"' <<< "$claims" > /dev/null
row=$(db "select count(*), max(status), max(google_id), max(google_email) from skp_user where google_id = '$STUB_ID'")
echo "$row" > "$EVIDENCE/user-row.txt"
test "$row" = "1|ACTIVE|$STUB_ID|$STUB_EMAIL"
user_id=$(db "select id from skp_user where google_id = '$STUB_ID'")
roles=$(db "select string_agg(r.code, ',' order by r.code) from skp_user_role_assoc a join skp_role r on r.id = a.role_fk where a.user_fk = $user_id")
test "$roles" = "role.business"
names=$(db "select d.first_name || ' ' || d.last_name from skp_user u join skp_user_details d on d.id = u.user_details_fk where u.id = $user_id")
test "$names" = "Gina Google"

step "Second login" "Signing in again with Google returns a token for the same user, and no second user is created."
second=$(api --json '{"authenticationCode":"verify-social-google-login-code"}' POST /authentication/google/login)
echo "$second" > "$EVIDENCE/second-login.json"
jq -e '.scope == "token idtoken" and (.access_token | length) > 20' <<< "$second" > /dev/null
test "$(jq -er .id_token.id <<< "$second")" = "$user_id"
test "$(db "select count(*) from skp_user where google_id = '$STUB_ID'")" = 1

step "Use the app" "The Google user's token reads the Google user's own settings, also once a native account holds the Google email as its main email, and a second Google link keeps the Google id on the Google user."
google_token=$(jq -er .access_token <<< "$second")
settings=$(api --token "$google_token" --expect 200 GET /api/settings/personal)
echo "$settings" > "$EVIDENCE/google-user-settings.json"
jq -e '.firstName == "Gina" and .lastName == "Google" and has("email") == false' <<< "$settings" > /dev/null
api --json "{\"email\":\"$STUB_EMAIL\",\"firstName\":\"Verify\",\"lastName\":\"Native\",\"password\":\"Verify-pass-1\",\"passwordRepeat\":\"Verify-pass-1\",\"acceptTerms\":true,\"roles\":[\"role.user\"]}" POST /authentication/register > /dev/null
native_id=$(db "select id from skp_user where lower(email) = '$STUB_EMAIL' and status <> 'DELETED'")
test -n "$native_id"
settings=$(api --token "$google_token" --expect 200 GET /api/settings/personal)
echo "$settings" > "$EVIDENCE/google-user-settings-beside-native.json"
jq -e '.firstName == "Gina" and .lastName == "Google" and has("email") == false' <<< "$settings" > /dev/null
api --token "$google_token" --expect 200 --json '{"authenticationCode":"verify-social-google-login-code"}' POST /authentication/google/link > /dev/null
rows=$(db "select id, coalesce(google_id, '-') from skp_user where id in ($user_id, $native_id) order by id = $native_id")
echo "$rows" > "$EVIDENCE/google-id-after-link.txt"
test "$rows" = "$(printf '%s|%s\n%s|-' "$user_id" "$STUB_ID" "$native_id")"

step "Refuse a disabled user" "Once the Google user is disabled, their still valid token gets 403."
db "update skp_user set status = 'DISABLED' where id = $user_id" > /dev/null
api --token "$google_token" --expect 403 GET /api/settings/personal > /dev/null

step "Login by verified email" "A native account with the Google email is signed in by a Google login, and the Google id is stored on it."
drop_google_user
api --json "{\"email\":\"$STUB_EMAIL\",\"firstName\":\"Verify\",\"lastName\":\"social-google-login\",\"password\":\"Verify-pass-1\",\"passwordRepeat\":\"Verify-pass-1\",\"acceptTerms\":true,\"roles\":[\"role.user\"]}" POST /authentication/register > /dev/null
native_id=$(db "select id from skp_user where lower(email) = '$STUB_EMAIL' and status <> 'DELETED'")
test -n "$native_id"
third=$(api --json '{"authenticationCode":"verify-social-google-login-code"}' POST /authentication/google/login)
echo "$third" > "$EVIDENCE/third-login.json"
test "$(jq -er .id_token.id <<< "$third")" = "$native_id"
row=$(db "select google_id, google_email from skp_user where id = $native_id")
echo "$row" > "$EVIDENCE/native-row.txt"
test "$row" = "$STUB_ID|$STUB_EMAIL"
test "$(db "select count(*) from skp_user where google_id = '$STUB_ID'")" = 1

step "Refuse a refused profile" "A Google login whose code Google refuses answers 404 social.google.user.not.found and registers no user."
drop_google_user
test "$(api --expect 404 --json '{"authenticationCode":"stub-google-refused"}' POST /authentication/google/login | jq -r .error)" = social.google.user.not.found
test "$(db "select count(*) from skp_user where status <> 'DELETED' and (google_id = '$STUB_ID' or lower(email) = '$STUB_EMAIL')")" = 0

step "Simultaneous first logins" "Thirty simultaneous first Google logins of one profile all answer 200 for one single user, each with one refresh cookie whose token that user holds, and the next login signs in that user."
curl -sS -Z --parallel-immediate --parallel-max 30 -X POST -H "Origin: $VERIFY_ORIGIN" -H 'X-Skippit-Request: 1' \
  -H 'Content-Type: application/json' --data '{"authenticationCode":"verify-social-google-login-code"}' \
  -o "$EVIDENCE/simultaneous-login-#1.json" -w '{"status":%{http_code},"headers":%{header_json}}\n' \
  "$SKIPPIT_API_URL/authentication/google/login?attempt=[1-30]" > "$EVIDENCE/simultaneous-login-headers.jsonl"
statuses=$(jq -r .status "$EVIDENCE/simultaneous-login-headers.jsonl" | sort | uniq -c)
refresh_cookies=$(jq -r '[.headers["set-cookie"][]? | select(startswith("refresh_token="))] | length' "$EVIDENCE/simultaneous-login-headers.jsonl" | sort | uniq -c)
tokens=$(jq -r '.headers["set-cookie"][]? | select(startswith("refresh_token=")) | capture("^refresh_token=(?<t>[^;]+)").t' "$EVIDENCE/simultaneous-login-headers.jsonl" | sed "s/.*/'&'/" | paste -sd,)
users=$(db "select count(*) from skp_user where google_id = '$STUB_ID'")
user_id=$(db "select id from skp_user where google_id = '$STUB_ID'")
held=$(db "select count(*) from skp_refresh_token where user_fk = $user_id and token in ($tokens)")
printf 'statuses:\n%s\nrefresh cookies per response:\n%s\nusers with the Google id: %s\ncookie tokens held by that user: %s\n' "$statuses" "$refresh_cookies" "$users" "$held" > "$EVIDENCE/simultaneous-logins.txt"
test "$(xargs <<< "$statuses")" = "30 200"
test "$(xargs <<< "$refresh_cookies")" = "30 1"
test "$users" = 1
test "$held" = 30
test "$(jq -s "map(.id_token.id) | unique == [$user_id]" "$EVIDENCE"/simultaneous-login-*.json)" = true
next=$(api --json '{"authenticationCode":"verify-social-google-login-code"}' POST /authentication/google/login)
test "$(jq -er .id_token.id <<< "$next")" = "$user_id"
