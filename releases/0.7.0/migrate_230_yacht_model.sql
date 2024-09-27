-- Step 1: Fetch necessary data including nausys_id
WITH source_data AS (
    SELECT
        nextval('ycht_model_seq') AS id,
        'ACTIVE' AS status,
        beam,
        cabins,
        displacement,
        draught,
        fuel_tank,
        length,
        name,
        water_tank,
        wc,
        now() AS inserted_at,
        now() AS updated_at,
        nausys_id,
        (SELECT mapping.builder_fk FROM ycht_builder_mapping mapping WHERE mapping.external_builder_id = nss_yacht_model.builder_fk) AS builder_fk,
        (SELECT mapping.category_fk FROM ycht_category_mapping mapping WHERE mapping.external_category_id = nss_yacht_model.category_fk) AS category_fk
    FROM nss_yacht_model
),

-- Step 2: Insert into ycht_model and capture ids along with nausys_id
     inserted_models AS (
         INSERT INTO ycht_model (id, status, beam, cabins, displacement, draught, fuel_tank, "length", "name", water_tank, wc, builder_fk, category_fk, inserted_at, updated_at)
             SELECT
                 id,
                 status,
                 beam,
                 cabins,
                 displacement,
                 draught,
                 fuel_tank,
                 length,
                 name,
                 water_tank,
                 wc,
                 builder_fk,
                 category_fk,
                 inserted_at,
                 updated_at
             FROM source_data
             RETURNING id, (SELECT nausys_id FROM source_data WHERE ycht_model.id = source_data.id) AS nausys_id
     )

INSERT INTO ycht_model_mapping (external_model_id, source, model_fk)
SELECT nausys_id, 'NAUSYS', id
FROM inserted_models;