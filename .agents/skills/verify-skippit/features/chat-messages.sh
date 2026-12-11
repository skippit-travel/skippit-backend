# Two chat participants read a conversation's message history, read one message and delete one over REST.
# touches: src/main/java/com/skippit/messaging/ConversationRepository.java src/main/java/com/skippit/messaging/ConversationsRest.java src/main/java/com/skippit/messaging/Message.java src/main/java/com/skippit/messaging/MessageRepository.java src/main/java/com/skippit/messaging/MessagingFacade.java src/main/java/com/skippit/messaging/MessagingService.java
# covers: GET /api/conversations/{conversationId}/messages, GET /api/conversations/{conversationId}/messages/{messageId}, DELETE /api/conversations/{conversationId}/messages/{messageId}
# expects: a message sent through the chat is stored with its sender, status SENT and send time, and becomes the conversation's last message (MessagingFacade.java: saveMessage; Message.java: create; MessagingService.java: save) -> Seed history
# expects: a participant reads the history newest first, 10 per page by default, each message with its conversation, sender, status and time (ConversationsRest.java: getMessagesForConversation; MessagingService.java: getMessagesForConversation) -> Read history
# expects: the history pages by size and by a cursor that returns only messages older than it (ConversationsRest.java: getMessagesForConversation; MessagingService.java: getMessagesForConversation) -> Page history
# expects: a participant reads one message of the conversation (ConversationsRest.java: getMessage; MessagingService.java: getMessage) -> Read one message
# expects: a message asked for under another conversation, or one that does not exist, is 404 (ConversationsRest.java: getMessage; MessagingService.java: getMessage) -> Read one message
# expects: a caller who is not a participant gets 404 for the history, for one message and for a delete, and a conversation that does not exist is 404 (ConversationsRest.java: getMessagesForConversation, getMessage, deleteMessage; MessagingService.java: deleteMessage) -> Refuse others
# expects: REST offers no way to send or overwrite a message: a POST to a conversation's messages, even one naming an existing message's id and another sender, is 405 and leaves that message as it was (ConversationsRest.java: getMessagesForConversation) -> Refuse REST writes
# expects: the sender deletes their own message, and it is gone from the history and the table (ConversationsRest.java: deleteMessage; MessagingService.java: deleteMessage) -> Delete message
# expects: the other participant deleting a message they did not send is 404 and leaves the row alone (ConversationsRest.java: deleteMessage; MessagingService.java: deleteMessage; MessageRepository.java: existsByIdAndConversationIdAndSenderId) -> Refuse the other person's delete
# expects: deleting a message that is gone, or under another conversation, is 404 and leaves the row alone (ConversationsRest.java: deleteMessage; MessagingService.java: deleteMessage) -> Delete message
# expects: deleting an older message leaves the conversation's last message as it was (ConversationRepository.java: replaceLastMessage) -> Delete message
# expects: deleting the conversation's latest message makes the newest remaining one its last message and leaves the conversation's update time as it was (MessagingService.java: deleteMessage; ConversationRepository.java: replaceLastMessage) -> Delete latest message
# expects: deleting the only message leaves the conversation with no last message (MessagingService.java: deleteMessage; ConversationRepository.java: replaceLastMessage) -> Delete only message

cleanup() {
  for id in $(db "select id from msg_conversation where participant1_fk in (select id from skp_user where email like 'verify-chat-messages-%')"); do
    conversation --delete "$id"
  done
}

aid=$(account verify-chat-messages-a)
bid=$(account verify-chat-messages-b)
cid=$(account verify-chat-messages-c)
cleanup
conv=$(conversation verify-chat-messages-a verify-chat-messages-b)
other=$(conversation verify-chat-messages-a verify-chat-messages-b)
topic="/topic/conversations/$conv/messages"

step "Seed history" "Participants send three messages through the chat; each is stored with its sender, status SENT and a send time, and the last one becomes the conversation's last message."
stomp --as verify-chat-messages-a --subscribe "$topic" --send "/app/chat/$conv" '{"content":"verify-chat-messages-one","uuid":"u1"}' --receive 1 > /dev/null
stomp --as verify-chat-messages-b --subscribe "$topic" --send "/app/chat/$conv" '{"content":"verify-chat-messages-two","uuid":"u2"}' --receive 1 > /dev/null
stomp --as verify-chat-messages-a --subscribe "$topic" --send "/app/chat/$conv" '{"content":"verify-chat-messages-three","uuid":"u3"}' --receive 1 > /dev/null
rows=$(db "select string_agg(content || ':' || sender_fk || ':' || status || ':' || (inserted_at is not null), ',' order by id) from msg_message where conversation_fk = $conv")
echo "$rows" > "$EVIDENCE/seeded-rows.txt"
test "$rows" = "verify-chat-messages-one:$aid:SENT:true,verify-chat-messages-two:$bid:SENT:true,verify-chat-messages-three:$aid:SENT:true"
test "$(db "select last_message_fk from msg_conversation where id = $conv")" = "$(db "select max(id) from msg_message where conversation_fk = $conv")"

step "Read history" "A participant reads the history: newest first, 10 per page, every message with conversation, sender, status and time; the other participant reads the same."
history=$(api --as verify-chat-messages-a GET "/api/conversations/$conv/messages")
echo "$history" > "$EVIDENCE/history.json"
jq -e --argjson c "$conv" --argjson a "$aid" --argjson b "$bid" '
  [.content[].content] == ["verify-chat-messages-three", "verify-chat-messages-two", "verify-chat-messages-one"]
  and (.content | all(.conversationId == $c and .status == "SENT" and .insertedAt != null and (.id | type) == "number"))
  and [.content[].sender.id] == [$a, $b, $a] and .size == 10 and .last == true' <<< "$history" > /dev/null
api --as verify-chat-messages-b GET "/api/conversations/$conv/messages" | jq -e --argjson ids "$(jq -c '[.content[].id]' <<< "$history")" '[.content[].id] == $ids' > /dev/null
m1=$(jq -r '.content[2].id' <<< "$history")
m2=$(jq -r '.content[1].id' <<< "$history")
m3=$(jq -r '.content[0].id' <<< "$history")

step "Page history" "Reading with size 2 returns the two newest and says more follow; the cursor of the older one returns only the oldest message."
paged=$(api --as verify-chat-messages-a GET "/api/conversations/$conv/messages" -G --data-urlencode size=2)
echo "$paged" > "$EVIDENCE/page-1.json"
jq -e '(.content | length) == 2 and .size == 2 and .last == false and .content[0].content == "verify-chat-messages-three"' <<< "$paged" > /dev/null
cursor=$(jq -r '.content[1].insertedAt' <<< "$paged")
older=$(api --as verify-chat-messages-a GET "/api/conversations/$conv/messages" -G --data-urlencode size=2 --data-urlencode "cursor=$cursor")
echo "$older" > "$EVIDENCE/page-2.json"
jq -e '[.content[].content] == ["verify-chat-messages-one"] and .last == true' <<< "$older" > /dev/null

step "Read one message" "A participant reads one message; asking under another conversation, or for a message that does not exist, gives 404."
one=$(api --as verify-chat-messages-a GET "/api/conversations/$conv/messages/$m1")
echo "$one" > "$EVIDENCE/message.json"
jq -e --argjson id "$m1" --argjson c "$conv" --argjson a "$aid" '.id == $id and .conversationId == $c and .content == "verify-chat-messages-one" and .sender.id == $a and .status == "SENT"' <<< "$one" > /dev/null
api --as verify-chat-messages-b GET "/api/conversations/$conv/messages/$m1" | jq -e --argjson id "$m1" '.id == $id' > /dev/null
api --as verify-chat-messages-a --expect 404 GET "/api/conversations/$other/messages/$m1" > /dev/null
api --as verify-chat-messages-a --expect 404 GET "/api/conversations/$conv/messages/999999999" > /dev/null

step "Refuse others" "A caller outside the conversation gets 404 for history, one message and a delete, and nothing changes; a missing conversation is 404; no token gets 403."
before=$(db "select count(*) from msg_message where conversation_fk = $conv")
api --as verify-chat-messages-c --expect 404 GET "/api/conversations/$conv/messages" > /dev/null
api --as verify-chat-messages-c --expect 404 GET "/api/conversations/$conv/messages/$m1" > /dev/null
api --as verify-chat-messages-c --expect 404 DELETE "/api/conversations/$conv/messages/$m1" > /dev/null
api --as verify-chat-messages-a --expect 404 GET "/api/conversations/999999999/messages" > /dev/null
api --expect 403 GET "/api/conversations/$conv/messages" > /dev/null
test "$(db "select count(*) from msg_message where conversation_fk = $conv")" = "$before"

step "Refuse REST writes" "Participant a posts a body that names b's message by id, sets c as sender and targets a's other conversation; the call is 405 and the message keeps its conversation, sender and content."
before_row=$(db "select conversation_fk || ':' || sender_fk || ':' || content from msg_message where id = $m2")
api --as verify-chat-messages-a --expect 405 --json "{\"id\":$m2,\"sender\":{\"id\":$cid},\"content\":\"verify-chat-messages-forged\"}" POST "/api/conversations/$other/messages" > "$EVIDENCE/rest-write.txt" 2>&1
after_row=$(db "select conversation_fk || ':' || sender_fk || ':' || content from msg_message where id = $m2")
printf 'before: %s\nafter:  %s\n' "$before_row" "$after_row" > "$EVIDENCE/rest-write-row.txt"
test "$after_row" = "$before_row"
test "$(db "select count(*) from msg_message where content = 'verify-chat-messages-forged'")" = 0

step "Refuse the other person's delete" "Participant b deletes the oldest message and a deletes the second, each sent by the other; both calls are 404 and every message stays."
api --as verify-chat-messages-b --expect 404 DELETE "/api/conversations/$conv/messages/$m1" > "$EVIDENCE/delete-of-others-message.json"
api --as verify-chat-messages-a --expect 404 DELETE "/api/conversations/$conv/messages/$m2" > /dev/null
test "$(db "select string_agg(id::text, ',' order by id) from msg_message where conversation_fk = $conv")" = "$m1,$m2,$m3"

step "Delete message" "Participant a deletes the oldest message, which a sent; it is gone from the history, the table and a direct read, the others stay, and the last message is the same; deleting it again, or another of a's messages under another conversation, is 404 and leaves the row."
api --as verify-chat-messages-a DELETE "/api/conversations/$conv/messages/$m1" > /dev/null
test "$(db "select count(*) from msg_message where id = $m1")" = 0
api --as verify-chat-messages-a --expect 404 GET "/api/conversations/$conv/messages/$m1" > /dev/null
remaining=$(api --as verify-chat-messages-b GET "/api/conversations/$conv/messages")
echo "$remaining" > "$EVIDENCE/history-after-delete.json"
jq -e --argjson m2 "$m2" --argjson m3 "$m3" '[.content[].id] == [$m3, $m2]' <<< "$remaining" > /dev/null
test "$(db "select last_message_fk from msg_conversation where id = $conv")" = "$m3"
api --as verify-chat-messages-a --expect 404 DELETE "/api/conversations/$conv/messages/$m1" > /dev/null
api --as verify-chat-messages-a --expect 404 DELETE "/api/conversations/$other/messages/$m3" > /dev/null
test "$(db "select count(*) from msg_message where id = $m3")" = 1

step "Delete latest message" "Participant a deletes the conversation's latest message; b's message becomes the conversation's last message, and the conversation keeps its update time."
updated=$(api --as verify-chat-messages-a GET "/api/conversations/$conv" | jq -r .updatedAt)
api --as verify-chat-messages-a DELETE "/api/conversations/$conv/messages/$m3" > /dev/null
test "$(db "select count(*) from msg_message where id = $m3")" = 0
conversation_json=$(api --as verify-chat-messages-a GET "/api/conversations/$conv")
echo "$conversation_json" > "$EVIDENCE/conversation-after-latest-delete.json"
jq -e --argjson b "$bid" --arg updated "$updated" '.lastMessage.content == "verify-chat-messages-two" and .lastMessage.senderId == $b and .updatedAt == $updated' <<< "$conversation_json" > /dev/null

step "Delete only message" "Participant b deletes the one message left; the conversation stays readable with no last message and an empty history."
api --as verify-chat-messages-b DELETE "/api/conversations/$conv/messages/$m2" > /dev/null
conversation_json=$(api --as verify-chat-messages-b GET "/api/conversations/$conv")
echo "$conversation_json" > "$EVIDENCE/conversation-after-only-delete.json"
jq -e --argjson c "$conv" '.id == $c and (has("lastMessage") | not)' <<< "$conversation_json" > /dev/null
api --as verify-chat-messages-b GET "/api/conversations/$conv/messages" | jq -e '.content == [] or .content == null' > /dev/null
