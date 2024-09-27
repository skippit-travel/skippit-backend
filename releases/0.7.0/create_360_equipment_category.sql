-- Create sequence for EquipmentCategory
CREATE SEQUENCE ycht_equipment_category_seq INCREMENT BY 50;

-- Create table for EquipmentCategory
CREATE TABLE ycht_equipment_category (
    id BIGINT NOT NULL DEFAULT nextval('ycht_equipment_category_seq') PRIMARY KEY,
    name JSONB,
    status VARCHAR(255),
    inserted_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

-- Create index for EquipmentCategory
CREATE INDEX ycht_equipment_category_id_idx ON ycht_equipment_category(id);