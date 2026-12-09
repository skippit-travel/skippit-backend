# A signed-in user writes a review of a skipper, with a rating from 1 to 5 and a description.
# touches: src/main/java/com/skippit/review/ReviewRest.java src/main/java/com/skippit/review/ReviewService.java src/main/java/com/skippit/user/TransformUser.java
# covers: POST /api/reviews
# expects: a review of an existing skipper is created (201) and returns its id, stored with the rating, the trimmed description and the signed-in user as reviewer, and linked to the skipper (ReviewRest.java: post; ReviewService.java: createReview; TransformUser.java: authToUser) -> Create review
# expects: a review without a crew, or with a crew without an id, is refused with 400 (ReviewRest.java: post) -> Refuse missing skipper
# expects: a review of a skipper id that does not exist is refused with 404 and stores nothing (ReviewRest.java: post; ReviewService.java: createReview) -> Refuse unknown skipper
# expects: a rating that is missing, below 1 or above 5 is refused with 400 (ReviewDto.java: rating) -> Refuse bad rating
# expects: an empty or missing description is refused with 400 (ReviewDto.java: description) -> Refuse bad description
# expects: an anonymous caller cannot write a review (403, the app's Http403ForbiddenEntryPoint) -> Refuse anonymous

skipper=""
cleanup() {
  db "delete from skp_crew_review_assoc where review_fk in (select r.id from skp_review r join skp_user u on u.id = r.user_fk where u.email like 'verify-reviews-create-review-%')" > /dev/null || true
  db "delete from skp_review where user_fk in (select id from skp_user where email like 'verify-reviews-create-review-%')" > /dev/null || true
  [[ -z "$skipper" ]] || search-product --delete "$skipper" || true
}

account verify-reviews-create-review-owner business > /dev/null
uid=$(account verify-reviews-create-review-author user)
skipper=$(search-product skipper verify-reviews-create-review-owner)
test -n "$skipper"

step "Create review" "A signed-in user posts a review of a skipper; 201 with the new id, and the row and the skipper link are stored with every field."
id=$(api --as verify-reviews-create-review-author --expect 201 --json "$(jq -nc --argjson s "$skipper" '{crew: {id: $s}, rating: 4, description: "  Calm and precise at the helm  "}')" POST /api/reviews)
echo "$id" > "$EVIDENCE/review-id.txt"
test "$id" -gt 0
row=$(db "select rating, user_fk, description from skp_review where id = $id")
echo "$row" > "$EVIDENCE/review-row.txt"
test "$row" = "4|$uid|Calm and precise at the helm"
link=$(db "select crew_fk from skp_crew_review_assoc where review_fk = $id")
test "$link" = "$skipper"

step "Refuse missing skipper" "A review with no crew, and one whose crew has no id, both get 400."
api --as verify-reviews-create-review-author --expect 400 --json '{"rating":4,"description":"no crew"}' POST /api/reviews > /dev/null
api --as verify-reviews-create-review-author --expect 400 --json '{"crew":{},"rating":4,"description":"no crew id"}' POST /api/reviews > /dev/null
test "$(db "select count(*) from skp_review where user_fk = $uid")" = 1

step "Refuse unknown skipper" "A review of a skipper id that does not exist gets 404 and no review row is added."
api --as verify-reviews-create-review-author --expect 404 --json '{"crew":{"id":999999999},"rating":4,"description":"nobody"}' POST /api/reviews > /dev/null
test "$(db "select count(*) from skp_review where user_fk = $uid")" = 1

step "Refuse bad rating" "A missing rating, 0 and 6 each get 400."
for rating in null 0 6; do
  api --as verify-reviews-create-review-author --expect 400 --json "$(jq -nc --argjson s "$skipper" --argjson r "$rating" '{crew: {id: $s}, rating: $r, description: "bad rating"}')" POST /api/reviews > /dev/null
done
test "$(db "select count(*) from skp_review where user_fk = $uid")" = 1

step "Refuse bad description" "An empty and a missing description each get 400."
api --as verify-reviews-create-review-author --expect 400 --json "$(jq -nc --argjson s "$skipper" '{crew: {id: $s}, rating: 3, description: ""}')" POST /api/reviews > /dev/null
api --as verify-reviews-create-review-author --expect 400 --json "$(jq -nc --argjson s "$skipper" '{crew: {id: $s}, rating: 3}')" POST /api/reviews > /dev/null
test "$(db "select count(*) from skp_review where user_fk = $uid")" = 1

step "Refuse anonymous" "A caller without a token gets 403 and no review is added."
api --expect 403 --json "$(jq -nc --argjson s "$skipper" '{crew: {id: $s}, rating: 5, description: "anonymous"}')" POST /api/reviews > /dev/null
test "$(db "select count(*) from skp_crew_review_assoc where crew_fk = $skipper")" = 1
