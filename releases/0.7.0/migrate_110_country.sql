-- Step 1: Fetch necessary data including nausys_id
WITH source_data AS (
    SELECT
        nextval('skp_country_seq') AS id,
        'ACTIVE' AS status,
        name AS name,
        code2 AS iso,
        now() AS inserted_at,
        now() AS updated_at,
        nausys_id
    FROM nss_country
    WHERE code2 != 'GR'
),

-- Step 2: Insert into skp_country and capture ids along with nausys_id
     inserted_types AS (
         INSERT INTO skp_country(id, status, name, iso, inserted_at, updated_at)
             SELECT
                 id,
                 status,
                 name,
                 iso,
                 inserted_at,
                 updated_at
             FROM source_data
             RETURNING id, (SELECT nausys_id FROM source_data WHERE skp_country.id = source_data.id) AS nausys_id
     )

INSERT INTO skp_country_mapping(external_country_id, source, country_fk)
SELECT nausys_id, 'NAUSYS', id
FROM inserted_types;

-- Update Greece
UPDATE skp_country
SET name = (SELECT name FROM nss_country WHERE code2 = 'GR')
WHERE iso = 'GR';

-- Add mapping for Greece
INSERT INTO skp_country_mapping(external_country_id, source, country_fk)
VALUES ((SELECT nausys_id FROM nss_country WHERE code2 = 'GR'), 'NAUSYS', 1);