# Skippit reads the reservations charter companies have at Nausys, so a yacht taken there is not offered or booked here.
# touches: src/main/java/com/skippit/nausys/NausysFacade.java src/main/java/com/skippit/nausys/NausysClient.java src/main/java/com/skippit/nausys/ReservationSyncService.java src/main/java/com/skippit/nausys/NausysReservationScheduler.java src/main/java/com/skippit/yacht/YachtOffers.java src/main/java/com/skippit/yacht/VesselOccupancy.java src/main/java/com/skippit/yacht/VesselOccupancyRepository.java src/main/java/com/skippit/provider/ProviderConnectionService.java src/main/java/com/skippit/yacht/YachtService.java src/main/resources/db/migration/V29__yacht_listings_and_providers.sql local-stack/stubs/nausys/server.py
# covers: POST /api/admin/nausys/sync/{type}, GET /api/admin/nausys/sync, GET /api/search/yachts, GET /api/admin/yacht-connections, job NausysReservationScheduler.sync
# expects: the scheduler reads the reservations on its own (NausysReservationScheduler.java: sync) -> Read on its own
# expects: a yacht reserved at Nausys is not found, offered or booked on those days, and its check-out day is free (ReservationSyncService.java: replaceReservations; YachtOffers.java: eligible, freeDays) -> Taken at Nausys
# expects: an option and a service period at Nausys take the yacht too (NausysFacade.java: fetchOccupancy; ReservationSyncService.java: findSeasons) -> Read by hand
# expects: an admin reads the reservations by hand and sees when they were last read (NausysFacade.java: syncReservations; NausysSyncService.java: getLastSync) -> Read by hand
# expects: when Nausys refuses one company, a read answers 502, keeps that company's days taken and still reads the other companies' days (NausysFacade.java: syncReservations) -> One company refused
# expects: a failed read marks its connection, the admin's connection list shows the failure, and no yacht booked through that connection is offered until a read succeeds (ProviderConnectionService.java: recordFailure, recordSuccess; YachtOffers.java: sellable; AdminConnectionResponse.java: from) -> One company refused, Freed at Nausys
# expects: days freed at Nausys are free here after the next read (ReservationSyncService.java: replaceReservations) -> Freed at Nausys
# expects: a reservation that starts and ends on the same day is skipped: the read succeeds and the yacht stays on sale (ReservationSyncService.java: replaceReservations) -> Same-day reservation
# shares: nausys-data: the stub's reservations and switches, and the days of its yachts

p=verify-nausys-taken
adm=$p-adm cust=$p-cust
stub="http://localhost:$NAUSYS_STUB_PORT"
post_stub() { curl -fsS -X POST "$stub/stub/$1" --data "${2:-}" > /dev/null; }
read_reservations() { api --as $adm "$@" POST /api/admin/nausys/sync/reservations; }

cleanup() {
  post_stub reset || true
  read_reservations > /dev/null || true
}

account $adm admin > /dev/null
account $cust user > /dev/null
breeze=$(yacht nausys 4001)
gale=$(yacht nausys 4002)
connection=$(yacht nausys-connection)
test -n "$breeze" && test -n "$gale"
cleanup
finds() { api GET "/api/search/yachts?size=100&from=$2&to=$3" | jq -e --argjson id "$1" 'any(.content[]; .id == $id)' > /dev/null; }
free_days() { api GET "/api/availability?product=$1" | jq -r '.[]' | grep -c "^2027-06-$2\$" || true; }
is_taken() { ! finds "$@"; }
book() { jq -nc --argjson p "$breeze" --arg f "$1" --arg t "$2" --arg q "$3" '{product: $p, from: $f, to: $t, guests: 2, quote: $q}'; }
failure() { api --as $adm GET /api/admin/yacht-connections | jq -c --argjson id "$connection" '.[] | select(.id == $id) | .failure'; }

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
api GET "/api/search/yachts?size=100&from=2027-06-07&to=2027-06-09" > "$EVIDENCE/search.json"
db "select vessel_fk, connection_fk, date_from::date, date_to::date from skp_vessel_occupancy" > "$EVIDENCE/rows.txt"

step "Read by hand" "Nausys holds an option and a service period on Stub Gale, which sails Saturday to Saturday; an admin reads the reservations, both take the yacht's weeks, its free week stays offered, and the last read is now. A customer may not read them."
post_stub reserve '{"yachtId": 4002, "from": "12.06.2027", "to": "14.06.2027", "type": "OPTION"}'
post_stub reserve '{"yachtId": 4002, "from": "20.06.2027", "to": "22.06.2027", "type": "SERVICE"}'
res=$(read_reservations)
is_taken "$gale" 2027-06-12 2027-06-19
is_taken "$gale" 2027-06-19 2027-06-26
finds "$gale" 2027-06-05 2027-06-12
api --as $adm GET /api/admin/nausys/sync | tee "$EVIDENCE/last-sync.json" | jq -e --arg t "$(jq -r .insertedAt <<< "$res")" '.reservations >= $t' > /dev/null
api --as $cust --expect 403 POST /api/admin/nausys/sync/reservations > /dev/null

step "One company refused" "Nausys refuses Stub Charter's reservations while Stub Fleet's yacht is taken on new days: a read answers 502, both companies' days are kept and read, the connection shows the failure, and its yachts leave the search even on free days."
post_stub fail/yachtReservation/v6/occupancy/1001
post_stub reserve '{"yachtId": 4002, "from": "07.06.2027", "to": "09.06.2027"}'
read_reservations --expect 502 > "$EVIDENCE/one-refused.json"
test "$(db "select count(*) from skp_vessel_occupancy o join skp_yacht y on y.vessel_fk = o.vessel_fk where y.id = $breeze and o.date_from = '2027-06-07'")" = 1
test "$(db "select count(*) from skp_vessel_occupancy o join skp_yacht y on y.vessel_fk = o.vessel_fk where y.id = $gale and o.date_from = '2027-06-07'")" = 1
failure | tee "$EVIDENCE/connection-failure.json" | grep -q "1001"
is_taken "$breeze" 2027-06-12 2027-06-14
is_taken "$gale" 2027-06-05 2027-06-12

step "Freed at Nausys" "The charter companies free their yachts; after a read every day is free again."
post_stub reset
read_reservations > /dev/null
test "$(failure)" = "null"
finds "$breeze" 2027-06-05 2027-06-12
finds "$gale" 2027-06-12 2027-06-19

step "Same-day reservation" "Nausys reports a reservation of Stub Breeze that starts and ends on 15 June: the read succeeds, the connection shows no failure, and the yacht is still found for 14-16 June."
post_stub reset
post_stub reserve '{"yachtId": 4001, "from": "15.06.2027", "to": "15.06.2027"}'
read_reservations > /dev/null
test "$(failure)" = null
finds "$breeze" 2027-06-14 2027-06-16
