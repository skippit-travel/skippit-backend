-- Add columns to settings
ALTER TABLE skp_booking
    ADD COLUMN is_high_season BOOLEAN,
    ADD COLUMN full_refund_date TIMESTAMP(6),
    ADD COLUMN partial_refund_date TIMESTAMP(6);