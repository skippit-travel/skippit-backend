PSQL_DB=skippit
PSQL_HOST=127.0.0.1
PSQL_USER=skippit
PGPASSWORD='Nya1wSL7h$YXUymac%'
export PGPASSWORD='Nya1wSL7h$YXUymac%'

psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < alter_booking.sql