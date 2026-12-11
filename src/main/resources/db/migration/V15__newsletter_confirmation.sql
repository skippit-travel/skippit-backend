ALTER TABLE skp_newsletter
    ADD COLUMN confirmation_sent_at timestamp(6) without time zone,
    ADD COLUMN confirmed_at timestamp(6) without time zone;

ALTER TABLE skp_email_template
    DROP CONSTRAINT skp_email_template_event_check,
    ADD CONSTRAINT skp_email_template_event_check CHECK (event IN (
        'REGISTER', 'PASSWORD_FORGOT', 'PASSWORD_CHANGE',
        'NEWSLETTER_CONFIRM', 'NEWSLETTER_SUBSCRIBE', 'NEWSLETTER_UNSUBSCRIBE',
        'BOOKING_REQUEST_USER', 'BOOKING_REQUEST_BUSINESS', 'BOOKING_REQUEST_APPROVE', 'BOOKING_REQUEST_REJECT', 'BOOKING_CANCELED'
    ));

WITH template AS (
    INSERT INTO skp_email_template (id, inserted_at, updated_at, status, event)
    VALUES (nextval('skp_email_template_seq'), now(), now(), 'ACTIVE', 'NEWSLETTER_CONFIRM')
    RETURNING id
)
INSERT INTO skp_email_translation (id, inserted_at, updated_at, status, locale, subject, body, email_template_fk)
SELECT nextval('skp_email_translation_seq'), now(), now(), 'ACTIVE', 'en', 'Confirm your subscription to the Skippit newsletter',
'<p>Please click on the link below to confirm that you want the Skippit newsletter.</p>
<a th:href="${confirmationLink}">Confirm</a>
<p>If it wasn''t you, please ignore this email.</p>', id
FROM template;
