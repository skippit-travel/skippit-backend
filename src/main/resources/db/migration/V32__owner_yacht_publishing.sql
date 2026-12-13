ALTER TABLE skp_booking ADD COLUMN host_fk bigint REFERENCES skp_user (id);

UPDATE skp_booking booking
SET host_fk = product.user_fk
FROM skp_product product
WHERE product.id = booking.product_fk;

CREATE INDEX skp_booking_host_idx ON skp_booking (host_fk);

ALTER TABLE skp_yacht
    ADD COLUMN description jsonb,
    ADD COLUMN revision integer NOT NULL DEFAULT 1,
    DROP CONSTRAINT skp_yacht_paused_check,
    ADD CONSTRAINT skp_yacht_paused_check CHECK (paused IN ('SOURCE_SWITCH', 'WITHDRAWN_BY_SOURCE', 'ACCESS_LOST'));

ALTER TABLE skp_file
    ADD COLUMN position integer,
    DROP CONSTRAINT skp_file_upload_type_check,
    ADD CONSTRAINT skp_file_upload_type_check CHECK (upload_type IN ('CV', 'USER', 'GALLERY', 'COMPANY_LOGO', 'QUALIFICATION', 'IDENTITY_CARD', 'OWNERSHIP_PROOF'));

ALTER TABLE skp_import_run
    DROP CONSTRAINT skp_import_run_run_trigger_check,
    ADD CONSTRAINT skp_import_run_run_trigger_check CHECK (run_trigger IN ('MANUAL', 'SCHEDULED', 'REPROCESS', 'OWNER'));

CREATE SEQUENCE skp_provider_grant_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE skp_provider_grant (
    id bigint PRIMARY KEY,
    inserted_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    status varchar(255),
    owner_fk bigint NOT NULL REFERENCES skp_user (id),
    provider varchar(255) NOT NULL CHECK (provider IN ('NAUSYS')),
    account text NOT NULL CHECK (account <> ''),
    note text,
    state varchar(255) NOT NULL CHECK (state IN ('REQUESTED', 'GRANTED', 'REJECTED', 'REVOKED')),
    connection_fk bigint REFERENCES skp_provider_connection (id),
    can_import boolean NOT NULL DEFAULT false,
    can_sync boolean NOT NULL DEFAULT false,
    can_book boolean NOT NULL DEFAULT false,
    presentation boolean NOT NULL DEFAULT false,
    calendar boolean NOT NULL DEFAULT false,
    reason text,
    decided_by_fk bigint REFERENCES skp_user (id),
    decided_at timestamp(6) without time zone,
    consented_at timestamp(6) without time zone,
    CONSTRAINT skp_provider_grant_connection_check CHECK ((state = 'GRANTED') <= (connection_fk IS NOT NULL)),
    CONSTRAINT skp_provider_grant_decision_check CHECK ((state = 'REQUESTED') = (decided_at IS NULL)),
    CONSTRAINT skp_provider_grant_reason_check CHECK ((state IN ('REJECTED', 'REVOKED')) <= (coalesce(reason, '') <> ''))
);

CREATE INDEX skp_provider_grant_owner_idx ON skp_provider_grant (owner_fk);

CREATE TABLE skp_provider_grant_vessel (
    grant_fk bigint NOT NULL REFERENCES skp_provider_grant (id) ON DELETE CASCADE,
    scope varchar(255) NOT NULL,
    external_key varchar(255) NOT NULL CHECK (external_key <> ''),
    PRIMARY KEY (grant_fk, scope, external_key)
);

CREATE SEQUENCE skp_ownership_review_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE skp_ownership_review (
    id bigint PRIMARY KEY,
    inserted_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    status varchar(255),
    kind varchar(255) NOT NULL CHECK (kind IN ('LISTING', 'IDENTITY', 'CLAIM')),
    state varchar(255) NOT NULL CHECK (state IN ('DRAFT', 'PENDING', 'APPROVED', 'REJECTED', 'WITHDRAWN')),
    owner_fk bigint NOT NULL REFERENCES skp_user (id),
    yacht_fk bigint NOT NULL REFERENCES skp_yacht (id),
    grant_fk bigint REFERENCES skp_provider_grant (id),
    scope varchar(255),
    external_key varchar(255),
    proposal jsonb,
    revision integer,
    note text,
    reason text,
    submitted_at timestamp(6) without time zone,
    decided_by_fk bigint REFERENCES skp_user (id),
    decided_at timestamp(6) without time zone,
    CONSTRAINT skp_ownership_review_claim_check CHECK ((kind = 'CLAIM') = (grant_fk IS NOT NULL AND external_key IS NOT NULL)),
    CONSTRAINT skp_ownership_review_reason_check CHECK ((state = 'REJECTED') <= (coalesce(reason, '') <> ''))
);

CREATE INDEX skp_ownership_review_owner_idx ON skp_ownership_review (owner_fk);
CREATE INDEX skp_ownership_review_yacht_idx ON skp_ownership_review (yacht_fk);
CREATE UNIQUE INDEX skp_ownership_review_open_listing_key ON skp_ownership_review (yacht_fk, kind)
    WHERE kind IN ('LISTING', 'IDENTITY') AND state IN ('DRAFT', 'PENDING', 'REJECTED');
CREATE UNIQUE INDEX skp_ownership_review_pending_claim_key ON skp_ownership_review (yacht_fk)
    WHERE kind = 'CLAIM' AND state = 'PENDING';

CREATE TABLE skp_ownership_review_file (
    review_fk bigint NOT NULL REFERENCES skp_ownership_review (id) ON DELETE CASCADE,
    file_fk bigint NOT NULL REFERENCES skp_file (id) ON DELETE CASCADE,
    PRIMARY KEY (review_fk, file_fk)
);

CREATE SEQUENCE skp_ownership_review_event_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE skp_ownership_review_event (
    id bigint PRIMARY KEY,
    review_fk bigint NOT NULL REFERENCES skp_ownership_review (id) ON DELETE CASCADE,
    action varchar(255) NOT NULL CHECK (action IN ('SUBMITTED', 'WITHDRAWN', 'APPROVED', 'REJECTED')),
    actor_fk bigint NOT NULL REFERENCES skp_user (id),
    at timestamp(6) without time zone NOT NULL,
    reason text
);

CREATE INDEX skp_ownership_review_event_review_idx ON skp_ownership_review_event (review_fk);

INSERT INTO ycht_category (id, inserted_at, updated_at, status, name)
SELECT nextval('ycht_category_seq'), now(), now(), 'ACTIVE', seed.name
FROM (VALUES
    ('{"textEN": "Sailing yacht", "textEL": "Ιστιοπλοϊκό"}'::jsonb),
    ('{"textEN": "Catamaran", "textEL": "Καταμαράν"}'::jsonb),
    ('{"textEN": "Motor yacht", "textEL": "Μηχανοκίνητο σκάφος"}'::jsonb),
    ('{"textEN": "Motor sailer", "textEL": "Μοτοσέιλερ"}'::jsonb),
    ('{"textEN": "Gulet", "textEL": "Γκολέτα"}'::jsonb)
) AS seed (name)
WHERE NOT EXISTS (SELECT 1 FROM ycht_category existing WHERE existing.name ->> 'textEN' = seed.name ->> 'textEN');

INSERT INTO ycht_equipment_category (id, inserted_at, updated_at, status, name)
SELECT nextval('ycht_equipment_category_seq'), now(), now(), 'ACTIVE', seed.name
FROM (VALUES
    ('{"textEN": "Navigation", "textEL": "Πλοήγηση"}'::jsonb),
    ('{"textEN": "Comfort", "textEL": "Άνεση"}'::jsonb),
    ('{"textEN": "Safety", "textEL": "Ασφάλεια"}'::jsonb),
    ('{"textEN": "Water sports", "textEL": "Θαλάσσια σπορ"}'::jsonb)
) AS seed (name)
WHERE NOT EXISTS (SELECT 1 FROM ycht_equipment_category existing WHERE existing.name ->> 'textEN' = seed.name ->> 'textEN');

INSERT INTO ycht_equipment (id, inserted_at, updated_at, status, name, equipment_category_fk)
SELECT nextval('ycht_equipment_seq'), now(), now(), 'ACTIVE', seed.name,
       (SELECT category.id FROM ycht_equipment_category category WHERE category.name ->> 'textEN' = seed.category ORDER BY category.id LIMIT 1)
FROM (VALUES
    ('{"textEN": "GPS", "textEL": "GPS"}'::jsonb, 'Navigation'),
    ('{"textEN": "Autopilot", "textEL": "Αυτόματος πιλότος"}'::jsonb, 'Navigation'),
    ('{"textEN": "Bow thruster", "textEL": "Προπέλα πλώρης"}'::jsonb, 'Navigation'),
    ('{"textEN": "Air conditioning", "textEL": "Κλιματισμός"}'::jsonb, 'Comfort'),
    ('{"textEN": "Generator", "textEL": "Γεννήτρια"}'::jsonb, 'Comfort'),
    ('{"textEN": "Bimini", "textEL": "Μπιμίνι"}'::jsonb, 'Comfort'),
    ('{"textEN": "Life raft", "textEL": "Σωσίβια σχεδία"}'::jsonb, 'Safety'),
    ('{"textEN": "Dinghy", "textEL": "Βοηθητική λέμβος"}'::jsonb, 'Water sports'),
    ('{"textEN": "Outboard engine", "textEL": "Εξωλέμβια μηχανή"}'::jsonb, 'Water sports'),
    ('{"textEN": "Snorkelling gear", "textEL": "Εξοπλισμός κατάδυσης με αναπνευστήρα"}'::jsonb, 'Water sports')
) AS seed (name, category)
WHERE NOT EXISTS (SELECT 1 FROM ycht_equipment existing WHERE existing.name ->> 'textEN' = seed.name ->> 'textEN');
