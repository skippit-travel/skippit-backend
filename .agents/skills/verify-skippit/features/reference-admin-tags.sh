# An admin lists, creates, edits and soft-deletes the tags that describe products.
# touches: src/main/java/com/skippit/reference/TagRest.java src/main/java/com/skippit/reference/TagService.java src/main/java/com/skippit/reference/TransformTag.java
# covers: GET /api/admin/tags, POST /api/admin/tags, PUT /api/admin/tags/{id}, DELETE /api/admin/tags/{id}
# expects: a non-admin account and an anonymous caller are refused every tag route (403, the app's Http403ForbiddenEntryPoint and the admin role rule) -> Refuse others
# expects: an admin creates a tag, storing status and title with surrounding whitespace trimmed, and ignores an id sent in the body (TagRest.java: post; TransformTag.java: fromDtoAdmin; TagService.java: TagService) -> Create tag
# expects: an admin lists every tag with its status, seeded ones and the new one (TagRest.java: get; TagService.java: TagService) -> List tags
# expects: an admin updates a tag's status and trimmed title, and the id in the path wins over an id in the body (TagRest.java: put; TransformTag.java: fromDtoAdmin) -> Update tag
# expects: updating an unknown tag id answers 404 and creates nothing (TagRest.java: put) -> Update unknown
# expects: deleting a tag keeps its row with status DELETED and leaves the other tags alone (TagRest.java: delete) -> Delete tag
# expects: deleting an unknown tag id answers success and changes nothing (TagRest.java: delete) -> Delete unknown
# expects: a tag whose title another tag already has is refused with 409 when it is created or updated, and a tag keeps its own title on update (TagRest.java: post, put; TagService.java: save, update, refuseTakenTitle) -> Refuse duplicate title

p=verify-reference-admin-tags
cleanup() { db "delete from skp_tag where title like '$p-%'" > /dev/null || true; }
cleanup

account verify-radm-t-admin admin > /dev/null
account verify-radm-t-business business > /dev/null

step "Refuse others" "A business account and an anonymous caller get 403 on the list, create, update and delete routes."
for who in "--as verify-radm-t-business" ""; do
  api $who --expect 403 GET /api/admin/tags > /dev/null
  api $who --expect 403 --json '{"title":"x"}' POST /api/admin/tags > /dev/null
  api $who --expect 403 --json '{"title":"x"}' PUT /api/admin/tags/1 > /dev/null
  api $who --expect 403 DELETE /api/admin/tags/1 > /dev/null
done
test "$(db "select count(*) from skp_tag where title like '$p-%'")" = 0

step "Create tag" "An admin posts a tag whose title has surrounding spaces and an id in the body; it is stored trimmed with a new id."
before=$(db "select count(*) from skp_tag")
created=$(api --as verify-radm-t-admin --json "{\"id\":999999,\"status\":\"ACTIVE\",\"title\":\"  $p-a  \"}" POST /api/admin/tags)
echo "$created" > "$EVIDENCE/created.json"
id=$(jq -er .id <<< "$created")
test "$id" != 999999
jq -e '.status == "ACTIVE" and .title == "'$p'-a"' <<< "$created" > /dev/null
row=$(db "select status, title from skp_tag where id = $id")
echo "$row" > "$EVIDENCE/created-row.txt"
test "$row" = "ACTIVE|$p-a"
test "$(db "select count(*) from skp_tag")" = $((before + 1))
test "$(db "select count(*) from skp_tag where id = 999999")" = 0

step "List tags" "An admin lists the tags; seeded ones and the new one appear with their status."
list=$(api --as verify-radm-t-admin GET /api/admin/tags)
echo "$list" > "$EVIDENCE/list.json"
jq -e --argjson id "$id" 'any(.[]; .id == $id and .status == "ACTIVE" and .title == "'$p'-a") and any(.[]; .id == 1 and .title == "Party")' <<< "$list" > /dev/null

step "Update tag" "An admin puts a new status and a title with spaces, with another id in the body; the path's tag changes and the other stays."
other=$(api --as verify-radm-t-admin --json "{\"status\":\"ACTIVE\",\"title\":\"$p-other\"}" POST /api/admin/tags | jq -er .id)
updated=$(api --as verify-radm-t-admin --json "{\"id\":$other,\"status\":\"HIDDEN\",\"title\":\" $p-a2 \"}" PUT /api/admin/tags/$id)
echo "$updated" > "$EVIDENCE/updated.json"
jq -e --argjson id "$id" '.id == $id and .status == "HIDDEN" and .title == "'$p'-a2"' <<< "$updated" > /dev/null
row=$(db "select status, title from skp_tag where id = $id")
echo "$row" > "$EVIDENCE/updated-row.txt"
test "$row" = "HIDDEN|$p-a2"
test "$(db "select status, title from skp_tag where id = $other")" = "ACTIVE|$p-other"

step "Update unknown" "Putting an id that does not exist answers 404 and adds no row."
before=$(db "select count(*) from skp_tag")
api --as verify-radm-t-admin --expect 404 --json "{\"title\":\"$p-ghost\"}" PUT /api/admin/tags/999998 > /dev/null
test "$(db "select count(*) from skp_tag")" = "$before"

step "Delete tag" "An admin deletes one tag; its row stays with status DELETED and the other is still active."
api --as verify-radm-t-admin DELETE /api/admin/tags/$id > /dev/null
echo "$(db "select id, status, title from skp_tag where id in ($id, $other) order by id")" > "$EVIDENCE/after-delete.txt"
test "$(db "select status from skp_tag where id = $id")" = DELETED
test "$(db "select title from skp_tag where id = $id")" = "$p-a2"
test "$(db "select status from skp_tag where id = $other")" = ACTIVE
api --as verify-radm-t-admin GET /api/admin/tags | jq -e --argjson id "$id" 'any(.[]; .id == $id and .status == "DELETED")' > /dev/null

step "Delete unknown" "Deleting an id that does not exist answers success and changes no row."
before=$(db "select count(*), count(*) filter (where status = 'DELETED') from skp_tag")
api --as verify-radm-t-admin DELETE /api/admin/tags/999998 > /dev/null
test "$(db "select count(*), count(*) filter (where status = 'DELETED') from skp_tag")" = "$before"

step "Refuse duplicate title" "Posting a tag with the title of another tag, or putting that title on a tag, is refused with 409 and changes nothing; putting a tag's own title is accepted."
before=$(db "select count(*) from skp_tag")
duplicate="{\"status\":\"ACTIVE\",\"title\":\"$p-other\"}"
api --as verify-radm-t-admin --expect 409 --json "$duplicate" POST /api/admin/tags > "$EVIDENCE/duplicate.json"
api --as verify-radm-t-admin --expect 409 --json "$duplicate" PUT /api/admin/tags/$id > /dev/null
test "$(db "select count(*) from skp_tag")" = "$before"
test "$(db "select title from skp_tag where id = $id")" = "$p-a2"
api --as verify-radm-t-admin --json "$duplicate" PUT /api/admin/tags/$other > /dev/null
