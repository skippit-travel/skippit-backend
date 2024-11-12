PSQL_DB=skippit
PSQL_HOST=127.0.0.1
PSQL_USER=skippit
PGPASSWORD=skippit
export PGPASSWORD=skippit

psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < create_100_product.sql
psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < create_210_country_and_mapping.sql
psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < create_220_region_and_mapping.sql
psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < create_230_location_and_mapping.sql
psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < create_310_category_and_mapping.sql
psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < create_320_builder_and_mapping.sql
psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < create_330_model_and_mapping.sql
psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < create_340_sail_type_and_mapping.sql
psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < create_350_steering_type_and_mapping.sql
psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < create_360_equipment_category.sql
psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < create_365_equipment_and_mapping.sql
psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < create_370_yacht.sql

psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < old_tables_100_alter.sql
psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < old_tables_200_migrations.sql
psql -h $PSQL_HOST -U $PSQL_USER -d $PSQL_DB < old_tables_300_after_migration.sql