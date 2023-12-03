ALTER TABLE skp_licence_type_assoc RENAME TO skp_account_licence_type_assoc;
ALTER TABLE skp_profile_qualification_assoc RENAME TO skp_account_qualification_assoc;

ALTER SEQUENCE skp_profile_qualification_assoc_seq RENAME TO skp_account_qualification_assoc_seq;

DROP INDEX licence_type_assoc_account_fk_idx;
DROP INDEX profile_qualification_assoc_id_idx;
DROP INDEX profile_qualification_assoc_qualification_fk_idx;

CREATE INDEX account_licence_type_assoc_account_fk_idx
    ON skp_account_licence_type_assoc (account_fk);

CREATE INDEX account_qualification_assoc_id_idx
    ON skp_account_qualification_assoc (id);

CREATE INDEX account_qualification_assoc_qualification_fk_idx
    ON skp_account_qualification_assoc (qualification_fk);