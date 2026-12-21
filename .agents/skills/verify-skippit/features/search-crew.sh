# A visitor searches the skippers and crew that are active, free and priced on every day of a trip, narrowed by type, licence, language, place, price and trip length.
# shares: marketplace: reads the site-wide pricing and payment settings
# touches: src/main/java/com/skippit/search/SearchRest.java src/main/java/com/skippit/skipper/SkipperService.java src/main/java/com/skippit/location/PlaceTree.java src/main/java/com/skippit/search/SearchFilters.java src/main/java/com/skippit/search/SearchProductPredicates.java src/main/java/com/skippit/search/PricedResults.java src/main/java/com/skippit/booking/BookingPredicates.java src/main/java/com/skippit/availability/AvailabilityDate.java src/main/java/com/skippit/booking/Offer.java src/main/java/com/skippit/skipper/SkipperSearchResultResponse.java
# covers: GET /api/search/crew
# expects: an anonymous visitor gets the active skippers that have a price on every day of the trip, each with the trip's offer summed over those days and labelled as the trip's price (SearchRest.java: searchProfiles; SkipperService.java: search, priced; SearchProductPredicates.java: availableFor, tripAmount) -> Search by dates
# expects: a skipper that is not active (a draft) is not listed (SkipperService.java: search) -> Search by dates
# expects: a skipper missing a price on one day of the trip is not listed (SkipperService.java: search) -> Search by dates
# expects: completed trips count only approved, paid bookings that already ended, and a skipper without any shows 0 (SkipperService.java: priced; SkipperSearchResultResponse.java: from) -> Search by dates
# expects: without dates the skippers with a free priced day from today on are listed with their cheapest such day as a price per day, and a booked day does not count (SkipperService.java: search; SearchProductPredicates.java: lowestFreePrice) -> Search without dates
# expects: a from date without a to date, a to date without a from date, a to date before the from date, and a lowest price above the highest are refused with 400 (Trip.java: optional; YachtService.java: requirePriceRange) -> Refuse bad ranges
# expects: from and to on the same day search that one day (SkipperService.java: search) -> One day trip
# expects: the types filter keeps the skippers of any listed type (SkipperService.java: search) -> Filter by type
# expects: the licence types filter keeps the skippers holding any listed licence (SkipperService.java: search) -> Filter by licence
# expects: the languages filter keeps the skippers speaking any listed language (SkipperService.java: search) -> Filter by language
# expects: without a place the search keeps only skippers who depart from somewhere open (SkipperService.java: search, departsFromAny; PlaceTree.java: scopesMatching) -> Search by dates
# expects: a region keeps the skippers who depart from that region, from Greece above it, or from a point inside it (SkipperService.java: departsFromAny; PlaceTree.java: scopesMatching) -> Filter by region
# expects: a skipper is not found under a place that is only one of their cruising areas (SkipperService.java: departsFromAny) -> Filter by region
# expects: a departure point keeps the skippers who depart from it or from a place above it, and not those who depart only from its sibling (PlaceTree.java: scopesMatching) -> Filter by point
# expects: an unknown place gives an empty page, and a malformed place ref is refused with 400 (SkipperService.java: search; GeoRef.java: parse) -> Filter by point
# expects: several filters narrow the result together (SkipperService.java: search) -> Combine filters
# expects: priceFrom and priceTo keep the skippers whose trip total, commission and VAT included, is inside the range, both ends included (PricedResults.java: page) -> Filter by price
# expects: the offer, the price filter and the price sort use each day's discounted price, the final amount the owner's calendar shows (SkipperService.java: priced; SearchProductPredicates.java: tripAmount; PricedResults.java: order; Offer.java: of) -> Discounted prices
# expects: a day price whose amount times discount exceeds a 32-bit integer is still discounted, filtered and sorted without an error (AvailabilityDate.java: finalAmount) -> Discounted prices
# expects: a skipper whose minimum stay is longer than the trip is not listed (SkipperService.java: search) -> Trip length
# expects: a skipper whose maximum stay is shorter than the trip is not listed (SkipperService.java: search) -> Trip length
# expects: a skipper with an approved booking, or one waiting for approval, on a day of the trip is not listed (BookingPredicates.java: hasNoBookingDuring, holds) -> Booked skippers
# expects: a rejected booking, and a booking whose last day is the day the trip starts, do not hide a skipper (SkipperService.java: search) -> Booked skippers
# expects: results come in pages of the requested size and number, with the totals (SearchRest.java: searchProfiles; SkipperService.java: search) -> Paging
# expects: results are ordered by insertion time, oldest first, unless a sort is given (SearchRest.java: searchProfiles) -> Paging

cleanup() {
  local ids
  ids=$(db "select p.id from skp_product p join skp_user u on u.id = p.user_fk where u.email = 'verify-search-crew-owner@example.test'")
  [[ -z "$ids" ]] || search-product --delete $ids
  search-product --delete-geo verify-search-crew-
}
cleanup
mk() { search-product skipper verify-search-crew-owner "$@"; }
check() {
  local query=$1 got want
  shift
  want=$(jq -nc '[$ARGS.positional[]|tonumber]|sort' --args "$@")
  api GET "/api/search/crew?size=50&$query" > "$EVIDENCE/last.json"
  got=$(jq -c --argjson mine "$mine" '[.content[].id | select(. as $i | $mine | any(. == $i))] | sort' "$EVIDENCE/last.json")
  test "$got" = "$want" || { echo "crew search '$query': expected $want, got $got" >&2; return 1; }
}

total() { jq -r --argjson id "$1" '.content[] | select(.id == $id) | .offer.total' "$EVIDENCE/last.json"; }

account verify-search-crew-owner user > /dev/null
d=2028-04-01..2028-04-10
today_from=$(date -d '-1 day' +%F)
today_to=$(date -d '+1 day' +%F)
s1=$(mk --types COOK --licence SAILBOAT --lang lang.greek --region verify-search-crew-r1 --days "$d:100" --min 2 --max 6)
s2=$(mk --types SKIPPER --licence POWERBOAT --lang lang.english,lang.german --region verify-search-crew-r2 --location verify-search-crew-l2 --days "$d:300")
s3=$(mk --types DECKHAND --licence SAILBOAT,POWERBOAT --lang lang.greek --days "$d:200")
draft=$(mk --types COOK --status DRAFT --days "$d:100")
gap=$(mk --types COOK --days "2028-04-01..2028-04-02:100")
min5=$(mk --types HOSTESS --days "$d:150" --min 5)
max2=$(mk --types HOSTESS --days "$d:150" --max 2)
approved=$(mk --types OTHER --days "$d:100")
pending=$(mk --types OTHER --days "$d:100")
nowhere=$(mk --types COOK --days "$d:100")
cruiser=$(mk --types COOK --region verify-search-crew-r2 --days "2028-06-01..2028-06-03:100")
db "delete from skp_crew_area where crew_fk = $nowhere" > /dev/null
account verify-search-crew-admin admin > /dev/null
r1=$(place ref verify-search-crew-r1)
r2=$(place ref verify-search-crew-r2)
db "insert into skp_crew_area (id, crew_fk, purpose, country_fk, place_fk) values (nextval('skp_crew_area_seq'), $cruiser, 'CRUISING', null, ${r1#place:})" > /dev/null
l2=$(place ref verify-search-crew-l2)
point() { api --as verify-search-crew-admin --json "$(jq -nc --arg n "$1" --arg parent "$2" '{status: "ACTIVE", kind: "DEPARTURE_POINT", parent: $parent, nameTranslations: {textEN: $n}}')" POST /api/admin/places | jq -er .ref; }
l1=$(point verify-search-crew-l1 "$r1")
l2b=$(point verify-search-crew-l2b "$r2")
today=$(mk --types CLIENT --days "$today_from..$today_to:111")
half=$(mk --types CLIENT --days "2028-05-01..2028-05-02:400")
db "update skp_availability_date set discount = 50 where availability_fk = (select id from skp_availability where product_fk = $half)" > /dev/null
full=$(mk --types CLIENT --days "2028-05-01..2028-05-02:250")
big=$(mk --types CLIENT --days "2028-05-01..2028-05-02:30000000")
db "update skp_availability_date set discount = 80 where availability_fk = (select id from skp_availability where product_fk = $big)" > /dev/null
odd=$(mk --types CLIENT --days "2028-05-10..2028-05-10:99")
db "update skp_availability_date set discount = 33 where availability_fk = (select id from skp_availability where product_fk = $odd)" > /dev/null
search-product booking "$approved" verify-search-crew-owner 2028-04-02 2028-04-03 APPROVED > /dev/null
search-product booking "$pending" verify-search-crew-owner 2028-04-03 2028-04-04 APPROVAL_PENDING > /dev/null
search-product booking "$s3" verify-search-crew-owner 2028-04-02 2028-04-03 REJECTED > /dev/null
search-product booking "$s2" verify-search-crew-owner 2028-04-04 2028-04-07 APPROVED > /dev/null
search-product booking "$s1" verify-search-crew-owner 2026-01-01 2026-01-04 APPROVED ACTIVE PAYMENT_CONFIRMED > /dev/null
search-product booking "$s1" verify-search-crew-owner 2026-02-01 2026-02-04 APPROVED ACTIVE PAYMENT_PENDING > /dev/null
search-product booking "$s1" verify-search-crew-owner 2026-03-01 2026-03-04 REJECTED ACTIVE PAYMENT_CONFIRMED > /dev/null
mine=$(jq -nc '[$ARGS.positional[]|tonumber]' --args "$s1" "$s2" "$s3" "$nowhere" "$draft" "$gap" "$min5" "$max2" "$approved" "$pending" "$today" "$half" "$full" "$big" "$odd")
window="from=2028-04-01&to=2028-04-04"

step "Search by dates" "A visitor searches three days anywhere; the active skippers priced on every day come back with the summed offer, a draft, a skipper with a missing day and a skipper with no departure area do not, and completed trips count one finished paid booking."
check "$window" "$s1" "$s2" "$s3"
jq -e --argjson s1 "$s1" --argjson s2 "$s2" --argjson s3 "$s3" '
  (.content | map(select(.id == $s1))[0]) as $a | (.content | map(select(.id == $s2))[0]) as $b | (.content | map(select(.id == $s3))[0]) as $c
  | $a.offer.amount == 300 and $b.offer.amount == 900 and $c.offer.amount == 600
  and $a.priceBasis == "TRIP" and $a.offer.total == ($a.offer.amount + $a.offer.commission + $a.offer.vat)
  and $a.name == "Verify v." and $a.types == ["COOK"] and $a.type == "SKIPPER" and $a.completedTrips == 1 and $b.completedTrips == 0' "$EVIDENCE/last.json" > /dev/null

step "Search without dates" "Without dates every skipper with a free priced day from today on comes back with the cheapest such day as a price per day; the draft and the one without a departure area do not, and a day booked for approval does not count."
check "" "$s1" "$s2" "$s3" "$gap" "$min5" "$max2" "$approved" "$pending" "$today" "$half" "$full" "$big" "$odd"
cp "$EVIDENCE/last.json" "$EVIDENCE/undated.json"
jq -e --argjson id "$today" --argjson h "$half" '[.content[] | select(.priceBasis != "FROM_PER_DAY")] == []
  and (.content[] | select(.id == $id) | .offer.amount == 111) and (.content[] | select(.id == $h) | .offer.amount == 200)' "$EVIDENCE/undated.json" > /dev/null

step "Refuse bad ranges" "A from without a to, a to without a from, a to before the from and a lowest price above the highest are each refused with 400."
for q in "from=2028-04-01" "to=2028-04-04" "from=2028-04-04&to=2028-04-01" "priceFrom=5&priceTo=1"; do
  api --expect 400 GET "/api/search/crew?$q" > "$EVIDENCE/range.json"
done

step "One day trip" "From and to on the same day search that one day; skippers with a two or five day minimum stay and the one booked that day are left out."
check "from=2028-04-02&to=2028-04-02" "$s2" "$s3" "$gap" "$pending" "$max2"

step "Filter by type" "The types filter keeps the skippers of any listed type."
check "$window&types=COOK" "$s1"
check "$window&types=COOK&types=DECKHAND" "$s1" "$s3"

step "Filter by licence" "The licenceTypes filter keeps the skippers holding any listed licence."
check "$window&licenceTypes=POWERBOAT" "$s2" "$s3"
check "$window&licenceTypes=SAILBOAT" "$s1" "$s3"

step "Filter by language" "The languages filter keeps the skippers speaking any listed language."
check "$window&languages=lang.greek" "$s1" "$s3"
check "$window&languages=lang.german" "$s2"
check "$window&languages=lang.greek&languages=lang.german" "$s1" "$s2" "$s3"

step "Filter by region" "A region keeps the skipper who departs from it, the one who departs from all of Greece, and, for the other region, the one who departs from a point inside it; Greece keeps all three. A skipper who departs from the second region and only cruises the first is found under the second, not the first."
check "$window&place=$r1" "$s1" "$s3"
check "$window&place=$r2" "$s2" "$s3"
api GET "/api/search/crew?from=2028-06-01&to=2028-06-03&place=$r1" > "$EVIDENCE/cruising-only.json"
jq -e --argjson c "$cruiser" 'all(.content[]; .id != $c)' "$EVIDENCE/cruising-only.json" > /dev/null
api GET "/api/search/crew?from=2028-06-01&to=2028-06-03&place=$r2" | jq -e --argjson c "$cruiser" 'any(.content[]; .id == $c)' > /dev/null
check "$window&place=$(place greece)" "$s1" "$s2" "$s3"

step "Filter by point" "A point inside the first region keeps that region's skipper and Greece's; the point the second skipper departs from keeps them, its sibling only Greece's; an unknown place gives an empty page and a malformed one 400."
check "$window&place=$l1" "$s1" "$s3"
check "$window&place=$l2" "$s2" "$s3"
check "$window&place=$l2b" "$s3"
cp "$EVIDENCE/last.json" "$EVIDENCE/sibling-point.json"
api GET "/api/search/crew?$window&place=place:999999999" | jq -e '.content == [] and .page.totalElements == 0' > /dev/null
api --expect 400 GET "/api/search/crew?$window&place=verify-search-crew-l2" > /dev/null

step "Combine filters" "Two filters together keep only the skippers that satisfy both."
check "$window&types=COOK&types=SKIPPER&languages=lang.greek" "$s1"

step "Filter by price" "priceFrom and priceTo keep the skippers whose trip total is inside the range, both ends included."
check "$window" "$s1" "$s2" "$s3"
t1=$(total "$s1") t3=$(total "$s3")
check "$window&priceFrom=$((t1 + 1))" "$s2" "$s3"
check "$window&priceTo=$t3" "$s1" "$s3"
check "$window&priceFrom=$((t1 + 1))&priceTo=$t3" "$s3"

step "Discounted prices" "In May one skipper costs 400 a day with 50% off (final 200), one 250 with none, one 30000000 with 80% off, and one 99 with 33% off (final 67, the discount rounded down to the cent); the offer charges the final amounts, and the price filter and the price sort use the trip totals built from them."
may="from=2028-05-01&to=2028-05-03"
check "$may" "$half" "$full" "$big"
jq -e --argjson h "$half" '.content[] | select(.id == $h) | .offer.amount == 400' "$EVIDENCE/last.json" > /dev/null
jq -e --argjson b "$big" '.content[] | select(.id == $b) | .offer.amount == 12000000' "$EVIDENCE/last.json" > /dev/null
cp "$EVIDENCE/last.json" "$EVIDENCE/discount-search.json"
th=$(total "$half")
check "$may&priceTo=$th" "$half"
cp "$EVIDENCE/last.json" "$EVIDENCE/discount-price-to.json"
check "$may&priceFrom=$((th + 1))" "$full" "$big"
cp "$EVIDENCE/last.json" "$EVIDENCE/discount-price-from.json"
api GET "/api/search/crew?size=50&$may&sort=price:DESC" > "$EVIDENCE/discount-sort-desc.json"
test "$(jq -c --argjson mine "$mine" '[.content[].id | select(. as $i | $mine | any(. == $i))]' "$EVIDENCE/discount-sort-desc.json")" = "[$big,$full,$half]"
odd_day="from=2028-05-10&to=2028-05-11"
check "$odd_day" "$odd"
jq -e --argjson o "$odd" '.content[] | select(.id == $o) | .offer.amount == 67' "$EVIDENCE/last.json" > /dev/null
cp "$EVIDENCE/last.json" "$EVIDENCE/discount-rounding.json"
to=$(total "$odd")
check "$odd_day&priceTo=$((to - 1))"
check "$odd_day&priceTo=$to" "$odd"
check "$odd_day&priceFrom=$to" "$odd"
check "$odd_day&priceFrom=$((to + 1))"

step "Trip length" "A three day trip hides the skippers with a five day minimum or a two day maximum; a six day trip shows the first, a seven day trip hides the one allowing six days at most."
check "$window" "$s1" "$s2" "$s3"
check "from=2028-04-01&to=2028-04-07" "$s1" "$s3" "$min5"
check "from=2028-04-01&to=2028-04-08" "$s3" "$min5"

step "Booked skippers" "An approved or pending booking on a day of the trip hides the skipper; a rejected booking and a booking starting on the last day of the trip do not."
check "from=2028-04-02&to=2028-04-04" "$s1" "$s2" "$s3" "$max2"

step "Paging" "Page one of size two holds the third match with the totals, and the default order is oldest first."
api GET "/api/search/crew?$window&size=2&page=1" > "$EVIDENCE/page.json"
jq -e --argjson id "$s3" '.content | length == 1 and .[0].id == $id' "$EVIDENCE/page.json" > /dev/null
jq -e '.page.number == 1 and .page.size == 2 and .page.totalElements == 3 and .page.totalPages == 2' "$EVIDENCE/page.json" > /dev/null
api GET "/api/search/crew?$window&size=50" > "$EVIDENCE/order.json"
test "$(jq -c --argjson mine "$mine" '[.content[].id | select(. as $i | $mine | any(. == $i))]' "$EVIDENCE/order.json")" = "[$s1,$s2,$s3]"
