create table skp_company_details
(
    id          bigint not null primary key,
    inserted_at timestamp(6),
    status      varchar(255),
    updated_at  timestamp(6),
    address     varchar(255),
    name        varchar(255),
    vat         varchar(255),
    user_fk     bigint constraint fk1rj8wjdj7y5wnui2d8wrdd3v9 references skp_user
);

create index company_details_id_idx
    on skp_company_details (id);
