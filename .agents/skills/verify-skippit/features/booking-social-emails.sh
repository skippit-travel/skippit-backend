# A customer or owner who signs in only with Google, Facebook, X or Apple gets the booking emails at that provider's email.
# shares: marketplace: reads the site-wide pricing and payment settings
# touches: src/main/java/com/skippit/booking/BookingService.java src/main/java/com/skippit/user/Credentials.java src/main/java/com/skippit/email/EmailFacade.java
# covers: POST /api/bookings, PUT /api/bookings/{bookingId}/approve, PUT /api/bookings/{bookingId}/reject, PUT /api/bookings/{bookingId}/cancel
# expects: a customer whose account has no email of its own gets the booking-request-sent email at their provider's email (BookingService.java: create; Credentials.java: findContactEmail) -> Request emails
# expects: an owner whose account has no email of its own gets the new-booking-request email at their provider's email (BookingService.java: create; Credentials.java: findContactEmail) -> Request emails
# expects: a customer whose account has no email of its own gets the approved, rejected and canceled emails at their provider's email (BookingService.java: changeStatus; Credentials.java: findContactEmail) -> Status emails
# expects: a customer with several provider emails gets one email, at one of them (BookingService.java: create; Credentials.java: findContactEmail) -> Several providers
# expects: an account with its own email and a provider's email is written to at its own email only (BookingService.java: create; Credentials.java: findContactEmail) -> Own email first
# expects: a customer with no email at all can book and be approved, and the owner still gets the new-booking-request email (BookingService.java: create, changeStatus) -> No email

p=verify-bse
run=$$$RANDOM
yid=""

cleanup() {
  [[ -z "$yid" ]] || search-product --delete "$yid" || true
  users="select id from skp_user where google_id like '$p-%' or facebook_id like '$p-%' or apple_id like '$p-%'"
  db "delete from skp_refresh_token where user_fk in ($users); delete from skp_user_role_assoc where user_fk in ($users); with u as (delete from skp_user where id in ($users) and email is null returning user_details_fk) delete from skp_user_details where id in (select user_details_fk from u)" > /dev/null || true
}

login() {
  local provider=$1 name=$2 email=$3 role=${4:-role.user} port=${1^^}_STUB_PORT id_token
  id_token=$(jq -nc --arg s "$p-$name-$run" --arg e "$email" '{sub: $s, email: (if $e == "" then null else $e end), email_verified: true}' \
    | curl -sS --max-time 10 -X POST "localhost:${!port}/stub/id-token" -d @- | jq -er .idToken)
  api --json "$(jq -nc --arg t "$id_token" --arg r "$role" '{idToken: $t, roles: [$r], firstName: "Verify", lastName: "Social"}')" POST "/authentication/$provider/id-token"
}
token_of() { jq -er .access_token <<< "$1"; }
id_of() { jq -er .id_token.id <<< "$1"; }
book() {
  local quote
  quote=$(api --token "$1" GET "/api/bookings/overview?product=$yid&from=$2&to=$3&guests=2" | jq -er .quote.id)
  api --token "$1" --expect 201 --json "$(jq -nc --argjson p "$yid" --arg f "$2" --arg t "$3" --arg q "$quote" '{product: $p, from: $f, to: $t, guests: 2, quote: $q}')" POST /api/bookings | jq -er .bookingId
}
mails_to() { curl -sS --max-time 10 -G "$(env-value SKIPPIT_MAIL_UI_URL)/api/v1/search" --data-urlencode "query=to:\"$1\"" | jq -r '.messages_count'; }

owner_email=$p-owner-$run@example.test
google_email=$p-google-$run@example.test
facebook_email=$p-facebook-$run@example.test
apple_email=$p-apple-$run@example.test
owner=$(login google owner "$owner_email" role.business)
google=$(login google google "$google_email")
facebook=$(login facebook facebook "$facebook_email")
apple=$(login apple apple "$apple_email")
owner_token=$(token_of "$owner")
yid=$(search-product yacht $p-yacht --days 2027-06-01..2027-06-30:50)
db "update skp_product set user_fk = $(id_of "$owner") where id = $yid" > /dev/null
db "select google_email, facebook_email, apple_email, email is null from skp_user where id in ($(id_of "$owner"), $(id_of "$google"), $(id_of "$facebook"), $(id_of "$apple")) order by id" > "$EVIDENCE/accounts.txt"

step "Request emails" "Customers who signed in with Google, Facebook and Apple each book the yacht of an owner who signed in with Google; each customer gets the request-sent email and the owner the new-request email."
approved=$(book "$(token_of "$google")" 2027-06-02 2027-06-04)
rejected=$(book "$(token_of "$facebook")" 2027-06-06 2027-06-08)
canceled=$(book "$(token_of "$apple")" 2027-06-10 2027-06-12)
for to in "$google_email" "$facebook_email" "$apple_email"; do
  mail "$to" "Booking request sent" | jq -c '{Subject, To}' | tee -a "$EVIDENCE/request-emails.jsonl" | jq -e --arg to "$to" '.To == [$to]' > /dev/null
done
mail "$owner_email" "New Booking request" | jq -c '{Subject, To}' >> "$EVIDENCE/request-emails.jsonl"

step "Status emails" "The owner approves the Google customer's booking, rejects the Facebook customer's and cancels the Apple customer's; each customer gets the email about it."
api --token "$owner_token" PUT /api/bookings/$approved/approve > /dev/null
api --token "$owner_token" PUT /api/bookings/$rejected/reject > /dev/null
api --token "$owner_token" PUT /api/bookings/$canceled/cancel > /dev/null
mail "$google_email" "Booking request approved" | jq -c '{Subject, To}' >> "$EVIDENCE/status-emails.jsonl"
mail "$facebook_email" "Booking request rejected" | jq -c '{Subject, To}' >> "$EVIDENCE/status-emails.jsonl"
mail "$apple_email" "Booking canceled" | jq -c '{Subject, To}' >> "$EVIDENCE/status-emails.jsonl"

step "Several providers" "A customer with a Google and a Facebook email and none of their own books; one of the two addresses gets the one request-sent email."
several=$p-several-$run
both=$(login google several "$several-google@example.test")
db "update skp_user set facebook_id = '$several', facebook_email = '$several-facebook@example.test' where id = $(id_of "$both")" > /dev/null
book "$(token_of "$both")" 2027-06-14 2027-06-16 > /dev/null
mail "$several-facebook@example.test" "Booking request sent" | jq -c '{Subject, To}' | tee "$EVIDENCE/several-providers.json" | jq -e '.To | length == 1' > /dev/null
test "$(mails_to "$several-google@example.test")" = 0

step "Own email first" "A customer with their own email and a linked Google email books; only their own email gets the request-sent email."
own=$p-own-$run
own_id=$(account $own user)
db "update skp_user set google_id = '$own', google_email = '$own-google@example.test' where id = $own_id" > /dev/null
book "$(signin $own)" 2027-06-18 2027-06-20 > /dev/null
mail "$own@example.test" "Booking request sent" | jq -c '{Subject, To}' > "$EVIDENCE/own-email.json"
test "$(mails_to "$own-google@example.test")" = 0

step "No email" "A customer whose Facebook account gives no email books and is approved; the owner gets one more new-request email."
before=$(mails_to "$owner_email")
nomail=$(login facebook nomail "")
test "$(db "select email is null and facebook_email is null from skp_user where id = $(id_of "$nomail")")" = t
unmailed=$(book "$(token_of "$nomail")" 2027-06-22 2027-06-24)
one_more_mail() { test "$(mails_to "$owner_email")" = $((before + 1)); }
wait_for 20 one_more_mail
api --token "$owner_token" PUT /api/bookings/$unmailed/approve | jq -e '.bookStatus == "APPROVED"' > /dev/null
