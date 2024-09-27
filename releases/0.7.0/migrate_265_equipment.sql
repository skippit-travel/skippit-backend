-- Step 1: Fetch necessary data including nausys_id
WITH source_data AS (
    SELECT
        nextval('ycht_equipment_seq') AS id,
        'ACTIVE' AS status,
        name AS name,
        now() AS inserted_at,
        now() AS updated_at,
        (SELECT category.id FROM ycht_equipment_category category WHERE category.nausys_id = nss_equipment.equipment_category_fk) AS equipment_category_fk,
        nausys_id
    FROM nss_equipment
),

-- Step 2: Insert into ycht_equipment and capture ids along with nausys_id
     inserted_types AS (
         INSERT INTO ycht_equipment(id, status, name, inserted_at, updated_at, equipment_category_fk)
             SELECT
                 id,
                 status,
                 name,
                 inserted_at,
                 updated_at,
                 equipment_category_fk
             FROM source_data
             RETURNING id, (SELECT nausys_id FROM source_data WHERE ycht_equipment.id = source_data.id) AS nausys_id
     )

INSERT INTO ycht_equipment_mapping(external_equipment_id, source, equipment_fk)
SELECT nausys_id, 'NAUSYS', id
FROM inserted_types;

-- Drop column nausys_id, since it's only used for migration purposes
ALTER TABLE ycht_equipment_category DROP COLUMN nausys_id;