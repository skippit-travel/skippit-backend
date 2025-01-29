ALTER TABLE skp_country ADD COLUMN code VARCHAR(255);
ALTER TABLE skp_region ADD COLUMN code VARCHAR(255);
ALTER TABLE skp_location ADD COLUMN code VARCHAR(255);

INSERT INTO skp_region (status, code, country_fk)
SELECT 'ACTIVE', code, (SELECT id FROM skp_country WHERE iso = 'GR')
FROM skp_area_group
WHERE code != 'area.group.main-land'
  AND code != 'area.group.saronic'
  AND code != 'area.group.peloponnese'
  AND code != 'area.group.ionian';

INSERT INTO skp_location (status, code, region_fk)
SELECT 'ACTIVE', area.code, region.id
FROM skp_area area
         INNER JOIN skp_area_group aGroup ON aGroup.id = area.area_group_fk
         INNER JOIN skp_region region ON region.code = aGroup.code;

UPDATE skp_country SET status = 'DISABLED' WHERE id != 1;

UPDATE skp_region
SET code = CONCAT('region.', REGEXP_REPLACE(code, '^.*\.', '', 'g'))
WHERE code LIKE 'area.group.%';

UPDATE skp_location
SET code = CONCAT('location.', REGEXP_REPLACE(code, '^.*\.', '', 'g'))
WHERE code LIKE 'area.%';

-- Update Regions
UPDATE skp_region SET code = 'region.ionian' WHERE name->>'textEN' = 'Ionian Islands';
UPDATE skp_region SET code = 'region.athens-saronic-peloponese' WHERE name->>'textEN' = 'Athens area/Saronic/Peloponese';

UPDATE skp_region SET name = COALESCE(name, '{}'::jsonb) || '{ "textEL": "Ιόνιο" }'::jsonb WHERE code = 'region.ionian';
UPDATE skp_region SET name = COALESCE(name, '{}'::jsonb) || '{ "textEL": "Αθήνα / Σαρωνικός / Πελοπόννησος" }'::jsonb WHERE code = 'region.athens-saronic-peloponese';
UPDATE skp_region SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Dodecanese", "textEL": "Δωδεκάνησα" }'::jsonb WHERE code = 'region.dodecanese';
UPDATE skp_region SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Northern Greece", "textEL": "Βόρεια Ελλάδα" }'::jsonb WHERE code = 'region.northern-greece';
UPDATE skp_region SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Cyclades", "textEL": "Κυκλάδες" }'::jsonb WHERE code = 'region.cyclades';
UPDATE skp_region SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Sporades", "textEL": "Σποράδες" }'::jsonb WHERE code = 'region.sporades';
UPDATE skp_region SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Crete", "textEL": "Κρήτη" }'::jsonb WHERE code = 'region.crete';

-- Update Locations
UPDATE skp_location SET code = 'location.lavrion' WHERE name->>'textEN' = 'Lavrion, main port';
UPDATE skp_location SET code = 'location.lefkas' WHERE name->>'textEN' = 'Lefkas, D-Marin';

UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEL": "Λαύριο" }'::jsonb WHERE code = 'location.lavrion';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEL": "Λευκάδα" }'::jsonb WHERE code = 'location.lefkas';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Kalimnos", "textEL": "Κάλυμνος" }'::jsonb WHERE code = 'location.kalimnos';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Kasos", "textEL": "Κάσος" }'::jsonb WHERE code = 'location.kasos';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Santorini", "textEL": "Σαντορίνη" }'::jsonb WHERE code = 'location.santorini';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Serifos", "textEL": "Σέριφος" }'::jsonb WHERE code = 'location.serifos';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Rhodes", "textEL": "Ρόδος" }'::jsonb WHERE code = 'location.rodos';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Karpathos", "textEL": "Κάρπαθος" }'::jsonb WHERE code = 'location.karpathos';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Kos", "textEL": "Κώς" }'::jsonb WHERE code = 'location.kos';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Astipalaia", "textEL": "Αστυπάλαια" }'::jsonb WHERE code = 'location.astipalaia';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Tilos", "textEL": "Τήλος" }'::jsonb WHERE code = 'location.tilos';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Symi", "textEL": "Σύμη" }'::jsonb WHERE code = 'location.symi';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Leros", "textEL": "Λέρος" }'::jsonb WHERE code = 'location.leros';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Nisyros", "textEL": "Νίσυρος" }'::jsonb WHERE code = 'location.nisyros';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Patmos", "textEL": "Πάτμος" }'::jsonb WHERE code = 'location.patmos';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Chalki", "textEL": "Χάλκη" }'::jsonb WHERE code = 'location.chalki';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Saria", "textEL": "Σαρία" }'::jsonb WHERE code = 'location.saria';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Lipsi", "textEL": "Λειψοί" }'::jsonb WHERE code = 'location.lipsi';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Agathonisi", "textEL": "Αγαθονήσι" }'::jsonb WHERE code = 'location.agathonisi';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Levitha", "textEL": "Λέβιθα" }'::jsonb WHERE code = 'location.levitha';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Kastelorizo", "textEL": "Καστελόριζο" }'::jsonb WHERE code = 'location.kastelorizo';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Syrna", "textEL": "Σύρνα" }'::jsonb WHERE code = 'location.syrna';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Alimia", "textEL": "Αλιμιά" }'::jsonb WHERE code = 'location.alimia';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Arkoi", "textEL": "Αρκοί" }'::jsonb WHERE code = 'location.arkoi';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Nimos", "textEL": "Νίμος" }'::jsonb WHERE code = 'location.nimos';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Telendos", "textEL": "Τέλενδος" }'::jsonb WHERE code = 'location.telendos';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Kinaros", "textEL": "Κίναρος" }'::jsonb WHERE code = 'location.kinaros';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Giali", "textEL": "Γυαλί" }'::jsonb WHERE code = 'location.guali';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Farmakonisi", "textEL": "Φαρμακονήσι" }'::jsonb WHERE code = 'location.farmakonisi';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Lesvos", "textEL": "Λέσβος" }'::jsonb WHERE code = 'location.lesvos';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Chios", "textEL": "Χίος" }'::jsonb WHERE code = 'location.chios';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Samos", "textEL": "Σάμος" }'::jsonb WHERE code = 'location.samos';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Lemnos", "textEL": "Λήμνος" }'::jsonb WHERE code = 'location.lemnos';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Thasos", "textEL": "Θάσος" }'::jsonb WHERE code = 'location.thasos';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Imbros", "textEL": "Ίμβρος" }'::jsonb WHERE code = 'location.imbros';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Ikaria", "textEL": "Ικαρία" }'::jsonb WHERE code = 'location.ikaria';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Samothraki", "textEL": "Σαμοθράκη" }'::jsonb WHERE code = 'location.samothraki';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Agios Efstratios", "textEL": "Άγιος Ευστράτιος" }'::jsonb WHERE code = 'location.agios-efstratios';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Psara", "textEL": "Ψαρά" }'::jsonb WHERE code = 'location.psara';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Tenedos", "textEL": "Τένεδος" }'::jsonb WHERE code = 'location.tenedos';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Fourni", "textEL": "Φούρνοι" }'::jsonb WHERE code = 'location.fourni';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Oinousses", "textEL": "Οινουσσες" }'::jsonb WHERE code = 'location.oinousses';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Naxos", "textEL": "Νάξος" }'::jsonb WHERE code = 'location.naxos';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Andros", "textEL": "Άνδρος" }'::jsonb WHERE code = 'location.andros';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Paros", "textEL": "Πάρος" }'::jsonb WHERE code = 'location.paros';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Tinos", "textEL": "Τήνος" }'::jsonb WHERE code = 'location.tinos';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Milos", "textEL": "Μήλος" }'::jsonb WHERE code = 'location.milos';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Kea", "textEL": "Κέα" }'::jsonb WHERE code = 'location.kea';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Amorgos", "textEL": "Αμοργός" }'::jsonb WHERE code = 'location.amorgos';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Ios", "textEL": "Ίος" }'::jsonb WHERE code = 'location.ios';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Kythnos", "textEL": "Κύθνος" }'::jsonb WHERE code = 'location.kythnos';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Mykonos", "textEL": "Μύκονος" }'::jsonb WHERE code = 'location.mykonos';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Syros", "textEL": "Σύρος" }'::jsonb WHERE code = 'location.syros';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Sifnos", "textEL": "Σίφνος" }'::jsonb WHERE code = 'location.sifnos';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Sikinos", "textEL": "Σίκινος" }'::jsonb WHERE code = 'location.sikinos';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Anafi", "textEL": "Ανάφη" }'::jsonb WHERE code = 'location.anafi';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Kimolos", "textEL": "Κίμωλος" }'::jsonb WHERE code = 'location.kimolos';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Antiparos", "textEL": "Αντίπαρος" }'::jsonb WHERE code = 'location.antiparos';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Folegandros", "textEL": "Φολέγανδρος" }'::jsonb WHERE code = 'location.folegandros';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Makronisos", "textEL": "Μακρόνησος" }'::jsonb WHERE code = 'location.makronisos';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Polyaigos", "textEL": "Πολύαιγος" }'::jsonb WHERE code = 'location.polyaigos';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Irakleia", "textEL": "Ηρακλειά" }'::jsonb WHERE code = 'location.irakleia';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Gyaros", "textEL": "Γυάρος" }'::jsonb WHERE code = 'location.gyaros';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Keros", "textEL": "Κέρος" }'::jsonb WHERE code = 'location.keros';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Rineia", "textEL": "Ρήνεια" }'::jsonb WHERE code = 'location.rineia';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Donousa", "textEL": "Δονούσα" }'::jsonb WHERE code = 'location.donousa';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Therasia", "textEL": "Θηρασιά" }'::jsonb WHERE code = 'location.therasia';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Schoinousa", "textEL": "Σχοινούσα" }'::jsonb WHERE code = 'location.schoinousa';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Antimilos", "textEL": "Αντίμηλος" }'::jsonb WHERE code = 'location.antimilos';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Despotiko", "textEL": "Δεσποτικό" }'::jsonb WHERE code = 'location.despotiko';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Ano Koufonisi", "textEL": "Άνω Κουφονήσι" }'::jsonb WHERE code = 'location.ano-koufonisi';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Kato Koufonisi", "textEL": "Κάτω Κουφονήσι" }'::jsonb WHERE code = 'location.kato-koufonisi';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Delos", "textEL": "Δήλος" }'::jsonb WHERE code = 'location.delos';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Skyros", "textEL": "Σκύρος" }'::jsonb WHERE code = 'location.skyros';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Skopelos", "textEL": "Σκόπελος" }'::jsonb WHERE code = 'location.skopelos';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Alonissos", "textEL": "Αλόννησος" }'::jsonb WHERE code = 'location.alonissos';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Skiathos", "textEL": "Σκιάθος" }'::jsonb WHERE code = 'location.skiathos';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Kyra Panagia", "textEL": "Κυρά Παναγιά" }'::jsonb WHERE code = 'location.kyra-panagia';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Peristera", "textEL": "Περιστέρα" }'::jsonb WHERE code = 'location.peristera';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Gioura", "textEL": "Γιούρα" }'::jsonb WHERE code = 'location.gioura';
UPDATE skp_location SET name = COALESCE(name, '{}'::jsonb) || '{ "textEN": "Pserimos", "textEL": "Ψέριμος" }'::jsonb WHERE code = 'location.pserimos';