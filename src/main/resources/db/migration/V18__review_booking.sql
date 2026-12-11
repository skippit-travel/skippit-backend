ALTER TABLE skp_review
    ADD COLUMN booking_fk bigint UNIQUE REFERENCES skp_booking (id),
    ALTER COLUMN description TYPE varchar(1000);
