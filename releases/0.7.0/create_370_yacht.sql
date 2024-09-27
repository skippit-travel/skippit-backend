-- Create table for Yacht
CREATE TABLE skp_yacht (
    discriminator VARCHAR(255) DEFAULT 'YACHT',
    id BIGINT NOT NULL PRIMARY KEY,
    name VARCHAR(255),
    draught FLOAT,
    engine_power FLOAT,
    genoa_type_id BIGINT,
    fuel_tank INTEGER,
    water_tank INTEGER,
    wc INTEGER,
    cabins INTEGER,
    berths INTEGER,
    max_persons INTEGER,
    check_in_time TIMESTAMP(6),
    check_out_time TIMESTAMP(6),
    check_in_days jsonb,
    check_out_days jsonb,
    main_image VARCHAR(255),
    images JSONB,
    model_fk BIGINT,
    sail_type_fk BIGINT,
    steering_type_fk BIGINT,
    location_fk BIGINT,
    -- Foreign key constraints
    CONSTRAINT fk_model FOREIGN KEY (model_fk) REFERENCES ycht_model(id),
    CONSTRAINT fk_sail_type FOREIGN KEY (sail_type_fk) REFERENCES ycht_sail_type(id),
    CONSTRAINT fk_steering_type FOREIGN KEY (steering_type_fk) REFERENCES ycht_steering_type(id),
    CONSTRAINT fk_location FOREIGN KEY (location_fk) REFERENCES skp_location(id)
);

-- Create index for Yacht
CREATE INDEX skp_yacht_id_idx ON skp_yacht(id);


-- Create association table for Yacht and Equipment
CREATE TABLE skp_yacht_equipment_assoc (
    quantity INTEGER,
    yacht_fk BIGINT,
    equipment_fk BIGINT,
    CONSTRAINT fk_yacht FOREIGN KEY (yacht_fk) REFERENCES skp_yacht(id),
    CONSTRAINT fk_equipment FOREIGN KEY (equipment_fk) REFERENCES ycht_equipment(id),
    PRIMARY KEY (yacht_fk, equipment_fk)
);

-- Create indexes for YachtEquipmentAssoc
CREATE INDEX skp_yacht_equipment_assoc_idx ON skp_yacht_equipment_assoc(yacht_fk, equipment_fk);
CREATE INDEX skp_yacht_equipment_assoc_yacht_fk_idx ON skp_yacht_equipment_assoc(yacht_fk);
CREATE INDEX skp_yacht_equipment_assoc_equipment_fk_idx ON skp_yacht_equipment_assoc(equipment_fk);