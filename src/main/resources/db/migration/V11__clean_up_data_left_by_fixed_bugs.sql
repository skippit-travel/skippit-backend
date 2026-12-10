UPDATE skp_company_details SET logo_fk = NULL
WHERE logo_fk IN (SELECT id FROM skp_file WHERE upload_type IS DISTINCT FROM 'COMPANY_LOGO');

UPDATE skp_availability_date SET discount = NULL WHERE discount < 0 OR discount > 100;

UPDATE skp_booking SET braintree_id = NULL
WHERE braintree_id IS NOT NULL AND payment_status IS DISTINCT FROM 'PAYMENT_CONFIRMED';
