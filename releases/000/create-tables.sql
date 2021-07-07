create table skp_account
(
    id              bigint not null
        constraint skp_account_pkey
            primary key,
    inserted_at     timestamp,
    status          varchar(255),
    updated_at      timestamp,
    bio             text,
    birthday        timestamp,
    activity        varchar(255),
    address         varchar(255),
    company_name    varchar(255),
    iban            varchar(255),
    tax_authority   varchar(255),
    taxpayer_id     varchar(255),
    phone_dial_code varchar(255),
    phone_raw_value varchar(255),
    phone_value     varchar(255)
);

create index account_id_idx
    on skp_account (id);

create table skp_account_type_assoc
(
    account_fk bigint       not null
        constraint fkqnpa8qo7rkpkmc3tuuby1a2g9
            references skp_account,
    type       varchar(255) not null,
    constraint skp_account_type_assoc_pkey
        primary key (account_fk, type)
);

create index account_type_assoc_idx
    on skp_account_type_assoc (account_fk);

create index account_type_assoc_account_fk_idx
    on skp_account_type_assoc (account_fk);

create table skp_area_group
(
    id          bigint not null
        constraint skp_area_group_pkey
            primary key,
    inserted_at timestamp,
    status      varchar(255),
    updated_at  timestamp,
    code        varchar(255)
);

create table skp_account_area_group_assoc
(
    account_fk    bigint not null
        constraint fkq7846nnn7bvwne81b819i7alj
            references skp_account,
    area_group_fk bigint not null
        constraint fkhhh2vigf17wb72pvyj70al6wl
            references skp_area_group,
    constraint skp_account_area_group_assoc_pkey
        primary key (account_fk, area_group_fk)
);

create index account_area_group_assoc_idx
    on skp_account_area_group_assoc (account_fk, area_group_fk);

create index account_area_group_assoc_account_fk_idx
    on skp_account_area_group_assoc (account_fk);

create index account_area_group_assoc_area_group_fk_idx
    on skp_account_area_group_assoc (area_group_fk);

create table skp_area
(
    id            bigint not null
        constraint skp_area_pkey
            primary key,
    inserted_at   timestamp,
    status        varchar(255),
    updated_at    timestamp,
    code          varchar(255),
    area_group_fk bigint
        constraint fknfplkr6scvb24e04604mrd2ym
            references skp_area_group
);

create index area_id_idx
    on skp_area (id);

create index area_area_group_fk_idx
    on skp_area (area_group_fk);

create index area_group_id_idx
    on skp_area_group (id);

create table skp_availability_config
(
    id               bigint not null
        constraint skp_availability_config_pkey
            primary key,
    inserted_at      timestamp,
    status           varchar(255),
    updated_at       timestamp,
    max_days         integer,
    min_days         integer,
    require_approval boolean,
    account_fk       bigint
        constraint fkf6es12vnsxc49ah5e8nel07n0
            references skp_account
);

create table skp_availability
(
    id                     bigint not null
        constraint skp_availability_pkey
            primary key,
    inserted_at            timestamp,
    status                 varchar(255),
    updated_at             timestamp,
    eurocents              bigint,
    date_from              timestamp,
    date_to                timestamp,
    availability_config_fk bigint
        constraint fkcmya6ch1wq9ydoktuybmevw6l
            references skp_availability_config
);

create index availability_id_idx
    on skp_availability (id);

create index availability_availability_config_fk_idx
    on skp_availability (availability_config_fk);

create index availability_config_id_idx
    on skp_availability_config (id);

create index availability_config_account_fk_idx
    on skp_availability_config (account_fk);

create table skp_availability_item
(
    id              bigint not null
        constraint skp_availability_item_pkey
            primary key,
    inserted_at     timestamp,
    status          varchar(255),
    updated_at      timestamp,
    date            timestamp,
    availability_fk bigint
        constraint fkim1dbhjem4n7q272chy13equ4
            references skp_availability
);

create index availability_item_id_idx
    on skp_availability_item (id);

create index availability_item_availability_fk_idx
    on skp_availability_item (availability_fk);

create table skp_email_template
(
    id          bigint not null
        constraint skp_email_template_pkey
            primary key,
    inserted_at timestamp,
    status      varchar(255),
    updated_at  timestamp,
    event       varchar(255),
    test_email  varchar(255),
    test_locale varchar(255),
    test_params varchar(255)
);

create index email_template_id_idx
    on skp_email_template (id);

create table skp_email_translation
(
    id                bigint not null
        constraint skp_email_translation_pkey
            primary key,
    inserted_at       timestamp,
    status            varchar(255),
    updated_at        timestamp,
    body              varchar(255),
    locale            varchar(255),
    subject           varchar(255),
    email_template_fk bigint
        constraint fkcti4dkymgln6u5qskev33tbr0
            references skp_email_template
);

create index email_translation_id_idx
    on skp_email_translation (id);

create index email_translation_email_template_fk_idx
    on skp_email_translation (email_template_fk);

create table skp_language
(
    id          bigint not null
        constraint skp_language_pkey
            primary key,
    inserted_at timestamp,
    status      varchar(255),
    updated_at  timestamp,
    code        varchar(255),
    description varchar(255),
    iso         varchar(255)
);

create table skp_account_language_assoc
(
    account_fk  bigint not null
        constraint fk7yj7b6d5pb7tb7bwxi8e79wl9
            references skp_account,
    language_fk bigint not null
        constraint fk1fr706t2oq72c8jp43t0pt1h7
            references skp_language,
    constraint skp_account_language_assoc_pkey
        primary key (account_fk, language_fk)
);

create index account_language_assoc_idx
    on skp_account_language_assoc (account_fk, language_fk);

create index account_language_assoc_account_fk_idx
    on skp_account_language_assoc (account_fk);

create index account_language_assoc_language_fk_idx
    on skp_account_language_assoc (language_fk);

create index language_id_idx
    on skp_language (id);

create table skp_licence
(
    id          bigint not null
        constraint skp_licence_pkey
            primary key,
    inserted_at timestamp,
    status      varchar(255),
    updated_at  timestamp,
    code        varchar(255),
    description varchar(255)
);

create index licence_id_idx
    on skp_licence (id);

create table skp_licence_type_assoc
(
    account_fk bigint       not null
        constraint fkeog9ir0bpqmhc3cby6k28d75v
            references skp_account,
    type       varchar(255) not null,
    constraint skp_licence_type_assoc_pkey
        primary key (account_fk, type)
);

create index licence_type_assoc_account_fk_idx
    on skp_licence_type_assoc (account_fk);

create table skp_permission
(
    id          bigint not null
        constraint skp_permission_pkey
            primary key,
    inserted_at timestamp,
    status      varchar(255),
    updated_at  timestamp
);

create index permission_id_idx
    on skp_permission (id);

create table skp_qualification
(
    id          bigint not null
        constraint skp_qualification_pkey
            primary key,
    inserted_at timestamp,
    status      varchar(255),
    updated_at  timestamp,
    other       varchar(255),
    licence_fk  bigint
        constraint fkmnc72sgr892hjua09a8wn2swr
            references skp_licence,
    account_fk  bigint
        constraint fkk76weemf9xf8gbfxmgybxhd51
            references skp_account
);

create index qualification_id_idx
    on skp_qualification (id);

create index qualification_licence_fk_idx
    on skp_qualification (licence_fk);

create table skp_role
(
    id          bigint not null
        constraint skp_role_pkey
            primary key,
    inserted_at timestamp,
    status      varchar(255),
    updated_at  timestamp,
    code        varchar(255),
    description varchar(255)
);

create index role_id_idx
    on skp_role (id);

create table skp_role_permission_assoc
(
    role_fk    bigint       not null
        constraint fkionuxn4g1265cdevbke36lk56
            references skp_role,
    permission varchar(255) not null,
    constraint skp_role_permission_assoc_pkey
        primary key (role_fk, permission)
);

create index role_permission_assoc_id_idx
    on skp_role_permission_assoc (role_fk);

create index role_permission_assoc_role_fk_idx
    on skp_role_permission_assoc (role_fk);

create table skp_tag
(
    id          bigint not null
        constraint skp_tag_pkey
            primary key,
    inserted_at timestamp,
    status      varchar(255),
    updated_at  timestamp,
    title       varchar(255)
        constraint uk_jxbtutroa2qjfb3oc6nk3tc5l
            unique
);

create table skp_account_tag_assoc
(
    account_fk bigint not null
        constraint fkoi444ju042y9wvr3ml6us0dya
            references skp_account,
    tag_fk     bigint not null
        constraint fkcff08vbi9v389w727s55pr0nv
            references skp_tag,
    constraint skp_account_tag_assoc_pkey
        primary key (account_fk, tag_fk)
);

create index account_tag_assoc_id_idx
    on skp_account_tag_assoc (account_fk, tag_fk);

create index account_tag_assoc_account_fk_idx
    on skp_account_tag_assoc (account_fk);

create index account_tag_assoc_tag_fk_idx
    on skp_account_tag_assoc (tag_fk);

create index tag_id_idx
    on skp_tag (id);

create table skp_user_details
(
    id          bigint not null
        constraint skp_user_details_pkey
            primary key,
    inserted_at timestamp,
    status      varchar(255),
    updated_at  timestamp,
    birthdate   timestamp,
    first_name  varchar(255),
    last_name   varchar(255)
);

create table skp_file
(
    id                bigint not null
        constraint skp_file_pkey
            primary key,
    inserted_at       timestamp,
    status            varchar(255),
    updated_at        timestamp,
    alt               varchar(255),
    caption           varchar(255),
    content_type      integer,
    filename          varchar(255),
    original_filename varchar(255),
    original_size     bigint,
    upload_type       varchar(255),
    account_fk        bigint
        constraint fk5nohphyaqjp4lg7sdjqtbw687
            references skp_account,
    user_details_fk   bigint
        constraint fkcmpkqmr8c29489e3jvqpuetim
            references skp_user_details
);

create index file_id_idx
    on skp_file (id);

create index file_user_details_fk_idx
    on skp_file (user_details_fk);

create index file_account_fk_idx
    on skp_file (account_fk);

create table skp_file_account_assoc
(
    account_fk bigint not null
        constraint fk6jr2vt3mj09o5nw0kn2nxc2r9
            references skp_account,
    file_fk    bigint not null
        constraint fk84fi8sw88d92qkgbaycunndnm
            references skp_file,
    constraint skp_file_account_assoc_pkey
        primary key (account_fk, file_fk)
);

create index file_account_assoc_idx
    on skp_file_account_assoc (file_fk, account_fk);

create index file_account_assoc_file_fk_idx
    on skp_file_account_assoc (file_fk);

create index file_account_assoc_account_fk_idx
    on skp_file_account_assoc (account_fk);

create table skp_user
(
    id                    bigint not null
        constraint skp_user_pkey
            primary key,
    inserted_at           timestamp,
    status                varchar(255),
    updated_at            timestamp,
    confirmation_token    varchar(255),
    email                 varchar(255)
        constraint uk8rsssqvxt1b7hlru2vknw0msq
            unique,
    facebook_email        varchar(255),
    facebook_id           varchar(255),
    google_email          varchar(255),
    google_id             varchar(255),
    password              varchar(255),
    twitter_email         varchar(255),
    twitter_id            varchar(255),
    forgot_password_token varchar(255),
    last_login            timestamp,
    password_last_changed timestamp,
    user_details_fk       bigint
        constraint fkonf56vyany90yfgpa7w2hrin1
            references skp_user_details
);

create table skp_file_user_assoc
(
    file_fk bigint not null
        constraint fkeyerval5djdtffslinu9coysw
            references skp_file,
    user_fk bigint not null
        constraint fk8mbatxl2cqfu874rb1r2w2li4
            references skp_user,
    constraint skp_file_user_assoc_pkey
        primary key (file_fk, user_fk)
);

create index file_user_assoc_idx
    on skp_file_user_assoc (file_fk, user_fk);

create index file_user_assoc_file_fk_idx
    on skp_file_user_assoc (file_fk);

create index file_user_assoc_user_fk_idx
    on skp_file_user_assoc (user_fk);

create table skp_order
(
    id           bigint not null
        constraint skp_order_pkey
            primary key,
    inserted_at  timestamp,
    status       varchar(255),
    updated_at   timestamp,
    book_status  varchar(255),
    braintree_id varchar(255),
    eurocents    bigint,
    date_from    timestamp,
    date_to      timestamp,
    account_fk   bigint
        constraint fkje9u05ev6nm5irwpd4n9xeovr
            references skp_account,
    user_fk      bigint
        constraint fks4g0mtfn9rds1lw8d8wyidqon
            references skp_user
);

create index order_id_idx
    on skp_order (id);

create index order_user_fk_idx
    on skp_order (user_fk);

create index order_account_fk_idx
    on skp_order (account_fk);

create table skp_payout_option
(
    id          bigint not null
        constraint skp_payout_option_pkey
            primary key,
    inserted_at timestamp,
    status      varchar(255),
    updated_at  timestamp,
    bank_name   varchar(255),
    holder_name varchar(255),
    iban        varchar(255),
    swift       varchar(255),
    type        varchar(255),
    user_fk     bigint
        constraint fkde94wbsc5k0r0vwkqu77pnsf4
            references skp_user
);

create index payout_option_id_idx
    on skp_payout_option (id);

create table skp_review
(
    id          bigint not null
        constraint skp_review_pkey
            primary key,
    inserted_at timestamp,
    status      varchar(255),
    updated_at  timestamp,
    description varchar(255),
    rating      integer,
    user_fk     bigint
        constraint fka1o88f01s1njvyhbf99e8v1cx
            references skp_user
);

create table skp_account_review_assoc
(
    account_fk bigint not null
        constraint fklxqc6nsiqti5q7ee0nme8o7xs
            references skp_account,
    review_fk  bigint not null
        constraint fk936tbr002s1iw6qyg936j61ir
            references skp_review,
    constraint skp_account_review_assoc_pkey
        primary key (account_fk, review_fk)
);

create index account_review_assoc_id_idx
    on skp_account_review_assoc (account_fk, review_fk);

create index account_review_assoc_account_fk_idx
    on skp_account_review_assoc (account_fk);

create index account_review_assoc_review_fk_idx
    on skp_account_review_assoc (review_fk);

create index review_id_idx
    on skp_review (id);

create index review_user_fk_idx
    on skp_review (user_fk);

create index user_id_idx
    on skp_user (id);

create index user_login_user_details_fk_idx
    on skp_user (user_details_fk);

create table skp_user_account_assoc
(
    account_fk bigint not null
        constraint fks92g00llci2a7yqjrs82xwo6
            references skp_account,
    user_fk    bigint not null
        constraint fk7cftq0su30wf3v1eafislb70b
            references skp_user,
    constraint skp_user_account_assoc_pkey
        primary key (account_fk, user_fk)
);

create index user_account_assoc_idx
    on skp_user_account_assoc (user_fk, account_fk);

create index user_account_assoc_user_fk_idx
    on skp_user_account_assoc (user_fk);

create index user_account_assoc_account_fk_idx
    on skp_user_account_assoc (account_fk);

create index user_details_id_idx
    on skp_user_details (id);

create table skp_user_role_assoc
(
    role_fk bigint not null
        constraint fkkf8mtp3hifukq4swdk53oh01v
            references skp_role,
    user_fk bigint not null
        constraint fkklxqopi87vj9xyg2ivrbh2fus
            references skp_user,
    constraint skp_user_role_assoc_pkey
        primary key (user_fk, role_fk)
);

create index user_role_assoc_id_idx
    on skp_user_role_assoc (user_fk, role_fk);

create index user_role_assoc_user_fk_idx
    on skp_user_role_assoc (user_fk);

create index user_role_assoc_role_fk_idx
    on skp_user_role_assoc (role_fk);

