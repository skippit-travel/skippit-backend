# A signed-in user links their Google profile to their account.
# touches: src/main/java/com/skippit/security/rest/GoogleRest.java src/main/java/com/skippit/security/service/SocialAuthService.java
# covers: POST /authentication/google/link
# expects: linking exchanges the code with the link service and stores the Google id and email on the signed-in user (src/test/java/com/skippit/security/rest/SocialCallbackTest.java: googleLinkExchangesWithTheLinkService; GoogleRest.java: link; SocialAuthService.java: link) -> Link Google
# expects: linking is refused with 403 without a token (GoogleRest.java: link) -> Refuse anonymous
# expects: linking a Google profile that belongs to another user answers 409 and leaves the other user's link alone (SocialAuthService.java: link) -> Refuse a taken profile
# expects: linking the same profile again by the user that owns it succeeds (SocialAuthService.java: link) -> Link again
# expects: linking a profile that Google refuses answers 404 (SocialAuthService.java: link) -> Refuse a refused profile
# shares: google-user: the one Google stub profile, whose id and email every Google login and link lands on

STUB_ID=100000000000000000001
STUB_EMAIL=google.user@example.test
owner=verify-social-google-link-owner
other=verify-social-google-link-other

cleanup() {
  db "update skp_user set google_id = null, google_email = null where google_id = '$STUB_ID' or lower(email) in ('$owner@example.test', '$other@example.test')" > /dev/null
  account --delete $owner || true
  account --delete $other || true
}
db "update skp_user set google_id = null, google_email = null, status = 'DELETED', email = case when email is null then null else 'verify-social-google-link-gone-' || id || '@example.test' end where google_id = '$STUB_ID' or lower(email) = '$STUB_EMAIL'" > /dev/null
owner_id=$(account $owner user)
other_id=$(account $other user)

step "Link Google" "The owner links Google; their account stores the Google id and email, and a Google login now signs in the owner."
api --as $owner --json '{"authenticationCode":"verify-social-google-link-code"}' POST /authentication/google/link > /dev/null
row=$(db "select google_id, google_email from skp_user where id = $owner_id")
echo "$row" > "$EVIDENCE/owner-row.txt"
test "$row" = "$STUB_ID|$STUB_EMAIL"
test "$(db "select count(*) from skp_user where google_id = '$STUB_ID'")" = 1
logged=$(api --json '{"authenticationCode":"verify-social-google-link-code"}' POST /authentication/google/login)
echo "$logged" > "$EVIDENCE/login-after-link.json"
test "$(jq -er .id_token.id <<< "$logged")" = "$owner_id"

step "Refuse anonymous" "A link request without a token gets 403 and links nothing."
api --expect 403 --json '{"authenticationCode":"verify-social-google-link-code"}' POST /authentication/google/link > /dev/null
test "$(db "select count(*) from skp_user where google_id = '$STUB_ID'")" = 1

step "Refuse a taken profile" "Another user linking the same Google profile gets 409, has no Google id stored, and the owner keeps the link."
api --as $other --expect 409 --json '{"authenticationCode":"verify-social-google-link-code"}' POST /authentication/google/link > /dev/null
test "$(db "select coalesce(google_id, 'none') from skp_user where id = $other_id")" = none
test "$(db "select google_id from skp_user where id = $owner_id")" = "$STUB_ID"

step "Link again" "The owner links the same profile a second time; it succeeds and the link is unchanged."
api --as $owner --json '{"authenticationCode":"verify-social-google-link-code"}' POST /authentication/google/link > /dev/null
row=$(db "select google_id, google_email from skp_user where id = $owner_id")
echo "$row" > "$EVIDENCE/owner-row-again.txt"
test "$row" = "$STUB_ID|$STUB_EMAIL"

step "Refuse a refused profile" "Linking with a code that Google refuses answers 404 and stores no Google id on the signed-in user."
db "update skp_user set google_id = null, google_email = null where id = $owner_id" > /dev/null
api --as $owner --expect 404 --json '{"authenticationCode":"stub-google-refused"}' POST /authentication/google/link > /dev/null
test "$(db "select coalesce(google_id, 'none') from skp_user where id = $owner_id")" = none
