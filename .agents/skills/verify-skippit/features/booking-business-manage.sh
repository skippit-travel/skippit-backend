# A business owner lists the bookings of their products with quick filters, opens one, and approves, rejects or cancels it.
# shares: marketplace: reads the site-wide pricing and payment settings
# touches: src/main/java/com/skippit/booking/BookingService.java src/main/java/com/skippit/booking/BookingsSpecs.java src/main/java/com/skippit/booking/BookingsRest.java src/main/java/com/skippit/booking/BusinessBookingsRest.java src/main/java/com/skippit/booking/BookingViews.java src/main/java/com/skippit/booking/Booking.java src/main/java/com/skippit/booking/BookingAction.java src/main/java/com/skippit/booking/BookingDetailsResponse.java src/main/java/com/skippit/booking/BookingResponse.java
# covers: GET /api/business/bookings, GET /api/business/bookings/{id}, PUT /api/bookings/{bookingId}/approve, PUT /api/bookings/{bookingId}/reject, PUT /api/bookings/{bookingId}/cancel
# expects: a business owner lists only the bookings of their own products, newest first, with the first page of ten (BusinessBookingsRest.java: get; BookingService.java: findForUser) -> List bookings
# expects: the list pages by page and size and sorts by the sort parameter (BusinessBookingsRest.java: get; BookingService.java: findForUser) -> List bookings
# expects: the pending quick filter lists upcoming bookings still waiting for approval (BookingService.java: findForUser) -> Quick filters
# expects: the current quick filter lists approved bookings from their check-in day up to, not including, their check-out day (BookingService.java: findForUser, BookingsSpecs.java: current) -> Quick filters
# expects: the current quick filter leaves out pending and canceled bookings whose dates include today, and an approved booking that checks out today (BookingService.java: findForUser, BookingsSpecs.java: current) -> Quick filters
# expects: the upcoming quick filter lists approved bookings that start after today (BookingService.java: findForUser) -> Quick filters
# expects: an unknown quick filter lists every booking of the owner (BookingService.java: findForUser) -> Quick filters
# expects: an account without the business authority is refused the list (403), and so is an anonymous caller (BusinessBookingsRest.java: get, AuthUser.java: isBusiness) -> Refuse others
# expects: a business owner without bookings gets an empty list (BusinessBookingsRest.java: get) -> List bookings
# expects: the owner opens a booking of their product with the customer, status, dates, offer and cancellation (BusinessBookingsRest.java: get; BookingService.java: findDetailsByIdAndHost) -> Open booking
# expects: the owner's details and list name the booking's departure point and offer approve, reject and cancel while it waits for the owner, the customer's own view of it offers no approval, and after approving only cancel is left (BookingViews.java: details, summaries, summary; Booking.java: actionsFor, awaitsHostDecision, isCancelableByHost) -> Open booking, Approve
# expects: another business, a customer and an unknown id get 404 for a booking details (BusinessBookingsRest.java: get; BookingService.java: findDetailsByIdAndHost) -> Refuse others
# expects: the owner approves a booking and the customer is told by email (BookingsRest.java: approve; BookingService.java: approve) -> Approve
# expects: the owner rejects a booking and the customer is told by email (BookingsRest.java: reject; BookingService.java: reject) -> Reject
# expects: the owner cancels a booking and the customer is told by email (BookingsRest.java: cancel; BookingService.java: cancel) -> Cancel
# expects: an admin may approve, reject or cancel the booking of any product, under the same status rules as the owner (BookingService.java: changeStatus) -> Admin changes
# expects: another business and an unknown id get 404 on approve, reject and cancel, the customer on approve and reject, and the booking stays unchanged (BookingService.java: changeStatus) -> Refuse others
# expects: an anonymous caller is refused approve, reject and cancel (403) (BookingsRest.java: approve, BookingsRest.java: reject, BookingsRest.java: cancel) -> Refuse others

p=verify-booking-mng
own=$p-own oth=$p-oth cust=$p-cust adm=$p-adm
sid="" boat1="" boat2=""

cleanup() {
  convs=$(db "select conversation_fk from skp_booking where product_fk = ${sid:-0} and conversation_fk is not null" || true)
  search-product --delete $sid $boat1 $boat2 || true
  for c in $convs; do conversation --delete "$c" || true; done
  search-product --delete-geo "$p" || true
}

owner_id=$(account $own business)
account $oth business > /dev/null
account $adm admin > /dev/null
account $cust user > /dev/null
sid=$(search-product skipper $own --region $p-reg --location $p-loc --days 2027-06-01..2027-06-30:100)
loc=$(place ref $p-loc)
book() { api --as $cust --expect 201 --json "$(jq -nc --argjson p "$sid" --arg f "$1" --arg t "$2" --arg d "$loc" '{product: $p, from: $f, to: $t, guests: 2, departure: $d}')" POST /api/bookings | jq -er .bookingId; }
b1=$(book 2027-06-02 2027-06-04)
b2=$(book 2027-06-06 2027-06-08)
b3=$(book 2027-06-10 2027-06-12)
b4=$(book 2027-06-14 2027-06-16)
today=$(TZ=Europe/Athens date +%F)
yesterday=$(TZ=Europe/Athens date -d yesterday +%F)
tomorrow=$(TZ=Europe/Athens date -d tomorrow +%F)
boat1=$(search-product yacht $p-boat1)
boat2=$(search-product yacht $p-boat2)
db "update skp_product set user_fk = $owner_id where id in ($boat1, $boat2)" > /dev/null
bt=$(search-product booking "$sid" $cust "$today" "$tomorrow" APPROVED)
bm=$(search-product booking "$boat1" $cust "$yesterday" "$tomorrow" APPROVED)
bx=$(search-product booking "$sid" $cust "$yesterday" "$tomorrow" CANCELED)
bp=$(search-product booking "$boat2" $cust "$yesterday" "$tomorrow" APPROVAL_PENDING)
bo=$(search-product booking "$sid" $cust "$yesterday" "$today" APPROVED)
db "update skp_booking set inserted_at = (select max(inserted_at) from skp_booking where id in ($b1, $b2, $b3, $b4)) + (id - $bt + 1) * interval '1 second' where id in ($bt, $bm, $bx, $bp, $bo)" > /dev/null
api --as $own PUT /api/bookings/$b2/approve > /dev/null
echo "$b1 $b2 $b3 $b4 $bt $bm $bx $bp $bo" > "$EVIDENCE/booking-ids.txt"
ids() { jq -c '[.content[].id] | sort' <<< "$1"; }
sorted() { printf '%s\n' "$@" | sort -n | jq -sc .; }

step "List bookings" "The owner lists the nine bookings of their products newest first, pages them, sorts oldest first; the other business sees an empty list."
l=$(api --as $own GET /api/business/bookings)
echo "$l" > "$EVIDENCE/list.json"
jq -e '.page.totalElements == 9 and .page.size == 10 and .page.number == 0 and .content[0].id > .content[4].id and (.content | map(.id) | . == sort | not)' <<< "$l" > /dev/null
test "$(ids "$l")" = "$(sorted $b1 $b2 $b3 $b4 $bt $bm $bx $bp $bo)"
pg=$(api --as $own GET "/api/business/bookings?page=3&size=2")
jq -e '.page.totalElements == 9 and .page.totalPages == 5 and (.content | length) == 2' <<< "$pg" > /dev/null
asc=$(api --as $own GET "/api/business/bookings?sort=insertedAt:ASC")
jq -e --argjson b1 "$b1" '.content[0].id == $b1' <<< "$asc" > /dev/null
jq -e '.page.totalElements == 0 and (.content | length) == 0' <<< "$(api --as $oth GET /api/business/bookings)" > /dev/null

step "Quick filters" "Pending lists the two upcoming pending bookings, upcoming the approved future one, current the approved bookings under way today but not the pending or canceled ones or the one checking out today, and an unknown filter every booking."
pend=$(api --as $own GET "/api/business/bookings?quickFilter=pending")
echo "$pend" > "$EVIDENCE/quick-pending.json"
test "$(ids "$pend")" = "$(sorted $b1 $b3 $b4)"
upc=$(api --as $own GET "/api/business/bookings?quickFilter=upcoming")
echo "$upc" > "$EVIDENCE/quick-upcoming.json"
test "$(ids "$upc")" = "$(sorted $b2)"
cur=$(api --as $own GET "/api/business/bookings?quickFilter=current")
echo "$cur" > "$EVIDENCE/quick-current.json"
test "$(ids "$cur")" = "$(sorted $bt $bm)"
unk=$(api --as $own GET "/api/business/bookings?quickFilter=whatever")
test "$(ids "$unk")" = "$(sorted $b1 $b2 $b3 $b4 $bt $bm $bx $bp $bo)"

step "Open booking" "The owner opens a booking of their product and sees the customer, status, dates, offer, cancellation, departure and the approve, reject and cancel actions; the customer's own view offers no approval."
d=$(api --as $own GET /api/business/bookings/$b1)
echo "$d" > "$EVIDENCE/details.json"
jq -e --argjson id "$b1" --argjson sid "$sid" '.id == $id and .product.id == $sid and .bookStatus == "APPROVAL_PENDING" and .from == "2027-06-02" and .to == "2027-06-04"
  and .guests == 2 and .offer.amount == 200 and .user.id != null and .cancellation.fullRefundDate != null' <<< "$d" > /dev/null
jq -e --arg loc "$loc" '.actions == ["APPROVE", "REJECT", "CANCEL"] and .departure.ref == $loc' <<< "$d" > /dev/null
api --as $own GET /api/business/bookings | jq -e --argjson id "$b1" --arg loc "$loc" '.content[] | select(.id == $id) | .actions == ["APPROVE", "REJECT", "CANCEL"] and .departure.ref == $loc' > /dev/null
api --as $cust GET /api/bookings/$b1 | tee "$EVIDENCE/customer-view.json" | jq -e '(.actions | index("APPROVE")) == null and (.actions | index("REJECT")) == null and (.actions | index("CANCEL")) != null' > /dev/null

step "Refuse others" "Customers and anonymous callers are refused the list; another business and unknown ids get 404 on approve, reject and cancel, the customer on approve and reject, and nothing changes."
api --as $cust --expect 403 GET /api/business/bookings > /dev/null
api --expect 403 GET /api/business/bookings > /dev/null
api --as $oth --expect 404 GET /api/business/bookings/$b1 > /dev/null
api --as $cust --expect 404 GET /api/business/bookings/$b1 > /dev/null
api --as $own --expect 404 GET /api/business/bookings/999999999 > /dev/null
for action in approve reject cancel; do
  api --as $oth --expect 404 PUT /api/bookings/$b1/$action > /dev/null
  [[ $action == cancel ]] || api --as $cust --expect 404 PUT /api/bookings/$b1/$action > /dev/null
  api --as $own --expect 404 PUT /api/bookings/999999999/$action > /dev/null
  api --expect 403 PUT /api/bookings/$b1/$action > /dev/null
done
test "$(db "select book_status from skp_booking where id = $b1")" = APPROVAL_PENDING

step "Approve" "The owner approves the first booking: the response and the row say approved, the customer gets the approval email, only cancel is left to the owner, and it leaves the pending filter."
r=$(api --as $own PUT /api/bookings/$b1/approve)
echo "$r" > "$EVIDENCE/approve.json"
jq -e --argjson id "$b1" '.id == $id and .bookStatus == "APPROVED" and .actions == ["CANCEL"]' <<< "$r" > /dev/null
test "$(db "select book_status from skp_booking where id = $b1")" = APPROVED
mail $cust@example.test "Booking request approved" > "$EVIDENCE/mail-approved.json"
test "$(ids "$(api --as $own GET "/api/business/bookings?quickFilter=pending")")" = "$(sorted $b3 $b4)"

step "Reject" "The owner rejects the third booking: the response and the row say rejected and the customer gets the rejection email."
r=$(api --as $own PUT /api/bookings/$b3/reject)
echo "$r" > "$EVIDENCE/reject.json"
jq -e --argjson id "$b3" '.id == $id and .bookStatus == "REJECTED"' <<< "$r" > /dev/null
test "$(db "select book_status from skp_booking where id = $b3")" = REJECTED
mail $cust@example.test "Booking request rejected" > "$EVIDENCE/mail-rejected.json"

step "Cancel" "The owner cancels the second booking: the response and the row say canceled and the customer gets the cancellation email."
r=$(api --as $own PUT /api/bookings/$b2/cancel)
echo "$r" > "$EVIDENCE/cancel.json"
jq -e --argjson id "$b2" '.id == $id and .bookStatus == "CANCELED"' <<< "$r" > /dev/null
test "$(db "select book_status from skp_booking where id = $b2")" = CANCELED
mail $cust@example.test "Booking canceled" > "$EVIDENCE/mail-canceled.json"

step "Admin changes" "An admin approves the fourth booking, which belongs to another owner's product, is refused rejecting it once approved, and cancels it; the admin rejects a fifth pending booking."
api --as $adm PUT /api/bookings/$b4/approve > "$EVIDENCE/admin-approve.json"
jq -e '.bookStatus == "APPROVED"' "$EVIDENCE/admin-approve.json" > /dev/null
test "$(db "select book_status from skp_booking where id = $b4")" = APPROVED
api --as $adm --expect 409 PUT /api/bookings/$b4/reject > "$EVIDENCE/admin-reject-approved-409.json"
api --as $adm PUT /api/bookings/$b4/cancel > "$EVIDENCE/admin-cancel.json"
jq -e '.bookStatus == "CANCELED"' "$EVIDENCE/admin-cancel.json" > /dev/null
test "$(db "select book_status from skp_booking where id = $b4")" = CANCELED
b5=$(book 2027-06-18 2027-06-20)
api --as $adm PUT /api/bookings/$b5/reject > "$EVIDENCE/admin-reject.json"
jq -e '.bookStatus == "REJECTED"' "$EVIDENCE/admin-reject.json" > /dev/null
test "$(db "select book_status from skp_booking where id = $b5")" = REJECTED
db "select id, book_status from skp_booking where id in ($b4, $b5) order by id" > "$EVIDENCE/admin-rows.txt"
