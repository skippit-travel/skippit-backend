-- the events of V35 and V36 are listed because they add rows for them before this runs
ALTER TABLE skp_email_template
    DROP CONSTRAINT skp_email_template_event_check,
    ADD CONSTRAINT skp_email_template_event_check CHECK (event IN (
        'REGISTER', 'PASSWORD_FORGOT', 'PASSWORD_CHANGE',
        'NEWSLETTER_CONFIRM', 'NEWSLETTER_SUBSCRIBE', 'NEWSLETTER_UNSUBSCRIBE',
        'BOOKING_REQUEST_USER', 'BOOKING_REQUEST_BUSINESS', 'BOOKING_REQUEST_APPROVE', 'BOOKING_REQUEST_REJECT', 'BOOKING_REQUEST_EXPIRED',
        'INSTANT_BOOKING_USER', 'INSTANT_BOOKING_BUSINESS', 'INSTANT_BOOKING_EXPIRED',
        'BOOKING_PAYMENT_DUE', 'BOOKING_PAYMENT_DUE_BUSINESS', 'BOOKING_PAID_BUSINESS', 'BOOKING_PAYMENT_FAILED',
        'BOOKING_CANCELED', 'BOOKING_CANCELED_BUSINESS', 'BOOKING_REFUNDED',
        'LISTING_REJECTED', 'LISTING_APPROVED',
        'NEW_MESSAGE'
    ));

WITH template AS (
    INSERT INTO skp_email_template (id, inserted_at, updated_at, status, event)
    SELECT nextval('skp_email_template_seq'), now(), now(), 'ACTIVE', event
    FROM (VALUES ('LISTING_REJECTED'), ('LISTING_APPROVED')) AS events (event)
    RETURNING id, event
)
INSERT INTO skp_email_translation (id, inserted_at, updated_at, status, locale, subject, body, email_template_fk)
SELECT nextval('skp_email_translation_seq'), now(), now(), 'ACTIVE', translation.locale, translation.subject, translation.body, template.id
FROM template
JOIN (VALUES
    ('LISTING_REJECTED', 'en', 'Your listing needs changes',
     '<p>We reviewed your listing and could not approve it, for this reason:</p>
<p style="white-space: pre-line" th:text="${reason}"></p>
<p>Change what is needed, then submit it for review again.</p>
<a th:href="${listingLink}">Edit your listing</a>'),
    ('LISTING_REJECTED', 'el', 'Η καταχώρισή σας χρειάζεται αλλαγές',
     '<p>Ελέγξαμε την καταχώρισή σας και δεν μπορέσαμε να την εγκρίνουμε, για τον εξής λόγο:</p>
<p style="white-space: pre-line" th:text="${reason}"></p>
<p>Κάντε τις αλλαγές που χρειάζονται και υποβάλετέ την ξανά για έλεγχο.</p>
<a th:href="${listingLink}">Επεξεργασία της καταχώρισης</a>'),
    ('LISTING_APPROVED', 'en', 'Your listing is approved',
     '<p>We reviewed your listing and approved it. Customers can now see it on Skippit.</p>
<a th:href="${listingLink}">View your listing</a>'),
    ('LISTING_APPROVED', 'el', 'Η καταχώρισή σας εγκρίθηκε',
     '<p>Ελέγξαμε την καταχώρισή σας και την εγκρίναμε. Οι πελάτες μπορούν πλέον να τη δουν στο Skippit.</p>
<a th:href="${listingLink}">Προβολή της καταχώρισης</a>')
) AS translation (event, locale, subject, body) ON translation.event = template.event;
