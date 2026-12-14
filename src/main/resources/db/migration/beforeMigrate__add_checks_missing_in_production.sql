-- Pre-Flyway tables may lack the checks that V15, V24 and V32 unconditionally replace.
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
    IF to_regclass('skp_file') IS NOT NULL
        AND NOT EXISTS (SELECT FROM pg_constraint WHERE conrelid = to_regclass('skp_file') AND conname = 'skp_file_upload_type_check') THEN
        ALTER TABLE skp_file ADD CONSTRAINT skp_file_upload_type_check CHECK (true);
    END IF;
END
$$;
