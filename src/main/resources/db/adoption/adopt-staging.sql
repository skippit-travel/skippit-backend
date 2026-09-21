-- Convert a restored staging database to the schema the entity model validates.
-- Run once, by hand, in one transaction:
--   psql -d skippit_stag -v ON_ERROR_STOP=1 --single-transaction -f adopt-staging.sql
-- Flyway does not run this file. After it succeeds, start the application once with
-- SPRING_FLYWAY_BASELINEONMIGRATE=true and SPRING_FLYWAY_BASELINEVERSION=2,
-- then remove both variables.

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM skp_booking
        WHERE amount NOT BETWEEN -2147483648 AND 2147483647
           OR commission NOT BETWEEN -2147483648 AND 2147483647
           OR vat NOT BETWEEN -2147483648 AND 2147483647
           OR total NOT BETWEEN -2147483648 AND 2147483647
    ) THEN
        RAISE EXCEPTION 'skp_booking amount, commission, vat or total does not fit in integer';
    END IF;
END $$;

ALTER TABLE skp_booking
    ALTER COLUMN amount TYPE integer USING amount::integer,
    ALTER COLUMN commission TYPE integer USING commission::integer,
    ALTER COLUMN vat TYPE integer USING vat::integer,
    ALTER COLUMN total TYPE integer USING total::integer;

ALTER TABLE skp_location
    ALTER COLUMN latitude TYPE real,
    ALTER COLUMN longitude TYPE real;

ALTER TABLE skp_yacht
    ALTER COLUMN draught TYPE real,
    ALTER COLUMN engine_power TYPE real;

ALTER TABLE ycht_model
    ALTER COLUMN beam TYPE real,
    ALTER COLUMN length TYPE real,
    ALTER COLUMN draught TYPE real;

ALTER TABLE msg_message
    ALTER COLUMN inserted_at TYPE timestamp with time zone
        USING inserted_at AT TIME ZONE 'UTC';

ALTER TABLE skp_user
    ALTER COLUMN last_login TYPE timestamp with time zone
        USING last_login AT TIME ZONE 'UTC';

DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM skp_area
        WHERE keywords IS NOT NULL AND length(keywords) > 255
    ) THEN
        RAISE EXCEPTION 'skp_area.keywords is longer than 255 characters';
    END IF;
END $$;

ALTER TABLE skp_area
    ALTER COLUMN keywords TYPE character varying(255);

DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM skp_product
        WHERE discriminator IS NULL OR length(discriminator) > 31
    ) THEN
        RAISE EXCEPTION 'skp_product.discriminator is null or longer than 31 characters';
    END IF;
END $$;

ALTER TABLE skp_product
    ALTER COLUMN discriminator TYPE character varying(31),
    ALTER COLUMN discriminator SET NOT NULL;
