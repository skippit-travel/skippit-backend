# A signed-in user opens the chat WebSocket and the server authenticates the session from the bearer token of its CONNECT or STOMP frame.
# touches: src/main/java/com/skippit/messaging/WebSocketConfig.java
# covers: STOMP CONNECT /chat
# expects: a CONNECT frame with a valid bearer token is answered with CONNECTED for that user (WebSocketConfig.java: preSend, authenticate) -> Connect
# expects: a STOMP frame with a valid bearer token authenticates the session like CONNECT (WebSocketConfig.java: preSend) -> Stomp frame
# expects: a CONNECT without an Authorization header, or with a non-Bearer one, is refused with "Missing chat bearer token" (WebSocketConfig.java: authenticate) -> Refuse missing token
# expects: a CONNECT with a bearer token that does not decode is refused with "Invalid chat bearer token" (WebSocketConfig.java: authenticate) -> Refuse invalid token
# expects: a session that never connected can neither subscribe nor send (WebSocketConfig.java: userId) -> Refuse unauthenticated frames
# expects: a signed-in user is refused a subscription to a conversation they are not in, and to a destination that is not a conversation topic (WebSocketConfig.java: preSend) -> Refuse subscriptions
# expects: the /chat endpoint accepts a WebSocket upgrade and the SockJS info call from an allowed origin and refuses a foreign origin with 403 (WebSocketConfig.java: registerStompEndpoints) -> Endpoint origins
# expects: a client that asks for heartbeats is promised one from the server every 10 s and asked for one every 25 s, and receives them; a client that asks for none gets none (WebSocketConfig.java: configureMessageBroker) -> Heartbeats
# expects: a client that promised heartbeats and goes silent is disconnected by the server (WebSocketConfig.java: configureMessageBroker) -> Heartbeats
# expects: the authentication interceptor is installed on the inbound channel, so every frame passes it (WebSocketConfig.java: configureClientInboundChannel, authInterceptor) -> Refuse missing token, Refuse unauthenticated frames
# alone: a second backend with an advanced clock runs scheduled jobs against the stack

cleanup() {
  if [[ -n ${clock_pid:-} ]]; then
    kill "$clock_pid" 2>/dev/null || true
    wait "$clock_pid" || true
  fi
}

account verify-chat-stomp-connect-user user > /dev/null
connect_headers='accept-version:1.2|host:localhost|heart-beat:0,0|Authorization:Bearer @token'

step "Connect" "A signed-in user's CONNECT frame is answered with CONNECTED for that user's email."
out=$(stomp-raw --as verify-chat-stomp-connect-user "CONNECT|$connect_headers")
echo "$out" > "$EVIDENCE/connect.json"
jq -e '.command == "CONNECTED" and .headers["user-name"] == "verify-chat-stomp-connect-user@example.test"' <<< "$out" > /dev/null
stomp --as verify-chat-stomp-connect-user --receive 0 > /dev/null

step "Clock" "Start a loopback-only backend with its own clock and sign in." # slow: starts a second JVM
clock=$VERIFY_RUN_DIR/chat-clock
mkdir -p "$clock"
library=$(find /usr/lib "$clock" -name libfaketime.so.1 -print -quit)
if [[ -z $library ]]; then
  (cd "$clock" && apt-get download libfaketime && dpkg-deb -x libfaketime_*.deb .)
  library=$(find "$clock" -name libfaketime.so.1 -print -quit)
fi
test -n "$library"
echo +0 > "$clock/offset"
./mvnw -q -DskipTests compile dependency:build-classpath -DincludeScope=runtime "-Dmdep.outputFile=$clock/classpath"
(
  while IFS= read -r line; do export "$line"; done < "$VERIFY_RUN_DIR/stack.env"
  classpath=$(cat "$clock/classpath")
  export LD_PRELOAD="$library" FAKETIME_TIMESTAMP_FILE="$clock/offset" FAKETIME_CACHE_DURATION=1 FAKETIME_DONT_FAKE_MONOTONIC=1
  exec java -Dspring.devtools.restart.enabled=false -Xmx512m -XX:TieredStopAtLevel=1 -XX:+UseSerialGC -cp "target/classes:$classpath" \
    com.skippit.SkippitBackendApplication --spring.profiles.active=dev --server.address=127.0.0.1 --server.port=0 --management.server.port=-1
) > "$clock/app.log" 2>&1 &
clock_pid=$!
clock_ready() {
  kill -0 "$clock_pid" && grep -q 'Started SkippitBackendApplication' "$clock/app.log" || { tail -5 "$clock/app.log"; return 1; }
}
wait_for 60 clock_ready # slow: backend startup
port=$(sed -n 's/.*Tomcat started on port \([0-9]*\).*/\1/p' "$clock/app.log" | head -1)
token=$(signin verify-chat-stomp-connect-user)
curl -fsS --max-time 10 -H "Authorization: Bearer $token" "http://127.0.0.1:$port/api/settings/personal" > /dev/null

step "Heartbeats" "Only the client requesting heartbeats receives them in 20 seconds. Advancing the clock 90 seconds disconnects only that silent client."
node --input-type=module - "$port" "$token" "$clock/offset" "$EVIDENCE" <<'JS'
import { writeFileSync, renameSync } from "node:fs";
import { once } from "node:events";
import { setTimeout as delay } from "node:timers/promises";
import assert from "node:assert/strict";

const [port, token, offset, evidence] = process.argv.slice(2);
async function connect(ask) {
  const socket = new WebSocket(`ws://127.0.0.1:${port}/chat`);
  await once(socket, "open");
  socket.send(`CONNECT\naccept-version:1.2\nhost:localhost\nheart-beat:${ask}\nAuthorization:Bearer ${token}\n\n\0`);
  const [{ data }] = await once(socket, "message");
  assert.match(data, /^CONNECTED\n/);
  const state = { ask, connected: /heart-beat:(.*)/.exec(data)[1], beats: 0 };
  socket.onmessage = ({ data }) => {
    if (data === "\n") state.beats++;
    else state.frame = data;
  };
  return { socket, state };
}

const deadline = setTimeout(() => { throw Error("Chat handshake or heartbeat timed out"); }, 30000);
const [silent, control] = await Promise.all([connect("10000,10000"), connect("0,0")]);
await delay(20000);
clearTimeout(deadline);
writeFileSync(evidence + "/heartbeats.json", JSON.stringify(silent.state));
writeFileSync(evidence + "/no-heartbeats.json", JSON.stringify(control.state));
assert.equal(silent.state.connected, "10000,25000");
assert.ok(silent.state.beats >= 1);
assert.equal(control.state.beats, 0);
assert.equal(silent.socket.readyState, WebSocket.OPEN);
const closed = once(silent.socket, "close", { signal: AbortSignal.timeout(20000) });
writeFileSync(offset + ".next", "+90\n");
renameSync(offset + ".next", offset);
const [event] = await closed;
assert.match(silent.state.frame, /^ERROR\nmessage:Session closed\./);
assert.equal(control.socket.readyState, WebSocket.OPEN);
writeFileSync(evidence + "/disconnect.json", JSON.stringify({ ...silent.state, code: event.code, controlOpen: true }));
control.socket.close();
JS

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
