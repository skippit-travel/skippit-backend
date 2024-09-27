-- Step 1: Fetch necessary data including nausys_id
WITH source_data AS (
    SELECT
        nextval('ycht_steering_type_seq') AS id,
        'ACTIVE' AS status,
        name AS name,
        now() AS inserted_at,
        now() AS updated_at,
        nausys_id
    FROM nss_steering_type
),

-- Step 2: Insert into ycht_steering_type and capture ids along with nausys_id
     inserted_types AS (
         INSERT INTO ycht_steering_type(id, status, "name", inserted_at, updated_at)
             SELECT
                 id,
                 status,
                 name,
                 inserted_at,
                 updated_at
             FROM source_data
             RETURNING id, (SELECT nausys_id FROM source_data WHERE ycht_steering_type.id = source_data.id) AS nausys_id
     )

INSERT INTO ycht_steering_type_mapping(external_steering_type_id, source, steering_type_fk)
SELECT nausys_id, 'NAUSYS', id
FROM inserted_types;