-- TRUNCATE external availability
DELETE FROM skp_availability_date
USING skp_availability, skp_product
WHERE skp_availability_date.availability_fk = skp_availability.id
  AND skp_product.id = skp_availability.product_fk
  AND skp_availability.product_fk IS NOT NULL
  AND skp_product.external_source IS NOT NULL;

DELETE FROM skp_availability
USING skp_product
WHERE skp_product.id = skp_availability.product_fk
  AND skp_availability.product_fk IS NOT NULL
  AND skp_product.external_source IS NOT NULL;

DELETE FROM skp_yacht_equipment_assoc
USING skp_product
WHERE skp_product.id = skp_yacht_equipment_assoc.yacht_fk
  AND skp_product.external_source IS NOT NULL;

-- TRUNCATE external yachts
DELETE FROM skp_yacht
USING skp_product
WHERE skp_yacht.id = skp_product.id
  AND skp_product.discriminator = 'YACHT'
  AND skp_product.external_source IS NOT NULL;

DELETE FROM skp_product
WHERE discriminator = 'YACHT'
  AND external_source IS NOT NULL;