# A mobile app signs in, refreshes and signs out with the refresh token in the body, without cookies or an Origin header.
# touches: src/main/java/com/skippit/security/rest/AuthenticationRest.java src/main/java/com/skippit/security/service/AuthenticationService.java src/main/java/com/skippit/security/config/AuthenticationRequestGuard.java
# touches: src/main/java/com/skippit/security/utils/AccessTokenUtils.java src/main/java/com/skippit/security/model/jwt/JWTToken.java src/main/java/com/skippit/security/model/jwt/RevokeRequestDto.java src/main/java/com/skippit/security/rest/RegisterRest.java src/main/java/com/skippit/user/PersonalSettingsRest.java src/main/java/com/skippit/security/model/AuthenticationError.java src/main/java/com/skippit/security/model/jwt/RefreshRequestDto.java
# covers: POST /authentication/token, POST /authentication/refresh, POST /authentication/revoke, POST /authentication/register, PUT /api/settings/personal/name
# expects: a native password login without Origin or cookie returns the access, id and refresh tokens in the body and sets no cookie (AuthenticationService.java: generateJWTResponse; AccessTokenUtils.java: isNativeClient; AuthenticationRequestGuard.java: doFilterInternal) -> Native login
# expects: a native refresh reads the refresh token from the body, returns a new one in the body, deletes the old one and sets no cookie (AuthenticationRest.java: refresh) -> Native refresh
# expects: a request with an Origin header is a web request even with the native header, so browser script never gets a refresh token in a body: login and a settings change set the cookie and put no refresh token in the body, and revoke ignores the body token (AccessTokenUtils.java: isNativeClient; AuthenticationRest.java: nativeLogout) -> Origin means web mode
# expects: a native refresh with an unknown token answers 404 REFRESH_TOKEN_NOT_FOUND (AuthenticationRest.java: refresh) -> Native refresh errors
# expects: a native sign-out deletes the body's refresh token, answers 200 and sets no cookie; an unknown token also answers 200; a missing one 400 (AuthenticationRest.java: nativeLogout; AuthenticationConstants.java: NATIVE_CLIENT_CONDITION) -> Native revoke
# expects: a native-mode request that carries a Cookie header still needs an allowed Origin, for refresh and revoke alike (AuthenticationRequestGuard.java: doFilterInternal) -> Cookie needs an origin
# expects: a native-mode request without X-Skippit-Request: 1 is refused with 403 (AuthenticationRequestGuard.java: doFilterInternal) -> Marker still required
# expects: native registration returns the refresh token in the body and sets no cookie (RegisterRest.java: register; AuthenticationService.java: nativeWebLogin) -> Native register
# expects: a native personal settings change that issues new tokens returns the refresh token in the body and sets no cookie (PersonalSettingsRest.java: name) -> Native settings change
# expects: a web login without the native header still sets the refresh cookie and puts no refresh token in the body (AuthenticationService.java: generateJWTResponse) -> Web login unchanged

user=verify-auth-native-user
newbie=verify-auth-native-n$RANDOM
API=$(env-value SKIPPIT_API_URL)
cleanup() {
  db "delete from skp_refresh_token where user_fk in (select id from skp_user where email like 'verify-auth-native-%')" > /dev/null || true
}
cleanup

native() {
  local name=$1 method=$2 path=$3 body=$4
  shift 4
  curl -sS --max-time 20 -X "$method" -D "$EVIDENCE/$name.h" -o "$EVIDENCE/$name.json" -w '%{http_code}' \
    -H 'X-Skippit-Client: native' -H 'X-Skippit-Request: 1' -H 'Content-Type: application/json' "$@" --data "$body" "$API$path"
}
no_cookie_set() { if grep -qi '^set-cookie' "$EVIDENCE/$1.h"; then echo "Set-Cookie on $1" >&2; return 1; fi; }
stored() { db "select count(*) from skp_refresh_token where token = '$1'"; }

uid=$(account "$user" user)

step "Native login" "A password login with the native header and no Origin returns access, id and refresh tokens in the body and no Set-Cookie."
status=$(native login POST /authentication/token "{\"grant_type\":\"password\",\"scope\":\"token idtoken\",\"username\":\"$user@example.test\",\"password\":\"Verify-pass-1\"}")
test "$status" = 200
jq -e '.token_type == "Bearer" and (.access_token | length) > 20 and (.refresh_token | length) > 20 and .id_token.id != null' "$EVIDENCE/login.json" > /dev/null
no_cookie_set login
r1=$(jq -er .refresh_token "$EVIDENCE/login.json")
test "$(db "select count(*) from skp_refresh_token where token = '$r1' and user_fk = $uid")" = 1

step "Native refresh" "Refreshing with the body token and no Origin or cookie returns a new refresh token in the body, deletes the old one and sets no cookie."
status=$(native refresh POST /authentication/refresh "{\"grant_type\":\"refresh_token\",\"scope\":\"token idtoken\",\"refresh_token\":\"$r1\"}")
test "$status" = 200
no_cookie_set refresh
r2=$(jq -er .refresh_token "$EVIDENCE/refresh.json")
test "$r2" != "$r1"
test "$(stored "$r1")" = 0
test "$(stored "$r2")" = 1
api --token "$(jq -er .access_token "$EVIDENCE/refresh.json")" GET /api/settings/personal | jq -e 'type == "object"' > /dev/null

step "Origin means web mode" "With the native header and an allowed Origin, login and a settings change set the refresh cookie and have no refresh_token in the body, and revoke leaves the body's token alone."
status=$(native origin-login POST /authentication/token "{\"grant_type\":\"password\",\"scope\":\"token\",\"username\":\"$user@example.test\",\"password\":\"Verify-pass-1\"}" -H 'Origin: http://localhost:3000')
test "$status" = 200
jq -e 'has("refresh_token") | not' "$EVIDENCE/origin-login.json" > /dev/null
grep -qi '^set-cookie: refresh_token=' "$EVIDENCE/origin-login.h"
status=$(native origin-settings PUT /api/settings/personal/name '{"firstName":"Verify","lastName":"Native"}' -H 'Origin: http://localhost:3000' -H "Authorization: Bearer $(jq -er .access_token "$EVIDENCE/origin-login.json")")
test "$status" = 200
jq -e 'has("refresh_token") | not' "$EVIDENCE/origin-settings.json" > /dev/null
grep -qi '^set-cookie: refresh_token=' "$EVIDENCE/origin-settings.h"
native origin-revoke POST /authentication/revoke "{\"refresh_token\":\"$r2\"}" -H 'Origin: http://localhost:3000' > /dev/null
test "$(stored "$r2")" = 1

step "Native refresh errors" "A native refresh with an unknown token answers 404 REFRESH_TOKEN_NOT_FOUND, and one without a token 400 REFRESH_TOKEN_NOT_PRESENT."
status=$(native refresh-unknown POST /authentication/refresh '{"grant_type":"refresh_token","scope":"token","refresh_token":"verify-auth-native-unknown"}')
test "$status" = 404
jq -e '.error == "REFRESH_TOKEN_NOT_FOUND"' "$EVIDENCE/refresh-unknown.json" > /dev/null
status=$(native refresh-none POST /authentication/refresh '{"grant_type":"refresh_token","scope":"token"}')
test "$status" = 400
jq -e '.error == "REFRESH_TOKEN_NOT_PRESENT"' "$EVIDENCE/refresh-none.json" > /dev/null

step "Native revoke" "Signing out with the body token answers 200, deletes it and sets no cookie; an unknown token answers 200 and a missing one 400."
status=$(native revoke POST /authentication/revoke "{\"refresh_token\":\"$r2\"}")
test "$status" = 200
no_cookie_set revoke
test "$(stored "$r2")" = 0
test "$(native refresh-after-revoke POST /authentication/refresh "{\"grant_type\":\"refresh_token\",\"scope\":\"token\",\"refresh_token\":\"$r2\"}")" = 404
test "$(native revoke-unknown POST /authentication/revoke '{"refresh_token":"verify-auth-native-unknown"}')" = 200
no_cookie_set revoke-unknown
test "$(native revoke-none POST /authentication/revoke '{}')" = 400

step "Cookie needs an origin" "A native refresh that carries a Cookie header and no Origin gets an empty 403, and the cookie's token is kept."
api --json "{\"grant_type\":\"password\",\"scope\":\"token\",\"username\":\"$user@example.test\",\"password\":\"Verify-pass-1\"}" POST /authentication/token -D "$EVIDENCE/web-login.h" > "$EVIDENCE/web-login.json"
c1=$(grep -i '^set-cookie: refresh_token=' "$EVIDENCE/web-login.h" | tr -d '\r' | sed -E 's/^[^=]*=([^;]*).*/\1/')
test -n "$c1"
status=$(native cookie-no-origin POST /authentication/refresh "{\"grant_type\":\"refresh_token\",\"scope\":\"token\",\"refresh_token\":\"$c1\"}" -b "refresh_token=$c1")
test "$status" = 403
test ! -s "$EVIDENCE/cookie-no-origin.json"
test "$(stored "$c1")" = 1
test "$(native revoke-cookie-no-origin POST /authentication/revoke "{\"refresh_token\":\"$c1\"}" -b "refresh_token=$c1")" = 403
test "$(stored "$c1")" = 1
echo "native refresh with Cookie and no Origin: $status; native revoke with Cookie and no Origin: 403; the cookie's token is still stored" > "$EVIDENCE/cookie-no-origin.txt"

step "Marker still required" "A native login without X-Skippit-Request: 1 gets an empty 403."
status=$(curl -sS --max-time 20 -o "$EVIDENCE/no-marker.json" -w '%{http_code}' -X POST -H 'X-Skippit-Client: native' -H 'Content-Type: application/json' \
  --data "{\"grant_type\":\"password\",\"scope\":\"token\",\"username\":\"$user@example.test\",\"password\":\"Verify-pass-1\"}" "$API/authentication/token")
test "$status" = 403
test ! -s "$EVIDENCE/no-marker.json"
echo "native login without X-Skippit-Request: HTTP $status, empty body" > "$EVIDENCE/no-marker.txt"

step "Native register" "Registering in native mode answers 201 with the refresh token in the body and no Set-Cookie."
status=$(native register POST /authentication/register "{\"email\":\"$newbie@example.test\",\"firstName\":\"Verify\",\"lastName\":\"Native\",\"password\":\"Verify-pass-1\",\"passwordRepeat\":\"Verify-pass-1\",\"acceptTerms\":true,\"roles\":[\"role.user\"]}")
test "$status" = 201
no_cookie_set register
rn=$(jq -er .refresh_token "$EVIDENCE/register.json")
test "$(db "select count(*) from skp_refresh_token t join skp_user u on u.id = t.user_fk where t.token = '$rn' and u.email = '$newbie@example.test'")" = 1

step "Native settings change" "Changing the name in native mode returns new tokens with the refresh token in the body and no Set-Cookie."
status=$(native settings-name PUT /api/settings/personal/name '{"firstName":"Verify","lastName":"Native"}' -H "Authorization: Bearer $(signin "$user")")
test "$status" = 200
no_cookie_set settings-name
rs=$(jq -er .refresh_token "$EVIDENCE/settings-name.json")
test "$(db "select count(*) from skp_refresh_token where token = '$rs' and user_fk = $uid")" = 1

step "Web login unchanged" "A login without the native header sets the refresh cookie and has no refresh_token in the body."
jq -e 'has("refresh_token") | not' "$EVIDENCE/web-login.json" > /dev/null
grep -i '^set-cookie: refresh_token=' "$EVIDENCE/web-login.h" | grep -q HttpOnly
