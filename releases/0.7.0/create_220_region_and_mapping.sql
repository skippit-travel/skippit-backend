-- ====== --
-- Region --
-- ====== --

-- Create sequence for ID generation
CREATE SEQUENCE skp_region_seq INCREMENT BY 50;

-- Create the table
CREATE TABLE skp_region (
    id BIGINT NOT NULL DEFAULT nextval('skp_region_seq') PRIMARY KEY,
    status VARCHAR(255),
    name JSONB,
    country_fk BIGINT,
    inserted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT fk_country FOREIGN KEY (country_fk) REFERENCES skp_country(id)
);

-- Create indexes
CREATE INDEX skp_region_id_idx ON skp_region (id);
CREATE INDEX skp_region_country_fk_idx ON skp_region (country_fk);

-- ============== --
-- Region Mapping --
-- ============== --

-- Create the table
CREATE TABLE skp_region_mapping (
    region_fk BIGINT NOT NULL,
    external_region_id BIGINT NOT NULL,
    source VARCHAR(255) NOT NULL,
    PRIMARY KEY (region_fk, external_region_id, source),
    CONSTRAINT fk_region FOREIGN KEY (region_fk) REFERENCES skp_region(id)
);

-- Create indexes
CREATE INDEX skp_region_mapping_idx ON skp_region_mapping (region_fk, external_region_id, source);