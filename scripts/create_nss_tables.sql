-- ---------------
-- skp_nausys_sync
-- ---------------

create sequence skp_nausys_sync_seq increment by 50;

create table skp_nausys_sync
(
    id          bigint not null primary key,
    inserted_at timestamp(6),
    status      varchar(255),
    updated_at  timestamp(6)
);

create index skp_nausys_sync_id_idx on skp_nausys_sync (id);

-- -----------
-- nss_country
-- -----------
create table nss_country
(
    nausys_id   bigint not null primary key,
    inserted_at timestamp(6),
    status      varchar(255),
    updated_at  timestamp(6),
    code        varchar(255),
    code2       varchar(255),
    name        jsonb
);

create index country_nausys_id_idx on nss_country (nausys_id);

-- ----------
-- nss_region
-- ----------
create table nss_region
(
    nausys_id   bigint not null primary key,
    inserted_at timestamp(6),
    status      varchar(255),
    updated_at  timestamp(6),
    name        jsonb,
    country_fk  bigint,
    constraint fk_nss_country foreign key (country_fk) references nss_country(nausys_id)
);

create index region_nausys_id_idx on nss_region (nausys_id);
create index region_country_fk_idx on nss_region (country_fk);

-- ------------
-- nss_location
-- ------------
create table nss_location
(
    nausys_id   bigint not null primary key,
    inserted_at timestamp(6),
    status      varchar(255),
    updated_at  timestamp(6),
    latitude    real,
    longitude   real,
    name        jsonb,
    region_fk   bigint,
    constraint fk_nss_region foreign key (region_fk) references nss_region(nausys_id)
);

create index location_nausys_id_idx on nss_location (nausys_id);
create index location_region_fk_idx on nss_location (region_fk);

-- -------------------
-- nss_charter_company
-- -------------------
create table nss_charter_company
(
    nausys_id    bigint not null primary key,
    inserted_at  timestamp(6),
    status       varchar(255),
    updated_at   timestamp(6),
    address      varchar(255),
    city         varchar(255),
    company_name varchar(255),
    email        varchar(255),
    fax          varchar(255),
    mobile       varchar(255),
    name         varchar(255),
    pac          boolean,
    phone        varchar(255),
    vatcode      varchar(255),
    web          varchar(255),
    zip          varchar(255),
    country_fk   bigint,
    constraint fk_nss_country foreign key (country_fk) references nss_country(nausys_id)
);

create index charter_company_nausys_id_idx on nss_charter_company (nausys_id);
create index charter_company_country_fk_idx on nss_charter_company (country_fk);

-- ----------------
-- nss_charter_base
-- ----------------
create table nss_charter_base
(
    nausys_id       bigint not null primary key,
    inserted_at     timestamp(6),
    status          varchar(255),
    updated_at      timestamp(6),
    base_manager_id bigint,
    check_in_time   timestamp(6),
    check_out_time  timestamp(6),
    disabled        boolean,
    domain_id       bigint,
    latitude        real,
    longitude       real,
    secondary_base  boolean,
    company_fk      bigint,
    location_fk     bigint,
    constraint fk_nss_charter_company foreign key (company_fk) references nss_charter_company(nausys_id),
    constraint fk_nss_location foreign key (location_fk) references nss_location(nausys_id)
);

create index charter_base_nausys_id_idx on nss_charter_base (nausys_id);
create index charter_base_company_fk_idx on nss_charter_base (location_fk, company_fk);

-- -----------------
-- nss_price_measure
-- -----------------
create table nss_price_measure
(
    nausys_id   bigint not null primary key,
    inserted_at timestamp(6),
    status      varchar(255),
    updated_at  timestamp(6),
    name        jsonb
);

create index price_measure_nausys_id_idx on nss_price_measure (nausys_id);

-- ------------------
-- nss_yacht_category
-- ------------------
create table nss_yacht_category
(
    nausys_id   bigint not null primary key,
    inserted_at timestamp(6),
    status      varchar(255),
    updated_at  timestamp(6),
    name        jsonb
);

create index yacht_category_nausys_id_idx on nss_yacht_category (nausys_id);

-- -----------------
-- nss_yacht_builder
-- -----------------
create table nss_yacht_builder
(
    nausys_id   bigint not null primary key,
    inserted_at timestamp(6),
    status      varchar(255),
    updated_at  timestamp(6),
    name        varchar(255)
);

create index yacht_builder_nausys_id_idx on nss_yacht_builder (nausys_id);

-- ---------------
-- nss_yacht_model
-- ---------------
create table nss_yacht_model
(
    nausys_id    bigint not null primary key,
    inserted_at  timestamp(6),
    status       varchar(255),
    updated_at   timestamp(6),
    beam         real,
    cabins       integer,
    displacement integer,
    draught      real,
    fuel_tank    integer,
    length       real,
    name         varchar(255),
    water_tank   integer,
    wc           integer,
    builder_fk   bigint,
    category_fk  bigint,
    constraint fk_nss_yacht_builder foreign key (builder_fk) references nss_yacht_builder(nausys_id),
    constraint fk_nss_yacht_category foreign key (category_fk) references nss_yacht_category(nausys_id)
);

create index yacht_model_nausys_id_idx on nss_yacht_model (nausys_id);

-- -------------
-- nss_sail_type
-- -------------
create table nss_sail_type
(
    nausys_id   bigint not null primary key,
    inserted_at timestamp(6),
    status      varchar(255),
    updated_at  timestamp(6),
    name        jsonb
);

create index sail_type_nausys_id_idx on nss_sail_type (nausys_id);

-- -----------------
-- nss_steering_type
-- -----------------
create table nss_steering_type
(
    nausys_id   bigint not null primary key,
    inserted_at timestamp(6),
    status      varchar(255),
    updated_at  timestamp(6),
    name        jsonb
);

create index steering_type_nausys_id_idx on nss_steering_type (nausys_id);

-- -----------------
-- nss_extra_service
-- -----------------
create table nss_extra_service
(
    nausys_id bigint not null primary key,
    name      jsonb
);

create index extra_service_nausys_id_idx on nss_extra_service (nausys_id);

-- ----------------------
-- nss_equipment_category
-- ----------------------
create table nss_equipment_category
(
    nausys_id   bigint not null primary key,
    inserted_at timestamp(6),
    status      varchar(255),
    updated_at  timestamp(6),
    name        jsonb
);

create index equipment_category_nausysid_idx on nss_equipment_category (nausys_id);

-- -------------
-- nss_equipment
-- -------------
create table nss_equipment
(
    nausys_id             bigint not null primary key,
    inserted_at           timestamp(6),
    status                varchar(255),
    updated_at            timestamp(6),
    name                  jsonb,
    equipment_category_fk bigint,
    constraint fk_nss_equipment_category foreign key (equipment_category_fk) references nss_equipment_category(nausys_id)
);

create index equipment_nausysid_idx on nss_equipment (nausys_id);

-- ----------
-- nss_season
-- ----------
create table nss_season
(
    nausys_id      bigint not null primary key,
    inserted_at    timestamp(6),
    status         varchar(255),
    updated_at     timestamp(6),
    default_season boolean,
    date_from      timestamp(6),
    season         varchar(255),
    date_to        timestamp(6),
    company_fk     bigint,
    constraint fk_nss_charter_company foreign key (company_fk) references nss_charter_company(nausys_id)
);

create index season_nausys_id_idx on nss_season (nausys_id);
create index season_company_fk_idx on nss_season (company_fk);

-- -------------------------
-- nss_season_location_assoc
-- -------------------------
create table nss_season_location_assoc
(
    location_fk bigint not null,
    season_fk   bigint not null,
    primary key (location_fk, season_fk),
    constraint fk_nss_location foreign key (location_fk) references nss_location(nausys_id),
    constraint fk_nss_season foreign key (season_fk) references nss_season(nausys_id)
);

create index season_location_assoc_idx on nss_season_location_assoc (season_fk, location_fk);
create index season_location_assoc_season_fk_idx on nss_season_location_assoc (season_fk);
create index season_location_assoc_location_fk_idx on nss_season_location_assoc (location_fk);

-- ---------
-- nss_yacht
-- ---------
create table nss_yacht
(
    nausys_id        bigint not null primary key,
    inserted_at      timestamp(6),
    status           varchar(255),
    updated_at       timestamp(6),
    berths           integer,
    cabins           integer,
    check_in_periods jsonb,
    draught          real,
    engine_power     real,
    fuel_tank        integer,
    genoa_type_id    bigint,
    images           jsonb,
    main_image       varchar(255),
    max_persons      integer,
    name             varchar(255),
    water_tank       integer,
    wc               integer,
    base_fk          bigint,
    company_fk       bigint,
    location_fk      bigint,
    model_fk         bigint,
    sail_type_fk     bigint,
    steering_type_fk bigint,
    constraint fk_nss_yacht_base foreign key (base_fk) references nss_charter_base(nausys_id),
    constraint fk_nss_yacht_company foreign key (company_fk) references nss_charter_company(nausys_id),
    constraint fk_nss_yacht_location foreign key (location_fk) references nss_location(nausys_id),
    constraint fk_nss_yacht_model foreign key (model_fk) references nss_yacht_model(nausys_id),
    constraint fk_nss_yacht_sail_type foreign key (sail_type_fk) references nss_sail_type(nausys_id),
    constraint fk_nss_yacht_steering_type foreign key (steering_type_fk) references nss_steering_type(nausys_id)
);

create index yacht_nausys_id_idx on nss_yacht (nausys_id);
create index yacht_company_fk_idx on nss_yacht (company_fk);
create index yacht_base_fk_idx on nss_yacht (base_fk);
create index yacht_sail_type_fk_idx on nss_yacht (sail_type_fk);
create index yacht_steering_type_fk_idx on nss_yacht (steering_type_fk);
create index yacht_location_fk_idx on nss_yacht (location_fk);
create index yacht_model_fk_idx on nss_yacht (model_fk);

-- -------------------------
-- nss_yacht_equipment_assoc
-- -------------------------
create table nss_yacht_equipment_assoc
(
    nausys_id    bigint not null primary key,
    quantity     integer,
    equipment_fk bigint,
    yacht_fk     bigint,
    constraint fk_nss_equipment foreign key (equipment_fk) references nss_equipment(nausys_id),
    constraint fk_nss_yacht foreign key (yacht_fk) references nss_yacht(nausys_id)
);

create index yacht_equipment_assoc_nausys_id_idx on nss_yacht_equipment_assoc (nausys_id);
create index yacht_equipment_assoc_yacht_fk_idx on nss_yacht_equipment_assoc (yacht_fk);
create index yacht_equipment_assoc_equipment_fk_idx on nss_yacht_equipment_assoc (equipment_fk);

-- ----------------
-- nss_yacht_season
-- ----------------
create table nss_yacht_season
(
    charter_base_fk bigint not null,
    location_fk     bigint not null,
    season_fk       bigint not null,
    yacht_fk        bigint not null,
    primary key (charter_base_fk, location_fk, season_fk, yacht_fk),
    constraint fk_nss_charter_base foreign key (charter_base_fk) references nss_charter_base(nausys_id),
    constraint fk_nss_location foreign key (location_fk) references nss_location(nausys_id),
    constraint fk_nss_season foreign key (season_fk) references nss_season(nausys_id),
    constraint fk_nss_yacht foreign key (yacht_fk) references nss_yacht(nausys_id)
);

create index yacht_season_idx on nss_yacht_season (yacht_fk, season_fk, charter_base_fk, location_fk);
create index yacht_season_yacht_fk_idx on nss_yacht_season (yacht_fk);
create index yacht_season_season_fk_idx on nss_yacht_season (season_fk);
create index yacht_season_charter_base_fk_idx on nss_yacht_season (charter_base_fk);
create index yacht_season_location_fk_idx on nss_yacht_season (location_fk);

-- -----------------------
-- nss_yacht_price
-- -----------------------
create table nss_yacht_price
(
    nausys_id       bigint not null primary key,
    currency        varchar(255),
    date_from       timestamp(6),
    date_to         timestamp(6),
    location_ids    jsonb,
    price           real,
    type            varchar(255),
    charter_base_fk bigint,
    location_fk     bigint,
    season_fk       bigint,
    yacht_fk        bigint,
    constraint fk_nss_yacht_season foreign key (charter_base_fk, location_fk, season_fk, yacht_fk) references nss_yacht_season
);

create index yacht_price_nausys_id_idx on nss_yacht_price (nausys_id);
create index yacht_price_yacht_season_idx on nss_yacht_price (yacht_fk, season_fk, charter_base_fk, location_fk);

-- -----------------------
-- nss_yacht_service_price
-- -----------------------
create table nss_yacht_service_price
(
    nausys_id                   bigint not null primary key,
    amount                      varchar(255),
    amount_is_percentage        boolean,
    calculation_type            varchar(255),
    currency                    varchar(255),
    description                 jsonb,
    max_duration                integer,
    min_duration                integer,
    minimum_price               varchar(255),
    obligatory                  boolean,
    on_request_only             boolean,
    percentage_calculation_type varchar(255),
    valid_for_bases             jsonb,
    valied_max_pax              varchar(255),
    valied_min_pax              varchar(255),
    valied_period_from          timestamp(6),
    valied_period_to            timestamp(6),
    price_measure_fk            bigint,
    service_fk                  bigint,
    charter_base_fk             bigint,
    location_fk                 bigint,
    season_fk                   bigint,
    yacht_fk                    bigint,
    constraint fk_nss_price_measure foreign key (price_measure_fk) references nss_price_measure(nausys_id),
    constraint fk_nss_extra_service foreign key (service_fk) references nss_extra_service(nausys_id),
    constraint fk_nss_yacht_season foreign key (charter_base_fk, location_fk, season_fk, yacht_fk) references nss_yacht_season
);

create index yacht_service_price_nausys_id_idx on nss_yacht_service_price (nausys_id);
create index yacht_service_price_service_fk_idx on nss_yacht_service_price (service_fk);
create index yacht_service_price_price_measure_fk_idx on nss_yacht_service_price (price_measure_fk);
create index yacht_service_price_yacht_season_idx on nss_yacht_service_price (yacht_fk, season_fk, charter_base_fk, location_fk);

-- ------------------------------------
-- nss_yacht_additional_equipment_price
-- ------------------------------------
create table nss_yacht_additional_equipment_price
(
    nausys_id                   bigint not null primary key,
    inserted_at                 timestamp(6),
    status                      varchar(255),
    updated_at                  timestamp(6),
    amount                      varchar(255),
    amount_is_percentage        boolean,
    calculation_type            varchar(255),
    comment                     jsonb,
    condition                   jsonb,
    currency                    varchar(255),
    max_duration                integer,
    min_duration                integer,
    minimum_price               varchar(255),
    percentage_calculation_type varchar(255),
    quantity                    integer,
    valid_for_bases             jsonb,
    equipment_fk                bigint,
    price_measure_fk            bigint,
    charter_base_fk             bigint,
    location_fk                 bigint,
    season_fk                   bigint,
    yacht_fk                    bigint,
    constraint fk_nss_equipment foreign key (equipment_fk) references nss_equipment(nausys_id),
    constraint fk_nss_price_measure foreign key (price_measure_fk) references nss_price_measure(nausys_id),
    constraint fk_nss_yacht_season foreign key (charter_base_fk, location_fk, season_fk, yacht_fk) references nss_yacht_season
);

create index yacht_additional_equipment_price_nausys_id_idx on nss_yacht_additional_equipment_price (nausys_id);
create index yacht_additional_equipment_price_equipment_fk_idx on nss_yacht_additional_equipment_price (equipment_fk);
create index yacht_additional_equipment_price_price_measure_fk_idx on nss_yacht_additional_equipment_price (price_measure_fk);
create index yacht_additional_equipment_price_yacht_season_idx on nss_yacht_additional_equipment_price (yacht_fk, season_fk, charter_base_fk, location_fk);
