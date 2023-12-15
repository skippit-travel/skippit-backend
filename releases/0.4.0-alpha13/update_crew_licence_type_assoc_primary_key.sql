ALTER TABLE skp_crew_licence_type_assoc DROP CONSTRAINT skp_crew_licence_type_assoc_pkey;
ALTER TABLE skp_crew_licence_type_assoc ADD PRIMARY KEY (crew_fk, type);