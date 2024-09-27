-- Create sequence for auto-incrementing primary key
CREATE SEQUENCE skp_product_seq INCREMENT BY 50;

-- Create table with auto-incrementing primary key
CREATE TABLE skp_product (
    discriminator VARCHAR(255),
    id BIGINT NOT NULL DEFAULT nextval('skp_product_seq') PRIMARY KEY,
    status VARCHAR(255),
    external_source_id VARCHAR(255),
    external_source VARCHAR(255),
    inserted_at TIMESTAMP,
    updated_at TIMESTAMP,
    user_fk BIGINT,
    CONSTRAINT fk_user FOREIGN KEY (user_fk) REFERENCES skp_user(id)
);

-- Create index
CREATE INDEX skp_product_id_idx ON skp_product(id);