-- the old geography holds only pre-launch test data, so its links from bookings and yachts are dropped, not converted
UPDATE skp_booking SET departure_fk = NULL WHERE departure_fk IS NOT NULL;
UPDATE skp_yacht SET location_fk = NULL WHERE location_fk IS NOT NULL;

DROP TABLE IF EXISTS skp_crew_area_group_assoc, skp_crew_region_assoc, skp_area, skp_area_group,
    skp_location_mapping, skp_region_mapping, skp_country_mapping, skp_location, skp_region CASCADE;
DROP SEQUENCE IF EXISTS skp_area_seq, skp_area_group_seq, skp_location_seq, skp_region_seq;

UPDATE skp_country SET iso = upper(trim(iso)) WHERE iso IS NOT NULL;

UPDATE skp_company_details company
SET country_fk = duplicate.kept_id
FROM (SELECT id, min(id) OVER (PARTITION BY iso) AS kept_id FROM skp_country WHERE iso IS NOT NULL) duplicate
WHERE company.country_fk = duplicate.id AND duplicate.id <> duplicate.kept_id;

DELETE FROM skp_country country
USING (SELECT id, min(id) OVER (PARTITION BY iso) AS kept_id FROM skp_country WHERE iso IS NOT NULL) duplicate
WHERE country.id = duplicate.id AND duplicate.id <> duplicate.kept_id;

DELETE FROM skp_country country
WHERE coalesce(country.iso, '') = ''
  AND NOT EXISTS (SELECT FROM skp_company_details company WHERE company.country_fk = country.id);

UPDATE skp_country SET iso = 'X' || id WHERE coalesce(iso, '') = '';

ALTER TABLE skp_country
    ALTER COLUMN iso SET NOT NULL,
    ADD CONSTRAINT skp_country_iso_key UNIQUE (iso),
    ADD COLUMN market_enabled boolean NOT NULL DEFAULT false;

INSERT INTO skp_country (id, inserted_at, updated_at, status, iso, name)
SELECT nextval('skp_country_seq'), now(), now(), 'ACTIVE', 'GR', '{"textEN": "Greece", "textEL": "Ελλάδα"}'
WHERE NOT EXISTS (SELECT FROM skp_country WHERE iso = 'GR');

UPDATE skp_country SET market_enabled = true WHERE iso = 'GR';

CREATE SEQUENCE skp_place_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE skp_place (
    id bigint PRIMARY KEY,
    inserted_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    status varchar(255) NOT NULL CHECK (status IN ('ACTIVE', 'DISABLED')),
    kind varchar(255) NOT NULL CHECK (kind IN ('REGION', 'DESTINATION', 'DEPARTURE_POINT')),
    country_fk bigint NOT NULL REFERENCES skp_country (id),
    parent_fk bigint,
    parent_kind varchar(255),
    name jsonb NOT NULL CHECK (coalesce(name->>'textEN', '') <> ''),
    aliases jsonb NOT NULL DEFAULT '[]',
    latitude double precision CHECK (latitude BETWEEN -90 AND 90),
    longitude double precision CHECK (longitude BETWEEN -180 AND 180),
    CONSTRAINT skp_place_identity_key UNIQUE (id, country_fk, kind),
    CONSTRAINT skp_place_parent_fk FOREIGN KEY (parent_fk, country_fk, parent_kind) REFERENCES skp_place (id, country_fk, kind),
    CONSTRAINT skp_place_parent_kind_check CHECK (
        (kind = 'REGION' AND parent_fk IS NULL AND parent_kind IS NULL)
        OR (kind = 'DESTINATION' AND parent_fk IS NOT NULL AND parent_kind = 'REGION')
        OR (kind = 'DEPARTURE_POINT' AND parent_fk IS NOT NULL AND parent_kind IN ('REGION', 'DESTINATION'))
    ),
    CONSTRAINT skp_place_coordinates_check CHECK ((latitude IS NULL) = (longitude IS NULL))
);

CREATE INDEX skp_place_parent_idx ON skp_place (parent_fk);
CREATE INDEX skp_place_country_idx ON skp_place (country_fk);
CREATE UNIQUE INDEX skp_place_name_idx ON skp_place (country_fk, coalesce(parent_fk, 0), lower(name->>'textEN'));

CREATE TABLE skp_place_mapping (
    place_fk bigint NOT NULL REFERENCES skp_place (id),
    external_location_id bigint NOT NULL,
    source varchar(255) NOT NULL CHECK (source IN ('MMK', 'NAUSYS')),
    PRIMARY KEY (source, external_location_id)
);

CREATE INDEX skp_place_mapping_place_idx ON skp_place_mapping (place_fk);

CREATE SEQUENCE skp_crew_area_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE skp_crew_area (
    id bigint PRIMARY KEY,
    crew_fk bigint NOT NULL REFERENCES skp_crew (id),
    purpose varchar(255) NOT NULL CHECK (purpose IN ('DEPARTURE', 'CRUISING')),
    country_fk bigint REFERENCES skp_country (id),
    place_fk bigint REFERENCES skp_place (id),
    CONSTRAINT skp_crew_area_scope_check CHECK ((country_fk IS NULL) <> (place_fk IS NULL))
);

CREATE INDEX skp_crew_area_crew_idx ON skp_crew_area (crew_fk);
CREATE INDEX skp_crew_area_place_idx ON skp_crew_area (place_fk);
CREATE INDEX skp_crew_area_country_idx ON skp_crew_area (country_fk);
CREATE UNIQUE INDEX skp_crew_area_country_key ON skp_crew_area (crew_fk, purpose, country_fk) WHERE country_fk IS NOT NULL;
CREATE UNIQUE INDEX skp_crew_area_place_key ON skp_crew_area (crew_fk, purpose, place_fk) WHERE place_fk IS NOT NULL;

ALTER TABLE skp_booking ADD CONSTRAINT skp_booking_departure_fk FOREIGN KEY (departure_fk) REFERENCES skp_place (id);
CREATE INDEX skp_booking_departure_idx ON skp_booking (departure_fk);

ALTER TABLE skp_yacht RENAME COLUMN location_fk TO departure_fk;
ALTER TABLE skp_yacht ADD CONSTRAINT skp_yacht_departure_fk FOREIGN KEY (departure_fk) REFERENCES skp_place (id);
CREATE INDEX skp_yacht_departure_idx ON skp_yacht (departure_fk);

-- Greece, reviewed by hand from the old area list: Turkish islands, and islets that are uninhabited, private,
-- military or closed to visitors, are left out; departure points are only marinas known to host charter fleets
INSERT INTO skp_place (id, inserted_at, updated_at, status, kind, country_fk, name, aliases)
SELECT nextval('skp_place_seq'), now(), now(), 'ACTIVE', 'REGION', country.id,
       jsonb_build_object('textEN', region.en, 'textEL', region.el), region.aliases::jsonb
FROM skp_country country
CROSS JOIN (VALUES
    ('Attica', 'Αττική', '["Attiki"]'),
    ('Saronic Gulf', 'Σαρωνικός', '["Saronic", "Argosaronic"]'),
    ('Cyclades', 'Κυκλάδες', '["Kyklades"]'),
    ('Dodecanese', 'Δωδεκάνησα', '["Dodekanisa"]'),
    ('Ionian Islands', 'Ιόνια Νησιά', '["Ionian", "Ιόνιο"]'),
    ('North Aegean', 'Βόρειο Αιγαίο', '["Northern Greece"]'),
    ('Sporades', 'Σποράδες', '[]'),
    ('Pagasetic Gulf', 'Παγασητικός Κόλπος', '["Pagasitikos"]'),
    ('Crete', 'Κρήτη', '["Kriti"]'),
    ('Peloponnese', 'Πελοπόννησος', '["Peloponnisos"]')
) AS region (en, el, aliases)
WHERE country.iso = 'GR'
ORDER BY region.en;

INSERT INTO skp_place (id, inserted_at, updated_at, status, kind, country_fk, parent_fk, parent_kind, name, aliases)
SELECT nextval('skp_place_seq'), now(), now(), 'ACTIVE', 'DESTINATION', region.country_fk, region.id, 'REGION',
       jsonb_build_object('textEN', destination.en, 'textEL', destination.el), destination.aliases::jsonb
FROM (VALUES
    ('Attica', 'Athens', 'Αθήνα', '["Athina"]'),
    ('Attica', 'Lavrio', 'Λαύριο', '["Lavrion"]'),
    ('Saronic Gulf', 'Salamina', 'Σαλαμίνα', '["Salamis"]'),
    ('Saronic Gulf', 'Aegina', 'Αίγινα', '["Egina"]'),
    ('Saronic Gulf', 'Hydra', 'Ύδρα', '["Ydra"]'),
    ('Saronic Gulf', 'Poros', 'Πόρος', '[]'),
    ('Saronic Gulf', 'Spetses', 'Σπέτσες', '[]'),
    ('Saronic Gulf', 'Dokos', 'Δοκός', '[]'),
    ('Saronic Gulf', 'Agkistri', 'Αγκίστρι', '["Angistri"]'),
    ('Cyclades', 'Naxos', 'Νάξος', '[]'),
    ('Cyclades', 'Andros', 'Άνδρος', '[]'),
    ('Cyclades', 'Paros', 'Πάρος', '[]'),
    ('Cyclades', 'Tinos', 'Τήνος', '[]'),
    ('Cyclades', 'Milos', 'Μήλος', '[]'),
    ('Cyclades', 'Kea', 'Κέα', '["Tzia", "Τζια"]'),
    ('Cyclades', 'Amorgos', 'Αμοργός', '[]'),
    ('Cyclades', 'Ios', 'Ίος', '[]'),
    ('Cyclades', 'Kythnos', 'Κύθνος', '[]'),
    ('Cyclades', 'Mykonos', 'Μύκονος', '[]'),
    ('Cyclades', 'Syros', 'Σύρος', '["Ermoupoli"]'),
    ('Cyclades', 'Santorini', 'Σαντορίνη', '["Thira", "Θήρα"]'),
    ('Cyclades', 'Serifos', 'Σέριφος', '[]'),
    ('Cyclades', 'Sifnos', 'Σίφνος', '[]'),
    ('Cyclades', 'Sikinos', 'Σίκινος', '[]'),
    ('Cyclades', 'Anafi', 'Ανάφη', '[]'),
    ('Cyclades', 'Kimolos', 'Κίμωλος', '[]'),
    ('Cyclades', 'Antiparos', 'Αντίπαρος', '[]'),
    ('Cyclades', 'Folegandros', 'Φολέγανδρος', '[]'),
    ('Cyclades', 'Irakleia', 'Ηρακλειά', '["Iraklia"]'),
    ('Cyclades', 'Donousa', 'Δονούσα', '[]'),
    ('Cyclades', 'Therasia', 'Θηρασιά', '[]'),
    ('Cyclades', 'Schoinousa', 'Σχοινούσα', '["Schinoussa"]'),
    ('Cyclades', 'Koufonisi', 'Κουφονήσι', '["Ano Koufonisi", "Άνω Κουφονήσι", "Koufonisia"]'),
    ('Dodecanese', 'Rhodes', 'Ρόδος', '["Rodos"]'),
    ('Dodecanese', 'Karpathos', 'Κάρπαθος', '[]'),
    ('Dodecanese', 'Kos', 'Κως', '["Κω"]'),
    ('Dodecanese', 'Kalymnos', 'Κάλυμνος', '["Kalimnos"]'),
    ('Dodecanese', 'Astypalaia', 'Αστυπάλαια', '["Astipalaia"]'),
    ('Dodecanese', 'Kasos', 'Κάσος', '[]'),
    ('Dodecanese', 'Tilos', 'Τήλος', '[]'),
    ('Dodecanese', 'Symi', 'Σύμη', '["Simi"]'),
    ('Dodecanese', 'Leros', 'Λέρος', '[]'),
    ('Dodecanese', 'Nisyros', 'Νίσυρος', '[]'),
    ('Dodecanese', 'Patmos', 'Πάτμος', '[]'),
    ('Dodecanese', 'Chalki', 'Χάλκη', '["Halki"]'),
    ('Dodecanese', 'Lipsi', 'Λειψοί', '["Leipsoi"]'),
    ('Dodecanese', 'Pserimos', 'Ψέριμος', '[]'),
    ('Dodecanese', 'Agathonisi', 'Αγαθονήσι', '[]'),
    ('Dodecanese', 'Kastellorizo', 'Καστελλόριζο', '["Kastelorizo", "Megisti", "Μεγίστη"]'),
    ('Dodecanese', 'Arkoi', 'Αρκιοί', '["Arki"]'),
    ('Dodecanese', 'Telendos', 'Τέλενδος', '[]'),
    ('Ionian Islands', 'Kefalonia', 'Κεφαλονιά', '["Cephalonia"]'),
    ('Ionian Islands', 'Corfu', 'Κέρκυρα', '["Kerkyra"]'),
    ('Ionian Islands', 'Zakynthos', 'Ζάκυνθος', '["Zante"]'),
    ('Ionian Islands', 'Lefkada', 'Λευκάδα', '["Leukada", "Lefkas"]'),
    ('Ionian Islands', 'Kythira', 'Κύθηρα', '[]'),
    ('Ionian Islands', 'Ithaca', 'Ιθάκη', '["Ithaki"]'),
    ('Ionian Islands', 'Paxos', 'Παξοί', '["Paxi"]'),
    ('Ionian Islands', 'Kalamos', 'Κάλαμος', '[]'),
    ('Ionian Islands', 'Meganisi', 'Μεγανήσι', '[]'),
    ('Ionian Islands', 'Antikythira', 'Αντικύθηρα', '[]'),
    ('Ionian Islands', 'Othonoi', 'Οθωνοί', '[]'),
    ('Ionian Islands', 'Kastos', 'Καστός', '[]'),
    ('Ionian Islands', 'Erikousa', 'Ερεικούσα', '[]'),
    ('Ionian Islands', 'Antipaxos', 'Αντίπαξοι', '["Antipaxoi"]'),
    ('North Aegean', 'Lesvos', 'Λέσβος', '["Lesbos", "Mytilene"]'),
    ('North Aegean', 'Chios', 'Χίος', '[]'),
    ('North Aegean', 'Samos', 'Σάμος', '[]'),
    ('North Aegean', 'Lemnos', 'Λήμνος', '["Limnos"]'),
    ('North Aegean', 'Thasos', 'Θάσος', '[]'),
    ('North Aegean', 'Ikaria', 'Ικαρία', '[]'),
    ('North Aegean', 'Samothraki', 'Σαμοθράκη', '["Samothrace"]'),
    ('North Aegean', 'Agios Efstratios', 'Άγιος Ευστράτιος', '[]'),
    ('North Aegean', 'Psara', 'Ψαρά', '[]'),
    ('North Aegean', 'Fourni', 'Φούρνοι', '[]'),
    ('North Aegean', 'Oinousses', 'Οινούσσες', '[]'),
    ('Sporades', 'Skyros', 'Σκύρος', '[]'),
    ('Sporades', 'Skopelos', 'Σκόπελος', '[]'),
    ('Sporades', 'Alonissos', 'Αλόννησος', '["Alonnisos"]'),
    ('Sporades', 'Skiathos', 'Σκιάθος', '[]'),
    ('Pagasetic Gulf', 'Volos', 'Βόλος', '[]')
) AS destination (region, en, el, aliases)
JOIN skp_place region ON region.kind = 'REGION' AND region.name->>'textEN' = destination.region
JOIN skp_country country ON country.id = region.country_fk AND country.iso = 'GR'
ORDER BY destination.region, destination.en;

INSERT INTO skp_place (id, inserted_at, updated_at, status, kind, country_fk, parent_fk, parent_kind, name, aliases)
SELECT nextval('skp_place_seq'), now(), now(), 'ACTIVE', 'DEPARTURE_POINT', destination.country_fk, destination.id, 'DESTINATION',
       jsonb_build_object('textEN', point.en, 'textEL', point.el), point.aliases::jsonb
FROM (VALUES
    ('Kos', 'Kos Marina', 'Μαρίνα Κω', '[]'),
    ('Rhodes', 'Rhodes Marina', 'Μαρίνα Ρόδου', '[]'),
    ('Athens', 'Alimos Marina', 'Μαρίνα Αλίμου', '["Kalamaki Marina", "Μαρίνα Καλαμακίου"]'),
    ('Lavrio', 'Olympic Marina', 'Ολυμπιακή Μαρίνα', '["Olympic Marine", "Lavrio Marina"]'),
    ('Lefkada', 'Lefkas Marina', 'Μαρίνα Λευκάδας', '["D-Marin Lefkas"]'),
    ('Corfu', 'Gouvia Marina', 'Μαρίνα Γουβιών', '["D-Marin Gouvia"]')
) AS point (destination, en, el, aliases)
JOIN skp_place destination ON destination.kind = 'DESTINATION' AND destination.name->>'textEN' = point.destination
JOIN skp_country country ON country.id = destination.country_fk AND country.iso = 'GR'
ORDER BY point.en;
