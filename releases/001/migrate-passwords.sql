UPDATE skpr_user
SET password = CONCAT('{bcrypt}', password);