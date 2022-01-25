-- Table: skp_newsletter
-- DROP TABLE IF EXISTS skp_newsletter;
CREATE TABLE IF NOT EXISTS skp_newsletter
(
    id bigint NOT NULL,
    inserted_at timestamp without time zone,
    status character varying(255) COLLATE pg_catalog."default",
    updated_at timestamp without time zone,
    email character varying(255) COLLATE pg_catalog."default",
    account_types jsonb,
    CONSTRAINT skp_newsletter_pkey PRIMARY KEY (id),
    CONSTRAINT skp_newsletter_unique_email UNIQUE (email)
);

-- Index: skp_newsletter_id_idx
-- DROP INDEX IF EXISTS skp_newsletter_id_idx;
CREATE INDEX IF NOT EXISTS skp_newsletter_id_idx
    ON skp_newsletter USING btree
        (id ASC NULLS LAST);

-- SEQUENCE: newsletter_id_seq
-- DROP SEQUENCE IF EXISTS newsletter_id_seq;
CREATE SEQUENCE IF NOT EXISTS newsletter_id_seq
    INCREMENT 1
    START 1
    MINVALUE 1
    MAXVALUE 9223372036854775807
    CACHE 1;