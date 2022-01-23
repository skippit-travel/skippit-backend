PSQL_DB=skipper
PSQL_HOST=127.0.0.1
PSQL_USER=skipper
PGPASSWORD=skipper
export PGPASSWORD=skipper

psql -h $PSQL_HOST -U $PSQL_USER $PSQL_DB < create_table_interested_for_product.sql