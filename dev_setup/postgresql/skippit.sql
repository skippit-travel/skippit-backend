--
-- PostgreSQL database dump
--

-- Dumped from database version 12.7 (Ubuntu 12.7-1.pgdg20.04+1)
-- Dumped by pg_dump version 12.7 (Ubuntu 12.7-1.pgdg20.04+1)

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
-- Name: account_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.account_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: area_group_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.area_group_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: area_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.area_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: availability_config_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.availability_config_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: availability_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.availability_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: availability_item_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.availability_item_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: email_template_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.email_template_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: email_translation_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.email_translation_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: file_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.file_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: language_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.language_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: licence_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.licence_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: order_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.order_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: payout_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.payout_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: permission_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.permission_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: qualification_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.qualification_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: review_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.review_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: role_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.role_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: skp_account; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_account (
    id bigint NOT NULL,
    inserted_at timestamp without time zone,
    status character varying(255),
    updated_at timestamp without time zone,
    bio text,
    birthday timestamp without time zone,
    phone_dial_code character varying(255),
    phone_raw_value character varying(255),
    phone_value character varying(255)
);


--
-- Name: skp_account_area_group_assoc; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_account_area_group_assoc (
    account_fk bigint NOT NULL,
    area_group_fk bigint NOT NULL
);


--
-- Name: skp_account_language_assoc; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_account_language_assoc (
    account_fk bigint NOT NULL,
    language_fk bigint NOT NULL
);


--
-- Name: skp_account_review_assoc; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_account_review_assoc (
    account_fk bigint NOT NULL,
    review_fk bigint NOT NULL
);


--
-- Name: skp_account_tag_assoc; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_account_tag_assoc (
    account_fk bigint NOT NULL,
    tag_fk bigint NOT NULL
);


--
-- Name: skp_account_type_assoc; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_account_type_assoc (
    account_fk bigint NOT NULL,
    type character varying(255) NOT NULL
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
    area_group_fk bigint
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
-- Name: skp_availability; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_availability (
    id bigint NOT NULL,
    inserted_at timestamp without time zone,
    status character varying(255),
    updated_at timestamp without time zone,
    eurocents bigint,
    date_from timestamp without time zone,
    date_to timestamp without time zone,
    availability_config_fk bigint
);


--
-- Name: skp_availability_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_availability_config (
    id bigint NOT NULL,
    inserted_at timestamp without time zone,
    status character varying(255),
    updated_at timestamp without time zone,
    max_days integer,
    min_days integer,
    require_approval boolean,
    account_fk bigint
);


--
-- Name: skp_availability_item; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_availability_item (
    id bigint NOT NULL,
    inserted_at timestamp without time zone,
    status character varying(255),
    updated_at timestamp without time zone,
    date timestamp without time zone,
    availability_fk bigint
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
-- Name: skp_email_translation; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_email_translation (
    id bigint NOT NULL,
    inserted_at timestamp without time zone,
    status character varying(255),
    updated_at timestamp without time zone,
    body character varying(255),
    locale character varying(255),
    subject character varying(255),
    email_template_fk bigint
);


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
    content_type integer,
    filename character varying(255),
    original_filename character varying(255),
    original_size bigint,
    upload_type character varying(255),
    account_fk bigint,
    user_details_fk bigint
);


--
-- Name: skp_file_account_assoc; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_file_account_assoc (
    account_fk bigint NOT NULL,
    file_fk bigint NOT NULL
);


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
-- Name: skp_licence; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_licence (
    id bigint NOT NULL,
    inserted_at timestamp without time zone,
    status character varying(255),
    updated_at timestamp without time zone,
    country character varying(255),
    title character varying(255)
);


--
-- Name: skp_licence_type_assoc; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_licence_type_assoc (
    account_fk bigint NOT NULL,
    type character varying(255) NOT NULL
);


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
    account_fk bigint,
    user_fk bigint
);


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
-- Name: skp_permission; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_permission (
    id bigint NOT NULL,
    inserted_at timestamp without time zone,
    status character varying(255),
    updated_at timestamp without time zone
);


--
-- Name: skp_qualification; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_qualification (
    id bigint NOT NULL,
    inserted_at timestamp without time zone,
    status character varying(255),
    updated_at timestamp without time zone,
    other character varying(255),
    licence_fk bigint,
    account_fk bigint
);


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
-- Name: skp_user_account_assoc; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_user_account_assoc (
    account_fk bigint NOT NULL,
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
-- Name: skp_user_role_assoc; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_user_role_assoc (
    role_fk bigint NOT NULL,
    user_fk bigint NOT NULL
);


--
-- Name: tag_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.tag_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: user_details_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.user_details_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: user_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.user_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Data for Name: skp_account; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_account (id, inserted_at, status, updated_at, bio, birthday, phone_dial_code, phone_raw_value, phone_value) FROM stdin;
1	2021-07-31 19:44:52.559	\N	2021-07-31 19:44:52.559	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
2	2021-07-31 19:44:52.559	\N	2021-07-31 19:44:52.559	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
3	2021-07-31 19:44:52.559	\N	2021-07-31 19:44:52.559	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
4	2021-07-31 19:44:52.559	\N	2021-07-31 19:44:52.559	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
5	2021-07-31 19:44:52.559	\N	2021-07-31 19:44:52.559	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
6	2021-07-31 19:44:52.559	\N	2021-07-31 19:44:52.559	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
7	2021-07-31 19:44:52.559	\N	2021-07-31 19:44:52.559	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
8	2021-07-31 19:44:52.559	\N	2021-07-31 19:44:52.559	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
9	2021-07-31 19:44:52.559	\N	2021-07-31 19:44:52.559	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
10	2021-07-31 19:44:52.559	\N	2021-07-31 19:44:52.559	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
11	2021-07-31 19:44:52.559	\N	2021-07-31 19:44:52.559	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
12	2021-07-31 19:44:52.559	\N	2021-07-31 19:44:52.559	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
13	2021-07-31 19:44:52.559	\N	2021-07-31 19:44:52.559	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
14	2021-07-31 19:44:52.559	\N	2021-07-31 19:44:52.559	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
15	2021-07-31 19:44:52.559	\N	2021-07-31 19:44:52.559	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
16	2021-07-31 19:44:52.559	\N	2021-07-31 19:44:52.559	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
17	2021-07-31 19:44:52.559	\N	2021-07-31 19:44:52.559	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
18	2021-07-31 19:44:52.559	\N	2021-07-31 19:44:52.559	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
19	2021-07-31 19:44:52.559	\N	2021-07-31 19:44:52.559	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
20	2021-07-31 19:44:52.559	\N	2021-07-31 19:44:52.559	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
22	2021-07-31 21:45:50.126	\N	2021-07-31 21:45:50.126	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
23	2021-07-31 21:45:50.126	\N	2021-07-31 21:45:50.126	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
24	2021-07-31 21:45:50.126	\N	2021-07-31 21:45:50.126	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
25	2021-07-31 21:45:50.126	\N	2021-07-31 21:45:50.126	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
26	2021-07-31 21:45:50.126	\N	2021-07-31 21:45:50.126	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
27	2021-07-31 21:45:50.126	\N	2021-07-31 21:45:50.126	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
28	2021-07-31 21:45:50.126	\N	2021-07-31 21:45:50.126	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
29	2021-07-31 21:45:50.126	\N	2021-07-31 21:45:50.126	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
30	2021-07-31 21:45:50.126	\N	2021-07-31 21:45:50.126	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
31	2021-07-31 21:45:50.126	\N	2021-07-31 21:45:50.126	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
32	2021-07-31 21:45:50.126	\N	2021-07-31 21:45:50.126	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
33	2021-07-31 21:45:50.126	\N	2021-07-31 21:45:50.126	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
34	2021-07-31 21:45:50.126	\N	2021-07-31 21:45:50.126	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
35	2021-07-31 21:45:50.126	\N	2021-07-31 21:45:50.126	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
36	2021-07-31 21:45:50.126	\N	2021-07-31 21:45:50.126	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
37	2021-07-31 21:45:50.126	\N	2021-07-31 21:45:50.126	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
38	2021-07-31 21:45:50.126	\N	2021-07-31 21:45:50.126	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
39	2021-07-31 21:45:50.126	\N	2021-07-31 21:45:50.126	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
40	2021-07-31 21:45:50.126	\N	2021-07-31 21:45:50.126	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
41	2021-07-31 21:45:50.126	\N	2021-07-31 21:45:50.126	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
42	2021-07-31 22:01:03.913	\N	2021-07-31 22:01:03.913	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
43	2021-07-31 22:01:03.913	\N	2021-07-31 22:01:03.913	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
44	2021-07-31 22:01:03.913	\N	2021-07-31 22:01:03.913	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
45	2021-07-31 22:01:03.913	\N	2021-07-31 22:01:03.913	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
46	2021-07-31 22:01:03.913	\N	2021-07-31 22:01:03.913	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
47	2021-07-31 22:01:03.913	\N	2021-07-31 22:01:03.913	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
48	2021-07-31 22:01:03.913	\N	2021-07-31 22:01:03.913	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
49	2021-07-31 22:01:03.913	\N	2021-07-31 22:01:03.913	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
50	2021-07-31 22:01:03.913	\N	2021-07-31 22:01:03.913	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
51	2021-07-31 22:01:03.913	\N	2021-07-31 22:01:03.913	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
52	2021-07-31 22:01:03.913	\N	2021-07-31 22:01:03.913	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
53	2021-07-31 22:01:03.913	\N	2021-07-31 22:01:03.913	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
54	2021-07-31 22:01:03.913	\N	2021-07-31 22:01:03.913	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
55	2021-07-31 22:01:03.913	\N	2021-07-31 22:01:03.913	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
56	2021-07-31 22:01:03.913	\N	2021-07-31 22:01:03.913	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
57	2021-07-31 22:01:03.913	\N	2021-07-31 22:01:03.913	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
58	2021-07-31 22:01:03.913	\N	2021-07-31 22:01:03.913	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
59	2021-07-31 22:01:03.913	\N	2021-07-31 22:01:03.913	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
60	2021-07-31 22:01:03.913	\N	2021-07-31 22:01:03.913	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
61	2021-07-31 22:01:03.913	\N	2021-07-31 22:01:03.913	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-31 00:00:00	30	1234567890	301234567890
21	2021-07-31 19:48:04.867	DRAFT	2021-08-01 01:22:22.57	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-07-29 00:00:00	+30	\N	\N
62	2021-08-01 01:29:22.6	ACTIVE	2021-08-01 01:29:22.6	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-08-01 00:00:00	30	1234567890	301234567890
63	2021-08-01 01:29:22.6	ACTIVE	2021-08-01 01:29:22.6	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-08-01 00:00:00	30	1234567890	301234567890
64	2021-08-01 01:29:22.6	ACTIVE	2021-08-01 01:29:22.6	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-08-01 00:00:00	30	1234567890	301234567890
65	2021-08-01 01:29:22.6	ACTIVE	2021-08-01 01:29:22.6	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-08-01 00:00:00	30	1234567890	301234567890
66	2021-08-01 01:29:22.6	ACTIVE	2021-08-01 01:29:22.6	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-08-01 00:00:00	30	1234567890	301234567890
67	2021-08-01 01:29:22.6	ACTIVE	2021-08-01 01:29:22.6	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-08-01 00:00:00	30	1234567890	301234567890
68	2021-08-01 01:29:22.6	ACTIVE	2021-08-01 01:29:22.6	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-08-01 00:00:00	30	1234567890	301234567890
69	2021-08-01 01:29:22.6	ACTIVE	2021-08-01 01:29:22.6	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-08-01 00:00:00	30	1234567890	301234567890
70	2021-08-01 01:29:22.6	ACTIVE	2021-08-01 01:29:22.6	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-08-01 00:00:00	30	1234567890	301234567890
71	2021-08-01 01:29:22.6	ACTIVE	2021-08-01 01:29:22.6	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-08-01 00:00:00	30	1234567890	301234567890
72	2021-08-01 01:29:22.6	ACTIVE	2021-08-01 01:29:22.6	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-08-01 00:00:00	30	1234567890	301234567890
73	2021-08-01 01:29:22.6	ACTIVE	2021-08-01 01:29:22.6	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-08-01 00:00:00	30	1234567890	301234567890
74	2021-08-01 01:29:22.6	ACTIVE	2021-08-01 01:29:22.6	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-08-01 00:00:00	30	1234567890	301234567890
75	2021-08-01 01:29:22.6	ACTIVE	2021-08-01 01:29:22.6	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-08-01 00:00:00	30	1234567890	301234567890
76	2021-08-01 01:29:22.6	ACTIVE	2021-08-01 01:29:22.6	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-08-01 00:00:00	30	1234567890	301234567890
77	2021-08-01 01:29:22.6	ACTIVE	2021-08-01 01:29:22.6	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-08-01 00:00:00	30	1234567890	301234567890
78	2021-08-01 01:29:22.6	ACTIVE	2021-08-01 01:29:22.6	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-08-01 00:00:00	30	1234567890	301234567890
79	2021-08-01 01:29:22.6	ACTIVE	2021-08-01 01:29:22.6	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-08-01 00:00:00	30	1234567890	301234567890
80	2021-08-01 01:29:22.6	ACTIVE	2021-08-01 01:29:22.6	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-08-01 00:00:00	30	1234567890	301234567890
81	2021-08-01 01:29:22.6	ACTIVE	2021-08-01 01:29:22.6	Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.	2021-08-01 00:00:00	30	1234567890	301234567890
\.


--
-- Data for Name: skp_account_area_group_assoc; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_account_area_group_assoc (account_fk, area_group_fk) FROM stdin;
1	2
1	1
1	4
1	3
2	2
2	1
2	4
2	3
3	2
3	1
3	4
3	3
4	2
4	1
4	4
4	3
5	2
5	1
5	4
5	3
6	2
6	1
6	4
6	3
7	2
7	1
7	4
7	3
8	2
8	1
8	4
8	3
9	2
9	1
9	4
9	3
10	2
10	1
10	4
10	3
11	2
11	1
11	4
11	3
12	2
12	1
12	4
12	3
13	2
13	1
13	4
13	3
14	2
14	1
14	4
14	3
15	2
15	1
15	4
15	3
16	2
16	1
16	4
16	3
17	2
17	1
17	4
17	3
18	2
18	1
18	4
18	3
19	2
19	1
19	4
19	3
20	2
20	1
20	4
20	3
22	2
22	1
22	4
22	3
23	2
23	1
23	4
23	3
24	2
24	1
24	4
24	3
25	2
25	1
25	4
25	3
26	2
26	1
26	4
26	3
27	2
27	1
27	4
27	3
28	2
28	1
28	4
28	3
29	2
29	1
29	4
29	3
30	2
30	1
30	4
30	3
31	2
31	1
31	4
31	3
32	2
32	1
32	4
32	3
33	2
33	1
33	4
33	3
34	2
34	1
34	4
34	3
35	2
35	1
35	4
35	3
36	2
36	1
36	4
36	3
37	2
37	1
37	4
37	3
38	2
38	1
38	4
38	3
39	2
39	1
39	4
39	3
40	2
40	1
40	4
40	3
41	2
41	1
41	4
41	3
42	2
42	1
42	4
42	3
43	2
43	1
43	4
43	3
44	2
44	1
44	4
44	3
45	2
45	1
45	4
45	3
46	2
46	1
46	4
46	3
47	2
47	1
47	4
47	3
48	2
48	1
48	4
48	3
49	2
49	1
49	4
49	3
50	2
50	1
50	4
50	3
51	2
51	1
51	4
51	3
52	2
52	1
52	4
52	3
53	2
53	1
53	4
53	3
54	2
54	1
54	4
54	3
55	2
55	1
55	4
55	3
56	2
56	1
56	4
56	3
57	2
57	1
57	4
57	3
58	2
58	1
58	4
58	3
59	2
59	1
59	4
59	3
60	2
60	1
60	4
60	3
61	2
61	1
61	4
61	3
62	2
62	1
62	4
62	3
63	2
63	1
63	4
63	3
64	2
64	1
64	4
64	3
65	2
65	1
65	4
65	3
66	2
66	1
66	4
66	3
67	2
67	1
67	4
67	3
68	2
68	1
68	4
68	3
69	2
69	1
69	4
69	3
70	2
70	1
70	4
70	3
71	2
71	1
71	4
71	3
72	2
72	1
72	4
72	3
73	2
73	1
73	4
73	3
74	2
74	1
74	4
74	3
75	2
75	1
75	4
75	3
76	2
76	1
76	4
76	3
77	2
77	1
77	4
77	3
78	2
78	1
78	4
78	3
79	2
79	1
79	4
79	3
80	2
80	1
80	4
80	3
81	2
81	1
81	4
81	3
\.


--
-- Data for Name: skp_account_language_assoc; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_account_language_assoc (account_fk, language_fk) FROM stdin;
1	2
1	1
2	2
2	1
3	2
3	1
4	2
4	1
5	2
5	1
6	2
6	1
7	2
7	1
8	2
8	1
9	2
9	1
10	2
10	1
11	2
11	1
12	2
12	1
13	2
13	1
14	2
14	1
15	2
15	1
16	2
16	1
17	2
17	1
18	2
18	1
19	2
19	1
20	2
20	1
22	2
22	1
23	2
23	1
24	2
24	1
25	2
25	1
26	2
26	1
27	2
27	1
28	2
28	1
29	2
29	1
30	2
30	1
31	2
31	1
32	2
32	1
33	2
33	1
34	2
34	1
35	2
35	1
36	2
36	1
37	2
37	1
38	2
38	1
39	2
39	1
40	2
40	1
41	2
41	1
42	2
42	1
43	2
43	1
44	2
44	1
45	2
45	1
46	2
46	1
47	2
47	1
48	2
48	1
49	2
49	1
50	2
50	1
51	2
51	1
52	2
52	1
53	2
53	1
54	2
54	1
55	2
55	1
56	2
56	1
57	2
57	1
58	2
58	1
59	2
59	1
60	2
60	1
61	2
61	1
62	2
62	1
63	2
63	1
64	2
64	1
65	2
65	1
66	2
66	1
67	2
67	1
68	2
68	1
69	2
69	1
70	2
70	1
71	2
71	1
72	2
72	1
73	2
73	1
74	2
74	1
75	2
75	1
76	2
76	1
77	2
77	1
78	2
78	1
79	2
79	1
80	2
80	1
81	2
81	1
\.


--
-- Data for Name: skp_account_review_assoc; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_account_review_assoc (account_fk, review_fk) FROM stdin;
\.


--
-- Data for Name: skp_account_tag_assoc; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_account_tag_assoc (account_fk, tag_fk) FROM stdin;
1	2
1	3
1	1
2	2
2	3
2	1
3	2
3	3
3	1
4	2
4	3
4	1
5	2
5	3
5	1
6	2
6	3
6	1
7	2
7	3
7	1
8	2
8	3
8	1
9	2
9	3
9	1
10	2
10	3
10	1
11	2
11	3
11	1
12	2
12	3
12	1
13	2
13	3
13	1
14	2
14	3
14	1
15	2
15	3
15	1
16	2
16	3
16	1
17	2
17	3
17	1
18	2
18	3
18	1
19	2
19	3
19	1
20	2
20	3
20	1
22	2
22	3
22	1
23	2
23	3
23	1
24	2
24	3
24	1
25	2
25	3
25	1
26	2
26	3
26	1
27	2
27	3
27	1
28	2
28	3
28	1
29	2
29	3
29	1
30	2
30	3
30	1
31	2
31	3
31	1
32	2
32	3
32	1
33	2
33	3
33	1
34	2
34	3
34	1
35	2
35	3
35	1
36	2
36	3
36	1
37	2
37	3
37	1
38	2
38	3
38	1
39	2
39	3
39	1
40	2
40	3
40	1
41	2
41	3
41	1
42	2
42	3
42	1
43	2
43	3
43	1
44	2
44	3
44	1
45	2
45	3
45	1
46	2
46	3
46	1
47	2
47	3
47	1
48	2
48	3
48	1
49	2
49	3
49	1
50	2
50	3
50	1
51	2
51	3
51	1
52	2
52	3
52	1
53	2
53	3
53	1
54	2
54	3
54	1
55	2
55	3
55	1
56	2
56	3
56	1
57	2
57	3
57	1
58	2
58	3
58	1
59	2
59	3
59	1
60	2
60	3
60	1
61	2
61	3
61	1
62	2
62	3
62	1
63	2
63	3
63	1
64	2
64	3
64	1
65	2
65	3
65	1
66	2
66	3
66	1
67	2
67	3
67	1
68	2
68	3
68	1
69	2
69	3
69	1
70	2
70	3
70	1
71	2
71	3
71	1
72	2
72	3
72	1
73	2
73	3
73	1
74	2
74	3
74	1
75	2
75	3
75	1
76	2
76	3
76	1
77	2
77	3
77	1
78	2
78	3
78	1
79	2
79	3
79	1
80	2
80	3
80	1
81	2
81	3
81	1
\.


--
-- Data for Name: skp_account_type_assoc; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_account_type_assoc (account_fk, type) FROM stdin;
1	SKIPPER
2	SKIPPER
3	SKIPPER
4	SKIPPER
5	SKIPPER
6	SKIPPER
7	SKIPPER
8	SKIPPER
9	SKIPPER
10	SKIPPER
11	SKIPPER
12	SKIPPER
13	SKIPPER
14	SKIPPER
15	SKIPPER
16	SKIPPER
17	SKIPPER
18	SKIPPER
19	SKIPPER
20	SKIPPER
21	SKIPPER
22	SKIPPER
23	SKIPPER
24	SKIPPER
25	SKIPPER
26	SKIPPER
27	SKIPPER
28	SKIPPER
29	SKIPPER
30	SKIPPER
31	SKIPPER
32	SKIPPER
33	SKIPPER
34	SKIPPER
35	SKIPPER
36	SKIPPER
37	SKIPPER
38	SKIPPER
39	SKIPPER
40	SKIPPER
41	SKIPPER
42	SKIPPER
43	SKIPPER
44	SKIPPER
45	SKIPPER
46	SKIPPER
47	SKIPPER
48	SKIPPER
49	SKIPPER
50	SKIPPER
51	SKIPPER
52	SKIPPER
53	SKIPPER
54	SKIPPER
55	SKIPPER
56	SKIPPER
57	SKIPPER
58	SKIPPER
59	SKIPPER
60	SKIPPER
61	SKIPPER
62	SKIPPER
63	SKIPPER
64	SKIPPER
65	SKIPPER
66	SKIPPER
67	SKIPPER
68	SKIPPER
69	SKIPPER
70	SKIPPER
71	SKIPPER
72	SKIPPER
73	SKIPPER
74	SKIPPER
75	SKIPPER
76	SKIPPER
77	SKIPPER
78	SKIPPER
79	SKIPPER
80	SKIPPER
81	SKIPPER
\.


--
-- Data for Name: skp_area; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk) FROM stdin;
1	\N	\N	2021-08-01 01:29:22.077	area.mykonos	1
\.


--
-- Data for Name: skp_area_group; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_area_group (id, inserted_at, status, updated_at, code) FROM stdin;
1	\N	\N	2021-08-01 01:29:22.005	area.group.cyclades
2	\N	\N	2021-08-01 01:29:22.005	area.group.ionian
3	\N	\N	2021-08-01 01:29:22.005	area.group.sporades
4	\N	\N	2021-08-01 01:29:22.005	area.group.dodecanese
5	\N	\N	2021-08-01 01:29:22.005	area.group.saronic
6	\N	\N	2021-08-01 01:29:22.005	area.group.peloponnese
7	\N	\N	2021-08-01 01:29:22.005	area.group.crete
8	\N	\N	2021-08-01 01:29:22.005	area.group.northern.greece
\.


--
-- Data for Name: skp_availability; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_availability (id, inserted_at, status, updated_at, eurocents, date_from, date_to, availability_config_fk) FROM stdin;
1	\N	\N	\N	57800	\N	\N	1
2	\N	\N	\N	57800	\N	\N	2
3	\N	\N	\N	57800	\N	\N	3
4	\N	\N	\N	57800	\N	\N	4
5	\N	\N	\N	57800	\N	\N	5
6	\N	\N	\N	57800	\N	\N	6
7	\N	\N	\N	57800	\N	\N	7
8	\N	\N	\N	57800	\N	\N	8
9	\N	\N	\N	57800	\N	\N	9
10	\N	\N	\N	57800	\N	\N	10
11	\N	\N	\N	57800	\N	\N	11
12	\N	\N	\N	57800	\N	\N	12
13	\N	\N	\N	57800	\N	\N	13
14	\N	\N	\N	57800	\N	\N	14
15	\N	\N	\N	57800	\N	\N	15
16	\N	\N	\N	57800	\N	\N	16
17	\N	\N	\N	57800	\N	\N	17
18	\N	\N	\N	57800	\N	\N	18
19	\N	\N	\N	57800	\N	\N	19
20	\N	\N	\N	57800	\N	\N	20
21	\N	\N	\N	57800	\N	\N	21
22	\N	\N	\N	57800	\N	\N	22
23	\N	\N	\N	57800	\N	\N	23
24	\N	\N	\N	57800	\N	\N	24
25	\N	\N	\N	57800	\N	\N	25
26	\N	\N	\N	57800	\N	\N	26
27	\N	\N	\N	57800	\N	\N	27
28	\N	\N	\N	57800	\N	\N	28
29	\N	\N	\N	57800	\N	\N	29
30	\N	\N	\N	57800	\N	\N	30
31	\N	\N	\N	57800	\N	\N	31
32	\N	\N	\N	57800	\N	\N	32
33	\N	\N	\N	57800	\N	\N	33
34	\N	\N	\N	57800	\N	\N	34
35	\N	\N	\N	57800	\N	\N	35
36	\N	\N	\N	57800	\N	\N	36
37	\N	\N	\N	57800	\N	\N	37
38	\N	\N	\N	57800	\N	\N	38
39	\N	\N	\N	57800	\N	\N	39
40	\N	\N	\N	57800	\N	\N	40
41	\N	\N	\N	57800	\N	\N	41
42	\N	\N	\N	57800	\N	\N	42
43	\N	\N	\N	57800	\N	\N	43
44	\N	\N	\N	57800	\N	\N	44
45	\N	\N	\N	57800	\N	\N	45
46	\N	\N	\N	57800	\N	\N	46
47	\N	\N	\N	57800	\N	\N	47
48	\N	\N	\N	57800	\N	\N	48
49	\N	\N	\N	57800	\N	\N	49
50	\N	\N	\N	57800	\N	\N	50
51	\N	\N	\N	57800	\N	\N	51
52	\N	\N	\N	57800	\N	\N	52
53	\N	\N	\N	57800	\N	\N	53
54	\N	\N	\N	57800	\N	\N	54
55	\N	\N	\N	57800	\N	\N	55
56	\N	\N	\N	57800	\N	\N	56
57	\N	\N	\N	57800	\N	\N	57
58	\N	\N	\N	57800	\N	\N	58
59	\N	\N	\N	57800	\N	\N	59
60	\N	\N	\N	57800	\N	\N	60
61	\N	\N	\N	57800	\N	\N	61
62	\N	\N	\N	57800	\N	\N	62
63	\N	\N	\N	57800	\N	\N	63
64	\N	\N	\N	57800	\N	\N	64
65	\N	\N	\N	57800	\N	\N	65
66	\N	\N	\N	57800	\N	\N	66
67	\N	\N	\N	57800	\N	\N	67
68	\N	\N	\N	57800	\N	\N	68
69	\N	\N	\N	57800	\N	\N	69
70	\N	\N	\N	57800	\N	\N	70
71	\N	\N	\N	57800	\N	\N	71
72	\N	\N	\N	57800	\N	\N	72
73	\N	\N	\N	57800	\N	\N	73
74	\N	\N	\N	57800	\N	\N	74
75	\N	\N	\N	57800	\N	\N	75
76	\N	\N	\N	57800	\N	\N	76
77	\N	\N	\N	57800	\N	\N	77
78	\N	\N	\N	57800	\N	\N	78
79	\N	\N	\N	57800	\N	\N	79
80	\N	\N	\N	57800	\N	\N	80
\.


--
-- Data for Name: skp_availability_config; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_availability_config (id, inserted_at, status, updated_at, max_days, min_days, require_approval, account_fk) FROM stdin;
1	2021-07-31 19:44:52.68	\N	2021-07-31 19:44:52.68	7	2	t	1
2	2021-07-31 19:44:52.68	\N	2021-07-31 19:44:52.68	7	2	t	2
3	2021-07-31 19:44:52.68	\N	2021-07-31 19:44:52.68	7	2	t	3
4	2021-07-31 19:44:52.68	\N	2021-07-31 19:44:52.68	7	2	t	4
5	2021-07-31 19:44:52.68	\N	2021-07-31 19:44:52.68	7	2	t	5
6	2021-07-31 19:44:52.68	\N	2021-07-31 19:44:52.68	7	2	t	6
7	2021-07-31 19:44:52.68	\N	2021-07-31 19:44:52.68	7	2	t	7
8	2021-07-31 19:44:52.68	\N	2021-07-31 19:44:52.68	7	2	t	8
9	2021-07-31 19:44:52.68	\N	2021-07-31 19:44:52.68	7	2	t	9
10	2021-07-31 19:44:52.68	\N	2021-07-31 19:44:52.68	7	2	t	10
11	2021-07-31 19:44:52.68	\N	2021-07-31 19:44:52.68	7	2	t	11
12	2021-07-31 19:44:52.68	\N	2021-07-31 19:44:52.68	7	2	t	12
13	2021-07-31 19:44:52.68	\N	2021-07-31 19:44:52.68	7	2	t	13
14	2021-07-31 19:44:52.68	\N	2021-07-31 19:44:52.68	7	2	t	14
15	2021-07-31 19:44:52.68	\N	2021-07-31 19:44:52.68	7	2	t	15
16	2021-07-31 19:44:52.68	\N	2021-07-31 19:44:52.68	7	2	t	16
17	2021-07-31 19:44:52.68	\N	2021-07-31 19:44:52.68	7	2	t	17
18	2021-07-31 19:44:52.68	\N	2021-07-31 19:44:52.68	7	2	t	18
19	2021-07-31 19:44:52.68	\N	2021-07-31 19:44:52.68	7	2	t	19
20	2021-07-31 19:44:52.68	\N	2021-07-31 19:44:52.68	7	2	t	20
21	2021-07-31 21:45:50.242	\N	2021-07-31 21:45:50.242	7	2	t	22
22	2021-07-31 21:45:50.242	\N	2021-07-31 21:45:50.242	7	2	t	23
23	2021-07-31 21:45:50.242	\N	2021-07-31 21:45:50.242	7	2	t	24
24	2021-07-31 21:45:50.242	\N	2021-07-31 21:45:50.242	7	2	t	25
25	2021-07-31 21:45:50.242	\N	2021-07-31 21:45:50.242	7	2	t	26
26	2021-07-31 21:45:50.242	\N	2021-07-31 21:45:50.242	7	2	t	27
27	2021-07-31 21:45:50.242	\N	2021-07-31 21:45:50.242	7	2	t	28
28	2021-07-31 21:45:50.242	\N	2021-07-31 21:45:50.242	7	2	t	29
29	2021-07-31 21:45:50.242	\N	2021-07-31 21:45:50.242	7	2	t	30
30	2021-07-31 21:45:50.242	\N	2021-07-31 21:45:50.242	7	2	t	31
31	2021-07-31 21:45:50.242	\N	2021-07-31 21:45:50.242	7	2	t	32
32	2021-07-31 21:45:50.242	\N	2021-07-31 21:45:50.242	7	2	t	33
33	2021-07-31 21:45:50.242	\N	2021-07-31 21:45:50.242	7	2	t	34
34	2021-07-31 21:45:50.242	\N	2021-07-31 21:45:50.242	7	2	t	35
35	2021-07-31 21:45:50.242	\N	2021-07-31 21:45:50.242	7	2	t	36
36	2021-07-31 21:45:50.242	\N	2021-07-31 21:45:50.242	7	2	t	37
37	2021-07-31 21:45:50.242	\N	2021-07-31 21:45:50.242	7	2	t	38
38	2021-07-31 21:45:50.242	\N	2021-07-31 21:45:50.242	7	2	t	39
39	2021-07-31 21:45:50.242	\N	2021-07-31 21:45:50.242	7	2	t	40
40	2021-07-31 21:45:50.242	\N	2021-07-31 21:45:50.242	7	2	t	41
41	2021-07-31 22:01:04.058	\N	2021-07-31 22:01:04.058	7	2	t	42
42	2021-07-31 22:01:04.058	\N	2021-07-31 22:01:04.058	7	2	t	43
43	2021-07-31 22:01:04.058	\N	2021-07-31 22:01:04.058	7	2	t	44
44	2021-07-31 22:01:04.058	\N	2021-07-31 22:01:04.058	7	2	t	45
45	2021-07-31 22:01:04.058	\N	2021-07-31 22:01:04.058	7	2	t	46
46	2021-07-31 22:01:04.058	\N	2021-07-31 22:01:04.058	7	2	t	47
47	2021-07-31 22:01:04.058	\N	2021-07-31 22:01:04.058	7	2	t	48
48	2021-07-31 22:01:04.058	\N	2021-07-31 22:01:04.058	7	2	t	49
49	2021-07-31 22:01:04.058	\N	2021-07-31 22:01:04.058	7	2	t	50
50	2021-07-31 22:01:04.058	\N	2021-07-31 22:01:04.058	7	2	t	51
51	2021-07-31 22:01:04.058	\N	2021-07-31 22:01:04.058	7	2	t	52
52	2021-07-31 22:01:04.058	\N	2021-07-31 22:01:04.058	7	2	t	53
53	2021-07-31 22:01:04.058	\N	2021-07-31 22:01:04.058	7	2	t	54
54	2021-07-31 22:01:04.058	\N	2021-07-31 22:01:04.058	7	2	t	55
55	2021-07-31 22:01:04.058	\N	2021-07-31 22:01:04.058	7	2	t	56
56	2021-07-31 22:01:04.058	\N	2021-07-31 22:01:04.058	7	2	t	57
57	2021-07-31 22:01:04.058	\N	2021-07-31 22:01:04.058	7	2	t	58
58	2021-07-31 22:01:04.058	\N	2021-07-31 22:01:04.058	7	2	t	59
59	2021-07-31 22:01:04.058	\N	2021-07-31 22:01:04.058	7	2	t	60
60	2021-07-31 22:01:04.058	\N	2021-07-31 22:01:04.058	7	2	t	61
61	2021-08-01 01:29:22.751	\N	2021-08-01 01:29:22.751	7	2	t	62
62	2021-08-01 01:29:22.751	\N	2021-08-01 01:29:22.751	7	2	t	63
63	2021-08-01 01:29:22.751	\N	2021-08-01 01:29:22.751	7	2	t	64
64	2021-08-01 01:29:22.751	\N	2021-08-01 01:29:22.751	7	2	t	65
65	2021-08-01 01:29:22.751	\N	2021-08-01 01:29:22.751	7	2	t	66
66	2021-08-01 01:29:22.751	\N	2021-08-01 01:29:22.751	7	2	t	67
67	2021-08-01 01:29:22.751	\N	2021-08-01 01:29:22.751	7	2	t	68
68	2021-08-01 01:29:22.751	\N	2021-08-01 01:29:22.751	7	2	t	69
69	2021-08-01 01:29:22.751	\N	2021-08-01 01:29:22.751	7	2	t	70
70	2021-08-01 01:29:22.751	\N	2021-08-01 01:29:22.751	7	2	t	71
71	2021-08-01 01:29:22.751	\N	2021-08-01 01:29:22.751	7	2	t	72
72	2021-08-01 01:29:22.751	\N	2021-08-01 01:29:22.751	7	2	t	73
73	2021-08-01 01:29:22.751	\N	2021-08-01 01:29:22.751	7	2	t	74
74	2021-08-01 01:29:22.751	\N	2021-08-01 01:29:22.751	7	2	t	75
75	2021-08-01 01:29:22.751	\N	2021-08-01 01:29:22.751	7	2	t	76
76	2021-08-01 01:29:22.751	\N	2021-08-01 01:29:22.751	7	2	t	77
77	2021-08-01 01:29:22.751	\N	2021-08-01 01:29:22.751	7	2	t	78
78	2021-08-01 01:29:22.751	\N	2021-08-01 01:29:22.751	7	2	t	79
79	2021-08-01 01:29:22.751	\N	2021-08-01 01:29:22.751	7	2	t	80
80	2021-08-01 01:29:22.751	\N	2021-08-01 01:29:22.751	7	2	t	81
\.


--
-- Data for Name: skp_availability_item; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_availability_item (id, inserted_at, status, updated_at, date, availability_fk) FROM stdin;
1	\N	AVAILABLE	\N	2021-07-31 00:00:00	1
2	\N	AVAILABLE	\N	2021-08-01 00:00:00	1
3	\N	AVAILABLE	\N	2021-08-02 00:00:00	1
4	\N	AVAILABLE	\N	2021-08-03 00:00:00	1
5	\N	AVAILABLE	\N	2021-08-04 00:00:00	1
6	\N	AVAILABLE	\N	2021-08-05 00:00:00	1
7	\N	AVAILABLE	\N	2021-08-06 00:00:00	1
8	\N	AVAILABLE	\N	2021-08-07 00:00:00	1
9	\N	AVAILABLE	\N	2021-08-08 00:00:00	1
10	\N	AVAILABLE	\N	2021-08-09 00:00:00	1
11	\N	AVAILABLE	\N	2021-08-10 00:00:00	1
12	\N	AVAILABLE	\N	2021-08-11 00:00:00	1
13	\N	AVAILABLE	\N	2021-08-12 00:00:00	1
14	\N	AVAILABLE	\N	2021-08-13 00:00:00	1
15	\N	AVAILABLE	\N	2021-08-14 00:00:00	1
16	\N	AVAILABLE	\N	2021-08-15 00:00:00	1
17	\N	AVAILABLE	\N	2021-08-16 00:00:00	1
18	\N	AVAILABLE	\N	2021-08-17 00:00:00	1
19	\N	AVAILABLE	\N	2021-08-18 00:00:00	1
20	\N	AVAILABLE	\N	2021-08-19 00:00:00	1
21	\N	AVAILABLE	\N	2021-08-20 00:00:00	1
22	\N	AVAILABLE	\N	2021-08-21 00:00:00	1
23	\N	AVAILABLE	\N	2021-08-22 00:00:00	1
24	\N	AVAILABLE	\N	2021-08-23 00:00:00	1
25	\N	AVAILABLE	\N	2021-08-24 00:00:00	1
26	\N	AVAILABLE	\N	2021-08-25 00:00:00	1
27	\N	AVAILABLE	\N	2021-08-26 00:00:00	1
28	\N	AVAILABLE	\N	2021-08-27 00:00:00	1
29	\N	AVAILABLE	\N	2021-08-28 00:00:00	1
30	\N	AVAILABLE	\N	2021-08-29 00:00:00	1
31	\N	AVAILABLE	\N	2021-07-31 00:00:00	2
32	\N	AVAILABLE	\N	2021-08-01 00:00:00	2
33	\N	AVAILABLE	\N	2021-08-02 00:00:00	2
34	\N	AVAILABLE	\N	2021-08-03 00:00:00	2
35	\N	AVAILABLE	\N	2021-08-04 00:00:00	2
36	\N	AVAILABLE	\N	2021-08-05 00:00:00	2
37	\N	AVAILABLE	\N	2021-08-06 00:00:00	2
38	\N	AVAILABLE	\N	2021-08-07 00:00:00	2
39	\N	AVAILABLE	\N	2021-08-08 00:00:00	2
40	\N	AVAILABLE	\N	2021-08-09 00:00:00	2
41	\N	AVAILABLE	\N	2021-08-10 00:00:00	2
42	\N	AVAILABLE	\N	2021-08-11 00:00:00	2
43	\N	AVAILABLE	\N	2021-08-12 00:00:00	2
44	\N	AVAILABLE	\N	2021-08-13 00:00:00	2
45	\N	AVAILABLE	\N	2021-08-14 00:00:00	2
46	\N	AVAILABLE	\N	2021-08-15 00:00:00	2
47	\N	AVAILABLE	\N	2021-08-16 00:00:00	2
48	\N	AVAILABLE	\N	2021-08-17 00:00:00	2
49	\N	AVAILABLE	\N	2021-08-18 00:00:00	2
50	\N	AVAILABLE	\N	2021-08-19 00:00:00	2
51	\N	AVAILABLE	\N	2021-08-20 00:00:00	2
52	\N	AVAILABLE	\N	2021-08-21 00:00:00	2
53	\N	AVAILABLE	\N	2021-08-22 00:00:00	2
54	\N	AVAILABLE	\N	2021-08-23 00:00:00	2
55	\N	AVAILABLE	\N	2021-08-24 00:00:00	2
56	\N	AVAILABLE	\N	2021-08-25 00:00:00	2
57	\N	AVAILABLE	\N	2021-08-26 00:00:00	2
58	\N	AVAILABLE	\N	2021-08-27 00:00:00	2
59	\N	AVAILABLE	\N	2021-08-28 00:00:00	2
60	\N	AVAILABLE	\N	2021-08-29 00:00:00	2
61	\N	AVAILABLE	\N	2021-07-31 00:00:00	3
62	\N	AVAILABLE	\N	2021-08-01 00:00:00	3
63	\N	AVAILABLE	\N	2021-08-02 00:00:00	3
64	\N	AVAILABLE	\N	2021-08-03 00:00:00	3
65	\N	AVAILABLE	\N	2021-08-04 00:00:00	3
66	\N	AVAILABLE	\N	2021-08-05 00:00:00	3
67	\N	AVAILABLE	\N	2021-08-06 00:00:00	3
68	\N	AVAILABLE	\N	2021-08-07 00:00:00	3
69	\N	AVAILABLE	\N	2021-08-08 00:00:00	3
70	\N	AVAILABLE	\N	2021-08-09 00:00:00	3
71	\N	AVAILABLE	\N	2021-08-10 00:00:00	3
72	\N	AVAILABLE	\N	2021-08-11 00:00:00	3
73	\N	AVAILABLE	\N	2021-08-12 00:00:00	3
74	\N	AVAILABLE	\N	2021-08-13 00:00:00	3
75	\N	AVAILABLE	\N	2021-08-14 00:00:00	3
76	\N	AVAILABLE	\N	2021-08-15 00:00:00	3
77	\N	AVAILABLE	\N	2021-08-16 00:00:00	3
78	\N	AVAILABLE	\N	2021-08-17 00:00:00	3
79	\N	AVAILABLE	\N	2021-08-18 00:00:00	3
80	\N	AVAILABLE	\N	2021-08-19 00:00:00	3
81	\N	AVAILABLE	\N	2021-08-20 00:00:00	3
82	\N	AVAILABLE	\N	2021-08-21 00:00:00	3
83	\N	AVAILABLE	\N	2021-08-22 00:00:00	3
84	\N	AVAILABLE	\N	2021-08-23 00:00:00	3
85	\N	AVAILABLE	\N	2021-08-24 00:00:00	3
86	\N	AVAILABLE	\N	2021-08-25 00:00:00	3
87	\N	AVAILABLE	\N	2021-08-26 00:00:00	3
88	\N	AVAILABLE	\N	2021-08-27 00:00:00	3
89	\N	AVAILABLE	\N	2021-08-28 00:00:00	3
90	\N	AVAILABLE	\N	2021-08-29 00:00:00	3
91	\N	AVAILABLE	\N	2021-07-31 00:00:00	4
92	\N	AVAILABLE	\N	2021-08-01 00:00:00	4
93	\N	AVAILABLE	\N	2021-08-02 00:00:00	4
94	\N	AVAILABLE	\N	2021-08-03 00:00:00	4
95	\N	AVAILABLE	\N	2021-08-04 00:00:00	4
96	\N	AVAILABLE	\N	2021-08-05 00:00:00	4
97	\N	AVAILABLE	\N	2021-08-06 00:00:00	4
98	\N	AVAILABLE	\N	2021-08-07 00:00:00	4
99	\N	AVAILABLE	\N	2021-08-08 00:00:00	4
100	\N	AVAILABLE	\N	2021-08-09 00:00:00	4
101	\N	AVAILABLE	\N	2021-08-10 00:00:00	4
102	\N	AVAILABLE	\N	2021-08-11 00:00:00	4
103	\N	AVAILABLE	\N	2021-08-12 00:00:00	4
104	\N	AVAILABLE	\N	2021-08-13 00:00:00	4
105	\N	AVAILABLE	\N	2021-08-14 00:00:00	4
106	\N	AVAILABLE	\N	2021-08-15 00:00:00	4
107	\N	AVAILABLE	\N	2021-08-16 00:00:00	4
108	\N	AVAILABLE	\N	2021-08-17 00:00:00	4
109	\N	AVAILABLE	\N	2021-08-18 00:00:00	4
110	\N	AVAILABLE	\N	2021-08-19 00:00:00	4
111	\N	AVAILABLE	\N	2021-08-20 00:00:00	4
112	\N	AVAILABLE	\N	2021-08-21 00:00:00	4
113	\N	AVAILABLE	\N	2021-08-22 00:00:00	4
114	\N	AVAILABLE	\N	2021-08-23 00:00:00	4
115	\N	AVAILABLE	\N	2021-08-24 00:00:00	4
116	\N	AVAILABLE	\N	2021-08-25 00:00:00	4
117	\N	AVAILABLE	\N	2021-08-26 00:00:00	4
118	\N	AVAILABLE	\N	2021-08-27 00:00:00	4
119	\N	AVAILABLE	\N	2021-08-28 00:00:00	4
120	\N	AVAILABLE	\N	2021-08-29 00:00:00	4
121	\N	AVAILABLE	\N	2021-07-31 00:00:00	5
122	\N	AVAILABLE	\N	2021-08-01 00:00:00	5
123	\N	AVAILABLE	\N	2021-08-02 00:00:00	5
124	\N	AVAILABLE	\N	2021-08-03 00:00:00	5
125	\N	AVAILABLE	\N	2021-08-04 00:00:00	5
126	\N	AVAILABLE	\N	2021-08-05 00:00:00	5
127	\N	AVAILABLE	\N	2021-08-06 00:00:00	5
128	\N	AVAILABLE	\N	2021-08-07 00:00:00	5
129	\N	AVAILABLE	\N	2021-08-08 00:00:00	5
130	\N	AVAILABLE	\N	2021-08-09 00:00:00	5
131	\N	AVAILABLE	\N	2021-08-10 00:00:00	5
132	\N	AVAILABLE	\N	2021-08-11 00:00:00	5
133	\N	AVAILABLE	\N	2021-08-12 00:00:00	5
134	\N	AVAILABLE	\N	2021-08-13 00:00:00	5
135	\N	AVAILABLE	\N	2021-08-14 00:00:00	5
136	\N	AVAILABLE	\N	2021-08-15 00:00:00	5
137	\N	AVAILABLE	\N	2021-08-16 00:00:00	5
138	\N	AVAILABLE	\N	2021-08-17 00:00:00	5
139	\N	AVAILABLE	\N	2021-08-18 00:00:00	5
140	\N	AVAILABLE	\N	2021-08-19 00:00:00	5
141	\N	AVAILABLE	\N	2021-08-20 00:00:00	5
142	\N	AVAILABLE	\N	2021-08-21 00:00:00	5
143	\N	AVAILABLE	\N	2021-08-22 00:00:00	5
144	\N	AVAILABLE	\N	2021-08-23 00:00:00	5
145	\N	AVAILABLE	\N	2021-08-24 00:00:00	5
146	\N	AVAILABLE	\N	2021-08-25 00:00:00	5
147	\N	AVAILABLE	\N	2021-08-26 00:00:00	5
148	\N	AVAILABLE	\N	2021-08-27 00:00:00	5
149	\N	AVAILABLE	\N	2021-08-28 00:00:00	5
150	\N	AVAILABLE	\N	2021-08-29 00:00:00	5
151	\N	AVAILABLE	\N	2021-07-31 00:00:00	6
152	\N	AVAILABLE	\N	2021-08-01 00:00:00	6
153	\N	AVAILABLE	\N	2021-08-02 00:00:00	6
154	\N	AVAILABLE	\N	2021-08-03 00:00:00	6
155	\N	AVAILABLE	\N	2021-08-04 00:00:00	6
156	\N	AVAILABLE	\N	2021-08-05 00:00:00	6
157	\N	AVAILABLE	\N	2021-08-06 00:00:00	6
158	\N	AVAILABLE	\N	2021-08-07 00:00:00	6
159	\N	AVAILABLE	\N	2021-08-08 00:00:00	6
160	\N	AVAILABLE	\N	2021-08-09 00:00:00	6
161	\N	AVAILABLE	\N	2021-08-10 00:00:00	6
162	\N	AVAILABLE	\N	2021-08-11 00:00:00	6
163	\N	AVAILABLE	\N	2021-08-12 00:00:00	6
164	\N	AVAILABLE	\N	2021-08-13 00:00:00	6
165	\N	AVAILABLE	\N	2021-08-14 00:00:00	6
166	\N	AVAILABLE	\N	2021-08-15 00:00:00	6
167	\N	AVAILABLE	\N	2021-08-16 00:00:00	6
168	\N	AVAILABLE	\N	2021-08-17 00:00:00	6
169	\N	AVAILABLE	\N	2021-08-18 00:00:00	6
170	\N	AVAILABLE	\N	2021-08-19 00:00:00	6
171	\N	AVAILABLE	\N	2021-08-20 00:00:00	6
172	\N	AVAILABLE	\N	2021-08-21 00:00:00	6
173	\N	AVAILABLE	\N	2021-08-22 00:00:00	6
174	\N	AVAILABLE	\N	2021-08-23 00:00:00	6
175	\N	AVAILABLE	\N	2021-08-24 00:00:00	6
176	\N	AVAILABLE	\N	2021-08-25 00:00:00	6
177	\N	AVAILABLE	\N	2021-08-26 00:00:00	6
178	\N	AVAILABLE	\N	2021-08-27 00:00:00	6
179	\N	AVAILABLE	\N	2021-08-28 00:00:00	6
180	\N	AVAILABLE	\N	2021-08-29 00:00:00	6
181	\N	AVAILABLE	\N	2021-07-31 00:00:00	7
182	\N	AVAILABLE	\N	2021-08-01 00:00:00	7
183	\N	AVAILABLE	\N	2021-08-02 00:00:00	7
184	\N	AVAILABLE	\N	2021-08-03 00:00:00	7
185	\N	AVAILABLE	\N	2021-08-04 00:00:00	7
186	\N	AVAILABLE	\N	2021-08-05 00:00:00	7
187	\N	AVAILABLE	\N	2021-08-06 00:00:00	7
188	\N	AVAILABLE	\N	2021-08-07 00:00:00	7
189	\N	AVAILABLE	\N	2021-08-08 00:00:00	7
190	\N	AVAILABLE	\N	2021-08-09 00:00:00	7
191	\N	AVAILABLE	\N	2021-08-10 00:00:00	7
192	\N	AVAILABLE	\N	2021-08-11 00:00:00	7
193	\N	AVAILABLE	\N	2021-08-12 00:00:00	7
194	\N	AVAILABLE	\N	2021-08-13 00:00:00	7
195	\N	AVAILABLE	\N	2021-08-14 00:00:00	7
196	\N	AVAILABLE	\N	2021-08-15 00:00:00	7
197	\N	AVAILABLE	\N	2021-08-16 00:00:00	7
198	\N	AVAILABLE	\N	2021-08-17 00:00:00	7
199	\N	AVAILABLE	\N	2021-08-18 00:00:00	7
200	\N	AVAILABLE	\N	2021-08-19 00:00:00	7
201	\N	AVAILABLE	\N	2021-08-20 00:00:00	7
202	\N	AVAILABLE	\N	2021-08-21 00:00:00	7
203	\N	AVAILABLE	\N	2021-08-22 00:00:00	7
204	\N	AVAILABLE	\N	2021-08-23 00:00:00	7
205	\N	AVAILABLE	\N	2021-08-24 00:00:00	7
206	\N	AVAILABLE	\N	2021-08-25 00:00:00	7
207	\N	AVAILABLE	\N	2021-08-26 00:00:00	7
208	\N	AVAILABLE	\N	2021-08-27 00:00:00	7
209	\N	AVAILABLE	\N	2021-08-28 00:00:00	7
210	\N	AVAILABLE	\N	2021-08-29 00:00:00	7
211	\N	AVAILABLE	\N	2021-07-31 00:00:00	8
212	\N	AVAILABLE	\N	2021-08-01 00:00:00	8
213	\N	AVAILABLE	\N	2021-08-02 00:00:00	8
214	\N	AVAILABLE	\N	2021-08-03 00:00:00	8
215	\N	AVAILABLE	\N	2021-08-04 00:00:00	8
216	\N	AVAILABLE	\N	2021-08-05 00:00:00	8
217	\N	AVAILABLE	\N	2021-08-06 00:00:00	8
218	\N	AVAILABLE	\N	2021-08-07 00:00:00	8
219	\N	AVAILABLE	\N	2021-08-08 00:00:00	8
220	\N	AVAILABLE	\N	2021-08-09 00:00:00	8
221	\N	AVAILABLE	\N	2021-08-10 00:00:00	8
222	\N	AVAILABLE	\N	2021-08-11 00:00:00	8
223	\N	AVAILABLE	\N	2021-08-12 00:00:00	8
224	\N	AVAILABLE	\N	2021-08-13 00:00:00	8
225	\N	AVAILABLE	\N	2021-08-14 00:00:00	8
226	\N	AVAILABLE	\N	2021-08-15 00:00:00	8
227	\N	AVAILABLE	\N	2021-08-16 00:00:00	8
228	\N	AVAILABLE	\N	2021-08-17 00:00:00	8
229	\N	AVAILABLE	\N	2021-08-18 00:00:00	8
230	\N	AVAILABLE	\N	2021-08-19 00:00:00	8
231	\N	AVAILABLE	\N	2021-08-20 00:00:00	8
232	\N	AVAILABLE	\N	2021-08-21 00:00:00	8
233	\N	AVAILABLE	\N	2021-08-22 00:00:00	8
234	\N	AVAILABLE	\N	2021-08-23 00:00:00	8
235	\N	AVAILABLE	\N	2021-08-24 00:00:00	8
236	\N	AVAILABLE	\N	2021-08-25 00:00:00	8
237	\N	AVAILABLE	\N	2021-08-26 00:00:00	8
238	\N	AVAILABLE	\N	2021-08-27 00:00:00	8
239	\N	AVAILABLE	\N	2021-08-28 00:00:00	8
240	\N	AVAILABLE	\N	2021-08-29 00:00:00	8
241	\N	AVAILABLE	\N	2021-07-31 00:00:00	9
242	\N	AVAILABLE	\N	2021-08-01 00:00:00	9
243	\N	AVAILABLE	\N	2021-08-02 00:00:00	9
244	\N	AVAILABLE	\N	2021-08-03 00:00:00	9
245	\N	AVAILABLE	\N	2021-08-04 00:00:00	9
246	\N	AVAILABLE	\N	2021-08-05 00:00:00	9
247	\N	AVAILABLE	\N	2021-08-06 00:00:00	9
248	\N	AVAILABLE	\N	2021-08-07 00:00:00	9
249	\N	AVAILABLE	\N	2021-08-08 00:00:00	9
250	\N	AVAILABLE	\N	2021-08-09 00:00:00	9
251	\N	AVAILABLE	\N	2021-08-10 00:00:00	9
252	\N	AVAILABLE	\N	2021-08-11 00:00:00	9
253	\N	AVAILABLE	\N	2021-08-12 00:00:00	9
254	\N	AVAILABLE	\N	2021-08-13 00:00:00	9
255	\N	AVAILABLE	\N	2021-08-14 00:00:00	9
256	\N	AVAILABLE	\N	2021-08-15 00:00:00	9
257	\N	AVAILABLE	\N	2021-08-16 00:00:00	9
258	\N	AVAILABLE	\N	2021-08-17 00:00:00	9
259	\N	AVAILABLE	\N	2021-08-18 00:00:00	9
260	\N	AVAILABLE	\N	2021-08-19 00:00:00	9
261	\N	AVAILABLE	\N	2021-08-20 00:00:00	9
262	\N	AVAILABLE	\N	2021-08-21 00:00:00	9
263	\N	AVAILABLE	\N	2021-08-22 00:00:00	9
264	\N	AVAILABLE	\N	2021-08-23 00:00:00	9
265	\N	AVAILABLE	\N	2021-08-24 00:00:00	9
266	\N	AVAILABLE	\N	2021-08-25 00:00:00	9
267	\N	AVAILABLE	\N	2021-08-26 00:00:00	9
268	\N	AVAILABLE	\N	2021-08-27 00:00:00	9
269	\N	AVAILABLE	\N	2021-08-28 00:00:00	9
270	\N	AVAILABLE	\N	2021-08-29 00:00:00	9
271	\N	AVAILABLE	\N	2021-07-31 00:00:00	10
272	\N	AVAILABLE	\N	2021-08-01 00:00:00	10
273	\N	AVAILABLE	\N	2021-08-02 00:00:00	10
274	\N	AVAILABLE	\N	2021-08-03 00:00:00	10
275	\N	AVAILABLE	\N	2021-08-04 00:00:00	10
276	\N	AVAILABLE	\N	2021-08-05 00:00:00	10
277	\N	AVAILABLE	\N	2021-08-06 00:00:00	10
278	\N	AVAILABLE	\N	2021-08-07 00:00:00	10
279	\N	AVAILABLE	\N	2021-08-08 00:00:00	10
280	\N	AVAILABLE	\N	2021-08-09 00:00:00	10
281	\N	AVAILABLE	\N	2021-08-10 00:00:00	10
282	\N	AVAILABLE	\N	2021-08-11 00:00:00	10
283	\N	AVAILABLE	\N	2021-08-12 00:00:00	10
284	\N	AVAILABLE	\N	2021-08-13 00:00:00	10
285	\N	AVAILABLE	\N	2021-08-14 00:00:00	10
286	\N	AVAILABLE	\N	2021-08-15 00:00:00	10
287	\N	AVAILABLE	\N	2021-08-16 00:00:00	10
288	\N	AVAILABLE	\N	2021-08-17 00:00:00	10
289	\N	AVAILABLE	\N	2021-08-18 00:00:00	10
290	\N	AVAILABLE	\N	2021-08-19 00:00:00	10
291	\N	AVAILABLE	\N	2021-08-20 00:00:00	10
292	\N	AVAILABLE	\N	2021-08-21 00:00:00	10
293	\N	AVAILABLE	\N	2021-08-22 00:00:00	10
294	\N	AVAILABLE	\N	2021-08-23 00:00:00	10
295	\N	AVAILABLE	\N	2021-08-24 00:00:00	10
296	\N	AVAILABLE	\N	2021-08-25 00:00:00	10
297	\N	AVAILABLE	\N	2021-08-26 00:00:00	10
298	\N	AVAILABLE	\N	2021-08-27 00:00:00	10
299	\N	AVAILABLE	\N	2021-08-28 00:00:00	10
300	\N	AVAILABLE	\N	2021-08-29 00:00:00	10
301	\N	AVAILABLE	\N	2021-07-31 00:00:00	11
302	\N	AVAILABLE	\N	2021-08-01 00:00:00	11
303	\N	AVAILABLE	\N	2021-08-02 00:00:00	11
304	\N	AVAILABLE	\N	2021-08-03 00:00:00	11
305	\N	AVAILABLE	\N	2021-08-04 00:00:00	11
306	\N	AVAILABLE	\N	2021-08-05 00:00:00	11
307	\N	AVAILABLE	\N	2021-08-06 00:00:00	11
308	\N	AVAILABLE	\N	2021-08-07 00:00:00	11
309	\N	AVAILABLE	\N	2021-08-08 00:00:00	11
310	\N	AVAILABLE	\N	2021-08-09 00:00:00	11
311	\N	AVAILABLE	\N	2021-08-10 00:00:00	11
312	\N	AVAILABLE	\N	2021-08-11 00:00:00	11
313	\N	AVAILABLE	\N	2021-08-12 00:00:00	11
314	\N	AVAILABLE	\N	2021-08-13 00:00:00	11
315	\N	AVAILABLE	\N	2021-08-14 00:00:00	11
316	\N	AVAILABLE	\N	2021-08-15 00:00:00	11
317	\N	AVAILABLE	\N	2021-08-16 00:00:00	11
318	\N	AVAILABLE	\N	2021-08-17 00:00:00	11
319	\N	AVAILABLE	\N	2021-08-18 00:00:00	11
320	\N	AVAILABLE	\N	2021-08-19 00:00:00	11
321	\N	AVAILABLE	\N	2021-08-20 00:00:00	11
322	\N	AVAILABLE	\N	2021-08-21 00:00:00	11
323	\N	AVAILABLE	\N	2021-08-22 00:00:00	11
324	\N	AVAILABLE	\N	2021-08-23 00:00:00	11
325	\N	AVAILABLE	\N	2021-08-24 00:00:00	11
326	\N	AVAILABLE	\N	2021-08-25 00:00:00	11
327	\N	AVAILABLE	\N	2021-08-26 00:00:00	11
328	\N	AVAILABLE	\N	2021-08-27 00:00:00	11
329	\N	AVAILABLE	\N	2021-08-28 00:00:00	11
330	\N	AVAILABLE	\N	2021-08-29 00:00:00	11
331	\N	AVAILABLE	\N	2021-07-31 00:00:00	12
332	\N	AVAILABLE	\N	2021-08-01 00:00:00	12
333	\N	AVAILABLE	\N	2021-08-02 00:00:00	12
334	\N	AVAILABLE	\N	2021-08-03 00:00:00	12
335	\N	AVAILABLE	\N	2021-08-04 00:00:00	12
336	\N	AVAILABLE	\N	2021-08-05 00:00:00	12
337	\N	AVAILABLE	\N	2021-08-06 00:00:00	12
338	\N	AVAILABLE	\N	2021-08-07 00:00:00	12
339	\N	AVAILABLE	\N	2021-08-08 00:00:00	12
340	\N	AVAILABLE	\N	2021-08-09 00:00:00	12
341	\N	AVAILABLE	\N	2021-08-10 00:00:00	12
342	\N	AVAILABLE	\N	2021-08-11 00:00:00	12
343	\N	AVAILABLE	\N	2021-08-12 00:00:00	12
344	\N	AVAILABLE	\N	2021-08-13 00:00:00	12
345	\N	AVAILABLE	\N	2021-08-14 00:00:00	12
346	\N	AVAILABLE	\N	2021-08-15 00:00:00	12
347	\N	AVAILABLE	\N	2021-08-16 00:00:00	12
348	\N	AVAILABLE	\N	2021-08-17 00:00:00	12
349	\N	AVAILABLE	\N	2021-08-18 00:00:00	12
350	\N	AVAILABLE	\N	2021-08-19 00:00:00	12
351	\N	AVAILABLE	\N	2021-08-20 00:00:00	12
352	\N	AVAILABLE	\N	2021-08-21 00:00:00	12
353	\N	AVAILABLE	\N	2021-08-22 00:00:00	12
354	\N	AVAILABLE	\N	2021-08-23 00:00:00	12
355	\N	AVAILABLE	\N	2021-08-24 00:00:00	12
356	\N	AVAILABLE	\N	2021-08-25 00:00:00	12
357	\N	AVAILABLE	\N	2021-08-26 00:00:00	12
358	\N	AVAILABLE	\N	2021-08-27 00:00:00	12
359	\N	AVAILABLE	\N	2021-08-28 00:00:00	12
360	\N	AVAILABLE	\N	2021-08-29 00:00:00	12
361	\N	AVAILABLE	\N	2021-07-31 00:00:00	13
362	\N	AVAILABLE	\N	2021-08-01 00:00:00	13
363	\N	AVAILABLE	\N	2021-08-02 00:00:00	13
364	\N	AVAILABLE	\N	2021-08-03 00:00:00	13
365	\N	AVAILABLE	\N	2021-08-04 00:00:00	13
366	\N	AVAILABLE	\N	2021-08-05 00:00:00	13
367	\N	AVAILABLE	\N	2021-08-06 00:00:00	13
368	\N	AVAILABLE	\N	2021-08-07 00:00:00	13
369	\N	AVAILABLE	\N	2021-08-08 00:00:00	13
370	\N	AVAILABLE	\N	2021-08-09 00:00:00	13
371	\N	AVAILABLE	\N	2021-08-10 00:00:00	13
372	\N	AVAILABLE	\N	2021-08-11 00:00:00	13
373	\N	AVAILABLE	\N	2021-08-12 00:00:00	13
374	\N	AVAILABLE	\N	2021-08-13 00:00:00	13
375	\N	AVAILABLE	\N	2021-08-14 00:00:00	13
376	\N	AVAILABLE	\N	2021-08-15 00:00:00	13
377	\N	AVAILABLE	\N	2021-08-16 00:00:00	13
378	\N	AVAILABLE	\N	2021-08-17 00:00:00	13
379	\N	AVAILABLE	\N	2021-08-18 00:00:00	13
380	\N	AVAILABLE	\N	2021-08-19 00:00:00	13
381	\N	AVAILABLE	\N	2021-08-20 00:00:00	13
382	\N	AVAILABLE	\N	2021-08-21 00:00:00	13
383	\N	AVAILABLE	\N	2021-08-22 00:00:00	13
384	\N	AVAILABLE	\N	2021-08-23 00:00:00	13
385	\N	AVAILABLE	\N	2021-08-24 00:00:00	13
386	\N	AVAILABLE	\N	2021-08-25 00:00:00	13
387	\N	AVAILABLE	\N	2021-08-26 00:00:00	13
388	\N	AVAILABLE	\N	2021-08-27 00:00:00	13
389	\N	AVAILABLE	\N	2021-08-28 00:00:00	13
390	\N	AVAILABLE	\N	2021-08-29 00:00:00	13
391	\N	AVAILABLE	\N	2021-07-31 00:00:00	14
392	\N	AVAILABLE	\N	2021-08-01 00:00:00	14
393	\N	AVAILABLE	\N	2021-08-02 00:00:00	14
394	\N	AVAILABLE	\N	2021-08-03 00:00:00	14
395	\N	AVAILABLE	\N	2021-08-04 00:00:00	14
396	\N	AVAILABLE	\N	2021-08-05 00:00:00	14
397	\N	AVAILABLE	\N	2021-08-06 00:00:00	14
398	\N	AVAILABLE	\N	2021-08-07 00:00:00	14
399	\N	AVAILABLE	\N	2021-08-08 00:00:00	14
400	\N	AVAILABLE	\N	2021-08-09 00:00:00	14
401	\N	AVAILABLE	\N	2021-08-10 00:00:00	14
402	\N	AVAILABLE	\N	2021-08-11 00:00:00	14
403	\N	AVAILABLE	\N	2021-08-12 00:00:00	14
404	\N	AVAILABLE	\N	2021-08-13 00:00:00	14
405	\N	AVAILABLE	\N	2021-08-14 00:00:00	14
406	\N	AVAILABLE	\N	2021-08-15 00:00:00	14
407	\N	AVAILABLE	\N	2021-08-16 00:00:00	14
408	\N	AVAILABLE	\N	2021-08-17 00:00:00	14
409	\N	AVAILABLE	\N	2021-08-18 00:00:00	14
410	\N	AVAILABLE	\N	2021-08-19 00:00:00	14
411	\N	AVAILABLE	\N	2021-08-20 00:00:00	14
412	\N	AVAILABLE	\N	2021-08-21 00:00:00	14
413	\N	AVAILABLE	\N	2021-08-22 00:00:00	14
414	\N	AVAILABLE	\N	2021-08-23 00:00:00	14
415	\N	AVAILABLE	\N	2021-08-24 00:00:00	14
416	\N	AVAILABLE	\N	2021-08-25 00:00:00	14
417	\N	AVAILABLE	\N	2021-08-26 00:00:00	14
418	\N	AVAILABLE	\N	2021-08-27 00:00:00	14
419	\N	AVAILABLE	\N	2021-08-28 00:00:00	14
420	\N	AVAILABLE	\N	2021-08-29 00:00:00	14
421	\N	AVAILABLE	\N	2021-07-31 00:00:00	15
422	\N	AVAILABLE	\N	2021-08-01 00:00:00	15
423	\N	AVAILABLE	\N	2021-08-02 00:00:00	15
424	\N	AVAILABLE	\N	2021-08-03 00:00:00	15
425	\N	AVAILABLE	\N	2021-08-04 00:00:00	15
426	\N	AVAILABLE	\N	2021-08-05 00:00:00	15
427	\N	AVAILABLE	\N	2021-08-06 00:00:00	15
428	\N	AVAILABLE	\N	2021-08-07 00:00:00	15
429	\N	AVAILABLE	\N	2021-08-08 00:00:00	15
430	\N	AVAILABLE	\N	2021-08-09 00:00:00	15
431	\N	AVAILABLE	\N	2021-08-10 00:00:00	15
432	\N	AVAILABLE	\N	2021-08-11 00:00:00	15
433	\N	AVAILABLE	\N	2021-08-12 00:00:00	15
434	\N	AVAILABLE	\N	2021-08-13 00:00:00	15
435	\N	AVAILABLE	\N	2021-08-14 00:00:00	15
436	\N	AVAILABLE	\N	2021-08-15 00:00:00	15
437	\N	AVAILABLE	\N	2021-08-16 00:00:00	15
438	\N	AVAILABLE	\N	2021-08-17 00:00:00	15
439	\N	AVAILABLE	\N	2021-08-18 00:00:00	15
440	\N	AVAILABLE	\N	2021-08-19 00:00:00	15
441	\N	AVAILABLE	\N	2021-08-20 00:00:00	15
442	\N	AVAILABLE	\N	2021-08-21 00:00:00	15
443	\N	AVAILABLE	\N	2021-08-22 00:00:00	15
444	\N	AVAILABLE	\N	2021-08-23 00:00:00	15
445	\N	AVAILABLE	\N	2021-08-24 00:00:00	15
446	\N	AVAILABLE	\N	2021-08-25 00:00:00	15
447	\N	AVAILABLE	\N	2021-08-26 00:00:00	15
448	\N	AVAILABLE	\N	2021-08-27 00:00:00	15
449	\N	AVAILABLE	\N	2021-08-28 00:00:00	15
450	\N	AVAILABLE	\N	2021-08-29 00:00:00	15
451	\N	AVAILABLE	\N	2021-07-31 00:00:00	16
452	\N	AVAILABLE	\N	2021-08-01 00:00:00	16
453	\N	AVAILABLE	\N	2021-08-02 00:00:00	16
454	\N	AVAILABLE	\N	2021-08-03 00:00:00	16
455	\N	AVAILABLE	\N	2021-08-04 00:00:00	16
456	\N	AVAILABLE	\N	2021-08-05 00:00:00	16
457	\N	AVAILABLE	\N	2021-08-06 00:00:00	16
458	\N	AVAILABLE	\N	2021-08-07 00:00:00	16
459	\N	AVAILABLE	\N	2021-08-08 00:00:00	16
460	\N	AVAILABLE	\N	2021-08-09 00:00:00	16
461	\N	AVAILABLE	\N	2021-08-10 00:00:00	16
462	\N	AVAILABLE	\N	2021-08-11 00:00:00	16
463	\N	AVAILABLE	\N	2021-08-12 00:00:00	16
464	\N	AVAILABLE	\N	2021-08-13 00:00:00	16
465	\N	AVAILABLE	\N	2021-08-14 00:00:00	16
466	\N	AVAILABLE	\N	2021-08-15 00:00:00	16
467	\N	AVAILABLE	\N	2021-08-16 00:00:00	16
468	\N	AVAILABLE	\N	2021-08-17 00:00:00	16
469	\N	AVAILABLE	\N	2021-08-18 00:00:00	16
470	\N	AVAILABLE	\N	2021-08-19 00:00:00	16
471	\N	AVAILABLE	\N	2021-08-20 00:00:00	16
472	\N	AVAILABLE	\N	2021-08-21 00:00:00	16
473	\N	AVAILABLE	\N	2021-08-22 00:00:00	16
474	\N	AVAILABLE	\N	2021-08-23 00:00:00	16
475	\N	AVAILABLE	\N	2021-08-24 00:00:00	16
476	\N	AVAILABLE	\N	2021-08-25 00:00:00	16
477	\N	AVAILABLE	\N	2021-08-26 00:00:00	16
478	\N	AVAILABLE	\N	2021-08-27 00:00:00	16
479	\N	AVAILABLE	\N	2021-08-28 00:00:00	16
480	\N	AVAILABLE	\N	2021-08-29 00:00:00	16
481	\N	AVAILABLE	\N	2021-07-31 00:00:00	17
482	\N	AVAILABLE	\N	2021-08-01 00:00:00	17
483	\N	AVAILABLE	\N	2021-08-02 00:00:00	17
484	\N	AVAILABLE	\N	2021-08-03 00:00:00	17
485	\N	AVAILABLE	\N	2021-08-04 00:00:00	17
486	\N	AVAILABLE	\N	2021-08-05 00:00:00	17
487	\N	AVAILABLE	\N	2021-08-06 00:00:00	17
488	\N	AVAILABLE	\N	2021-08-07 00:00:00	17
489	\N	AVAILABLE	\N	2021-08-08 00:00:00	17
490	\N	AVAILABLE	\N	2021-08-09 00:00:00	17
491	\N	AVAILABLE	\N	2021-08-10 00:00:00	17
492	\N	AVAILABLE	\N	2021-08-11 00:00:00	17
493	\N	AVAILABLE	\N	2021-08-12 00:00:00	17
494	\N	AVAILABLE	\N	2021-08-13 00:00:00	17
495	\N	AVAILABLE	\N	2021-08-14 00:00:00	17
496	\N	AVAILABLE	\N	2021-08-15 00:00:00	17
497	\N	AVAILABLE	\N	2021-08-16 00:00:00	17
498	\N	AVAILABLE	\N	2021-08-17 00:00:00	17
499	\N	AVAILABLE	\N	2021-08-18 00:00:00	17
500	\N	AVAILABLE	\N	2021-08-19 00:00:00	17
501	\N	AVAILABLE	\N	2021-08-20 00:00:00	17
502	\N	AVAILABLE	\N	2021-08-21 00:00:00	17
503	\N	AVAILABLE	\N	2021-08-22 00:00:00	17
504	\N	AVAILABLE	\N	2021-08-23 00:00:00	17
505	\N	AVAILABLE	\N	2021-08-24 00:00:00	17
506	\N	AVAILABLE	\N	2021-08-25 00:00:00	17
507	\N	AVAILABLE	\N	2021-08-26 00:00:00	17
508	\N	AVAILABLE	\N	2021-08-27 00:00:00	17
509	\N	AVAILABLE	\N	2021-08-28 00:00:00	17
510	\N	AVAILABLE	\N	2021-08-29 00:00:00	17
511	\N	AVAILABLE	\N	2021-07-31 00:00:00	18
512	\N	AVAILABLE	\N	2021-08-01 00:00:00	18
513	\N	AVAILABLE	\N	2021-08-02 00:00:00	18
514	\N	AVAILABLE	\N	2021-08-03 00:00:00	18
515	\N	AVAILABLE	\N	2021-08-04 00:00:00	18
516	\N	AVAILABLE	\N	2021-08-05 00:00:00	18
517	\N	AVAILABLE	\N	2021-08-06 00:00:00	18
518	\N	AVAILABLE	\N	2021-08-07 00:00:00	18
519	\N	AVAILABLE	\N	2021-08-08 00:00:00	18
520	\N	AVAILABLE	\N	2021-08-09 00:00:00	18
521	\N	AVAILABLE	\N	2021-08-10 00:00:00	18
522	\N	AVAILABLE	\N	2021-08-11 00:00:00	18
523	\N	AVAILABLE	\N	2021-08-12 00:00:00	18
524	\N	AVAILABLE	\N	2021-08-13 00:00:00	18
525	\N	AVAILABLE	\N	2021-08-14 00:00:00	18
526	\N	AVAILABLE	\N	2021-08-15 00:00:00	18
527	\N	AVAILABLE	\N	2021-08-16 00:00:00	18
528	\N	AVAILABLE	\N	2021-08-17 00:00:00	18
529	\N	AVAILABLE	\N	2021-08-18 00:00:00	18
530	\N	AVAILABLE	\N	2021-08-19 00:00:00	18
531	\N	AVAILABLE	\N	2021-08-20 00:00:00	18
532	\N	AVAILABLE	\N	2021-08-21 00:00:00	18
533	\N	AVAILABLE	\N	2021-08-22 00:00:00	18
534	\N	AVAILABLE	\N	2021-08-23 00:00:00	18
535	\N	AVAILABLE	\N	2021-08-24 00:00:00	18
536	\N	AVAILABLE	\N	2021-08-25 00:00:00	18
537	\N	AVAILABLE	\N	2021-08-26 00:00:00	18
538	\N	AVAILABLE	\N	2021-08-27 00:00:00	18
539	\N	AVAILABLE	\N	2021-08-28 00:00:00	18
540	\N	AVAILABLE	\N	2021-08-29 00:00:00	18
541	\N	AVAILABLE	\N	2021-07-31 00:00:00	19
542	\N	AVAILABLE	\N	2021-08-01 00:00:00	19
543	\N	AVAILABLE	\N	2021-08-02 00:00:00	19
544	\N	AVAILABLE	\N	2021-08-03 00:00:00	19
545	\N	AVAILABLE	\N	2021-08-04 00:00:00	19
546	\N	AVAILABLE	\N	2021-08-05 00:00:00	19
547	\N	AVAILABLE	\N	2021-08-06 00:00:00	19
548	\N	AVAILABLE	\N	2021-08-07 00:00:00	19
549	\N	AVAILABLE	\N	2021-08-08 00:00:00	19
550	\N	AVAILABLE	\N	2021-08-09 00:00:00	19
551	\N	AVAILABLE	\N	2021-08-10 00:00:00	19
552	\N	AVAILABLE	\N	2021-08-11 00:00:00	19
553	\N	AVAILABLE	\N	2021-08-12 00:00:00	19
554	\N	AVAILABLE	\N	2021-08-13 00:00:00	19
555	\N	AVAILABLE	\N	2021-08-14 00:00:00	19
556	\N	AVAILABLE	\N	2021-08-15 00:00:00	19
557	\N	AVAILABLE	\N	2021-08-16 00:00:00	19
558	\N	AVAILABLE	\N	2021-08-17 00:00:00	19
559	\N	AVAILABLE	\N	2021-08-18 00:00:00	19
560	\N	AVAILABLE	\N	2021-08-19 00:00:00	19
561	\N	AVAILABLE	\N	2021-08-20 00:00:00	19
562	\N	AVAILABLE	\N	2021-08-21 00:00:00	19
563	\N	AVAILABLE	\N	2021-08-22 00:00:00	19
564	\N	AVAILABLE	\N	2021-08-23 00:00:00	19
565	\N	AVAILABLE	\N	2021-08-24 00:00:00	19
566	\N	AVAILABLE	\N	2021-08-25 00:00:00	19
567	\N	AVAILABLE	\N	2021-08-26 00:00:00	19
568	\N	AVAILABLE	\N	2021-08-27 00:00:00	19
569	\N	AVAILABLE	\N	2021-08-28 00:00:00	19
570	\N	AVAILABLE	\N	2021-08-29 00:00:00	19
571	\N	AVAILABLE	\N	2021-07-31 00:00:00	20
572	\N	AVAILABLE	\N	2021-08-01 00:00:00	20
573	\N	AVAILABLE	\N	2021-08-02 00:00:00	20
574	\N	AVAILABLE	\N	2021-08-03 00:00:00	20
575	\N	AVAILABLE	\N	2021-08-04 00:00:00	20
576	\N	AVAILABLE	\N	2021-08-05 00:00:00	20
577	\N	AVAILABLE	\N	2021-08-06 00:00:00	20
578	\N	AVAILABLE	\N	2021-08-07 00:00:00	20
579	\N	AVAILABLE	\N	2021-08-08 00:00:00	20
580	\N	AVAILABLE	\N	2021-08-09 00:00:00	20
581	\N	AVAILABLE	\N	2021-08-10 00:00:00	20
582	\N	AVAILABLE	\N	2021-08-11 00:00:00	20
583	\N	AVAILABLE	\N	2021-08-12 00:00:00	20
584	\N	AVAILABLE	\N	2021-08-13 00:00:00	20
585	\N	AVAILABLE	\N	2021-08-14 00:00:00	20
586	\N	AVAILABLE	\N	2021-08-15 00:00:00	20
587	\N	AVAILABLE	\N	2021-08-16 00:00:00	20
588	\N	AVAILABLE	\N	2021-08-17 00:00:00	20
589	\N	AVAILABLE	\N	2021-08-18 00:00:00	20
590	\N	AVAILABLE	\N	2021-08-19 00:00:00	20
591	\N	AVAILABLE	\N	2021-08-20 00:00:00	20
592	\N	AVAILABLE	\N	2021-08-21 00:00:00	20
593	\N	AVAILABLE	\N	2021-08-22 00:00:00	20
594	\N	AVAILABLE	\N	2021-08-23 00:00:00	20
595	\N	AVAILABLE	\N	2021-08-24 00:00:00	20
596	\N	AVAILABLE	\N	2021-08-25 00:00:00	20
597	\N	AVAILABLE	\N	2021-08-26 00:00:00	20
598	\N	AVAILABLE	\N	2021-08-27 00:00:00	20
599	\N	AVAILABLE	\N	2021-08-28 00:00:00	20
600	\N	AVAILABLE	\N	2021-08-29 00:00:00	20
601	\N	AVAILABLE	\N	2021-07-31 00:00:00	21
602	\N	AVAILABLE	\N	2021-08-01 00:00:00	21
603	\N	AVAILABLE	\N	2021-08-02 00:00:00	21
604	\N	AVAILABLE	\N	2021-08-03 00:00:00	21
605	\N	AVAILABLE	\N	2021-08-04 00:00:00	21
606	\N	AVAILABLE	\N	2021-08-05 00:00:00	21
607	\N	AVAILABLE	\N	2021-08-06 00:00:00	21
608	\N	AVAILABLE	\N	2021-08-07 00:00:00	21
609	\N	AVAILABLE	\N	2021-08-08 00:00:00	21
610	\N	AVAILABLE	\N	2021-08-09 00:00:00	21
611	\N	AVAILABLE	\N	2021-08-10 00:00:00	21
612	\N	AVAILABLE	\N	2021-08-11 00:00:00	21
613	\N	AVAILABLE	\N	2021-08-12 00:00:00	21
614	\N	AVAILABLE	\N	2021-08-13 00:00:00	21
615	\N	AVAILABLE	\N	2021-08-14 00:00:00	21
616	\N	AVAILABLE	\N	2021-08-15 00:00:00	21
617	\N	AVAILABLE	\N	2021-08-16 00:00:00	21
618	\N	AVAILABLE	\N	2021-08-17 00:00:00	21
619	\N	AVAILABLE	\N	2021-08-18 00:00:00	21
620	\N	AVAILABLE	\N	2021-08-19 00:00:00	21
621	\N	AVAILABLE	\N	2021-08-20 00:00:00	21
622	\N	AVAILABLE	\N	2021-08-21 00:00:00	21
623	\N	AVAILABLE	\N	2021-08-22 00:00:00	21
624	\N	AVAILABLE	\N	2021-08-23 00:00:00	21
625	\N	AVAILABLE	\N	2021-08-24 00:00:00	21
626	\N	AVAILABLE	\N	2021-08-25 00:00:00	21
627	\N	AVAILABLE	\N	2021-08-26 00:00:00	21
628	\N	AVAILABLE	\N	2021-08-27 00:00:00	21
629	\N	AVAILABLE	\N	2021-08-28 00:00:00	21
630	\N	AVAILABLE	\N	2021-08-29 00:00:00	21
631	\N	AVAILABLE	\N	2021-07-31 00:00:00	22
632	\N	AVAILABLE	\N	2021-08-01 00:00:00	22
633	\N	AVAILABLE	\N	2021-08-02 00:00:00	22
634	\N	AVAILABLE	\N	2021-08-03 00:00:00	22
635	\N	AVAILABLE	\N	2021-08-04 00:00:00	22
636	\N	AVAILABLE	\N	2021-08-05 00:00:00	22
637	\N	AVAILABLE	\N	2021-08-06 00:00:00	22
638	\N	AVAILABLE	\N	2021-08-07 00:00:00	22
639	\N	AVAILABLE	\N	2021-08-08 00:00:00	22
640	\N	AVAILABLE	\N	2021-08-09 00:00:00	22
641	\N	AVAILABLE	\N	2021-08-10 00:00:00	22
642	\N	AVAILABLE	\N	2021-08-11 00:00:00	22
643	\N	AVAILABLE	\N	2021-08-12 00:00:00	22
644	\N	AVAILABLE	\N	2021-08-13 00:00:00	22
645	\N	AVAILABLE	\N	2021-08-14 00:00:00	22
646	\N	AVAILABLE	\N	2021-08-15 00:00:00	22
647	\N	AVAILABLE	\N	2021-08-16 00:00:00	22
648	\N	AVAILABLE	\N	2021-08-17 00:00:00	22
649	\N	AVAILABLE	\N	2021-08-18 00:00:00	22
650	\N	AVAILABLE	\N	2021-08-19 00:00:00	22
651	\N	AVAILABLE	\N	2021-08-20 00:00:00	22
652	\N	AVAILABLE	\N	2021-08-21 00:00:00	22
653	\N	AVAILABLE	\N	2021-08-22 00:00:00	22
654	\N	AVAILABLE	\N	2021-08-23 00:00:00	22
655	\N	AVAILABLE	\N	2021-08-24 00:00:00	22
656	\N	AVAILABLE	\N	2021-08-25 00:00:00	22
657	\N	AVAILABLE	\N	2021-08-26 00:00:00	22
658	\N	AVAILABLE	\N	2021-08-27 00:00:00	22
659	\N	AVAILABLE	\N	2021-08-28 00:00:00	22
660	\N	AVAILABLE	\N	2021-08-29 00:00:00	22
661	\N	AVAILABLE	\N	2021-07-31 00:00:00	23
662	\N	AVAILABLE	\N	2021-08-01 00:00:00	23
663	\N	AVAILABLE	\N	2021-08-02 00:00:00	23
664	\N	AVAILABLE	\N	2021-08-03 00:00:00	23
665	\N	AVAILABLE	\N	2021-08-04 00:00:00	23
666	\N	AVAILABLE	\N	2021-08-05 00:00:00	23
667	\N	AVAILABLE	\N	2021-08-06 00:00:00	23
668	\N	AVAILABLE	\N	2021-08-07 00:00:00	23
669	\N	AVAILABLE	\N	2021-08-08 00:00:00	23
670	\N	AVAILABLE	\N	2021-08-09 00:00:00	23
671	\N	AVAILABLE	\N	2021-08-10 00:00:00	23
672	\N	AVAILABLE	\N	2021-08-11 00:00:00	23
673	\N	AVAILABLE	\N	2021-08-12 00:00:00	23
674	\N	AVAILABLE	\N	2021-08-13 00:00:00	23
675	\N	AVAILABLE	\N	2021-08-14 00:00:00	23
676	\N	AVAILABLE	\N	2021-08-15 00:00:00	23
677	\N	AVAILABLE	\N	2021-08-16 00:00:00	23
678	\N	AVAILABLE	\N	2021-08-17 00:00:00	23
679	\N	AVAILABLE	\N	2021-08-18 00:00:00	23
680	\N	AVAILABLE	\N	2021-08-19 00:00:00	23
681	\N	AVAILABLE	\N	2021-08-20 00:00:00	23
682	\N	AVAILABLE	\N	2021-08-21 00:00:00	23
683	\N	AVAILABLE	\N	2021-08-22 00:00:00	23
684	\N	AVAILABLE	\N	2021-08-23 00:00:00	23
685	\N	AVAILABLE	\N	2021-08-24 00:00:00	23
686	\N	AVAILABLE	\N	2021-08-25 00:00:00	23
687	\N	AVAILABLE	\N	2021-08-26 00:00:00	23
688	\N	AVAILABLE	\N	2021-08-27 00:00:00	23
689	\N	AVAILABLE	\N	2021-08-28 00:00:00	23
690	\N	AVAILABLE	\N	2021-08-29 00:00:00	23
691	\N	AVAILABLE	\N	2021-07-31 00:00:00	24
692	\N	AVAILABLE	\N	2021-08-01 00:00:00	24
693	\N	AVAILABLE	\N	2021-08-02 00:00:00	24
694	\N	AVAILABLE	\N	2021-08-03 00:00:00	24
695	\N	AVAILABLE	\N	2021-08-04 00:00:00	24
696	\N	AVAILABLE	\N	2021-08-05 00:00:00	24
697	\N	AVAILABLE	\N	2021-08-06 00:00:00	24
698	\N	AVAILABLE	\N	2021-08-07 00:00:00	24
699	\N	AVAILABLE	\N	2021-08-08 00:00:00	24
700	\N	AVAILABLE	\N	2021-08-09 00:00:00	24
701	\N	AVAILABLE	\N	2021-08-10 00:00:00	24
702	\N	AVAILABLE	\N	2021-08-11 00:00:00	24
703	\N	AVAILABLE	\N	2021-08-12 00:00:00	24
704	\N	AVAILABLE	\N	2021-08-13 00:00:00	24
705	\N	AVAILABLE	\N	2021-08-14 00:00:00	24
706	\N	AVAILABLE	\N	2021-08-15 00:00:00	24
707	\N	AVAILABLE	\N	2021-08-16 00:00:00	24
708	\N	AVAILABLE	\N	2021-08-17 00:00:00	24
709	\N	AVAILABLE	\N	2021-08-18 00:00:00	24
710	\N	AVAILABLE	\N	2021-08-19 00:00:00	24
711	\N	AVAILABLE	\N	2021-08-20 00:00:00	24
712	\N	AVAILABLE	\N	2021-08-21 00:00:00	24
713	\N	AVAILABLE	\N	2021-08-22 00:00:00	24
714	\N	AVAILABLE	\N	2021-08-23 00:00:00	24
715	\N	AVAILABLE	\N	2021-08-24 00:00:00	24
716	\N	AVAILABLE	\N	2021-08-25 00:00:00	24
717	\N	AVAILABLE	\N	2021-08-26 00:00:00	24
718	\N	AVAILABLE	\N	2021-08-27 00:00:00	24
719	\N	AVAILABLE	\N	2021-08-28 00:00:00	24
720	\N	AVAILABLE	\N	2021-08-29 00:00:00	24
721	\N	AVAILABLE	\N	2021-07-31 00:00:00	25
722	\N	AVAILABLE	\N	2021-08-01 00:00:00	25
723	\N	AVAILABLE	\N	2021-08-02 00:00:00	25
724	\N	AVAILABLE	\N	2021-08-03 00:00:00	25
725	\N	AVAILABLE	\N	2021-08-04 00:00:00	25
726	\N	AVAILABLE	\N	2021-08-05 00:00:00	25
727	\N	AVAILABLE	\N	2021-08-06 00:00:00	25
728	\N	AVAILABLE	\N	2021-08-07 00:00:00	25
729	\N	AVAILABLE	\N	2021-08-08 00:00:00	25
730	\N	AVAILABLE	\N	2021-08-09 00:00:00	25
731	\N	AVAILABLE	\N	2021-08-10 00:00:00	25
732	\N	AVAILABLE	\N	2021-08-11 00:00:00	25
733	\N	AVAILABLE	\N	2021-08-12 00:00:00	25
734	\N	AVAILABLE	\N	2021-08-13 00:00:00	25
735	\N	AVAILABLE	\N	2021-08-14 00:00:00	25
736	\N	AVAILABLE	\N	2021-08-15 00:00:00	25
737	\N	AVAILABLE	\N	2021-08-16 00:00:00	25
738	\N	AVAILABLE	\N	2021-08-17 00:00:00	25
739	\N	AVAILABLE	\N	2021-08-18 00:00:00	25
740	\N	AVAILABLE	\N	2021-08-19 00:00:00	25
741	\N	AVAILABLE	\N	2021-08-20 00:00:00	25
742	\N	AVAILABLE	\N	2021-08-21 00:00:00	25
743	\N	AVAILABLE	\N	2021-08-22 00:00:00	25
744	\N	AVAILABLE	\N	2021-08-23 00:00:00	25
745	\N	AVAILABLE	\N	2021-08-24 00:00:00	25
746	\N	AVAILABLE	\N	2021-08-25 00:00:00	25
747	\N	AVAILABLE	\N	2021-08-26 00:00:00	25
748	\N	AVAILABLE	\N	2021-08-27 00:00:00	25
749	\N	AVAILABLE	\N	2021-08-28 00:00:00	25
750	\N	AVAILABLE	\N	2021-08-29 00:00:00	25
751	\N	AVAILABLE	\N	2021-07-31 00:00:00	26
752	\N	AVAILABLE	\N	2021-08-01 00:00:00	26
753	\N	AVAILABLE	\N	2021-08-02 00:00:00	26
754	\N	AVAILABLE	\N	2021-08-03 00:00:00	26
755	\N	AVAILABLE	\N	2021-08-04 00:00:00	26
756	\N	AVAILABLE	\N	2021-08-05 00:00:00	26
757	\N	AVAILABLE	\N	2021-08-06 00:00:00	26
758	\N	AVAILABLE	\N	2021-08-07 00:00:00	26
759	\N	AVAILABLE	\N	2021-08-08 00:00:00	26
760	\N	AVAILABLE	\N	2021-08-09 00:00:00	26
761	\N	AVAILABLE	\N	2021-08-10 00:00:00	26
762	\N	AVAILABLE	\N	2021-08-11 00:00:00	26
763	\N	AVAILABLE	\N	2021-08-12 00:00:00	26
764	\N	AVAILABLE	\N	2021-08-13 00:00:00	26
765	\N	AVAILABLE	\N	2021-08-14 00:00:00	26
766	\N	AVAILABLE	\N	2021-08-15 00:00:00	26
767	\N	AVAILABLE	\N	2021-08-16 00:00:00	26
768	\N	AVAILABLE	\N	2021-08-17 00:00:00	26
769	\N	AVAILABLE	\N	2021-08-18 00:00:00	26
770	\N	AVAILABLE	\N	2021-08-19 00:00:00	26
771	\N	AVAILABLE	\N	2021-08-20 00:00:00	26
772	\N	AVAILABLE	\N	2021-08-21 00:00:00	26
773	\N	AVAILABLE	\N	2021-08-22 00:00:00	26
774	\N	AVAILABLE	\N	2021-08-23 00:00:00	26
775	\N	AVAILABLE	\N	2021-08-24 00:00:00	26
776	\N	AVAILABLE	\N	2021-08-25 00:00:00	26
777	\N	AVAILABLE	\N	2021-08-26 00:00:00	26
778	\N	AVAILABLE	\N	2021-08-27 00:00:00	26
779	\N	AVAILABLE	\N	2021-08-28 00:00:00	26
780	\N	AVAILABLE	\N	2021-08-29 00:00:00	26
781	\N	AVAILABLE	\N	2021-07-31 00:00:00	27
782	\N	AVAILABLE	\N	2021-08-01 00:00:00	27
783	\N	AVAILABLE	\N	2021-08-02 00:00:00	27
784	\N	AVAILABLE	\N	2021-08-03 00:00:00	27
785	\N	AVAILABLE	\N	2021-08-04 00:00:00	27
786	\N	AVAILABLE	\N	2021-08-05 00:00:00	27
787	\N	AVAILABLE	\N	2021-08-06 00:00:00	27
788	\N	AVAILABLE	\N	2021-08-07 00:00:00	27
789	\N	AVAILABLE	\N	2021-08-08 00:00:00	27
790	\N	AVAILABLE	\N	2021-08-09 00:00:00	27
791	\N	AVAILABLE	\N	2021-08-10 00:00:00	27
792	\N	AVAILABLE	\N	2021-08-11 00:00:00	27
793	\N	AVAILABLE	\N	2021-08-12 00:00:00	27
794	\N	AVAILABLE	\N	2021-08-13 00:00:00	27
795	\N	AVAILABLE	\N	2021-08-14 00:00:00	27
796	\N	AVAILABLE	\N	2021-08-15 00:00:00	27
797	\N	AVAILABLE	\N	2021-08-16 00:00:00	27
798	\N	AVAILABLE	\N	2021-08-17 00:00:00	27
799	\N	AVAILABLE	\N	2021-08-18 00:00:00	27
800	\N	AVAILABLE	\N	2021-08-19 00:00:00	27
801	\N	AVAILABLE	\N	2021-08-20 00:00:00	27
802	\N	AVAILABLE	\N	2021-08-21 00:00:00	27
803	\N	AVAILABLE	\N	2021-08-22 00:00:00	27
804	\N	AVAILABLE	\N	2021-08-23 00:00:00	27
805	\N	AVAILABLE	\N	2021-08-24 00:00:00	27
806	\N	AVAILABLE	\N	2021-08-25 00:00:00	27
807	\N	AVAILABLE	\N	2021-08-26 00:00:00	27
808	\N	AVAILABLE	\N	2021-08-27 00:00:00	27
809	\N	AVAILABLE	\N	2021-08-28 00:00:00	27
810	\N	AVAILABLE	\N	2021-08-29 00:00:00	27
811	\N	AVAILABLE	\N	2021-07-31 00:00:00	28
812	\N	AVAILABLE	\N	2021-08-01 00:00:00	28
813	\N	AVAILABLE	\N	2021-08-02 00:00:00	28
814	\N	AVAILABLE	\N	2021-08-03 00:00:00	28
815	\N	AVAILABLE	\N	2021-08-04 00:00:00	28
816	\N	AVAILABLE	\N	2021-08-05 00:00:00	28
817	\N	AVAILABLE	\N	2021-08-06 00:00:00	28
818	\N	AVAILABLE	\N	2021-08-07 00:00:00	28
819	\N	AVAILABLE	\N	2021-08-08 00:00:00	28
820	\N	AVAILABLE	\N	2021-08-09 00:00:00	28
821	\N	AVAILABLE	\N	2021-08-10 00:00:00	28
822	\N	AVAILABLE	\N	2021-08-11 00:00:00	28
823	\N	AVAILABLE	\N	2021-08-12 00:00:00	28
824	\N	AVAILABLE	\N	2021-08-13 00:00:00	28
825	\N	AVAILABLE	\N	2021-08-14 00:00:00	28
826	\N	AVAILABLE	\N	2021-08-15 00:00:00	28
827	\N	AVAILABLE	\N	2021-08-16 00:00:00	28
828	\N	AVAILABLE	\N	2021-08-17 00:00:00	28
829	\N	AVAILABLE	\N	2021-08-18 00:00:00	28
830	\N	AVAILABLE	\N	2021-08-19 00:00:00	28
831	\N	AVAILABLE	\N	2021-08-20 00:00:00	28
832	\N	AVAILABLE	\N	2021-08-21 00:00:00	28
833	\N	AVAILABLE	\N	2021-08-22 00:00:00	28
834	\N	AVAILABLE	\N	2021-08-23 00:00:00	28
835	\N	AVAILABLE	\N	2021-08-24 00:00:00	28
836	\N	AVAILABLE	\N	2021-08-25 00:00:00	28
837	\N	AVAILABLE	\N	2021-08-26 00:00:00	28
838	\N	AVAILABLE	\N	2021-08-27 00:00:00	28
839	\N	AVAILABLE	\N	2021-08-28 00:00:00	28
840	\N	AVAILABLE	\N	2021-08-29 00:00:00	28
841	\N	AVAILABLE	\N	2021-07-31 00:00:00	29
842	\N	AVAILABLE	\N	2021-08-01 00:00:00	29
843	\N	AVAILABLE	\N	2021-08-02 00:00:00	29
844	\N	AVAILABLE	\N	2021-08-03 00:00:00	29
845	\N	AVAILABLE	\N	2021-08-04 00:00:00	29
846	\N	AVAILABLE	\N	2021-08-05 00:00:00	29
847	\N	AVAILABLE	\N	2021-08-06 00:00:00	29
848	\N	AVAILABLE	\N	2021-08-07 00:00:00	29
849	\N	AVAILABLE	\N	2021-08-08 00:00:00	29
850	\N	AVAILABLE	\N	2021-08-09 00:00:00	29
851	\N	AVAILABLE	\N	2021-08-10 00:00:00	29
852	\N	AVAILABLE	\N	2021-08-11 00:00:00	29
853	\N	AVAILABLE	\N	2021-08-12 00:00:00	29
854	\N	AVAILABLE	\N	2021-08-13 00:00:00	29
855	\N	AVAILABLE	\N	2021-08-14 00:00:00	29
856	\N	AVAILABLE	\N	2021-08-15 00:00:00	29
857	\N	AVAILABLE	\N	2021-08-16 00:00:00	29
858	\N	AVAILABLE	\N	2021-08-17 00:00:00	29
859	\N	AVAILABLE	\N	2021-08-18 00:00:00	29
860	\N	AVAILABLE	\N	2021-08-19 00:00:00	29
861	\N	AVAILABLE	\N	2021-08-20 00:00:00	29
862	\N	AVAILABLE	\N	2021-08-21 00:00:00	29
863	\N	AVAILABLE	\N	2021-08-22 00:00:00	29
864	\N	AVAILABLE	\N	2021-08-23 00:00:00	29
865	\N	AVAILABLE	\N	2021-08-24 00:00:00	29
866	\N	AVAILABLE	\N	2021-08-25 00:00:00	29
867	\N	AVAILABLE	\N	2021-08-26 00:00:00	29
868	\N	AVAILABLE	\N	2021-08-27 00:00:00	29
869	\N	AVAILABLE	\N	2021-08-28 00:00:00	29
870	\N	AVAILABLE	\N	2021-08-29 00:00:00	29
871	\N	AVAILABLE	\N	2021-07-31 00:00:00	30
872	\N	AVAILABLE	\N	2021-08-01 00:00:00	30
873	\N	AVAILABLE	\N	2021-08-02 00:00:00	30
874	\N	AVAILABLE	\N	2021-08-03 00:00:00	30
875	\N	AVAILABLE	\N	2021-08-04 00:00:00	30
876	\N	AVAILABLE	\N	2021-08-05 00:00:00	30
877	\N	AVAILABLE	\N	2021-08-06 00:00:00	30
878	\N	AVAILABLE	\N	2021-08-07 00:00:00	30
879	\N	AVAILABLE	\N	2021-08-08 00:00:00	30
880	\N	AVAILABLE	\N	2021-08-09 00:00:00	30
881	\N	AVAILABLE	\N	2021-08-10 00:00:00	30
882	\N	AVAILABLE	\N	2021-08-11 00:00:00	30
883	\N	AVAILABLE	\N	2021-08-12 00:00:00	30
884	\N	AVAILABLE	\N	2021-08-13 00:00:00	30
885	\N	AVAILABLE	\N	2021-08-14 00:00:00	30
886	\N	AVAILABLE	\N	2021-08-15 00:00:00	30
887	\N	AVAILABLE	\N	2021-08-16 00:00:00	30
888	\N	AVAILABLE	\N	2021-08-17 00:00:00	30
889	\N	AVAILABLE	\N	2021-08-18 00:00:00	30
890	\N	AVAILABLE	\N	2021-08-19 00:00:00	30
891	\N	AVAILABLE	\N	2021-08-20 00:00:00	30
892	\N	AVAILABLE	\N	2021-08-21 00:00:00	30
893	\N	AVAILABLE	\N	2021-08-22 00:00:00	30
894	\N	AVAILABLE	\N	2021-08-23 00:00:00	30
895	\N	AVAILABLE	\N	2021-08-24 00:00:00	30
896	\N	AVAILABLE	\N	2021-08-25 00:00:00	30
897	\N	AVAILABLE	\N	2021-08-26 00:00:00	30
898	\N	AVAILABLE	\N	2021-08-27 00:00:00	30
899	\N	AVAILABLE	\N	2021-08-28 00:00:00	30
900	\N	AVAILABLE	\N	2021-08-29 00:00:00	30
901	\N	AVAILABLE	\N	2021-07-31 00:00:00	31
902	\N	AVAILABLE	\N	2021-08-01 00:00:00	31
903	\N	AVAILABLE	\N	2021-08-02 00:00:00	31
904	\N	AVAILABLE	\N	2021-08-03 00:00:00	31
905	\N	AVAILABLE	\N	2021-08-04 00:00:00	31
906	\N	AVAILABLE	\N	2021-08-05 00:00:00	31
907	\N	AVAILABLE	\N	2021-08-06 00:00:00	31
908	\N	AVAILABLE	\N	2021-08-07 00:00:00	31
909	\N	AVAILABLE	\N	2021-08-08 00:00:00	31
910	\N	AVAILABLE	\N	2021-08-09 00:00:00	31
911	\N	AVAILABLE	\N	2021-08-10 00:00:00	31
912	\N	AVAILABLE	\N	2021-08-11 00:00:00	31
913	\N	AVAILABLE	\N	2021-08-12 00:00:00	31
914	\N	AVAILABLE	\N	2021-08-13 00:00:00	31
915	\N	AVAILABLE	\N	2021-08-14 00:00:00	31
916	\N	AVAILABLE	\N	2021-08-15 00:00:00	31
917	\N	AVAILABLE	\N	2021-08-16 00:00:00	31
918	\N	AVAILABLE	\N	2021-08-17 00:00:00	31
919	\N	AVAILABLE	\N	2021-08-18 00:00:00	31
920	\N	AVAILABLE	\N	2021-08-19 00:00:00	31
921	\N	AVAILABLE	\N	2021-08-20 00:00:00	31
922	\N	AVAILABLE	\N	2021-08-21 00:00:00	31
923	\N	AVAILABLE	\N	2021-08-22 00:00:00	31
924	\N	AVAILABLE	\N	2021-08-23 00:00:00	31
925	\N	AVAILABLE	\N	2021-08-24 00:00:00	31
926	\N	AVAILABLE	\N	2021-08-25 00:00:00	31
927	\N	AVAILABLE	\N	2021-08-26 00:00:00	31
928	\N	AVAILABLE	\N	2021-08-27 00:00:00	31
929	\N	AVAILABLE	\N	2021-08-28 00:00:00	31
930	\N	AVAILABLE	\N	2021-08-29 00:00:00	31
931	\N	AVAILABLE	\N	2021-07-31 00:00:00	32
932	\N	AVAILABLE	\N	2021-08-01 00:00:00	32
933	\N	AVAILABLE	\N	2021-08-02 00:00:00	32
934	\N	AVAILABLE	\N	2021-08-03 00:00:00	32
935	\N	AVAILABLE	\N	2021-08-04 00:00:00	32
936	\N	AVAILABLE	\N	2021-08-05 00:00:00	32
937	\N	AVAILABLE	\N	2021-08-06 00:00:00	32
938	\N	AVAILABLE	\N	2021-08-07 00:00:00	32
939	\N	AVAILABLE	\N	2021-08-08 00:00:00	32
940	\N	AVAILABLE	\N	2021-08-09 00:00:00	32
941	\N	AVAILABLE	\N	2021-08-10 00:00:00	32
942	\N	AVAILABLE	\N	2021-08-11 00:00:00	32
943	\N	AVAILABLE	\N	2021-08-12 00:00:00	32
944	\N	AVAILABLE	\N	2021-08-13 00:00:00	32
945	\N	AVAILABLE	\N	2021-08-14 00:00:00	32
946	\N	AVAILABLE	\N	2021-08-15 00:00:00	32
947	\N	AVAILABLE	\N	2021-08-16 00:00:00	32
948	\N	AVAILABLE	\N	2021-08-17 00:00:00	32
949	\N	AVAILABLE	\N	2021-08-18 00:00:00	32
950	\N	AVAILABLE	\N	2021-08-19 00:00:00	32
951	\N	AVAILABLE	\N	2021-08-20 00:00:00	32
952	\N	AVAILABLE	\N	2021-08-21 00:00:00	32
953	\N	AVAILABLE	\N	2021-08-22 00:00:00	32
954	\N	AVAILABLE	\N	2021-08-23 00:00:00	32
955	\N	AVAILABLE	\N	2021-08-24 00:00:00	32
956	\N	AVAILABLE	\N	2021-08-25 00:00:00	32
957	\N	AVAILABLE	\N	2021-08-26 00:00:00	32
958	\N	AVAILABLE	\N	2021-08-27 00:00:00	32
959	\N	AVAILABLE	\N	2021-08-28 00:00:00	32
960	\N	AVAILABLE	\N	2021-08-29 00:00:00	32
961	\N	AVAILABLE	\N	2021-07-31 00:00:00	33
962	\N	AVAILABLE	\N	2021-08-01 00:00:00	33
963	\N	AVAILABLE	\N	2021-08-02 00:00:00	33
964	\N	AVAILABLE	\N	2021-08-03 00:00:00	33
965	\N	AVAILABLE	\N	2021-08-04 00:00:00	33
966	\N	AVAILABLE	\N	2021-08-05 00:00:00	33
967	\N	AVAILABLE	\N	2021-08-06 00:00:00	33
968	\N	AVAILABLE	\N	2021-08-07 00:00:00	33
969	\N	AVAILABLE	\N	2021-08-08 00:00:00	33
970	\N	AVAILABLE	\N	2021-08-09 00:00:00	33
971	\N	AVAILABLE	\N	2021-08-10 00:00:00	33
972	\N	AVAILABLE	\N	2021-08-11 00:00:00	33
973	\N	AVAILABLE	\N	2021-08-12 00:00:00	33
974	\N	AVAILABLE	\N	2021-08-13 00:00:00	33
975	\N	AVAILABLE	\N	2021-08-14 00:00:00	33
976	\N	AVAILABLE	\N	2021-08-15 00:00:00	33
977	\N	AVAILABLE	\N	2021-08-16 00:00:00	33
978	\N	AVAILABLE	\N	2021-08-17 00:00:00	33
979	\N	AVAILABLE	\N	2021-08-18 00:00:00	33
980	\N	AVAILABLE	\N	2021-08-19 00:00:00	33
981	\N	AVAILABLE	\N	2021-08-20 00:00:00	33
982	\N	AVAILABLE	\N	2021-08-21 00:00:00	33
983	\N	AVAILABLE	\N	2021-08-22 00:00:00	33
984	\N	AVAILABLE	\N	2021-08-23 00:00:00	33
985	\N	AVAILABLE	\N	2021-08-24 00:00:00	33
986	\N	AVAILABLE	\N	2021-08-25 00:00:00	33
987	\N	AVAILABLE	\N	2021-08-26 00:00:00	33
988	\N	AVAILABLE	\N	2021-08-27 00:00:00	33
989	\N	AVAILABLE	\N	2021-08-28 00:00:00	33
990	\N	AVAILABLE	\N	2021-08-29 00:00:00	33
991	\N	AVAILABLE	\N	2021-07-31 00:00:00	34
992	\N	AVAILABLE	\N	2021-08-01 00:00:00	34
993	\N	AVAILABLE	\N	2021-08-02 00:00:00	34
994	\N	AVAILABLE	\N	2021-08-03 00:00:00	34
995	\N	AVAILABLE	\N	2021-08-04 00:00:00	34
996	\N	AVAILABLE	\N	2021-08-05 00:00:00	34
997	\N	AVAILABLE	\N	2021-08-06 00:00:00	34
998	\N	AVAILABLE	\N	2021-08-07 00:00:00	34
999	\N	AVAILABLE	\N	2021-08-08 00:00:00	34
1000	\N	AVAILABLE	\N	2021-08-09 00:00:00	34
1001	\N	AVAILABLE	\N	2021-08-10 00:00:00	34
1002	\N	AVAILABLE	\N	2021-08-11 00:00:00	34
1003	\N	AVAILABLE	\N	2021-08-12 00:00:00	34
1004	\N	AVAILABLE	\N	2021-08-13 00:00:00	34
1005	\N	AVAILABLE	\N	2021-08-14 00:00:00	34
1006	\N	AVAILABLE	\N	2021-08-15 00:00:00	34
1007	\N	AVAILABLE	\N	2021-08-16 00:00:00	34
1008	\N	AVAILABLE	\N	2021-08-17 00:00:00	34
1009	\N	AVAILABLE	\N	2021-08-18 00:00:00	34
1010	\N	AVAILABLE	\N	2021-08-19 00:00:00	34
1011	\N	AVAILABLE	\N	2021-08-20 00:00:00	34
1012	\N	AVAILABLE	\N	2021-08-21 00:00:00	34
1013	\N	AVAILABLE	\N	2021-08-22 00:00:00	34
1014	\N	AVAILABLE	\N	2021-08-23 00:00:00	34
1015	\N	AVAILABLE	\N	2021-08-24 00:00:00	34
1016	\N	AVAILABLE	\N	2021-08-25 00:00:00	34
1017	\N	AVAILABLE	\N	2021-08-26 00:00:00	34
1018	\N	AVAILABLE	\N	2021-08-27 00:00:00	34
1019	\N	AVAILABLE	\N	2021-08-28 00:00:00	34
1020	\N	AVAILABLE	\N	2021-08-29 00:00:00	34
1021	\N	AVAILABLE	\N	2021-07-31 00:00:00	35
1022	\N	AVAILABLE	\N	2021-08-01 00:00:00	35
1023	\N	AVAILABLE	\N	2021-08-02 00:00:00	35
1024	\N	AVAILABLE	\N	2021-08-03 00:00:00	35
1025	\N	AVAILABLE	\N	2021-08-04 00:00:00	35
1026	\N	AVAILABLE	\N	2021-08-05 00:00:00	35
1027	\N	AVAILABLE	\N	2021-08-06 00:00:00	35
1028	\N	AVAILABLE	\N	2021-08-07 00:00:00	35
1029	\N	AVAILABLE	\N	2021-08-08 00:00:00	35
1030	\N	AVAILABLE	\N	2021-08-09 00:00:00	35
1031	\N	AVAILABLE	\N	2021-08-10 00:00:00	35
1032	\N	AVAILABLE	\N	2021-08-11 00:00:00	35
1033	\N	AVAILABLE	\N	2021-08-12 00:00:00	35
1034	\N	AVAILABLE	\N	2021-08-13 00:00:00	35
1035	\N	AVAILABLE	\N	2021-08-14 00:00:00	35
1036	\N	AVAILABLE	\N	2021-08-15 00:00:00	35
1037	\N	AVAILABLE	\N	2021-08-16 00:00:00	35
1038	\N	AVAILABLE	\N	2021-08-17 00:00:00	35
1039	\N	AVAILABLE	\N	2021-08-18 00:00:00	35
1040	\N	AVAILABLE	\N	2021-08-19 00:00:00	35
1041	\N	AVAILABLE	\N	2021-08-20 00:00:00	35
1042	\N	AVAILABLE	\N	2021-08-21 00:00:00	35
1043	\N	AVAILABLE	\N	2021-08-22 00:00:00	35
1044	\N	AVAILABLE	\N	2021-08-23 00:00:00	35
1045	\N	AVAILABLE	\N	2021-08-24 00:00:00	35
1046	\N	AVAILABLE	\N	2021-08-25 00:00:00	35
1047	\N	AVAILABLE	\N	2021-08-26 00:00:00	35
1048	\N	AVAILABLE	\N	2021-08-27 00:00:00	35
1049	\N	AVAILABLE	\N	2021-08-28 00:00:00	35
1050	\N	AVAILABLE	\N	2021-08-29 00:00:00	35
1051	\N	AVAILABLE	\N	2021-07-31 00:00:00	36
1052	\N	AVAILABLE	\N	2021-08-01 00:00:00	36
1053	\N	AVAILABLE	\N	2021-08-02 00:00:00	36
1054	\N	AVAILABLE	\N	2021-08-03 00:00:00	36
1055	\N	AVAILABLE	\N	2021-08-04 00:00:00	36
1056	\N	AVAILABLE	\N	2021-08-05 00:00:00	36
1057	\N	AVAILABLE	\N	2021-08-06 00:00:00	36
1058	\N	AVAILABLE	\N	2021-08-07 00:00:00	36
1059	\N	AVAILABLE	\N	2021-08-08 00:00:00	36
1060	\N	AVAILABLE	\N	2021-08-09 00:00:00	36
1061	\N	AVAILABLE	\N	2021-08-10 00:00:00	36
1062	\N	AVAILABLE	\N	2021-08-11 00:00:00	36
1063	\N	AVAILABLE	\N	2021-08-12 00:00:00	36
1064	\N	AVAILABLE	\N	2021-08-13 00:00:00	36
1065	\N	AVAILABLE	\N	2021-08-14 00:00:00	36
1066	\N	AVAILABLE	\N	2021-08-15 00:00:00	36
1067	\N	AVAILABLE	\N	2021-08-16 00:00:00	36
1068	\N	AVAILABLE	\N	2021-08-17 00:00:00	36
1069	\N	AVAILABLE	\N	2021-08-18 00:00:00	36
1070	\N	AVAILABLE	\N	2021-08-19 00:00:00	36
1071	\N	AVAILABLE	\N	2021-08-20 00:00:00	36
1072	\N	AVAILABLE	\N	2021-08-21 00:00:00	36
1073	\N	AVAILABLE	\N	2021-08-22 00:00:00	36
1074	\N	AVAILABLE	\N	2021-08-23 00:00:00	36
1075	\N	AVAILABLE	\N	2021-08-24 00:00:00	36
1076	\N	AVAILABLE	\N	2021-08-25 00:00:00	36
1077	\N	AVAILABLE	\N	2021-08-26 00:00:00	36
1078	\N	AVAILABLE	\N	2021-08-27 00:00:00	36
1079	\N	AVAILABLE	\N	2021-08-28 00:00:00	36
1080	\N	AVAILABLE	\N	2021-08-29 00:00:00	36
1081	\N	AVAILABLE	\N	2021-07-31 00:00:00	37
1082	\N	AVAILABLE	\N	2021-08-01 00:00:00	37
1083	\N	AVAILABLE	\N	2021-08-02 00:00:00	37
1084	\N	AVAILABLE	\N	2021-08-03 00:00:00	37
1085	\N	AVAILABLE	\N	2021-08-04 00:00:00	37
1086	\N	AVAILABLE	\N	2021-08-05 00:00:00	37
1087	\N	AVAILABLE	\N	2021-08-06 00:00:00	37
1088	\N	AVAILABLE	\N	2021-08-07 00:00:00	37
1089	\N	AVAILABLE	\N	2021-08-08 00:00:00	37
1090	\N	AVAILABLE	\N	2021-08-09 00:00:00	37
1091	\N	AVAILABLE	\N	2021-08-10 00:00:00	37
1092	\N	AVAILABLE	\N	2021-08-11 00:00:00	37
1093	\N	AVAILABLE	\N	2021-08-12 00:00:00	37
1094	\N	AVAILABLE	\N	2021-08-13 00:00:00	37
1095	\N	AVAILABLE	\N	2021-08-14 00:00:00	37
1096	\N	AVAILABLE	\N	2021-08-15 00:00:00	37
1097	\N	AVAILABLE	\N	2021-08-16 00:00:00	37
1098	\N	AVAILABLE	\N	2021-08-17 00:00:00	37
1099	\N	AVAILABLE	\N	2021-08-18 00:00:00	37
1100	\N	AVAILABLE	\N	2021-08-19 00:00:00	37
1101	\N	AVAILABLE	\N	2021-08-20 00:00:00	37
1102	\N	AVAILABLE	\N	2021-08-21 00:00:00	37
1103	\N	AVAILABLE	\N	2021-08-22 00:00:00	37
1104	\N	AVAILABLE	\N	2021-08-23 00:00:00	37
1105	\N	AVAILABLE	\N	2021-08-24 00:00:00	37
1106	\N	AVAILABLE	\N	2021-08-25 00:00:00	37
1107	\N	AVAILABLE	\N	2021-08-26 00:00:00	37
1108	\N	AVAILABLE	\N	2021-08-27 00:00:00	37
1109	\N	AVAILABLE	\N	2021-08-28 00:00:00	37
1110	\N	AVAILABLE	\N	2021-08-29 00:00:00	37
1111	\N	AVAILABLE	\N	2021-07-31 00:00:00	38
1112	\N	AVAILABLE	\N	2021-08-01 00:00:00	38
1113	\N	AVAILABLE	\N	2021-08-02 00:00:00	38
1114	\N	AVAILABLE	\N	2021-08-03 00:00:00	38
1115	\N	AVAILABLE	\N	2021-08-04 00:00:00	38
1116	\N	AVAILABLE	\N	2021-08-05 00:00:00	38
1117	\N	AVAILABLE	\N	2021-08-06 00:00:00	38
1118	\N	AVAILABLE	\N	2021-08-07 00:00:00	38
1119	\N	AVAILABLE	\N	2021-08-08 00:00:00	38
1120	\N	AVAILABLE	\N	2021-08-09 00:00:00	38
1121	\N	AVAILABLE	\N	2021-08-10 00:00:00	38
1122	\N	AVAILABLE	\N	2021-08-11 00:00:00	38
1123	\N	AVAILABLE	\N	2021-08-12 00:00:00	38
1124	\N	AVAILABLE	\N	2021-08-13 00:00:00	38
1125	\N	AVAILABLE	\N	2021-08-14 00:00:00	38
1126	\N	AVAILABLE	\N	2021-08-15 00:00:00	38
1127	\N	AVAILABLE	\N	2021-08-16 00:00:00	38
1128	\N	AVAILABLE	\N	2021-08-17 00:00:00	38
1129	\N	AVAILABLE	\N	2021-08-18 00:00:00	38
1130	\N	AVAILABLE	\N	2021-08-19 00:00:00	38
1131	\N	AVAILABLE	\N	2021-08-20 00:00:00	38
1132	\N	AVAILABLE	\N	2021-08-21 00:00:00	38
1133	\N	AVAILABLE	\N	2021-08-22 00:00:00	38
1134	\N	AVAILABLE	\N	2021-08-23 00:00:00	38
1135	\N	AVAILABLE	\N	2021-08-24 00:00:00	38
1136	\N	AVAILABLE	\N	2021-08-25 00:00:00	38
1137	\N	AVAILABLE	\N	2021-08-26 00:00:00	38
1138	\N	AVAILABLE	\N	2021-08-27 00:00:00	38
1139	\N	AVAILABLE	\N	2021-08-28 00:00:00	38
1140	\N	AVAILABLE	\N	2021-08-29 00:00:00	38
1141	\N	AVAILABLE	\N	2021-07-31 00:00:00	39
1142	\N	AVAILABLE	\N	2021-08-01 00:00:00	39
1143	\N	AVAILABLE	\N	2021-08-02 00:00:00	39
1144	\N	AVAILABLE	\N	2021-08-03 00:00:00	39
1145	\N	AVAILABLE	\N	2021-08-04 00:00:00	39
1146	\N	AVAILABLE	\N	2021-08-05 00:00:00	39
1147	\N	AVAILABLE	\N	2021-08-06 00:00:00	39
1148	\N	AVAILABLE	\N	2021-08-07 00:00:00	39
1149	\N	AVAILABLE	\N	2021-08-08 00:00:00	39
1150	\N	AVAILABLE	\N	2021-08-09 00:00:00	39
1151	\N	AVAILABLE	\N	2021-08-10 00:00:00	39
1152	\N	AVAILABLE	\N	2021-08-11 00:00:00	39
1153	\N	AVAILABLE	\N	2021-08-12 00:00:00	39
1154	\N	AVAILABLE	\N	2021-08-13 00:00:00	39
1155	\N	AVAILABLE	\N	2021-08-14 00:00:00	39
1156	\N	AVAILABLE	\N	2021-08-15 00:00:00	39
1157	\N	AVAILABLE	\N	2021-08-16 00:00:00	39
1158	\N	AVAILABLE	\N	2021-08-17 00:00:00	39
1159	\N	AVAILABLE	\N	2021-08-18 00:00:00	39
1160	\N	AVAILABLE	\N	2021-08-19 00:00:00	39
1161	\N	AVAILABLE	\N	2021-08-20 00:00:00	39
1162	\N	AVAILABLE	\N	2021-08-21 00:00:00	39
1163	\N	AVAILABLE	\N	2021-08-22 00:00:00	39
1164	\N	AVAILABLE	\N	2021-08-23 00:00:00	39
1165	\N	AVAILABLE	\N	2021-08-24 00:00:00	39
1166	\N	AVAILABLE	\N	2021-08-25 00:00:00	39
1167	\N	AVAILABLE	\N	2021-08-26 00:00:00	39
1168	\N	AVAILABLE	\N	2021-08-27 00:00:00	39
1169	\N	AVAILABLE	\N	2021-08-28 00:00:00	39
1170	\N	AVAILABLE	\N	2021-08-29 00:00:00	39
1171	\N	AVAILABLE	\N	2021-07-31 00:00:00	40
1172	\N	AVAILABLE	\N	2021-08-01 00:00:00	40
1173	\N	AVAILABLE	\N	2021-08-02 00:00:00	40
1174	\N	AVAILABLE	\N	2021-08-03 00:00:00	40
1175	\N	AVAILABLE	\N	2021-08-04 00:00:00	40
1176	\N	AVAILABLE	\N	2021-08-05 00:00:00	40
1177	\N	AVAILABLE	\N	2021-08-06 00:00:00	40
1178	\N	AVAILABLE	\N	2021-08-07 00:00:00	40
1179	\N	AVAILABLE	\N	2021-08-08 00:00:00	40
1180	\N	AVAILABLE	\N	2021-08-09 00:00:00	40
1181	\N	AVAILABLE	\N	2021-08-10 00:00:00	40
1182	\N	AVAILABLE	\N	2021-08-11 00:00:00	40
1183	\N	AVAILABLE	\N	2021-08-12 00:00:00	40
1184	\N	AVAILABLE	\N	2021-08-13 00:00:00	40
1185	\N	AVAILABLE	\N	2021-08-14 00:00:00	40
1186	\N	AVAILABLE	\N	2021-08-15 00:00:00	40
1187	\N	AVAILABLE	\N	2021-08-16 00:00:00	40
1188	\N	AVAILABLE	\N	2021-08-17 00:00:00	40
1189	\N	AVAILABLE	\N	2021-08-18 00:00:00	40
1190	\N	AVAILABLE	\N	2021-08-19 00:00:00	40
1191	\N	AVAILABLE	\N	2021-08-20 00:00:00	40
1192	\N	AVAILABLE	\N	2021-08-21 00:00:00	40
1193	\N	AVAILABLE	\N	2021-08-22 00:00:00	40
1194	\N	AVAILABLE	\N	2021-08-23 00:00:00	40
1195	\N	AVAILABLE	\N	2021-08-24 00:00:00	40
1196	\N	AVAILABLE	\N	2021-08-25 00:00:00	40
1197	\N	AVAILABLE	\N	2021-08-26 00:00:00	40
1198	\N	AVAILABLE	\N	2021-08-27 00:00:00	40
1199	\N	AVAILABLE	\N	2021-08-28 00:00:00	40
1200	\N	AVAILABLE	\N	2021-08-29 00:00:00	40
1201	\N	AVAILABLE	\N	2021-07-31 00:00:00	41
1202	\N	AVAILABLE	\N	2021-08-01 00:00:00	41
1203	\N	AVAILABLE	\N	2021-08-02 00:00:00	41
1204	\N	AVAILABLE	\N	2021-08-03 00:00:00	41
1205	\N	AVAILABLE	\N	2021-08-04 00:00:00	41
1206	\N	AVAILABLE	\N	2021-08-05 00:00:00	41
1207	\N	AVAILABLE	\N	2021-08-06 00:00:00	41
1208	\N	AVAILABLE	\N	2021-08-07 00:00:00	41
1209	\N	AVAILABLE	\N	2021-08-08 00:00:00	41
1210	\N	AVAILABLE	\N	2021-08-09 00:00:00	41
1211	\N	AVAILABLE	\N	2021-08-10 00:00:00	41
1212	\N	AVAILABLE	\N	2021-08-11 00:00:00	41
1213	\N	AVAILABLE	\N	2021-08-12 00:00:00	41
1214	\N	AVAILABLE	\N	2021-08-13 00:00:00	41
1215	\N	AVAILABLE	\N	2021-08-14 00:00:00	41
1216	\N	AVAILABLE	\N	2021-08-15 00:00:00	41
1217	\N	AVAILABLE	\N	2021-08-16 00:00:00	41
1218	\N	AVAILABLE	\N	2021-08-17 00:00:00	41
1219	\N	AVAILABLE	\N	2021-08-18 00:00:00	41
1220	\N	AVAILABLE	\N	2021-08-19 00:00:00	41
1221	\N	AVAILABLE	\N	2021-08-20 00:00:00	41
1222	\N	AVAILABLE	\N	2021-08-21 00:00:00	41
1223	\N	AVAILABLE	\N	2021-08-22 00:00:00	41
1224	\N	AVAILABLE	\N	2021-08-23 00:00:00	41
1225	\N	AVAILABLE	\N	2021-08-24 00:00:00	41
1226	\N	AVAILABLE	\N	2021-08-25 00:00:00	41
1227	\N	AVAILABLE	\N	2021-08-26 00:00:00	41
1228	\N	AVAILABLE	\N	2021-08-27 00:00:00	41
1229	\N	AVAILABLE	\N	2021-08-28 00:00:00	41
1230	\N	AVAILABLE	\N	2021-08-29 00:00:00	41
1231	\N	AVAILABLE	\N	2021-07-31 00:00:00	42
1232	\N	AVAILABLE	\N	2021-08-01 00:00:00	42
1233	\N	AVAILABLE	\N	2021-08-02 00:00:00	42
1234	\N	AVAILABLE	\N	2021-08-03 00:00:00	42
1235	\N	AVAILABLE	\N	2021-08-04 00:00:00	42
1236	\N	AVAILABLE	\N	2021-08-05 00:00:00	42
1237	\N	AVAILABLE	\N	2021-08-06 00:00:00	42
1238	\N	AVAILABLE	\N	2021-08-07 00:00:00	42
1239	\N	AVAILABLE	\N	2021-08-08 00:00:00	42
1240	\N	AVAILABLE	\N	2021-08-09 00:00:00	42
1241	\N	AVAILABLE	\N	2021-08-10 00:00:00	42
1242	\N	AVAILABLE	\N	2021-08-11 00:00:00	42
1243	\N	AVAILABLE	\N	2021-08-12 00:00:00	42
1244	\N	AVAILABLE	\N	2021-08-13 00:00:00	42
1245	\N	AVAILABLE	\N	2021-08-14 00:00:00	42
1246	\N	AVAILABLE	\N	2021-08-15 00:00:00	42
1247	\N	AVAILABLE	\N	2021-08-16 00:00:00	42
1248	\N	AVAILABLE	\N	2021-08-17 00:00:00	42
1249	\N	AVAILABLE	\N	2021-08-18 00:00:00	42
1250	\N	AVAILABLE	\N	2021-08-19 00:00:00	42
1251	\N	AVAILABLE	\N	2021-08-20 00:00:00	42
1252	\N	AVAILABLE	\N	2021-08-21 00:00:00	42
1253	\N	AVAILABLE	\N	2021-08-22 00:00:00	42
1254	\N	AVAILABLE	\N	2021-08-23 00:00:00	42
1255	\N	AVAILABLE	\N	2021-08-24 00:00:00	42
1256	\N	AVAILABLE	\N	2021-08-25 00:00:00	42
1257	\N	AVAILABLE	\N	2021-08-26 00:00:00	42
1258	\N	AVAILABLE	\N	2021-08-27 00:00:00	42
1259	\N	AVAILABLE	\N	2021-08-28 00:00:00	42
1260	\N	AVAILABLE	\N	2021-08-29 00:00:00	42
1261	\N	AVAILABLE	\N	2021-07-31 00:00:00	43
1262	\N	AVAILABLE	\N	2021-08-01 00:00:00	43
1263	\N	AVAILABLE	\N	2021-08-02 00:00:00	43
1264	\N	AVAILABLE	\N	2021-08-03 00:00:00	43
1265	\N	AVAILABLE	\N	2021-08-04 00:00:00	43
1266	\N	AVAILABLE	\N	2021-08-05 00:00:00	43
1267	\N	AVAILABLE	\N	2021-08-06 00:00:00	43
1268	\N	AVAILABLE	\N	2021-08-07 00:00:00	43
1269	\N	AVAILABLE	\N	2021-08-08 00:00:00	43
1270	\N	AVAILABLE	\N	2021-08-09 00:00:00	43
1271	\N	AVAILABLE	\N	2021-08-10 00:00:00	43
1272	\N	AVAILABLE	\N	2021-08-11 00:00:00	43
1273	\N	AVAILABLE	\N	2021-08-12 00:00:00	43
1274	\N	AVAILABLE	\N	2021-08-13 00:00:00	43
1275	\N	AVAILABLE	\N	2021-08-14 00:00:00	43
1276	\N	AVAILABLE	\N	2021-08-15 00:00:00	43
1277	\N	AVAILABLE	\N	2021-08-16 00:00:00	43
1278	\N	AVAILABLE	\N	2021-08-17 00:00:00	43
1279	\N	AVAILABLE	\N	2021-08-18 00:00:00	43
1280	\N	AVAILABLE	\N	2021-08-19 00:00:00	43
1281	\N	AVAILABLE	\N	2021-08-20 00:00:00	43
1282	\N	AVAILABLE	\N	2021-08-21 00:00:00	43
1283	\N	AVAILABLE	\N	2021-08-22 00:00:00	43
1284	\N	AVAILABLE	\N	2021-08-23 00:00:00	43
1285	\N	AVAILABLE	\N	2021-08-24 00:00:00	43
1286	\N	AVAILABLE	\N	2021-08-25 00:00:00	43
1287	\N	AVAILABLE	\N	2021-08-26 00:00:00	43
1288	\N	AVAILABLE	\N	2021-08-27 00:00:00	43
1289	\N	AVAILABLE	\N	2021-08-28 00:00:00	43
1290	\N	AVAILABLE	\N	2021-08-29 00:00:00	43
1291	\N	AVAILABLE	\N	2021-07-31 00:00:00	44
1292	\N	AVAILABLE	\N	2021-08-01 00:00:00	44
1293	\N	AVAILABLE	\N	2021-08-02 00:00:00	44
1294	\N	AVAILABLE	\N	2021-08-03 00:00:00	44
1295	\N	AVAILABLE	\N	2021-08-04 00:00:00	44
1296	\N	AVAILABLE	\N	2021-08-05 00:00:00	44
1297	\N	AVAILABLE	\N	2021-08-06 00:00:00	44
1298	\N	AVAILABLE	\N	2021-08-07 00:00:00	44
1299	\N	AVAILABLE	\N	2021-08-08 00:00:00	44
1300	\N	AVAILABLE	\N	2021-08-09 00:00:00	44
1301	\N	AVAILABLE	\N	2021-08-10 00:00:00	44
1302	\N	AVAILABLE	\N	2021-08-11 00:00:00	44
1303	\N	AVAILABLE	\N	2021-08-12 00:00:00	44
1304	\N	AVAILABLE	\N	2021-08-13 00:00:00	44
1305	\N	AVAILABLE	\N	2021-08-14 00:00:00	44
1306	\N	AVAILABLE	\N	2021-08-15 00:00:00	44
1307	\N	AVAILABLE	\N	2021-08-16 00:00:00	44
1308	\N	AVAILABLE	\N	2021-08-17 00:00:00	44
1309	\N	AVAILABLE	\N	2021-08-18 00:00:00	44
1310	\N	AVAILABLE	\N	2021-08-19 00:00:00	44
1311	\N	AVAILABLE	\N	2021-08-20 00:00:00	44
1312	\N	AVAILABLE	\N	2021-08-21 00:00:00	44
1313	\N	AVAILABLE	\N	2021-08-22 00:00:00	44
1314	\N	AVAILABLE	\N	2021-08-23 00:00:00	44
1315	\N	AVAILABLE	\N	2021-08-24 00:00:00	44
1316	\N	AVAILABLE	\N	2021-08-25 00:00:00	44
1317	\N	AVAILABLE	\N	2021-08-26 00:00:00	44
1318	\N	AVAILABLE	\N	2021-08-27 00:00:00	44
1319	\N	AVAILABLE	\N	2021-08-28 00:00:00	44
1320	\N	AVAILABLE	\N	2021-08-29 00:00:00	44
1321	\N	AVAILABLE	\N	2021-07-31 00:00:00	45
1322	\N	AVAILABLE	\N	2021-08-01 00:00:00	45
1323	\N	AVAILABLE	\N	2021-08-02 00:00:00	45
1324	\N	AVAILABLE	\N	2021-08-03 00:00:00	45
1325	\N	AVAILABLE	\N	2021-08-04 00:00:00	45
1326	\N	AVAILABLE	\N	2021-08-05 00:00:00	45
1327	\N	AVAILABLE	\N	2021-08-06 00:00:00	45
1328	\N	AVAILABLE	\N	2021-08-07 00:00:00	45
1329	\N	AVAILABLE	\N	2021-08-08 00:00:00	45
1330	\N	AVAILABLE	\N	2021-08-09 00:00:00	45
1331	\N	AVAILABLE	\N	2021-08-10 00:00:00	45
1332	\N	AVAILABLE	\N	2021-08-11 00:00:00	45
1333	\N	AVAILABLE	\N	2021-08-12 00:00:00	45
1334	\N	AVAILABLE	\N	2021-08-13 00:00:00	45
1335	\N	AVAILABLE	\N	2021-08-14 00:00:00	45
1336	\N	AVAILABLE	\N	2021-08-15 00:00:00	45
1337	\N	AVAILABLE	\N	2021-08-16 00:00:00	45
1338	\N	AVAILABLE	\N	2021-08-17 00:00:00	45
1339	\N	AVAILABLE	\N	2021-08-18 00:00:00	45
1340	\N	AVAILABLE	\N	2021-08-19 00:00:00	45
1341	\N	AVAILABLE	\N	2021-08-20 00:00:00	45
1342	\N	AVAILABLE	\N	2021-08-21 00:00:00	45
1343	\N	AVAILABLE	\N	2021-08-22 00:00:00	45
1344	\N	AVAILABLE	\N	2021-08-23 00:00:00	45
1345	\N	AVAILABLE	\N	2021-08-24 00:00:00	45
1346	\N	AVAILABLE	\N	2021-08-25 00:00:00	45
1347	\N	AVAILABLE	\N	2021-08-26 00:00:00	45
1348	\N	AVAILABLE	\N	2021-08-27 00:00:00	45
1349	\N	AVAILABLE	\N	2021-08-28 00:00:00	45
1350	\N	AVAILABLE	\N	2021-08-29 00:00:00	45
1351	\N	AVAILABLE	\N	2021-07-31 00:00:00	46
1352	\N	AVAILABLE	\N	2021-08-01 00:00:00	46
1353	\N	AVAILABLE	\N	2021-08-02 00:00:00	46
1354	\N	AVAILABLE	\N	2021-08-03 00:00:00	46
1355	\N	AVAILABLE	\N	2021-08-04 00:00:00	46
1356	\N	AVAILABLE	\N	2021-08-05 00:00:00	46
1357	\N	AVAILABLE	\N	2021-08-06 00:00:00	46
1358	\N	AVAILABLE	\N	2021-08-07 00:00:00	46
1359	\N	AVAILABLE	\N	2021-08-08 00:00:00	46
1360	\N	AVAILABLE	\N	2021-08-09 00:00:00	46
1361	\N	AVAILABLE	\N	2021-08-10 00:00:00	46
1362	\N	AVAILABLE	\N	2021-08-11 00:00:00	46
1363	\N	AVAILABLE	\N	2021-08-12 00:00:00	46
1364	\N	AVAILABLE	\N	2021-08-13 00:00:00	46
1365	\N	AVAILABLE	\N	2021-08-14 00:00:00	46
1366	\N	AVAILABLE	\N	2021-08-15 00:00:00	46
1367	\N	AVAILABLE	\N	2021-08-16 00:00:00	46
1368	\N	AVAILABLE	\N	2021-08-17 00:00:00	46
1369	\N	AVAILABLE	\N	2021-08-18 00:00:00	46
1370	\N	AVAILABLE	\N	2021-08-19 00:00:00	46
1371	\N	AVAILABLE	\N	2021-08-20 00:00:00	46
1372	\N	AVAILABLE	\N	2021-08-21 00:00:00	46
1373	\N	AVAILABLE	\N	2021-08-22 00:00:00	46
1374	\N	AVAILABLE	\N	2021-08-23 00:00:00	46
1375	\N	AVAILABLE	\N	2021-08-24 00:00:00	46
1376	\N	AVAILABLE	\N	2021-08-25 00:00:00	46
1377	\N	AVAILABLE	\N	2021-08-26 00:00:00	46
1378	\N	AVAILABLE	\N	2021-08-27 00:00:00	46
1379	\N	AVAILABLE	\N	2021-08-28 00:00:00	46
1380	\N	AVAILABLE	\N	2021-08-29 00:00:00	46
1381	\N	AVAILABLE	\N	2021-07-31 00:00:00	47
1382	\N	AVAILABLE	\N	2021-08-01 00:00:00	47
1383	\N	AVAILABLE	\N	2021-08-02 00:00:00	47
1384	\N	AVAILABLE	\N	2021-08-03 00:00:00	47
1385	\N	AVAILABLE	\N	2021-08-04 00:00:00	47
1386	\N	AVAILABLE	\N	2021-08-05 00:00:00	47
1387	\N	AVAILABLE	\N	2021-08-06 00:00:00	47
1388	\N	AVAILABLE	\N	2021-08-07 00:00:00	47
1389	\N	AVAILABLE	\N	2021-08-08 00:00:00	47
1390	\N	AVAILABLE	\N	2021-08-09 00:00:00	47
1391	\N	AVAILABLE	\N	2021-08-10 00:00:00	47
1392	\N	AVAILABLE	\N	2021-08-11 00:00:00	47
1393	\N	AVAILABLE	\N	2021-08-12 00:00:00	47
1394	\N	AVAILABLE	\N	2021-08-13 00:00:00	47
1395	\N	AVAILABLE	\N	2021-08-14 00:00:00	47
1396	\N	AVAILABLE	\N	2021-08-15 00:00:00	47
1397	\N	AVAILABLE	\N	2021-08-16 00:00:00	47
1398	\N	AVAILABLE	\N	2021-08-17 00:00:00	47
1399	\N	AVAILABLE	\N	2021-08-18 00:00:00	47
1400	\N	AVAILABLE	\N	2021-08-19 00:00:00	47
1401	\N	AVAILABLE	\N	2021-08-20 00:00:00	47
1402	\N	AVAILABLE	\N	2021-08-21 00:00:00	47
1403	\N	AVAILABLE	\N	2021-08-22 00:00:00	47
1404	\N	AVAILABLE	\N	2021-08-23 00:00:00	47
1405	\N	AVAILABLE	\N	2021-08-24 00:00:00	47
1406	\N	AVAILABLE	\N	2021-08-25 00:00:00	47
1407	\N	AVAILABLE	\N	2021-08-26 00:00:00	47
1408	\N	AVAILABLE	\N	2021-08-27 00:00:00	47
1409	\N	AVAILABLE	\N	2021-08-28 00:00:00	47
1410	\N	AVAILABLE	\N	2021-08-29 00:00:00	47
1411	\N	AVAILABLE	\N	2021-07-31 00:00:00	48
1412	\N	AVAILABLE	\N	2021-08-01 00:00:00	48
1413	\N	AVAILABLE	\N	2021-08-02 00:00:00	48
1414	\N	AVAILABLE	\N	2021-08-03 00:00:00	48
1415	\N	AVAILABLE	\N	2021-08-04 00:00:00	48
1416	\N	AVAILABLE	\N	2021-08-05 00:00:00	48
1417	\N	AVAILABLE	\N	2021-08-06 00:00:00	48
1418	\N	AVAILABLE	\N	2021-08-07 00:00:00	48
1419	\N	AVAILABLE	\N	2021-08-08 00:00:00	48
1420	\N	AVAILABLE	\N	2021-08-09 00:00:00	48
1421	\N	AVAILABLE	\N	2021-08-10 00:00:00	48
1422	\N	AVAILABLE	\N	2021-08-11 00:00:00	48
1423	\N	AVAILABLE	\N	2021-08-12 00:00:00	48
1424	\N	AVAILABLE	\N	2021-08-13 00:00:00	48
1425	\N	AVAILABLE	\N	2021-08-14 00:00:00	48
1426	\N	AVAILABLE	\N	2021-08-15 00:00:00	48
1427	\N	AVAILABLE	\N	2021-08-16 00:00:00	48
1428	\N	AVAILABLE	\N	2021-08-17 00:00:00	48
1429	\N	AVAILABLE	\N	2021-08-18 00:00:00	48
1430	\N	AVAILABLE	\N	2021-08-19 00:00:00	48
1431	\N	AVAILABLE	\N	2021-08-20 00:00:00	48
1432	\N	AVAILABLE	\N	2021-08-21 00:00:00	48
1433	\N	AVAILABLE	\N	2021-08-22 00:00:00	48
1434	\N	AVAILABLE	\N	2021-08-23 00:00:00	48
1435	\N	AVAILABLE	\N	2021-08-24 00:00:00	48
1436	\N	AVAILABLE	\N	2021-08-25 00:00:00	48
1437	\N	AVAILABLE	\N	2021-08-26 00:00:00	48
1438	\N	AVAILABLE	\N	2021-08-27 00:00:00	48
1439	\N	AVAILABLE	\N	2021-08-28 00:00:00	48
1440	\N	AVAILABLE	\N	2021-08-29 00:00:00	48
1441	\N	AVAILABLE	\N	2021-07-31 00:00:00	49
1442	\N	AVAILABLE	\N	2021-08-01 00:00:00	49
1443	\N	AVAILABLE	\N	2021-08-02 00:00:00	49
1444	\N	AVAILABLE	\N	2021-08-03 00:00:00	49
1445	\N	AVAILABLE	\N	2021-08-04 00:00:00	49
1446	\N	AVAILABLE	\N	2021-08-05 00:00:00	49
1447	\N	AVAILABLE	\N	2021-08-06 00:00:00	49
1448	\N	AVAILABLE	\N	2021-08-07 00:00:00	49
1449	\N	AVAILABLE	\N	2021-08-08 00:00:00	49
1450	\N	AVAILABLE	\N	2021-08-09 00:00:00	49
1451	\N	AVAILABLE	\N	2021-08-10 00:00:00	49
1452	\N	AVAILABLE	\N	2021-08-11 00:00:00	49
1453	\N	AVAILABLE	\N	2021-08-12 00:00:00	49
1454	\N	AVAILABLE	\N	2021-08-13 00:00:00	49
1455	\N	AVAILABLE	\N	2021-08-14 00:00:00	49
1456	\N	AVAILABLE	\N	2021-08-15 00:00:00	49
1457	\N	AVAILABLE	\N	2021-08-16 00:00:00	49
1458	\N	AVAILABLE	\N	2021-08-17 00:00:00	49
1459	\N	AVAILABLE	\N	2021-08-18 00:00:00	49
1460	\N	AVAILABLE	\N	2021-08-19 00:00:00	49
1461	\N	AVAILABLE	\N	2021-08-20 00:00:00	49
1462	\N	AVAILABLE	\N	2021-08-21 00:00:00	49
1463	\N	AVAILABLE	\N	2021-08-22 00:00:00	49
1464	\N	AVAILABLE	\N	2021-08-23 00:00:00	49
1465	\N	AVAILABLE	\N	2021-08-24 00:00:00	49
1466	\N	AVAILABLE	\N	2021-08-25 00:00:00	49
1467	\N	AVAILABLE	\N	2021-08-26 00:00:00	49
1468	\N	AVAILABLE	\N	2021-08-27 00:00:00	49
1469	\N	AVAILABLE	\N	2021-08-28 00:00:00	49
1470	\N	AVAILABLE	\N	2021-08-29 00:00:00	49
1471	\N	AVAILABLE	\N	2021-07-31 00:00:00	50
1472	\N	AVAILABLE	\N	2021-08-01 00:00:00	50
1473	\N	AVAILABLE	\N	2021-08-02 00:00:00	50
1474	\N	AVAILABLE	\N	2021-08-03 00:00:00	50
1475	\N	AVAILABLE	\N	2021-08-04 00:00:00	50
1476	\N	AVAILABLE	\N	2021-08-05 00:00:00	50
1477	\N	AVAILABLE	\N	2021-08-06 00:00:00	50
1478	\N	AVAILABLE	\N	2021-08-07 00:00:00	50
1479	\N	AVAILABLE	\N	2021-08-08 00:00:00	50
1480	\N	AVAILABLE	\N	2021-08-09 00:00:00	50
1481	\N	AVAILABLE	\N	2021-08-10 00:00:00	50
1482	\N	AVAILABLE	\N	2021-08-11 00:00:00	50
1483	\N	AVAILABLE	\N	2021-08-12 00:00:00	50
1484	\N	AVAILABLE	\N	2021-08-13 00:00:00	50
1485	\N	AVAILABLE	\N	2021-08-14 00:00:00	50
1486	\N	AVAILABLE	\N	2021-08-15 00:00:00	50
1487	\N	AVAILABLE	\N	2021-08-16 00:00:00	50
1488	\N	AVAILABLE	\N	2021-08-17 00:00:00	50
1489	\N	AVAILABLE	\N	2021-08-18 00:00:00	50
1490	\N	AVAILABLE	\N	2021-08-19 00:00:00	50
1491	\N	AVAILABLE	\N	2021-08-20 00:00:00	50
1492	\N	AVAILABLE	\N	2021-08-21 00:00:00	50
1493	\N	AVAILABLE	\N	2021-08-22 00:00:00	50
1494	\N	AVAILABLE	\N	2021-08-23 00:00:00	50
1495	\N	AVAILABLE	\N	2021-08-24 00:00:00	50
1496	\N	AVAILABLE	\N	2021-08-25 00:00:00	50
1497	\N	AVAILABLE	\N	2021-08-26 00:00:00	50
1498	\N	AVAILABLE	\N	2021-08-27 00:00:00	50
1499	\N	AVAILABLE	\N	2021-08-28 00:00:00	50
1500	\N	AVAILABLE	\N	2021-08-29 00:00:00	50
1501	\N	AVAILABLE	\N	2021-07-31 00:00:00	51
1502	\N	AVAILABLE	\N	2021-08-01 00:00:00	51
1503	\N	AVAILABLE	\N	2021-08-02 00:00:00	51
1504	\N	AVAILABLE	\N	2021-08-03 00:00:00	51
1505	\N	AVAILABLE	\N	2021-08-04 00:00:00	51
1506	\N	AVAILABLE	\N	2021-08-05 00:00:00	51
1507	\N	AVAILABLE	\N	2021-08-06 00:00:00	51
1508	\N	AVAILABLE	\N	2021-08-07 00:00:00	51
1509	\N	AVAILABLE	\N	2021-08-08 00:00:00	51
1510	\N	AVAILABLE	\N	2021-08-09 00:00:00	51
1511	\N	AVAILABLE	\N	2021-08-10 00:00:00	51
1512	\N	AVAILABLE	\N	2021-08-11 00:00:00	51
1513	\N	AVAILABLE	\N	2021-08-12 00:00:00	51
1514	\N	AVAILABLE	\N	2021-08-13 00:00:00	51
1515	\N	AVAILABLE	\N	2021-08-14 00:00:00	51
1516	\N	AVAILABLE	\N	2021-08-15 00:00:00	51
1517	\N	AVAILABLE	\N	2021-08-16 00:00:00	51
1518	\N	AVAILABLE	\N	2021-08-17 00:00:00	51
1519	\N	AVAILABLE	\N	2021-08-18 00:00:00	51
1520	\N	AVAILABLE	\N	2021-08-19 00:00:00	51
1521	\N	AVAILABLE	\N	2021-08-20 00:00:00	51
1522	\N	AVAILABLE	\N	2021-08-21 00:00:00	51
1523	\N	AVAILABLE	\N	2021-08-22 00:00:00	51
1524	\N	AVAILABLE	\N	2021-08-23 00:00:00	51
1525	\N	AVAILABLE	\N	2021-08-24 00:00:00	51
1526	\N	AVAILABLE	\N	2021-08-25 00:00:00	51
1527	\N	AVAILABLE	\N	2021-08-26 00:00:00	51
1528	\N	AVAILABLE	\N	2021-08-27 00:00:00	51
1529	\N	AVAILABLE	\N	2021-08-28 00:00:00	51
1530	\N	AVAILABLE	\N	2021-08-29 00:00:00	51
1531	\N	AVAILABLE	\N	2021-07-31 00:00:00	52
1532	\N	AVAILABLE	\N	2021-08-01 00:00:00	52
1533	\N	AVAILABLE	\N	2021-08-02 00:00:00	52
1534	\N	AVAILABLE	\N	2021-08-03 00:00:00	52
1535	\N	AVAILABLE	\N	2021-08-04 00:00:00	52
1536	\N	AVAILABLE	\N	2021-08-05 00:00:00	52
1537	\N	AVAILABLE	\N	2021-08-06 00:00:00	52
1538	\N	AVAILABLE	\N	2021-08-07 00:00:00	52
1539	\N	AVAILABLE	\N	2021-08-08 00:00:00	52
1540	\N	AVAILABLE	\N	2021-08-09 00:00:00	52
1541	\N	AVAILABLE	\N	2021-08-10 00:00:00	52
1542	\N	AVAILABLE	\N	2021-08-11 00:00:00	52
1543	\N	AVAILABLE	\N	2021-08-12 00:00:00	52
1544	\N	AVAILABLE	\N	2021-08-13 00:00:00	52
1545	\N	AVAILABLE	\N	2021-08-14 00:00:00	52
1546	\N	AVAILABLE	\N	2021-08-15 00:00:00	52
1547	\N	AVAILABLE	\N	2021-08-16 00:00:00	52
1548	\N	AVAILABLE	\N	2021-08-17 00:00:00	52
1549	\N	AVAILABLE	\N	2021-08-18 00:00:00	52
1550	\N	AVAILABLE	\N	2021-08-19 00:00:00	52
1551	\N	AVAILABLE	\N	2021-08-20 00:00:00	52
1552	\N	AVAILABLE	\N	2021-08-21 00:00:00	52
1553	\N	AVAILABLE	\N	2021-08-22 00:00:00	52
1554	\N	AVAILABLE	\N	2021-08-23 00:00:00	52
1555	\N	AVAILABLE	\N	2021-08-24 00:00:00	52
1556	\N	AVAILABLE	\N	2021-08-25 00:00:00	52
1557	\N	AVAILABLE	\N	2021-08-26 00:00:00	52
1558	\N	AVAILABLE	\N	2021-08-27 00:00:00	52
1559	\N	AVAILABLE	\N	2021-08-28 00:00:00	52
1560	\N	AVAILABLE	\N	2021-08-29 00:00:00	52
1561	\N	AVAILABLE	\N	2021-07-31 00:00:00	53
1562	\N	AVAILABLE	\N	2021-08-01 00:00:00	53
1563	\N	AVAILABLE	\N	2021-08-02 00:00:00	53
1564	\N	AVAILABLE	\N	2021-08-03 00:00:00	53
1565	\N	AVAILABLE	\N	2021-08-04 00:00:00	53
1566	\N	AVAILABLE	\N	2021-08-05 00:00:00	53
1567	\N	AVAILABLE	\N	2021-08-06 00:00:00	53
1568	\N	AVAILABLE	\N	2021-08-07 00:00:00	53
1569	\N	AVAILABLE	\N	2021-08-08 00:00:00	53
1570	\N	AVAILABLE	\N	2021-08-09 00:00:00	53
1571	\N	AVAILABLE	\N	2021-08-10 00:00:00	53
1572	\N	AVAILABLE	\N	2021-08-11 00:00:00	53
1573	\N	AVAILABLE	\N	2021-08-12 00:00:00	53
1574	\N	AVAILABLE	\N	2021-08-13 00:00:00	53
1575	\N	AVAILABLE	\N	2021-08-14 00:00:00	53
1576	\N	AVAILABLE	\N	2021-08-15 00:00:00	53
1577	\N	AVAILABLE	\N	2021-08-16 00:00:00	53
1578	\N	AVAILABLE	\N	2021-08-17 00:00:00	53
1579	\N	AVAILABLE	\N	2021-08-18 00:00:00	53
1580	\N	AVAILABLE	\N	2021-08-19 00:00:00	53
1581	\N	AVAILABLE	\N	2021-08-20 00:00:00	53
1582	\N	AVAILABLE	\N	2021-08-21 00:00:00	53
1583	\N	AVAILABLE	\N	2021-08-22 00:00:00	53
1584	\N	AVAILABLE	\N	2021-08-23 00:00:00	53
1585	\N	AVAILABLE	\N	2021-08-24 00:00:00	53
1586	\N	AVAILABLE	\N	2021-08-25 00:00:00	53
1587	\N	AVAILABLE	\N	2021-08-26 00:00:00	53
1588	\N	AVAILABLE	\N	2021-08-27 00:00:00	53
1589	\N	AVAILABLE	\N	2021-08-28 00:00:00	53
1590	\N	AVAILABLE	\N	2021-08-29 00:00:00	53
1591	\N	AVAILABLE	\N	2021-07-31 00:00:00	54
1592	\N	AVAILABLE	\N	2021-08-01 00:00:00	54
1593	\N	AVAILABLE	\N	2021-08-02 00:00:00	54
1594	\N	AVAILABLE	\N	2021-08-03 00:00:00	54
1595	\N	AVAILABLE	\N	2021-08-04 00:00:00	54
1596	\N	AVAILABLE	\N	2021-08-05 00:00:00	54
1597	\N	AVAILABLE	\N	2021-08-06 00:00:00	54
1598	\N	AVAILABLE	\N	2021-08-07 00:00:00	54
1599	\N	AVAILABLE	\N	2021-08-08 00:00:00	54
1600	\N	AVAILABLE	\N	2021-08-09 00:00:00	54
1601	\N	AVAILABLE	\N	2021-08-10 00:00:00	54
1602	\N	AVAILABLE	\N	2021-08-11 00:00:00	54
1603	\N	AVAILABLE	\N	2021-08-12 00:00:00	54
1604	\N	AVAILABLE	\N	2021-08-13 00:00:00	54
1605	\N	AVAILABLE	\N	2021-08-14 00:00:00	54
1606	\N	AVAILABLE	\N	2021-08-15 00:00:00	54
1607	\N	AVAILABLE	\N	2021-08-16 00:00:00	54
1608	\N	AVAILABLE	\N	2021-08-17 00:00:00	54
1609	\N	AVAILABLE	\N	2021-08-18 00:00:00	54
1610	\N	AVAILABLE	\N	2021-08-19 00:00:00	54
1611	\N	AVAILABLE	\N	2021-08-20 00:00:00	54
1612	\N	AVAILABLE	\N	2021-08-21 00:00:00	54
1613	\N	AVAILABLE	\N	2021-08-22 00:00:00	54
1614	\N	AVAILABLE	\N	2021-08-23 00:00:00	54
1615	\N	AVAILABLE	\N	2021-08-24 00:00:00	54
1616	\N	AVAILABLE	\N	2021-08-25 00:00:00	54
1617	\N	AVAILABLE	\N	2021-08-26 00:00:00	54
1618	\N	AVAILABLE	\N	2021-08-27 00:00:00	54
1619	\N	AVAILABLE	\N	2021-08-28 00:00:00	54
1620	\N	AVAILABLE	\N	2021-08-29 00:00:00	54
1621	\N	AVAILABLE	\N	2021-07-31 00:00:00	55
1622	\N	AVAILABLE	\N	2021-08-01 00:00:00	55
1623	\N	AVAILABLE	\N	2021-08-02 00:00:00	55
1624	\N	AVAILABLE	\N	2021-08-03 00:00:00	55
1625	\N	AVAILABLE	\N	2021-08-04 00:00:00	55
1626	\N	AVAILABLE	\N	2021-08-05 00:00:00	55
1627	\N	AVAILABLE	\N	2021-08-06 00:00:00	55
1628	\N	AVAILABLE	\N	2021-08-07 00:00:00	55
1629	\N	AVAILABLE	\N	2021-08-08 00:00:00	55
1630	\N	AVAILABLE	\N	2021-08-09 00:00:00	55
1631	\N	AVAILABLE	\N	2021-08-10 00:00:00	55
1632	\N	AVAILABLE	\N	2021-08-11 00:00:00	55
1633	\N	AVAILABLE	\N	2021-08-12 00:00:00	55
1634	\N	AVAILABLE	\N	2021-08-13 00:00:00	55
1635	\N	AVAILABLE	\N	2021-08-14 00:00:00	55
1636	\N	AVAILABLE	\N	2021-08-15 00:00:00	55
1637	\N	AVAILABLE	\N	2021-08-16 00:00:00	55
1638	\N	AVAILABLE	\N	2021-08-17 00:00:00	55
1639	\N	AVAILABLE	\N	2021-08-18 00:00:00	55
1640	\N	AVAILABLE	\N	2021-08-19 00:00:00	55
1641	\N	AVAILABLE	\N	2021-08-20 00:00:00	55
1642	\N	AVAILABLE	\N	2021-08-21 00:00:00	55
1643	\N	AVAILABLE	\N	2021-08-22 00:00:00	55
1644	\N	AVAILABLE	\N	2021-08-23 00:00:00	55
1645	\N	AVAILABLE	\N	2021-08-24 00:00:00	55
1646	\N	AVAILABLE	\N	2021-08-25 00:00:00	55
1647	\N	AVAILABLE	\N	2021-08-26 00:00:00	55
1648	\N	AVAILABLE	\N	2021-08-27 00:00:00	55
1649	\N	AVAILABLE	\N	2021-08-28 00:00:00	55
1650	\N	AVAILABLE	\N	2021-08-29 00:00:00	55
1651	\N	AVAILABLE	\N	2021-07-31 00:00:00	56
1652	\N	AVAILABLE	\N	2021-08-01 00:00:00	56
1653	\N	AVAILABLE	\N	2021-08-02 00:00:00	56
1654	\N	AVAILABLE	\N	2021-08-03 00:00:00	56
1655	\N	AVAILABLE	\N	2021-08-04 00:00:00	56
1656	\N	AVAILABLE	\N	2021-08-05 00:00:00	56
1657	\N	AVAILABLE	\N	2021-08-06 00:00:00	56
1658	\N	AVAILABLE	\N	2021-08-07 00:00:00	56
1659	\N	AVAILABLE	\N	2021-08-08 00:00:00	56
1660	\N	AVAILABLE	\N	2021-08-09 00:00:00	56
1661	\N	AVAILABLE	\N	2021-08-10 00:00:00	56
1662	\N	AVAILABLE	\N	2021-08-11 00:00:00	56
1663	\N	AVAILABLE	\N	2021-08-12 00:00:00	56
1664	\N	AVAILABLE	\N	2021-08-13 00:00:00	56
1665	\N	AVAILABLE	\N	2021-08-14 00:00:00	56
1666	\N	AVAILABLE	\N	2021-08-15 00:00:00	56
1667	\N	AVAILABLE	\N	2021-08-16 00:00:00	56
1668	\N	AVAILABLE	\N	2021-08-17 00:00:00	56
1669	\N	AVAILABLE	\N	2021-08-18 00:00:00	56
1670	\N	AVAILABLE	\N	2021-08-19 00:00:00	56
1671	\N	AVAILABLE	\N	2021-08-20 00:00:00	56
1672	\N	AVAILABLE	\N	2021-08-21 00:00:00	56
1673	\N	AVAILABLE	\N	2021-08-22 00:00:00	56
1674	\N	AVAILABLE	\N	2021-08-23 00:00:00	56
1675	\N	AVAILABLE	\N	2021-08-24 00:00:00	56
1676	\N	AVAILABLE	\N	2021-08-25 00:00:00	56
1677	\N	AVAILABLE	\N	2021-08-26 00:00:00	56
1678	\N	AVAILABLE	\N	2021-08-27 00:00:00	56
1679	\N	AVAILABLE	\N	2021-08-28 00:00:00	56
1680	\N	AVAILABLE	\N	2021-08-29 00:00:00	56
1681	\N	AVAILABLE	\N	2021-07-31 00:00:00	57
1682	\N	AVAILABLE	\N	2021-08-01 00:00:00	57
1683	\N	AVAILABLE	\N	2021-08-02 00:00:00	57
1684	\N	AVAILABLE	\N	2021-08-03 00:00:00	57
1685	\N	AVAILABLE	\N	2021-08-04 00:00:00	57
1686	\N	AVAILABLE	\N	2021-08-05 00:00:00	57
1687	\N	AVAILABLE	\N	2021-08-06 00:00:00	57
1688	\N	AVAILABLE	\N	2021-08-07 00:00:00	57
1689	\N	AVAILABLE	\N	2021-08-08 00:00:00	57
1690	\N	AVAILABLE	\N	2021-08-09 00:00:00	57
1691	\N	AVAILABLE	\N	2021-08-10 00:00:00	57
1692	\N	AVAILABLE	\N	2021-08-11 00:00:00	57
1693	\N	AVAILABLE	\N	2021-08-12 00:00:00	57
1694	\N	AVAILABLE	\N	2021-08-13 00:00:00	57
1695	\N	AVAILABLE	\N	2021-08-14 00:00:00	57
1696	\N	AVAILABLE	\N	2021-08-15 00:00:00	57
1697	\N	AVAILABLE	\N	2021-08-16 00:00:00	57
1698	\N	AVAILABLE	\N	2021-08-17 00:00:00	57
1699	\N	AVAILABLE	\N	2021-08-18 00:00:00	57
1700	\N	AVAILABLE	\N	2021-08-19 00:00:00	57
1701	\N	AVAILABLE	\N	2021-08-20 00:00:00	57
1702	\N	AVAILABLE	\N	2021-08-21 00:00:00	57
1703	\N	AVAILABLE	\N	2021-08-22 00:00:00	57
1704	\N	AVAILABLE	\N	2021-08-23 00:00:00	57
1705	\N	AVAILABLE	\N	2021-08-24 00:00:00	57
1706	\N	AVAILABLE	\N	2021-08-25 00:00:00	57
1707	\N	AVAILABLE	\N	2021-08-26 00:00:00	57
1708	\N	AVAILABLE	\N	2021-08-27 00:00:00	57
1709	\N	AVAILABLE	\N	2021-08-28 00:00:00	57
1710	\N	AVAILABLE	\N	2021-08-29 00:00:00	57
1711	\N	AVAILABLE	\N	2021-07-31 00:00:00	58
1712	\N	AVAILABLE	\N	2021-08-01 00:00:00	58
1713	\N	AVAILABLE	\N	2021-08-02 00:00:00	58
1714	\N	AVAILABLE	\N	2021-08-03 00:00:00	58
1715	\N	AVAILABLE	\N	2021-08-04 00:00:00	58
1716	\N	AVAILABLE	\N	2021-08-05 00:00:00	58
1717	\N	AVAILABLE	\N	2021-08-06 00:00:00	58
1718	\N	AVAILABLE	\N	2021-08-07 00:00:00	58
1719	\N	AVAILABLE	\N	2021-08-08 00:00:00	58
1720	\N	AVAILABLE	\N	2021-08-09 00:00:00	58
1721	\N	AVAILABLE	\N	2021-08-10 00:00:00	58
1722	\N	AVAILABLE	\N	2021-08-11 00:00:00	58
1723	\N	AVAILABLE	\N	2021-08-12 00:00:00	58
1724	\N	AVAILABLE	\N	2021-08-13 00:00:00	58
1725	\N	AVAILABLE	\N	2021-08-14 00:00:00	58
1726	\N	AVAILABLE	\N	2021-08-15 00:00:00	58
1727	\N	AVAILABLE	\N	2021-08-16 00:00:00	58
1728	\N	AVAILABLE	\N	2021-08-17 00:00:00	58
1729	\N	AVAILABLE	\N	2021-08-18 00:00:00	58
1730	\N	AVAILABLE	\N	2021-08-19 00:00:00	58
1731	\N	AVAILABLE	\N	2021-08-20 00:00:00	58
1732	\N	AVAILABLE	\N	2021-08-21 00:00:00	58
1733	\N	AVAILABLE	\N	2021-08-22 00:00:00	58
1734	\N	AVAILABLE	\N	2021-08-23 00:00:00	58
1735	\N	AVAILABLE	\N	2021-08-24 00:00:00	58
1736	\N	AVAILABLE	\N	2021-08-25 00:00:00	58
1737	\N	AVAILABLE	\N	2021-08-26 00:00:00	58
1738	\N	AVAILABLE	\N	2021-08-27 00:00:00	58
1739	\N	AVAILABLE	\N	2021-08-28 00:00:00	58
1740	\N	AVAILABLE	\N	2021-08-29 00:00:00	58
1741	\N	AVAILABLE	\N	2021-07-31 00:00:00	59
1742	\N	AVAILABLE	\N	2021-08-01 00:00:00	59
1743	\N	AVAILABLE	\N	2021-08-02 00:00:00	59
1744	\N	AVAILABLE	\N	2021-08-03 00:00:00	59
1745	\N	AVAILABLE	\N	2021-08-04 00:00:00	59
1746	\N	AVAILABLE	\N	2021-08-05 00:00:00	59
1747	\N	AVAILABLE	\N	2021-08-06 00:00:00	59
1748	\N	AVAILABLE	\N	2021-08-07 00:00:00	59
1749	\N	AVAILABLE	\N	2021-08-08 00:00:00	59
1750	\N	AVAILABLE	\N	2021-08-09 00:00:00	59
1751	\N	AVAILABLE	\N	2021-08-10 00:00:00	59
1752	\N	AVAILABLE	\N	2021-08-11 00:00:00	59
1753	\N	AVAILABLE	\N	2021-08-12 00:00:00	59
1754	\N	AVAILABLE	\N	2021-08-13 00:00:00	59
1755	\N	AVAILABLE	\N	2021-08-14 00:00:00	59
1756	\N	AVAILABLE	\N	2021-08-15 00:00:00	59
1757	\N	AVAILABLE	\N	2021-08-16 00:00:00	59
1758	\N	AVAILABLE	\N	2021-08-17 00:00:00	59
1759	\N	AVAILABLE	\N	2021-08-18 00:00:00	59
1760	\N	AVAILABLE	\N	2021-08-19 00:00:00	59
1761	\N	AVAILABLE	\N	2021-08-20 00:00:00	59
1762	\N	AVAILABLE	\N	2021-08-21 00:00:00	59
1763	\N	AVAILABLE	\N	2021-08-22 00:00:00	59
1764	\N	AVAILABLE	\N	2021-08-23 00:00:00	59
1765	\N	AVAILABLE	\N	2021-08-24 00:00:00	59
1766	\N	AVAILABLE	\N	2021-08-25 00:00:00	59
1767	\N	AVAILABLE	\N	2021-08-26 00:00:00	59
1768	\N	AVAILABLE	\N	2021-08-27 00:00:00	59
1769	\N	AVAILABLE	\N	2021-08-28 00:00:00	59
1770	\N	AVAILABLE	\N	2021-08-29 00:00:00	59
1771	\N	AVAILABLE	\N	2021-07-31 00:00:00	60
1772	\N	AVAILABLE	\N	2021-08-01 00:00:00	60
1773	\N	AVAILABLE	\N	2021-08-02 00:00:00	60
1774	\N	AVAILABLE	\N	2021-08-03 00:00:00	60
1775	\N	AVAILABLE	\N	2021-08-04 00:00:00	60
1776	\N	AVAILABLE	\N	2021-08-05 00:00:00	60
1777	\N	AVAILABLE	\N	2021-08-06 00:00:00	60
1778	\N	AVAILABLE	\N	2021-08-07 00:00:00	60
1779	\N	AVAILABLE	\N	2021-08-08 00:00:00	60
1780	\N	AVAILABLE	\N	2021-08-09 00:00:00	60
1781	\N	AVAILABLE	\N	2021-08-10 00:00:00	60
1782	\N	AVAILABLE	\N	2021-08-11 00:00:00	60
1783	\N	AVAILABLE	\N	2021-08-12 00:00:00	60
1784	\N	AVAILABLE	\N	2021-08-13 00:00:00	60
1785	\N	AVAILABLE	\N	2021-08-14 00:00:00	60
1786	\N	AVAILABLE	\N	2021-08-15 00:00:00	60
1787	\N	AVAILABLE	\N	2021-08-16 00:00:00	60
1788	\N	AVAILABLE	\N	2021-08-17 00:00:00	60
1789	\N	AVAILABLE	\N	2021-08-18 00:00:00	60
1790	\N	AVAILABLE	\N	2021-08-19 00:00:00	60
1791	\N	AVAILABLE	\N	2021-08-20 00:00:00	60
1792	\N	AVAILABLE	\N	2021-08-21 00:00:00	60
1793	\N	AVAILABLE	\N	2021-08-22 00:00:00	60
1794	\N	AVAILABLE	\N	2021-08-23 00:00:00	60
1795	\N	AVAILABLE	\N	2021-08-24 00:00:00	60
1796	\N	AVAILABLE	\N	2021-08-25 00:00:00	60
1797	\N	AVAILABLE	\N	2021-08-26 00:00:00	60
1798	\N	AVAILABLE	\N	2021-08-27 00:00:00	60
1799	\N	AVAILABLE	\N	2021-08-28 00:00:00	60
1800	\N	AVAILABLE	\N	2021-08-29 00:00:00	60
1801	\N	AVAILABLE	\N	2021-08-01 00:00:00	61
1802	\N	AVAILABLE	\N	2021-08-02 00:00:00	61
1803	\N	AVAILABLE	\N	2021-08-03 00:00:00	61
1804	\N	AVAILABLE	\N	2021-08-04 00:00:00	61
1805	\N	AVAILABLE	\N	2021-08-05 00:00:00	61
1806	\N	AVAILABLE	\N	2021-08-06 00:00:00	61
1807	\N	AVAILABLE	\N	2021-08-07 00:00:00	61
1808	\N	AVAILABLE	\N	2021-08-08 00:00:00	61
1809	\N	AVAILABLE	\N	2021-08-09 00:00:00	61
1810	\N	AVAILABLE	\N	2021-08-10 00:00:00	61
1811	\N	AVAILABLE	\N	2021-08-11 00:00:00	61
1812	\N	AVAILABLE	\N	2021-08-12 00:00:00	61
1813	\N	AVAILABLE	\N	2021-08-13 00:00:00	61
1814	\N	AVAILABLE	\N	2021-08-14 00:00:00	61
1815	\N	AVAILABLE	\N	2021-08-15 00:00:00	61
1816	\N	AVAILABLE	\N	2021-08-16 00:00:00	61
1817	\N	AVAILABLE	\N	2021-08-17 00:00:00	61
1818	\N	AVAILABLE	\N	2021-08-18 00:00:00	61
1819	\N	AVAILABLE	\N	2021-08-19 00:00:00	61
1820	\N	AVAILABLE	\N	2021-08-20 00:00:00	61
1821	\N	AVAILABLE	\N	2021-08-21 00:00:00	61
1822	\N	AVAILABLE	\N	2021-08-22 00:00:00	61
1823	\N	AVAILABLE	\N	2021-08-23 00:00:00	61
1824	\N	AVAILABLE	\N	2021-08-24 00:00:00	61
1825	\N	AVAILABLE	\N	2021-08-25 00:00:00	61
1826	\N	AVAILABLE	\N	2021-08-26 00:00:00	61
1827	\N	AVAILABLE	\N	2021-08-27 00:00:00	61
1828	\N	AVAILABLE	\N	2021-08-28 00:00:00	61
1829	\N	AVAILABLE	\N	2021-08-29 00:00:00	61
1830	\N	AVAILABLE	\N	2021-08-30 00:00:00	61
1831	\N	AVAILABLE	\N	2021-08-01 00:00:00	62
1832	\N	AVAILABLE	\N	2021-08-02 00:00:00	62
1833	\N	AVAILABLE	\N	2021-08-03 00:00:00	62
1834	\N	AVAILABLE	\N	2021-08-04 00:00:00	62
1835	\N	AVAILABLE	\N	2021-08-05 00:00:00	62
1836	\N	AVAILABLE	\N	2021-08-06 00:00:00	62
1837	\N	AVAILABLE	\N	2021-08-07 00:00:00	62
1838	\N	AVAILABLE	\N	2021-08-08 00:00:00	62
1839	\N	AVAILABLE	\N	2021-08-09 00:00:00	62
1840	\N	AVAILABLE	\N	2021-08-10 00:00:00	62
1841	\N	AVAILABLE	\N	2021-08-11 00:00:00	62
1842	\N	AVAILABLE	\N	2021-08-12 00:00:00	62
1843	\N	AVAILABLE	\N	2021-08-13 00:00:00	62
1844	\N	AVAILABLE	\N	2021-08-14 00:00:00	62
1845	\N	AVAILABLE	\N	2021-08-15 00:00:00	62
1846	\N	AVAILABLE	\N	2021-08-16 00:00:00	62
1847	\N	AVAILABLE	\N	2021-08-17 00:00:00	62
1848	\N	AVAILABLE	\N	2021-08-18 00:00:00	62
1849	\N	AVAILABLE	\N	2021-08-19 00:00:00	62
1850	\N	AVAILABLE	\N	2021-08-20 00:00:00	62
1851	\N	AVAILABLE	\N	2021-08-21 00:00:00	62
1852	\N	AVAILABLE	\N	2021-08-22 00:00:00	62
1853	\N	AVAILABLE	\N	2021-08-23 00:00:00	62
1854	\N	AVAILABLE	\N	2021-08-24 00:00:00	62
1855	\N	AVAILABLE	\N	2021-08-25 00:00:00	62
1856	\N	AVAILABLE	\N	2021-08-26 00:00:00	62
1857	\N	AVAILABLE	\N	2021-08-27 00:00:00	62
1858	\N	AVAILABLE	\N	2021-08-28 00:00:00	62
1859	\N	AVAILABLE	\N	2021-08-29 00:00:00	62
1860	\N	AVAILABLE	\N	2021-08-30 00:00:00	62
1861	\N	AVAILABLE	\N	2021-08-01 00:00:00	63
1862	\N	AVAILABLE	\N	2021-08-02 00:00:00	63
1863	\N	AVAILABLE	\N	2021-08-03 00:00:00	63
1864	\N	AVAILABLE	\N	2021-08-04 00:00:00	63
1865	\N	AVAILABLE	\N	2021-08-05 00:00:00	63
1866	\N	AVAILABLE	\N	2021-08-06 00:00:00	63
1867	\N	AVAILABLE	\N	2021-08-07 00:00:00	63
1868	\N	AVAILABLE	\N	2021-08-08 00:00:00	63
1869	\N	AVAILABLE	\N	2021-08-09 00:00:00	63
1870	\N	AVAILABLE	\N	2021-08-10 00:00:00	63
1871	\N	AVAILABLE	\N	2021-08-11 00:00:00	63
1872	\N	AVAILABLE	\N	2021-08-12 00:00:00	63
1873	\N	AVAILABLE	\N	2021-08-13 00:00:00	63
1874	\N	AVAILABLE	\N	2021-08-14 00:00:00	63
1875	\N	AVAILABLE	\N	2021-08-15 00:00:00	63
1876	\N	AVAILABLE	\N	2021-08-16 00:00:00	63
1877	\N	AVAILABLE	\N	2021-08-17 00:00:00	63
1878	\N	AVAILABLE	\N	2021-08-18 00:00:00	63
1879	\N	AVAILABLE	\N	2021-08-19 00:00:00	63
1880	\N	AVAILABLE	\N	2021-08-20 00:00:00	63
1881	\N	AVAILABLE	\N	2021-08-21 00:00:00	63
1882	\N	AVAILABLE	\N	2021-08-22 00:00:00	63
1883	\N	AVAILABLE	\N	2021-08-23 00:00:00	63
1884	\N	AVAILABLE	\N	2021-08-24 00:00:00	63
1885	\N	AVAILABLE	\N	2021-08-25 00:00:00	63
1886	\N	AVAILABLE	\N	2021-08-26 00:00:00	63
1887	\N	AVAILABLE	\N	2021-08-27 00:00:00	63
1888	\N	AVAILABLE	\N	2021-08-28 00:00:00	63
1889	\N	AVAILABLE	\N	2021-08-29 00:00:00	63
1890	\N	AVAILABLE	\N	2021-08-30 00:00:00	63
1891	\N	AVAILABLE	\N	2021-08-01 00:00:00	64
1892	\N	AVAILABLE	\N	2021-08-02 00:00:00	64
1893	\N	AVAILABLE	\N	2021-08-03 00:00:00	64
1894	\N	AVAILABLE	\N	2021-08-04 00:00:00	64
1895	\N	AVAILABLE	\N	2021-08-05 00:00:00	64
1896	\N	AVAILABLE	\N	2021-08-06 00:00:00	64
1897	\N	AVAILABLE	\N	2021-08-07 00:00:00	64
1898	\N	AVAILABLE	\N	2021-08-08 00:00:00	64
1899	\N	AVAILABLE	\N	2021-08-09 00:00:00	64
1900	\N	AVAILABLE	\N	2021-08-10 00:00:00	64
1901	\N	AVAILABLE	\N	2021-08-11 00:00:00	64
1902	\N	AVAILABLE	\N	2021-08-12 00:00:00	64
1903	\N	AVAILABLE	\N	2021-08-13 00:00:00	64
1904	\N	AVAILABLE	\N	2021-08-14 00:00:00	64
1905	\N	AVAILABLE	\N	2021-08-15 00:00:00	64
1906	\N	AVAILABLE	\N	2021-08-16 00:00:00	64
1907	\N	AVAILABLE	\N	2021-08-17 00:00:00	64
1908	\N	AVAILABLE	\N	2021-08-18 00:00:00	64
1909	\N	AVAILABLE	\N	2021-08-19 00:00:00	64
1910	\N	AVAILABLE	\N	2021-08-20 00:00:00	64
1911	\N	AVAILABLE	\N	2021-08-21 00:00:00	64
1912	\N	AVAILABLE	\N	2021-08-22 00:00:00	64
1913	\N	AVAILABLE	\N	2021-08-23 00:00:00	64
1914	\N	AVAILABLE	\N	2021-08-24 00:00:00	64
1915	\N	AVAILABLE	\N	2021-08-25 00:00:00	64
1916	\N	AVAILABLE	\N	2021-08-26 00:00:00	64
1917	\N	AVAILABLE	\N	2021-08-27 00:00:00	64
1918	\N	AVAILABLE	\N	2021-08-28 00:00:00	64
1919	\N	AVAILABLE	\N	2021-08-29 00:00:00	64
1920	\N	AVAILABLE	\N	2021-08-30 00:00:00	64
1921	\N	AVAILABLE	\N	2021-08-01 00:00:00	65
1922	\N	AVAILABLE	\N	2021-08-02 00:00:00	65
1923	\N	AVAILABLE	\N	2021-08-03 00:00:00	65
1924	\N	AVAILABLE	\N	2021-08-04 00:00:00	65
1925	\N	AVAILABLE	\N	2021-08-05 00:00:00	65
1926	\N	AVAILABLE	\N	2021-08-06 00:00:00	65
1927	\N	AVAILABLE	\N	2021-08-07 00:00:00	65
1928	\N	AVAILABLE	\N	2021-08-08 00:00:00	65
1929	\N	AVAILABLE	\N	2021-08-09 00:00:00	65
1930	\N	AVAILABLE	\N	2021-08-10 00:00:00	65
1931	\N	AVAILABLE	\N	2021-08-11 00:00:00	65
1932	\N	AVAILABLE	\N	2021-08-12 00:00:00	65
1933	\N	AVAILABLE	\N	2021-08-13 00:00:00	65
1934	\N	AVAILABLE	\N	2021-08-14 00:00:00	65
1935	\N	AVAILABLE	\N	2021-08-15 00:00:00	65
1936	\N	AVAILABLE	\N	2021-08-16 00:00:00	65
1937	\N	AVAILABLE	\N	2021-08-17 00:00:00	65
1938	\N	AVAILABLE	\N	2021-08-18 00:00:00	65
1939	\N	AVAILABLE	\N	2021-08-19 00:00:00	65
1940	\N	AVAILABLE	\N	2021-08-20 00:00:00	65
1941	\N	AVAILABLE	\N	2021-08-21 00:00:00	65
1942	\N	AVAILABLE	\N	2021-08-22 00:00:00	65
1943	\N	AVAILABLE	\N	2021-08-23 00:00:00	65
1944	\N	AVAILABLE	\N	2021-08-24 00:00:00	65
1945	\N	AVAILABLE	\N	2021-08-25 00:00:00	65
1946	\N	AVAILABLE	\N	2021-08-26 00:00:00	65
1947	\N	AVAILABLE	\N	2021-08-27 00:00:00	65
1948	\N	AVAILABLE	\N	2021-08-28 00:00:00	65
1949	\N	AVAILABLE	\N	2021-08-29 00:00:00	65
1950	\N	AVAILABLE	\N	2021-08-30 00:00:00	65
1951	\N	AVAILABLE	\N	2021-08-01 00:00:00	66
1952	\N	AVAILABLE	\N	2021-08-02 00:00:00	66
1953	\N	AVAILABLE	\N	2021-08-03 00:00:00	66
1954	\N	AVAILABLE	\N	2021-08-04 00:00:00	66
1955	\N	AVAILABLE	\N	2021-08-05 00:00:00	66
1956	\N	AVAILABLE	\N	2021-08-06 00:00:00	66
1957	\N	AVAILABLE	\N	2021-08-07 00:00:00	66
1958	\N	AVAILABLE	\N	2021-08-08 00:00:00	66
1959	\N	AVAILABLE	\N	2021-08-09 00:00:00	66
1960	\N	AVAILABLE	\N	2021-08-10 00:00:00	66
1961	\N	AVAILABLE	\N	2021-08-11 00:00:00	66
1962	\N	AVAILABLE	\N	2021-08-12 00:00:00	66
1963	\N	AVAILABLE	\N	2021-08-13 00:00:00	66
1964	\N	AVAILABLE	\N	2021-08-14 00:00:00	66
1965	\N	AVAILABLE	\N	2021-08-15 00:00:00	66
1966	\N	AVAILABLE	\N	2021-08-16 00:00:00	66
1967	\N	AVAILABLE	\N	2021-08-17 00:00:00	66
1968	\N	AVAILABLE	\N	2021-08-18 00:00:00	66
1969	\N	AVAILABLE	\N	2021-08-19 00:00:00	66
1970	\N	AVAILABLE	\N	2021-08-20 00:00:00	66
1971	\N	AVAILABLE	\N	2021-08-21 00:00:00	66
1972	\N	AVAILABLE	\N	2021-08-22 00:00:00	66
1973	\N	AVAILABLE	\N	2021-08-23 00:00:00	66
1974	\N	AVAILABLE	\N	2021-08-24 00:00:00	66
1975	\N	AVAILABLE	\N	2021-08-25 00:00:00	66
1976	\N	AVAILABLE	\N	2021-08-26 00:00:00	66
1977	\N	AVAILABLE	\N	2021-08-27 00:00:00	66
1978	\N	AVAILABLE	\N	2021-08-28 00:00:00	66
1979	\N	AVAILABLE	\N	2021-08-29 00:00:00	66
1980	\N	AVAILABLE	\N	2021-08-30 00:00:00	66
1981	\N	AVAILABLE	\N	2021-08-01 00:00:00	67
1982	\N	AVAILABLE	\N	2021-08-02 00:00:00	67
1983	\N	AVAILABLE	\N	2021-08-03 00:00:00	67
1984	\N	AVAILABLE	\N	2021-08-04 00:00:00	67
1985	\N	AVAILABLE	\N	2021-08-05 00:00:00	67
1986	\N	AVAILABLE	\N	2021-08-06 00:00:00	67
1987	\N	AVAILABLE	\N	2021-08-07 00:00:00	67
1988	\N	AVAILABLE	\N	2021-08-08 00:00:00	67
1989	\N	AVAILABLE	\N	2021-08-09 00:00:00	67
1990	\N	AVAILABLE	\N	2021-08-10 00:00:00	67
1991	\N	AVAILABLE	\N	2021-08-11 00:00:00	67
1992	\N	AVAILABLE	\N	2021-08-12 00:00:00	67
1993	\N	AVAILABLE	\N	2021-08-13 00:00:00	67
1994	\N	AVAILABLE	\N	2021-08-14 00:00:00	67
1995	\N	AVAILABLE	\N	2021-08-15 00:00:00	67
1996	\N	AVAILABLE	\N	2021-08-16 00:00:00	67
1997	\N	AVAILABLE	\N	2021-08-17 00:00:00	67
1998	\N	AVAILABLE	\N	2021-08-18 00:00:00	67
1999	\N	AVAILABLE	\N	2021-08-19 00:00:00	67
2000	\N	AVAILABLE	\N	2021-08-20 00:00:00	67
2001	\N	AVAILABLE	\N	2021-08-21 00:00:00	67
2002	\N	AVAILABLE	\N	2021-08-22 00:00:00	67
2003	\N	AVAILABLE	\N	2021-08-23 00:00:00	67
2004	\N	AVAILABLE	\N	2021-08-24 00:00:00	67
2005	\N	AVAILABLE	\N	2021-08-25 00:00:00	67
2006	\N	AVAILABLE	\N	2021-08-26 00:00:00	67
2007	\N	AVAILABLE	\N	2021-08-27 00:00:00	67
2008	\N	AVAILABLE	\N	2021-08-28 00:00:00	67
2009	\N	AVAILABLE	\N	2021-08-29 00:00:00	67
2010	\N	AVAILABLE	\N	2021-08-30 00:00:00	67
2011	\N	AVAILABLE	\N	2021-08-01 00:00:00	68
2012	\N	AVAILABLE	\N	2021-08-02 00:00:00	68
2013	\N	AVAILABLE	\N	2021-08-03 00:00:00	68
2014	\N	AVAILABLE	\N	2021-08-04 00:00:00	68
2015	\N	AVAILABLE	\N	2021-08-05 00:00:00	68
2016	\N	AVAILABLE	\N	2021-08-06 00:00:00	68
2017	\N	AVAILABLE	\N	2021-08-07 00:00:00	68
2018	\N	AVAILABLE	\N	2021-08-08 00:00:00	68
2019	\N	AVAILABLE	\N	2021-08-09 00:00:00	68
2020	\N	AVAILABLE	\N	2021-08-10 00:00:00	68
2021	\N	AVAILABLE	\N	2021-08-11 00:00:00	68
2022	\N	AVAILABLE	\N	2021-08-12 00:00:00	68
2023	\N	AVAILABLE	\N	2021-08-13 00:00:00	68
2024	\N	AVAILABLE	\N	2021-08-14 00:00:00	68
2025	\N	AVAILABLE	\N	2021-08-15 00:00:00	68
2026	\N	AVAILABLE	\N	2021-08-16 00:00:00	68
2027	\N	AVAILABLE	\N	2021-08-17 00:00:00	68
2028	\N	AVAILABLE	\N	2021-08-18 00:00:00	68
2029	\N	AVAILABLE	\N	2021-08-19 00:00:00	68
2030	\N	AVAILABLE	\N	2021-08-20 00:00:00	68
2031	\N	AVAILABLE	\N	2021-08-21 00:00:00	68
2032	\N	AVAILABLE	\N	2021-08-22 00:00:00	68
2033	\N	AVAILABLE	\N	2021-08-23 00:00:00	68
2034	\N	AVAILABLE	\N	2021-08-24 00:00:00	68
2035	\N	AVAILABLE	\N	2021-08-25 00:00:00	68
2036	\N	AVAILABLE	\N	2021-08-26 00:00:00	68
2037	\N	AVAILABLE	\N	2021-08-27 00:00:00	68
2038	\N	AVAILABLE	\N	2021-08-28 00:00:00	68
2039	\N	AVAILABLE	\N	2021-08-29 00:00:00	68
2040	\N	AVAILABLE	\N	2021-08-30 00:00:00	68
2041	\N	AVAILABLE	\N	2021-08-01 00:00:00	69
2042	\N	AVAILABLE	\N	2021-08-02 00:00:00	69
2043	\N	AVAILABLE	\N	2021-08-03 00:00:00	69
2044	\N	AVAILABLE	\N	2021-08-04 00:00:00	69
2045	\N	AVAILABLE	\N	2021-08-05 00:00:00	69
2046	\N	AVAILABLE	\N	2021-08-06 00:00:00	69
2047	\N	AVAILABLE	\N	2021-08-07 00:00:00	69
2048	\N	AVAILABLE	\N	2021-08-08 00:00:00	69
2049	\N	AVAILABLE	\N	2021-08-09 00:00:00	69
2050	\N	AVAILABLE	\N	2021-08-10 00:00:00	69
2051	\N	AVAILABLE	\N	2021-08-11 00:00:00	69
2052	\N	AVAILABLE	\N	2021-08-12 00:00:00	69
2053	\N	AVAILABLE	\N	2021-08-13 00:00:00	69
2054	\N	AVAILABLE	\N	2021-08-14 00:00:00	69
2055	\N	AVAILABLE	\N	2021-08-15 00:00:00	69
2056	\N	AVAILABLE	\N	2021-08-16 00:00:00	69
2057	\N	AVAILABLE	\N	2021-08-17 00:00:00	69
2058	\N	AVAILABLE	\N	2021-08-18 00:00:00	69
2059	\N	AVAILABLE	\N	2021-08-19 00:00:00	69
2060	\N	AVAILABLE	\N	2021-08-20 00:00:00	69
2061	\N	AVAILABLE	\N	2021-08-21 00:00:00	69
2062	\N	AVAILABLE	\N	2021-08-22 00:00:00	69
2063	\N	AVAILABLE	\N	2021-08-23 00:00:00	69
2064	\N	AVAILABLE	\N	2021-08-24 00:00:00	69
2065	\N	AVAILABLE	\N	2021-08-25 00:00:00	69
2066	\N	AVAILABLE	\N	2021-08-26 00:00:00	69
2067	\N	AVAILABLE	\N	2021-08-27 00:00:00	69
2068	\N	AVAILABLE	\N	2021-08-28 00:00:00	69
2069	\N	AVAILABLE	\N	2021-08-29 00:00:00	69
2070	\N	AVAILABLE	\N	2021-08-30 00:00:00	69
2071	\N	AVAILABLE	\N	2021-08-01 00:00:00	70
2072	\N	AVAILABLE	\N	2021-08-02 00:00:00	70
2073	\N	AVAILABLE	\N	2021-08-03 00:00:00	70
2074	\N	AVAILABLE	\N	2021-08-04 00:00:00	70
2075	\N	AVAILABLE	\N	2021-08-05 00:00:00	70
2076	\N	AVAILABLE	\N	2021-08-06 00:00:00	70
2077	\N	AVAILABLE	\N	2021-08-07 00:00:00	70
2078	\N	AVAILABLE	\N	2021-08-08 00:00:00	70
2079	\N	AVAILABLE	\N	2021-08-09 00:00:00	70
2080	\N	AVAILABLE	\N	2021-08-10 00:00:00	70
2081	\N	AVAILABLE	\N	2021-08-11 00:00:00	70
2082	\N	AVAILABLE	\N	2021-08-12 00:00:00	70
2083	\N	AVAILABLE	\N	2021-08-13 00:00:00	70
2084	\N	AVAILABLE	\N	2021-08-14 00:00:00	70
2085	\N	AVAILABLE	\N	2021-08-15 00:00:00	70
2086	\N	AVAILABLE	\N	2021-08-16 00:00:00	70
2087	\N	AVAILABLE	\N	2021-08-17 00:00:00	70
2088	\N	AVAILABLE	\N	2021-08-18 00:00:00	70
2089	\N	AVAILABLE	\N	2021-08-19 00:00:00	70
2090	\N	AVAILABLE	\N	2021-08-20 00:00:00	70
2091	\N	AVAILABLE	\N	2021-08-21 00:00:00	70
2092	\N	AVAILABLE	\N	2021-08-22 00:00:00	70
2093	\N	AVAILABLE	\N	2021-08-23 00:00:00	70
2094	\N	AVAILABLE	\N	2021-08-24 00:00:00	70
2095	\N	AVAILABLE	\N	2021-08-25 00:00:00	70
2096	\N	AVAILABLE	\N	2021-08-26 00:00:00	70
2097	\N	AVAILABLE	\N	2021-08-27 00:00:00	70
2098	\N	AVAILABLE	\N	2021-08-28 00:00:00	70
2099	\N	AVAILABLE	\N	2021-08-29 00:00:00	70
2100	\N	AVAILABLE	\N	2021-08-30 00:00:00	70
2101	\N	AVAILABLE	\N	2021-08-01 00:00:00	71
2102	\N	AVAILABLE	\N	2021-08-02 00:00:00	71
2103	\N	AVAILABLE	\N	2021-08-03 00:00:00	71
2104	\N	AVAILABLE	\N	2021-08-04 00:00:00	71
2105	\N	AVAILABLE	\N	2021-08-05 00:00:00	71
2106	\N	AVAILABLE	\N	2021-08-06 00:00:00	71
2107	\N	AVAILABLE	\N	2021-08-07 00:00:00	71
2108	\N	AVAILABLE	\N	2021-08-08 00:00:00	71
2109	\N	AVAILABLE	\N	2021-08-09 00:00:00	71
2110	\N	AVAILABLE	\N	2021-08-10 00:00:00	71
2111	\N	AVAILABLE	\N	2021-08-11 00:00:00	71
2112	\N	AVAILABLE	\N	2021-08-12 00:00:00	71
2113	\N	AVAILABLE	\N	2021-08-13 00:00:00	71
2114	\N	AVAILABLE	\N	2021-08-14 00:00:00	71
2115	\N	AVAILABLE	\N	2021-08-15 00:00:00	71
2116	\N	AVAILABLE	\N	2021-08-16 00:00:00	71
2117	\N	AVAILABLE	\N	2021-08-17 00:00:00	71
2118	\N	AVAILABLE	\N	2021-08-18 00:00:00	71
2119	\N	AVAILABLE	\N	2021-08-19 00:00:00	71
2120	\N	AVAILABLE	\N	2021-08-20 00:00:00	71
2121	\N	AVAILABLE	\N	2021-08-21 00:00:00	71
2122	\N	AVAILABLE	\N	2021-08-22 00:00:00	71
2123	\N	AVAILABLE	\N	2021-08-23 00:00:00	71
2124	\N	AVAILABLE	\N	2021-08-24 00:00:00	71
2125	\N	AVAILABLE	\N	2021-08-25 00:00:00	71
2126	\N	AVAILABLE	\N	2021-08-26 00:00:00	71
2127	\N	AVAILABLE	\N	2021-08-27 00:00:00	71
2128	\N	AVAILABLE	\N	2021-08-28 00:00:00	71
2129	\N	AVAILABLE	\N	2021-08-29 00:00:00	71
2130	\N	AVAILABLE	\N	2021-08-30 00:00:00	71
2131	\N	AVAILABLE	\N	2021-08-01 00:00:00	72
2132	\N	AVAILABLE	\N	2021-08-02 00:00:00	72
2133	\N	AVAILABLE	\N	2021-08-03 00:00:00	72
2134	\N	AVAILABLE	\N	2021-08-04 00:00:00	72
2135	\N	AVAILABLE	\N	2021-08-05 00:00:00	72
2136	\N	AVAILABLE	\N	2021-08-06 00:00:00	72
2137	\N	AVAILABLE	\N	2021-08-07 00:00:00	72
2138	\N	AVAILABLE	\N	2021-08-08 00:00:00	72
2139	\N	AVAILABLE	\N	2021-08-09 00:00:00	72
2140	\N	AVAILABLE	\N	2021-08-10 00:00:00	72
2141	\N	AVAILABLE	\N	2021-08-11 00:00:00	72
2142	\N	AVAILABLE	\N	2021-08-12 00:00:00	72
2143	\N	AVAILABLE	\N	2021-08-13 00:00:00	72
2144	\N	AVAILABLE	\N	2021-08-14 00:00:00	72
2145	\N	AVAILABLE	\N	2021-08-15 00:00:00	72
2146	\N	AVAILABLE	\N	2021-08-16 00:00:00	72
2147	\N	AVAILABLE	\N	2021-08-17 00:00:00	72
2148	\N	AVAILABLE	\N	2021-08-18 00:00:00	72
2149	\N	AVAILABLE	\N	2021-08-19 00:00:00	72
2150	\N	AVAILABLE	\N	2021-08-20 00:00:00	72
2151	\N	AVAILABLE	\N	2021-08-21 00:00:00	72
2152	\N	AVAILABLE	\N	2021-08-22 00:00:00	72
2153	\N	AVAILABLE	\N	2021-08-23 00:00:00	72
2154	\N	AVAILABLE	\N	2021-08-24 00:00:00	72
2155	\N	AVAILABLE	\N	2021-08-25 00:00:00	72
2156	\N	AVAILABLE	\N	2021-08-26 00:00:00	72
2157	\N	AVAILABLE	\N	2021-08-27 00:00:00	72
2158	\N	AVAILABLE	\N	2021-08-28 00:00:00	72
2159	\N	AVAILABLE	\N	2021-08-29 00:00:00	72
2160	\N	AVAILABLE	\N	2021-08-30 00:00:00	72
2161	\N	AVAILABLE	\N	2021-08-01 00:00:00	73
2162	\N	AVAILABLE	\N	2021-08-02 00:00:00	73
2163	\N	AVAILABLE	\N	2021-08-03 00:00:00	73
2164	\N	AVAILABLE	\N	2021-08-04 00:00:00	73
2165	\N	AVAILABLE	\N	2021-08-05 00:00:00	73
2166	\N	AVAILABLE	\N	2021-08-06 00:00:00	73
2167	\N	AVAILABLE	\N	2021-08-07 00:00:00	73
2168	\N	AVAILABLE	\N	2021-08-08 00:00:00	73
2169	\N	AVAILABLE	\N	2021-08-09 00:00:00	73
2170	\N	AVAILABLE	\N	2021-08-10 00:00:00	73
2171	\N	AVAILABLE	\N	2021-08-11 00:00:00	73
2172	\N	AVAILABLE	\N	2021-08-12 00:00:00	73
2173	\N	AVAILABLE	\N	2021-08-13 00:00:00	73
2174	\N	AVAILABLE	\N	2021-08-14 00:00:00	73
2175	\N	AVAILABLE	\N	2021-08-15 00:00:00	73
2176	\N	AVAILABLE	\N	2021-08-16 00:00:00	73
2177	\N	AVAILABLE	\N	2021-08-17 00:00:00	73
2178	\N	AVAILABLE	\N	2021-08-18 00:00:00	73
2179	\N	AVAILABLE	\N	2021-08-19 00:00:00	73
2180	\N	AVAILABLE	\N	2021-08-20 00:00:00	73
2181	\N	AVAILABLE	\N	2021-08-21 00:00:00	73
2182	\N	AVAILABLE	\N	2021-08-22 00:00:00	73
2183	\N	AVAILABLE	\N	2021-08-23 00:00:00	73
2184	\N	AVAILABLE	\N	2021-08-24 00:00:00	73
2185	\N	AVAILABLE	\N	2021-08-25 00:00:00	73
2186	\N	AVAILABLE	\N	2021-08-26 00:00:00	73
2187	\N	AVAILABLE	\N	2021-08-27 00:00:00	73
2188	\N	AVAILABLE	\N	2021-08-28 00:00:00	73
2189	\N	AVAILABLE	\N	2021-08-29 00:00:00	73
2190	\N	AVAILABLE	\N	2021-08-30 00:00:00	73
2191	\N	AVAILABLE	\N	2021-08-01 00:00:00	74
2192	\N	AVAILABLE	\N	2021-08-02 00:00:00	74
2193	\N	AVAILABLE	\N	2021-08-03 00:00:00	74
2194	\N	AVAILABLE	\N	2021-08-04 00:00:00	74
2195	\N	AVAILABLE	\N	2021-08-05 00:00:00	74
2196	\N	AVAILABLE	\N	2021-08-06 00:00:00	74
2197	\N	AVAILABLE	\N	2021-08-07 00:00:00	74
2198	\N	AVAILABLE	\N	2021-08-08 00:00:00	74
2199	\N	AVAILABLE	\N	2021-08-09 00:00:00	74
2200	\N	AVAILABLE	\N	2021-08-10 00:00:00	74
2201	\N	AVAILABLE	\N	2021-08-11 00:00:00	74
2202	\N	AVAILABLE	\N	2021-08-12 00:00:00	74
2203	\N	AVAILABLE	\N	2021-08-13 00:00:00	74
2204	\N	AVAILABLE	\N	2021-08-14 00:00:00	74
2205	\N	AVAILABLE	\N	2021-08-15 00:00:00	74
2206	\N	AVAILABLE	\N	2021-08-16 00:00:00	74
2207	\N	AVAILABLE	\N	2021-08-17 00:00:00	74
2208	\N	AVAILABLE	\N	2021-08-18 00:00:00	74
2209	\N	AVAILABLE	\N	2021-08-19 00:00:00	74
2210	\N	AVAILABLE	\N	2021-08-20 00:00:00	74
2211	\N	AVAILABLE	\N	2021-08-21 00:00:00	74
2212	\N	AVAILABLE	\N	2021-08-22 00:00:00	74
2213	\N	AVAILABLE	\N	2021-08-23 00:00:00	74
2214	\N	AVAILABLE	\N	2021-08-24 00:00:00	74
2215	\N	AVAILABLE	\N	2021-08-25 00:00:00	74
2216	\N	AVAILABLE	\N	2021-08-26 00:00:00	74
2217	\N	AVAILABLE	\N	2021-08-27 00:00:00	74
2218	\N	AVAILABLE	\N	2021-08-28 00:00:00	74
2219	\N	AVAILABLE	\N	2021-08-29 00:00:00	74
2220	\N	AVAILABLE	\N	2021-08-30 00:00:00	74
2221	\N	AVAILABLE	\N	2021-08-01 00:00:00	75
2222	\N	AVAILABLE	\N	2021-08-02 00:00:00	75
2223	\N	AVAILABLE	\N	2021-08-03 00:00:00	75
2224	\N	AVAILABLE	\N	2021-08-04 00:00:00	75
2225	\N	AVAILABLE	\N	2021-08-05 00:00:00	75
2226	\N	AVAILABLE	\N	2021-08-06 00:00:00	75
2227	\N	AVAILABLE	\N	2021-08-07 00:00:00	75
2228	\N	AVAILABLE	\N	2021-08-08 00:00:00	75
2229	\N	AVAILABLE	\N	2021-08-09 00:00:00	75
2230	\N	AVAILABLE	\N	2021-08-10 00:00:00	75
2231	\N	AVAILABLE	\N	2021-08-11 00:00:00	75
2232	\N	AVAILABLE	\N	2021-08-12 00:00:00	75
2233	\N	AVAILABLE	\N	2021-08-13 00:00:00	75
2234	\N	AVAILABLE	\N	2021-08-14 00:00:00	75
2235	\N	AVAILABLE	\N	2021-08-15 00:00:00	75
2236	\N	AVAILABLE	\N	2021-08-16 00:00:00	75
2237	\N	AVAILABLE	\N	2021-08-17 00:00:00	75
2238	\N	AVAILABLE	\N	2021-08-18 00:00:00	75
2239	\N	AVAILABLE	\N	2021-08-19 00:00:00	75
2240	\N	AVAILABLE	\N	2021-08-20 00:00:00	75
2241	\N	AVAILABLE	\N	2021-08-21 00:00:00	75
2242	\N	AVAILABLE	\N	2021-08-22 00:00:00	75
2243	\N	AVAILABLE	\N	2021-08-23 00:00:00	75
2244	\N	AVAILABLE	\N	2021-08-24 00:00:00	75
2245	\N	AVAILABLE	\N	2021-08-25 00:00:00	75
2246	\N	AVAILABLE	\N	2021-08-26 00:00:00	75
2247	\N	AVAILABLE	\N	2021-08-27 00:00:00	75
2248	\N	AVAILABLE	\N	2021-08-28 00:00:00	75
2249	\N	AVAILABLE	\N	2021-08-29 00:00:00	75
2250	\N	AVAILABLE	\N	2021-08-30 00:00:00	75
2251	\N	AVAILABLE	\N	2021-08-01 00:00:00	76
2252	\N	AVAILABLE	\N	2021-08-02 00:00:00	76
2253	\N	AVAILABLE	\N	2021-08-03 00:00:00	76
2254	\N	AVAILABLE	\N	2021-08-04 00:00:00	76
2255	\N	AVAILABLE	\N	2021-08-05 00:00:00	76
2256	\N	AVAILABLE	\N	2021-08-06 00:00:00	76
2257	\N	AVAILABLE	\N	2021-08-07 00:00:00	76
2258	\N	AVAILABLE	\N	2021-08-08 00:00:00	76
2259	\N	AVAILABLE	\N	2021-08-09 00:00:00	76
2260	\N	AVAILABLE	\N	2021-08-10 00:00:00	76
2261	\N	AVAILABLE	\N	2021-08-11 00:00:00	76
2262	\N	AVAILABLE	\N	2021-08-12 00:00:00	76
2263	\N	AVAILABLE	\N	2021-08-13 00:00:00	76
2264	\N	AVAILABLE	\N	2021-08-14 00:00:00	76
2265	\N	AVAILABLE	\N	2021-08-15 00:00:00	76
2266	\N	AVAILABLE	\N	2021-08-16 00:00:00	76
2267	\N	AVAILABLE	\N	2021-08-17 00:00:00	76
2268	\N	AVAILABLE	\N	2021-08-18 00:00:00	76
2269	\N	AVAILABLE	\N	2021-08-19 00:00:00	76
2270	\N	AVAILABLE	\N	2021-08-20 00:00:00	76
2271	\N	AVAILABLE	\N	2021-08-21 00:00:00	76
2272	\N	AVAILABLE	\N	2021-08-22 00:00:00	76
2273	\N	AVAILABLE	\N	2021-08-23 00:00:00	76
2274	\N	AVAILABLE	\N	2021-08-24 00:00:00	76
2275	\N	AVAILABLE	\N	2021-08-25 00:00:00	76
2276	\N	AVAILABLE	\N	2021-08-26 00:00:00	76
2277	\N	AVAILABLE	\N	2021-08-27 00:00:00	76
2278	\N	AVAILABLE	\N	2021-08-28 00:00:00	76
2279	\N	AVAILABLE	\N	2021-08-29 00:00:00	76
2280	\N	AVAILABLE	\N	2021-08-30 00:00:00	76
2281	\N	AVAILABLE	\N	2021-08-01 00:00:00	77
2282	\N	AVAILABLE	\N	2021-08-02 00:00:00	77
2283	\N	AVAILABLE	\N	2021-08-03 00:00:00	77
2284	\N	AVAILABLE	\N	2021-08-04 00:00:00	77
2285	\N	AVAILABLE	\N	2021-08-05 00:00:00	77
2286	\N	AVAILABLE	\N	2021-08-06 00:00:00	77
2287	\N	AVAILABLE	\N	2021-08-07 00:00:00	77
2288	\N	AVAILABLE	\N	2021-08-08 00:00:00	77
2289	\N	AVAILABLE	\N	2021-08-09 00:00:00	77
2290	\N	AVAILABLE	\N	2021-08-10 00:00:00	77
2291	\N	AVAILABLE	\N	2021-08-11 00:00:00	77
2292	\N	AVAILABLE	\N	2021-08-12 00:00:00	77
2293	\N	AVAILABLE	\N	2021-08-13 00:00:00	77
2294	\N	AVAILABLE	\N	2021-08-14 00:00:00	77
2295	\N	AVAILABLE	\N	2021-08-15 00:00:00	77
2296	\N	AVAILABLE	\N	2021-08-16 00:00:00	77
2297	\N	AVAILABLE	\N	2021-08-17 00:00:00	77
2298	\N	AVAILABLE	\N	2021-08-18 00:00:00	77
2299	\N	AVAILABLE	\N	2021-08-19 00:00:00	77
2300	\N	AVAILABLE	\N	2021-08-20 00:00:00	77
2301	\N	AVAILABLE	\N	2021-08-21 00:00:00	77
2302	\N	AVAILABLE	\N	2021-08-22 00:00:00	77
2303	\N	AVAILABLE	\N	2021-08-23 00:00:00	77
2304	\N	AVAILABLE	\N	2021-08-24 00:00:00	77
2305	\N	AVAILABLE	\N	2021-08-25 00:00:00	77
2306	\N	AVAILABLE	\N	2021-08-26 00:00:00	77
2307	\N	AVAILABLE	\N	2021-08-27 00:00:00	77
2308	\N	AVAILABLE	\N	2021-08-28 00:00:00	77
2309	\N	AVAILABLE	\N	2021-08-29 00:00:00	77
2310	\N	AVAILABLE	\N	2021-08-30 00:00:00	77
2311	\N	AVAILABLE	\N	2021-08-01 00:00:00	78
2312	\N	AVAILABLE	\N	2021-08-02 00:00:00	78
2313	\N	AVAILABLE	\N	2021-08-03 00:00:00	78
2314	\N	AVAILABLE	\N	2021-08-04 00:00:00	78
2315	\N	AVAILABLE	\N	2021-08-05 00:00:00	78
2316	\N	AVAILABLE	\N	2021-08-06 00:00:00	78
2317	\N	AVAILABLE	\N	2021-08-07 00:00:00	78
2318	\N	AVAILABLE	\N	2021-08-08 00:00:00	78
2319	\N	AVAILABLE	\N	2021-08-09 00:00:00	78
2320	\N	AVAILABLE	\N	2021-08-10 00:00:00	78
2321	\N	AVAILABLE	\N	2021-08-11 00:00:00	78
2322	\N	AVAILABLE	\N	2021-08-12 00:00:00	78
2323	\N	AVAILABLE	\N	2021-08-13 00:00:00	78
2324	\N	AVAILABLE	\N	2021-08-14 00:00:00	78
2325	\N	AVAILABLE	\N	2021-08-15 00:00:00	78
2326	\N	AVAILABLE	\N	2021-08-16 00:00:00	78
2327	\N	AVAILABLE	\N	2021-08-17 00:00:00	78
2328	\N	AVAILABLE	\N	2021-08-18 00:00:00	78
2329	\N	AVAILABLE	\N	2021-08-19 00:00:00	78
2330	\N	AVAILABLE	\N	2021-08-20 00:00:00	78
2331	\N	AVAILABLE	\N	2021-08-21 00:00:00	78
2332	\N	AVAILABLE	\N	2021-08-22 00:00:00	78
2333	\N	AVAILABLE	\N	2021-08-23 00:00:00	78
2334	\N	AVAILABLE	\N	2021-08-24 00:00:00	78
2335	\N	AVAILABLE	\N	2021-08-25 00:00:00	78
2336	\N	AVAILABLE	\N	2021-08-26 00:00:00	78
2337	\N	AVAILABLE	\N	2021-08-27 00:00:00	78
2338	\N	AVAILABLE	\N	2021-08-28 00:00:00	78
2339	\N	AVAILABLE	\N	2021-08-29 00:00:00	78
2340	\N	AVAILABLE	\N	2021-08-30 00:00:00	78
2341	\N	AVAILABLE	\N	2021-08-01 00:00:00	79
2342	\N	AVAILABLE	\N	2021-08-02 00:00:00	79
2343	\N	AVAILABLE	\N	2021-08-03 00:00:00	79
2344	\N	AVAILABLE	\N	2021-08-04 00:00:00	79
2345	\N	AVAILABLE	\N	2021-08-05 00:00:00	79
2346	\N	AVAILABLE	\N	2021-08-06 00:00:00	79
2347	\N	AVAILABLE	\N	2021-08-07 00:00:00	79
2348	\N	AVAILABLE	\N	2021-08-08 00:00:00	79
2349	\N	AVAILABLE	\N	2021-08-09 00:00:00	79
2350	\N	AVAILABLE	\N	2021-08-10 00:00:00	79
2351	\N	AVAILABLE	\N	2021-08-11 00:00:00	79
2352	\N	AVAILABLE	\N	2021-08-12 00:00:00	79
2353	\N	AVAILABLE	\N	2021-08-13 00:00:00	79
2354	\N	AVAILABLE	\N	2021-08-14 00:00:00	79
2355	\N	AVAILABLE	\N	2021-08-15 00:00:00	79
2356	\N	AVAILABLE	\N	2021-08-16 00:00:00	79
2357	\N	AVAILABLE	\N	2021-08-17 00:00:00	79
2358	\N	AVAILABLE	\N	2021-08-18 00:00:00	79
2359	\N	AVAILABLE	\N	2021-08-19 00:00:00	79
2360	\N	AVAILABLE	\N	2021-08-20 00:00:00	79
2361	\N	AVAILABLE	\N	2021-08-21 00:00:00	79
2362	\N	AVAILABLE	\N	2021-08-22 00:00:00	79
2363	\N	AVAILABLE	\N	2021-08-23 00:00:00	79
2364	\N	AVAILABLE	\N	2021-08-24 00:00:00	79
2365	\N	AVAILABLE	\N	2021-08-25 00:00:00	79
2366	\N	AVAILABLE	\N	2021-08-26 00:00:00	79
2367	\N	AVAILABLE	\N	2021-08-27 00:00:00	79
2368	\N	AVAILABLE	\N	2021-08-28 00:00:00	79
2369	\N	AVAILABLE	\N	2021-08-29 00:00:00	79
2370	\N	AVAILABLE	\N	2021-08-30 00:00:00	79
2371	\N	AVAILABLE	\N	2021-08-01 00:00:00	80
2372	\N	AVAILABLE	\N	2021-08-02 00:00:00	80
2373	\N	AVAILABLE	\N	2021-08-03 00:00:00	80
2374	\N	AVAILABLE	\N	2021-08-04 00:00:00	80
2375	\N	AVAILABLE	\N	2021-08-05 00:00:00	80
2376	\N	AVAILABLE	\N	2021-08-06 00:00:00	80
2377	\N	AVAILABLE	\N	2021-08-07 00:00:00	80
2378	\N	AVAILABLE	\N	2021-08-08 00:00:00	80
2379	\N	AVAILABLE	\N	2021-08-09 00:00:00	80
2380	\N	AVAILABLE	\N	2021-08-10 00:00:00	80
2381	\N	AVAILABLE	\N	2021-08-11 00:00:00	80
2382	\N	AVAILABLE	\N	2021-08-12 00:00:00	80
2383	\N	AVAILABLE	\N	2021-08-13 00:00:00	80
2384	\N	AVAILABLE	\N	2021-08-14 00:00:00	80
2385	\N	AVAILABLE	\N	2021-08-15 00:00:00	80
2386	\N	AVAILABLE	\N	2021-08-16 00:00:00	80
2387	\N	AVAILABLE	\N	2021-08-17 00:00:00	80
2388	\N	AVAILABLE	\N	2021-08-18 00:00:00	80
2389	\N	AVAILABLE	\N	2021-08-19 00:00:00	80
2390	\N	AVAILABLE	\N	2021-08-20 00:00:00	80
2391	\N	AVAILABLE	\N	2021-08-21 00:00:00	80
2392	\N	AVAILABLE	\N	2021-08-22 00:00:00	80
2393	\N	AVAILABLE	\N	2021-08-23 00:00:00	80
2394	\N	AVAILABLE	\N	2021-08-24 00:00:00	80
2395	\N	AVAILABLE	\N	2021-08-25 00:00:00	80
2396	\N	AVAILABLE	\N	2021-08-26 00:00:00	80
2397	\N	AVAILABLE	\N	2021-08-27 00:00:00	80
2398	\N	AVAILABLE	\N	2021-08-28 00:00:00	80
2399	\N	AVAILABLE	\N	2021-08-29 00:00:00	80
2400	\N	AVAILABLE	\N	2021-08-30 00:00:00	80
\.


--
-- Data for Name: skp_email_template; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_email_template (id, inserted_at, status, updated_at, event, test_email, test_locale, test_params) FROM stdin;
1	\N	\N	2021-08-01 01:29:22.426	REGISTER	\N	\N	\N
2	\N	\N	2021-08-01 01:29:22.426	PASSWORD_FORGOT	\N	\N	\N
3	\N	\N	2021-08-01 01:29:22.426	PASSWORD_CHANGE	\N	\N	\N
\.


--
-- Data for Name: skp_email_translation; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_email_translation (id, inserted_at, status, updated_at, body, locale, subject, email_template_fk) FROM stdin;
1	\N	\N	\N	<p>To verify your e-mail address, please click the link below:</p>\n<a th:href="${confirmationLink}">Verify</a>	en	Verify email	1
2	\N	\N	\N	<span th:text="|Dear ${firstName},|"></span>\n<p>follow the link below to change your password:</p>\n<a th:href="${changePasswordLink}">Change password</a>\n<p>If it wasn't you, please ignore this email.</p>	en	Forgot Password	2
3	\N	\N	\N	<span th:text="'Dear ' + ${firstName} + ','"></span>\n<p>Your password was successfully changed.</p>	en	Password changed	3
\.


--
-- Data for Name: skp_file; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_file (id, inserted_at, status, updated_at, alt, caption, content_type, filename, original_filename, original_size, upload_type, account_fk, user_details_fk) FROM stdin;
1	2021-07-31 22:04:40.636	ACTIVE	2021-07-31 22:04:40.636	\N	\N	3	d5c42004-09c1-4e86-9c11-ee38fdd386f9	118795759_3082325795223376_3745238532211606828_n.jpg	305451	LICENCE	21	\N
\.


--
-- Data for Name: skp_file_account_assoc; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_file_account_assoc (account_fk, file_fk) FROM stdin;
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
1	\N	\N	2021-08-01 01:29:21.889	lang.english	English	EN
2	\N	\N	2021-08-01 01:29:21.889	lang.greek	Greek	GR
\.


--
-- Data for Name: skp_licence; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_licence (id, inserted_at, status, updated_at, country, title) FROM stdin;
1	\N	ACTIVE	2021-08-01 01:29:21.936	INT	International Certificate of Competence (ΙCC)
2	\N	ACTIVE	2021-08-01 01:29:21.936	UK	RYA/MCA Yachtmaster™ Ocean certificate of competence
3	\N	ACTIVE	2021-08-01 01:29:21.936	UK	RYA/MCA Yachtmaster™ Offshore certificate of competence
4	\N	ACTIVE	2021-08-01 01:29:21.936	UK	RYA/MCA Yachtmaster™ Coastal
5	\N	ACTIVE	2021-08-01 01:29:21.936	UK	RYA/MCA Day Skipper Practical certificate
6	\N	ACTIVE	2021-08-01 01:29:21.936	GR	GR Offshore Sailing Certification/Certificate
7	\N	ACTIVE	2021-08-01 01:29:21.936	UK	RYA/MCA Advanced Powerboat certificate of competence
8	\N	ACTIVE	2021-08-01 01:29:21.936	UK	RYA/MCA Powerboat Level 2 certificate
9	\N	ACTIVE	2021-08-01 01:29:21.936	UK	RYA/MCA Commercial Endorsement
10	\N	ACTIVE	2021-08-01 01:29:21.936	GR	GR motorboat Certificate/Certification
11	\N	ACTIVE	2021-08-01 01:29:21.936	INT	International Certificate of Competence (ΙCC)
12	\N	ACTIVE	2021-08-01 01:29:21.936	GR	Captain Class C΄
13	\N	ACTIVE	2021-08-01 01:29:21.936	GR	Captain Class Β΄ Certified by Hellenic Republic
14	\N	ACTIVE	2021-08-01 01:29:21.936	GR	Captain Class Α΄ Hellenic Republic Ministry Of  Maritime and Insular Policy Seafarers Training Directorate
\.


--
-- Data for Name: skp_licence_type_assoc; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_licence_type_assoc (account_fk, type) FROM stdin;
1	POWERBOAT
1	SAILBOAT
2	POWERBOAT
2	SAILBOAT
3	POWERBOAT
3	SAILBOAT
4	POWERBOAT
4	SAILBOAT
5	POWERBOAT
5	SAILBOAT
6	POWERBOAT
6	SAILBOAT
7	POWERBOAT
7	SAILBOAT
8	POWERBOAT
8	SAILBOAT
9	POWERBOAT
9	SAILBOAT
10	POWERBOAT
10	SAILBOAT
11	POWERBOAT
11	SAILBOAT
12	POWERBOAT
12	SAILBOAT
13	POWERBOAT
13	SAILBOAT
14	POWERBOAT
14	SAILBOAT
15	POWERBOAT
15	SAILBOAT
16	POWERBOAT
16	SAILBOAT
17	POWERBOAT
17	SAILBOAT
18	POWERBOAT
18	SAILBOAT
19	POWERBOAT
19	SAILBOAT
20	POWERBOAT
20	SAILBOAT
21	POWERBOAT
22	SAILBOAT
22	POWERBOAT
23	SAILBOAT
23	POWERBOAT
24	SAILBOAT
24	POWERBOAT
25	SAILBOAT
25	POWERBOAT
26	SAILBOAT
26	POWERBOAT
27	SAILBOAT
27	POWERBOAT
28	SAILBOAT
28	POWERBOAT
29	SAILBOAT
29	POWERBOAT
30	SAILBOAT
30	POWERBOAT
31	SAILBOAT
31	POWERBOAT
32	SAILBOAT
32	POWERBOAT
33	SAILBOAT
33	POWERBOAT
34	SAILBOAT
34	POWERBOAT
35	SAILBOAT
35	POWERBOAT
36	SAILBOAT
36	POWERBOAT
37	SAILBOAT
37	POWERBOAT
38	SAILBOAT
38	POWERBOAT
39	SAILBOAT
39	POWERBOAT
40	SAILBOAT
40	POWERBOAT
41	SAILBOAT
41	POWERBOAT
42	SAILBOAT
42	POWERBOAT
43	SAILBOAT
43	POWERBOAT
44	SAILBOAT
44	POWERBOAT
45	SAILBOAT
45	POWERBOAT
46	SAILBOAT
46	POWERBOAT
47	SAILBOAT
47	POWERBOAT
48	SAILBOAT
48	POWERBOAT
49	SAILBOAT
49	POWERBOAT
50	SAILBOAT
50	POWERBOAT
51	SAILBOAT
51	POWERBOAT
52	SAILBOAT
52	POWERBOAT
53	SAILBOAT
53	POWERBOAT
54	SAILBOAT
54	POWERBOAT
55	SAILBOAT
55	POWERBOAT
56	SAILBOAT
56	POWERBOAT
57	SAILBOAT
57	POWERBOAT
58	SAILBOAT
58	POWERBOAT
59	SAILBOAT
59	POWERBOAT
60	SAILBOAT
60	POWERBOAT
61	SAILBOAT
61	POWERBOAT
21	SAILBOAT
62	SAILBOAT
62	POWERBOAT
63	SAILBOAT
63	POWERBOAT
64	SAILBOAT
64	POWERBOAT
65	SAILBOAT
65	POWERBOAT
66	SAILBOAT
66	POWERBOAT
67	SAILBOAT
67	POWERBOAT
68	SAILBOAT
68	POWERBOAT
69	SAILBOAT
69	POWERBOAT
70	SAILBOAT
70	POWERBOAT
71	SAILBOAT
71	POWERBOAT
72	SAILBOAT
72	POWERBOAT
73	SAILBOAT
73	POWERBOAT
74	SAILBOAT
74	POWERBOAT
75	SAILBOAT
75	POWERBOAT
76	SAILBOAT
76	POWERBOAT
77	SAILBOAT
77	POWERBOAT
78	SAILBOAT
78	POWERBOAT
79	SAILBOAT
79	POWERBOAT
80	SAILBOAT
80	POWERBOAT
81	SAILBOAT
81	POWERBOAT
\.


--
-- Data for Name: skp_order; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_order (id, inserted_at, status, updated_at, book_status, braintree_id, eurocents, date_from, date_to, account_fk, user_fk) FROM stdin;
\.


--
-- Data for Name: skp_payout_option; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_payout_option (id, inserted_at, status, updated_at, bank_name, holder_name, iban, swift, type, user_fk) FROM stdin;
\.


--
-- Data for Name: skp_permission; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_permission (id, inserted_at, status, updated_at) FROM stdin;
\.


--
-- Data for Name: skp_qualification; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_qualification (id, inserted_at, status, updated_at, other, licence_fk, account_fk) FROM stdin;
1	\N	\N	\N	\N	1	20
12	\N	\N	\N	\N	1	41
2	\N	\N	\N	Some custom qualification	\N	\N
3	\N	\N	\N	\N	10	\N
4	\N	\N	\N	\N	4	\N
14	\N	\N	\N	\N	1	81
8	\N	\N	\N	\N	14	\N
9	\N	\N	\N	\N	14	\N
13	\N	\N	\N	\N	1	61
10	\N	\N	\N	\N	14	\N
6	\N	\N	\N	\N	10	21
5	\N	\N	\N	Some custom qualification	\N	21
11	\N	\N	\N	\N	14	21
7	\N	\N	\N	\N	4	21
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
1	\N	\N	2021-08-01 01:29:21.207	role.admin	Admin
2	\N	\N	2021-08-01 01:29:21.207	role.business	Business
3	\N	\N	2021-08-01 01:29:21.207	role.user	User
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
1	\N	\N	2021-08-01 01:29:22.126	Party
2	\N	\N	2021-08-01 01:29:22.126	Relax
3	\N	\N	2021-08-01 01:29:22.126	Adventure
4	\N	\N	2021-08-01 01:29:22.126	Night Sailing
\.


--
-- Data for Name: skp_user; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_user (id, inserted_at, status, updated_at, confirmation_token, email, facebook_email, facebook_id, google_email, google_id, password, twitter_email, twitter_id, forgot_password_token, last_login, password_last_changed, user_details_fk) FROM stdin;
7	2021-07-31 19:44:52.529	\N	2021-07-31 19:44:52.529	\N	thanos.tourik+business_7@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	7
8	2021-07-31 19:44:52.529	\N	2021-07-31 19:44:52.529	\N	thanos.tourik+business_8@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	8
9	2021-07-31 19:44:52.529	\N	2021-07-31 19:44:52.529	\N	thanos.tourik+business_9@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	9
10	2021-07-31 19:44:52.529	\N	2021-07-31 19:44:52.529	\N	thanos.tourik+business_10@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	10
11	2021-07-31 19:44:52.529	\N	2021-07-31 19:44:52.529	\N	thanos.tourik+business_11@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	11
12	2021-07-31 19:44:52.529	\N	2021-07-31 19:44:52.529	\N	thanos.tourik+business_12@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	12
13	2021-07-31 19:44:52.529	\N	2021-07-31 19:44:52.529	\N	thanos.tourik+business_13@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	13
14	2021-07-31 19:44:52.529	\N	2021-07-31 19:44:52.529	\N	thanos.tourik+business_14@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	14
15	2021-07-31 19:44:52.529	\N	2021-07-31 19:44:52.529	\N	thanos.tourik+business_15@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	15
16	2021-07-31 19:44:52.529	\N	2021-07-31 19:44:52.529	\N	thanos.tourik+business_16@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	16
17	2021-07-31 19:44:52.529	\N	2021-07-31 19:44:52.529	\N	thanos.tourik+business_17@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	17
18	2021-07-31 19:44:52.529	\N	2021-07-31 19:44:52.529	\N	thanos.tourik+business_18@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	18
19	2021-07-31 19:44:52.529	\N	2021-07-31 19:44:52.529	\N	thanos.tourik+business_19@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	19
20	2021-07-31 19:44:52.529	\N	2021-07-31 19:44:52.529	\N	thanos.tourik+business_20@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	20
21	2021-07-31 19:44:52.529	\N	2021-07-31 19:44:52.529	\N	thanos.tourik+business_21@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	21
22	2021-07-31 19:44:52.529	\N	2021-07-31 19:44:52.529	\N	thanos.tourik+business_22@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	22
23	2021-07-31 19:44:52.529	\N	2021-07-31 19:44:52.529	\N	thanos.tourik+business_23@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	23
24	2021-07-31 19:44:52.529	\N	2021-07-31 19:44:52.529	\N	thanos.tourik+business_24@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	24
25	2021-07-31 19:44:52.529	\N	2021-07-31 19:44:52.529	\N	thanos.tourik+business_25@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	25
26	2021-07-31 19:44:52.529	\N	2021-07-31 19:44:52.529	\N	thanos.tourik+business_26@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	26
1	\N	\N	2021-08-01 01:29:22.292	\N	thanos.tourik@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-08-01 00:00:00	1
2	\N	\N	2021-08-01 01:29:22.292	\N	thanos.tourik+business@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-08-01 00:00:00	2
3	\N	\N	2021-08-01 01:29:22.292	\N	thanos.tourik+user@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-08-01 00:00:00	3
4	\N	\N	2021-08-01 01:29:22.292	\N	vaskort@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-08-01 00:00:00	4
5	\N	\N	2021-08-01 01:29:22.292	\N	vaskort+business@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-08-01 00:00:00	5
6	\N	\N	2021-08-01 01:29:22.292	\N	vaskort+user@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-08-01 00:00:00	6
27	2021-07-31 21:45:50.069	\N	2021-07-31 21:45:50.069	\N	thanos.tourik+business_27@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	27
28	2021-07-31 21:45:50.069	\N	2021-07-31 21:45:50.069	\N	thanos.tourik+business_28@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	28
29	2021-07-31 21:45:50.069	\N	2021-07-31 21:45:50.069	\N	thanos.tourik+business_29@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	29
30	2021-07-31 21:45:50.069	\N	2021-07-31 21:45:50.069	\N	thanos.tourik+business_30@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	30
31	2021-07-31 21:45:50.069	\N	2021-07-31 21:45:50.069	\N	thanos.tourik+business_31@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	31
32	2021-07-31 21:45:50.069	\N	2021-07-31 21:45:50.069	\N	thanos.tourik+business_32@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	32
33	2021-07-31 21:45:50.069	\N	2021-07-31 21:45:50.069	\N	thanos.tourik+business_33@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	33
34	2021-07-31 21:45:50.069	\N	2021-07-31 21:45:50.069	\N	thanos.tourik+business_34@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	34
35	2021-07-31 21:45:50.069	\N	2021-07-31 21:45:50.069	\N	thanos.tourik+business_35@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	35
36	2021-07-31 21:45:50.069	\N	2021-07-31 21:45:50.069	\N	thanos.tourik+business_36@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	36
37	2021-07-31 21:45:50.069	\N	2021-07-31 21:45:50.069	\N	thanos.tourik+business_37@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	37
38	2021-07-31 21:45:50.069	\N	2021-07-31 21:45:50.069	\N	thanos.tourik+business_38@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	38
39	2021-07-31 21:45:50.069	\N	2021-07-31 21:45:50.069	\N	thanos.tourik+business_39@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	39
40	2021-07-31 21:45:50.069	\N	2021-07-31 21:45:50.069	\N	thanos.tourik+business_40@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	40
41	2021-07-31 21:45:50.069	\N	2021-07-31 21:45:50.069	\N	thanos.tourik+business_41@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	41
42	2021-07-31 21:45:50.069	\N	2021-07-31 21:45:50.069	\N	thanos.tourik+business_42@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	42
43	2021-07-31 21:45:50.069	\N	2021-07-31 21:45:50.069	\N	thanos.tourik+business_43@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	43
44	2021-07-31 21:45:50.069	\N	2021-07-31 21:45:50.069	\N	thanos.tourik+business_44@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	44
45	2021-07-31 21:45:50.069	\N	2021-07-31 21:45:50.069	\N	thanos.tourik+business_45@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	45
46	2021-07-31 21:45:50.069	\N	2021-07-31 21:45:50.069	\N	thanos.tourik+business_46@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	46
47	2021-07-31 22:01:03.876	\N	2021-07-31 22:01:03.876	\N	thanos.tourik+business_47@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	47
48	2021-07-31 22:01:03.876	\N	2021-07-31 22:01:03.876	\N	thanos.tourik+business_48@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	48
49	2021-07-31 22:01:03.876	\N	2021-07-31 22:01:03.876	\N	thanos.tourik+business_49@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	49
50	2021-07-31 22:01:03.876	\N	2021-07-31 22:01:03.876	\N	thanos.tourik+business_50@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	50
51	2021-07-31 22:01:03.876	\N	2021-07-31 22:01:03.876	\N	thanos.tourik+business_51@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	51
52	2021-07-31 22:01:03.876	\N	2021-07-31 22:01:03.876	\N	thanos.tourik+business_52@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	52
53	2021-07-31 22:01:03.876	\N	2021-07-31 22:01:03.876	\N	thanos.tourik+business_53@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	53
54	2021-07-31 22:01:03.876	\N	2021-07-31 22:01:03.876	\N	thanos.tourik+business_54@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	54
55	2021-07-31 22:01:03.876	\N	2021-07-31 22:01:03.876	\N	thanos.tourik+business_55@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	55
56	2021-07-31 22:01:03.876	\N	2021-07-31 22:01:03.876	\N	thanos.tourik+business_56@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	56
57	2021-07-31 22:01:03.876	\N	2021-07-31 22:01:03.876	\N	thanos.tourik+business_57@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	57
58	2021-07-31 22:01:03.876	\N	2021-07-31 22:01:03.876	\N	thanos.tourik+business_58@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	58
59	2021-07-31 22:01:03.876	\N	2021-07-31 22:01:03.876	\N	thanos.tourik+business_59@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	59
60	2021-07-31 22:01:03.876	\N	2021-07-31 22:01:03.876	\N	thanos.tourik+business_60@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	60
61	2021-07-31 22:01:03.876	\N	2021-07-31 22:01:03.876	\N	thanos.tourik+business_61@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	61
62	2021-07-31 22:01:03.876	\N	2021-07-31 22:01:03.876	\N	thanos.tourik+business_62@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	62
63	2021-07-31 22:01:03.876	\N	2021-07-31 22:01:03.876	\N	thanos.tourik+business_63@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	63
64	2021-07-31 22:01:03.876	\N	2021-07-31 22:01:03.876	\N	thanos.tourik+business_64@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	64
65	2021-07-31 22:01:03.876	\N	2021-07-31 22:01:03.876	\N	thanos.tourik+business_65@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	65
66	2021-07-31 22:01:03.876	\N	2021-07-31 22:01:03.876	\N	thanos.tourik+business_66@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-07-31 00:00:00	66
67	2021-08-01 01:29:22.55	\N	2021-08-01 01:29:22.55	\N	thanos.tourik+business_67@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-08-01 00:00:00	67
68	2021-08-01 01:29:22.55	\N	2021-08-01 01:29:22.55	\N	thanos.tourik+business_68@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-08-01 00:00:00	68
69	2021-08-01 01:29:22.55	\N	2021-08-01 01:29:22.55	\N	thanos.tourik+business_69@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-08-01 00:00:00	69
70	2021-08-01 01:29:22.55	\N	2021-08-01 01:29:22.55	\N	thanos.tourik+business_70@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-08-01 00:00:00	70
71	2021-08-01 01:29:22.55	\N	2021-08-01 01:29:22.55	\N	thanos.tourik+business_71@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-08-01 00:00:00	71
72	2021-08-01 01:29:22.55	\N	2021-08-01 01:29:22.55	\N	thanos.tourik+business_72@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-08-01 00:00:00	72
73	2021-08-01 01:29:22.55	\N	2021-08-01 01:29:22.55	\N	thanos.tourik+business_73@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-08-01 00:00:00	73
74	2021-08-01 01:29:22.55	\N	2021-08-01 01:29:22.55	\N	thanos.tourik+business_74@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-08-01 00:00:00	74
75	2021-08-01 01:29:22.55	\N	2021-08-01 01:29:22.55	\N	thanos.tourik+business_75@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-08-01 00:00:00	75
76	2021-08-01 01:29:22.55	\N	2021-08-01 01:29:22.55	\N	thanos.tourik+business_76@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-08-01 00:00:00	76
77	2021-08-01 01:29:22.55	\N	2021-08-01 01:29:22.55	\N	thanos.tourik+business_77@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-08-01 00:00:00	77
78	2021-08-01 01:29:22.55	\N	2021-08-01 01:29:22.55	\N	thanos.tourik+business_78@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-08-01 00:00:00	78
79	2021-08-01 01:29:22.55	\N	2021-08-01 01:29:22.55	\N	thanos.tourik+business_79@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-08-01 00:00:00	79
80	2021-08-01 01:29:22.55	\N	2021-08-01 01:29:22.55	\N	thanos.tourik+business_80@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-08-01 00:00:00	80
81	2021-08-01 01:29:22.55	\N	2021-08-01 01:29:22.55	\N	thanos.tourik+business_81@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-08-01 00:00:00	81
82	2021-08-01 01:29:22.55	\N	2021-08-01 01:29:22.55	\N	thanos.tourik+business_82@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-08-01 00:00:00	82
83	2021-08-01 01:29:22.55	\N	2021-08-01 01:29:22.55	\N	thanos.tourik+business_83@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-08-01 00:00:00	83
84	2021-08-01 01:29:22.55	\N	2021-08-01 01:29:22.55	\N	thanos.tourik+business_84@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-08-01 00:00:00	84
85	2021-08-01 01:29:22.55	\N	2021-08-01 01:29:22.55	\N	thanos.tourik+business_85@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-08-01 00:00:00	85
86	2021-08-01 01:29:22.55	\N	2021-08-01 01:29:22.55	\N	thanos.tourik+business_86@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-08-01 00:00:00	86
\.


--
-- Data for Name: skp_user_account_assoc; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_user_account_assoc (account_fk, user_fk) FROM stdin;
1	7
2	8
3	9
4	10
5	11
6	12
7	13
8	14
9	15
10	16
11	17
12	18
13	19
14	20
15	21
16	22
17	23
18	24
19	25
20	26
21	2
22	27
23	28
24	29
25	30
26	31
27	32
28	33
29	34
30	35
31	36
32	37
33	38
34	39
35	40
36	41
37	42
38	43
39	44
40	45
41	46
42	47
43	48
44	49
45	50
46	51
47	52
48	53
49	54
50	55
51	56
52	57
53	58
54	59
55	60
56	61
57	62
58	63
59	64
60	65
61	66
62	67
63	68
64	69
65	70
66	71
67	72
68	73
69	74
70	75
71	76
72	77
73	78
74	79
75	80
76	81
77	82
78	83
79	84
80	85
81	86
\.


--
-- Data for Name: skp_user_details; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_user_details (id, inserted_at, status, updated_at, birthdate, first_name, last_name) FROM stdin;
7	2021-07-31 19:44:52.509	\N	2021-07-31 19:44:52.509	\N	Thanos_0	Tourikas
8	2021-07-31 19:44:52.509	\N	2021-07-31 19:44:52.509	\N	Thanos_1	Tourikas
9	2021-07-31 19:44:52.509	\N	2021-07-31 19:44:52.509	\N	Thanos_2	Tourikas
10	2021-07-31 19:44:52.509	\N	2021-07-31 19:44:52.509	\N	Thanos_3	Tourikas
11	2021-07-31 19:44:52.509	\N	2021-07-31 19:44:52.509	\N	Thanos_4	Tourikas
12	2021-07-31 19:44:52.509	\N	2021-07-31 19:44:52.509	\N	Thanos_5	Tourikas
13	2021-07-31 19:44:52.509	\N	2021-07-31 19:44:52.509	\N	Thanos_6	Tourikas
14	2021-07-31 19:44:52.509	\N	2021-07-31 19:44:52.509	\N	Thanos_7	Tourikas
15	2021-07-31 19:44:52.509	\N	2021-07-31 19:44:52.509	\N	Thanos_8	Tourikas
16	2021-07-31 19:44:52.509	\N	2021-07-31 19:44:52.509	\N	Thanos_9	Tourikas
17	2021-07-31 19:44:52.509	\N	2021-07-31 19:44:52.509	\N	Thanos_10	Tourikas
18	2021-07-31 19:44:52.509	\N	2021-07-31 19:44:52.509	\N	Thanos_11	Tourikas
19	2021-07-31 19:44:52.509	\N	2021-07-31 19:44:52.509	\N	Thanos_12	Tourikas
20	2021-07-31 19:44:52.509	\N	2021-07-31 19:44:52.509	\N	Thanos_13	Tourikas
21	2021-07-31 19:44:52.509	\N	2021-07-31 19:44:52.509	\N	Thanos_14	Tourikas
22	2021-07-31 19:44:52.509	\N	2021-07-31 19:44:52.509	\N	Thanos_15	Tourikas
23	2021-07-31 19:44:52.509	\N	2021-07-31 19:44:52.509	\N	Thanos_16	Tourikas
24	2021-07-31 19:44:52.509	\N	2021-07-31 19:44:52.509	\N	Thanos_17	Tourikas
25	2021-07-31 19:44:52.509	\N	2021-07-31 19:44:52.509	\N	Thanos_18	Tourikas
26	2021-07-31 19:44:52.509	\N	2021-07-31 19:44:52.509	\N	Thanos_19	Tourikas
27	2021-07-31 21:45:50.044	\N	2021-07-31 21:45:50.044	\N	Thanos_0	Tourikas
28	2021-07-31 21:45:50.044	\N	2021-07-31 21:45:50.044	\N	Thanos_1	Tourikas
29	2021-07-31 21:45:50.044	\N	2021-07-31 21:45:50.044	\N	Thanos_2	Tourikas
30	2021-07-31 21:45:50.044	\N	2021-07-31 21:45:50.044	\N	Thanos_3	Tourikas
31	2021-07-31 21:45:50.044	\N	2021-07-31 21:45:50.044	\N	Thanos_4	Tourikas
32	2021-07-31 21:45:50.044	\N	2021-07-31 21:45:50.044	\N	Thanos_5	Tourikas
33	2021-07-31 21:45:50.044	\N	2021-07-31 21:45:50.044	\N	Thanos_6	Tourikas
34	2021-07-31 21:45:50.044	\N	2021-07-31 21:45:50.044	\N	Thanos_7	Tourikas
35	2021-07-31 21:45:50.044	\N	2021-07-31 21:45:50.044	\N	Thanos_8	Tourikas
36	2021-07-31 21:45:50.044	\N	2021-07-31 21:45:50.044	\N	Thanos_9	Tourikas
37	2021-07-31 21:45:50.044	\N	2021-07-31 21:45:50.044	\N	Thanos_10	Tourikas
38	2021-07-31 21:45:50.044	\N	2021-07-31 21:45:50.044	\N	Thanos_11	Tourikas
39	2021-07-31 21:45:50.044	\N	2021-07-31 21:45:50.044	\N	Thanos_12	Tourikas
40	2021-07-31 21:45:50.044	\N	2021-07-31 21:45:50.044	\N	Thanos_13	Tourikas
41	2021-07-31 21:45:50.044	\N	2021-07-31 21:45:50.044	\N	Thanos_14	Tourikas
42	2021-07-31 21:45:50.044	\N	2021-07-31 21:45:50.044	\N	Thanos_15	Tourikas
43	2021-07-31 21:45:50.044	\N	2021-07-31 21:45:50.044	\N	Thanos_16	Tourikas
44	2021-07-31 21:45:50.044	\N	2021-07-31 21:45:50.044	\N	Thanos_17	Tourikas
45	2021-07-31 21:45:50.044	\N	2021-07-31 21:45:50.044	\N	Thanos_18	Tourikas
46	2021-07-31 21:45:50.044	\N	2021-07-31 21:45:50.044	\N	Thanos_19	Tourikas
47	2021-07-31 22:01:03.85	\N	2021-07-31 22:01:03.85	\N	Thanos_0	Tourikas
48	2021-07-31 22:01:03.85	\N	2021-07-31 22:01:03.85	\N	Thanos_1	Tourikas
49	2021-07-31 22:01:03.85	\N	2021-07-31 22:01:03.85	\N	Thanos_2	Tourikas
50	2021-07-31 22:01:03.85	\N	2021-07-31 22:01:03.85	\N	Thanos_3	Tourikas
51	2021-07-31 22:01:03.85	\N	2021-07-31 22:01:03.85	\N	Thanos_4	Tourikas
52	2021-07-31 22:01:03.85	\N	2021-07-31 22:01:03.85	\N	Thanos_5	Tourikas
53	2021-07-31 22:01:03.85	\N	2021-07-31 22:01:03.85	\N	Thanos_6	Tourikas
54	2021-07-31 22:01:03.85	\N	2021-07-31 22:01:03.85	\N	Thanos_7	Tourikas
55	2021-07-31 22:01:03.85	\N	2021-07-31 22:01:03.85	\N	Thanos_8	Tourikas
56	2021-07-31 22:01:03.85	\N	2021-07-31 22:01:03.85	\N	Thanos_9	Tourikas
57	2021-07-31 22:01:03.85	\N	2021-07-31 22:01:03.85	\N	Thanos_10	Tourikas
58	2021-07-31 22:01:03.85	\N	2021-07-31 22:01:03.85	\N	Thanos_11	Tourikas
59	2021-07-31 22:01:03.85	\N	2021-07-31 22:01:03.85	\N	Thanos_12	Tourikas
60	2021-07-31 22:01:03.85	\N	2021-07-31 22:01:03.85	\N	Thanos_13	Tourikas
61	2021-07-31 22:01:03.85	\N	2021-07-31 22:01:03.85	\N	Thanos_14	Tourikas
62	2021-07-31 22:01:03.85	\N	2021-07-31 22:01:03.85	\N	Thanos_15	Tourikas
63	2021-07-31 22:01:03.85	\N	2021-07-31 22:01:03.85	\N	Thanos_16	Tourikas
64	2021-07-31 22:01:03.85	\N	2021-07-31 22:01:03.85	\N	Thanos_17	Tourikas
65	2021-07-31 22:01:03.85	\N	2021-07-31 22:01:03.85	\N	Thanos_18	Tourikas
66	2021-07-31 22:01:03.85	\N	2021-07-31 22:01:03.85	\N	Thanos_19	Tourikas
1	\N	\N	2021-08-01 01:29:22.195	\N	Thanos	Tourikas
2	\N	\N	2021-08-01 01:29:22.195	\N	Thanos	Tourikas
3	\N	\N	2021-08-01 01:29:22.195	\N	Thanos	Tourikas
4	\N	\N	2021-08-01 01:29:22.195	\N	Vasilis	Kortsimelidis
5	\N	\N	2021-08-01 01:29:22.195	\N	Vasilis	Kortsimelidis
6	\N	\N	2021-08-01 01:29:22.195	\N	Vasilis	Kortsimelidis
67	2021-08-01 01:29:22.521	\N	2021-08-01 01:29:22.521	\N	Thanos_0	Tourikas
68	2021-08-01 01:29:22.521	\N	2021-08-01 01:29:22.521	\N	Thanos_1	Tourikas
69	2021-08-01 01:29:22.521	\N	2021-08-01 01:29:22.521	\N	Thanos_2	Tourikas
70	2021-08-01 01:29:22.521	\N	2021-08-01 01:29:22.521	\N	Thanos_3	Tourikas
71	2021-08-01 01:29:22.521	\N	2021-08-01 01:29:22.521	\N	Thanos_4	Tourikas
72	2021-08-01 01:29:22.521	\N	2021-08-01 01:29:22.521	\N	Thanos_5	Tourikas
73	2021-08-01 01:29:22.521	\N	2021-08-01 01:29:22.521	\N	Thanos_6	Tourikas
74	2021-08-01 01:29:22.521	\N	2021-08-01 01:29:22.521	\N	Thanos_7	Tourikas
75	2021-08-01 01:29:22.521	\N	2021-08-01 01:29:22.521	\N	Thanos_8	Tourikas
76	2021-08-01 01:29:22.521	\N	2021-08-01 01:29:22.521	\N	Thanos_9	Tourikas
77	2021-08-01 01:29:22.521	\N	2021-08-01 01:29:22.521	\N	Thanos_10	Tourikas
78	2021-08-01 01:29:22.521	\N	2021-08-01 01:29:22.521	\N	Thanos_11	Tourikas
79	2021-08-01 01:29:22.521	\N	2021-08-01 01:29:22.521	\N	Thanos_12	Tourikas
80	2021-08-01 01:29:22.521	\N	2021-08-01 01:29:22.521	\N	Thanos_13	Tourikas
81	2021-08-01 01:29:22.521	\N	2021-08-01 01:29:22.521	\N	Thanos_14	Tourikas
82	2021-08-01 01:29:22.521	\N	2021-08-01 01:29:22.521	\N	Thanos_15	Tourikas
83	2021-08-01 01:29:22.521	\N	2021-08-01 01:29:22.521	\N	Thanos_16	Tourikas
84	2021-08-01 01:29:22.521	\N	2021-08-01 01:29:22.521	\N	Thanos_17	Tourikas
85	2021-08-01 01:29:22.521	\N	2021-08-01 01:29:22.521	\N	Thanos_18	Tourikas
86	2021-08-01 01:29:22.522	\N	2021-08-01 01:29:22.522	\N	Thanos_19	Tourikas
\.


--
-- Data for Name: skp_user_role_assoc; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_user_role_assoc (role_fk, user_fk) FROM stdin;
1	1
3	1
2	2
3	2
3	3
1	4
3	4
2	5
3	5
3	6
2	7
3	7
2	8
3	8
2	9
3	9
2	10
3	10
2	11
3	11
2	12
3	12
2	13
3	13
2	14
3	14
2	15
3	15
2	16
3	16
2	17
3	17
2	18
3	18
2	19
3	19
2	20
3	20
2	21
3	21
2	22
3	22
2	23
3	23
2	24
3	24
2	25
3	25
2	26
3	26
3	27
2	27
3	28
2	28
3	29
2	29
3	30
2	30
3	31
2	31
3	32
2	32
3	33
2	33
3	34
2	34
3	35
2	35
3	36
2	36
3	37
2	37
3	38
2	38
3	39
2	39
3	40
2	40
3	41
2	41
3	42
2	42
3	43
2	43
3	44
2	44
3	45
2	45
3	46
2	46
3	47
2	47
3	48
2	48
3	49
2	49
3	50
2	50
3	51
2	51
3	52
2	52
3	53
2	53
3	54
2	54
3	55
2	55
3	56
2	56
3	57
2	57
3	58
2	58
3	59
2	59
3	60
2	60
3	61
2	61
3	62
2	62
3	63
2	63
3	64
2	64
3	65
2	65
3	66
2	66
2	67
3	67
2	68
3	68
2	69
3	69
2	70
3	70
2	71
3	71
2	72
3	72
2	73
3	73
2	74
3	74
2	75
3	75
2	76
3	76
2	77
3	77
2	78
3	78
2	79
3	79
2	80
3	80
2	81
3	81
2	82
3	82
2	83
3	83
2	84
3	84
2	85
3	85
2	86
3	86
\.


--
-- Name: account_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.account_id_seq', 81, true);


--
-- Name: area_group_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.area_group_id_seq', 8, true);


--
-- Name: area_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.area_id_seq', 1, true);


--
-- Name: availability_config_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.availability_config_id_seq', 80, true);


--
-- Name: availability_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.availability_id_seq', 80, true);


--
-- Name: availability_item_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.availability_item_id_seq', 2400, true);


--
-- Name: email_template_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.email_template_id_seq', 3, true);


--
-- Name: email_translation_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.email_translation_id_seq', 3, true);


--
-- Name: file_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.file_id_seq', 1, true);


--
-- Name: language_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.language_id_seq', 2, true);


--
-- Name: licence_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.licence_id_seq', 14, true);


--
-- Name: order_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.order_id_seq', 1, false);


--
-- Name: payout_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.payout_id_seq', 1, false);


--
-- Name: permission_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.permission_id_seq', 1, false);


--
-- Name: qualification_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.qualification_id_seq', 14, true);


--
-- Name: review_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.review_id_seq', 1, false);


--
-- Name: role_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.role_id_seq', 3, true);


--
-- Name: tag_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.tag_id_seq', 4, true);


--
-- Name: user_details_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.user_details_id_seq', 86, true);


--
-- Name: user_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.user_id_seq', 86, true);


--
-- Name: skp_account_area_group_assoc skp_account_area_group_assoc_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_account_area_group_assoc
    ADD CONSTRAINT skp_account_area_group_assoc_pkey PRIMARY KEY (account_fk, area_group_fk);


--
-- Name: skp_account_language_assoc skp_account_language_assoc_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_account_language_assoc
    ADD CONSTRAINT skp_account_language_assoc_pkey PRIMARY KEY (account_fk, language_fk);


--
-- Name: skp_account skp_account_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_account
    ADD CONSTRAINT skp_account_pkey PRIMARY KEY (id);


--
-- Name: skp_account_review_assoc skp_account_review_assoc_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_account_review_assoc
    ADD CONSTRAINT skp_account_review_assoc_pkey PRIMARY KEY (account_fk, review_fk);


--
-- Name: skp_account_tag_assoc skp_account_tag_assoc_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_account_tag_assoc
    ADD CONSTRAINT skp_account_tag_assoc_pkey PRIMARY KEY (account_fk, tag_fk);


--
-- Name: skp_account_type_assoc skp_account_type_assoc_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_account_type_assoc
    ADD CONSTRAINT skp_account_type_assoc_pkey PRIMARY KEY (account_fk, type);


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
-- Name: skp_availability_config skp_availability_config_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_availability_config
    ADD CONSTRAINT skp_availability_config_pkey PRIMARY KEY (id);


--
-- Name: skp_availability_item skp_availability_item_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_availability_item
    ADD CONSTRAINT skp_availability_item_pkey PRIMARY KEY (id);


--
-- Name: skp_availability skp_availability_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_availability
    ADD CONSTRAINT skp_availability_pkey PRIMARY KEY (id);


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
-- Name: skp_file_account_assoc skp_file_account_assoc_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_file_account_assoc
    ADD CONSTRAINT skp_file_account_assoc_pkey PRIMARY KEY (account_fk, file_fk);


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
-- Name: skp_licence skp_licence_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_licence
    ADD CONSTRAINT skp_licence_pkey PRIMARY KEY (id);


--
-- Name: skp_licence_type_assoc skp_licence_type_assoc_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_licence_type_assoc
    ADD CONSTRAINT skp_licence_type_assoc_pkey PRIMARY KEY (account_fk, type);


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
-- Name: skp_permission skp_permission_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_permission
    ADD CONSTRAINT skp_permission_pkey PRIMARY KEY (id);


--
-- Name: skp_qualification skp_qualification_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_qualification
    ADD CONSTRAINT skp_qualification_pkey PRIMARY KEY (id);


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
-- Name: skp_user_account_assoc skp_user_account_assoc_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_user_account_assoc
    ADD CONSTRAINT skp_user_account_assoc_pkey PRIMARY KEY (account_fk, user_fk);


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
-- Name: account_area_group_assoc_account_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX account_area_group_assoc_account_fk_idx ON public.skp_account_area_group_assoc USING btree (account_fk);


--
-- Name: account_area_group_assoc_area_group_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX account_area_group_assoc_area_group_fk_idx ON public.skp_account_area_group_assoc USING btree (area_group_fk);


--
-- Name: account_area_group_assoc_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX account_area_group_assoc_idx ON public.skp_account_area_group_assoc USING btree (account_fk, area_group_fk);


--
-- Name: account_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX account_id_idx ON public.skp_account USING btree (id);


--
-- Name: account_language_assoc_account_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX account_language_assoc_account_fk_idx ON public.skp_account_language_assoc USING btree (account_fk);


--
-- Name: account_language_assoc_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX account_language_assoc_idx ON public.skp_account_language_assoc USING btree (account_fk, language_fk);


--
-- Name: account_language_assoc_language_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX account_language_assoc_language_fk_idx ON public.skp_account_language_assoc USING btree (language_fk);


--
-- Name: account_review_assoc_account_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX account_review_assoc_account_fk_idx ON public.skp_account_review_assoc USING btree (account_fk);


--
-- Name: account_review_assoc_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX account_review_assoc_id_idx ON public.skp_account_review_assoc USING btree (account_fk, review_fk);


--
-- Name: account_review_assoc_review_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX account_review_assoc_review_fk_idx ON public.skp_account_review_assoc USING btree (review_fk);


--
-- Name: account_tag_assoc_account_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX account_tag_assoc_account_fk_idx ON public.skp_account_tag_assoc USING btree (account_fk);


--
-- Name: account_tag_assoc_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX account_tag_assoc_id_idx ON public.skp_account_tag_assoc USING btree (account_fk, tag_fk);


--
-- Name: account_tag_assoc_tag_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX account_tag_assoc_tag_fk_idx ON public.skp_account_tag_assoc USING btree (tag_fk);


--
-- Name: account_type_assoc_account_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX account_type_assoc_account_fk_idx ON public.skp_account_type_assoc USING btree (account_fk);


--
-- Name: account_type_assoc_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX account_type_assoc_idx ON public.skp_account_type_assoc USING btree (account_fk);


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
-- Name: availability_availability_config_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX availability_availability_config_fk_idx ON public.skp_availability USING btree (availability_config_fk);


--
-- Name: availability_config_account_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX availability_config_account_fk_idx ON public.skp_availability_config USING btree (account_fk);


--
-- Name: availability_config_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX availability_config_id_idx ON public.skp_availability_config USING btree (id);


--
-- Name: availability_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX availability_id_idx ON public.skp_availability USING btree (id);


--
-- Name: availability_item_availability_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX availability_item_availability_fk_idx ON public.skp_availability_item USING btree (availability_fk);


--
-- Name: availability_item_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX availability_item_id_idx ON public.skp_availability_item USING btree (id);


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
-- Name: file_account_assoc_account_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX file_account_assoc_account_fk_idx ON public.skp_file_account_assoc USING btree (account_fk);


--
-- Name: file_account_assoc_file_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX file_account_assoc_file_fk_idx ON public.skp_file_account_assoc USING btree (file_fk);


--
-- Name: file_account_assoc_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX file_account_assoc_idx ON public.skp_file_account_assoc USING btree (file_fk, account_fk);


--
-- Name: file_account_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX file_account_fk_idx ON public.skp_file USING btree (account_fk);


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
-- Name: licence_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX licence_id_idx ON public.skp_licence USING btree (id);


--
-- Name: licence_type_assoc_account_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX licence_type_assoc_account_fk_idx ON public.skp_licence_type_assoc USING btree (account_fk);


--
-- Name: order_account_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX order_account_fk_idx ON public.skp_order USING btree (account_fk);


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
-- Name: permission_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX permission_id_idx ON public.skp_permission USING btree (id);


--
-- Name: qualification_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX qualification_id_idx ON public.skp_qualification USING btree (id);


--
-- Name: qualification_licence_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX qualification_licence_fk_idx ON public.skp_qualification USING btree (licence_fk);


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
-- Name: tag_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX tag_id_idx ON public.skp_tag USING btree (id);


--
-- Name: user_account_assoc_account_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX user_account_assoc_account_fk_idx ON public.skp_user_account_assoc USING btree (account_fk);


--
-- Name: user_account_assoc_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX user_account_assoc_idx ON public.skp_user_account_assoc USING btree (user_fk, account_fk);


--
-- Name: user_account_assoc_user_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX user_account_assoc_user_fk_idx ON public.skp_user_account_assoc USING btree (user_fk);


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
-- Name: skp_account_language_assoc fk1fr706t2oq72c8jp43t0pt1h7; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_account_language_assoc
    ADD CONSTRAINT fk1fr706t2oq72c8jp43t0pt1h7 FOREIGN KEY (language_fk) REFERENCES public.skp_language(id);


--
-- Name: skp_file fk5nohphyaqjp4lg7sdjqtbw687; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_file
    ADD CONSTRAINT fk5nohphyaqjp4lg7sdjqtbw687 FOREIGN KEY (account_fk) REFERENCES public.skp_account(id);


--
-- Name: skp_file_account_assoc fk6jr2vt3mj09o5nw0kn2nxc2r9; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_file_account_assoc
    ADD CONSTRAINT fk6jr2vt3mj09o5nw0kn2nxc2r9 FOREIGN KEY (account_fk) REFERENCES public.skp_account(id);


--
-- Name: skp_user_account_assoc fk7cftq0su30wf3v1eafislb70b; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_user_account_assoc
    ADD CONSTRAINT fk7cftq0su30wf3v1eafislb70b FOREIGN KEY (user_fk) REFERENCES public.skp_user(id);


--
-- Name: skp_account_language_assoc fk7yj7b6d5pb7tb7bwxi8e79wl9; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_account_language_assoc
    ADD CONSTRAINT fk7yj7b6d5pb7tb7bwxi8e79wl9 FOREIGN KEY (account_fk) REFERENCES public.skp_account(id);


--
-- Name: skp_file_account_assoc fk84fi8sw88d92qkgbaycunndnm; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_file_account_assoc
    ADD CONSTRAINT fk84fi8sw88d92qkgbaycunndnm FOREIGN KEY (file_fk) REFERENCES public.skp_file(id);


--
-- Name: skp_file_user_assoc fk8mbatxl2cqfu874rb1r2w2li4; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_file_user_assoc
    ADD CONSTRAINT fk8mbatxl2cqfu874rb1r2w2li4 FOREIGN KEY (user_fk) REFERENCES public.skp_user(id);


--
-- Name: skp_account_review_assoc fk936tbr002s1iw6qyg936j61ir; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_account_review_assoc
    ADD CONSTRAINT fk936tbr002s1iw6qyg936j61ir FOREIGN KEY (review_fk) REFERENCES public.skp_review(id);


--
-- Name: skp_review fka1o88f01s1njvyhbf99e8v1cx; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_review
    ADD CONSTRAINT fka1o88f01s1njvyhbf99e8v1cx FOREIGN KEY (user_fk) REFERENCES public.skp_user(id);


--
-- Name: skp_account_tag_assoc fkcff08vbi9v389w727s55pr0nv; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_account_tag_assoc
    ADD CONSTRAINT fkcff08vbi9v389w727s55pr0nv FOREIGN KEY (tag_fk) REFERENCES public.skp_tag(id);


--
-- Name: skp_file fkcmpkqmr8c29489e3jvqpuetim; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_file
    ADD CONSTRAINT fkcmpkqmr8c29489e3jvqpuetim FOREIGN KEY (user_details_fk) REFERENCES public.skp_user_details(id);


--
-- Name: skp_availability fkcmya6ch1wq9ydoktuybmevw6l; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_availability
    ADD CONSTRAINT fkcmya6ch1wq9ydoktuybmevw6l FOREIGN KEY (availability_config_fk) REFERENCES public.skp_availability_config(id);


--
-- Name: skp_email_translation fkcti4dkymgln6u5qskev33tbr0; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_email_translation
    ADD CONSTRAINT fkcti4dkymgln6u5qskev33tbr0 FOREIGN KEY (email_template_fk) REFERENCES public.skp_email_template(id);


--
-- Name: skp_payout_option fkde94wbsc5k0r0vwkqu77pnsf4; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_payout_option
    ADD CONSTRAINT fkde94wbsc5k0r0vwkqu77pnsf4 FOREIGN KEY (user_fk) REFERENCES public.skp_user(id);


--
-- Name: skp_licence_type_assoc fkeog9ir0bpqmhc3cby6k28d75v; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_licence_type_assoc
    ADD CONSTRAINT fkeog9ir0bpqmhc3cby6k28d75v FOREIGN KEY (account_fk) REFERENCES public.skp_account(id);


--
-- Name: skp_file_user_assoc fkeyerval5djdtffslinu9coysw; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_file_user_assoc
    ADD CONSTRAINT fkeyerval5djdtffslinu9coysw FOREIGN KEY (file_fk) REFERENCES public.skp_file(id);


--
-- Name: skp_availability_config fkf6es12vnsxc49ah5e8nel07n0; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_availability_config
    ADD CONSTRAINT fkf6es12vnsxc49ah5e8nel07n0 FOREIGN KEY (account_fk) REFERENCES public.skp_account(id);


--
-- Name: skp_account_area_group_assoc fkhhh2vigf17wb72pvyj70al6wl; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_account_area_group_assoc
    ADD CONSTRAINT fkhhh2vigf17wb72pvyj70al6wl FOREIGN KEY (area_group_fk) REFERENCES public.skp_area_group(id);


--
-- Name: skp_availability_item fkim1dbhjem4n7q272chy13equ4; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_availability_item
    ADD CONSTRAINT fkim1dbhjem4n7q272chy13equ4 FOREIGN KEY (availability_fk) REFERENCES public.skp_availability(id);


--
-- Name: skp_role_permission_assoc fkionuxn4g1265cdevbke36lk56; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_role_permission_assoc
    ADD CONSTRAINT fkionuxn4g1265cdevbke36lk56 FOREIGN KEY (role_fk) REFERENCES public.skp_role(id);


--
-- Name: skp_order fkje9u05ev6nm5irwpd4n9xeovr; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_order
    ADD CONSTRAINT fkje9u05ev6nm5irwpd4n9xeovr FOREIGN KEY (account_fk) REFERENCES public.skp_account(id);


--
-- Name: skp_qualification fkk76weemf9xf8gbfxmgybxhd51; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_qualification
    ADD CONSTRAINT fkk76weemf9xf8gbfxmgybxhd51 FOREIGN KEY (account_fk) REFERENCES public.skp_account(id);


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
-- Name: skp_account_review_assoc fklxqc6nsiqti5q7ee0nme8o7xs; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_account_review_assoc
    ADD CONSTRAINT fklxqc6nsiqti5q7ee0nme8o7xs FOREIGN KEY (account_fk) REFERENCES public.skp_account(id);


--
-- Name: skp_qualification fkmnc72sgr892hjua09a8wn2swr; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_qualification
    ADD CONSTRAINT fkmnc72sgr892hjua09a8wn2swr FOREIGN KEY (licence_fk) REFERENCES public.skp_licence(id);


--
-- Name: skp_area fknfplkr6scvb24e04604mrd2ym; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_area
    ADD CONSTRAINT fknfplkr6scvb24e04604mrd2ym FOREIGN KEY (area_group_fk) REFERENCES public.skp_area_group(id);


--
-- Name: skp_account_tag_assoc fkoi444ju042y9wvr3ml6us0dya; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_account_tag_assoc
    ADD CONSTRAINT fkoi444ju042y9wvr3ml6us0dya FOREIGN KEY (account_fk) REFERENCES public.skp_account(id);


--
-- Name: skp_user fkonf56vyany90yfgpa7w2hrin1; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_user
    ADD CONSTRAINT fkonf56vyany90yfgpa7w2hrin1 FOREIGN KEY (user_details_fk) REFERENCES public.skp_user_details(id);


--
-- Name: skp_account_area_group_assoc fkq7846nnn7bvwne81b819i7alj; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_account_area_group_assoc
    ADD CONSTRAINT fkq7846nnn7bvwne81b819i7alj FOREIGN KEY (account_fk) REFERENCES public.skp_account(id);


--
-- Name: skp_account_type_assoc fkqnpa8qo7rkpkmc3tuuby1a2g9; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_account_type_assoc
    ADD CONSTRAINT fkqnpa8qo7rkpkmc3tuuby1a2g9 FOREIGN KEY (account_fk) REFERENCES public.skp_account(id);


--
-- Name: skp_order fks4g0mtfn9rds1lw8d8wyidqon; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_order
    ADD CONSTRAINT fks4g0mtfn9rds1lw8d8wyidqon FOREIGN KEY (user_fk) REFERENCES public.skp_user(id);


--
-- Name: skp_user_account_assoc fks92g00llci2a7yqjrs82xwo6; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_user_account_assoc
    ADD CONSTRAINT fks92g00llci2a7yqjrs82xwo6 FOREIGN KEY (account_fk) REFERENCES public.skp_account(id);


--
-- PostgreSQL database dump complete
--

