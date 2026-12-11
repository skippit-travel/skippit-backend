# An admin lists the launch newsletter subscribers, and sees a subscriber appear after subscribing and disappear after unsubscribing.
# touches: src/main/java/com/skippit/newsletter/AdminNewsletterRest.java src/main/java/com/skippit/newsletter/NewsletterService.java src/main/java/com/skippit/security/config/SecurityConfig.java
# covers: GET /api/admin/newsletter
# expects: an anonymous caller and a non-admin account are refused the subscriber list, on the admin route and on the old public route, which only permits subscribe and unsubscribe (SecurityConfig.java: securityFilterChain) -> Refuse others
# expects: an admin lists each subscriber with id, insert time, type LAUNCH, email, unsubscribe token and crew types, and with the confirmation time only when it confirmed (AdminNewsletterRest.java: get; NewsletterService.java: findAllResponses) -> Subscribe two, List subscribers
# expects: a subscriber who unsubscribed is gone from the list while the other stays (AdminNewsletterRest.java: get; NewsletterService.java: findAllResponses) -> List after unsubscribe

a=verify-newsletter-list-a@example.test
b=verify-newsletter-list-b@example.test
cleanup() { db "delete from skp_newsletter where email like 'verify-newsletter-list-%'" > /dev/null || true; }
cleanup

account verify-newsletter-list-admin admin > /dev/null
account verify-newsletter-list-business business > /dev/null

step "Subscribe two" "Two emails that are not subscribed yet subscribe to the launch newsletter."
test "$(db "select count(*) from skp_newsletter where email like 'verify-newsletter-list-%'")" = 0
api --json "{\"email\":\"$a\",\"crewTypes\":[\"SKIPPER\",\"COOK\"]}" POST /api/newsletter > /dev/null
api --json "{\"email\":\"$b\",\"crewTypes\":[\"CLIENT\"]}" POST /api/newsletter > /dev/null

step "Refuse others" "An anonymous caller and a business account get 403 on GET /api/admin/newsletter; on the old GET /api/newsletter the anonymous caller gets 403 and the business account 405. No body holds a subscriber."
refuse() {
  local label=$1 status=$2 path=$3; shift 3
  api "$@" --expect "$status" GET "$path" > "$EVIDENCE/refused-$label.json" 2>&1
  ! grep -q "verify-newsletter-list-" "$EVIDENCE/refused-$label.json"
}
refuse anonymous-admin 403 /api/admin/newsletter
refuse business-admin 403 /api/admin/newsletter --as verify-newsletter-list-business
refuse anonymous-public 403 /api/newsletter
refuse business-public 405 /api/newsletter --as verify-newsletter-list-business

step "List subscribers" "The first subscriber confirms; the admin's GET /api/admin/newsletter lists both subscribers with id, insertedAt, type LAUNCH, email, unsubscribeToken and crewTypes, and only the first with confirmedAt."
api PUT "/api/newsletter?token=$(db "select unsubscribe_token from skp_newsletter where email = '$a'")" > /dev/null
api --as verify-newsletter-list-admin GET /api/admin/newsletter > "$EVIDENCE/list-after-subscribe.json"
jq -e --arg a "$a" --arg b "$b" '
  (map(select(.email == $a)) | length == 1 and .[0].type == "LAUNCH" and (.[0].id | type) == "number" and (.[0].insertedAt | type) == "string"
     and (.[0].unsubscribeToken | test("^[0-9a-f-]{36}$")) and .[0].crewTypes == ["SKIPPER","COOK"] and (.[0].confirmedAt | type) == "string")
  and (map(select(.email == $b)) | length == 1 and .[0].type == "LAUNCH" and .[0].crewTypes == ["CLIENT"] and (.[0] | has("confirmedAt") | not))' "$EVIDENCE/list-after-subscribe.json" > /dev/null

step "List after unsubscribe" "After the first subscriber unsubscribes, the admin list no longer holds it and still holds the second."
token=$(jq -er --arg a "$a" '.[] | select(.email == $a) | .unsubscribeToken' "$EVIDENCE/list-after-subscribe.json")
api DELETE "/api/newsletter?token=$token" > /dev/null
api --as verify-newsletter-list-admin GET /api/admin/newsletter > "$EVIDENCE/list-after-unsubscribe.json"
jq -e --arg a "$a" --arg b "$b" '(map(select(.email == $b)) | length == 1) and (map(select(.email == $a)) | length == 0)' "$EVIDENCE/list-after-unsubscribe.json" > /dev/null
