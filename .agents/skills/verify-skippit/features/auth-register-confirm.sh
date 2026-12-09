# A visitor registers a native account, gets the confirmation email, and confirms it to activate the account and sign in.
# touches: src/main/java/com/skippit/security/rest/RegisterRest.java src/main/java/com/skippit/security/rest/ConfirmRest.java src/main/java/com/skippit/user/RegisterService.java src/main/java/com/skippit/user/UserService.java src/main/java/com/skippit/user/User.java src/main/java/com/skippit/user/RegisterDto.java src/main/java/com/skippit/email/EmailFacade.java
# covers: POST /authentication/register, PUT /authentication/confirm
# expects: registering stores a pending account with a lowercased email, a hashed password and a confirmation token, answers 201 with a bearer token and the refresh cookie (RegisterRest.java: register; RegisterService.java: createNativeUser) -> Register
# expects: the id_token name is the first name and the last name's initial (User.java: getName) -> Register
# expects: a registered email is refused with 409 REGISTRATION_EMAIL_CONFLICT, whatever its letter case, and no second account is created (RegisterRest.java: register) -> Refuse duplicate
# expects: invalid fields are refused with 400 and each field's code (RegisterDto.java: RegisterDto) -> Refuse invalid fields
# expects: the roles a visitor asks for are limited to role.user and role.business, so role.admin is dropped (RegisterService.java: findSelfAssignableRoles) -> Register
# expects: asking only for role.admin, or for no roles at all, gives the account no role (RegisterService.java: findSelfAssignableRoles) -> Roles dropped
# expects: the confirmation email carries the first name and a link with the scheme, port and path of the frontend and the token (EmailFacade.java: sendRegister; src/test/java/com/skippit/email/EmailFacadeTest.java: localEmailLinksKeepSchemeAndPort) -> Confirmation email
# expects: a failing confirmation email is logged and does not fail the registration (RegisterRest.java: register) -> Register survives mail failure
# expects: a token that matches no account is refused with 404 CONFIRMATION_TOKEN_NOT_FOUND (ConfirmRest.java: put; UserService.java: findByConfirmationToken) -> Refuse unknown token
# expects: confirming activates the account, clears the token, updates the last login, answers 200 with a bearer token and the refresh cookie (ConfirmRest.java: put) -> Confirm
# expects: a confirmation token works once (ConfirmRest.java: put) -> Confirm
# alone: switches the REGISTER email template off for one registration, and every other feature that registers needs its mail
# deadline: 90

R=verify-auth-register-confirm-$RANDOM
cleanup() {
  db "update skp_email_template set status = 'ACTIVE' where event = 'REGISTER'" > /dev/null || true
  db "delete from skp_refresh_token where user_fk in (select id from skp_user where email like '$R-%'); delete from skp_user_role_assoc where user_fk in (select id from skp_user where email like '$R-%'); with u as (delete from skp_user where email like '$R-%' returning user_details_fk) delete from skp_user_details where id in (select user_details_fk from u)" > /dev/null
}


reg() {
  local name=$1 roles=$2 email=$R-$1@example.test
  local roles_field=''
  [[ "$roles" == none ]] || roles_field=",\"roles\":$roles"
  api --expect 201 --json "{\"email\":\"$email\",\"firstName\":\"Ann\",\"lastName\":\"Probe\",\"password\":\"Verify-pass-1\",\"passwordRepeat\":\"Verify-pass-1\",\"acceptTerms\":true$roles_field}" POST /authentication/register > "$VERIFY_DIR/reg-$name.json"
}
roles_of() { db "select coalesce(string_agg(r.code, ',' order by r.code), '') from skp_user u left join skp_user_role_assoc a on a.user_fk = u.id left join skp_role r on r.id = a.role_fk where u.email = '$R-$1@example.test'"; }

step "Register" "A visitor registers with mixed-case email and roles business plus admin; a 201 with bearer token and refresh cookie comes back and a pending account is stored."
mixed=${R^}-A@Example.Test
curl -sS --max-time 20 -D "$EVIDENCE/register-headers.txt" -o "$VERIFY_DIR/reg-a.json" -w '%{http_code}' \
  -H "Origin: $VERIFY_ORIGIN" -H 'X-Skippit-Request: 1' -H 'Content-Type: application/json' \
  --data "{\"email\":\"$mixed\",\"firstName\":\"Ann\",\"lastName\":\"Probe\",\"password\":\"Verify-pass-1\",\"passwordRepeat\":\"Verify-pass-1\",\"acceptTerms\":true,\"roles\":[\"role.business\",\"role.admin\"]}" \
  "$SKIPPIT_API_URL/authentication/register" > "$VERIFY_DIR/reg-a.status"
cp "$VERIFY_DIR/reg-a.json" "$EVIDENCE/register-a.json"
test "$(cat "$VERIFY_DIR/reg-a.status")" = 201
jq -e '.token_type == "Bearer" and (.id_token.id | type) == "number" and .id_token.name == "Ann P."' "$VERIFY_DIR/reg-a.json" > /dev/null
grep -qi '^set-cookie: refresh_token=.\+' "$EVIDENCE/register-headers.txt"
row=$(db "select u.status, u.email, left(u.password, 8), u.confirmation_token is not null, d.last_name from skp_user u join skp_user_details d on d.id = u.user_details_fk where u.email = '$R-a@example.test'")
echo "$row" > "$EVIDENCE/register-row.txt"
test "$row" = "PENDING|$R-a@example.test|{bcrypt}|t|Probe"
test "$(roles_of a)" = role.business

step "Refuse duplicate" "Registering the same email again, in another letter case, gets 409 REGISTRATION_EMAIL_CONFLICT and creates no account."
api --expect 409 --json "{\"email\":\"${R^^}-A@example.test\",\"firstName\":\"Bob\",\"lastName\":\"Dup\",\"password\":\"Verify-pass-1\",\"passwordRepeat\":\"Verify-pass-1\",\"acceptTerms\":true}" POST /authentication/register > "$EVIDENCE/duplicate.json"
jq -e '.error == "REGISTRATION_EMAIL_CONFLICT"' "$EVIDENCE/duplicate.json" > /dev/null
test "$(db "select count(*) from skp_user where lower(email) = '$R-a@example.test'")" = 1

step "Refuse invalid fields" "A registration with a bad email, no names, short mismatching passwords and terms not accepted gets 400 listing each field's code."
api --expect 400 --json '{"email":"bad","firstName":"","password":"x","passwordRepeat":"y","acceptTerms":false}' POST /authentication/register > "$EVIDENCE/invalid.json"
for code in validation.error.email.invalid validation.error.firstName.null validation.error.lastName.null error.passwd.repeat.length validation.error.terms.not-accepted; do
  jq -e --arg c "$code" '[.errors[].code] | index($c) != null' "$EVIDENCE/invalid.json" > /dev/null
done
api --expect 400 --json '{"firstName":"A","lastName":"B","password":"Verify-pass-1","passwordRepeat":"Verify-pass-1","acceptTerms":true}' POST /authentication/register > "$EVIDENCE/invalid-noemail.json"
jq -e '[.errors[].code] | index("validation.error.email.null") != null' "$EVIDENCE/invalid-noemail.json" > /dev/null
test "$(db "select count(*) from skp_user where email = 'bad'")" = 0

step "Roles dropped" "Registering with only role.admin, or with no roles field, stores an account with no role."
reg b '["role.admin"]'
reg c none
test -z "$(roles_of b)"
test -z "$(roles_of c)"

step "Confirmation email" "The mail for account A is titled Verify email, greets Ann and links to the frontend's /auth/verify/<token>."
token=$(db "select confirmation_token from skp_user where email = '$R-a@example.test'")
mail $R-a@example.test 'Verify email' > "$EVIDENCE/verify-mail.json"
jq -e '.Text | startswith("Hi Ann,")' "$EVIDENCE/verify-mail.json" > /dev/null
jq -e --arg t "$token" '.Text | test("http://localhost:[0-9]+/auth/verify/" + $t)' "$EVIDENCE/verify-mail.json" > /dev/null

step "Refuse unknown token" "Confirming a token that matches no account gets 404 CONFIRMATION_TOKEN_NOT_FOUND."
api --expect 404 PUT "/authentication/confirm?token=$R-none" > "$EVIDENCE/confirm-unknown.json"
jq -e '.error == "CONFIRMATION_TOKEN_NOT_FOUND"' "$EVIDENCE/confirm-unknown.json" > /dev/null
test "$(db "select status from skp_user where email = '$R-a@example.test'")" = PENDING

step "Confirm" "Confirming account A's token activates it, clears the token, updates the last login and signs in; the token cannot be used twice."
db "update skp_user set last_login = now() - interval '1 day' where email = '$R-a@example.test'" > /dev/null
before=$(db "select extract(epoch from now())::bigint - 3600")
curl -sS --max-time 20 -D "$EVIDENCE/confirm-headers.txt" -o "$EVIDENCE/confirm.json" -w '%{http_code}' \
  -H "Origin: $VERIFY_ORIGIN" -H 'X-Skippit-Request: 1' -X PUT "$SKIPPIT_API_URL/authentication/confirm?token=$token" > "$VERIFY_DIR/confirm.status"
test "$(cat "$VERIFY_DIR/confirm.status")" = 200
jq -e '.token_type == "Bearer" and .id_token.name == "Ann P."' "$EVIDENCE/confirm.json" > /dev/null
grep -qi '^set-cookie: refresh_token=.\+' "$EVIDENCE/confirm-headers.txt"
api --token "$(jq -er .access_token "$EVIDENCE/confirm.json")" GET /api/settings/personal > /dev/null
after=$(db "select status || '|' || (confirmation_token is null) || '|' || (extract(epoch from last_login)::bigint > $before) from skp_user where email = '$R-a@example.test'")
echo "$after" > "$EVIDENCE/confirm-row.txt"
test "$after" = 'ACTIVE|true|true'
api --expect 404 PUT "/authentication/confirm?token=$token" > /dev/null

step "Register survives mail failure" "With the REGISTER template switched off the registration still answers 201 and stores the pending account."
db "update skp_email_template set status = 'DISABLED' where event = 'REGISTER'" > /dev/null
reg d '["role.user"]'
db "update skp_email_template set status = 'ACTIVE' where event = 'REGISTER'" > /dev/null
test "$(db "select status || '|' || (confirmation_token is not null) from skp_user where email = '$R-d@example.test'")" = 'PENDING|true'
test "$(roles_of d)" = role.user
