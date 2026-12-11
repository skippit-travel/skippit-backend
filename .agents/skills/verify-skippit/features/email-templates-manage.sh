# An admin creates, updates and deletes an email template for an event.
# touches: src/main/java/com/skippit/email/EmailEventRest.java src/main/java/com/skippit/email/EmailTemplateRest.java src/main/java/com/skippit/email/EmailTemplateService.java src/main/java/com/skippit/email/TransformEmailTemplate.java src/main/java/com/skippit/email/TransformEmailTranslation.java
# covers: POST /api/admin/email/templates, PUT /api/admin/email/templates/{id}, DELETE /api/admin/email/templates/{id}
# expects: a non-admin account and an anonymous caller are refused creating, updating and deleting (403, the app's Http403ForbiddenEntryPoint) -> Refuse others
# expects: a template for an event that already has an active template is refused with 409 (EmailTemplateRest.java: post, EmailTemplateService.java: findOneByEvent) -> Refuse duplicate event
# expects: a template without an event, without an English translation, or with an empty subject or body is refused with its validation code (EmailTemplateRest.java: post) -> Refuse invalid template
# expects: an admin deletes a template; it is marked deleted and leaves the list (EmailTemplateRest.java: delete) -> Delete seeded template
# expects: deleting an unknown template id answers 200 and changes nothing (EmailTemplateRest.java: delete) -> Delete unknown template
# expects: with a template deleted and no active one for its event, the nonset filter lists that event (EmailEventRest.java: get) -> Events after delete
# expects: an admin creates a template with every field, ignoring a given id, and the response, a read back and the stored rows show each one (EmailTemplateRest.java: post, TransformEmailTemplate.java: fromDto) -> Create template
# expects: with every event holding an active template, the nonset filter lists none (EmailEventRest.java: get) -> Events after create
# expects: an admin updates a template's test settings and translations, and a read back shows each new value (EmailTemplateRest.java: put, TransformEmailTemplate.java: fromDto) -> Update template
# expects: an update changes only the named template: the id of another template's translation in the body is ignored, and so is a missing id (EmailTemplateService.java: update, TransformEmailTemplate.java: fromDto) -> Ignore translation ids
# expects: updating an unknown template answers 404 (EmailTemplateRest.java: put) -> Update unknown template
# expects: an admin deletes the created template; it is marked deleted and leaves the list (EmailTemplateRest.java: delete) -> Delete created template
# known failure: Events after delete
# shares: email-event-booking-canceled: soft-deletes the seeded booking-canceled template and creates its replacement for a moment

admin=verify-email-templates-manage-admin
freed=""
created=""
seed=""
cleanup() {
  [[ -z "$created" ]] || db "update skp_email_template set status = 'DELETED' where id = $created" > /dev/null || true
  [[ -z "$freed" ]] || db "update skp_email_template set status = 'ACTIVE' where id = $seed" > /dev/null || true
}

account $admin admin > /dev/null
account verify-email-templates-manage-user user > /dev/null
seed=$(db "select min(id) from skp_email_template where event = 'BOOKING_CANCELED'")
valid='{"event":"BOOKING_CANCELED","translations":{"en":{"subject":"verify-email-templates-manage-subject","body":"<p>verify-email-templates-manage-body</p>"}}}'

step "Refuse others" "A user account and a caller without a token get 403 for creating, updating and deleting; the seeded template stays active."
for who in "--as verify-email-templates-manage-user" ""; do
  api $who --expect 403 --json "$valid" POST /api/admin/email/templates > /dev/null
  api $who --expect 403 --json "$valid" PUT "/api/admin/email/templates/$seed" > /dev/null
  api $who --expect 403 DELETE "/api/admin/email/templates/$seed" > /dev/null
done
test "$(db "select status from skp_email_template where id = $seed")" = ACTIVE

step "Refuse duplicate event" "Creating a template for register, which has an active one, answers 409 and adds no row."
before=$(db "select count(*) from skp_email_template where event = 'REGISTER'")
api --as $admin --expect 409 --json "$(jq -c '.event = "REGISTER"' <<< "$valid")" POST /api/admin/email/templates > /dev/null
test "$(db "select count(*) from skp_email_template where event = 'REGISTER'")" = "$before"

step "Refuse invalid template" "A template without event, without English, with an empty subject or an empty body answers 400 with the matching code."
no_event=$(api --as $admin --expect 400 --json "$(jq -c 'del(.event)' <<< "$valid")" POST /api/admin/email/templates)
no_english=$(api --as $admin --expect 400 --json "$(jq -c '.translations = {"el": .translations.en}' <<< "$valid")" POST /api/admin/email/templates)
no_subject=$(api --as $admin --expect 400 --json "$(jq -c '.translations.en.subject = ""' <<< "$valid")" POST /api/admin/email/templates)
no_body=$(api --as $admin --expect 400 --json "$(jq -c '.translations.en.body = ""' <<< "$valid")" POST /api/admin/email/templates)
echo "$no_event $no_english $no_subject $no_body" > "$EVIDENCE/refusals.txt"
jq -e '.errors | any(.[]; .code == "email.template.event.null")' <<< "$no_event" > /dev/null
jq -e '.errors | any(.[]; .code == "email.translations.default.locale.null")' <<< "$no_english" > /dev/null
jq -e '.errors | any(.[]; .code == "email.translation.subject.null")' <<< "$no_subject" > /dev/null
jq -e '.errors | any(.[]; .code == "email.translation.body.null")' <<< "$no_body" > /dev/null

step "Delete seeded template" "An admin deletes the seeded booking-canceled template; it is marked deleted and leaves the list."
freed=1
api --as $admin DELETE "/api/admin/email/templates/$seed" > /dev/null
test "$(db "select status from skp_email_template where id = $seed")" = DELETED
listed=$(api --as $admin GET /api/admin/email/templates)
jq -e --argjson id "$seed" 'any(.[]; .id == 1) and (any(.[]; .id == $id) | not)' <<< "$listed" > /dev/null

step "Delete unknown template" "Deleting an id no template has answers 200 and the seeded templates stay as they were."
api --as $admin DELETE /api/admin/email/templates/99999999 > /dev/null
test "$(db "select count(*) from skp_email_template where status = 'ACTIVE'")" -ge 9

step "Create template" "An admin creates a template with status, test settings and two translations, giving an id that is ignored; the response, a read back and the stored rows show each field."
create=$(jq -nc '{id: 99999999, status: "ACTIVE", event: "BOOKING_CANCELED",
  test: {email: "verify-email-templates-manage-test@example.test", locale: "el", params: [{key: "who", value: "verify-email-templates-manage-who"}]},
  translations: {
    en: {status: "ACTIVE", subject: "verify-email-templates-manage-subject-en", body: "<p>verify-email-templates-manage-body-en</p>"},
    el: {status: "ACTIVE", subject: "verify-email-templates-manage-subject-el", body: "<p>verify-email-templates-manage-body-el</p>"}}}')
response=$(api --as $admin --json "$create" POST /api/admin/email/templates)
echo "$response" > "$EVIDENCE/created.json"
created=$(jq -er '.id' <<< "$response")
test "$created" != 99999999
check='.status == "ACTIVE" and .event == "BOOKING_CANCELED"
  and .test.email == "verify-email-templates-manage-test@example.test" and .test.params == [{"key": "who", "value": "verify-email-templates-manage-who"}]
  and .translations.en.subject == "verify-email-templates-manage-subject-en" and .translations.en.body == "<p>verify-email-templates-manage-body-en</p>" and .translations.en.status == "ACTIVE"
  and .translations.el.subject == "verify-email-templates-manage-subject-el" and .translations.el.body == "<p>verify-email-templates-manage-body-el</p>"'
jq -e "$check" <<< "$response" > /dev/null
read_back=$(api --as $admin GET "/api/admin/email/templates/$created")
echo "$read_back" > "$EVIDENCE/created-read-back.json"
jq -e "$check" <<< "$read_back" > /dev/null
row=$(db "select event, status, test_email, test_locale, test_params from skp_email_template where id = $created")
echo "$row" > "$EVIDENCE/created-row.txt"
test "$row" = 'BOOKING_CANCELED|ACTIVE|verify-email-templates-manage-test@example.test|el|[{"key":"who","value":"verify-email-templates-manage-who"}]'
test "$(db "select count(*) from skp_email_translation where email_template_fk = $created and locale in ('en','el')")" = 2

step "Events after create" "The nonset filter lists no event now that every event has an active template."
nonset=$(api --as $admin GET '/api/admin/email/events?filter=nonset')
echo "$nonset" > "$EVIDENCE/nonset-after-create.json"
jq -e '. == []' <<< "$nonset" > /dev/null

step "Update template" "An admin changes the test settings and both translations of the created template; a read back shows each new value."
en_id=$(jq -er '.translations.en.id' <<< "$read_back")
el_id=$(jq -er '.translations.el.id' <<< "$read_back")
update=$(jq -nc --argjson en "$en_id" --argjson el "$el_id" '{status: "ACTIVE", event: "BOOKING_CANCELED",
  test: {email: "verify-email-templates-manage-test2@example.test", locale: "en", params: [{key: "who", value: "verify-email-templates-manage-who2"}, {key: "list", value: ["a", "b"]}]},
  translations: {
    en: {id: $en, status: "ACTIVE", subject: "verify-email-templates-manage-subject-en2", body: "<p>verify-email-templates-manage-body-en2</p>"},
    el: {id: $el, status: "ACTIVE", subject: "verify-email-templates-manage-subject-el2", body: "<p>verify-email-templates-manage-body-el2</p>"}}}')
updated=$(api --as $admin --json "$update" PUT "/api/admin/email/templates/$created")
echo "$updated" > "$EVIDENCE/updated.json"
check='.id == $id and .test.email == "verify-email-templates-manage-test2@example.test"
  and .test.params == [{"key": "who", "value": "verify-email-templates-manage-who2"}, {"key": "list", "value": ["a", "b"]}]
  and .translations.en.subject == "verify-email-templates-manage-subject-en2" and .translations.en.body == "<p>verify-email-templates-manage-body-en2</p>"
  and .translations.el.subject == "verify-email-templates-manage-subject-el2" and .translations.el.body == "<p>verify-email-templates-manage-body-el2</p>"'
jq -e --argjson id "$created" "$check" <<< "$updated" > /dev/null
read_back=$(api --as $admin GET "/api/admin/email/templates/$created")
echo "$read_back" > "$EVIDENCE/updated-read-back.json"
jq -e --argjson id "$created" "$check" <<< "$read_back" > /dev/null
test "$(db "select count(*) from skp_email_translation where email_template_fk = $created")" = 2

step "Ignore translation ids" "An admin updates the created template with the id of the register template's English translation on one locale and no id on the other; the register translation keeps its text, and both updates land on the created template's own rows."
foreign_id=$(db "select t.id from skp_email_translation t join skp_email_template e on e.id = t.email_template_fk where e.event = 'REGISTER' and e.status = 'ACTIVE' and t.locale = 'en'")
foreign_before=$(db "select email_template_fk, locale, subject, md5(body) from skp_email_translation where id = $foreign_id")
own_rows() { db "select string_agg(locale || ':' || id, ',' order by locale) from skp_email_translation where email_template_fk = $created"; }
rows_before=$(own_rows)
taken=$(jq -c --argjson id "$foreign_id" '.translations.en.id = $id | .translations.en.subject = "verify-email-templates-manage-taken" | del(.translations.el.id)' <<< "$update")
api --as $admin --json "$taken" PUT "/api/admin/email/templates/$created" > "$EVIDENCE/ignored-ids.json"
test "$(db "select email_template_fk, locale, subject, md5(body) from skp_email_translation where id = $foreign_id")" = "$foreign_before"
test "$(own_rows)" = "$rows_before"
jq -e '.translations.en.subject == "verify-email-templates-manage-taken"' "$EVIDENCE/ignored-ids.json" > /dev/null

step "Update unknown template" "Updating an id no template has answers 404."
api --as $admin --expect 404 --json "$valid" PUT /api/admin/email/templates/99999999 > /dev/null

step "Delete created template" "An admin deletes the created template; it is marked deleted and leaves the list while register stays."
api --as $admin DELETE "/api/admin/email/templates/$created" > /dev/null
test "$(db "select status from skp_email_template where id = $created")" = DELETED
listed=$(api --as $admin GET /api/admin/email/templates)
jq -e --argjson id "$created" 'any(.[]; .id == 1) and (any(.[]; .id == $id) | not)' <<< "$listed" > /dev/null

step "Events after delete" "With no active template left for booking-canceled, the nonset filter lists that event."
nonset=$(api --as $admin GET '/api/admin/email/events?filter=nonset')
echo "$nonset" > "$EVIDENCE/nonset-after-delete.json"
jq -e '. == ["BOOKING_CANCELED"]' <<< "$nonset" > /dev/null
