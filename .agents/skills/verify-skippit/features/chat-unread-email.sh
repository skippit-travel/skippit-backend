# A user who leaves chat messages unread gets one email about them, and someone who reads the chat gets none.
# touches: src/main/java/com/skippit/messaging/UnreadMessageEmailer.java src/main/java/com/skippit/messaging/UnreadMessageEmail.java src/main/java/com/skippit/messaging/MessagingService.java src/main/java/com/skippit/messaging/MessageRepository.java src/main/java/com/skippit/email/EmailFacade.java src/main/resources/db/migration/V16__new_message_email.sql
# covers: STOMP SEND /app/chat/{conversationId}, job UnreadMessageEmailer.sendEmails
# expects: ten messages in a row left unread send their recipient one email, naming the sender's first name and linking to the conversation on the website, and the sender gets none (UnreadMessageEmailer.java: sendEmails; MessagingService.java: claimUnreadMessageEmails; EmailFacade.java: sendNewMessage; UnreadMessageEmail.java: from) -> Ten messages in a row
# expects: a further message sends no second email while the first ones are unread (MessageRepository.java: findFirstUnreadNotEmailed) -> Still unread
# expects: once the recipient has read the conversation, a later unread message sends an email again (MessageRepository.java: findFirstUnreadNotEmailed) -> Unread again
# expects: a message read before the delay is over sends no email (MessageRepository.java: findFirstUnreadNotEmailed, markEmailedIfUnread) -> Read in time
# expects: a user whose account has no email of its own gets the email at their sign-in provider's email (UnreadMessageEmail.java: from; MessagingService.java: canBeEmailed) -> Who to email
# expects: a disabled user and a message older than a day send no email (MessagingService.java: claimUnreadMessageEmails, canBeEmailed) -> Who to email

p=verify-chat-email-$$
subject='You have a new message on Skippit'
conversations=()
cleanup() {
  for id in "${conversations[@]}"; do conversation --delete "$id" || true; done
  db "update skp_user set email = google_email, google_email = null where google_email = '$p-google@example.test'" > /dev/null || true
}

send() {
  local id=$1 count=$2 n frames=()
  for n in $(seq "$count"); do frames+=(--send "/app/chat/$id" "{\"content\":\"$p-$n\",\"uuid\":\"u$n\"}"); done
  stomp --as "$p-b" --subscribe "/topic/conversations/$id/messages" "${frames[@]}" --receive "$count" > /dev/null
}
emails() { curl -sS --max-time 10 -G "$SKIPPIT_MAIL_UI_URL/api/v1/search" --data-urlencode "query=to:\"$1@example.test\" subject:\"$subject\"" | jq .messages_count; }
emailed_a_times() { test "$(emails "$p-a")" = "$1"; }
markers=0
let_one_more_email_pass() {
  markers=$((markers + 1))
  account "$p-m$markers" > /dev/null
  conversations+=("$(conversation "$p-m$markers" "$p-b")")
  send "${conversations[-1]}" 1
  mail "$p-m$markers@example.test" "$subject" > /dev/null
}

account "$p-a" > /dev/null
account "$p-b" > /dev/null
conv=$(conversation "$p-a" "$p-b")
conversations+=("$conv")

step "Ten messages in a row" "B sends A ten messages; A gets one email with B's first name and a link to the conversation, and B gets none, also after a later message to someone else has been emailed."
send "$conv" 10
mail "$p-a@example.test" "$subject" > "$EVIDENCE/email.json"
first_name=$(db "select d.first_name from skp_user u join skp_user_details d on d.id = u.user_details_fk where u.email = '$p-b@example.test'")
jq -e --arg text "$first_name sent you a message on Skippit." --arg link "/messages/$conv\"" '(.HTML | contains($text) and contains($link))' "$EVIDENCE/email.json" > /dev/null
let_one_more_email_pass
emailed_a_times 1
test "$(emails "$p-b")" = 0

step "Still unread" "B sends another message while the ten are unread; A gets no second email."
send "$conv" 1
let_one_more_email_pass
emailed_a_times 1

step "Unread again" "A reads the conversation and B sends one more message, which A leaves unread; A gets a second email."
api --as "$p-a" PUT "/api/conversations/$conv/read" > /dev/null
send "$conv" 1
wait_for 20 emailed_a_times 2

step "Read in time" "A reads the conversation, B sends a message and A reads it at once; A gets no email about it."
api --as "$p-a" PUT "/api/conversations/$conv/read" > /dev/null
send "$conv" 1
api --as "$p-a" PUT "/api/conversations/$conv/read" > /dev/null
let_one_more_email_pass
emailed_a_times 2

step "Who to email" "B writes to a disabled user, A's conversation holds an unread message two days old, and B then writes to a user whose account holds only a Google email; only that last one gets an email, at the Google address."
account "$p-off" > /dev/null
conversations+=("$(conversation "$p-off" "$p-b")")
off=${conversations[-1]}
db "update skp_user set status = 'DISABLED' where email = '$p-off@example.test'" > /dev/null
send "$off" 1
db "insert into msg_message (id, conversation_fk, sender_fk, content, status, inserted_at) values (nextval('msg_message_seq'), $conv, $(account "$p-b"), '$p-old', 'SENT', now() - interval '2 days')" > /dev/null
account "$p-google" > /dev/null
conversations+=("$(conversation "$p-google" "$p-b")")
db "update skp_user set google_email = email, email = null where email = '$p-google@example.test'" > /dev/null
send "${conversations[-1]}" 1
mail "$p-google@example.test" "$subject" > "$EVIDENCE/google-email.json"
test "$(emails "$p-off")" = 0
# Mailpit prunes its oldest mail past 500 messages, which can drop A's first emails: the old message is checked on its own row.
test "$(db "select count(*) from msg_message where content = '$p-old' and emailed_at is not null")" = 0
test "$(db "select count(*) from msg_message where conversation_fk = $conv and emailed_at is not null")" = 2
