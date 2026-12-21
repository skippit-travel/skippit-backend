# An admin reads and changes the site-wide booking settings: VAT, commission, payment skipping, high season and refund windows.
# touches: src/main/java/com/skippit/settings/SkippitSettingsRest.java src/main/java/com/skippit/settings/SkippitSettingsService.java src/main/java/com/skippit/settings/SkippitSettings.java src/main/java/com/skippit/settings/SkippitSettingsDto.java src/main/java/com/skippit/settings/TransformSkippitSettings.java
# covers: GET /api/admin/settings, PUT /api/admin/settings
# expects: an admin reads the current settings, with the built-in defaults before anyone saved them (SkippitSettingsRest.java: get; SkippitSettingsService.java: settings) -> Read settings
# expects: a non-admin account is refused the settings (403), and so is an anonymous caller (403, the app's Http403ForbiddenEntryPoint) -> Refuse others
# expects: an admin saves every field and reads each one back, and the row is stored (SkippitSettingsRest.java: update; SkippitSettingsService.java: update; TransformSkippitSettings.java: copyFromDto) -> Save settings
# expects: a save without the partial refund percent, as older clients send it, keeps the stored one, and one outside 0 to 100 is refused with 400 (SkippitSettingsDto.java: SkippitSettingsDto; TransformSkippitSettings.java: copyFromDto) -> Partial refund percent
# expects: a save without the payout delay keeps the stored one, a negative one is refused with 400, and the stored one moves the day an owner's payout is due (SkippitSettingsDto.java: SkippitSettingsDto; TransformSkippitSettings.java: copyFromDto; PayoutService.java: dueDate) -> Payout delay
# expects: an id in the body is ignored, and so is a missing one: the save changes the one stored row and never adds another (SkippitSettingsService.java: update) -> Ignore body id
# expects: a save without VAT, commission, its type, payment skipping or a refund window is refused with 400 and changes nothing (SkippitSettingsDto.java: SkippitSettingsDto) -> Refuse missing fields
# expects: when the table holds several rows, the one saved last is the one in use, and saves keep changing it (SkippitSettingsService.java: findStored) -> Keep to the last saved row
# shares: marketplace: changes the one skp_settings row, which every price in search, product pages and bookings reads

before=""
yacht=""
cleanup() {
  [[ -z "$yacht" ]] || search-product --delete "$yacht" || true
  db "delete from skp_settings where id = -1" > /dev/null
  [[ -n "$before" ]] || return 0
  id=$(db "select id from skp_settings order by id limit 1")
  api --as verify-site-settings-edit-admin --json "$(jq -c --argjson id "${id:-null}" '. + {id: $id}' <<< "$before")" PUT /api/admin/settings > /dev/null
}

account verify-site-settings-edit-admin admin > /dev/null
account verify-site-settings-edit-business business > /dev/null

step "Read settings" "An admin opens the settings; every field has a value, the built-in defaults when no row is saved."
before=$(api --as verify-site-settings-edit-admin GET /api/admin/settings)
echo "$before" > "$EVIDENCE/settings-before.json"
jq -e '.vat != null and .commission != null and (.commissionType == "PERCENTAGE" or .commissionType == "FIXED") and (.skipPayment | type) == "boolean"
  and .lowSeasonFullRefundDays != null and .lowSeasonPartialRefundDays != null and .highSeasonFullRefundDays != null and .highSeasonPartialRefundDays != null and .partialRefundPercent != null and .payoutDelayDays != null' <<< "$before" > /dev/null
if [[ -z "$(db "select id from skp_settings limit 1")" ]]; then
  jq -e '.vat == 24 and .commission == 10 and .commissionType == "PERCENTAGE" and .skipPayment == false
    and .lowSeasonFullRefundDays == 60 and .lowSeasonPartialRefundDays == 30 and .highSeasonFullRefundDays == 90 and .highSeasonPartialRefundDays == 60' <<< "$before" > /dev/null
fi

step "Refuse others" "A business account and a caller without a token both get 403 for the settings."
api --as verify-site-settings-edit-business --expect 403 GET /api/admin/settings > /dev/null
api --expect 403 GET /api/admin/settings > /dev/null
api --as verify-site-settings-edit-business --expect 403 --json '{"vat":1}' PUT /api/admin/settings > /dev/null

step "Save settings" "An admin saves new values in every field; reading the settings back and the stored row show each new value."
id=$(db "select id from skp_settings order by id limit 1")
changed=$(jq -nc --argjson id "${id:-null}" '{id: $id, vat: 13, commission: 7, commissionType: "FIXED", skipPayment: true,
  highSeasonDateFrom: "2027-06-15", highSeasonDateTo: "2027-09-15",
  lowSeasonFullRefundDays: 41, lowSeasonPartialRefundDays: 21, highSeasonFullRefundDays: 71, highSeasonPartialRefundDays: 51, partialRefundPercent: 35, payoutDelayDays: 7}')
api --as verify-site-settings-edit-admin --json "$changed" PUT /api/admin/settings > /dev/null
after=$(api --as verify-site-settings-edit-admin GET /api/admin/settings)
echo "$after" > "$EVIDENCE/settings-after.json"
jq -e '.vat == 13 and .commission == 7 and .commissionType == "FIXED" and .skipPayment == true
  and .highSeasonDateFrom == "2027-06-15" and .highSeasonDateTo == "2027-09-15"
  and .lowSeasonFullRefundDays == 41 and .lowSeasonPartialRefundDays == 21 and .highSeasonFullRefundDays == 71 and .highSeasonPartialRefundDays == 51 and .partialRefundPercent == 35 and .payoutDelayDays == 7' <<< "$after" > /dev/null
row=$(db "select count(*), max(vat), max(commission), max(commission_type), bool_and(skip_payment), max(high_season_date_from)::date, max(high_season_full_refund_days) from skp_settings")
echo "$row" > "$EVIDENCE/settings-row.txt"
test "$row" = "1|13|7|0|t|2027-06-15|71"

step "Partial refund percent" "Saving without the percent keeps 35; 0 and 100 are stored, and -1 and 101 answer 400."
api --as verify-site-settings-edit-admin --json "$(jq -c 'del(.partialRefundPercent)' <<< "$changed")" PUT /api/admin/settings > /dev/null
test "$(db "select partial_refund_percent from skp_settings")" = 35
for percent in -1 101; do
  api --as verify-site-settings-edit-admin --expect 400 --json "$(jq -c --argjson v "$percent" '.partialRefundPercent = $v' <<< "$changed")" PUT /api/admin/settings > /dev/null
done
for percent in 0 100 35; do
  api --as verify-site-settings-edit-admin --json "$(jq -c --argjson v "$percent" '.partialRefundPercent = $v' <<< "$changed")" PUT /api/admin/settings > /dev/null
  test "$(db "select partial_refund_percent from skp_settings")" = "$percent"
done

step "Payout delay" "Saving without the delay keeps 7 and -1 answers 400; the payout of a trip that ended on 10 May 2026 is due on the 17th, and on the 10th once the delay is 0."
api --as verify-site-settings-edit-admin --json "$(jq -c 'del(.payoutDelayDays)' <<< "$changed")" PUT /api/admin/settings > /dev/null
api --as verify-site-settings-edit-admin --expect 400 --json "$(jq -c '.payoutDelayDays = -1' <<< "$changed")" PUT /api/admin/settings > /dev/null
yacht=$(search-product yacht verify-site-settings-edit-yacht)
trip=$(search-product booking "$yacht" verify-site-settings-edit-business 2026-05-08 2026-05-10 APPROVED)
due_on() { api --as verify-site-settings-edit-admin GET /api/admin/payouts | jq -e --argjson b "$trip" --arg d "$1" 'any(.[]; .bookingId == $b and .dueDate == $d)' > /dev/null; }
due_on 2026-05-17
api --as verify-site-settings-edit-admin --json "$(jq -c '.payoutDelayDays = 0' <<< "$changed")" PUT /api/admin/settings > /dev/null
due_on 2026-05-10

step "Ignore body id" "An admin saves once with an id that has no row and once without an id; both change the one stored row and no row is added."
row_id=$(db "select id from skp_settings")
api --as verify-site-settings-edit-admin --json "$(jq -c '.id = 99999999 | .vat = 14' <<< "$changed")" PUT /api/admin/settings > /dev/null
test "$(db "select id, vat from skp_settings")" = "$row_id|14"
api --as verify-site-settings-edit-admin --json "$(jq -c 'del(.id) | .vat = 15' <<< "$changed")" PUT /api/admin/settings > /dev/null
db "select id, vat from skp_settings" > "$EVIDENCE/settings-row-without-id.txt"
test "$(cat "$EVIDENCE/settings-row-without-id.txt")" = "$row_id|15"
api --as verify-site-settings-edit-admin GET /api/admin/settings | jq -e '.vat == 15' > /dev/null

step "Refuse missing fields" "Leaving out any of the eight required fields, or sending it as null, answers 400; the stored row keeps its values."
for field in vat commission commissionType skipPayment lowSeasonFullRefundDays lowSeasonPartialRefundDays highSeasonFullRefundDays highSeasonPartialRefundDays; do
  api --as verify-site-settings-edit-admin --expect 400 --json "$(jq -c --arg f "$field" 'del(.[$f])' <<< "$changed")" PUT /api/admin/settings > /dev/null
  api --as verify-site-settings-edit-admin --expect 400 --json "$(jq -c --arg f "$field" '.[$f] = null' <<< "$changed")" PUT /api/admin/settings > /dev/null
done
test "$(db "select id, vat, commission, skip_payment from skp_settings")" = "$row_id|15|7|t"

step "Keep to the last saved row" "With an older second row in the table, two saves in a row both change the row saved last, and the older one keeps its values."
db "insert into skp_settings (id, vat, commission, commission_type, skip_payment, low_season_full_refund_days, low_season_partial_refund_days, high_season_full_refund_days, high_season_partial_refund_days, updated_at)
  values (-1, 99, 99, 1, false, 1, 1, 1, 1, '2020-01-01')" > /dev/null
for vat in 16 17; do
  api --as verify-site-settings-edit-admin --json "$(jq -c --argjson vat "$vat" '.vat = $vat' <<< "$changed")" PUT /api/admin/settings > /dev/null
done
db "select id, vat from skp_settings order by id" > "$EVIDENCE/settings-two-rows.txt"
test "$(cat "$EVIDENCE/settings-two-rows.txt")" = "-1|99
$row_id|17"
