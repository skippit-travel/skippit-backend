# The app's users get a push through Expo when a chat message arrives and when a booking is requested, approved or canceled.
# shares: marketplace: reads the site-wide pricing and payment settings
# touches: src/main/java/com/skippit/push/PushNotifier.java src/main/java/com/skippit/push/ExpoPushProperties.java src/main/java/com/skippit/messaging/MessagingFacade.java src/main/java/com/skippit/booking/BookingService.java local-stack/stubs/expo/server.py
# covers: STOMP SEND /app/chat/{conversationId}, POST /api/bookings, PUT /api/bookings/{bookingId}/approve, PUT /api/bookings/{bookingId}/cancel
# expects: a chat message sends the recipient's devices a push titled with the sender's first name, with the message and data {type: message, conversationId}, and the sender gets none (PushNotifier.java: messageSent, send; MessagingFacade.java: MessagingFacade, MessagingFacade.java: saveMessage; PushDeviceRepository.java: findActiveTokensOf; PushDeviceService.java: tokensOf) -> Chat message push
# expects: the push call carries the configured Expo access token as a bearer token (PushNotifier.java: PushNotifier) -> Chat message push
# expects: a token Expo answers DeviceNotRegistered for is deleted, and the user's other devices stay (PushNotifier.java: send; PushDeviceService.java: removeAll) -> Unregistered token removed
# expects: a booking request sends the product owner a push with data {type: booking, bookingId, status: APPROVAL_PENDING}, and the customer gets none (PushNotifier.java: bookingChanged; BookingService.java: create) -> Booking request push
# expects: the owner's approval sends the customer a push with status APPROVED, and the owner gets none (PushNotifier.java: bookingChanged; BookingService.java: changeStatus) -> Booking approval push
# expects: an admin's cancel reaches both the customer and the owner (PushNotifier.java: bookingChanged) -> Admin change reaches both
# expects: a slow Expo does not delay the request that triggers the push, because sending runs after commit on its own thread (PushNotifier.java: sendAfterCommit) -> Slow Expo does not delay
# expects: an Expo error does not fail the triggering request and deletes no device (PushNotifier.java: send) -> Failing Expo does not fail
# expects: one user's failing push does not stop another user's push, because each user's devices go in their own Expo call (PushNotifier.java: deliver) -> Admin change reaches both
# expects: the owner's cancel sends the customer a push with status CANCELED, and the owner gets none (PushNotifier.java: bookingChanged) -> Owner cancel push
# expects: a disabled user's devices get no push (PushDeviceRepository.java: findActiveTokensOf) -> Disabled user gets none

p=verify-push-notif
a=$p-a b=$p-b own=$p-own cust=$p-cust adm=$p-adm
ta="ExponentPushToken[$p-$$-a]" tb="ExponentPushToken[$p-$$-b]" tgone="ExponentPushToken[stub-unregistered-$p-$$]"
town="ExponentPushToken[$p-$$-own]" tcust="ExponentPushToken[$p-$$-cust]"
tslow="ExponentPushToken[stub-slow-$p-$$]" terr="ExponentPushToken[stub-error-$p-$$]"
conv="" conv2="" sid=""
cleanup() {
  db "update skp_user set status = 'ACTIVE' where email = '$b@example.test'" > /dev/null || true
  [[ -z "$conv2" ]] || conversation --delete "$conv2" || true
  db "delete from skp_push_device where token like '%$p-%'" > /dev/null || true
  [[ -z "$conv" ]] || conversation --delete "$conv" || true
  convs=$(db "select conversation_fk from skp_booking where product_fk = ${sid:-0} and conversation_fk is not null" || true)
  [[ -z "$sid" ]] || search-product --delete "$sid" || true
  for c in $convs; do conversation --delete "$c" || true; done
  search-product --delete-geo "$p" || true
}

sent_to() { curl -sS --max-time 10 "localhost:$EXPO_STUB_PORT/stub/sent" | jq -c --arg t "$1" '[.[] | select(.message.to == $t)]'; }
has_push() { sent_to "$1" | jq -e "$2" > /dev/null; }
register() { api --as "$1" --expect 204 --json "$(jq -nc --arg t "$2" '{token: $t}')" POST /api/push-devices > /dev/null; }

account $a user > /dev/null
account $b user > /dev/null
account $own business > /dev/null
account $cust user > /dev/null
account $adm admin > /dev/null
register $a "$ta"
register $b "$tb"
register $b "$tgone"
register $own "$town"
register $cust "$tcust"
conv=$(conversation $a $b)
db "select token, user_fk from skp_push_device where token like '%$p-$$-%' or token like '%stub-unregistered-$p-$$%' order by token" > "$EVIDENCE/devices-before-chat.txt"

step "Chat message push" "A sends B a chat message; Expo receives one push to B's token titled Verify with the message, data {type: message, conversationId} and the bearer token, and none to A."
stomp --as $a --send "/app/chat/$conv" "{\"content\":\"verify push $$\",\"uuid\":\"u$$\"}" --receive 0 > /dev/null
wait_for 20 has_push "$tb" "length == 1"
sent_to "$tb" > "$EVIDENCE/chat-push.json"
jq -e --argjson c "$conv" --arg m "verify push $$" '.[0] | .authorization == "Bearer stub-expo-access-token" and .message.title == "Verify" and .message.body == $m and .message.data == {type: "message", conversationId: $c}' "$EVIDENCE/chat-push.json" > /dev/null
test "$(sent_to "$ta")" = "[]"

step "Unregistered token removed" "Expo answered DeviceNotRegistered for B's second token, so it is deleted while B's working token stays."
gone() { test "$(db "select count(*) from skp_push_device where token = '$tgone'")" = 0; }
wait_for 20 gone
db "select token from skp_push_device where token like '%$p-$$-%' order by token" > "$EVIDENCE/devices-after-chat.txt"
test "$(db "select count(*) from skp_push_device where token = '$tb'")" = 1

sid=$(search-product skipper $own --region $p-reg --location $p-loc --days 2027-06-01..2027-06-30:100)
loc=$(place ref $p-loc)

step "Booking request push" "The customer requests a booking; the owner's device gets a push with data {type: booking, bookingId, status: APPROVAL_PENDING}, the customer's none."
book() { api --as $cust --expect 201 --json "$(jq -nc --argjson p "$sid" --arg d "$loc" --arg f "$1" --arg t "$2" '{product: $p, from: $f, to: $t, guests: 2, departure: $d}')" POST /api/bookings | jq -er .bookingId; }
bid=$(book 2027-06-02 2027-06-04)
wait_for 20 has_push "$town" "length == 1"
sent_to "$town" > "$EVIDENCE/booking-request-push.json"
jq -e --argjson b "$bid" '.[0].message | .title == "New booking request" and .data == {type: "booking", bookingId: $b, status: "APPROVAL_PENDING"}' "$EVIDENCE/booking-request-push.json" > /dev/null
test "$(sent_to "$tcust")" = "[]"

step "Booking approval push" "The owner approves; the customer's device gets a push with status APPROVED and the owner's gets nothing new."
api --as $own PUT "/api/bookings/$bid/approve" > /dev/null
wait_for 20 has_push "$tcust" "length == 1"
sent_to "$tcust" > "$EVIDENCE/booking-approve-push.json"
jq -e --argjson b "$bid" '.[0].message | .title == "Booking approved" and .data == {type: "booking", bookingId: $b, status: "APPROVED"}' "$EVIDENCE/booking-approve-push.json" > /dev/null
test "$(sent_to "$town" | jq length)" = 1

step "Admin change reaches both" "An admin cancels the booking; both the customer and the owner get a push with status CANCELED."
api --as $adm PUT "/api/bookings/$bid/cancel" > /dev/null
wait_for 20 has_push "$tcust" 'map(select(.message.data.status == "CANCELED")) | length == 1'
wait_for 20 has_push "$town" 'map(select(.message.data.status == "CANCELED")) | length == 1'
{ sent_to "$tcust"; sent_to "$town"; } > "$EVIDENCE/booking-cancel-push.json"

step "Slow Expo does not delay" "With a customer device Expo holds for 8 s, the owner's reject still answers within 3 s, and the push reaches Expo."
b2=$(book 2027-06-10 2027-06-12)
register $cust "$tslow"
began=$(date +%s%N)
api --as $own PUT "/api/bookings/$b2/reject" > /dev/null
took=$((($(date +%s%N) - began) / 1000000))
echo "reject took ${took} ms while Expo held the push" > "$EVIDENCE/slow-expo.txt"
test "$took" -lt 3000
wait_for 20 has_push "$tslow" 'map(select(.message.data.status == "REJECTED")) | length == 1'
sent_to "$tslow" > "$EVIDENCE/booking-reject-push.json"
jq -e --argjson b "$b2" '.[0].message | .title == "Booking rejected" and .data == {type: "booking", bookingId: $b, status: "REJECTED"}' "$EVIDENCE/booking-reject-push.json" > /dev/null

step "Failing Expo does not fail" "With an owner device that makes Expo answer 500, a new booking request still answers 201 and no device is deleted."
register $own "$terr"
b3=$(book 2027-06-14 2027-06-16)
wait_for 20 has_push "$terr" "map(select(.message.data.bookingId == $b3)) | length == 1"
test "$(db "select count(*) from skp_push_device where token in ('$terr', '$town')")" = 2
echo "booking $b3 created (201) while Expo answered 500" > "$EVIDENCE/failing-expo.txt"
grep -h "Could not send push notifications to user" "$VERIFY_SKILL/.cache/runs/$VERIFY_RUN_ID/"*.log 2>/dev/null | tail -3 >> "$EVIDENCE/failing-expo.txt" || true

step "Owner cancel push" "The owner cancels the pending booking; the customer's device gets a push with status CANCELED and the owner's devices get none for it."
db "delete from skp_push_device where token = '$terr'" > /dev/null
api --as $own PUT "/api/bookings/$b3/cancel" > /dev/null
wait_for 20 has_push "$tcust" "map(select(.message.data.bookingId == $b3 and .message.data.status == \"CANCELED\")) | length == 1"
sent_to "$tcust" | jq --argjson b "$b3" 'map(select(.message.data.bookingId == $b))' > "$EVIDENCE/booking-owner-cancel-push.json"
test "$(sent_to "$town" | jq --argjson b "$b3" 'map(select(.message.data.bookingId == $b and .message.data.status == "CANCELED")) | length')" = 0

step "Disabled user gets none" "With B disabled, A's chat message to B reaches Expo for nobody, while A's next message to the owner, sent after it, does."
db "update skp_user set status = 'DISABLED' where email = '$b@example.test'" > /dev/null
conv2=$(conversation $a $own)
stomp --as $a --send "/app/chat/$conv" "{\"content\":\"verify disabled $$\",\"uuid\":\"d$$\"}" --receive 0 > /dev/null
stomp --as $a --send "/app/chat/$conv2" "{\"content\":\"verify after disabled $$\",\"uuid\":\"o$$\"}" --receive 0 > /dev/null
wait_for 20 has_push "$town" "map(select(.message.body == \"verify after disabled $$\")) | length == 1"
db "update skp_user set status = 'ACTIVE' where email = '$b@example.test'" > /dev/null
sent_to "$tb" > "$EVIDENCE/disabled-user.json"
jq -e --arg m "verify disabled $$" 'map(select(.message.body == $m)) | length == 0' "$EVIDENCE/disabled-user.json" > /dev/null
test "$(db "select count(*) from msg_message where content = 'verify disabled $$'")" = 1
