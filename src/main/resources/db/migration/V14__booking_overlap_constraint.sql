CREATE EXTENSION IF NOT EXISTS btree_gist;

ALTER TABLE skp_booking ADD COLUMN overlaps_earlier_booking boolean NOT NULL DEFAULT false;

-- an exclusion constraint cannot skip existing rows (no NOT VALID), so bookings that already overlap an earlier one keep their data and are left out of it
DO $$
DECLARE
    overlap record;
BEGIN
    FOR overlap IN
        WITH blocking AS (
            SELECT id, product_fk, daterange(date_from::date, date_to::date) AS days
            FROM skp_booking
            WHERE status = 'ACTIVE' AND book_status IN ('APPROVAL_PENDING', 'APPROVED') AND date_from < date_to
        )
        UPDATE skp_booking SET overlaps_earlier_booking = true
        FROM blocking later
        JOIN blocking earlier ON earlier.product_fk = later.product_fk AND earlier.id < later.id AND earlier.days && later.days
        WHERE skp_booking.id = later.id
        RETURNING later.id, earlier.id AS earlier_id
    LOOP
        RAISE NOTICE 'skp_booking %: overlaps booking %, left out of skp_booking_no_overlap', overlap.id, overlap.earlier_id;
    END LOOP;
END
$$;

-- date_from < date_to leaves out rows daterange would reject, and missing dates, which it would read as unlimited
ALTER TABLE skp_booking
    ADD CONSTRAINT skp_booking_no_overlap
    EXCLUDE USING gist (product_fk WITH =, daterange(date_from::date, date_to::date) WITH &&)
    WHERE (status = 'ACTIVE' AND book_status IN ('APPROVAL_PENDING', 'APPROVED') AND date_from < date_to AND NOT overlaps_earlier_booking);
