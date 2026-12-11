ALTER TABLE skp_booking ADD COLUMN old_book_status varchar(255);

-- statuses from before 2024, which the app cannot load; CANCELED because nothing pays out, refunds or emails for it
UPDATE skp_booking
SET old_book_status = book_status, book_status = 'CANCELED', payment_status = coalesce(payment_status, 'PAYMENT_PENDING')
WHERE book_status NOT IN ('APPROVAL_PENDING', 'APPROVED', 'REJECTED', 'CANCELED');
