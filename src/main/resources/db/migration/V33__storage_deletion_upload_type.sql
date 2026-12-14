ALTER TABLE skp_storage_deletion ADD COLUMN upload_type varchar(255);

CREATE OR REPLACE FUNCTION queue_storage_deletion() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    INSERT INTO skp_storage_deletion (filename, content_type, upload_type)
    VALUES (OLD.filename, OLD.content_type, OLD.upload_type)
    ON CONFLICT (filename) DO NOTHING;
    RETURN OLD;
END;
$$;
