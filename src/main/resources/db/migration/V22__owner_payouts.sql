ALTER TABLE skp_settings ADD COLUMN payout_delay_days integer NOT NULL DEFAULT 1;

ALTER TABLE skp_booking
    ADD COLUMN payout_amount integer,
    ADD COLUMN payout_holder_name varchar(255),
    ADD COLUMN payout_iban varchar(255),
    ADD COLUMN payout_paid_at timestamp(6) without time zone;
