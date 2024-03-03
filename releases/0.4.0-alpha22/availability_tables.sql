-- Rename old availability tables
ALTER TABLE skp_availability_period RENAME TO skp_availability_period_old;
ALTER TABLE skp_availability_date RENAME TO skp_availability_date_old;

ALTER INDEX IF EXISTS skp_availability_period_pkey RENAME TO skp_availability_period_old_pkey;
ALTER SEQUENCE IF EXISTS skp_availability_period_seq RENAME TO skp_availability_period_old_seq;
DROP INDEX IF EXISTS availability_period_id_idx;
DROP INDEX IF EXISTS availability_period_availability_fk_idx;

ALTER INDEX IF EXISTS skp_availability_date_pkey RENAME TO skp_availability_date_old_pkey;
ALTER SEQUENCE IF EXISTS skp_availability_date_seq RENAME TO skp_availability_date_old_seq;
DROP INDEX IF EXISTS availability_date_idx;
DROP INDEX IF EXISTS availability_date_availability_period_fk_idx;

-- Create new availability table
create table skp_availability_date
(
    id              bigint not null primary key,
    amount          integer,
    date            timestamp(6),
    discount        integer,
    availability_fk bigint constraint fk83aogw17f7a2mme2015bp3xkx references skp_availability
);

create index availability_date_idx
    on skp_availability_date (id);

create index availability_date_availability_fk_idx
    on skp_availability_date (availability_fk);

create sequence skp_availability_date_seq
    increment by 50;

-- Migrate data from old availability tables
INSERT INTO skp_availability_date (id, date, amount, availability_fk)
SELECT nextval('skp_availability_date_seq'), av_date.date, period.amount, period.availability_fk
FROM skp_availability_date_old av_date
INNER JOIN skp_availability_period_old period ON period.id = av_date.availability_period_fk;

-- Delete old availability tables
DROP TABLE skp_availability_date_old;
DROP TABLE skp_availability_period_old;
DROP SEQUENCE IF EXISTS skp_availability_period_old_seq;
DROP SEQUENCE IF EXISTS skp_availability_date_old_seq;
