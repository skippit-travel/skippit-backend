# A visitor starts a sign-in with X (Twitter), signs in with it (creating or finding an account), and a signed-in user links their account to X.
# touches: src/main/java/com/skippit/security/rest/TwitterRest.java src/main/java/com/skippit/security/service/SocialAuthService.java src/main/java/com/skippit/security/service/AuthenticationService.java src/main/java/com/skippit/user/RegisterService.java src/main/java/com/skippit/user/UserService.java
# covers: POST /authentication/twitter/url, POST /authentication/twitter/login, POST /authentication/twitter/link
# expects: the request-token step answers a token, its secret and the X authorization URL, from the login service by default (TwitterRest.java: token) -> Request token
# expects: with context=link the request token comes from the link service, whose callback is the link page (TwitterRest.java: token) -> Request token
# expects: a login with a verifier from X creates a new active account from the X profile, with its first and last name, the X id and email, and answers a bearer token and id token (TwitterRest.java: login, callTwitter; SocialAuthService.java: login) -> Login creates account
# expects: a second login with the same X profile signs in the same account without creating another (TwitterRest.java: login; SocialAuthService.java: login) -> Login again
# expects: a new account gets only the self-assignable roles asked for, and no role when none is asked (TwitterRest.java: login; SocialAuthService.java: login) -> Login creates account, Login with roles
# expects: a link without a signed-in user is refused with 403 (TwitterRest.java: link) -> Refuse anonymous link
# expects: linking an X profile that belongs to another account is refused with 409 and changes nothing (SocialAuthService.java: link) -> Refuse conflict
# expects: a signed-in user links X: the X id and email are stored on their own account, also when linked again (src/test/java/com/skippit/security/rest/SocialCallbackTest.java: twitterLinkExchangesWithTheLinkService; TwitterRest.java: link, callTwitter; SocialAuthService.java: link) -> Link
# expects: a login with an X profile already linked to an account signs in that account (SocialAuthService.java: login) -> Login linked account
# expects: an X answer without a profile id gives 404 social.twitter.user.not.found on login and 404 on link (SocialAuthService.java: login, link) -> No profile id
# expects: an X profile without an email is not treated as verified, so no account is found by email (TwitterRest.java: callTwitter) -> No email
# shares: twitter-user: the one stub X profile, its id and email

purge() {
  db "with u as (select id, user_details_fk d from skp_user where twitter_id = '300000000000000001' and email is null), r as (delete from skp_user_role_assoc where user_fk in (select id from u)), t as (delete from skp_refresh_token where user_fk in (select id from u)), x as (delete from skp_user where id in (select id from u)) delete from skp_user_details where id in (select d from u)" > /dev/null
  db "update skp_user set twitter_id = null, twitter_email = null where email = 'verify-social-twitter-owner@example.test'" > /dev/null
}
cleanup() {
  purge || true
}

owner=$(account verify-social-twitter-owner user)
purge
decode() { (tr '_-' '/+' | base64 -d 2> /dev/null || true); }

step "Request token" "Starting a sign-in answers a token, its secret and the authorization URL; the link context answers another token whose callback is the link page."
login_url=$(api POST /authentication/twitter/url)
echo "$login_url" > "$EVIDENCE/url-login.json"
jq -e '.tokenSecret == "stub-x-request-secret" and (.token | length) > 0 and (. as $r | $r.authUrl | endswith("/oauth/authorize?oauth_token=" + $r.token))' <<< "$login_url" > /dev/null
test "$(jq -r .token <<< "$login_url" | decode | sed 's|.*/||')" = "twitter"
other=$(api POST '/authentication/twitter/url?context=other')
test "$(jq -r .token <<< "$other")" = "$(jq -r .token <<< "$login_url")"
link_url=$(api POST '/authentication/twitter/url?context=link')
echo "$link_url" > "$EVIDENCE/url-link.json"
jq -e '.tokenSecret == "stub-x-request-secret" and (. as $r | $r.authUrl | endswith("/oauth/authorize?oauth_token=" + $r.token))' <<< "$link_url" > /dev/null
test "$(jq -r .token <<< "$link_url" | decode | sed 's|.*/auth/||')" = "link/twitter"
test "$(jq -r .token <<< "$login_url" | decode | sed 's|.*/auth/||')" = "login/twitter"
login_body=$(jq -c '{token, tokenSecret, oauthVerifier: "stub-x-verifier"}' <<< "$login_url")
link_body=$(jq -c '{token, tokenSecret, oauthVerifier: "stub-x-verifier"}' <<< "$link_url")

step "Login creates account" "A login without roles creates an active account from the X profile with the X id, email and name, and answers a bearer token and id token; the account has no role."
first=$(api --json "$login_body" POST /authentication/twitter/login)
echo "$first" | jq '{token_type, scope, id_token}' > "$EVIDENCE/login-first.json"
jq -e '.token_type == "Bearer" and .scope == "token idtoken" and (.access_token | length) > 0 and (.id_token.id | type) == "number"' <<< "$first" > /dev/null
id=$(jq -r .id_token.id <<< "$first")
row=$(db "select count(*), max(u.status), max(u.twitter_email), max(d.first_name), max(d.last_name), max(u.password), bool_and(u.email is null) from skp_user u join skp_user_details d on d.id = u.user_details_fk where u.twitter_id = '300000000000000001'")
echo "$row" > "$EVIDENCE/row-first.txt"
test "$row" = "1|ACTIVE|x.user@example.test|Xavier|Ex|SOCIAL_PASSWORD_SSO|t"
test "$(db "select count(*) from skp_user_role_assoc where user_fk = $id")" = 0

step "Login again" "A second login with the same X profile signs in the same account and creates no other."
again=$(api --json "$login_body" POST /authentication/twitter/login)
test "$(jq -r .id_token.id <<< "$again")" = "$id"
test "$(db "select count(*) from skp_user where twitter_id = '300000000000000001'")" = 1

step "Login with roles" "A login for a new account with the roles business and admin gives it the business role only."
purge
withroles=$(api --json "$(jq -c '. + {roles: ["role.business", "role.admin"]}' <<< "$login_body")" POST /authentication/twitter/login)
id=$(jq -r .id_token.id <<< "$withroles")
test "$(db "select string_agg(role_fk::text, ',' order by role_fk) from skp_user_role_assoc where user_fk = $id")" = 2

step "Refuse anonymous link" "A link request without a signed-in user is refused with 403."
api --expect 403 --json "$link_body" POST /authentication/twitter/link > /dev/null

step "Refuse conflict" "Linking the X profile that already belongs to the account created by the login is refused with 409 and the signed-in account stays unlinked."
api --as verify-social-twitter-owner --expect 409 --json "$link_body" POST /authentication/twitter/link > /dev/null
test "$(db "select coalesce(twitter_id, '') from skp_user where id = $owner")" = ""

step "Link" "After the X-only account is gone, the signed-in user links X; their account stores the X id and email, and linking again keeps them."
purge
api --as verify-social-twitter-owner --json "$link_body" POST /authentication/twitter/link > /dev/null
test "$(db "select twitter_id || '|' || twitter_email from skp_user where id = $owner")" = "300000000000000001|x.user@example.test"
api --as verify-social-twitter-owner --json "$link_body" POST /authentication/twitter/link > /dev/null
test "$(db "select twitter_id || '|' || twitter_email from skp_user where id = $owner")" = "300000000000000001|x.user@example.test"
echo "owner=$owner" > "$EVIDENCE/link.txt"

step "Login linked account" "A login with the linked X profile signs in the linked account and creates no new one."
linked=$(api --json "$login_body" POST /authentication/twitter/login)
test "$(jq -r .id_token.id <<< "$linked")" = "$owner"
test "$(db "select count(*) from skp_user where twitter_id = '300000000000000001'")" = 1

step "No profile id" "An X answer without a profile id gives 404 social.twitter.user.not.found on login and 404 on link, and creates or changes nothing."
purge
noprofile_body=$(jq -c '.oauthVerifier = "stub-x-no-profile"' <<< "$login_body")
noprofile_link_body=$(jq -c '.oauthVerifier = "stub-x-no-profile"' <<< "$link_body")
refused=$(api --expect 404 --json "$noprofile_body" POST /authentication/twitter/login)
echo "$refused" > "$EVIDENCE/login-no-profile.json"
test "$(jq -r '.error // .message // .' <<< "$refused")" != ""
grep -q 'social.twitter.user.not.found' <<< "$refused"
test "$(db "select count(*) from skp_user where twitter_id = '300000000000000001'")" = 0
api --as verify-social-twitter-owner --expect 404 --json "$noprofile_link_body" POST /authentication/twitter/link > /dev/null
test "$(db "select coalesce(twitter_id, '') from skp_user where id = $owner")" = ""

step "No email" "An X profile without an email is not verified: a login creates a new account with no email and no stored X email instead of finding one by email, and a link stores the X id with no email."
noemail_body=$(jq -c '.oauthVerifier = "stub-x-no-email"' <<< "$login_body")
noemail_link_body=$(jq -c '.oauthVerifier = "stub-x-no-email"' <<< "$link_body")
noemail=$(api --json "$noemail_body" POST /authentication/twitter/login)
echo "$noemail" | jq '{token_type, scope, id_token}' > "$EVIDENCE/login-no-email.json"
noemail_id=$(jq -r .id_token.id <<< "$noemail")
row=$(db "select count(*), max(u.status), bool_and(u.email is null), bool_and(u.twitter_email is null) from skp_user u where u.twitter_id = '300000000000000001'")
echo "$row" > "$EVIDENCE/row-no-email.txt"
test "$row" = "1|ACTIVE|t|t"
test "$(db "select count(*) from skp_user where id = $noemail_id and twitter_id = '300000000000000001'")" = 1
purge
api --as verify-social-twitter-owner --json "$noemail_link_body" POST /authentication/twitter/link > /dev/null
test "$(db "select twitter_id || '|' || coalesce(twitter_email, 'null') from skp_user where id = $owner")" = "300000000000000001|null"
