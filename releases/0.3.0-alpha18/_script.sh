PSQL_DB=skippit
PSQL_HOST=127.0.0.1
PSQL_USER=postgres
PGPASSWORD=postgres
export PGPASSWORD=postgres

psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < drop-nausys-tables.sql
psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < create-nausys-tables.sql