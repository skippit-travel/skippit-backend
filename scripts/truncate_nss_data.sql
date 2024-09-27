-- Truncate sync info
TRUNCATE skp_nausys_sync;
ALTER SEQUENCE skp_nausys_sync_seq RESTART WITH 1;

-- Truncate data
TRUNCATE nss_yacht_equipment_assoc CASCADE;
TRUNCATE nss_yacht_price CASCADE;
TRUNCATE nss_yacht_service_price CASCADE;
TRUNCATE nss_yacht_additional_equipment_price CASCADE;
TRUNCATE nss_yacht_season CASCADE;
TRUNCATE nss_yacht CASCADE;
TRUNCATE nss_season_location_assoc CASCADE;
TRUNCATE nss_season CASCADE;
TRUNCATE nss_charter_base CASCADE;
TRUNCATE nss_charter_company CASCADE;
TRUNCATE nss_yacht_model CASCADE;
TRUNCATE nss_yacht_category CASCADE;
TRUNCATE nss_yacht_builder CASCADE;
TRUNCATE nss_sail_type CASCADE;
TRUNCATE nss_steering_type CASCADE;
TRUNCATE nss_price_measure CASCADE;
TRUNCATE nss_location CASCADE;
TRUNCATE nss_region CASCADE;
TRUNCATE nss_country CASCADE;
TRUNCATE nss_extra_service CASCADE;
TRUNCATE nss_equipment CASCADE;
TRUNCATE nss_equipment_category CASCADE;