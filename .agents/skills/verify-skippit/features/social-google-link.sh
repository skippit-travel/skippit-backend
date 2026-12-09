# A signed-in user links their Google profile to their account.
# touches: src/main/java/com/skippit/security/rest/GoogleRest.java src/main/java/com/skippit/security/service/SocialAuthService.java src/main/java/com/skippit/user/UserService.java src/main/resources/db/migration/V7__unique_social_ids.sql
# covers: POST /authentication/google/link
# expects: linking exchanges the code with the link service and stores the Google id and email on the signed-in user (src/test/java/com/skippit/security/rest/SocialCallbackTest.java: googleLinkExchangesWithTheLinkService; GoogleRest.java: link; SocialAuthService.java: link) -> Link Google
# expects: linking is refused with 403 without a token (GoogleRest.java: link) -> Refuse anonymous
# expects: linking a Google profile that belongs to another user answers 409 and leaves the other user's link alone (SocialAuthService.java: link) -> Refuse a taken profile
# expects: users linking the same Google profile at the same moment leave it on exactly one of them, and every other one gets 409 (SocialAuthService.java: link) -> Simultaneous links
# expects: linking the same profile again by the user that owns it succeeds (SocialAuthService.java: link) -> Link again
# expects: linking a profile that Google refuses answers 404 (SocialAuthService.java: link) -> Refuse a refused profile
# shares: google-user: the one Google stub profile, whose id and email every Google login and link lands on

STUB_ID=100000000000000000001
STUB_EMAIL=google.user@example.test
owner=verify-social-google-link-owner
other=verify-social-google-link-other
racers=(verify-social-google-link-racer-{1..4})

cleanup() {
  db "update skp_user set google_id = null, google_email = null where google_id = '$STUB_ID' or lower(email) like 'verify-social-google-link-%@example.test'" > /dev/null
  for name in $owner $other "${racers[@]}"; do account --delete "$name" || true; done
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

step "Simultaneous links" "The owner, the other user and four more users link the same Google profile at the same moment; one gets 200, the five others 409, and only that one holds the Google id."
db "update skp_user set google_id = null, google_email = null where id = $owner_id" > /dev/null
requests=()
for name in $owner $other "${racers[@]}"; do
  account "$name" user > /dev/null
  ((${#requests[@]})) && requests+=(--next)
  requests+=(-sS -X POST -H "Origin: $VERIFY_ORIGIN" -H 'X-Skippit-Request: 1' -H "Authorization: Bearer $(signin "$name")"
    -H 'Content-Type: application/json' --data '{"authenticationCode":"verify-social-google-link-code"}'
    -o /dev/null -w '%{http_code}\n' "$SKIPPIT_API_URL/authentication/google/link")
done
statuses=$(curl -Z --parallel-immediate --parallel-max 6 "${requests[@]}" | sort | uniq -c)
holder=$(db "select string_agg(email, ',') from skp_user where google_id = '$STUB_ID'")
printf 'statuses:\n%s\nholder: %s\n' "$statuses" "$holder" > "$EVIDENCE/simultaneous-links.txt"
test "$(xargs <<< "$statuses")" = "1 200 5 409"
[[ "$holder" =~ ^verify-social-google-link-[a-z0-9-]+@example\.test$ ]]
db "update skp_user set google_id = null, google_email = null where google_id = '$STUB_ID'" > /dev/null
api --as $owner --json '{"authenticationCode":"verify-social-google-link-code"}' POST /authentication/google/link > /dev/null

step "Link again" "The owner links the same profile a second time; it succeeds and the link is unchanged."
api --as $owner --json '{"authenticationCode":"verify-social-google-link-code"}' POST /authentication/google/link > /dev/null
row=$(db "select google_id, google_email from skp_user where id = $owner_id")
echo "$row" > "$EVIDENCE/owner-row-again.txt"
test "$row" = "$STUB_ID|$STUB_EMAIL"

step "Refuse a refused profile" "Linking with a code that Google refuses answers 404 and stores no Google id on the signed-in user."
db "update skp_user set google_id = null, google_email = null where id = $owner_id" > /dev/null
api --as $owner --expect 404 --json '{"authenticationCode":"stub-google-refused"}' POST /authentication/google/link > /dev/null
test "$(db "select coalesce(google_id, 'none') from skp_user where id = $owner_id")" = none
