# A user signs in with email and password and receives an access token, an optional id token and a refresh cookie.
# touches: src/main/java/com/skippit/security/model/AuthUser.java src/main/java/com/skippit/security/rest/AuthenticationRest.java src/main/java/com/skippit/security/service/AuthenticationService.java src/main/java/com/skippit/security/service/CustomUserDetailsService.java src/main/java/com/skippit/security/utils/AccessTokenUtils.java src/main/java/com/skippit/user/RefreshTokenService.java src/main/java/com/skippit/user/UserService.java src/main/java/com/skippit/security/rest/ConfirmRest.java
# covers: POST /authentication/token
# expects: a correct email and password return a bearer access token for the requested scope, without an id token unless asked, and the token works on the API (AuthenticationRest.java: authorize; AuthenticationService.java: generateJWTResponse) -> Login
# expects: the id token is returned only when the scope asks for idtoken (AuthenticationService.java: generateJWTResponse) -> Id token scope
# expects: a login stores a refresh token of the user that lasts 7 days and sends it in the cookie (RefreshTokenService.java: createRefreshToken) -> Login
# expects: the refresh cookie is HttpOnly, path /, SameSite Lax, without Domain or Secure in the dev profile, and lasts 604800 seconds (src/test/java/com/skippit/security/config/RefreshCookieProfileTest.java: profilesKeepTheAgreedCookieAndOrigins; AccessTokenUtils.java: createRefreshTokenCookie) -> Cookie attributes
# expects: the dev profile allows credentialed requests from http://localhost:3000 only (src/test/java/com/skippit/security/config/RefreshCookieProfileTest.java: profilesKeepTheAgreedCookieAndOrigins) -> Allowed origins
# expects: the default, prod and stag profiles keep their own cookie domain, Secure flag, SameSite and allowed origins (src/test/java/com/skippit/security/config/RefreshCookieProfileTest.java: profilesKeepTheAgreedCookieAndOrigins) -> not driven: the run's app starts with the dev profile only, and the other profiles need their own HTTPS domains and secrets
# expects: the cookie that signs out has the same domain, path, Secure, HttpOnly and SameSite as the one that signs in, and expires at once (src/test/java/com/skippit/security/utils/AccessTokenUtilsTest.java: createsAndClearsMatchingCookiesForLocalAndProduction) -> Clearing cookie matches
# expects: the production variant of that cookie pair (Secure, Domain skippit.gr, no SameSite) (src/test/java/com/skippit/security/utils/AccessTokenUtilsTest.java: createsAndClearsMatchingCookiesForLocalAndProduction) -> not driven: the run's app starts with the dev profile only, and the production cookie needs the prod profile's HTTPS domain and secrets
# expects: a wrong password and an unknown email are refused 403 and set no cookie (AuthUser.java: getPassword, getUsername; AuthenticationRest.java: authorize) -> Refuse login
# expects: a login body missing a field or with a password under 4 characters is refused 400 (AuthenticationRest.java: authorize) -> Refuse login
# expects: the email is matched ignoring case (UserService.java: findByEmail) -> Email ignoring case
# expects: confirming the email signs the user in, with an access token, an id token and a refresh cookie (AuthenticationService.java: nativeWebLogin) -> Confirm signs in

user=verify-auth-login-user
confirmed=verify-auth-login-confirm-$(date +%s%N)
cleanup() { db "delete from skp_refresh_token where user_fk in (select id from skp_user where email like 'verify-auth-login-%')" > /dev/null || true; }
cleanup

cookie_line() { grep -i '^set-cookie: refresh_token=' "$1" | tr -d '\r'; }
payload() { jq -nc --arg u "$1" --arg p "$2" --arg s "$3" '{grant_type: "password", scope: $s, username: $u, password: $p}'; }

uid=$(account "$user" user)
email="$user@example.test"

step "Login" "A correct email and password return a bearer access token for the scope, no id token, and a stored refresh token of the user."
out=$(api --json "$(payload "$email" Verify-pass-1 token)" POST /authentication/token -D "$EVIDENCE/login.h")
echo "$out" > "$EVIDENCE/login.json"
jq -e '.token_type == "Bearer" and .scope == "token" and (.access_token | length) > 20 and (has("id_token") | not)' <<< "$out" > /dev/null
cookie=$(cookie_line "$EVIDENCE/login.h" | sed -E 's/^[^=]*=([^;]*).*/\1/')
test -n "$cookie"
test "$(db "select count(*) from skp_refresh_token where token = '$cookie' and user_fk = $uid and expiration > now() + interval '6 days 23 hours' and expiration < now() + interval '7 days 1 hour'")" = 1
api --token "$(jq -er .access_token <<< "$out")" GET /api/settings/personal | jq -e 'type == "object"' > /dev/null

step "Cookie attributes" "The login cookie is HttpOnly, path /, SameSite Lax, has no Domain or Secure, and lasts 604800 seconds."
line=$(cookie_line "$EVIDENCE/login.h")
echo "$line" > "$EVIDENCE/login-cookie.txt"
grep -q 'HttpOnly' <<< "$line"
grep -q 'Path=/;' <<< "$line"
grep -q 'SameSite=Lax' <<< "$line"
grep -q 'Max-Age=60[0-9][0-9][0-9][0-9]' <<< "$line"
grep -q 'Max-Age=604[78][0-9][0-9]' <<< "$line"
! grep -qiE 'Domain=|Secure' <<< "$line" || { echo "unexpected Domain or Secure in: $line" >&2; exit 1; }

step "Allowed origins" "A preflight from http://localhost:3000 is allowed with credentials; a foreign origin is refused."
code=$(curl -sS -m 20 -o /dev/null -D "$EVIDENCE/preflight.h" -w '%{http_code}' -X OPTIONS "$(env-value SKIPPIT_API_URL)/authentication/token" \
  -H 'Origin: http://localhost:3000' -H 'Access-Control-Request-Method: POST' -H 'Access-Control-Request-Headers: content-type,x-skippit-request')
test "$code" = 200
grep -qi '^Access-Control-Allow-Origin: http://localhost:3000' "$EVIDENCE/preflight.h"
grep -qi '^Access-Control-Allow-Credentials: true' "$EVIDENCE/preflight.h"
code=$(curl -sS -m 20 -o /dev/null -D "$EVIDENCE/preflight-foreign.h" -w '%{http_code}' -X OPTIONS "$(env-value SKIPPIT_API_URL)/authentication/token" \
  -H 'Origin: https://evil.example' -H 'Access-Control-Request-Method: POST')
test "$code" = 403
! grep -qi '^Access-Control-Allow-Origin' "$EVIDENCE/preflight-foreign.h" || { echo "foreign origin got an Access-Control-Allow-Origin header" >&2; exit 1; }

step "Id token scope" "Asking for the scope 'token idtoken' returns an id token and echoes the scope."
out=$(api --json "$(payload "$email" Verify-pass-1 'token idtoken')" POST /authentication/token)
echo "$out" > "$EVIDENCE/idtoken.json"
jq -e '.scope == "token idtoken" and .id_token != null and (.access_token | length) > 20' <<< "$out" > /dev/null

step "Clearing cookie matches" "Signing out clears a cookie with the same path, HttpOnly and SameSite and no Domain or Secure as the login cookie, and it expires at once."
api POST /authentication/revoke -b "refresh_token=$cookie" -D "$EVIDENCE/revoke.h" > /dev/null
cleared=$(cookie_line "$EVIDENCE/revoke.h")
echo "$cleared" > "$EVIDENCE/revoke-cookie.txt"
grep -qi '^set-cookie: refresh_token=;' <<< "$cleared"
for attribute in 'Path=/;' 'HttpOnly' 'SameSite=Lax'; do
  grep -q "$attribute" <<< "$line"
  grep -q "$attribute" <<< "$cleared"
done
! grep -qiE 'Domain=|Secure' <<< "$cleared" || { echo "unexpected Domain or Secure in: $cleared" >&2; exit 1; }
grep -q '1970' <<< "$cleared"

step "Refuse login" "A wrong password and an unknown email get 403 without a cookie; a missing field or a short password gets 400."
api --expect 403 --json "$(payload "$email" Wrong-pass-9 token)" POST /authentication/token -D "$EVIDENCE/wrong.h" > "$EVIDENCE/wrong.json"
! grep -qi '^set-cookie: refresh_token' "$EVIDENCE/wrong.h" || { echo "a refused login set a refresh cookie" >&2; exit 1; }
api --expect 403 --json "$(payload verify-auth-login-nobody@example.test Verify-pass-1 token)" POST /authentication/token -D "$EVIDENCE/unknown.h" > "$EVIDENCE/unknown.json"
! grep -qi '^set-cookie: refresh_token' "$EVIDENCE/unknown.h" || { echo "a refused login set a refresh cookie" >&2; exit 1; }
api --expect 400 --json "{\"grant_type\":\"password\",\"scope\":\"token\",\"username\":\"$email\"}" POST /authentication/token | jq -e '.errors | length > 0' > /dev/null
api --expect 400 --json "{\"grant_type\":\"password\",\"username\":\"$email\",\"password\":\"Verify-pass-1\"}" POST /authentication/token | jq -e '.errors | length > 0' > /dev/null
api --expect 400 --json "$(payload "$email" abc token)" POST /authentication/token | jq -e '.errors | length > 0' > /dev/null

step "Email ignoring case" "The same login with the email in capitals succeeds."
upper=$(tr '[:lower:]' '[:upper:]' <<< "$user")@example.test
api --json "$(payload "$upper" Verify-pass-1 token)" POST /authentication/token | jq -e '(.access_token | length) > 20' > /dev/null

step "Confirm signs in" "Confirming a new account's email returns an access token, an id token and a refresh cookie."
api --expect 201 --json "{\"email\":\"$confirmed@example.test\",\"firstName\":\"Verify\",\"lastName\":\"Login\",\"password\":\"Verify-pass-1\",\"passwordRepeat\":\"Verify-pass-1\",\"acceptTerms\":true,\"roles\":[\"role.user\"]}" POST /authentication/register > /dev/null
confirmation=$(db "select confirmation_token from skp_user where email = '$confirmed@example.test'")
test -n "$confirmation"
out=$(api PUT "/authentication/confirm?token=$confirmation" -D "$EVIDENCE/confirm.h")
echo "$out" > "$EVIDENCE/confirm.json"
jq -e '.token_type == "Bearer" and .scope == "token idtoken" and (.access_token | length) > 20 and .id_token != null' <<< "$out" > /dev/null
confirm_cookie=$(cookie_line "$EVIDENCE/confirm.h" | sed -E 's/^[^=]*=([^;]*).*/\1/')
test -n "$confirm_cookie"
test "$(db "select count(*) from skp_refresh_token t join skp_user u on u.id = t.user_fk where t.token = '$confirm_cookie' and u.email = '$confirmed@example.test'")" = 1
