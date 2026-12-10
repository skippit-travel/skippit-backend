UPDATE skp_booking SET date_to = date_to + INTERVAL '1 day' WHERE date_to IS NOT NULL;
