ALTER TABLE skp_quote
    ADD COLUMN skipper_fk bigint REFERENCES skp_crew (id) ON DELETE CASCADE,
    ADD COLUMN skipper_amount integer,
    ADD COLUMN skipper_commission integer,
    ADD COLUMN skipper_vat integer,
    ADD COLUMN skipper_total integer,
    ADD CONSTRAINT skp_quote_skipper_offer_check CHECK (
        (skipper_fk IS NULL AND skipper_amount IS NULL AND skipper_commission IS NULL AND skipper_vat IS NULL AND skipper_total IS NULL)
        OR (skipper_fk IS NOT NULL AND skipper_amount IS NOT NULL AND skipper_commission IS NOT NULL AND skipper_vat IS NOT NULL AND skipper_total IS NOT NULL)
    );
