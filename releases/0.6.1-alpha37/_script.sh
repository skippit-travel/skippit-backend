PSQL_DB=skippit_stag
PSQL_HOST=127.0.0.1
PSQL_USER=skippit_stag
PGPASSWORD='!UVMC#tx#jO0M4R8Gm'
export PGPASSWORD='!UVMC#tx#jO0M4R8Gm'

psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < add-skippit-settings.sql
psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < add-booking-cancellation.sql