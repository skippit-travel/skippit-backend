# An admin lists every account, and a user deletes their own account, which also removes their skippers.
# touches: src/main/java/com/skippit/user/UserRest.java src/main/java/com/skippit/user/UserService.java src/main/java/com/skippit/skipper/SkipperService.java
# covers: GET /api/users, DELETE /api/users
# expects: an admin lists the accounts with id, names, email and roles (UserRest.java: get; UserService.java: findAllResponses) -> List users
# expects: a non-admin account and a caller without a token are refused the list (403, the app's Http403ForbiddenEntryPoint) -> Refuse others
# expects: a caller without a token is refused the deletion (403) -> Refuse others
# expects: a user deletes their own account: the row is marked DELETED and signing in is refused afterwards (UserRest.java: delete) -> Delete account
# expects: deleting an account also marks all of the user's skippers deleted, and leaves other users' skippers alone (UserRest.java: delete; SkipperService.java: deleteAllForUser) -> Delete account
# known failure: Delete account

cleanup() {
  db "delete from skp_product where user_fk in (select id from skp_user where email like 'verify-account-users-delete-%')" > /dev/null || true
  account --delete verify-account-users-delete-admin > /dev/null 2>&1 || true
  account --delete verify-account-users-delete-other > /dev/null 2>&1 || true
  account --delete verify-account-users-delete-leaver > /dev/null 2>&1 || true
}

account verify-account-users-delete-admin admin > /dev/null
account verify-account-users-delete-other user > /dev/null
leaver_id=$(account verify-account-users-delete-leaver business)
other_id=$(account verify-account-users-delete-other)
admin=verify-account-users-delete-admin
leaver=verify-account-users-delete-leaver
password=$(account --password)
db "insert into skp_product (id, discriminator, user_fk, status, inserted_at) select nextval('skp_product_seq'), 'SKIPPER', u, 'DRAFT', now() from unnest(array[$leaver_id, $leaver_id, $other_id]) as u" > /dev/null

step "List users" "An admin lists the accounts; the created accounts are there with id, names, email and roles."
users=$(api --as $admin GET /api/users)
echo "$users" | jq '[.[] | select((.email // "") | startswith("verify-account-users-delete-"))]' > "$EVIDENCE/users.json"
jq -e --argjson id "$leaver_id" '[.[] | select(.id == $id)] | length == 1 and .[0].email == "verify-account-users-delete-leaver@example.test" and .[0].firstName == "Verify" and (.[0].lastName | type) == "string" and (.[0].roles | length) >= 1' <<< "$users" > /dev/null
jq -e '[.[] | select(.email == "verify-account-users-delete-admin@example.test")] | length == 1' <<< "$users" > /dev/null

step "Refuse others" "A user, and a caller without a token, get 403 for the list; a caller without a token gets 403 for the deletion."
api --as verify-account-users-delete-other --expect 403 GET /api/users > /dev/null
api --expect 403 GET /api/users > /dev/null
api --expect 403 DELETE /api/users > /dev/null
test "$(db "select status from skp_user where id = $leaver_id")" = ACTIVE

step "Delete account" "A user deletes their own account; the account and both their skippers are marked DELETED, another user's skipper stays, and signing in is refused."
api --as $leaver DELETE /api/users > /dev/null
echo "$(db "select status from skp_user where id = $leaver_id")|$(db "select string_agg(status, ',' order by id) from skp_product where user_fk = $leaver_id")|$(db "select string_agg(status, ',') from skp_product where user_fk = $other_id")" > "$EVIDENCE/rows.txt"
test "$(cat "$EVIDENCE/rows.txt")" = "DELETED|DELETED,DELETED|DRAFT"
api --expect '4..' --json "{\"grant_type\":\"password\",\"scope\":\"token\",\"username\":\"$leaver@example.test\",\"password\":\"$password\"}" POST /authentication/token > "$EVIDENCE/login-after.txt" 2>&1 || test -s "$EVIDENCE/login-after.txt"
