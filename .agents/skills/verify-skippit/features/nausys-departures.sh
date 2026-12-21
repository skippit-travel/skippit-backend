# A customer finds an imported yacht in its local destination and books a skipper covering its port.
# touches: src/main/java/com/skippit/provider/SupplierGeography.java local-stack/stubs/nausys/server.py src/main/java/com/skippit/location/PlaceTree.java src/main/java/com/skippit/booking/BookingService.java src/main/java/com/skippit/skipper/SkipperService.java src/main/resources/db/migration/V34__nausys_departure_destinations.sql
# covers: GET /api/places/{ref}, GET /api/search/yachts, GET /api/product/yachts/{id}/skippers, GET /api/bookings/overview, POST /api/bookings/trips
# expects: a qualified port in a combined supplier region belongs to the named destination and stays distinct from a sibling marina (SupplierGeography.java: point, departureParent) -> Find the port
# expects: a skipper covering the destination or region can sail from the port, but a sibling marina alone does not qualify (SkipperService.java: findForYachtTrip) -> Choose a skipper
# expects: both bookings keep the imported departure point (BookingService.java: createTrip) -> Book the trip
# shares: marketplace: Stub Patchwork's November schedule

p=verify-nausys-dep-$$
customer=$p-guest
boat=$(yacht nausys 4007)
port=$(place ref 'Lavrion, main port')
from=2027-11-06 to=2027-11-13
lavrio="" attica="" olympic=""
cleanup() {
  if [[ -n "$lavrio" ]]; then
    conversations=$(db "select conversation_fk from skp_booking where product_fk = $lavrio and conversation_fk is not null")
    db "delete from skp_booking where user_fk in (select id from skp_user where email = '$customer@example.test')" > /dev/null
    for id in $conversations; do conversation --delete "$id"; done
  fi
  for id in $lavrio $attica $olympic; do search-product --delete "$id"; done
}

step "Find the port" "Stub Patchwork departs from Lavrion's main port in November and appears under Lavrio and Attica, separately from Olympic Marina."
api GET "/api/places/$port" | tee "$EVIDENCE/port.json" | jq -e '.ancestors == ["Lavrio","Attica","Greece"]' > /dev/null
search() { api GET "/api/search/yachts?size=100&place=$(place ref "$1")&from=$from&to=$to" | jq -c '[.content[].name]'; }
for area in 'Lavrion, main port' Lavrio Attica; do search "$area" | jq -e 'index("Stub Patchwork") != null' > /dev/null; done
search 'Olympic Marina' | jq -e 'index("Stub Patchwork") == null' > /dev/null

step "Choose a skipper" "The yacht offers the Lavrio and Attica skippers and leaves out the one who sails only from Olympic Marina."
account "$customer" user > /dev/null
crew() { search-product skipper "$p-$1" --types SKIPPER --region "$2" --days "$from..$to:100"; }
lavrio=$(crew town Lavrio)
attica=$(crew area Attica)
olympic=$(crew dock 'Olympic Marina')
api --as "$customer" GET "/api/product/yachts/$boat/skippers?departure=$port&from=$from&to=$to&guests=4&size=100" > "$EVIDENCE/skippers.json"
jq -e --argjson l "$lavrio" --argjson a "$attica" --argjson o "$olympic" '[.content[].id] | index($l) != null and index($a) != null and index($o) == null' "$EVIDENCE/skippers.json" > /dev/null

step "Book the trip" "The customer gets a quote with the Lavrio skipper and both bookings depart from the main port."
quote=$(yacht quote "$customer" "$boat" "$from" "$to" 4 "$lavrio")
body=$(jq -nc --argjson y "$boat" --argjson s "$lavrio" --arg f "$from" --arg t "$to" --arg q "$quote" '{yacht:$y, skipper:$s, from:$f, to:$t, guests:4, quote:$q}')
api --as "$customer" --expect 201 --json "$body" POST /api/bookings/trips > "$EVIDENCE/trip.json"
ids=$(jq -r '"\(.yachtBookingId),\(.skipperBookingId)"' "$EVIDENCE/trip.json")
test "$(db "select count(*) from skp_booking where id in ($ids) and departure_fk = ${port#place:}")" = 2
