ALTER TABLE skp_booking
    ADD COLUMN departure_fk BIGINT,
    ADD CONSTRAINT fk_departure FOREIGN KEY (departure_fk) REFERENCES skp_location(id);

CREATE INDEX skp_booking_departure_fk_idx ON skp_booking USING btree (departure_fk);