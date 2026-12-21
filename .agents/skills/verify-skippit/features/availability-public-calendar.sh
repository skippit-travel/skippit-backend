# A visitor reads which dates a skipper can be booked and gets a priced offer for a date range.
# touches: src/main/java/com/skippit/availability/AvailabilityRest.java src/main/java/com/skippit/availability/GenericAvailabilityService.java src/main/java/com/skippit/availability/AvailabilityDateSpecification.java src/main/java/com/skippit/booking/BookingService.java src/main/java/com/skippit/booking/Offer.java src/main/java/com/skippit/booking/OfferResponse.java src/main/java/com/skippit/availability/ProductAvailabilityService.java
# covers: GET /api/availability, GET /api/availability/check/{id}
# expects: a skipper's open dates are listed, and an unknown product or a yacht, whose calendar is its own, answers 404 (AvailabilityRest.java: get, requireCrew; GenericAvailabilityService.java: fetchAvailability) -> List open dates
# expects: a request without the product parameter is refused with 400 (AvailabilityRest.java: get) -> List open dates
# expects: a booked date is left out of the open dates, and the check-out day stays open (GenericAvailabilityService.java: fetchAvailability) -> Skip booked dates
# expects: a booking that is canceled or not active does not hide a date (GenericAvailabilityService.java: fetchAvailability) -> Skip booked dates
# expects: the offer of a date range adds each day's amount, then a percentage commission, then VAT on both, with no sign-in (AvailabilityRest.java: get; BookingService.java: createOffer; Offer.java: of, forDates, commission) -> Quote percentage
# expects: a fixed commission is added whole to the offer (Offer.java: commission) -> Quote fixed commission
# expects: with a commission of zero the offer carries no commission (Offer.java: commission) -> Quote without commission
# expects: a range shorter than the skipper's minimum days gets no offer (GenericAvailabilityService.java: pricedDates; BookingService.java: createOffer) -> Quote limits
# expects: a range longer than the skipper's maximum days gets no offer (GenericAvailabilityService.java: pricedDates; BookingService.java: createOffer) -> Quote limits
# expects: a range at the minimum and at the maximum days still gets an offer (GenericAvailabilityService.java: pricedDates) -> Quote limits
# expects: a range with no open date gets no offer, and an unknown product or a yacht answers 404 (GenericAvailabilityService.java: pricedDates; AvailabilityRest.java: requireCrew; Offer.java: forDates) -> Quote gaps
# expects: a range with a booked day gets no offer, while a free range beside it does (GenericAvailabilityService.java: pricedDates) -> Skip booked dates
# expects: the check without from and to is refused with 400 (AvailabilityRest.java: get) -> Quote gaps
# shares: marketplace: changes the site-wide commission and VAT, which every offer reads

skipper=""
before=""
settings_id=""
cleanup() {
  if [[ -n "$before" ]]; then
    api --as verify-avail-pub-admin --json "$(jq -c --argjson id "${settings_id:-null}" '. + {id: $id}' <<< "$before")" PUT /api/admin/settings > /dev/null || true
  fi
  [[ -n "$skipper" ]] || return 0
  db "delete from skp_booking where product_fk = $skipper; delete from skp_availability_date where availability_fk in (select id from skp_availability where product_fk = $skipper); delete from skp_availability where product_fk = $skipper; update skp_product set status = 'DELETED' where id = $skipper" > /dev/null || true
}

owner=verify-avail-pub-owner
admin=verify-avail-pub-admin
owner_id=$(account $owner business)
account $admin admin > /dev/null
skipper=$(api --as $owner POST /api/business/listings/skippers | jq -er .id)
base=/api/business/listings/skippers/$skipper/availability
api --as $owner --json '{"requireApproval":true}' POST $base > /dev/null
api --as $owner POST "$base/dates?startDate=2027-03-01T00:00:00&endDate=2027-03-03T00:00:00&amount=100&discount=0" > /dev/null
api --as $owner POST "$base/dates?startDate=2027-03-04T00:00:00&endDate=2027-03-05T00:00:00&amount=150" > /dev/null
before=$(api --as $admin GET /api/admin/settings)
settings_id=$(db "select id from skp_settings order by id limit 1")
set_commission() {
  api --as $admin --json "$(jq -c --argjson id "${settings_id:-null}" --argjson type "$1" --argjson commission "$2" '. + {id: $id, vat: 21, commission: $commission, commissionType: $type}' <<< "$before")" PUT /api/admin/settings > /dev/null
  settings_id=$(db "select id from skp_settings order by id limit 1")
}

step "List open dates" "A visitor lists a skipper's open dates; all five calendar dates come back, an unknown product and a yacht answer 404, and a missing product parameter is a 400."
list=$(api GET "/api/availability?product=$skipper")
echo "$list" > "$EVIDENCE/dates.json"
jq -e 'sort == ["2027-03-01","2027-03-02","2027-03-03","2027-03-04","2027-03-05"]' <<< "$list" > /dev/null
api --expect 404 GET "/api/availability?product=999999999" > /dev/null
api --expect 404 GET "/api/availability?product=$(yacht nausys 4001)" > /dev/null
api --expect 400 GET /api/availability > /dev/null

step "Quote percentage" "A visitor asks for 2 to 5 March: amounts 100+100+150, 8% commission and 21% VAT give 350, 28, 79 and 457."
set_commission '"PERCENTAGE"' 8
quote=$(api GET "/api/availability/check/$skipper?from=2027-03-02&to=2027-03-05")
echo "$quote" > "$EVIDENCE/quote-percentage.json"
jq -e '.offer == {amount: 350, commission: 28, vat: 79, total: 457}' <<< "$quote" > /dev/null

step "Quote fixed commission" "With a fixed commission of 5 the same range costs 350, 5, 74 and 429."
set_commission '"FIXED"' 5
quote=$(api GET "/api/availability/check/$skipper?from=2027-03-02&to=2027-03-05")
echo "$quote" > "$EVIDENCE/quote-fixed.json"
jq -e '.offer == {amount: 350, commission: 5, vat: 74, total: 429}' <<< "$quote" > /dev/null

step "Quote without commission" "With a commission of zero the offer has commission 0: 350, 0, 73 and 423."
set_commission '"PERCENTAGE"' 0
quote=$(api GET "/api/availability/check/$skipper?from=2027-03-02&to=2027-03-05")
echo "$quote" > "$EVIDENCE/quote-none.json"
jq -e '.offer == {amount: 350, commission: 0, vat: 73, total: 423}' <<< "$quote" > /dev/null
set_commission '"PERCENTAGE"' 8

step "Quote limits" "With a minimum of 2 and a maximum of 3 days, 1 and 4 days get no offer, while 2 and 3 days get one."
api --as $owner --json '{"minDays":2,"maxDays":3,"requireApproval":true}' POST $base > /dev/null
test "$(api GET "/api/availability/check/$skipper?from=2027-03-01&to=2027-03-02" | jq -c .offer)" = "null"
test "$(api GET "/api/availability/check/$skipper?from=2027-03-01&to=2027-03-05" | jq -c .offer)" = "null"
api GET "/api/availability/check/$skipper?from=2027-03-01&to=2027-03-03" | jq -e '.offer.amount == 200' > /dev/null
api GET "/api/availability/check/$skipper?from=2027-03-01&to=2027-03-04" | jq -e '.offer.amount == 300' > /dev/null
api --as $owner --json '{"requireApproval":true}' POST $base > /dev/null

step "Quote gaps" "Days outside the calendar get no offer, an unknown product and a yacht answer 404, and a request without dates is a 400."
test "$(api GET "/api/availability/check/$skipper?from=2027-03-10&to=2027-03-12" | jq -c .offer)" = "null"
api --expect 404 GET "/api/availability/check/999999999?from=2027-03-01&to=2027-03-03" > /dev/null
api --expect 404 GET "/api/availability/check/$(yacht nausys 4001)?from=2027-06-05&to=2027-06-07" > /dev/null
api --expect 400 GET "/api/availability/check/$skipper" > /dev/null

step "Skip booked dates" "An approved booking on 2 March hides that date and blocks quotes through it; a canceled booking on 4 March changes nothing."
db "insert into skp_booking (id, product_fk, user_fk, status, book_status, date_from, date_to) values (nextval('skp_booking_seq'), $skipper, $owner_id, 'ACTIVE', 'APPROVED', '2027-03-02', '2027-03-03'), (nextval('skp_booking_seq'), $skipper, $owner_id, 'ACTIVE', 'CANCELED', '2027-03-04', '2027-03-05'), (nextval('skp_booking_seq'), $skipper, $owner_id, 'DELETED', 'APPROVED', '2027-03-05', '2027-03-06')" > /dev/null
list=$(api GET "/api/availability?product=$skipper")
echo "$list" > "$EVIDENCE/dates-with-booking.json"
jq -e 'sort == ["2027-03-01","2027-03-03","2027-03-04","2027-03-05"]' <<< "$list" > /dev/null
test "$(api GET "/api/availability/check/$skipper?from=2027-03-01&to=2027-03-03" | jq -c .offer)" = "null"
api GET "/api/availability/check/$skipper?from=2027-03-03&to=2027-03-05" | jq -e '.offer.amount == 250' > /dev/null
