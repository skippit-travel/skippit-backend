ALTER TABLE skp_booking ADD COLUMN companion_fk bigint UNIQUE REFERENCES skp_booking (id) ON DELETE SET NULL;

UPDATE skp_email_translation
SET subject = 'A booking was canceled',
    body = '<p th:text="''The booking for '' + ${from} + '' to '' + ${to} + '' was canceled. The dates are free again.''"></p>'
WHERE subject = 'A customer canceled a booking'
  AND body = '<p th:text="''The customer canceled the booking for '' + ${from} + '' to '' + ${to} + ''. The dates are free again.''"></p>';
