# A customer asks for a yacht from Nausys: the admins hear about it, see the customer's message and whom to call at the charter company, and decide.
# touches: src/main/java/com/skippit/booking/BookingService.java src/main/java/com/skippit/booking/AdminBookingResponse.java src/main/java/com/skippit/booking/Booking.java src/main/java/com/skippit/nausys/NausysCatalogue.java src/main/java/com/skippit/provider/YachtImporter.java src/main/java/com/skippit/nausys/NausysApply.java src/main/java/com/skippit/nausys/NausysMappings.java src/main/java/com/skippit/user/UserService.java src/main/java/com/skippit/user/UserRepository.java src/main/resources/db/migration/V23__yacht_requests.sql local-stack/stubs/nausys/server.py
# covers: GET /api/search/yachts, POST /api/bookings, GET /api/admin/bookings, PUT /api/bookings/{bookingId}/cancel, job BookingRequestExpirer.expireRequests
# expects: a visitor who searches the destination above the marina a Nausys location is linked to, without dates, finds the yacht Nausys has there (YachtService.java: search; NausysMappings.java: find; PlaceTree.java: openPointsWithin) -> Find
# expects: every admin gets the host's email about a request for a yacht, which has no host, and a customer who is no admin does not (BookingService.java: emailHostsAfterCommit; UserService.java: findAllAdmins) -> Request
# expects: the admin's list holds the request's message, the yacht's departure point as its marina and its operator's name, phone and email as Nausys gave them for the charter company (AdminBookingResponse.java: from; YachtImporter.java: operator; NausysCatalogue.java: apply) -> Request
# expects: an admin approves the request and the customer gets an email (BookingService.java: approve) -> Approve
# expects: the admins get the host's email when the customer cancels a yacht request (BookingService.java: cancel) -> Cancel
# expects: the admins get the host's email when a yacht request expires unanswered (BookingService.java: expireRequest) -> Expire
# expects: a skipper's request still goes to its owner alone, with its departure point as the marina and no message or operator in the admin's list (BookingService.java: emailHostsAfterCommit; AdminBookingResponse.java: from) -> Skipper's request
# shares: nausys-data: Stub Breeze's June 2027 days

p=verify-yacht-request-$$
adm=$p-adm cust=$p-cust own=$p-own
sid=""

breeze=$(yacht nausys 4001)
test -n "$breeze"
yacht_bookings="select b.id from skp_booking b join skp_user u on u.id = b.user_fk where u.email = '$cust@example.test'"

cleanup() {
  convs=$(db "select conversation_fk from skp_booking where product_fk = ${sid:-0} and conversation_fk is not null" || true)
  [[ -z "$sid" ]] || search-product --delete "$sid" || true
  for c in $convs; do conversation --delete "$c" || true; done
  curl -fsS -X POST "http://localhost:$NAUSYS_STUB_PORT/stub/reset" > /dev/null || true
  yacht nausys-occupancy > /dev/null || true
  db "delete from skp_nausys_reservation where booking_id in ($yacht_bookings)" > /dev/null || true
  db "delete from skp_supplier_operation where booking_fk in ($yacht_bookings); delete from skp_booking where id in ($yacht_bookings)" > /dev/null || true
  search-product --delete-geo "$p" || true
}

account $adm admin > /dev/null
account $cust user > /dev/null
account $own business > /dev/null
sid=$(search-product skipper $own --region $p-reg --location $p-marina --days 2027-06-01..2027-06-30:100)

book() { api --as $cust --expect 201 --json "$1" POST /api/bookings | jq -er .bookingId; }
request() { jq -nc --argjson p "$breeze" --arg f "$1" --arg t "$2" --arg q "$(yacht quote $cust "$breeze" "$1" "$2" 4)" '{product: $p, from: $f, to: $t, guests: 4, quote: $q, message: "We arrive late on Saturday"}'; }
row() { api --as $adm GET /api/admin/bookings | jq -e --argjson id "$1" '.[] | select(.id == $id)'; }
emails() { curl -sS --max-time 10 -G "$SKIPPIT_MAIL_UI_URL/api/v1/search" --data-urlencode "query=to:\"$1@example.test\" subject:\"$2\"" | jq .messages_count; }

step "Find" "Stub Marina is linked to Alimos Marina. After a yachts sync a visitor who searches Athens, the destination above it, without dates finds Stub Breeze with a weekly price and its marina."
yacht nausys-sync > /dev/null
test "$(db "select name->>'textEN' from skp_place where id = $(yacht marina "$breeze")")" = "Alimos Marina"
api GET "/api/search/yachts?size=100&place=$(place ref Athens)" > "$EVIDENCE/search.json"
jq -e --argjson id "$breeze" 'any(.content[]; .id == $id and .priceBasis == "FROM_PER_WEEK" and (.departures | map(.name)) == ["Alimos Marina"])' "$EVIDENCE/search.json" > /dev/null

step "Request" "The customer asks for Stub Breeze. The admin gets the host's email, the customer only the customer's, and the admin's list holds the message, the marina and Stub Charter's contact details as the operator."
first=$(book "$(request 2027-06-05 2027-06-12)")
mail $adm@example.test "New Booking request" > "$EVIDENCE/mail-admin-request.json"
mail $cust@example.test "Booking request" > "$EVIDENCE/mail-customer-request.json"
test "$(emails $cust "New Booking request")" = 0
row "$first" > "$EVIDENCE/admin-row.json"
jq -e '.message == "We arrive late on Saturday" and .marina == "Alimos Marina" and .productName == "Stub Breeze" and .bookStatus == "APPROVAL_PENDING"
  and .operator == {name: "Stub Charter", phone: "+30 210 000 1001", email: "bookings-1001@example.test"}' "$EVIDENCE/admin-row.json" > /dev/null

step "Approve" "The admin approves the request and the customer gets an email."
api --as $adm PUT /api/bookings/$first/approve | jq -e '.bookStatus == "APPROVED"' > /dev/null
mail $cust@example.test "Booking request approved" > "$EVIDENCE/mail-customer-approved.json"

step "Cancel" "The customer cancels a second request and the admin gets the email a host would get."
second=$(book "$(request 2027-06-12 2027-06-14)")
api --as $cust PUT /api/bookings/$second/cancel > /dev/null
mail $adm@example.test "A booking was canceled" > "$EVIDENCE/mail-admin-cancel.json"
jq -e '.HTML | contains("2027-06-12 to 2027-06-14")' "$EVIDENCE/mail-admin-cancel.json" > /dev/null

step "Expire" "A third request gets no answer for 25 hours; it is canceled and the admin gets the email a host would get."
third=$(book "$(request 2027-06-15 2027-06-17)")
db "update skp_booking set inserted_at = inserted_at - interval '25 hours' where id = $third" > /dev/null
mail $adm@example.test "Booking request expired" > "$EVIDENCE/mail-admin-expired.json"
jq -e '.HTML | contains("2027-06-15 to 2027-06-17")' "$EVIDENCE/mail-admin-expired.json" > /dev/null

step "Skipper's request" "A request for a skipper emails the skipper alone, and its row in the admin's list holds its departure point as the marina, and no message or operator."
before=$(emails $adm "New Booking request")
loc=$(place ref $p-marina)
skipper_booking=$(book "$(jq -nc --argjson p "$sid" --arg d "$loc" '{product: $p, from: "2027-06-02", to: "2027-06-04", guests: 2, departure: $d, message: "Hello"}')")
mail $own@example.test "New Booking request" > /dev/null
test "$(emails $adm "New Booking request")" = "$before"
row "$skipper_booking" | jq -e --arg m "$p-marina" '.marina == $m and (has("message") or has("operator") | not)' > /dev/null
