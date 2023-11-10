PSQL_DB=skippit
PSQL_HOST=127.0.0.1
PSQL_USER=postgres
PGPASSWORD=postgres
export PGPASSWORD=postgres

psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < update-upload-types.sql
psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < alter-account-qualification-assoc.sql