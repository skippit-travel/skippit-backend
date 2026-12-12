# A visitor searches the active yachts that are free and priced on every day of a trip, narrowed by price and place.
# touches: src/main/java/com/skippit/search/SearchProductPredicates.java src/main/java/com/skippit/search/SearchRest.java src/main/java/com/skippit/yacht/YachtService.java src/main/java/com/skippit/location/PlaceTree.java
# covers: GET /api/search/yachts
# expects: an anonymous visitor gets the active yachts that have a price on every day of the trip, each with the offer summed over those days (SearchRest.java: searchYachts; YachtService.java: search) -> Search by dates
# expects: a yacht that is not active (a draft) is not listed (YachtService.java: search) -> Search by dates
# expects: a yacht missing a price on one day of the trip is not listed (YachtService.java: search) -> Search by dates
# expects: without dates, or with a from but no to, the active yachts with a priced day from today on are listed, with no offer (YachtService.java: search; SearchProductPredicates.java: isAvailableFrom) -> Search without dates
# expects: without dates, a price range keeps the yachts with a day ahead inside it, a place still narrows, and a sort by price is ignored (SearchProductPredicates.java: isAvailableFrom, orderBy) -> Search without dates
# expects: a to date before the from date is answered with an empty page, not a server error (YachtService.java: search) -> Refuse reversed range
# expects: from and to on the same day search that one day (YachtService.java: search) -> One day trip
# expects: priceFrom and priceTo keep the yachts whose price on every day is inside the range (YachtService.java: search) -> Filter by price
# expects: a place keeps the yachts whose departure point is that place or lies inside it: a point, its region, the country (YachtService.java: search; PlaceTree.java: openPointsWithin) -> Filter by place
# expects: a yacht with no departure point is never listed, and neither is one whose point is disabled (YachtService.java: search; PlaceTree.java: isOpenPoint) -> Search without dates, Filter by place
# expects: an unknown place gives an empty page (YachtService.java: search) -> Filter by place
# expects: a disabled region drops the yachts below it from its country and from anywhere (YachtService.java: search; PlaceTree.java: isOpenPoint) -> Filter by place
# expects: a yacht with an approved booking, or one waiting for approval, on a day of the trip is not listed (YachtService.java: search) -> Booked yachts
# expects: a rejected booking, a deleted booking, and a booking starting on the last day of the trip do not hide a yacht (YachtService.java: search) -> Booked yachts
# expects: results come in pages of the requested size and number, with the totals (SearchRest.java: searchYachts; YachtService.java: search) -> Paging
# expects: results are ordered by insertion time, oldest first, unless a sort is given (SearchRest.java: searchYachts) -> Paging

cleanup() {
  local ids
  ids=$(db "select id from skp_yacht where name like 'verify-search-yachts-%'")
  [[ -z "$ids" ]] || search-product --delete $ids
  search-product --delete-geo verify-search-yachts-
}
cleanup
mk() { search-product yacht "$@"; }
check() {
  local query=$1 got want
  shift
  want=$(jq -nc '[$ARGS.positional[]|tonumber]|sort' --args "$@")
  api GET "/api/search/yachts?size=100&$query" > "$EVIDENCE/last.json"
  got=$(jq -c --argjson mine "$mine" '[.content[].id | select(. as $i | $mine | any(. == $i))] | sort' "$EVIDENCE/last.json")
  test "$got" = "$want" || { echo "yacht search '$query': expected $want, got $got" >&2; return 1; }
}

account verify-search-yachts-booker user > /dev/null
d=2028-03-01..2028-03-10
today_from=$(date -d '-1 day' +%F)
today_to=$(date -d '+1 day' +%F)
a=$(mk verify-search-yachts-a --days "$d:100")
b=$(mk verify-search-yachts-b --days "$d:300")
gap=$(mk verify-search-yachts-gap --days "2028-03-01..2028-03-02:200")
draft=$(mk verify-search-yachts-draft --status DRAFT --days "$d:100")
approved=$(mk verify-search-yachts-approved --days "$d:100")
pending=$(mk verify-search-yachts-pending --days "$d:100")
rejected=$(mk verify-search-yachts-rejected --days "$d:100")
deleted=$(mk verify-search-yachts-deleted --days "$d:100")
edge=$(mk verify-search-yachts-edge --days "$d:100")
today=$(mk verify-search-yachts-today --days "$today_from..$today_to:111")
past=$(mk verify-search-yachts-past --days "$(date -d '-9 days' +%F)..$(date -d '-2 days' +%F):111")
april=2028-04-01..2028-04-10
at1=$(mk verify-search-yachts-at1 --region verify-search-yachts-reg --location verify-search-yachts-loc1 --days "$april:100")
at2=$(mk verify-search-yachts-at2 --region verify-search-yachts-reg --location verify-search-yachts-loc2 --days "$april:100")
nowhere=$(mk verify-search-yachts-nowhere --days "$april:100")
db "update skp_yacht set departure_fk = null where id = $nowhere" > /dev/null
search-product booking "$approved" verify-search-yachts-booker 2028-03-02 2028-03-03 APPROVED > /dev/null
search-product booking "$pending" verify-search-yachts-booker 2028-03-03 2028-03-04 APPROVAL_PENDING > /dev/null
search-product booking "$rejected" verify-search-yachts-booker 2028-03-02 2028-03-03 REJECTED > /dev/null
search-product booking "$deleted" verify-search-yachts-booker 2028-03-02 2028-03-03 APPROVED DELETED > /dev/null
search-product booking "$edge" verify-search-yachts-booker 2028-03-04 2028-03-07 APPROVED > /dev/null
mine=$(jq -nc '[$ARGS.positional[]|tonumber]' --args "$a" "$b" "$gap" "$draft" "$approved" "$pending" "$rejected" "$deleted" "$edge" "$today" "$past" "$at1" "$at2" "$nowhere")
window="from=2028-03-01&to=2028-03-04"

step "Search by dates" "A visitor searches three days; the active yachts priced on every day come back with the summed offer, a draft and a yacht with a missing day do not."
check "$window" "$a" "$b" "$rejected" "$deleted" "$edge"
jq -e --argjson a "$a" --argjson b "$b" '
  (.content | map(select(.id == $a))[0]) as $x | (.content | map(select(.id == $b))[0]) as $y
  | $x.offer.amount == 300 and $y.offer.amount == 900 and $x.name == "verify-search-yachts-a"' "$EVIDENCE/last.json" > /dev/null

step "Search without dates" "Without dates, and with a from but no to, every active yacht with a priced day ahead comes back without an offer; the draft, the yacht with only past days and the yacht with no departure point do not. A price range and a place still narrow it."
check "" "$a" "$b" "$gap" "$approved" "$pending" "$rejected" "$deleted" "$edge" "$today" "$at1" "$at2"
jq -e '[.content[] | select(has("offer"))] == []' "$EVIDENCE/last.json" > /dev/null
check "from=2028-03-01" "$a" "$b" "$gap" "$approved" "$pending" "$rejected" "$deleted" "$edge" "$today" "$at1" "$at2"
check "priceFrom=150" "$b" "$gap"
check "place=$(place ref verify-search-yachts-loc1)&sort=price:asc" "$at1"
cp "$EVIDENCE/last.json" "$EVIDENCE/no-dates-loc1.json"

step "One day trip" "From and to on the same day search that one day; the yacht booked that day is left out."
check "from=2028-03-02&to=2028-03-02" "$a" "$b" "$gap" "$pending" "$rejected" "$deleted" "$edge"

step "Filter by price" "priceFrom and priceTo keep the yachts whose price on every day is inside the range."
check "$window&priceFrom=150" "$b"
check "$window&priceTo=150" "$a" "$rejected" "$deleted" "$edge"
check "$window&priceFrom=50&priceTo=150" "$a" "$rejected" "$deleted" "$edge"

step "Booked yachts" "An approved or pending booking on a day of the trip hides the yacht; a rejected booking, a deleted one and a booking starting on the last day of the trip do not."
check "from=2028-03-02&to=2028-03-04" "$a" "$b" "$rejected" "$deleted" "$edge"

step "Paging" "Page one of size two holds the third and fourth match with the totals, and the default order is oldest first."
api GET "/api/search/yachts?$window&size=2&page=1&priceFrom=50&priceTo=150" > "$EVIDENCE/page.json"
jq -e --argjson id "$deleted" '.content | length == 2 and .[0].id == $id' "$EVIDENCE/page.json" > /dev/null
jq -e '.page.number == 1 and .page.size == 2 and .page.totalElements == 4 and .page.totalPages == 2' "$EVIDENCE/page.json" > /dev/null
api GET "/api/search/yachts?$window&size=50" > "$EVIDENCE/order.json"
test "$(jq -c --argjson mine "$mine" '[.content[].id | select(. as $i | $mine | any(. == $i))]' "$EVIDENCE/order.json")" = "[$a,$b,$rejected,$deleted,$edge]"

step "Filter by place" "A departure point keeps the yacht based there; its region and Greece keep both yachts of the region; a disabled point drops its yacht, and a disabled region drops both from Greece and from anywhere; an unknown place keeps none."
april_window="from=2028-04-01&to=2028-04-04"
check "$april_window" "$at1" "$at2"
check "$april_window&place=$(place ref verify-search-yachts-loc1)" "$at1"
cp "$EVIDENCE/last.json" "$EVIDENCE/place-loc1.json"
check "$april_window&place=$(place ref verify-search-yachts-reg)" "$at1" "$at2"
cp "$EVIDENCE/last.json" "$EVIDENCE/place-region.json"
check "$april_window&place=$(place greece)" "$at1" "$at2"
check "$april_window&place=$(place ref Attica)"
db "update skp_place set status = 'DISABLED' where name->>'textEN' = 'verify-search-yachts-loc2'" > /dev/null
check "$april_window&place=$(place ref verify-search-yachts-reg)" "$at1"
db "update skp_place set status = 'ACTIVE' where name->>'textEN' = 'verify-search-yachts-loc2'" > /dev/null
db "update skp_place set status = 'DISABLED' where name->>'textEN' = 'verify-search-yachts-reg'" > /dev/null
check "$april_window&place=$(place greece)"
check "$april_window"
db "update skp_place set status = 'ACTIVE' where name->>'textEN' = 'verify-search-yachts-reg'" > /dev/null
check "$april_window&place=place:999999999"

step "Refuse reversed range" "A to before the from returns an empty page instead of failing."
api GET "/api/search/yachts?from=2028-03-04&to=2028-03-01" > "$EVIDENCE/reversed.json"
jq -e '.content == [] and .page.totalElements == 0' "$EVIDENCE/reversed.json" > /dev/null
