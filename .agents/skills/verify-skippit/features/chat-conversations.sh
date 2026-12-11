# A user lists their conversations, counts the unread ones, opens one and marks its incoming messages read.
# touches: src/main/java/com/skippit/messaging/ConversationsRest.java src/main/java/com/skippit/messaging/ConversationRepository.java src/main/java/com/skippit/messaging/MessagingService.java src/main/java/com/skippit/messaging/MessageTeaserResponse.java src/main/java/com/skippit/security/model/AuthUser.java src/main/java/com/skippit/security/utils/CurrentUser.java
# covers: GET /api/conversations, GET /api/conversations/unread-count, GET /api/conversations/{conversationId}, PUT /api/conversations/{conversationId}/read
# expects: a user lists only the conversations they take part in, newest update first, with participants and the last message, and the list pages (ConversationsRest.java: getConversations; MessagingService.java: getConversations) -> List conversations
# expects: the last message names its sender's id and its status, so a client can tell an unread conversation (MessageTeaserResponse.java: from) -> List conversations, Mark read
# expects: the unread count is the number of the caller's conversations whose last message came from the other participant and is not read, however many messages it holds (ConversationsRest.java: getUnreadCount; MessagingService.java: countUnreadConversations; ConversationRepository.java: countUnread) -> Count unread, Mark read
# expects: the list takes a sort and a page size and number (ConversationsRest.java: getConversations) -> List conversations
# expects: the caller is the user of the bearer token (CurrentUser.java: CurrentUser; AuthUser.java: getUsername) -> List conversations
# expects: a participant opens one conversation with its participants and last message (ConversationsRest.java: getConversation; MessagingService.java: getConversation, getConversationResponse) -> Open one conversation
# expects: a caller outside the conversation, or a conversation that does not exist, is 404 (ConversationsRest.java: getConversation; MessagingService.java: getConversationResponse) -> Open one conversation
# expects: marking read sets the other participant's unread messages to READ and publishes the last message on the conversation's updates topic (ConversationsRest.java: markConversationRead; MessagingService.java: markConversationRead, getLastMessage) -> Mark read
# expects: marking read when nothing is unread changes nothing and publishes nothing (ConversationsRest.java: markConversationRead; MessagingService.java: markConversationRead) -> Mark read again
# expects: a user's own messages are never marked read by that user, and a caller outside the conversation marks nothing (ConversationsRest.java: markConversationRead; MessagingService.java: markConversationRead) -> Mark read only incoming

watcher=""
cleanup() {
  if [[ -n "$watcher" ]]; then kill "$watcher" 2> /dev/null || true; fi
  for id in $(db "select id from msg_conversation where participant1_fk in (select id from skp_user where email like 'verify-chat-conversations-%')"); do
    conversation --delete "$id"
  done
}

aid=$(account verify-chat-conversations-a)
bid=$(account verify-chat-conversations-b)
cid=$(account verify-chat-conversations-c)
account verify-chat-conversations-d > /dev/null
cleanup
conv1=$(conversation verify-chat-conversations-a verify-chat-conversations-b)
conv2=$(conversation verify-chat-conversations-a verify-chat-conversations-c)

stomp --as verify-chat-conversations-b --subscribe "/topic/conversations/$conv1/messages" --send "/app/chat/$conv1" '{"content":"verify-chat-conversations-m1","uuid":"u1"}' --receive 1 > /dev/null
stomp --as verify-chat-conversations-b --subscribe "/topic/conversations/$conv1/messages" --send "/app/chat/$conv1" '{"content":"verify-chat-conversations-m2","uuid":"u2"}' --receive 1 > /dev/null
stomp --as verify-chat-conversations-a --subscribe "/topic/conversations/$conv2/messages" --send "/app/chat/$conv2" '{"content":"verify-chat-conversations-x","uuid":"u3"}' --receive 1 > /dev/null

step "List conversations" "A lists two conversations, newest update first, each with both participants and its last message with its sender's id and status; sort, size and page change the listing; b and c each see only their own; d sees none."
list=$(api --as verify-chat-conversations-a GET /api/conversations)
echo "$list" > "$EVIDENCE/list-a.json"
jq -e --argjson c1 "$conv1" --argjson c2 "$conv2" --argjson a "$aid" --argjson b "$bid" --argjson c "$cid" '
  [.content[].id] == [$c2, $c1] and .page.totalElements == 2 and .page.size == 10
  and .content[0].participant1.id == $a and .content[0].participant2.id == $c and .content[0].lastMessage.content == "verify-chat-conversations-x"
  and .content[1].participant1.id == $a and .content[1].participant2.id == $b and .content[1].lastMessage.content == "verify-chat-conversations-m2"
  and .content[0].lastMessage.senderId == $a and .content[0].lastMessage.status == "SENT"
  and .content[1].lastMessage.senderId == $b and .content[1].lastMessage.status == "SENT"' <<< "$list" > /dev/null
api --as verify-chat-conversations-a GET /api/conversations -G --data-urlencode sort=updatedAt:ASC | jq -e --argjson c1 "$conv1" --argjson c2 "$conv2" '[.content[].id] == [$c1, $c2]' > /dev/null
api --as verify-chat-conversations-a GET /api/conversations -G --data-urlencode size=1 --data-urlencode page=1 | jq -e --argjson c1 "$conv1" '[.content[].id] == [$c1] and .page.size == 1 and .page.number == 1 and .page.totalPages == 2' > /dev/null
api --as verify-chat-conversations-b GET /api/conversations | jq -e --argjson c1 "$conv1" '[.content[].id] == [$c1] and .page.totalElements == 1' > /dev/null
api --as verify-chat-conversations-c GET /api/conversations | jq -e --argjson c2 "$conv2" '[.content[].id] == [$c2]' > /dev/null
api --as verify-chat-conversations-d GET /api/conversations | jq -e '.content == [] and .page.totalElements == 0' > /dev/null
api --expect 403 GET /api/conversations > /dev/null

step "Count unread" "A has one unread conversation (two messages of b, not a's own message to c), c has one, b, who wrote last, and d, who has none, have zero; no token is refused."
unread() { api --as "verify-chat-conversations-$1" GET /api/conversations/unread-count; }
for who in a b c d; do echo "$who $(unread "$who")"; done | tee "$EVIDENCE/unread-counts.txt"
test "$(cat "$EVIDENCE/unread-counts.txt")" = "a 1
b 0
c 1
d 0"
api --expect 403 GET /api/conversations/unread-count > /dev/null

step "Open one conversation" "A participant opens a conversation with both participants and its last message; a caller outside it, a missing conversation and no token are refused."
one=$(api --as verify-chat-conversations-b GET "/api/conversations/$conv1")
echo "$one" > "$EVIDENCE/conversation.json"
jq -e --argjson c1 "$conv1" --argjson a "$aid" --argjson b "$bid" '.id == $c1 and .participant1.id == $a and .participant2.id == $b and .lastMessage.content == "verify-chat-conversations-m2" and .updatedAt != null' <<< "$one" > /dev/null
api --as verify-chat-conversations-c --expect 404 GET "/api/conversations/$conv1" > /dev/null
api --as verify-chat-conversations-a --expect 404 GET "/api/conversations/999999999" > /dev/null
api --expect 403 GET "/api/conversations/$conv1" > /dev/null

step "Mark read" "While a watches the conversation's updates topic, a marks the conversation read: b's messages become READ, the last message is published on the topic, the list shows that last message READ, and a has no unread conversation left."
updates="$EVIDENCE/watch.jsonl"
stomp --as verify-chat-conversations-a --subscribe "/topic/conversations/$conv1/messages" --subscribe "/topic/conversations/$conv1/messages/updates" --receive 99 --timeout 55 > "$updates" 2> "$EVIDENCE/watch.err" &
watcher=$!
try_read() {
  db "update msg_message set status = 'SENT' where conversation_fk = $conv1" > /dev/null
  api --as verify-chat-conversations-a PUT "/api/conversations/$conv1/read" > /dev/null
  grep -q '/messages/updates' "$updates"
}
wait_for 25 try_read
jq -e --argjson c1 "$conv1" 'select(.destination | endswith("/messages/updates")) | .body | .conversationId == $c1 and .content == "verify-chat-conversations-m2" and .status == "READ"' "$updates" > /dev/null
test "$(db "select string_agg(status, ',') from msg_message where conversation_fk = $conv1")" = "READ,READ"
test "$(db "select status from msg_message where conversation_fk = $conv2")" = SENT
api --as verify-chat-conversations-a GET /api/conversations | tee "$EVIDENCE/list-after-read.json" |
  jq -e --argjson c1 "$conv1" --argjson b "$bid" '.content[] | select(.id == $c1) | .lastMessage.senderId == $b and .lastMessage.status == "READ"' > /dev/null
test "$(unread a)" = 0

step "Mark read again" "Marking read with nothing unread leaves the rows as they are and publishes no further update; a later message from b is announced only when a marks it read."
updates_before=$(grep -c '/messages/updates' "$updates")
api --as verify-chat-conversations-a PUT "/api/conversations/$conv1/read" > /dev/null
test "$(db "select string_agg(status, ',') from msg_message where conversation_fk = $conv1")" = "READ,READ"
stomp --as verify-chat-conversations-b --send "/app/chat/$conv1" '{"content":"verify-chat-conversations-m3","uuid":"u4"}' --receive 0 > /dev/null
wait_for 20 grep -q 'verify-chat-conversations-m3' "$updates"
test "$(grep -c '/messages/updates' "$updates")" = "$updates_before"

step "Mark read only incoming" "A caller outside the conversation marks nothing; a's own message in the other conversation stays SENT when a marks it read, and c marking it read sets it READ."
api --as verify-chat-conversations-c PUT "/api/conversations/$conv1/read" > /dev/null
test "$(db "select status from msg_message where conversation_fk = $conv1 and content = 'verify-chat-conversations-m3'")" = SENT
api --as verify-chat-conversations-a PUT "/api/conversations/$conv2/read" > /dev/null
test "$(db "select status from msg_message where conversation_fk = $conv2")" = SENT
api --as verify-chat-conversations-c PUT "/api/conversations/$conv2/read" > /dev/null
test "$(db "select status from msg_message where conversation_fk = $conv2")" = READ
api --as verify-chat-conversations-a PUT "/api/conversations/$conv1/read" > /dev/null
test "$(db "select status from msg_message where conversation_fk = $conv1 and content = 'verify-chat-conversations-m3'")" = READ
wait_for 20 jq -e 'select(.destination | endswith("/messages/updates")) | .body | select(.content == "verify-chat-conversations-m3" and .status == "READ")' "$updates"
