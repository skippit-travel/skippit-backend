# An admin lists, creates, edits and soft-deletes areas (sailing areas inside an area group).
# touches: src/main/java/com/skippit/location/AreaRest.java src/main/java/com/skippit/location/AreaService.java src/main/java/com/skippit/location/TransformArea.java
# covers: GET /api/admin/areas, POST /api/admin/areas, PUT /api/admin/areas/{id}, DELETE /api/admin/areas/{id}
# expects: a non-admin account and an anonymous caller are refused every area route with 403 (AreaRest.java: get, post, put, delete) -> Refuse others
# expects: the list shows every area, the seeded ones included, each with its group (AreaRest.java: get) -> List areas
# expects: an admin creates an area with code, status, keywords, port flag, order and a group, and the response and stored row show each field (AreaRest.java: post; TransformArea.java: fromDtoAdmin; AreaService.java: create) -> Create area
# expects: the area's group is loaded by areaGroup.id, so the response shows the stored group, not the body's code (AreaService.java: create) -> Create area
# expects: a body id is ignored when creating (AreaRest.java: post) -> Create area
# expects: an area whose group does not exist is refused with 400 and nothing is stored (AreaService.java: create) -> Refuse unknown group
# expects: an admin changes every field of an area, including its group, and the list and stored row show them, the path id winning over the body id (AreaRest.java: put; TransformArea.java: fromDtoAdmin) -> Update area
# expects: updating an unknown area gives 404 (AreaRest.java: put) -> Update area
# expects: a delete marks the area DELETED but keeps its row and list entry; deleting an unknown id answers 200 (AreaRest.java: delete) -> Delete area

p=verify-geo-admin-areas-
cleanup() {
  db "delete from skp_area where code like '${p}%'" > /dev/null || true
  db "delete from skp_area_group where code like '${p}%'" > /dev/null || true
}
cleanup

admin=${p}admin
account $admin admin > /dev/null
account ${p}business business > /dev/null
g1=$(api --as $admin --json "$(jq -nc --arg code "${p}group-a" '{code: $code, status: "HIDDEN"}')" POST /api/admin/area-groups | jq -er .id)
g2=$(api --as $admin --json "$(jq -nc --arg code "${p}group-b" '{code: $code, status: "ACTIVE"}')" POST /api/admin/area-groups | jq -er .id)

step "Refuse others" "A business account and a caller without a token get 403 on all four area routes."
refused=$(jq -nc --argjson g "$g1" --arg code "${p}refused" '{code: $code, status: "ACTIVE", areaGroup: {id: $g}}')
for who in "--as ${p}business" ""; do
  api $who --expect 403 GET /api/admin/areas > /dev/null
  api $who --expect 403 --json "$refused" POST /api/admin/areas > /dev/null
  api $who --expect 403 --json "$refused" PUT /api/admin/areas/1 > /dev/null
  api $who --expect 403 DELETE /api/admin/areas/1 > /dev/null
done
test "$(db "select count(*) from skp_area where code = '${p}refused'")" = 0

step "List areas" "The list holds the seeded areas, each with its group."
list=$(api --as $admin GET /api/admin/areas)
echo "$list" | jq '.[:3]' > "$EVIDENCE/areas-list-head.json"
jq -e 'length >= 104 and all(.[]; .id != null and .code != null and .areaGroup.id != null)' <<< "$list" > /dev/null

step "Create area" "An admin creates an area with every field; the group comes from the database; a body id is ignored; response and stored row show each value."
body=$(jq -nc --argjson g "$g1" --arg code "${p}corfu" '{id: 1, code: $code, status: "ACTIVE", keywords: "corfu ionian harbour", isPort: true, order: 41, areaGroup: {id: $g, code: "bogus-code", status: "DISABLED"}}')
a=$(api --as $admin --json "$body" POST /api/admin/areas)
echo "$a" > "$EVIDENCE/area-created.json"
aid=$(jq -er .id <<< "$a")
test "$aid" != 1
jq -e --argjson g "$g1" --arg code "${p}corfu" '.status == "ACTIVE" and .code == $code and .keywords == "corfu ionian harbour" and .isPort == true and .order == 41
  and .areaGroup.id == $g and .areaGroup.code == "verify-geo-admin-areas-group-a" and .areaGroup.status == "HIDDEN"' <<< "$a" > /dev/null
row=$(db "select status, code, keywords, is_port, order_no, area_group_fk from skp_area where id = $aid")
echo "$row" > "$EVIDENCE/area-row.txt"
test "$row" = "ACTIVE|${p}corfu|corfu ionian harbour|t|41|$g1"
test "$(db "select code from skp_area where id = 1")" != "${p}corfu"

step "Refuse unknown group" "An area whose group id does not exist is refused with 400 and nothing is stored."
api --as $admin --expect 400 --json "$(jq -nc --arg code "${p}orphan" '{code: $code, status: "ACTIVE", areaGroup: {id: 999999999}}')" POST /api/admin/areas > /dev/null
test "$(db "select count(*) from skp_area where code = '${p}orphan'")" = 0

step "Update area" "An admin changes every field and the group; the list and the stored row show the new values, the path id wins over the body id; an unknown id gives 404."
neighbor=$(api --as $admin --json "$(jq -nc --argjson g "$g1" --arg code "${p}neighbor" '{code: $code, status: "ACTIVE", keywords: "n", isPort: false, order: 1, areaGroup: {id: $g}}')" POST /api/admin/areas | jq -er .id)
update=$(jq -nc --argjson wrong "$neighbor" --argjson g "$g2" --arg code "${p}lefkada" '{id: $wrong, code: $code, status: "HIDDEN", keywords: "lefkada bay", isPort: false, order: 3, areaGroup: {id: $g}}')
upd=$(api --as $admin --json "$update" PUT /api/admin/areas/$aid)
echo "$upd" > "$EVIDENCE/area-updated.json"
jq -e --argjson aid "$aid" --argjson g "$g2" --arg code "${p}lefkada" '.id == $aid and .status == "HIDDEN" and .code == $code and .keywords == "lefkada bay"
  and .isPort == false and .order == 3 and .areaGroup.id == $g' <<< "$upd" > /dev/null
list=$(api --as $admin GET /api/admin/areas)
jq -e --argjson aid "$aid" --argjson g "$g2" --arg code "${p}lefkada" '(.[] | select(.id == $aid)) | .code == $code and .status == "HIDDEN" and .keywords == "lefkada bay" and .order == 3 and .isPort == false and .areaGroup.id == $g' <<< "$list" > /dev/null
test "$(db "select status, code, keywords, is_port, order_no, area_group_fk from skp_area where id = $aid")" = "HIDDEN|${p}lefkada|lefkada bay|f|3|$g2"
test "$(db "select code from skp_area where id = $neighbor")" = "${p}neighbor"
api --as $admin --expect 404 --json "$(jq -nc --argjson g "$g1" '{code: "verify-geo-admin-areas-ghost", status: "ACTIVE", areaGroup: {id: $g}}')" PUT /api/admin/areas/999999999 > /dev/null

step "Delete area" "A delete marks the area DELETED: row and list entry stay and its neighbor is untouched; an unknown id answers 200."
api --as $admin DELETE /api/admin/areas/$aid > /dev/null
test "$(db "select status from skp_area where id = $aid")" = DELETED
list=$(api --as $admin GET /api/admin/areas)
echo "$list" | jq --argjson aid "$aid" '[.[] | select(.id == $aid)]' > "$EVIDENCE/area-deleted.json"
jq -e --argjson aid "$aid" --argjson n "$neighbor" '((.[] | select(.id == $aid)) | .status == "DELETED") and ((.[] | select(.id == $n)) | .status == "ACTIVE")' <<< "$list" > /dev/null
api --as $admin --expect 200 DELETE /api/admin/areas/999999999 > /dev/null
