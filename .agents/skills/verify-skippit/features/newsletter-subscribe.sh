# A visitor subscribes an email to the launch newsletter and gets a confirmation email with an unsubscribe link.
# touches: src/main/java/com/skippit/email/EmailFacade.java src/main/java/com/skippit/newsletter/NewsletterRest.java src/main/java/com/skippit/newsletter/NewsletterService.java src/main/java/com/skippit/newsletter/TransformNewsletter.java
# covers: POST /api/newsletter
# expects: subscribing stores the email, the crew types, type LAUNCH and a generated unsubscribe token, and returns the new id (NewsletterRest.java: launchNewsletter; TransformNewsletter.java: fromDto) -> Subscribe
# expects: every subscription gets its own random unsubscribe token (TransformNewsletter.java: fromDto) -> Subscribe
# expects: the subscriber receives the "Skippit Newsletter Subscription" email whose link is the web origin, the unsubscribe path and the token (EmailFacade.java: sendNewsletterSubscribe) -> Subscribe email
# expects: subscribing an email that is already subscribed is refused with 409 and stores no second row (NewsletterRest.java: launchNewsletter; NewsletterService.java: findOneByEmail) -> Refuse duplicate
# expects: an empty email is refused with 400 (LaunchNewsletterDto.java: email) -> Refuse invalid
# expects: an empty crew type list is refused with 400 (LaunchNewsletterDto.java: crewTypes) -> Refuse invalid
# expects: an unknown crew type is refused with 400 (LaunchNewsletterDto.java: crewTypes) -> Refuse invalid

a=verify-newsletter-subscribe-a@example.test
b=verify-newsletter-subscribe-b@example.test
cleanup() { db "delete from skp_newsletter where email like 'verify-newsletter-subscribe-%'" > /dev/null || true; }
cleanup

step "Subscribe" "Two visitors subscribe with different crew types; each gets an id, and each stored row holds the email, crew types, type LAUNCH and its own UUID token."
id_a=$(api --json "{\"email\":\"$a\",\"crewTypes\":[\"DECKHAND\",\"HOSTESS\"]}" POST /api/newsletter)
id_b=$(api --json "{\"email\":\"$b\",\"crewTypes\":[\"OTHER\"]}" POST /api/newsletter)
test "$id_a" -ne "$id_b"
row=$(db "select id, type, crew_types::jsonb, unsubscribe_token from skp_newsletter where email = '$a'")
echo "$row" > "$EVIDENCE/row-a.txt"
IFS='|' read -r rid rtype rcrew token_a <<< "$row"
test "$rid" = "$id_a" && test "$rtype" = LAUNCH && test "$rcrew" = '["DECKHAND", "HOSTESS"]'
[[ "$token_a" =~ ^[0-9a-f-]{36}$ ]]
token_b=$(db "select unsubscribe_token from skp_newsletter where email = '$b'")
test "$token_a" != "$token_b"

step "Subscribe email" "The first subscriber's confirmation email has the subscription subject and a link to the unsubscribe page with the stored token."
mail "$a" 'Skippit Newsletter Subscription' > "$EVIDENCE/subscribe-mail.json"
jq -e --arg link "http://localhost:3000/newsletter/unsubscribe?token=$token_a" '.Subject == "Skippit Newsletter Subscription" and (.Text | contains($link)) and (.HTML | contains($link))' "$EVIDENCE/subscribe-mail.json" > /dev/null

step "Refuse duplicate" "Subscribing the first email again answers 409, and only one row exists for it."
api --expect 409 --json "{\"email\":\"$a\",\"crewTypes\":[\"COOK\"]}" POST /api/newsletter > /dev/null
test "$(db "select count(*) from skp_newsletter where email = '$a'")" = 1

step "Refuse invalid" "An empty email, an empty crew type list and an unknown crew type each answer 400 and store nothing."
api --expect 400 --json '{"email":"","crewTypes":["SKIPPER"]}' POST /api/newsletter > /dev/null
api --expect 400 --json "{\"email\":\"verify-newsletter-subscribe-c@example.test\",\"crewTypes\":[]}" POST /api/newsletter > /dev/null
api --expect 400 --json "{\"email\":\"verify-newsletter-subscribe-c@example.test\",\"crewTypes\":[\"BOGUS\"]}" POST /api/newsletter > /dev/null
test "$(db "select count(*) from skp_newsletter where email like 'verify-newsletter-subscribe-c%'")" = 0
