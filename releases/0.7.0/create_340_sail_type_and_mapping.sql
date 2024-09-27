-- Create sequence for SailType
CREATE SEQUENCE ycht_sail_type_seq INCREMENT BY 50;

-- Create table for SailType
CREATE TABLE ycht_sail_type (
    id BIGINT NOT NULL DEFAULT nextval('ycht_sail_type_seq') PRIMARY KEY,
    name JSONB,
    status VARCHAR(255),
    inserted_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

-- Create index for SailType
CREATE INDEX ycht_sail_type_id_idx ON ycht_sail_type(id);

-- Create table for SailTypeMapping
CREATE TABLE ycht_sail_type_mapping (
    sail_type_fk BIGINT NOT NULL,
    external_sail_type_id BIGINT NOT NULL,
    source VARCHAR(255) NOT NULL,
    PRIMARY KEY (sail_type_fk, external_sail_type_id, source),
    CONSTRAINT fk_sail_type FOREIGN KEY (sail_type_fk) REFERENCES ycht_sail_type(id)
);

-- Create index for SailTypeMapping
CREATE INDEX ycht_sail_type_mapping_idx ON ycht_sail_type_mapping(sail_type_fk, external_sail_type_id, source);