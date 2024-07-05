-- Add columns to settings
ALTER TABLE skp_settings
    ADD COLUMN high_season_date_from TIMESTAMP(6),
    ADD COLUMN high_season_date_to TIMESTAMP(6),
    ADD COLUMN high_season_full_refund_days integer,
    ADD COLUMN high_season_partial_refund_days integer,
    ADD COLUMN low_season_full_refund_days integer,
    ADD COLUMN low_season_partial_refund_days integer;