# An admin lists every customer's bookings, yachts and skippers alike, to see which await approval and which of those hold a card.
# shares: marketplace: reads the site-wide pricing and payment settings
# touches: src/main/java/com/skippit/booking/AdminBookingsRest.java src/main/java/com/skippit/booking/AdminBookingResponse.java src/main/java/com/skippit/booking/BookingService.java src/main/java/com/skippit/booking/Booking.java
# covers: GET /api/admin/bookings
# expects: an admin lists the bookings of every customer, for yachts and skippers alike, with the customer's full name and email, the product's name, dates, guests, total and statuses (AdminBookingsRest.java: get; BookingService.java: findAllForAdmin; AdminBookingResponse.java: from, productName) -> List bookings
# expects: an anonymous caller, a customer and a business owner are refused the list (403) (SecurityConfig.java: securityFilterChain) -> Refuse others
# expects: a pending booking says its card is authorized once the customer has given one (AdminBookingResponse.java: from; Booking.java: holdsAuthorizedPayment) -> Authorized card
# expects: an admin approves a yacht's booking: the authorized card is charged, the list says approved and paid and no longer holds a card (AdminBookingResponse.java: from; Booking.java: holdsAuthorizedPayment) -> Approve
# expects: a rejected booking no longer says its card is authorized (AdminBookingResponse.java: from) -> Reject
# expects: each row lists the actions the admin may take on it now: approve and reject while it awaits a decision, nothing once decided, and no supplier step for a local yacht (AdminBookingResponse.java: from; Booking.java: adminActions) -> List bookings, Approve, Refuse actions
# expects: an action a row does not list answers 409 and changes nothing: a second approval or a rejection of a decided booking, a supplier check or a cancellation acknowledgement of a local yacht's booking; a customer is refused (BookingService.java: requireHostDecision, requireSupplierCheck, acknowledgeSupplierCancellation; AdminBookingsRest.java: checkWithSupplier) -> Refuse actions
# expects: the list still opens when an old booking has no customer or its skipper has no account, and leaves that name out (AdminBookingResponse.java: from, productName) -> Old bookings

p=verify-booking-admin-list
adm=$p-adm own=$p-own cust=$p-cust
yid="" sid=""

cleanup() { search-product --delete $yid $sid || true; }

account $adm admin > /dev/null
account $own business > /dev/null
account $cust user > /dev/null
yid=$(search-product yacht $p-yacht --days 2027-06-01..2027-06-30:20000)
sid=$(search-product skipper $own)
book() { api --as $cust --expect 201 --json "$(jq -nc --argjson p "$yid" --arg f "$1" --arg t "$2" --arg q "$(yacht quote $cust "$yid" "$1" "$2" 4)" '{product: $p, from: $f, to: $t, guests: 4, quote: $q}')" POST /api/bookings | jq -er .bookingId; }
approved=$(book 2027-06-02 2027-06-04)
rejected=$(book 2027-06-06 2027-06-08)
other=$(search-product booking "$sid" $cust 2027-07-01 2027-07-03 APPROVED)
row() { api --as $adm GET /api/admin/bookings | jq -e --argjson id "$1" '.[] | select(.id == $id)'; }
pay() { api --as $cust POST "/api/payments/braintree/checkout?bookingId=$1&nonce=stub-tx-vbal-$$-$1" > /dev/null; }
sent_to_braintree() { curl -sf "localhost:$BRAINTREE_STUB_PORT/$1" | jq -e --arg id "vbal-$$-$2" 'index($id) != null' > /dev/null; }

step "List bookings" "The admin's list holds the customer's two pending yacht bookings and the approved booking of a skipper, each with the customer, product, dates, guests, total and statuses."
total=$(db "select total from skp_booking where id = $approved")
full_name=$(db "select d.first_name || ' ' || d.last_name from skp_user u join skp_user_details d on d.id = u.user_details_fk where u.email = '$cust@example.test'")
row "$approved" > "$EVIDENCE/pending-yacht-booking.json"
jq -e --arg name "$full_name" --arg email "$cust@example.test" --arg yacht "$p-yacht" --argjson total "$total" '
  .customerName == $name and .customerEmail == $email and .productName == $yacht and .from == "2027-06-02" and .to == "2027-06-04" and .guests == 4
  and .total == $total and .bookStatus == "APPROVAL_PENDING" and .paymentStatus == "PAYMENT_PENDING" and .cardAuthorized == false' "$EVIDENCE/pending-yacht-booking.json" > /dev/null
row "$rejected" | jq -e '.bookStatus == "APPROVAL_PENDING" and .actions == ["APPROVE", "REJECT"]' > /dev/null
jq -e '.actions == ["APPROVE", "REJECT"]' "$EVIDENCE/pending-yacht-booking.json" > /dev/null
skipper_name=$(db "select d.first_name || ' ' || d.last_name from skp_user u join skp_user_details d on d.id = u.user_details_fk where u.email = '$own@example.test'")
row "$other" > "$EVIDENCE/skipper-booking.json"
jq -e --arg name "$skipper_name" '.productName == $name and .bookStatus == "APPROVED" and .total == 134 and .actions == []' "$EVIDENCE/skipper-booking.json" > /dev/null

step "Refuse others" "An anonymous caller, the customer and a business owner get 403 for the list."
api --expect 403 GET /api/admin/bookings > /dev/null
api --as $cust --expect 403 GET /api/admin/bookings > /dev/null
api --as $own --expect 403 GET /api/admin/bookings > /dev/null

step "Authorized card" "The customer gives a card for both yacht bookings; the list says each holds an authorized card, still unpaid."
pay "$approved"
pay "$rejected"
for id in "$approved" "$rejected"; do row "$id" | jq -e '.cardAuthorized == true and .paymentStatus == "PAYMENT_PENDING"' > /dev/null; done

step "Approve" "The admin approves the first yacht booking; Braintree is told to charge the card, and the list says approved and paid, with no card left to charge."
api --as $adm PUT /api/bookings/$approved/approve > /dev/null
sent_to_braintree settles "$approved"
row "$approved" > "$EVIDENCE/approved-yacht-booking.json"
jq -e '.bookStatus == "APPROVED" and .paymentStatus == "PAYMENT_CONFIRMED" and .cardAuthorized == false and .actions == []' "$EVIDENCE/approved-yacht-booking.json" > /dev/null

step "Refuse actions" "On the approved booking a second approval, a rejection, a supplier check and a cancellation acknowledgement each answer 409, and the row, the card and the booking are as before; the customer is refused the approval (404, not their booking to decide) and the supplier check (403)."
settles() { curl -sf "localhost:$BRAINTREE_STUB_PORT/settles" | jq --arg id "vbal-$$-$1" '[.[] | select(. == $id)] | length'; }
before_row=$(row "$approved" | jq -c 'del(.updatedAt)')
before_settles=$(settles "$approved")
api --as $adm --expect 409 PUT /api/bookings/$approved/approve > "$EVIDENCE/approve-again.json"
api --as $adm --expect 409 PUT /api/bookings/$approved/reject > /dev/null
api --as $adm --expect 409 POST /api/admin/bookings/$approved/supplier-check > "$EVIDENCE/supplier-check-local.json"
api --as $adm --expect 409 POST /api/admin/bookings/$approved/supplier-cancellation > /dev/null
api --as $cust --expect 404 PUT /api/bookings/$rejected/approve > /dev/null
api --as $cust --expect 403 POST /api/admin/bookings/$approved/supplier-check > /dev/null
test "$(row "$approved" | jq -c 'del(.updatedAt)')" = "$before_row"
test "$(settles "$approved")" = "$before_settles"
row "$rejected" | jq -e '.bookStatus == "APPROVAL_PENDING"' > /dev/null

step "Reject" "The admin rejects the second yacht booking; Braintree is told to release the card, and the list says rejected, with no card left to charge."
api --as $adm PUT /api/bookings/$rejected/reject > /dev/null
sent_to_braintree voids "$rejected"
row "$rejected" | jq -e '.bookStatus == "REJECTED" and .cardAuthorized == false and .actions == []' > /dev/null

step "Old bookings" "With the customer taken off one booking and the account off the skipper of another, the list opens and leaves out those two names only."
db "update skp_booking set user_fk = null where id = $rejected; update skp_product set user_fk = null where id = $sid" > /dev/null
row "$rejected" | jq -e --arg yacht "$p-yacht" '(has("customerName") or has("customerEmail") | not) and .productName == $yacht' > /dev/null
row "$other" | jq -e --arg name "$full_name" '(has("productName") | not) and .customerName == $name' > /dev/null
