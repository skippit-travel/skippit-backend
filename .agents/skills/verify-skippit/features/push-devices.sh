# A signed-in app user registers the phone's Expo push token, and removes it again on sign-out.
# touches: src/main/java/com/skippit/push/PushDevicesRest.java src/main/java/com/skippit/push/PushDeviceService.java src/main/java/com/skippit/push/PushDeviceRepository.java src/main/java/com/skippit/push/PushDeviceDto.java src/main/resources/db/migration/V11__push_device.sql src/main/java/com/skippit/push/PushDevice.java
# covers: POST /api/push-devices, DELETE /api/push-devices
# expects: a user registers an Expo push token and may register several devices (PushDevicesRest.java: PushDevicesRest, PushDevicesRest.java: register; PushDeviceService.java: register; V11__push_device.sql: skp_push_device) -> Register devices
# expects: registering the same token twice keeps one device (PushDeviceRepository.java: register) -> Register devices
# expects: a token registered by another user moves to that user (PushDeviceRepository.java: register) -> Token moves
# expects: removing a token deletes only the caller's device; another user's token and an unknown token answer 204 and change nothing (PushDevicesRest.java: remove; PushDeviceService.java: remove) -> Remove devices
# expects: a missing token or one that is not an Expo push token is refused with 400 (PushDeviceDto.java: PushDeviceDto) -> Refuse bad tokens
# expects: an anonymous caller is refused with 403 (PushDevicesRest.java: register) -> Refuse bad tokens

a=verify-push-devices-a b=verify-push-devices-b
t1="ExponentPushToken[verify-push-devices-$$-1]" t2="ExpoPushToken[verify-push-devices-$$-2]"
cleanup() { db "delete from skp_push_device where token like '%verify-push-devices-%'" > /dev/null || true; }
cleanup

owner() { db "select user_fk from skp_push_device where token = '$1'"; }
body() { jq -nc --arg t "$1" '{token: $t}'; }

aid=$(account $a user)
bid=$(account $b user)

step "Register devices" "A registers two tokens (204 each), registers the first again, and owns exactly those two devices."
api --as $a --expect 204 --json "$(body "$t1")" POST /api/push-devices > /dev/null
api --as $a --expect 204 --json "$(body "$t2")" POST /api/push-devices > /dev/null
api --as $a --expect 204 --json "$(body "$t1")" POST /api/push-devices > /dev/null
db "select token, user_fk from skp_push_device where token like '%verify-push-devices-$$-%' order by token" > "$EVIDENCE/registered.txt"
test "$(db "select count(*) from skp_push_device where user_fk = $aid and token in ('$t1', '$t2')")" = 2
test "$(db "select count(*) from skp_push_device where token = '$t1'")" = 1

step "Token moves" "B registers A's first token; the token now belongs to B and A keeps only the second."
api --as $b --expect 204 --json "$(body "$t1")" POST /api/push-devices > /dev/null
test "$(owner "$t1")" = "$bid"
test "$(owner "$t2")" = "$aid"

step "Remove devices" "A removing B's token changes nothing (204); B removes it (204), and removing it again or an unknown token answers 204."
api --as $a --expect 204 --json "$(body "$t1")" DELETE /api/push-devices > /dev/null
test "$(owner "$t1")" = "$bid"
api --as $b --expect 204 --json "$(body "$t1")" DELETE /api/push-devices > /dev/null
test "$(db "select count(*) from skp_push_device where token = '$t1'")" = 0
api --as $b --expect 204 --json "$(body "$t1")" DELETE /api/push-devices > /dev/null
api --as $b --expect 204 --json "$(body "ExponentPushToken[verify-push-devices-unknown]")" DELETE /api/push-devices > /dev/null
test "$(owner "$t2")" = "$aid"
db "select token, user_fk from skp_push_device where token like '%verify-push-devices-$$-%' order by token" > "$EVIDENCE/after-remove.txt"

step "Refuse bad tokens" "A missing token, a token that is not an Expo push token, and an anonymous call are refused with 400, 400 and 403."
api --as $a --expect 400 --json '{}' POST /api/push-devices > "$EVIDENCE/missing.json"
api --as $a --expect 400 --json '{"token":"not-an-expo-token"}' POST /api/push-devices > "$EVIDENCE/bad.json"
api --expect 403 --json "$(body "$t1")" POST /api/push-devices > /dev/null
test "$(db "select count(*) from skp_push_device where token in ('not-an-expo-token', '$t1')")" = 0
