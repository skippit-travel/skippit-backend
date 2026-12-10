ALTER TABLE skp_user
    ADD COLUMN apple_id varchar(255),
    ADD COLUMN apple_email varchar(255),
    ADD CONSTRAINT skp_user_apple_id_key UNIQUE (apple_id);
