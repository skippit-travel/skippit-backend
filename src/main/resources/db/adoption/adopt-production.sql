-- Convert a restored production database to the schema the entity model validates.
-- Run once, by hand, in one transaction:
--   psql -d skippit -v ON_ERROR_STOP=1 --single-transaction -f adopt-production.sql
-- This file includes adopt-staging.sql. Flyway does not run either file.
-- After it succeeds, start the application once with
-- SPRING_FLYWAY_BASELINEONMIGRATE=true and SPRING_FLYWAY_BASELINEVERSION=2,
-- then remove both variables.
--
-- Extra columns and sequences the model does not know are left in place.
-- crew_fk is renamed to product_fk; its values already equal the crew ids copied into skp_product.

INSERT INTO skp_product (discriminator, id, status, inserted_at, updated_at, user_fk)
SELECT 'SKIPPER', id, status, inserted_at, updated_at, user_fk
FROM skp_crew;

-- releases/0.7.0/old_tables_200_migrations.sql restarted at max(id)+50 and failed
-- when max(id) was null. An empty product table restarts at 1.
DO $$
DECLARE
    next_id bigint;
BEGIN
    SELECT COALESCE(MAX(id), 0) + 50 INTO next_id FROM skp_product;
    IF next_id < 1 THEN
        next_id := 1;
    END IF;
    EXECUTE format('ALTER SEQUENCE skp_product_seq RESTART WITH %s', next_id);
END $$;

ALTER TABLE skp_availability RENAME COLUMN crew_fk TO product_fk;
ALTER TABLE skp_booking RENAME COLUMN crew_fk TO product_fk;

ALTER INDEX availability_crew_fk_idx RENAME TO availability_product_fk_idx;
ALTER INDEX booking_crew_fk_idx RENAME TO booking_product_fk_idx;

ALTER TABLE skp_availability
    ADD CONSTRAINT fk_product FOREIGN KEY (product_fk) REFERENCES skp_product(id);
ALTER TABLE skp_booking
    ADD CONSTRAINT fk_product FOREIGN KEY (product_fk) REFERENCES skp_product(id);

ALTER TABLE skp_crew ADD COLUMN discriminator character varying(255) DEFAULT 'SKIPPER';

-- The 2026-09-21 backup stores these as bytea or varchar. The tables are empty;
-- a non-null bytea is read as UTF-8 JSON, and a non-null category name must already be JSON.
ALTER TABLE nss_yacht_additional_equipment_price
    ALTER COLUMN comment TYPE jsonb USING convert_from(comment, 'UTF8')::jsonb,
    ALTER COLUMN condition TYPE jsonb USING convert_from(condition, 'UTF8')::jsonb;

ALTER TABLE nss_yacht_service_price
    ALTER COLUMN description TYPE jsonb USING convert_from(description, 'UTF8')::jsonb;

ALTER TABLE nss_yacht_category
    ALTER COLUMN name TYPE jsonb USING name::jsonb;

CREATE SEQUENCE skp_booking_seq START WITH 1 INCREMENT BY 50;
SELECT setval('skp_booking_seq', (SELECT COALESCE(MAX(id), 1) FROM skp_booking));

CREATE SEQUENCE skp_country_seq START WITH 1 INCREMENT BY 50;
SELECT setval('skp_country_seq', (SELECT COALESCE(MAX(id), 1) FROM skp_country));

CREATE SEQUENCE skp_crew_qualification_assoc_seq START WITH 1 INCREMENT BY 50;
SELECT setval('skp_crew_qualification_assoc_seq', (SELECT COALESCE(MAX(id), 1) FROM skp_crew_qualification_assoc));

\ir adopt-staging.sql
