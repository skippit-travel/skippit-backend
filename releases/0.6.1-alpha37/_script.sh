PSQL_DB=skippit
PSQL_HOST=127.0.0.1
PSQL_USER=skippit
PGPASSWORD=skippit
export PGPASSWORD=skippit

psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < add-skippit-settings.sql
psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < add-booking-cancellation.sql