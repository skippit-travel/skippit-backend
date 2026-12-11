-- production's tables were made by hand before Flyway, without these checks, so V15 and V24 have nothing to replace and fail
DO $$
BEGIN
    IF to_regclass('skp_email_template') IS NOT NULL
        AND NOT EXISTS (SELECT FROM pg_constraint WHERE conrelid = to_regclass('skp_email_template') AND conname = 'skp_email_template_event_check') THEN
        ALTER TABLE skp_email_template ADD CONSTRAINT skp_email_template_event_check CHECK (true);
    END IF;
    IF to_regclass('skp_nausys_sync') IS NOT NULL
        AND NOT EXISTS (SELECT FROM pg_constraint WHERE conrelid = to_regclass('skp_nausys_sync') AND conname = 'skp_nausys_sync_type_check') THEN
        ALTER TABLE skp_nausys_sync ADD CONSTRAINT skp_nausys_sync_type_check CHECK (true);
    END IF;
END
$$;
