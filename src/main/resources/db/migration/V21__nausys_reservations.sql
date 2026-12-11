CREATE SEQUENCE skp_external_reservation_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE skp_external_reservation (
    id bigint PRIMARY KEY,
    product_fk bigint NOT NULL REFERENCES skp_product (id) ON DELETE CASCADE,
    date_from timestamp(6) without time zone NOT NULL,
    date_to timestamp(6) without time zone NOT NULL
);

CREATE INDEX skp_external_reservation_product_fk_idx ON skp_external_reservation (product_fk);

CREATE TABLE skp_nausys_reservation (
    booking_id bigint PRIMARY KEY,
    inserted_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    status varchar(255),
    nausys_id bigint NOT NULL,
    uuid varchar(255) NOT NULL,
    reservation_status varchar(255) NOT NULL,
    option_till varchar(255)
);

ALTER TABLE skp_nausys_sync DROP CONSTRAINT skp_nausys_sync_type_check;
ALTER TABLE skp_nausys_sync ADD CONSTRAINT skp_nausys_sync_type_check CHECK (type IN ('COMMONS', 'YACHTS', 'RESERVATIONS'));
