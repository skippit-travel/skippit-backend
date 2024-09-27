-- ======== --
-- Location --
-- ======== --

-- Create sequence for ID generation
CREATE SEQUENCE skp_location_seq INCREMENT BY 50;

-- Create the table
CREATE TABLE skp_location (
    id BIGINT NOT NULL DEFAULT nextval('skp_location_seq') PRIMARY KEY,
    status VARCHAR(255),
    name JSONB,
    latitude FLOAT,
    longitude FLOAT,
    region_fk BIGINT,
    inserted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT fk_region FOREIGN KEY (region_fk) REFERENCES skp_region(id)
);

-- Create indexes
CREATE INDEX skp_location_id_idx ON skp_location (id);
CREATE INDEX skp_location_region_fk_idx ON skp_location (region_fk);

-- ================ --
-- Location Mapping --
-- ================ --

-- Create the table
CREATE TABLE skp_location_mapping (
    location_fk BIGINT NOT NULL,
    external_location_id BIGINT NOT NULL,
    source VARCHAR(255) NOT NULL,
    PRIMARY KEY (location_fk, external_location_id, source),
    CONSTRAINT fk_location FOREIGN KEY (location_fk) REFERENCES skp_location(id)
);

-- Create indexes
CREATE INDEX skp_location_mapping_idx ON skp_location_mapping (location_fk, external_location_id, source);