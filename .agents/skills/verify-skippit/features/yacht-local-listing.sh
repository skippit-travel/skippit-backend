# An owner's yacht that Skippit keeps itself is found, shown and booked like a Nausys yacht, without a single call to Nausys.
# touches: src/main/java/com/skippit/provider/AdminYachtConnectionsRest.java src/main/java/com/skippit/provider/ProviderConnectionService.java src/main/java/com/skippit/provider/LocalCatalogue.java src/main/java/com/skippit/provider/TransformLocalYacht.java src/main/java/com/skippit/provider/LocalYachtDto.java src/main/java/com/skippit/provider/YachtImporter.java src/main/java/com/skippit/provider/YachtSupply.java src/main/java/com/skippit/yacht/YachtOffers.java src/main/java/com/skippit/yacht/YachtPhotos.java src/main/java/com/skippit/yacht/YachtService.java src/main/java/com/skippit/booking/BookingService.java src/main/java/com/skippit/booking/Quote.java src/main/java/com/skippit/payment/CheckoutService.java
# covers: POST /api/admin/yacht-connections, POST /api/admin/yacht-connections/{connectionId}/imports, GET /api/admin/yachts, GET /api/search/yachts, GET /api/product/yachts/{productId}, GET /api/bookings/overview, POST /api/bookings, POST /api/payments/braintree/checkout, POST /api/media
# expects: an admin creates an owner's local connection and imports the owner's yacht to sell at once: one listing the owner manages, sold through that connection, with its operator and its reference scoped to the connection (AdminYachtConnectionsRest.java: post, importYachts; ProviderConnectionService.java: create, importYachts; LocalCatalogue.java: apply; YachtImporter.java: apply, create; AdminYachtsRest.java: get) -> Import the owner's yacht
# expects: the same search and details serve the local and the Nausys yacht, each with the offer of the same eligibility and price rule (YachtService.java: search, findDetails; YachtOffers.java: matches, searchable) -> Search and details
# expects: the details list an uploaded photo before the remote ones, for a local and a Nausys yacht alike (YachtPhotos.java: all, main) -> Search and details
# expects: the overview of a trip gives a quote with the same total, and the booking keeps the quote, the local connection, the boat and both ends of the trip (BookingService.java: yachtOverview, quote, yachtTerms) -> Book the local yacht
# expects: a quote is checked again when the customer books: an expired one answers 409 quote.expired, one for other dates 409 quote.changed, an unknown one or another yacht's 404 quote.unknown, and a price the client sends is ignored (BookingService.java: yachtTerms; Quote.java: isExpired, isFor, sameTerms) -> Stale quotes, Book the local yacht
# expects: an overview for no guests answers 400 and stores no quote, and one for a trip past the priced days is not offered (BookingService.java: yachtOverview; YachtOffers.java: find) -> Stale quotes
# expects: booking and paying for the local yacht makes no Nausys call, while the same steps for the Nausys yacht do, so the count is live (YachtSupply.java: provider; CheckoutService.java: pay) -> Book the local yacht, Book the Nausys yacht
# expects: a later import that moves the yacht to another marina changes where search and details find it, while its booking keeps the departure, return, dates and price it was booked with (ProviderConnectionService.java: importYachts; BookingViews.java: departure; YachtOffers.java: upcoming) -> Later sync
# shares: nausys-data: Stub Breeze's June 2027 days, the stub's reservations and its call counts

p=verify-yacht-local-$$
adm=$p-adm cust=$p-cust own=$p-own
conn="" local=""
tmp=$(mktemp -d)
: > "$tmp/files"
breeze=$(yacht nausys 4001)
test -n "$breeze"
customer_bookings="select b.id from skp_booking b join skp_user u on u.id = b.user_fk where u.email = '$cust@example.test'"

cleanup() {
  curl -fsS -X POST "http://localhost:$NAUSYS_STUB_PORT/stub/reset" > /dev/null || true
  yacht nausys-occupancy > /dev/null || true
  db "delete from skp_nausys_reservation where booking_id in ($customer_bookings)" > /dev/null || true
  db "delete from skp_supplier_operation where booking_fk in ($customer_bookings); delete from skp_booking where id in ($customer_bookings)" > /dev/null || true
  [[ ! -s "$tmp/files" ]] || db "delete from skp_file where id in ($(paste -sd, "$tmp/files"))" > /dev/null || true
  [[ -z "$local" ]] || search-product --delete "$local" || true
  [[ -z "$conn" ]] || yacht forget "$conn" || true
  rm -rf "$tmp"
}

account $adm admin > /dev/null
account $cust user > /dev/null
curl -fsS -X POST "http://localhost:$NAUSYS_STUB_PORT/stub/reset" > /dev/null
yacht nausys-occupancy > /dev/null
owner_id=$(account $own business)
booking_calls() { curl -fsS "http://localhost:$NAUSYS_STUB_PORT/stub/calls" | jq '[to_entries[] | select(.key | startswith("booking/")) | .value] | add // 0'; }
marina=$(place ref "Alimos Marina")
convert -size 80x40 xc:blue "$tmp/$p.jpg"
attach() {
  local file
  file=$(api --as $adm POST /api/media -F "uploadType=GALLERY" -F "file=@$tmp/$p.jpg;type=image/jpeg")
  jq -er .id <<< "$file" >> "$tmp/files"
  db "update skp_file set product_fk = $1 where id = $(jq -er .id <<< "$file")" > /dev/null
  jq -er .original <<< "$file"
}

step "Import the owner's yacht" "The admin creates a local connection for the owner and imports Aura from the owner's data to sell at once. One active listing appears that the owner manages, sold, described and specified through that connection, with its operator and the owner's key scoped to the connection."
conn=$(yacht connection $adm LOCAL "$p" "$owner_id")
yachts=$(jq -nc --arg k "$p-aura" --arg n "$p Aura" --arg m "$marina" '[{key: $k, name: $n, operator: {key: "own", name: "Aura Charters", phone: "+30 210 000 2000", email: "aura@example.test"},
  cabins: 3, berths: 6, maxPersons: 6, photos: ["https://images.example.test/local/aura/main.jpg"], departure: $m,
  checkInTime: "17:00:00", checkOutTime: "09:00:00",
  rates: [{from: "2027-06-01", to: "2027-07-31", amount: 15000, currency: "EUR"}], requireApproval: false}]')
api --as $adm --json "$(jq -nc --argjson y "$yachts" --argjson o "$owner_id" '{mode: "SYNC", manager: "OWNER", owner: $o, yachts: $y}')" \
  POST /api/admin/yacht-connections/$conn/imports > "$EVIDENCE/import.json"
jq -e 'length == 1 and .[0].created == 1 and .[0].received == 1 and .[0].held == 0' "$EVIDENCE/import.json" > /dev/null
local=$(yacht named "$p Aura")
api --as $adm GET /api/admin/yachts | jq --argjson id "$local" '.[] | select(.id == $id)' > "$EVIDENCE/listing.json"
jq -e --argjson c "$conn" --argjson o "$owner_id" --arg k "$p-aura" '.status == "ACTIVE" and .current and .sellable and .manager == "OWNER" and .owner == $o
  and .specsSource == $c and .presentationSource == $c and .bookingSource == $c and .operator.name == "Aura Charters"
  and .references == [{id: .references[0].id, connection: $c, scope: "", key: $k}]' "$EVIDENCE/listing.json" > /dev/null

step "Search and details" "A photo is uploaded and put on Aura, another on Stub Breeze, as no upload route serves yachts yet. A search of Athens for 19-22 June for four finds both with their offers, and the details of each list the uploaded photo first, then the remote ones, with the same offer as the search."
local_photo=$(attach "$local")
breeze_photo=$(attach "$breeze")
api GET "/api/search/yachts?size=100&place=$(place ref Athens)&from=2027-06-19&to=2027-06-22&guests=4" > "$EVIDENCE/search.json"
jq -e --argjson l "$local" --argjson b "$breeze" '[.content[] | select(.id == $l or .id == $b) | {id, amount: .offer.amount}] | sort_by(.id)
  == ([{id: $l, amount: 45000}, {id: $b, amount: 60000}] | sort_by(.id))' "$EVIDENCE/search.json" > /dev/null
api GET "/api/product/yachts/$local?from=2027-06-19&to=2027-06-22&guests=4" > "$EVIDENCE/local-details.json"
api GET "/api/product/yachts/$breeze?from=2027-06-19&to=2027-06-22&guests=4" > "$EVIDENCE/breeze-details.json"
jq -e --arg u "$local_photo" '.trips[0].offer.amount == 45000 and [.images[].original] == [$u, "https://images.example.test/local/aura/main.jpg"]' "$EVIDENCE/local-details.json" > /dev/null
jq -e --arg u "$breeze_photo" --arg port "$NAUSYS_STUB_PORT" '.trips[0].offer.amount == 60000 and [.images[].original] == [$u, "http://localhost:\($port)/skippit-media/nausys/4001/main.png", "http://localhost:\($port)/skippit-media/nausys/4001/deck.png"]' "$EVIDENCE/breeze-details.json" > /dev/null

step "Stale quotes" "Booking Aura for 19-22 June with an expired quote answers 409 quote.expired, with a quote for 19-23 June 409 quote.changed, with an unknown quote or Stub Breeze's 404 quote.unknown; nothing is stored. An overview for no guests answers 400, and one for six months 404."
stale() { api --as $cust --expect "$1" --json "$(jq -nc --argjson p "$local" --arg q "$2" '{product: $p, from: "2027-06-19", to: "2027-06-22", guests: 4, quote: $q}')" POST /api/bookings | jq -r '.message // "none"'; }
expired=$(yacht quote $cust "$local" 2027-06-19 2027-06-22 4)
db "update skp_quote set expires_at = now() - interval '1 minute' where id = '$expired'" > /dev/null
{
  stale 409 "$expired"
  stale 409 "$(yacht quote $cust "$local" 2027-06-19 2027-06-23 4)"
  stale 404 00000000-0000-0000-0000-000000000000
  stale 404 "$(yacht quote $cust "$breeze" 2027-06-19 2027-06-22 4)"
} > "$EVIDENCE/stale-quotes.txt"
# a 404 carries no message body (Spring hides ResponseStatusException reasons), so the unknown quotes show as "none"
test "$(paste -sd' ' "$EVIDENCE/stale-quotes.txt")" = "quote.expired quote.changed none none"
test "$(db "select count(*) from skp_booking where product_fk = $local")" = 0
quotes=$(db "select count(*) from skp_quote where product_fk = $local")
api --as $cust --expect 400 GET "/api/bookings/overview?product=$local&from=2027-06-19&to=2027-06-22&guests=0" > "$EVIDENCE/no-guests.json"
test "$(db "select count(*) from skp_quote where product_fk = $local")" = "$quotes"
api --as $cust --expect 404 GET "/api/bookings/overview?product=$local&from=2027-06-01&to=2027-12-01&guests=4" > /dev/null

step "Book the local yacht" "The customer's overview of Aura for 19-22 June gives a quote with the searched total. Booking with it, with a made-up price the server ignores, and paying settles at once: the booking keeps the quote, the local connection, the boat and Alimos Marina at both ends, and Nausys gets no booking call."
before=$(booking_calls)
api --as $cust GET "/api/bookings/overview?product=$local&from=2027-06-19&to=2027-06-22&guests=4" > "$EVIDENCE/local-overview.json"
jq -e '.offer.amount == 45000 and (.quote.id | length) == 36' "$EVIDENCE/local-overview.json" > /dev/null
quote=$(jq -er .quote.id "$EVIDENCE/local-overview.json")
booked=$(api --as $cust --expect 201 --json "$(jq -nc --argjson p "$local" --arg q "$quote" '{product: $p, from: "2027-06-19", to: "2027-06-22", guests: 4, quote: $q, amount: 1, total: 1}')" POST /api/bookings | jq -er .bookingId)
api --as $cust POST "/api/payments/braintree/checkout?bookingId=$booked&nonce=stub-tx-$p-local&settle=true" > /dev/null
db "select b.book_status, b.payment_status, b.quote_fk::text = $(printf "'%s'" "$quote"), b.booking_connection_fk = $conn, b.vessel_fk = y.vessel_fk, b.departure_fk = b.return_fk and 'place:' || b.departure_fk = $(printf "'%s'" "$marina"), b.amount
    from skp_booking b join skp_yacht y on y.id = b.product_fk where b.id = $booked" | tee "$EVIDENCE/local-booking.txt"
test "$(cat "$EVIDENCE/local-booking.txt")" = "APPROVED|PAYMENT_CONFIRMED|t|t|t|t|45000"
test "$(booking_calls)" = "$before"
echo "Nausys booking calls before $before, after $(booking_calls)" > "$EVIDENCE/local-calls.txt"

step "Book the Nausys yacht" "The same customer books Stub Breeze for 19-22 June with its quote, pays, and the admin approves: Nausys gets booking calls this time and the booking is confirmed there."
before=$(booking_calls)
nausys_booking=$(api --as $cust --expect 201 --json "$(jq -nc --argjson p "$breeze" --arg q "$(yacht quote $cust "$breeze" 2027-06-19 2027-06-22 4)" '{product: $p, from: "2027-06-19", to: "2027-06-22", guests: 4, quote: $q}')" POST /api/bookings | jq -er .bookingId)
api --as $cust POST "/api/payments/braintree/checkout?bookingId=$nausys_booking&nonce=stub-tx-$p-nausys" > /dev/null
api --as $adm PUT /api/bookings/$nausys_booking/approve | jq -e '.bookStatus == "APPROVED"' > /dev/null
confirmed_at_nausys() { api --as $adm GET /api/admin/bookings | jq -e --argjson id "$nausys_booking" '.[] | select(.id == $id) | .booksWithSupplier and .supplier.status == "CONFIRMED"' > /dev/null; }
wait_for 10 confirmed_at_nausys
after=$(booking_calls)
echo "Nausys booking calls before $before, after $after" > "$EVIDENCE/nausys-calls.txt"
((after > before))

step "Later sync" "The admin imports Aura again, now based at Kos Marina: a search of Athens no longer finds it and one of the Dodecanese finds it at Kos, its details list only Kos, while the paid booking still departs from and returns to Alimos Marina with its dates and price."
kos=$(place ref "Kos Marina")
api --as $adm --json "$(jq -nc --argjson y "$(jq -c --arg k "$kos" 'map(.departure = $k)' <<< "$yachts")" --argjson o "$owner_id" '{mode: "SYNC", manager: "OWNER", owner: $o, yachts: $y}')" \
  POST /api/admin/yacht-connections/$conn/imports > "$EVIDENCE/reimport.json"
moved=$(yacht named "$p Aura")
test "$moved" = "$local"
api GET "/api/search/yachts?size=100&place=$(place ref Athens)&from=2027-07-03&to=2027-07-06&guests=4" | jq -e --argjson l "$local" 'all(.content[]; .id != $l)' > /dev/null
api GET "/api/search/yachts?size=100&place=$(place ref Dodecanese)&from=2027-07-03&to=2027-07-06&guests=4" > "$EVIDENCE/after-sync-search.json"
jq -e --argjson l "$local" 'any(.content[]; .id == $l and (.departures | map(.name)) == ["Kos Marina"])' "$EVIDENCE/after-sync-search.json" > /dev/null
api GET "/api/product/yachts/$local" | jq -e '[.departures[].departure.name] == ["Kos Marina"]' > /dev/null
api --as $cust GET /api/bookings/$booked > "$EVIDENCE/after-sync-booking.json"
jq -e --arg m "$marina" '.departure.ref == $m and .from == "2027-06-19" and .to == "2027-06-22" and .offer.amount == 45000 and .bookStatus == "APPROVED"' "$EVIDENCE/after-sync-booking.json" > /dev/null
test "$(db "select 'place:' || departure_fk || ' ' || 'place:' || return_fk from skp_booking where id = $booked")" = "$marina $marina"
