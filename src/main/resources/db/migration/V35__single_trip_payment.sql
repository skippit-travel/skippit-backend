ALTER TABLE skp_booking
    ADD COLUMN payment_held_at timestamp(6) without time zone,
    ADD COLUMN payment_due_at timestamp(6) without time zone,
    ADD COLUMN failed_braintree_id varchar(255);

ALTER TABLE skp_email_template
    DROP CONSTRAINT skp_email_template_event_check,
    ADD CONSTRAINT skp_email_template_event_check CHECK (event IN (
        'REGISTER', 'PASSWORD_FORGOT', 'PASSWORD_CHANGE',
        'NEWSLETTER_CONFIRM', 'NEWSLETTER_SUBSCRIBE', 'NEWSLETTER_UNSUBSCRIBE',
        'BOOKING_REQUEST_USER', 'BOOKING_REQUEST_BUSINESS', 'BOOKING_REQUEST_APPROVE', 'BOOKING_REQUEST_REJECT', 'BOOKING_REQUEST_EXPIRED',
        'INSTANT_BOOKING_USER', 'INSTANT_BOOKING_BUSINESS', 'INSTANT_BOOKING_EXPIRED',
        'BOOKING_PAYMENT_DUE', 'BOOKING_PAYMENT_DUE_BUSINESS', 'BOOKING_PAID_BUSINESS',
        'BOOKING_CANCELED', 'BOOKING_CANCELED_BUSINESS', 'BOOKING_REFUNDED',
        'NEW_MESSAGE'
    ));

WITH template AS (
    INSERT INTO skp_email_template (id, inserted_at, updated_at, status, event)
    SELECT nextval('skp_email_template_seq'), now(), now(), 'ACTIVE', event
    FROM (VALUES ('BOOKING_PAYMENT_DUE'), ('BOOKING_PAYMENT_DUE_BUSINESS'), ('BOOKING_PAID_BUSINESS')) AS new_template (event)
    RETURNING id, event
)
INSERT INTO skp_email_translation (id, inserted_at, updated_at, status, locale, subject, body, email_template_fk)
SELECT nextval('skp_email_translation_seq'), now(), now(), 'ACTIVE', translation.locale, translation.subject, translation.body, template.id
FROM template
JOIN (VALUES
    ('BOOKING_PAYMENT_DUE', 'en', 'Your booking still has to be paid',
     '<p th:text="|Your request for ${fromDate} to ${toDate} was accepted, but we could not charge a card for it, so it is not booked yet.|"></p>
<p th:text="|Pay by ${dueTime} (Athens time), or the booking is canceled.|"></p>
<a th:href="${bookingLink}">Pay now</a>'),
    ('BOOKING_PAYMENT_DUE', 'el', 'Η κράτησή σας δεν έχει πληρωθεί ακόμα',
     '<p th:text="|Το αίτημά σας για το διάστημα ${fromDate} – ${toDate} έγινε δεκτό, αλλά δεν μπορέσαμε να χρεώσουμε κάρτα, οπότε η κράτηση δεν έχει γίνει ακόμα.|"></p>
<p th:text="|Πληρώστε έως ${dueTime} (ώρα Αθήνας), αλλιώς η κράτηση ακυρώνεται.|"></p>
<a th:href="${bookingLink}">Πληρωμή</a>'),
    ('BOOKING_PAYMENT_DUE_BUSINESS', 'en', 'A booking waits for the customer''s payment',
     '<p th:text="|The booking for ${fromDate} to ${toDate} is accepted, but we could not charge the customer, so it is not final yet.|"></p>
<p th:text="|We asked the customer to pay. If they do not pay by ${dueTime} (Athens time), the booking is canceled. You do not need to do anything.|"></p>'),
    ('BOOKING_PAYMENT_DUE_BUSINESS', 'el', 'Μια κράτηση περιμένει την πληρωμή του πελάτη',
     '<p th:text="|Η κράτηση για το διάστημα ${fromDate} – ${toDate} έγινε δεκτή, αλλά δεν μπορέσαμε να χρεώσουμε τον πελάτη, οπότε δεν είναι ακόμα οριστική.|"></p>
<p th:text="|Ζητήσαμε από τον πελάτη να πληρώσει. Αν δεν πληρώσει έως ${dueTime} (ώρα Αθήνας), η κράτηση ακυρώνεται. Δεν χρειάζεται να κάνετε κάτι.|"></p>'),
    ('BOOKING_PAID_BUSINESS', 'en', 'The customer paid the booking',
     '<p th:text="|The customer paid the booking for ${fromDate} to ${toDate}.|"></p>'),
    ('BOOKING_PAID_BUSINESS', 'el', 'Ο πελάτης πλήρωσε την κράτηση',
     '<p th:text="|Ο πελάτης πλήρωσε την κράτηση για το διάστημα ${fromDate} – ${toDate}.|"></p>')
) AS translation (event, locale, subject, body) USING (event);
