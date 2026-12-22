# The owner of a rejected skipper listing gets an email with the reason and a link to the listing.
# touches: src/main/java/com/skippit/skipper/SkipperService.java src/main/java/com/skippit/email/EmailFacade.java src/main/java/com/skippit/email/EmailEvent.java src/main/java/com/skippit/config/SkippitProperties.java src/main/resources/db/migration/V37__listing_rejected_email.sql
# expects: rejecting a listing emails its owner the reason, with its line breaks and as plain text, and a link to edit the listing (SkipperService.java: reject, emailRejection; EmailFacade.java: sendListingRejected) -> Email the owner
# expects: an owner who reads Greek gets the email in Greek with a link to the Greek site (EmailFacade.java: sendListingRejected) -> Email in Greek
# expects: a rejection that is refused sends no email (SkipperService.java: reject) -> Refused rejection
# expects: a rejection is saved and answers OK when its email cannot be prepared (SkipperService.java: emailRejection) -> Missing template
# shares: marketplace: takes the LISTING_REJECTED template away for a moment, which email-language also reads

owner=verify-lrre-$$-own
admin=verify-lrre-$$-adm
to=$owner@example.test
base=/api/admin/listings/skippers

cleanup() {
  db "update skp_email_template set status = 'ACTIVE' where event = 'LISTING_REJECTED'" > /dev/null || true
  db "update skp_product set status = 'DELETED' where user_fk in (select id from skp_user where email like 'verify-lrre-$$-%')" > /dev/null || true
}

account "$admin" admin > /dev/null
id=$(skipper "$owner" --status PENDING)
reject() { api --as "$admin" "${@:2}" --json "$(jq -nc --arg r "$1" '{reason: $r}')" PUT $base/$id/reject > /dev/null; }
set_pending() { api --as "$admin" PUT "$base/$id/status?status=PENDING" > /dev/null; }
rejection_mails() { curl -fsS --max-time 10 -G "$SKIPPIT_MAIL_UI_URL/api/v1/search" --data-urlencode "query=to:\"$to\" $1" | jq '.messages | length'; }

step "Email the owner" "The admin rejects the listing with a reason of two lines that holds a tag; the owner's email shows the reason as written and links to the listing."
reject $'The <b>ID photo</b> is blurred.\nPlease take a new one.'
mail "$to" 'Your listing needs changes' > "$EVIDENCE/rejected-english.json"
jq -e --arg id "$id" '(.HTML | gsub("\r"; "") | contains("The &lt;b&gt;ID photo&lt;/b&gt; is blurred.\nPlease take a new one.") and contains("white-space: pre-line")
  and test("href=\"http://localhost:[0-9]+/listing/crew/\($id)/personal\"")) and (.Text | contains("submit it for review again"))' "$EVIDENCE/rejected-english.json" > /dev/null

step "Refused rejection" "The admin rejects the rejected listing again and gets 409; after a later rejection of the same listing arrives, the owner has had two emails and none with the refused reason."
reject 'Refused reason' --expect 409
set_pending
db "update skp_user set locale = 'el' where email = '$to'" > /dev/null
reject 'Λείπει το δίπλωμα.'
mail "$to" 'Η καταχώρισή σας χρειάζεται αλλαγές' > "$EVIDENCE/rejected-greek.json"
test "$(rejection_mails 'subject:"Your listing needs changes"')" = 1
test "$(rejection_mails '"Refused reason"')" = 0

step "Email in Greek" "The owner reads Greek: that later email is Greek, with the reason and a link to the Greek site."
jq -e --arg id "$id" '(.Text | contains("Λείπει το δίπλωμα.") and contains("υποβάλετέ την ξανά")) and (.HTML | test("href=\"http://localhost:[0-9]+/el/listing/crew/\($id)/personal\""))' "$EVIDENCE/rejected-greek.json" > /dev/null

step "Missing template" "With the email's template taken away, the admin rejects the listing again; the answer is OK and the rejection is stored."
set_pending
db "update skp_email_template set status = 'DELETED' where event = 'LISTING_REJECTED'" > /dev/null
reject 'No template'
test "$(db "select p.status, c.rejection_reason from skp_product p join skp_crew c on c.id = p.id where p.id = $id")" = 'REJECTED|No template'
