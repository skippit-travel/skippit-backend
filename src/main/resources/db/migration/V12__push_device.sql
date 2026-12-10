CREATE TABLE skp_push_device (
    token varchar(255) PRIMARY KEY,
    user_fk bigint NOT NULL REFERENCES skp_user (id) ON DELETE CASCADE
);

CREATE INDEX skp_push_device_user_fk_idx ON skp_push_device (user_fk);
