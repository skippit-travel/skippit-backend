ALTER TABLE skp_crew
ADD COLUMN user_fk BIGINT;

UPDATE skp_crew
SET user_fk = (
    SELECT assoc.user_fk FROM skp_user_crew_assoc assoc WHERE assoc.crew_fk = skp_crew.id
)
WHERE user_fk IS NULL;

DROP TABLE skp_user_crew_assoc;