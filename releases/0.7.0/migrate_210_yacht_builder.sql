-- Step 1: Fetch necessary data including nausys_id
WITH source_data AS (
    SELECT
        nextval('ycht_builder_seq') AS id,
        'ACTIVE' AS status,
        name,
        now() AS inserted_at,
        now() AS updated_at,
        nausys_id
    FROM nss_yacht_builder
),

-- Step 2: Insert into ycht_yacht_builder and capture ids along with nausys_id
     inserted_models AS (
         INSERT INTO ycht_builder(id, status, "name", inserted_at, updated_at)
             SELECT
                 id,
                 status,
                 name,
                 inserted_at,
                 updated_at
             FROM source_data
             RETURNING id, (SELECT nausys_id FROM source_data WHERE ycht_builder.id = source_data.id) AS nausys_id
     )

INSERT INTO ycht_builder_mapping(external_builder_id, source, builder_fk)
SELECT nausys_id, 'NAUSYS', id
FROM inserted_models;