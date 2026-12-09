# A skipper edits the bio, phone number and birth date of their listing, each saved on its own.
# touches: src/main/java/com/skippit/listing/SkippersListingEditRest.java src/main/java/com/skippit/listing/SkippersListingFacade.java
# covers: PUT /api/business/listings/skippers/{id}/bio, PUT /api/business/listings/skippers/{id}/phone, PUT /api/business/listings/skippers/{id}/birth
# expects: the owner saves a bio, it is trimmed of surrounding whitespace, and the listing and the stored row show it (SkippersListingEditRest.java: editBio; SkippersListingFacade.java: editBio) -> Save bio
# expects: a blank bio is refused with 400 and the code null, and a bio over 1500 characters with the code max; the stored bio stays (SkipperBioEditDto.java: SkipperBioEditDto) -> Refuse bad bios
# expects: the owner saves a phone number and the listing and the stored row show its dial code and raw value, with whitespace removed (SkippersListingEditRest.java: editPhone; SkippersListingFacade.java: editPhone) -> Save phone
# expects: a missing phone, a missing dial code and a number invalid for its dial code are refused with 400 (IsPhoneValidImpl.java: isValid) -> Refuse bad phones
# expects: the owner saves a birth date and the listing and the stored row show it (SkippersListingEditRest.java: editBirth; SkippersListingFacade.java: editBirth) -> Save birth
# expects: a missing birth date is refused with the code null and an under-18 birth date with the code not.adult (IsAdultImpl.java: isValid) -> Refuse bad birth dates
# expects: a caller who does not own the listing, or a listing id that does not exist, gets 400 and nothing changes; an anonymous caller gets 403; a deleted listing is refused with 400 (SkippersListingEditRest.java: editBio, editPhone, editBirth; SkippersListingFacade.java: editBio, editPhone, editBirth) -> Refuse others

p=verify-listing-fields-text
owner=$p-o
other=$p-x
gone=$p-g
sid="" sid2=""
cleanup() {
  for s in $sid $sid2; do db "update skp_product set status = 'DELETED' where id = $s" > /dev/null || true; done
}

account $owner business > /dev/null
account $other business > /dev/null
account $gone business > /dev/null
sid=$(api --as $owner POST /api/business/listings/skippers | jq -er .id)
base=/api/business/listings/skippers/$sid
row() { db "select coalesce(bio, ''), coalesce(phone_dial_code, ''), coalesce(phone_raw_value, ''), coalesce(birthday::date::text, '') from skp_crew where id = $sid"; }

step "Save bio" "The owner saves a bio with spaces around it; the listing and the stored row show it trimmed."
api --as $owner --json '{"bio":"   Skipper for twenty years, based in Athens.  "}' PUT $base/bio > /dev/null
api --as $owner GET $base > "$EVIDENCE/listing-bio.json"
jq -e '.values.bio == "Skipper for twenty years, based in Athens."' "$EVIDENCE/listing-bio.json" > /dev/null
test "$(row)" = "Skipper for twenty years, based in Athens.|||"

step "Refuse bad bios" "A blank bio gets 400 with code null, a 1501-character bio gets 400 with code max; the stored bio stays."
api --as $owner --expect 400 --json '{"bio":"   "}' PUT $base/bio | jq -e '.errors[0].code == "null"' > /dev/null
long=$(head -c 1501 /dev/zero | tr '\0' a)
api --as $owner --expect 400 --json "{\"bio\":\"$long\"}" PUT $base/bio | tee "$EVIDENCE/bio-too-long.json" | jq -e '.errors[0].code == "max"' > /dev/null
test "$(row)" = "Skipper for twenty years, based in Athens.|||"

step "Save phone" "The owner saves a Greek mobile number written with spaces; the listing and the stored row show the dial code and the number without spaces."
api --as $owner --json '{"phone":{"dialCode":"+30","rawValue":"691 234 5678","value":"+30 691 234 5678"}}' PUT $base/phone > /dev/null
api --as $owner GET $base > "$EVIDENCE/listing-phone.json"
jq -e '.values.phone.dialCode == "+30" and .values.phone.rawValue == "6912345678"' "$EVIDENCE/listing-phone.json" > /dev/null
test "$(row)" = "Skipper for twenty years, based in Athens.|+30|6912345678|"
test "$(db "select phone_value from skp_crew where id = $sid")" = "+306912345678"

step "Refuse bad phones" "A missing phone, a missing dial code and a number that is invalid for its dial code each get 400; the stored phone stays."
api --as $owner --expect 400 --json '{}' PUT $base/phone | jq -e '.errors[0].code == "null"' > /dev/null
api --as $owner --expect 400 --json '{"phone":{"dialCode":"","rawValue":"6912345678","value":"+306912345678"}}' PUT $base/phone | jq -e '.errors[0].code == "dialCode.null"' > /dev/null
api --as $owner --expect 400 --json '{"phone":{"dialCode":"+30","rawValue":"123","value":"+30123"}}' PUT $base/phone | tee "$EVIDENCE/phone-invalid.json" | jq -e '.errors[0].code == "invalid"' > /dev/null
test "$(row)" = "Skipper for twenty years, based in Athens.|+30|6912345678|"

step "Save birth" "The owner saves a birth date; the listing and the stored row show it."
api --as $owner --json '{"birthday":"1985-03-04"}' PUT $base/birth > /dev/null
api --as $owner GET $base > "$EVIDENCE/listing-birth.json"
jq -e '.values.birthday == "1985-03-04"' "$EVIDENCE/listing-birth.json" > /dev/null
test "$(row)" = "Skipper for twenty years, based in Athens.|+30|6912345678|1985-03-04"

step "Refuse bad birth dates" "A missing birth date gets 400 with code null, a date under 18 years ago gets 400 with code not.adult; the stored date stays."
api --as $owner --expect 400 --json '{}' PUT $base/birth | jq -e '.errors[0].code == "null"' > /dev/null
young=$(date -d '10 years ago' +%F)
api --as $owner --expect 400 --json "{\"birthday\":\"$young\"}" PUT $base/birth | tee "$EVIDENCE/birth-young.json" | jq -e '.errors[0].code == "not.adult"' > /dev/null
test "$(row)" = "Skipper for twenty years, based in Athens.|+30|6912345678|1985-03-04"

step "Refuse others" "Another business account and an unknown listing id get 400 and change nothing, an anonymous call gets 403, and a deleted listing gets 400."
bodies=('bio|{"bio":"Intruder bio"}' 'phone|{"phone":{"dialCode":"+30","rawValue":"6998765432","value":"+306998765432"}}' 'birth|{"birthday":"1990-01-01"}')
sid2=$(api --as $gone POST /api/business/listings/skippers | jq -er .id)
db "update skp_product set status = 'DELETED' where id = $sid2" > /dev/null
for entry in "${bodies[@]}"; do
  kind=${entry%%|*} body=${entry#*|}
  api --as $other --expect 400 --json "$body" PUT $base/$kind > /dev/null
  api --as $owner --expect 400 --json "$body" PUT /api/business/listings/skippers/999999999/$kind > /dev/null
  api --expect 403 --json "$body" PUT $base/$kind > /dev/null
  api --as $gone --expect 400 --json "$body" PUT /api/business/listings/skippers/$sid2/$kind > /dev/null
done
test "$(row)" = "Skipper for twenty years, based in Athens.|+30|6912345678|1985-03-04"
