ALTER TABLE skp_user ADD COLUMN locale varchar(2) CHECK (locale IN ('en', 'el'));
ALTER TABLE skp_newsletter ADD COLUMN locale varchar(2) CHECK (locale IN ('en', 'el'));

INSERT INTO skp_email_translation (id, inserted_at, updated_at, status, locale, subject, body, email_template_fk)
SELECT nextval('skp_email_translation_seq'), now(), now(), 'ACTIVE', 'el', translation.subject, translation.body, template.id
FROM skp_email_template template
JOIN (VALUES
    ('REGISTER', 'Επιβεβαιώστε το email σας',
     '<p th:text="|Γεια σας ${name},|"></p>
<p>Ο λογαριασμός σας στο Skippit δημιουργήθηκε.</p>
<p>Πατήστε τον παρακάτω σύνδεσμο για να επιβεβαιώσετε το email σας και να ολοκληρώσετε την εγγραφή σας.</p>
<a th:href="${confirmationLink}">Επιβεβαίωση email</a>
<p>Η ομάδα του Skippit</p>'),
    ('PASSWORD_FORGOT', 'Επαναφορά κωδικού πρόσβασης',
     '<p th:text="|Γεια σας ${firstName},|"></p>
<p>Πατήστε τον παρακάτω σύνδεσμο για να ορίσετε νέο κωδικό πρόσβασης:</p>
<a th:href="${changePasswordLink}">Αλλαγή κωδικού πρόσβασης</a>
<p>Αν δεν ζητήσατε εσείς αλλαγή κωδικού, αγνοήστε αυτό το email.</p>'),
    ('PASSWORD_CHANGE', 'Ο κωδικός πρόσβασής σας άλλαξε',
     '<p th:text="|Γεια σας ${firstName},|"></p>
<p>Ο κωδικός πρόσβασής σας άλλαξε με επιτυχία.</p>'),
    ('NEWSLETTER_CONFIRM', 'Επιβεβαιώστε την εγγραφή σας στο newsletter του Skippit',
     '<p>Πατήστε τον παρακάτω σύνδεσμο για να επιβεβαιώσετε ότι θέλετε να λαμβάνετε το newsletter του Skippit.</p>
<a th:href="${confirmationLink}">Επιβεβαίωση εγγραφής</a>
<p>Αν δεν ζητήσατε εσείς την εγγραφή, αγνοήστε αυτό το email.</p>'),
    ('NEWSLETTER_SUBSCRIBE', 'Εγγραφήκατε στο newsletter του Skippit',
     '<p>Σας ευχαριστούμε για την εγγραφή σας στο newsletter του Skippit.</p>
<a th:href="${unsubscribeLink}">Απεγγραφή</a>'),
    ('NEWSLETTER_UNSUBSCRIBE', 'Απεγγραφήκατε από το newsletter του Skippit',
     '<p>Η απεγγραφή σας ολοκληρώθηκε. Δεν θα λαμβάνετε πλέον το newsletter του Skippit.</p>'),
    ('BOOKING_REQUEST_USER', 'Στείλατε αίτημα κράτησης',
     '<p>Λάβαμε το αίτημα κράτησής σας. Θα σας ειδοποιήσουμε με email μόλις έχουμε απάντηση.</p>'),
    ('BOOKING_REQUEST_BUSINESS', 'Νέο αίτημα κράτησης',
     '<p>Έχετε ένα νέο αίτημα κράτησης. Συνδεθείτε στο Skippit για να απαντήσετε.</p>'),
    ('BOOKING_REQUEST_APPROVE', 'Το αίτημα κράτησής σας εγκρίθηκε',
     '<p>Καλά νέα! Το αίτημα κράτησής σας εγκρίθηκε.</p>'),
    ('BOOKING_REQUEST_REJECT', 'Το αίτημα κράτησής σας απορρίφθηκε',
     '<p>Δυστυχώς, το αίτημα κράτησής σας δεν έγινε δεκτό.</p>'),
    ('BOOKING_REQUEST_EXPIRED', 'Το αίτημα κράτησης έληξε',
     '<p th:text="|Το αίτημα κράτησης για το διάστημα ${fromDate} – ${toDate} δεν απαντήθηκε μέσα σε 24 ώρες και έληξε. Οι ημερομηνίες είναι ξανά διαθέσιμες και, αν είχε δεσμευτεί ποσό στην κάρτα, η δέσμευση ακυρώθηκε.|"></p>'),
    ('INSTANT_BOOKING_USER', 'Η κράτησή σας επιβεβαιώθηκε',
     '<p th:text="|Η κράτησή σας για το διάστημα ${fromDate} – ${toDate} επιβεβαιώθηκε.|"></p>'),
    ('INSTANT_BOOKING_BUSINESS', 'Έχετε νέα κράτηση',
     '<p th:text="|Ένας πελάτης έκανε κράτηση για το διάστημα ${fromDate} – ${toDate}. Δέχεστε άμεσες κρατήσεις, οπότε η κράτηση είναι επιβεβαιωμένη και δεν χρειάζεται έγκριση.|"></p>'),
    ('INSTANT_BOOKING_EXPIRED', 'Η κράτησή σας δεν πληρώθηκε εγκαίρως',
     '<p th:text="|Η κράτησή σας για το διάστημα ${fromDate} – ${toDate} δεν πληρώθηκε μέσα σε 30 λεπτά και έληξε. Οι ημερομηνίες είναι ξανά διαθέσιμες και δεν χρεωθήκατε.|"></p>'),
    ('BOOKING_CANCELED', 'Η κράτησή σας ακυρώθηκε',
     '<p>Η κράτηση για το ταξίδι σας ακυρώθηκε.</p>'),
    ('BOOKING_CANCELED_BUSINESS', 'Μια κράτηση ακυρώθηκε',
     '<p th:text="|Η κράτηση για το διάστημα ${fromDate} – ${toDate} ακυρώθηκε. Οι ημερομηνίες είναι ξανά διαθέσιμες.|"></p>'),
    ('BOOKING_REFUNDED', 'Η επιστροφή των χρημάτων σας ξεκίνησε',
     '<p th:text="|Σας επιστρέψαμε ${#numbers.formatDecimal(amount, 1, ''POINT'', 2, ''COMMA'')} € για την κράτησή σας για το διάστημα ${fromDate} – ${toDate}. Μπορεί να χρειαστούν λίγες ημέρες για να εμφανιστούν στην κάρτα σας.|"></p>'),
    ('NEW_MESSAGE', 'Έχετε νέο μήνυμα στο Skippit',
     '<p th:text="${senderName != null} ? |${senderName} σας έστειλε μήνυμα στο Skippit.| : ''Σας έστειλαν μήνυμα στο Skippit.''"></p>
<a th:href="${conversationLink}">Διαβάστε το και απαντήστε</a>')
) AS translation (event, subject, body) USING (event)
WHERE template.status = 'ACTIVE'
  AND NOT EXISTS (
      SELECT FROM skp_email_translation existing
      WHERE existing.email_template_fk = template.id AND existing.locale = 'el'
  );
