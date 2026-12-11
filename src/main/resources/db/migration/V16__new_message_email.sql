-- V15 adds NEWSLETTER_CONFIRM: without it here, this check would refuse the template V15 inserts.
ALTER TABLE msg_message ADD COLUMN emailed_at timestamp(6) with time zone;

ALTER TABLE skp_email_template
    DROP CONSTRAINT skp_email_template_event_check,
    ADD CONSTRAINT skp_email_template_event_check CHECK (event IN (
        'REGISTER', 'PASSWORD_FORGOT', 'PASSWORD_CHANGE',
        'NEWSLETTER_CONFIRM', 'NEWSLETTER_SUBSCRIBE', 'NEWSLETTER_UNSUBSCRIBE',
        'BOOKING_REQUEST_USER', 'BOOKING_REQUEST_BUSINESS', 'BOOKING_REQUEST_APPROVE', 'BOOKING_REQUEST_REJECT', 'BOOKING_CANCELED',
        'NEW_MESSAGE'
    ));

WITH template AS (
    INSERT INTO skp_email_template (id, inserted_at, updated_at, status, event)
    VALUES (nextval('skp_email_template_seq'), now(), now(), 'ACTIVE', 'NEW_MESSAGE')
    RETURNING id
)
INSERT INTO skp_email_translation (id, inserted_at, updated_at, status, locale, subject, body, email_template_fk)
SELECT nextval('skp_email_translation_seq'), now(), now(), 'ACTIVE', 'en', 'You have a new message on Skippit',
'<p th:text="${senderName ?: ''Someone''} + '' sent you a message on Skippit.''"></p>
<a th:href="${conversationLink}">Read and reply</a>', id
FROM template;
