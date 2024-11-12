ALTER TABLE skp_country DROP COLUMN name;
ALTER TABLE skp_country ADD COLUMN name jsonb;
ALTER INDEX country_id_idx RENAME TO skp_country_id_idx;

-- Create sequence for ID generation
CREATE SEQUENCE skp_country_seq INCREMENT BY 50;
ALTER SEQUENCE skp_country_seq RESTART WITH 50;

CREATE TABLE skp_country_mapping (
     country_fk BIGINT NOT NULL,
     external_country_id BIGINT NOT NULL,
     source VARCHAR(255) NOT NULL,
     PRIMARY KEY (country_fk, external_country_id, source),
     CONSTRAINT fk_country FOREIGN KEY (country_fk) REFERENCES skp_country(id)
);

CREATE INDEX skp_country_mapping_idx ON skp_country_mapping (country_fk, external_country_id, source);
