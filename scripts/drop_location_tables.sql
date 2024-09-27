DROP TABLE IF EXISTS skp_location_mapping;
DROP TABLE IF EXISTS skp_location;
DROP TABLE IF EXISTS skp_region_mapping;
DROP TABLE IF EXISTS skp_region;
DROP TABLE IF EXISTS skp_country_mapping;

DROP SEQUENCE IF EXISTS skp_location_seq;
DROP SEQUENCE IF EXISTS skp_region_seq;

DELETE FROM skp_country WHERE id > 1;
ALTER SEQUENCE skp_country_seq RESTART WITH 50;