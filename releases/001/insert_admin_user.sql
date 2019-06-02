INSERT INTO public.skpr_user_details (id, active, status, first_name, last_name)
VALUES (1, true, 'ACTIVE', 'Thanos', 'Tourikas');

INSERT INTO public.skpr_user (id, active, status, user_details_fk, email, password_last_changed, password)
VALUES (1, true, 'ACTIVE', 1, 'thanos.tourik@gmail.com', '2019-05-19 00:00:00.000000', '{bcrypt}$2a$10$4ROd8mSUArRUilHNPPQcVOLxAbIwddEfRCN8UPS/fCUL/CNsKPDE2');

INSERT INTO public.skpr_user_role_assoc (id, active, status, user_fk, role_fk)
VALUES (1, true, 'ACTIVE', 1, 1);

alter sequence public.skpr_user_details_id_seq restart with 2;
alter sequence public.skpr_user_id_seq restart with 2;
alter sequence public.skpr_user_role_assoc_id_seq restart with 2;