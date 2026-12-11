# An admin saves the test settings of an email template and sends a test email of it to an address.
# touches: src/main/java/com/skippit/email/EmailService.java src/main/java/com/skippit/email/EmailTemplate.java src/main/java/com/skippit/email/EmailTemplateService.java src/main/java/com/skippit/email/EmailTemplateTestDto.java src/main/java/com/skippit/email/EmailTemplateTestRest.java src/main/java/com/skippit/email/TransformEmailTemplateTest.java
# covers: PUT /api/admin/email/templates/test/{id}, POST /api/admin/email/templates/test/{id}
# expects: a non-admin account and an anonymous caller are refused saving and sending test settings (403, the app's Http403ForbiddenEntryPoint) -> Refuse others
# expects: an admin saves a template's test email, locale and params, and the response and the stored row show them (EmailTemplateTestRest.java: put, TransformEmailTemplateTest.java: fromDto, EmailTemplateService.java: updateTest) -> Save test settings
# expects: saving test settings of an unknown template answers 404 (EmailTemplateTestRest.java: put, EmailTemplateService.java: updateTest) -> Unknown template
# expects: a test send of an unknown template answers 404 (EmailTemplateTestRest.java: post, EmailTemplateService.java: findWithTranslations) -> Unknown template
# expects: a test send without a locale mails the template's English subject and body to the address, with the params filled in, including a param whose value is a list (EmailTemplateTestRest.java: post, EmailService.java: send, EmailTemplate.java: getSubject, EmailTemplate.java: getBody) -> Send test email
# expects: a test send in a locale the template has no translation for answers 200 and sends nothing (EmailTemplateTestRest.java: post, EmailService.java: send, EmailTemplate.java: getSubject, EmailTemplate.java: getBody) -> Send in missing locale
# expects: a test send without an email address is refused with email.template.test.email.null (EmailTemplateTestRest.java: post) -> Refuse missing address
# expects: a test send without params is refused with email.template.test.params.null (EmailTemplateTestRest.java: post; EmailTemplateTestDto.java: EmailTemplateTestDto) -> Refuse missing params

cleanup() { db "update skp_email_template set test_email = null, test_locale = null, test_params = null where id = 3" > /dev/null || true; }

account verify-email-templates-test-send-a admin > /dev/null
account verify-email-templates-test-send-u user > /dev/null
rcpt=verify-email-templates-test-send-q$RANDOM$RANDOM@example.test
rcpt2=verify-email-templates-test-send-r$RANDOM$RANDOM@example.test
body=$(jq -nc --arg email "$rcpt" '{email: $email, locale: "el", params: [{key: "firstName", value: "Verifier"}]}')

step "Refuse others" "A user account and a caller without a token get 403 for saving and for sending."
api --as verify-email-templates-test-send-u --expect 403 --json "$body" PUT /api/admin/email/templates/test/3 > /dev/null
api --expect 403 --json "$body" PUT /api/admin/email/templates/test/3 > /dev/null
api --as verify-email-templates-test-send-u --expect 403 --json "$body" POST /api/admin/email/templates/test/3 > /dev/null
api --expect 403 --json "$body" POST /api/admin/email/templates/test/3 > /dev/null
test "$(db "select count(*) from skp_email_template where id = 3 and test_email is not null")" = 0

step "Save test settings" "An admin saves the test email, locale and params of the password-change template; the response and the stored row show them."
saved=$(api --as verify-email-templates-test-send-a --json "$body" PUT /api/admin/email/templates/test/3)
echo "$saved" > "$EVIDENCE/saved.json"
jq -e --arg email "$rcpt" '.id == 3 and .event == "PASSWORD_CHANGE" and .test.email == $email and .test.params == [{"key": "firstName", "value": "Verifier"}]' <<< "$saved" > /dev/null
read_back=$(api --as verify-email-templates-test-send-a GET /api/admin/email/templates/3)
jq -e --arg email "$rcpt" '.test.email == $email and .test.params[0].value == "Verifier"' <<< "$read_back" > /dev/null
row=$(db "select test_email, test_locale, test_params from skp_email_template where id = 3")
echo "$row" > "$EVIDENCE/row.txt"
test "$row" = "$rcpt|el|[{\"key\":\"firstName\",\"value\":\"Verifier\"}]"

step "Unknown template" "Saving and sending for a template id that does not exist both answer 404."
api --as verify-email-templates-test-send-a --expect 404 --json "$body" PUT /api/admin/email/templates/test/99999999 > /dev/null
api --as verify-email-templates-test-send-a --expect 404 --json "$body" POST /api/admin/email/templates/test/99999999 > /dev/null

step "Send test email" "A send without a locale mails the English password-change template to the address with the first name filled in."
send=$(jq -nc --arg email "$rcpt" '{email: $email, params: [{key: "firstName", value: "Verifier"}, {key: "items", value: ["a", "b"]}]}')
api --as verify-email-templates-test-send-a --json "$send" POST /api/admin/email/templates/test/3 > /dev/null
mail "$rcpt" 'Password changed' > "$EVIDENCE/mail.json"
jq -e --arg email "$rcpt" '.Subject == "Password changed" and (.To | index($email)) != null and (.HTML | contains("Dear Verifier,")) and (.HTML | contains("Your password was successfully changed."))' "$EVIDENCE/mail.json" > /dev/null

step "Send in missing locale" "A send in the Greek locale answers 200 and no email follows; an English send to the same address after it is the only mail there."
greek=$(jq -nc --arg email "$rcpt2" '{email: $email, locale: "el", params: [{key: "firstName", value: "Verifier"}]}')
english=$(jq -nc --arg email "$rcpt2" '{email: $email, locale: "en", params: [{key: "firstName", value: "Second"}]}')
api --as verify-email-templates-test-send-a --json "$greek" POST /api/admin/email/templates/test/3 > /dev/null
api --as verify-email-templates-test-send-a --json "$english" POST /api/admin/email/templates/test/3 > /dev/null
mail "$rcpt2" 'Password changed' > "$EVIDENCE/mail-english.json"
jq -e '.HTML | contains("Dear Second,")' "$EVIDENCE/mail-english.json" > /dev/null
count=$(curl -sS --max-time 10 -G "$(env-value SKIPPIT_MAIL_UI_URL)/api/v1/search" --data-urlencode "query=to:\"$rcpt2\"" | jq '.messages | length')
echo "$count" > "$EVIDENCE/mail-count.txt"
test "$count" = 1

step "Refuse missing address" "A send without an email address answers 400 with email.template.test.email.null."
refused=$(api --as verify-email-templates-test-send-a --expect 400 --json '{"params": []}' POST /api/admin/email/templates/test/3)
echo "$refused" > "$EVIDENCE/missing-address.json"
jq -e '.errors | any(.[]; .code == "email.template.test.email.null")' <<< "$refused" > /dev/null

step "Refuse missing params" "A send with an address but no params, or null ones, answers 400 with email.template.test.params.null."
for body in "$(jq -nc --arg email "$rcpt2" '{email: $email}')" "$(jq -nc --arg email "$rcpt2" '{email: $email, params: null}')"; do
  api --as verify-email-templates-test-send-a --expect 400 --json "$body" POST /api/admin/email/templates/test/3 | tee "$EVIDENCE/missing-params.json" | jq -e '.errors | any(.[]; .code == "email.template.test.params.null")' > /dev/null
done
