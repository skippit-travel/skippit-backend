PSQL_DB=skippit_stag
PSQL_HOST=127.0.0.1
PSQL_USER=skippit_stag
PGPASSWORD=skippit
export PGPASSWORD=skippit

psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < alter_nausys_sync.sql