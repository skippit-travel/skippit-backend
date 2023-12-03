ALTER TABLE skp_account RENAME TO skp_crew;
ALTER TABLE skp_account_area_group_assoc RENAME TO skp_crew_area_group_assoc;
ALTER TABLE skp_account_language_assoc RENAME TO skp_crew_language_assoc;
ALTER TABLE skp_account_licence_type_assoc RENAME TO skp_crew_licence_type_assoc;
ALTER TABLE skp_account_qualification_assoc RENAME TO skp_crew_qualification_assoc;
ALTER TABLE skp_account_tag_assoc RENAME TO skp_crew_tag_assoc;
ALTER TABLE skp_account_type_assoc RENAME TO skp_crew_type_assoc;
ALTER TABLE skp_user_account_assoc RENAME TO skp_user_crew_assoc;
ALTER TABLE skp_account_review_assoc RENAME TO skp_crew_review_assoc;

ALTER TABLE skp_crew_area_group_assoc RENAME COLUMN account_fk TO crew_fk;
ALTER TABLE skp_crew_language_assoc RENAME COLUMN account_fk TO crew_fk;
ALTER TABLE skp_crew_licence_type_assoc RENAME COLUMN account_fk TO crew_fk;
ALTER TABLE skp_crew_qualification_assoc RENAME COLUMN account_fk TO crew_fk;
ALTER TABLE skp_crew_tag_assoc RENAME COLUMN account_fk TO crew_fk;
ALTER TABLE skp_crew_type_assoc RENAME COLUMN account_fk TO crew_fk;
ALTER TABLE skp_user_crew_assoc RENAME COLUMN account_fk TO crew_fk;
ALTER TABLE skp_availability RENAME COLUMN account_fk TO crew_fk;
ALTER TABLE skp_order RENAME COLUMN account_fk TO crew_fk;
ALTER TABLE skp_file RENAME COLUMN account_fk TO crew_fk;
ALTER TABLE skp_crew_review_assoc RENAME COLUMN account_fk TO crew_fk;
ALTER TABLE skp_newsletter RENAME COLUMN account_types TO crew_types;

ALTER SEQUENCE skp_account_seq RENAME TO skp_crew_seq;
ALTER SEQUENCE skp_account_qualification_assoc_seq RENAME TO skp_crew_qualification_assoc_seq;
DROP SEQUENCE IF EXISTS skp_profile_qualification_assoc_seq;

ALTER TABLE skp_crew
    DROP CONSTRAINT skp_account_pkey CASCADE,
    ADD PRIMARY KEY(id);
ALTER TABLE skp_crew_area_group_assoc
    DROP CONSTRAINT skp_account_area_group_assoc_pkey CASCADE,
    ADD PRIMARY KEY(crew_fk, area_group_fk);
ALTER TABLE skp_crew_language_assoc
    DROP CONSTRAINT skp_account_language_assoc_pkey CASCADE,
    ADD PRIMARY KEY(crew_fk, language_fk);
ALTER TABLE skp_crew_licence_type_assoc
    DROP CONSTRAINT skp_account_licence_type_assoc_pkey CASCADE,
    ADD PRIMARY KEY(crew_fk);
ALTER TABLE skp_crew_qualification_assoc
    DROP CONSTRAINT skp_account_qualification_assoc_pkey CASCADE,
    ADD PRIMARY KEY(id);
ALTER TABLE skp_crew_tag_assoc
    DROP CONSTRAINT skp_account_tag_assoc_pkey CASCADE,
    ADD PRIMARY KEY(crew_fk, tag_fk);
ALTER TABLE skp_crew_type_assoc
    DROP CONSTRAINT skp_account_type_assoc_pkey CASCADE,
    ADD PRIMARY KEY(crew_fk, type);
ALTER TABLE skp_user_crew_assoc
    DROP CONSTRAINT skp_user_account_assoc_pkey CASCADE,
    ADD PRIMARY KEY(crew_fk, user_fk);
ALTER TABLE skp_crew_review_assoc
    DROP CONSTRAINT skp_account_review_assoc_pkey CASCADE,
    ADD PRIMARY KEY(crew_fk, review_fk);

DROP INDEX IF EXISTS account_id_idx;
DROP INDEX IF EXISTS account_area_group_assoc_idx;
DROP INDEX IF EXISTS account_area_group_assoc_account_fk_idx;
DROP INDEX IF EXISTS account_area_group_assoc_area_group_fk_idx;
DROP INDEX IF EXISTS account_language_assoc_idx;
DROP INDEX IF EXISTS account_language_assoc_account_fk_idx;
DROP INDEX IF EXISTS account_language_assoc_language_fk_idx;
DROP INDEX IF EXISTS account_licence_type_assoc_account_fk_idx;
DROP INDEX IF EXISTS account_qualification_assoc_id_idx;
DROP INDEX IF EXISTS account_qualification_assoc_account_fk_idx;
DROP INDEX IF EXISTS account_qualification_assoc_qualification_fk_idx;
DROP INDEX IF EXISTS account_qualification_assoc_photo_fk_idx;
DROP INDEX IF EXISTS account_tag_assoc_id_idx;
DROP INDEX IF EXISTS account_tag_assoc_account_fk_idx;
DROP INDEX IF EXISTS account_tag_assoc_tag_fk_idx;
DROP INDEX IF EXISTS account_type_assoc_idx;
DROP INDEX IF EXISTS account_type_assoc_account_fk_idx;
DROP INDEX IF EXISTS user_account_assoc_idx;
DROP INDEX IF EXISTS user_account_assoc_user_fk_idx;
DROP INDEX IF EXISTS user_account_assoc_account_fk_idx;
DROP INDEX IF EXISTS availability_account_fk_idx;
DROP INDEX IF EXISTS order_account_fk_idx;
DROP INDEX IF EXISTS file_account_fk_idx;
DROP INDEX IF EXISTS account_review_assoc_id_idx;
DROP INDEX IF EXISTS account_review_assoc_account_fk_idx;
DROP INDEX IF EXISTS account_review_assoc_review_fk_idx;

CREATE INDEX crew_id_idx ON skp_crew (id);
CREATE INDEX crew_area_group_assoc_idx ON skp_crew_area_group_assoc (crew_fk,area_group_fk);
CREATE INDEX crew_area_group_assoc_crew_fk_idx ON skp_crew_area_group_assoc (crew_fk);
CREATE INDEX crew_area_group_assoc_area_group_fk_idx ON skp_crew_area_group_assoc (area_group_fk);
CREATE INDEX crew_language_assoc_idx ON skp_crew_language_assoc (crew_fk,language_fk);
CREATE INDEX crew_language_assoc_crew_fk_idx ON skp_crew_language_assoc (crew_fk);
CREATE INDEX crew_language_assoc_language_fk_idx ON skp_crew_language_assoc (language_fk);
CREATE INDEX crew_licence_type_assoc_crew_fk_idx ON skp_crew_licence_type_assoc (crew_fk);
CREATE INDEX crew_qualification_assoc_id_idx ON skp_crew_qualification_assoc (id);
CREATE INDEX crew_qualification_assoc_crew_fk_idx ON skp_crew_qualification_assoc (crew_fk);
CREATE INDEX crew_qualification_assoc_qualification_fk_idx ON skp_crew_qualification_assoc (qualification_fk);
CREATE INDEX crew_qualification_assoc_photo_fk_idx ON skp_crew_qualification_assoc (photo_fk);
CREATE INDEX crew_tag_assoc_id_idx ON skp_crew_tag_assoc (crew_fk,tag_fk);
CREATE INDEX crew_tag_assoc_crew_fk_idx ON skp_crew_tag_assoc (crew_fk);
CREATE INDEX crew_tag_assoc_tag_fk_idx ON skp_crew_tag_assoc (tag_fk);
CREATE INDEX crew_type_assoc_idx ON skp_crew_type_assoc (crew_fk);
CREATE INDEX user_crew_assoc_idx ON skp_user_crew_assoc (user_fk,crew_fk);
CREATE INDEX user_crew_assoc_user_fk_idx ON skp_user_crew_assoc (user_fk);
CREATE INDEX user_crew_assoc_crew_fk_idx ON skp_user_crew_assoc (crew_fk);
CREATE INDEX availability_crew_fk_idx ON skp_availability (crew_fk);
CREATE INDEX order_crew_fk_idx ON skp_order (crew_fk);
CREATE INDEX file_crew_fk_idx ON skp_file (crew_fk);
CREATE INDEX crew_review_assoc_id_idx ON skp_crew_review_assoc (crew_fk,review_fk);
CREATE INDEX crew_review_assoc_crew_fk_idx ON skp_crew_review_assoc (crew_fk);
CREATE INDEX crew_review_assoc_review_fk_idx ON skp_crew_review_assoc (review_fk);

DROP TABLE IF EXISTS skp_file_account_assoc;
DROP INDEX IF EXISTS file_account_assoc_idx;
DROP INDEX IF EXISTS file_account_assoc_file_fk_idx;
DROP INDEX IF EXISTS file_account_assoc_account_fk_idx;