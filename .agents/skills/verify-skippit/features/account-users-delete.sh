# An admin lists every account, and a user deletes their own account, which also removes their skippers, sessions and push devices.
# touches: src/main/java/com/skippit/user/UserRest.java src/main/java/com/skippit/user/UserFacade.java src/main/java/com/skippit/user/UserService.java src/main/java/com/skippit/product/Product.java src/main/java/com/skippit/skipper/SkipperService.java src/main/java/com/skippit/security/rest/ConfirmRest.java
# covers: GET /api/users, DELETE /api/users, PUT /authentication/confirm
# expects: an admin lists the accounts with id, names, email and roles (UserRest.java: get; UserService.java: findAllResponses) -> List users
# expects: a non-admin account and a caller without a token are refused the list (403, the app's Http403ForbiddenEntryPoint) -> Refuse others
# expects: a caller without a token is refused the deletion (403) -> Refuse others
# expects: a user deletes their own account: the row is marked DELETED and signing in is refused afterwards (UserRest.java: delete; UserFacade.java: delete) -> Delete account
# expects: deleting an account also marks all of the user's skippers deleted, and leaves other users' skippers alone (UserFacade.java: delete; SkipperService.java: deleteAllForUser) -> Delete account
# expects: deleting an account ends every session: its refresh tokens are gone, refreshing is refused, and so is the access token it already has (UserFacade.java: delete; CurrentUserService.java: getAuthUser) -> Delete account
# expects: deleting an account removes the user's push devices, and leaves other users' devices alone (UserFacade.java: delete) -> Delete account
# expects: the confirmation link of a deleted account does not bring it back (ConfirmRest.java: put) -> Refuse the confirmation link

cleanup() {
  db "with c as (delete from skp_crew where id in (select id from skp_product where user_fk in (select id from skp_user where email like 'verify-account-users-delete-%'))) delete from skp_product where user_fk in (select id from skp_user where email like 'verify-account-users-delete-%')" > /dev/null || true
  db "delete from skp_push_device where token like '%verify-account-users-delete-%'" > /dev/null || true
}

account verify-account-users-delete-admin admin > /dev/null
account verify-account-users-delete-other user > /dev/null
other_id=$(account verify-account-users-delete-other)
admin=verify-account-users-delete-admin
leaver=verify-account-users-delete-$$
leaver_id=$(account $leaver business)
password=$(account --password)
db "with p as (insert into skp_product (id, discriminator, user_fk, status, inserted_at) select nextval('skp_product_seq'), 'SKIPPER', u, 'DRAFT', now() from unnest(array[$leaver_id, $leaver_id, $other_id]) as u returning id) insert into skp_crew (id) select id from p" > /dev/null

step "List users" "An admin lists the accounts; the created accounts are there with id, names, email and roles."
listed() { users=$(api --as $admin GET /api/users); }
# a user deleted by another feature while the list is read makes the app answer 500: read again
wait_for 20 listed
echo "$users" | jq '[.[] | select((.email // "") | startswith("verify-account-users-delete-"))]' > "$EVIDENCE/users.json"
jq -e --argjson id "$leaver_id" '[.[] | select(.id == $id)] | length == 1 and (.[0].email | test("^verify-account-users-delete-[0-9]+@")) and .[0].firstName == "Verify" and (.[0].lastName | type) == "string" and (.[0].roles | length) >= 1' <<< "$users" > /dev/null
jq -e '[.[] | select(.email == "verify-account-users-delete-admin@example.test")] | length == 1' <<< "$users" > /dev/null

step "Refuse others" "A user, and a caller without a token, get 403 for the list; a caller without a token gets 403 for the deletion."
api --as verify-account-users-delete-other --expect 403 GET /api/users > /dev/null
api --expect 403 GET /api/users > /dev/null
api --expect 403 DELETE /api/users > /dev/null
test "$(db "select status from skp_user where id = $leaver_id")" = ACTIVE

step "Delete account" "A user with a session and a push device deletes their own account: the account and both their skippers are marked DELETED, their sessions and device are gone, another user keeps their skipper, device and session, and signing in, refreshing or using the old access token is refused."
native() {
  curl -sS --max-time 20 -X POST -H 'X-Skippit-Client: native' -H 'X-Skippit-Request: 1' -H 'Content-Type: application/json' --data "$2" "${@:3}" "$(env-value SKIPPIT_API_URL)/authentication/$1"
}
login=$(jq -nc --arg u "$leaver@example.test" --arg p "$password" '{grant_type: "password", scope: "token idtoken", username: $u, password: $p}')
refresh_token=$(native token "$login" | jq -er .refresh_token)
api --as $leaver --json "{\"token\":\"ExponentPushToken[verify-account-users-delete-leaver]\"}" POST /api/push-devices > /dev/null
api --as verify-account-users-delete-other --json "{\"token\":\"ExponentPushToken[verify-account-users-delete-other]\"}" POST /api/push-devices > /dev/null
test "$(db "select count(*) from skp_refresh_token where user_fk = $leaver_id and token = '$refresh_token'")" = 1
api --as $leaver DELETE /api/users > /dev/null
rows="$(db "select status from skp_user where id = $leaver_id")|$(db "select string_agg(status, ',' order by id) from skp_product where user_fk = $leaver_id")|$(db "select string_agg(status, ',') from skp_product where user_fk = $other_id")|$(db "select status from skp_user where id = $other_id")"
kept="$(db "select count(*) from skp_refresh_token where user_fk = $leaver_id")|$(db "select string_agg(token, ',') from skp_push_device where user_fk in ($leaver_id, $other_id)")"
printf 'account|skippers|other user skippers|other user: %s\nsessions|push devices: %s\n' "$rows" "$kept" > "$EVIDENCE/rows.txt"
test "$rows" = "DELETED|DELETED,DELETED|DRAFT|ACTIVE"
test "$kept" = "0|ExponentPushToken[verify-account-users-delete-other]"
api --as verify-account-users-delete-other GET /api/settings/personal > /dev/null
api --as $leaver --expect 403 GET /api/settings/personal > "$EVIDENCE/old-access-token.json"
api --expect 403 --json "$login" POST /authentication/token > /dev/null
native refresh "{\"grant_type\":\"refresh_token\",\"scope\":\"token idtoken\",\"refresh_token\":\"$refresh_token\"}" -w '\n%{http_code}\n' > "$EVIDENCE/refresh-after.txt"
test "$(tail -n 1 "$EVIDENCE/refresh-after.txt")" = 404

step "Refuse the confirmation link" "A deleted account that never used its confirmation link uses it now: it gets 404 and stays deleted."
db "update skp_user set confirmation_token = 'verify-account-users-delete-$$' where id = $leaver_id" > /dev/null
api --expect 404 PUT "/authentication/confirm?token=verify-account-users-delete-$$" > "$EVIDENCE/confirm-after.json"
test "$(db "select status from skp_user where id = $leaver_id")" = DELETED
