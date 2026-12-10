# A signed-in user trades the refresh cookie for a new access token, signs out to clear it, and cannot use the cookie alone on the API.
# touches: src/main/java/com/skippit/security/rest/AuthenticationRest.java src/main/java/com/skippit/security/utils/AccessTokenUtils.java src/main/java/com/skippit/user/RefreshTokenService.java src/main/java/com/skippit/security/rest/ForgotPasswordRest.java
# covers: POST /authentication/refresh, POST /authentication/revoke
# expects: a refresh with a valid cookie returns a new access token (and an id token when asked) for the requested scope, sets a new refresh cookie, stores the new token and deletes the old one (AuthenticationRest.java: refresh; RefreshTokenService.java: deleteByToken) -> Refresh rotates
# expects: the old refresh token is gone after a refresh, so using it again answers 404 REFRESH_TOKEN_NOT_FOUND (RefreshTokenService.java: findByToken; AuthenticationRest.java: refresh) -> Old token refused
# expects: a refresh with no refresh cookie answers 400 REFRESH_TOKEN_COOKIE_NOT_PRESENT (AuthenticationRest.java: refresh; AccessTokenUtils.java: getRefreshToken) -> Refuse refresh
# expects: a refresh with an unknown token answers 404 REFRESH_TOKEN_NOT_FOUND (AuthenticationRest.java: refresh; RefreshTokenService.java: findByToken) -> Refuse refresh
# expects: a refresh body without grant_type or scope is refused with 400 (AuthenticationRest.java: refresh) -> Refuse refresh
# expects: a refresh with an expired token answers 406 REFRESH_TOKEN_EXPIRED and deletes the stored token (RefreshTokenService.java: validate; AuthenticationRest.java: refresh) -> Expired token
# expects: a refresh for a disabled or deleted account is refused with 403 and issues no token (AuthenticationRest.java: refresh; User.java: isNotActive) -> Refuse inactive account
# expects: signing out from the canonical frontend answers 200 with the CORS headers, clears the refresh cookie and deletes the stored token (src/test/java/com/skippit/security/config/AuthenticationRoutingTest.java: revokesFromTheCanonicalFrontend; AuthenticationRest.java: logout; AccessTokenUtils.java: removeRefreshTokenCookie; RefreshTokenService.java: deleteByToken) -> Revoke
# expects: after sign-out the cleared token cannot be refreshed (RefreshTokenService.java: findByToken) -> Revoke
# expects: signing out with no cookie or an unknown token still answers 200, clears the cookie and deletes nothing else (AuthenticationRest.java: logout; AccessTokenUtils.java: getRefreshToken) -> Revoke without token
# expects: the refresh cookie alone does not authenticate an API mutation (403) (src/test/java/com/skippit/security/config/AuthenticationRoutingTest.java: refreshCookieAloneDoesNotAuthenticateApiMutations) -> Cookie alone
# expects: a password reset deletes every refresh token of the user (RefreshTokenService.java: deleteByUserId; ForgotPasswordRest.java: forgotPasswordChange) -> Reset deletes tokens

user=verify-auth-refresh-revoke-user
inactive=verify-auth-refresh-revoke-inactive
resetter=verify-auth-refresh-revoke-r$RANDOM
body='{"grant_type":"refresh_token","scope":"token"}'
cleanup() {
  db "update skp_user set status = 'ACTIVE' where email = '$inactive@example.test'" > /dev/null || true
  db "delete from skp_refresh_token where user_fk in (select id from skp_user where email like 'verify-auth-refresh-revoke-%')" > /dev/null || true
}
cleanup

cookie_of() { grep -i '^set-cookie: refresh_token=' "$1" | tr -d '\r' | sed -E 's/^[^=]*=([^;]*).*/\1/'; }
login() {
  api --json "{\"grant_type\":\"password\",\"scope\":\"token\",\"username\":\"$1@example.test\",\"password\":\"Verify-pass-1\"}" POST /authentication/token -D "$2" > /dev/null
  cookie_of "$2"
}
refresh() { api --expect "${3:-200}" --json "$body" POST /authentication/refresh -b "refresh_token=$1" -D "$2"; }

uid=$(account "$user" user)
account "$resetter" user > /dev/null
inactive_id=$(account "$inactive" user)

step "Refresh rotates" "A refresh with the valid cookie returns a new access token and id token, sets a new cookie, and replaces the stored token."
c1=$(login "$user" "$EVIDENCE/login.h")
test -n "$c1"
test "$(db "select count(*) from skp_refresh_token where token = '$c1' and user_fk = $uid")" = 1
out=$(api --json '{"grant_type":"refresh_token","scope":"token idtoken"}' POST /authentication/refresh -b "refresh_token=$c1" -D "$EVIDENCE/refresh.h")
echo "$out" > "$EVIDENCE/refresh.json"
jq -e '.token_type == "Bearer" and .scope == "token idtoken" and (.access_token | length) > 20 and .id_token != null' <<< "$out" > /dev/null
c2=$(cookie_of "$EVIDENCE/refresh.h")
test -n "$c2" && test "$c2" != "$c1"
test "$(db "select count(*) from skp_refresh_token where token = '$c1'")" = 0
test "$(db "select count(*) from skp_refresh_token where token = '$c2' and user_fk = $uid")" = 1
api --token "$(jq -er .access_token <<< "$out")" GET /api/settings/personal | jq -e 'type == "object"' > /dev/null

step "Old token refused" "Refreshing again with the replaced token answers 404 REFRESH_TOKEN_NOT_FOUND."
api --expect 404 --json "$body" POST /authentication/refresh -b "refresh_token=$c1" | tee "$EVIDENCE/old-token.json" | jq -e '.error == "REFRESH_TOKEN_NOT_FOUND"' > /dev/null

step "Refuse refresh" "No cookie answers 400 REFRESH_TOKEN_COOKIE_NOT_PRESENT, an unknown token 404, and a body without grant_type or scope 400."
api --expect 400 --json "$body" POST /authentication/refresh | tee "$EVIDENCE/no-cookie.json" | jq -e '.error == "REFRESH_TOKEN_COOKIE_NOT_PRESENT"' > /dev/null
api --expect 404 --json "$body" POST /authentication/refresh -b "refresh_token=verify-auth-refresh-revoke-unknown" | tee "$EVIDENCE/unknown.json" | jq -e '.error == "REFRESH_TOKEN_NOT_FOUND"' > /dev/null
api --expect 400 --json '{"scope":"token"}' POST /authentication/refresh -b "refresh_token=$c2" | jq -e '.errors | length > 0' > /dev/null
api --expect 400 --json '{"grant_type":"refresh_token"}' POST /authentication/refresh -b "refresh_token=$c2" | jq -e '.errors | length > 0' > /dev/null
test "$(db "select count(*) from skp_refresh_token where token = '$c2'")" = 1

step "Expired token" "A refresh with an expired token answers 406 REFRESH_TOKEN_EXPIRED and the stored token is deleted."
db "update skp_refresh_token set expiration = now() - interval '1 hour' where token = '$c2'" > /dev/null
api --expect 406 --json "$body" POST /authentication/refresh -b "refresh_token=$c2" | tee "$EVIDENCE/expired.json" | jq -e '.error == "REFRESH_TOKEN_EXPIRED"' > /dev/null
test "$(db "select count(*) from skp_refresh_token where token = '$c2'")" = 0

step "Refuse inactive account" "A refresh for an account that was disabled, or deleted, after it signed in answers 403 and sets no new cookie."
for status in DISABLED DELETED; do
  db "update skp_user set status = 'ACTIVE' where id = $inactive_id" > /dev/null
  ci=$(login "$inactive" "$EVIDENCE/login-inactive.h")
  db "update skp_user set status = '$status' where id = $inactive_id" > /dev/null
  refresh "$ci" "$EVIDENCE/refresh-$status.h" 403 > /dev/null
  test -z "$(cookie_of "$EVIDENCE/refresh-$status.h")"
  head -1 "$EVIDENCE/refresh-$status.h" > "$EVIDENCE/refresh-$status-status.txt"
done

step "Cookie alone" "A valid refresh cookie with no bearer token is refused 403 on an API mutation."
c3=$(login "$user" "$EVIDENCE/login3.h")
api --expect 403 POST /api/settings/personal/name -b "refresh_token=$c3" > "$EVIDENCE/cookie-alone.txt"

step "Revoke" "Signing out with the cookie answers 200 with CORS headers and a cleared cookie, deletes the token, and the token cannot refresh any more."
api POST /authentication/revoke -b "refresh_token=$c3" -D "$EVIDENCE/revoke.h" > /dev/null
head -1 "$EVIDENCE/revoke.h" | grep -q ' 200'
grep -qi '^Access-Control-Allow-Origin: http://localhost:3000' "$EVIDENCE/revoke.h"
grep -qi '^Access-Control-Allow-Credentials: true' "$EVIDENCE/revoke.h"
line=$(grep -i '^set-cookie: refresh_token=' "$EVIDENCE/revoke.h" | tr -d '\r')
echo "$line" > "$EVIDENCE/revoke-cookie.txt"
grep -qi '^set-cookie: refresh_token=;' <<< "$line"
grep -q 'Path=/' <<< "$line"
grep -q 'HttpOnly' <<< "$line"
grep -q '1970' <<< "$line"
test "$(db "select count(*) from skp_refresh_token where token = '$c3'")" = 0
api --expect 404 --json "$body" POST /authentication/refresh -b "refresh_token=$c3" | jq -e '.error == "REFRESH_TOKEN_NOT_FOUND"' > /dev/null

step "Revoke without token" "Signing out with no cookie, and with an unknown token, answers 200 with a cleared cookie and leaves another stored token alone."
c4=$(login "$user" "$EVIDENCE/login4.h")
api POST /authentication/revoke -D "$EVIDENCE/revoke-none.h" > /dev/null
head -1 "$EVIDENCE/revoke-none.h" | grep -q ' 200'
grep -qi '^set-cookie: refresh_token=;' "$EVIDENCE/revoke-none.h"
api POST /authentication/revoke -b "refresh_token=verify-auth-refresh-revoke-unknown" -D "$EVIDENCE/revoke-unknown.h" > /dev/null
head -1 "$EVIDENCE/revoke-unknown.h" | grep -q ' 200'
grep -qi '^set-cookie: refresh_token=;' "$EVIDENCE/revoke-unknown.h"
test "$(db "select count(*) from skp_refresh_token where token = '$c4'")" = 1

step "Reset deletes tokens" "After the user resets the password through the forgot-password flow, every stored refresh token of the user is gone and the old cookie cannot refresh."
r1=$(login "$resetter" "$EVIDENCE/reset1.h")
r2=$(login "$resetter" "$EVIDENCE/reset2.h")
rid=$(account "$resetter" user)
test "$(db "select count(*) from skp_refresh_token where user_fk = $rid and token in ('$r1', '$r2')")" = 2
api POST /authentication/forgot -H 'Content-Type: text/plain' --data-raw "$resetter@example.test" > /dev/null
reset=$(db "select forgot_password_token from skp_user where id = $rid")
test -n "$reset"
api --json "{\"token\":\"$reset\",\"passwordNew\":\"Verify-pass-2\",\"passwordRepeat\":\"Verify-pass-2\"}" PUT /authentication/forgot > /dev/null
test "$(db "select count(*) from skp_refresh_token where user_fk = $rid")" = 0
api --expect 404 --json "$body" POST /authentication/refresh -b "refresh_token=$r1" | jq -e '.error == "REFRESH_TOKEN_NOT_FOUND"' > /dev/null
