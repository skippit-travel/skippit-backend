# The Nausys sync withdraws the yachts a charter company no longer returns, so search stops listing them, and keeps a company's yachts when its list fails or comes back empty.
# touches: src/main/java/com/skippit/nausys/NausysApply.java src/main/java/com/skippit/nausys/NausysCatalogue.java src/main/java/com/skippit/provider/SupplierCopy.java src/main/java/com/skippit/provider/YachtImporter.java src/main/java/com/skippit/yacht/YachtOffers.java src/main/java/com/skippit/yacht/YachtRepository.java src/main/resources/db/migration/V29__yacht_listings_and_providers.sql local-stack/stubs/nausys/server.py
# covers: POST /api/admin/yacht-connections/{connectionId}/imports
# expects: a yachts sync pauses as withdrawn every listing Nausys books whose charter company's yacht list no longer holds it, keeping its status, and the yacht search no longer lists it (YachtImporter.java: apply, withdrawMissing; YachtOffers.java: sellable) -> Retire missing yacht
# expects: the yachts Nausys still returns stay active and listed (YachtImporter.java: apply, update) -> Retire missing yacht
# expects: a withdrawn yacht that Nausys returns again sells again after the next sync, and one it still does not return stays withdrawn (YachtImporter.java: update) -> Reactivate returning yacht
# expects: a listing an admin disabled stays disabled after a sync that still returns it (YachtImporter.java: update) -> Reactivate returning yacht
# expects: when a company answers an empty yacht list, its last copy is kept with its yachts while another company's missing yacht is withdrawn (SupplierCopy.java: publish; NausysApply.java: apply) -> Keep yachts of an empty company
# expects: when a company's yacht list answers status ERROR, its last copy and yachts are kept even though the body still lists yachts, while another company's missing yacht is withdrawn (NausysDownload.java: validate; NausysApply.java: apply) -> Keep yachts of a failed company
# expects: when the charter company list answers empty, its last copy is kept and no yacht is withdrawn (SupplierCopy.java: publish) -> Keep yachts when no company is listed
# shares: nausys-data: the stub's switches, the Stub Breeze and Stub Gale listings and the Nausys references every Nausys feature reads

a=verify-nausys-retire-admin
p=verify-nausys-yacht-retirement-
stub="http://localhost:$NAUSYS_STUB_PORT"

cleanup() {
  curl -fsS -X POST "$stub/stub/reset" > /dev/null || true
  for key in 4001 4002; do
    id=$(yacht nausys $key || true)
    [[ -z "$id" ]] || db "update skp_product set status = 'ACTIVE' where id = $id; update skp_yacht set paused = null where id = $id" > /dev/null || true
  done
  local ids
  ids=$(yacht named "$p%")
  [[ -z "$ids" ]] || search-product --delete $ids
}
cleanup

account $a admin > /dev/null
breeze=$(yacht nausys 4001)
gale=$(yacht nausys 4002)
connection=$(yacht nausys-connection)
test -n "$breeze" && test -n "$gale"

new_yacht() { search-product yacht "$p$1" --days 2027-06-05..2027-06-25:20000; }
make_nausys() {
  db "insert into skp_external_ref (id, inserted_at, updated_at, status, connection_fk, kind, scope, external_key, vessel_fk)
      select nextval('skp_external_ref_seq'), now(), now(), 'ACTIVE', $connection, 'VESSEL', '$3', '$((9000000 + $$ % 100000))$2', vessel_fk from skp_yacht where id = $1;
      update skp_yacht set specs_connection_fk = $connection, presentation_connection_fk = $connection, booking_connection_fk = $connection where id = $1" > /dev/null
}
stale_yacht() {
  local id
  id=$(new_yacht "$1")
  make_nausys "$id" "$2" "$3"
  echo "$id"
}
status_of() { db "select p.status || ':' || coalesce(y.paused, 'selling') from skp_product p join skp_yacht y on y.id = p.id where p.id = $1"; }
statuses() { db "select y.id, p.status, y.paused, r.scope, r.external_key from skp_yacht y join skp_product p on p.id = y.id left join skp_external_ref r on r.vessel_fk = y.vessel_fk and r.connection_fk = $connection where y.id in ($(IFS=,; echo "$*")) order by y.id"; }
sync_yachts() { yacht nausys-sync > /dev/null; }
listed() {
  api GET "/api/search/yachts?size=50&from=2027-06-12&to=2027-06-19" > "$EVIDENCE/search.json"
  jq -e --argjson id "$1" 'any(.content[]; .id == $id)' "$EVIDENCE/search.json" > /dev/null
}
step "Retire missing yacht" "A Stub Charter yacht the stub no longer returns is listed for 12-19 June 2027; after a yachts sync it is withdrawn and gone from the search but keeps its status, while Stub Breeze and Stub Gale keep selling and Stub Breeze stays listed."
gone=$(new_yacht gone)
listed "$gone"
make_nausys "$gone" 1 1001
yacht nausys-sync > "$EVIDENCE/sync-retire.json"
statuses "$gone" "$breeze" "$gale" > "$EVIDENCE/retire-statuses.txt"
test "$(status_of "$gone")" = "ACTIVE:WITHDRAWN_BY_SOURCE"
test "$(status_of "$breeze")" = "ACTIVE:selling"
test "$(status_of "$gale")" = "ACTIVE:selling"
listed "$breeze"
cp "$EVIDENCE/search.json" "$EVIDENCE/search-after-retire.json"
if listed "$gone"; then echo "retired yacht $gone is still listed" >&2; exit 1; fi

step "Reactivate returning yacht" "Stub Breeze, withdrawn as if missing earlier, sells again after a yachts sync because the stub still returns it, while the missing yacht stays withdrawn; Stub Gale, which an admin disabled, stays disabled."
db "update skp_yacht set paused = 'WITHDRAWN_BY_SOURCE' where id = $breeze; update skp_product set status = 'DISABLED' where id = $gale" > /dev/null
sync_yachts
statuses "$gone" "$breeze" "$gale" > "$EVIDENCE/reactivate-statuses.txt"
test "$(status_of "$breeze")" = "ACTIVE:selling"
test "$(status_of "$gone")" = "ACTIVE:WITHDRAWN_BY_SOURCE"
test "$(status_of "$gale")" = "DISABLED:selling"
db "update skp_product set status = 'ACTIVE' where id = $gale" > /dev/null

held() { api --as $a GET "/api/admin/yacht-connections/$connection/health" | jq -e --arg s "$1" 'any(.scopes[]; .scope == $s and (.failure | type) == "string")' > /dev/null; }

step "Keep yachts of an empty company" "With Stub Fleet's yacht list answering OK but empty, its last good copy is kept, so Stub Gale keeps selling after a sync and the health shows the held list, while a stale Stub Charter yacht is withdrawn."
curl -fsS -X POST "$stub/stub/empty/catalogue/v6/yachts/1002" > /dev/null
charter_empty=$(stale_yacht charter-empty 3 1001)
sync_yachts
statuses "$charter_empty" "$gale" > "$EVIDENCE/empty-company-statuses.txt"
held 1002
test "$(status_of "$gale")" = "ACTIVE:selling"
test "$(status_of "$charter_empty")" = "ACTIVE:WITHDRAWN_BY_SOURCE"

step "Keep yachts of a failed company" "With Stub Fleet's yacht list answering status ERROR, its last good copy is kept, so Stub Gale keeps selling after a sync and the health shows the failure, while a stale Stub Charter yacht is withdrawn."
curl -fsS -X POST "$stub/stub/fail/catalogue/v6/yachts/1002" > /dev/null
charter_failed=$(stale_yacht charter-failed 5 1001)
sync_yachts
statuses "$charter_failed" "$gale" > "$EVIDENCE/failed-company-statuses.txt"
held 1002
test "$(status_of "$gale")" = "ACTIVE:selling"
test "$(status_of "$charter_failed")" = "ACTIVE:WITHDRAWN_BY_SOURCE"

step "Keep yachts when no company is listed" "With the charter company list answering OK but empty, its last good copy is kept and Stub Breeze keeps selling after a sync."
curl -fsS -X POST "$stub/stub/empty/catalogue/v6/charterCompanies" > /dev/null
sync_yachts
statuses "$breeze" > "$EVIDENCE/no-company-statuses.txt"
held charterCompanies
test "$(status_of "$breeze")" = "ACTIVE:selling"
