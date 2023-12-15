--
-- PostgreSQL database dump
--

-- Dumped from database version 12.15
-- Dumped by pg_dump version 16.1 (Ubuntu 16.1-1.pgdg22.04+1)

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- Name: public; Type: SCHEMA; Schema: -; Owner: -
--

-- *not* creating schema, since initdb creates it


SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: nss_charter_base; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.nss_charter_base (
    nausys_id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    status character varying(255),
    updated_at timestamp(6) without time zone,
    base_manager_id bigint,
    check_in_time timestamp(6) without time zone,
    check_out_time timestamp(6) without time zone,
    disabled boolean,
    domain_id bigint,
    latitude real,
    longitude real,
    secondary_base boolean,
    company_fk bigint,
    location_fk bigint
);


--
-- Name: nss_charter_company; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.nss_charter_company (
    nausys_id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    status character varying(255),
    updated_at timestamp(6) without time zone,
    address character varying(255),
    city character varying(255),
    company_name character varying(255),
    email character varying(255),
    fax character varying(255),
    mobile character varying(255),
    name character varying(255),
    pac boolean,
    phone character varying(255),
    vatcode character varying(255),
    web character varying(255),
    zip character varying(255),
    country_fk bigint
);


--
-- Name: nss_country; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.nss_country (
    nausys_id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    status character varying(255),
    updated_at timestamp(6) without time zone,
    code character varying(255),
    code2 character varying(255),
    name jsonb
);


--
-- Name: nss_equipment; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.nss_equipment (
    nausys_id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    status character varying(255),
    updated_at timestamp(6) without time zone,
    name jsonb,
    equipment_category_fk bigint
);


--
-- Name: nss_equipment_category; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.nss_equipment_category (
    nausys_id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    status character varying(255),
    updated_at timestamp(6) without time zone,
    name jsonb
);


--
-- Name: nss_extra_service; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.nss_extra_service (
    nausys_id bigint NOT NULL,
    name jsonb
);


--
-- Name: nss_location; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.nss_location (
    nausys_id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    status character varying(255),
    updated_at timestamp(6) without time zone,
    latitude real,
    longitude real,
    name jsonb,
    region_fk bigint
);


--
-- Name: nss_price_measure; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.nss_price_measure (
    nausys_id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    status character varying(255),
    updated_at timestamp(6) without time zone,
    name jsonb
);


--
-- Name: nss_region; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.nss_region (
    nausys_id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    status character varying(255),
    updated_at timestamp(6) without time zone,
    name jsonb,
    country_fk bigint
);


--
-- Name: nss_sail_type; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.nss_sail_type (
    nausys_id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    status character varying(255),
    updated_at timestamp(6) without time zone,
    name jsonb
);


--
-- Name: nss_season; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.nss_season (
    nausys_id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    status character varying(255),
    updated_at timestamp(6) without time zone,
    default_season boolean,
    date_from timestamp(6) without time zone,
    season character varying(255),
    date_to timestamp(6) without time zone,
    company_fk bigint
);


--
-- Name: nss_season_location_assoc; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.nss_season_location_assoc (
    location_fk bigint NOT NULL,
    season_fk bigint NOT NULL
);


--
-- Name: nss_steering_type; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.nss_steering_type (
    nausys_id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    status character varying(255),
    updated_at timestamp(6) without time zone,
    name jsonb
);


--
-- Name: nss_yacht; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.nss_yacht (
    nausys_id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    status character varying(255),
    updated_at timestamp(6) without time zone,
    berths integer,
    cabins integer,
    check_in_periods jsonb,
    draught real,
    engine_power real,
    fuel_tank integer,
    genoa_type_id bigint,
    images jsonb,
    main_image character varying(255),
    max_persons integer,
    name character varying(255),
    water_tank integer,
    wc integer,
    base_fk bigint,
    company_fk bigint,
    location_fk bigint,
    model_fk bigint,
    sail_type_fk bigint,
    steering_type_fk bigint
);


--
-- Name: nss_yacht_additional_equipment_price; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.nss_yacht_additional_equipment_price (
    nausys_id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    status character varying(255),
    updated_at timestamp(6) without time zone,
    amount character varying(255),
    amount_is_percentage boolean,
    calculation_type character varying(255),
    comment bytea,
    condition bytea,
    currency character varying(255),
    max_duration integer,
    min_duration integer,
    minimum_price character varying(255),
    percentage_calculation_type character varying(255),
    quantity integer,
    valid_for_bases jsonb,
    equipment_fk bigint,
    price_measure_fk bigint,
    charter_base_fk bigint,
    location_fk bigint,
    season_fk bigint,
    yacht_fk bigint
);


--
-- Name: nss_yacht_builder; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.nss_yacht_builder (
    nausys_id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    status character varying(255),
    updated_at timestamp(6) without time zone,
    name character varying(255)
);


--
-- Name: nss_yacht_category; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.nss_yacht_category (
    nausys_id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    status character varying(255),
    updated_at timestamp(6) without time zone,
    name character varying(255)
);


--
-- Name: nss_yacht_equipment_assoc; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.nss_yacht_equipment_assoc (
    nausys_id bigint NOT NULL,
    quantity integer,
    equipment_fk bigint,
    yacht_fk bigint
);


--
-- Name: nss_yacht_model; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.nss_yacht_model (
    nausys_id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    status character varying(255),
    updated_at timestamp(6) without time zone,
    beam real,
    cabins integer,
    displacement integer,
    draught real,
    fuel_tank integer,
    length real,
    name character varying(255),
    water_tank integer,
    wc integer,
    builder_fk bigint,
    category_fk bigint
);


--
-- Name: nss_yacht_price; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.nss_yacht_price (
    nausys_id bigint NOT NULL,
    currency character varying(255),
    date_from timestamp(6) without time zone,
    date_to timestamp(6) without time zone,
    location_ids jsonb,
    price real,
    type character varying(255),
    charter_base_fk bigint,
    location_fk bigint,
    season_fk bigint,
    yacht_fk bigint
);


--
-- Name: nss_yacht_season; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.nss_yacht_season (
    charter_base_fk bigint NOT NULL,
    location_fk bigint NOT NULL,
    season_fk bigint NOT NULL,
    yacht_fk bigint NOT NULL
);


--
-- Name: nss_yacht_service_price; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.nss_yacht_service_price (
    nausys_id bigint NOT NULL,
    amount character varying(255),
    amount_is_percentage boolean,
    calculation_type character varying(255),
    currency character varying(255),
    description bytea,
    max_duration integer,
    min_duration integer,
    minimum_price character varying(255),
    obligatory boolean,
    on_request_only boolean,
    percentage_calculation_type character varying(255),
    valid_for_bases jsonb,
    valied_max_pax character varying(255),
    valied_min_pax character varying(255),
    valied_period_from timestamp(6) without time zone,
    valied_period_to timestamp(6) without time zone,
    price_measure_fk bigint,
    service_fk bigint,
    charter_base_fk bigint,
    location_fk bigint,
    season_fk bigint,
    yacht_fk bigint
);


--
-- Name: skp_area; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_area (
    id bigint NOT NULL,
    inserted_at timestamp without time zone,
    status character varying(255),
    updated_at timestamp without time zone,
    code character varying(255),
    area_group_fk bigint,
    keywords text,
    is_port boolean,
    order_no integer
);


--
-- Name: skp_area_group; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_area_group (
    id bigint NOT NULL,
    inserted_at timestamp without time zone,
    status character varying(255),
    updated_at timestamp without time zone,
    code character varying(255)
);


--
-- Name: skp_area_group_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.skp_area_group_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: skp_area_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.skp_area_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: skp_availability; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_availability (
    id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    status character varying(255),
    updated_at timestamp(6) without time zone,
    max_days integer,
    min_days integer,
    require_approval boolean,
    crew_fk bigint
);


--
-- Name: skp_availability_date; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_availability_date (
    id bigint NOT NULL,
    date timestamp(6) without time zone,
    availability_period_fk bigint
);


--
-- Name: skp_availability_date_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.skp_availability_date_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: skp_availability_period; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_availability_period (
    id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    status character varying(255),
    updated_at timestamp(6) without time zone,
    amount bigint,
    availability_fk bigint
);


--
-- Name: skp_availability_period_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.skp_availability_period_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: skp_availability_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.skp_availability_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: skp_company_details; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_company_details (
    id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    status character varying(255),
    updated_at timestamp(6) without time zone,
    address character varying(255),
    address2 character varying(255),
    brand_name character varying(255),
    city character varying(255),
    director_name character varying(255),
    email character varying(255),
    phone_dial_code character varying(255),
    phone_raw_value character varying(255),
    phone_value character varying(255),
    registered_name character varying(255),
    state character varying(255),
    vat_code character varying(255),
    vat_number character varying(255),
    website character varying(255),
    zip character varying(255),
    country_fk bigint,
    logo_fk bigint,
    user_fk bigint
);


--
-- Name: skp_company_details_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.skp_company_details_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: skp_country; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_country (
    id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    status character varying(255),
    updated_at timestamp(6) without time zone,
    iso character varying(255),
    name character varying(255)
);


--
-- Name: skp_crew; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_crew (
    id bigint NOT NULL,
    inserted_at timestamp without time zone,
    status character varying(255),
    updated_at timestamp without time zone,
    bio text,
    birthday timestamp without time zone,
    phone_dial_code character varying(255),
    phone_raw_value character varying(255),
    phone_value character varying(255),
    company_fk bigint
);


--
-- Name: skp_crew_area_group_assoc; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_crew_area_group_assoc (
    crew_fk bigint NOT NULL,
    area_group_fk bigint NOT NULL
);


--
-- Name: skp_crew_language_assoc; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_crew_language_assoc (
    crew_fk bigint NOT NULL,
    language_fk bigint NOT NULL
);


--
-- Name: skp_crew_licence_type_assoc; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_crew_licence_type_assoc (
    crew_fk bigint NOT NULL,
    type character varying(255) NOT NULL
);


--
-- Name: skp_crew_qualification_assoc; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_crew_qualification_assoc (
    id bigint NOT NULL,
    other character varying(255),
    qualification_fk bigint,
    crew_fk bigint,
    photo_fk bigint
);


--
-- Name: skp_crew_qualification_assoc_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.skp_crew_qualification_assoc_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: skp_crew_review_assoc; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_crew_review_assoc (
    crew_fk bigint NOT NULL,
    review_fk bigint NOT NULL
);


--
-- Name: skp_crew_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.skp_crew_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: skp_crew_tag_assoc; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_crew_tag_assoc (
    crew_fk bigint NOT NULL,
    tag_fk bigint NOT NULL
);


--
-- Name: skp_crew_type_assoc; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_crew_type_assoc (
    crew_fk bigint NOT NULL,
    type character varying(255) NOT NULL
);


--
-- Name: skp_email_template; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_email_template (
    id bigint NOT NULL,
    inserted_at timestamp without time zone,
    status character varying(255),
    updated_at timestamp without time zone,
    event character varying(255),
    test_email character varying(255),
    test_locale character varying(255),
    test_params character varying(255)
);


--
-- Name: skp_email_template_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.skp_email_template_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: skp_email_translation; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_email_translation (
    id bigint NOT NULL,
    inserted_at timestamp without time zone,
    status character varying(255),
    updated_at timestamp without time zone,
    body text,
    locale character varying(255),
    subject character varying(255),
    email_template_fk bigint
);


--
-- Name: skp_email_translation_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.skp_email_translation_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: skp_file; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_file (
    id bigint NOT NULL,
    inserted_at timestamp without time zone,
    status character varying(255),
    updated_at timestamp without time zone,
    alt character varying(255),
    caption character varying(255),
    filename character varying(255),
    original_filename character varying(255),
    original_size bigint,
    upload_type character varying(255),
    crew_fk bigint,
    user_details_fk bigint,
    original_content_type character varying(255),
    content_type character varying(255)
);


--
-- Name: skp_file_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.skp_file_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: skp_file_user_assoc; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_file_user_assoc (
    file_fk bigint NOT NULL,
    user_fk bigint NOT NULL
);


--
-- Name: skp_language; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_language (
    id bigint NOT NULL,
    inserted_at timestamp without time zone,
    status character varying(255),
    updated_at timestamp without time zone,
    code character varying(255),
    description character varying(255),
    iso character varying(255)
);


--
-- Name: skp_language_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.skp_language_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: skp_licence_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.skp_licence_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: skp_licence_type_assoc; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_licence_type_assoc (
    account_fk bigint NOT NULL,
    type character varying(255) NOT NULL
);


--
-- Name: skp_nausys_sync; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_nausys_sync (
    id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    status character varying(255),
    updated_at timestamp(6) without time zone
);


--
-- Name: skp_nausys_sync_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.skp_nausys_sync_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: skp_newsletter; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_newsletter (
    id bigint NOT NULL,
    inserted_at timestamp without time zone,
    status character varying(255),
    updated_at timestamp without time zone,
    email character varying(255),
    crew_types jsonb,
    unsubscribe_token character varying(255),
    type character varying(255)
);


--
-- Name: skp_newsletter_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.skp_newsletter_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: skp_order; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_order (
    id bigint NOT NULL,
    inserted_at timestamp without time zone,
    status character varying(255),
    updated_at timestamp without time zone,
    book_status character varying(255),
    braintree_id character varying(255),
    eurocents bigint,
    date_from timestamp without time zone,
    date_to timestamp without time zone,
    crew_fk bigint,
    user_fk bigint,
    commission bigint,
    vat bigint,
    total bigint
);


--
-- Name: skp_order_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.skp_order_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: skp_payout_option; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_payout_option (
    id bigint NOT NULL,
    inserted_at timestamp without time zone,
    status character varying(255),
    updated_at timestamp without time zone,
    bank_name character varying(255),
    holder_name character varying(255),
    iban character varying(255),
    swift character varying(255),
    type character varying(255),
    user_fk bigint
);


--
-- Name: skp_payout_option_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.skp_payout_option_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: skp_permission_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.skp_permission_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: skp_qualification; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_qualification (
    id bigint NOT NULL,
    inserted_at timestamp without time zone,
    status character varying(255),
    updated_at timestamp without time zone,
    country character varying(255),
    title character varying(255),
    type character varying(255)
);


--
-- Name: skp_qualification_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.skp_qualification_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: skp_refresh_token; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_refresh_token (
    token text NOT NULL,
    expiration timestamp without time zone NOT NULL,
    user_fk bigint
);


--
-- Name: skp_refresh_token_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.skp_refresh_token_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: skp_review; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_review (
    id bigint NOT NULL,
    inserted_at timestamp without time zone,
    status character varying(255),
    updated_at timestamp without time zone,
    description character varying(255),
    rating integer,
    user_fk bigint
);


--
-- Name: skp_review_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.skp_review_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: skp_role; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_role (
    id bigint NOT NULL,
    inserted_at timestamp without time zone,
    status character varying(255),
    updated_at timestamp without time zone,
    code character varying(255),
    description character varying(255)
);


--
-- Name: skp_role_permission_assoc; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_role_permission_assoc (
    role_fk bigint NOT NULL,
    permission character varying(255) NOT NULL
);


--
-- Name: skp_role_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.skp_role_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: skp_tag; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_tag (
    id bigint NOT NULL,
    inserted_at timestamp without time zone,
    status character varying(255),
    updated_at timestamp without time zone,
    title character varying(255)
);


--
-- Name: skp_tag_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.skp_tag_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: skp_user; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_user (
    id bigint NOT NULL,
    inserted_at timestamp without time zone,
    status character varying(255),
    updated_at timestamp without time zone,
    confirmation_token character varying(255),
    email character varying(255),
    facebook_email character varying(255),
    facebook_id character varying(255),
    google_email character varying(255),
    google_id character varying(255),
    password character varying(255),
    twitter_email character varying(255),
    twitter_id character varying(255),
    forgot_password_token character varying(255),
    last_login timestamp without time zone,
    password_last_changed timestamp without time zone,
    user_details_fk bigint
);


--
-- Name: skp_user_crew_assoc; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_user_crew_assoc (
    crew_fk bigint NOT NULL,
    user_fk bigint NOT NULL
);


--
-- Name: skp_user_details; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_user_details (
    id bigint NOT NULL,
    inserted_at timestamp without time zone,
    status character varying(255),
    updated_at timestamp without time zone,
    birthdate timestamp without time zone,
    first_name character varying(255),
    last_name character varying(255)
);


--
-- Name: skp_user_details_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.skp_user_details_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: skp_user_role_assoc; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_user_role_assoc (
    role_fk bigint NOT NULL,
    user_fk bigint NOT NULL
);


--
-- Name: skp_user_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.skp_user_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Data for Name: nss_charter_base; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.nss_charter_base (nausys_id, inserted_at, status, updated_at, base_manager_id, check_in_time, check_out_time, disabled, domain_id, latitude, longitude, secondary_base, company_fk, location_fk) FROM stdin;
\.


--
-- Data for Name: nss_charter_company; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.nss_charter_company (nausys_id, inserted_at, status, updated_at, address, city, company_name, email, fax, mobile, name, pac, phone, vatcode, web, zip, country_fk) FROM stdin;
\.


--
-- Data for Name: nss_country; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.nss_country (nausys_id, inserted_at, status, updated_at, code, code2, name) FROM stdin;
\.


--
-- Data for Name: nss_equipment; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.nss_equipment (nausys_id, inserted_at, status, updated_at, name, equipment_category_fk) FROM stdin;
\.


--
-- Data for Name: nss_equipment_category; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.nss_equipment_category (nausys_id, inserted_at, status, updated_at, name) FROM stdin;
\.


--
-- Data for Name: nss_extra_service; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.nss_extra_service (nausys_id, name) FROM stdin;
\.


--
-- Data for Name: nss_location; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.nss_location (nausys_id, inserted_at, status, updated_at, latitude, longitude, name, region_fk) FROM stdin;
\.


--
-- Data for Name: nss_price_measure; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.nss_price_measure (nausys_id, inserted_at, status, updated_at, name) FROM stdin;
\.


--
-- Data for Name: nss_region; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.nss_region (nausys_id, inserted_at, status, updated_at, name, country_fk) FROM stdin;
\.


--
-- Data for Name: nss_sail_type; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.nss_sail_type (nausys_id, inserted_at, status, updated_at, name) FROM stdin;
\.


--
-- Data for Name: nss_season; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.nss_season (nausys_id, inserted_at, status, updated_at, default_season, date_from, season, date_to, company_fk) FROM stdin;
\.


--
-- Data for Name: nss_season_location_assoc; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.nss_season_location_assoc (location_fk, season_fk) FROM stdin;
\.


--
-- Data for Name: nss_steering_type; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.nss_steering_type (nausys_id, inserted_at, status, updated_at, name) FROM stdin;
\.


--
-- Data for Name: nss_yacht; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.nss_yacht (nausys_id, inserted_at, status, updated_at, berths, cabins, check_in_periods, draught, engine_power, fuel_tank, genoa_type_id, images, main_image, max_persons, name, water_tank, wc, base_fk, company_fk, location_fk, model_fk, sail_type_fk, steering_type_fk) FROM stdin;
\.


--
-- Data for Name: nss_yacht_additional_equipment_price; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.nss_yacht_additional_equipment_price (nausys_id, inserted_at, status, updated_at, amount, amount_is_percentage, calculation_type, comment, condition, currency, max_duration, min_duration, minimum_price, percentage_calculation_type, quantity, valid_for_bases, equipment_fk, price_measure_fk, charter_base_fk, location_fk, season_fk, yacht_fk) FROM stdin;
\.


--
-- Data for Name: nss_yacht_builder; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.nss_yacht_builder (nausys_id, inserted_at, status, updated_at, name) FROM stdin;
\.


--
-- Data for Name: nss_yacht_category; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.nss_yacht_category (nausys_id, inserted_at, status, updated_at, name) FROM stdin;
\.


--
-- Data for Name: nss_yacht_equipment_assoc; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.nss_yacht_equipment_assoc (nausys_id, quantity, equipment_fk, yacht_fk) FROM stdin;
\.


--
-- Data for Name: nss_yacht_model; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.nss_yacht_model (nausys_id, inserted_at, status, updated_at, beam, cabins, displacement, draught, fuel_tank, length, name, water_tank, wc, builder_fk, category_fk) FROM stdin;
\.


--
-- Data for Name: nss_yacht_price; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.nss_yacht_price (nausys_id, currency, date_from, date_to, location_ids, price, type, charter_base_fk, location_fk, season_fk, yacht_fk) FROM stdin;
\.


--
-- Data for Name: nss_yacht_season; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.nss_yacht_season (charter_base_fk, location_fk, season_fk, yacht_fk) FROM stdin;
\.


--
-- Data for Name: nss_yacht_service_price; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.nss_yacht_service_price (nausys_id, amount, amount_is_percentage, calculation_type, currency, description, max_duration, min_duration, minimum_price, obligatory, on_request_only, percentage_calculation_type, valid_for_bases, valied_max_pax, valied_min_pax, valied_period_from, valied_period_to, price_measure_fk, service_fk, charter_base_fk, location_fk, season_fk, yacht_fk) FROM stdin;
\.


--
-- Data for Name: skp_area; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) FROM stdin;
1	2021-08-01 01:29:22	ACTIVE	2021-08-01 01:29:22	area.athens	1	\N	t	\N
2	2021-08-02 01:29:22	ACTIVE	2021-08-02 01:29:22	area.volos	1	\N	t	\N
3	2021-08-03 01:29:22	ACTIVE	2021-08-03 01:29:22	area.lavrio	1	\N	t	\N
7	2021-08-07 01:29:22	ACTIVE	2021-08-07 01:29:22	area.kalimnos	2	\N	t	\N
9	2021-08-09 01:29:22	ACTIVE	2021-08-09 01:29:22	area.kasos	2	\N	t	\N
76	2021-10-15 01:29:22	ACTIVE	2021-10-15 01:29:22	area.santorini	6	\N	f	\N
77	2021-10-16 01:29:22	ACTIVE	2021-10-16 01:29:22	area.serifos	6	\N	f	\N
4	2021-08-04 01:29:22	ACTIVE	2021-08-04 01:29:22	area.rodos	2	\N	f	\N
5	2021-08-05 01:29:22	ACTIVE	2021-08-05 01:29:22	area.karpathos	2	\N	f	\N
6	2021-08-06 01:29:22	ACTIVE	2021-08-06 01:29:22	area.kos	2	\N	f	\N
8	2021-08-08 01:29:22	ACTIVE	2021-08-08 01:29:22	area.astipalaia	2	\N	f	\N
10	2021-08-10 01:29:22	ACTIVE	2021-08-10 01:29:22	area.tilos	2	\N	f	\N
11	2021-08-11 01:29:22	ACTIVE	2021-08-11 01:29:22	area.symi	2	\N	f	\N
12	2021-08-12 01:29:22	ACTIVE	2021-08-12 01:29:22	area.leros	2	\N	f	\N
13	2021-08-13 01:29:22	ACTIVE	2021-08-13 01:29:22	area.nisyros	2	\N	f	\N
14	2021-08-14 01:29:22	ACTIVE	2021-08-14 01:29:22	area.patmos	2	\N	f	\N
15	2021-08-15 01:29:22	ACTIVE	2021-08-15 01:29:22	area.chalki	2	\N	f	\N
16	2021-08-16 01:29:22	ACTIVE	2021-08-16 01:29:22	area.saria	2	\N	f	\N
17	2021-08-17 01:29:22	ACTIVE	2021-08-17 01:29:22	area.lipsi	2	\N	f	\N
19	2021-08-19 01:29:22	ACTIVE	2021-08-19 01:29:22	area.agathonisi	2	\N	f	\N
20	2021-08-20 01:29:22	ACTIVE	2021-08-20 01:29:22	area.levitha	2	\N	f	\N
21	2021-08-21 01:29:22	ACTIVE	2021-08-21 01:29:22	area.kastelorizo	2	\N	f	\N
22	2021-08-22 01:29:22	ACTIVE	2021-08-22 01:29:22	area.syrna	2	\N	f	\N
23	2021-08-23 01:29:22	ACTIVE	2021-08-23 01:29:22	area.alimia	2	\N	f	\N
24	2021-08-24 01:29:22	ACTIVE	2021-08-24 01:29:22	area.arkoi	2	\N	f	\N
25	2021-08-25 01:29:22	ACTIVE	2021-08-25 01:29:22	area.nimos	2	\N	f	\N
26	2021-08-26 01:29:22	ACTIVE	2021-08-26 01:29:22	area.telendos	2	\N	f	\N
27	2021-08-27 01:29:22	ACTIVE	2021-08-27 01:29:22	area.kinaros	2	\N	f	\N
28	2021-08-28 01:29:22	ACTIVE	2021-08-28 01:29:22	area.guali	2	\N	f	\N
29	2021-08-29 01:29:22	ACTIVE	2021-08-29 01:29:22	area.farmakonisi	2	\N	f	\N
30	2021-08-30 01:29:22	ACTIVE	2021-08-30 01:29:22	area.kefalonia	3	\N	f	\N
31	2021-08-31 01:29:22	ACTIVE	2021-08-31 01:29:22	area.corfu	3	\N	f	\N
32	2021-09-01 01:29:22	ACTIVE	2021-09-01 01:29:22	area.zakynthos	3	\N	f	\N
33	2021-09-02 01:29:22	ACTIVE	2021-09-02 01:29:22	area.leukada	3	\N	f	\N
34	2021-09-03 01:29:22	ACTIVE	2021-09-03 01:29:22	area.kythira	3	\N	f	\N
35	2021-09-04 01:29:22	ACTIVE	2021-09-04 01:29:22	area.ithaca	3	\N	f	\N
36	2021-09-05 01:29:22	ACTIVE	2021-09-05 01:29:22	area.paxos	3	\N	f	\N
37	2021-09-06 01:29:22	ACTIVE	2021-09-06 01:29:22	area.kalamos	3	\N	f	\N
38	2021-09-07 01:29:22	ACTIVE	2021-09-07 01:29:22	area.maganisi	3	\N	f	\N
39	2021-09-08 01:29:22	ACTIVE	2021-09-08 01:29:22	area.antikythira	3	\N	f	\N
40	2021-09-09 01:29:22	ACTIVE	2021-09-09 01:29:22	area.othonoi	3	\N	f	\N
41	2021-09-10 01:29:22	ACTIVE	2021-09-10 01:29:22	area.kastos	3	\N	f	\N
42	2021-09-11 01:29:22	ACTIVE	2021-09-11 01:29:22	area.erikousa	3	\N	f	\N
43	2021-09-12 01:29:22	ACTIVE	2021-09-12 01:29:22	area.antipaxos	3	\N	f	\N
44	2021-09-13 01:29:22	ACTIVE	2021-09-13 01:29:22	area.skorpios	3	\N	f	\N
45	2021-09-14 01:29:22	ACTIVE	2021-09-14 01:29:22	area.lesvos	4	\N	f	\N
46	2021-09-15 01:29:22	ACTIVE	2021-09-15 01:29:22	area.chios	4	\N	f	\N
47	2021-09-16 01:29:22	ACTIVE	2021-09-16 01:29:22	area.samos	4	\N	f	\N
48	2021-09-17 01:29:22	ACTIVE	2021-09-17 01:29:22	area.lemnos	4	\N	f	\N
49	2021-09-18 01:29:22	ACTIVE	2021-09-18 01:29:22	area.thasos	4	\N	f	\N
50	2021-09-19 01:29:22	ACTIVE	2021-09-19 01:29:22	area.imbros	4	\N	f	\N
51	2021-09-20 01:29:22	ACTIVE	2021-09-20 01:29:22	area.ikaria	4	\N	f	\N
52	2021-09-21 01:29:22	ACTIVE	2021-09-21 01:29:22	area.samothraki	4	\N	f	\N
53	2021-09-22 01:29:22	ACTIVE	2021-09-22 01:29:22	area.agios-efstratios	4	\N	f	\N
54	2021-09-23 01:29:22	ACTIVE	2021-09-23 01:29:22	area.psara	4	\N	f	\N
55	2021-09-24 01:29:22	ACTIVE	2021-09-24 01:29:22	area.tenedos	4	\N	f	\N
56	2021-09-25 01:29:22	ACTIVE	2021-09-25 01:29:22	area.fourni	4	\N	f	\N
57	2021-09-26 01:29:22	ACTIVE	2021-09-26 01:29:22	area.oinousses	4	\N	f	\N
58	2021-09-27 01:29:22	ACTIVE	2021-09-27 01:29:22	area.salamina	5	\N	f	\N
59	2021-09-28 01:29:22	ACTIVE	2021-09-28 01:29:22	area.aegina	5	\N	f	\N
60	2021-09-29 01:29:22	ACTIVE	2021-09-29 01:29:22	area.hydra	5	\N	f	\N
61	2021-09-30 01:29:22	ACTIVE	2021-09-30 01:29:22	area.poros	5	\N	f	\N
62	2021-10-01 01:29:22	ACTIVE	2021-10-01 01:29:22	area.spetses	5	\N	f	\N
63	2021-10-02 01:29:22	ACTIVE	2021-10-02 01:29:22	area.dokos	5	\N	f	\N
64	2021-10-03 01:29:22	ACTIVE	2021-10-03 01:29:22	area.agkistri	5	\N	f	\N
65	2021-10-04 01:29:22	ACTIVE	2021-10-04 01:29:22	area.naxos	6	\N	f	\N
66	2021-10-05 01:29:22	ACTIVE	2021-10-05 01:29:22	area.andros	6	\N	f	\N
67	2021-10-06 01:29:22	ACTIVE	2021-10-06 01:29:22	area.paros	6	\N	f	\N
68	2021-10-07 01:29:22	ACTIVE	2021-10-07 01:29:22	area.tinos	6	\N	f	\N
69	2021-10-08 01:29:22	ACTIVE	2021-10-08 01:29:22	area.milos	6	\N	f	\N
70	2021-10-09 01:29:22	ACTIVE	2021-10-09 01:29:22	area.kea	6	\N	f	\N
71	2021-10-10 01:29:22	ACTIVE	2021-10-10 01:29:22	area.amorgos	6	\N	f	\N
72	2021-10-11 01:29:22	ACTIVE	2021-10-11 01:29:22	area.ios	6	\N	f	\N
73	2021-10-12 01:29:22	ACTIVE	2021-10-12 01:29:22	area.kythnos	6	\N	f	\N
74	2021-10-13 01:29:22	ACTIVE	2021-10-13 01:29:22	area.mykonos	6	\N	f	\N
75	2021-10-14 01:29:22	ACTIVE	2021-10-14 01:29:22	area.syros	6	\N	f	\N
78	2021-10-17 01:29:22	ACTIVE	2021-10-17 01:29:22	area.sifnos	6	\N	f	\N
79	2021-10-18 01:29:22	ACTIVE	2021-10-18 01:29:22	area.sikinos	6	\N	f	\N
80	2021-10-19 01:29:22	ACTIVE	2021-10-19 01:29:22	area.anafi	6	\N	f	\N
81	2021-10-20 01:29:22	ACTIVE	2021-10-20 01:29:22	area.kimolos	6	\N	f	\N
82	2021-10-21 01:29:22	ACTIVE	2021-10-21 01:29:22	area.antiparos	6	\N	f	\N
83	2021-10-22 01:29:22	ACTIVE	2021-10-22 01:29:22	area.folegandros	6	\N	f	\N
84	2021-10-23 01:29:22	ACTIVE	2021-10-23 01:29:22	area.makronisos	6	\N	f	\N
85	2021-10-24 01:29:22	ACTIVE	2021-10-24 01:29:22	area.polyaigos	6	\N	f	\N
86	2021-10-25 01:29:22	ACTIVE	2021-10-25 01:29:22	area.irakleia	6	\N	f	\N
87	2021-10-26 01:29:22	ACTIVE	2021-10-26 01:29:22	area.gyaros	6	\N	f	\N
88	2021-10-27 01:29:22	ACTIVE	2021-10-27 01:29:22	area.keros	6	\N	f	\N
89	2021-10-28 01:29:22	ACTIVE	2021-10-28 01:29:22	area.rineia	6	\N	f	\N
90	2021-10-29 01:29:22	ACTIVE	2021-10-29 01:29:22	area.donousa	6	\N	f	\N
91	2021-10-30 01:29:22	ACTIVE	2021-10-30 01:29:22	area.therasia	6	\N	f	\N
92	2021-10-31 01:29:22	ACTIVE	2021-10-31 01:29:22	area.schoinousa	6	\N	f	\N
93	2021-11-01 01:29:22	ACTIVE	2021-11-01 01:29:22	area.antimilos	6	\N	f	\N
94	2021-11-02 01:29:22	ACTIVE	2021-11-02 01:29:22	area.despotiko	6	\N	f	\N
95	2021-11-03 01:29:22	ACTIVE	2021-11-03 01:29:22	area.ano-koufonisi	6	\N	f	\N
96	2021-11-04 01:29:22	ACTIVE	2021-11-04 01:29:22	area.kato-koufonisi	6	\N	f	\N
97	2021-11-05 01:29:22	ACTIVE	2021-11-05 01:29:22	area.delos	6	\N	f	\N
98	2021-11-06 01:29:22	ACTIVE	2021-11-06 01:29:22	area.skyros	7	\N	f	\N
99	2021-11-07 01:29:22	ACTIVE	2021-11-07 01:29:22	area.skopelos	7	\N	f	\N
100	2021-11-08 01:29:22	ACTIVE	2021-11-08 01:29:22	area.alonissos	7	\N	f	\N
101	2021-11-09 01:29:22	ACTIVE	2021-11-09 01:29:22	area.skiathos	7	\N	f	\N
102	2021-11-10 01:29:22	ACTIVE	2021-11-10 01:29:22	area.kyra-panagia	7	\N	f	\N
103	2021-11-11 01:29:22	ACTIVE	2021-11-11 01:29:22	area.peristera	7	\N	f	\N
104	2021-11-12 01:29:22	ACTIVE	2021-11-12 01:29:22	area.gioura	7	\N	f	\N
18	2021-08-18 01:29:22	ACTIVE	2022-03-07 16:38:21.655	area.pserimos	2	\N	f	\N
\.


--
-- Data for Name: skp_area_group; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_area_group (id, inserted_at, status, updated_at, code) FROM stdin;
1	2021-08-01 01:29:22	ACTIVE	2021-08-01 01:29:22	area.group.main-land
2	2021-08-02 01:29:22	ACTIVE	2021-08-02 01:29:22	area.group.dodecanese
3	2021-08-03 01:29:22	ACTIVE	2021-08-03 01:29:22	area.group.ionian
4	2021-08-04 01:29:22	ACTIVE	2021-08-04 01:29:22	area.group.northern-greece
5	2021-08-05 01:29:22	ACTIVE	2021-08-05 01:29:22	area.group.saronic
6	2021-08-06 01:29:22	ACTIVE	2021-08-06 01:29:22	area.group.cyclades
7	2021-08-07 01:29:22	ACTIVE	2021-08-07 01:29:22	area.group.sporades
8	2021-08-07 01:29:22	ACTIVE	2021-08-07 01:29:22	area.group.crete
9	2021-08-07 01:29:22	ACTIVE	2021-08-07 01:29:22	area.group.peloponnese
\.


--
-- Data for Name: skp_availability; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_availability (id, inserted_at, status, updated_at, max_days, min_days, require_approval, crew_fk) FROM stdin;
2	2023-10-24 19:18:47.3	AVAILABLE	2023-10-24 19:18:47.309	\N	\N	t	1
\.


--
-- Data for Name: skp_availability_date; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_availability_date (id, date, availability_period_fk) FROM stdin;
2	2023-10-29 00:00:00	2
3	2023-10-30 00:00:00	2
4	2023-10-26 00:00:00	2
5	2023-10-28 00:00:00	2
6	2023-10-25 00:00:00	2
7	2023-10-27 00:00:00	2
8	2023-10-31 00:00:00	2
9	2023-10-24 00:00:00	2
\.


--
-- Data for Name: skp_availability_period; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_availability_period (id, inserted_at, status, updated_at, amount, availability_fk) FROM stdin;
2	2023-10-24 19:18:47.307	AVAILABLE	2023-10-24 19:18:47.307	3400	2
\.


--
-- Data for Name: skp_company_details; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_company_details (id, inserted_at, status, updated_at, address, address2, brand_name, city, director_name, email, phone_dial_code, phone_raw_value, phone_value, registered_name, state, vat_code, vat_number, website, zip, country_fk, logo_fk, user_fk) FROM stdin;
\.


--
-- Data for Name: skp_country; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_country (id, inserted_at, status, updated_at, iso, name) FROM stdin;
\.


--
-- Data for Name: skp_crew; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_crew (id, inserted_at, status, updated_at, bio, birthday, phone_dial_code, phone_raw_value, phone_value, company_fk) FROM stdin;
1	2021-10-04 19:39:01.43	DRAFT	2021-10-04 20:08:07.721	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	\N	+30	\N	\N	\N
\.


--
-- Data for Name: skp_crew_area_group_assoc; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_crew_area_group_assoc (crew_fk, area_group_fk) FROM stdin;
\.


--
-- Data for Name: skp_crew_language_assoc; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_crew_language_assoc (crew_fk, language_fk) FROM stdin;
\.


--
-- Data for Name: skp_crew_licence_type_assoc; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_crew_licence_type_assoc (crew_fk, type) FROM stdin;
\.


--
-- Data for Name: skp_crew_qualification_assoc; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_crew_qualification_assoc (id, other, qualification_fk, crew_fk, photo_fk) FROM stdin;
\.


--
-- Data for Name: skp_crew_review_assoc; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_crew_review_assoc (crew_fk, review_fk) FROM stdin;
\.


--
-- Data for Name: skp_crew_tag_assoc; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_crew_tag_assoc (crew_fk, tag_fk) FROM stdin;
\.


--
-- Data for Name: skp_crew_type_assoc; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_crew_type_assoc (crew_fk, type) FROM stdin;
1	SKIPPER
\.


--
-- Data for Name: skp_email_template; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_email_template (id, inserted_at, status, updated_at, event, test_email, test_locale, test_params) FROM stdin;
2	\N	ACTIVE	2021-08-01 01:29:22.426	PASSWORD_FORGOT	\N	\N	\N
3	\N	ACTIVE	2021-08-01 01:29:22.426	PASSWORD_CHANGE	\N	\N	\N
1	\N	ACTIVE	2021-10-25 20:00:12.584	REGISTER	Stefanos.papagiannopoulos@gmail.com	en	[{"key":"name","value":"Stefanos"},{"key":"confirmationLink","value":"http://skippit.travel/"}]
4	2022-02-18 22:05:30.832	ACTIVE	2022-02-18 22:05:30.832	NEWSLETTER_SUBSCRIBE	\N	\N	\N
5	2022-02-18 22:05:51.286	ACTIVE	2022-02-18 22:05:51.286	NEWSLETTER_UNSUBSCRIBE	\N	\N	\N
\.


--
-- Data for Name: skp_email_translation; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_email_translation (id, inserted_at, status, updated_at, body, locale, subject, email_template_fk) FROM stdin;
2	\N	ACTIVE	\N	<span th:text="|Dear ${firstName},|"></span>\n<p>follow the link below to change your password:</p>\n<a th:href="${changePasswordLink}">Change password</a>\n<p>If it wasn't you, please ignore this email.</p>	en	Forgot Password	2
3	\N	ACTIVE	\N	<span th:text="'Dear ' + ${firstName} + ','"></span>\n<p>Your password was successfully changed.</p>	en	Password changed	3
1	\N	ACTIVE	\N	<span th:text="|Hi ${name},|"></span>\n<p>You have successfully created a Skippit account.</p>\n<p>Please click on the link below to verify your email address and complete your registration.</p>\n<a th:href="${confirmationLink}">Verify</a>\n<p>Team Skippit</p>	en	Verify email	1
4	\N	\N	\N	<span>Thanks bro!</span>\n<br />\n<a th:href="${unsubscribeLink}">Unsubscribe</a>	en	Skippit Newsletter Subscription	4
5	\N	\N	\N	<span>Why ma dude?</span>	en	Skippit unsubscribed from newsletter	5
\.


--
-- Data for Name: skp_file; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_file (id, inserted_at, status, updated_at, alt, caption, filename, original_filename, original_size, upload_type, crew_fk, user_details_fk, original_content_type, content_type) FROM stdin;
\.


--
-- Data for Name: skp_file_user_assoc; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_file_user_assoc (file_fk, user_fk) FROM stdin;
\.


--
-- Data for Name: skp_language; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_language (id, inserted_at, status, updated_at, code, description, iso) FROM stdin;
1	2021-08-01 01:29:21.889	ACTIVE	2021-08-01 01:29:21.889	lang.english	English	EN
2	2021-08-01 01:29:21.889	ACTIVE	2021-08-01 01:29:21.889	lang.greek	Greek	GR
3	2023-06-08 18:47:08.078	DISABLED	2023-06-08 19:07:17.58	lang.albanian	Albanian	AN
\.


--
-- Data for Name: skp_licence_type_assoc; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_licence_type_assoc (account_fk, type) FROM stdin;
\.


--
-- Data for Name: skp_nausys_sync; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_nausys_sync (id, inserted_at, status, updated_at) FROM stdin;
\.


--
-- Data for Name: skp_newsletter; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_newsletter (id, inserted_at, status, updated_at, email, crew_types, unsubscribe_token, type) FROM stdin;
\.


--
-- Data for Name: skp_order; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_order (id, inserted_at, status, updated_at, book_status, braintree_id, eurocents, date_from, date_to, crew_fk, user_fk, commission, vat, total) FROM stdin;
\.


--
-- Data for Name: skp_payout_option; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_payout_option (id, inserted_at, status, updated_at, bank_name, holder_name, iban, swift, type, user_fk) FROM stdin;
\.


--
-- Data for Name: skp_qualification; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_qualification (id, inserted_at, status, updated_at, country, title, type) FROM stdin;
1	2021-08-04 00:28:29.733856	ACTIVE	2021-08-04 00:28:29.733856	INT	International Certificate of Competence (ΙCC)	LICENCE
2	2021-08-04 00:28:29.733856	ACTIVE	2021-08-04 00:28:29.733856	UK	RYA/MCA Yachtmaster™ Ocean certificate of competence	LICENCE
3	2021-08-04 00:28:29.733856	ACTIVE	2021-08-04 00:28:29.733856	UK	RYA/MCA Yachtmaster™ Offshore certificate of competence	LICENCE
4	2021-08-04 00:28:29.733856	ACTIVE	2021-08-04 00:28:29.733856	UK	RYA/MCA Yachtmaster™ Coastal	LICENCE
5	2021-08-04 00:28:29.733856	ACTIVE	2021-08-04 00:28:29.733856	UK	RYA/MCA Day Skipper Practical certificate	LICENCE
6	2021-08-04 00:28:29.733856	ACTIVE	2021-08-04 00:28:29.733856	GR	GR Offshore Sailing Certification/Certificate	LICENCE
7	2021-08-04 00:28:29.733856	ACTIVE	2021-08-04 00:28:29.733856	UK	RYA/MCA Advanced Powerboat certificate of competence	LICENCE
8	2021-08-04 00:28:29.733856	ACTIVE	2021-08-04 00:28:29.733856	UK	RYA/MCA Powerboat Level 2 certificate	LICENCE
9	2021-08-04 00:28:29.733856	ACTIVE	2021-08-04 00:28:29.733856	UK	RYA/MCA Commercial Endorsement	LICENCE
10	2021-08-04 00:28:29.733856	ACTIVE	2021-08-04 00:28:29.733856	GR	GR motorboat Certificate/Certification	LICENCE
11	2021-08-04 00:28:29.733856	ACTIVE	2021-08-04 00:28:29.733856	INT	International Certificate of Competence (ΙCC)	LICENCE
12	2021-08-04 00:28:29.733856	ACTIVE	2021-08-04 00:28:29.733856	GR	Captain Class C΄	LICENCE
13	2021-08-04 00:28:29.733856	ACTIVE	2021-08-04 00:28:29.733856	GR	Captain Class Β΄ Certified by Hellenic Republic	LICENCE
14	2021-08-04 00:28:29.733856	ACTIVE	2021-08-04 00:28:29.733856	GR	Captain Class Α΄ Hellenic Republic Ministry Of  Maritime and Insular Policy Seafarers Training Directorate	LICENCE
15	2021-08-04 00:28:29.733856	ACTIVE	2021-08-04 00:28:29.733856	UK	RYA/MCA Commercial Endorsement	GENERIC
16	2021-08-04 00:28:29.733856	ACTIVE	2021-08-04 00:28:29.733856	UK	RYA/MCA Day Skipper shorebased certificate	GENERIC
17	2021-08-04 00:28:29.733856	ACTIVE	2021-08-04 00:28:29.733856	UK	RYA/MCA Yachtmaster™ Ocean shorebased certificate	GENERIC
18	2021-08-04 00:28:29.733856	ACTIVE	2021-08-04 00:28:29.733856	UK	RYA/MCA Marine Radio Short Range certificate	GENERIC
19	2021-08-04 00:28:29.733856	ACTIVE	2021-08-04 00:28:29.733856	UK	RYA/MCA Basic Sea Survival certificate	GENERIC
20	2021-08-04 00:28:29.733856	ACTIVE	2021-08-04 00:28:29.733856	UK	RYA/MCA First Aid certificate	GENERIC
21	2021-08-04 00:28:29.733856	ACTIVE	2021-08-04 00:28:29.733856	UK	RYA/MCA Diesel Engine certificate	GENERIC
22	2021-08-04 00:28:29.733856	ACTIVE	2021-08-04 00:28:29.733856	INT	STCW  Basic Safety Training 	GENERIC
\.


--
-- Data for Name: skp_refresh_token; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_refresh_token (token, expiration, user_fk) FROM stdin;
3254c1b5-282b-4648-8768-cbb46b17102c	2023-12-08 15:19:05.916332	2
\.


--
-- Data for Name: skp_review; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_review (id, inserted_at, status, updated_at, description, rating, user_fk) FROM stdin;
\.


--
-- Data for Name: skp_role; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_role (id, inserted_at, status, updated_at, code, description) FROM stdin;
1	2021-08-01 01:29:21.207	ACTIVE	2021-08-01 01:29:21.207	role.admin	Admin
2	2021-08-01 01:29:21.207	ACTIVE	2021-08-01 01:29:21.207	role.business	Business
3	2021-08-01 01:29:21.207	ACTIVE	2021-08-01 01:29:21.207	role.user	User
\.


--
-- Data for Name: skp_role_permission_assoc; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_role_permission_assoc (role_fk, permission) FROM stdin;
1	ADMIN_AUTHORITY
2	BUSINESS_AUTHORITY
3	USER_AUTHORITY
\.


--
-- Data for Name: skp_tag; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_tag (id, inserted_at, status, updated_at, title) FROM stdin;
1	\N	ACTIVE	2023-07-05 19:05:06.696	Party
2	\N	ACTIVE	2023-07-05 19:05:06.713	Relax
3	\N	ACTIVE	2023-07-05 19:05:06.713	Adventure
4	\N	ACTIVE	2023-07-05 19:05:06.713	Night Sailing
\.


--
-- Data for Name: skp_user; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_user (id, inserted_at, status, updated_at, confirmation_token, email, facebook_email, facebook_id, google_email, google_id, password, twitter_email, twitter_id, forgot_password_token, last_login, password_last_changed, user_details_fk) FROM stdin;
1	2021-10-01 17:00:54.637	ACTIVE	2023-10-24 19:15:47.381	\N	admin@skippit.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	2023-10-24 19:15:47.365	2021-08-01 00:00:00	1
3	2021-10-01 17:00:54.637	ACTIVE	2023-07-05 19:15:21.38	\N	user@skippit.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	2023-07-05 19:15:21.362	2021-08-01 00:00:00	3
2	2021-10-01 17:00:54.637	ACTIVE	2023-12-01 15:14:03.845	\N	business@skippit.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	2023-12-01 15:14:03.83	2021-08-01 00:00:00	2
\.


--
-- Data for Name: skp_user_crew_assoc; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_user_crew_assoc (crew_fk, user_fk) FROM stdin;
1	2
\.


--
-- Data for Name: skp_user_details; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_user_details (id, inserted_at, status, updated_at, birthdate, first_name, last_name) FROM stdin;
1	2021-08-01 01:29:22.195	ACTIVE	2021-08-01 01:29:22.195	\N	Admin	Adminopoulos
2	2021-08-01 01:29:22.195	ACTIVE	2021-08-01 01:29:22.195	\N	Business	Businessopoulos
3	2021-08-01 01:29:22.195	ACTIVE	2021-10-04 19:33:49.216	\N	User	Useropoulos
\.


--
-- Data for Name: skp_user_role_assoc; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_user_role_assoc (role_fk, user_fk) FROM stdin;
1	1
2	2
3	3
\.


--
-- Name: skp_area_group_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.skp_area_group_seq', 9, true);


--
-- Name: skp_area_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.skp_area_seq', 104, true);


--
-- Name: skp_availability_date_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.skp_availability_date_seq', 51, true);


--
-- Name: skp_availability_period_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.skp_availability_period_seq', 51, true);


--
-- Name: skp_availability_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.skp_availability_seq', 51, true);


--
-- Name: skp_company_details_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.skp_company_details_seq', 1, false);


--
-- Name: skp_crew_qualification_assoc_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.skp_crew_qualification_assoc_seq', 1, false);


--
-- Name: skp_crew_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.skp_crew_seq', 286, true);


--
-- Name: skp_email_template_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.skp_email_template_seq', 5, true);


--
-- Name: skp_email_translation_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.skp_email_translation_seq', 5, true);


--
-- Name: skp_file_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.skp_file_seq', 1, true);


--
-- Name: skp_language_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.skp_language_seq', 52, true);


--
-- Name: skp_licence_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.skp_licence_seq', 14, true);


--
-- Name: skp_nausys_sync_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.skp_nausys_sync_seq', 1, true);


--
-- Name: skp_newsletter_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.skp_newsletter_seq', 1, true);


--
-- Name: skp_order_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.skp_order_seq', 1, true);


--
-- Name: skp_payout_option_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.skp_payout_option_seq', 5, true);


--
-- Name: skp_permission_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.skp_permission_seq', 1, false);


--
-- Name: skp_qualification_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.skp_qualification_seq', 22, true);


--
-- Name: skp_refresh_token_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.skp_refresh_token_seq', 1, false);


--
-- Name: skp_review_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.skp_review_seq', 1, false);


--
-- Name: skp_role_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.skp_role_seq', 3, true);


--
-- Name: skp_tag_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.skp_tag_seq', 4, true);


--
-- Name: skp_user_details_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.skp_user_details_seq', 3, true);


--
-- Name: skp_user_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.skp_user_seq', 3, true);


--
-- Name: nss_charter_base nss_charter_base_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_charter_base
    ADD CONSTRAINT nss_charter_base_pkey PRIMARY KEY (nausys_id);


--
-- Name: nss_charter_company nss_charter_company_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_charter_company
    ADD CONSTRAINT nss_charter_company_pkey PRIMARY KEY (nausys_id);


--
-- Name: nss_country nss_country_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_country
    ADD CONSTRAINT nss_country_pkey PRIMARY KEY (nausys_id);


--
-- Name: nss_equipment_category nss_equipment_category_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_equipment_category
    ADD CONSTRAINT nss_equipment_category_pkey PRIMARY KEY (nausys_id);


--
-- Name: nss_equipment nss_equipment_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_equipment
    ADD CONSTRAINT nss_equipment_pkey PRIMARY KEY (nausys_id);


--
-- Name: nss_extra_service nss_extra_service_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_extra_service
    ADD CONSTRAINT nss_extra_service_pkey PRIMARY KEY (nausys_id);


--
-- Name: nss_location nss_location_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_location
    ADD CONSTRAINT nss_location_pkey PRIMARY KEY (nausys_id);


--
-- Name: nss_price_measure nss_price_measure_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_price_measure
    ADD CONSTRAINT nss_price_measure_pkey PRIMARY KEY (nausys_id);


--
-- Name: nss_region nss_region_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_region
    ADD CONSTRAINT nss_region_pkey PRIMARY KEY (nausys_id);


--
-- Name: nss_sail_type nss_sail_type_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_sail_type
    ADD CONSTRAINT nss_sail_type_pkey PRIMARY KEY (nausys_id);


--
-- Name: nss_season_location_assoc nss_season_location_assoc_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_season_location_assoc
    ADD CONSTRAINT nss_season_location_assoc_pkey PRIMARY KEY (location_fk, season_fk);


--
-- Name: nss_season nss_season_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_season
    ADD CONSTRAINT nss_season_pkey PRIMARY KEY (nausys_id);


--
-- Name: nss_steering_type nss_steering_type_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_steering_type
    ADD CONSTRAINT nss_steering_type_pkey PRIMARY KEY (nausys_id);


--
-- Name: nss_yacht_additional_equipment_price nss_yacht_additional_equipment_price_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht_additional_equipment_price
    ADD CONSTRAINT nss_yacht_additional_equipment_price_pkey PRIMARY KEY (nausys_id);


--
-- Name: nss_yacht_builder nss_yacht_builder_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht_builder
    ADD CONSTRAINT nss_yacht_builder_pkey PRIMARY KEY (nausys_id);


--
-- Name: nss_yacht_category nss_yacht_category_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht_category
    ADD CONSTRAINT nss_yacht_category_pkey PRIMARY KEY (nausys_id);


--
-- Name: nss_yacht_equipment_assoc nss_yacht_equipment_assoc_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht_equipment_assoc
    ADD CONSTRAINT nss_yacht_equipment_assoc_pkey PRIMARY KEY (nausys_id);


--
-- Name: nss_yacht_model nss_yacht_model_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht_model
    ADD CONSTRAINT nss_yacht_model_pkey PRIMARY KEY (nausys_id);


--
-- Name: nss_yacht nss_yacht_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht
    ADD CONSTRAINT nss_yacht_pkey PRIMARY KEY (nausys_id);


--
-- Name: nss_yacht_price nss_yacht_price_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht_price
    ADD CONSTRAINT nss_yacht_price_pkey PRIMARY KEY (nausys_id);


--
-- Name: nss_yacht_season nss_yacht_season_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht_season
    ADD CONSTRAINT nss_yacht_season_pkey PRIMARY KEY (charter_base_fk, location_fk, season_fk, yacht_fk);


--
-- Name: nss_yacht_service_price nss_yacht_service_price_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht_service_price
    ADD CONSTRAINT nss_yacht_service_price_pkey PRIMARY KEY (nausys_id);


--
-- Name: skp_area_group skp_area_group_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_area_group
    ADD CONSTRAINT skp_area_group_pkey PRIMARY KEY (id);


--
-- Name: skp_area skp_area_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_area
    ADD CONSTRAINT skp_area_pkey PRIMARY KEY (id);


--
-- Name: skp_availability_date skp_availability_date_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_availability_date
    ADD CONSTRAINT skp_availability_date_pkey PRIMARY KEY (id);


--
-- Name: skp_availability_period skp_availability_period_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_availability_period
    ADD CONSTRAINT skp_availability_period_pkey PRIMARY KEY (id);


--
-- Name: skp_availability skp_availability_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_availability
    ADD CONSTRAINT skp_availability_pkey PRIMARY KEY (id);


--
-- Name: skp_company_details skp_company_details_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_company_details
    ADD CONSTRAINT skp_company_details_pkey PRIMARY KEY (id);


--
-- Name: skp_country skp_country_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_country
    ADD CONSTRAINT skp_country_pkey PRIMARY KEY (id);


--
-- Name: skp_crew_area_group_assoc skp_crew_area_group_assoc_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew_area_group_assoc
    ADD CONSTRAINT skp_crew_area_group_assoc_pkey PRIMARY KEY (crew_fk, area_group_fk);


--
-- Name: skp_crew_language_assoc skp_crew_language_assoc_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew_language_assoc
    ADD CONSTRAINT skp_crew_language_assoc_pkey PRIMARY KEY (crew_fk, language_fk);


--
-- Name: skp_crew_licence_type_assoc skp_crew_licence_type_assoc_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew_licence_type_assoc
    ADD CONSTRAINT skp_crew_licence_type_assoc_pkey PRIMARY KEY (crew_fk, type);


--
-- Name: skp_crew skp_crew_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew
    ADD CONSTRAINT skp_crew_pkey PRIMARY KEY (id);


--
-- Name: skp_crew_qualification_assoc skp_crew_qualification_assoc_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew_qualification_assoc
    ADD CONSTRAINT skp_crew_qualification_assoc_pkey PRIMARY KEY (id);


--
-- Name: skp_crew_review_assoc skp_crew_review_assoc_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew_review_assoc
    ADD CONSTRAINT skp_crew_review_assoc_pkey PRIMARY KEY (crew_fk, review_fk);


--
-- Name: skp_crew_tag_assoc skp_crew_tag_assoc_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew_tag_assoc
    ADD CONSTRAINT skp_crew_tag_assoc_pkey PRIMARY KEY (crew_fk, tag_fk);


--
-- Name: skp_crew_type_assoc skp_crew_type_assoc_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew_type_assoc
    ADD CONSTRAINT skp_crew_type_assoc_pkey PRIMARY KEY (crew_fk, type);


--
-- Name: skp_email_template skp_email_template_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_email_template
    ADD CONSTRAINT skp_email_template_pkey PRIMARY KEY (id);


--
-- Name: skp_email_translation skp_email_translation_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_email_translation
    ADD CONSTRAINT skp_email_translation_pkey PRIMARY KEY (id);


--
-- Name: skp_file skp_file_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_file
    ADD CONSTRAINT skp_file_pkey PRIMARY KEY (id);


--
-- Name: skp_file_user_assoc skp_file_user_assoc_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_file_user_assoc
    ADD CONSTRAINT skp_file_user_assoc_pkey PRIMARY KEY (file_fk, user_fk);


--
-- Name: skp_language skp_language_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_language
    ADD CONSTRAINT skp_language_pkey PRIMARY KEY (id);


--
-- Name: skp_licence_type_assoc skp_licence_type_assoc_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_licence_type_assoc
    ADD CONSTRAINT skp_licence_type_assoc_pkey PRIMARY KEY (account_fk, type);


--
-- Name: skp_nausys_sync skp_nausys_sync_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_nausys_sync
    ADD CONSTRAINT skp_nausys_sync_pkey PRIMARY KEY (id);


--
-- Name: skp_newsletter skp_newsletter_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_newsletter
    ADD CONSTRAINT skp_newsletter_pkey PRIMARY KEY (id);


--
-- Name: skp_newsletter skp_newsletter_unique_email; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_newsletter
    ADD CONSTRAINT skp_newsletter_unique_email UNIQUE (email);


--
-- Name: skp_order skp_order_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_order
    ADD CONSTRAINT skp_order_pkey PRIMARY KEY (id);


--
-- Name: skp_payout_option skp_payout_option_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_payout_option
    ADD CONSTRAINT skp_payout_option_pkey PRIMARY KEY (id);


--
-- Name: skp_qualification skp_qualification_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_qualification
    ADD CONSTRAINT skp_qualification_pkey PRIMARY KEY (id);


--
-- Name: skp_refresh_token skp_refresh_token_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_refresh_token
    ADD CONSTRAINT skp_refresh_token_pkey PRIMARY KEY (token);


--
-- Name: skp_review skp_review_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_review
    ADD CONSTRAINT skp_review_pkey PRIMARY KEY (id);


--
-- Name: skp_role_permission_assoc skp_role_permission_assoc_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_role_permission_assoc
    ADD CONSTRAINT skp_role_permission_assoc_pkey PRIMARY KEY (role_fk, permission);


--
-- Name: skp_role skp_role_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_role
    ADD CONSTRAINT skp_role_pkey PRIMARY KEY (id);


--
-- Name: skp_tag skp_tag_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_tag
    ADD CONSTRAINT skp_tag_pkey PRIMARY KEY (id);


--
-- Name: skp_user_crew_assoc skp_user_crew_assoc_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_user_crew_assoc
    ADD CONSTRAINT skp_user_crew_assoc_pkey PRIMARY KEY (crew_fk, user_fk);


--
-- Name: skp_user_details skp_user_details_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_user_details
    ADD CONSTRAINT skp_user_details_pkey PRIMARY KEY (id);


--
-- Name: skp_user skp_user_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_user
    ADD CONSTRAINT skp_user_pkey PRIMARY KEY (id);


--
-- Name: skp_user_role_assoc skp_user_role_assoc_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_user_role_assoc
    ADD CONSTRAINT skp_user_role_assoc_pkey PRIMARY KEY (user_fk, role_fk);


--
-- Name: skp_user uk8rsssqvxt1b7hlru2vknw0msq; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_user
    ADD CONSTRAINT uk8rsssqvxt1b7hlru2vknw0msq UNIQUE (email);


--
-- Name: skp_tag uk_jxbtutroa2qjfb3oc6nk3tc5l; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_tag
    ADD CONSTRAINT uk_jxbtutroa2qjfb3oc6nk3tc5l UNIQUE (title);


--
-- Name: area_area_group_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX area_area_group_fk_idx ON public.skp_area USING btree (area_group_fk);


--
-- Name: area_group_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX area_group_id_idx ON public.skp_area_group USING btree (id);


--
-- Name: area_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX area_id_idx ON public.skp_area USING btree (id);


--
-- Name: availability_crew_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX availability_crew_fk_idx ON public.skp_availability USING btree (crew_fk);


--
-- Name: availability_date_availability_period_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX availability_date_availability_period_fk_idx ON public.skp_availability_date USING btree (availability_period_fk);


--
-- Name: availability_date_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX availability_date_idx ON public.skp_availability_date USING btree (id);


--
-- Name: availability_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX availability_id_idx ON public.skp_availability USING btree (id);


--
-- Name: availability_period_availability_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX availability_period_availability_fk_idx ON public.skp_availability_period USING btree (availability_fk);


--
-- Name: availability_period_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX availability_period_id_idx ON public.skp_availability_period USING btree (id);


--
-- Name: charter_base_company_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX charter_base_company_fk_idx ON public.nss_charter_base USING btree (location_fk, company_fk);


--
-- Name: charter_base_nausys_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX charter_base_nausys_id_idx ON public.nss_charter_base USING btree (nausys_id);


--
-- Name: charter_company_country_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX charter_company_country_fk_idx ON public.nss_charter_company USING btree (country_fk);


--
-- Name: charter_company_nausys_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX charter_company_nausys_id_idx ON public.nss_charter_company USING btree (nausys_id);


--
-- Name: company_details_country_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX company_details_country_fk_idx ON public.skp_company_details USING btree (country_fk);


--
-- Name: company_details_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX company_details_id_idx ON public.skp_company_details USING btree (id);


--
-- Name: company_details_logo_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX company_details_logo_fk_idx ON public.skp_company_details USING btree (logo_fk);


--
-- Name: company_details_user_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX company_details_user_fk_idx ON public.skp_company_details USING btree (user_fk);


--
-- Name: country_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX country_id_idx ON public.skp_country USING btree (id);


--
-- Name: country_nausys_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX country_nausys_id_idx ON public.nss_country USING btree (nausys_id);


--
-- Name: crew_area_group_assoc_area_group_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX crew_area_group_assoc_area_group_fk_idx ON public.skp_crew_area_group_assoc USING btree (area_group_fk);


--
-- Name: crew_area_group_assoc_crew_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX crew_area_group_assoc_crew_fk_idx ON public.skp_crew_area_group_assoc USING btree (crew_fk);


--
-- Name: crew_area_group_assoc_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX crew_area_group_assoc_idx ON public.skp_crew_area_group_assoc USING btree (crew_fk, area_group_fk);


--
-- Name: crew_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX crew_id_idx ON public.skp_crew USING btree (id);


--
-- Name: crew_language_assoc_crew_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX crew_language_assoc_crew_fk_idx ON public.skp_crew_language_assoc USING btree (crew_fk);


--
-- Name: crew_language_assoc_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX crew_language_assoc_idx ON public.skp_crew_language_assoc USING btree (crew_fk, language_fk);


--
-- Name: crew_language_assoc_language_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX crew_language_assoc_language_fk_idx ON public.skp_crew_language_assoc USING btree (language_fk);


--
-- Name: crew_licence_type_assoc_crew_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX crew_licence_type_assoc_crew_fk_idx ON public.skp_crew_licence_type_assoc USING btree (crew_fk);


--
-- Name: crew_qualification_assoc_crew_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX crew_qualification_assoc_crew_fk_idx ON public.skp_crew_qualification_assoc USING btree (crew_fk);


--
-- Name: crew_qualification_assoc_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX crew_qualification_assoc_id_idx ON public.skp_crew_qualification_assoc USING btree (id);


--
-- Name: crew_qualification_assoc_photo_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX crew_qualification_assoc_photo_fk_idx ON public.skp_crew_qualification_assoc USING btree (photo_fk);


--
-- Name: crew_qualification_assoc_qualification_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX crew_qualification_assoc_qualification_fk_idx ON public.skp_crew_qualification_assoc USING btree (qualification_fk);


--
-- Name: crew_review_assoc_crew_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX crew_review_assoc_crew_fk_idx ON public.skp_crew_review_assoc USING btree (crew_fk);


--
-- Name: crew_review_assoc_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX crew_review_assoc_id_idx ON public.skp_crew_review_assoc USING btree (crew_fk, review_fk);


--
-- Name: crew_review_assoc_review_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX crew_review_assoc_review_fk_idx ON public.skp_crew_review_assoc USING btree (review_fk);


--
-- Name: crew_tag_assoc_crew_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX crew_tag_assoc_crew_fk_idx ON public.skp_crew_tag_assoc USING btree (crew_fk);


--
-- Name: crew_tag_assoc_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX crew_tag_assoc_id_idx ON public.skp_crew_tag_assoc USING btree (crew_fk, tag_fk);


--
-- Name: crew_tag_assoc_tag_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX crew_tag_assoc_tag_fk_idx ON public.skp_crew_tag_assoc USING btree (tag_fk);


--
-- Name: crew_type_assoc_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX crew_type_assoc_idx ON public.skp_crew_type_assoc USING btree (crew_fk);


--
-- Name: email_template_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX email_template_id_idx ON public.skp_email_template USING btree (id);


--
-- Name: email_translation_email_template_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX email_translation_email_template_fk_idx ON public.skp_email_translation USING btree (email_template_fk);


--
-- Name: email_translation_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX email_translation_id_idx ON public.skp_email_translation USING btree (id);


--
-- Name: equipment_category_nausysid_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX equipment_category_nausysid_idx ON public.nss_equipment_category USING btree (nausys_id);


--
-- Name: equipment_nausysid_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX equipment_nausysid_idx ON public.nss_equipment USING btree (nausys_id);


--
-- Name: extra_service_nausys_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX extra_service_nausys_id_idx ON public.nss_extra_service USING btree (nausys_id);


--
-- Name: file_crew_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX file_crew_fk_idx ON public.skp_file USING btree (crew_fk);


--
-- Name: file_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX file_id_idx ON public.skp_file USING btree (id);


--
-- Name: file_user_assoc_file_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX file_user_assoc_file_fk_idx ON public.skp_file_user_assoc USING btree (file_fk);


--
-- Name: file_user_assoc_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX file_user_assoc_idx ON public.skp_file_user_assoc USING btree (file_fk, user_fk);


--
-- Name: file_user_assoc_user_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX file_user_assoc_user_fk_idx ON public.skp_file_user_assoc USING btree (user_fk);


--
-- Name: file_user_details_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX file_user_details_fk_idx ON public.skp_file USING btree (user_details_fk);


--
-- Name: language_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX language_id_idx ON public.skp_language USING btree (id);


--
-- Name: location_nausys_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX location_nausys_id_idx ON public.nss_location USING btree (nausys_id);


--
-- Name: location_region_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX location_region_fk_idx ON public.nss_location USING btree (region_fk);


--
-- Name: nausys_sync_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX nausys_sync_id_idx ON public.skp_nausys_sync USING btree (id);


--
-- Name: order_crew_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX order_crew_fk_idx ON public.skp_order USING btree (crew_fk);


--
-- Name: order_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX order_id_idx ON public.skp_order USING btree (id);


--
-- Name: order_user_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX order_user_fk_idx ON public.skp_order USING btree (user_fk);


--
-- Name: payout_option_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX payout_option_id_idx ON public.skp_payout_option USING btree (id);


--
-- Name: price_measure_nausys_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX price_measure_nausys_id_idx ON public.nss_price_measure USING btree (nausys_id);


--
-- Name: qualification_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX qualification_id_idx ON public.skp_qualification USING btree (id);


--
-- Name: refresh_token_token_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX refresh_token_token_idx ON public.skp_refresh_token USING btree (token);


--
-- Name: refresh_token_user_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX refresh_token_user_fk_idx ON public.skp_refresh_token USING btree (user_fk);


--
-- Name: region_country_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX region_country_fk_idx ON public.nss_region USING btree (country_fk);


--
-- Name: region_nausys_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX region_nausys_id_idx ON public.nss_region USING btree (nausys_id);


--
-- Name: review_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX review_id_idx ON public.skp_review USING btree (id);


--
-- Name: review_user_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX review_user_fk_idx ON public.skp_review USING btree (user_fk);


--
-- Name: role_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX role_id_idx ON public.skp_role USING btree (id);


--
-- Name: role_permission_assoc_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX role_permission_assoc_id_idx ON public.skp_role_permission_assoc USING btree (role_fk);


--
-- Name: role_permission_assoc_role_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX role_permission_assoc_role_fk_idx ON public.skp_role_permission_assoc USING btree (role_fk);


--
-- Name: sail_type_nausys_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX sail_type_nausys_id_idx ON public.nss_sail_type USING btree (nausys_id);


--
-- Name: season_company_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX season_company_fk_idx ON public.nss_season USING btree (company_fk);


--
-- Name: season_location_assoc_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX season_location_assoc_idx ON public.nss_season_location_assoc USING btree (season_fk, location_fk);


--
-- Name: season_location_assoc_location_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX season_location_assoc_location_fk_idx ON public.nss_season_location_assoc USING btree (location_fk);


--
-- Name: season_location_assoc_season_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX season_location_assoc_season_fk_idx ON public.nss_season_location_assoc USING btree (season_fk);


--
-- Name: season_nausys_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX season_nausys_id_idx ON public.nss_season USING btree (nausys_id);


--
-- Name: skp_newsletter_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX skp_newsletter_id_idx ON public.skp_newsletter USING btree (id);


--
-- Name: steering_type_nausys_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX steering_type_nausys_id_idx ON public.nss_steering_type USING btree (nausys_id);


--
-- Name: tag_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX tag_id_idx ON public.skp_tag USING btree (id);


--
-- Name: user_crew_assoc_crew_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX user_crew_assoc_crew_fk_idx ON public.skp_user_crew_assoc USING btree (crew_fk);


--
-- Name: user_crew_assoc_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX user_crew_assoc_idx ON public.skp_user_crew_assoc USING btree (user_fk, crew_fk);


--
-- Name: user_crew_assoc_user_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX user_crew_assoc_user_fk_idx ON public.skp_user_crew_assoc USING btree (user_fk);


--
-- Name: user_details_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX user_details_id_idx ON public.skp_user_details USING btree (id);


--
-- Name: user_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX user_id_idx ON public.skp_user USING btree (id);


--
-- Name: user_login_user_details_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX user_login_user_details_fk_idx ON public.skp_user USING btree (user_details_fk);


--
-- Name: user_role_assoc_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX user_role_assoc_id_idx ON public.skp_user_role_assoc USING btree (user_fk, role_fk);


--
-- Name: user_role_assoc_role_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX user_role_assoc_role_fk_idx ON public.skp_user_role_assoc USING btree (role_fk);


--
-- Name: user_role_assoc_user_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX user_role_assoc_user_fk_idx ON public.skp_user_role_assoc USING btree (user_fk);


--
-- Name: yacht_additional_equipment_price_equipment_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX yacht_additional_equipment_price_equipment_fk_idx ON public.nss_yacht_additional_equipment_price USING btree (equipment_fk);


--
-- Name: yacht_additional_equipment_price_nausys_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX yacht_additional_equipment_price_nausys_id_idx ON public.nss_yacht_additional_equipment_price USING btree (nausys_id);


--
-- Name: yacht_additional_equipment_price_price_measure_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX yacht_additional_equipment_price_price_measure_fk_idx ON public.nss_yacht_additional_equipment_price USING btree (price_measure_fk);


--
-- Name: yacht_additional_equipment_price_yacht_season_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX yacht_additional_equipment_price_yacht_season_idx ON public.nss_yacht_additional_equipment_price USING btree (yacht_fk, season_fk, charter_base_fk, location_fk);


--
-- Name: yacht_base_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX yacht_base_fk_idx ON public.nss_yacht USING btree (base_fk);


--
-- Name: yacht_builder_nausys_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX yacht_builder_nausys_id_idx ON public.nss_yacht_builder USING btree (nausys_id);


--
-- Name: yacht_category_nausys_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX yacht_category_nausys_id_idx ON public.nss_yacht_category USING btree (nausys_id);


--
-- Name: yacht_company_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX yacht_company_fk_idx ON public.nss_yacht USING btree (company_fk);


--
-- Name: yacht_equipment_assoc_equipment_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX yacht_equipment_assoc_equipment_fk_idx ON public.nss_yacht_equipment_assoc USING btree (equipment_fk);


--
-- Name: yacht_equipment_assoc_nausys_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX yacht_equipment_assoc_nausys_id_idx ON public.nss_yacht_equipment_assoc USING btree (nausys_id);


--
-- Name: yacht_equipment_assoc_yacht_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX yacht_equipment_assoc_yacht_fk_idx ON public.nss_yacht_equipment_assoc USING btree (yacht_fk);


--
-- Name: yacht_location_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX yacht_location_fk_idx ON public.nss_yacht USING btree (location_fk);


--
-- Name: yacht_model_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX yacht_model_fk_idx ON public.nss_yacht USING btree (model_fk);


--
-- Name: yacht_model_nausys_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX yacht_model_nausys_id_idx ON public.nss_yacht_model USING btree (nausys_id);


--
-- Name: yacht_nausys_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX yacht_nausys_id_idx ON public.nss_yacht USING btree (nausys_id);


--
-- Name: yacht_price_nausys_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX yacht_price_nausys_id_idx ON public.nss_yacht_price USING btree (nausys_id);


--
-- Name: yacht_price_yacht_season_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX yacht_price_yacht_season_idx ON public.nss_yacht_price USING btree (yacht_fk, season_fk, charter_base_fk, location_fk);


--
-- Name: yacht_sail_type_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX yacht_sail_type_fk_idx ON public.nss_yacht USING btree (sail_type_fk);


--
-- Name: yacht_season_charter_base_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX yacht_season_charter_base_fk_idx ON public.nss_yacht_season USING btree (charter_base_fk);


--
-- Name: yacht_season_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX yacht_season_idx ON public.nss_yacht_season USING btree (yacht_fk, season_fk, charter_base_fk, location_fk);


--
-- Name: yacht_season_location_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX yacht_season_location_fk_idx ON public.nss_yacht_season USING btree (location_fk);


--
-- Name: yacht_season_season_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX yacht_season_season_fk_idx ON public.nss_yacht_season USING btree (season_fk);


--
-- Name: yacht_season_yacht_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX yacht_season_yacht_fk_idx ON public.nss_yacht_season USING btree (yacht_fk);


--
-- Name: yacht_service_price_nausys_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX yacht_service_price_nausys_id_idx ON public.nss_yacht_service_price USING btree (nausys_id);


--
-- Name: yacht_service_price_price_measure_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX yacht_service_price_price_measure_fk_idx ON public.nss_yacht_service_price USING btree (price_measure_fk);


--
-- Name: yacht_service_price_service_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX yacht_service_price_service_fk_idx ON public.nss_yacht_service_price USING btree (service_fk);


--
-- Name: yacht_service_price_yacht_season_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX yacht_service_price_yacht_season_idx ON public.nss_yacht_service_price USING btree (yacht_fk, season_fk, charter_base_fk, location_fk);


--
-- Name: yacht_steering_type_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX yacht_steering_type_fk_idx ON public.nss_yacht USING btree (steering_type_fk);


--
-- Name: skp_crew_language_assoc fk1fr706t2oq72c8jp43t0pt1h7; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew_language_assoc
    ADD CONSTRAINT fk1fr706t2oq72c8jp43t0pt1h7 FOREIGN KEY (language_fk) REFERENCES public.skp_language(id);


--
-- Name: skp_company_details fk1rj8wjdj7y5wnui2d8wrdd3v9; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_company_details
    ADD CONSTRAINT fk1rj8wjdj7y5wnui2d8wrdd3v9 FOREIGN KEY (user_fk) REFERENCES public.skp_user(id);


--
-- Name: nss_yacht fk2j8c4x10f1817fldet00o60c0; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht
    ADD CONSTRAINT fk2j8c4x10f1817fldet00o60c0 FOREIGN KEY (sail_type_fk) REFERENCES public.nss_sail_type(nausys_id);


--
-- Name: nss_yacht_service_price fk2oivdllomonslv0rtlx85orye; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht_service_price
    ADD CONSTRAINT fk2oivdllomonslv0rtlx85orye FOREIGN KEY (charter_base_fk, location_fk, season_fk, yacht_fk) REFERENCES public.nss_yacht_season(charter_base_fk, location_fk, season_fk, yacht_fk);


--
-- Name: nss_charter_base fk2rycm2epf1re64vjk7cf2syvk; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_charter_base
    ADD CONSTRAINT fk2rycm2epf1re64vjk7cf2syvk FOREIGN KEY (company_fk) REFERENCES public.nss_charter_company(nausys_id);


--
-- Name: nss_yacht_additional_equipment_price fk3avnp8uni9nysxtfhymi60s54; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht_additional_equipment_price
    ADD CONSTRAINT fk3avnp8uni9nysxtfhymi60s54 FOREIGN KEY (charter_base_fk, location_fk, season_fk, yacht_fk) REFERENCES public.nss_yacht_season(charter_base_fk, location_fk, season_fk, yacht_fk);


--
-- Name: skp_availability_period fk3h7d51v4uev83jwsi9d8p7b4c; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_availability_period
    ADD CONSTRAINT fk3h7d51v4uev83jwsi9d8p7b4c FOREIGN KEY (availability_fk) REFERENCES public.skp_availability(id);


--
-- Name: nss_yacht_price fk3jodkje3972aow8hrk7ynefsb; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht_price
    ADD CONSTRAINT fk3jodkje3972aow8hrk7ynefsb FOREIGN KEY (charter_base_fk, location_fk, season_fk, yacht_fk) REFERENCES public.nss_yacht_season(charter_base_fk, location_fk, season_fk, yacht_fk);


--
-- Name: skp_crew fk3rkt2f8x0d94ovt6cdxog9a37; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew
    ADD CONSTRAINT fk3rkt2f8x0d94ovt6cdxog9a37 FOREIGN KEY (company_fk) REFERENCES public.skp_company_details(id);


--
-- Name: skp_company_details fk43apyffw2puem5te2jxnbbsxl; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_company_details
    ADD CONSTRAINT fk43apyffw2puem5te2jxnbbsxl FOREIGN KEY (country_fk) REFERENCES public.skp_country(id);


--
-- Name: nss_yacht fk4fpmerkyp96rxoahvqeaftcfu; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht
    ADD CONSTRAINT fk4fpmerkyp96rxoahvqeaftcfu FOREIGN KEY (company_fk) REFERENCES public.nss_charter_company(nausys_id);


--
-- Name: nss_charter_company fk4h37cipgm52ylh3w0gbabm8id; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_charter_company
    ADD CONSTRAINT fk4h37cipgm52ylh3w0gbabm8id FOREIGN KEY (country_fk) REFERENCES public.nss_country(nausys_id);


--
-- Name: nss_charter_base fk4oedqt9c9w1bd4m0tglxur3pl; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_charter_base
    ADD CONSTRAINT fk4oedqt9c9w1bd4m0tglxur3pl FOREIGN KEY (location_fk) REFERENCES public.nss_location(nausys_id);


--
-- Name: skp_crew_tag_assoc fk5nuy91rh48hwpb39cr6gxlf74; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew_tag_assoc
    ADD CONSTRAINT fk5nuy91rh48hwpb39cr6gxlf74 FOREIGN KEY (crew_fk) REFERENCES public.skp_crew(id);


--
-- Name: skp_company_details fk5wh4m8a2paq1dho8iufpw1fec; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_company_details
    ADD CONSTRAINT fk5wh4m8a2paq1dho8iufpw1fec FOREIGN KEY (logo_fk) REFERENCES public.skp_file(id);


--
-- Name: nss_season fk68edh1h3eulfm7hmjmj2udvdb; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_season
    ADD CONSTRAINT fk68edh1h3eulfm7hmjmj2udvdb FOREIGN KEY (company_fk) REFERENCES public.nss_charter_company(nausys_id);


--
-- Name: nss_yacht_additional_equipment_price fk6f1jlplekevdlge1yjrbnxdyw; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht_additional_equipment_price
    ADD CONSTRAINT fk6f1jlplekevdlge1yjrbnxdyw FOREIGN KEY (equipment_fk) REFERENCES public.nss_equipment(nausys_id);


--
-- Name: skp_crew_qualification_assoc fk6xigdl5m5j3snaalbmg18pgmc; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew_qualification_assoc
    ADD CONSTRAINT fk6xigdl5m5j3snaalbmg18pgmc FOREIGN KEY (qualification_fk) REFERENCES public.skp_qualification(id);


--
-- Name: skp_crew_licence_type_assoc fk701h23kuh6k4w2tudwua7nalj; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew_licence_type_assoc
    ADD CONSTRAINT fk701h23kuh6k4w2tudwua7nalj FOREIGN KEY (crew_fk) REFERENCES public.skp_crew(id);


--
-- Name: skp_user_crew_assoc fk7cftq0su30wf3v1eafislb70b; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_user_crew_assoc
    ADD CONSTRAINT fk7cftq0su30wf3v1eafislb70b FOREIGN KEY (user_fk) REFERENCES public.skp_user(id);


--
-- Name: skp_availability fk7ici9hhnoderqa2nj8h7ectig; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_availability
    ADD CONSTRAINT fk7ici9hhnoderqa2nj8h7ectig FOREIGN KEY (crew_fk) REFERENCES public.skp_crew(id);


--
-- Name: skp_crew_area_group_assoc fk7uyum7no9b78myj6nfp6dj76x; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew_area_group_assoc
    ADD CONSTRAINT fk7uyum7no9b78myj6nfp6dj76x FOREIGN KEY (crew_fk) REFERENCES public.skp_crew(id);


--
-- Name: nss_yacht_equipment_assoc fk87mqgv75w3bfp0je2dyywou52; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht_equipment_assoc
    ADD CONSTRAINT fk87mqgv75w3bfp0je2dyywou52 FOREIGN KEY (yacht_fk) REFERENCES public.nss_yacht(nausys_id);


--
-- Name: nss_equipment fk8em7uea2hqqhurjm1dopulh05; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_equipment
    ADD CONSTRAINT fk8em7uea2hqqhurjm1dopulh05 FOREIGN KEY (equipment_category_fk) REFERENCES public.nss_equipment_category(nausys_id);


--
-- Name: nss_yacht_season fk8m4jhgxi565teaqve781u5fqp; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht_season
    ADD CONSTRAINT fk8m4jhgxi565teaqve781u5fqp FOREIGN KEY (yacht_fk) REFERENCES public.nss_yacht(nausys_id);


--
-- Name: skp_file_user_assoc fk8mbatxl2cqfu874rb1r2w2li4; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_file_user_assoc
    ADD CONSTRAINT fk8mbatxl2cqfu874rb1r2w2li4 FOREIGN KEY (user_fk) REFERENCES public.skp_user(id);


--
-- Name: nss_yacht_season fk8nvqotlicb3t5nt9iy8mhjheg; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht_season
    ADD CONSTRAINT fk8nvqotlicb3t5nt9iy8mhjheg FOREIGN KEY (season_fk) REFERENCES public.nss_season(nausys_id);


--
-- Name: skp_crew_review_assoc fk936tbr002s1iw6qyg936j61ir; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew_review_assoc
    ADD CONSTRAINT fk936tbr002s1iw6qyg936j61ir FOREIGN KEY (review_fk) REFERENCES public.skp_review(id);


--
-- Name: nss_season_location_assoc fk9mw3xgkcldcsfn64ojds4w8u0; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_season_location_assoc
    ADD CONSTRAINT fk9mw3xgkcldcsfn64ojds4w8u0 FOREIGN KEY (season_fk) REFERENCES public.nss_season(nausys_id);


--
-- Name: skp_review fka1o88f01s1njvyhbf99e8v1cx; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_review
    ADD CONSTRAINT fka1o88f01s1njvyhbf99e8v1cx FOREIGN KEY (user_fk) REFERENCES public.skp_user(id);


--
-- Name: nss_yacht_equipment_assoc fkaeofmqj03vosy5x0gcqxj2bnh; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht_equipment_assoc
    ADD CONSTRAINT fkaeofmqj03vosy5x0gcqxj2bnh FOREIGN KEY (equipment_fk) REFERENCES public.nss_equipment(nausys_id);


--
-- Name: nss_yacht fkc8syrbso7j2knc7oncf0km9ry; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht
    ADD CONSTRAINT fkc8syrbso7j2knc7oncf0km9ry FOREIGN KEY (location_fk) REFERENCES public.nss_location(nausys_id);


--
-- Name: skp_crew_tag_assoc fkcff08vbi9v389w727s55pr0nv; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew_tag_assoc
    ADD CONSTRAINT fkcff08vbi9v389w727s55pr0nv FOREIGN KEY (tag_fk) REFERENCES public.skp_tag(id);


--
-- Name: skp_file fkcmpkqmr8c29489e3jvqpuetim; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_file
    ADD CONSTRAINT fkcmpkqmr8c29489e3jvqpuetim FOREIGN KEY (user_details_fk) REFERENCES public.skp_user_details(id);


--
-- Name: skp_email_translation fkcti4dkymgln6u5qskev33tbr0; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_email_translation
    ADD CONSTRAINT fkcti4dkymgln6u5qskev33tbr0 FOREIGN KEY (email_template_fk) REFERENCES public.skp_email_template(id);


--
-- Name: skp_crew_qualification_assoc fkcwhpkrbxkb7c45v4xsqdlixwr; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew_qualification_assoc
    ADD CONSTRAINT fkcwhpkrbxkb7c45v4xsqdlixwr FOREIGN KEY (crew_fk) REFERENCES public.skp_crew(id);


--
-- Name: skp_payout_option fkde94wbsc5k0r0vwkqu77pnsf4; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_payout_option
    ADD CONSTRAINT fkde94wbsc5k0r0vwkqu77pnsf4 FOREIGN KEY (user_fk) REFERENCES public.skp_user(id);


--
-- Name: nss_yacht fkdtwuclhptl3xmbxpm7jcdq5ef; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht
    ADD CONSTRAINT fkdtwuclhptl3xmbxpm7jcdq5ef FOREIGN KEY (model_fk) REFERENCES public.nss_yacht_model(nausys_id);


--
-- Name: skp_crew_language_assoc fkdwphf35l1ib1oj70bs26ql5kg; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew_language_assoc
    ADD CONSTRAINT fkdwphf35l1ib1oj70bs26ql5kg FOREIGN KEY (crew_fk) REFERENCES public.skp_crew(id);


--
-- Name: nss_location fkecl55bmossqw7rmqm04heg0s0; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_location
    ADD CONSTRAINT fkecl55bmossqw7rmqm04heg0s0 FOREIGN KEY (region_fk) REFERENCES public.nss_region(nausys_id);


--
-- Name: skp_file_user_assoc fkeyerval5djdtffslinu9coysw; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_file_user_assoc
    ADD CONSTRAINT fkeyerval5djdtffslinu9coysw FOREIGN KEY (file_fk) REFERENCES public.skp_file(id);


--
-- Name: nss_yacht fkf4ibv446h4wnxr8i4r39gl0kg; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht
    ADD CONSTRAINT fkf4ibv446h4wnxr8i4r39gl0kg FOREIGN KEY (steering_type_fk) REFERENCES public.nss_steering_type(nausys_id);


--
-- Name: skp_user_crew_assoc fkflujla0dq0pe0005spkb9o4tf; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_user_crew_assoc
    ADD CONSTRAINT fkflujla0dq0pe0005spkb9o4tf FOREIGN KEY (crew_fk) REFERENCES public.skp_crew(id);


--
-- Name: skp_order fkg5onpjnejrcs6pwa3rmrbkddr; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_order
    ADD CONSTRAINT fkg5onpjnejrcs6pwa3rmrbkddr FOREIGN KEY (crew_fk) REFERENCES public.skp_crew(id);


--
-- Name: nss_yacht_service_price fkgb3fs72jrquadc8g807k6kml; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht_service_price
    ADD CONSTRAINT fkgb3fs72jrquadc8g807k6kml FOREIGN KEY (service_fk) REFERENCES public.nss_extra_service(nausys_id);


--
-- Name: nss_yacht_season fkgcieumfi9svek60i3svfyx5br; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht_season
    ADD CONSTRAINT fkgcieumfi9svek60i3svfyx5br FOREIGN KEY (location_fk) REFERENCES public.nss_location(nausys_id);


--
-- Name: nss_region fkh4ybt9ui2w9wi6qaqolrvf87f; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_region
    ADD CONSTRAINT fkh4ybt9ui2w9wi6qaqolrvf87f FOREIGN KEY (country_fk) REFERENCES public.nss_country(nausys_id);


--
-- Name: skp_crew_area_group_assoc fkhhh2vigf17wb72pvyj70al6wl; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew_area_group_assoc
    ADD CONSTRAINT fkhhh2vigf17wb72pvyj70al6wl FOREIGN KEY (area_group_fk) REFERENCES public.skp_area_group(id);


--
-- Name: skp_role_permission_assoc fkionuxn4g1265cdevbke36lk56; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_role_permission_assoc
    ADD CONSTRAINT fkionuxn4g1265cdevbke36lk56 FOREIGN KEY (role_fk) REFERENCES public.skp_role(id);


--
-- Name: skp_crew_qualification_assoc fkj7s636vr03acnir15a88h9hou; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew_qualification_assoc
    ADD CONSTRAINT fkj7s636vr03acnir15a88h9hou FOREIGN KEY (photo_fk) REFERENCES public.skp_file(id);


--
-- Name: skp_user_role_assoc fkkf8mtp3hifukq4swdk53oh01v; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_user_role_assoc
    ADD CONSTRAINT fkkf8mtp3hifukq4swdk53oh01v FOREIGN KEY (role_fk) REFERENCES public.skp_role(id);


--
-- Name: skp_user_role_assoc fkklxqopi87vj9xyg2ivrbh2fus; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_user_role_assoc
    ADD CONSTRAINT fkklxqopi87vj9xyg2ivrbh2fus FOREIGN KEY (user_fk) REFERENCES public.skp_user(id);


--
-- Name: nss_yacht fkmbbqj0b9uoj5r3r66hbn903u5; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht
    ADD CONSTRAINT fkmbbqj0b9uoj5r3r66hbn903u5 FOREIGN KEY (base_fk) REFERENCES public.nss_charter_base(nausys_id);


--
-- Name: nss_yacht_service_price fkmqwm4sm8w5gscx8ask0s1o731; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht_service_price
    ADD CONSTRAINT fkmqwm4sm8w5gscx8ask0s1o731 FOREIGN KEY (price_measure_fk) REFERENCES public.nss_price_measure(nausys_id);


--
-- Name: nss_yacht_season fkn38tai7dwwcem7u34u5tga2rv; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht_season
    ADD CONSTRAINT fkn38tai7dwwcem7u34u5tga2rv FOREIGN KEY (charter_base_fk) REFERENCES public.nss_charter_base(nausys_id);


--
-- Name: skp_area fknfplkr6scvb24e04604mrd2ym; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_area
    ADD CONSTRAINT fknfplkr6scvb24e04604mrd2ym FOREIGN KEY (area_group_fk) REFERENCES public.skp_area_group(id);


--
-- Name: nss_season_location_assoc fknqsan749sa5tfo4fxkf3ly5oe; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_season_location_assoc
    ADD CONSTRAINT fknqsan749sa5tfo4fxkf3ly5oe FOREIGN KEY (location_fk) REFERENCES public.nss_location(nausys_id);


--
-- Name: nss_yacht_model fkoeodqjq9ryxc4lgr3bdnb2rk8; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht_model
    ADD CONSTRAINT fkoeodqjq9ryxc4lgr3bdnb2rk8 FOREIGN KEY (category_fk) REFERENCES public.nss_yacht_category(nausys_id);


--
-- Name: skp_user fkonf56vyany90yfgpa7w2hrin1; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_user
    ADD CONSTRAINT fkonf56vyany90yfgpa7w2hrin1 FOREIGN KEY (user_details_fk) REFERENCES public.skp_user_details(id);


--
-- Name: skp_refresh_token fkor94a3fb94v0qg5856edxjuyo; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_refresh_token
    ADD CONSTRAINT fkor94a3fb94v0qg5856edxjuyo FOREIGN KEY (user_fk) REFERENCES public.skp_user(id);


--
-- Name: nss_yacht_additional_equipment_price fkovwiy0r5lm0ebx0o0ak40v8cg; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht_additional_equipment_price
    ADD CONSTRAINT fkovwiy0r5lm0ebx0o0ak40v8cg FOREIGN KEY (price_measure_fk) REFERENCES public.nss_price_measure(nausys_id);


--
-- Name: skp_crew_review_assoc fkq29n90wrr5ykui6i8e1rgk39p; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew_review_assoc
    ADD CONSTRAINT fkq29n90wrr5ykui6i8e1rgk39p FOREIGN KEY (crew_fk) REFERENCES public.skp_crew(id);


--
-- Name: skp_availability_date fkqdh5equ2p2xytktmkdjo4uxlw; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_availability_date
    ADD CONSTRAINT fkqdh5equ2p2xytktmkdjo4uxlw FOREIGN KEY (availability_period_fk) REFERENCES public.skp_availability_period(id);


--
-- Name: skp_order fks4g0mtfn9rds1lw8d8wyidqon; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_order
    ADD CONSTRAINT fks4g0mtfn9rds1lw8d8wyidqon FOREIGN KEY (user_fk) REFERENCES public.skp_user(id);


--
-- Name: skp_crew_type_assoc fksldkftv13ink4gqsyl0o83pu3; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew_type_assoc
    ADD CONSTRAINT fksldkftv13ink4gqsyl0o83pu3 FOREIGN KEY (crew_fk) REFERENCES public.skp_crew(id);


--
-- Name: skp_file fktjs3v8ghoar7lx66r0dreecr7; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_file
    ADD CONSTRAINT fktjs3v8ghoar7lx66r0dreecr7 FOREIGN KEY (crew_fk) REFERENCES public.skp_crew(id);


--
-- Name: nss_yacht_model fkty3us62tn8lufqx44ky97hug; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht_model
    ADD CONSTRAINT fkty3us62tn8lufqx44ky97hug FOREIGN KEY (builder_fk) REFERENCES public.nss_yacht_builder(nausys_id);


--
-- PostgreSQL database dump complete
--

