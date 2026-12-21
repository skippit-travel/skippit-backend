# A visitor searches the active yachts that can sail a trip, narrowed by place, guests, boat type and the trip's price.
# shares: marketplace: reads the site-wide pricing and payment settings
# touches: src/main/java/com/skippit/search/SearchRest.java src/main/java/com/skippit/search/YachtSearchFilters.java src/main/java/com/skippit/search/PricedResults.java src/main/java/com/skippit/yacht/YachtService.java src/main/java/com/skippit/yacht/YachtOffers.java src/main/java/com/skippit/yacht/YachtSearchResultResponse.java src/main/java/com/skippit/yacht/YachtCategoriesRest.java src/main/java/com/skippit/yacht/YachtRepository.java src/main/java/com/skippit/location/PlaceTree.java src/main/java/com/skippit/common/Trip.java src/main/java/com/skippit/search/PriceBasis.java src/main/java/com/skippit/yacht/YachtCategoryResponse.java
# covers: GET /api/search/yachts/nearby, GET /api/search/yachts, GET /api/commons/yacht-categories
# expects: nearby dates respect the filters and weekly schedule and each suggestion finds a yacht (SearchRest.java: nearby; YachtService.java: nearby; YachtOffers.java: nearby) -> Nearby dates
# expects: an anonymous visitor gets the active yachts that have a price on every night of the trip, each with the trip's total offer, its matched departure, boat type, capacity and charter type (SearchRest.java: searchYachts; YachtService.java: search; YachtSearchResultResponse.java: from) -> Search by dates
# expects: a yacht that is not active (a draft) is not listed (YachtOffers.java: sellable) -> Search by dates
# expects: a yacht missing a price on one night of the trip is not listed (YachtOffers.java: eligible) -> Search by dates
# expects: without dates the active yachts with a stay they can sail ahead are listed, priced from their cheapest free seven nights in a row, labelled per week, and otherwise from their shortest stay as a labelled weekly equivalent that names the stay's nights and total (YachtService.java: search; YachtOffers.java: indicative, stays) -> Search without dates, Undated stays
# expects: without dates a price range and a sort by price use that weekly price, and a place still narrows (PricedResults.java: page) -> Search without dates
# expects: the undated weekly price follows changing nightly rates, ignores an isolated cheap night, skips a week a booking blocks or whose arrival day the schedule forbids, keeps a weekly-only yacht's week, and a yacht that only takes shorter stays gets a weekly equivalent (YachtOffers.java: indicative, stays, allows, lastKnownFreeNights) -> Undated stays
# expects: the undated search looks at every future stay however far ahead: a yacht whose only week starts more than two years ahead is found with and without dates, a yacht whose cheapest week lies beyond two years is priced from it, and each departure point with a stay is listed once (YachtOffers.java: indicative, lastKnownFreeNights) -> Undated stays
# expects: a departure point whose season has no stay the yacht can sail is not offered in search, detail or the calendar, while the yacht's other point is (YachtOffers.java: upcoming, indicative; YachtService.java: findDetails, calendar) -> Undated stays
# expects: a from without a to, a to before the from, no guests, a negative price and a lowest price above the highest are refused with 400 (Trip.java: optional; YachtService.java: requireGuests, requirePriceRange; YachtSearchFilters.java: YachtSearchFilters) -> Refuse bad criteria
# expects: from and to on the same day search that one night (Trip.java: of) -> One day trip
# expects: priceFrom and priceTo keep the yachts whose trip total, commission and VAT included, is inside the range, both ends included (PricedResults.java: page) -> Filter by price
# expects: a sort by price orders by the trip total, cheaper first with ASC, and equal totals by listing id (PricedResults.java: order) -> Filter by price
# expects: guests keep the yachts whose capacity holds them, and a yacht without a stated capacity (YachtOffers.java: fits) -> Filter by guests
# expects: boat types keep the yachts whose model has one of them, an unknown type keeps none, and without a type a yacht of no type is listed (YachtOffers.java: searchable) -> Filter by boat type
# expects: the boat types of published listings are listed by name in the asked language (YachtCategoriesRest.java: list; YachtService.java: categories; YachtRepository.java: findPublishedCategories) -> Filter by boat type
# expects: a place keeps the yachts whose departure point is that place or lies inside it: a point, its region, the country, and the result names the matched point (YachtService.java: search; PlaceTree.java: openPointsWithin; YachtOffers.java: departures) -> Filter by place
# expects: a yacht with no departure point is never listed, and neither is one whose point is disabled (YachtOffers.java: searchable; PlaceTree.java: isOpenPoint) -> Search without dates, Filter by place
# expects: an unknown place gives an empty page (YachtService.java: search) -> Filter by place
# expects: a disabled region drops the yachts below it from its country and from anywhere (PlaceTree.java: isOpenPoint) -> Filter by place
# expects: a yacht with an approved booking, or one waiting for approval, on a night of the trip is not listed (YachtOffers.java: eligible) -> Booked yachts
# expects: a rejected booking, a deleted booking, and a booking starting on the return day do not hide a yacht (YachtOffers.java: eligible) -> Booked yachts
# expects: results come in pages of the requested size and number, counted after the price filter, with the totals (PricedResults.java: page) -> Paging
# expects: results are ordered by insertion time, oldest first, unless a sort is given (SearchRest.java: searchYachts) -> Paging

p=verify-search-yachts
cleanup() {
  local ids
  ids=$(yacht named "$p-%")
  [[ -z "$ids" ]] || search-product --delete $ids
  search-product --delete-geo $p-
  search-product --delete-category $p-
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
ordered() {
  local query=$1 got want
  shift
  want=$(jq -nc '[$ARGS.positional[]|tonumber]' --args "$@")
  got=$(api GET "/api/search/yachts?size=100&$query" | jq -c --argjson mine "$mine" '[.content[].id | select(. as $i | $mine | any(. == $i))]')
  test "$got" = "$want" || { echo "yacht search '$query': expected order $want, got $got" >&2; return 1; }
}
total() { jq -r --argjson id "$1" '.content[] | select(.id == $id) | .offer.total' "$EVIDENCE/last.json"; }

account $p-booker user > /dev/null
d=2028-03-01..2028-03-10
today_from=$(date -d '-1 day' +%F)
today_to=$(date -d '+1 day' +%F)
a=$(mk $p-a --days "$d:100" --category "$p-catamaran")
b=$(mk $p-b --days "$d:300" --max-persons 4)
gap=$(mk $p-gap --days "2028-03-01..2028-03-02:200")
draft=$(mk $p-draft --status DRAFT --days "$d:100")
approved=$(mk $p-approved --days "$d:100")
pending=$(mk $p-pending --days "$d:100")
rejected=$(mk $p-rejected --days "$d:100")
deleted=$(mk $p-deleted --days "$d:100")
edge=$(mk $p-edge --days "$d:100")
today=$(mk $p-today --days "$today_from..$today_to:111")
past=$(mk $p-past --days "$(date -d '-9 days' +%F)..$(date -d '-2 days' +%F):111")
april=2028-04-01..2028-04-10
at1=$(mk $p-at1 --region $p-reg --location $p-loc1 --days "$april:100")
at2=$(mk $p-at2 --region $p-reg --location $p-loc2 --days "$april:100")
nowhere=$(mk $p-nowhere --days "$april:100")
yacht departure "$nowhere" none
search-product booking "$approved" $p-booker 2028-03-02 2028-03-03 APPROVED > /dev/null
search-product booking "$pending" $p-booker 2028-03-03 2028-03-04 APPROVAL_PENDING > /dev/null
search-product booking "$rejected" $p-booker 2028-03-02 2028-03-03 REJECTED > /dev/null
search-product booking "$deleted" $p-booker 2028-03-02 2028-03-03 APPROVED DELETED > /dev/null
search-product booking "$edge" $p-booker 2028-03-04 2028-03-07 APPROVED > /dev/null
cat_id=$(db "select id from ycht_category where name->>'textEN' = '$p-catamaran'")
mine=$(jq -nc '[$ARGS.positional[]|tonumber]' --args "$a" "$b" "$gap" "$draft" "$approved" "$pending" "$rejected" "$deleted" "$edge" "$today" "$past" "$at1" "$at2" "$nowhere")
window="from=2028-03-01&to=2028-03-04"

step "Search by dates" "A visitor searches three nights; the active yachts priced on every night come back with the trip's total offer, the matched marina, boat type, capacity and charter type; a draft and a yacht with a missing night do not."
check "$window" "$a" "$b" "$rejected" "$deleted" "$edge"
cp "$EVIDENCE/last.json" "$EVIDENCE/dated.json"
jq -e --argjson a "$a" --argjson b "$b" --arg cat "$p-catamaran" '
  (.content | map(select(.id == $a))[0]) as $x | (.content | map(select(.id == $b))[0]) as $y
  | $x.offer == {amount: 300, commission: 30, vat: 79, total: 409} and $x.priceBasis == "TRIP"
  and $y.offer.amount == 900 and $y.maxPersons == 4 and $x.name == "verify-search-yachts-a"
  and $x.category.name == $cat and ($y | has("category") | not) and $x.charterType == "BAREBOAT"
  and ($x.departures | map(.name)) == ["Alimos Marina"]' "$EVIDENCE/dated.json" > /dev/null

step "Search without dates" "Without dates every active yacht with a stay ahead comes back with a weekly price from its cheapest free week; the yacht with two free nights, the one a booking leaves no free week and the one free only tonight and tomorrow get a labelled weekly equivalent of their shortest stay; the draft, the yacht with only past nights and the yacht with no departure point do not. A price range, a sort by price and a place use it."
check "" "$a" "$b" "$gap" "$approved" "$pending" "$rejected" "$deleted" "$edge" "$today" "$at1" "$at2"
cp "$EVIDENCE/last.json" "$EVIDENCE/undated.json"
basis() { jq -c --argjson id "$1" '.content[] | select(.id == $id) | [.priceBasis, .offer.amount, .stay.nights, .stay.offer.amount]' "$EVIDENCE/last.json"; }
test "$(basis "$a")" = '["FROM_PER_WEEK",700,null,null]'
test "$(basis "$approved")" = '["FROM_PER_WEEK",700,null,null]'
test "$(basis "$gap")" = '["FROM_PER_WEEK_EQUIVALENT",1400,1,200]'
test "$(basis "$edge")" = '["FROM_PER_WEEK_EQUIVALENT",700,1,100]'
test "$(basis "$today")" = '["FROM_PER_WEEK_EQUIVALENT",777,1,111]'

week_a=$(total "$a")

check "priceFrom=$((week_a + 1))" "$b" "$gap" "$today"
ordered "sort=price:ASC&priceFrom=$((week_a + 1))" "$today" "$gap" "$b"
check "place=$(place ref $p-loc1)&sort=price:asc" "$at1"
cp "$EVIDENCE/last.json" "$EVIDENCE/no-dates-loc1.json"

step "Refuse bad criteria" "A from without a to, a to before the from, zero guests, a negative price and a lowest price above the highest are each refused with 400."
api --expect 400 GET "/api/search/yachts?from=2028-03-01" > /dev/null
api --expect 400 GET "/api/search/yachts?from=2028-03-04&to=2028-03-01" > "$EVIDENCE/reversed.json"
api --expect 400 GET "/api/search/yachts?guests=0" > /dev/null
api --expect 400 GET "/api/search/yachts?priceFrom=-1" > /dev/null
api --expect 400 GET "/api/search/yachts?priceFrom=5&priceTo=1" > /dev/null

step "One day trip" "From and to on the same day search that one night; the yacht booked that night is left out."
check "from=2028-03-02&to=2028-03-02" "$a" "$b" "$gap" "$pending" "$rejected" "$deleted" "$edge"

step "Filter by price" "priceFrom and priceTo keep the yachts whose trip total is inside the range, both ends included, and a price sort orders by that total, equal totals by id."
api GET "/api/search/yachts?size=100&$window" > "$EVIDENCE/last.json"
trip_a=$(total "$a")
trip_b=$(total "$b")
check "$window&priceFrom=$((trip_a + 1))" "$b"
check "$window&priceTo=$trip_a" "$a" "$rejected" "$deleted" "$edge"
check "$window&priceFrom=$trip_a&priceTo=$trip_b" "$a" "$b" "$rejected" "$deleted" "$edge"
check "$window&priceFrom=$((trip_a + 1))&priceTo=$((trip_b - 1))"
ordered "$window&sort=price:ASC" $(printf '%s\n' "$a" "$rejected" "$deleted" "$edge" | sort -n) "$b"
ordered "$window&sort=price:DESC" "$b" $(printf '%s\n' "$a" "$rejected" "$deleted" "$edge" | sort -n)

step "Filter by guests" "Four guests keep the yacht for four and the yachts without a stated capacity; five drop the yacht for four."
check "$window&guests=4" "$a" "$b" "$rejected" "$deleted" "$edge"
check "$window&guests=5" "$a" "$rejected" "$deleted" "$edge"

step "Filter by boat type" "The boat type keeps only its yacht, an unknown type keeps none, and the type is listed by its name in English and Greek."
check "$window&categories=$cat_id" "$a"
check "$window&categories=999999999"
api GET "/api/commons/yacht-categories?locale=en" > "$EVIDENCE/categories-en.json"
jq -e --argjson id "$cat_id" --arg n "$p-catamaran" 'any(.[]; . == {id: $id, name: $n})' "$EVIDENCE/categories-en.json" > /dev/null
api GET "/api/commons/yacht-categories?locale=el" | jq -e --argjson id "$cat_id" --arg n "$p-catamaran EL" 'any(.[]; . == {id: $id, name: $n})' > /dev/null

step "Booked yachts" "An approved or pending booking on a night of the trip hides the yacht; a rejected booking, a deleted one and a booking starting on the return day do not."
check "from=2028-03-02&to=2028-03-04" "$a" "$b" "$rejected" "$deleted" "$edge"

step "Paging" "Page one of size two holds the third and fourth match counted after the price filter, with the totals, and the default order is oldest first."
api GET "/api/search/yachts?$window&size=2&page=1&priceTo=$trip_a" > "$EVIDENCE/page.json"
jq -e --argjson id "$deleted" '.content | length == 2 and .[0].id == $id' "$EVIDENCE/page.json" > /dev/null
jq -e '.page.number == 1 and .page.size == 2 and .page.totalElements == 4 and .page.totalPages == 2' "$EVIDENCE/page.json" > /dev/null
ordered "$window" "$a" "$b" "$rejected" "$deleted" "$edge"

step "Filter by place" "A departure point keeps the yacht based there and names it; its region and Greece keep both yachts of the region; a disabled point drops its yacht, and a disabled region drops both from Greece and from anywhere; an unknown place keeps none."
april_window="from=2028-04-01&to=2028-04-04"
check "$april_window" "$at1" "$at2"
check "$april_window&place=$(place ref $p-loc1)" "$at1"
cp "$EVIDENCE/last.json" "$EVIDENCE/place-loc1.json"
jq -e --argjson id "$at1" --arg n "$p-loc1" '(.content | map(select(.id == $id))[0].departures | map(.name)) == [$n]' "$EVIDENCE/place-loc1.json" > /dev/null
check "$april_window&place=$(place ref $p-reg)" "$at1" "$at2"
cp "$EVIDENCE/last.json" "$EVIDENCE/place-region.json"
check "$april_window&place=$(place greece)" "$at1" "$at2"
check "$april_window&place=$(place ref Attica)"
db "update skp_place set status = 'DISABLED' where name->>'textEN' = '$p-loc2'" > /dev/null
check "$april_window&place=$(place ref $p-reg)" "$at1"
db "update skp_place set status = 'ACTIVE' where name->>'textEN' = '$p-loc2'" > /dev/null
db "update skp_place set status = 'DISABLED' where name->>'textEN' = '$p-reg'" > /dev/null
check "$april_window&place=$(place greece)"
check "$april_window"
db "update skp_place set status = 'ACTIVE' where name->>'textEN' = '$p-reg'" > /dev/null
check "$april_window&place=place:999999999"

step "Undated stays" "Without dates, a yacht whose nights cost 50 on 1 May, 150 to 7 May and 120 from 8 to 14 May is priced 840 for 8-14 May, not from the cheap night; the same yacht with 10 May booked is priced 950, and with arrivals only on Tuesdays 1020. A weekly-only yacht that takes Saturday arrivals is priced 700 a week and its calendar offers only Saturdays and whole weeks. A yacht that takes only three nights shows 700 as a weekly equivalent of its 3-night stay of 300. A yacht that sails from one point in April, unpriced, and another in May is found and shown only at the May point, and its calendar refuses the April one. A yacht free only from two years ahead is found with and without dates and priced 630 from that week. A yacht that sails from one point in early May and again in two years, and from another in late May, is priced 560 from its week in two years, not 1050 from May, and lists each point once; at the late-May point alone it is priced 1050."
may=2028-05-01..2028-05-14
rated() {
  local id
  id=$(mk "$@" --days "$may:150")
  db "update skp_availability_date set amount = case when date = '2028-05-01' then 50 when date >= '2028-05-08' then 120 else 150 end where availability_fk in (select id from skp_availability where product_fk = $id)" > /dev/null
  echo "$id"
}
schedule() { db "select id from skp_yacht_schedule where yacht_fk = $1"; }
rates=$(rated $p-rates)
blocked=$(rated $p-blocked)
search-product booking "$blocked" $p-booker 2028-05-10 2028-05-11 APPROVED > /dev/null
tuesdays=$(rated $p-tuesdays)
db "insert into skp_yacht_schedule_check_in_day (schedule_fk, day) values ($(schedule "$tuesdays"), 'TUESDAY')" > /dev/null
weekly=$(mk $p-weekly --category "$p-weekly-type" --max-persons 6 --days "2028-05-01..2028-05-20:100")
db "update skp_yacht_schedule set weekly_rates = true where yacht_fk = $weekly; insert into skp_yacht_schedule_check_in_day (schedule_fk, day) values ($(schedule "$weekly"), 'SATURDAY')" > /dev/null
short=$(mk $p-short --days "2028-05-01..2028-05-20:100" --min 3 --max 3)
season=$(mk $p-season --region $p-reg --location $p-loc2 --days "$may:100")
db "update skp_yacht_schedule set valid_from = '2028-05-01', valid_to = '2028-05-31' where yacht_fk = $season;
    insert into skp_yacht_schedule (id, inserted_at, updated_at, status, yacht_fk, departure_fk, return_fk, time_zone, valid_from, valid_to)
    select nextval('skp_yacht_schedule_seq'), now(), now(), 'ACTIVE', $season, id, id, 'Europe/Athens', '2028-04-01', '2028-04-30' from skp_place where name->>'textEN' = '$p-loc1'" > /dev/null
far_from=$(date -d '+2 years +10 days' +%F)
far_to=$(date -d '+2 years +20 days' +%F)
far=$(mk $p-far --days "$far_from..$far_to:90")
later=$(mk $p-later --region $p-reg --location $p-loc2 --days "2028-05-01..2028-05-31:150")
db "insert into skp_availability_date (id, availability_fk, date, amount, discount)
      select nextval('skp_availability_date_seq'), (select id from skp_availability where product_fk = $later), d, 80, 0 from generate_series('$far_from'::date, '$far_to'::date, '1 day') d;
    update skp_yacht_schedule set valid_from = '2028-05-01', valid_to = '2028-05-16' where yacht_fk = $later;
    insert into skp_yacht_schedule (id, inserted_at, updated_at, status, yacht_fk, departure_fk, return_fk, time_zone, valid_from, valid_to)
      select nextval('skp_yacht_schedule_seq'), now(), now(), 'ACTIVE', $later, id, id, 'Europe/Athens', w.f, w.t
      from skp_place, (values ('$p-loc1', '2028-05-16'::date, '2028-06-01'::date), ('$p-loc2', '$far_from'::date, '$far_to'::date + 1)) w(n, f, t) where name->>'textEN' = w.n" > /dev/null
mine=$(jq -nc '[$ARGS.positional[]|tonumber]' --args "$rates" "$blocked" "$tuesdays" "$weekly" "$short" "$season" "$far" "$later")
check "" "$rates" "$blocked" "$tuesdays" "$weekly" "$short" "$season" "$far" "$later"
cp "$EVIDENCE/last.json" "$EVIDENCE/undated-stays.json"
test "$(basis "$rates")" = '["FROM_PER_WEEK",840,null,null]'
test "$(basis "$blocked")" = '["FROM_PER_WEEK",950,null,null]'
test "$(basis "$tuesdays")" = '["FROM_PER_WEEK",1020,null,null]'
test "$(basis "$weekly")" = '["FROM_PER_WEEK",700,null,null]'
test "$(basis "$short")" = '["FROM_PER_WEEK_EQUIVALENT",700,3,300]'
test "$(basis "$far")" = '["FROM_PER_WEEK",630,null,null]'
test "$(basis "$later")" = '["FROM_PER_WEEK",560,null,null]'
jq -e --argjson id "$later" --arg a "$p-loc2" --arg b "$p-loc1" '(.content[] | select(.id == $id) | .departures | map(.name)) == [$a, $b]' "$EVIDENCE/undated-stays.json" > /dev/null
jq -e --argjson id "$season" --arg n "$p-loc2" '(.content[] | select(.id == $id) | .departures | map(.name)) == [$n]' "$EVIDENCE/undated-stays.json" > /dev/null
ordered "sort=price:ASC" "$later" "$far" "$weekly" "$short" "$season" "$rates" "$blocked" "$tuesdays"
check "from=$far_from&to=$(date -d "$far_from +7 days" +%F)" "$far" "$later"
check "place=$(place ref $p-loc1)" "$later"
cp "$EVIDENCE/last.json" "$EVIDENCE/undated-later-at-loc1.json"
test "$(basis "$later")" = '["FROM_PER_WEEK",1050,null,null]'
jq -e --argjson id "$later" --arg b "$p-loc1" '(.content[] | select(.id == $id) | .departures | map(.name)) == [$b]' "$EVIDENCE/last.json" > /dev/null
check "place=$(place ref $p-loc2)" "$season" "$later"
api GET "/api/product/yachts/$season" > "$EVIDENCE/season-detail.json"
jq -e --arg n "$p-loc2" '(.departures | map(.departure.name)) == [$n]' "$EVIDENCE/season-detail.json" > /dev/null
api GET "/api/product/yachts/$season/calendar?departure=$(place ref $p-loc2)" | jq -e '.arrivals | length > 0' > /dev/null
api GET "/api/product/yachts/$season/calendar?departure=$(place ref $p-loc1)" | jq -e '.arrivals == []' > /dev/null
weekly_departure=$(db "select departure_fk from skp_yacht_schedule where yacht_fk = $weekly")
api GET "/api/product/yachts/$weekly/calendar?departure=place:$weekly_departure" > "$EVIDENCE/weekly-calendar.json"
jq -e '.arrivals == ["2028-05-06", "2028-05-13"]' "$EVIDENCE/weekly-calendar.json" > /dev/null
api GET "/api/product/yachts/$weekly/calendar?departure=place:$weekly_departure&from=2028-05-06" > "$EVIDENCE/weekly-returns.json"
jq -e '.returns == ["2028-05-13", "2028-05-20"]' "$EVIDENCE/weekly-returns.json" > /dev/null

step "Nearby dates" "For six nights the weekly yacht offers its two Saturday weeks. Both dates find it, while a lower budget, too many guests or another place exclude it."
weekly_type=$(db "select id from ycht_category where name->>'textEN' = '$p-weekly-type'")
nearby="/api/search/yachts/nearby?categories=$weekly_type&from=2028-05-01&to=2028-05-07"
filters="place=place:$weekly_departure&guests=6&priceTo=954"
api GET "$nearby&$filters" > "$EVIDENCE/nearby.json"
jq -e '. == [{"from":"2028-05-06","to":"2028-05-13"},{"from":"2028-05-13","to":"2028-05-20"}]' "$EVIDENCE/nearby.json" > /dev/null
while read -r from to; do
  check "categories=$weekly_type&$filters&from=$from&to=$to" "$weekly"
done < <(jq -r '.[] | [.from, .to] | @tsv' "$EVIDENCE/nearby.json")
for filter in 'guests=7' 'priceTo=953' 'priceFrom=955' "place=$(place ref $p-loc1)"; do
  api GET "$nearby&$filter" | jq -e '. == []' > /dev/null
done
