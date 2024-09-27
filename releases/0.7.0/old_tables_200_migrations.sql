-- migrate crew
INSERT INTO skp_product (discriminator, id, status, inserted_at, updated_at, user_fk)
SELECT 'SKIPPER', id, status, inserted_at, updated_at, user_fk FROM skp_crew;

-- Restart the sequence with the maximum id from skp_product plus 1
DO $$
    BEGIN
        EXECUTE 'ALTER SEQUENCE skp_product_seq RESTART WITH ' || (SELECT MAX(id) + 50 FROM skp_product);
    END $$;

-- migrate availability
UPDATE skp_availability
SET product_fk = crew_fk
WHERE crew_fk IS NOT NULL;

-- migrate booking
UPDATE skp_booking
SET product_fk = crew_fk
WHERE crew_fk IS NOT NULL;