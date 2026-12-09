# Anyone lists the launch newsletter subscribers, and sees a subscriber appear after subscribing and disappear after unsubscribing.
# touches: src/main/java/com/skippit/newsletter/NewsletterRest.java src/main/java/com/skippit/newsletter/NewsletterService.java
# covers: GET /api/newsletter
# expects: the list shows each subscriber with id, insert time, type LAUNCH, email, unsubscribe token and crew types, to an anonymous caller too (NewsletterRest.java: get; NewsletterService.java: findAllResponses) -> Subscribe two, List subscribers
# expects: a subscriber who unsubscribed is gone from the list while the other stays (NewsletterRest.java: get; NewsletterService.java: findAllResponses) -> List after unsubscribe

a=verify-newsletter-list-a@example.test
b=verify-newsletter-list-b@example.test
cleanup() { db "delete from skp_newsletter where email like 'verify-newsletter-list-%'" > /dev/null || true; }
cleanup

step "Subscribe two" "Two emails subscribe to the launch newsletter; neither is listed before."
api GET /api/newsletter > "$EVIDENCE/list-before.json"
jq -e --arg a "$a" --arg b "$b" 'map(select(.email == $a or .email == $b)) | length == 0' "$EVIDENCE/list-before.json" > /dev/null
api --json "{\"email\":\"$a\",\"crewTypes\":[\"SKIPPER\",\"COOK\"]}" POST /api/newsletter > /dev/null
api --json "{\"email\":\"$b\",\"crewTypes\":[\"CLIENT\"]}" POST /api/newsletter > /dev/null

step "List subscribers" "An anonymous GET lists both subscribers with id, insertedAt, type LAUNCH, email, unsubscribeToken and crewTypes."
api GET /api/newsletter > "$EVIDENCE/list-after-subscribe.json"
jq -e --arg a "$a" --arg b "$b" '
  (map(select(.email == $a)) | length == 1 and .[0].type == "LAUNCH" and (.[0].id | type) == "number" and (.[0].insertedAt | type) == "string"
     and (.[0].unsubscribeToken | test("^[0-9a-f-]{36}$")) and .[0].crewTypes == ["SKIPPER","COOK"])
  and (map(select(.email == $b)) | length == 1 and .[0].type == "LAUNCH" and .[0].crewTypes == ["CLIENT"])' "$EVIDENCE/list-after-subscribe.json" > /dev/null

step "List after unsubscribe" "After the first subscriber unsubscribes, the list no longer holds it and still holds the second."
token=$(jq -er --arg a "$a" '.[] | select(.email == $a) | .unsubscribeToken' "$EVIDENCE/list-after-subscribe.json")
api DELETE "/api/newsletter?token=$token" > /dev/null
api GET /api/newsletter > "$EVIDENCE/list-after-unsubscribe.json"
jq -e --arg a "$a" --arg b "$b" '(map(select(.email == $b)) | length == 1) and (map(select(.email == $a)) | length == 0)' "$EVIDENCE/list-after-unsubscribe.json" > /dev/null
