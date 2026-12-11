# Skippit reads the reservations charter companies have at Nausys, so a yacht taken there is not offered or booked here.
# touches: src/main/java/com/skippit/nausys/NausysFacade.java src/main/java/com/skippit/nausys/NausysClient.java src/main/java/com/skippit/nausys/ReservationSyncService.java src/main/java/com/skippit/nausys/NausysReservationScheduler.java src/main/java/com/skippit/availability/AvailabilityDateSpecification.java src/main/java/com/skippit/availability/ExternalReservationPredicates.java src/main/java/com/skippit/availability/ExternalReservationRepository.java src/main/java/com/skippit/search/SearchProductSpecs.java src/main/java/com/skippit/yacht/YachtService.java src/main/resources/db/migration/V21__nausys_reservations.sql local-stack/stubs/nausys/server.py
# covers: POST /api/admin/nausys/sync/{type}, GET /api/admin/nausys/sync, GET /api/search/yachts, job NausysReservationScheduler.sync
# expects: the scheduler reads the reservations on its own (NausysReservationScheduler.java: sync) -> Read on its own
# expects: a yacht reserved at Nausys is not found, offered or booked on those days, and its check-out day is free (ReservationSyncService.java: replaceReservations; ExternalReservationPredicates.java: isNotReservedOn; AvailabilityDateSpecification.java: isNotReserved) -> Taken at Nausys
# expects: an option and a service period at Nausys take the yacht too (NausysFacade.java: fetchOccupancy) -> Read by hand
# expects: an admin reads the reservations by hand and sees when they were last read (NausysFacade.java: syncReservations; NausysSyncService.java: getLastSync) -> Read by hand
# expects: when Nausys refuses one company, a read answers 502 and keeps that company's days taken, and the other companies' days are still read (NausysFacade.java: syncReservations) -> One company refused
# expects: days freed at Nausys are free here after the next read (ReservationSyncService.java: replaceReservations) -> Freed at Nausys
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
breeze=$(db "select id from skp_product where external_source = 'NAUSYS' and external_source_id = '4001'")
gale=$(db "select id from skp_product where external_source = 'NAUSYS' and external_source_id = '4002'")
test -n "$breeze" && test -n "$gale"
cleanup
finds() { api GET "/api/search/yachts?size=100&from=$2&to=$3" | jq -e --argjson id "$1" 'any(.content[]; .id == $id)' > /dev/null; }
free_days() { api GET "/api/availability?product=$1" | jq -r '.[]' | grep -c "^2027-06-$2\$" || true; }
is_taken() { ! finds "$@"; }
book() { jq -nc --argjson p "$breeze" --arg f "$1" --arg t "$2" '{product: $p, from: $f, to: $t, guests: 2}'; }

step "Read on its own" "A charter company takes Stub Breeze at Nausys for 7-10 June 2027; without any call the scheduler reads it and the search stops listing the yacht."
finds "$breeze" 2027-06-07 2027-06-09
post_stub reserve '{"yachtId": 4001, "from": "07.06.2027", "to": "10.06.2027"}'
wait_for 30 is_taken "$breeze" 2027-06-07 2027-06-09

step "Taken at Nausys" "On those days Stub Breeze is not in its calendar, has no price, and a request for them is refused; its check-out day, 10 June, and another yacht are free."
test "$(free_days "$breeze" 06)$(free_days "$breeze" 07)$(free_days "$breeze" 09)$(free_days "$breeze" 10)" = 1001
is_taken "$breeze" 2027-06-09 2027-06-11
finds "$breeze" 2027-06-10 2027-06-12
finds "$gale" 2027-06-07 2027-06-09
api --as $cust --expect 404 GET "/api/bookings/overview?product=$breeze&from=2027-06-08&to=2027-06-12&guests=2" > /dev/null
api --as $cust --expect 404 --json "$(book 2027-06-08 2027-06-12)" POST /api/bookings > "$EVIDENCE/refused.json"
api GET "/api/search/yachts?size=100&from=2027-06-07&to=2027-06-09" > "$EVIDENCE/search.json"
db "select product_fk, date_from, date_to from skp_external_reservation" > "$EVIDENCE/rows.txt"

step "Read by hand" "Nausys holds an option and a service period on Stub Gale; an admin reads the reservations, both take the yacht, and the last read is now. A customer may not read them."
post_stub reserve '{"yachtId": 4002, "from": "12.06.2027", "to": "14.06.2027", "type": "OPTION"}'
post_stub reserve '{"yachtId": 4002, "from": "16.06.2027", "to": "18.06.2027", "type": "SERVICE"}'
res=$(read_reservations)
is_taken "$gale" 2027-06-12 2027-06-13
is_taken "$gale" 2027-06-16 2027-06-17
finds "$gale" 2027-06-14 2027-06-16
api --as $adm GET /api/admin/nausys/sync | tee "$EVIDENCE/last-sync.json" | jq -e --arg t "$(jq -r .insertedAt <<< "$res")" '.reservations >= $t' > /dev/null
api --as $cust --expect 403 POST /api/admin/nausys/sync/reservations > /dev/null

step "One company refused" "Nausys refuses Stub Charter's reservations while Stub Fleet's yacht is taken on new days: a read answers 502, Stub Breeze stays taken, and Stub Gale is taken on the new days."
post_stub fail/yachtReservation/v6/occupancy/1001
post_stub reserve '{"yachtId": 4002, "from": "20.06.2027", "to": "22.06.2027"}'
read_reservations --expect 502 > "$EVIDENCE/one-refused.json"
is_taken "$breeze" 2027-06-07 2027-06-09
is_taken "$gale" 2027-06-20 2027-06-22

step "Freed at Nausys" "The charter companies free their yachts; after a read every day is free again."
post_stub reset
read_reservations > /dev/null
finds "$breeze" 2027-06-05 2027-06-12
finds "$gale" 2027-06-12 2027-06-22
