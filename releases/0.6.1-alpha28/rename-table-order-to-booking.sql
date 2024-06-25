-- Rename booking table to booking
ALTER TABLE skp_order
RENAME TO skp_booking;

ALTER TABLE skp_booking
    RENAME CONSTRAINT skp_order_pkey
        TO skp_booking_pkey;

ALTER TABLE skp_booking
    RENAME CONSTRAINT fk_order_conversation
        TO fk_booking_conversation;

ALTER SEQUENCE skp_order_seq RENAME TO skp_booking_seq;
ALTER INDEX IF EXISTS skp_order_pkey RENAME TO skp_booking_pkey;
ALTER INDEX order_id_idx RENAME TO booking_id_idx;
ALTER INDEX order_crew_fk_idx RENAME TO booking_crew_fk_idx;
ALTER INDEX order_user_fk_idx RENAME TO booking_user_fk_idx;


-- Add column product
ALTER TABLE skp_booking
ADD COLUMN product VARCHAR(255);

UPDATE skp_booking
SET product = 'SKIPPER'
WHERE product IS NULL;