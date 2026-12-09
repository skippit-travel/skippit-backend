# An admin reads and changes the site-wide booking settings: VAT, commission, payment skipping, high season and refund windows.
# touches: src/main/java/com/skippit/settings/SkippitSettingsRest.java src/main/java/com/skippit/settings/SkippitSettingsService.java src/main/java/com/skippit/settings/SkippitSettings.java src/main/java/com/skippit/config/rest/RestControllerValidationHandler.java
# covers: GET /api/admin/settings, PUT /api/admin/settings
# expects: an admin reads the current settings, with the built-in defaults before anyone saved them (SkippitSettingsRest.java: get; SkippitSettingsService.java: settings) -> Read settings
# expects: a non-admin account is refused the settings (403), and so is an anonymous caller (403, the app's Http403ForbiddenEntryPoint) -> Refuse others
# expects: an admin saves every field and reads each one back, and the row is stored (SkippitSettingsRest.java: update; SkippitSettingsService.java: save) -> Save settings
# expects: a save that names a settings id with no row answers 404 and changes nothing (RestControllerValidationHandler.java: processStaleRow) -> Refuse unknown id
# alone: changes the one skp_settings row, which every price in search, product pages and bookings reads

before=""
cleanup() {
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
  and .lowSeasonFullRefundDays != null and .lowSeasonPartialRefundDays != null and .highSeasonFullRefundDays != null and .highSeasonPartialRefundDays != null' <<< "$before" > /dev/null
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
  lowSeasonFullRefundDays: 41, lowSeasonPartialRefundDays: 21, highSeasonFullRefundDays: 71, highSeasonPartialRefundDays: 51}')
api --as verify-site-settings-edit-admin --json "$changed" PUT /api/admin/settings > /dev/null
after=$(api --as verify-site-settings-edit-admin GET /api/admin/settings)
echo "$after" > "$EVIDENCE/settings-after.json"
jq -e '.vat == 13 and .commission == 7 and .commissionType == "FIXED" and .skipPayment == true
  and .highSeasonDateFrom == "2027-06-15" and .highSeasonDateTo == "2027-09-15"
  and .lowSeasonFullRefundDays == 41 and .lowSeasonPartialRefundDays == 21 and .highSeasonFullRefundDays == 71 and .highSeasonPartialRefundDays == 51' <<< "$after" > /dev/null
row=$(db "select count(*), max(vat), max(commission), max(commission_type), bool_and(skip_payment), max(high_season_date_from)::date, max(high_season_full_refund_days) from skp_settings")
echo "$row" > "$EVIDENCE/settings-row.txt"
test "$row" = "1|13|7|0|t|2027-06-15|71"

step "Refuse unknown id" "An admin saves settings under an id that has no row; the answer is 404 and the stored row keeps its values."
api --as verify-site-settings-edit-admin --expect 404 --json "$(jq -c '.id = 99999999 | .vat = 3' <<< "$changed")" PUT /api/admin/settings > /dev/null
test "$(db "select count(*), max(vat) from skp_settings")" = "1|13"
