CREATE TABLE ycht_equipment_category_mapping (
    equipment_category_fk bigint NOT NULL REFERENCES ycht_equipment_category (id),
    external_equipment_category_id bigint NOT NULL,
    source varchar(255) NOT NULL CHECK (source IN ('MMK', 'NAUSYS')),
    PRIMARY KEY (equipment_category_fk, external_equipment_category_id, source)
);

-- Release 0.7.0 created ycht_equipment_category from nss_equipment_category without keeping the
-- Nausys id. Recover it through the equipment mapped to each category, then by the copied name.
INSERT INTO ycht_equipment_category_mapping (equipment_category_fk, external_equipment_category_id, source)
SELECT DISTINCT ON (nss.equipment_category_fk) equipment.equipment_category_fk, nss.equipment_category_fk, 'NAUSYS'
FROM ycht_equipment equipment
JOIN ycht_equipment_mapping mapping ON mapping.equipment_fk = equipment.id AND mapping.source = 'NAUSYS'
JOIN nss_equipment nss ON nss.nausys_id = mapping.external_equipment_id
WHERE equipment.equipment_category_fk IS NOT NULL AND nss.equipment_category_fk IS NOT NULL
ORDER BY nss.equipment_category_fk, equipment.equipment_category_fk;

INSERT INTO ycht_equipment_category_mapping (equipment_category_fk, external_equipment_category_id, source)
SELECT DISTINCT ON (nss.nausys_id) category.id, nss.nausys_id, 'NAUSYS'
FROM nss_equipment_category nss
JOIN ycht_equipment_category category ON category.name = nss.name
WHERE NOT EXISTS (SELECT 1 FROM ycht_equipment_category_mapping m WHERE m.external_equipment_category_id = nss.nausys_id)
  AND NOT EXISTS (SELECT 1 FROM ycht_equipment_category_mapping m WHERE m.equipment_category_fk = category.id)
ORDER BY nss.nausys_id, category.id;
