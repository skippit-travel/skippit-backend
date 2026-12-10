# A mobile app user signs in with Apple, sending Apple's identity token and, on the first sign-in, the name Apple gave the app.
# touches: src/main/java/com/skippit/security/rest/AppleRest.java src/main/java/com/skippit/security/service/IdTokenVerifier.java src/main/java/com/skippit/security/model/AppleDto.java src/main/java/com/skippit/user/Credentials.java src/main/java/com/skippit/user/UserService.java src/main/java/com/skippit/user/UserRepository.java src/main/resources/db/migration/V12__apple_login.sql src/main/java/com/skippit/user/AuthProvider.java local-stack/stubs/apple/server.py
# covers: POST /authentication/apple/id-token
# expects: the first sign-in registers an active user with the Apple id, the private relay email and the name the app sends (AppleRest.java: idToken; Credentials.java: setSocialId, setSocialEmail; SocialAuthService.java: login) -> First sign-in registers
# expects: a later sign-in finds the user by Apple id and keeps the stored name, even when the app sends another one (UserService.java: findBySocial; AuthenticationService.java: findOrCreateSocialUser) -> Second sign-in
# expects: email_verified as the string "true" lets the email match the confirmed account, and "false" does not (IdTokenVerifier.java: isTrue) -> Email match
# expects: email_verified as a boolean is read the same way (IdTokenVerifier.java: isTrue) -> Email match
# expects: an Apple user's username is the Apple email when the account has no main email (Credentials.java: getUsername) -> First sign-in registers
# expects: a token for another bundle ID, from another issuer or expired answers 404 social.apple.user.not.found; no idToken answers 400 (IdTokenVerifier.java: verify; AppleRest.java: AppleRest; AppleDto.java: AppleDto) -> Refuse bad tokens

p=verify-social-apple
sub="000001.$p.$$$RANDOM" relay="$p-$$@privaterelay.appleid.com" match=$p-match
cleanup() {
  db "update skp_user set apple_id = null, apple_email = null where email = '$match@example.test'" > /dev/null || true
  db "delete from skp_refresh_token where user_fk in (select id from skp_user where apple_id like '%.$p.%'); delete from skp_user_role_assoc where user_fk in (select id from skp_user where apple_id like '%.$p.%'); with u as (delete from skp_user where apple_id like '%.$p.%' returning user_details_fk) delete from skp_user_details where id in (select user_details_fk from u)" > /dev/null || true
}
cleanup

mint() { curl -sS --max-time 10 -X POST "localhost:$APPLE_STUB_PORT/stub/id-token" -d "$1" | jq -er .idToken; }
claims() { jq -nc --arg s "$1" --arg e "$2" --argjson v "${3:-\"true\"}" '{sub: $s, email: $e, email_verified: $v}'; }
login() { api --expect "${3:-200}" --json "$(jq -nc --arg t "$1" --arg f "${2:-}" '{idToken: $t, roles: ["role.user"]} + (if $f == "" then {} else {firstName: $f, lastName: "Apple"} end)')" POST /authentication/apple/id-token; }

step "First sign-in registers" "The first Apple sign-in with a name registers one active user with the Apple id, the relay email and that name, and the token's subject is the relay email."
login "$(mint "$(claims "$sub" "$relay")")" Ada > "$EVIDENCE/first.json"
jq -e '(.access_token | length) > 20 and .id_token.id != null' "$EVIDENCE/first.json" > /dev/null
db "select u.status, u.apple_email, d.first_name, d.last_name from skp_user u join skp_user_details d on d.id = u.user_details_fk where u.apple_id = '$sub'" > "$EVIDENCE/first-user.txt"
test "$(cat "$EVIDENCE/first-user.txt")" = "ACTIVE|$relay|Ada|Apple"
jq -er .access_token "$EVIDENCE/first.json" | cut -d. -f2 | tr '_-' '/+' | base64 -d 2> /dev/null | grep -q "\"sub\":\"$relay\""

step "Second sign-in" "Signing in again, with another name in the body, reaches the same user and keeps the name Ada."
uid=$(jq -er .id_token.id "$EVIDENCE/first.json")
login "$(mint "$(claims "$sub" "$relay")")" Bob | jq -e --argjson u "$uid" '.id_token.id == $u' > /dev/null
test "$(db "select count(*) from skp_user where apple_id = '$sub'")" = 1
test "$(db "select d.first_name from skp_user u join skp_user_details d on d.id = u.user_details_fk where u.apple_id = '$sub'")" = Ada

step "Email match" "email_verified \"true\" and true match the confirmed account with that email; \"false\" registers a separate user."
mid=$(account $match user)
login "$(mint "$(claims "1$sub" "$match@example.test")")" | jq -e --argjson u "$mid" '.id_token.id == $u' > /dev/null
test "$(db "select apple_id from skp_user where id = $mid")" = "1$sub"
login "$(mint "$(claims "2$sub" "$match@example.test" true)")" | jq -e --argjson u "$mid" '.id_token.id == $u' > /dev/null
test "$(db "select apple_id from skp_user where id = $mid")" = "2$sub"
login "$(mint "$(claims "3$sub" "$match@example.test" '"false"')")" | jq -e --argjson u "$mid" '.id_token.id != $u' > /dev/null
test "$(db "select count(*) from skp_user where apple_id = '3$sub'")" = 1

step "Refuse bad tokens" "Tokens for another bundle ID, another issuer or expired answer 404 social.apple.user.not.found and register nobody; no idToken answers 400."
for extra in '{aud: "com.example.other"}' '{iss: "https://evil.example"}' "{exp: $(($(date +%s) - 3600))}"; do
  login "$(mint "$(claims "4$sub" "$relay" | jq -c ". + $extra")")" "" 404 | jq -e '.error == "social.apple.user.not.found"' > /dev/null
done
api --expect 400 --json '{"firstName":"Ada"}' POST /authentication/apple/id-token > "$EVIDENCE/no-token.json"
test "$(db "select count(*) from skp_user where apple_id = '4$sub'")" = 0
echo "other bundle ID, other issuer and expired tokens -> 404 social.apple.user.not.found" > "$EVIDENCE/refusals.txt"
