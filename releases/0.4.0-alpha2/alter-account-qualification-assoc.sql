ALTER TABLE skp_account_qualification_assoc
    ADD COLUMN photo_fk   bigint
    constraint fkj7s636vr03acnir15a88h9hou
    references skp_file;

CREATE INDEX account_qualification_assoc_account_fk_idx ON public.skp_account_qualification_assoc USING btree (account_fk);
CREATE INDEX account_qualification_assoc_photo_fk_idx ON public.skp_account_qualification_assoc USING btree (photo_fk);