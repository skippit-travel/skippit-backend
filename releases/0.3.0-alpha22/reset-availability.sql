DROP TABLE IF EXISTS skp_availability_item;
DROP TABLE IF EXISTS skp_availability;
DROP TABLE IF EXISTS skp_availability_config;

DROP SEQUENCE IF EXISTS skp_availability_config_seq;
DROP SEQUENCE IF EXISTS skp_availability_seq;
DROP SEQUENCE IF EXISTS skp_availability_item_seq;

-- ----------------
-- skp_availability
-- ----------------
create table skp_availability
(
    id               bigint not null primary key,
    inserted_at      timestamp(6),
    status           varchar(255),
    updated_at       timestamp(6),
    max_days         integer,
    min_days         integer,
    require_approval boolean,
    account_fk       bigint constraint fkawf34xbvxa3mrjusoa3iibdum references skp_account
);

create sequence skp_availability_seq
    increment by 50;

create index availability_id_idx
    on skp_availability (id);

create index availability_account_fk_idx
    on skp_availability (account_fk);

-- -----------------------
-- skp_availability_period
-- -----------------------
create table skp_availability_period
(
    id              bigint not null primary key,
    inserted_at     timestamp(6),
    status          varchar(255),
    updated_at      timestamp(6),
    amount          bigint,
    availability_fk bigint constraint fk3h7d51v4uev83jwsi9d8p7b4c references skp_availability
);

create sequence skp_availability_period_seq
    increment by 50;

create index availability_period_id_idx
    on skp_availability_period (id);

create index availability_period_availability_fk_idx
    on skp_availability_period (availability_fk);

-- ---------------------
-- skp_availability_date
-- ---------------------
create table skp_availability_date
(
    id                     bigint not null primary key,
    date                   timestamp(6),
    availability_period_fk bigint constraint fkqdh5equ2p2xytktmkdjo4uxlw references skp_availability_period
);

create sequence skp_availability_date_seq
    increment by 50;

create index availability_date_idx
    on skp_availability_date (id);

create index availability_date_availability_period_fk_idx
    on skp_availability_date (availability_period_fk);
