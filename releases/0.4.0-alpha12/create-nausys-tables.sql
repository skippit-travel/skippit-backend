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

create index country_nausys_id_idx
    on nss_country (nausys_id);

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
    country_fk  bigint constraint fkh4ybt9ui2w9wi6qaqolrvf87f references nss_country
);

create index region_nausys_id_idx
    on nss_region (nausys_id);

create index region_country_fk_idx
    on nss_region (country_fk);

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
    region_fk   bigint constraint fkecl55bmossqw7rmqm04heg0s0 references nss_region
);

create index location_nausys_id_idx
    on nss_location (nausys_id);

create index location_region_fk_idx
    on nss_location (region_fk);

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
    country_fk   bigint constraint fk4h37cipgm52ylh3w0gbabm8id references nss_country
);

create index charter_company_nausys_id_idx
    on nss_charter_company (nausys_id);

create index charter_company_country_fk_idx
    on nss_charter_company (country_fk);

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
    company_fk      bigint constraint fk2rycm2epf1re64vjk7cf2syvk references nss_charter_company,
    location_fk     bigint constraint fk4oedqt9c9w1bd4m0tglxur3pl references nss_location
);

create index charter_base_nausys_id_idx
    on nss_charter_base (nausys_id);

create index charter_base_company_fk_idx
    on nss_charter_base (location_fk, company_fk);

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

create index price_measure_nausys_id_idx
    on nss_price_measure (nausys_id);

-- ------------------
-- nss_yacht_category
-- ------------------
create table nss_yacht_category
(
    nausys_id   bigint not null primary key,
    inserted_at timestamp(6),
    status      varchar(255),
    updated_at  timestamp(6),
    name        varchar(255)
);

create index yacht_category_nausys_id_idx
    on nss_yacht_category (nausys_id);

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

create index yacht_builder_nausys_id_idx
    on nss_yacht_builder (nausys_id);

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
    builder_fk   bigint constraint fkty3us62tn8lufqx44ky97hug references nss_yacht_builder,
    category_fk  bigint constraint fkoeodqjq9ryxc4lgr3bdnb2rk8 references nss_yacht_category
);

create index yacht_model_nausys_id_idx
    on nss_yacht_model (nausys_id);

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

create index sail_type_nausys_id_idx
    on nss_sail_type (nausys_id);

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

create index steering_type_nausys_id_idx
    on nss_steering_type (nausys_id);

-- -----------------
-- nss_extra_service
-- -----------------
create table nss_extra_service
(
    nausys_id bigint not null primary key,
    name      jsonb
);

create index extra_service_nausys_id_idx
    on nss_extra_service (nausys_id);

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

create index equipment_category_nausysid_idx
    on nss_equipment_category (nausys_id);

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
    equipment_category_fk bigint constraint fk8em7uea2hqqhurjm1dopulh05 references nss_equipment_category
);

create index equipment_nausysid_idx
    on nss_equipment (nausys_id);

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
    company_fk     bigint constraint fk68edh1h3eulfm7hmjmj2udvdb references nss_charter_company
);

create index season_nausys_id_idx
    on nss_season (nausys_id);

create index season_company_fk_idx
    on nss_season (company_fk);

-- -------------------------
-- nss_season_location_assoc
-- -------------------------
create table nss_season_location_assoc
(
    location_fk bigint not null constraint fknqsan749sa5tfo4fxkf3ly5oe references nss_location,
    season_fk   bigint not null constraint fk9mw3xgkcldcsfn64ojds4w8u0 references nss_season,
    primary key (location_fk, season_fk)
);

create index season_location_assoc_idx
    on nss_season_location_assoc (season_fk, location_fk);

create index season_location_assoc_season_fk_idx
    on nss_season_location_assoc (season_fk);

create index season_location_assoc_location_fk_idx
    on nss_season_location_assoc (location_fk);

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
    base_fk          bigint constraint fkmbbqj0b9uoj5r3r66hbn903u5 references nss_charter_base,
    company_fk       bigint constraint fk4fpmerkyp96rxoahvqeaftcfu references nss_charter_company,
    location_fk      bigint constraint fkc8syrbso7j2knc7oncf0km9ry references nss_location,
    model_fk         bigint constraint fkdtwuclhptl3xmbxpm7jcdq5ef references nss_yacht_model,
    sail_type_fk     bigint constraint fk2j8c4x10f1817fldet00o60c0 references nss_sail_type,
    steering_type_fk bigint constraint fkf4ibv446h4wnxr8i4r39gl0kg references nss_steering_type
);

create index yacht_nausys_id_idx
    on nss_yacht (nausys_id);

create index yacht_company_fk_idx
    on nss_yacht (company_fk);

create index yacht_base_fk_idx
    on nss_yacht (base_fk);

create index yacht_sail_type_fk_idx
    on nss_yacht (sail_type_fk);

create index yacht_steering_type_fk_idx
    on nss_yacht (steering_type_fk);

create index yacht_location_fk_idx
    on nss_yacht (location_fk);

create index yacht_model_fk_idx
    on nss_yacht (model_fk);

-- -------------------------
-- nss_yacht_equipment_assoc
-- -------------------------
create table nss_yacht_equipment_assoc
(
    nausys_id    bigint not null primary key,
    quantity     integer,
    equipment_fk bigint constraint fkaeofmqj03vosy5x0gcqxj2bnh references nss_equipment,
    yacht_fk     bigint constraint fk87mqgv75w3bfp0je2dyywou52 references nss_yacht
);

create index yacht_equipment_assoc_nausys_id_idx
    on nss_yacht_equipment_assoc (nausys_id);

create index yacht_equipment_assoc_yacht_fk_idx
    on nss_yacht_equipment_assoc (yacht_fk);

create index yacht_equipment_assoc_equipment_fk_idx
    on nss_yacht_equipment_assoc (equipment_fk);

-- ----------------
-- nss_yacht_season
-- ----------------
create table nss_yacht_season
(
    charter_base_fk bigint not null constraint fkn38tai7dwwcem7u34u5tga2rv references nss_charter_base,
    location_fk     bigint not null constraint fkgcieumfi9svek60i3svfyx5br references nss_location,
    season_fk       bigint not null constraint fk8nvqotlicb3t5nt9iy8mhjheg references nss_season,
    yacht_fk        bigint not null constraint fk8m4jhgxi565teaqve781u5fqp references nss_yacht,
    primary key (charter_base_fk, location_fk, season_fk, yacht_fk)
);

create index yacht_season_idx
    on nss_yacht_season (yacht_fk, season_fk, charter_base_fk, location_fk);

create index yacht_season_yacht_fk_idx
    on nss_yacht_season (yacht_fk);

create index yacht_season_season_fk_idx
    on nss_yacht_season (season_fk);

create index yacht_season_charter_base_fk_idx
    on nss_yacht_season (charter_base_fk);

create index yacht_season_location_fk_idx
    on nss_yacht_season (location_fk);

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
    constraint fk3jodkje3972aow8hrk7ynefsb foreign key (charter_base_fk, location_fk, season_fk, yacht_fk) references nss_yacht_season
);

create index yacht_price_yacht_season_idx
    on nss_yacht_price (yacht_fk, season_fk, charter_base_fk, location_fk);

create index yacht_price_nausys_id_idx
    on nss_yacht_price (nausys_id);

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
    description                 bytea,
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
    price_measure_fk            bigint constraint fkmqwm4sm8w5gscx8ask0s1o731 references nss_price_measure,
    service_fk                  bigint constraint fkgb3fs72jrquadc8g807k6kml references nss_extra_service,
    charter_base_fk             bigint,
    location_fk                 bigint,
    season_fk                   bigint,
    yacht_fk                    bigint,
    constraint fk2oivdllomonslv0rtlx85orye foreign key (charter_base_fk, location_fk, season_fk, yacht_fk) references nss_yacht_season
);

create index yacht_service_price_yacht_season_idx
    on nss_yacht_service_price (yacht_fk, season_fk, charter_base_fk, location_fk);

create index yacht_service_price_nausys_id_idx
    on nss_yacht_service_price (nausys_id);

create index yacht_service_price_service_fk_idx
    on nss_yacht_service_price (service_fk);

create index yacht_service_price_price_measure_fk_idx
    on nss_yacht_service_price (price_measure_fk);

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
    comment                     bytea,
    condition                   bytea,
    currency                    varchar(255),
    max_duration                integer,
    min_duration                integer,
    minimum_price               varchar(255),
    percentage_calculation_type varchar(255),
    quantity                    integer,
    valid_for_bases             jsonb,
    equipment_fk                bigint constraint fk6f1jlplekevdlge1yjrbnxdyw references nss_equipment,
    price_measure_fk            bigint constraint fkovwiy0r5lm0ebx0o0ak40v8cg references nss_price_measure,
    charter_base_fk             bigint,
    location_fk                 bigint,
    season_fk                   bigint,
    yacht_fk                    bigint,
    constraint fk3avnp8uni9nysxtfhymi60s54 foreign key (charter_base_fk, location_fk, season_fk, yacht_fk) references nss_yacht_season
);

create index yacht_additional_equipment_price_yacht_season_idx
    on nss_yacht_additional_equipment_price (yacht_fk, season_fk, charter_base_fk, location_fk);

create index yacht_additional_equipment_price_nausys_id_idx
    on nss_yacht_additional_equipment_price (nausys_id);

create index yacht_additional_equipment_price_equipment_fk_idx
    on nss_yacht_additional_equipment_price (equipment_fk);

create index yacht_additional_equipment_price_price_measure_fk_idx
    on nss_yacht_additional_equipment_price (price_measure_fk);
