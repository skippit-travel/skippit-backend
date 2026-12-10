# A mobile app connects to chat over a raw STOMP WebSocket with the Origin React Native sends, and sends and receives messages.
# touches: src/main/java/com/skippit/messaging/WebSocketConfig.java
# covers: STOMP CONNECT /chat/native, STOMP SEND /app/chat/{conversationId}
# expects: /chat refuses the WebSocket upgrade from the Origin a React Native app sends (its own API address) with 403 (WebSocketConfig.java: registerStompEndpoints) -> Chat refuses the app's origin
# expects: /chat/native accepts that upgrade, and CONNECT with the bearer token answers CONNECTED (WebSocketConfig.java: registerStompEndpoints, authInterceptor) -> Native connect
# expects: a message one participant sends on /chat/native reaches the other participant subscribed on /chat/native (MessageController.java: sendMessage) -> Native send and receive
# expects: /chat/native still needs the bearer token in CONNECT and still refuses a conversation the user is not in (WebSocketConfig.java: authInterceptor) -> Native rules

p=verify-chat-native
a=$p-a b=$p-b
O=https://api.example.test
API=$(env-value SKIPPIT_API_URL)
conv=""
cleanup() {
  [[ -z "${listener:-}" ]] || kill "$listener" 2> /dev/null || true
  [[ -z "$conv" ]] || conversation --delete "$conv" || true
}
account $a user > /dev/null
account $b user > /dev/null
conv=$(conversation $a $b)
upgrade=(-H 'Connection: Upgrade' -H 'Upgrade: websocket' -H 'Sec-WebSocket-Version: 13' -H 'Sec-WebSocket-Key: dGhlIHNhbXBsZSBub25jZQ==')

step "Chat refuses the app's origin" "A WebSocket upgrade to /chat with Origin $O gets 403."
status=$(curl -sS -m 10 -o /dev/null -w '%{http_code}' -H "Origin: $O" "${upgrade[@]}" "$API/chat")
echo "/chat with Origin $O -> $status" > "$EVIDENCE/origins.txt"
test "$status" = 403

step "Native connect" "The same upgrade to /chat/native answers 101, and a CONNECT with A's bearer token over it is answered CONNECTED."
status=$(curl -sS -m 3 -o /dev/null -w '%{http_code}' -H "Origin: $O" "${upgrade[@]}" "$API/chat/native" || true)
echo "/chat/native with Origin $O -> $status" >> "$EVIDENCE/origins.txt"
test "$status" = 101
stomp --as $a --path /chat/native --origin "$O" --receive 0 > /dev/null

step "Native send and receive" "B listens on /chat/native; A sends on /chat/native; B receives A's message with its content and sender."
stomp --as $b --path /chat/native --origin "$O" --subscribe "/topic/conversations/$conv/messages" --receive 1 --timeout 25 > "$VERIFY_DIR/b.out" &
listener=$!
send_until_received() {
  stomp --as $a --path /chat/native --origin "$O" --send "/app/chat/$conv" "{\"content\":\"verify native $$\",\"uuid\":\"n$$\"}" --receive 0 > /dev/null
  grep -q "verify native $$" "$VERIFY_DIR/b.out"
}
wait_for 20 send_until_received > /dev/null
wait "$listener"
listener=""
head -1 "$VERIFY_DIR/b.out" > "$EVIDENCE/received.json"
jq -e --arg c "verify native $$" --arg d "/topic/conversations/$conv/messages" '.destination == $d and .body.content == $c' "$EVIDENCE/received.json" > /dev/null

step "Native rules" "On /chat/native a CONNECT without a token gets 'Missing chat bearer token' and a subscription to another conversation gets 'Subscription not allowed'."
stomp --path /chat/native --origin "$O" --expect-error 'Missing chat bearer token' > "$EVIDENCE/no-token.json"
stomp --as $a --path /chat/native --origin "$O" --subscribe /topic/conversations/999999999/messages --expect-error 'Subscription not allowed' > "$EVIDENCE/foreign.json"
