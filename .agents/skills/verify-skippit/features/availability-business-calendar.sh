# A skipper sets the minimum and maximum booking days and the priced dates of their calendar, and clears a range of days or all the future dates.
# touches: src/main/java/com/skippit/availability/BusinessAvailabilityRest.java src/main/java/com/skippit/availability/AvailabilityService.java src/main/java/com/skippit/availability/AvailabilityResponse.java src/main/java/com/skippit/availability/AvailabilityDateResponse.java src/main/java/com/skippit/availability/TransformAvailability.java src/main/java/com/skippit/availability/TransformAvailabilityDate.java src/main/java/com/skippit/listing/SkippersListingFacade.java src/main/java/com/skippit/availability/AvailabilityDateRepository.java
# covers: GET /api/business/listings/skippers/{skipperId}/availability, POST /api/business/listings/skippers/{skipperId}/availability, POST /api/business/listings/skippers/{skipperId}/availability/dates, DELETE /api/business/listings/skippers/{skipperId}/availability/dates, DELETE /api/business/listings/skippers/{skipperId}/availability
# expects: a new skipper's calendar reads with approval required, no day limits and no dates (BusinessAvailabilityRest.java: get; SkippersListingFacade.java: getAvailability) -> Read calendar
# expects: a skipper without a calendar row reads a default calendar that requires approval (SkippersListingFacade.java: getAvailability) -> Rebuild missing calendar
# expects: the owner saves minimum days, maximum days and approval, and reads each back (BusinessAvailabilityRest.java: post; SkippersListingFacade.java: saveAvailabilityOptions) -> Save options
# expects: saving options for a skipper without a calendar row creates it (SkippersListingFacade.java: saveAvailabilityOptions) -> Rebuild missing calendar
# expects: the owner prices every day from a start to an end date inclusive with an amount and a discount, and each day answers its final amount (BusinessAvailabilityRest.java: post; SkippersListingFacade.java: replaceAvailabilityDates) -> Price dates
# expects: a day priced without a discount has the amount as its final amount (BusinessAvailabilityRest.java: post) -> Price dates
# expects: pricing days again replaces the earlier prices of those days and keeps the other days (SkippersListingFacade.java: replaceAvailabilityDates) -> Reprice dates
# expects: pricing days for a skipper without a calendar row creates it (SkippersListingFacade.java: replaceAvailabilityDates) -> Rebuild missing calendar
# expects: an amount of zero or less is refused with 400 and changes no day (BusinessAvailabilityRest.java: post) -> Refuse bad amount
# expects: a discount below 0 or above 100 percent is refused with 400 and changes no day (BusinessAvailabilityRest.java: post) -> Refuse bad amount
# expects: the owner clears the prices of a range of days, start and end included, and keeps the other days (BusinessAvailabilityRest.java: delete; SkippersListingFacade.java: deleteAvailabilityDates) -> Clear range
# expects: the calendar shows only today's and later dates, while past dates stay stored (SkippersListingFacade.java: getAvailability) -> Hide past dates
# expects: another business account gets 404 when reading the calendar (SkippersListingFacade.java: getAvailability) -> Refuse other owner
# expects: another business account gets 404 when saving options (SkippersListingFacade.java: saveAvailabilityOptions) -> Refuse other owner
# expects: another business account gets 404 when pricing dates (SkippersListingFacade.java: replaceAvailabilityDates) -> Refuse other owner
# expects: another business account gets 404 when clearing a range of days, and nothing is deleted (SkippersListingFacade.java: deleteAvailabilityDates) -> Refuse other owner
# expects: another business account gets 404 when clearing dates, and nothing is deleted (SkippersListingFacade.java: deleteFutureAvailabilityDates) -> Refuse other owner
# expects: a caller without a token is refused with 403 (SecurityConfig.java: securityFilterChain) -> Refuse other owner
# expects: clearing deletes today's and later dates, keeps past dates and keeps the day limits and approval (BusinessAvailabilityRest.java: delete; SkippersListingFacade.java: deleteFutureAvailabilityDates) -> Clear future dates

skipper=""
cleanup() {
  [[ -n "$skipper" ]] || return 0
  db "delete from skp_availability_date where availability_fk in (select id from skp_availability where product_fk = $skipper); delete from skp_availability where product_fk = $skipper; update skp_product set status = 'DELETED' where id = $skipper" > /dev/null || true
}

owner=verify-avail-biz-owner
other=verify-avail-biz-other
account $owner business > /dev/null
account $other business > /dev/null
skipper=$(api --as $owner POST /api/business/listings/skippers | jq -er .id)
base=/api/business/listings/skippers/$skipper/availability
count() { db "select count(*) from skp_availability_date d join skp_availability a on a.id = d.availability_fk where a.product_fk = $skipper"; }

step "Read calendar" "The owner opens the calendar of a new skipper; it requires approval and has no limits and no dates."
cal=$(api --as $owner GET $base)
echo "$cal" > "$EVIDENCE/calendar-new.json"
jq -e '.id != null and .requireApproval == true and .minDays == null and .maxDays == null and .dates == null' <<< "$cal" > /dev/null

step "Save options" "The owner saves 2 minimum days, 9 maximum days and no approval; the response, the calendar and the row show them."
saved=$(api --as $owner --json '{"minDays":2,"maxDays":9,"requireApproval":false}' POST $base)
echo "$saved" > "$EVIDENCE/options-saved.json"
jq -e '.minDays == 2 and .maxDays == 9 and .requireApproval == false' <<< "$saved" > /dev/null
api --as $owner GET $base | jq -e '.minDays == 2 and .maxDays == 9 and .requireApproval == false' > /dev/null
test "$(db "select min_days, max_days, require_approval from skp_availability where product_fk = $skipper")" = "2|9|f"

step "Price dates" "The owner prices 1 to 5 April at 120 with a 25% discount (final 90), and 10 April at 60 with no discount; seven days are stored."
priced=$(api --as $owner POST "$base/dates?startDate=2027-04-01T00:00:00&endDate=2027-04-05T00:00:00&amount=120&discount=25")
echo "$priced" > "$EVIDENCE/dates-priced.json"
jq -e 'length == 5 and (map(.date) == ["2027-04-01","2027-04-02","2027-04-03","2027-04-04","2027-04-05"]) and all(.amount == 120 and .discount == 25 and .amountFinal == 90)' <<< "$priced" > /dev/null
plain=$(api --as $owner POST "$base/dates?startDate=2027-04-10T00:00:00&endDate=2027-04-10T00:00:00&amount=60")
jq -e 'length == 1 and .[0].amount == 60 and .[0].discount == null and .[0].amountFinal == 60' <<< "$plain" > /dev/null
test "$(count)" = "6"
test "$(db "select count(*), min(amount), max(amount), max(discount) from skp_availability_date d join skp_availability a on a.id = d.availability_fk where a.product_fk = $skipper and d.date between '2027-04-01' and '2027-04-05'")" = "5|120|120|25"

step "Reprice dates" "Pricing 3 to 7 April at 80 replaces 3 to 5 April and keeps 1 and 2 April and 10 April."
api --as $owner POST "$base/dates?startDate=2027-04-03T00:00:00&endDate=2027-04-07T00:00:00&amount=80" > /dev/null
cal=$(api --as $owner GET $base)
echo "$cal" > "$EVIDENCE/calendar-repriced.json"
jq -e '(.dates | map({(.date): .amount}) | add) == {"2027-04-01":120,"2027-04-02":120,"2027-04-03":80,"2027-04-04":80,"2027-04-05":80,"2027-04-06":80,"2027-04-07":80,"2027-04-10":60}
  and (.dates | length) == 8 and .dates[0].discount == 25 and .dates[2].discount == null' <<< "$cal" > /dev/null
test "$(count)" = "8"

step "Refuse bad amount" "An amount of 0 or -5, and a discount of -1 or 101, each get 400, and the stored days stay as they were."
api --as $owner --expect 400 POST "$base/dates?startDate=2027-05-01T00:00:00&endDate=2027-05-03T00:00:00&amount=0" > /dev/null
api --as $owner --expect 400 POST "$base/dates?startDate=2027-05-01T00:00:00&endDate=2027-05-03T00:00:00&amount=-5" > /dev/null
api --as $owner --expect 400 POST "$base/dates?startDate=2027-05-01T00:00:00&endDate=2027-05-03T00:00:00&amount=100&discount=-1" > /dev/null
api --as $owner --expect 400 POST "$base/dates?startDate=2027-05-01T00:00:00&endDate=2027-05-03T00:00:00&amount=100&discount=101" > /dev/null
test "$(count)" = "8"

step "Hide past dates" "Pricing 1 to 3 January 2020 answers three days, but the calendar lists only the eight future days."
past=$(api --as $owner POST "$base/dates?startDate=2020-01-01T00:00:00&endDate=2020-01-03T00:00:00&amount=40")
jq -e 'length == 3' <<< "$past" > /dev/null
test "$(count)" = "11"
cal=$(api --as $owner GET $base)
echo "$cal" > "$EVIDENCE/calendar-no-past.json"
jq -e '(.dates | length) == 8 and all(.dates[]; .date >= "2027-01-01")' <<< "$cal" > /dev/null

step "Refuse other owner" "Another business account gets 404 on all five calls and deletes nothing; a caller with no token gets 403."
api --as $other --expect 404 GET $base > /dev/null
api --as $other --expect 404 --json '{"minDays":1}' POST $base > /dev/null
api --as $other --expect 404 POST "$base/dates?startDate=2027-06-01T00:00:00&endDate=2027-06-02T00:00:00&amount=10" > /dev/null
api --as $other --expect 404 DELETE "$base/dates?startDate=2027-04-01T00:00:00&endDate=2027-04-10T00:00:00" > /dev/null
api --as $other --expect 404 DELETE $base > /dev/null
api --expect 403 GET $base > /dev/null
test "$(count)" = "11"
test "$(db "select min_days from skp_availability where product_fk = $skipper")" = "2"

step "Clear range" "The owner clears 2 to 4 April; those three days go, and 1 April and 5 to 10 April stay."
api --as $owner DELETE "$base/dates?startDate=2027-04-02T00:00:00&endDate=2027-04-04T00:00:00" > /dev/null
cal=$(api --as $owner GET $base)
echo "$cal" > "$EVIDENCE/calendar-range-cleared.json"
jq -e '(.dates | map(.date)) == ["2027-04-01","2027-04-05","2027-04-06","2027-04-07","2027-04-10"]' <<< "$cal" > /dev/null
test "$(count)" = "8"

step "Clear future dates" "The owner clears the calendar; the five future days left go, the three past days stay, and the options stay."
api --as $owner DELETE $base > /dev/null
cal=$(api --as $owner GET $base)
echo "$cal" > "$EVIDENCE/calendar-cleared.json"
jq -e '.dates == null and .minDays == 2 and .maxDays == 9 and .requireApproval == false' <<< "$cal" > /dev/null
test "$(count)" = "3"
test "$(db "select count(*) from skp_availability_date d join skp_availability a on a.id = d.availability_fk where a.product_fk = $skipper and d.date >= current_date")" = "0"

step "Rebuild missing calendar" "With the calendar row gone, reading gives a default calendar, saving options creates the row, and so does pricing days."
db "delete from skp_availability_date where availability_fk in (select id from skp_availability where product_fk = $skipper); delete from skp_availability where product_fk = $skipper" > /dev/null
api --as $owner GET $base | jq -e '.requireApproval == true and .id == null and .dates == null' > /dev/null
api --as $owner --json '{"minDays":3,"maxDays":4,"requireApproval":false}' POST $base | jq -e '.id != null and .minDays == 3' > /dev/null
test "$(db "select count(*) from skp_availability where product_fk = $skipper")" = "1"
db "delete from skp_availability where product_fk = $skipper" > /dev/null
api --as $owner POST "$base/dates?startDate=2027-07-01T00:00:00&endDate=2027-07-02T00:00:00&amount=30" | jq -e 'length == 2' > /dev/null
test "$(db "select count(*) from skp_availability where product_fk = $skipper")" = "1"
test "$(count)" = "2"
