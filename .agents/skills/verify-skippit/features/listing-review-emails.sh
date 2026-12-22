# The owner of a skipper listing gets an email when an admin approves it, or rejects it with a reason; both link to the listing.
# touches: src/main/java/com/skippit/skipper/SkipperService.java src/main/java/com/skippit/email/EmailFacade.java src/main/java/com/skippit/email/EmailEvent.java src/main/java/com/skippit/config/SkippitProperties.java src/main/resources/db/migration/V37__listing_review_emails.sql
# expects: rejecting a listing emails its owner the reason, with its line breaks and as plain text, and a link to edit the listing (SkipperService.java: reject, emailOwner; EmailFacade.java: sendListingRejected) -> Rejection email
# expects: an owner who reads Greek gets the rejection email in Greek with a link to the Greek site (EmailFacade.java: sendListingRejected) -> Rejection in Greek
# expects: a rejection that is refused sends no email (SkipperService.java: reject) -> Refused rejection
# expects: approving a listing emails its owner, with a link to the owner's page of the listing (SkipperService.java: changeStatus, emailOwner; EmailFacade.java: sendListingApproved) -> Approval email
# expects: an owner who reads Greek gets the approval email in Greek with a link to the Greek site (EmailFacade.java: sendListingApproved) -> Approval in Greek
# expects: a refused approval, any other status change by an admin, and an owner who shows their hidden listing again send no approval email (SkipperService.java: changeStatus) -> Other changes
# expects: a rejection and an approval are saved and answer OK when their email cannot be prepared (SkipperService.java: emailOwner) -> Missing templates
# shares: marketplace: takes the LISTING_REJECTED and LISTING_APPROVED templates away for a moment, which email-language also reads

owner=verify-lrre-$$-own
admin=verify-lrre-$$-adm
to=$owner@example.test
base=/api/admin/listings/skippers

cleanup() {
  db "update skp_email_template set status = 'ACTIVE' where event in ('LISTING_REJECTED', 'LISTING_APPROVED')" > /dev/null || true
  db "update skp_product set status = 'DELETED' where user_fk in (select id from skp_user where email like 'verify-lrre-$$-%')" > /dev/null || true
}

account "$admin" admin > /dev/null
id=$(skipper "$owner" --status PENDING)
reject() { api --as "$admin" "${@:2}" --json "$(jq -nc --arg r "$1" '{reason: $r}')" PUT $base/$id/reject > /dev/null; }
set_status() { api --as "$admin" "${@:2}" PUT "$base/$id/status?status=$1" > /dev/null; }
owner_sets() { api --as "$owner" --json "{\"status\":\"$1\"}" PUT /api/business/listings/skippers/$id/status > /dev/null; }
read_in() { db "update skp_user set locale = '$1' where email = '$to'" > /dev/null; }
count_mails() { curl -fsS --max-time 10 -G "$SKIPPIT_MAIL_UI_URL/api/v1/search" --data-urlencode "query=to:\"$to\" $1" | jq '.messages | length'; }
row() { db "select p.status, c.rejection_reason from skp_product p join skp_crew c on c.id = p.id where p.id = $id"; }

step "Rejection email" "The admin rejects the listing with a reason of two lines that holds a tag; the owner's email shows the reason as written and links to the listing."
reject $'The <b>ID photo</b> is blurred.\nPlease take a new one.'
mail "$to" 'Your listing needs changes' > "$EVIDENCE/rejected-english.json"
jq -e --arg id "$id" '(.HTML | gsub("\r"; "") | contains("The &lt;b&gt;ID photo&lt;/b&gt; is blurred.\nPlease take a new one.") and contains("white-space: pre-line")
  and test("href=\"http://localhost:[0-9]+/listing/crew/\($id)/personal\"")) and (.Text | contains("submit it for review again"))' "$EVIDENCE/rejected-english.json" > /dev/null

step "Refused rejection" "The admin rejects the rejected listing again and gets 409; after a later rejection of the same listing arrives, the owner has had two emails and none with the refused reason."
reject 'Refused reason' --expect 409
set_status PENDING
read_in el
reject 'Λείπει το δίπλωμα.'
mail "$to" 'Η καταχώρισή σας χρειάζεται αλλαγές' > "$EVIDENCE/rejected-greek.json"
test "$(count_mails 'subject:"Your listing needs changes"')" = 1
test "$(count_mails '"Refused reason"')" = 0

step "Rejection in Greek" "The owner reads Greek: that later email is Greek, with the reason and a link to the Greek site."
jq -e --arg id "$id" '(.Text | contains("Λείπει το δίπλωμα.") and contains("υποβάλετέ την ξανά")) and (.HTML | test("href=\"http://localhost:[0-9]+/el/listing/crew/\($id)/personal\""))' "$EVIDENCE/rejected-greek.json" > /dev/null

step "Approval email" "The owner reads English again and the admin approves the listing; the owner's email says so and links to their page of the listing."
read_in en
set_status PENDING
set_status ACTIVE
mail "$to" 'Your listing is approved' > "$EVIDENCE/approved-english.json"
jq -e --arg id "$id" '(.Text | contains("Customers can now see it on Skippit.")) and (.HTML | test("href=\"http://localhost:[0-9]+/business/listings/skippers/\($id)\""))' "$EVIDENCE/approved-english.json" > /dev/null

step "Other changes" "The admin approves the active listing again and gets 409, the owner hides and shows it, and the admin sets it to REJECTED and gets 409 when approving it; after a later approval arrives in Greek, the owner has had one approval email in each language."
set_status ACTIVE --expect 409
owner_sets HIDDEN
owner_sets ACTIVE
set_status REJECTED
set_status ACTIVE --expect 409
set_status PENDING
read_in el
set_status ACTIVE
mail "$to" 'Η καταχώρισή σας εγκρίθηκε' > "$EVIDENCE/approved-greek.json"
test "$(count_mails 'subject:"Your listing is approved"')" = 1
test "$(count_mails 'subject:"Η καταχώρισή σας εγκρίθηκε"')" = 1

step "Approval in Greek" "That later email is Greek and links to the owner's page of the listing on the Greek site."
jq -e --arg id "$id" '(.Text | contains("Οι πελάτες μπορούν πλέον να τη δουν στο Skippit.")) and (.HTML | test("href=\"http://localhost:[0-9]+/el/business/listings/skippers/\($id)\""))' "$EVIDENCE/approved-greek.json" > /dev/null

step "Missing templates" "With the templates of both emails taken away, the admin rejects the listing and later approves it; each answer is OK and each change is stored."
db "update skp_email_template set status = 'DELETED' where event in ('LISTING_REJECTED', 'LISTING_APPROVED')" > /dev/null
set_status PENDING
reject 'No template'
test "$(row)" = 'REJECTED|No template'
set_status PENDING
set_status ACTIVE
test "$(row)" = 'ACTIVE|'
