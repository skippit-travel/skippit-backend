# Anyone opens the reviews of a skipper, each with its rating, description and reviewer's name.
# touches: src/main/java/com/skippit/review/ReviewRest.java src/main/java/com/skippit/review/ReviewService.java
# covers: GET /api/reviews
# expects: a skipper with no reviews lists an empty array (ReviewService.java: getReviewsBySkipper) -> List empty
# expects: a skipper's reviews are listed with id, rating, description and the reviewer's first and last name, and only that skipper's, without a token (ReviewRest.java: get; ReviewService.java: getReviewsBySkipper) -> List reviews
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
skipper=$(search-product skipper verify-reviews-list-owner)
other=$(search-product skipper verify-reviews-list-owner2)
test -n "$skipper" -a -n "$other"

step "List empty" "Before any review, the skipper's list is an empty array."
empty=$(api GET "/api/reviews?crew=$skipper")
test "$(jq -c . <<< "$empty")" = "[]"

step "List reviews" "After two reviews of one skipper and one of another, an anonymous call lists exactly the first skipper's two with every field."
api --as verify-reviews-list-author --json "$(jq -nc --argjson s "$skipper" '{crew: {id: $s}, rating: 5, description: "Excellent skipper"}')" POST /api/reviews > /dev/null
api --as verify-reviews-list-author --json "$(jq -nc --argjson s "$skipper" '{crew: {id: $s}, rating: 2, description: "Late to the dock"}')" POST /api/reviews > /dev/null
api --as verify-reviews-list-author --json "$(jq -nc --argjson s "$other" '{crew: {id: $s}, rating: 3, description: "Someone else"}')" POST /api/reviews > /dev/null
list=$(api GET "/api/reviews?crew=$skipper")
echo "$list" > "$EVIDENCE/reviews.json"
jq -e 'length == 2 and ([.[].id | type] | all(. == "number"))
  and (map({rating, description}) | sort_by(.rating) == [{rating: 2, description: "Late to the dock"}, {rating: 5, description: "Excellent skipper"}])
  and all(.[]; .user.firstName == "Verify" and .user.lastName == "verify-reviews-list-author")' <<< "$list" > /dev/null

step "List unknown" "A skipper id that does not exist answers an empty array."
test "$(api GET "/api/reviews?crew=999999999" | jq -c .)" = "[]"

step "Refuse bad crew" "No crew parameter and a non-numeric crew both get 400."
api --expect 400 GET /api/reviews > /dev/null
api --expect 400 GET "/api/reviews?crew=abc" > /dev/null
