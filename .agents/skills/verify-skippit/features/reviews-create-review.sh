# A customer reviews the skipper of a completed trip, once per trip, with a rating from 1 to 5 and a description.
# touches: src/main/java/com/skippit/review/ReviewRest.java src/main/java/com/skippit/review/ReviewService.java src/main/java/com/skippit/review/ReviewDto.java src/main/java/com/skippit/booking/Booking.java src/main/java/com/skippit/booking/BookingDetailsResponse.java src/main/resources/db/migration/V18__review_booking.sql
# covers: POST /api/reviews
# expects: a review of a completed trip is created (201) and returns its id, stored with the rating, the trimmed description, the customer as reviewer and the trip, and linked to the skipper (ReviewRest.java: post; ReviewService.java: createReview) -> Create review
# expects: the trip's details say it can be reviewed before the review, and show the review and no longer offer one after it (BookingDetailsResponse.java: from; BookingService.java: toDetails) -> Create review
# expects: a second review of the same trip is refused with 409 (ReviewService.java: createReview) -> Refuse second review
# expects: two reviews of one trip sent at the same time store one (ReviewService.java: createReview) -> Refuse second review
# expects: a trip counts as completed from its check-out day (Booking.java: isCompletedSkipperTrip) -> Review on check-out day
# expects: a trip whose check-out day is still ahead is refused with 409 (Booking.java: isCompletedSkipperTrip; ReviewService.java: createReview) -> Refuse unfinished trip
# expects: a past trip that was not approved, or not paid, is refused with 409 (Booking.java: isCompletedSkipperTrip; ReviewService.java: createReview) -> Refuse unfinished trip
# expects: another customer's trip, a trip with another skipper, and an unknown trip are refused with 404 (ReviewService.java: createReview) -> Refuse wrong trip
# expects: a yacht trip cannot be reviewed (404) and its details do not offer it (ReviewService.java: createReview; Booking.java: isCompletedSkipperTrip) -> Refuse wrong trip
# expects: a review without a crew, or with a crew without an id, is refused with 400 (ReviewRest.java: post) -> Refuse missing fields
# expects: a review without a booking, or with a booking without an id, is refused with 400 (ReviewDto.java: booking) -> Refuse missing fields
# expects: a review of a skipper id that does not exist is refused with 404 and stores nothing (ReviewService.java: createReview) -> Refuse unknown skipper
# expects: a rating that is missing, below 1 or above 5 is refused with 400 (ReviewDto.java: rating) -> Refuse bad rating
# expects: an empty, blank or missing description, or one over 1000 characters, is refused with 400 (ReviewDto.java: description) -> Refuse bad description
# expects: a description of 1000 characters is stored whole (V18__review_booking.sql) -> Review on check-out day
# expects: an anonymous caller cannot write a review (403, the app's Http403ForbiddenEntryPoint) -> Refuse anonymous

p=verify-reviews-create-review
author=$p-author
skipper="" other="" yacht=""
cleanup() {
  db "delete from skp_crew_review_assoc where review_fk in (select r.id from skp_review r join skp_user u on u.id = r.user_fk where u.email like '$p-%')" > /dev/null || true
  db "delete from skp_review where user_fk in (select id from skp_user where email like '$p-%')" > /dev/null || true
  [[ -z "$skipper$other$yacht" ]] || search-product --delete $skipper $other $yacht || true
}

account $p-owner business > /dev/null
account $p-owner2 business > /dev/null
uid=$(account $author user)
account $p-stranger user > /dev/null
skipper=$(search-product skipper $p-owner)
other=$(search-product skipper $p-owner2)
yacht=$(search-product yacht $p-yacht)
test -n "$skipper" -a -n "$other" -a -n "$yacht"

day() { TZ=Europe/Athens date -d "$1" +%F; }
trip() { search-product booking "$1" $author "$(day "$2")" "$(day "$3")" "${4:-APPROVED}" ACTIVE "${5:-PAYMENT_CONFIRMED}"; }
body() { jq -nc --argjson s "$1" --argjson b "$2" --argjson r "${3:-4}" --arg d "${4:-Calm and precise at the helm}" '{crew: {id: $s}, booking: {id: $b}, rating: $r, description: $d}'; }
review() { api --as "$author" --expect "$1" --json "$2" POST /api/reviews; }
stored() { db "select count(*) from skp_review where user_fk = $uid"; }

step "Create review" "The customer of a completed trip sees it can be reviewed and posts a review; 201 with the new id, the row and the skipper link are stored with every field, and the trip's details show the review."
done_trip=$(trip $skipper '-20 days' '-18 days')
api --as $author GET /api/bookings/$done_trip | jq -e '.customerCanReview == true and has("review") == false' > /dev/null
id=$(review 201 "$(body $skipper $done_trip 4 '  Calm and precise at the helm  ')")
echo "$id" > "$EVIDENCE/review-id.txt"
test "$id" -gt 0
row=$(db "select rating, user_fk, booking_fk, description from skp_review where id = $id")
echo "$row" > "$EVIDENCE/review-row.txt"
test "$row" = "4|$uid|$done_trip|Calm and precise at the helm"
test "$(db "select crew_fk from skp_crew_review_assoc where review_fk = $id")" = "$skipper"
details=$(api --as $author GET /api/bookings/$done_trip)
echo "$details" > "$EVIDENCE/trip-details.json"
jq -e --argjson id "$id" '.customerCanReview == false and .review.id == $id and .review.rating == 4 and .review.description == "Calm and precise at the helm" and (.review.insertedAt | length) > 0' <<< "$details" > /dev/null

step "Refuse second review" "A second review of the trip gets 409, and of two reviews of another completed trip sent at once only one is stored."
review 409 "$(body $skipper $done_trip 1 'Changed my mind')" > "$EVIDENCE/second-review.json"
test "$(stored)" = 1
raced=$(trip $skipper '-30 days' '-28 days')
review '201|409' "$(body $skipper $raced)" > "$EVIDENCE/race-1.txt" &
first=$!
review '201|409' "$(body $skipper $raced)" > "$EVIDENCE/race-2.txt"
wait $first
test "$(db "select count(*) from skp_review where booking_fk = $raced")" = 1
test "$(grep -lxE "[0-9]+" "$EVIDENCE"/race-[12].txt | wc -l)" = 1
test "$(stored)" = 2

step "Review on check-out day" "A trip that ends today can be reviewed, and its 1000 characters are stored whole."
today_trip=$(trip $skipper '-2 days' 'today')
long=$(printf 'x%.0s' {1..1000})
long_id=$(review 201 "$(body $skipper $today_trip 5 "$long")")
test "$(db "select length(description) from skp_review where id = $long_id")" = 1000
test "$(stored)" = 3

step "Refuse unfinished trip" "A trip that ends tomorrow, and past trips that are unanswered, rejected, canceled or unpaid, each get 409 and their details offer no review."
for t in "$(trip $skipper 'today' 'tomorrow')" "$(trip $skipper '-40 days' '-38 days' APPROVAL_PENDING)" "$(trip $skipper '-50 days' '-48 days' REJECTED)" "$(trip $skipper '-60 days' '-58 days' CANCELED)" "$(trip $skipper '-70 days' '-68 days' APPROVED PAYMENT_PENDING)"; do
  review 409 "$(body $skipper $t)" > /dev/null
  api --as $author GET /api/bookings/$t | jq -e '.customerCanReview == false' > /dev/null
done
test "$(stored)" = 3

step "Refuse wrong trip" "Another customer, a skipper who was not on the trip, an unknown trip and a yacht trip each get 404."
open_trip=$(trip $skipper '-80 days' '-78 days')
api --as $p-stranger --expect 404 --json "$(body $skipper $open_trip)" POST /api/reviews > /dev/null
review 404 "$(body $other $open_trip)" > /dev/null
review 404 "$(body $skipper 999999999)" > /dev/null
yacht_trip=$(trip $yacht '-80 days' '-78 days')
review 404 "$(body $yacht $yacht_trip)" > /dev/null
review 404 "$(body $skipper $yacht_trip)" > /dev/null
api --as $author GET /api/bookings/$yacht_trip | jq -e '.customerCanReview == false' > /dev/null
test "$(stored)" = 3

step "Refuse missing fields" "A review with no crew or no booking, and one whose crew or booking has no id, each get 400."
good=$(body $skipper $open_trip)
for change in 'del(.crew)' '.crew = {}' 'del(.booking)' '.booking = {}'; do
  review 400 "$(jq -c "$change" <<< "$good")" > /dev/null
done
test "$(stored)" = 3

step "Refuse unknown skipper" "A review of a skipper id that does not exist gets 404 and no review row is added."
review 404 "$(body 999999999 $open_trip)" > /dev/null
test "$(stored)" = 3

step "Refuse bad rating" "A missing rating, 0 and 6 each get 400."
for rating in null 0 6; do
  review 400 "$(body $skipper $open_trip $rating)" > /dev/null
done
test "$(stored)" = 3

step "Refuse bad description" "An empty, a blank, a missing and a 1001-character description each get 400."
for change in '.description = ""' '.description = "   "' 'del(.description)' ".description = \"x$long\""; do
  review 400 "$(jq -c "$change" <<< "$good")" > "$EVIDENCE/bad-description.json"
done
jq -e '[.errors[].code] == ["validation.error.description.more-than-max"]' "$EVIDENCE/bad-description.json" > /dev/null
test "$(stored)" = 3

step "Refuse anonymous" "A caller without a token gets 403 and no review is added."
api --expect 403 --json "$good" POST /api/reviews > /dev/null
test "$(db "select count(*) from skp_crew_review_assoc where crew_fk = $skipper")" = 3
