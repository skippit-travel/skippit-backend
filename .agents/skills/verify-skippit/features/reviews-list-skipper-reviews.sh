# Anyone opens the reviews customers gave a skipper after a trip, each with its rating, description, date and reviewer's name.
# touches: src/main/java/com/skippit/review/ReviewRest.java src/main/java/com/skippit/review/ReviewService.java src/main/java/com/skippit/review/ReviewerResponse.java src/main/java/com/skippit/skipper/SkipperReviewRepository.java
# covers: GET /api/reviews
# expects: a skipper with no reviews lists an empty array (ReviewService.java: getReviewsBySkipper) -> List empty
# expects: a skipper's reviews are listed newest first with id, rating, description, date and the reviewer's first name and last initial, and only that skipper's, without a token (ReviewRest.java: get; ReviewService.java: getReviewsBySkipper; ReviewerResponse.java: from) -> List reviews
# expects: a review written before reviews needed a trip is not listed (SkipperReviewRepository.java: findAllBySkipperIdAndReviewBookingIsNotNullOrderByReviewInsertedAtDesc) -> Hide review without trip
# expects: a skipper id that does not exist lists an empty array (ReviewService.java: getReviewsBySkipper) -> List unknown
# expects: a call without the crew parameter, or with a non-numeric one, is refused with 400 (ReviewRest.java: get) -> Refuse bad crew

skipper="" other=""
cleanup() {
  db "delete from skp_crew_review_assoc where review_fk in (select r.id from skp_review r join skp_user u on u.id = r.user_fk where u.email like 'verify-reviews-list-%')" > /dev/null || true
  db "delete from skp_review where user_fk in (select id from skp_user where email like 'verify-reviews-list-%')" > /dev/null || true
  [[ -z "$skipper$other" ]] || search-product --delete $skipper $other || true
}

account verify-reviews-list-owner business > /dev/null
account verify-reviews-list-owner2 business > /dev/null
account verify-reviews-list-author user > /dev/null
db "update skp_user_details set last_name = ' verify-reviews-list-author' where id = (select user_details_fk from skp_user where id = $(account verify-reviews-list-author))" > /dev/null
skipper=$(search-product skipper verify-reviews-list-owner)
other=$(search-product skipper verify-reviews-list-owner2)
test -n "$skipper" -a -n "$other"

step "List empty" "Before any review, the skipper's list is an empty array."
empty=$(api GET "/api/reviews?crew=$skipper")
test "$(jq -c . <<< "$empty")" = "[]"

step "List reviews" "After two reviews of one skipper and one of another, an anonymous call lists exactly the first skipper's two, newest first, with every field."
review() {
  local trip
  trip=$(search-product booking "$1" verify-reviews-list-author "$2" "$3" APPROVED)
  api --as verify-reviews-list-author --json "$(jq -nc --argjson s "$1" --argjson b "$trip" --argjson r "$4" --arg d "$5" '{crew: {id: $s}, booking: {id: $b}, rating: $r, description: $d}')" POST /api/reviews > /dev/null
}
review $skipper 2026-06-01 2026-06-03 5 "Excellent skipper"
review $skipper 2026-06-05 2026-06-07 2 "Late to the dock"
review $other 2026-06-01 2026-06-03 3 "Someone else"
list=$(api GET "/api/reviews?crew=$skipper")
echo "$list" > "$EVIDENCE/reviews.json"
jq -e 'length == 2 and ([.[].id | type] | all(. == "number")) and ([.[].insertedAt | type] | all(. == "string"))
  and (map({rating, description}) == [{rating: 2, description: "Late to the dock"}, {rating: 5, description: "Excellent skipper"}])
  and all(.[]; .user.firstName == "Verify" and .user.lastName == "v.")' <<< "$list" > /dev/null

step "Hide review without trip" "A review row with no trip, as the app stored them before, is not in the list."
author=$(account verify-reviews-list-author)
db "with old as (insert into skp_review (id, inserted_at, updated_at, rating, user_fk, description) values (nextval('skp_review_seq'), now(), now(), 1, $author, 'Never sailed with them') returning id) insert into skp_crew_review_assoc (crew_fk, review_fk) select $skipper, id from old" > /dev/null
test "$(db "select count(*) from skp_crew_review_assoc where crew_fk = $skipper")" = 3
api GET "/api/reviews?crew=$skipper" | jq -e --argjson before "$list" '. == $before' > /dev/null

step "List unknown" "A skipper id that does not exist answers an empty array."
test "$(api GET "/api/reviews?crew=999999999" | jq -c .)" = "[]"

step "Refuse bad crew" "No crew parameter and a non-numeric crew both get 400."
api --expect 400 GET /api/reviews > /dev/null
api --expect 400 GET "/api/reviews?crew=abc" > /dev/null
