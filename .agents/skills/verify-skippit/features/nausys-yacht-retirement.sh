# The yachts sync retires the Nausys yachts a charter company no longer returns, so search stops listing them, and keeps a company's yachts when its list fails or comes back empty.
# touches: src/main/java/com/skippit/nausys/NausysFacade.java src/main/java/com/skippit/nausys/YachtSyncService.java src/main/java/com/skippit/nausys/TransformMigrateYacht.java src/main/java/com/skippit/product/ExternalSource.java src/main/java/com/skippit/yacht/YachtService.java src/main/java/com/skippit/yacht/YachtRepository.java src/main/resources/db/migration/V9__nausys_yacht_company.sql local-stack/stubs/nausys/server.py
# covers: POST /api/admin/nausys/sync/{type}
# expects: a yachts sync marks DELETED every active Nausys yacht of a charter company that the company's yacht list no longer holds, and the yacht search no longer lists it (YachtSyncService.java: syncYachts, retireYachtsMissingFrom; YachtService.java: findAllActiveFromCompany) -> Retire missing yacht
# expects: the yachts Nausys still returns stay active and listed (YachtSyncService.java: syncYachts) -> Retire missing yacht
# expects: a retired yacht that Nausys returns again is active after the next sync, and one it still does not return stays DELETED (TransformMigrateYacht.java: toYacht) -> Reactivate returning yacht
# expects: when a company answers an empty yacht list, its yachts are kept while another company's missing yacht is retired (NausysFacade.java: syncYachts) -> Keep yachts of an empty company
# expects: when a company's yacht list answers status ERROR, its yachts are kept even though the body still lists yachts, while another company's missing yacht is retired (NausysFacade.java: syncYachts) -> Keep yachts of a failed company
# expects: when the charter company list answers empty, no yacht is retired (NausysFacade.java: syncYachts) -> Keep yachts when no company is listed
# shares: nausys-data: the stub's switches, the Stub Breeze status and the Nausys yacht rows every Nausys feature reads

a=verify-nausys-retire-admin
p=verify-nausys-yacht-retirement-
stub="http://localhost:$NAUSYS_STUB_PORT"

cleanup() {
  curl -fsS -X POST "$stub/stub/reset" > /dev/null || true
  db "update skp_product set status = 'ACTIVE' where external_source = 'NAUSYS' and external_source_id in ('4001', '4002')" > /dev/null || true
  local ids
  ids=$(db "select id from skp_yacht where name like '$p%'")
  [[ -z "$ids" ]] || search-product --delete $ids
}
cleanup

account $a admin > /dev/null
breeze=$(db "select id from skp_product where external_source = 'NAUSYS' and external_source_id = '4001'")
gale=$(db "select id from skp_product where external_source = 'NAUSYS' and external_source_id = '4002'")
test -n "$breeze" && test -n "$gale"

new_yacht() { search-product yacht "$p$1" --days 2027-06-05..2027-06-25:20000; }
make_nausys() { db "update skp_product set external_source = 'NAUSYS', external_source_id = '$((9000000 + $$ % 100000))$2', external_company_id = '$3' where id = $1" > /dev/null; }
stale_yacht() {
  local id
  id=$(new_yacht "$1")
  make_nausys "$id" "$2" "$3"
  echo "$id"
}
status_of() { db "select status from skp_product where id = $1"; }
statuses() { db "select id, status, external_company_id, external_source_id from skp_product where id in ($(IFS=,; echo "$*")) order by id"; }
sync_yachts() { api --as $a POST /api/admin/nausys/sync/yachts > /dev/null; }
listed() {
  api GET "/api/search/yachts?size=50&from=2027-06-12&to=2027-06-19" > "$EVIDENCE/search.json"
  jq -e --argjson id "$1" 'any(.content[]; .id == $id)' "$EVIDENCE/search.json" > /dev/null
}
wait_for_switched_scheduled_run() {
  local start
  start=$(db "select coalesce(max(id), 0) from skp_nausys_sync")
  wait_for 40 bash -c "test \"\$(db \"select count(*) from skp_nausys_sync where id > $start and type = 'COMMONS'\")\" -ge 1" # slow: the scheduler runs every 15 s; a COMMONS row logged after the switch means that run, and every later one, loads the yachts with the switch on
}

step "Retire missing yacht" "A Stub Charter yacht the stub no longer returns is listed for 12-19 June 2027; after a yachts sync it is DELETED and gone from the search, while Stub Breeze and Stub Gale stay ACTIVE and Stub Breeze stays listed."
gone=$(new_yacht gone)
listed "$gone"
make_nausys "$gone" 1 1001
api --as $a POST /api/admin/nausys/sync/yachts > "$EVIDENCE/sync-retire.json"
statuses "$gone" "$breeze" "$gale" > "$EVIDENCE/retire-statuses.txt"
test "$(status_of "$gone")" = "DELETED"
test "$(status_of "$breeze")" = "ACTIVE"
test "$(status_of "$gale")" = "ACTIVE"
listed "$breeze"
cp "$EVIDENCE/search.json" "$EVIDENCE/search-after-retire.json"
if listed "$gone"; then echo "retired yacht $gone is still listed" >&2; exit 1; fi

step "Reactivate returning yacht" "Stub Breeze, marked DELETED as if retired earlier, is ACTIVE again after a yachts sync because the stub still returns it, while the retired missing yacht stays DELETED."
db "update skp_product set status = 'DELETED' where id = $breeze" > /dev/null
sync_yachts
statuses "$gone" "$breeze" > "$EVIDENCE/reactivate-statuses.txt"
test "$(status_of "$breeze")" = "ACTIVE"
test "$(status_of "$gone")" = "DELETED"

step "Keep yachts of an empty company" "With Stub Fleet's yacht list answering OK but empty, a stale Stub Fleet yacht and Stub Gale stay ACTIVE after a yachts sync, while a stale Stub Charter yacht is DELETED."
curl -fsS -X POST "$stub/stub/empty/yachts/1002" > /dev/null
wait_for_switched_scheduled_run
fleet_empty=$(stale_yacht fleet-empty 2 1002)
charter_empty=$(stale_yacht charter-empty 3 1001)
sync_yachts
statuses "$fleet_empty" "$charter_empty" "$gale" > "$EVIDENCE/empty-company-statuses.txt"
test "$(status_of "$fleet_empty")" = "ACTIVE"
test "$(status_of "$gale")" = "ACTIVE"
test "$(status_of "$charter_empty")" = "DELETED"

step "Keep yachts of a failed company" "With Stub Fleet's yacht list answering status ERROR (Stub Gale still in the body), a stale Stub Fleet yacht and Stub Gale stay ACTIVE after a yachts sync, while a stale Stub Charter yacht is DELETED."
curl -fsS -X POST "$stub/stub/fail/yachts/1002" > /dev/null
fleet_failed=$(stale_yacht fleet-failed 4 1002)
charter_failed=$(stale_yacht charter-failed 5 1001)
sync_yachts
statuses "$fleet_failed" "$charter_failed" "$gale" > "$EVIDENCE/failed-company-statuses.txt"
test "$(status_of "$fleet_failed")" = "ACTIVE"
test "$(status_of "$gale")" = "ACTIVE"
test "$(status_of "$charter_failed")" = "DELETED"

step "Keep yachts when no company is listed" "With the charter company list answering OK but empty, a stale Stub Charter yacht stays ACTIVE after a yachts sync."
curl -fsS -X POST "$stub/stub/empty/charterCompanies" > /dev/null
wait_for_switched_scheduled_run
no_company=$(stale_yacht no-company 6 1001)
sync_yachts
statuses "$no_company" "$breeze" > "$EVIDENCE/no-company-statuses.txt"
test "$(status_of "$no_company")" = "ACTIVE"
