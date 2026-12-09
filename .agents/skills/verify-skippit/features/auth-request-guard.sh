# Browsers on foreign or unmarked origins cannot call /authentication/** or the API, while the real frontend's preflights and calls work.
# touches: src/main/java/com/skippit/security/config/AuthenticationRequestGuard.java src/main/java/com/skippit/security/config/SecurityConfig.java
# expects: a same-origin style request from an origin that is not allowed is refused with 403 and no Set-Cookie, and the refresh token is kept (src/test/java/com/skippit/security/config/AuthenticationRoutingTest.java: guardsSameOriginRequestsThatCorsIgnores) -> Refuse same-origin request
# expects: a preflight for /authentication/refresh needs no cookie and no marker and answers 200 with the frontend origin and credentials allowed (src/test/java/com/skippit/security/config/AuthenticationRoutingTest.java: preflightNeedsNoCookieOrMarker) -> Preflight without marker
# expects: a preflight may ask for the timezone header (src/test/java/com/skippit/security/config/AuthenticationRoutingTest.java: preflightAllowsTheTimezoneHeader) -> Preflight headers
# expects: a preflight asking for an unlisted header is refused with 403 (src/test/java/com/skippit/security/config/AuthenticationRoutingTest.java: preflightAllowsTheTimezoneHeader) -> Preflight headers
# expects: /api/user from the configured origin reaches the endpoint, from an untrusted origin gets 403 Invalid CORS request (src/test/java/com/skippit/security/config/LocalOriginTest.java: onlyAllowsConfiguredOrigin) -> Cors origins
# expects: /authentication/token from the configured origin reaches the endpoint, from an untrusted origin gets 403 Invalid CORS request (src/test/java/com/skippit/security/config/LocalOriginTest.java: onlyAllowsConfiguredOrigin) -> Cors origins
# expects: /authentication/refresh from the configured origin reaches the endpoint, from an untrusted origin gets 403 Invalid CORS request (src/test/java/com/skippit/security/config/LocalOriginTest.java: onlyAllowsConfiguredOrigin) -> Cors origins
# expects: a POST with the marker 1 and an allowed origin passes the guard (src/test/java/com/skippit/security/config/AuthenticationRequestGuardTest.java: acceptsOnlyMarkedRequestsFromAnExactAllowedOrigin) -> Accept marked request
# expects: a PUT with the marker 1 and an allowed origin passes the guard (src/test/java/com/skippit/security/config/AuthenticationRequestGuardTest.java: acceptsOnlyMarkedRequestsFromAnExactAllowedOrigin) -> Accept marked request
# expects: a POST without the marker is refused with 403 (src/test/java/com/skippit/security/config/AuthenticationRequestGuardTest.java: acceptsOnlyMarkedRequestsFromAnExactAllowedOrigin) -> Refuse bad marker or origin
# expects: a POST with the marker true instead of 1 is refused (src/test/java/com/skippit/security/config/AuthenticationRequestGuardTest.java: acceptsOnlyMarkedRequestsFromAnExactAllowedOrigin) -> Refuse bad marker or origin
# expects: a POST without an Origin header is refused (src/test/java/com/skippit/security/config/AuthenticationRequestGuardTest.java: acceptsOnlyMarkedRequestsFromAnExactAllowedOrigin) -> Refuse bad marker or origin
# expects: a POST with the origin null is refused (src/test/java/com/skippit/security/config/AuthenticationRequestGuardTest.java: acceptsOnlyMarkedRequestsFromAnExactAllowedOrigin) -> Refuse bad marker or origin
# expects: a POST from a foreign origin is refused (src/test/java/com/skippit/security/config/AuthenticationRequestGuardTest.java: acceptsOnlyMarkedRequestsFromAnExactAllowedOrigin) -> Refuse bad marker or origin
# expects: an allowed origin with a trailing slash is refused (src/test/java/com/skippit/security/config/AuthenticationRequestGuardTest.java: acceptsOnlyMarkedRequestsFromAnExactAllowedOrigin) -> Refuse bad marker or origin
# expects: an allowed origin with another scheme is refused (src/test/java/com/skippit/security/config/AuthenticationRequestGuardTest.java: acceptsOnlyMarkedRequestsFromAnExactAllowedOrigin) -> Refuse bad marker or origin
# expects: a DELETE under /authentication without marker and origin is refused (src/test/java/com/skippit/security/config/AuthenticationRequestGuardTest.java: acceptsOnlyMarkedRequestsFromAnExactAllowedOrigin) -> Refuse bad marker or origin
# expects: a POST to /authentication itself without marker and origin is refused (src/test/java/com/skippit/security/config/AuthenticationRequestGuardTest.java: acceptsOnlyMarkedRequestsFromAnExactAllowedOrigin) -> Refuse bad marker or origin
# expects: a GET under /authentication needs no marker or origin (src/test/java/com/skippit/security/config/AuthenticationRequestGuardTest.java: acceptsOnlyMarkedRequestsFromAnExactAllowedOrigin) -> Unguarded requests
# expects: an OPTIONS request under /authentication from a foreign origin is not decided by the guard (src/test/java/com/skippit/security/config/AuthenticationRequestGuardTest.java: acceptsOnlyMarkedRequestsFromAnExactAllowedOrigin) -> Unguarded requests
# expects: a POST to /authenticationx and to /api/users is not guarded (src/test/java/com/skippit/security/config/AuthenticationRequestGuardTest.java: acceptsOnlyMarkedRequestsFromAnExactAllowedOrigin) -> Unguarded requests
# expects: in the dev profile any http://localhost:<port> origin passes the guard (AuthenticationRequestGuard.java: doFilterInternal) -> Accept marked request

user=verify-auth-request-guard-u$RANDOM
cleanup() {
  db "delete from skp_refresh_token where user_fk in (select id from skp_user where email like '$user@%'); delete from skp_user_role_assoc where user_fk in (select id from skp_user where email like '$user@%'); with u as (delete from skp_user where email like '$user@%' returning user_details_fk) delete from skp_user_details where id in (select user_details_fk from u)" > /dev/null
}

API=$(env-value SKIPPIT_API_URL)
FRONT=http://localhost:3000
OUT=$EVIDENCE/guard.txt
: > "$OUT"

call() {
  local method=$1 path=$2 origin=$3 marker=$4 body=$5
  local args=(-sS --max-time 20 -X "$method" -D "$body.h" -o "$body" -w '%{http_code}')
  [[ "$origin" == - ]] || args+=(-H "Origin: $origin")
  [[ "$marker" == - ]] || args+=(-H "X-Skippit-Request: $marker")
  curl "${args[@]}" -H 'Content-Type: application/json' --data '{}' "$API$path"
}
probe() {
  status=$(call "$@" "$VERIFY_DIR/g.body")
  echo "$* -> $status $(wc -c < "$VERIFY_DIR/g.body")" >> "$OUT"
}
refused() { probe "$@"; [[ "$status" == 403 ]] || { echo "not refused: $* -> $status" >&2; return 1; }; }
accepted() {
  probe "$@"
  if [[ "$status" == 403 && ( ! -s "$VERIFY_DIR/g.body" || "$(cat "$VERIFY_DIR/g.body")" == *'Invalid CORS'* ) ]]; then echo "refused: $* -> $status" >&2; return 1; fi
}
unguarded() { probe "$@"; if [[ "$status" == 403 && ! -s "$VERIFY_DIR/g.body" ]]; then echo "guarded: $* -> $status" >&2; return 1; fi; }

id=$(account $user user)

step "Accept marked request" "A POST and a PUT under /authentication with marker 1 and an allowed origin pass the guard, and so does any localhost port in dev."
accepted POST /authentication/token "$FRONT" 1
accepted PUT "/authentication/confirm?token=verify-auth-request-guard-none" "$FRONT" 1
accepted POST /authentication/token http://localhost:4567 1

step "Refuse bad marker or origin" "Every POST, PUT or DELETE under /authentication without the marker 1 and an exact allowed origin gets an empty 403."
refused POST /authentication/token "$FRONT" -
refused POST /authentication/token "$FRONT" true
refused POST /authentication/token - 1
refused POST /authentication/token null 1
refused POST /authentication/token https://evil.example 1
refused POST /authentication/token "$FRONT/" 1
refused POST /authentication/token https://localhost:3000 1
refused DELETE /authentication/x - -
refused POST /authentication - -

step "Unguarded requests" "GET, OPTIONS and routes outside /authentication are not decided by the guard."
unguarded GET /authentication/token - -
unguarded OPTIONS /authentication/token https://evil.example -
unguarded POST /authenticationx - -
unguarded POST /api/users - -

step "Cors origins" "For /api/user, /authentication/token and /authentication/refresh the configured origin reaches the endpoint and a foreign origin gets 403 Invalid CORS request."
for path in /api/user /authentication/token /authentication/refresh; do
  status=$(call POST "$path" "$FRONT" 1 "$VERIFY_DIR/c.body")
  echo "POST $path $FRONT -> $status $(head -c 80 "$VERIFY_DIR/c.body")" >> "$OUT"
  grep -qi "^access-control-allow-origin: $FRONT" "$VERIFY_DIR/c.body.h"
  if grep -q 'Invalid CORS request' "$VERIFY_DIR/c.body"; then echo "trusted origin was refused by CORS on $path" >&2; exit 1; fi
  status=$(call POST "$path" https://untrusted.example 1 "$VERIFY_DIR/c.body")
  echo "POST $path https://untrusted.example -> $status $(head -c 80 "$VERIFY_DIR/c.body")" >> "$OUT"
  test "$status" = 403
  grep -q 'Invalid CORS request' "$VERIFY_DIR/c.body"
  if grep -qi '^access-control-allow-origin' "$VERIFY_DIR/c.body.h"; then echo "foreign origin got an allow-origin header on $path" >&2; exit 1; fi
done

step "Refuse same-origin request" "A revoke carrying a real refresh cookie, the marker and the API's own 127.0.0.1 origin gets 403 with no Set-Cookie and keeps the token row."
refresh=$(db "select token from skp_refresh_token where user_fk = $id order by expiration desc limit 1")
test -n "$refresh"
status=$(curl -sS --max-time 20 -X POST -D "$VERIFY_DIR/r.h" -o "$VERIFY_DIR/r.body" -w '%{http_code}' \
  -H "Origin: http://127.0.0.1:${API##*:}" -H 'X-Skippit-Request: 1' --cookie "refresh_token=$refresh" "$API/authentication/revoke")
cp "$VERIFY_DIR/r.h" "$EVIDENCE/revoke-headers.txt"
test "$status" = 403
if grep -qi '^set-cookie' "$VERIFY_DIR/r.h"; then echo "Set-Cookie on a refused revoke" >&2; exit 1; fi
test "$(db "select count(*) from skp_refresh_token where token = '$refresh'")" = 1

step "Preflight without marker" "An OPTIONS preflight for /authentication/refresh with no cookie and no marker answers 200 for the frontend with credentials allowed."
curl -sS --max-time 20 -X OPTIONS -D "$VERIFY_DIR/p.h" -o /dev/null \
  -H "Origin: $FRONT" -H 'Access-Control-Request-Method: POST' -H 'Access-Control-Request-Headers: content-type,x-skippit-request' "$API/authentication/refresh"
cp "$VERIFY_DIR/p.h" "$EVIDENCE/preflight-refresh.txt"
head -1 "$VERIFY_DIR/p.h" | grep -q ' 200'
grep -qi "^access-control-allow-origin: $FRONT" "$VERIFY_DIR/p.h"
grep -qi '^access-control-allow-credentials: true' "$VERIFY_DIR/p.h"

step "Preflight headers" "A preflight for PUT /api/user/bookings may ask for authorization and timezone; a preflight asking for x-unlisted gets 403."
curl -sS --max-time 20 -X OPTIONS -D "$VERIFY_DIR/t.h" -o /dev/null \
  -H "Origin: $FRONT" -H 'Access-Control-Request-Method: PUT' -H 'Access-Control-Request-Headers: authorization,timezone' "$API/api/user/bookings"
head -1 "$VERIFY_DIR/t.h" | grep -q ' 200'
grep -qi '^access-control-allow-headers:.*timezone' "$VERIFY_DIR/t.h"
status=$(curl -sS --max-time 20 -X OPTIONS -o /dev/null -w '%{http_code}' \
  -H "Origin: $FRONT" -H 'Access-Control-Request-Method: GET' -H 'Access-Control-Request-Headers: x-unlisted' "$API/api/user/bookings")
echo "preflight x-unlisted -> $status" >> "$OUT"
test "$status" = 403

