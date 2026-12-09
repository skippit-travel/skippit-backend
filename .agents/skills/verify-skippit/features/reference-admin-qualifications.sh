# An admin lists, creates, edits and soft-deletes qualifications (skipper licences and certificates).
# touches: src/main/java/com/skippit/reference/QualificationRest.java src/main/java/com/skippit/reference/QualificationService.java src/main/java/com/skippit/reference/TransformQualification.java
# covers: GET /api/admin/qualifications, POST /api/admin/qualifications, PUT /api/admin/qualifications/{id}, DELETE /api/admin/qualifications/{id}
# expects: a non-admin account and an anonymous caller are refused every qualification route (403, the app's Http403ForbiddenEntryPoint and the admin role rule) -> Refuse others
# expects: an admin creates a qualification, storing status, title, country and type, and ignores an id sent in the body (QualificationRest.java: post; TransformQualification.java: fromDtoAdmin; QualificationService.java: QualificationService) -> Create qualification
# expects: an admin lists every qualification with its status, seeded ones and the new one (QualificationRest.java: get; QualificationService.java: QualificationService) -> List qualifications
# expects: an admin updates all fields of a qualification, and the id in the path wins over an id in the body (QualificationRest.java: put; TransformQualification.java: fromDtoAdmin) -> Update qualification
# expects: updating an unknown qualification id answers 404 and creates nothing (QualificationRest.java: put) -> Update unknown
# expects: deleting a qualification keeps its row with status DELETED and leaves the other qualifications alone (QualificationRest.java: delete) -> Delete qualification
# expects: deleting an unknown qualification id answers success and changes nothing (QualificationRest.java: delete) -> Delete unknown

p=verify-reference-admin-qualifications
cleanup() { db "delete from skp_qualification where title like '$p-%'" > /dev/null || true; }
cleanup

account verify-radm-q-admin admin > /dev/null
account verify-radm-q-business business > /dev/null

step "Refuse others" "A business account and an anonymous caller get 403 on the list, create, update and delete routes."
for who in "--as verify-radm-q-business" ""; do
  api $who --expect 403 GET /api/admin/qualifications > /dev/null
  api $who --expect 403 --json '{"title":"x"}' POST /api/admin/qualifications > /dev/null
  api $who --expect 403 --json '{"title":"x"}' PUT /api/admin/qualifications/1 > /dev/null
  api $who --expect 403 DELETE /api/admin/qualifications/1 > /dev/null
done
test "$(db "select count(*) from skp_qualification where title like '$p-%'")" = 0

step "Create qualification" "An admin posts a qualification with every field and an id in the body; it is stored with a new id and those fields."
before=$(db "select count(*) from skp_qualification")
created=$(api --as verify-radm-q-admin --json "{\"id\":999999,\"status\":\"ACTIVE\",\"title\":\"$p-a\",\"country\":\"GR\",\"type\":\"LICENCE\"}" POST /api/admin/qualifications)
echo "$created" > "$EVIDENCE/created.json"
id=$(jq -er .id <<< "$created")
test "$id" != 999999
jq -e '.status == "ACTIVE" and .title == "'$p'-a" and .country == "GR" and .type == "LICENCE"' <<< "$created" > /dev/null
row=$(db "select status, title, country, type from skp_qualification where id = $id")
echo "$row" > "$EVIDENCE/created-row.txt"
test "$row" = "ACTIVE|$p-a|GR|LICENCE"
test "$(db "select count(*) from skp_qualification")" = $((before + 1))
test "$(db "select count(*) from skp_qualification where id = 999999")" = 0

step "List qualifications" "An admin lists the qualifications; seeded ones and the new one appear with their status."
list=$(api --as verify-radm-q-admin GET /api/admin/qualifications)
echo "$list" > "$EVIDENCE/list.json"
jq -e --argjson id "$id" 'any(.[]; .id == $id and .status == "ACTIVE" and .title == "'$p'-a" and .country == "GR" and .type == "LICENCE") and any(.[]; .id == 1 and .status == "ACTIVE")' <<< "$list" > /dev/null

step "Update qualification" "An admin puts new values in every field with another id in the body; the path's qualification changes and the other stays."
other=$(api --as verify-radm-q-admin --json "{\"status\":\"ACTIVE\",\"title\":\"$p-other\",\"country\":\"UK\",\"type\":\"GENERIC\"}" POST /api/admin/qualifications | jq -er .id)
updated=$(api --as verify-radm-q-admin --json "{\"id\":$other,\"status\":\"HIDDEN\",\"title\":\"$p-a2\",\"country\":\"INT\",\"type\":\"GENERIC\"}" PUT /api/admin/qualifications/$id)
echo "$updated" > "$EVIDENCE/updated.json"
jq -e --argjson id "$id" '.id == $id and .status == "HIDDEN" and .title == "'$p'-a2" and .country == "INT" and .type == "GENERIC"' <<< "$updated" > /dev/null
row=$(db "select status, title, country, type from skp_qualification where id = $id")
echo "$row" > "$EVIDENCE/updated-row.txt"
test "$row" = "HIDDEN|$p-a2|INT|GENERIC"
test "$(db "select status, title, country, type from skp_qualification where id = $other")" = "ACTIVE|$p-other|UK|GENERIC"

step "Update unknown" "Putting an id that does not exist answers 404 and adds no row."
before=$(db "select count(*) from skp_qualification")
api --as verify-radm-q-admin --expect 404 --json "{\"title\":\"$p-ghost\"}" PUT /api/admin/qualifications/999998 > /dev/null
test "$(db "select count(*) from skp_qualification")" = "$before"

step "Delete qualification" "An admin deletes one qualification; its row stays with status DELETED and the other is still active."
api --as verify-radm-q-admin DELETE /api/admin/qualifications/$id > /dev/null
echo "$(db "select id, status, title from skp_qualification where id in ($id, $other) order by id")" > "$EVIDENCE/after-delete.txt"
test "$(db "select status from skp_qualification where id = $id")" = DELETED
test "$(db "select title from skp_qualification where id = $id")" = "$p-a2"
test "$(db "select status from skp_qualification where id = $other")" = ACTIVE
api --as verify-radm-q-admin GET /api/admin/qualifications | jq -e --argjson id "$id" 'any(.[]; .id == $id and .status == "DELETED")' > /dev/null

step "Delete unknown" "Deleting an id that does not exist answers success and changes no row."
before=$(db "select count(*), count(*) filter (where status = 'DELETED') from skp_qualification")
api --as verify-radm-q-admin DELETE /api/admin/qualifications/999998 > /dev/null
test "$(db "select count(*), count(*) filter (where status = 'DELETED') from skp_qualification")" = "$before"
