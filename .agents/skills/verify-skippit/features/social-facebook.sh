# A visitor signs in with Facebook (creating or finding an account), and a signed-in user links their account to Facebook.
# touches: src/main/java/com/skippit/security/rest/FacebookRest.java src/main/java/com/skippit/security/service/SocialAuthService.java src/main/java/com/skippit/security/service/AuthenticationService.java src/main/java/com/skippit/user/RegisterService.java src/main/java/com/skippit/user/UserService.java
# covers: POST /authentication/facebook/login, POST /authentication/facebook/link
# expects: a login with a Facebook token creates a new active account from the Facebook profile, with its first and last name, the Facebook id and email, and answers a bearer token and id token (FacebookRest.java: login, callFacebook; SocialAuthService.java: login) -> Login creates account
# expects: a second login with the same Facebook profile signs in the same account without creating another (FacebookRest.java: login; SocialAuthService.java: login) -> Login again
# expects: a new account gets only the self-assignable roles asked for, and no role when none is asked (FacebookRest.java: login; SocialAuthService.java: login) -> Login creates account, Login with roles
# expects: a link without a signed-in user is refused with 403 (FacebookRest.java: link) -> Refuse anonymous link
# expects: linking a Facebook profile that belongs to another account is refused with 409 and changes nothing (SocialAuthService.java: link) -> Refuse conflict
# expects: a signed-in user links Facebook: the Facebook id and email are stored on their own account, also when linked again (FacebookRest.java: link, callFacebook; SocialAuthService.java: link) -> Link
# expects: a login with a Facebook profile already linked to an account signs in that account (SocialAuthService.java: login) -> Login linked account
# expects: a Facebook answer without a profile id gives 404 social.facebook.user.not.found on login and 404 on link (FacebookRest.java: callFacebook; SocialAuthService.java: login, link) -> Refuse missing profile
# expects: a Facebook profile without an email is not treated as verified, so no account is found by email (FacebookRest.java: callFacebook) -> Profile without email
# shares: facebook-user: the one stub Facebook profile, its id and email

purge() {
  db "with u as (select id, user_details_fk d from skp_user where facebook_id = '200000000000001' and email is null), r as (delete from skp_user_role_assoc where user_fk in (select id from u)), t as (delete from skp_refresh_token where user_fk in (select id from u)), x as (delete from skp_user where id in (select id from u)) delete from skp_user_details where id in (select d from u)" > /dev/null
  db "update skp_user set facebook_id = null, facebook_email = null where email = 'verify-social-facebook-owner@example.test'" > /dev/null
}
drop_native() {
  db "update skp_user set facebook_id = null, facebook_email = null, status = 'DELETED', email = 'verify-social-facebook-gone-' || id || '@example.test' where lower(email) = 'facebook.user@example.test'" > /dev/null
}
cleanup() {
  purge || true
  drop_native || true
}

owner=$(account verify-social-facebook-owner user)
drop_native
purge
body='{"fbAccessToken":"verify-social-facebook-token"}'

step "Login creates account" "A login without roles creates an active account from the Facebook profile with the Facebook id, email and name, and answers a bearer token and id token; the account has no role."
first=$(api --json "$body" POST /authentication/facebook/login)
echo "$first" | jq '{token_type, scope, id_token}' > "$EVIDENCE/login-first.json"
jq -e '.token_type == "Bearer" and .scope == "token idtoken" and (.access_token | length) > 0 and (.id_token.id | type) == "number"' <<< "$first" > /dev/null
id=$(jq -r .id_token.id <<< "$first")
row=$(db "select count(*), max(u.status), max(u.facebook_email), max(d.first_name), max(d.last_name), max(u.password), bool_and(u.email is null) from skp_user u join skp_user_details d on d.id = u.user_details_fk where u.facebook_id = '200000000000001'")
echo "$row" > "$EVIDENCE/row-first.txt"
test "$row" = "1|ACTIVE|facebook.user@example.test|Fiona|Facebook|SOCIAL_PASSWORD_SSO|t"
test "$(db "select count(*) from skp_user_role_assoc where user_fk = $id")" = 0

step "Login again" "A second login with the same Facebook profile signs in the same account and creates no other."
again=$(api --json "$body" POST /authentication/facebook/login)
test "$(jq -r .id_token.id <<< "$again")" = "$id"
test "$(db "select count(*) from skp_user where facebook_id = '200000000000001'")" = 1

step "Login with roles" "A login for a new account with the roles business and admin gives it the business role only."
purge
withroles=$(api --json '{"fbAccessToken":"verify-social-facebook-token","roles":["role.business","role.admin"]}' POST /authentication/facebook/login)
id=$(jq -r .id_token.id <<< "$withroles")
test "$(db "select string_agg(role_fk::text, ',' order by role_fk) from skp_user_role_assoc where user_fk = $id")" = 2

step "Refuse anonymous link" "A link request without a signed-in user is refused with 403."
api --expect 403 --json "$body" POST /authentication/facebook/link > /dev/null

step "Refuse conflict" "Linking the Facebook profile that already belongs to the account created by the login is refused with 409 and the signed-in account stays unlinked."
api --as verify-social-facebook-owner --expect 409 --json "$body" POST /authentication/facebook/link > /dev/null
test "$(db "select coalesce(facebook_id, '') from skp_user where id = $owner")" = ""

step "Link" "After the Facebook-only account is gone, the signed-in user links Facebook; their account stores the Facebook id and email, and linking again keeps them."
purge
api --as verify-social-facebook-owner --json "$body" POST /authentication/facebook/link > /dev/null
test "$(db "select facebook_id || '|' || facebook_email from skp_user where id = $owner")" = "200000000000001|facebook.user@example.test"
api --as verify-social-facebook-owner --json "$body" POST /authentication/facebook/link > /dev/null
test "$(db "select facebook_id || '|' || facebook_email from skp_user where id = $owner")" = "200000000000001|facebook.user@example.test"
echo "owner=$owner" > "$EVIDENCE/link.txt"

step "Login linked account" "A login with the linked Facebook profile signs in the linked account and creates no new one."
linked=$(api --json "$body" POST /authentication/facebook/login)
test "$(jq -r .id_token.id <<< "$linked")" = "$owner"
test "$(db "select count(*) from skp_user where facebook_id = '200000000000001'")" = 1

step "Refuse missing profile" "A Facebook answer without a profile id gives 404 social.facebook.user.not.found on login, 404 on link, creates no account and links nothing."
purge
test "$(api --expect 404 --json '{"fbAccessToken":"stub-facebook-no-profile"}' POST /authentication/facebook/login | jq -r .error)" = social.facebook.user.not.found
api --as verify-social-facebook-owner --expect 404 --json '{"fbAccessToken":"stub-facebook-no-profile"}' POST /authentication/facebook/link > /dev/null
test "$(db "select count(*) from skp_user where facebook_id = '200000000000001'")" = 0
test "$(db "select coalesce(facebook_id, '') from skp_user where id = $owner")" = ""

step "Profile without email" "A Facebook profile without an email is not matched to the native account with the Facebook stub's email: the login creates a separate account with no email, and the native account keeps no Facebook link."
api --json '{"email":"facebook.user@example.test","firstName":"Verify","lastName":"social-facebook","password":"Verify-pass-1","passwordRepeat":"Verify-pass-1","acceptTerms":true,"roles":["role.user"]}' POST /authentication/register > /dev/null
native_id=$(db "select id from skp_user where lower(email) = 'facebook.user@example.test' and status <> 'DELETED'")
test -n "$native_id"
noemail=$(api --json '{"fbAccessToken":"stub-facebook-no-email"}' POST /authentication/facebook/login)
echo "$noemail" | jq '{token_type, scope, id_token}' > "$EVIDENCE/login-no-email.json"
new_id=$(jq -er .id_token.id <<< "$noemail")
test "$new_id" != "$native_id"
row=$(db "select email is null, facebook_id, facebook_email is null from skp_user where id = $new_id")
echo "$row" > "$EVIDENCE/row-no-email.txt"
test "$row" = "t|200000000000001|t"
test "$(db "select coalesce(facebook_id, '') from skp_user where id = $native_id")" = ""
