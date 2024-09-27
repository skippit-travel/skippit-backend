-- Column nausys_id to be deleted in migrate_265_equipment.sql after migration is done
ALTER TABLE ycht_equipment_category ADD COLUMN nausys_id BIGINT;

INSERT INTO ycht_equipment_category(id, status, name, inserted_at, updated_at, nausys_id)
SELECT nextval('ycht_equipment_category_seq') AS id,
       'ACTIVE' AS status,
       name AS name,
       now() AS inserted_at,
       now() AS updated_at,
       nausys_id
FROM nss_equipment_category;