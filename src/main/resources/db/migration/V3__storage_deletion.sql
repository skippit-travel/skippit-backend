CREATE TABLE skp_storage_deletion (
    filename varchar(255) PRIMARY KEY,
    content_type varchar(255) NOT NULL,
    queued_at timestamp with time zone NOT NULL DEFAULT now()
);

CREATE FUNCTION queue_storage_deletion() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    INSERT INTO skp_storage_deletion (filename, content_type)
    VALUES (OLD.filename, OLD.content_type)
    ON CONFLICT (filename) DO NOTHING;
    RETURN OLD;
END;
$$;

CREATE TRIGGER skp_file_storage_deletion
AFTER DELETE ON skp_file
FOR EACH ROW EXECUTE FUNCTION queue_storage_deletion();
