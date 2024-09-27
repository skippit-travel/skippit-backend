-- skp_crew
ALTER TABLE skp_crew ALTER COLUMN id DROP DEFAULT;
ALTER TABLE skp_crew ADD COLUMN discriminator VARCHAR(255) DEFAULT 'SKIPPER';

DROP SEQUENCE IF EXISTS skp_crew_seq;

-- skp_availability
ALTER TABLE skp_availability ADD COLUMN product_fk BIGINT;
ALTER TABLE skp_availability ADD CONSTRAINT fk_product FOREIGN KEY (product_fk) REFERENCES skp_product(id);

CREATE INDEX availability_product_fk_idx ON skp_availability(product_fk);

-- skp_booking
ALTER TABLE skp_booking ADD COLUMN product_fk BIGINT;
ALTER TABLE skp_booking ADD CONSTRAINT fk_product FOREIGN KEY (product_fk) REFERENCES skp_product(id);

CREATE INDEX booking_product_fk_idx ON skp_booking(product_fk);