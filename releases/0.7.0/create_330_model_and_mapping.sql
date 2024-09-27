-- Create sequence for YachtModel
CREATE SEQUENCE ycht_model_seq INCREMENT BY 50;

-- Create table for YachtModel
CREATE TABLE ycht_model (
    id BIGINT NOT NULL DEFAULT nextval('ycht_model_seq') PRIMARY KEY,
    name VARCHAR(255),
    beam FLOAT,
    length FLOAT,
    draught FLOAT,
    fuel_tank INTEGER,
    water_tank INTEGER,
    wc INTEGER,
    cabins INTEGER,
    displacement INTEGER,
    category_fk BIGINT,
    builder_fk BIGINT,
    status VARCHAR(255),
    inserted_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_category FOREIGN KEY (category_fk) REFERENCES ycht_category(id),
    CONSTRAINT fk_builder FOREIGN KEY (builder_fk) REFERENCES ycht_builder(id)
);

-- Create index for YachtModel
CREATE INDEX ycht_model_idx ON ycht_model(id);

-- Create table for YachtModelMapping
CREATE TABLE ycht_model_mapping (
    model_fk BIGINT NOT NULL,
    external_model_id BIGINT NOT NULL,
    source VARCHAR(255) NOT NULL,
    PRIMARY KEY (model_fk, external_model_id, source),
    CONSTRAINT fk_yacht_model FOREIGN KEY (model_fk) REFERENCES ycht_model(id)
);

-- Create index for YachtModelMapping
CREATE INDEX ycht_model_mapping_idx ON ycht_model_mapping(model_fk, external_model_id, source);