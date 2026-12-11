UPDATE skp_booking
SET book_status = 'APPROVED'
WHERE status = 'ACTIVE' AND book_status = 'APPROVAL_PENDING' AND require_approval = false
  AND (payment_status = 'PAYMENT_CONFIRMED' OR EXISTS (SELECT FROM skp_settings WHERE skip_payment));

ALTER TABLE skp_email_template
    DROP CONSTRAINT skp_email_template_event_check,
    ADD CONSTRAINT skp_email_template_event_check CHECK (event IN (
        'REGISTER', 'PASSWORD_FORGOT', 'PASSWORD_CHANGE',
        'NEWSLETTER_CONFIRM', 'NEWSLETTER_SUBSCRIBE', 'NEWSLETTER_UNSUBSCRIBE',
        'BOOKING_REQUEST_USER', 'BOOKING_REQUEST_BUSINESS', 'BOOKING_REQUEST_APPROVE', 'BOOKING_REQUEST_REJECT', 'BOOKING_REQUEST_EXPIRED',
        'INSTANT_BOOKING_USER', 'INSTANT_BOOKING_BUSINESS', 'INSTANT_BOOKING_EXPIRED',
        'BOOKING_CANCELED', 'BOOKING_CANCELED_BUSINESS',
        'NEW_MESSAGE'
    ));

WITH template AS (
    INSERT INTO skp_email_template (id, inserted_at, updated_at, status, event)
    SELECT nextval('skp_email_template_seq'), now(), now(), 'ACTIVE', event
    FROM (VALUES ('INSTANT_BOOKING_USER'), ('INSTANT_BOOKING_BUSINESS'), ('INSTANT_BOOKING_EXPIRED')) AS new_template (event)
    RETURNING id, event
)
INSERT INTO skp_email_translation (id, inserted_at, updated_at, status, locale, subject, body, email_template_fk)
SELECT nextval('skp_email_translation_seq'), now(), now(), 'ACTIVE', 'en', translation.subject, translation.body, template.id
FROM template
JOIN (VALUES
    ('INSTANT_BOOKING_USER', 'Your booking is confirmed',
     '<p th:text="''Your booking for '' + ${from} + '' to '' + ${to} + '' is confirmed.''"></p>'),
    ('INSTANT_BOOKING_BUSINESS', 'You have a new booking',
     '<p th:text="''A customer booked you for '' + ${from} + '' to '' + ${to} + ''. You take instant bookings, so it is confirmed and needs no approval.''"></p>'),
    ('INSTANT_BOOKING_EXPIRED', 'Your booking was not paid in time',
     '<p th:text="''Your booking for '' + ${from} + '' to '' + ${to} + '' was not paid within 30 minutes, so it has expired. The dates are free again and you were not charged.''"></p>')
) AS translation (event, subject, body) USING (event);
