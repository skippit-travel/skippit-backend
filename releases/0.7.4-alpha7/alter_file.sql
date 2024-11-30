ALTER TABLE skp_file
    ADD COLUMN product_fk BIGINT,
    ADD CONSTRAINT fk_product FOREIGN KEY (product_fk) REFERENCES skp_product(id);

UPDATE skp_file
SET product_fk = crew_fk
WHERE product_fk IS NULL
AND crew_fk IS NOT NULL;

DROP INDEX IF EXISTS file_crew_fk_idx;
ALTER TABLE skp_file DROP COLUMN IF EXISTS crew_fk;
CREATE INDEX file_product_fk_idx ON skp_file USING btree (product_fk);