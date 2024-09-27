-- Create sequence for YachtBuilder
CREATE SEQUENCE ycht_builder_seq INCREMENT BY 50;

-- Create table for YachtBuilder
CREATE TABLE ycht_builder (
    id BIGINT NOT NULL DEFAULT nextval('ycht_builder_seq') PRIMARY KEY,
    name VARCHAR(255),
    status VARCHAR(255),
    inserted_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

-- Create index for YachtBuilder
CREATE INDEX ycht_builder_id_idx ON ycht_builder(id);

-- Create table for YachtBuilderMapping
CREATE TABLE ycht_builder_mapping (
    builder_fk BIGINT NOT NULL,
    external_builder_id BIGINT NOT NULL,
    source VARCHAR(255) NOT NULL,
    PRIMARY KEY (builder_fk, external_builder_id, source),
    CONSTRAINT fk_yacht_builder FOREIGN KEY (builder_fk) REFERENCES ycht_builder(id)
);

-- Create index for YachtBuilderMapping
CREATE INDEX ycht_builder_mapping_idx ON ycht_builder_mapping(builder_fk, external_builder_id, source);