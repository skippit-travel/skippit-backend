ALTER TABLE skp_email_template
    DROP CONSTRAINT skp_email_template_event_check,
    ADD CONSTRAINT skp_email_template_event_check CHECK (event IN (
        'REGISTER', 'PASSWORD_FORGOT', 'PASSWORD_CHANGE',
        'NEWSLETTER_CONFIRM', 'NEWSLETTER_SUBSCRIBE', 'NEWSLETTER_UNSUBSCRIBE',
        'BOOKING_REQUEST_USER', 'BOOKING_REQUEST_BUSINESS', 'BOOKING_REQUEST_APPROVE', 'BOOKING_REQUEST_REJECT', 'BOOKING_REQUEST_EXPIRED',
        'BOOKING_CANCELED', 'BOOKING_CANCELED_BUSINESS',
        'NEW_MESSAGE'
    ));

WITH template AS (
    INSERT INTO skp_email_template (id, inserted_at, updated_at, status, event)
    SELECT nextval('skp_email_template_seq'), now(), now(), 'ACTIVE', event
    FROM (VALUES ('BOOKING_REQUEST_EXPIRED'), ('BOOKING_CANCELED_BUSINESS')) AS new_template (event)
    RETURNING id, event
)
INSERT INTO skp_email_translation (id, inserted_at, updated_at, status, locale, subject, body, email_template_fk)
SELECT nextval('skp_email_translation_seq'), now(), now(), 'ACTIVE', 'en', translation.subject, translation.body, template.id
FROM template
JOIN (VALUES
    ('BOOKING_REQUEST_EXPIRED', 'Booking request expired',
     '<p th:text="''The booking request for '' + ${from} + '' to '' + ${to} + '' got no answer within 24 hours, so it has expired. The dates are free again, and any hold on the card is released.''"></p>'),
    ('BOOKING_CANCELED_BUSINESS', 'A customer canceled a booking',
     '<p th:text="''The customer canceled the booking for '' + ${from} + '' to '' + ${to} + ''. The dates are free again.''"></p>')
) AS translation (event, subject, body) USING (event);
