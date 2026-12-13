# An admin imports the Nausys catalogue into a local copy, reads its health, resolves supplier places once, and the boats appear at every level of the place hierarchy without manual location assignment.
# touches: src/main/java/com/skippit/nausys/NausysDownload.java src/main/java/com/skippit/nausys/NausysApply.java src/main/java/com/skippit/nausys/NausysYachtTerms.java src/main/java/com/skippit/nausys/NausysCatalogue.java src/main/java/com/skippit/nausys/NausysClient.java src/main/java/com/skippit/nausys/NausysSchedules.java src/main/java/com/skippit/provider/ProviderGate.java src/main/java/com/skippit/provider/SupplierCopy.java src/main/java/com/skippit/provider/SupplierGeography.java src/main/java/com/skippit/provider/PlaceReviewService.java src/main/java/com/skippit/provider/AdminPlaceReviewsRest.java src/main/java/com/skippit/provider/ConnectionHealthService.java src/main/java/com/skippit/provider/AdminYachtConnectionsRest.java src/main/java/com/skippit/provider/ProviderConnectionService.java src/main/java/com/skippit/provider/ConnectionJobs.java src/main/java/com/skippit/provider/YachtImporter.java src/main/java/com/skippit/location/AdminGeographyService.java src/main/resources/db/migration/V30__supplier_catalogue_and_operations.sql local-stack/stubs/nausys/server.py
# covers: POST /api/admin/yacht-connections/{connectionId}/imports, GET /api/admin/yacht-connections/{connectionId}/health, GET /api/admin/yacht-connections/{connectionId}/records, POST /api/admin/yacht-connections/{connectionId}/reprocess, POST /api/admin/yacht-connections/{connectionId}/scopes/{scopeId}/retry, POST /api/admin/yacht-connections/{connectionId}/scopes/{scopeId}/accept-loss, GET /api/admin/place-reviews, PUT /api/admin/place-reviews/{reviewId}, PUT /api/admin/countries/{countryId}, GET /api/search/yachts
# expects: a sync downloads every catalogue list and each company's fleet into a local copy, then builds listings from that copy with an outcome per supplier yacht (NausysDownload.java: downloadAll; NausysApply.java: apply; SupplierCopy.java: publish) -> Import and read health
# expects: the health of a connection shows the last attempt and complete download, each scope, the yacht outcomes, the listings, how many are searchable and the warnings (ConnectionHealthService.java: health; AdminYachtConnectionsRest.java: health, records) -> Import and read health
# expects: supplier countries, regions and locations resolve to places by ISO code and names within their region, so boats of two companies at one marina, a second marina and a seasonal base move show at point, destination, region and country level (SupplierGeography.java: resolve; NausysYachtTerms.java: resolve) -> Search every level
# expects: seasonal prices become dated schedules: weekly prices sell only whole weeks on their weekday, overlapping prices and days without a valid weekday are blocked, a minimum stay holds, a foreign currency is left out and a season crossing New Year sells across it (NausysYachtTerms.java: resolve, addNights, rulesOn) -> Seasonal terms
# expects: a second sync of the same catalogue creates no listing, boat, place, base or review twice (YachtImporter.java: apply; NausysApply.java: operatorBase; SupplierGeography.java: resolve) -> Repeat without duplicates
# expects: a location named like a destination opens one review with its candidates and affected boats; an admin's decision must stay inside the supplier's region, is applied from the local copy without a download, and closes the review (PlaceReviewService.java: decide, findAll; ConnectionJobs.java: reprocessAfterReview; AdminPlaceReviewsRest.java: get, put) -> Resolve a place once
# expects: a closed market keeps its boats out, and enabling it reprocesses the local copy so they appear (AdminGeographyService.java: saveCountry; ConnectionJobs.java: reprocessAfterMarketChange; SupplierGeography.java: resolve) -> Open a market
# expects: a scope Nausys refuses or answers malformed keeps its last good copy, shows on the health and is retried alone; a scope that loses its records waits for an admin to accept the loss (SupplierCopy.java: publish, fail; NausysDownload.java: validate; ProviderConnectionService.java: retry, acceptLoss; AdminYachtConnectionsRest.java: retryScope, acceptLoss) -> Failed scopes
# expects: a Nausys yacht without a name is listed under a name made from its id, and gets its own name back when Nausys sends it (NausysApply.java: toSupplied) -> Unnamed yacht
# expects: requests to Nausys go one at a time, and a quote is served before background downloads waiting for their turn (ProviderGate.java: call; NausysClient.java: readCatalogue, lookup) -> One request at a time
# expects: an admin reprocesses the local copy: the runs are marked REPROCESS and Nausys gets no catalogue call (AdminYachtConnectionsRest.java: reprocess) -> Reprocess
# expects: only an admin reads health, records and reviews, or reprocesses (SecurityConfig: /api/admin/**) -> Refuse others
# expects: the scheduler downloads every catalogue nightly at 02:00 on a fixed UTC+1 clock (NausysSchedules.java: catalogue) -> not driven: the run keeps the production schedule, which no drive waits for
# shares: nausys-data: the stub's switches, the catalogue copy and the listings every Nausys feature reads

p=verify-nausys-catalogue-$$
adm=$p-adm biz=$p-biz
stub="http://localhost:$NAUSYS_STUB_PORT"
connection=$(yacht nausys-connection)
croatia=""
post_stub() { curl -fsS -X POST "$stub/stub/$1" > /dev/null; }
country_body() { api --as $adm GET /api/admin/countries | jq -c --argjson id "$1" --argjson open "$2" '.[] | select(.id == $id) | {status, iso, code, nameTranslations, marketEnabled: $open}'; }
reset_review() {
  kardamena="select id from skp_place where name->>'textEN' = 'Kardamena Marina'"
  db "delete from skp_external_ref where connection_fk = $connection and kind = 'LOCATION' and external_key = '2004';
      update skp_place_review set status = 'ACTIVE', resolution = null, resolved_by_fk = null, resolved_at = null where connection_fk = $connection and external_key = '2004';
      delete from skp_yacht_schedule where departure_fk in ($kardamena);
      update skp_operator_base set place_fk = null where place_fk in ($kardamena);
      delete from skp_place where id in ($kardamena)" > /dev/null
}
cleanup() {
  post_stub reset || true
  reset_review || true
  [[ -z "$croatia" ]] || api --as $adm --json "$(country_body "$croatia" false)" PUT "/api/admin/countries/$croatia" > /dev/null || true
  yacht nausys-sync > /dev/null || true
}

account $adm admin > /dev/null
account $biz business > /dev/null
post_stub reset
reset_review
health() { api --as $adm GET "/api/admin/yacht-connections/$connection/health"; }
sync() { api --as $adm "$@" --json '{"mode":"SYNC","manager":"SKIPPIT"}' POST "/api/admin/yacht-connections/$connection/imports"; }
catalogue_calls() { curl -fsS "$stub/stub/calls" | jq '[to_entries[] | select(.key | startswith("catalogue/")) | .value] | add // 0'; }
found() { api GET "/api/search/yachts?size=100&place=$1&from=$2&to=$3" | jq -c '[.content[].name] | sort'; }
scope_id() { health | jq -er --arg k "$1" --arg s "$2" '.scopes[] | select(.kind == $k and .scope == $s) | .id'; }

step "Import and read health" "An admin syncs the default Nausys connection: one catalogue run and a run per company complete. The health shows every scope read, seven supplier yachts with their outcomes (five published or partly published, one waiting for a place review, one in a closed market), six listings of which five are searchable, and warnings for the open review."
sync > "$EVIDENCE/sync.json"
jq -e 'length == 3 and all(.[]; .kind == "FLEET" and .trigger == "MANUAL")' "$EVIDENCE/sync.json" > /dev/null
health > "$EVIDENCE/health.json"
jq -e '.supplierYachts == 7 and .outcomes == {"CLOSED_MARKET": 1, "PARTIAL": 1, "PUBLISHED": 4, "UNRESOLVED_GEOGRAPHY": 1}
  and .searchable == 5 and .openReviews == 1 and (.lastCompleteAt | type) == "string"
  and all(.scopes[]; has("failure") | not) and any(.warnings[]; test("place reviews? (is|are) waiting"))
  and any(.runs[]; .kind == "CATALOGUE" and .outcome == "COMPLETE")' "$EVIDENCE/health.json" > /dev/null
api --as $adm GET "/api/admin/yacht-connections/$connection/records?outcome=PARTIAL" > "$EVIDENCE/partial.json"
jq -e 'length == 1 and .[0].externalKey == "4007" and (.[0].outcomeDetail | contains("USD") and contains("overlapping") and contains("weekday"))
  and (.[0].payload | fromjson | .name == "Stub Patchwork")' "$EVIDENCE/partial.json" > /dev/null
api --as $adm GET "/api/admin/yacht-connections/$connection/records" | jq -e 'all(.[]; .payload | fromjson | has("username") | not)' > /dev/null

step "Search every level" "For 19-26 June 2027 Alimos Marina, Athens and Attica list the four boats of two companies based there; Kos Marina, Kos and the Dodecanese list Stub Kos; Greece lists all five. From July Stub Drift moves to Kos Marina for the summer season."
found "$(place ref 'Alimos Marina')" 2027-06-19 2027-06-26 | tee "$EVIDENCE/alimos.json"
test "$(found "$(place ref 'Alimos Marina')" 2027-06-19 2027-06-26)" = '["Stub Breeze","Stub Drift","Stub Gale","Stub Patchwork"]'
test "$(found "$(place ref Athens)" 2027-06-19 2027-06-26)" = '["Stub Breeze","Stub Drift","Stub Gale","Stub Patchwork"]'
test "$(found "$(place ref Attica)" 2027-06-19 2027-06-26)" = '["Stub Breeze","Stub Drift","Stub Gale","Stub Patchwork"]'
for level in 'Kos Marina' Kos Dodecanese; do test "$(found "$(place ref "$level")" 2027-06-19 2027-06-26)" = '["Stub Kos"]'; done
test "$(found "$(place greece)" 2027-06-19 2027-06-26)" = '["Stub Breeze","Stub Drift","Stub Gale","Stub Kos","Stub Patchwork"]'
test "$(found "$(place ref 'Kos Marina')" 2027-07-03 2027-07-10)" = '["Stub Drift","Stub Kos"]'
test "$(found "$(place ref 'Alimos Marina')" 2027-07-03 2027-07-10)" = '["Stub Breeze","Stub Gale","Stub Patchwork"]'
test "$(db "select count(*) from skp_place where kind = 'DEPARTURE_POINT' and name->>'textEN' in ('Alimos Marina', 'Kos Marina')")" = 2

step "Seasonal terms" "Stub Gale's weekly price sells 19-26 June but not 19-23 June or a Sunday start; Stub Patchwork is blocked 10-16 June where its prices overlap and in August where no weekday is valid, needs three nights from September, and Stub Breeze sells across New Year."
alimos=$(place ref 'Alimos Marina')
test "$(found "$alimos" 2027-06-19 2027-06-23 | jq -c 'index("Stub Gale")')" = null
test "$(found "$alimos" 2027-06-20 2027-06-27 | jq -c 'index("Stub Gale")')" = null
test "$(found "$alimos" 2027-06-11 2027-06-14 | jq -c 'index("Stub Patchwork")')" = null
test "$(found "$alimos" 2027-08-07 2027-08-14 | jq -c 'index("Stub Patchwork")')" = null
test "$(found "$alimos" 2027-09-06 2027-09-08 | jq -c 'index("Stub Patchwork")')" = null
test "$(found "$alimos" 2027-09-06 2027-09-09 | jq -c 'index("Stub Patchwork") != null')" = true
test "$(found "$alimos" 2026-12-29 2027-01-03 | jq -c 'index("Stub Breeze") != null')" = true

step "Repeat without duplicates" "A second sync of the same catalogue leaves the counts of listings, boats, supplier references, places, bases and reviews as they were."
counts() { db "select (select count(*) from skp_yacht where is_current), (select count(*) from skp_vessel), (select count(*) from skp_external_ref where connection_fk = $connection),
  (select count(*) from skp_place), (select count(*) from skp_operator_base), (select count(*) from skp_place_review), (select count(*) from skp_yacht_schedule)"; }
before=$(counts)
sync > /dev/null
echo "before $before after $(counts)" > "$EVIDENCE/repeat.txt"
test "$(counts)" = "$before"

step "Resolve a place once" "The review for the supplier location named Kos lists the Kos destination and Kos Marina as candidates and Stub Bay as affected. Linking it to Alimos Marina or creating it under Athens is refused, outside the supplier's region. Creating Kardamena Marina under Kos applies the local copy without a download: Stub Bay departs from it and shows at Kos, and the review is closed for good."
reviews=$(api --as $adm GET /api/admin/place-reviews)
echo "$reviews" > "$EVIDENCE/reviews.json"
review=$(jq -er '.[] | select(.open and .kind == "LOCATION" and .externalKey == "2004") | .id' <<< "$reviews")
jq -e --argjson id "$review" '.[] | select(.id == $id) | .reason == "AMBIGUOUS" and .region == "Dodecanese" and .country == "GR"
  and .affected == ["Stub Bay (4005)"] and ([.candidates[].name] | index("Kos") != null and index("Kos Marina") != null)' <<< "$reviews" > /dev/null
api --as $adm --expect 400 --json "$(jq -nc --arg r "$alimos" '{action: "LINK", place: $r}')" PUT "/api/admin/place-reviews/$review" > "$EVIDENCE/outside-link.json"
api --as $adm --expect 400 --json "$(jq -nc --arg r "$(place ref Athens)" '{action: "CREATE", parent: $r, name: "Kardamena Marina"}')" PUT "/api/admin/place-reviews/$review" > /dev/null
calls=$(catalogue_calls)
api --as $adm --json "$(jq -nc --arg r "$(place ref Kos)" '{action: "CREATE", parent: $r, name: "Kardamena Marina"}')" PUT "/api/admin/place-reviews/$review" > "$EVIDENCE/created.json"
jq -e '.open == false and .resolution == "Created Kardamena Marina"' "$EVIDENCE/created.json" > /dev/null
echo "catalogue calls before $calls, after $(catalogue_calls)" > "$EVIDENCE/no-download.txt"
test "$(catalogue_calls)" = "$calls"
test "$(found "$(place ref Kos)" 2027-06-19 2027-06-26)" = '["Stub Bay","Stub Kos"]'
test "$(found "$(place ref 'Kardamena Marina')" 2027-06-19 2027-06-26)" = '["Stub Bay"]'
api --as $adm --expect 409 --json '{"action":"EXCLUDE"}' PUT "/api/admin/place-reviews/$review" > /dev/null
sync > /dev/null
health | jq -e '.openReviews == 0 and .outcomes.UNRESOLVED_GEOGRAPHY == null' > /dev/null
test "$(db "select count(*) from skp_place where name->>'textEN' = 'Kardamena Marina'")" = 1

step "Open a market" "Croatia came from the supplier's ISO code with its market closed, so Stub Split is not listed. Opening the market reprocesses the copy without a download: ACI Marina Split appears under Dalmatia, and Stub Split is listed in Croatia once its company's occupancy is read (the run reads it every 5 s)."
croatia=$(db "select id from skp_country where iso = 'HR'")
test "$(db "select market_enabled from skp_country where id = $croatia")" = f
calls=$(catalogue_calls)
api --as $adm --json "$(country_body "$croatia" true)" PUT "/api/admin/countries/$croatia" > /dev/null
test "$(catalogue_calls)" = "$calls"
split_listed() { test "$(found "country:$croatia" 2027-06-19 2027-06-26)" = '["Stub Split"]'; }
wait_for 20 split_listed
test "$(db "select p.name->>'textEN' from skp_place p join skp_place r on r.id = p.parent_fk where p.kind = 'DEPARTURE_POINT' and p.country_fk = $croatia")" = "ACI Marina Split"

step "Failed scopes" "Nausys refuses Stub Fleet's yachts and answers the seasons with a malformed record: the sync keeps their last good copies, Stub Gale stays listed, and the health names both failures. Retrying each scope alone clears it. Stub Adriatic's fleet then comes back empty: the copy is held until the admin accepts the loss and retries, which withdraws Stub Split; the next good read brings it back."
post_stub fail/catalogue/v6/yachts/1002
post_stub malformed/catalogue/v6/seasons
sync > /dev/null
health > "$EVIDENCE/failed-health.json"
jq -e 'any(.warnings[]; startswith("FLEET 1002 failed")) and any(.warnings[]; startswith("CATALOGUE seasons failed") and contains("numeric id"))' "$EVIDENCE/failed-health.json" > /dev/null
test "$(found "$alimos" 2027-06-19 2027-06-26 | jq -c 'index("Stub Gale") != null')" = true
post_stub pass/catalogue/v6/yachts/1002
post_stub pass/catalogue/v6/seasons
api --as $adm POST "/api/admin/yacht-connections/$connection/scopes/$(scope_id FLEET 1002)/retry" > /dev/null
api --as $adm POST "/api/admin/yacht-connections/$connection/scopes/$(scope_id CATALOGUE seasons)/retry" > /dev/null
health | jq -e 'all(.scopes[]; has("failure") | not)' > /dev/null
post_stub empty/catalogue/v6/yachts/1003
sync > /dev/null
health | tee "$EVIDENCE/loss-health.json" | jq -e 'any(.warnings[]; startswith("FLEET 1003 failed") and contains("disappeared"))' > /dev/null
split_listed
api --as $adm POST "/api/admin/yacht-connections/$connection/scopes/$(scope_id FLEET 1003)/accept-loss" | jq -e '.scopes[] | select(.scope == "1003") | .acceptLoss' > /dev/null
api --as $adm POST "/api/admin/yacht-connections/$connection/scopes/$(scope_id FLEET 1003)/retry" > /dev/null
test "$(found "country:$croatia" 2027-06-19 2027-06-26)" = '[]'
post_stub pass/catalogue/v6/yachts/1003
api --as $adm POST "/api/admin/yacht-connections/$connection/scopes/$(scope_id FLEET 1003)/retry" > /dev/null
wait_for 20 split_listed

step "Unnamed yacht" "Nausys lists Stub Gale without a name: the sync names the boat Yacht 4002, and the next sync with its name gives it back."
gale_name() { db "select v.name from skp_vessel v join skp_external_ref r on r.vessel_fk = v.id where r.connection_fk = $connection and r.kind = 'VESSEL' and r.external_key = '4002'"; }
post_stub unnamed/4002
sync > /dev/null
test "$(gale_name)" = "Yacht 4002"
post_stub reset
sync > /dev/null
test "$(gale_name)" = "Stub Gale"

step "One request at a time" "Each Nausys call takes 150 ms. While a sync downloads the catalogue, a customer's overview of Stub Breeze is quoted live and returns before the sync ends, and the stub never sees two calls at once."
account $p-cust user > /dev/null
post_stub delay/150
post_stub concurrency
calls=$(catalogue_calls)
sync_started() { test "$(catalogue_calls)" -gt $((calls + 1)); }
( sync > "$EVIDENCE/slow-sync.json"; date +%s%N > "$EVIDENCE/sync-done" ) &
background=$!
wait_for 10 sync_started
api --as $p-cust GET "/api/bookings/overview?product=$(yacht nausys 4001)&from=2027-06-19&to=2027-06-26&guests=2" | jq -e '.quote.live' > /dev/null
date +%s%N > "$EVIDENCE/quote-done"
wait $background
curl -fsS "$stub/stub/concurrency" | tee "$EVIDENCE/concurrency.json" | jq -e '.max == 1' > /dev/null
test "$(cat "$EVIDENCE/quote-done")" -lt "$(cat "$EVIDENCE/sync-done")"
post_stub delay/0

step "Reprocess" "An admin reprocesses the local copy: the runs are marked REPROCESS and Nausys gets no catalogue call."
calls=$(catalogue_calls)
api --as $adm POST "/api/admin/yacht-connections/$connection/reprocess" | tee "$EVIDENCE/reprocess.json" | jq -e 'length == 3 and all(.[]; .trigger == "REPROCESS")' > /dev/null
test "$(catalogue_calls)" = "$calls"

step "Refuse others" "A business account and an anonymous caller get 403 for health, records, reprocessing and place reviews."
for route in "GET /api/admin/yacht-connections/$connection/health" "GET /api/admin/yacht-connections/$connection/records" "POST /api/admin/yacht-connections/$connection/reprocess" "GET /api/admin/place-reviews"; do
  api --as $biz --expect 403 $route > /dev/null
  api --expect 403 $route > /dev/null
done
api --as $biz --expect 403 --json '{"action":"EXCLUDE"}' PUT "/api/admin/place-reviews/$review" > /dev/null
