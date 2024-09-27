-- Create sequence for Equipment
CREATE SEQUENCE ycht_equipment_seq INCREMENT BY 50;

-- Create table for Equipment
CREATE TABLE ycht_equipment (
    id BIGINT NOT NULL DEFAULT nextval('ycht_steering_type_seq') PRIMARY KEY,
    name JSONB,
    status VARCHAR(255),
    inserted_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    equipment_category_fk BIGINT,
    CONSTRAINT fk_equipment_category FOREIGN KEY (equipment_category_fk) REFERENCES ycht_equipment_category(id)
);

-- Create index for Equipment
CREATE INDEX ycht_equipment_id_idx ON ycht_equipment(id);

-- Create table for EquipmentMapping
CREATE TABLE ycht_equipment_mapping (
    equipment_fk BIGINT NOT NULL,
    external_equipment_id BIGINT NOT NULL,
    source VARCHAR(255) NOT NULL,
    PRIMARY KEY (equipment_fk, external_equipment_id, source),
    CONSTRAINT fk_ycht_equipment FOREIGN KEY (equipment_fk) REFERENCES ycht_equipment(id)
);

-- Create index for SteeringTypeMapping
CREATE INDEX ycht_equipment_mapping_idx ON ycht_equipment_mapping(equipment_fk, external_equipment_id, source);