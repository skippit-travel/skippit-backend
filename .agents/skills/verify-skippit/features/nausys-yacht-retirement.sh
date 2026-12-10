# The yachts sync retires the Nausys yachts Nausys no longer returns, so search stops listing them, and keeps them when a Nausys call fails or comes back empty.
# touches: src/main/java/com/skippit/nausys/NausysFacade.java src/main/java/com/skippit/nausys/YachtSyncService.java src/main/java/com/skippit/nausys/TransformMigrateYacht.java src/main/java/com/skippit/yacht/YachtService.java src/main/java/com/skippit/yacht/YachtRepository.java local-stack/stubs/nausys/server.py
# covers: POST /api/admin/nausys/sync/{type}
# expects: a yachts sync marks DELETED every active Nausys yacht that no charter company returned, and the yacht search no longer lists it (NausysFacade.java: syncYachts; YachtSyncService.java: retireYachtsMissingFrom; YachtService.java: findAllActiveFromSource) -> Retire missing yacht
# expects: a yacht Nausys still returns stays active and listed (NausysFacade.java: syncYachts) -> Retire missing yacht
# expects: a retired yacht that Nausys returns again is active after the next sync (TransformMigrateYacht.java: toYacht) -> Reactivate returning yacht
# expects: when one company's yacht list fails to load, the sync retires no yacht (NausysFacade.java: syncYachts) -> Keep yachts when a company fails
# expects: when the charter company list fails to load, the sync retires no yacht (NausysFacade.java: syncYachts) -> Keep yachts when companies fail
# expects: when one company answers an empty yacht list while another loads, the sync retires no yacht (NausysFacade.java: syncYachts) -> Keep yachts when a company is empty
# expects: when the charter company list answers OK but empty, the sync retires no yacht (NausysFacade.java: syncYachts) -> Keep yachts when no company is listed
# shares: nausys-data: the stub's switches, the Stub Breeze status and the Nausys yacht rows every Nausys feature reads

a=verify-nausys-retire-admin
p=verify-nausys-yacht-retirement-
stub="http://localhost:$NAUSYS_STUB_PORT"

cleanup() {
  curl -fsS -X POST "$stub/stub/reset" > /dev/null || true
  db "update skp_product set status = 'ACTIVE' where external_source = 'NAUSYS' and external_source_id = '4001'" > /dev/null || true
  local ids
  ids=$(db "select id from skp_yacht where name like '$p%'")
  [[ -z "$ids" ]] || search-product --delete $ids
}
cleanup

account $a admin > /dev/null
breeze=$(db "select id from skp_product where external_source = 'NAUSYS' and external_source_id = '4001'")
test -n "$breeze"

new_yacht() { search-product yacht "$p$1" --days 2027-06-05..2027-06-25:20000; }
make_nausys() { db "update skp_product set external_source = 'NAUSYS', external_source_id = '$((9000000 + $$ % 100000))$2' where id = $1" > /dev/null; }
stale_yacht() {
  local id
  id=$(new_yacht "$1")
  make_nausys "$id" "$2"
  echo "$id"
}
status_of() { db "select status from skp_product where id = $1"; }
listed() {
  api GET "/api/search/yachts?size=50&from=2027-06-12&to=2027-06-19" > "$EVIDENCE/search.json"
  jq -e --argjson id "$1" 'any(.content[]; .id == $id)' "$EVIDENCE/search.json" > /dev/null
}
wait_for_failing_scheduled_run() {
  local start
  start=$(db "select coalesce(max(id), 0) from skp_nausys_sync")
  wait_for 40 bash -c "test \"\$(db \"select count(*) from skp_nausys_sync where id > $start and type = 'COMMONS'\")\" -ge 1" # slow: the scheduler runs every 15 s; a COMMONS row logged after the switch means that run, and every later one, loads the yachts while the switch is on
}

step "Retire missing yacht" "A Nausys yacht the stub no longer returns is listed for 12-19 June 2027; after a yachts sync it is DELETED and gone from the search, while Stub Breeze and Stub Gale stay ACTIVE and Stub Breeze stays listed."
gone=$(new_yacht gone)
listed "$gone"
make_nausys "$gone" 1
api --as $a POST /api/admin/nausys/sync/yachts > "$EVIDENCE/sync-retire.json"
db "select id, status, external_source_id from skp_product where id in ($gone, $breeze) order by id" > "$EVIDENCE/retire-statuses.txt"
test "$(status_of "$gone")" = "DELETED"
test "$(status_of "$breeze")" = "ACTIVE"
test "$(db "select status from skp_product where external_source = 'NAUSYS' and external_source_id = '4002'")" = "ACTIVE"
listed "$breeze"
cp "$EVIDENCE/search.json" "$EVIDENCE/search-after-retire.json"
if listed "$gone"; then echo "retired yacht $gone is still listed" >&2; exit 1; fi

step "Reactivate returning yacht" "Stub Breeze, marked DELETED as if retired earlier, is ACTIVE again after a yachts sync because the stub still returns it."
db "update skp_product set status = 'DELETED' where id = $breeze" > /dev/null
api --as $a POST /api/admin/nausys/sync/yachts > /dev/null
test "$(status_of "$breeze")" = "ACTIVE"

step "Keep yachts when a company fails" "With the Stub Charter yacht list answering status ERROR (its yacht still in the body), a stale Nausys yacht stays ACTIVE after a yachts sync."
curl -fsS -X POST "$stub/stub/fail/yachts/1001" > /dev/null
wait_for_failing_scheduled_run
kept=$(stale_yacht kept-company 2)
api --as $a POST /api/admin/nausys/sync/yachts > /dev/null
db "select id, status, external_source_id from skp_product where id = $kept" > "$EVIDENCE/company-failure-status.txt"
test "$(status_of "$kept")" = "ACTIVE"

step "Keep yachts when companies fail" "With the charter company list answering status ERROR (Stub Charter still listed) and the yacht list answering OK again, a second stale Nausys yacht stays ACTIVE after a yachts sync."
curl -fsS -X POST "$stub/stub/fail/charterCompanies" > /dev/null
curl -fsS -X POST "$stub/stub/pass/yachts/1001" > /dev/null
kept2=$(stale_yacht kept-companies 3)
api --as $a POST /api/admin/nausys/sync/yachts > /dev/null
db "select id, status, external_source_id from skp_product where id in ($kept, $kept2) order by id" > "$EVIDENCE/companies-failure-status.txt"
test "$(status_of "$kept2")" = "ACTIVE"
test "$(status_of "$kept")" = "ACTIVE"

step "Keep yachts when a company is empty" "With the charter company list answering OK again, Stub Charter's yachts loading and Stub Fleet's yacht list answering OK but empty, Stub Gale and a third stale Nausys yacht stay ACTIVE after a yachts sync."
curl -fsS -X POST "$stub/stub/empty/yachts/1002" > /dev/null
curl -fsS -X POST "$stub/stub/pass/charterCompanies" > /dev/null
kept3=$(stale_yacht kept-empty 4)
api --as $a POST /api/admin/nausys/sync/yachts > /dev/null
db "select id, status, external_source_id from skp_product where external_source = 'NAUSYS' and (external_source_id in ('4001', '4002') or id = $kept3) order by id" > "$EVIDENCE/empty-company-status.txt"
test "$(status_of "$kept3")" = "ACTIVE"
test "$(db "select status from skp_product where external_source = 'NAUSYS' and external_source_id = '4002'")" = "ACTIVE"

step "Keep yachts when no company is listed" "With the charter company list answering OK but empty, a fourth stale Nausys yacht and Stub Breeze stay ACTIVE after a yachts sync."
curl -fsS -X POST "$stub/stub/empty/charterCompanies" > /dev/null
kept4=$(stale_yacht kept-no-company 5)
api --as $a POST /api/admin/nausys/sync/yachts > /dev/null
db "select id, status, external_source_id from skp_product where id in ($breeze, $kept4) order by id" > "$EVIDENCE/no-company-status.txt"
test "$(status_of "$kept4")" = "ACTIVE"
test "$(status_of "$breeze")" = "ACTIVE"
