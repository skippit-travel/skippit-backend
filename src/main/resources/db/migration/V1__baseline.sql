-- Baseline schema generated from the entity model on empty PostgreSQL 18.
-- The four indexes at the end exist on staging; Hibernate does not create them.

-- Name: msg_conversation; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.msg_conversation (
    id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    last_message_fk bigint,
    participant1_fk bigint,
    participant2_fk bigint,
    updated_at timestamp(6) without time zone
);


--
-- Name: msg_conversation_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.msg_conversation_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: msg_message; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.msg_message (
    conversation_fk bigint,
    id bigint NOT NULL,
    inserted_at timestamp(6) with time zone,
    sender_fk bigint,
    content text,
    status character varying(255),
    CONSTRAINT msg_message_status_check CHECK (((status)::text = ANY ((ARRAY['SENT'::character varying, 'DELIVERED'::character varying, 'READ'::character varying])::text[])))
);


--
-- Name: msg_message_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.msg_message_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: nss_charter_base; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.nss_charter_base (
    disabled boolean,
    latitude real,
    longitude real,
    secondary_base boolean,
    base_manager_id bigint,
    check_in_time timestamp(6) without time zone,
    check_out_time timestamp(6) without time zone,
    company_fk bigint,
    domain_id bigint,
    inserted_at timestamp(6) without time zone,
    location_fk bigint,
    nausys_id bigint NOT NULL,
    updated_at timestamp(6) without time zone,
    status character varying(255),
    CONSTRAINT nss_charter_base_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
);


--
-- Name: nss_charter_company; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.nss_charter_company (
    pac boolean,
    country_fk bigint,
    inserted_at timestamp(6) without time zone,
    nausys_id bigint NOT NULL,
    updated_at timestamp(6) without time zone,
    address character varying(255),
    city character varying(255),
    company_name character varying(255),
    email character varying(255),
    fax character varying(255),
    mobile character varying(255),
    name character varying(255),
    phone character varying(255),
    status character varying(255),
    vatcode character varying(255),
    web character varying(255),
    zip character varying(255),
    CONSTRAINT nss_charter_company_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
);


--
-- Name: nss_country; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.nss_country (
    inserted_at timestamp(6) without time zone,
    nausys_id bigint NOT NULL,
    updated_at timestamp(6) without time zone,
    code character varying(255),
    code2 character varying(255),
    status character varying(255),
    name jsonb,
    CONSTRAINT nss_country_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
);


--
-- Name: nss_equipment; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.nss_equipment (
    equipment_category_fk bigint,
    inserted_at timestamp(6) without time zone,
    nausys_id bigint NOT NULL,
    updated_at timestamp(6) without time zone,
    status character varying(255),
    name jsonb,
    CONSTRAINT nss_equipment_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
);


--
-- Name: nss_equipment_category; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.nss_equipment_category (
    inserted_at timestamp(6) without time zone,
    nausys_id bigint NOT NULL,
    updated_at timestamp(6) without time zone,
    status character varying(255),
    name jsonb,
    CONSTRAINT nss_equipment_category_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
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
    latitude real,
    longitude real,
    inserted_at timestamp(6) without time zone,
    nausys_id bigint NOT NULL,
    region_fk bigint,
    updated_at timestamp(6) without time zone,
    status character varying(255),
    name jsonb,
    CONSTRAINT nss_location_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
);


--
-- Name: nss_price_measure; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.nss_price_measure (
    inserted_at timestamp(6) without time zone,
    nausys_id bigint NOT NULL,
    updated_at timestamp(6) without time zone,
    status character varying(255),
    name jsonb,
    CONSTRAINT nss_price_measure_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
);


--
-- Name: nss_region; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.nss_region (
    country_fk bigint,
    inserted_at timestamp(6) without time zone,
    nausys_id bigint NOT NULL,
    updated_at timestamp(6) without time zone,
    status character varying(255),
    name jsonb,
    CONSTRAINT nss_region_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
);


--
-- Name: nss_sail_type; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.nss_sail_type (
    inserted_at timestamp(6) without time zone,
    nausys_id bigint NOT NULL,
    updated_at timestamp(6) without time zone,
    status character varying(255),
    name jsonb,
    CONSTRAINT nss_sail_type_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
);


--
-- Name: nss_season; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.nss_season (
    default_season boolean,
    company_fk bigint,
    date_from timestamp(6) without time zone,
    date_to timestamp(6) without time zone,
    inserted_at timestamp(6) without time zone,
    nausys_id bigint NOT NULL,
    updated_at timestamp(6) without time zone,
    season character varying(255),
    status character varying(255),
    CONSTRAINT nss_season_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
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
    inserted_at timestamp(6) without time zone,
    nausys_id bigint NOT NULL,
    updated_at timestamp(6) without time zone,
    status character varying(255),
    name jsonb,
    CONSTRAINT nss_steering_type_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
);


--
-- Name: nss_yacht; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.nss_yacht (
    berths integer,
    cabins integer,
    draught real,
    engine_power real,
    fuel_tank integer,
    max_persons integer,
    water_tank integer,
    wc integer,
    base_fk bigint,
    company_fk bigint,
    genoa_type_id bigint,
    inserted_at timestamp(6) without time zone,
    location_fk bigint,
    model_fk bigint,
    nausys_id bigint NOT NULL,
    sail_type_fk bigint,
    steering_type_fk bigint,
    updated_at timestamp(6) without time zone,
    main_image character varying(255),
    name character varying(255),
    status character varying(255),
    check_in_periods jsonb,
    images jsonb,
    CONSTRAINT nss_yacht_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
);


--
-- Name: nss_yacht_additional_equipment_price; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.nss_yacht_additional_equipment_price (
    amount_is_percentage boolean,
    max_duration integer,
    min_duration integer,
    quantity integer,
    charter_base_fk bigint,
    equipment_fk bigint,
    location_fk bigint,
    nausys_id bigint NOT NULL,
    price_measure_fk bigint,
    season_fk bigint,
    yacht_fk bigint,
    amount character varying(255),
    calculation_type character varying(255),
    currency character varying(255),
    minimum_price character varying(255),
    percentage_calculation_type character varying(255),
    comment jsonb,
    condition jsonb,
    valid_for_bases jsonb,
    CONSTRAINT nss_yacht_additional_equipmen_percentage_calculation_type_check CHECK (((percentage_calculation_type)::text = ANY ((ARRAY['PRICELIST_PRICE'::character varying, 'CLIENT_PRICE'::character varying, 'AGENCY_PRICE'::character varying])::text[]))),
    CONSTRAINT nss_yacht_additional_equipment_price_calculation_type_check CHECK (((calculation_type)::text = ANY ((ARRAY['SEPARATE_PAYMENT'::character varying, 'ADVANCE_PAYMENT'::character varying])::text[])))
);


--
-- Name: nss_yacht_builder; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.nss_yacht_builder (
    inserted_at timestamp(6) without time zone,
    nausys_id bigint NOT NULL,
    updated_at timestamp(6) without time zone,
    name character varying(255),
    status character varying(255),
    CONSTRAINT nss_yacht_builder_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
);


--
-- Name: nss_yacht_category; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.nss_yacht_category (
    inserted_at timestamp(6) without time zone,
    nausys_id bigint NOT NULL,
    updated_at timestamp(6) without time zone,
    status character varying(255),
    name jsonb,
    CONSTRAINT nss_yacht_category_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
);


--
-- Name: nss_yacht_equipment_assoc; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.nss_yacht_equipment_assoc (
    quantity integer,
    equipment_fk bigint,
    nausys_id bigint NOT NULL,
    yacht_fk bigint
);


--
-- Name: nss_yacht_model; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.nss_yacht_model (
    beam real,
    cabins integer,
    displacement integer,
    draught real,
    fuel_tank integer,
    length real,
    water_tank integer,
    wc integer,
    builder_fk bigint,
    category_fk bigint,
    inserted_at timestamp(6) without time zone,
    nausys_id bigint NOT NULL,
    updated_at timestamp(6) without time zone,
    name character varying(255),
    status character varying(255),
    CONSTRAINT nss_yacht_model_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
);


--
-- Name: nss_yacht_price; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.nss_yacht_price (
    price real,
    charter_base_fk bigint,
    date_from timestamp(6) without time zone,
    date_to timestamp(6) without time zone,
    location_fk bigint,
    nausys_id bigint NOT NULL,
    season_fk bigint,
    yacht_fk bigint,
    currency character varying(255),
    type character varying(255),
    location_ids jsonb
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
    amount_is_percentage boolean,
    max_duration integer,
    min_duration integer,
    obligatory boolean,
    on_request_only boolean,
    charter_base_fk bigint,
    location_fk bigint,
    nausys_id bigint NOT NULL,
    price_measure_fk bigint,
    season_fk bigint,
    service_fk bigint,
    valied_period_from timestamp(6) without time zone,
    valied_period_to timestamp(6) without time zone,
    yacht_fk bigint,
    amount character varying(255),
    calculation_type character varying(255),
    currency character varying(255),
    minimum_price character varying(255),
    percentage_calculation_type character varying(255),
    valied_max_pax character varying(255),
    valied_min_pax character varying(255),
    description jsonb,
    valid_for_bases jsonb,
    CONSTRAINT nss_yacht_service_price_calculation_type_check CHECK (((calculation_type)::text = ANY ((ARRAY['SEPARATE_PAYMENT'::character varying, 'ADVANCE_PAYMENT'::character varying])::text[]))),
    CONSTRAINT nss_yacht_service_price_percentage_calculation_type_check CHECK (((percentage_calculation_type)::text = ANY ((ARRAY['PRICELIST_PRICE'::character varying, 'CLIENT_PRICE'::character varying, 'AGENCY_PRICE'::character varying])::text[])))
);


--
-- Name: skp_area; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_area (
    is_port boolean,
    order_no integer,
    area_group_fk bigint,
    id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    code character varying(255),
    keywords character varying(255),
    status character varying(255),
    CONSTRAINT skp_area_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
);


--
-- Name: skp_area_group; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_area_group (
    id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    code character varying(255),
    status character varying(255),
    CONSTRAINT skp_area_group_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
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
    max_days integer,
    min_days integer,
    require_approval boolean,
    id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    product_fk bigint,
    updated_at timestamp(6) without time zone,
    status character varying(255),
    CONSTRAINT skp_availability_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
);


--
-- Name: skp_availability_date; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_availability_date (
    amount integer,
    discount integer,
    availability_fk bigint,
    date timestamp(6) without time zone,
    id bigint NOT NULL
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
-- Name: skp_availability_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.skp_availability_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: skp_booking; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_booking (
    amount integer,
    commission integer,
    guests integer,
    is_high_season boolean,
    require_approval boolean,
    total integer,
    vat integer,
    conversation_fk bigint,
    date_from timestamp(6) without time zone,
    date_to timestamp(6) without time zone,
    departure_fk bigint,
    full_refund_date timestamp(6) without time zone,
    id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    partial_refund_date timestamp(6) without time zone,
    product_fk bigint,
    updated_at timestamp(6) without time zone,
    user_fk bigint,
    book_status character varying(255),
    braintree_id character varying(255),
    payment_status character varying(255),
    product character varying(255),
    status character varying(255),
    CONSTRAINT skp_booking_book_status_check CHECK (((book_status)::text = ANY ((ARRAY['APPROVAL_PENDING'::character varying, 'APPROVED'::character varying, 'REJECTED'::character varying, 'CANCELED'::character varying])::text[]))),
    CONSTRAINT skp_booking_payment_status_check CHECK (((payment_status)::text = ANY ((ARRAY['PAYMENT_PENDING'::character varying, 'PAYMENT_CONFIRMED'::character varying])::text[]))),
    CONSTRAINT skp_booking_product_check CHECK (((product)::text = ANY ((ARRAY['CREW'::character varying, 'YACHT'::character varying, 'SKIPPER'::character varying])::text[]))),
    CONSTRAINT skp_booking_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
);


--
-- Name: skp_booking_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.skp_booking_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: skp_company_details; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_company_details (
    country_fk bigint,
    id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    logo_fk bigint,
    updated_at timestamp(6) without time zone,
    user_fk bigint,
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
    status character varying(255),
    vat_code character varying(255),
    vat_number character varying(255),
    website character varying(255),
    zip character varying(255),
    CONSTRAINT skp_company_details_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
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
    updated_at timestamp(6) without time zone,
    code character varying(255),
    iso character varying(255),
    status character varying(255),
    name jsonb,
    CONSTRAINT skp_country_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
);


--
-- Name: skp_country_mapping; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_country_mapping (
    country_fk bigint NOT NULL,
    external_country_id bigint NOT NULL,
    source character varying(255) NOT NULL,
    CONSTRAINT skp_country_mapping_source_check CHECK (((source)::text = ANY ((ARRAY['MMK'::character varying, 'NAUSYS'::character varying])::text[])))
);


--
-- Name: skp_country_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.skp_country_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: skp_crew; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_crew (
    birthday timestamp(6) without time zone,
    company_fk bigint,
    id bigint NOT NULL,
    bio text,
    phone_dial_code character varying(255),
    phone_raw_value character varying(255),
    phone_value character varying(255),
    step character varying(255),
    CONSTRAINT skp_crew_step_check CHECK (((step)::text = ANY ((ARRAY['STEP_0'::character varying, 'STEP_1'::character varying, 'STEP_2'::character varying, 'STEP_3'::character varying, 'STEP_4'::character varying])::text[])))
);


--
-- Name: skp_crew_area_group_assoc; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_crew_area_group_assoc (
    area_group_fk bigint NOT NULL,
    crew_fk bigint NOT NULL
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
    crew_fk bigint,
    id bigint NOT NULL,
    photo_fk bigint,
    qualification_fk bigint,
    other character varying(255)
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
-- Name: skp_crew_region_assoc; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_crew_region_assoc (
    crew_fk bigint NOT NULL,
    region_fk bigint NOT NULL
);


--
-- Name: skp_crew_review_assoc; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_crew_review_assoc (
    crew_fk bigint NOT NULL,
    review_fk bigint NOT NULL
);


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
    type character varying(255),
    CONSTRAINT skp_crew_type_assoc_type_check CHECK (((type)::text = ANY ((ARRAY['SKIPPER'::character varying, 'DECKHAND'::character varying, 'HOSTESS'::character varying, 'COOK'::character varying, 'CLIENT'::character varying, 'OTHER'::character varying])::text[])))
);


--
-- Name: skp_email_template; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_email_template (
    id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    event character varying(255),
    status character varying(255),
    test_email character varying(255),
    test_locale character varying(255),
    test_params character varying(255),
    CONSTRAINT skp_email_template_event_check CHECK (((event)::text = ANY ((ARRAY['REGISTER'::character varying, 'PASSWORD_FORGOT'::character varying, 'PASSWORD_CHANGE'::character varying, 'NEWSLETTER_SUBSCRIBE'::character varying, 'NEWSLETTER_UNSUBSCRIBE'::character varying, 'BOOKING_REQUEST_USER'::character varying, 'BOOKING_REQUEST_BUSINESS'::character varying, 'BOOKING_REQUEST_APPROVE'::character varying, 'BOOKING_REQUEST_REJECT'::character varying, 'BOOKING_CANCELED'::character varying])::text[]))),
    CONSTRAINT skp_email_template_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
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
    email_template_fk bigint,
    id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    body text,
    locale character varying(255),
    status character varying(255),
    subject character varying(255),
    CONSTRAINT skp_email_translation_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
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
    inserted_at timestamp(6) without time zone,
    original_size bigint,
    product_fk bigint,
    updated_at timestamp(6) without time zone,
    user_details_fk bigint,
    alt character varying(255),
    caption character varying(255),
    content_type character varying(255),
    filename character varying(255),
    original_content_type character varying(255),
    original_filename character varying(255),
    status character varying(255),
    upload_type character varying(255),
    CONSTRAINT skp_file_content_type_check CHECK (((content_type)::text = ANY ((ARRAY['PDF'::character varying, 'DOC'::character varying, 'DOCX'::character varying, 'JPEG'::character varying, 'PJPEG'::character varying, 'PNG'::character varying])::text[]))),
    CONSTRAINT skp_file_original_content_type_check CHECK (((original_content_type)::text = ANY ((ARRAY['PDF'::character varying, 'DOC'::character varying, 'DOCX'::character varying, 'JPEG'::character varying, 'PJPEG'::character varying, 'PNG'::character varying])::text[]))),
    CONSTRAINT skp_file_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[]))),
    CONSTRAINT skp_file_upload_type_check CHECK (((upload_type)::text = ANY ((ARRAY['CV'::character varying, 'USER'::character varying, 'GALLERY'::character varying, 'COMPANY_LOGO'::character varying, 'QUALIFICATION'::character varying, 'IDENTITY_CARD'::character varying])::text[])))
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
    inserted_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    code character varying(255),
    description character varying(255),
    iso character varying(255),
    status character varying(255),
    CONSTRAINT skp_language_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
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
-- Name: skp_location; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_location (
    latitude real,
    longitude real,
    id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    region_fk bigint,
    updated_at timestamp(6) without time zone,
    code character varying(255),
    status character varying(255),
    name jsonb,
    CONSTRAINT skp_location_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
);


--
-- Name: skp_location_mapping; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_location_mapping (
    external_location_id bigint NOT NULL,
    location_fk bigint NOT NULL,
    source character varying(255) NOT NULL,
    CONSTRAINT skp_location_mapping_source_check CHECK (((source)::text = ANY ((ARRAY['MMK'::character varying, 'NAUSYS'::character varying])::text[])))
);


--
-- Name: skp_location_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.skp_location_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: skp_nausys_sync; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_nausys_sync (
    id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    status character varying(255),
    type character varying(255),
    CONSTRAINT skp_nausys_sync_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[]))),
    CONSTRAINT skp_nausys_sync_type_check CHECK (((type)::text = ANY ((ARRAY['COMMONS'::character varying, 'YACHTS'::character varying])::text[])))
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
    inserted_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    email character varying(255),
    status character varying(255),
    type character varying(255),
    unsubscribe_token character varying(255),
    crew_types jsonb,
    CONSTRAINT skp_newsletter_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[]))),
    CONSTRAINT skp_newsletter_type_check CHECK (((type)::text = 'LAUNCH'::text))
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
-- Name: skp_payout_option; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_payout_option (
    id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    user_fk bigint,
    bank_name character varying(255),
    holder_name character varying(255),
    iban character varying(255),
    status character varying(255),
    swift character varying(255),
    type character varying(255),
    CONSTRAINT skp_payout_option_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[]))),
    CONSTRAINT skp_payout_option_type_check CHECK (((type)::text = 'BANK_ACCOUNT'::text))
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
-- Name: skp_product; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_product (
    id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    user_fk bigint,
    discriminator character varying(31) NOT NULL,
    external_source character varying(255),
    external_source_id character varying(255),
    status character varying(255),
    CONSTRAINT skp_product_external_source_check CHECK (((external_source)::text = ANY ((ARRAY['MMK'::character varying, 'NAUSYS'::character varying])::text[]))),
    CONSTRAINT skp_product_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
);


--
-- Name: skp_product_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.skp_product_seq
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
    inserted_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    country character varying(255),
    status character varying(255),
    title character varying(255),
    type character varying(255),
    CONSTRAINT skp_qualification_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[]))),
    CONSTRAINT skp_qualification_type_check CHECK (((type)::text = ANY ((ARRAY['GENERIC'::character varying, 'LICENCE'::character varying])::text[])))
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
    expiration timestamp(6) without time zone NOT NULL,
    user_fk bigint,
    token text NOT NULL
);


--
-- Name: skp_region; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_region (
    country_fk bigint,
    id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    code character varying(255),
    status character varying(255),
    name jsonb,
    CONSTRAINT skp_region_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
);


--
-- Name: skp_region_mapping; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_region_mapping (
    external_region_id bigint NOT NULL,
    region_fk bigint NOT NULL,
    source character varying(255) NOT NULL,
    CONSTRAINT skp_region_mapping_source_check CHECK (((source)::text = ANY ((ARRAY['MMK'::character varying, 'NAUSYS'::character varying])::text[])))
);


--
-- Name: skp_region_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.skp_region_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: skp_review; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_review (
    rating integer,
    id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    user_fk bigint,
    description character varying(255),
    status character varying(255),
    CONSTRAINT skp_review_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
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
    inserted_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    code character varying(255),
    description character varying(255),
    status character varying(255),
    CONSTRAINT skp_role_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
);


--
-- Name: skp_role_permission_assoc; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_role_permission_assoc (
    role_fk bigint NOT NULL,
    permission character varying(255),
    CONSTRAINT skp_role_permission_assoc_permission_check CHECK (((permission)::text = ANY ((ARRAY['ADMIN_AUTHORITY'::character varying, 'BUSINESS_AUTHORITY'::character varying, 'USER_AUTHORITY'::character varying])::text[])))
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
-- Name: skp_settings; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_settings (
    commission integer,
    commission_type smallint,
    high_season_full_refund_days integer,
    high_season_partial_refund_days integer,
    low_season_full_refund_days integer,
    low_season_partial_refund_days integer,
    skip_payment boolean,
    vat integer,
    high_season_date_from timestamp(6) without time zone,
    high_season_date_to timestamp(6) without time zone,
    id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    status character varying(255),
    CONSTRAINT skp_settings_commission_type_check CHECK (((commission_type >= 0) AND (commission_type <= 1))),
    CONSTRAINT skp_settings_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
);


--
-- Name: skp_settings_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.skp_settings_seq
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
    inserted_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    status character varying(255),
    title character varying(255),
    CONSTRAINT skp_tag_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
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
    inserted_at timestamp(6) without time zone,
    last_login timestamp(6) with time zone,
    password_last_changed timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    user_details_fk bigint,
    confirmation_token character varying(255),
    email character varying(255),
    facebook_email character varying(255),
    facebook_id character varying(255),
    forgot_password_token character varying(255),
    google_email character varying(255),
    google_id character varying(255),
    password character varying(255),
    status character varying(255),
    twitter_email character varying(255),
    twitter_id character varying(255),
    CONSTRAINT skp_user_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
);


--
-- Name: skp_user_details; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_user_details (
    birthdate timestamp(6) without time zone,
    id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    first_name character varying(255),
    last_name character varying(255),
    status character varying(255),
    CONSTRAINT skp_user_details_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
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
-- Name: skp_yacht; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_yacht (
    berths integer,
    cabins integer,
    draught real,
    engine_power real,
    fuel_tank integer,
    max_persons integer,
    water_tank integer,
    wc integer,
    check_in_time timestamp(6) without time zone,
    check_out_time timestamp(6) without time zone,
    genoa_type_id bigint,
    id bigint NOT NULL,
    location_fk bigint,
    model_fk bigint,
    sail_type_fk bigint,
    steering_type_fk bigint,
    main_image character varying(255),
    name character varying(255),
    check_in_days jsonb,
    check_out_days jsonb,
    images jsonb
);


--
-- Name: skp_yacht_equipment_assoc; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_yacht_equipment_assoc (
    quantity integer,
    equipment_fk bigint NOT NULL,
    yacht_fk bigint NOT NULL
);


--
-- Name: ycht_builder; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ycht_builder (
    id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    name character varying(255),
    status character varying(255),
    CONSTRAINT ycht_builder_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
);


--
-- Name: ycht_builder_mapping; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ycht_builder_mapping (
    builder_fk bigint NOT NULL,
    external_builder_id bigint NOT NULL,
    source character varying(255) NOT NULL,
    CONSTRAINT ycht_builder_mapping_source_check CHECK (((source)::text = ANY ((ARRAY['MMK'::character varying, 'NAUSYS'::character varying])::text[])))
);


--
-- Name: ycht_builder_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.ycht_builder_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ycht_category; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ycht_category (
    id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    status character varying(255),
    name jsonb,
    CONSTRAINT ycht_category_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
);


--
-- Name: ycht_category_mapping; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ycht_category_mapping (
    category_fk bigint NOT NULL,
    external_category_id bigint NOT NULL,
    source character varying(255) NOT NULL,
    CONSTRAINT ycht_category_mapping_source_check CHECK (((source)::text = ANY ((ARRAY['MMK'::character varying, 'NAUSYS'::character varying])::text[])))
);


--
-- Name: ycht_category_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.ycht_category_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ycht_equipment; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ycht_equipment (
    equipment_category_fk bigint,
    id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    status character varying(255),
    name jsonb,
    CONSTRAINT ycht_equipment_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
);


--
-- Name: ycht_equipment_category; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ycht_equipment_category (
    id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    status character varying(255),
    name jsonb,
    CONSTRAINT ycht_equipment_category_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
);


--
-- Name: ycht_equipment_category_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.ycht_equipment_category_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ycht_equipment_mapping; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ycht_equipment_mapping (
    equipment_fk bigint NOT NULL,
    external_equipment_id bigint NOT NULL,
    source character varying(255) NOT NULL,
    CONSTRAINT ycht_equipment_mapping_source_check CHECK (((source)::text = ANY ((ARRAY['MMK'::character varying, 'NAUSYS'::character varying])::text[])))
);


--
-- Name: ycht_equipment_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.ycht_equipment_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ycht_model; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ycht_model (
    beam real,
    cabins integer,
    displacement integer,
    draught real,
    fuel_tank integer,
    length real,
    water_tank integer,
    wc integer,
    builder_fk bigint,
    category_fk bigint,
    id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    name character varying(255),
    status character varying(255),
    CONSTRAINT ycht_model_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
);


--
-- Name: ycht_model_mapping; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ycht_model_mapping (
    external_model_id bigint NOT NULL,
    model_fk bigint NOT NULL,
    source character varying(255) NOT NULL,
    CONSTRAINT ycht_model_mapping_source_check CHECK (((source)::text = ANY ((ARRAY['MMK'::character varying, 'NAUSYS'::character varying])::text[])))
);


--
-- Name: ycht_model_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.ycht_model_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ycht_sail_type; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ycht_sail_type (
    id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    status character varying(255),
    name jsonb,
    CONSTRAINT ycht_sail_type_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
);


--
-- Name: ycht_sail_type_mapping; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ycht_sail_type_mapping (
    external_sail_type_id bigint NOT NULL,
    sail_type_fk bigint NOT NULL,
    source character varying(255) NOT NULL,
    CONSTRAINT ycht_sail_type_mapping_source_check CHECK (((source)::text = ANY ((ARRAY['MMK'::character varying, 'NAUSYS'::character varying])::text[])))
);


--
-- Name: ycht_sail_type_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.ycht_sail_type_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ycht_steering_type; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ycht_steering_type (
    id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    status character varying(255),
    name jsonb,
    CONSTRAINT ycht_steering_type_status_check CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'HIDDEN'::character varying, 'DISABLED'::character varying, 'DELETED'::character varying, 'DRAFT'::character varying, 'PENDING'::character varying, 'CONFIRMED'::character varying, 'COMPLETED'::character varying, 'AVAILABLE'::character varying, 'BOOKED'::character varying, 'REJECTED'::character varying])::text[])))
);


--
-- Name: ycht_steering_type_mapping; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ycht_steering_type_mapping (
    external_steering_type_id bigint NOT NULL,
    steering_type_fk bigint NOT NULL,
    source character varying(255) NOT NULL,
    CONSTRAINT ycht_steering_type_mapping_source_check CHECK (((source)::text = ANY ((ARRAY['MMK'::character varying, 'NAUSYS'::character varying])::text[])))
);


--
-- Name: ycht_steering_type_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.ycht_steering_type_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: msg_conversation msg_conversation_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.msg_conversation
    ADD CONSTRAINT msg_conversation_pkey PRIMARY KEY (id);


--
-- Name: msg_message msg_message_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.msg_message
    ADD CONSTRAINT msg_message_pkey PRIMARY KEY (id);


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
-- Name: skp_availability skp_availability_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_availability
    ADD CONSTRAINT skp_availability_pkey PRIMARY KEY (id);


--
-- Name: skp_availability skp_availability_product_fk_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_availability
    ADD CONSTRAINT skp_availability_product_fk_key UNIQUE (product_fk);


--
-- Name: skp_booking skp_booking_conversation_fk_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_booking
    ADD CONSTRAINT skp_booking_conversation_fk_key UNIQUE (conversation_fk);


--
-- Name: skp_booking skp_booking_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_booking
    ADD CONSTRAINT skp_booking_pkey PRIMARY KEY (id);


--
-- Name: skp_company_details skp_company_details_logo_fk_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_company_details
    ADD CONSTRAINT skp_company_details_logo_fk_key UNIQUE (logo_fk);


--
-- Name: skp_company_details skp_company_details_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_company_details
    ADD CONSTRAINT skp_company_details_pkey PRIMARY KEY (id);


--
-- Name: skp_country_mapping skp_country_mapping_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_country_mapping
    ADD CONSTRAINT skp_country_mapping_pkey PRIMARY KEY (country_fk, external_country_id, source);


--
-- Name: skp_country skp_country_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_country
    ADD CONSTRAINT skp_country_pkey PRIMARY KEY (id);


--
-- Name: skp_crew_area_group_assoc skp_crew_area_group_assoc_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew_area_group_assoc
    ADD CONSTRAINT skp_crew_area_group_assoc_pkey PRIMARY KEY (area_group_fk, crew_fk);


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
-- Name: skp_crew_qualification_assoc skp_crew_qualification_assoc_photo_fk_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew_qualification_assoc
    ADD CONSTRAINT skp_crew_qualification_assoc_photo_fk_key UNIQUE (photo_fk);


--
-- Name: skp_crew_qualification_assoc skp_crew_qualification_assoc_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew_qualification_assoc
    ADD CONSTRAINT skp_crew_qualification_assoc_pkey PRIMARY KEY (id);


--
-- Name: skp_crew_region_assoc skp_crew_region_assoc_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew_region_assoc
    ADD CONSTRAINT skp_crew_region_assoc_pkey PRIMARY KEY (crew_fk, region_fk);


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
    ADD CONSTRAINT skp_crew_type_assoc_pkey PRIMARY KEY (crew_fk);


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
-- Name: skp_location_mapping skp_location_mapping_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_location_mapping
    ADD CONSTRAINT skp_location_mapping_pkey PRIMARY KEY (external_location_id, location_fk, source);


--
-- Name: skp_location skp_location_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_location
    ADD CONSTRAINT skp_location_pkey PRIMARY KEY (id);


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
-- Name: skp_payout_option skp_payout_option_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_payout_option
    ADD CONSTRAINT skp_payout_option_pkey PRIMARY KEY (id);


--
-- Name: skp_product skp_product_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_product
    ADD CONSTRAINT skp_product_pkey PRIMARY KEY (id);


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
-- Name: skp_region_mapping skp_region_mapping_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_region_mapping
    ADD CONSTRAINT skp_region_mapping_pkey PRIMARY KEY (external_region_id, region_fk, source);


--
-- Name: skp_region skp_region_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_region
    ADD CONSTRAINT skp_region_pkey PRIMARY KEY (id);


--
-- Name: skp_review skp_review_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_review
    ADD CONSTRAINT skp_review_pkey PRIMARY KEY (id);


--
-- Name: skp_role_permission_assoc skp_role_permission_assoc_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_role_permission_assoc
    ADD CONSTRAINT skp_role_permission_assoc_pkey PRIMARY KEY (role_fk);


--
-- Name: skp_role skp_role_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_role
    ADD CONSTRAINT skp_role_pkey PRIMARY KEY (id);


--
-- Name: skp_settings skp_settings_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_settings
    ADD CONSTRAINT skp_settings_pkey PRIMARY KEY (id);


--
-- Name: skp_tag skp_tag_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_tag
    ADD CONSTRAINT skp_tag_pkey PRIMARY KEY (id);


--
-- Name: skp_tag skp_tag_title_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_tag
    ADD CONSTRAINT skp_tag_title_key UNIQUE (title);


--
-- Name: skp_user_details skp_user_details_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_user_details
    ADD CONSTRAINT skp_user_details_pkey PRIMARY KEY (id);


--
-- Name: skp_user skp_user_email_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_user
    ADD CONSTRAINT skp_user_email_key UNIQUE (email);


--
-- Name: skp_user skp_user_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_user
    ADD CONSTRAINT skp_user_pkey PRIMARY KEY (id);


--
-- Name: skp_user_role_assoc skp_user_role_assoc_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_user_role_assoc
    ADD CONSTRAINT skp_user_role_assoc_pkey PRIMARY KEY (role_fk, user_fk);


--
-- Name: skp_yacht_equipment_assoc skp_yacht_equipment_assoc_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_yacht_equipment_assoc
    ADD CONSTRAINT skp_yacht_equipment_assoc_pkey PRIMARY KEY (equipment_fk, yacht_fk);


--
-- Name: skp_yacht skp_yacht_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_yacht
    ADD CONSTRAINT skp_yacht_pkey PRIMARY KEY (id);


--
-- Name: ycht_builder_mapping ycht_builder_mapping_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ycht_builder_mapping
    ADD CONSTRAINT ycht_builder_mapping_pkey PRIMARY KEY (builder_fk, external_builder_id, source);


--
-- Name: ycht_builder ycht_builder_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ycht_builder
    ADD CONSTRAINT ycht_builder_pkey PRIMARY KEY (id);


--
-- Name: ycht_category_mapping ycht_category_mapping_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ycht_category_mapping
    ADD CONSTRAINT ycht_category_mapping_pkey PRIMARY KEY (category_fk, external_category_id, source);


--
-- Name: ycht_category ycht_category_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ycht_category
    ADD CONSTRAINT ycht_category_pkey PRIMARY KEY (id);


--
-- Name: ycht_equipment_category ycht_equipment_category_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ycht_equipment_category
    ADD CONSTRAINT ycht_equipment_category_pkey PRIMARY KEY (id);


--
-- Name: ycht_equipment_mapping ycht_equipment_mapping_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ycht_equipment_mapping
    ADD CONSTRAINT ycht_equipment_mapping_pkey PRIMARY KEY (equipment_fk, external_equipment_id, source);


--
-- Name: ycht_equipment ycht_equipment_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ycht_equipment
    ADD CONSTRAINT ycht_equipment_pkey PRIMARY KEY (id);


--
-- Name: ycht_model_mapping ycht_model_mapping_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ycht_model_mapping
    ADD CONSTRAINT ycht_model_mapping_pkey PRIMARY KEY (external_model_id, model_fk, source);


--
-- Name: ycht_model ycht_model_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ycht_model
    ADD CONSTRAINT ycht_model_pkey PRIMARY KEY (id);


--
-- Name: ycht_sail_type_mapping ycht_sail_type_mapping_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ycht_sail_type_mapping
    ADD CONSTRAINT ycht_sail_type_mapping_pkey PRIMARY KEY (external_sail_type_id, sail_type_fk, source);


--
-- Name: ycht_sail_type ycht_sail_type_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ycht_sail_type
    ADD CONSTRAINT ycht_sail_type_pkey PRIMARY KEY (id);


--
-- Name: ycht_steering_type_mapping ycht_steering_type_mapping_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ycht_steering_type_mapping
    ADD CONSTRAINT ycht_steering_type_mapping_pkey PRIMARY KEY (external_steering_type_id, steering_type_fk, source);


--
-- Name: ycht_steering_type ycht_steering_type_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ycht_steering_type
    ADD CONSTRAINT ycht_steering_type_pkey PRIMARY KEY (id);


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
-- Name: availability_date_availability_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX availability_date_availability_fk_idx ON public.skp_availability_date USING btree (availability_fk);


--
-- Name: availability_date_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX availability_date_idx ON public.skp_availability_date USING btree (id);


--
-- Name: availability_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX availability_id_idx ON public.skp_availability USING btree (id);


--
-- Name: availability_product_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX availability_product_fk_idx ON public.skp_availability USING btree (product_fk);


--
-- Name: booking_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX booking_id_idx ON public.skp_booking USING btree (id);


--
-- Name: booking_product_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX booking_product_fk_idx ON public.skp_booking USING btree (product_fk);


--
-- Name: booking_user_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX booking_user_fk_idx ON public.skp_booking USING btree (user_fk);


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
-- Name: file_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX file_id_idx ON public.skp_file USING btree (id);


--
-- Name: file_product_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX file_product_fk_idx ON public.skp_file USING btree (product_fk);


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
-- Name: msg_conversation_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX msg_conversation_id_idx ON public.msg_conversation USING btree (id);


--
-- Name: msg_conversation_last_message_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX msg_conversation_last_message_fk_idx ON public.msg_conversation USING btree (last_message_fk);


--
-- Name: msg_conversation_participant1_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX msg_conversation_participant1_fk_idx ON public.msg_conversation USING btree (participant1_fk);


--
-- Name: msg_conversation_participant2_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX msg_conversation_participant2_fk_idx ON public.msg_conversation USING btree (participant2_fk);


--
-- Name: msg_message_conversation_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX msg_message_conversation_fk_idx ON public.msg_message USING btree (conversation_fk);


--
-- Name: msg_message_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX msg_message_id_idx ON public.msg_message USING btree (id);


--
-- Name: msg_message_sender_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX msg_message_sender_fk_idx ON public.msg_message USING btree (sender_fk);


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
-- Name: skp_country_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX skp_country_id_idx ON public.skp_country USING btree (id);


--
-- Name: skp_country_mapping_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX skp_country_mapping_idx ON public.skp_country_mapping USING btree (country_fk, external_country_id, source);


--
-- Name: skp_crew_region_assoc_crew_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX skp_crew_region_assoc_crew_fk_idx ON public.skp_crew_region_assoc USING btree (crew_fk);


--
-- Name: skp_crew_region_assoc_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX skp_crew_region_assoc_idx ON public.skp_crew_region_assoc USING btree (crew_fk, region_fk);


--
-- Name: skp_crew_region_assoc_region_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX skp_crew_region_assoc_region_fk_idx ON public.skp_crew_region_assoc USING btree (region_fk);


--
-- Name: skp_location_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX skp_location_id_idx ON public.skp_location USING btree (id);


--
-- Name: skp_location_mapping_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX skp_location_mapping_idx ON public.skp_location_mapping USING btree (location_fk, external_location_id, source);


--
-- Name: skp_location_region_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX skp_location_region_fk_idx ON public.skp_location USING btree (region_fk);


--
-- Name: skp_nausys_sync_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX skp_nausys_sync_id_idx ON public.skp_nausys_sync USING btree (id);


--
-- Name: skp_newsletter_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX skp_newsletter_id_idx ON public.skp_newsletter USING btree (id);


--
-- Name: skp_product_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX skp_product_id_idx ON public.skp_product USING btree (id);


--
-- Name: skp_region_country_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX skp_region_country_fk_idx ON public.skp_region USING btree (country_fk);


--
-- Name: skp_region_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX skp_region_id_idx ON public.skp_region USING btree (id);


--
-- Name: skp_region_mapping_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX skp_region_mapping_idx ON public.skp_region_mapping USING btree (region_fk, external_region_id, source);


--
-- Name: skp_settings_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX skp_settings_id_idx ON public.skp_settings USING btree (id);


--
-- Name: skp_yacht_equipment_assoc_equipment_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX skp_yacht_equipment_assoc_equipment_fk_idx ON public.skp_yacht_equipment_assoc USING btree (equipment_fk);


--
-- Name: skp_yacht_equipment_assoc_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX skp_yacht_equipment_assoc_idx ON public.skp_yacht_equipment_assoc USING btree (yacht_fk, equipment_fk);


--
-- Name: skp_yacht_equipment_assoc_yacht_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX skp_yacht_equipment_assoc_yacht_fk_idx ON public.skp_yacht_equipment_assoc USING btree (yacht_fk);


--
-- Name: steering_type_nausys_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX steering_type_nausys_id_idx ON public.nss_steering_type USING btree (nausys_id);


--
-- Name: tag_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX tag_id_idx ON public.skp_tag USING btree (id);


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
-- Name: ycht_builder_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX ycht_builder_id_idx ON public.ycht_builder USING btree (id);


--
-- Name: ycht_builder_mapping_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX ycht_builder_mapping_idx ON public.ycht_builder_mapping USING btree (builder_fk, external_builder_id, source);


--
-- Name: ycht_category_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX ycht_category_id_idx ON public.ycht_category USING btree (id);


--
-- Name: ycht_category_mapping_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX ycht_category_mapping_idx ON public.ycht_category_mapping USING btree (category_fk, external_category_id, source);


--
-- Name: ycht_equipment_category_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX ycht_equipment_category_id_idx ON public.ycht_equipment_category USING btree (id);


--
-- Name: ycht_equipment_equipment_category_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX ycht_equipment_equipment_category_fk_idx ON public.ycht_equipment USING btree (equipment_category_fk);


--
-- Name: ycht_equipment_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX ycht_equipment_id_idx ON public.ycht_equipment USING btree (id);


--
-- Name: ycht_equipment_mapping_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX ycht_equipment_mapping_idx ON public.ycht_equipment_mapping USING btree (equipment_fk, external_equipment_id, source);


--
-- Name: ycht_model_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX ycht_model_idx ON public.ycht_model USING btree (id);


--
-- Name: ycht_sail_type_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX ycht_sail_type_id_idx ON public.ycht_sail_type USING btree (id);


--
-- Name: ycht_sail_type_mapping_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX ycht_sail_type_mapping_idx ON public.ycht_sail_type_mapping USING btree (sail_type_fk, external_sail_type_id, source);


--
-- Name: ycht_steering_type_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX ycht_steering_type_id_idx ON public.ycht_steering_type USING btree (id);


--
-- Name: ycht_steering_type_mapping_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX ycht_steering_type_mapping_idx ON public.ycht_steering_type_mapping USING btree (steering_type_fk, external_steering_type_id, source);


--
-- Name: skp_company_details fk1rj8wjdj7y5wnui2d8wrdd3v9; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_company_details
    ADD CONSTRAINT fk1rj8wjdj7y5wnui2d8wrdd3v9 FOREIGN KEY (user_fk) REFERENCES public.skp_user(id);


--
-- Name: ycht_steering_type_mapping fk1y7vk4a4y1qbdc6jhtvbewgbl; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ycht_steering_type_mapping
    ADD CONSTRAINT fk1y7vk4a4y1qbdc6jhtvbewgbl FOREIGN KEY (steering_type_fk) REFERENCES public.ycht_steering_type(id);


--
-- Name: skp_crew_qualification_assoc fk2b9pqsky3qqlb39nkdva7a8xe; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew_qualification_assoc
    ADD CONSTRAINT fk2b9pqsky3qqlb39nkdva7a8xe FOREIGN KEY (qualification_fk) REFERENCES public.skp_qualification(id);


--
-- Name: ycht_equipment fk2dgag39s12k0ayvnxj3lvqprb; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ycht_equipment
    ADD CONSTRAINT fk2dgag39s12k0ayvnxj3lvqprb FOREIGN KEY (equipment_category_fk) REFERENCES public.ycht_equipment_category(id);


--
-- Name: nss_yacht_service_price fk2kla419xk8d2vjp4n6eqgsieq; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht_service_price
    ADD CONSTRAINT fk2kla419xk8d2vjp4n6eqgsieq FOREIGN KEY (charter_base_fk, location_fk, season_fk, yacht_fk) REFERENCES public.nss_yacht_season(charter_base_fk, location_fk, season_fk, yacht_fk);


--
-- Name: ycht_sail_type_mapping fk2wcdkyuorj6yk1w0cvwx5pwlw; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ycht_sail_type_mapping
    ADD CONSTRAINT fk2wcdkyuorj6yk1w0cvwx5pwlw FOREIGN KEY (sail_type_fk) REFERENCES public.ycht_sail_type(id);


--
-- Name: ycht_model fk30ll2p98d0skc32v15bfg3r3y; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ycht_model
    ADD CONSTRAINT fk30ll2p98d0skc32v15bfg3r3y FOREIGN KEY (builder_fk) REFERENCES public.ycht_builder(id);


--
-- Name: skp_product fk32cp7kayxg4ddw2uyel87b5n5; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_product
    ADD CONSTRAINT fk32cp7kayxg4ddw2uyel87b5n5 FOREIGN KEY (user_fk) REFERENCES public.skp_user(id);


--
-- Name: nss_yacht fk33qym3n4k1vcay5h3hb8q8w83; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht
    ADD CONSTRAINT fk33qym3n4k1vcay5h3hb8q8w83 FOREIGN KEY (model_fk) REFERENCES public.nss_yacht_model(nausys_id);


--
-- Name: nss_season_location_assoc fk38fwifou517uqif89vsqxg2c1; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_season_location_assoc
    ADD CONSTRAINT fk38fwifou517uqif89vsqxg2c1 FOREIGN KEY (location_fk) REFERENCES public.nss_location(nausys_id);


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
-- Name: nss_equipment fk4h06jow0xggq6oq8qk42bo1w8; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_equipment
    ADD CONSTRAINT fk4h06jow0xggq6oq8qk42bo1w8 FOREIGN KEY (equipment_category_fk) REFERENCES public.nss_equipment_category(nausys_id);


--
-- Name: skp_booking fk4rj0utekwawje4kedgu6nuler; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_booking
    ADD CONSTRAINT fk4rj0utekwawje4kedgu6nuler FOREIGN KEY (user_fk) REFERENCES public.skp_user(id);


--
-- Name: nss_yacht_season fk54weh5pekl0hwxx3fidu38os7; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht_season
    ADD CONSTRAINT fk54weh5pekl0hwxx3fidu38os7 FOREIGN KEY (location_fk) REFERENCES public.nss_location(nausys_id);


--
-- Name: skp_yacht_equipment_assoc fk5i9newekpp1s98a4m2i9d2dqj; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_yacht_equipment_assoc
    ADD CONSTRAINT fk5i9newekpp1s98a4m2i9d2dqj FOREIGN KEY (equipment_fk) REFERENCES public.ycht_equipment(id);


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
-- Name: skp_availability fk6cn3f9cbo0mehswlblgvgekix; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_availability
    ADD CONSTRAINT fk6cn3f9cbo0mehswlblgvgekix FOREIGN KEY (product_fk) REFERENCES public.skp_product(id);


--
-- Name: skp_crew_licence_type_assoc fk701h23kuh6k4w2tudwua7nalj; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew_licence_type_assoc
    ADD CONSTRAINT fk701h23kuh6k4w2tudwua7nalj FOREIGN KEY (crew_fk) REFERENCES public.skp_crew(id);


--
-- Name: nss_yacht_price fk73qs246gkidrmit4pt2qq955j; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht_price
    ADD CONSTRAINT fk73qs246gkidrmit4pt2qq955j FOREIGN KEY (charter_base_fk, location_fk, season_fk, yacht_fk) REFERENCES public.nss_yacht_season(charter_base_fk, location_fk, season_fk, yacht_fk);


--
-- Name: nss_charter_company fk763m9mxi6lxugthw1y915x59g; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_charter_company
    ADD CONSTRAINT fk763m9mxi6lxugthw1y915x59g FOREIGN KEY (country_fk) REFERENCES public.nss_country(nausys_id);


--
-- Name: skp_booking fk7bxn9dlmwr3k7556o5emw0daf; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_booking
    ADD CONSTRAINT fk7bxn9dlmwr3k7556o5emw0daf FOREIGN KEY (departure_fk) REFERENCES public.skp_location(id);


--
-- Name: nss_season_location_assoc fk7cfe2yddeqnltmd1n5y5qmcae; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_season_location_assoc
    ADD CONSTRAINT fk7cfe2yddeqnltmd1n5y5qmcae FOREIGN KEY (season_fk) REFERENCES public.nss_season(nausys_id);


--
-- Name: nss_yacht fk7lmckgndu1mdlr9i3q44ab4fy; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht
    ADD CONSTRAINT fk7lmckgndu1mdlr9i3q44ab4fy FOREIGN KEY (location_fk) REFERENCES public.nss_location(nausys_id);


--
-- Name: skp_crew_area_group_assoc fk7uyum7no9b78myj6nfp6dj76x; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew_area_group_assoc
    ADD CONSTRAINT fk7uyum7no9b78myj6nfp6dj76x FOREIGN KEY (crew_fk) REFERENCES public.skp_crew(id);


--
-- Name: skp_availability_date fk83aogw17f7a2mme2015bp3xkx; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_availability_date
    ADD CONSTRAINT fk83aogw17f7a2mme2015bp3xkx FOREIGN KEY (availability_fk) REFERENCES public.skp_availability(id);


--
-- Name: skp_yacht_equipment_assoc fk87mqgv75w3bfp0je2dyywou52; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_yacht_equipment_assoc
    ADD CONSTRAINT fk87mqgv75w3bfp0je2dyywou52 FOREIGN KEY (yacht_fk) REFERENCES public.skp_yacht(id);


--
-- Name: nss_yacht_season fk8do50pqcyl67ippehkevsilpg; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht_season
    ADD CONSTRAINT fk8do50pqcyl67ippehkevsilpg FOREIGN KEY (yacht_fk) REFERENCES public.nss_yacht(nausys_id);


--
-- Name: skp_booking fk8e0uttkbg5pnnsss3ywgpv08n; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_booking
    ADD CONSTRAINT fk8e0uttkbg5pnnsss3ywgpv08n FOREIGN KEY (conversation_fk) REFERENCES public.msg_conversation(id);


--
-- Name: skp_location_mapping fk8ip0al3jonnptritxikv9465v; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_location_mapping
    ADD CONSTRAINT fk8ip0al3jonnptritxikv9465v FOREIGN KEY (location_fk) REFERENCES public.skp_location(id);


--
-- Name: skp_file_user_assoc fk8mbatxl2cqfu874rb1r2w2li4; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_file_user_assoc
    ADD CONSTRAINT fk8mbatxl2cqfu874rb1r2w2li4 FOREIGN KEY (user_fk) REFERENCES public.skp_user(id);


--
-- Name: skp_yacht fk944vtgf9b4lt40pxykfq75g; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_yacht
    ADD CONSTRAINT fk944vtgf9b4lt40pxykfq75g FOREIGN KEY (id) REFERENCES public.skp_product(id);


--
-- Name: skp_crew_review_assoc fk944ydam4152psrfa53h555ra9; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew_review_assoc
    ADD CONSTRAINT fk944ydam4152psrfa53h555ra9 FOREIGN KEY (review_fk) REFERENCES public.skp_review(id);


--
-- Name: nss_yacht_service_price fk9ck4qx0l8pv7chrd48f6cty0r; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht_service_price
    ADD CONSTRAINT fk9ck4qx0l8pv7chrd48f6cty0r FOREIGN KEY (service_fk) REFERENCES public.nss_extra_service(nausys_id);


--
-- Name: skp_review fka1o88f01s1njvyhbf99e8v1cx; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_review
    ADD CONSTRAINT fka1o88f01s1njvyhbf99e8v1cx FOREIGN KEY (user_fk) REFERENCES public.skp_user(id);


--
-- Name: skp_crew fka6jxuly110d7qy0i1twgag5pm; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew
    ADD CONSTRAINT fka6jxuly110d7qy0i1twgag5pm FOREIGN KEY (id) REFERENCES public.skp_product(id);


--
-- Name: skp_file fka6xfnr4be706v8odl7n72tfg; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_file
    ADD CONSTRAINT fka6xfnr4be706v8odl7n72tfg FOREIGN KEY (product_fk) REFERENCES public.skp_product(id);


--
-- Name: msg_message fkaqcp6l91lrp3ygxxrgwf64xjg; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.msg_message
    ADD CONSTRAINT fkaqcp6l91lrp3ygxxrgwf64xjg FOREIGN KEY (sender_fk) REFERENCES public.skp_user(id);


--
-- Name: skp_yacht fkc1o6gx17oe39jwmfgma4y3a8v; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_yacht
    ADD CONSTRAINT fkc1o6gx17oe39jwmfgma4y3a8v FOREIGN KEY (steering_type_fk) REFERENCES public.ycht_steering_type(id);


--
-- Name: skp_yacht fkc8syrbso7j2knc7oncf0km9ry; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_yacht
    ADD CONSTRAINT fkc8syrbso7j2knc7oncf0km9ry FOREIGN KEY (location_fk) REFERENCES public.skp_location(id);


--
-- Name: skp_file fkcmpkqmr8c29489e3jvqpuetim; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_file
    ADD CONSTRAINT fkcmpkqmr8c29489e3jvqpuetim FOREIGN KEY (user_details_fk) REFERENCES public.skp_user_details(id);


--
-- Name: nss_region fkcqip4lj9o4hsq5x6j4ddiubpe; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_region
    ADD CONSTRAINT fkcqip4lj9o4hsq5x6j4ddiubpe FOREIGN KEY (country_fk) REFERENCES public.nss_country(nausys_id);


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
-- Name: nss_yacht fkd98mb3ppwx4gmqxxpi1eyw5xb; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht
    ADD CONSTRAINT fkd98mb3ppwx4gmqxxpi1eyw5xb FOREIGN KEY (company_fk) REFERENCES public.nss_charter_company(nausys_id);


--
-- Name: skp_payout_option fkde94wbsc5k0r0vwkqu77pnsf4; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_payout_option
    ADD CONSTRAINT fkde94wbsc5k0r0vwkqu77pnsf4 FOREIGN KEY (user_fk) REFERENCES public.skp_user(id);


--
-- Name: nss_yacht_model fkdfgb7gha4pdttwoa90vgxjipc; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht_model
    ADD CONSTRAINT fkdfgb7gha4pdttwoa90vgxjipc FOREIGN KEY (category_fk) REFERENCES public.nss_yacht_category(nausys_id);


--
-- Name: nss_yacht_additional_equipment_price fkdvo3i3k6rwngk9hio9pd042u2; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht_additional_equipment_price
    ADD CONSTRAINT fkdvo3i3k6rwngk9hio9pd042u2 FOREIGN KEY (price_measure_fk) REFERENCES public.nss_price_measure(nausys_id);


--
-- Name: skp_crew_language_assoc fkdwphf35l1ib1oj70bs26ql5kg; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew_language_assoc
    ADD CONSTRAINT fkdwphf35l1ib1oj70bs26ql5kg FOREIGN KEY (crew_fk) REFERENCES public.skp_crew(id);


--
-- Name: nss_yacht_equipment_assoc fke5v1g67fohdtuiyb12sv8my1p; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht_equipment_assoc
    ADD CONSTRAINT fke5v1g67fohdtuiyb12sv8my1p FOREIGN KEY (equipment_fk) REFERENCES public.nss_equipment(nausys_id);


--
-- Name: skp_yacht fkeciavk1ywrdwtqi15wydxfacn; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_yacht
    ADD CONSTRAINT fkeciavk1ywrdwtqi15wydxfacn FOREIGN KEY (model_fk) REFERENCES public.ycht_model(id);


--
-- Name: skp_location fkecl55bmossqw7rmqm04heg0s0; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_location
    ADD CONSTRAINT fkecl55bmossqw7rmqm04heg0s0 FOREIGN KEY (region_fk) REFERENCES public.skp_region(id);


--
-- Name: nss_yacht_service_price fkeek4s1hau9ne91gi8ux9i03bn; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht_service_price
    ADD CONSTRAINT fkeek4s1hau9ne91gi8ux9i03bn FOREIGN KEY (price_measure_fk) REFERENCES public.nss_price_measure(nausys_id);


--
-- Name: skp_booking fkejc8rubv04qukpq052nkrrlya; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_booking
    ADD CONSTRAINT fkejc8rubv04qukpq052nkrrlya FOREIGN KEY (product_fk) REFERENCES public.skp_product(id);


--
-- Name: skp_country_mapping fkeqy6n9nn81nybjl204nxuns7k; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_country_mapping
    ADD CONSTRAINT fkeqy6n9nn81nybjl204nxuns7k FOREIGN KEY (country_fk) REFERENCES public.skp_country(id);


--
-- Name: skp_file_user_assoc fkeyerval5djdtffslinu9coysw; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_file_user_assoc
    ADD CONSTRAINT fkeyerval5djdtffslinu9coysw FOREIGN KEY (file_fk) REFERENCES public.skp_file(id);


--
-- Name: nss_yacht fkf8yp8lb92h47bup30aj6gq6rn; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht
    ADD CONSTRAINT fkf8yp8lb92h47bup30aj6gq6rn FOREIGN KEY (sail_type_fk) REFERENCES public.nss_sail_type(nausys_id);


--
-- Name: skp_crew_region_assoc fkfbjnthlb82d0qihc0nwmamghv; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew_region_assoc
    ADD CONSTRAINT fkfbjnthlb82d0qihc0nwmamghv FOREIGN KEY (region_fk) REFERENCES public.skp_region(id);


--
-- Name: msg_conversation fkfr0g6jlwjd058b87la3yix93x; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.msg_conversation
    ADD CONSTRAINT fkfr0g6jlwjd058b87la3yix93x FOREIGN KEY (participant1_fk) REFERENCES public.skp_user(id);


--
-- Name: nss_season fkg0pyjscso7jicq59ojp1o7k4n; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_season
    ADD CONSTRAINT fkg0pyjscso7jicq59ojp1o7k4n FOREIGN KEY (company_fk) REFERENCES public.nss_charter_company(nausys_id);


--
-- Name: nss_yacht_additional_equipment_price fkh1xyw7hbj2f0dhqv3qc2l1tff; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht_additional_equipment_price
    ADD CONSTRAINT fkh1xyw7hbj2f0dhqv3qc2l1tff FOREIGN KEY (charter_base_fk, location_fk, season_fk, yacht_fk) REFERENCES public.nss_yacht_season(charter_base_fk, location_fk, season_fk, yacht_fk);


--
-- Name: skp_region fkh4ybt9ui2w9wi6qaqolrvf87f; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_region
    ADD CONSTRAINT fkh4ybt9ui2w9wi6qaqolrvf87f FOREIGN KEY (country_fk) REFERENCES public.skp_country(id);


--
-- Name: nss_yacht_model fkhrbjaq9iak9ne3hghine7vi7h; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht_model
    ADD CONSTRAINT fkhrbjaq9iak9ne3hghine7vi7h FOREIGN KEY (builder_fk) REFERENCES public.nss_yacht_builder(nausys_id);


--
-- Name: nss_location fki8sr2nupm5iohp0xnkgg05e4v; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_location
    ADD CONSTRAINT fki8sr2nupm5iohp0xnkgg05e4v FOREIGN KEY (region_fk) REFERENCES public.nss_region(nausys_id);


--
-- Name: msg_conversation fkinutqpi9asle4e9gbs95e9bu0; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.msg_conversation
    ADD CONSTRAINT fkinutqpi9asle4e9gbs95e9bu0 FOREIGN KEY (participant2_fk) REFERENCES public.skp_user(id);


--
-- Name: skp_role_permission_assoc fkionuxn4g1265cdevbke36lk56; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_role_permission_assoc
    ADD CONSTRAINT fkionuxn4g1265cdevbke36lk56 FOREIGN KEY (role_fk) REFERENCES public.skp_role(id);


--
-- Name: skp_crew_tag_assoc fkiyhb62owr9ob8hjldq405xfml; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew_tag_assoc
    ADD CONSTRAINT fkiyhb62owr9ob8hjldq405xfml FOREIGN KEY (tag_fk) REFERENCES public.skp_tag(id);


--
-- Name: skp_crew_qualification_assoc fkjem3tjtj0cmvrcpwp6fagrq08; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew_qualification_assoc
    ADD CONSTRAINT fkjem3tjtj0cmvrcpwp6fagrq08 FOREIGN KEY (photo_fk) REFERENCES public.skp_file(id);


--
-- Name: ycht_builder_mapping fkjjq6au6i0l421h361wukr7mto; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ycht_builder_mapping
    ADD CONSTRAINT fkjjq6au6i0l421h361wukr7mto FOREIGN KEY (builder_fk) REFERENCES public.ycht_builder(id);


--
-- Name: msg_message fkjjru9yuggdu2b5x52u8c4thm2; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.msg_message
    ADD CONSTRAINT fkjjru9yuggdu2b5x52u8c4thm2 FOREIGN KEY (conversation_fk) REFERENCES public.msg_conversation(id);


--
-- Name: nss_yacht_season fkjsg5gw87w3dbo2gpicva7rd5g; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht_season
    ADD CONSTRAINT fkjsg5gw87w3dbo2gpicva7rd5g FOREIGN KEY (charter_base_fk) REFERENCES public.nss_charter_base(nausys_id);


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
-- Name: nss_charter_base fkledrmjsvaiai1qmboufw8g9ni; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_charter_base
    ADD CONSTRAINT fkledrmjsvaiai1qmboufw8g9ni FOREIGN KEY (location_fk) REFERENCES public.nss_location(nausys_id);


--
-- Name: nss_yacht fkls6jyb9re6ico6911vu9mohya; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht
    ADD CONSTRAINT fkls6jyb9re6ico6911vu9mohya FOREIGN KEY (base_fk) REFERENCES public.nss_charter_base(nausys_id);


--
-- Name: nss_charter_base fkn6vg0wp5fr8dgetx331s6qqa3; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_charter_base
    ADD CONSTRAINT fkn6vg0wp5fr8dgetx331s6qqa3 FOREIGN KEY (company_fk) REFERENCES public.nss_charter_company(nausys_id);


--
-- Name: skp_area fknfplkr6scvb24e04604mrd2ym; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_area
    ADD CONSTRAINT fknfplkr6scvb24e04604mrd2ym FOREIGN KEY (area_group_fk) REFERENCES public.skp_area_group(id);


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
-- Name: msg_conversation fkp9g691f10uy9cmh6vm11x8vvo; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.msg_conversation
    ADD CONSTRAINT fkp9g691f10uy9cmh6vm11x8vvo FOREIGN KEY (last_message_fk) REFERENCES public.msg_message(id);


--
-- Name: nss_yacht fkpgebo13m4t4xxsckx4bpyv663; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht
    ADD CONSTRAINT fkpgebo13m4t4xxsckx4bpyv663 FOREIGN KEY (steering_type_fk) REFERENCES public.nss_steering_type(nausys_id);


--
-- Name: nss_yacht_additional_equipment_price fkpqte0e83wkde5o1nspeywghhb; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht_additional_equipment_price
    ADD CONSTRAINT fkpqte0e83wkde5o1nspeywghhb FOREIGN KEY (equipment_fk) REFERENCES public.nss_equipment(nausys_id);


--
-- Name: nss_yacht_season fkprdj0ow8racmujao9cs4lief2; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht_season
    ADD CONSTRAINT fkprdj0ow8racmujao9cs4lief2 FOREIGN KEY (season_fk) REFERENCES public.nss_season(nausys_id);


--
-- Name: ycht_model fkpxnn6yxn8fqrnrcoest5unni2; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ycht_model
    ADD CONSTRAINT fkpxnn6yxn8fqrnrcoest5unni2 FOREIGN KEY (category_fk) REFERENCES public.ycht_category(id);


--
-- Name: skp_crew_review_assoc fkq29n90wrr5ykui6i8e1rgk39p; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew_review_assoc
    ADD CONSTRAINT fkq29n90wrr5ykui6i8e1rgk39p FOREIGN KEY (crew_fk) REFERENCES public.skp_crew(id);


--
-- Name: skp_crew_area_group_assoc fkqfy7d2ok45v4ur21mrisoe0k9; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew_area_group_assoc
    ADD CONSTRAINT fkqfy7d2ok45v4ur21mrisoe0k9 FOREIGN KEY (area_group_fk) REFERENCES public.skp_area_group(id);


--
-- Name: nss_yacht_equipment_assoc fkqyyjbot74268yn6sctrqpqfsk; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.nss_yacht_equipment_assoc
    ADD CONSTRAINT fkqyyjbot74268yn6sctrqpqfsk FOREIGN KEY (yacht_fk) REFERENCES public.nss_yacht(nausys_id);


--
-- Name: ycht_category_mapping fkr4pxa977ykowbltoyn85uj70b; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ycht_category_mapping
    ADD CONSTRAINT fkr4pxa977ykowbltoyn85uj70b FOREIGN KEY (category_fk) REFERENCES public.ycht_category(id);


--
-- Name: skp_yacht fkrf7jgtahtktpqsck9xvu3gchq; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_yacht
    ADD CONSTRAINT fkrf7jgtahtktpqsck9xvu3gchq FOREIGN KEY (sail_type_fk) REFERENCES public.ycht_sail_type(id);


--
-- Name: ycht_equipment_mapping fksha5782kjhcfvlopbh48uphqt; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ycht_equipment_mapping
    ADD CONSTRAINT fksha5782kjhcfvlopbh48uphqt FOREIGN KEY (equipment_fk) REFERENCES public.ycht_equipment(id);


--
-- Name: skp_crew_type_assoc fksldkftv13ink4gqsyl0o83pu3; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew_type_assoc
    ADD CONSTRAINT fksldkftv13ink4gqsyl0o83pu3 FOREIGN KEY (crew_fk) REFERENCES public.skp_crew(id);


--
-- Name: skp_crew_region_assoc fkstu3nf0x0vwktocjtm5km2qa8; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew_region_assoc
    ADD CONSTRAINT fkstu3nf0x0vwktocjtm5km2qa8 FOREIGN KEY (crew_fk) REFERENCES public.skp_crew(id);


--
-- Name: skp_crew_language_assoc fksyi77cvj8r55cwm8scxofnq5k; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_crew_language_assoc
    ADD CONSTRAINT fksyi77cvj8r55cwm8scxofnq5k FOREIGN KEY (language_fk) REFERENCES public.skp_language(id);


--
-- Name: skp_region_mapping fktcaseme0u384ol6ikj5k73isi; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_region_mapping
    ADD CONSTRAINT fktcaseme0u384ol6ikj5k73isi FOREIGN KEY (region_fk) REFERENCES public.skp_region(id);


--
-- Name: ycht_model_mapping fktho9i3h8i50j7u1yn55y18nn4; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ycht_model_mapping
    ADD CONSTRAINT fktho9i3h8i50j7u1yn55y18nn4 FOREIGN KEY (model_fk) REFERENCES public.ycht_model(id);


-- Staging indexes Hibernate does not create.
-- ycht_model_mapping_idx is declared on yacht_model_fk, which is not a column, so creation is skipped.
CREATE INDEX skp_booking_departure_fk_idx ON public.skp_booking USING btree (departure_fk);
CREATE INDEX crew_id_idx ON public.skp_crew USING btree (id);
CREATE INDEX skp_yacht_id_idx ON public.skp_yacht USING btree (id);
CREATE INDEX ycht_model_mapping_idx ON public.ycht_model_mapping USING btree (model_fk, external_model_id, source);
