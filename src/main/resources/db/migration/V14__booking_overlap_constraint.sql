CREATE EXTENSION IF NOT EXISTS btree_gist;

-- an exclusion constraint cannot skip existing rows (no NOT VALID), so they start outside it and the loop below adds each one that fits
ALTER TABLE skp_booking ADD COLUMN overlaps_other_booking boolean NOT NULL DEFAULT true;
ALTER TABLE skp_booking ALTER COLUMN overlaps_other_booking SET DEFAULT false;

-- date_from < date_to leaves out rows daterange would reject, and missing dates, which it would read as unlimited
ALTER TABLE skp_booking
    ADD CONSTRAINT skp_booking_no_overlap
    EXCLUDE USING gist (product_fk WITH =, daterange(date_from::date, date_to::date) WITH &&)
    WHERE (status = 'ACTIVE' AND book_status IN ('APPROVAL_PENDING', 'APPROVED') AND date_from < date_to AND NOT overlaps_other_booking);

DO $$
DECLARE
    booking record;
BEGIN
    FOR booking IN SELECT id FROM skp_booking ORDER BY book_status <> 'APPROVED', id LOOP
        BEGIN
            UPDATE skp_booking SET overlaps_other_booking = false WHERE id = booking.id;
        EXCEPTION WHEN exclusion_violation THEN
            RAISE NOTICE 'skp_booking %: overlaps another booking, left out of skp_booking_no_overlap', booking.id;
        END;
    END LOOP;
END
$$;
