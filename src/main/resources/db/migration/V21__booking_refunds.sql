ALTER TABLE skp_settings ADD COLUMN partial_refund_percent integer NOT NULL DEFAULT 50;

ALTER TABLE skp_booking
    ADD COLUMN partial_refund_percent integer,
    ADD COLUMN refund_amount integer,
    ADD COLUMN refunded_at timestamp(6) without time zone;

UPDATE skp_booking SET partial_refund_percent = 50 WHERE partial_refund_date IS NOT NULL;

ALTER TABLE skp_booking ALTER COLUMN partial_refund_percent SET DEFAULT 50;

ALTER TABLE skp_email_template
    DROP CONSTRAINT skp_email_template_event_check,
    ADD CONSTRAINT skp_email_template_event_check CHECK (event IN (
        'REGISTER', 'PASSWORD_FORGOT', 'PASSWORD_CHANGE',
        'NEWSLETTER_CONFIRM', 'NEWSLETTER_SUBSCRIBE', 'NEWSLETTER_UNSUBSCRIBE',
        'BOOKING_REQUEST_USER', 'BOOKING_REQUEST_BUSINESS', 'BOOKING_REQUEST_APPROVE', 'BOOKING_REQUEST_REJECT', 'BOOKING_REQUEST_EXPIRED',
        'INSTANT_BOOKING_USER', 'INSTANT_BOOKING_BUSINESS', 'INSTANT_BOOKING_EXPIRED',
        'BOOKING_CANCELED', 'BOOKING_CANCELED_BUSINESS', 'BOOKING_REFUNDED',
        'NEW_MESSAGE'
    ));

WITH template AS (
    INSERT INTO skp_email_template (id, inserted_at, updated_at, status, event)
    VALUES (nextval('skp_email_template_seq'), now(), now(), 'ACTIVE', 'BOOKING_REFUNDED')
    RETURNING id
)
INSERT INTO skp_email_translation (id, inserted_at, updated_at, status, locale, subject, body, email_template_fk)
SELECT nextval('skp_email_translation_seq'), now(), now(), 'ACTIVE', 'en', 'Your refund is on its way',
'<p th:text="''We refunded €'' + ${amount} + '' for your booking from '' + ${from} + '' to '' + ${to} + ''. It can take a few days to show up on your card.''"></p>', id
FROM template;
