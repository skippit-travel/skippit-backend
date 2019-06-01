PSQL_DB=skipper
PSQL_HOST=127.0.0.1
PSQL_USER=skipper
PGPASSWORD=skipper
export PGPASSWORD=skipper

psql -h $PSQL_HOST -U $PSQL_USER $PSQL_DB < skipper_public_skpr_role.sql
psql -h $PSQL_HOST -U $PSQL_USER $PSQL_DB < skipper_public_skpr_languages.sql
psql -h $PSQL_HOST -U $PSQL_USER $PSQL_DB < skipper_public_skpr_licence.sql
psql -h $PSQL_HOST -U $PSQL_USER $PSQL_DB < skipper_public_skpr_working_area.sql
psql -h $PSQL_HOST -U $PSQL_USER $PSQL_DB < skipper_public_skpr_character.sql

psql -h $PSQL_HOST -U $PSQL_USER $PSQL_DB < insert_admin_user.sql