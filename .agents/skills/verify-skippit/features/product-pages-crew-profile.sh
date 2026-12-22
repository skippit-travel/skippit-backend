# Anyone opens a skipper's public profile, and a skipper's owner sees whether the profile is theirs.
# touches: src/main/java/com/skippit/security/model/AuthUser.java src/main/java/com/skippit/security/utils/CurrentUser.java src/main/java/com/skippit/skipper/SkipperRest.java src/main/java/com/skippit/skipper/SkipperService.java src/main/java/com/skippit/skipper/SkipperProfileResponse.java src/main/java/com/skippit/skipper/SkipperProfileQualificationResponse.java src/main/java/com/skippit/location/PlaceTree.java
# covers: GET /api/product/crew/{id}, GET /api/product/crew/{id}/me-info, GET /api/product/crew/{id}/departures
# expects: an active skipper's profile is shown to an anonymous caller, with its type, name and bio (SkipperRest.java: get; SkipperService.java: findProfileVisibleTo) -> Active profile
# expects: the profile lists each qualification with its type but never its certificate photo, to an anonymous caller and to the owner (SkipperProfileResponse.java: from, SkipperProfileQualificationResponse.java: from) -> Qualifications without scans
# expects: a PENDING, DRAFT, HIDDEN or REJECTED skipper's profile is shown to its owner (SkipperService.java: findProfileVisibleTo, isOwner) -> Owner sees unlisted
# expects: a PENDING, DRAFT, HIDDEN or REJECTED skipper's profile is refused (404) to an anonymous caller, to another account and to an admin (SkipperService.java: findProfileVisibleTo, isOwner) -> Others refused unlisted
# expects: a DISABLED or DELETED skipper's profile is refused (404) even to its owner (SkipperService.java: findProfileVisibleTo) -> Closed profile refused
# expects: an unknown skipper id gives 404 (SkipperRest.java: get) -> Unknown id
# expects: me-info says the owner owns a skipper that is not deleted, whatever its status (SkipperRest.java: getMeInfo; SkipperService.java: isOwner) -> Owner me-info
# expects: me-info says another account, an admin and a deleted skipper's owner do not own it, and so does an unknown id (SkipperRest.java: getMeInfo; SkipperService.java: isOwner) -> Others me-info
# expects: the profile lists the skipper's open departure and cruising areas with their kind and ancestors, in the requested locale, and leaves out a disabled one (SkipperProfileResponse.java: from, openAreas) -> Areas on the profile
# expects: the departures of a skipper are the open departure points their areas cover, also below a region they chose, and never a point outside them or a disabled one (SkipperRest.java: getDepartures; SkipperService.java: findDepartures; PlaceTree.java: coveredPoints) -> Departures
# expects: within narrows the departures to the points inside a place, and a malformed one is refused with 400 (SkipperService.java: findDepartures) -> Departures
# expects: the departures of a skipper that is not active, or unknown, answer 404 (SkipperService.java: findDepartures) -> Departures
# expects: me-info for an anonymous caller is not owner, as the current user resolves to none (SkipperService.java: isOwner; CurrentUser.java: CurrentUser) -> Anonymous me-info

p=verify-pp-crew
ids=()
cleanup() {
  for id in "${ids[@]}"; do
    db "delete from skp_crew_area where crew_fk = $id" > /dev/null || true
    api --as $p-admin --expect '.*' PUT "/api/admin/listings/skippers/$id/status?status=DELETED" > /dev/null || true
  done
  for pid in $(db "select id from skp_place where name->>'textEN' like '$p-%' order by parent_fk is null, id desc"); do
    api --as $p-admin DELETE /api/admin/places/$pid > /dev/null || true
  done
}

account $p-owner business > /dev/null
account $p-other business > /dev/null
account $p-admin admin > /dev/null
id=$(api --as $p-owner POST /api/business/listings/skippers | jq -er .id)
ids+=("$id")
api --as $p-owner --json '{"bio":"verify-product-pages-crew-profile bio"}' PUT /api/business/listings/skippers/$id/bio > /dev/null
set_status() {
  [[ $1 != ACTIVE ]] || set_status PENDING
  api --as $p-admin PUT "/api/admin/listings/skippers/$id/status?status=$1" > /dev/null
}
profile() { api ${1:+--as $p-$1} --expect '.*' GET /api/product/crew/$id; }
code() { api ${1:+--as $p-$1} --expect '.*' GET /api/product/crew/$id 2>&1 > /dev/null || true; }
status_of() { curl -s -o /dev/null -w '%{http_code}' ${2:+-H "Authorization: Bearer $(signin $p-$2)"} -H 'X-Skippit-Request: 1' "$SKIPPIT_API_URL/api/product/crew/$1"; }
owns() { api ${2:+--as $p-$2} GET /api/product/crew/$1/me-info | jq -r .isOwner; }

step "Active profile" "An anonymous caller opens an ACTIVE skipper's profile and sees its id, status, type, name and bio."
set_status ACTIVE
body=$(api GET /api/product/crew/$id)
echo "$body" > "$EVIDENCE/profile-active.json"
jq -e --argjson id "$id" '.id == $id and .status == "ACTIVE" and .type == "SKIPPER" and (.name | length) > 0 and .bio == "verify-product-pages-crew-profile bio"' <<< "$body" > /dev/null

step "Qualifications without scans" "An anonymous caller and the owner open an ACTIVE skipper with an uploaded certificate; its qualification is listed with no photo."
cert_owner=$p-cert-$$
cert=$(skipper $cert_owner)
ids+=("$cert")
scan=$(db "select f.filename from skp_crew_qualification_assoc a join skp_file f on f.id = a.photo_fk where a.crew_fk = $cert and f.upload_type = 'QUALIFICATION'")
test -n "$scan"
for who in anonymous owner; do
  body=$(api $([[ $who == owner ]] && echo "--as $cert_owner") GET /api/product/crew/$cert)
  echo "$body" > "$EVIDENCE/profile-qualifications-$who.json"
  jq -e '(.qualifications | length) == 1 and .qualifications[0].qualification.id == 1 and .qualifications[0].qualification.type == "LICENCE" and all(.qualifications[]; has("photo") | not)' <<< "$body" > /dev/null
  if grep -q "$scan" <<< "$body"; then echo "certificate scan $scan is in the profile" >&2; exit 1; fi
done

step "Owner sees unlisted" "The owner opens the profile while it is PENDING, DRAFT, HIDDEN or REJECTED and gets it with that status."
for s in PENDING DRAFT HIDDEN REJECTED; do
  set_status $s
  got=$(api --as $p-owner GET /api/product/crew/$id)
  echo "$got" > "$EVIDENCE/profile-owner-$s.json"
  jq -e --argjson id "$id" --arg s "$s" '.id == $id and .status == $s' <<< "$got" > /dev/null
done

step "Others refused unlisted" "While PENDING, DRAFT, HIDDEN or REJECTED, an anonymous caller, another business account and an admin all get 404."
for s in PENDING DRAFT HIDDEN REJECTED; do
  set_status $s
  for who in "" other admin; do
    test "$(status_of $id $who)" = 404
  done
done
echo "404 for anonymous, other and admin in PENDING, DRAFT, HIDDEN, REJECTED" > "$EVIDENCE/others-refused.txt"

step "Closed profile refused" "While DISABLED or DELETED, the owner, an anonymous caller and an admin get 404."
for s in DISABLED DELETED; do
  set_status $s
  for who in owner "" admin; do
    test "$(status_of $id $who)" = 404
  done
done
echo "404 for owner, anonymous and admin in DISABLED, DELETED" > "$EVIDENCE/closed-refused.txt"

step "Unknown id" "A skipper id that does not exist gives 404."
test "$(status_of 999999999)" = 404

step "Owner me-info" "The owner's me-info says isOwner true while the skipper is DRAFT, ACTIVE and REJECTED."
for s in DRAFT ACTIVE REJECTED; do
  set_status $s
  test "$(owns $id owner)" = true
done

step "Others me-info" "Another account, an admin, the owner of a DELETED skipper and anyone asking for an unknown id get isOwner false."
set_status ACTIVE
test "$(owns $id other)" = false
test "$(owns $id admin)" = false
test "$(owns 999999999 owner)" = false
set_status DELETED
test "$(owns $id owner)" = false
api --as $p-owner GET /api/product/crew/$id/me-info > "$EVIDENCE/me-info-deleted.json"

step "Anonymous me-info" "A caller with no token gets isOwner false for an ACTIVE skipper."
set_status ACTIVE
body=$(api GET /api/product/crew/$id/me-info)
echo "$body" > "$EVIDENCE/me-info-anonymous.json"
jq -e '.isOwner == false' <<< "$body" > /dev/null

step "Areas on the profile" "The skipper departs from a region of their own and cruises around Kos and a disabled place; the profile lists the region and Kos with their ancestors, in Greek with locale=el, and not the disabled place."
new_place() { api --as $p-admin --json "$(jq -nc --arg n "$1" --arg k "$2" --arg parent "$3" '{status: "ACTIVE", kind: $k, parent: $parent, nameTranslations: {textEN: $n, textEL: ($n + "-ελ")}}')" POST /api/admin/places | jq -er .ref; }
region=$(new_place $p-region REGION "$(place greece)")
town=$(new_place $p-town DESTINATION "$region")
quay=$(new_place $p-quay DEPARTURE_POINT "$town")
off=$(new_place $p-off DEPARTURE_POINT "$region")
other_region=$(new_place $p-other-region REGION "$(place greece)")
outside=$(new_place $p-outside DEPARTURE_POINT "$other_region")
kos=$(place ref Kos)
areas() { jq -nc '{areas: $ARGS.positional}' --args "$@"; }
api --as $p-owner --json "$(areas "$region")" PUT /api/business/listings/skippers/$id/departure-areas > /dev/null
api --as $p-owner --json "$(areas "$kos" "$off")" PUT /api/business/listings/skippers/$id/cruising-areas > /dev/null
api --as $p-admin --json "$(jq -nc --arg n $p-off --arg parent "$region" '{status: "DISABLED", kind: "DEPARTURE_POINT", parent: $parent, nameTranslations: {textEN: $n}}')" PUT /api/admin/places/${off#place:} > /dev/null
body=$(api GET /api/product/crew/$id)
echo "$body" > "$EVIDENCE/profile-areas.json"
jq -e --arg r "$region" --arg kos "$kos" --arg n "$p-region" '.departureAreas == [{ref: $r, id: ($r | ltrimstr("place:") | tonumber), kind: "REGION", name: $n, ancestors: ["Greece"]}]
  and [.cruisingAreas[].ref] == [$kos] and .cruisingAreas[0].ancestors == ["Dodecanese", "Greece"]' <<< "$body" > /dev/null
api GET "/api/product/crew/$id?locale=el" | tee "$EVIDENCE/profile-areas-el.json" \
  | jq -e --arg n "$p-region-ελ" '.departureAreas[0].name == $n and .departureAreas[0].ancestors == ["Ελλάδα"] and .cruisingAreas[0].name == "Κως"' > /dev/null

step "Departures" "The skipper's departures are the open point under their region, not the disabled one nor one in another region; within the town keeps it, within Kos keeps none, a malformed within is refused, and a hidden or unknown skipper answers 404."
deps=$(api GET /api/product/crew/$id/departures)
echo "$deps" > "$EVIDENCE/departures.json"
jq -e --arg q "$quay" --arg n "$p-quay" --arg t "$p-town" --arg r "$p-region" '. == [{ref: $q, id: ($q | ltrimstr("place:") | tonumber), kind: "DEPARTURE_POINT", name: $n, ancestors: [$t, $r, "Greece"]}]' <<< "$deps" > /dev/null
api GET "/api/product/crew/$id/departures?within=$town" | jq -e --arg q "$quay" '[.[].ref] == [$q]' > /dev/null
api GET "/api/product/crew/$id/departures?within=$kos" | jq -e '. == []' > /dev/null
api GET "/api/product/crew/$id/departures?within=$outside" | jq -e '. == []' > /dev/null
api --expect 400 GET "/api/product/crew/$id/departures?within=$p-town" > /dev/null
set_status HIDDEN
test "$(status_of $id/departures)" = 404
test "$(status_of 999999999/departures)" = 404
set_status ACTIVE
