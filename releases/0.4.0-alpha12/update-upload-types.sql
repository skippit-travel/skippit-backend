UPDATE skp_file
SET upload_type = 'GALLERY'
WHERE upload_type = 'ACCOUNT';

UPDATE skp_file
SET upload_type = 'QUALIFICATION'
WHERE upload_type = 'LICENCE';