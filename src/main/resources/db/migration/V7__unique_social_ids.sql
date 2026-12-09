DO $$
DECLARE
    social_column text;
    duplicate record;
BEGIN
    FOREACH social_column IN ARRAY ARRAY['google_id', 'facebook_id', 'twitter_id'] LOOP
        FOR duplicate IN EXECUTE format($query$
            SELECT id, kept_id FROM (
                SELECT id, first_value(id) OVER (
                    PARTITION BY %1$I
                    ORDER BY coalesce(status, '') IN ('DELETED', 'DISABLED'), last_login DESC NULLS LAST, id
                ) AS kept_id
                FROM skp_user WHERE %1$I IS NOT NULL
            ) ranked
            WHERE id <> kept_id
        $query$, social_column)
        LOOP
            RAISE NOTICE 'skp_user %: % cleared, user % keeps it', duplicate.id, social_column, duplicate.kept_id;
            EXECUTE format('UPDATE skp_user SET %I = NULL WHERE id = $1', social_column) USING duplicate.id;
        END LOOP;
    END LOOP;
END
$$;

ALTER TABLE skp_user
    ADD CONSTRAINT skp_user_google_id_key UNIQUE (google_id),
    ADD CONSTRAINT skp_user_facebook_id_key UNIQUE (facebook_id),
    ADD CONSTRAINT skp_user_twitter_id_key UNIQUE (twitter_id);
