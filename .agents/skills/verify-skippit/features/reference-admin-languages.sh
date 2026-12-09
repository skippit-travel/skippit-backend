# An admin lists, creates, edits and soft-deletes the languages skippers can speak.
# touches: src/main/java/com/skippit/reference/LanguageRest.java src/main/java/com/skippit/reference/LanguageService.java src/main/java/com/skippit/reference/TransformLanguage.java
# covers: GET /api/admin/languages, POST /api/admin/languages, PUT /api/admin/languages/{id}, DELETE /api/admin/languages/{id}
# expects: a non-admin account and an anonymous caller are refused every language route (403, the app's Http403ForbiddenEntryPoint and the admin role rule) -> Refuse others
# expects: an admin creates a language, storing status, iso, code and description, and ignores an id sent in the body (LanguageRest.java: post; TransformLanguage.java: fromDtoAdmin; LanguageService.java: LanguageService) -> Create language
# expects: an admin lists every language with its status, seeded ones and the new one (LanguageRest.java: get; LanguageService.java: LanguageService) -> List languages
# expects: an admin updates all fields of a language, and the id in the path wins over an id in the body (LanguageRest.java: put; TransformLanguage.java: fromDtoAdmin) -> Update language
# expects: updating an unknown language id answers 404 and creates nothing (LanguageRest.java: put) -> Update unknown
# expects: deleting a language keeps its row with status DELETED and leaves the other languages alone (LanguageRest.java: delete) -> Delete language
# expects: deleting an unknown language id answers success and changes nothing (LanguageRest.java: delete) -> Delete unknown

p=verify-reference-admin-languages
cleanup() { db "delete from skp_language where code like '$p-%'" > /dev/null || true; }
cleanup

account verify-radm-l-admin admin > /dev/null
account verify-radm-l-business business > /dev/null

step "Refuse others" "A business account and an anonymous caller get 403 on the list, create, update and delete routes."
for who in "--as verify-radm-l-business" ""; do
  api $who --expect 403 GET /api/admin/languages > /dev/null
  api $who --expect 403 --json '{"code":"x"}' POST /api/admin/languages > /dev/null
  api $who --expect 403 --json '{"code":"x"}' PUT /api/admin/languages/1 > /dev/null
  api $who --expect 403 DELETE /api/admin/languages/1 > /dev/null
done
test "$(db "select count(*) from skp_language where code like '$p-%'")" = 0

step "Create language" "An admin posts a language with every field and an id in the body; it is stored with a new id and those fields."
before=$(db "select count(*) from skp_language")
created=$(api --as verify-radm-l-admin --json "{\"id\":999999,\"status\":\"ACTIVE\",\"iso\":\"ZZ\",\"code\":\"$p-a\",\"description\":\"Verify Alpha\"}" POST /api/admin/languages)
echo "$created" > "$EVIDENCE/created.json"
id=$(jq -er .id <<< "$created")
test "$id" != 999999
jq -e '.status == "ACTIVE" and .iso == "ZZ" and .code == "'$p'-a" and .description == "Verify Alpha"' <<< "$created" > /dev/null
row=$(db "select status, iso, code, description from skp_language where id = $id")
echo "$row" > "$EVIDENCE/created-row.txt"
test "$row" = "ACTIVE|ZZ|$p-a|Verify Alpha"
test "$(db "select count(*) from skp_language")" = $((before + 1))
test "$(db "select count(*) from skp_language where id = 999999")" = 0

step "List languages" "An admin lists the languages; seeded ones and the new one appear with their status."
list=$(api --as verify-radm-l-admin GET /api/admin/languages)
echo "$list" > "$EVIDENCE/list.json"
jq -e --argjson id "$id" 'any(.[]; .id == $id and .status == "ACTIVE" and .iso == "ZZ" and .code == "'$p'-a" and .description == "Verify Alpha") and any(.[]; .id == 1 and .code == "lang.english")' <<< "$list" > /dev/null

step "Update language" "An admin puts new values in every field with another id in the body; the path's language changes and the other stays."
other=$(api --as verify-radm-l-admin --json "{\"status\":\"ACTIVE\",\"iso\":\"YY\",\"code\":\"$p-other\",\"description\":\"Verify Other\"}" POST /api/admin/languages | jq -er .id)
updated=$(api --as verify-radm-l-admin --json "{\"id\":$other,\"status\":\"DISABLED\",\"iso\":\"XX\",\"code\":\"$p-a2\",\"description\":\"Verify Alpha Two\"}" PUT /api/admin/languages/$id)
echo "$updated" > "$EVIDENCE/updated.json"
jq -e --argjson id "$id" '.id == $id and .status == "DISABLED" and .iso == "XX" and .code == "'$p'-a2" and .description == "Verify Alpha Two"' <<< "$updated" > /dev/null
row=$(db "select status, iso, code, description from skp_language where id = $id")
echo "$row" > "$EVIDENCE/updated-row.txt"
test "$row" = "DISABLED|XX|$p-a2|Verify Alpha Two"
test "$(db "select status, iso, code, description from skp_language where id = $other")" = "ACTIVE|YY|$p-other|Verify Other"

step "Update unknown" "Putting an id that does not exist answers 404 and adds no row."
before=$(db "select count(*) from skp_language")
api --as verify-radm-l-admin --expect 404 --json "{\"code\":\"$p-ghost\"}" PUT /api/admin/languages/999998 > /dev/null
test "$(db "select count(*) from skp_language")" = "$before"

step "Delete language" "An admin deletes one language; its row stays with status DELETED and the other is still active."
api --as verify-radm-l-admin DELETE /api/admin/languages/$id > /dev/null
echo "$(db "select id, status, code from skp_language where id in ($id, $other) order by id")" > "$EVIDENCE/after-delete.txt"
test "$(db "select status from skp_language where id = $id")" = DELETED
test "$(db "select code from skp_language where id = $id")" = "$p-a2"
test "$(db "select status from skp_language where id = $other")" = ACTIVE
api --as verify-radm-l-admin GET /api/admin/languages | jq -e --argjson id "$id" 'any(.[]; .id == $id and .status == "DELETED")' > /dev/null

step "Delete unknown" "Deleting an id that does not exist answers success and changes no row."
before=$(db "select count(*), count(*) filter (where status = 'DELETED') from skp_language")
api --as verify-radm-l-admin DELETE /api/admin/languages/999998 > /dev/null
test "$(db "select count(*), count(*) filter (where status = 'DELETED') from skp_language")" = "$before"
