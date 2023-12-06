ALTER TABLE skp_crew
    ADD COLUMN step character varying(255);

UPDATE skp_crew
SET step = 'STEP_1'
WHERE status = 'DRAFT';

UPDATE skp_crew
SET step = 'STEP_3'
WHERE status = 'PENDING' OR status = 'ACTIVE';