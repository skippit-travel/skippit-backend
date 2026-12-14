# Skippit reads the reservations charter companies have at Nausys every hour, per company and year, so a yacht taken there is not offered or booked here, and a yacht whose reservations could not be read leaves dated search until a live check.
# touches: src/main/java/com/skippit/nausys/NausysOccupancy.java src/main/java/com/skippit/nausys/NausysOccupancyStore.java src/main/java/com/skippit/nausys/NausysSchedules.java src/main/java/com/skippit/nausys/NausysClient.java src/main/java/com/skippit/provider/AvailabilityFreshness.java src/main/java/com/skippit/provider/ConnectionHealthService.java src/main/java/com/skippit/provider/ProviderConnectionService.java src/main/java/com/skippit/yacht/YachtOffers.java src/main/java/com/skippit/yacht/VesselOccupancy.java src/main/java/com/skippit/yacht/VesselOccupancyRepository.java src/main/resources/db/migration/V30__supplier_catalogue_and_operations.sql local-stack/stubs/nausys/server.py
# covers: POST /api/admin/yacht-connections/{connectionId}/occupancy, GET /api/search/yachts, GET /api/product/yachts/{id}/calendar, GET /api/bookings/overview, job NausysSchedules.occupancy
# expects: the scheduler reads the reservations on its own (NausysSchedules.java: refresh; NausysOccupancy.java: refresh) -> Read on its own
# expects: a yacht reserved at Nausys is not found, offered or booked on those days, and its check-out day is free (NausysOccupancyStore.java: replace; YachtOffers.java: eligible, freeDays, calendar) -> Taken at Nausys
# expects: an option and a service period at Nausys take the yacht too, and an option past its deadline does not (NausysOccupancy.java: parse; YachtOffers.java: blocking; AdminYachtConnectionsRest.java: refreshOccupancy) -> Read by hand
# expects: each company's reservations are read for years with priced nights, and one crossing New Year takes the yacht in both years (NausysOccupancy.java: relevantScopes, refreshScope) -> Across New Year
# expects: when Nausys refuses one company, the other companies are still read, the health names the failed year, and only dates in the affected years leave search once their reservations are older than two missed reads, while a live overview still quotes them (NausysOccupancy.java: coverage; AvailabilityFreshness.java: staleVessels; YachtOffers.java: find, searchable; ConnectionHealthService.java: health) -> One company refused
# expects: days freed at Nausys are free here after the next read, a full read records the connection's calendar read, and a failed one clears it and shows the failure on the connection until a full read (NausysOccupancyStore.java: replace, recordRead) -> Freed at Nausys
# expects: a reservation that starts and ends on the same day is skipped (NausysOccupancyStore.java: replace) -> Same-day reservation
# shares: nausys-data: the stub's reservations and switches, and the days of its yachts

p=verify-nausys-taken
adm=$p-adm cust=$p-cust
stub="http://localhost:$NAUSYS_STUB_PORT"
post_stub() { curl -fsS -X POST "$stub/stub/$1" --data "${2:-}" > /dev/null; }
connection=$(yacht nausys-connection)
read_reservations() { api --as $adm "$@" POST "/api/admin/yacht-connections/$connection/occupancy"; }

cleanup() {
  post_stub reset || true
  read_reservations > /dev/null || true
}

account $adm admin > /dev/null
account $cust user > /dev/null
breeze=$(yacht nausys 4001)
gale=$(yacht nausys 4002)
test -n "$breeze" && test -n "$gale"
cleanup
finds() { api GET "/api/search/yachts?size=100&from=$2&to=$3" | jq -e --argjson id "$1" 'any(.content[]; .id == $id)' > /dev/null; }
free_days() { api GET "/api/product/yachts/$1/calendar?departure=$(place ref "Alimos Marina")" | jq -r '.arrivals[]' | grep -c "^2027-06-$2\$" || true; }
is_taken() { ! finds "$@"; }
book() { jq -nc --argjson p "$breeze" --arg f "$1" --arg t "$2" --arg q "$3" '{product: $p, from: $f, to: $t, guests: 2, quote: $q}'; }
rows_of() { db "select count(*) from skp_vessel_occupancy o join skp_yacht y on y.vessel_fk = o.vessel_fk where y.id = $1 and o.date_from = '$2'"; }

step "Read on its own" "A charter company takes Stub Breeze at Nausys for 7-10 June 2027; without any call the scheduler reads it and the search stops listing the yacht."
finds "$breeze" 2027-06-07 2027-06-09
early_quote=$(yacht quote $cust "$breeze" 2027-06-08 2027-06-12 2)
post_stub reserve '{"yachtId": 4001, "from": "07.06.2027", "to": "10.06.2027"}'
wait_for 30 is_taken "$breeze" 2027-06-07 2027-06-09

step "Taken at Nausys" "On those days Stub Breeze is not in its calendar, has no price, and a request for them is refused, even with a quote taken before; its check-out day, 10 June, and another yacht are free."
test "$(free_days "$breeze" 06)$(free_days "$breeze" 07)$(free_days "$breeze" 09)$(free_days "$breeze" 10)" = 1001
is_taken "$breeze" 2027-06-09 2027-06-11
finds "$breeze" 2027-06-10 2027-06-12
finds "$gale" 2027-06-05 2027-06-12
api --as $cust --expect 404 GET "/api/bookings/overview?product=$breeze&from=2027-06-08&to=2027-06-12&guests=2" > /dev/null
api --as $cust --expect 404 --json "$(book 2027-06-08 2027-06-12 "$early_quote")" POST /api/bookings > "$EVIDENCE/refused.json"
db "select vessel_fk, scope, kind, date_from::date, date_to::date from skp_vessel_occupancy" > "$EVIDENCE/rows.txt"

step "Read by hand" "Nausys holds an option and a service period on Stub Gale, which sails Saturday to Saturday, and an option on Stub Breeze whose deadline passed; an admin reads the reservations: Stub Gale's two weeks are taken, its free week stays offered, Stub Breeze stays offered, and the health shows the read. A customer may not read them."
post_stub reserve '{"yachtId": 4002, "from": "12.06.2027", "to": "14.06.2027", "type": "OPTION"}'
post_stub reserve '{"yachtId": 4002, "from": "20.06.2027", "to": "22.06.2027", "type": "SERVICE"}'
post_stub reserve '{"yachtId": 4001, "from": "14.06.2027", "to": "16.06.2027", "type": "OPTION", "optionTill": "01.12.2026 12:00:00"}'
read_reservations > "$EVIDENCE/read-health.json"
jq -e 'any(.scopes[]; .kind == "OCCUPANCY" and .scope == "1002/2027" and (.lastSuccessAt | type) == "string")' "$EVIDENCE/read-health.json" > /dev/null
is_taken "$gale" 2027-06-12 2027-06-19
is_taken "$gale" 2027-06-19 2027-06-26
finds "$gale" 2027-06-05 2027-06-12
finds "$breeze" 2027-06-14 2027-06-16
api --as $cust --expect 403 POST "/api/admin/yacht-connections/$connection/occupancy" > /dev/null

step "Across New Year" "Stub Breeze is reserved 28 December 2026 to 4 January 2027: the reads of 2026 and 2027 both hold it, and it is not offered on either side of New Year."
post_stub reserve '{"yachtId": 4001, "from": "28.12.2026", "to": "04.01.2027"}'
read_reservations > /dev/null
db "select scope, date_from::date, date_to::date from skp_vessel_occupancy where date_from = '2026-12-28'" | tee "$EVIDENCE/new-year.txt"
test "$(db "select string_agg(scope, ',' order by scope) from skp_vessel_occupancy where date_from = '2026-12-28'")" = "1001/2026,1001/2027"
is_taken "$breeze" 2026-12-29 2026-12-31
is_taken "$breeze" 2027-01-01 2027-01-03
finds "$breeze" 2027-01-04 2027-01-06

step "One company refused" "Nausys refuses Stub Charter's reservations while Stub Fleet's yacht is taken on new days: the read still stores Stub Fleet's days, the health names Stub Charter's failed years, and once its last good read is older than the run's 20 s limit Stub Charter's yachts leave dated search on free days, while a live overview still quotes them and undated search still lists them."
post_stub fail/yachtReservation/v6/occupancy/1001
post_stub reserve '{"yachtId": 4002, "from": "03.07.2027", "to": "10.07.2027"}'
read_reservations > "$EVIDENCE/one-refused.json"
jq -e 'any(.warnings[]; startswith("OCCUPANCY 1001/2027 failed")) and (any(.warnings[]; startswith("OCCUPANCY 1002")) | not)' "$EVIDENCE/one-refused.json" > /dev/null
test "$(rows_of "$gale" 2027-07-03)" = 1
test "$(rows_of "$breeze" 2027-06-07)" = 1
stale() { is_taken "$breeze" 2027-06-19 2027-06-26; }
wait_for 40 stale # slow: the last good read must age past the run's 20 s stale limit while the 5 s reads keep failing
api --as $adm GET "/api/admin/yacht-connections/$connection/health" | tee "$EVIDENCE/stale-health.json" | jq -e '.staleListings > 0 and any(.warnings[]; contains("searchable listings until availability refreshes"))' > /dev/null
api --as $cust GET "/api/bookings/overview?product=$breeze&from=2027-06-19&to=2027-06-26&guests=2" | jq -e '.quote.live' > /dev/null
api GET "/api/search/yachts?size=100" | jq -e --argjson id "$breeze" 'any(.content[]; .id == $id)' > /dev/null
finds "$gale" 2027-06-05 2027-06-12

step "Freed at Nausys" "While Stub Charter's reads fail the connection records no complete calendar read; Nausys reads again and the charter companies free their yachts; after a read every day is free again and the connection records its calendar read."
read_at() { db "select coalesce(read_at::text, 'none') from skp_provider_connection where id = $connection"; }
test "$(read_at)" = none
connection_failure() { api --as $adm GET /api/admin/yacht-connections | jq -c --argjson id "$connection" '.[] | select(.id == $id) | .failure'; }
connection_failure | tee "$EVIDENCE/connection-failure.txt" | grep -q '^"'
post_stub reset
read_reservations > /dev/null
test "$(read_at)" != none
test "$(connection_failure)" = null
finds "$breeze" 2027-06-05 2027-06-12
finds "$gale" 2027-06-12 2027-06-19

step "Same-day reservation" "Nausys reports a reservation of Stub Breeze that starts and ends on 15 June: the read succeeds and the yacht is still found for 14-16 June."
post_stub reserve '{"yachtId": 4001, "from": "15.06.2027", "to": "15.06.2027"}'
read_reservations | jq -e 'all(.scopes[]; has("failure") | not)' > /dev/null
finds "$breeze" 2027-06-14 2027-06-16
