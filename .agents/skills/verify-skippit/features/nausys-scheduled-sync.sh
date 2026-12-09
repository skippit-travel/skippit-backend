# The Nausys scheduler syncs the commons and then the yachts on its own, every interval.
# touches: src/main/java/com/skippit/nausys/NausysSyncScheduler.java
# covers: job NausysSyncScheduler.sync
# expects: each scheduler run syncs the commons and then the yachts, logging one run of each (NausysSyncScheduler.java: sync) -> Wait for a scheduled sync
# shares: nausys-data: the nausys sync log other Nausys features also write

step "Wait for a scheduled sync" "Without any call, a new COMMONS run and a new YACHTS run, in that order, appear in the sync log within the 15 s interval."
start=$(db "select coalesce(max(id), 0) from skp_nausys_sync")
wait_for 30 bash -c "test \"\$(db \"select count(*) from skp_nausys_sync where id > $start and type = 'COMMONS'\")\" -ge 1 && test \"\$(db \"select count(*) from skp_nausys_sync where id > $start and type = 'YACHTS'\")\" -ge 1"
db "select id, type, inserted_at from skp_nausys_sync where id > $start order by id" > "$EVIDENCE/scheduled-runs.txt"
test "$(db "select min(id) from skp_nausys_sync where id > $start and type = 'COMMONS'")" -lt "$(db "select max(id) from skp_nausys_sync where id > $start and type = 'YACHTS'")"
