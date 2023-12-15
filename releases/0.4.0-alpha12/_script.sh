PSQL_DB=skippit
PSQL_HOST=127.0.0.1
PSQL_USER=skippit
PGPASSWORD=skippit
export PGPASSWORD=skippit

psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < update-upload-types.sql
psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < drop-nausys-tables.sql
psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < create-nausys-tables.sql
psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < create-table-country.sql
psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < crew-table-company-details.sql