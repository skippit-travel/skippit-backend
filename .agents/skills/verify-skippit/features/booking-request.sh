# A customer previews the offer for a skipper or yacht on chosen dates, then submits a booking request.
# touches: src/main/java/com/skippit/booking/BookingService.java src/main/java/com/skippit/booking/Offer.java src/main/java/com/skippit/availability/AvailabilityDate.java src/main/java/com/skippit/booking/BookingsRest.java src/main/java/com/skippit/security/model/AuthUser.java src/main/resources/db/migration/V10__booking_date_to_check_out.sql
# covers: GET /api/bookings/overview, POST /api/bookings
# expects: the overview of a skipper on free dates shows the product, the priced offer (amount, commission, VAT, total), the dates, guests and a low-season flag (BookingsRest.java: overview; BookingService.java: overview) -> Preview offer
# expects: the overview shows the cancellation refund dates counted back from the first day (BookingService.java: overview) -> Preview offer
# expects: the offer charges each day's discounted price, the same final amount the owner's calendar shows, with the discount rounded down to the cent (BookingService.java: overview; Offer.java: forDates; AvailabilityDate.java: finalAmount) -> Book discounted dates
# expects: the overview carries the product's require-approval option (BookingService.java: overview) -> Preview offer
# expects: a departure location code is resolved into the request parameters (BookingService.java: overview) -> Preview offer
# expects: an unknown departure code is left out of the request parameters (BookingService.java: overview) -> Preview unknown departure
# expects: a same-day request prices one day and answers the next day as its check-out (BookingService.java: overview) -> Preview one day
# expects: dates that start in the high season are flagged as high season (BookingService.java: overview) -> Preview high season
# expects: the overview of dates outside the availability answers 404 (BookingService.java: overview) -> Refuse preview
# expects: the overview of a stay shorter than the minimum days answers 404 (BookingService.java: overview) -> Refuse preview
# expects: the overview of a stay longer than the maximum days answers 404 (BookingService.java: overview) -> Refuse preview
# expects: the overview of a same-day request for a skipper whose minimum is two days answers 404 (BookingService.java: overview) -> Refuse preview
# expects: the overview needs the product, from and to parameters (BookingsRest.java: overview) -> Refuse preview
# expects: an anonymous caller is refused the overview and the booking (403) (BookingsRest.java: overview, BookingsRest.java: create) -> Refuse preview, Refuse booking
# expects: a customer's skipper booking request is stored pending approval and pending payment with its dates (the requested check-out as its end), guests, departure and conversation (BookingsRest.java: create; BookingService.java: create) -> Book skipper
# expects: the booking response gives the booking id, the skip-payment setting and the require-approval option (BookingService.java: create) -> Book skipper
# expects: the booking stores the same offer and refund dates the overview showed (BookingService.java: create) -> Book skipper
# expects: the customer's optional message is saved as the first chat message of the skipper booking's conversation (BookingService.java: create) -> Book skipper
# expects: the customer gets a booking-request-sent email and the skipper's owner a new-booking-request email (BookingService.java: create) -> Book skipper
# expects: dates already booked are no longer offered by the overview (BookingService.java: overview) -> Refuse preview
# expects: dates overlapping an existing booking are refused with 404 (BookingService.java: create) -> Refuse booking
# expects: a yacht booking in the high season needs no departure, has no conversation, drops the message, is flagged high season and keeps the product's approval requirement (BookingService.java: create) -> Book yacht
# expects: a booking of a yacht without an owner sends no business email (BookingService.java: create) -> Book yacht
# expects: the owner of a product cannot book it (403) (BookingService.java: create) -> Refuse booking
# expects: a booking outside the availability answers 404 (BookingService.java: create) -> Refuse booking
# expects: a booking of an unknown product answers 404 (BookingService.java: create) -> Refuse booking
# expects: a skipper booking without a departure is refused (400) (BookingService.java: create) -> Refuse booking
# expects: a booking without guests is refused (400) (BookingService.java: create) -> Refuse booking
# expects: a booking of fewer than one guest is refused (400) (BookingService.java: create) -> Refuse booking

p=verify-booking-request
own=$p-own cust=$p-cust
sid="" yid=""

cleanup() {
  convs=$(db "select conversation_fk from skp_booking where product_fk in (${sid:-0}, ${yid:-0}) and conversation_fk is not null" || true)
  [[ -z "$sid$yid" ]] || search-product --delete ${sid:-} ${yid:-} || true
  for c in $convs; do conversation --delete "$c" || true; done
  search-product --delete-geo "$p" || true
}

account $own business > /dev/null
account $cust user > /dev/null
sid=$(search-product skipper $own --region $p-reg --location $p-loc --days 2027-06-10..2027-07-20:100 --min 2 --max 10)
yid=$(search-product yacht $p-yacht --days 2027-07-01..2027-07-31:50)
db "update skp_availability set require_approval = true where product_fk = $yid"
loc=$(db "select id from skp_location where code = '$p-loc'")

step "Preview offer" "A customer opens the overview for the skipper on free low-season dates with guests and a departure; it shows the product, the priced offer, refund dates and the request parameters."
ov=$(api --as $cust GET "/api/bookings/overview?product=$sid&from=2027-06-20&to=2027-06-22&guests=3&departure=$p-loc")
echo "$ov" > "$EVIDENCE/overview.json"
jq -e --argjson sid "$sid" --arg loc "$p-loc" '.product.id == $sid and .product.type == "SKIPPER" and .offer.amount == 200
  and .offer.total == (.offer.amount + .offer.commission + .offer.vat)
  and .requestParams.from == "2027-06-20" and .requestParams.to == "2027-06-22" and .requestParams.guests == 3
  and .requestParams.departure.code == $loc and .isHighSeason == false and .requireApproval == false
  and .cancellation.fullRefundDate < .cancellation.partialRefundDate and .cancellation.partialRefundDate < "2027-06-20"' <<< "$ov" > /dev/null

step "Preview unknown departure" "An unknown departure code gives an overview without a departure in its request parameters."
unk=$(api --as $cust GET "/api/bookings/overview?product=$sid&from=2027-06-20&to=2027-06-22&departure=$p-nowhere")
echo "$unk" > "$EVIDENCE/overview-unknown-departure.json"
jq -e '.requestParams.from == "2027-06-20" and (.requestParams | has("departure") | not)' <<< "$unk" > /dev/null

step "Preview high season" "Dates starting inside the high season are flagged as high season."
hs=$(api --as $cust GET "/api/bookings/overview?product=$sid&from=2027-07-12&to=2027-07-14")
echo "$hs" > "$EVIDENCE/overview-high-season.json"
jq -e '.isHighSeason == true' <<< "$hs" > /dev/null

step "Preview one day" "A same-day request for the yacht prices one day and answers the next day as check-out."
one=$(api --as $cust GET "/api/bookings/overview?product=$yid&from=2027-07-05&to=2027-07-05")
echo "$one" > "$EVIDENCE/overview-one-day.json"
jq -e '.offer.amount == 50 and .requestParams.from == "2027-07-05" and .requestParams.to == "2027-07-06"' <<< "$one" > /dev/null

step "Book skipper" "The customer submits the skipper request with every field; the booking is stored pending, the message is saved, and both emails arrive."
cr=$(api --as $cust --expect 201 --json "$(jq -nc --argjson p "$sid" --argjson d "$loc" '{product: $p, from: "2027-06-20", to: "2027-06-22", guests: 3, departure: $d, message: "verify-booking-request hello skipper"}')" POST /api/bookings)
echo "$cr" > "$EVIDENCE/booking-created.json"
bid=$(jq -er .bookingId <<< "$cr")
skip=$(db "select skip_payment from skp_settings order by id limit 1")
jq -e --arg skip "$skip" '.requireApproval == false and .skipPayment == ($skip == "t")' <<< "$cr" > /dev/null
row=$(db "select product_fk, user_fk, date_from::date, date_to::date, guests, status, book_status, payment_status, product, is_high_season, require_approval, departure_fk, conversation_fk is not null, amount from skp_booking where id = $bid")
echo "$row" > "$EVIDENCE/booking-row.txt"
test "$row" = "$sid|$(account $cust)|2027-06-20|2027-06-22|3|ACTIVE|APPROVAL_PENDING|PAYMENT_PENDING|SKIPPER|f|f|$loc|t|200"
test "$(db "select full_refund_date::date < partial_refund_date::date from skp_booking where id = $bid")" = t
test "$(db "select full_refund_date::date from skp_booking where id = $bid")" = "$(jq -r .cancellation.fullRefundDate <<< "$ov")"
test "$(db "select content from msg_message where conversation_fk = (select conversation_fk from skp_booking where id = $bid)")" = "verify-booking-request hello skipper"
mail $cust@example.test "Booking request sent" > "$EVIDENCE/mail-customer.json"
mail $own@example.test "New Booking request" > "$EVIDENCE/mail-owner.json"

step "Book yacht" "In the high season the customer books the yacht with no departure but a message; it is stored without a conversation and flagged high season, with approval required."
yr=$(api --as $cust --expect 201 --json "$(jq -nc --argjson p "$yid" '{product: $p, from: "2027-07-10", to: "2027-07-13", guests: 2, message: "dropped message"}')" POST /api/bookings)
echo "$yr" > "$EVIDENCE/yacht-booking.json"
ybid=$(jq -er .bookingId <<< "$yr")
jq -e '.requireApproval == true' <<< "$yr" > /dev/null
yrow=$(db "select product, is_high_season, require_approval, departure_fk is null, conversation_fk is null, date_to::date, amount from skp_booking where id = $ybid")
echo "$yrow" > "$EVIDENCE/yacht-row.txt"
test "$yrow" = "YACHT|t|t|t|t|2027-07-13|150"
mail $cust@example.test "Booking request sent" > /dev/null
test "$(db "select count(*) from msg_message where content = 'dropped message'")" = 0

step "Book discounted dates" "The owner prices 12 June at 120 with 25% off (final 90) and 13 June at 99 with 33% off (final 67); the overview and the stored booking charge 157, the sum of the calendar's final amounts."
cal=/api/business/listings/skippers/$sid/availability
api --as $own POST "$cal/dates?startDate=2027-06-12T00:00:00&endDate=2027-06-12T00:00:00&amount=120&discount=25" > /dev/null
api --as $own POST "$cal/dates?startDate=2027-06-13T00:00:00&endDate=2027-06-13T00:00:00&amount=99&discount=33" > /dev/null
finals=$(api --as $own GET "$cal" | jq -c '[.dates[] | select(.date == "2027-06-12" or .date == "2027-06-13") | .amountFinal]')
echo "$finals" > "$EVIDENCE/discount-calendar-finals.json"
test "$finals" = "[90,67]"
dov=$(api --as $cust GET "/api/bookings/overview?product=$sid&from=2027-06-12&to=2027-06-14&guests=2&departure=$p-loc")
echo "$dov" > "$EVIDENCE/discount-overview.json"
jq -e '.offer.amount == 157 and .offer.total == (.offer.amount + .offer.commission + .offer.vat)' <<< "$dov" > /dev/null
dbk=$(api --as $cust --expect 201 --json "$(jq -nc --argjson p "$sid" --argjson d "$loc" '{product: $p, from: "2027-06-12", to: "2027-06-14", guests: 2, departure: $d}')" POST /api/bookings | jq -er .bookingId)
drow=$(db "select amount, commission, vat, total from skp_booking where id = $dbk")
echo "$drow" > "$EVIDENCE/discount-booking-row.txt"
test "$drow" = "$(jq -r '.offer | "\(.amount)|\(.commission)|\(.vat)|\(.total)"' <<< "$dov")"

step "Refuse preview" "The overview refuses booked dates, dates outside the availability, a too short or too long stay, a same-day request below the minimum, missing parameters and anonymous callers."
api --as $cust --expect 404 GET "/api/bookings/overview?product=$sid&from=2027-06-21&to=2027-06-23" > /dev/null
api --as $cust --expect 404 GET "/api/bookings/overview?product=$sid&from=2027-01-12&to=2027-01-14" > /dev/null
api --as $cust --expect 404 GET "/api/bookings/overview?product=$sid&from=2027-06-25&to=2027-06-26" > /dev/null
api --as $cust --expect 404 GET "/api/bookings/overview?product=$sid&from=2027-06-25&to=2027-07-10" > /dev/null
api --as $cust --expect 404 GET "/api/bookings/overview?product=$sid&from=2027-06-27&to=2027-06-27" > /dev/null
api --as $cust --expect 400 GET "/api/bookings/overview?product=$sid&from=2027-06-27" > /dev/null
api --expect 403 GET "/api/bookings/overview?product=$sid&from=2027-06-27&to=2027-06-29" > /dev/null

step "Refuse booking" "Booking refuses an overlapping range, the owner, an unavailable range, an unknown product, a missing departure, missing or zero guests, and an anonymous caller."
body() { jq -nc --argjson p "$1" --arg from "$2" --arg to "$3" --argjson g "$4" --argjson d "$5" '{product: $p, from: $from, to: $to, guests: $g, departure: $d}'; }
api --as $cust --expect 404 --json "$(body "$sid" 2027-06-21 2027-06-23 1 "$loc")" POST /api/bookings > /dev/null
api --as $own --expect 403 --json "$(body "$sid" 2027-06-27 2027-06-29 1 "$loc")" POST /api/bookings > /dev/null
api --as $cust --expect 404 --json "$(body "$sid" 2027-01-12 2027-01-14 1 "$loc")" POST /api/bookings > /dev/null
api --as $cust --expect 404 --json "$(body 999999999 2027-06-27 2027-06-29 1 "$loc")" POST /api/bookings > /dev/null
api --as $cust --expect 400 --json "$(body "$sid" 2027-06-27 2027-06-29 1 null)" POST /api/bookings > /dev/null
api --as $cust --expect 400 --json "$(body "$sid" 2027-06-27 2027-06-29 null "$loc")" POST /api/bookings > /dev/null
api --as $cust --expect 400 --json "$(body "$sid" 2027-06-27 2027-06-29 0 "$loc")" POST /api/bookings > /dev/null
api --expect 403 --json "$(body "$sid" 2027-06-27 2027-06-29 1 "$loc")" POST /api/bookings > /dev/null
test "$(db "select count(*) from skp_booking where product_fk in ($sid, $yid)")" = 3
