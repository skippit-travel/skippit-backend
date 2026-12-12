# An admin lists the Nausys locations that were synced and deletes every availability date that came from Nausys.
# touches: src/main/java/com/skippit/availability/AvailabilityService.java src/main/java/com/skippit/availability/AvailabilityDateRepository.java src/main/java/com/skippit/nausys/AdminNausysRest.java src/main/java/com/skippit/nausys/NausysRest.java src/main/java/com/skippit/nausys/NssLocationService.java
# covers: GET /api/admin/nausys/locations, DELETE /api/admin/nausys/availabilities
# expects: an admin lists the synced Nausys locations with their Nausys id and English name (AdminNausysRest.java: getLocationsMappings; NssLocationService.java: findAllForAdmin) -> List locations
# expects: a non-admin account and an anonymous caller are refused both routes (403, the app's Http403ForbiddenEntryPoint) -> Refuse others
# expects: an admin deletes every availability date of the listings Nausys books, and leaves the dates of other listings (NausysRest.java: deleteAvailabilities; AvailabilityService.java: deleteDatesBookedThrough; AvailabilityDateRepository.java: deleteAllBookedThrough) -> Delete Nausys availabilities
# shares: nausys-data: deleting the Nausys availability dates, which the next sync recreates

account verify-nausys-clean-admin admin > /dev/null
account verify-nausys-clean-business business > /dev/null
a=verify-nausys-clean-admin

step "List locations" "An admin lists the Nausys locations; Stub Marina with Nausys id 2001 is there."
list=$(api --as $a GET /api/admin/nausys/locations)
echo "$list" > "$EVIDENCE/locations.json"
jq -e 'any(.[]; .nausysId == 2001 and .name == "Stub Marina")' <<< "$list" > /dev/null

step "Refuse others" "A business account and a caller without a token both get 403 for listing locations and deleting availabilities."
api --as verify-nausys-clean-business --expect 403 GET /api/admin/nausys/locations > /dev/null
api --as verify-nausys-clean-business --expect 403 DELETE /api/admin/nausys/availabilities > /dev/null
api --expect 403 GET /api/admin/nausys/locations > /dev/null
api --expect 403 DELETE /api/admin/nausys/availabilities > /dev/null
test "$(db "select count(*) from skp_availability_date d join skp_availability a on a.id = d.availability_fk join skp_yacht y on y.id = a.product_fk join skp_provider_connection c on c.id = y.booking_connection_fk where c.provider = 'NAUSYS'")" -gt 0

step "Delete Nausys availabilities" "An admin deletes the Nausys availabilities; no Nausys-sourced date remains and the dates of other sources are unchanged."
other=$(db "select count(*) from skp_availability_date d join skp_availability a on a.id = d.availability_fk where a.product_fk not in (select y.id from skp_yacht y join skp_provider_connection c on c.id = y.booking_connection_fk where c.provider = 'NAUSYS')")
api --as $a DELETE /api/admin/nausys/availabilities > /dev/null
nausys=$(db "select count(*) from skp_availability_date d join skp_availability a on a.id = d.availability_fk join skp_yacht y on y.id = a.product_fk join skp_provider_connection c on c.id = y.booking_connection_fk where c.provider = 'NAUSYS'")
echo "nausys=$nausys other=$other" > "$EVIDENCE/after-delete.txt"
test "$nausys" = "0"
test "$(db "select count(*) from skp_availability_date d join skp_availability a on a.id = d.availability_fk where a.product_fk not in (select y.id from skp_yacht y join skp_provider_connection c on c.id = y.booking_connection_fk where c.provider = 'NAUSYS')")" -ge "$other"
