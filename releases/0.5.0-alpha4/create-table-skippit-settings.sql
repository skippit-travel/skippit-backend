CREATE TABLE skp_settings
(
    id              bigint not null primary key,
    inserted_at     timestamp(6),
    status          varchar(255),
    updated_at      timestamp(6),
    commission      integer,
    commission_type smallint,
    vat             integer
);

CREATE INDEX skp_settings_id_idx ON skp_settings (id);
CREATE SEQUENCE skp_settings_seq INCREMENT BY 50;
