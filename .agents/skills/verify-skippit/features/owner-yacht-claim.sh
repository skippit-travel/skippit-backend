# An owner whose boat Skippit already sells through another source claims it through their Nausys access: staff verify the proof, the listing keeps its id, bookings and booking source, the owner's photos survive later syncs, and an unauthorised claim changes nothing.
# touches: src/main/java/com/skippit/yacht/OwnershipReviewService.java src/main/java/com/skippit/yacht/YachtListingService.java src/main/java/com/skippit/yacht/ReviewProposal.java src/main/java/com/skippit/yacht/AdminReviewResponse.java src/main/java/com/skippit/provider/OwnerImportService.java src/main/java/com/skippit/provider/ProviderGrantService.java src/main/java/com/skippit/provider/YachtImporter.java
# touches: src/main/java/com/skippit/booking/Booking.java src/main/java/com/skippit/booking/BookingService.java src/main/java/com/skippit/booking/BookingsSpecs.java src/main/java/com/skippit/booking/BookingRepository.java src/main/java/com/skippit/yacht/OwnerYachtService.java local-stack/stubs/nausys/server.py src/main/java/com/skippit/payment/PayoutService.java
# expects: a boat Skippit lists through a local connection shows in the owner's Nausys preview as a possible match by name and model, never merged on its own (OwnerImportService.java: match, similar) -> Grant and preview
# expects: a claim is a private draft of the owner until submitted with proof; while it waits the listing is unchanged (OwnershipReviewService.java: claim, submit; OwnerImportService.java: claim) -> Claim with proof
# expects: a claim cannot target a listing the owner neither matched nor owns, staff cannot grant the boat to a second owner, and a rejected claim leaves the listing, its manager, sources and references as they were (OwnerImportService.java: commit, target; ProviderGrantService.java: grant; OwnershipReviewService.java: reject) -> Refuse unauthorised claims
# expects: the approval links the owner's Nausys reference to the same boat and listing, hands it to the owner with specs synced and photos local as chosen, and keeps the booking source (OwnershipReviewService.java: approve, requireClaimable; YachtListingService.java: attach) -> Approve the claim
# expects: a booking made before the claim keeps no host, so the new owner neither sees nor approves it (BookingService.java: findForHostUpdate; BookingsSpecs.java: forHost; Booking.java: isHostedBy) -> Approve the claim
# expects: once that earlier booking is paid and its trip has ended, the payout names no owner and no bank account although the new owner has one, the admin settles it by hand, and only the customer and staff see it (Booking.java: payee; PayoutService.java: findAll, account, markPaid) -> Pay the earlier week
# expects: a later sync updates the synced specs and leaves the owner's uploaded photos untouched (YachtImporter.java: update; YachtPhotos.java: all) -> Second sync keeps photos
# expects: an owner connects their own direct listing to a Nausys boat later through a claim (OwnerImportService.java: commit, target) -> Connect a direct listing
# shares: marketplace: the stub's owner fleet (Stub Harbour and Stub Cove) and the default connection's references to them

p=voyc-$$
own=$p-own rival=$p-rival cust=$p-cust adm=$p-adm
stub="http://localhost:$NAUSYS_STUB_PORT"
nausys=$(yacht nausys-connection)
kos=$(yacht nausys 4004)
files=$(mktemp -d)
conn="" harbour="" direct=""
mine="select b.id from skp_booking b join skp_user u on u.id = b.user_fk where u.email = '$cust@example.test'"
owners="select id from skp_user where email in ('$own@example.test', '$rival@example.test')"
fleet="select vessel_fk from skp_external_ref where connection_fk = $nausys and kind = 'VESSEL' and external_key in ('4008', '4010')"

cleanup() {
  db "delete from skp_payout_option where user_fk in ($owners)" > /dev/null || true
  db "update skp_provider_grant set state = 'REVOKED', reason = 'verify cleanup', decided_at = now() where owner_fk in ($owners) and state <> 'REVOKED'" > /dev/null || true
  db "delete from skp_booking where id in ($mine)" > /dev/null || true
  db "create temp table gone as $fleet;
      update skp_vessel set status = 'DELETED' where id in (select vessel_fk from gone);
      delete from skp_vessel_occupancy where vessel_fk in (select vessel_fk from gone);
      delete from skp_external_ref where vessel_fk in (select vessel_fk from gone) and connection_fk = $nausys" > /dev/null || true
  for id in $harbour $direct; do
    db "update skp_product set status = 'DELETED' where id = $id;
        update skp_yacht set is_current = false, specs_connection_fk = null, presentation_connection_fk = null, booking_connection_fk = null where id = $id" > /dev/null || true
  done
  [[ -z "$conn" ]] || yacht forget "$conn" || true
  curl -fsS -X POST "$stub/stub/reset" > /dev/null || true
  rm -rf "$files"
}

account $own business > /dev/null
account $rival business > /dev/null
account $cust user > /dev/null
account $adm admin > /dev/null
curl -fsS -X POST "$stub/stub/reset" > /dev/null
curl -fsS "$stub/skippit-media/nausys/4001/main.png" -o "$files/boat.png"
printf '%%PDF-1.4\nregistry entry of %s\n%%%%EOF\n' "$p" > "$files/registry.pdf"
own_id=$(db "select id from skp_user where email = '$own@example.test'")
grant_body() { jq -nc --argjson c "$nausys" --argjson v "$1" '{connection: $c, vessels: $v, canImport: true, canSync: true, canBook: true, presentation: true, calendar: true}'; }
state() { db "select p.status || ' ' || y.manager || ' ' || coalesce(p.user_fk::text, '-') || ' ' || coalesce(y.specs_connection_fk::text, 'local') || ' ' || coalesce(y.presentation_connection_fk::text, 'local') || ' ' || coalesce(y.booking_connection_fk::text, 'local') || ' ' || coalesce(y.paused, '-') from skp_yacht y join skp_product p on p.id = y.id where y.id = $1"; }
refs() { db "select string_agg(connection_fk || ':' || external_key, ' ' order by id) from skp_external_ref where kind = 'VESSEL' and vessel_fk = (select vessel_fk from skp_yacht where id = $1)"; }
submit_with_proof() {
  api --as "$1" POST /api/business/yacht-reviews/$2/proofs -F "file=@$files/registry.pdf;type=application/pdf;filename=registry.pdf" > /dev/null
  api --as "$1" POST /api/business/yacht-reviews/$2/submit | jq -e '.state == "PENDING"' > /dev/null
}

step "Skippit lists the boat" "The admin lists Stub Harbour, model Stub 40, through a local connection that Skippit manages, and a customer requests a week on it."
conn=$(yacht connection $adm LOCAL "$p")
model=$(db "select id from ycht_model where name = 'Stub 40' order by id limit 1")
yachts=$(jq -nc --arg d "$(place ref "Alimos Marina")" --argjson m "$model" --arg k "$p-harbour" '[{key: $k, name: "Stub Harbour", model: $m, maxPersons: 8, cabins: 2, berths: 8, photos: [],
  departure: $d, checkInTime: "17:00", checkOutTime: "09:00", checkInDays: ["SATURDAY"], checkOutDays: ["SATURDAY"],
  rates: [{from: "2027-05-01", to: "2027-10-31", amount: 230, currency: "EUR"}], requireApproval: true}]')
api --as $adm --json "$(jq -nc --argjson y "$yachts" '{mode: "SYNC", manager: "SKIPPIT", yachts: $y}')" POST /api/admin/yacht-connections/$conn/imports > /dev/null
harbour=$(db "select y.id from skp_external_ref r join skp_yacht y on y.vessel_fk = r.vessel_fk and y.is_current where r.connection_fk = $conn and r.kind = 'VESSEL'")
test "$(state "$harbour")" = "ACTIVE SKIPPIT - $conn $conn $conn -"
quote=$(yacht quote $cust "$harbour" 2027-07-03 2027-07-10 2)
early=$(api --as $cust --expect 201 --json "$(jq -nc --argjson y "$harbour" --arg q "$quote" '{product: $y, from: "2027-07-03", to: "2027-07-10", guests: 2, quote: $q, message: "Before any claim"}')" POST /api/bookings | jq -er .bookingId)

step "Grant and preview" "Staff grant the owner Stub Harbour and Stub Cove at Nausys and the owner consents; once Nausys offers them, the owner's preview shows Stub Harbour as a possible match of the listing Skippit sells, which stays untouched."
grant=$(api --as $own --json '{"provider":"NAUSYS","account":"Stub Fleet, charter company 1002"}' POST /api/business/yacht-connections | jq -er .id)
api --as $adm --json "$(grant_body '[{"scope":"1002","key":"4008"},{"scope":"1002","key":"4010"}]')" PUT /api/admin/yacht-grants/$grant > /dev/null
api --as $own POST /api/business/yacht-connections/$grant/consent > /dev/null
for id in 4008 4010; do curl -fsS -X POST "$stub/stub/show/$id" > /dev/null; done
yacht nausys-sync > /dev/null
api --as $own GET /api/business/yacht-connections/$grant/preview > "$EVIDENCE/preview.json"
jq -e --argjson h "$harbour" '.boats[] | select(.key == "4008") | .outcome == "POSSIBLE_MATCH" and .listing == $h and .listingName == "Stub Harbour" and .model == "Stub 40"' "$EVIDENCE/preview.json" > /dev/null
test "$(refs "$harbour")" = "$conn:$p-harbour"

step "Refuse unauthorised claims" "Staff cannot grant Stub Harbour to a rival owner. The rival, granted Stub Kos, cannot aim a claim at Stub Harbour, and claims Stub Kos with a proof staff reject: Stub Kos keeps its manager, sources and references. The owner cannot aim a claim at Stub Kos either."
rival_grant=$(api --as $rival --json '{"provider":"NAUSYS","account":"Stub Charter, rival"}' POST /api/business/yacht-connections | jq -er .id)
api --as $adm --expect 409 --json "$(grant_body '[{"scope":"1002","key":"4008"}]')" PUT /api/admin/yacht-grants/$rival_grant > /dev/null
api --as $adm --json "$(grant_body '[{"scope":"1001","key":"4004"}]')" PUT /api/admin/yacht-grants/$rival_grant > /dev/null
api --as $rival POST /api/business/yacht-connections/$rival_grant/consent > /dev/null
kos_before="$(state "$kos") $(refs "$kos")"
api --as $rival --json "$(jq -nc --argjson h "$harbour" '{mode: "SYNC", presentation: false, calendar: false, boats: [{scope: "1001", key: "4004", expected: "KNOWN", listing: $h}]}')" POST /api/business/yacht-connections/$rival_grant/imports \
  | jq -e '.results[0].outcome == "REFUSED"' > /dev/null
rival_claim=$(api --as $rival --json "$(jq -nc --argjson k "$kos" '{mode: "SYNC", presentation: false, calendar: false, boats: [{scope: "1001", key: "4004", expected: "KNOWN", listing: $k}]}')" POST /api/business/yacht-connections/$rival_grant/imports \
  | jq -er '.results[0] | select(.outcome == "CLAIM_DRAFTED") | .review')
api --as $adm --expect 409 --json '{"reason":"Not submitted"}' POST /api/admin/yacht-reviews/$rival_claim/reject > /dev/null
submit_with_proof $rival "$rival_claim"
test "$(state "$kos") $(refs "$kos")" = "$kos_before"
api --as $adm --json '{"reason":"The registry names another owner"}' POST /api/admin/yacht-reviews/$rival_claim/reject | jq -e '.review.state == "REJECTED"' > /dev/null
test "$(state "$kos") $(refs "$kos")" = "$kos_before"
echo "Stub Kos before and after the rejected claim: $kos_before" > "$EVIDENCE/rejected-claim.txt"
api --as $own --json "$(jq -nc --argjson k "$kos" '{mode: "SYNC", presentation: false, calendar: false, boats: [{scope: "1002", key: "4008", expected: "POSSIBLE_MATCH", listing: $k}]}')" POST /api/business/yacht-connections/$grant/imports \
  | jq -e '.results[0].outcome == "REFUSED" and (.results[0].detail | contains("Choose the matching listing"))' > /dev/null

step "Claim with proof" "The owner claims Stub Harbour to keep its specs in sync with Nausys and its photos their own; the claim is a draft only the owner sees, and while it waits for staff with a registry entry the listing is unchanged. Staff see the boat Nausys supplies next to the listing."
claim=$(api --as $own --json "$(jq -nc --argjson h "$harbour" '{mode: "SYNC", presentation: false, calendar: false, boats: [{scope: "1002", key: "4008", expected: "POSSIBLE_MATCH", listing: $h}]}')" POST /api/business/yacht-connections/$grant/imports \
  | jq -er --argjson h "$harbour" '.results[0] | select(.outcome == "CLAIM_DRAFTED" and .listing == $h) | .review')
api --as $rival --expect 404 GET /api/business/yacht-reviews/$claim > /dev/null
submit_with_proof $own "$claim"
test "$(state "$harbour")" = "ACTIVE SKIPPIT - $conn $conn $conn -"
test "$(refs "$harbour")" = "$conn:$p-harbour"
api --as $adm GET /api/admin/yacht-reviews/$claim | tee "$EVIDENCE/claim.json" | jq -e '.review.kind == "CLAIM" and .manager == "SKIPPIT" and .stale == false
  and .claim.provider == "NAUSYS" and .claim.key == "4008" and .claim.suppliedName == "Stub Harbour" and .claim.suppliedModel == "Stub 40" and .claim.knownToListing == false' > /dev/null

step "Approve the claim" "Staff approve: Stub Harbour keeps its listing id, its local reference and gains the owner's Nausys reference on the same boat, the owner manages it with specs from Nausys and local photos, and it still sells through the local connection without a pause. The week booked before the claim keeps no host: the owner neither sees nor approves it."
revision=$(jq .revision "$EVIDENCE/claim.json")
api --as $adm --json "{\"revision\":$revision}" POST /api/admin/yacht-reviews/$claim/approve | jq -e '.review.state == "APPROVED" and .claim.knownToListing' > /dev/null
test "$(state "$harbour")" = "ACTIVE OWNER $own_id $nausys local $conn -"
test "$(refs "$harbour")" = "$conn:$p-harbour $nausys:4008"
api --as $own GET /api/business/listings/yachts | jq -e --argjson h "$harbour" 'any(.[]; .id == $h)' > /dev/null
test "$(db "select coalesce(host_fk::text, 'none') || ' ' || product_fk || ' ' || booking_connection_fk from skp_booking where id = $early")" = "none $harbour $conn"
api --as $own --expect 404 GET /api/business/bookings/$early > /dev/null
api --as $own --expect 404 PUT /api/bookings/$early/approve > /dev/null
api --as $own GET /api/business/bookings | jq -e --argjson b "$early" 'all(.content[]; .id != $b)' > /dev/null
echo "listing $harbour: $(state "$harbour"); references $(refs "$harbour")" > "$EVIDENCE/approved-claim.txt"

step "Pay the earlier week" "Staff approve the week booked before the claim, the customer pays and Braintree settles the payment. The owner adds a bank account, yet once the trip has ended (its dates moved into the past) the admin's payouts list it with no owner and no account, and the admin settles it by hand; the customer still reads the booking, while the owner still gets 404 and gains no conversation of it, as the booking never had a host to message."
api --as $adm PUT /api/bookings/$early/approve | jq -e '.bookStatus == "APPROVED"' > /dev/null
api --as $cust POST "/api/payments/braintree/checkout?bookingId=$early&nonce=stub-tx-$p" > /dev/null
curl -sf -X POST "localhost:$BRAINTREE_STUB_PORT/settled/$p" > /dev/null
settled() { test "$(db "select payment_settled_at is not null from skp_booking where id = $early")" = t; }
wait_for 20 settled
db "update skp_booking set date_from = current_date - 9, date_to = current_date - 2 where id = $early" > /dev/null
api --as $own --expect 201 --json '{"type":"BANK_ACCOUNT","holderName":"Claimant Holder","bankName":"Verify Bank","swift":"VRFYGRAA","iban":"GR1601101250000000012300695"}' POST /api/settings/payouts > /dev/null
api --as $adm GET /api/admin/payouts | jq -c --argjson b "$early" '.[] | select(.bookingId == $b)' | tee "$EVIDENCE/earlier-payout.json" \
  | jq -e '.due and .amount > 0 and .ownerName == null and .ownerEmail == null and .holderName == null and .iban == null' > /dev/null
api --as $adm --json "$(jq -c '{amount}' "$EVIDENCE/earlier-payout.json")" PUT /api/admin/payouts/$early > /dev/null
api --as $adm GET /api/admin/payouts | jq -e --argjson b "$early" '.[] | select(.bookingId == $b) | .paidAt != null and .iban == null' > /dev/null
api --as $cust GET /api/bookings/$early | jq -e --argjson b "$early" '.id == $b and .bookStatus == "APPROVED"' > /dev/null
api --as $own --expect 404 GET /api/business/bookings/$early > /dev/null
test "$(db "select coalesce(host_fk::text, 'none') || ' ' || coalesce(conversation_fk::text, 'none') from skp_booking where id = $early")" = "none none"
api --as $own GET /api/conversations | jq -e --argjson b "$early" 'all(.content[]; .booking.id != $b)' > /dev/null

step "Second sync keeps photos" "The owner uploads two photos, and Skippit syncs Nausys twice: the specs follow Nausys (3 cabins instead of the local 2) while the owner's photos stay exactly as uploaded."
for n in 1 2; do api --as $own POST /api/business/listings/yachts/$harbour/photos -F "file=@$files/boat.png;type=image/png" > /dev/null; done
api --as $own GET /api/business/listings/yachts/$harbour | jq -c '[.photos[] | {id, image: .image.original}]' > "$files/photos-before.json"
test "$(jq length "$files/photos-before.json")" = 2
for n in 1 2; do yacht nausys-sync > /dev/null; done
api --as $own GET /api/business/listings/yachts/$harbour > "$EVIDENCE/after-syncs.json"
jq -e --slurpfile before "$files/photos-before.json" '[.photos[] | {id, image: .image.original}] == $before[0] and .cabins == 3 and .name == "Stub Harbour"' "$EVIDENCE/after-syncs.json" > /dev/null
api --as $own --expect 409 --json '{"name":"Harbour","charterType":"BAREBOAT"}' PUT /api/business/listings/yachts/$harbour > /dev/null

step "Connect a direct listing" "The owner's own direct draft is aimed at Stub Cove at Nausys, which the preview shows as new: the result is a claim of that draft, not a second listing."
direct=$(api --as $own POST /api/business/listings/yachts | jq -er .id)
api --as $own GET /api/business/yacht-connections/$grant/preview | jq -e '.boats[] | select(.key == "4010") | .outcome == "NEW"' > /dev/null
api --as $own --json "$(jq -nc --argjson d "$direct" '{mode: "SYNC", presentation: true, calendar: false, boats: [{scope: "1002", key: "4010", expected: "NEW", listing: $d}]}')" POST /api/business/yacht-connections/$grant/imports \
  | jq -e --argjson d "$direct" '.results[0].outcome == "CLAIM_DRAFTED" and .results[0].listing == $d' > /dev/null
test "$(db "select count(*) from skp_vessel where name = 'Stub Cove' and status = 'ACTIVE'")" = 0
