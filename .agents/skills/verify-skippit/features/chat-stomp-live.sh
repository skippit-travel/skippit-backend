# Two chat participants subscribe to their conversation over the STOMP WebSocket and exchange live messages.
# touches: src/main/java/com/skippit/messaging/MessageController.java src/main/java/com/skippit/messaging/WebSocketConfig.java
# covers: STOMP SEND /app/chat/{conversationId}, STOMP SUBSCRIBE /topic/conversations/{conversationId}/messages, STOMP SUBSCRIBE /topic/conversations/{conversationId}/messages/updates
# expects: participants subscribe to their conversation's messages and updates topics (src/test/java/com/skippit/messaging/ChatConnectTest.java: participantsSubscribeToTheirConversation; WebSocketConfig.java: preSend) -> Subscribe
# expects: a caller outside the conversation is refused both topics with "Subscription not allowed" (WebSocketConfig.java: preSend) -> Refuse subscriptions
# expects: a conversation that does not exist is refused with "Subscription not allowed" (WebSocketConfig.java: preSend) -> Refuse subscriptions
# expects: a destination that is not one of the conversation's two topics is refused with "Subscription not allowed" (WebSocketConfig.java: preSend) -> Refuse subscriptions
# expects: a message sent to /app/chat/{id} is stored and delivered with its uuid to every subscriber of the conversation's messages topic (MessageController.java: sendMessage; WebSocketConfig.java: configureMessageBroker, preSend) -> Send and deliver
# expects: a message with blank content, or one from a caller outside the conversation, is neither stored nor delivered (MessageController.java: sendMessage; WebSocketConfig.java: preSend) -> Ignore blank and foreign
# expects: a client SEND or MESSAGE frame straight to a conversation's messages or updates topic is refused with "Send not allowed" and reaches no subscriber (WebSocketConfig.java: preSend) -> Refuse forged sends

watchers=()
cleanup() {
  for pid in "${watchers[@]}"; do kill "$pid" 2> /dev/null || true; done
  for id in $(db "select id from msg_conversation where participant1_fk in (select id from skp_user where email like 'verify-chat-stomp-live-%')"); do
    conversation --delete "$id"
  done
}

aid=$(account verify-chat-stomp-live-a)
account verify-chat-stomp-live-b > /dev/null
cid=$(account verify-chat-stomp-live-c)
cleanup
conv=$(conversation verify-chat-stomp-live-a verify-chat-stomp-live-b)
topic="/topic/conversations/$conv/messages"

step "Subscribe" "Both participants subscribe to the messages topic and the updates topic of their conversation and the server answers no error."
for who in a b; do
  stomp --as "verify-chat-stomp-live-$who" --subscribe "$topic" --subscribe "$topic/updates" --receive 0 --timeout 15 > "$EVIDENCE/subscribe-$who.txt"
done

step "Refuse subscriptions" "A caller outside the conversation, a conversation that does not exist and other destinations are refused with Subscription not allowed."
stomp --as verify-chat-stomp-live-c --subscribe "$topic" --expect-error 'Subscription not allowed' > "$EVIDENCE/refused-messages.txt"
stomp --as verify-chat-stomp-live-c --subscribe "$topic/updates" --expect-error 'Subscription not allowed' > "$EVIDENCE/refused-updates.txt"
stomp --as verify-chat-stomp-live-a --subscribe "/topic/conversations/999999999/messages" --expect-error 'Subscription not allowed' > "$EVIDENCE/refused-missing.txt"
stomp --as verify-chat-stomp-live-a --subscribe "/topic/conversations/$conv/other" --expect-error 'Subscription not allowed' > "$EVIDENCE/refused-other-topic.txt"
stomp --as verify-chat-stomp-live-a --subscribe "/topic/verify-chat-stomp-live" --expect-error 'Subscription not allowed' > "$EVIDENCE/refused-foreign-topic.txt"

step "Send and deliver" "While b listens, a sends a message to /app/chat/{id}: b receives it with a's uuid, sender, status SENT and conversation, a receives it too, and it is stored."
heard_b="$EVIDENCE/heard-b.jsonl"
stomp --as verify-chat-stomp-live-b --subscribe "$topic" --receive 1 --timeout 40 > "$heard_b" 2> "$EVIDENCE/heard-b.err" &
watchers+=($!)
attempt=0
send_hello() {
  attempt=$((attempt + 1))
  stomp --as verify-chat-stomp-live-a --subscribe "$topic" --send "/app/chat/$conv" "{\"content\":\"verify-chat-stomp-live-hello\",\"uuid\":\"verify-chat-stomp-live-u$attempt\"}" --receive 1 > "$EVIDENCE/heard-a.jsonl"
  test -s "$heard_b"
}
wait_for 30 send_hello
jq -e --arg topic "$topic" --argjson c "$conv" --argjson a "$aid" '
  .destination == $topic and (.body.uuid | startswith("verify-chat-stomp-live-u")) and .body.conversationId == $c
  and .body.content == "verify-chat-stomp-live-hello" and .body.sender.id == $a and .body.status == "SENT"' "$heard_b" > /dev/null
jq -e --arg topic "$topic" '.destination == $topic and .body.content == "verify-chat-stomp-live-hello"' "$EVIDENCE/heard-a.jsonl" > /dev/null
test "$(db "select count(*) from msg_message where conversation_fk = $conv and content = 'verify-chat-stomp-live-hello' and sender_fk = $aid and status = 'SENT'")" -ge 1

step "Ignore blank and foreign" "While b listens, a blank message from a and a message from c (not in the conversation) are not stored and not delivered; the next valid message is the first b hears."
heard_marker="$EVIDENCE/heard-marker.jsonl"
stomp --as verify-chat-stomp-live-b --subscribe "$topic" --receive 1 --timeout 40 > "$heard_marker" 2> "$EVIDENCE/heard-marker.err" &
watchers+=($!)
send_noise_then_marker() {
  stomp --as verify-chat-stomp-live-a --send "/app/chat/$conv" '{"content":"   ","uuid":"verify-chat-stomp-live-blank"}' --receive 0 > /dev/null
  stomp --as verify-chat-stomp-live-c --send "/app/chat/$conv" '{"content":"verify-chat-stomp-live-foreign","uuid":"verify-chat-stomp-live-foreign"}' --receive 0 > /dev/null
  stomp --as verify-chat-stomp-live-a --send "/app/chat/$conv" '{"content":"verify-chat-stomp-live-marker","uuid":"verify-chat-stomp-live-marker"}' --receive 0 > /dev/null
  test -s "$heard_marker"
}
wait_for 30 send_noise_then_marker
jq -e '.body.content == "verify-chat-stomp-live-marker"' "$heard_marker" > /dev/null
test "$(db "select count(*) from msg_message where conversation_fk = $conv and (trim(content) = '' or sender_fk = $cid or content = 'verify-chat-stomp-live-foreign')")" = 0

step "Refuse forged sends" "While b listens, a sends a forged message as a SEND and as a MESSAGE frame straight to the messages topic and to the updates topic; each is refused with Send not allowed, and the next real message is the first b hears."
heard_real="$EVIDENCE/heard-after-forged.jsonl"
stomp --as verify-chat-stomp-live-b --subscribe "$topic" --subscribe "$topic/updates" --receive 1 --timeout 40 > "$heard_real" 2> "$EVIDENCE/heard-after-forged.err" &
watchers+=($!)
forged="{\"id\":1,\"uuid\":\"verify-chat-stomp-live-forged\",\"conversationId\":$conv,\"content\":\"verify-chat-stomp-live-forged\",\"sender\":{\"id\":$cid},\"status\":\"SENT\"}"
send_forged_then_real() {
  for command in SEND MESSAGE; do
    stomp --as verify-chat-stomp-live-a --frame "$command" "$topic" "$forged" --receive 0 > "$EVIDENCE/forged-$command-messages.txt" 2>&1 || true
    stomp --as verify-chat-stomp-live-a --frame "$command" "$topic/updates" "$forged" --receive 0 > "$EVIDENCE/forged-$command-updates.txt" 2>&1 || true
  done
  stomp --as verify-chat-stomp-live-a --send "/app/chat/$conv" '{"content":"verify-chat-stomp-live-real","uuid":"verify-chat-stomp-live-real"}' --receive 0 > /dev/null
  test -s "$heard_real"
}
wait_for 30 send_forged_then_real
cat "$heard_real"
jq -e '.body.content == "verify-chat-stomp-live-real"' "$heard_real" > /dev/null
for command in SEND MESSAGE; do
  grep -q 'Send not allowed' "$EVIDENCE/forged-$command-messages.txt"
  grep -q 'Send not allowed' "$EVIDENCE/forged-$command-updates.txt"
done
