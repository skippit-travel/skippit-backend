# An admin lists the email events, lists the email templates and opens one template with its translations.
# touches: src/main/java/com/skippit/email/EmailEventRest.java src/main/java/com/skippit/email/EmailTemplate.java src/main/java/com/skippit/email/EmailTemplateRest.java
# covers: GET /api/admin/email/events, GET /api/admin/email/templates, GET /api/admin/email/templates/{id}
# expects: an admin lists every email event, in the enum's order (EmailEventRest.java: get) -> List events
# expects: any filter other than nonset leaves the event list whole (EmailEventRest.java: get) -> Unknown filter
# expects: a non-admin account and an anonymous caller are refused the events, the templates and a template (403, the app's Http403ForbiddenEntryPoint) -> Refuse others
# expects: an admin lists the active templates, each with its status, event and translations (EmailTemplateRest.java: get) -> List templates
# expects: an admin opens one template with its test settings and every translation (EmailTemplateRest.java: get) -> Open template
# expects: a template without test settings shows no test (EmailTemplateRest.java: get) -> Open template without test
# expects: an unknown template id answers 404 (EmailTemplateRest.java: get) -> Open unknown template
# shares: marketplace: checks the active REGISTER template

account verify-email-templates-browse-admin admin > /dev/null
account verify-email-templates-browse-user user > /dev/null

step "Refuse others" "A user account and a caller without a token get 403 for the events, the templates and one template."
for path in /api/admin/email/events /api/admin/email/templates /api/admin/email/templates/1; do
  api --as verify-email-templates-browse-user --expect 403 GET "$path" > /dev/null
  api --expect 403 GET "$path" > /dev/null
done

step "List events" "An admin lists the events; all twenty-four come back in the enum's order."
events=$(api --as verify-email-templates-browse-admin GET /api/admin/email/events)
echo "$events" > "$EVIDENCE/events.json"
jq -e '. == ["REGISTER","PASSWORD_FORGOT","PASSWORD_CHANGE","NEWSLETTER_CONFIRM","NEWSLETTER_SUBSCRIBE","NEWSLETTER_UNSUBSCRIBE","BOOKING_REQUEST_USER","BOOKING_REQUEST_BUSINESS","BOOKING_REQUEST_APPROVE","BOOKING_REQUEST_REJECT","BOOKING_REQUEST_EXPIRED","INSTANT_BOOKING_USER","INSTANT_BOOKING_BUSINESS","INSTANT_BOOKING_EXPIRED","BOOKING_PAYMENT_DUE","BOOKING_PAYMENT_DUE_BUSINESS","BOOKING_PAID_BUSINESS","BOOKING_CANCELED","BOOKING_CANCELED_BUSINESS","BOOKING_REFUNDED","BOOKING_PAYMENT_FAILED","LISTING_REJECTED","LISTING_APPROVED","NEW_MESSAGE"]' <<< "$events" > /dev/null

step "Unknown filter" "A filter other than nonset returns the whole event list."
filtered=$(api --as verify-email-templates-browse-admin GET '/api/admin/email/events?filter=verify-email-templates-browse-other')
echo "$filtered" > "$EVIDENCE/events-filtered.json"
test "$(jq -c . <<< "$filtered")" = "$(jq -c . <<< "$events")"

step "List templates" "An admin lists the templates; every one is active and the register template carries its English translation."
templates=$(api --as verify-email-templates-browse-admin GET /api/admin/email/templates)
echo "$templates" > "$EVIDENCE/templates.json"
jq -e 'length >= 10 and all(.[]; .status == "ACTIVE" and (.event | type) == "string" and (.translations.en.subject | type) == "string")
  and any(.[]; .id == 1 and .event == "REGISTER" and .translations.en.subject == "Verify email")' <<< "$templates" > /dev/null

step "Open template" "An admin opens the register template; its test settings and English translation come back."
one=$(api --as verify-email-templates-browse-admin GET /api/admin/email/templates/1)
echo "$one" > "$EVIDENCE/template-1.json"
jq -e '.id == 1 and .status == "ACTIVE" and .event == "REGISTER" and (.test.email | type) == "string" and (.test.params | length) == 2
  and .test.params[0].key == "name" and .translations.en.subject == "Verify email" and (.translations.en.body | contains("Verify"))
  and .translations.en.status == "ACTIVE"' <<< "$one" > /dev/null

step "Open template without test" "The forgot-password template has no test settings, so its response has no test."
two=$(api --as verify-email-templates-browse-admin GET /api/admin/email/templates/2)
echo "$two" > "$EVIDENCE/template-2.json"
jq -e '.id == 2 and .event == "PASSWORD_FORGOT" and (has("test") | not) and .translations.en.subject == "Forgot Password"' <<< "$two" > /dev/null

step "Open unknown template" "An id no template has answers 404."
api --as verify-email-templates-browse-admin --expect 404 GET /api/admin/email/templates/99999999 > /dev/null
