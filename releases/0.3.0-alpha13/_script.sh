PSQL_DB=skipper
PSQL_HOST=127.0.0.1
PSQL_USER=skipper
PGPASSWORD=skipper
export PGPASSWORD=skipper

psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < alter_table_newsletter.sql
psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < update_newsletter_type.sql