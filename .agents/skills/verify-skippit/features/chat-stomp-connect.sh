# A signed-in user opens the chat WebSocket and the server authenticates the session from the bearer token of its CONNECT or STOMP frame.
# touches: src/main/java/com/skippit/messaging/WebSocketConfig.java
# covers: STOMP CONNECT /chat
# expects: a CONNECT frame with a valid bearer token is answered with CONNECTED for that user (src/test/java/com/skippit/messaging/ChatConnectTest.java: connectAndStompFramesAuthenticateTheSession; WebSocketConfig.java: preSend, authenticate) -> Connect
# expects: a STOMP frame with a valid bearer token authenticates the session like CONNECT (src/test/java/com/skippit/messaging/ChatConnectTest.java: connectAndStompFramesAuthenticateTheSession; WebSocketConfig.java: preSend) -> Stomp frame
# expects: a CONNECT without an Authorization header, or with a non-Bearer one, is refused with "Missing chat bearer token" (WebSocketConfig.java: authenticate) -> Refuse missing token
# expects: a CONNECT with a bearer token that does not decode is refused with "Invalid chat bearer token" (WebSocketConfig.java: authenticate) -> Refuse invalid token
# expects: a session that never connected can neither subscribe nor send (src/test/java/com/skippit/messaging/ChatConnectTest.java: unauthenticatedSessionsCanNeitherSubscribeNorSend; WebSocketConfig.java: userId) -> Refuse unauthenticated frames
# expects: a signed-in user is refused a subscription to a conversation they are not in, and to a destination that is not a conversation topic (WebSocketConfig.java: preSend) -> Refuse subscriptions
# expects: the /chat endpoint accepts a WebSocket upgrade and the SockJS info call from an allowed origin and refuses a foreign origin with 403 (WebSocketConfig.java: registerStompEndpoints) -> Endpoint origins
# expects: a client that asks for heartbeats is promised one from the server every 10 s and asked for one every 25 s, and receives them; a client that asks for none gets none (WebSocketConfig.java: configureMessageBroker) -> Heartbeats
# expects: a client that promised heartbeats and goes silent is disconnected by the server (WebSocketConfig.java: configureMessageBroker) -> not driven: the server waits 75 s of silence, longer than a step may take
# expects: the authentication interceptor is installed on the inbound channel, so every frame passes it (WebSocketConfig.java: configureClientInboundChannel, authInterceptor) -> Refuse missing token, Refuse unauthenticated frames

account verify-chat-stomp-connect-user user > /dev/null
connect_headers='accept-version:1.2|host:localhost|heart-beat:0,0|Authorization:Bearer @token'

step "Connect" "A signed-in user's CONNECT frame is answered with CONNECTED for that user's email."
out=$(stomp-raw --as verify-chat-stomp-connect-user "CONNECT|$connect_headers")
echo "$out" > "$EVIDENCE/connect.json"
jq -e '.command == "CONNECTED" and .headers["user-name"] == "verify-chat-stomp-connect-user@example.test"' <<< "$out" > /dev/null
stomp --as verify-chat-stomp-connect-user --receive 0 > /dev/null

step "Heartbeats" "A CONNECT that asks for heartbeats is answered with heart-beat 10000,25000 and the server sends a heartbeat within 15 s; a CONNECT that asks for none receives none in that time."
heartbeats() {
  node -e '
    const [url, token, ask] = process.argv.slice(1);
    const socket = new WebSocket(url);
    let connected = "", beats = 0;
    socket.onopen = () => socket.send(`CONNECT\naccept-version:1.2\nhost:localhost\nheart-beat:${ask}\nAuthorization:Bearer ${token}\n\n\0`);
    socket.onmessage = ({ data }) => { if (data.startsWith("CONNECTED")) connected = /heart-beat:(.*)/.exec(data)[1]; else if (data === "\n") beats++; };
    setTimeout(() => { console.log(JSON.stringify({ ask, connected, beats })); process.exit(0); }, 15000);
  ' "$(env-value SKIPPIT_API_URL | sed 's/^http/ws/')/chat" "$(signin verify-chat-stomp-connect-user)" "$1"
}
heartbeats 10000,10000 > "$EVIDENCE/heartbeats.json" &
heartbeats 0,0 > "$EVIDENCE/no-heartbeats.json" &
wait
jq -e '.connected == "10000,25000" and .beats == 1' "$EVIDENCE/heartbeats.json" > /dev/null
jq -e '.beats == 0' "$EVIDENCE/no-heartbeats.json" > /dev/null

step "Stomp frame" "A STOMP frame with the bearer token is answered with CONNECTED for the same user."
out=$(stomp-raw --as verify-chat-stomp-connect-user "STOMP|$connect_headers")
echo "$out" > "$EVIDENCE/stomp-frame.json"
jq -e '.command == "CONNECTED" and .headers["user-name"] == "verify-chat-stomp-connect-user@example.test"' <<< "$out" > /dev/null

step "Refuse missing token" "CONNECT without Authorization, and with a Basic one, gets an ERROR frame 'Missing chat bearer token'."
none=$(stomp-raw "CONNECT|accept-version:1.2|host:localhost")
basic=$(stomp-raw "CONNECT|accept-version:1.2|host:localhost|Authorization:Basic dmVyaWZ5OnZlcmlmeQ==")
printf '%s\n%s\n' "$none" "$basic" > "$EVIDENCE/missing-token.json"
jq -e '.command == "ERROR" and .headers.message == "Missing chat bearer token"' <<< "$none" > /dev/null
jq -e '.command == "ERROR" and .headers.message == "Missing chat bearer token"' <<< "$basic" > /dev/null

step "Refuse invalid token" "CONNECT with a bearer token that is not a valid JWT gets an ERROR frame 'Invalid chat bearer token'."
bad=$(stomp-raw "CONNECT|accept-version:1.2|host:localhost|Authorization:Bearer not-a-jwt")
echo "$bad" > "$EVIDENCE/invalid-token.json"
jq -e '.command == "ERROR" and .headers.message == "Invalid chat bearer token"' <<< "$bad" > /dev/null

step "Refuse unauthenticated frames" "SUBSCRIBE and SEND frames on a session that never connected get an ERROR frame and deliver nothing."
sub=$(stomp-raw "SUBSCRIBE|id:s1|destination:/topic/conversations/900/messages|receipt:r1")
snd=$(stomp-raw "SEND|destination:/app/chat/900|receipt:r1")
printf '%s\n%s\n' "$sub" "$snd" > "$EVIDENCE/unauthenticated.json"
jq -e '.command == "ERROR"' <<< "$sub" > /dev/null
jq -e '.command == "ERROR"' <<< "$snd" > /dev/null

step "Refuse subscriptions" "A connected user subscribing to a conversation they are not in, or to another topic, gets an ERROR frame 'Subscription not allowed'."
foreign=$(stomp-raw --as verify-chat-stomp-connect-user "CONNECT|$connect_headers" "SUBSCRIBE|id:s1|destination:/topic/conversations/999999999/messages|receipt:r1" | tail -1)
other=$(stomp-raw --as verify-chat-stomp-connect-user "CONNECT|$connect_headers" "SUBSCRIBE|id:s1|destination:/topic/other|receipt:r1" | tail -1)
printf '%s\n%s\n' "$foreign" "$other" > "$EVIDENCE/subscriptions.json"
jq -e '.command == "ERROR" and .headers.message == "Subscription not allowed"' <<< "$foreign" > /dev/null
jq -e '.command == "ERROR" and .headers.message == "Subscription not allowed"' <<< "$other" > /dev/null

step "Endpoint origins" "An allowed origin gets the SockJS info document and a WebSocket upgrade (101); a foreign origin gets 403."
upgrade=(-H 'Connection: Upgrade' -H 'Upgrade: websocket' -H 'Sec-WebSocket-Version: 13' -H 'Sec-WebSocket-Key: dGhlIHNhbXBsZSBub25jZQ==')
info=$(curl -sS -m 10 -H 'Origin: http://localhost:3000' "$(env-value SKIPPIT_API_URL)/chat/info")
echo "$info" > "$EVIDENCE/sockjs-info.json"
jq -e '.websocket == true' <<< "$info" > /dev/null
good=$(curl -sS -m 3 -o /dev/null -w '%{http_code}' -H 'Origin: http://localhost:3000' "${upgrade[@]}" "$(env-value SKIPPIT_API_URL)/chat" || true)
evil=$(curl -sS -m 10 -o /dev/null -w '%{http_code}' -H 'Origin: http://evil.example' "${upgrade[@]}" "$(env-value SKIPPIT_API_URL)/chat")
evil_info=$(curl -sS -m 10 -o /dev/null -w '%{http_code}' -H 'Origin: http://evil.example' "$(env-value SKIPPIT_API_URL)/chat/info")
echo "upgrade=$good evil=$evil evil-info=$evil_info" > "$EVIDENCE/origins.txt"
test "$good" = 101
test "$evil" = 403
test "$evil_info" = 403
