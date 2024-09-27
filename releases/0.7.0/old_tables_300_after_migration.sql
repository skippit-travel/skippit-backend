ALTER TABLE skp_crew
    DROP COLUMN status,
    DROP COLUMN inserted_at,
    DROP COLUMN updated_at;

ALTER TABLE skp_availability DROP COLUMN crew_fk;
ALTER TABLE skp_booking DROP COLUMN crew_fk;