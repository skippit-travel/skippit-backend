-- Add column skip_payment to table skp_settings
ALTER TABLE skp_settings ADD COLUMN skip_payment BOOLEAN;

-- Add column payment_status to table skp_order
ALTER TABLE skp_order
    ADD COLUMN payment_status VARCHAR(255),
    ADD COLUMN require_approval BOOLEAN;
