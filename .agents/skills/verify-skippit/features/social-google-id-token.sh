# A mobile app user signs in with the ID token of Google's native SDK, and is registered on the first sign-in.
# touches: src/main/java/com/skippit/security/rest/GoogleRest.java src/main/java/com/skippit/security/service/IdTokenVerifier.java src/main/java/com/skippit/security/model/IdTokenDto.java src/main/java/com/skippit/security/service/SocialAuthService.java src/main/java/com/skippit/config/SkippitProperties.java local-stack/stubs/google/server.py local-stack/stubs/idtoken.py
# covers: POST /authentication/google/id-token
# expects: a valid Google ID token for an allowed client ID registers an active user with the token's Google id, email and names, and keeps only self-assignable roles (GoogleRest.java: idToken; IdTokenVerifier.java: verify; SocialAuthService.java: login) -> First sign-in registers
# expects: a second sign-in with the same Google id signs in the same user (SocialAuthService.java: login) -> Second sign-in
# expects: ID tokens for each configured audience (web, iOS and Android client IDs) are accepted (IdTokenVerifier.java: IdTokenVerifier; GoogleRest.java: GoogleRest) -> Second sign-in
# expects: a verified email matches the account that confirmed it, an unverified one does not (GoogleRest.java: idToken; IdTokenVerifier.java: isTrue) -> Email match
# expects: in native mode the sign-in returns the refresh token in the body and sets no cookie (AuthenticationService.java: generateJWTResponse) -> Native mode
# expects: a token for another client ID, from another issuer, expired, or with a forged signature answers 404 social.google.user.not.found and registers nobody (IdTokenVerifier.java: verify) -> Refuse bad tokens
# expects: a body without idToken is refused with 400 (IdTokenDto.java: IdTokenDto) -> Refuse bad tokens

p=verify-social-gid
sub="2${$}${RANDOM}" email="$p-$$@example.test" match=$p-match
cleanup() {
  db "update skp_user set google_id = null, google_email = null where email = '$match@example.test'" > /dev/null || true
  db "delete from skp_refresh_token where user_fk in (select id from skp_user where google_email like '$p-%'); delete from skp_user_role_assoc where user_fk in (select id from skp_user where google_email like '$p-%'); with u as (delete from skp_user where google_email like '$p-%' returning user_details_fk) delete from skp_user_details where id in (select user_details_fk from u)" > /dev/null || true
}
cleanup

mint() { curl -sS --max-time 10 -X POST "localhost:$GOOGLE_STUB_PORT/stub/id-token" -d "$1" | jq -er .idToken; }
login() { api --expect "${2:-200}" --json "$(jq -nc --arg t "$1" '{idToken: $t, roles: ["role.business", "role.admin"]}')" POST /authentication/google/id-token; }
claims() { jq -nc --arg s "$1" --arg e "$2" --argjson v "${3:-true}" --arg a "${4:-skippit-dev-ios}" '{sub: $s, email: $e, email_verified: $v, given_name: "Gid", family_name: "Native", aud: $a}'; }
users_of() { db "select count(*) from skp_user where google_id = '$1'"; }

step "First sign-in registers" "A minted Google ID token signs in, registering one active user with the Google id, email and names, the business role but not admin."
login "$(mint "$(claims "$sub" "$email")")" > "$EVIDENCE/first.json"
jq -e '(.access_token | length) > 20 and .id_token.id != null' "$EVIDENCE/first.json" > /dev/null
db "select u.status, u.google_email, d.first_name, d.last_name from skp_user u join skp_user_details d on d.id = u.user_details_fk where u.google_id = '$sub'" > "$EVIDENCE/first-user.txt"
test "$(cat "$EVIDENCE/first-user.txt")" = "ACTIVE|$email|Gid|Native"
test "$(db "select string_agg(r.code, ',' order by r.code) from skp_user_role_assoc a join skp_role r on r.id = a.role_fk join skp_user u on u.id = a.user_fk where u.google_id = '$sub'")" = "role.business"

step "Second sign-in" "Signing in again with tokens for the web and Android client IDs reaches the same single user."
uid=$(jq -er .id_token.id "$EVIDENCE/first.json")
login "$(mint "$(claims "$sub" "$email" true 917568365304-lsl48p07l8hn6pkdv2apmmfcke42uv4l.apps.googleusercontent.com)")" | jq -e --argjson u "$uid" '.id_token.id == $u' > /dev/null
login "$(mint "$(claims "$sub" "$email" true skippit-dev-android)")" | jq -e --argjson u "$uid" '.id_token.id == $u' > /dev/null
test "$(users_of "$sub")" = 1

step "Email match" "A token with the verified email of a confirmed account signs into that account; the same email unverified registers a separate user."
mid=$(account $match user)
login "$(mint "$(claims "1$sub" "$match@example.test")")" | jq -e --argjson u "$mid" '.id_token.id == $u' > /dev/null
test "$(db "select google_id from skp_user where id = $mid")" = "1$sub"
login "$(mint "$(claims "3$sub" "$match@example.test" false)")" | jq -e --argjson u "$mid" '.id_token.id != $u' > /dev/null
test "$(users_of "3$sub")" = 1
db "update skp_user set google_email = '$p-unverified-$$@example.test' where google_id = '3$sub'" > /dev/null

step "Native mode" "With X-Skippit-Client: native and no Origin the sign-in returns the refresh token in the body and no Set-Cookie."
status=$(curl -sS --max-time 20 -D "$EVIDENCE/native.h" -o "$EVIDENCE/native.json" -w '%{http_code}' -X POST -H 'X-Skippit-Client: native' -H 'X-Skippit-Request: 1' \
  -H 'Content-Type: application/json' --data "$(jq -nc --arg t "$(mint "$(claims "$sub" "$email")")" '{idToken: $t}')" "$(env-value SKIPPIT_API_URL)/authentication/google/id-token")
test "$status" = 200
jq -e '(.refresh_token | length) > 20' "$EVIDENCE/native.json" > /dev/null
if grep -qi '^set-cookie' "$EVIDENCE/native.h"; then echo "native sign-in set a cookie" >&2; exit 1; fi

step "Refuse bad tokens" "Tokens for another client ID, another issuer, expired or with a forged signature answer 404 social.google.user.not.found and register nobody; no idToken answers 400."
other=$(mint "$(claims "4$sub" "$email" true someone-else.apps.googleusercontent.com)")
issuer=$(mint "$(claims "4$sub" "$email" | jq -c '. + {iss: "https://evil.example"}')")
expired=$(mint "$(claims "4$sub" "$email" | jq -c ". + {exp: $(($(date +%s) - 3600))}")")
valid=$(mint "$(claims "$sub" "$email")")
forged="${valid%%.*}.$(claims "4$sub" "$email" | base64 -w0 | tr '+/' '-_' | tr -d '=').${valid##*.}"
for token in "$other" "$issuer" "$expired" "$forged" not-a-jwt; do
  login "$token" 404 | jq -e '.error == "social.google.user.not.found"' > /dev/null
done
api --expect 400 --json '{}' POST /authentication/google/id-token > "$EVIDENCE/no-token.json"
test "$(users_of "4$sub")" = 0
echo "wrong audience, wrong issuer, expired, forged and malformed tokens -> 404 social.google.user.not.found" > "$EVIDENCE/refusals.txt"
