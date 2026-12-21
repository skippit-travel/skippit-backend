# Search, details, the calendar, the overview, a booking and a yacht-and-skipper trip agree on which yacht trips exist, at any length: the yacht's priced days, its own longest trip and its state decide, never a fixed cap.
# shares: marketplace: reads the site-wide pricing and payment settings
# touches: src/main/java/com/skippit/yacht/YachtOffers.java src/main/java/com/skippit/yacht/YachtService.java src/main/java/com/skippit/search/PricedResults.java src/main/java/com/skippit/booking/BookingService.java src/main/java/com/skippit/common/Trip.java
# covers: GET /api/search/yachts, GET /api/product/yachts/{productId}, GET /api/product/yachts/{id}/calendar, GET /api/bookings/overview, POST /api/bookings, POST /api/bookings/trips, PUT /api/bookings/{bookingId}/cancel
# expects: a yacht priced for the whole trip with no longest trip is offered for 90 and 91 nights by every path, at the price of its nights, and both trips can be booked alone or with a skipper (YachtOffers.java: matches, find, searchable, calendar, allows; YachtService.java: search, findDetails, calendar; BookingService.java: yachtOverview, yachtTerms, createTrip) -> Long trips
# expects: a yacht whose longest trip is 90 nights is offered for 90 and refused for 91 by every path, and a disabled yacht for neither (YachtOffers.java: eligible, sellable) -> Longest trip and disabled yacht
# expects: a span far past or before the priced days, up to the first and last dates Java knows, is refused by every path without a server error, and a search sorted by price still answers (Trip.java: of, optional; YachtOffers.java: eligible; PricedResults.java: order) -> Excessive spans
# expects: a same-day trip is one night and a two-night trip two, by every path, the calendar offering the next day as the one-night return (Trip.java: of; YachtOffers.java: returns) -> Short trips

p=verify-trip-length-$$
adm=$p-adm cust=$p-cust own=$p-own
open="" capped="" off="" sid=""
mine="select b.id from skp_booking b join skp_user u on u.id = b.user_fk where u.email = '$cust@example.test'"

cleanup() {
  convs=$(db "select conversation_fk from skp_booking where product_fk = ${sid:-0} and conversation_fk is not null" || true)
  db "delete from skp_booking where id in ($mine)" > /dev/null || true
  for id in $open $capped $off $sid; do search-product --delete "$id" || true; done
  for c in $convs; do conversation --delete "$c" || true; done
  search-product --delete-geo "$p" || true
}

account $adm admin > /dev/null
account $cust user > /dev/null
account $own business > /dev/null
season=2027-06-01..2027-09-30:100
open=$(search-product yacht "$p open" --region Attica --location "$p-marina" --days $season)
capped=$(search-product yacht "$p capped" --region Attica --location "$p-marina" --days $season --max 90)
off=$(search-product yacht "$p off" --region Attica --location "$p-marina" --days $season)
sid=$(search-product skipper $own --types SKIPPER --region Attica --days $season)
db "update skp_availability set require_approval = false where product_fk = $sid" > /dev/null
attica=$(place ref Attica)
marina=$(place ref "$p-marina")

body() { jq -nc --argjson y "$1" --arg f "$2" --arg t "$3" --arg q "$4" '{product: $y, from: $f, to: $t, guests: 4, quote: $q}'; }
trip_body() { jq -nc --argjson y "$1" --argjson s "$sid" --arg f "$2" --arg t "$3" --arg q "$4" '{yacht: $y, skipper: $s, from: $f, to: $t, guests: 4, quote: $q}'; }
code() { curl -s -o /dev/null -w '%{http_code}' "$@"; }
offers() {
  local y=$1 from=$2 to=$3 at=${3//+/%2B} quote listed detail check overview booked trip id
  listed=$(api --expect '200|400' GET "/api/search/yachts?size=100&place=$attica&from=$from&to=$at&guests=4&sort=price:asc" | jq -r --argjson y "$y" '[.content[]? | select(.id == $y) | .offer.amount] | first // "-"')
  detail=$(api --expect '200|400|404' GET "/api/product/yachts/$y?from=$from&to=$at&guests=4" | jq -r '.trips[0].offer.amount // "-"')
  back=$to
  [[ $to != "$from" ]] || back=$(date -d "$from +1 day" +%F)
  check=$(api --expect '200|400|404' GET "/api/product/yachts/$y/calendar?departure=$marina&from=$from" | jq -r --arg to "$back" 'if (.returns // []) | index($to) then "yes" else "-" end')
  overview=$(api --as $cust --expect '200|400|404' GET "/api/bookings/overview?product=$y&from=$from&to=$at&guests=4")
  quote=$(jq -r '.quote.id // empty' <<< "$overview")
  overview=$(jq -r '.offer.amount // .status' <<< "$overview")
  booked=$(api --as $cust --expect '201|404' --json "$(body "$y" "$from" "$to" "${quote:-${5:-00000000-0000-0000-0000-000000000000}}")" POST /api/bookings)
  id=$(jq -r '.bookingId // empty' <<< "$booked")
  if [[ -n $id ]]; then
    booked=201
    api --as $cust PUT /api/bookings/$id/cancel > /dev/null
    quote=$(jq -er .quote.id <<< "$(api --as $cust GET "/api/bookings/overview?product=$y&from=$from&to=$at&guests=4&skipper=$sid")")
  else
    booked=$(jq -r .status <<< "$booked")
  fi
  trip=$(api --as $cust --expect '201|404' --json "$(trip_body "$y" "$from" "$to" "${quote:-${5:-00000000-0000-0000-0000-000000000000}}")" POST /api/bookings/trips)
  id=$(jq -r '.yachtBookingId // empty' <<< "$trip")
  if [[ -n $id ]]; then
    trip=201
    api --as $cust PUT /api/bookings/$id/cancel > /dev/null
  else
    trip=$(jq -r .status <<< "$trip")
  fi
  echo "search=$listed detail=$detail calendar=$check overview=$overview booking=$booked trip=$trip"
}

step "Long trips" "A yacht priced for June to September at 100 a night, with no longest trip, is found, shown, offered by its calendar and quoted for 5 June to 3 September (90 nights) and to 4 September (91 nights) at 9000 and 9100, and a customer books each trip alone and with a skipper, canceling each booking again."
{
  echo "open 90: $(offers "$open" 2027-06-05 2027-09-03)"
  echo "open 91: $(offers "$open" 2027-06-05 2027-09-04)"
} | tee "$EVIDENCE/long-trips.txt"
test "$(sed -n 1p "$EVIDENCE/long-trips.txt")" = "open 90: search=9000 detail=9000 calendar=yes overview=9000 booking=201 trip=201"
test "$(sed -n 2p "$EVIDENCE/long-trips.txt")" = "open 91: search=9100 detail=9100 calendar=yes overview=9100 booking=201 trip=201"

step "Longest trip and disabled yacht" "A yacht with the same days whose longest trip is 90 nights is offered and booked for 90 nights and refused by every path for 91. Another yacht is quoted for two nights and then disabled: every path refuses it for 90 and 91 nights, also with that quote."
short=$(yacht quote $cust "$capped" 2027-06-10 2027-06-12 4)
offquote=$(yacht quote $cust "$off" 2027-06-10 2027-06-12 4)
db "update skp_product set status = 'DISABLED' where id = $off" > /dev/null
{
  echo "capped 90: $(offers "$capped" 2027-06-05 2027-09-03)"
  echo "capped 91: $(offers "$capped" 2027-06-05 2027-09-04 "$short")"
  echo "off 90: $(offers "$off" 2027-06-05 2027-09-03 "$offquote")"
  echo "off 91: $(offers "$off" 2027-06-05 2027-09-04 "$offquote")"
} | tee "$EVIDENCE/longest-and-disabled.txt"
diff <(cat <<EOF
capped 90: search=9000 detail=9000 calendar=yes overview=9000 booking=201 trip=201
capped 91: search=- detail=- calendar=- overview=404 booking=404 trip=404
off 90: search=- detail=- calendar=- overview=404 booking=404 trip=404
off 91: search=- detail=- calendar=- overview=404 booking=404 trip=404
EOF
) "$EVIDENCE/longest-and-disabled.txt"

step "Excessive spans" "Trips from 5 June 2027 to 5 June 2127, to 31 December 9999, to 30 December 294276, the last day the database stores, and to the last date Java knows, and trips to 12 June from 2 January 4713 BC, the first day the database stores, and from the first date Java knows, are refused by every path with a quote for two nights at hand (dates Java cannot store as a stay with 400, the rest with 404), quickly and without a server error, also by a search sorted by price."
quote=$(yacht quote $cust "$open" 2027-06-10 2027-06-12 4)
start=$(date +%s)
{
  echo "century: $(offers "$open" 2027-06-05 2127-06-05 "$quote")"
  echo "year 9999: $(offers "$open" 2027-06-05 9999-12-31 "$quote")"
  echo "last stored day: $(offers "$open" 2027-06-05 +294276-12-30 "$quote")"
  echo "last date: $(offers "$open" 2027-06-05 +999999999-12-31 "$quote")"
  echo "first stored day: $(offers "$open" -4712-01-02 2027-06-12 "$quote")"
  echo "first date: $(offers "$open" -999999999-01-01 2027-06-12 "$quote")"
} | tee "$EVIDENCE/excessive.txt"
echo "took $(( $(date +%s) - start )) s" | tee -a "$EVIDENCE/excessive.txt"
test "$(grep -cE 'search=- detail=- calendar=- overview=40[04] booking=404 trip=404' "$EVIDENCE/excessive.txt")" = 6
(( $(date +%s) - start < 30 ))

step "Short trips" "A same-day trip on 10 June is one night at 100 and 10 to 12 June two nights at 200, by every path, booked alone and with a skipper."
{
  echo "same day: $(offers "$open" 2027-06-10 2027-06-10)"
  echo "two nights: $(offers "$open" 2027-06-10 2027-06-12)"
} | tee "$EVIDENCE/short-trips.txt"
diff <(cat <<EOF
same day: search=100 detail=100 calendar=yes overview=100 booking=201 trip=201
two nights: search=200 detail=200 calendar=yes overview=200 booking=201 trip=201
EOF
) "$EVIDENCE/short-trips.txt"
