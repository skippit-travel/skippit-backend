# An admin lists, creates, edits and soft-deletes area groups (the sailing-area categories that areas belong to).
# touches: src/main/java/com/skippit/location/AreaGroupRest.java src/main/java/com/skippit/location/TransformAreaGroup.java
# covers: GET /api/admin/area-groups, POST /api/admin/area-groups, PUT /api/admin/area-groups/{id}, DELETE /api/admin/area-groups/{id}
# expects: a non-admin account and an anonymous caller are refused every area-group route with 403 (AreaGroupRest.java: get, post, put, delete) -> Refuse others
# expects: the list shows every group, the seeded ones included, with id, status and code (AreaGroupRest.java: get) -> List groups
# expects: an admin creates a group with a code and a status, and the response and the stored row show both (AreaGroupRest.java: post; TransformAreaGroup.java: fromDtoAdmin) -> Create group
# expects: a body id is ignored when creating, and areas in the body are not created (AreaGroupRest.java: post; TransformAreaGroup.java: fromDtoAdmin) -> Create group
# expects: an admin changes code and status of a group, and the list and the stored row show them, the path id winning over the body id (AreaGroupRest.java: put; TransformAreaGroup.java: fromDtoAdmin) -> Update group
# expects: updating an unknown group gives 404 (AreaGroupRest.java: put) -> Update group
# expects: a delete marks the group DELETED but keeps its row and its list entry; deleting an unknown id answers 200 (AreaGroupRest.java: delete) -> Delete group

p=verify-geo-admin-area-groups-
cleanup() {
  db "delete from skp_area where code like '${p}%'" > /dev/null || true
  db "delete from skp_area_group where code like '${p}%'" > /dev/null || true
}
cleanup

admin=${p}admin
account $admin admin > /dev/null
account ${p}business business > /dev/null

step "Refuse others" "A business account and a caller without a token get 403 on all four area-group routes."
for who in "--as ${p}business" ""; do
  api $who --expect 403 GET /api/admin/area-groups > /dev/null
  api $who --expect 403 --json '{"code":"verify-geo-admin-area-groups-refused","status":"ACTIVE"}' POST /api/admin/area-groups > /dev/null
  api $who --expect 403 --json '{"code":"x"}' PUT /api/admin/area-groups/1 > /dev/null
  api $who --expect 403 DELETE /api/admin/area-groups/1 > /dev/null
done
test "$(db "select count(*) from skp_area_group where code = '${p}refused'")" = 0

step "List groups" "The list holds the seeded groups with id, status and code."
list=$(api --as $admin GET /api/admin/area-groups)
echo "$list" > "$EVIDENCE/groups-list.json"
jq -e 'length >= 9 and (map(select(.code == "area.group.ionian"))[0] | .status == "ACTIVE" and (.id | type) == "number")' <<< "$list" > /dev/null
test "$(jq length <<< "$list")" -ge "$(db "select count(*) from skp_area_group where status <> 'DELETED'")"

step "Create group" "An admin creates a group; a body id and a body area are ignored; the response and the stored row show code and status."
body=$(jq -nc --arg code "${p}north" --arg area "${p}ignored-area" '{id: 1, code: $code, status: "HIDDEN", areas: [{code: $area, status: "ACTIVE"}]}')
g=$(api --as $admin --json "$body" POST /api/admin/area-groups)
echo "$g" > "$EVIDENCE/group-created.json"
gid=$(jq -er .id <<< "$g")
test "$gid" != 1
jq -e --arg code "${p}north" '.status == "HIDDEN" and .code == $code' <<< "$g" > /dev/null
test "$(db "select status, code from skp_area_group where id = $gid")" = "HIDDEN|${p}north"
test "$(db "select code from skp_area_group where id = 1")" != "${p}north"
test "$(db "select count(*) from skp_area where code = '${p}ignored-area'")" = 0

step "Update group" "An admin changes code and status; the list and the stored row show the new values; the path id wins over the body id; an unknown id gives 404."
other=$(api --as $admin --json "$(jq -nc --arg code "${p}south" '{code: $code, status: "ACTIVE"}')" POST /api/admin/area-groups | jq -er .id)
upd=$(api --as $admin --json "$(jq -nc --argjson wrong "$other" --arg code "${p}north-renamed" '{id: $wrong, code: $code, status: "ACTIVE"}')" PUT /api/admin/area-groups/$gid)
echo "$upd" > "$EVIDENCE/group-updated.json"
jq -e --argjson gid "$gid" --arg code "${p}north-renamed" '.id == $gid and .status == "ACTIVE" and .code == $code' <<< "$upd" > /dev/null
list=$(api --as $admin GET /api/admin/area-groups)
jq -e --argjson gid "$gid" --arg code "${p}north-renamed" '(.[] | select(.id == $gid)) | .code == $code and .status == "ACTIVE"' <<< "$list" > /dev/null
test "$(db "select status, code from skp_area_group where id = $gid")" = "ACTIVE|${p}north-renamed"
test "$(db "select code from skp_area_group where id = $other")" = "${p}south"
api --as $admin --expect 404 --json '{"code":"verify-geo-admin-area-groups-ghost","status":"ACTIVE"}' PUT /api/admin/area-groups/999999999 > /dev/null

step "Delete group" "A delete marks the group DELETED: the row and the list entry stay, its neighbor is untouched; an unknown id answers 200."
api --as $admin DELETE /api/admin/area-groups/$gid > /dev/null
test "$(db "select status from skp_area_group where id = $gid")" = DELETED
list=$(api --as $admin GET /api/admin/area-groups)
echo "$list" | jq --argjson gid "$gid" '[.[] | select(.id == $gid)]' > "$EVIDENCE/group-deleted.json"
jq -e --argjson gid "$gid" --argjson other "$other" '((.[] | select(.id == $gid)) | .status == "DELETED") and ((.[] | select(.id == $other)) | .status == "ACTIVE")' <<< "$list" > /dev/null
api --as $admin --expect 200 DELETE /api/admin/area-groups/999999999 > /dev/null
