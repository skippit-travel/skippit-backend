DO $$
DECLARE
    duplicate record;
BEGIN
    FOR duplicate IN
        SELECT provider, id, kept_id FROM (
            SELECT 'google_id' AS provider, id, first_value(id) OVER (PARTITION BY google_id ORDER BY coalesce(status, '') IN ('DELETED', 'DISABLED'), last_login DESC NULLS LAST, id) AS kept_id
            FROM skp_user WHERE google_id IS NOT NULL
            UNION ALL
            SELECT 'facebook_id', id, first_value(id) OVER (PARTITION BY facebook_id ORDER BY coalesce(status, '') IN ('DELETED', 'DISABLED'), last_login DESC NULLS LAST, id)
            FROM skp_user WHERE facebook_id IS NOT NULL
            UNION ALL
            SELECT 'twitter_id', id, first_value(id) OVER (PARTITION BY twitter_id ORDER BY coalesce(status, '') IN ('DELETED', 'DISABLED'), last_login DESC NULLS LAST, id)
            FROM skp_user WHERE twitter_id IS NOT NULL
        ) ids
        WHERE id <> kept_id
    LOOP
        RAISE NOTICE 'skp_user %: % cleared, user % keeps it', duplicate.id, duplicate.provider, duplicate.kept_id;
        EXECUTE format('UPDATE skp_user SET %I = NULL WHERE id = $1', duplicate.provider) USING duplicate.id;
    END LOOP;
END
$$;

ALTER TABLE skp_user
    ADD CONSTRAINT skp_user_google_id_key UNIQUE (google_id),
    ADD CONSTRAINT skp_user_facebook_id_key UNIQUE (facebook_id),
    ADD CONSTRAINT skp_user_twitter_id_key UNIQUE (twitter_id);
