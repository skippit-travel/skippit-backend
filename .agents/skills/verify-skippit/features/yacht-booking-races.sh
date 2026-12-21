# Requests, trips and replaced listings that compete for one boat leave exactly one commitment for any night.
# shares: marketplace: reads the site-wide pricing and payment settings
# touches: src/main/java/com/skippit/booking/BookingService.java src/main/java/com/skippit/yacht/YachtOffers.java src/main/java/com/skippit/booking/BookingRepository.java src/main/java/com/skippit/yacht/VesselRepository.java src/main/resources/db/migration/V29__yacht_listings_and_providers.sql
# covers: POST /api/bookings, POST /api/bookings/trips, GET /api/bookings/overview
# expects: requests for one boat and the same nights sent at once store exactly one booking; the others are refused (BookingService.java: request, yachtTerms, saveCommitment; VesselRepository.java: lockById) -> Race for one boat
# expects: a trip and a request for the boat sent at once, on overlapping nights, store either the trip's two bookings or the request, never both (BookingService.java: createTrip, request, saveCommitment) -> Trip against a request
# expects: a booking on a replaced listing of the boat still holds its nights against the current listing: the overview of them answers 404, an earlier quote is refused, and so is a row written to the database (YachtOffers.java: find; BookingRepository.java: findOverlappingForUpdate; V29__yacht_listings_and_providers.sql: skp_booking_vessel_no_overlap) -> A replaced listing holds the boat

p=verify-yacht-races-$$
own=$p-own
sid="" yid="" old=""
customers=($p-c{1..6})

cleanup() {
  convs=$(db "select conversation_fk from skp_booking where product_fk = ${sid:-0} and conversation_fk is not null" || true)
  for id in $old $yid $sid; do search-product --delete "$id" || true; done
  for c in $convs; do conversation --delete "$c" || true; done
  search-product --delete-geo "$p" || true
}

for c in "${customers[@]}"; do account "$c" user > /dev/null; done
account $own business > /dev/null
sid=$(search-product skipper $own --types SKIPPER --region Attica --days 2027-09-01..2027-09-30:100)
yid=$(search-product yacht $p-yacht --region Attica --location $p-marina --days 2027-09-01..2027-09-30:200)
db "update skp_availability set require_approval = false where product_fk = $sid" > /dev/null
vessel=$(db "select vessel_fk from skp_yacht where id = $yid")
request() { jq -nc --argjson y "$yid" --arg f "$2" --arg t "$3" --arg q "$(yacht quote "$1" "$yid" "$2" "$3" 4)" '{product: $y, from: $f, to: $t, guests: 4, quote: $q}'; }
trip() { jq -nc --argjson y "$yid" --argjson s "$sid" --arg f "$2" --arg t "$3" --arg q "$(yacht quote "$1" "$yid" "$2" "$3" 4)" '{yacht: $y, skipper: $s, from: $f, to: $t, guests: 4, quote: $q}'; }
held() { db "select count(*) from skp_booking where vessel_fk = $vessel and status = 'ACTIVE' and book_status in ('APPROVAL_PENDING', 'APPROVED') and daterange(date_from::date, date_to::date) && daterange('$1', '$2')"; }

step "Race for one boat" "Six customers take quotes for 4-7 September, then all request the boat at once: one booking is stored and the other five are refused."
mkdir -p "$EVIDENCE/race"
bodies=()
for c in "${customers[@]}"; do bodies+=("$(request "$c" 2027-09-04 2027-09-07)"); done
for i in "${!customers[@]}"; do
  api --as "${customers[$i]}" --expect '201|404|409' --json "${bodies[$i]}" POST /api/bookings > "$EVIDENCE/race/$i.json" &
done
wait
grep -l bookingId "$EVIDENCE"/race/*.json > "$EVIDENCE/race-created.txt" || true
test "$(wc -l < "$EVIDENCE/race-created.txt")" -eq 1
test "$(held 2027-09-04 2027-09-07)" = 1

step "Trip against a request" "Three times, one customer sends a trip with the skipper while another requests the boat for overlapping nights, at once: each time either the trip's two bookings or the request are stored, never both."
for round in 10:13:11:12 15:18:16:19 20:23:19:21; do
  IFS=: read -r tf tt rf rt <<< "$round"
  tb=$(trip "${customers[0]}" 2027-09-$tf 2027-09-$tt)
  rb=$(request "${customers[1]}" 2027-09-$rf 2027-09-$rt)
  api --as "${customers[0]}" --expect '201|404|409' --json "$tb" POST /api/bookings/trips > "$EVIDENCE/trip-$tf.json" &
  api --as "${customers[1]}" --expect '201|404|409' --json "$rb" POST /api/bookings > "$EVIDENCE/request-$tf.json" &
  wait
  won=$(jq -s '[.[] | select(has("bookingId") or has("yachtBookingId"))] | length' "$EVIDENCE/trip-$tf.json" "$EVIDENCE/request-$tf.json")
  echo "round $round: trip $(jq -c "{yachtBookingId, skipperBookingId, status}" "$EVIDENCE/trip-$tf.json"), request $(jq -c "{bookingId, status}" "$EVIDENCE/request-$tf.json")" >> "$EVIDENCE/trip-rounds.txt"
  test "$won" = 1
  first=$(printf '%s\n' "$tf" "$rf" | sort | head -1) last=$(printf '%s\n' "$tt" "$rt" | sort | tail -1)
  test "$(held 2027-09-$first 2027-09-$last)" = 1
done

step "A replaced listing holds the boat" "A customer takes a quote on the current listing for 25-28 September. Then a former listing of the same boat gets an approved booking for 24-27 September: the overview of 25-28 September answers 404, the request with the earlier quote is refused, and the database refuses such a booking written straight to it."
late=$(request "${customers[3]}" 2027-09-25 2027-09-28)
old=$(db "insert into skp_product (id, inserted_at, updated_at, discriminator, status) values (nextval('skp_product_seq'), now(), now(), 'YACHT', 'DISABLED') returning id" | head -1)
db "insert into skp_yacht (id, vessel_fk, manager, is_current) values ($old, $vessel, 'SKIPPIT', false)" > /dev/null
search-product booking "$old" "${customers[2]}" 2027-09-24 2027-09-27 APPROVED > /dev/null
api --as "${customers[3]}" --expect 404 GET "/api/bookings/overview?product=$yid&from=2027-09-25&to=2027-09-28&guests=4" > /dev/null
api --as "${customers[3]}" --expect '404|409' --json "$late" POST /api/bookings | jq -c '{status, message}' > "$EVIDENCE/replaced-refused.json"
test "$(held 2027-09-24 2027-09-28)" = 1
! search-product booking "$yid" "${customers[3]}" 2027-09-25 2027-09-28 APPROVED 2> "$EVIDENCE/replaced-db.txt"
grep -q skp_booking_vessel_no_overlap "$EVIDENCE/replaced-db.txt"
