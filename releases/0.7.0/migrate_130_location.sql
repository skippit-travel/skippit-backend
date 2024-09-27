-- Step 1: Fetch necessary data including nausys_id
WITH source_data AS (
    SELECT
        nextval('skp_location_seq') AS id,
        'ACTIVE' AS status,
        name AS name,
        latitude AS latitude,
        longitude AS longitude,
        now() AS inserted_at,
        now() AS updated_at,
        nausys_id,
        (SELECT mapping.region_fk FROM skp_region_mapping mapping WHERE mapping.external_region_id = nss_location.region_fk) AS region_fk
    FROM nss_location
),

-- Step 2: Insert into skp_region and capture ids along with nausys_id
     inserted_types AS (
         INSERT INTO skp_location(id, status, name, latitude, longitude, region_fk, inserted_at, updated_at)
             SELECT
                 id,
                 status,
                 name,
                 latitude,
                 longitude,
                 region_fk,
                 inserted_at,
                 updated_at
             FROM source_data
             RETURNING id, (SELECT nausys_id FROM source_data WHERE skp_location.id = source_data.id) AS nausys_id
     )

INSERT INTO skp_location_mapping(external_location_id, source, location_fk)
SELECT nausys_id, 'NAUSYS', id
FROM inserted_types;