CREATE TABLE skp_crew_region_assoc (
    crew_fk BIGINT NOT NULL,
    region_fk BIGINT NOT NULL,
    PRIMARY KEY (crew_fk, region_fk),
    CONSTRAINT fk_crew FOREIGN KEY (crew_fk) REFERENCES skp_crew (id),
    CONSTRAINT fk_region FOREIGN KEY (region_fk) REFERENCES skp_region (id)
);

-- Indexes for optimization
CREATE INDEX skp_crew_region_assoc_idx ON skp_crew_region_assoc (crew_fk, region_fk);
CREATE INDEX skp_crew_region_assoc_crew_fk_idx ON skp_crew_region_assoc (crew_fk);
CREATE INDEX skp_crew_region_assoc_region_fk_idx ON skp_crew_region_assoc (region_fk);