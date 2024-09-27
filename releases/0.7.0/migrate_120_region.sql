-- Step 1: Fetch necessary data including nausys_id
WITH source_data AS (
    SELECT
        nextval('skp_region_seq') AS id,
        'ACTIVE' AS status,
        name AS name,
        now() AS inserted_at,
        now() AS updated_at,
        nausys_id,
        (SELECT mapping.country_fk FROM skp_country_mapping mapping WHERE mapping.external_country_id = nss_region.country_fk) AS country_fk
    FROM nss_region
),

-- Step 2: Insert into skp_region and capture ids along with nausys_id
     inserted_types AS (
         INSERT INTO skp_region(id, status, name, country_fk, inserted_at, updated_at)
             SELECT
                 id,
                 status,
                 name,
                 country_fk,
                 inserted_at,
                 updated_at
             FROM source_data
             RETURNING id, (SELECT nausys_id FROM source_data WHERE skp_region.id = source_data.id) AS nausys_id
     )

INSERT INTO skp_region_mapping(external_region_id, source, region_fk)
SELECT nausys_id, 'NAUSYS', id
FROM inserted_types;