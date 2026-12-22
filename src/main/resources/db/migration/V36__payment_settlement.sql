ALTER TABLE skp_booking
    ADD COLUMN payment_settled_at timestamp(6) without time zone,
    DROP CONSTRAINT IF EXISTS skp_booking_payment_status_check,
    ADD CONSTRAINT skp_booking_payment_status_check CHECK (payment_status IN ('PAYMENT_PENDING', 'PAYMENT_CONFIRMED', 'PAYMENT_FAILED'));

-- the three events of V35 are listed because it adds rows for them before this runs
ALTER TABLE skp_email_template
    DROP CONSTRAINT skp_email_template_event_check,
    ADD CONSTRAINT skp_email_template_event_check CHECK (event IN (
        'REGISTER', 'PASSWORD_FORGOT', 'PASSWORD_CHANGE',
        'NEWSLETTER_CONFIRM', 'NEWSLETTER_SUBSCRIBE', 'NEWSLETTER_UNSUBSCRIBE',
        'BOOKING_REQUEST_USER', 'BOOKING_REQUEST_BUSINESS', 'BOOKING_REQUEST_APPROVE', 'BOOKING_REQUEST_REJECT', 'BOOKING_REQUEST_EXPIRED',
        'INSTANT_BOOKING_USER', 'INSTANT_BOOKING_BUSINESS', 'INSTANT_BOOKING_EXPIRED',
        'BOOKING_PAYMENT_DUE', 'BOOKING_PAYMENT_DUE_BUSINESS', 'BOOKING_PAID_BUSINESS', 'BOOKING_PAYMENT_FAILED',
        'BOOKING_CANCELED', 'BOOKING_CANCELED_BUSINESS', 'BOOKING_REFUNDED',
        'NEW_MESSAGE'
    ));

WITH template AS (
    INSERT INTO skp_email_template (id, inserted_at, updated_at, status, event)
    VALUES (nextval('skp_email_template_seq'), now(), now(), 'ACTIVE', 'BOOKING_PAYMENT_FAILED')
    RETURNING id
)
INSERT INTO skp_email_translation (id, inserted_at, updated_at, status, locale, subject, body, email_template_fk)
SELECT nextval('skp_email_translation_seq'), now(), now(), 'ACTIVE', translation.locale, translation.subject, translation.body, template.id
FROM template
CROSS JOIN (VALUES
    ('en', 'A booking''s payment failed',
     '<p th:text="|The payment for booking ${bookings} (${from} to ${to}) failed after checkout: the bank refused it. It now counts as unpaid and nothing is owed to its owner. This does not cancel it: if it is still active, contact the customer.|"></p>'),
    ('el', 'Η πληρωμή μιας κράτησης απέτυχε',
     '<p th:text="|Η πληρωμή για την κράτηση ${bookings} (${fromDate} – ${toDate}) απέτυχε μετά την ολοκλήρωσή της: η τράπεζα την απέρριψε. Θεωρείται πλέον απλήρωτη και δεν οφείλεται ποσό στον ιδιοκτήτη. Αυτό δεν την ακυρώνει: αν είναι ακόμα ενεργή, επικοινωνήστε με τον πελάτη.|"></p>')
) AS translation (locale, subject, body);
