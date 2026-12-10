ALTER TABLE skp_user ADD COLUMN confirmed_email character varying(255);

UPDATE skp_user SET confirmed_email = lower(email) WHERE email IS NOT NULL AND confirmation_token IS NULL;
