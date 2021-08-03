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
-- Name: profile_qualification_assoc_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.profile_qualification_assoc_id_seq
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
    user_details_fk bigint,
    original_content_type character varying(255)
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
-- Name: skp_profile_qualification_assoc; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.skp_profile_qualification_assoc (
    id bigint NOT NULL,
    other character varying(255),
    qualification_fk bigint,
    account_fk bigint
);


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
\.


--
-- Data for Name: skp_account_area_group_assoc; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_account_area_group_assoc (account_fk, area_group_fk) FROM stdin;
\.


--
-- Data for Name: skp_account_language_assoc; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_account_language_assoc (account_fk, language_fk) FROM stdin;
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
\.


--
-- Data for Name: skp_account_type_assoc; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_account_type_assoc (account_fk, type) FROM stdin;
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
\.


--
-- Data for Name: skp_availability_config; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_availability_config (id, inserted_at, status, updated_at, max_days, min_days, require_approval, account_fk) FROM stdin;
\.


--
-- Data for Name: skp_availability_item; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_availability_item (id, inserted_at, status, updated_at, date, availability_fk) FROM stdin;
\.


--
-- Data for Name: skp_email_template; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_email_template (id, inserted_at, status, updated_at, event, test_email, test_locale, test_params) FROM stdin;
1	\N	ACTIVE	2021-08-01 01:29:22.426	REGISTER	\N	\N	\N
2	\N	ACTIVE	2021-08-01 01:29:22.426	PASSWORD_FORGOT	\N	\N	\N
3	\N	ACTIVE	2021-08-01 01:29:22.426	PASSWORD_CHANGE	\N	\N	\N
\.


--
-- Data for Name: skp_email_translation; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_email_translation (id, inserted_at, status, updated_at, body, locale, subject, email_template_fk) FROM stdin;
1	\N	ACTIVE	\N	<p>To verify your e-mail address, please click the link below:</p>\n<a th:href="${confirmationLink}">Verify</a>	en	Verify email	1
2	\N	ACTIVE	\N	<span th:text="|Dear ${firstName},|"></span>\n<p>follow the link below to change your password:</p>\n<a th:href="${changePasswordLink}">Change password</a>\n<p>If it wasn't you, please ignore this email.</p>	en	Forgot Password	2
3	\N	ACTIVE	\N	<span th:text="'Dear ' + ${firstName} + ','"></span>\n<p>Your password was successfully changed.</p>	en	Password changed	3
\.


--
-- Data for Name: skp_file; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_file (id, inserted_at, status, updated_at, alt, caption, content_type, filename, original_filename, original_size, upload_type, account_fk, user_details_fk, original_content_type) FROM stdin;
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
1	\N	ACTIVE	2021-08-01 01:29:21.889	lang.english	English	EN
2	\N	ACTIVE	2021-08-01 01:29:21.889	lang.greek	Greek	GR
\.


--
-- Data for Name: skp_licence_type_assoc; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_licence_type_assoc (account_fk, type) FROM stdin;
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
-- Data for Name: skp_profile_qualification_assoc; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_profile_qualification_assoc (id, other, qualification_fk, account_fk) FROM stdin;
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
1	\N	ACTIVE	2021-08-01 01:29:22.292	\N	thanos.tourik@gmail.com	\N	\N	\N	\N	{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2	\N	\N	\N	\N	2021-08-01 00:00:00	1
\.


--
-- Data for Name: skp_user_account_assoc; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_user_account_assoc (account_fk, user_fk) FROM stdin;
\.


--
-- Data for Name: skp_user_details; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_user_details (id, inserted_at, status, updated_at, birthdate, first_name, last_name) FROM stdin;
1	\N	ACTIVE	2021-08-01 01:29:22.195	\N	Thanos	Tourikas
\.


--
-- Data for Name: skp_user_role_assoc; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.skp_user_role_assoc (role_fk, user_fk) FROM stdin;
1	1
\.


--
-- Name: account_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.account_id_seq', 1, true);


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

SELECT pg_catalog.setval('public.availability_config_id_seq', 1, true);


--
-- Name: availability_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.availability_id_seq', 1, true);


--
-- Name: availability_item_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.availability_item_id_seq', 1, true);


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
-- Name: profile_qualification_assoc_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.profile_qualification_assoc_id_seq', 1, false);


--
-- Name: qualification_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.qualification_id_seq', 22, true);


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

SELECT pg_catalog.setval('public.user_details_id_seq', 1, true);


--
-- Name: user_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.user_id_seq', 1, true);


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
-- Name: skp_profile_qualification_assoc skp_profile_qualification_assoc_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_profile_qualification_assoc
    ADD CONSTRAINT skp_profile_qualification_assoc_pkey PRIMARY KEY (id);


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
-- Name: profile_qualification_assoc_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX profile_qualification_assoc_id_idx ON public.skp_profile_qualification_assoc USING btree (id);


--
-- Name: profile_qualification_assoc_qualification_fk_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX profile_qualification_assoc_qualification_fk_idx ON public.skp_profile_qualification_assoc USING btree (qualification_fk);


--
-- Name: qualification_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX qualification_id_idx ON public.skp_qualification USING btree (id);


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
-- Name: skp_profile_qualification_assoc fkbosv4av6u3d6sli1hhtuotkck; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_profile_qualification_assoc
    ADD CONSTRAINT fkbosv4av6u3d6sli1hhtuotkck FOREIGN KEY (qualification_fk) REFERENCES public.skp_qualification(id);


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
-- Name: skp_profile_qualification_assoc fkl52udn59cw2qdh6myoct0jnm1; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_profile_qualification_assoc
    ADD CONSTRAINT fkl52udn59cw2qdh6myoct0jnm1 FOREIGN KEY (account_fk) REFERENCES public.skp_account(id);


--
-- Name: skp_account_review_assoc fklxqc6nsiqti5q7ee0nme8o7xs; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.skp_account_review_assoc
    ADD CONSTRAINT fklxqc6nsiqti5q7ee0nme8o7xs FOREIGN KEY (account_fk) REFERENCES public.skp_account(id);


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

