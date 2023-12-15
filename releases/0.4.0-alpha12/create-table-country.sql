create table skp_country
(
    id          bigint not null primary key,
    inserted_at timestamp(6),
    status      varchar(255),
    updated_at  timestamp(6),
    iso         varchar(255),
    name        varchar(255)
);

create index country_id_idx on skp_country (id);
