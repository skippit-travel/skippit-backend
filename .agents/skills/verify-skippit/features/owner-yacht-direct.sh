# An owner lists their own yacht without any provider: they build a draft with photos, departures, rates and blocks, prove ownership, pass staff review, get booked and paid, and nobody else can see, change or publish the draft.
# touches: src/main/java/com/skippit/yacht/OwnerYachtsRest.java src/main/java/com/skippit/yacht/OwnerYachtService.java src/main/java/com/skippit/yacht/OwnerYachtResponse.java src/main/java/com/skippit/yacht/OwnerYachtDetailsDto.java src/main/java/com/skippit/yacht/OwnerScheduleDto.java src/main/java/com/skippit/yacht/OwnerRatesDto.java src/main/java/com/skippit/yacht/OwnerBlockDto.java src/main/java/com/skippit/yacht/OwnerYachtOptionsResponse.java
# touches: src/main/java/com/skippit/yacht/OwnershipReviewService.java src/main/java/com/skippit/yacht/OwnerYachtReviewsRest.java src/main/java/com/skippit/yacht/AdminYachtReviewsRest.java src/main/java/com/skippit/yacht/ProofDownload.java src/main/java/com/skippit/yacht/OwnershipReview.java src/main/java/com/skippit/yacht/YachtListingService.java src/main/java/com/skippit/yacht/YachtDetailsResponse.java src/main/java/com/skippit/yacht/YachtPhotos.java
# touches: src/main/java/com/skippit/storage/UploadFacade.java src/main/java/com/skippit/storage/UploadRest.java src/main/java/com/skippit/storage/SkippitFileService.java src/main/java/com/skippit/booking/Booking.java src/main/java/com/skippit/booking/BookingService.java src/main/java/com/skippit/payment/PayoutService.java src/main/resources/db/migration/V32__owner_yacht_publishing.sql
# covers: GET /api/business/listings/yachts, GET /api/business/listings/yachts/options, POST /api/business/listings/yachts, GET /api/business/listings/yachts/{yachtId}, PUT /api/business/listings/yachts/{yachtId}, PUT /api/business/listings/yachts/{yachtId}/schedules, PUT /api/business/listings/yachts/{yachtId}/rates, DELETE /api/business/listings/yachts/{yachtId}/rates, PUT /api/business/listings/yachts/{yachtId}/limits, POST /api/business/listings/yachts/{yachtId}/blocks, DELETE /api/business/listings/yachts/{yachtId}/blocks/{blockId}, POST /api/business/listings/yachts/{yachtId}/photos, PUT /api/business/listings/yachts/{yachtId}/photos, DELETE /api/business/listings/yachts/{yachtId}/photos/{photoId}, PUT /api/business/listings/yachts/{yachtId}/status, DELETE /api/business/listings/yachts/{yachtId}, POST /api/business/listings/yachts/{yachtId}/identity, GET /api/business/listings/yachts/{yachtId}/preview
# covers: GET /api/business/yacht-reviews, GET /api/business/yacht-reviews/{reviewId}, POST /api/business/yacht-reviews/{reviewId}/proofs, DELETE /api/business/yacht-reviews/{reviewId}/proofs/{fileId}, GET /api/business/yacht-reviews/{reviewId}/proofs/{fileId}, POST /api/business/yacht-reviews/{reviewId}/submit, POST /api/business/yacht-reviews/{reviewId}/withdraw
# covers: GET /api/admin/yacht-reviews, GET /api/admin/yacht-reviews/{reviewId}, GET /api/admin/yacht-reviews/{reviewId}/proofs/{fileId}, POST /api/admin/yacht-reviews/{reviewId}/approve, POST /api/admin/yacht-reviews/{reviewId}/reject
# expects: the editor offers the seeded categories, equipment, sail and steering types on a fresh database (OwnerYachtsRest.java: options; OwnerYachtService.java: options) -> Create a draft
# expects: a new listing is a private draft of the owner with an open listing review and the list of what it still misses, and it is neither searchable nor shown (OwnerYachtsRest.java: create, list, get; OwnerYachtService.java: create, list, missing) -> Create a draft
# expects: the owner saves the name, category, builder, model, specs, capacity, charter type with skipper, equipment and a description in English and Greek, and reads each back (OwnerYachtsRest.java: saveDetails; OwnerYachtService.java: saveDetails, model, response) -> Edit the listing
# expects: photos upload as images only, keep the owner's order and can be deleted (OwnerYachtsRest.java: addPhoto, orderPhotos, deletePhoto; OwnerYachtService.java: addPhoto, orderPhotos, deletePhoto; YachtPhotos.java: uploaded) -> Edit the listing
# expects: departures from an enabled shared point with local times, weekdays and minimum nights, EUR rates by date range that can be cleared again, stay limits and owner blocks from their first to their last blocked day (a single day too) are stored, and an unknown point is refused (OwnerYachtsRest.java: saveSchedules, saveRates, deleteRates, saveLimits, addBlock, deleteBlock; OwnerYachtService.java: saveSchedules, saveRates, deleteRates, saveLimits, addBlock, deleteBlock) -> Edit the listing
# expects: the owner previews their unpublished listing as guests will see it, in their language, while the public and other users get 404 (OwnerYachtsRest.java: preview; OwnerYachtService.java: preview) -> Edit the listing
# expects: another user, an unknown listing and a guessed file get 404 and change nothing; the public upload cannot store a proof and the generic media delete leaves a yacht photo alone (OwnerYachtService.java: requireOwned; OwnershipReviewService.java: requireOwned; UploadRest.java: upload; SkippitFileService.java: deleteForOwner) -> Refuse others
# expects: neither the owner nor an admin can publish an unreviewed listing (OwnerYachtService.java: changeStatus; YachtListingService.java: update, requireOwnerRules) -> Refuse others
# expects: submitting needs a proof and a complete listing; a submitted listing waits for review and cannot be edited until the owner withdraws it (OwnerYachtReviewsRest.java: submit, withdraw, addProof, deleteProof; OwnershipReviewService.java: submit, withdraw, addProof, deleteProof; OwnerYachtService.java: requireEditable) -> Submit for review
# expects: staff see the queue, the owner's evidence and the listing, download a proof that only the owner and staff can read, and an approval of an outdated revision is refused (AdminYachtReviewsRest.java: list, get, proof, approve; OwnerYachtReviewsRest.java: proof; OwnershipReviewService.java: queue, detail, adminProof, ownerProof, approve; ProofDownload.java: of) -> Staff review
# expects: a rejection carries its reason to the owner, a resubmission goes back to the queue, and the approval publishes the listing with who decided and when (AdminYachtReviewsRest.java: reject; OwnerYachtReviewsRest.java: list, get; OwnershipReviewService.java: reject, approve, decide) -> Staff review
# expects: the approved yacht is found in search, shows its Greek description, refuses the owner's blocked week, prices a week at seven nights of the owner's EUR rate, and takes a request with a message that reaches the owner as host, without any call to Nausys (YachtDetailsResponse.java: from; BookingService.java: create) -> Find and book
# expects: the owner approves and the paid trip is owed to the owner's own bank account once it ends, and the admin marks it paid to that account (Booking.java: payee, actionsFor; PayoutService.java: findAll, account, markPaid) -> Approve and pay
# expects: the owner of a published listing renames it only through a reviewed proposal with a proof: the listing keeps its name and stays on sale until staff approve, a second proposal waits for the first, rate edits while it waits do not block the approval, and a review keeps at most ten proofs (OwnerYachtsRest.java: proposeIdentity; OwnerYachtService.java: proposeIdentity, saveRates; OwnershipReviewService.java: submit, approve, addProof) -> Rename
# expects: the owner hides and relists the approved yacht, but cannot relist a yacht staff suspended, and an edit that leaves a yacht on sale incomplete is refused (OwnerYachtsRest.java: changeStatus; OwnerYachtService.java: changeStatus, changed) -> Hide and suspend
# expects: an unsubmitted draft without bookings can be deleted by its owner (OwnerYachtsRest.java: delete; OwnerYachtService.java: delete) -> Create a draft
# shares: marketplace: the stub's call counts, which prove the owner's listing never calls Nausys

p=voyd-$$
own=$p-own other=$p-other cust=$p-cust adm=$p-adm
stub="http://localhost:$NAUSYS_STUB_PORT"
files=$(mktemp -d)
yid="" spare=""

cleanup() {
  db "delete from skp_payout_option where user_fk = (select id from skp_user where email = '$own@example.test')" > /dev/null || true
  for id in $yid $spare; do
    db "update skp_product set status = 'DELETED' where id = $id; update skp_yacht set is_current = false where id = $id" > /dev/null || true
  done
  rm -rf "$files"
}

account $own business > /dev/null
account $other business > /dev/null
account $cust user > /dev/null
account $adm admin > /dev/null
curl -fsS "$stub/skippit-media/nausys/4001/main.png" -o "$files/boat.png"
printf '%%PDF-1.4\nregistration of %s\n%%%%EOF\n' "$p" > "$files/registration.pdf"
alimos=$(place ref "Alimos Marina")
listing() { api --as $own GET /api/business/listings/yachts/$yid; }
supplier_calls() { curl -fsS "$stub/stub/calls" | jq '[to_entries[] | select(.key | test("^(catalogue/|booking/|yachtReservation/v6/freeYachts)")) | .value] | add // 0'; }
details='{"name":"'$p' Wind","category":CAT,"builder":"'$p' Yards","model":"'$p' 38","cabins":3,"berths":6,"wc":2,"draught":1.9,"enginePower":30,"fuelTank":120,"waterTank":250,"sailType":SAIL,"steeringType":STEER,"maxPersons":6,"charterType":"SKIPPERED","descriptionEn":"A calm family boat.","descriptionEl":"Ήρεμο οικογενειακό σκάφος.","equipment":[{"id":GPS,"quantity":1},{"id":DINGHY,"quantity":2}]}'

step "Create a draft" "The owner reads the editor's options from the seeded data, creates a listing and finds a private draft with its open listing review and every missing part; it is neither shown nor searchable, and a second draft can be deleted again."
api --as $own GET /api/business/listings/yachts/options > "$EVIDENCE/options.json"
jq -e '([.categories[].name] | index("Sailing yacht")) and ([.equipment[].name] | index("GPS")) and (.sailTypes | length > 0) and (.steeringTypes | length > 0)' "$EVIDENCE/options.json" > /dev/null
details=${details/CAT/$(jq '.categories[] | select(.name == "Sailing yacht") | .id' "$EVIDENCE/options.json")}
details=${details/SAIL/$(jq '.sailTypes[0].id' "$EVIDENCE/options.json")}
details=${details/STEER/$(jq '.steeringTypes[0].id' "$EVIDENCE/options.json")}
details=${details/GPS/$(jq '.equipment[] | select(.name == "GPS") | .id' "$EVIDENCE/options.json")}
details=${details/DINGHY/$(jq '.equipment[] | select(.name == "Dinghy") | .id' "$EVIDENCE/options.json")}
yid=$(api --as $own POST /api/business/listings/yachts | jq -er .id)
listing | tee "$EVIDENCE/draft.json" | jq -e '.status == "DRAFT" and .review.kind == "LISTING" and .review.state == "DRAFT" and .identityEditable
  and (.missing | sort) == (["category","departures","description","maxPersons","name","photos","rates"] | sort) and all(.sources[]; .editable)' > /dev/null
api --as $own GET /api/business/listings/yachts | jq -e --argjson id "$yid" 'any(.[]; .id == $id and .status == "DRAFT" and .review == "DRAFT")' > /dev/null
api --expect 404 GET /api/product/yachts/$yid > /dev/null
spare=$(api --as $own POST /api/business/listings/yachts | jq -er .id)
api --as $own DELETE /api/business/listings/yachts/$spare > /dev/null
api --as $own --expect 404 GET /api/business/listings/yachts/$spare > /dev/null

step "Edit the listing" "The owner saves every detail, uploads three photos, puts the second first and deletes the third, departs from Alimos Marina on Saturdays for at least seven nights, prices May to October in EUR and clears a week again, limits stays to 7-14 days, blocks 26 June alone and unblocks it, and blocks 5-11 June 2027; an unknown departure point is refused, and the listing reads back every value with nothing missing. The owner previews the draft as guests will see it, in Greek, while the public still gets 404."
api --as $own --json "$details" PUT /api/business/listings/yachts/$yid > /dev/null
for n in 1 2 3; do api --as $own POST /api/business/listings/yachts/$yid/photos -F "file=@$files/boat.png;type=image/png" > /dev/null; done
photos=($(listing | jq -r '.photos[].id'))
test ${#photos[@]} = 3
api --as $own --json "{\"photos\":[${photos[1]},${photos[0]},${photos[2]}]}" PUT /api/business/listings/yachts/$yid/photos > /dev/null
api --as $own DELETE /api/business/listings/yachts/$yid/photos/${photos[2]} > /dev/null
api --as $own --expect 400 POST /api/business/listings/yachts/$yid/photos -F "file=@$files/registration.pdf;type=application/pdf" > /dev/null
api --as $own --expect 400 --json '[{"departure":"place:999999999","checkInTime":"17:00","checkOutTime":"09:00","checkInDays":["SATURDAY"],"checkOutDays":["SATURDAY"]}]' PUT /api/business/listings/yachts/$yid/schedules > /dev/null
api --as $own --json "[{\"departure\":\"$alimos\",\"checkInTime\":\"17:00\",\"checkOutTime\":\"09:00\",\"checkInDays\":[\"SATURDAY\"],\"checkOutDays\":[\"SATURDAY\"],\"minNights\":7}]" PUT /api/business/listings/yachts/$yid/schedules > /dev/null
api --as $own --json '{"from":"2027-05-01","to":"2027-10-31","amount":25000}' PUT /api/business/listings/yachts/$yid/rates | jq -e '.rates == [{"from":"2027-05-01","to":"2027-10-31","amount":25000}]' > /dev/null
api --as $own DELETE "/api/business/listings/yachts/$yid/rates?from=2027-10-01&to=2027-10-31" > /dev/null
api --as $own --json '{"minDays":7,"maxDays":14}' PUT /api/business/listings/yachts/$yid/limits > /dev/null
gone=$(api --as $own --json '{"from":"2027-06-26","to":"2027-06-26"}' POST /api/business/listings/yachts/$yid/blocks | jq -er '.blocks[] | select(.from == "2027-06-26" and .to == "2027-06-26") | .id')
api --as $own DELETE /api/business/listings/yachts/$yid/blocks/$gone > /dev/null
api --as $own --json '{"from":"2027-06-05","to":"2027-06-11"}' POST /api/business/listings/yachts/$yid/blocks > /dev/null
listing > "$EVIDENCE/edited.json"
jq -e --arg n "$p Wind" --arg b "$p Yards" --arg m "$p 38" --argjson want "$details" --arg a "$alimos" --argjson ph "[${photos[1]},${photos[0]}]" '
  .name == $n and .builder == $b and .model == $m and .category == $want.category and .cabins == 3 and .berths == 6 and .wc == 2
  and .draught == 1.9 and .enginePower == 30 and .fuelTank == 120 and .waterTank == 250 and .sailType == $want.sailType and .steeringType == $want.steeringType
  and .maxPersons == 6 and .charterType == "SKIPPERED" and .descriptionEn == "A calm family boat." and .descriptionEl == "Ήρεμο οικογενειακό σκάφος."
  and (.equipment | sort_by(.id)) == ($want.equipment | sort_by(.id)) and [.photos[].id] == $ph and all(.photos[]; .remote == false)
  and .schedules == [{"departure": .schedules[0].departure, "checkInTime":"17:00:00","checkOutTime":"09:00:00","checkInDays":["SATURDAY"],"checkOutDays":["SATURDAY"],"minNights":7,"weeklyRates":false}]
  and .schedules[0].departure.ref == $a and .rates == [{"from":"2027-05-01","to":"2027-09-30","amount":25000}] and .minDays == 7 and .maxDays == 14
  and [.blocks[] | {from, to}] == [{"from":"2027-06-05","to":"2027-06-11"}] and .missing == []' "$EVIDENCE/edited.json" > /dev/null
api --as $own GET "/api/business/listings/yachts/$yid/preview?locale=el" | tee "$EVIDENCE/preview.json" | jq -e --arg n "$p Wind" --arg a "$alimos" '
  .name == $n and .description == "Ήρεμο οικογενειακό σκάφος." and .maxPersons == 6 and (.images | length) == 2
  and [.departures[].departure.ref] == [$a] and .departures[0].minNights == 7 and (.trips // []) == []' > /dev/null
api --expect 404 GET /api/product/yachts/$yid > /dev/null

step "Refuse others" "Another business user gets 404 for the listing, its edits, photos, review and a guessed proof; the public upload refuses an ownership proof and the generic media delete leaves the yacht's photo alone; neither the owner nor an admin can publish the unreviewed listing, and nothing changes."
review=$(listing | jq -er .review.id)
before=$(listing | jq -c 'del(.review)')
api --as $other --expect 404 GET /api/business/listings/yachts/$yid > /dev/null
api --as $other --expect 404 GET /api/business/listings/yachts/$yid/preview > /dev/null
api --as $other --expect 404 --json "$details" PUT /api/business/listings/yachts/$yid > /dev/null
api --as $other --expect 404 POST /api/business/listings/yachts/$yid/photos -F "file=@$files/boat.png;type=image/png" > /dev/null
api --as $other --expect 404 DELETE /api/business/listings/yachts/$yid/photos/${photos[0]} > /dev/null
api --as $other --expect 404 GET /api/business/yacht-reviews/$review > /dev/null
api --as $other --expect 404 POST /api/business/yacht-reviews/$review/proofs -F "file=@$files/registration.pdf;type=application/pdf" > /dev/null
api --as $other --expect 404 GET /api/business/yacht-reviews/$review/proofs/${photos[0]} > /dev/null
api --as $own --expect 404 GET /api/business/listings/yachts/999999999 > /dev/null
api --as $own --expect 4.. POST /api/media -F "file=@$files/registration.pdf;type=application/pdf" -F uploadType=OWNERSHIP_PROOF -F owner=$yid > /dev/null
api --as $own DELETE /api/media/${photos[0]} > /dev/null
api --as $own --expect 409 --json '{"status":"ACTIVE"}' PUT /api/business/listings/yachts/$yid/status > /dev/null
own_id=$(db "select id from skp_user where email = '$own@example.test'")
api --as $adm GET /api/admin/yachts | jq -c --argjson id "$yid" '.[] | select(.id == $id) | {status: "ACTIVE", manager, owner, charterType, maxPersons, specsSource, presentationSource, bookingSource}' > "$files/admin.json"
api --as $adm --expect 409 --json "$(cat "$files/admin.json")" PUT /api/admin/yachts/$yid > /dev/null
api --as $adm --expect 409 --json "$(jq -c --argjson o "$(db "select id from skp_user where email = '$other@example.test'")" '.status = "DRAFT" | .owner = $o' "$files/admin.json")" PUT /api/admin/yachts/$yid > /dev/null
test "$(listing | jq -c 'del(.review)')" = "$before"

step "Submit for review" "Submitting without a proof answers 409; the owner uploads a registration PDF and a photo of the deed, removes the photo again and submits: the listing waits for review and edits answer 409 until the owner withdraws it; then the owner submits again."
api --as $own --expect 409 --json '{"note":"Please check"}' POST /api/business/yacht-reviews/$review/submit | jq -e '.message | contains("proof")' > /dev/null
proof=$(api --as $own POST /api/business/yacht-reviews/$review/proofs -F "file=@$files/registration.pdf;type=application/pdf;filename=registration.pdf" | jq -er '.proofs[0].id')
deed=$(api --as $own POST /api/business/yacht-reviews/$review/proofs -F "file=@$files/boat.png;type=image/png;filename=deed.png" | jq -er '.proofs[1].id')
api --as $own DELETE /api/business/yacht-reviews/$review/proofs/$deed | jq -e '[.proofs[].name] == ["registration.pdf"]' > /dev/null
api --as $own --json '{"note":"Registration attached"}' POST /api/business/yacht-reviews/$review/submit | jq -e '.state == "PENDING" and .note == "Registration attached"' > /dev/null
listing | jq -e '.status == "PENDING" and .review.state == "PENDING"' > /dev/null
api --as $own --expect 409 --json "$details" PUT /api/business/listings/yachts/$yid | jq -e '.message | contains("withdraw")' > /dev/null
api --as $own --expect 409 --json '{"from":"2027-07-10","to":"2027-07-17"}' POST /api/business/listings/yachts/$yid/blocks > /dev/null
api --as $own --expect 409 POST /api/business/yacht-reviews/$review/proofs -F "file=@$files/boat.png;type=image/png" > /dev/null
api --as $own POST /api/business/yacht-reviews/$review/withdraw | jq -e '.state == "DRAFT"' > /dev/null
listing | jq -e '.status == "DRAFT"' > /dev/null
api --as $own POST /api/business/yacht-reviews/$review/submit | jq -e '.state == "PENDING"' > /dev/null

step "Staff review" "The admin finds the listing in the queue with its note and proof, downloads the proof (as does the owner, while another user gets 404), and an approval of an older revision answers 409. The admin rejects with a reason the owner reads; the owner resubmits and the admin approves: the listing is published and the review records who submitted, rejected and approved it and when."
api --as $adm GET /api/admin/yacht-reviews | jq -e --argjson r "$review" --arg n "$p Wind" 'any(.[]; .id == $r and .kind == "LISTING" and .listingName == $n)' > /dev/null
api --as $adm GET /api/admin/yacht-reviews/$review > "$EVIDENCE/review-detail.json"
jq -e --arg e "$own@example.test" '.review.state == "PENDING" and .ownerEmail == $e and .manager == "OWNER" and .stale == false and .revision == .submittedRevision
  and [.review.proofs[].name] == ["registration.pdf"] and .listing.missing == []' "$EVIDENCE/review-detail.json" > /dev/null
revision=$(jq .revision "$EVIDENCE/review-detail.json")
api --as $adm GET /api/admin/yacht-reviews/$review/proofs/$proof -D "$files/headers" > "$files/downloaded.pdf"
cmp "$files/downloaded.pdf" "$files/registration.pdf"
grep -qi '^cache-control: no-store' "$files/headers"
grep -qi '^content-disposition: attachment; filename="registration.pdf"' "$files/headers"
api --as $own GET /api/business/yacht-reviews/$review/proofs/$proof | cmp - "$files/registration.pdf"
api --as $other --expect 404 GET /api/business/yacht-reviews/$review/proofs/$proof > /dev/null
api --as $own --expect 403 GET /api/admin/yacht-reviews/$review > /dev/null
api --as $adm --expect 409 --json "{\"revision\":$((revision - 1))}" POST /api/admin/yacht-reviews/$review/approve > /dev/null
api --as $adm --expect 400 --json '{"reason":" "}' POST /api/admin/yacht-reviews/$review/reject > /dev/null
api --as $adm --json '{"reason":"The registration does not name you"}' POST /api/admin/yacht-reviews/$review/reject | jq -e '.review.state == "REJECTED" and .listingStatus == "REJECTED"' > /dev/null
api --as $own GET /api/business/yacht-reviews/$review | jq -e '.state == "REJECTED" and .reason == "The registration does not name you"' > /dev/null
api --as $own GET /api/business/yacht-reviews | jq -e --argjson r "$review" 'any(.[]; .id == $r and .state == "REJECTED")' > /dev/null
listing | jq -e '.status == "REJECTED"' > /dev/null
api --as $own POST /api/business/yacht-reviews/$review/submit > /dev/null
revision=$(api --as $adm GET /api/admin/yacht-reviews/$review | jq .revision)
api --as $adm --json "{\"revision\":$revision}" POST /api/admin/yacht-reviews/$review/approve > "$EVIDENCE/approved.json"
jq -e --arg o "Verify $own" --arg a "Verify $adm" '.review.state == "APPROVED" and .listingStatus == "ACTIVE"
  and [.review.events[] | .action + " " + .actor] == ["SUBMITTED " + $o, "WITHDRAWN " + $o, "SUBMITTED " + $o, "REJECTED " + $a, "SUBMITTED " + $o, "APPROVED " + $a]
  and .review.decidedAt != null' "$EVIDENCE/approved.json" > /dev/null
test "$(db "select (select email from skp_user where id = decided_by_fk) from skp_ownership_review where id = $review")" = "$adm@example.test"
api --as $adm --expect 409 --json "{\"revision\":$revision}" POST /api/admin/yacht-reviews/$review/approve > /dev/null

step "Find and book" "A visitor finds the yacht in a search of Athens and reads its Greek description; the customer cannot book the owner's blocked week, is offered 12-19 June 2027 at seven nights of 250 EUR, then requests it with a message. The booking waits for approval, names the owner as host and has no supplier, the owner sees it with approve and reject actions in their bookings and the conversation, and Nausys got no call for any of it."
calls=$(supplier_calls)
api GET "/api/search/yachts?size=100&place=$(place ref Athens)" | jq -e --argjson id "$yid" 'any(.content[]; .id == $id)' > /dev/null
api GET "/api/product/yachts/$yid?locale=el" | tee "$EVIDENCE/public.json" | jq -e '.description == "Ήρεμο οικογενειακό σκάφος." and .charterType == "SKIPPERED"' > /dev/null
api --as $cust --expect 404 GET "/api/bookings/overview?product=$yid&from=2027-06-05&to=2027-06-12&guests=4" > /dev/null
api --as $cust GET "/api/bookings/overview?product=$yid&from=2027-06-12&to=2027-06-19&guests=4" | jq -e '.offer.amount == 175000' > /dev/null
quote=$(yacht quote $cust "$yid" 2027-06-12 2027-06-19 4)
booking=$(api --as $cust --expect 201 --json "$(jq -nc --argjson y "$yid" --arg q "$quote" '{product: $y, from: "2027-06-12", to: "2027-06-19", guests: 4, quote: $q, message: "Can we board early?"}')" POST /api/bookings | jq -er .bookingId)
test "$(db "select (select email from skp_user where id = host_fk) || ' ' || coalesce(booking_connection_fk::text, 'local') || ' ' || book_status from skp_booking where id = $booking")" = "$own@example.test local APPROVAL_PENDING"
api --as $own GET /api/business/bookings/$booking | jq -e '.bookStatus == "APPROVAL_PENDING" and (.actions | index("APPROVE")) and (.actions | index("REJECT"))' > /dev/null
api --as $own GET /api/conversations | jq -e --argjson b "$booking" 'any(.content[]; .booking.id == $b and .lastMessage.content == "Can we board early?")' > /dev/null
api --as $other --expect 404 GET /api/business/bookings/$booking > /dev/null
test "$(supplier_calls)" = "$calls"
echo "Nausys catalogue, quote and booking calls: before $calls, after $(supplier_calls)" > "$EVIDENCE/supplier-calls.txt"

step "Approve and pay" "The owner approves, the customer pays and Braintree settles the payment; once the trip has ended (its dates moved into the past) the admin's payouts owe it to the owner's own bank account, and the admin marks it paid to that account."
api --as $own PUT /api/bookings/$booking/approve | jq -e '.bookStatus == "APPROVED"' > /dev/null
api --as $cust POST "/api/payments/braintree/checkout?bookingId=$booking&nonce=stub-tx-$p" > /dev/null
curl -sf -X POST "localhost:$BRAINTREE_STUB_PORT/settled/$p" > /dev/null
settled() { test "$(db "select payment_settled_at is not null from skp_booking where id = $booking")" = t; }
wait_for 20 settled
db "update skp_booking set date_from = current_date - 9, date_to = current_date - 2 where id = $booking" > /dev/null
api --as $own --expect 201 --json '{"type":"BANK_ACCOUNT","holderName":"Owner Holder","bankName":"Verify Bank","swift":"VRFYGRAA","iban":"GR1601101250000000012300695"}' POST /api/settings/payouts > /dev/null
api --as $adm GET /api/admin/payouts | jq -c --argjson b "$booking" '.[] | select(.bookingId == $b)' | tee "$EVIDENCE/payout.json" \
  | jq -e --arg e "$own@example.test" '.ownerEmail == $e and .due and .holderName == "Owner Holder" and .iban == "GR1601101250000000012300695"' > /dev/null
api --as $adm --json "$(jq -c '{amount, iban}' "$EVIDENCE/payout.json")" PUT /api/admin/payouts/$booking > /dev/null
api --as $adm GET /api/admin/payouts | jq -e --argjson b "$booking" '.[] | select(.bookingId == $b) | .paidAt != null and .iban == "GR1601101250000000012300695"' > /dev/null

step "Rename" "The owner proposes to rename the published yacht to Breeze; submitting needs a proof, an eleventh proof is refused and not kept, and while staff review it the owner changes a rate, the yacht keeps its name and stays in search, and another proposal is refused. Staff approve and the yacht is called Breeze."
identity=$(jq -c --arg n "$p Breeze" '{name: $n, category, builder, model}' <<< "$details")
rename=$(api --as $own --json "$identity" POST /api/business/listings/yachts/$yid/identity | jq -er --arg n "$p Breeze" 'select(.kind == "IDENTITY" and .state == "DRAFT" and .proposal.name == $n) | .id')
api --as $own --expect 409 POST /api/business/yacht-reviews/$rename/submit > /dev/null
for n in $(seq 10); do api --as $own POST /api/business/yacht-reviews/$rename/proofs -F "file=@$files/registration.pdf;type=application/pdf;filename=registration-$n.pdf" > /dev/null; done
api --as $own --expect 409 POST /api/business/yacht-reviews/$rename/proofs -F "file=@$files/registration.pdf;type=application/pdf;filename=$p-eleventh.pdf" | jq -e '.message | contains("at most 10")' > /dev/null
test "$(db "select count(*) from skp_file where original_filename = '$p-eleventh.pdf'")" = 0
api --as $own POST /api/business/yacht-reviews/$rename/submit | jq -e '.state == "PENDING"' > /dev/null
api --as $own --json '{"from":"2027-11-01","to":"2027-11-30","amount":18000}' PUT /api/business/listings/yachts/$yid/rates > /dev/null
api --as $own --expect 409 --json "$identity" POST /api/business/listings/yachts/$yid/identity > /dev/null
listing | jq -e --arg n "$p Wind" '.name == $n and .status == "ACTIVE"' > /dev/null
api GET "/api/search/yachts?size=100&place=$(place ref Athens)" | jq -e --argjson id "$yid" 'any(.content[]; .id == $id)' > /dev/null
revision=$(api --as $adm GET /api/admin/yacht-reviews/$rename | jq -er 'select(.review.kind == "IDENTITY") | .revision')
api --as $adm --json "{\"revision\":$revision}" POST /api/admin/yacht-reviews/$rename/approve | jq -e '.review.state == "APPROVED"' > /dev/null
listing | tee "$EVIDENCE/renamed.json" | jq -e --arg n "$p Breeze" '.name == $n and .status == "ACTIVE"' > /dev/null

step "Hide and suspend" "Removing every departure of the yacht on sale is refused; the owner hides the yacht, which leaves search, can then remove and restore its departures, and relists it; an admin suspends it and the owner can no longer relist it."
api --as $own --expect 409 --json '[]' PUT /api/business/listings/yachts/$yid/schedules | jq -e '.message == "A listing on sale needs its departures: hide it first"' > /dev/null
listing | jq -e '(.schedules | length) == 1 and .status == "ACTIVE"' > /dev/null
api --as $own --json '{"status":"HIDDEN"}' PUT /api/business/listings/yachts/$yid/status | jq -e '.status == "HIDDEN"' > /dev/null
schedules=$(listing | jq -c '[.schedules[] | {departure: .departure.ref, checkInTime, checkOutTime, checkInDays, checkOutDays, minNights}]')
api --as $own --json '[]' PUT /api/business/listings/yachts/$yid/schedules | jq -e '.schedules == []' > /dev/null
api --as $own --json "$schedules" PUT /api/business/listings/yachts/$yid/schedules | jq -e '(.schedules | length) == 1' > /dev/null
api GET "/api/search/yachts?size=100&place=$(place ref Athens)" | jq -e --argjson id "$yid" 'all(.content[]; .id != $id)' > /dev/null
api --as $own --json '{"status":"ACTIVE"}' PUT /api/business/listings/yachts/$yid/status | jq -e '.status == "ACTIVE"' > /dev/null
api --as $adm GET /api/admin/yachts | jq -c --argjson id "$yid" '.[] | select(.id == $id) | {status: "DISABLED", manager, owner, charterType, maxPersons, specsSource, presentationSource, bookingSource}' > "$files/admin.json"
api --as $adm --json "$(cat "$files/admin.json")" PUT /api/admin/yachts/$yid > /dev/null
api --as $own --expect 409 --json '{"status":"ACTIVE"}' PUT /api/business/listings/yachts/$yid/status > /dev/null
listing | jq -e '.status == "DISABLED"' > /dev/null
