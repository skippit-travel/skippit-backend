# An admin sees what each owner is owed for finished trips and to which bank account, marks a payout as paid after the bank transfer, and can undo that.
# shares: marketplace: reads the site-wide payout delay
# touches: src/main/java/com/skippit/payment/AdminPayoutsRest.java src/main/java/com/skippit/payment/PayoutService.java src/main/java/com/skippit/payment/AdminPayoutResponse.java src/main/java/com/skippit/payment/Payout.java src/main/java/com/skippit/payment/PayoutDto.java src/main/java/com/skippit/payment/PayoutOptionRepository.java src/main/java/com/skippit/booking/Booking.java src/main/java/com/skippit/booking/BookingService.java src/main/java/com/skippit/booking/BookingRepository.java src/main/resources/db/migration/V22__owner_payouts.sql
# covers: GET /api/admin/payouts, PUT /api/admin/payouts/{bookingId}, DELETE /api/admin/payouts/{bookingId}
# expects: an anonymous caller and a business owner are refused the list and the change (403) (SecurityConfig.java: securityFilterChain) -> Refuse others
# expects: a paid trip is listed with the owner's price, its owner and product, and the owner's newest bank account; it is due from the day after check-out (AdminPayoutsRest.java: get; PayoutService.java: findAll, response, owed, account, dueDate, isDue; AdminPayoutResponse.java: of) -> List payouts
# expects: a trip the customer canceled for half the money back owes the owner half their price (Booking.java: ownerShare, keptPayment) -> List payouts
# expects: an unpaid trip, one refunded in full and a canceled one without a refund decision owe nothing and are not listed (PayoutService.java: findAll; Booking.java: ownerShare, keptPayment) -> List payouts
# expects: a yacht without an owner account is listed without owner and bank account (PayoutService.java: account; AdminPayoutResponse.java: of) -> List payouts
# expects: marking a due payout as paid stores the amount, the account and the time, and the row keeps them when the owner changes their account (AdminPayoutsRest.java: markPaid; PayoutService.java: markPaid, owed) -> Mark as paid
# expects: marking again, before the due day, when nothing is owed, or with another amount or bank account than the current one answers 409, and a body without an amount 400; marking or undoing an unknown booking answers 404 (PayoutService.java: markPaid, undo, findForUpdate; PayoutDto.java: PayoutDto) -> Refuse
# expects: a booking whose owner was paid can no longer be canceled (409) (BookingService.java: returnPayment) -> Cancel after payout
# expects: undoing the payout makes it due again, and the booking can be canceled (AdminPayoutsRest.java: undo; PayoutService.java: undo) -> Undo

p=vop-$$
own=$p-own ca=$p-ca adm=$p-adm
sid="" yid=""

cleanup() {
  [[ -z "$sid$yid" ]] || search-product --delete $sid $yid || true
  db "delete from skp_payout_option where user_fk in (select id from skp_user where email = '$own@example.test')" > /dev/null || true
}

account $own business > /dev/null
account $ca user > /dev/null
account $adm admin > /dev/null
sid=$(search-product skipper $own)
yid=$(search-product yacht $p-yacht)
today=$(TZ=Europe/Athens date +%F)
day() { date -d "$today $1 days" +%F; }
trip() { search-product booking "$1" $ca "$(day "$2")" "$(day "$3")" "$4" ACTIVE "${5:-PAYMENT_CONFIRMED}"; }
bank() { api --as $own --expect 201 --json "$(jq -nc --arg h "$1" --arg i "$2" '{type: "BANK_ACCOUNT", holderName: $h, bankName: "Verify Bank", swift: "VRFYGRAA", iban: $i}')" POST /api/settings/payouts > /dev/null; }
payouts() { api --as $adm GET /api/admin/payouts; }
row() { payouts | jq -ce --argjson b "$1" '.[] | select(.bookingId == $b)'; }
pay() { api --as $adm --expect "${2:-200}" --json "$(row "$1" | jq -c '{amount, iban}')" PUT "/api/admin/payouts/$1" > /dev/null; }
pay_as() { api --as $adm --expect "$2" --json "$3" PUT "/api/admin/payouts/$1" > /dev/null; }
status_of() { db "select book_status from skp_booking where id = $1"; }
first_iban=GR1601101250000000012300695 second_iban=DE89370400440532013000

bank "First Holder" $first_iban
bank "Second Holder" $second_iban
due=$(trip "$sid" -3 -1 APPROVED)
ends_today=$(trip "$sid" -1 +0 APPROVED)
half=$(trip "$sid" -20 -18 CANCELED)
refunded=$(trip "$sid" -24 -22 CANCELED)
undecided=$(trip "$sid" -28 -26 CANCELED)
unpaid=$(trip "$sid" -32 -30 APPROVED PAYMENT_PENDING)
ownerless=$(trip "$yid" -3 -1 APPROVED)
db "update skp_booking set refund_amount = total / 2 where id = $half; update skp_booking set refund_amount = total where id = $refunded" > /dev/null

step "Refuse others" "A caller without a token and a business owner get 403 for the payouts."
for who in "" "--as $own"; do
  api $who --expect 403 GET /api/admin/payouts > /dev/null
  api $who --expect 403 --json '{"amount":100}' PUT "/api/admin/payouts/$due" > /dev/null
  api $who --expect 403 DELETE "/api/admin/payouts/$due" > /dev/null
done

step "List payouts" "The admin sees the trip that ended yesterday as due with the owner's price and newest account, the one that ends today as due tomorrow, a half refunded one with half the price and one of a yacht without an owner; the others are not listed."
payouts | jq -c --argjson ids "[$due,$ends_today,$half,$refunded,$undecided,$unpaid,$ownerless]" '[.[] | select(.bookingId as $b | $ids | index($b))]' > "$EVIDENCE/payouts.json"
jq -e --argjson ids "[$due,$ends_today,$half,$ownerless]" 'map(.bookingId) | sort == ($ids | sort)' "$EVIDENCE/payouts.json" > /dev/null
row "$due" | jq -e --arg email "$own@example.test" --arg iban "$second_iban" --arg from "$(day -3)" --arg to "$(day -1)" --arg today "$today" '
  .amount == 100 and .due and .dueDate == $today and .from == $from and .to == $to and .bookStatus == "APPROVED" and .paidAt == null
  and (.ownerName | length) > 0 and .ownerEmail == $email and (.productName | length) > 0
  and .holderName == "Second Holder" and .bankName == "Verify Bank" and .iban == $iban and .swift == "VRFYGRAA"' > /dev/null
row "$ends_today" | jq -e --arg d "$(day +1)" '.due == false and .dueDate == $d' > /dev/null
row "$half" | jq -e '.amount == 50 and .due and .bookStatus == "CANCELED"' > /dev/null
row "$ownerless" | jq -e --arg name "$p-yacht" '.productName == $name and .ownerName == null and .ownerEmail == null and .iban == null and .due' > /dev/null

step "Mark as paid" "The admin marks the due payout as paid; it shows when and to which account, also after the owner removes that account."
pay "$due"
for id in $(api --as $own GET /api/settings/payouts | jq -r '.[].id'); do api --as $own DELETE "/api/settings/payouts/$id" > /dev/null; done
row "$due" | tee "$EVIDENCE/paid.json" | jq -e --arg iban "$second_iban" '.paidAt != null and .due == false and .amount == 100 and .holderName == "Second Holder" and .iban == $iban' > /dev/null
row "$half" | jq -e '.iban == null and .due' > /dev/null

step "Refuse" "Marking it again, a trip that is not due yet and one refunded in full answer 409, as do an amount and a bank account that are not the current ones, a body without an amount 400, and marking or undoing an unknown booking 404."
for id in $due $ends_today; do pay "$id" 409; done
for id in $refunded $unpaid; do pay_as "$id" 409 '{"amount":0}'; done
pay_as "$half" 409 '{"amount":100}'
pay_as "$half" 409 "{\"amount\":50,\"iban\":\"$second_iban\"}"
pay_as 999999999 404 '{"amount":100}'
api --as $adm --expect 404 DELETE /api/admin/payouts/999999999 > /dev/null
pay_as "$half" 400 '{}'
row "$half" | jq -e '.due' > /dev/null

step "Cancel after payout" "Canceling the booking whose owner was paid answers 409 and the booking stays approved."
api --as $adm --expect 409 PUT "/api/bookings/$due/cancel" > /dev/null
test "$(status_of "$due")" = APPROVED

step "Undo" "The admin undoes the payout; it is due again, and canceling the booking now works and takes the payout off the list."
api --as $adm DELETE "/api/admin/payouts/$due" > /dev/null
row "$due" | jq -e '.due and .paidAt == null and .amount == 100' > /dev/null
api --as $adm PUT "/api/bookings/$due/cancel" > /dev/null
test "$(status_of "$due")" = CANCELED
payouts | jq -e --argjson b "$due" 'all(.[]; .bookingId != $b)' > /dev/null
