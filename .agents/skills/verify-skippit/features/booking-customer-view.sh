# A customer lists their own bookings and opens one, and anyone can ask whether they are the business behind a booking.
# shares: marketplace: reads the site-wide pricing and payment settings
# touches: src/main/java/com/skippit/booking/BookingService.java src/main/java/com/skippit/booking/BookingsRest.java src/main/java/com/skippit/booking/UserBookingsRest.java
# covers: GET /api/bookings/{bookingId}, GET /api/bookings/{bookingId}/me-info, GET /api/user/bookings
# expects: a customer lists only their own bookings, newest first by default, with the first page of ten (UserBookingsRest.java: get; BookingService.java: findForUser) -> List own bookings
# expects: the list pages by page and size and sorts by the sort parameter (UserBookingsRest.java: get; BookingService.java: findForUser) -> List own bookings
# expects: a customer without bookings gets an empty list, and the product's owner sees none as a customer (UserBookingsRest.java: get) -> List own bookings
# expects: an anonymous caller is refused the list, the booking and me-info (403) (UserBookingsRest.java: get, BookingsRest.java: get, BookingsRest.java: getMeInfo) -> Refuse others
# expects: a customer opens their booking with its status, dates, guests, offer, cancellation and conversation reference (BookingsRest.java: get; BookingService.java: findDetailsForUser) -> Open booking
# expects: another customer, the product's owner and an unknown id get 404 for the booking (BookingsRest.java: get; BookingService.java: findDetailsForUser) -> Refuse others
# expects: me-info says business for the owner of the booked product and not for the customer, another customer or an unknown booking (BookingsRest.java: getMeInfo; BookingService.java: findByIdAndHost) -> Me info

p=verify-booking-cust-view
own=$p-own c1=$p-c1 c2=$p-c2 c3=$p-c3
sid=""

cleanup() {
  convs=$(db "select conversation_fk from skp_booking where product_fk = ${sid:-0} and conversation_fk is not null" || true)
  [[ -z "$sid" ]] || search-product --delete "$sid" || true
  for c in $convs; do conversation --delete "$c" || true; done
  search-product --delete-geo "$p" || true
}

account $own business > /dev/null
for c in $c1 $c2 $c3; do account $c user > /dev/null; done
sid=$(search-product skipper $own --region $p-reg --location $p-loc --days 2027-06-01..2027-06-30:100)
loc=$(place ref $p-loc)
book() { api --as "$1" --expect 201 --json "$(jq -nc --argjson p "$sid" --arg f "$2" --arg t "$3" --arg d "$loc" '{product: $p, from: $f, to: $t, guests: 2, departure: $d}')" POST /api/bookings | jq -er .bookingId; }
b1=$(book $c1 2027-06-02 2027-06-04)
b2=$(book $c1 2027-06-06 2027-06-08)
b3=$(book $c1 2027-06-10 2027-06-12)
b4=$(book $c2 2027-06-15 2027-06-17)
echo "$b1 $b2 $b3 $b4" > "$EVIDENCE/booking-ids.txt"

step "List own bookings" "A customer with three bookings lists exactly those, newest first, pages them, sorts them oldest first, and empty accounts see nothing."
l=$(api --as $c1 GET /api/user/bookings)
echo "$l" > "$EVIDENCE/list.json"
jq -e --argjson b1 "$b1" --argjson b2 "$b2" --argjson b3 "$b3" '.page.totalElements == 3 and .page.size == 10 and .page.number == 0
  and [.content[].id] == [$b3, $b2, $b1] and all(.content[]; .user.id != null and .productType == "SKIPPER" and .bookStatus == "APPROVAL_PENDING")' <<< "$l" > /dev/null
p1=$(api --as $c1 GET "/api/user/bookings?page=1&size=2")
jq -e --argjson b1 "$b1" '.page.totalElements == 3 and .page.totalPages == 2 and .page.number == 1 and [.content[].id] == [$b1]' <<< "$p1" > /dev/null
asc=$(api --as $c1 GET "/api/user/bookings?sort=insertedAt:ASC")
jq -e --argjson b1 "$b1" --argjson b3 "$b3" '.content[0].id == $b1 and .content[2].id == $b3' <<< "$asc" > /dev/null
jq -e --argjson b4 "$b4" '.page.totalElements == 1 and .content[0].id == $b4' <<< "$(api --as $c2 GET /api/user/bookings)" > /dev/null
jq -e '.page.totalElements == 0 and (.content | length) == 0' <<< "$(api --as $c3 GET /api/user/bookings)" > /dev/null
jq -e '.page.totalElements == 0' <<< "$(api --as $own GET /api/user/bookings)" > /dev/null

step "Open booking" "The customer opens one of their bookings and sees its status, dates, guests, offer, cancellation and conversation reference."
d=$(api --as $c1 GET /api/bookings/$b2)
echo "$d" > "$EVIDENCE/details.json"
jq -e --argjson id "$b2" --argjson sid "$sid" '.id == $id and .productType == "SKIPPER" and .bookStatus == "APPROVAL_PENDING" and .paymentStatus == "PAYMENT_PENDING"
  and .product.id == $sid and .from == "2027-06-06" and .to == "2027-06-08" and .guests == 2 and .offer.amount == 200
  and .offer.total == (.offer.amount + .offer.commission + .offer.vat) and .conversation.id != null
  and .cancellation.fullRefundDate != null and .isHighSeason == false' <<< "$d" > /dev/null
test "$(jq -r .conversation.id <<< "$d")" = "$(db "select conversation_fk from skp_booking where id = $b2")"

step "Me info" "The owner of the booked product is told they are business; the customer, another customer and an unknown booking are told they are not."
jq -e '.isBusiness == true' <<< "$(api --as $own GET /api/bookings/$b2/me-info)" > /dev/null
jq -e '.isBusiness == false' <<< "$(api --as $c1 GET /api/bookings/$b2/me-info)" > /dev/null
jq -e '.isBusiness == false' <<< "$(api --as $c2 GET /api/bookings/$b2/me-info)" > /dev/null
jq -e '.isBusiness == false' <<< "$(api --as $own GET /api/bookings/999999999/me-info)" > /dev/null

step "Refuse others" "Another customer, the product's owner and an unknown id get 404 for a booking; an anonymous caller gets 403 everywhere."
api --as $c2 --expect 404 GET /api/bookings/$b2 > /dev/null
api --as $own --expect 404 GET /api/bookings/$b2 > /dev/null
api --as $c1 --expect 404 GET /api/bookings/999999999 > /dev/null
api --expect 403 GET /api/user/bookings > /dev/null
api --expect 403 GET /api/bookings/$b2 > /dev/null
api --expect 403 GET /api/bookings/$b2/me-info > /dev/null
