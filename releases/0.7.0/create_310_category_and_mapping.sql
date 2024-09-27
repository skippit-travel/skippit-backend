-- Create sequence for YachtCategory
CREATE SEQUENCE ycht_category_seq INCREMENT BY 50;

-- Create table for YachtCategory
CREATE TABLE ycht_category (
    id BIGINT NOT NULL DEFAULT nextval('ycht_category_seq') PRIMARY KEY,
    name JSONB,
    status VARCHAR(255),
    inserted_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

-- Create index for YachtCategory
CREATE INDEX ycht_category_id_idx ON ycht_category(id);

-- Create table for YachtCategoryMapping
CREATE TABLE ycht_category_mapping (
    category_fk BIGINT NOT NULL,
    external_category_id BIGINT NOT NULL,
    source VARCHAR(255) NOT NULL,
    PRIMARY KEY (category_fk, external_category_id, source),
    CONSTRAINT fk_yacht_category FOREIGN KEY (category_fk) REFERENCES ycht_category(id)
);

-- Create index for YachtCategoryMapping
CREATE INDEX ycht_category_mapping_idx ON ycht_category_mapping(category_fk, external_category_id, source);