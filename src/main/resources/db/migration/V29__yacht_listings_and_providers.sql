CREATE SEQUENCE skp_provider_connection_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE skp_provider_connection (
    id bigint PRIMARY KEY,
    inserted_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    status varchar(255) NOT NULL CHECK (status IN ('ACTIVE', 'DISABLED')),
    provider varchar(255) NOT NULL CHECK (provider IN ('NAUSYS', 'LOCAL')),
    name text NOT NULL CHECK (name <> ''),
    account varchar(255) NOT NULL,
    owner_fk bigint REFERENCES skp_user (id),
    can_import boolean NOT NULL,
    can_sync boolean NOT NULL,
    can_book boolean NOT NULL,
    failure text,
    failed_at timestamp(6) without time zone,
    read_at timestamp(6) without time zone,
    CONSTRAINT skp_provider_connection_failure_check CHECK ((failure IS NULL) = (failed_at IS NULL))
);

INSERT INTO skp_provider_connection (id, inserted_at, updated_at, status, provider, name, account, can_import, can_sync, can_book)
VALUES (nextval('skp_provider_connection_seq'), now(), now(), 'ACTIVE', 'NAUSYS', 'Nausys', 'default', true, true, true);

CREATE SEQUENCE skp_operator_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE skp_operator (
    id bigint PRIMARY KEY,
    inserted_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    status varchar(255) NOT NULL,
    name text NOT NULL,
    phone text,
    email text
);

CREATE SEQUENCE skp_vessel_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE skp_vessel (
    id bigint PRIMARY KEY,
    inserted_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    status varchar(255) NOT NULL,
    name text NOT NULL,
    model_fk bigint REFERENCES ycht_model (id),
    sail_type_fk bigint REFERENCES ycht_sail_type (id),
    steering_type_fk bigint REFERENCES ycht_steering_type (id),
    draught real,
    engine_power real,
    genoa_type_id bigint,
    fuel_tank integer,
    water_tank integer,
    wc integer,
    cabins integer,
    berths integer
);

CREATE INDEX skp_vessel_name_idx ON skp_vessel (lower(name));

CREATE TABLE skp_vessel_equipment (
    vessel_fk bigint NOT NULL REFERENCES skp_vessel (id) ON DELETE CASCADE,
    equipment_fk bigint NOT NULL REFERENCES ycht_equipment (id),
    quantity integer,
    PRIMARY KEY (vessel_fk, equipment_fk)
);

CREATE SEQUENCE skp_external_ref_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE skp_external_ref (
    id bigint PRIMARY KEY,
    inserted_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    status varchar(255),
    connection_fk bigint NOT NULL REFERENCES skp_provider_connection (id),
    kind varchar(255) NOT NULL CHECK (kind IN ('VESSEL', 'OPERATOR')),
    scope varchar(255) NOT NULL,
    external_key varchar(255) NOT NULL CHECK (external_key <> ''),
    vessel_fk bigint REFERENCES skp_vessel (id) ON DELETE CASCADE,
    operator_fk bigint REFERENCES skp_operator (id) ON DELETE CASCADE,
    CONSTRAINT skp_external_ref_key UNIQUE (connection_fk, kind, scope, external_key),
    CONSTRAINT skp_external_ref_target_check CHECK (
        (kind = 'VESSEL' AND vessel_fk IS NOT NULL AND operator_fk IS NULL)
        OR (kind = 'OPERATOR' AND operator_fk IS NOT NULL AND vessel_fk IS NULL)
    )
);

CREATE UNIQUE INDEX skp_external_ref_vessel_key ON skp_external_ref (connection_fk, vessel_fk) WHERE vessel_fk IS NOT NULL;
CREATE INDEX skp_external_ref_operator_idx ON skp_external_ref (operator_fk);

CREATE SEQUENCE skp_import_run_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE skp_import_run (
    id bigint PRIMARY KEY,
    inserted_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    status varchar(255),
    connection_fk bigint NOT NULL REFERENCES skp_provider_connection (id),
    mode varchar(255) NOT NULL CHECK (mode IN ('ONCE', 'SYNC')),
    scope varchar(255) NOT NULL,
    received integer NOT NULL,
    created integer NOT NULL,
    updated integer NOT NULL,
    held integer NOT NULL,
    withdrawn integer NOT NULL,
    skipped integer NOT NULL
);

CREATE INDEX skp_import_run_connection_idx ON skp_import_run (connection_fk, inserted_at);

ALTER TABLE nss_charter_company ADD COLUMN operator_id bigint;
UPDATE nss_charter_company SET operator_id = nextval('skp_operator_seq');

INSERT INTO skp_operator (id, inserted_at, updated_at, status, name, phone, email)
SELECT operator_id, inserted_at, now(), 'ACTIVE', coalesce(name, 'Charter company ' || nausys_id), phone, email
FROM nss_charter_company;

INSERT INTO skp_external_ref (id, inserted_at, updated_at, status, connection_fk, kind, scope, external_key, operator_fk)
SELECT nextval('skp_external_ref_seq'), now(), now(), 'ACTIVE', connection.id, 'OPERATOR', '', company.nausys_id::text, company.operator_id
FROM nss_charter_company company
CROSS JOIN skp_provider_connection connection
WHERE connection.provider = 'NAUSYS';

ALTER TABLE skp_yacht ADD COLUMN vessel_fk bigint;
UPDATE skp_yacht SET vessel_fk = nextval('skp_vessel_seq');

INSERT INTO skp_vessel (id, inserted_at, updated_at, status, name, model_fk, sail_type_fk, steering_type_fk, draught, engine_power,
                        genoa_type_id, fuel_tank, water_tank, wc, cabins, berths)
SELECT yacht.vessel_fk, product.inserted_at, now(), 'ACTIVE', coalesce(nullif(yacht.name, ''), 'Yacht ' || yacht.id), yacht.model_fk,
       yacht.sail_type_fk, yacht.steering_type_fk, yacht.draught, yacht.engine_power, yacht.genoa_type_id, yacht.fuel_tank,
       yacht.water_tank, yacht.wc, yacht.cabins, yacht.berths
FROM skp_yacht yacht
JOIN skp_product product ON product.id = yacht.id;

INSERT INTO skp_vessel_equipment (vessel_fk, equipment_fk, quantity)
SELECT yacht.vessel_fk, assoc.equipment_fk, assoc.quantity
FROM skp_yacht_equipment_assoc assoc
JOIN skp_yacht yacht ON yacht.id = assoc.yacht_fk;

DROP TABLE skp_yacht_equipment_assoc;

-- an earlier sync could give two products one Nausys id: the oldest keeps the reference, the others stay local and held for review
INSERT INTO skp_external_ref (id, inserted_at, updated_at, status, connection_fk, kind, scope, external_key, vessel_fk)
SELECT nextval('skp_external_ref_seq'), now(), now(), 'ACTIVE', connection_id, 'VESSEL', scope, external_key, vessel_fk
FROM (
    SELECT DISTINCT ON (coalesce(product.external_company_id, ''), product.external_source_id)
           connection.id AS connection_id, coalesce(product.external_company_id, '') AS scope,
           product.external_source_id AS external_key, yacht.vessel_fk
    FROM skp_product product
    JOIN skp_yacht yacht ON yacht.id = product.id
    CROSS JOIN skp_provider_connection connection
    WHERE connection.provider = 'NAUSYS'
      AND product.external_source = 'NAUSYS'
      AND coalesce(product.external_source_id, '') <> ''
    ORDER BY coalesce(product.external_company_id, ''), product.external_source_id, product.id
) known;

ALTER TABLE skp_yacht
    ALTER COLUMN vessel_fk SET NOT NULL,
    ADD CONSTRAINT skp_yacht_vessel_fk FOREIGN KEY (vessel_fk) REFERENCES skp_vessel (id),
    ADD CONSTRAINT skp_yacht_listing_key UNIQUE (id, vessel_fk),
    ADD COLUMN is_current boolean NOT NULL DEFAULT true,
    ADD COLUMN manager varchar(255) NOT NULL DEFAULT 'SKIPPIT' CHECK (manager IN ('SKIPPIT', 'OWNER')),
    ADD COLUMN operator_fk bigint REFERENCES skp_operator (id),
    ADD COLUMN charter_type varchar(255) NOT NULL DEFAULT 'BAREBOAT' CHECK (charter_type IN ('BAREBOAT', 'SKIPPERED')),
    ADD COLUMN specs_connection_fk bigint REFERENCES skp_provider_connection (id),
    ADD COLUMN presentation_connection_fk bigint REFERENCES skp_provider_connection (id),
    ADD COLUMN booking_connection_fk bigint REFERENCES skp_provider_connection (id),
    ADD COLUMN booking_source_version integer NOT NULL DEFAULT 1,
    ADD COLUMN terms_version integer NOT NULL DEFAULT 1,
    ADD COLUMN paused varchar(255) CHECK (paused IN ('SOURCE_SWITCH', 'WITHDRAWN_BY_SOURCE')),
    ADD COLUMN review varchar(255) CHECK (review IN ('SUSPECTED_DUPLICATE'));

ALTER TABLE skp_yacht ALTER COLUMN manager DROP DEFAULT;

CREATE UNIQUE INDEX skp_yacht_current_vessel_key ON skp_yacht (vessel_fk) WHERE is_current;
CREATE INDEX skp_yacht_booking_connection_idx ON skp_yacht (booking_connection_fk);

UPDATE skp_yacht yacht
SET specs_connection_fk = known.connection_fk,
    presentation_connection_fk = known.connection_fk,
    booking_connection_fk = known.connection_fk
FROM skp_external_ref known
WHERE known.kind = 'VESSEL' AND known.vessel_fk = yacht.vessel_fk;

UPDATE skp_yacht yacht
SET review = 'SUSPECTED_DUPLICATE'
FROM skp_product product
WHERE product.id = yacht.id
  AND product.external_source = 'NAUSYS'
  AND coalesce(product.external_source_id, '') <> ''
  AND yacht.booking_connection_fk IS NULL;

UPDATE skp_product product
SET status = 'DRAFT'
FROM skp_yacht yacht
WHERE yacht.id = product.id
  AND yacht.review = 'SUSPECTED_DUPLICATE'
  AND product.status = 'ACTIVE';

UPDATE skp_yacht yacht
SET operator_fk = company.operator_id
FROM skp_product product
JOIN nss_charter_company company ON company.nausys_id::text = product.external_company_id
WHERE product.id = yacht.id AND product.external_source = 'NAUSYS';

CREATE SEQUENCE skp_yacht_schedule_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE skp_yacht_schedule (
    id bigint PRIMARY KEY,
    inserted_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    status varchar(255),
    yacht_fk bigint NOT NULL REFERENCES skp_yacht (id) ON DELETE CASCADE,
    valid_from timestamp(6) without time zone,
    valid_to timestamp(6) without time zone,
    departure_fk bigint NOT NULL REFERENCES skp_place (id),
    return_fk bigint NOT NULL REFERENCES skp_place (id),
    check_in_time timestamp(6) without time zone,
    check_out_time timestamp(6) without time zone,
    time_zone varchar(255) NOT NULL,
    CONSTRAINT skp_yacht_schedule_period_check CHECK (valid_from < valid_to),
    CONSTRAINT skp_yacht_schedule_round_trip_check CHECK (return_fk = departure_fk),
    CONSTRAINT skp_yacht_schedule_no_overlap EXCLUDE USING gist (yacht_fk WITH =, daterange(valid_from::date, valid_to::date) WITH &&)
);

CREATE INDEX skp_yacht_schedule_departure_idx ON skp_yacht_schedule (departure_fk);

CREATE TABLE skp_yacht_schedule_check_in_day (
    schedule_fk bigint NOT NULL REFERENCES skp_yacht_schedule (id) ON DELETE CASCADE,
    day varchar(255) NOT NULL CHECK (day IN ('MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY')),
    PRIMARY KEY (schedule_fk, day)
);

CREATE TABLE skp_yacht_schedule_check_out_day (
    schedule_fk bigint NOT NULL REFERENCES skp_yacht_schedule (id) ON DELETE CASCADE,
    day varchar(255) NOT NULL CHECK (day IN ('MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY')),
    PRIMARY KEY (schedule_fk, day)
);

ALTER TABLE skp_yacht ADD COLUMN schedule_id bigint;
UPDATE skp_yacht SET schedule_id = nextval('skp_yacht_schedule_seq') WHERE departure_fk IS NOT NULL;

INSERT INTO skp_yacht_schedule (id, inserted_at, updated_at, status, yacht_fk, departure_fk, return_fk, check_in_time, check_out_time, time_zone)
SELECT schedule_id, now(), now(), 'ACTIVE', id, departure_fk, departure_fk, check_in_time, check_out_time, 'Europe/Athens'
FROM skp_yacht
WHERE schedule_id IS NOT NULL;

INSERT INTO skp_yacht_schedule_check_in_day (schedule_fk, day)
SELECT DISTINCT yacht.schedule_id, day.value
FROM skp_yacht yacht
CROSS JOIN LATERAL jsonb_array_elements_text(coalesce(yacht.check_in_days, '[]')) day
WHERE yacht.schedule_id IS NOT NULL;

INSERT INTO skp_yacht_schedule_check_out_day (schedule_fk, day)
SELECT DISTINCT yacht.schedule_id, day.value
FROM skp_yacht yacht
CROSS JOIN LATERAL jsonb_array_elements_text(coalesce(yacht.check_out_days, '[]')) day
WHERE yacht.schedule_id IS NOT NULL;

CREATE SEQUENCE skp_vessel_occupancy_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE skp_vessel_occupancy (
    id bigint PRIMARY KEY,
    vessel_fk bigint NOT NULL REFERENCES skp_vessel (id) ON DELETE CASCADE,
    connection_fk bigint REFERENCES skp_provider_connection (id),
    date_from timestamp(6) without time zone NOT NULL,
    date_to timestamp(6) without time zone NOT NULL,
    CONSTRAINT skp_vessel_occupancy_period_check CHECK (date_from < date_to)
);

CREATE INDEX skp_vessel_occupancy_vessel_idx ON skp_vessel_occupancy (vessel_fk, date_from);
CREATE INDEX skp_vessel_occupancy_connection_idx ON skp_vessel_occupancy (connection_fk);

INSERT INTO skp_vessel_occupancy (id, vessel_fk, connection_fk, date_from, date_to)
SELECT nextval('skp_vessel_occupancy_seq'), yacht.vessel_fk, yacht.booking_connection_fk, reservation.date_from, reservation.date_to
FROM skp_external_reservation reservation
JOIN skp_yacht yacht ON yacht.id = reservation.product_fk
WHERE reservation.date_from::date < reservation.date_to::date
  AND yacht.booking_connection_fk IS NOT NULL;

DROP TABLE skp_external_reservation;
DROP SEQUENCE skp_external_reservation_seq;

CREATE TABLE skp_quote (
    id uuid PRIMARY KEY,
    inserted_at timestamp(6) without time zone NOT NULL,
    expires_at timestamp(6) without time zone NOT NULL,
    product_fk bigint NOT NULL REFERENCES skp_yacht (id) ON DELETE CASCADE,
    date_from timestamp(6) without time zone NOT NULL,
    date_to timestamp(6) without time zone NOT NULL,
    guests integer NOT NULL CHECK (guests > 0),
    departure_fk bigint NOT NULL REFERENCES skp_place (id) ON DELETE CASCADE,
    return_fk bigint NOT NULL REFERENCES skp_place (id) ON DELETE CASCADE,
    booking_connection_fk bigint REFERENCES skp_provider_connection (id),
    booking_source_version integer NOT NULL,
    terms_version integer NOT NULL,
    amount integer NOT NULL,
    commission integer NOT NULL,
    vat integer NOT NULL,
    total integer NOT NULL,
    currency varchar(3) NOT NULL,
    high_season boolean NOT NULL,
    full_refund_date timestamp(6) without time zone NOT NULL,
    partial_refund_date timestamp(6) without time zone NOT NULL,
    partial_refund_percent integer NOT NULL,
    CONSTRAINT skp_quote_period_check CHECK (date_from < date_to)
);

CREATE INDEX skp_quote_product_idx ON skp_quote (product_fk);

ALTER TABLE skp_booking
    ADD COLUMN vessel_fk bigint REFERENCES skp_vessel (id),
    ADD COLUMN return_fk bigint REFERENCES skp_place (id),
    ADD COLUMN quote_fk uuid REFERENCES skp_quote (id) ON DELETE SET NULL,
    ADD COLUMN booking_connection_fk bigint REFERENCES skp_provider_connection (id),
    ADD COLUMN currency varchar(3) NOT NULL DEFAULT 'EUR';

UPDATE skp_booking booking
SET vessel_fk = yacht.vessel_fk,
    booking_connection_fk = yacht.booking_connection_fk
FROM skp_yacht yacht
WHERE yacht.id = booking.product_fk;

UPDATE skp_booking SET return_fk = departure_fk WHERE departure_fk IS NOT NULL;

CREATE INDEX skp_booking_vessel_idx ON skp_booking (vessel_fk);

ALTER TABLE skp_booking
    ADD CONSTRAINT skp_booking_listing_vessel_fk FOREIGN KEY (product_fk, vessel_fk) REFERENCES skp_yacht (id, vessel_fk),
    ADD CONSTRAINT skp_booking_vessel_check CHECK (vessel_fk IS NULL OR product = 'YACHT'),
    ADD CONSTRAINT skp_booking_yacht_vessel_check CHECK (product <> 'YACHT' OR product_fk IS NULL OR vessel_fk IS NOT NULL),
    ADD CONSTRAINT skp_booking_round_trip_check CHECK (return_fk IS NULL OR return_fk = departure_fk);

-- the same commitments as skp_booking_no_overlap, by boat instead of listing, so a replaced listing cannot double-book it
ALTER TABLE skp_booking
    ADD CONSTRAINT skp_booking_vessel_no_overlap
    EXCLUDE USING gist (vessel_fk WITH =, daterange(date_from::date, date_to::date) WITH &&)
    WHERE (vessel_fk IS NOT NULL AND status = 'ACTIVE' AND book_status IN ('APPROVAL_PENDING', 'APPROVED')
           AND date_from < date_to AND NOT overlaps_other_booking);

ALTER TABLE skp_nausys_reservation ADD COLUMN approved boolean;

ALTER TABLE skp_yacht
    DROP COLUMN schedule_id,
    DROP COLUMN name,
    DROP COLUMN draught,
    DROP COLUMN engine_power,
    DROP COLUMN genoa_type_id,
    DROP COLUMN fuel_tank,
    DROP COLUMN water_tank,
    DROP COLUMN wc,
    DROP COLUMN cabins,
    DROP COLUMN berths,
    DROP COLUMN model_fk,
    DROP COLUMN sail_type_fk,
    DROP COLUMN steering_type_fk,
    DROP COLUMN check_in_time,
    DROP COLUMN check_out_time,
    DROP COLUMN check_in_days,
    DROP COLUMN check_out_days,
    DROP COLUMN departure_fk;

ALTER TABLE skp_product
    DROP COLUMN external_source,
    DROP COLUMN external_source_id,
    DROP COLUMN external_company_id;

DROP TABLE nss_charter_company;

CREATE SEQUENCE skp_booking_source_switch_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE skp_booking_source_switch (
    id bigint PRIMARY KEY,
    yacht_fk bigint NOT NULL REFERENCES skp_yacht (id),
    version integer NOT NULL,
    from_connection_fk bigint REFERENCES skp_provider_connection (id),
    to_connection_fk bigint REFERENCES skp_provider_connection (id),
    switched_at timestamp(6) without time zone NOT NULL,
    old_channel varchar(255) CHECK (old_channel IN ('CLOSED', 'SHARES_CALENDAR')),
    acknowledged_by_fk bigint REFERENCES skp_user (id),
    acknowledged_at timestamp(6) without time zone,
    CONSTRAINT skp_booking_source_switch_acknowledged_check
        CHECK ((acknowledged_at IS NULL) = (acknowledged_by_fk IS NULL) AND (acknowledged_at IS NULL) = (old_channel IS NULL))
);

CREATE UNIQUE INDEX skp_booking_source_switch_pending_idx ON skp_booking_source_switch (yacht_fk) WHERE acknowledged_at IS NULL;
