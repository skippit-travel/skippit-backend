CREATE TABLE skp_provider_gate (
    account varchar(255) PRIMARY KEY,
    holder varchar(255),
    lease_until timestamp(6) without time zone
);

CREATE TABLE skp_provider_gate_waiter (
    id varchar(255) PRIMARY KEY,
    account varchar(255) NOT NULL,
    expires_at timestamp(6) without time zone NOT NULL
);

CREATE INDEX skp_provider_gate_waiter_account_idx ON skp_provider_gate_waiter (account, expires_at);

ALTER TABLE skp_import_run
    ADD COLUMN kind varchar(255) NOT NULL DEFAULT 'FLEET' CHECK (kind IN ('CATALOGUE', 'FLEET', 'OCCUPANCY')),
    ADD COLUMN run_trigger varchar(255) NOT NULL DEFAULT 'MANUAL' CHECK (run_trigger IN ('MANUAL', 'SCHEDULED', 'REPROCESS')),
    ADD COLUMN outcome varchar(255) NOT NULL DEFAULT 'COMPLETE' CHECK (outcome IN ('COMPLETE', 'FAILED')),
    ADD COLUMN failure text,
    ADD COLUMN finished_at timestamp(6) without time zone;

ALTER TABLE skp_import_run ALTER COLUMN kind DROP DEFAULT;
ALTER TABLE skp_import_run ALTER COLUMN run_trigger DROP DEFAULT;
ALTER TABLE skp_import_run ALTER COLUMN outcome DROP DEFAULT;

CREATE SEQUENCE skp_import_scope_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE skp_import_scope (
    id bigint PRIMARY KEY,
    inserted_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    status varchar(255),
    connection_fk bigint NOT NULL REFERENCES skp_provider_connection (id) ON DELETE CASCADE,
    kind varchar(255) NOT NULL CHECK (kind IN ('CATALOGUE', 'FLEET', 'OCCUPANCY')),
    scope varchar(255) NOT NULL,
    last_attempt_at timestamp(6) without time zone,
    last_success_at timestamp(6) without time zone,
    failure text,
    failed_at timestamp(6) without time zone,
    records integer NOT NULL DEFAULT 0,
    accept_loss boolean NOT NULL DEFAULT false,
    outcomes jsonb NOT NULL DEFAULT '{}',
    CONSTRAINT skp_import_scope_key UNIQUE (connection_fk, kind, scope)
);

CREATE SEQUENCE skp_supplier_record_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE skp_supplier_record (
    id bigint PRIMARY KEY,
    connection_fk bigint NOT NULL REFERENCES skp_provider_connection (id) ON DELETE CASCADE,
    kind varchar(255) NOT NULL,
    scope varchar(255) NOT NULL,
    external_key varchar(255) NOT NULL CHECK (external_key <> ''),
    payload jsonb NOT NULL,
    run_fk bigint REFERENCES skp_import_run (id) ON DELETE SET NULL,
    retrieved_at timestamp(6) without time zone NOT NULL,
    retired_at timestamp(6) without time zone,
    outcome varchar(255),
    outcome_detail text,
    CONSTRAINT skp_supplier_record_key UNIQUE (connection_fk, kind, scope, external_key)
);

CREATE INDEX skp_supplier_record_kind_idx ON skp_supplier_record (connection_fk, kind, scope) WHERE retired_at IS NULL;

CREATE SEQUENCE skp_operator_base_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE skp_operator_base (
    id bigint PRIMARY KEY,
    inserted_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    status varchar(255) NOT NULL,
    operator_fk bigint NOT NULL REFERENCES skp_operator (id),
    place_fk bigint REFERENCES skp_place (id),
    check_in_time timestamp(6) without time zone,
    check_out_time timestamp(6) without time zone,
    latitude double precision,
    longitude double precision,
    return_note jsonb
);

CREATE INDEX skp_operator_base_operator_idx ON skp_operator_base (operator_fk);
CREATE INDEX skp_operator_base_place_idx ON skp_operator_base (place_fk);

ALTER TABLE skp_external_ref
    ADD COLUMN country_fk bigint REFERENCES skp_country (id),
    ADD COLUMN place_fk bigint REFERENCES skp_place (id),
    ADD COLUMN base_fk bigint REFERENCES skp_operator_base (id) ON DELETE CASCADE,
    ADD COLUMN excluded boolean NOT NULL DEFAULT false,
    ADD COLUMN reviewed boolean NOT NULL DEFAULT false,
    ADD COLUMN evidence text,
    ADD COLUMN fingerprint text,
    DROP CONSTRAINT skp_external_ref_kind_check,
    DROP CONSTRAINT skp_external_ref_target_check,
    ADD CONSTRAINT skp_external_ref_kind_check CHECK (kind IN ('VESSEL', 'OPERATOR', 'COUNTRY', 'REGION', 'LOCATION', 'BASE')),
    ADD CONSTRAINT skp_external_ref_target_check CHECK (
        (kind = 'VESSEL' AND vessel_fk IS NOT NULL AND operator_fk IS NULL AND country_fk IS NULL AND place_fk IS NULL AND base_fk IS NULL)
        OR (kind = 'OPERATOR' AND operator_fk IS NOT NULL AND vessel_fk IS NULL AND country_fk IS NULL AND place_fk IS NULL AND base_fk IS NULL)
        OR (kind = 'COUNTRY' AND vessel_fk IS NULL AND operator_fk IS NULL AND place_fk IS NULL AND base_fk IS NULL AND (country_fk IS NOT NULL OR excluded))
        OR (kind IN ('REGION', 'LOCATION') AND vessel_fk IS NULL AND operator_fk IS NULL AND country_fk IS NULL AND base_fk IS NULL AND (place_fk IS NOT NULL OR excluded))
        OR (kind = 'BASE' AND base_fk IS NOT NULL AND vessel_fk IS NULL AND operator_fk IS NULL AND country_fk IS NULL AND place_fk IS NULL)
    );

CREATE INDEX skp_external_ref_place_idx ON skp_external_ref (place_fk);

INSERT INTO skp_external_ref (id, inserted_at, updated_at, status, connection_fk, kind, scope, external_key, place_fk, reviewed, evidence)
SELECT nextval('skp_external_ref_seq'), now(), now(), 'ACTIVE', connection.id, 'LOCATION', '', mapping.external_location_id::text, mapping.place_fk, true, 'Linked by an admin before supplier review'
FROM skp_place_mapping mapping
CROSS JOIN skp_provider_connection connection
WHERE mapping.source = 'NAUSYS' AND connection.provider = 'NAUSYS' AND connection.account = 'default';

DROP TABLE skp_place_mapping;
DROP TABLE nss_location;
DROP TABLE skp_nausys_sync;

CREATE SEQUENCE skp_place_review_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE skp_place_review (
    id bigint PRIMARY KEY,
    inserted_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    status varchar(255) NOT NULL CHECK (status IN ('ACTIVE', 'DISABLED')),
    connection_fk bigint NOT NULL REFERENCES skp_provider_connection (id) ON DELETE CASCADE,
    kind varchar(255) NOT NULL CHECK (kind IN ('COUNTRY', 'REGION', 'LOCATION')),
    external_key varchar(255) NOT NULL,
    reason varchar(255) NOT NULL,
    detail text NOT NULL,
    supplier_name text,
    fingerprint text,
    country_fk bigint REFERENCES skp_country (id),
    region_fk bigint REFERENCES skp_place (id),
    candidates jsonb NOT NULL DEFAULT '[]',
    affected jsonb NOT NULL DEFAULT '[]',
    resolution text,
    resolved_by_fk bigint REFERENCES skp_user (id),
    resolved_at timestamp(6) without time zone,
    CONSTRAINT skp_place_review_key UNIQUE (connection_fk, kind, external_key)
);

ALTER TABLE skp_yacht_schedule
    ADD COLUMN base_fk bigint REFERENCES skp_operator_base (id),
    ADD COLUMN min_nights integer CHECK (min_nights > 0),
    ADD COLUMN weekly_rates boolean NOT NULL DEFAULT false;

ALTER TABLE skp_vessel_occupancy
    ADD COLUMN scope varchar(255),
    ADD COLUMN external_id varchar(255),
    ADD COLUMN kind varchar(255),
    ADD COLUMN check_in_time timestamp(6) without time zone,
    ADD COLUMN check_out_time timestamp(6) without time zone,
    ADD COLUMN option_expires_at timestamp(6) without time zone,
    ADD COLUMN retrieved_at timestamp(6) without time zone;

CREATE INDEX skp_vessel_occupancy_scope_idx ON skp_vessel_occupancy (connection_fk, scope);

ALTER TABLE skp_quote
    ADD COLUMN base_fk bigint REFERENCES skp_operator_base (id),
    ADD COLUMN check_in_time timestamp(6) without time zone,
    ADD COLUMN check_out_time timestamp(6) without time zone,
    ADD COLUMN live boolean NOT NULL DEFAULT false,
    ADD COLUMN breakdown jsonb,
    ADD COLUMN supplier_terms jsonb;

ALTER TABLE skp_booking
    ADD COLUMN base_fk bigint REFERENCES skp_operator_base (id),
    ADD COLUMN check_in_time timestamp(6) without time zone,
    ADD COLUMN check_out_time timestamp(6) without time zone,
    ADD COLUMN breakdown jsonb,
    ADD COLUMN supplier_status varchar(255),
    ADD COLUMN supplier_deadline timestamp(6) without time zone,
    ADD COLUMN supplier_task text,
    ADD COLUMN supplier_evidence text,
    ADD COLUMN supplier_checked_at timestamp(6) without time zone,
    ADD COLUMN supplier_cancellation_acknowledged_by_fk bigint REFERENCES skp_user (id),
    ADD COLUMN supplier_cancellation_acknowledged_at timestamp(6) without time zone;

CREATE INDEX skp_booking_supplier_status_idx ON skp_booking (supplier_status) WHERE supplier_status IS NOT NULL;

CREATE TABLE skp_supplier_operation (
    id uuid PRIMARY KEY,
    inserted_at timestamp(6) without time zone NOT NULL,
    updated_at timestamp(6) without time zone NOT NULL,
    booking_fk bigint NOT NULL REFERENCES skp_booking (id),
    kind varchar(255) NOT NULL CHECK (kind IN ('HOLD', 'CAPTURE', 'CONFIRM', 'RELEASE', 'COMPANION_CAPTURE')),
    state varchar(255) NOT NULL CHECK (state IN ('PENDING', 'SUCCEEDED', 'FAILED', 'UNKNOWN')),
    attempts integer NOT NULL DEFAULT 0,
    detail text
);

CREATE INDEX skp_supplier_operation_booking_idx ON skp_supplier_operation (booking_fk, inserted_at);

ALTER TABLE skp_nausys_reservation
    ADD COLUMN yacht_id bigint,
    ADD COLUMN period_from varchar(255),
    ADD COLUMN period_to varchar(255),
    ADD COLUMN location_from_id bigint,
    ADD COLUMN location_to_id bigint,
    ADD COLUMN client_price numeric(12, 2),
    ADD COLUMN reservation_currency varchar(3),
    ADD COLUMN checked_at timestamp(6) without time zone;
