# An owner asks staff for access to their boats at Nausys, previews them, imports chosen boats once or to keep in sync, and loses and regains the right to sell them through Nausys.
# touches: src/main/java/com/skippit/provider/ProviderGrantService.java src/main/java/com/skippit/provider/ProviderGrant.java src/main/java/com/skippit/provider/OwnerConnectionsRest.java src/main/java/com/skippit/provider/AdminProviderGrantsRest.java src/main/java/com/skippit/provider/OwnerImportService.java src/main/java/com/skippit/provider/YachtImporter.java src/main/java/com/skippit/provider/ImportRequest.java src/main/java/com/skippit/provider/ProviderConnectionService.java
# touches: src/main/java/com/skippit/nausys/NausysApply.java src/main/java/com/skippit/nausys/NausysCatalogue.java src/main/java/com/skippit/nausys/CatalogueSyncService.java src/main/java/com/skippit/yacht/YachtListingService.java src/main/java/com/skippit/yacht/OwnerYachtService.java src/main/resources/db/migration/V32__owner_yacht_publishing.sql local-stack/stubs/nausys/server.py src/main/java/com/skippit/payment/PayoutService.java
# covers: GET /api/business/yacht-connections/providers, GET /api/business/yacht-connections, POST /api/business/yacht-connections, POST /api/business/yacht-connections/{grantId}/consent, POST /api/business/yacht-connections/{grantId}/disconnect, GET /api/business/yacht-connections/{grantId}/preview, POST /api/business/yacht-connections/{grantId}/imports, DELETE /api/business/listings/yachts/{yachtId}/remote-photos
# covers: GET /api/admin/yacht-grants, PUT /api/admin/yacht-grants/{grantId}, POST /api/admin/yacht-grants/{grantId}/reject, POST /api/admin/yacht-grants/{grantId}/revoke, GET /api/admin/yacht-grants/catalogue/{connectionId}, POST /api/admin/yachts/{yachtId}/resume
# expects: an owner asks for access to a provider that supports owners, with no credentials; a second open request and an unsupported provider are refused, and the owner can withdraw a request, but not one that already ended (OwnerConnectionsRest.java: providers, request, list, disconnect; ProviderGrantService.java: providers, request, disconnect) -> Request access
# expects: staff read the connection's boats without raw supplier data, and grant chosen boats and actions through an active Skippit connection; a booking right without calendar sync, a rejected request and another owner's boat are refused (AdminProviderGrantsRest.java: list, catalogue, grant, reject; ProviderGrantService.java: catalogue, grant, reject) -> Grant access
# expects: granted access is usable only after the owner consents to its scope (ProviderGrant.java: isUsable; OwnerConnectionsRest.java: consent; ProviderGrantService.java: consent) -> Grant access
# expects: Skippit's own sync does not list boats granted to an owner (YachtImporter.java: apply) -> Reveal the fleet
# expects: the Nausys catalogue sync adopts the seeded categories, equipment, sail and steering types of the same English name, so the owner's editor offers each once (CatalogueSyncService.java: upsert, unmapped, normalized) -> Reveal the fleet
# expects: the preview shows each granted boat as new, known, a possible match, the owner's, conflicted or unavailable, creates nothing, and is the owner's alone (OwnerConnectionsRest.java: preview; OwnerImportService.java: preview, match, known) -> Preview
# expects: committing revalidates every boat: concurrent and repeated imports create one listing, an ungranted boat is refused, and siblings in the same fleet are not withdrawn (OwnerConnectionsRest.java: commit; OwnerImportService.java: commit; YachtImporter.java: apply, create; ProviderConnectionService.java: applySync) -> Import to sync, Import once
# expects: a synced import is a draft the owner manages with specs, photos and calendar from Nausys, which the owner cannot edit (YachtImporter.java: create; OwnerYachtService.java: saveDetails, synced) -> Import to sync
# expects: a one-time import copies the boat into local, editable groups and waits for staff to reconcile its calendar before it sells (YachtImporter.java: create; OwnerImportService.java: commit) -> Import once
# expects: the owner removes a photo copied from the provider from a one-time import, an unknown photo answers 404, and a synced listing's provider photos cannot be removed (OwnerYachtsRest.java: deleteRemotePhoto; OwnerYachtService.java: deleteRemotePhoto) -> Import once
# expects: a published synced listing takes calendar updates from Nausys (YachtImporter.java: update; YachtOffers.java: find) -> Publish the synced boat
# expects: a later sync updates and withdraws the synced listing with Nausys, and leaves the one-time import as the owner edited it (YachtImporter.java: apply, update, withdrawMissing) -> Once and sync differ
# expects: revoking access pauses sales at once, raises the booking source version so quotes fail, keeps synced values locally, and leaves the earlier booking with its host and Nausys (AdminProviderGrantsRest.java: revoke; ProviderGrantService.java: revoke, withdraw; Yacht.java: isSellable; BookingService.java: yachtTerms) -> Lose access
# expects: an owner who deletes an imported draft can import the boat again as new, and narrowing a grant keeps the owner's consent while widening it asks again; a boat the grant no longer covers loses the sync and booking that no other grant of the owner allows (OwnerYachtService.java: delete; OwnerImportService.java: match; ProviderGrantService.java: grant, withdraw) -> Import a deleted draft again
# expects: staff resume a listing that lost access only once the owner has accepted booking access again, and the owner reconnects the listing to sync without a new listing (YachtListingService.java: resume; ProviderGrantService.java: permitsBooking; OwnerImportService.java: connect) -> Restore access
# expects: a booking settled through Nausys, paid before the owner lost access, never routes to the owner's bank account in the admin's payouts, and its conversation stays with the customer and the owner (Booking.java: payee; PayoutService.java: findAll, account) -> Settle outside Skippit
# shares: marketplace: the stub's owner fleet (Stub Lagoon and Stub Cove), its reservations and the default connection's references to them

p=voyi-$$
own=$p-own rival=$p-rival cust=$p-cust adm=$p-adm
stub="http://localhost:$NAUSYS_STUB_PORT"
nausys=$(yacht nausys-connection)
files=$(mktemp -d)
mine="select b.id from skp_booking b join skp_user u on u.id = b.user_fk where u.email = '$cust@example.test'"
owners="select id from skp_user where email in ('$own@example.test', '$rival@example.test')"
fleet="select vessel_fk from skp_external_ref where connection_fk = $nausys and kind = 'VESSEL' and external_key in ('4009', '4010')"

cleanup() {
  db "delete from skp_payout_option where user_fk in ($owners)" > /dev/null || true
  db "update skp_provider_grant set state = 'REVOKED', reason = 'verify cleanup', decided_at = now() where owner_fk in ($owners) and state <> 'REVOKED'" > /dev/null || true
  db "delete from skp_nausys_reservation where booking_id in ($mine); delete from skp_supplier_operation where booking_fk in ($mine); delete from skp_booking where id in ($mine)" > /dev/null || true
  db "create temp table gone as $fleet;
      update skp_product set status = 'DELETED' where id in (select id from skp_yacht where vessel_fk in (select vessel_fk from gone));
      update skp_vessel set status = 'DELETED' where id in (select vessel_fk from gone);
      update skp_yacht set is_current = false, specs_connection_fk = null, presentation_connection_fk = null, booking_connection_fk = null where vessel_fk in (select vessel_fk from gone);
      delete from skp_vessel_occupancy where vessel_fk in (select vessel_fk from gone);
      delete from skp_external_ref where vessel_fk in (select vessel_fk from gone) and connection_fk = $nausys" > /dev/null || true
  curl -fsS -X POST "$stub/stub/reset" > /dev/null || true
  yacht nausys-occupancy > /dev/null || true
  rm -rf "$files"
}

account $own business > /dev/null
account $rival business > /dev/null
account $cust user > /dev/null
account $adm admin > /dev/null
curl -fsS -X POST "$stub/stub/reset" > /dev/null
printf '%%PDF-1.4\ntitle deed of %s\n%%%%EOF\n' "$p" > "$files/deed.pdf"
grant_body() { jq -nc --argjson c "$1" --argjson v "$2" --argjson b "${3:-true}" --argjson cal "${4:-true}" '{connection: $c, vessels: $v, canImport: true, canSync: true, canBook: $b, presentation: true, calendar: $cal}'; }
fleet_keys='[{"scope":"1002","key":"4009"},{"scope":"1002","key":"4010"},{"scope":"1002","key":"4099"}]'
commit() { api --as $own --json "$(jq -nc --arg m "$1" --argjson b "$2" '{mode: $m, presentation: true, calendar: true, boats: $b}')" POST /api/business/yacht-connections/$grant/imports; }
row() { db "select p.status || ' ' || coalesce(y.paused, '-') || ' ' || coalesce(y.specs_connection_fk::text, 'local') || ' ' || coalesce(y.presentation_connection_fk::text, 'local') || ' ' || coalesce(y.booking_connection_fk::text, 'local') from skp_yacht y join skp_product p on p.id = y.id where y.id = $1"; }
vessels_named() { db "select count(*) from skp_yacht y join skp_vessel v on v.id = y.vessel_fk join skp_product p on p.id = y.id where v.name = '$1' and y.is_current and p.status <> 'DELETED'"; }
listing() { api --as $own GET /api/business/listings/yachts/$1; }

step "Request access" "The owner sees Nausys among the providers and asks for access to their boats with a note and no credentials; a second open request and a request for a provider owners cannot use are refused. A rival owner asks too and withdraws a first request."
api --as $own GET /api/business/yacht-connections/providers | jq -e '. == [{"provider":"NAUSYS"}]' > /dev/null
grant=$(api --as $own --json '{"provider":"NAUSYS","account":"Stub Fleet, charter company 1002","note":"Stub Lagoon and Stub Cove are mine"}' POST /api/business/yacht-connections | jq -er 'select(.state == "REQUESTED" and .usable == false) | .id')
api --as $own --expect 409 --json '{"provider":"NAUSYS","account":"again"}' POST /api/business/yacht-connections > /dev/null
api --as $own --expect 400 --json '{"provider":"LOCAL","account":"mine"}' POST /api/business/yacht-connections > /dev/null
first=$(api --as $rival --json '{"provider":"NAUSYS","account":"Stub Fleet too"}' POST /api/business/yacht-connections | jq -er .id)
api --as $rival POST /api/business/yacht-connections/$first/disconnect | jq -e '.state == "REJECTED" and .reason == "Disconnected by the owner"' > /dev/null
api --as $rival --expect 409 POST /api/business/yacht-connections/$first/disconnect > /dev/null
api --as $own GET /api/business/yacht-connections | jq -e --argjson g "$grant" '[.[].id] == [$g] and .[0].state == "REQUESTED"' > /dev/null
rival_grant=$(api --as $rival --json '{"provider":"NAUSYS","account":"Stub Fleet, rival"}' POST /api/business/yacht-connections | jq -er .id)

step "Grant access" "The admin sees both requests and reads the default connection's boats with their listings and no supplier payload; granting through a local connection, booking without calendar sync and a rival's grant of the owner's boats are refused, the rival is rejected with a reason, and the owner's grant covers Stub Lagoon, Stub Cove and a boat Nausys does not offer. It is unusable until the owner consents."
api --as $adm GET /api/admin/yacht-grants | jq -e --argjson g "$grant" --arg e "$own@example.test" 'any(.[]; .id == $g and .state == "REQUESTED" and .ownerEmail == $e and .note == "Stub Lagoon and Stub Cove are mine")' > /dev/null
api --as $adm GET /api/admin/yacht-grants/catalogue/$nausys > "$EVIDENCE/catalogue.json"
jq -e 'any(.[]; .key == "4001" and .scope == "1001" and .name == "Stub Breeze" and .listing != null) and all(.[]; (keys - ["scope","key","name","model","operator","listing"]) == [])' "$EVIDENCE/catalogue.json" > /dev/null
local_conn=$(yacht connection $adm LOCAL "$p")
api --as $adm --expect 400 --json "$(grant_body "$local_conn" "$fleet_keys")" PUT /api/admin/yacht-grants/$grant > /dev/null
api --as $adm --expect 400 --json "$(grant_body "$nausys" "$fleet_keys" true false)" PUT /api/admin/yacht-grants/$grant > /dev/null
api --as $adm --json "$(grant_body "$nausys" "$fleet_keys")" PUT /api/admin/yacht-grants/$grant | jq -e --arg a "Verify $adm" '.state == "GRANTED" and (.vessels | length) == 3 and .usable == false and .decidedBy == $a' > /dev/null
api --as $adm --expect 409 --json "$(grant_body "$nausys" '[{"scope":"1002","key":"4009"}]')" PUT /api/admin/yacht-grants/$rival_grant > /dev/null
api --as $adm --json '{"reason":"No proof of a contract with Stub Fleet"}' POST /api/admin/yacht-grants/$rival_grant/reject | jq -e '.state == "REJECTED"' > /dev/null
api --as $adm --expect 409 --json "$(grant_body "$nausys" '[{"scope":"1002","key":"4005"}]')" PUT /api/admin/yacht-grants/$rival_grant > /dev/null
api --as $rival GET /api/business/yacht-connections | jq -e --argjson g "$rival_grant" 'any(.[]; .id == $g and .state == "REJECTED" and .reason == "No proof of a contract with Stub Fleet")' > /dev/null
api --as $own --expect 409 GET /api/business/yacht-connections/$grant/preview > /dev/null
api --as $own POST /api/business/yacht-connections/$grant/consent | tee "$EVIDENCE/consented.json" | jq -e '.usable and .vessels == 3 and .canSync and .canBook and .consentedAt != null' > /dev/null
yacht forget "$local_conn"

step "Reveal the fleet" "Stub Lagoon and Stub Cove appear at Nausys and Skippit syncs the connection: it skips both, as they are granted to the owner, and lists neither. The owner's editor still offers each category, equipment, sail and steering type once."
for id in 4009 4010; do curl -fsS -X POST "$stub/stub/show/$id" > /dev/null; done
yacht nausys-sync > "$EVIDENCE/skippit-sync.json"
test "$(db "select count(*) from ($fleet) f")" = 0
api --as $own GET /api/business/listings/yachts/options | tee "$EVIDENCE/options-after-sync.json" \
  | jq -e 'all(.categories, .equipment, .sailTypes, .steeringTypes; ([.[].name | ascii_downcase] | length) == ([.[].name | ascii_downcase] | unique | length)) and (.categories | length > 0)' > /dev/null

step "Preview" "The owner's preview shows Stub Lagoon and Stub Cove as new with their model and departures and the third boat as unavailable, and creates nothing; the rival gets 404."
vessels=$(db "select count(*) from skp_vessel")
api --as $own GET /api/business/yacht-connections/$grant/preview > "$EVIDENCE/preview.json"
jq -e '.sync and .once and .booking and ([.boats[] | {key, name, outcome}] == [
  {"key":"4009","name":"Stub Lagoon","outcome":"NEW"}, {"key":"4010","name":"Stub Cove","outcome":"NEW"}, {"key":"4099","name":null,"outcome":"UNAVAILABLE"}])
  and all(.boats[] | select(.outcome == "NEW"); .model == "Stub 40" and .departures == 1)' "$EVIDENCE/preview.json" > /dev/null
test "$(db "select count(*) from skp_vessel")" = "$vessels"
api --as $rival --expect 404 GET /api/business/yacht-connections/$grant/preview > /dev/null

step "Import to sync" "The owner imports Stub Lagoon to keep in sync from two requests at once together with a boat outside the grant: one request imports it, the other is refused, the outside boat is refused, and one draft exists, managed by the owner with specs, photos and calendar from Nausys that the owner cannot edit. Stub Gale and Stub Patchwork, in the same fleet, stay on sale."
body='[{"scope":"1002","key":"4009","expected":"NEW"},{"scope":"1002","key":"4777","expected":"NEW"}]'
commit SYNC "$body" > "$files/a.json" & commit SYNC "$body" > "$files/b.json" & wait
jq -s -e '[.[].results[] | select(.key == "4009") | .outcome] | sort == ["IMPORTED","REFUSED"]' "$files/a.json" "$files/b.json" > /dev/null
jq -s -e 'all(.[].results[] | select(.key == "4777"); .outcome == "REFUSED")' "$files/a.json" "$files/b.json" > /dev/null
lagoon=$(jq -s -er '.[].results[] | select(.key == "4009" and .outcome == "IMPORTED") | .listing' "$files/a.json" "$files/b.json")
lagoon_review=$(jq -s -er '.[].results[] | select(.key == "4009" and .outcome == "IMPORTED") | .review' "$files/a.json" "$files/b.json")
test "$(vessels_named "Stub Lagoon")" = 1
test "$(row "$lagoon")" = "DRAFT - $nausys $nausys $nausys"
listing $lagoon | tee "$EVIDENCE/lagoon.json" | jq -e 'all(.sources[]; .editable == false and .provider == "NAUSYS") and (.photos | length) == 2 and all(.photos[]; .remote) and (.schedules | length) == 1 and .identityEditable == false' > /dev/null
api --as $own --expect 409 --json '{"name":"Renamed","charterType":"BAREBOAT"}' PUT /api/business/listings/yachts/$lagoon | jq -e '.message == "listing.source.specs.synced"' > /dev/null
for id in $(yacht nausys 4002) $(yacht nausys 4007); do test "$(row "$id" | cut -d' ' -f1-2)" = "ACTIVE -"; done

step "Import once" "The owner imports Stub Cove once: a draft with local specs, photos and calendar copied from Nausys, paused until staff reconcile its calendar; importing it again is refused and the owner edits its capacity and description and removes the copied deck photo, while Stub Lagoon's synced photos cannot be removed."
cove=$(commit ONCE '[{"scope":"1002","key":"4010","expected":"NEW"}]' | jq -er '.results[] | select(.outcome == "IMPORTED") | .listing')
test "$(row "$cove")" = "DRAFT SOURCE_SWITCH local local local"
test "$(db "select from_connection_fk || ' ' || coalesce(to_connection_fk::text, 'local') from skp_booking_source_switch where yacht_fk = $cove and acknowledged_at is null")" = "$nausys local"
commit ONCE '[{"scope":"1002","key":"4010","expected":"NEW"}]' | jq -e '.results[0].outcome == "REFUSED" and (.results[0].detail | contains("preview again"))' > /dev/null
test "$(vessels_named "Stub Cove")" = 1
listing $cove | jq -c '{name, category, builder, model, cabins, berths, wc, draught, enginePower, fuelTank, waterTank, sailType, steeringType, charterType, equipment}' > "$files/cove.json"
api --as $own --json "$(jq -c '.maxPersons = 5 | .descriptionEn = "Our own words" | .equipment = (.equipment | map({id, quantity}))' "$files/cove.json")" PUT /api/business/listings/yachts/$cove \
  | jq -e '.maxPersons == 5 and .descriptionEn == "Our own words" and all(.sources[]; .editable)' > /dev/null
deck=$(listing $cove | jq -er '.photos[] | select(.remote and (.image.original | endswith("/deck.png"))) | .image.original')
api --as $own DELETE "/api/business/listings/yachts/$cove/remote-photos?src=$(jq -rn --arg s "$deck" '$s | @uri')" \
  | jq -e '[.photos[] | select(.remote)] | length == 1 and all(.image.original | endswith("/main.png"))' > /dev/null
api --as $own --expect 404 DELETE "/api/business/listings/yachts/$cove/remote-photos?src=$(jq -rn --arg s "$deck" '$s | @uri')" > /dev/null
lagoon_photo=$(listing $lagoon | jq -er '[.photos[] | select(.remote)][0].image.original')
api --as $own --expect 409 DELETE "/api/business/listings/yachts/$lagoon/remote-photos?src=$(jq -rn --arg s "$lagoon_photo" '$s | @uri')" > /dev/null

step "Publish the synced boat" "The owner submits Stub Lagoon with a title deed and staff approve it: it is on sale. Nausys then sells 5-12 June 2027 elsewhere; once Skippit reads the calendar, that week is no longer offered."
api --as $own POST /api/business/yacht-reviews/$lagoon_review/proofs -F "file=@$files/deed.pdf;type=application/pdf;filename=deed.pdf" > /dev/null
api --as $own POST /api/business/yacht-reviews/$lagoon_review/submit > /dev/null
revision=$(api --as $adm GET /api/admin/yacht-reviews/$lagoon_review | jq .revision)
api --as $adm --json "{\"revision\":$revision}" POST /api/admin/yacht-reviews/$lagoon_review/approve | jq -e '.listingStatus == "ACTIVE"' > /dev/null
listing $lagoon | jq -e '.sellable' > /dev/null
api --as $cust GET "/api/bookings/overview?product=$lagoon&from=2027-06-05&to=2027-06-12&guests=2" > /dev/null
curl -fsS -X POST "$stub/stub/reserve" -H 'Content-Type: application/json' -d '{"yachtId":4009,"from":"05.06.2027","to":"12.06.2027"}' > /dev/null
yacht nausys-occupancy > /dev/null
api --as $cust --expect 404 GET "/api/bookings/overview?product=$lagoon&from=2027-06-05&to=2027-06-12&guests=2" > /dev/null

step "Once and sync differ" "Nausys stops offering both boats and Skippit syncs: Stub Lagoon is withdrawn, while Stub Cove keeps the owner's capacity, description and photos and its pause. When Nausys offers them again, the next sync puts Stub Lagoon back on sale."
for id in 4009 4010; do curl -fsS -X POST "$stub/stub/hide/$id" > /dev/null; done
yacht nausys-sync > /dev/null
test "$(row "$lagoon")" = "ACTIVE WITHDRAWN_BY_SOURCE $nausys $nausys $nausys"
test "$(row "$cove")" = "DRAFT SOURCE_SWITCH local local local"
listing $cove | tee "$EVIDENCE/cove-after-sync.json" | jq -e '.maxPersons == 5 and .descriptionEn == "Our own words" and ([.photos[] | select(.remote)] | length == 1)' > /dev/null
for id in 4009 4010; do curl -fsS -X POST "$stub/stub/show/$id" > /dev/null; done
yacht nausys-sync > /dev/null
test "$(row "$lagoon")" = "ACTIVE - $nausys $nausys $nausys"

step "Lose access" "A customer books Stub Lagoon for 19-26 June 2027 with a question, the owner approves and the customer pays, then another week is quoted. Staff revoke the owner's access: Stub Lagoon stops selling at once, leaves search, keeps its synced values locally, and the quote and the week are refused; the earlier booking keeps the owner as host and Nausys as its supplier, and its conversation still shows the question to the customer and the owner."
quote=$(yacht quote $cust "$lagoon" 2027-06-19 2027-06-26 2)
booking=$(api --as $cust --expect 201 --json "$(jq -nc --argjson y "$lagoon" --arg q "$quote" '{product: $y, from: "2027-06-19", to: "2027-06-26", guests: 2, quote: $q, message: "Is the dinghy included?"}')" POST /api/bookings | jq -er .bookingId)
api --as $own PUT /api/bookings/$booking/approve | jq -e '.bookStatus == "APPROVED"' > /dev/null
api --as $cust POST "/api/payments/braintree/checkout?bookingId=$booking&nonce=stub-tx-$p" > /dev/null
later=$(yacht quote $cust "$lagoon" 2027-07-03 2027-07-10 2)
version=$(db "select booking_source_version from skp_yacht where id = $lagoon")
api --as $adm --json '{"reason":"Stub Fleet ended the owner'"'"'s mandate"}' POST /api/admin/yacht-grants/$grant/revoke | jq -e '.state == "REVOKED" and .usable == false' > /dev/null
test "$(row "$lagoon")" = "ACTIVE ACCESS_LOST local local $nausys"
test "$(db "select booking_source_version from skp_yacht where id = $lagoon")" = $((version + 1))
listing $lagoon | jq -e '.name == "Stub Lagoon" and (.photos | length) == 2 and (.sellable | not)' > /dev/null
api --as $cust --expect 404 --json "$(jq -nc --argjson y "$lagoon" --arg q "$later" '{product: $y, from: "2027-07-03", to: "2027-07-10", guests: 2, quote: $q}')" POST /api/bookings > /dev/null
api --as $cust --expect 404 GET "/api/bookings/overview?product=$lagoon&from=2027-07-03&to=2027-07-10&guests=2" > /dev/null
api GET "/api/search/yachts?size=100&place=$(place ref Athens)" | jq -e --argjson id "$lagoon" 'all(.content[]; .id != $id)' > /dev/null
db "select (select email from skp_user where id = host_fk) || ' ' || booking_connection_fk || ' ' || book_status from skp_booking where id = $booking" | tee "$EVIDENCE/earlier-booking.txt"
test "$(cat "$EVIDENCE/earlier-booking.txt")" = "$own@example.test $nausys APPROVED"
api --as $own GET /api/business/bookings/$booking | jq -e '.bookStatus == "APPROVED"' > /dev/null
for who in $cust $own; do
  api --as $who GET /api/conversations | jq -e --argjson b "$booking" 'any(.content[]; .booking.id == $b and .lastMessage.content == "Is the dinghy included?")' > /dev/null
done

step "Restore access" "Staff cannot resume Stub Lagoon while the owner has no accepted booking access, nor reuse the revoked grant; the owner asks again, staff grant Stub Lagoon and the owner consents, and staff resume sales. The owner reconnects the listing to sync without creating another, while a one-time import of their own listing is refused."
resume() { api --as $adm --expect "$1" --json "{\"bookingSourceVersion\":$((version + 1)),\"oldChannel\":\"CLOSED\",\"commitmentsReconciled\":true}" POST /api/admin/yachts/$lagoon/resume; }
# a plain 409 carries no message body (Spring hides ResponseStatusException reasons); the 200 after consent below shows the access was the cause
resume 409 > /dev/null
api --as $adm --expect 409 --json "$(grant_body "$nausys" '[{"scope":"1002","key":"4009"}]')" PUT /api/admin/yacht-grants/$grant > /dev/null
grant=$(api --as $own --json '{"provider":"NAUSYS","account":"Stub Fleet, renewed mandate"}' POST /api/business/yacht-connections | jq -er .id)
api --as $adm --json "$(grant_body "$nausys" '[{"scope":"1002","key":"4009"}]')" PUT /api/admin/yacht-grants/$grant > /dev/null
resume 409 > /dev/null
api --as $own POST /api/business/yacht-connections/$grant/consent > /dev/null
resume 200 | jq -e '.paused == null and .sellable' > /dev/null
api --as $own GET /api/business/yacht-connections/$grant/preview | jq -e --argjson y "$lagoon" '.boats == [.boats[0]] and .boats[0].outcome == "MINE" and .boats[0].listing == $y' > /dev/null
commit SYNC '[{"scope":"1002","key":"4009","expected":"MINE"}]' | jq -e --argjson y "$lagoon" '.results[0].outcome == "CONNECTED" and .results[0].listing == $y' > /dev/null
test "$(row "$lagoon")" = "ACTIVE - $nausys $nausys $nausys"
commit ONCE '[{"scope":"1002","key":"4009","expected":"MINE"}]' | jq -e '.results[0].outcome == "REFUSED"' > /dev/null
test "$(vessels_named "Stub Lagoon")" = 1

step "Import a deleted draft again" "The owner deletes the one-time import of Stub Cove, still a draft, and staff add Stub Cove to the renewed grant: the owner's preview shows it as new again, and importing it once creates a fresh draft of the boat. Staff then narrow the grant to Stub Cove, which keeps the owner's consent and takes Stub Lagoon's sync and booking away, although the owner holds a second grant to copy Stub Lagoon once."
api --as $own DELETE /api/business/listings/yachts/$cove > /dev/null
test "$(db "select v.status from skp_vessel v join skp_yacht y on y.vessel_fk = v.id where y.id = $cove")" = DELETED
api --as $adm --json "$(grant_body "$nausys" '[{"scope":"1002","key":"4009"},{"scope":"1002","key":"4010"}]')" PUT /api/admin/yacht-grants/$grant > /dev/null
api --as $own GET /api/business/yacht-connections | jq -e --argjson g "$grant" '.[] | select(.id == $g) | .usable == false' > /dev/null
api --as $own POST /api/business/yacht-connections/$grant/consent > /dev/null
api --as $own GET /api/business/yacht-connections/$grant/preview | tee "$EVIDENCE/cove-preview-after-delete.json" | jq -e '.boats[] | select(.key == "4010") | .outcome == "NEW"' > /dev/null
again=$(commit ONCE '[{"scope":"1002","key":"4010","expected":"NEW"}]' | jq -er '.results[] | select(.outcome == "IMPORTED") | .listing')
test "$again" != "$cove"
test "$(row "$again")" = "DRAFT SOURCE_SWITCH local local local"
test "$(db "select coalesce(review, '-') from skp_yacht where id = $again")" = -
test "$(vessels_named "Stub Cove")" = 1
once_only=$(api --as $own --json '{"provider":"NAUSYS","account":"Stub Fleet, one-time copy"}' POST /api/business/yacht-connections | jq -er .id)
api --as $adm --json "$(jq -nc --argjson c "$nausys" '{connection: $c, vessels: [{scope: "1002", key: "4009"}], canImport: true, canSync: false, canBook: false, presentation: false, calendar: false}')" PUT /api/admin/yacht-grants/$once_only > /dev/null
api --as $own POST /api/business/yacht-connections/$once_only/consent > /dev/null
test "$(row "$lagoon")" = "ACTIVE - $nausys $nausys $nausys"
api --as $adm --json "$(grant_body "$nausys" '[{"scope":"1002","key":"4010"}]')" PUT /api/admin/yacht-grants/$grant > /dev/null
api --as $own GET /api/business/yacht-connections | jq -e --argjson g "$grant" '.[] | select(.id == $g) | .usable' > /dev/null
test "$(row "$lagoon")" = "ACTIVE ACCESS_LOST local local $nausys"

step "Settle outside Skippit" "The owner adds a bank account and the trip booked through Nausys ends (its dates moved into the past): the admin's payouts never route it to the owner's account, and the owner and the customer still read its conversation."
api --as $own --expect 201 --json '{"type":"BANK_ACCOUNT","holderName":"Importer Holder","bankName":"Verify Bank","swift":"VRFYGRAA","iban":"GR1601101250000000012300695"}' POST /api/settings/payouts > /dev/null
db "update skp_booking set date_from = current_date - 9, date_to = current_date - 2 where id = $booking" > /dev/null
api --as $adm GET /api/admin/payouts | jq -c --argjson b "$booking" '[.[] | select(.bookingId == $b)]' | tee "$EVIDENCE/nausys-payout.json" \
  | jq -e 'all(.[]; .ownerName == null and .ownerEmail == null and .holderName == null and .iban == null)' > /dev/null
test "$(db "select payment_status || ' ' || (select email from skp_user where id = host_fk) || ' ' || booking_connection_fk from skp_booking where id = $booking")" = "PAYMENT_CONFIRMED $own@example.test $nausys"
for who in $cust $own; do
  api --as $who GET /api/conversations | jq -e --argjson b "$booking" 'any(.content[]; .booking.id == $b and .lastMessage.content == "Is the dinghy included?")' > /dev/null
done
