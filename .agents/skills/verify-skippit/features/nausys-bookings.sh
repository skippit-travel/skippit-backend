# A customer books a Nausys yacht from a live quote with a clear breakdown; once approved, Skippit holds it at Nausys, charges the card once and books it, recovering lost answers by lookup and leaving supplier decisions to the operator where Nausys requires it.
# touches: src/main/java/com/skippit/booking/SupplierWorkflow.java src/main/java/com/skippit/booking/SupplierRecovery.java src/main/java/com/skippit/booking/BookingService.java src/main/java/com/skippit/booking/AdminBookingsRest.java src/main/java/com/skippit/booking/AdminBookingResponse.java src/main/java/com/skippit/booking/BookingDetailsResponse.java src/main/java/com/skippit/booking/Quote.java src/main/java/com/skippit/booking/QuoteResponse.java src/main/java/com/skippit/payment/CheckoutService.java src/main/java/com/skippit/payment/BraintreePaymentGateway.java src/main/java/com/skippit/nausys/NausysBookingProvider.java src/main/java/com/skippit/nausys/NausysReservationService.java src/main/java/com/skippit/nausys/NausysReservation.java src/main/java/com/skippit/provider/YachtSupply.java src/main/resources/db/migration/V30__supplier_catalogue_and_operations.sql local-stack/stubs/nausys/server.py
# covers: GET /api/bookings/overview, POST /api/bookings, GET /api/bookings/{bookingId}, PUT /api/bookings/{bookingId}/approve, PUT /api/bookings/{bookingId}/cancel, POST /api/payments/braintree/checkout, GET /api/admin/bookings, POST /api/admin/bookings/{bookingId}/supplier-check, POST /api/admin/bookings/{bookingId}/supplier-cancellation, job SupplierRecovery.recover
# expects: the overview of a Nausys yacht quotes it live and shows the boat price, discount, what is paid now, what is included, what is paid at the base, the deposit and the departure times, and never the supplier's cost (NausysBookingProvider.java: quote; BookingService.java: quote; QuoteResponse.java: from) -> Live quote
# expects: a quote whose live terms changed is refused with quote.changed, and the customer books on the new terms after seeing them (BookingService.java: freshQuote, yachtTerms; Quote.java: sameTerms) -> Changed terms
# expects: approving a paid request holds the yacht with Nausys, captures the authorized card once and books it, and the customer and the admin see it confirmed (SupplierWorkflow.java: advance, plan, record; NausysBookingProvider.java: hold, confirm; CheckoutService.java: pay) -> Approve a paid request
# expects: an option the charter company must approve waits, uncharged, with a task naming the operator; once approved, a check captures and books it once, and answers with the progress so far, or 409 when it is already done, if the recovery job got there first (SupplierWorkflow.java: observe, plan; NausysBookingProvider.java: reply; BookingService.java: requireSupplierCheck) -> Awaiting the charter company
# expects: a hold or booking whose answer was lost is found again by lookup and finished without a second write or charge (SupplierWorkflow.java: failed, plan; NausysBookingProvider.java: lookup, hold; SupplierRecovery.java: recover) -> Lost answers
# expects: a card that cannot be captured is voided while the option stays, and the customer pays again; a capture that fails without an answer keeps the authorization and is retried once; a capture that lands but whose answer is lost is read back as captured, never captured again or voided (SupplierWorkflow.java: captured, captureOnce, start; BookingService.java: releaseAuthorization; PaymentGatewayException.java: refused) -> Card not captured
# expects: a boat agencies may not book fixed stays held with a task for the operator, and its card is not charged (SupplierWorkflow.java: observe, capture) -> Operator confirms
# expects: an unpaid hold that passes its deadline is released and the booking closes (SupplierWorkflow.java: expire; NausysBookingProvider.java: release; BookingService.java: closeForSupplier) -> Hold expires
# expects: Nausys refusing the hold, in its answer or with an HTTP 400, closes the booking and voids the authorization (SupplierWorkflow.java: failed; NausysBookingProvider.java: write; BookingService.java: closeForSupplier) -> Refused by Nausys
# expects: canceling a fixed booking asks the admin to have the operator cancel it, the admin acknowledges, and it is released only once Nausys shows it released (BookingService.java: markSupplierRelease, acknowledgeSupplierCancellation; SupplierWorkflow.java: observe) -> Fixed cancellation
# expects: a fixed booking's row lists the supplier check while its supplier side is open and the acknowledgement only until it is given; a second acknowledgement and a check once released answer 409 and change nothing (Booking.java: adminActions; BookingService.java: acknowledgeSupplierCancellation, requireSupplierCheck) -> Fixed cancellation
# expects: undated and dated search, the yacht page and its calendar answer from the synced nights without a request to Nausys (YachtOffers.java: indicative, priced, upcoming, calendar) -> Discovery asks no supplier
# expects: an admin row lists the supplier check exactly while the booking has supplier work (open progress, an operation in progress, a companion capture), and a check without it answers 409 (Booking.java: adminActions; BookingService.java: hasSupplierWork, requireSupplierCheck; BookingRepository.java: findIdsWithSupplierWork) -> Supplier work
# expects: only an admin checks a booking with the supplier or acknowledges a cancellation, and an acknowledgement without a requested cancellation answers 409 (AdminBookingsRest.java: checkWithSupplier, acknowledgeSupplierCancellation) -> Refuse others
# expects: a customer who cancels while the card is being captured gets the whole amount back, and the option is released; a booking Nausys refuses to book releases its option before it closes; a hold whose answer was lost and whose booking was then canceled ends released (SupplierWorkflow.java: captured, failed, record; BookingService.java: refundLateCapture) -> Canceled mid-way
# expects: an approval while the supplier gate is full leaves the hold waiting for the next pass instead of marking it uncertain, and an option whose terms no longer match the booking is still released (SupplierWorkflow.java: execute, failed; ProviderGate.java: call; NausysBookingProvider.java: release, find) -> Supplier busy
# shares: marketplace: the stub's reservations and switches, and the days of its yachts

p=verify-nausys-book-$$
adm=$p-adm cust=$p-cust
stub="http://localhost:$NAUSYS_STUB_PORT"
post_stub() { curl -fsS -X POST "$stub/stub/$1" --data "${2:-}" > /dev/null; }
mine="select b.id from skp_booking b join skp_user u on u.id = b.user_fk where u.email = '$cust@example.test'"

cleanup() {
  post_stub reset || true
  yacht nausys-occupancy > /dev/null || true
  db "delete from skp_supplier_operation where booking_fk in ($mine); delete from skp_nausys_reservation where booking_id in ($mine); delete from skp_booking where id in ($mine)" > /dev/null || true
}

account $adm admin > /dev/null
account $cust user > /dev/null
breeze=$(yacht nausys 4001)
gale=$(yacht nausys 4002)
kos=$(yacht nausys 4004)
test -n "$breeze" && test -n "$gale" && test -n "$kos"
post_stub reset
yacht nausys-occupancy > /dev/null

overview() { api --as $cust GET "/api/bookings/overview?product=$1&from=$2&to=$3&guests=4"; }
book() {
  local yacht=${3:-$breeze} quote=${4:-}
  [[ -n "$quote" ]] || quote=$(overview "$yacht" "$1" "$2" | jq -er .quote.id)
  api --as $cust --expect 201 --json "$(jq -nc --argjson p "$yacht" --arg f "$1" --arg t "$2" --arg q "$quote" '{product: $p, from: $f, to: $t, guests: 4, quote: $q}')" POST /api/bookings | jq -er .bookingId
}
pay() { api --as $cust POST "/api/payments/braintree/checkout?bookingId=$1&nonce=stub-tx-${2:-nb$$x$1}" > /dev/null; }
approve() { api --as $adm PUT "/api/bookings/$1/approve" > /dev/null; }
row() { api --as $adm GET /api/admin/bookings | jq -ec --argjson id "$1" '.[] | select(.id == $id)'; }
check() { api --as $adm --expect "${2:-200}" POST "/api/admin/bookings/$1/supplier-check"; }
progress() { db "select book_status || '|' || payment_status || '|' || coalesce(supplier_status, '-') from skp_booking where id = $1"; }
at_nausys() { curl -fsS "$stub/stub/reservations" | jq -c --arg from "$1" --argjson y "${2:-4001}" '[.[] | select(.from == $from and .yachtId == $y) | .reservationStatus]'; }
settled() { curl -sf "localhost:$BRAINTREE_STUB_PORT/settles" | jq -e --arg id "$1" '[.[] | select(. == $id)] | length == 1' > /dev/null; }
uncharged() { curl -sf "localhost:$BRAINTREE_STUB_PORT/settles" | jq -e --arg id "$1" 'index($id) == null' > /dev/null; }
calls() { curl -fsS "$stub/stub/calls" | jq --arg k "$1" '.[$k] // 0'; }
reaches() { test "$(progress "$1")" = "$2"; }
shows() { test "$(at_nausys "$1" "${3:-4001}")" = "$2"; }

step "Discovery asks no supplier" "Searching Stub Breeze's marina without dates and for 5-12 June, opening its page and its calendar list it from the last synced nights and send Nausys no request outside the catalogue and occupancy sync."
supplier_calls() { curl -fsS "$stub/stub/calls" | jq '[to_entries[] | select(.key | (startswith("catalogue/") or contains("/occupancy/")) | not) | .value] | add // 0'; }
asked=$(supplier_calls)
alimos=$(api GET "/api/product/yachts/$breeze" | tee "$EVIDENCE/discovery-detail.json" | jq -er '.departures[0].departure.ref')
api GET "/api/search/yachts?size=100&place=$alimos" | tee "$EVIDENCE/discovery-undated.json" | jq -e --argjson b "$breeze" 'any(.content[]; .id == $b and .priceBasis == "FROM_PER_WEEK")' > /dev/null
api GET "/api/search/yachts?size=100&place=$alimos&from=2027-06-05&to=2027-06-12&guests=4" | tee "$EVIDENCE/discovery-dated.json" | jq -e --argjson b "$breeze" 'any(.content[]; .id == $b)' > /dev/null
api GET "/api/product/yachts/$breeze/calendar?departure=$alimos" | jq -e '.arrivals | length > 0' > /dev/null
curl -fsS "$stub/stub/calls" > "$EVIDENCE/discovery-supplier-calls.json"
test "$(supplier_calls)" = "$asked"

step "Live quote" "The overview of Stub Breeze for 5-12 June 2027 is quoted live: 1,400 EUR for the boat, a 150 EUR transit log paid now, skipper insurance included, a 120 EUR final cleaning and a 2,000 EUR deposit paid at the base, check-in at 17:00 and check-out at 09:00. Nothing of the supplier's cost is in the answer. With a 10% discount at Nausys the next quote shows the list price and the discount."
overview "$breeze" 2027-06-05 2027-06-12 > "$EVIDENCE/quote.json"
jq -e '.quote.live and .quote.checkInTime == "17:00:00" and .quote.checkOutTime == "09:00:00" and (.quote.breakdown | .listPrice == 140000 and .discount == 0 and .boatPrice == 140000
  and .payNow == [{"name": "Transit log", "amount": 15000}] and .included == [{"name": "Skipper insurance"}] and .atBase == [{"name": "Final cleaning", "amount": 12000}]
  and .deposit == 200000 and .currency == "EUR")' "$EVIDENCE/quote.json" > /dev/null
if grep -qiE 'agency|1270|clientPrice|totalPriceWithExtras' "$EVIDENCE/quote.json"; then echo "the quote shows the supplier's cost" >&2; exit 1; fi
post_stub discount/10
overview "$breeze" 2027-06-05 2027-06-12 | tee "$EVIDENCE/discounted.json" | jq -e '.quote.breakdown | .listPrice == 140000 and .discount == 14000 and .boatPrice == 126000' > /dev/null
post_stub discount/0

step "Changed terms" "The customer took a quote for 12-19 June; Nausys then asks 1,500 EUR. Booking with the old quote answers 409 quote.changed; the new overview shows 1,500 EUR, with no list price below it, and booking on it works."
old=$(overview "$breeze" 2027-06-12 2027-06-19 | jq -er .quote.id)
post_stub price/1500
api --as $cust --expect 409 --json "$(jq -nc --argjson p "$breeze" --arg q "$old" '{product: $p, from: "2027-06-12", to: "2027-06-19", guests: 4, quote: $q}')" POST /api/bookings | tee "$EVIDENCE/changed.json" | jq -e '.message | contains("quote.changed")' > /dev/null
overview "$breeze" 2027-06-12 2027-06-19 | jq -e '.quote.breakdown | .boatPrice == 150000 and .listPrice == 150000 and .discount == 0' > /dev/null
changed=$(book 2027-06-12 2027-06-19)
api --as $cust GET "/api/bookings/$changed" | jq -e '.breakdown.boatPrice == 150000' > /dev/null
api --as $cust PUT "/api/bookings/$changed/cancel" > /dev/null
post_stub price/

step "Approve a paid request" "The customer authorizes a card for 5-12 June and the admin approves: Nausys holds an option in the customer's name and books it, the card is captured once, and the customer and the admin see the booking confirmed with its departure times."
a=$(book 2027-06-05 2027-06-12)
pay "$a"
test "$(progress "$a")" = "APPROVAL_PENDING|PAYMENT_PENDING|-"
approve "$a"
wait_for 10 reaches "$a" "APPROVED|PAYMENT_CONFIRMED|CONFIRMED"
settled "nb$$x$a"
wait_for 10 shows 05.06.2027 '["RESERVATION"]'
curl -fsS "$stub/stub/reservations" | jq -e --arg e "$cust@example.test" 'any(.[]; .from == "05.06.2027" and .client.email == $e and .clientPrice == "1400.00")' > /dev/null
api --as $cust GET "/api/bookings/$a" | tee "$EVIDENCE/customer-confirmed.json" | jq -e '.confirmation == "CONFIRMED" and .checkInTime == "17:00:00" and .breakdown.boatPrice == 140000' > /dev/null
row "$a" | tee "$EVIDENCE/admin-confirmed.json" | jq -e '.supplierProgress == "CONFIRMED" and .supplier.status == "CONFIRMED" and (.supplier.reference | length > 0)' > /dev/null
db "select kind, state, attempts from skp_supplier_operation where booking_fk = $a order by inserted_at" | tee "$EVIDENCE/operations.txt"
test "$(db "select string_agg(kind || ':' || state, ',' order by inserted_at) from skp_supplier_operation where booking_fk = $a")" = "HOLD:SUCCEEDED,CAPTURE:SUCCEEDED,CONFIRM:SUCCEEDED"

step "Awaiting the charter company" "Stub Gale's charter company approves every option. After the admin approves a paid request for 19-26 June, the booking waits for the company with a task naming Stub Fleet and its phone, the card is not charged and the customer sees it pending. Once the company approves, one check gets it captured and booked within 10 s, with one charge and one reservation. The recovery job may be doing that work already: the check then answers HELD or CONFIRMING, or 409 when nothing is left to do."
g=$(book 2027-06-19 2027-06-26 "$gale")
pay "$g"
approve "$g"
wait_for 10 reaches "$g" "APPROVED|PAYMENT_PENDING|AWAITING_APPROVAL"
uncharged "nb$$x$g"
row "$g" | tee "$EVIDENCE/awaiting-row.json" | jq -e '(.supplierTask | contains("Stub Fleet (+30 210 000 1002)")) and (.supplierDeadline | type) == "string"' > /dev/null
api --as $cust GET "/api/bookings/$g" | jq -e '.confirmation == "PENDING"' > /dev/null
post_stub "approve/$(row "$g" | jq -r .supplier.reference)"
check "$g" '200|409' | jq '{status, supplierProgress, paymentStatus, supplier, supplierCheckedAt}' | tee "$EVIDENCE/charter-check.json" | jq -e '.status == 409 or (.supplierProgress | IN("HELD", "CONFIRMING", "CONFIRMED"))' > /dev/null
wait_for 10 reaches "$g" "APPROVED|PAYMENT_CONFIRMED|CONFIRMED" || true
db "select kind, state, attempts, inserted_at, updated_at, detail from skp_supplier_operation where booking_fk = $g order by inserted_at" > "$EVIDENCE/charter-operations.txt"
reaches "$g" "APPROVED|PAYMENT_CONFIRMED|CONFIRMED"
settled "nb$$x$g"
wait_for 10 shows 19.06.2027 '["RESERVATION"]' 4002

step "Lost answers" "Nausys makes the option for 12-19 June but its answer is lost: the recovery job (every 2 s in the run) finds the option by its id, then captures and books it, so the hold took two attempts and one option. For 19-26 June the booking's answer is lost instead: the recovery finds the reservation, and Nausys got one option and one booking request in all."
post_stub drop/booking/v6/createOption
l=$(book 2027-06-12 2027-06-19)
pay "$l"
approve "$l"
post_stub pass/booking/v6/createOption
confirmed() { test "$(progress "$1")" = "APPROVED|PAYMENT_CONFIRMED|CONFIRMED"; }
wait_for 20 confirmed "$l"
db "select kind, state, attempts, detail from skp_supplier_operation where booking_fk = $l order by inserted_at" | tee "$EVIDENCE/lost-option-operations.txt"
test "$(db "select attempts || ':' || state from skp_supplier_operation where booking_fk = $l and kind = 'HOLD'")" = "2:SUCCEEDED"
settled "nb$$x$l"
wait_for 10 shows 12.06.2027 '["RESERVATION"]'
options=$(calls booking/v6/createOption) bookings=$(calls booking/v6/createBooking)
post_stub drop/booking/v6/createBooking
m=$(book 2027-06-19 2027-06-26)
pay "$m"
approve "$m"
post_stub pass/booking/v6/createBooking
wait_for 20 confirmed "$m"
settled "nb$$x$m"
wait_for 10 shows 19.06.2027 '["RESERVATION"]'
echo "createOption $options -> $(calls booking/v6/createOption), createBooking $bookings -> $(calls booking/v6/createBooking)" | tee "$EVIDENCE/lost-calls.txt"
test "$(calls booking/v6/createOption)" = $((options + 1))
test "$(calls booking/v6/createBooking)" = $((bookings + 1))

step "Card not captured" "The customer's card for 26 June - 3 July authorizes but cannot be captured: the authorization is voided, the option stays held, and the admin's task says the customer can pay again before the option's deadline, the one stored on the booking. A second card is captured once and the booking is confirmed. For 24-31 July the first capture gets no answer (HTTP 500): the authorization is kept, the recovery job captures it on its next pass, and the booking is confirmed without a void. For 21-28 August the capture goes through but its answer is lost: the card is read back as captured, so the booking is confirmed with one capture and no void."
c=$(book 2027-06-26 2027-07-03)
pay "$c" "stubnosettle$$x$c"
approve "$c"
wait_for 10 reaches "$c" "APPROVED|PAYMENT_PENDING|HELD"
db "select to_char(supplier_deadline, 'YYYY-MM-DD HH24:MI:SS') || '|' || to_char(supplier_deadline, 'DD.MM.YYYY HH24:MI') from skp_booking where id = $c" | tee "$EVIDENCE/capture-failed-deadline.txt"
IFS='|' read -r stored shown < "$EVIDENCE/capture-failed-deadline.txt"
row "$c" | tee "$EVIDENCE/capture-failed-row.json" | jq -e --arg stored "$stored" --arg task "The card could not be charged; the customer can pay again before $shown" '.supplierDeadline == $stored and .supplierTask == $task' > /dev/null
wait_for 10 shows 26.06.2027 '["OPTION"]'
pay "$c"
wait_for 10 reaches "$c" "APPROVED|PAYMENT_CONFIRMED|CONFIRMED"
settled "nb$$x$c"
settled "stubnosettle$$x$c"
curl -sf "localhost:$BRAINTREE_STUB_PORT/voids" | jq -e --arg declined "stubnosettle$$x$c" --arg paid "nb$$x$c" '([.[] | select(. == $declined)] | length) == 1 and index($paid) == null' > /dev/null
f=$(book 2027-07-24 2027-07-31)
pay "$f" "stubflaky$$x$f"
approve "$f"
wait_for 20 reaches "$f" "APPROVED|PAYMENT_CONFIRMED|CONFIRMED"
db "select kind || ' ' || state from skp_supplier_operation where booking_fk = $f order by inserted_at" | tee "$EVIDENCE/flaky-capture-operations.txt"
test "$(curl -sf "localhost:$BRAINTREE_STUB_PORT/settles" | jq --arg id "stubflaky$$x$f" '[.[] | select(. == $id)] | length')" = 2
curl -sf "localhost:$BRAINTREE_STUB_PORT/voids" | jq -e --arg id "stubflaky$$x$f" 'index($id) == null' > /dev/null
l=$(book 2027-08-21 2027-08-28)
pay "$l" "stublostsettle$$x$l"
approve "$l"
wait_for 20 reaches "$l" "APPROVED|PAYMENT_CONFIRMED|CONFIRMED"
db "select kind || ' ' || state from skp_supplier_operation where booking_fk = $l order by inserted_at" | tee "$EVIDENCE/lost-capture-operations.txt"
settled "stublostsettle$$x$l"
curl -sf "localhost:$BRAINTREE_STUB_PORT/voids" | jq -e --arg id "stublostsettle$$x$l" 'index($id) == null' > /dev/null

step "Operator confirms" "Agencies may not book Stub Kos fixed. A paid request for 5-12 June is held with a task asking Stub Charter to turn the option into a booking, and the card is not charged. Canceling releases the option."
k=$(book 2027-06-05 2027-06-12 "$kos")
pay "$k"
approve "$k"
wait_for 10 reaches "$k" "APPROVED|PAYMENT_PENDING|AWAITING_OPERATOR"
uncharged "nb$$x$k"
row "$k" | jq -e '.supplierTask | contains("Stub Charter") and contains("turn option")' > /dev/null
api --as $cust PUT "/api/bookings/$k/cancel" > /dev/null
wait_for 10 shows 05.06.2027 '["STORNO"]' 4004

step "Hold expires" "The admin approves an unpaid request for 3-10 July: Nausys holds an option until its deadline. Once the deadline passes (moved back in the database), the recovery job releases the option and the booking is canceled."
e=$(book 2027-07-03 2027-07-10)
approve "$e"
wait_for 10 reaches "$e" "APPROVED|PAYMENT_PENDING|HELD"
db "update skp_booking set supplier_deadline = now() - interval '1 hour' where id = $e" > /dev/null
closed() { test "$(progress "$1")" = "CANCELED|PAYMENT_PENDING|FAILED"; }
wait_for 20 closed "$e"
wait_for 10 shows 03.07.2027 '["STORNO"]'

step "Refused by Nausys" "Nausys refuses the option for a paid request for 10-17 July: the booking is canceled, its authorization voided, and nothing is held. For 17-24 July Nausys answers the first write with HTTP 400: the booking is canceled the same way instead of waiting as uncertain."
post_stub fail/booking/v6/createOption
r=$(book 2027-07-10 2027-07-17)
pay "$r"
approve "$r"
wait_for 10 reaches "$r" "CANCELED|PAYMENT_PENDING|FAILED"
uncharged "nb$$x$r"
row "$r" | jq -e '.supplierTask | contains("refused")' > /dev/null
wait_for 10 shows 10.07.2027 '["INFO"]'
post_stub pass/booking/v6/createOption
post_stub reject/booking/v6/createInfo/
j=$(book 2027-07-17 2027-07-24)
pay "$j"
approve "$j"
wait_for 10 reaches "$j" "CANCELED|PAYMENT_PENDING|FAILED"
uncharged "nb$$x$j"
row "$j" | tee "$EVIDENCE/rejected-row.json" | jq -e '.supplierTask | contains("HTTP 400")' > /dev/null
shows 17.07.2027 '[]'
post_stub pass/booking/v6/createInfo/

step "Supplier work" "The admin is offered a supplier check only while the booking has supplier work. The refused 10-17 July booking and the confirmed 5-12 June booking list none and a check answers 409. While the confirmed booking has an operation still in progress, it lists the check and the check is accepted; once the operation is gone it lists none again."
row "$r" | tee "$EVIDENCE/failed-actions.json" | jq -e '.supplierProgress == "FAILED" and .actions == []' > /dev/null
api --as $adm --expect 409 POST "/api/admin/bookings/$r/supplier-check" > /dev/null
row "$a" | jq -e '.supplierProgress == "CONFIRMED" and .actions == []' > /dev/null
api --as $adm --expect 409 POST "/api/admin/bookings/$a/supplier-check" > /dev/null
db "insert into skp_supplier_operation (id, inserted_at, updated_at, booking_fk, kind, state) values (gen_random_uuid(), now(), now() + interval '1 day', $a, 'CONFIRM', 'PENDING')" > /dev/null
row "$a" | tee "$EVIDENCE/open-operation-actions.json" | jq -e '.supplierProgress == "CONFIRMED" and .actions == ["SUPPLIER_CHECK"]' > /dev/null
check "$a" | jq -e '.supplierProgress == "CONFIRMED"' > /dev/null
db "delete from skp_supplier_operation where booking_fk = $a and state = 'PENDING'" > /dev/null
row "$a" | jq -e '.actions == []' > /dev/null

step "Fixed cancellation" "The customer cancels the confirmed 5-12 June booking: Nausys keeps the fixed reservation, so the admin gets a task to have Stub Charter cancel it. The admin acknowledges; the task waits until Nausys shows the reservation released, then the booking's supplier side is released."
api --as $cust PUT "/api/bookings/$a/cancel" > /dev/null
wait_for 10 reaches "$a" "CANCELED|PAYMENT_CONFIRMED|CANCELLATION_REQUESTED"
row "$a" | tee "$EVIDENCE/cancel-requested.json" | jq -e '(.supplierTask | contains("Ask Stub Charter") and contains("acknowledge")) and .actions == ["SUPPLIER_CHECK", "ACKNOWLEDGE_CANCELLATION"]' > /dev/null
api --as $adm POST "/api/admin/bookings/$a/supplier-cancellation" | tee "$EVIDENCE/acknowledged.json" | jq -e '(.supplierCancellationAcknowledgedAt | type) == "string" and .actions == ["SUPPLIER_CHECK"]' > /dev/null
api --as $adm --expect 409 POST "/api/admin/bookings/$a/supplier-cancellation" > /dev/null
test "$(row "$a" | jq -r .supplierCancellationAcknowledgedAt)" = "$(jq -r .supplierCancellationAcknowledgedAt "$EVIDENCE/acknowledged.json")"
check "$a" | jq -e '.supplierProgress == "CANCELLATION_REQUESTED" and (.supplierTask | contains("still shows reservation"))' > /dev/null
post_stub "lapse/$(row "$a" | jq -r .supplier.reference)"
check "$a" '200|409' > /dev/null
row "$a" | tee "$EVIDENCE/released.json" | jq -e '.supplierProgress == "RELEASED" and .actions == []' > /dev/null
api --as $adm --expect 409 POST "/api/admin/bookings/$a/supplier-check" > /dev/null
test "$(row "$a" | jq -r .supplierProgress)" = RELEASED

step "Refuse others" "The customer may not check a booking with the supplier or acknowledge a cancellation, and acknowledging a booking with no requested cancellation answers 409."
api --as $cust --expect 403 POST "/api/admin/bookings/$g/supplier-check" > /dev/null
api --as $cust --expect 403 POST "/api/admin/bookings/$g/supplier-cancellation" > /dev/null
api --as $adm --expect 409 POST "/api/admin/bookings/$g/supplier-cancellation" > /dev/null
api --as $adm --expect 404 POST /api/admin/bookings/999999999/supplier-check > /dev/null

step "Canceled mid-way" "The admin approves a paid request for 31 July - 7 August, and Braintree holds the capture unanswered; the customer cancels meanwhile. Once the capture goes through, the customer gets the whole amount back and the option is released. For 7-14 August Nausys refuses the booking (HTTP 400) after the card was captured: the option is released first, then the booking is canceled and refunded. For 14-21 August the answer to the hold is lost and the customer cancels: the recovery finds nothing held and the booking ends released."
h=$(book 2027-07-31 2027-08-07)
pay "$h" "stubheldsettle$$x$h"
approve "$h" &
approving=$!
capturing() { test "$(db "select state from skp_supplier_operation where booking_fk = $h and kind = 'CAPTURE'")" = PENDING; }
wait_for 10 capturing
api --as $cust PUT "/api/bookings/$h/cancel" > /dev/null
curl -fsS -X POST "localhost:$BRAINTREE_STUB_PORT/release/stubheldsettle$$x$h" > /dev/null
wait $approving
wait_for 20 reaches "$h" "CANCELED|PAYMENT_CONFIRMED|RELEASED"
test "$(db "select refund_amount = total from skp_booking where id = $h")" = t
refunded() { test "$(db "select refunded_at is not null from skp_booking where id = $1")" = t; }
wait_for 20 refunded "$h"
wait_for 10 shows 31.07.2027 '["STORNO"]'
db "select kind || ' ' || state from skp_supplier_operation where booking_fk = $h order by inserted_at" | tee "$EVIDENCE/canceled-while-capturing.txt"
post_stub reject/booking/v6/createBooking
k2=$(book 2027-08-07 2027-08-14)
pay "$k2"
approve "$k2"
wait_for 20 reaches "$k2" "CANCELED|PAYMENT_CONFIRMED|FAILED"
post_stub pass/booking/v6/createBooking
wait_for 10 shows 07.08.2027 '["STORNO"]'
row "$k2" | tee "$EVIDENCE/refused-booking-row.json" | jq -e '.supplierTask | contains("HTTP 400")' > /dev/null
wait_for 20 refunded "$k2"
post_stub drop/booking/v6/createInfo/
u=$(book 2027-08-14 2027-08-21)
pay "$u"
approve "$u"
wait_for 10 reaches "$u" "APPROVED|PAYMENT_PENDING|UNCERTAIN"
api --as $cust PUT "/api/bookings/$u/cancel" > /dev/null
wait_for 20 reaches "$u" "CANCELED|PAYMENT_PENDING|RELEASED"
post_stub pass/booking/v6/createInfo/

step "Supplier busy" "While five slow quotes (8 s each at the stub) fill the supplier queue, the admin approves an unpaid request for 4-11 September: the hold is not sent, the booking stays waiting for its hold without an uncertainty task, and once the queue clears the recovery job holds the option. The booking's dates are then changed in the database so they no longer match the option, and the customer cancels: the option is still released."
s1=$(book 2027-09-04 2027-09-11)
post_stub delay/8000
# The active quote releases its waiting permit only after it takes the gate.
overview "$breeze" 2027-09-11 2027-09-18 > /dev/null &
quotes=($!)
supplier_active() { curl -fsS "$stub/stub/concurrency" | jq -e '.current > 0' > /dev/null; }
wait_for 10 supplier_active
for i in 1 2 3 4; do
  overview "$breeze" 2027-09-11 2027-09-18 > /dev/null &
  quotes+=($!)
done
queue_full() { test "$(db "select count(*) from skp_provider_gate_waiter where expires_at > localtimestamp")" -ge 4; }
wait_for 10 queue_full
approve "$s1"
test "$(progress "$s1")" = "APPROVED|PAYMENT_PENDING|HOLDING"
db "select kind || ' ' || state || ' ' || detail from skp_supplier_operation where booking_fk = $s1" | tee "$EVIDENCE/busy-operations.txt" | grep -q "HOLD FAILED The supplier is busy"
post_stub delay/0
for pid in "${quotes[@]}"; do wait "$pid"; done
wait_for 30 reaches "$s1" "APPROVED|PAYMENT_PENDING|HELD"
db "update skp_booking set date_to = '2027-09-12' where id = $s1" > /dev/null
api --as $cust PUT "/api/bookings/$s1/cancel" > /dev/null
wait_for 20 reaches "$s1" "CANCELED|PAYMENT_PENDING|RELEASED"
shows 04.09.2027 '["STORNO"]'
