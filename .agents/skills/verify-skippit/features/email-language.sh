# Skippit's emails reach each person in their own language, English or Greek.
# touches: src/main/java/com/skippit/email/Recipient.java src/main/java/com/skippit/email/EmailService.java src/main/java/com/skippit/email/EmailFacade.java src/main/java/com/skippit/email/EmailTemplate.java src/main/java/com/skippit/user/PersonalSettingsRest.java src/main/java/com/skippit/user/LocaleDto.java src/main/java/com/skippit/user/UserService.java src/main/java/com/skippit/user/User.java src/main/java/com/skippit/user/RegisterService.java src/main/java/com/skippit/newsletter/NewsletterRest.java src/main/resources/db/migration/V27__greek_language.sql
# covers: PUT /api/settings/personal/locale
# expects: registering with locale el stores it and sends the verification email in Greek, with a link to the Greek page (RegisterService.java: createNativeUser; EmailFacade.java: sendRegister) -> Register in Greek
# expects: registering without a locale stores none and sends English (Recipient.java: of) -> Register without a language
# expects: a locale other than en and el is refused with 400 on registration, newsletter sign-up and the setting (LocaleDto.java: SUPPORTED) -> Refuse other languages
# expects: the language can be changed only when signed in, and the next email follows it (PersonalSettingsRest.java: locale; UserService.java: updateLocale) -> Change language
# expects: a booking email uses the language of the booking's own account, also when that account is known only by a social login's email and another account owns the address, and writes the dates in that language (User.java: findRecipient; EmailFacade.java: sendBookingDates) -> Booking dates
# expects: the emails about an instant booking are Greek for a customer and an owner who read Greek (EmailFacade.java: sendInstantBookingUser, sendInstantBookingBusiness, sendInstantBookingExpired) -> Instant bookings
# expects: the refund email is Greek for a customer who reads Greek, with the amount and the dates written in Greek (EmailFacade.java: sendBookingRefunded) -> Refund
# expects: the email about an unread message is Greek for a person who reads Greek, with a link to the Greek site (EmailFacade.java: sendNewMessage) -> New message
# expects: a newsletter sign-up with locale el gets the confirmation, welcome and goodbye emails in Greek, with links to the Greek pages (NewsletterRest.java: launchNewsletter, confirm, unsubscribe) -> Newsletter in Greek
# expects: signing up for the newsletter again in another language sends the confirmation in that language (NewsletterRest.java: launchNewsletter) -> Newsletter in Greek
# expects: an email with no translation for the person's language goes out in English (EmailTemplate.java: findTranslation) -> Missing translation
# expects: every seeded email has a Greek translation (V27__greek_language.sql) -> Seeded translations
# shares: email-templates: checks registration mail in English and Greek

p=verify-email-language-$$
greek=$p-el@example.test
plain=$p-en@example.test
reader=$p-news@example.test
own=$p-own ca=$p-ca
sid="" greek_forgot=""

cleanup() {
  [[ -z "$greek_forgot" ]] || db "update skp_email_translation set locale = 'el' where id = $greek_forgot" > /dev/null || true
  db "delete from skp_newsletter where email = '$reader'" > /dev/null || true
  convs=$(db "select conversation_fk from skp_booking where product_fk = ${sid:-0} and conversation_fk is not null" || true)
  [[ -z "$sid" ]] || search-product --delete "$sid" || true
  for c in $convs; do conversation --delete "$c" || true; done
  search-product --delete-geo "$p" || true
}

registration() { jq -nc --arg e "$1" --arg l "$2" '{email: $e, firstName: "Άννα", lastName: "Probe", password: "Verify-pass-1", passwordRepeat: "Verify-pass-1", acceptTerms: true, roles: ["role.user"]} + (if $l == "" then {} else {locale: $l} end)'; }
locale_of() { db "select coalesce(locale, 'none') from skp_user where email = '$1'"; }
subscribe() { api --json "{\"email\":\"$reader\",\"crewTypes\":[\"SKIPPER\"],\"locale\":\"$1\"}" POST /api/newsletter > /dev/null; }

step "Seeded translations" "Every active email template has a Greek subject and body."
db "select t.event, e.subject from skp_email_template t left join skp_email_translation e on e.email_template_fk = t.id and e.locale = 'el' where t.status = 'ACTIVE' order by t.event" > "$EVIDENCE/greek-subjects.txt"
test "$(wc -l < "$EVIDENCE/greek-subjects.txt")" -ge 18
! grep -q '|$' "$EVIDENCE/greek-subjects.txt"

step "Register in Greek" "A visitor registers with locale el; the account stores el and the verification email is Greek, with a link to /el/auth/verify."
api --expect 201 --json "$(registration "$greek" el)" POST /authentication/register > "$VERIFY_DIR/register.json"
test "$(locale_of "$greek")" = el
mail "$greek" 'Επιβεβαιώστε το email σας' > "$EVIDENCE/register-greek.json"
jq -e '(.Text | startswith("Γεια σας Άννα,")) and (.HTML | test("http://localhost:[0-9]+/el/auth/verify/"))' "$EVIDENCE/register-greek.json" > /dev/null

step "Register without a language" "A registration that names no language stores none and gets the English email, with a link that has no /el."
api --expect 201 --json "$(registration "$plain" "")" POST /authentication/register > /dev/null
test "$(locale_of "$plain")" = none
mail "$plain" 'Verify email' | jq -e '(.Text | startswith("Hi Άννα,")) and (.HTML | test("http://localhost:[0-9]+/auth/verify/"))' > /dev/null

step "Refuse other languages" "German is refused with 400 on registration, newsletter sign-up and the setting, and so is an empty setting."
api --expect 400 --json "$(registration "$p-de@example.test" de)" POST /authentication/register > /dev/null
api --expect 400 --json "{\"email\":\"$reader\",\"crewTypes\":[\"SKIPPER\"],\"locale\":\"de\"}" POST /api/newsletter > /dev/null
account $ca user > /dev/null
api --as $ca --expect 400 --json '{"locale":"de"}' PUT /api/settings/personal/locale > /dev/null
api --as $ca --expect 400 --json '{}' PUT /api/settings/personal/locale > /dev/null
test "$(locale_of $ca@example.test)" = none

step "Change language" "A signed-out caller is refused; a signed-in one sets Greek, and the next password email is Greek with a link to the Greek page. After setting English the next one is English."
api --expect 403 --json '{"locale":"el"}' PUT /api/settings/personal/locale > /dev/null
api --as $ca --json '{"locale":"el"}' PUT /api/settings/personal/locale > /dev/null
test "$(locale_of $ca@example.test)" = el
api --json $ca@example.test POST /authentication/forgot > /dev/null
mail $ca@example.test 'Επαναφορά κωδικού πρόσβασης' > "$EVIDENCE/forgot-greek.json"
jq -e '.HTML | test("http://localhost:[0-9]+/el/auth/forgot/change\\?token=")' "$EVIDENCE/forgot-greek.json" > /dev/null
api --as $ca --json '{"locale":"en"}' PUT /api/settings/personal/locale > /dev/null
api --json $ca@example.test POST /authentication/forgot > /dev/null
mail $ca@example.test 'Forgot Password' > /dev/null

step "Booking dates" "A booking request expires. Its customer, known only by a Google email that another account without a language also has, reads Greek and gets Greek month names; the owner, with no language, gets the English email."
account $own business > /dev/null
sid=$(search-product skipper $own --region $p-reg --location $p-loc --days 2027-06-01..2027-06-30:100)
db "update skp_availability set require_approval = true where product_fk = $sid" > /dev/null
loc=$(place ref $p-loc)
booking=$(api --as $ca --expect 201 --json "$(jq -nc --argjson p "$sid" --arg d "$loc" '{product: $p, from: "2027-06-01", to: "2027-06-03", guests: 2, departure: $d}')" POST /api/bookings | jq -er .bookingId)
db "update skp_user set locale = 'el', google_email = email, email = null where email = '$ca@example.test'" > /dev/null
db "update skp_user set email = '$ca@example.test' where email = '$plain'" > /dev/null
db "update skp_booking set inserted_at = inserted_at - interval '25 hours' where id = $booking" > /dev/null
mail $ca@example.test 'Το αίτημα κράτησης έληξε' > "$EVIDENCE/expired-greek.json"
jq -e '.Text | contains("1 Ιουνίου 2027 – 3 Ιουνίου 2027")' "$EVIDENCE/expired-greek.json" > /dev/null
db "update skp_user set email = '$plain' where email = '$ca@example.test'" > /dev/null
mail $own@example.test 'Booking request expired' > "$EVIDENCE/expired-english.json"

step "Instant bookings" "With an owner who reads Greek too, the customer pays one instant booking and leaves another unpaid for 31 minutes: the confirmed emails and the not-paid-in-time email are Greek."
db "update skp_user set locale = 'el' where email = '$own@example.test'" > /dev/null
db "update skp_availability set require_approval = false where product_fk = $sid" > /dev/null
instant() { api --as $ca --expect 201 --json "$(jq -nc --argjson p "$sid" --arg f "$1" --arg t "$2" --arg d "$loc" '{product: $p, from: $f, to: $t, guests: 2, departure: $d}')" POST /api/bookings | jq -er .bookingId; }
paid=$(instant 2027-06-08 2027-06-10)
api --as $ca POST "/api/payments/braintree/checkout?bookingId=$paid&nonce=stub-tx-$p-paid" > /dev/null
mail $ca@example.test 'Η κράτησή σας επιβεβαιώθηκε' > "$EVIDENCE/instant-customer-greek.json"
jq -e '.Text | contains("8 Ιουνίου 2027 – 10 Ιουνίου 2027")' "$EVIDENCE/instant-customer-greek.json" > /dev/null
mail $own@example.test 'Έχετε νέα κράτηση' > "$EVIDENCE/instant-owner-greek.json"
jq -e '.Text | contains("8 Ιουνίου 2027 – 10 Ιουνίου 2027")' "$EVIDENCE/instant-owner-greek.json" > /dev/null
late=$(instant 2027-06-15 2027-06-17)
db "update skp_booking set inserted_at = inserted_at - interval '31 minutes' where id = $late" > /dev/null
mail $ca@example.test 'Η κράτησή σας δεν πληρώθηκε εγκαίρως' > "$EVIDENCE/instant-expired-greek.json"
jq -e '.Text | contains("15 Ιουνίου 2027 – 17 Ιουνίου 2027")' "$EVIDENCE/instant-expired-greek.json" > /dev/null

step "Refund" "The customer cancels the paid booking: the email about the refund is Greek, with the amount and the dates written in Greek."
api --as $ca PUT /api/bookings/$paid/cancel > /dev/null
refund=$(db "select to_char(refund_amount / 100.0, 'FM999990D00') from skp_booking where id = $paid" | tr . ,)
mail $ca@example.test 'Η επιστροφή των χρημάτων σας ξεκίνησε' > "$EVIDENCE/refund-greek.json"
jq -e --arg a "$refund €" '.Text | contains($a) and contains("8 Ιουνίου 2027 – 10 Ιουνίου 2027")' "$EVIDENCE/refund-greek.json" > /dev/null

step "New message" "The customer writes to the owner, who reads Greek: the email about the unread message is Greek and links to the Greek site."
conv=$(db "select conversation_fk from skp_booking where id = $booking")
stomp --as $ca --subscribe "/topic/conversations/$conv/messages" --send "/app/chat/$conv" "{\"content\":\"$p\",\"uuid\":\"u1\"}" --receive 1 > /dev/null
mail $own@example.test 'Έχετε νέο μήνυμα στο Skippit' > "$EVIDENCE/message-greek.json"
jq -e --arg l "/el/messages/$conv" '(.Text | contains("σας έστειλε μήνυμα στο Skippit.")) and (.HTML | contains($l))' "$EVIDENCE/message-greek.json" > /dev/null

step "Newsletter in Greek" "A visitor signs up in English, then again in Greek: the second confirmation is Greek and links to /el. The welcome and goodbye emails are Greek too."
subscribe en
mail "$reader" 'Confirm your subscription to the Skippit newsletter' > /dev/null
db "update skp_newsletter set confirmation_sent_at = null where email = '$reader'" > /dev/null
subscribe el
token=$(db "select unsubscribe_token from skp_newsletter where email = '$reader'")
mail "$reader" 'Επιβεβαιώστε την εγγραφή σας στο newsletter' | jq -e --arg l "/el/newsletter/confirm?token=$token" '.HTML | contains($l)' > /dev/null
api PUT "/api/newsletter?token=$token" > /dev/null
mail "$reader" 'Εγγραφήκατε στο newsletter' > "$EVIDENCE/welcome-greek.json"
jq -e --arg l "/el/newsletter/unsubscribe?token=$token" '.HTML | contains($l)' "$EVIDENCE/welcome-greek.json" > /dev/null
api DELETE "/api/newsletter?token=$token" > /dev/null
mail "$reader" 'Απεγγραφήκατε από το newsletter' > "$EVIDENCE/goodbye-greek.json"

step "Missing translation" "The password email loses its Greek text; an account that reads Greek gets the English one."
db "update skp_user set locale = 'el' where email = '$plain'" > /dev/null
greek_forgot=$(db "select e.id from skp_email_translation e join skp_email_template t on t.id = e.email_template_fk where t.event = 'PASSWORD_FORGOT' and e.locale = 'el'")
db "update skp_email_translation set locale = 'xx' where id = $greek_forgot" > /dev/null
api --json "$plain" POST /authentication/forgot > /dev/null
mail "$plain" 'Forgot Password' > "$EVIDENCE/fallback-english.json"
