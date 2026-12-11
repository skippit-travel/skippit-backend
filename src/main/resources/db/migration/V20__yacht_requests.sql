ALTER TABLE skp_booking ADD COLUMN message text;

CREATE TABLE nss_charter_company (
    nausys_id bigint PRIMARY KEY,
    inserted_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    status varchar(255),
    name varchar(255),
    phone varchar(255),
    email varchar(255)
);
