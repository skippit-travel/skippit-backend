# A subscriber unsubscribes from the launch newsletter with the token from the email and gets a goodbye email.
# touches: src/main/java/com/skippit/email/EmailFacade.java src/main/java/com/skippit/newsletter/NewsletterRest.java src/main/java/com/skippit/newsletter/NewsletterService.java
# covers: DELETE /api/newsletter
# expects: unsubscribing with a valid token removes that subscriber's row and leaves the others (NewsletterRest.java: unsubscribe; NewsletterService.java: findOneByUnsubscribeToken, deleteByUnsubscribeToken) -> Unsubscribe
# expects: the former subscriber receives the "Skippit unsubscribed from newsletter" email (EmailFacade.java: sendNewsletterUnsubscribe) -> Unsubscribe email
# expects: an unknown or already used token is refused with 404 (NewsletterRest.java: unsubscribe; NewsletterService.java: findOneByUnsubscribeToken) -> Refuse unknown token
# expects: a request without a token is refused with 400 (NewsletterRest.java: unsubscribe) -> Refuse missing token

a=verify-newsletter-unsubscribe-a@example.test
b=verify-newsletter-unsubscribe-b@example.test
cleanup() { db "delete from skp_newsletter where email like 'verify-newsletter-unsubscribe-%'" > /dev/null || true; }
cleanup
api --json "{\"email\":\"$a\",\"crewTypes\":[\"SKIPPER\"]}" POST /api/newsletter > /dev/null
api --json "{\"email\":\"$b\",\"crewTypes\":[\"COOK\"]}" POST /api/newsletter > /dev/null
token_a=$(db "select unsubscribe_token from skp_newsletter where email = '$a'")

step "Unsubscribe" "Unsubscribing with the first subscriber's token succeeds; its row is gone and the second subscriber's row stays."
api DELETE "/api/newsletter?token=$token_a" > /dev/null
test "$(db "select count(*) from skp_newsletter where email = '$a'")" = 0
test "$(db "select count(*) from skp_newsletter where email = '$b'")" = 1

step "Unsubscribe email" "The first subscriber receives the unsubscribed email."
mail "$a" 'Skippit unsubscribed from newsletter' > "$EVIDENCE/unsubscribe-mail.json"
jq -e '.Subject == "Skippit unsubscribed from newsletter" and (.Text | contains("Why ma dude?"))' "$EVIDENCE/unsubscribe-mail.json" > /dev/null

step "Refuse unknown token" "The used token and a made-up token both answer 404, and the second subscriber stays."
api --expect 404 DELETE "/api/newsletter?token=$token_a" > /dev/null
api --expect 404 DELETE "/api/newsletter?token=verify-newsletter-unsubscribe-nope" > /dev/null
test "$(db "select count(*) from skp_newsletter where email = '$b'")" = 1

step "Refuse missing token" "A DELETE with no token answers 400."
api --expect 400 DELETE /api/newsletter > /dev/null
