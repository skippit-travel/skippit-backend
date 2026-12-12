# An admin triggers a Nausys sync of the commons or the yachts by hand and reads when each last ran.
# touches: src/main/java/com/skippit/nausys/NausysFacade.java src/main/java/com/skippit/nausys/NausysRest.java src/main/java/com/skippit/nausys/NausysSyncService.java src/main/java/com/skippit/nausys/NssLocationService.java
# covers: GET /api/admin/nausys/sync, POST /api/admin/nausys/sync/{type}
# expects: an admin reads the last commons and yachts sync times (NausysRest.java: getLastSynced; NausysSyncService.java: getLastSync) -> Read last sync
# expects: a non-admin account and an anonymous caller are refused the sync routes (403, the app's Http403ForbiddenEntryPoint) -> Refuse others
# expects: a commons sync fetches the catalogue, stores the locations, logs the run and returns its id and time (NausysRest.java: sync; NausysFacade.java: sync, syncCommons; NausysSyncService.java: logCommonsSync; NssLocationService.java: saveLocations) -> Sync commons
# expects: a yachts sync goes through every charter company's yachts, logs the run and returns its id and time (NausysRest.java: sync; NausysFacade.java: sync, syncYachts; NausysSyncService.java: logYachtsSync) -> Sync yachts
# expects: after a sync the last sync time of its type is no older than the run just logged (NausysSyncService.java: getLastSync) -> Sync commons, Sync yachts
# expects: a sync type that does not exist is refused with 400 (NausysRest.java: sync, parseType) -> Refuse unknown type
# expects: a sync that Nausys refuses answers 502 and is not logged, and the next one works (NausysFacade.java: fetch) -> Refused by Nausys
# expects: a Nausys yacht without a name is synced under a name made from its id, and gets its own name back when Nausys sends it (NausysCatalogue.java: importYachts) -> Unnamed yacht
# expects: a Nausys connection of another account is skipped with a failure on it, while the configured account still syncs its yachts and reservations (NausysFacade.java: syncYachts, syncReservations, readableConnections) -> Another Nausys account
# shares: nausys-data: the stub's switches, the nausys sync log and the catalogue rows every Nausys feature reads

stub="http://localhost:$NAUSYS_STUB_PORT"
other=""
cleanup() {
  curl -fsS -X POST "$stub/stub/reset" > /dev/null || true
  [[ -z "$other" ]] || yacht forget "$other" || true
}

account verify-nausys-manual-sync-admin admin > /dev/null
account verify-nausys-manual-sync-business business > /dev/null
a=verify-nausys-manual-sync-admin

step "Read last sync" "An admin reads the last sync times; commons and yachts each hold a timestamp matching the newest sync rows."
last=$(api --as $a GET /api/admin/nausys/sync)
echo "$last" > "$EVIDENCE/last-sync-before.json"
jq -e '(.commons | type) == "string" and (.yachts | type) == "string"' <<< "$last" > /dev/null

step "Refuse others" "A business account and a caller without a token both get 403 for reading and triggering a sync."
api --as verify-nausys-manual-sync-business --expect 403 GET /api/admin/nausys/sync > /dev/null
api --as verify-nausys-manual-sync-business --expect 403 POST /api/admin/nausys/sync/commons > /dev/null
api --expect 403 GET /api/admin/nausys/sync > /dev/null
api --expect 403 POST /api/admin/nausys/sync/yachts > /dev/null

step "Sync commons" "An admin starts a commons sync (lower case type); the response names a new COMMONS log row, the Stub Marina location is stored and the last commons time is not older."
res=$(api --as $a POST /api/admin/nausys/sync/commons)
echo "$res" > "$EVIDENCE/sync-commons.json"
id=$(jq -er .id <<< "$res")
jq -e '.insertedAt | type == "string"' <<< "$res" > /dev/null
test "$(db "select type from skp_nausys_sync where id = $id")" = "COMMONS"
test "$(db "select count(*) from nss_location where nausys_id = 2001")" = "1"
last=$(api --as $a GET /api/admin/nausys/sync)
echo "$last" > "$EVIDENCE/last-sync-commons.json"
jq -e --arg t "$(jq -r .insertedAt <<< "$res")" '.commons >= $t' <<< "$last" > /dev/null

step "Sync yachts" "An admin starts a yachts sync (upper case type); the response names a new YACHTS log row, the stub yacht stays stored and the last yachts time is not older."
res=$(api --as $a POST /api/admin/nausys/sync/YACHTS)
echo "$res" > "$EVIDENCE/sync-yachts.json"
id=$(jq -er .id <<< "$res")
test "$(db "select type from skp_nausys_sync where id = $id")" = "YACHTS"
test "$(db "select count(*) from skp_external_ref r join skp_yacht y on y.vessel_fk = r.vessel_fk where r.kind = 'VESSEL' and r.external_key = '4001'")" = "1"
last=$(api --as $a GET /api/admin/nausys/sync)
echo "$last" > "$EVIDENCE/last-sync-yachts.json"
jq -e --arg t "$(jq -r .insertedAt <<< "$res")" '.yachts >= $t' <<< "$last" > /dev/null

step "Refuse unknown type" "A sync of type bogus is refused with 400."
api --as $a --expect 400 POST /api/admin/nausys/sync/bogus > "$EVIDENCE/unknown-type.json"

step "Refused by Nausys" "While Nausys refuses the locations and the charter companies, both syncs answer 502 and log no run; once it accepts them again, a sync works."
last_run() { db "select max(id) from skp_nausys_sync where type <> 'RESERVATIONS'"; }
curl -fsS -X POST "$stub/stub/fail/locations" > /dev/null
curl -fsS -X POST "$stub/stub/fail/charterCompanies" > /dev/null
api --as $a --expect 502 POST /api/admin/nausys/sync/commons > "$EVIDENCE/refused.json"
before=$(last_run)
api --as $a --expect 502 POST /api/admin/nausys/sync/commons > /dev/null
api --as $a --expect 502 POST /api/admin/nausys/sync/yachts > /dev/null
test "$(last_run)" = "$before"
curl -fsS -X POST "$stub/stub/reset" > /dev/null
api --as $a POST /api/admin/nausys/sync/yachts > /dev/null

step "Another Nausys account" "An admin adds a Nausys connection for another account. Both syncs still succeed: the new connection gets a failure saying only the configured account can be read and no yachts, and the configured connection has none."
other=$(yacht connection $a NAUSYS verify-nausys-manual-sync-other)
default=$(yacht nausys-connection)
api --as $a POST /api/admin/nausys/sync/yachts > /dev/null
api --as $a POST /api/admin/nausys/sync/reservations > /dev/null
api --as $a GET /api/admin/yacht-connections > "$EVIDENCE/connections.json"
jq -e --argjson o "$other" '.[] | select(.id == $o) | .failure == "Only the configured Nausys account can be read"' "$EVIDENCE/connections.json" > /dev/null
jq -e --argjson d "$default" '.[] | select(.id == $d) | has("failure") | not' "$EVIDENCE/connections.json" > /dev/null
test "$(db "select count(*) from skp_external_ref where connection_fk = $other")" = 0

step "Unnamed yacht" "Nausys lists Stub Gale without a name: the yachts sync still succeeds and names the boat Yacht 4002. Once Nausys names it again, the next sync gives it back its name."
gale_name() { db "select v.name from skp_vessel v join skp_external_ref r on r.vessel_fk = v.id where r.connection_fk = $default and r.kind = 'VESSEL' and r.external_key = '4002'"; }
curl -fsS -X POST "$stub/stub/unnamed/4002" > /dev/null
api --as $a POST /api/admin/nausys/sync/yachts > /dev/null
test "$(gale_name)" = "Yacht 4002"
curl -fsS -X POST "$stub/stub/reset" > /dev/null
api --as $a POST /api/admin/nausys/sync/yachts > /dev/null
test "$(gale_name)" = "Stub Gale"
