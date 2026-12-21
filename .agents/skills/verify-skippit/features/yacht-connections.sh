# Skippit imports yachts from several connections: the same key in two connections stays two boats, a repeated import updates the one listing, a look-alike waits for an admin, and an admin links a second source to a boat without a second listing.
# touches: src/main/java/com/skippit/provider/YachtImporter.java src/main/java/com/skippit/provider/TransformLocalYacht.java src/main/java/com/skippit/yacht/VesselOccupancyRepository.java src/main/java/com/skippit/provider/ProviderConnectionService.java src/main/java/com/skippit/provider/ExternalRef.java src/main/java/com/skippit/provider/ExternalRefRepository.java src/main/java/com/skippit/yacht/YachtListingService.java src/main/java/com/skippit/yacht/AdminYachtsRest.java src/main/java/com/skippit/yacht/AdminYachtResponse.java src/main/java/com/skippit/yacht/Yacht.java src/main/resources/db/migration/V29__yacht_listings_and_providers.sql
# covers: GET /api/admin/yacht-connections, PUT /api/admin/yacht-connections/{connectionId}, DELETE /api/admin/yacht-connections/{connectionId}, POST /api/admin/yacht-connections/{connectionId}/imports, GET /api/admin/yachts, PUT /api/admin/yachts/{yachtId}, POST /api/admin/yachts/{yachtId}/references
# expects: a yacht is known by its connection, scope and key together, so the same key from two connections, or from two scopes of one connection, names two boats (AdminYachtConnectionsRest.java: importYachts; YachtImporter.java: apply; AdminYachtsRest.java: get, link; YachtListingService.java: link; V29__yacht_listings_and_providers.sql: skp_external_ref) -> Same key in two connections
# expects: importing a yacht again updates its one listing from the sources it is selected for (YachtImporter.java: apply, update) -> Import again
# expects: an owner-managed import that lists an equipment twice, prices in another currency than EUR, has a rate ending before it starts or more minimum than maximum days answers 400 (TransformLocalYacht.java: toSupplied) -> Import again
# expects: a new yacht with another boat's name and model is held as a suspected duplicate, kept out of sale, and never merged by itself (YachtImporter.java: create; Yacht.java: isSellable) -> Hold a look-alike
# expects: a held yacht is a draft also from a continuous import, and an edit that does not publish it keeps it held (YachtImporter.java: create; YachtListingService.java: update) -> Hold a look-alike
# expects: an admin links the look-alike's reference to the boat, which absorbs the held listing, and the second connection then supplies only what it is selected for; a reference of a published boat is refused (AdminYachtsRest.java: link, put; YachtListingService.java: link, absorb, update) -> Link a second source
# expects: the days the absorbed boat was blocked move to the boat that absorbs it (YachtListingService.java: absorb; VesselOccupancyRepository.java: moveToVessel) -> Link a second source
# expects: only the booking source lifts the pause of a yacht it left out; another source listing it changes nothing (YachtImporter.java: update, withdrawMissing) -> Link a second source
# expects: an admin's owner, capacity, charter type and suspension survive the next import, which leaves the terms version alone, and a Skippit-managed listing has no owner (YachtListingService.java: update; ProviderConnectionService.java: owner; YachtImporter.java: update; TransformLocalYacht.java: toSupplied) -> Local edits stay
# expects: a continuous import pauses the yachts it no longer lists, and lifts the pause when it lists them again (YachtImporter.java: withdrawMissing, update) -> Turn connections off
# expects: an admin lists the connections with their switches; a connection that may no longer sync refuses a continuous import but takes a one-off one, a connection keeps its provider, and a disabled connection stops selling the yachts it books (AdminYachtConnectionsRest.java: get, put, delete; ProviderConnectionService.java: update, disable, importYachts; ProviderConnection.java: usableForBooking) -> Turn connections off
# expects: an admin still edits a listing whose unchanged source was disabled (YachtListingService.java: update, source) -> Turn connections off
# expects: the database refuses a second current listing of one boat (V29__yacht_listings_and_providers.sql: skp_yacht_current_vessel_key) -> One listing per boat
# shares: marketplace: a reference of the default Nausys connection in company 1002

p=verify-yacht-connections-$$
adm=$p-adm own=$p-own
conn_a="" conn_b="" conn_c=""

cleanup() {
  local listings
  listings=$(yacht named "$p %" | tr '\n' ' ')
  [[ -z "$listings" ]] || search-product --delete $listings || true
  [[ -z "$conn_a" ]] || yacht forget "$conn_a" || true
  [[ -z "$conn_b" ]] || yacht forget "$conn_b" || true
  [[ -z "$conn_c" ]] || yacht forget "$conn_c" || true
}

account $adm admin > /dev/null
owner_id=$(account $own business)
marina=$(place ref "Alimos Marina")
nausys=$(yacht nausys-connection)
supplied() { jq -nc --arg k "$1" --arg n "$p $2" --arg m "$marina" --argjson c "$3" --arg photo "$4" \
  '{key: $k, name: $n, model: 1, cabins: $c, maxPersons: 6, photos: [$photo], departure: $m, rates: [{from: "2027-08-01", to: "2027-08-31", amount: 10000, currency: "EUR"}]}'; }
import() { api --as $adm --json "$(jq -nc --arg mode "$2" --arg mgr "$3" --argjson o "$4" --argjson y "[$5]" '{mode: $mode, manager: $mgr, owner: $o, yachts: $y}')" POST /api/admin/yacht-connections/$1/imports; }
listing() { api --as $adm GET /api/admin/yachts | jq --argjson id "$1" '.[] | select(.id == $id)'; }
edit() { api --as $adm --json "$(listing "$1" | jq -c "{status, manager, owner, charterType, maxPersons, specsSource, presentationSource, bookingSource} | $2")" PUT /api/admin/yachts/$1; }

step "Same key in two connections" "Connection A imports Alpha and connection B imports Beta, both under the key k1: two boats, each with its own listing and reference. Beta also gets a Nausys reference 4001 in company 1002, which is not Stub Breeze's 4001 in company 1001."
conn_a=$(yacht connection $adm LOCAL "$p-a")
conn_b=$(yacht connection $adm LOCAL "$p-b" "$owner_id")
import $conn_a SYNC SKIPPIT null "$(supplied k1 Alpha 3 https://images.example.test/a/alpha.jpg)" > "$EVIDENCE/import-a.json"
import $conn_b SYNC OWNER "$owner_id" "$(supplied k1 Beta 4 https://images.example.test/b/beta.jpg)" > "$EVIDENCE/import-b.json"
jq -e '.[0].created == 1' "$EVIDENCE/import-a.json" "$EVIDENCE/import-b.json" > /dev/null
alpha=$(yacht named "$p Alpha") beta=$(yacht named "$p Beta")
listing "$beta" | jq -e --argjson b "$conn_b" '.references == [{id: .references[0].id, connection: $b, scope: "", key: "k1"}]' > /dev/null
listing "$alpha" > "$EVIDENCE/alpha.json"
jq -e --argjson a "$conn_a" --argjson b "$beta" '.references == [{id: .references[0].id, connection: $a, scope: "", key: "k1"}] and .id != $b' "$EVIDENCE/alpha.json" > /dev/null
test "$(db "select count(distinct vessel_fk) from skp_yacht where id in ($alpha, $beta)")" = 2
api --as $adm --json "$(jq -nc --argjson c "$nausys" '{connection: $c, scope: "1002", key: "4001"}')" POST /api/admin/yachts/$beta/references > /dev/null
db "select r.scope || ':' || coalesce(y.id::text, '-') from skp_external_ref r left join skp_yacht y on y.vessel_fk = r.vessel_fk and y.is_current
  where r.connection_fk = $nausys and r.kind = 'VESSEL' and r.external_key = '4001' order by r.scope" > "$EVIDENCE/nausys-4001.txt"
test "$(paste -sd' ' "$EVIDENCE/nausys-4001.txt")" = "1001:$(yacht nausys 4001) 1002:$beta"

step "Import again" "Connection A imports Alpha again with five cabins: the run updates one yacht and creates none, the boat has the new cabins and still one listing. An import listing an equipment twice, priced in dollars, with a rate ending before it starts or with more minimum than maximum days answers 400."
import $conn_a SYNC SKIPPIT null "$(supplied k1 Alpha 5 https://images.example.test/a/alpha.jpg)" | tee "$EVIDENCE/reimport-a.json" | jq -e '.[0].created == 0 and .[0].updated == 1' > /dev/null
test "$(db "select v.cabins || ':' || (select count(*) from skp_yacht y2 where y2.vessel_fk = v.id) from skp_vessel v join skp_yacht y on y.vessel_fk = v.id where y.id = $alpha")" = "5:1"
equipment=$(db "select id from ycht_equipment order by id limit 1")
api --as $adm --expect 400 --json "$(jq -nc --argjson y "$(supplied k1 Alpha 5 https://images.example.test/a/alpha.jpg | jq -c --argjson e "$equipment" '.equipment = [{id: $e, quantity: 1}, {id: $e, quantity: 2}]')" '{mode: "SYNC", manager: "SKIPPIT", yachts: [$y]}')" \
  POST /api/admin/yacht-connections/$conn_a/imports > "$EVIDENCE/equipment-twice.json"
api --as $adm --expect 400 --json "$(jq -nc --argjson y "$(supplied k1 Alpha 5 https://images.example.test/a/alpha.jpg | jq -c '.rates[0].currency = "USD"')" '{mode: "SYNC", manager: "SKIPPIT", yachts: [$y]}')" \
  POST /api/admin/yacht-connections/$conn_a/imports > "$EVIDENCE/dollars.json"
for change in '.rates[0].from = "2027-09-01"' '.minDays = 8 | .maxDays = 7'; do
  api --as $adm --expect 400 --json "$(jq -nc --argjson y "$(supplied k1 Alpha 5 https://images.example.test/a/alpha.jpg | jq -c "$change")" '{mode: "SYNC", manager: "SKIPPIT", yachts: [$y]}')" \
    POST /api/admin/yacht-connections/$conn_a/imports | jq -r .message >> "$EVIDENCE/invalid-imports.txt"
done

step "Hold a look-alike" "Connection B imports a yacht under k2 with Alpha's name and model, once: it becomes a held draft that is not for sale, and Alpha's references are unchanged. A third connection's continuous import of another look-alike is held as a draft too, and stays held after the admin edits it."
import $conn_b ONCE OWNER "$owner_id" "$(supplied k2 Alpha 4 https://images.example.test/b/alpha.jpg)" | tee "$EVIDENCE/lookalike-import.json" | jq -e '.[0].created == 1 and .[0].held == 1' > /dev/null
held=$(yacht named "$p Alpha" | grep -vx "$alpha")
listing "$held" > "$EVIDENCE/held.json"
jq -e '.status == "DRAFT" and .review == "SUSPECTED_DUPLICATE" and (.sellable | not)' "$EVIDENCE/held.json" > /dev/null
listing "$alpha" | jq -e '.references | length == 1' > /dev/null
conn_c=$(yacht connection $adm LOCAL "$p-c")
import $conn_c SYNC SKIPPIT null "$(supplied k1 Alpha 4 https://images.example.test/c/alpha.jpg)" | jq -e '.[0].held == 1' > /dev/null
held_c=$(yacht named "$p Alpha" | grep -vx -e "$alpha" -e "$held")
edit "$held_c" '.maxPersons = 5' | jq -e '.status == "DRAFT" and .review == "SUSPECTED_DUPLICATE" and (.sellable | not)' > /dev/null

step "Link a second source" "Linking B's k1 to Alpha is refused, since Beta is published. The admin links B's k2 to Alpha: the held listing is gone and Alpha has both references. The days the held boat was blocked now block Alpha's boat. With B as Alpha's presentation source, B's next import changes Alpha's photos and not its cabins. When A leaves Alpha out, Alpha pauses; B listing it keeps the pause, and A listing it again lifts it."
held_vessel=$(db "select vessel_fk from skp_yacht where id = $held") alpha_vessel=$(db "select vessel_fk from skp_yacht where id = $alpha")
db "insert into skp_vessel_occupancy (id, vessel_fk, connection_fk, date_from, date_to) values (nextval('skp_vessel_occupancy_seq'), $held_vessel, $conn_b, '2027-08-10', '2027-08-17')" > /dev/null
api --as $adm --expect 409 --json "$(jq -nc --argjson c "$conn_b" '{connection: $c, scope: "", key: "k1"}')" POST /api/admin/yachts/$alpha/references > /dev/null
api --as $adm --json "$(jq -nc --argjson c "$conn_b" '{connection: $c, scope: "", key: "k2"}')" POST /api/admin/yachts/$alpha/references > "$EVIDENCE/linked.json"
jq -e --argjson a "$conn_a" --argjson b "$conn_b" '[.references[] | {connection, key}] == [{connection: $a, key: "k1"}, {connection: $b, key: "k2"}]' "$EVIDENCE/linked.json" > /dev/null
test "$(db "select status || ':' || is_current from skp_yacht y join skp_product p on p.id = y.id where y.id = $held")" = "DELETED:false"
test "$(db "select vessel_fk || ' ' || date_from::date from skp_vessel_occupancy where connection_fk = $conn_b")" = "$alpha_vessel 2027-08-10"
test "$(db "select string_agg(y.id::text, ' ') from skp_yacht y join skp_vessel v on v.id = y.vessel_fk where v.name = '$p Alpha' and y.is_current and y.id <> $held_c")" = "$alpha"
edit "$alpha" ".presentationSource = $conn_b" | jq -e --argjson b "$conn_b" '.presentationSource == $b' > /dev/null
import $conn_b SYNC OWNER "$owner_id" "$(supplied k2 Alpha 9 https://images.example.test/b/alpha-new.jpg)" | jq -e '.[0].updated == 1' > /dev/null
api GET /api/product/yachts/$alpha > "$EVIDENCE/alpha-details.json"
jq -e '[.images[].original] == ["https://images.example.test/b/alpha-new.jpg"] and .cabins == 5' "$EVIDENCE/alpha-details.json" > /dev/null
import $conn_a SYNC SKIPPIT null "$(supplied k9 Other 3 https://images.example.test/a/other.jpg)" | jq -e '.[0].withdrawn == 1' > /dev/null
listing "$alpha" | jq -e '.paused == "WITHDRAWN_BY_SOURCE"' > /dev/null
import $conn_b SYNC OWNER "$owner_id" "$(supplied k2 Alpha 9 https://images.example.test/b/alpha-new.jpg)" > /dev/null
listing "$alpha" | jq -e '.paused == "WITHDRAWN_BY_SOURCE"' > /dev/null
import $conn_a SYNC SKIPPIT null "$(supplied k1 Alpha 5 https://images.example.test/a/alpha.jpg),$(supplied k9 Other 3 https://images.example.test/a/other.jpg)" > /dev/null
listing "$alpha" | jq -e '.paused == null' > /dev/null

step "Local edits stay" "The admin hands Alpha to the owner, takes its specification local with eight guests, makes it skippered and suspends it. Connection A imports it again with six guests: the owner, the eight guests, the skippered charter, the terms version and the suspension stay. A Skippit-managed listing with an owner is refused."
edit "$alpha" ".manager = \"OWNER\" | .owner = $owner_id | .specsSource = null | .maxPersons = 8 | .charterType = \"SKIPPERED\" | .status = \"DISABLED\"" > /dev/null
terms=$(listing "$alpha" | jq -er .termsVersion)
import $conn_a SYNC SKIPPIT null "$(supplied k1 Alpha 5 https://images.example.test/a/alpha.jpg)" > /dev/null
listing "$alpha" > "$EVIDENCE/alpha-local-edits.json"
jq -e --argjson o "$owner_id" --argjson t "$terms" '.manager == "OWNER" and .owner == $o and .maxPersons == 8 and .charterType == "SKIPPERED" and .termsVersion == $t and .status == "DISABLED" and (.sellable | not)' "$EVIDENCE/alpha-local-edits.json" > /dev/null
api --as $adm --expect 400 --json "$(listing "$alpha" | jq -c '{status, manager: "SKIPPIT", owner, charterType, maxPersons, specsSource, presentationSource, bookingSource}')" PUT /api/admin/yachts/$alpha > /dev/null

step "Turn connections off" "The admin's list shows both connections and their switches. Connection A may no longer sync: a continuous import answers 409, a one-off one still runs, and it cannot become a Nausys connection. Beta, which B's last import left out, is paused until B lists it again. Then connection B is disabled: Beta is no longer for sale, and the admin can still hide it without changing its sources."
api --as $adm GET /api/admin/yacht-connections > "$EVIDENCE/connections.json"
jq -e --argjson a "$conn_a" --argjson b "$conn_b" --argjson o "$owner_id" '[.[] | select(.id == $a or .id == $b) | {provider, canSync, canBook, status, owner}]
  == [{provider: "LOCAL", canSync: true, canBook: true, status: "ACTIVE", owner: null}, {provider: "LOCAL", canSync: true, canBook: true, status: "ACTIVE", owner: $o}]' "$EVIDENCE/connections.json" > /dev/null
switches() { jq -nc --arg prov "$1" --argjson sync "$2" --arg a "$p-a" '{provider: $prov, name: "verify A", account: $a, canImport: true, canSync: $sync, canBook: true, status: "ACTIVE"}'; }
api --as $adm --json "$(switches LOCAL false)" PUT /api/admin/yacht-connections/$conn_a | jq -e '.canSync == false' > /dev/null
api --as $adm --expect 409 --json "$(jq -nc --argjson y "[$(supplied k1 Alpha 5 https://images.example.test/a/alpha.jpg)]" '{mode: "SYNC", manager: "SKIPPIT", yachts: $y}')" POST /api/admin/yacht-connections/$conn_a/imports > /dev/null
import $conn_a ONCE SKIPPIT null "$(supplied k1 Alpha 5 https://images.example.test/a/alpha.jpg)" | jq -e '.[0].mode == "ONCE" and .[0].skipped == 1' > /dev/null
api --as $adm --expect 400 --json "$(switches NAUSYS true)" PUT /api/admin/yacht-connections/$conn_a > /dev/null
listing "$beta" | jq -e '.sellable == false and .paused == "WITHDRAWN_BY_SOURCE"' > /dev/null
import $conn_b SYNC OWNER "$owner_id" "$(supplied k1 Beta 4 https://images.example.test/b/beta.jpg),$(supplied k2 Alpha 9 https://images.example.test/b/alpha-new.jpg)" | jq -e '.[0].updated == 2 and .[0].withdrawn == 0' > /dev/null
listing "$beta" | jq -e '.sellable and .paused == null' > /dev/null
api --as $adm DELETE /api/admin/yacht-connections/$conn_b > /dev/null
api --as $adm GET /api/admin/yacht-connections | jq -e --argjson b "$conn_b" '.[] | select(.id == $b) | .status == "DISABLED"' > /dev/null
listing "$beta" | tee "$EVIDENCE/beta-disabled-connection.json" | jq -e '.sellable == false and .paused == null' > /dev/null
edit "$beta" '.status = "HIDDEN"' | jq -e --argjson b "$conn_b" '.status == "HIDDEN" and .bookingSource == $b' > /dev/null

step "One listing per boat" "A second current listing of Alpha's boat, written straight to the database, is refused."
vessel=$(db "select vessel_fk from skp_yacht where id = $alpha")
! db "begin; insert into skp_product (id, inserted_at, updated_at, discriminator, status) values (nextval('skp_product_seq'), now(), now(), 'YACHT', 'ACTIVE');
  insert into skp_yacht (id, vessel_fk, manager, is_current) values (currval('skp_product_seq'), $vessel, 'SKIPPIT', true); commit;" 2> "$EVIDENCE/second-listing.txt"
grep -q skp_yacht_current_vessel_key "$EVIDENCE/second-listing.txt"
