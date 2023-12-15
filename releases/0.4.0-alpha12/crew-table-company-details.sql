DROP TABLE IF EXISTS skp_company_details;

CREATE TABLE skp_company_details
(
    id              bigint not null primary key,
    inserted_at     timestamp(6),
    status          varchar(255),
    updated_at      timestamp(6),
    address         varchar(255),
    address2        varchar(255),
    brand_name      varchar(255),
    city            varchar(255),
    director_name   varchar(255),
    email           varchar(255),
    phone_dial_code varchar(255),
    phone_raw_value varchar(255),
    phone_value     varchar(255),
    registered_name varchar(255),
    state           varchar(255),
    vat_code        varchar(255),
    vat_number      varchar(255),
    website         varchar(255),
    zip             varchar(255),
    country_fk      bigint constraint fk43apyffw2puem5te2jxnbbsxl references skp_country,
    logo_fk         bigint constraint fk5wh4m8a2paq1dho8iufpw1fec references skp_file,
    user_fk         bigint constraint fk1rj8wjdj7y5wnui2d8wrdd3v9 references skp_user
);

CREATE INDEX company_details_id_idx
    ON skp_company_details (id);

CREATE INDEX company_details_country_fk_idx
    ON skp_company_details (country_fk);

CREATE INDEX company_details_logo_fk_idx
    ON skp_company_details (logo_fk);

CREATE INDEX company_details_user_fk_idx
    ON skp_company_details (user_fk);

CREATE SEQUENCE skp_company_details_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER TABLE skp_crew ADD COLUMN company_fk bigint constraint fk3rkt2f8x0d94ovt6cdxog9a37 references skp_company_details(id);
