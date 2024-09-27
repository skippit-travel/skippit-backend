PSQL_DB=skippit
PSQL_HOST=127.0.0.1
PSQL_USER=skippit
PGPASSWORD=skippit
export PGPASSWORD=skippit

psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < migrate_110_country.sql
psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < migrate_120_region.sql
psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < migrate_130_location.sql

psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < migrate_210_yacht_builder.sql
psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < migrate_220_yacht_category.sql
psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < migrate_230_yacht_model.sql
psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < migrate_240_sail_type.sql
psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < migrate_250_steering_type.sql
psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < migrate_260_equipment_category.sql
psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < migrate_265_equipment.sql

psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < old_tables_100_alter.sql
psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < old_tables_200_migrations.sql
psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < old_tables_300_after_migration.sql