# An iPhone user who declined tracking signs in with the OpenID token of Facebook Limited Login.
# touches: src/main/java/com/skippit/security/rest/FacebookRest.java src/main/java/com/skippit/security/service/IdTokenVerifier.java local-stack/stubs/facebook/server.py
# covers: POST /authentication/facebook/id-token
# expects: a Limited Login token for the app ID registers an active user with the token's Facebook id, email and names (FacebookRest.java: idToken; IdTokenVerifier.java: verify) -> First sign-in registers
# expects: a second sign-in with the same Facebook id reaches the same user (SocialAuthService.java: login) -> Second sign-in
# expects: a token's email counts as verified and matches the confirmed account; a token without email registers a user without email (FacebookRest.java: idToken) -> Email match
# expects: a token for another app ID or from another issuer answers 404 social.facebook.user.not.found (IdTokenVerifier.java: verify; FacebookRest.java: FacebookRest) -> Refuse bad tokens

p=verify-social-fbl
sub="3${$}${RANDOM}" email="$p-$$@example.test" match=$p-match
cleanup() {
  db "update skp_user set facebook_id = null, facebook_email = null where email = '$match@example.test'" > /dev/null || true
  db "delete from skp_refresh_token where user_fk in (select id from skp_user where facebook_id like '%$sub'); delete from skp_user_role_assoc where user_fk in (select id from skp_user where facebook_id like '%$sub'); with u as (delete from skp_user where facebook_id like '%$sub' returning user_details_fk) delete from skp_user_details where id in (select user_details_fk from u)" > /dev/null || true
}

mint() { curl -sS --max-time 10 -X POST "localhost:$FACEBOOK_STUB_PORT/stub/id-token" -d "$1" | jq -er .idToken; }
claims() { jq -nc --arg s "$1" --arg e "$2" '{sub: $s, given_name: "Lim", family_name: "Ited"} + (if $e == "" then {email: null} else {email: $e} end)'; }
login() { api --expect "${2:-200}" --json "$(jq -nc --arg t "$1" '{idToken: $t, roles: ["role.user"]}')" POST /authentication/facebook/id-token; }

step "First sign-in registers" "A Limited Login token signs in, registering one active user with the Facebook id, email and names."
login "$(mint "$(claims "$sub" "$email")")" > "$EVIDENCE/first.json"
jq -e '(.access_token | length) > 20 and .id_token.id != null' "$EVIDENCE/first.json" > /dev/null
db "select u.status, u.facebook_email, d.first_name, d.last_name from skp_user u join skp_user_details d on d.id = u.user_details_fk where u.facebook_id = '$sub'" > "$EVIDENCE/first-user.txt"
test "$(cat "$EVIDENCE/first-user.txt")" = "ACTIVE|$email|Lim|Ited"

step "Second sign-in" "Signing in again with the same Facebook id reaches the same single user."
login "$(mint "$(claims "$sub" "$email")")" | jq -e --argjson u "$(jq -er .id_token.id "$EVIDENCE/first.json")" '.id_token.id == $u' > /dev/null
test "$(db "select count(*) from skp_user where facebook_id = '$sub'")" = 1

step "Email match" "A token with a confirmed account's email signs into it; a token without email registers a user with no email."
mid=$(account $match user)
login "$(mint "$(claims "1$sub" "$match@example.test")")" | jq -e --argjson u "$mid" '.id_token.id == $u' > /dev/null
test "$(db "select facebook_id from skp_user where id = $mid")" = "1$sub"
login "$(mint "$(claims "2$sub" "")")" | jq -e --argjson u "$mid" '.id_token.id != $u' > /dev/null
test "$(db "select coalesce(facebook_email, 'none') from skp_user where facebook_id = '2$sub'")" = none

step "Refuse bad tokens" "Tokens for another app ID or another issuer answer 404 social.facebook.user.not.found and register nobody."
for extra in '{aud: "111111111111111"}' '{iss: "https://evil.example"}'; do
  login "$(mint "$(claims "4$sub" "$email" | jq -c ". + $extra")")" 404 | jq -e '.error == "social.facebook.user.not.found"' > /dev/null
done
test "$(db "select count(*) from skp_user where facebook_id = '4$sub'")" = 0
echo "other app ID and other issuer tokens -> 404 social.facebook.user.not.found" > "$EVIDENCE/refusals.txt"
