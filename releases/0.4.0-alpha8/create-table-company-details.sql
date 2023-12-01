CREATE TABLE IF NOT EXISTS public.skp_company_details
(
    id bigint NOT NULL,
    inserted_at timestamp(6) without time zone,
    status character varying(255),
    updated_at timestamp(6) without time zone,
    address character varying(255),
    name character varying(255),
    vat character varying(255),
    user_fk bigint,
    CONSTRAINT skp_company_details_pkey PRIMARY KEY (id),
    CONSTRAINT skp_company_details_user_fk FOREIGN KEY (user_fk)
        REFERENCES public.skp_user (id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION
);

CREATE INDEX IF NOT EXISTS company_details_id_idx ON public.skp_company_details USING btree (id ASC NULLS LAST);