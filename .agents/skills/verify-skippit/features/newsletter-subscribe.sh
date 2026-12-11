# A visitor signs an email up for the launch newsletter, confirms it through the link in the confirmation email and gets a welcome email.
# touches: src/main/java/com/skippit/email/EmailFacade.java src/main/java/com/skippit/newsletter/NewsletterRest.java src/main/java/com/skippit/newsletter/NewsletterRepository.java src/main/java/com/skippit/newsletter/NewsletterService.java src/main/java/com/skippit/newsletter/TransformNewsletter.java src/main/resources/db/migration/V15__newsletter_confirmation.sql
# covers: POST /api/newsletter, PUT /api/newsletter
# expects: subscribing stores the email, the crew types, type LAUNCH and a generated unsubscribe token, unconfirmed, and returns the new id (NewsletterRest.java: launchNewsletter; TransformNewsletter.java: fromDto) -> Subscribe
# expects: every subscription gets its own random unsubscribe token (TransformNewsletter.java: fromDto) -> Subscribe
# expects: the subscriber receives the "Confirm your subscription to the Skippit newsletter" email whose link is the web origin, the confirm path and the token, and no welcome email yet (EmailFacade.java: sendNewsletterConfirm) -> Confirmation email
# expects: subscribing an unconfirmed email again within 15 minutes, also many times at once, succeeds without another email, so nobody can flood an address (NewsletterRest.java: launchNewsletter; NewsletterRepository.java: markConfirmationSent) -> Subscribe again soon
# expects: subscribing an unconfirmed email again after 15 minutes, or one subscribed before confirmation existed, sends the confirmation email again and keeps the stored crew types, since anyone can send it (NewsletterRest.java: launchNewsletter) -> Subscribe again
# expects: confirming with the token marks only that subscriber confirmed, keeps the crew types and sends the "Skippit Newsletter Subscription" email with the unsubscribe link (NewsletterRest.java: confirm; EmailFacade.java: sendNewsletterSubscribe) -> Confirm
# expects: confirming a second time succeeds, keeps the first time and sends no second welcome email, also many times at once (NewsletterRest.java: confirm; NewsletterRepository.java: markConfirmed) -> Confirm, Confirm again
# expects: confirming with an unknown token is refused with 404, and without a token with 400 (NewsletterRest.java: confirm) -> Refuse unknown token
# expects: subscribing an email that is already confirmed is refused with 409 and stores no second row (NewsletterRest.java: launchNewsletter; NewsletterService.java: findOneByEmail) -> Refuse duplicate
# expects: an empty email is refused with 400 (LaunchNewsletterDto.java: email) -> Refuse invalid
# expects: an empty crew type list is refused with 400 (LaunchNewsletterDto.java: crewTypes) -> Refuse invalid
# expects: an unknown crew type is refused with 400 (LaunchNewsletterDto.java: crewTypes) -> Refuse invalid

a=verify-newsletter-subscribe-a-$$@example.test
b=verify-newsletter-subscribe-b-$$@example.test
mails_to() { curl -sS --max-time 10 -G "$SKIPPIT_MAIL_UI_URL/api/v1/search" --data-urlencode "query=to:\"$1\" subject:\"$2\"" | jq .messages_count; }
cleanup() { db "delete from skp_newsletter where email like 'verify-newsletter-subscribe-%'" > /dev/null || true; }
cleanup

step "Subscribe" "Two visitors subscribe with different crew types; each gets an id, and each stored row holds the email, crew types, type LAUNCH and its own UUID token, and is not confirmed."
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
test "$(db "select count(*) from skp_newsletter where email in ('$a', '$b') and confirmed_at is null")" = 2

step "Confirmation email" "The first subscriber gets the confirmation email with a link to the confirm page with the stored token, and no welcome email."
mail "$a" 'Confirm your subscription to the Skippit newsletter' > "$EVIDENCE/confirm-mail.json"
jq -e --arg link "http://localhost:3000/newsletter/confirm?token=$token_a" '(.Text | contains($link)) and (.HTML | contains($link))' "$EVIDENCE/confirm-mail.json" > /dev/null
test "$(mails_to "$a" 'Skippit Newsletter Subscription')" = 0

step "Subscribe again soon" "Subscribing the unconfirmed email again five times at once answers with the same id each time and sends no other email."
again() { api --json "{\"email\":\"$a\",\"crewTypes\":[\"DECKHAND\",\"COOK\"]}" POST /api/newsletter; }
for n in 1 2 3 4 5; do again > "$EVIDENCE/again-$n.txt" & done
wait
for n in 1 2 3 4 5; do test "$(cat "$EVIDENCE/again-$n.txt")" = "$id_a"; done
test "$(mails_to "$a" 'Confirm your subscription to the Skippit newsletter')" = 1

step "Subscribe again" "Subscribing again 16 minutes after the first email, and as an address subscribed before confirmation existed, each sends another confirmation email and leaves the stored crew types and token."
db "update skp_newsletter set confirmation_sent_at = confirmation_sent_at - interval '16 minutes' where email = '$a'" > /dev/null
test "$(again)" = "$id_a"
test "$(mails_to "$a" 'Confirm your subscription to the Skippit newsletter')" = 2
db "update skp_newsletter set confirmation_sent_at = null where email = '$a'" > /dev/null
test "$(again)" = "$id_a"
test "$(mails_to "$a" 'Confirm your subscription to the Skippit newsletter')" = 3
mails_to "$a" 'Confirm your subscription to the Skippit newsletter' > "$EVIDENCE/confirmation-emails.txt"
test "$(db "select crew_types::jsonb, unsubscribe_token from skp_newsletter where email = '$a'")" = '["DECKHAND", "HOSTESS"]'"|$token_a"

step "Confirm" "Confirming five times at once with the first subscriber's token marks only that row confirmed, keeps its crew types, and sends one welcome email with the unsubscribe link."
for n in 1 2 3 4 5; do api PUT "/api/newsletter?token=$token_a" > /dev/null & done
wait
row=$(db "select email, crew_types::jsonb, confirmed_at from skp_newsletter where email in ('$a', '$b') order by email")
echo "$row" > "$EVIDENCE/confirmed-rows.txt"
confirmed=$(db "select confirmed_at from skp_newsletter where email = '$a' and crew_types::jsonb = '[\"DECKHAND\", \"HOSTESS\"]'")
test -n "$confirmed"
test "$(db "select count(*) from skp_newsletter where email = '$b' and confirmed_at is null")" = 1
mail "$a" 'Skippit Newsletter Subscription' > "$EVIDENCE/welcome-mail.json"
jq -e --arg link "http://localhost:3000/newsletter/unsubscribe?token=$token_a" '(.Text | contains($link)) and (.HTML | contains($link))' "$EVIDENCE/welcome-mail.json" > /dev/null
test "$(mails_to "$a" 'Skippit Newsletter Subscription')" = 1

step "Confirm again" "The same link again succeeds, keeps the first confirmation time and sends no second welcome email."
api PUT "/api/newsletter?token=$token_a" > /dev/null
test "$(db "select confirmed_at from skp_newsletter where email = '$a'")" = "$confirmed"
test "$(mails_to "$a" 'Skippit Newsletter Subscription')" = 1

step "Refuse unknown token" "A made-up token answers 404 and a missing one 400; the second subscriber stays unconfirmed."
api --expect 404 PUT "/api/newsletter?token=verify-newsletter-subscribe-nope" > /dev/null
api --expect 400 PUT /api/newsletter > /dev/null
test "$(db "select count(*) from skp_newsletter where email = '$b' and confirmed_at is null")" = 1

step "Refuse duplicate" "Subscribing the confirmed email again answers 409, and only one row exists for it."
api --expect 409 --json "{\"email\":\"$a\",\"crewTypes\":[\"COOK\"]}" POST /api/newsletter > /dev/null
test "$(db "select count(*) from skp_newsletter where email = '$a'")" = 1

step "Refuse invalid" "An empty email, an empty crew type list and an unknown crew type each answer 400 and store nothing."
api --expect 400 --json '{"email":"","crewTypes":["SKIPPER"]}' POST /api/newsletter > /dev/null
api --expect 400 --json "{\"email\":\"verify-newsletter-subscribe-c@example.test\",\"crewTypes\":[]}" POST /api/newsletter > /dev/null
api --expect 400 --json "{\"email\":\"verify-newsletter-subscribe-c@example.test\",\"crewTypes\":[\"BOGUS\"]}" POST /api/newsletter > /dev/null
test "$(db "select count(*) from skp_newsletter where email like 'verify-newsletter-subscribe-c%'")" = 0
