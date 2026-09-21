-- Reference data exported from staging on 2026-09-21.
-- skp_payout_option is not included: every row is a user's bank account
-- (user_fk is set), so it is not vocabulary and cannot load into an empty database.
-- skp_role
INSERT INTO public.skp_role (id, inserted_at, status, updated_at, code, description) VALUES (1, '2021-08-01 01:29:21.207', 'ACTIVE', '2021-08-01 01:29:21.207', 'role.admin', 'Admin');
INSERT INTO public.skp_role (id, inserted_at, status, updated_at, code, description) VALUES (2, '2021-08-01 01:29:21.207', 'ACTIVE', '2021-08-01 01:29:21.207', 'role.business', 'Business');
INSERT INTO public.skp_role (id, inserted_at, status, updated_at, code, description) VALUES (3, '2021-08-01 01:29:21.207', 'ACTIVE', '2021-08-01 01:29:21.207', 'role.user', 'User');

-- skp_role_permission_assoc
INSERT INTO public.skp_role_permission_assoc (role_fk, permission) VALUES (1, 'ADMIN_AUTHORITY');
INSERT INTO public.skp_role_permission_assoc (role_fk, permission) VALUES (2, 'BUSINESS_AUTHORITY');
INSERT INTO public.skp_role_permission_assoc (role_fk, permission) VALUES (3, 'USER_AUTHORITY');

-- skp_language
INSERT INTO public.skp_language (id, inserted_at, status, updated_at, code, description, iso) VALUES (1, '2021-08-01 01:29:21.889', 'ACTIVE', '2021-08-01 01:29:21.889', 'lang.english', 'English', 'EN');
INSERT INTO public.skp_language (id, inserted_at, status, updated_at, code, description, iso) VALUES (2, '2021-08-01 01:29:21.889', 'ACTIVE', '2021-08-01 01:29:21.889', 'lang.greek', 'Greek', 'GR');
INSERT INTO public.skp_language (id, inserted_at, status, updated_at, code, description, iso) VALUES (3, '2023-06-08 18:47:08.078', 'DISABLED', '2023-06-08 19:07:17.58', 'lang.albanian', 'Albanian', 'AN');
INSERT INTO public.skp_language (id, inserted_at, status, updated_at, code, description, iso) VALUES (53, '2024-04-04 19:20:28.922', 'ACTIVE', '2024-04-04 19:20:28.922', 'lang.spanish', 'Spanish', 'ES');
INSERT INTO public.skp_language (id, inserted_at, status, updated_at, code, description, iso) VALUES (54, '2024-04-04 19:20:28.953', 'ACTIVE', '2024-04-04 19:20:28.953', 'lang.french', 'French', 'FR');
INSERT INTO public.skp_language (id, inserted_at, status, updated_at, code, description, iso) VALUES (55, '2024-04-04 19:20:28.953', 'ACTIVE', '2024-04-04 19:20:28.953', 'lang.german', 'German', 'DE');
INSERT INTO public.skp_language (id, inserted_at, status, updated_at, code, description, iso) VALUES (56, '2024-04-04 19:21:35.835', 'ACTIVE', '2024-04-04 19:21:35.835', 'lang.turkish', 'Turkish', 'TR');
INSERT INTO public.skp_language (id, inserted_at, status, updated_at, code, description, iso) VALUES (57, '2024-04-04 19:21:35.836', 'ACTIVE', '2024-04-04 19:21:35.836', 'lang.italian', 'Italian', 'IT');
INSERT INTO public.skp_language (id, inserted_at, status, updated_at, code, description, iso) VALUES (58, '2024-04-04 19:21:35.839', 'ACTIVE', '2024-04-04 19:21:35.839', 'lang.russian', 'Russian', 'RU');

-- skp_qualification
INSERT INTO public.skp_qualification (id, inserted_at, status, updated_at, country, title, type) VALUES (1, '2021-08-04 00:28:29.733856', 'ACTIVE', '2021-08-04 00:28:29.733856', 'INT', 'International Certificate of Competence (ΙCC)', 'LICENCE');
INSERT INTO public.skp_qualification (id, inserted_at, status, updated_at, country, title, type) VALUES (2, '2021-08-04 00:28:29.733856', 'ACTIVE', '2021-08-04 00:28:29.733856', 'UK', 'RYA/MCA Yachtmaster™ Ocean certificate of competence', 'LICENCE');
INSERT INTO public.skp_qualification (id, inserted_at, status, updated_at, country, title, type) VALUES (3, '2021-08-04 00:28:29.733856', 'ACTIVE', '2021-08-04 00:28:29.733856', 'UK', 'RYA/MCA Yachtmaster™ Offshore certificate of competence', 'LICENCE');
INSERT INTO public.skp_qualification (id, inserted_at, status, updated_at, country, title, type) VALUES (4, '2021-08-04 00:28:29.733856', 'ACTIVE', '2021-08-04 00:28:29.733856', 'UK', 'RYA/MCA Yachtmaster™ Coastal', 'LICENCE');
INSERT INTO public.skp_qualification (id, inserted_at, status, updated_at, country, title, type) VALUES (5, '2021-08-04 00:28:29.733856', 'ACTIVE', '2021-08-04 00:28:29.733856', 'UK', 'RYA/MCA Day Skipper Practical certificate', 'LICENCE');
INSERT INTO public.skp_qualification (id, inserted_at, status, updated_at, country, title, type) VALUES (6, '2021-08-04 00:28:29.733856', 'ACTIVE', '2021-08-04 00:28:29.733856', 'GR', 'GR Offshore Sailing Certification/Certificate', 'LICENCE');
INSERT INTO public.skp_qualification (id, inserted_at, status, updated_at, country, title, type) VALUES (7, '2021-08-04 00:28:29.733856', 'ACTIVE', '2021-08-04 00:28:29.733856', 'UK', 'RYA/MCA Advanced Powerboat certificate of competence', 'LICENCE');
INSERT INTO public.skp_qualification (id, inserted_at, status, updated_at, country, title, type) VALUES (8, '2021-08-04 00:28:29.733856', 'ACTIVE', '2021-08-04 00:28:29.733856', 'UK', 'RYA/MCA Powerboat Level 2 certificate', 'LICENCE');
INSERT INTO public.skp_qualification (id, inserted_at, status, updated_at, country, title, type) VALUES (9, '2021-08-04 00:28:29.733856', 'ACTIVE', '2021-08-04 00:28:29.733856', 'UK', 'RYA/MCA Commercial Endorsement', 'LICENCE');
INSERT INTO public.skp_qualification (id, inserted_at, status, updated_at, country, title, type) VALUES (10, '2021-08-04 00:28:29.733856', 'ACTIVE', '2021-08-04 00:28:29.733856', 'GR', 'GR motorboat Certificate/Certification', 'LICENCE');
INSERT INTO public.skp_qualification (id, inserted_at, status, updated_at, country, title, type) VALUES (11, '2021-08-04 00:28:29.733856', 'ACTIVE', '2021-08-04 00:28:29.733856', 'INT', 'International Certificate of Competence (ΙCC)', 'LICENCE');
INSERT INTO public.skp_qualification (id, inserted_at, status, updated_at, country, title, type) VALUES (12, '2021-08-04 00:28:29.733856', 'ACTIVE', '2021-08-04 00:28:29.733856', 'GR', 'Captain Class C΄', 'LICENCE');
INSERT INTO public.skp_qualification (id, inserted_at, status, updated_at, country, title, type) VALUES (13, '2021-08-04 00:28:29.733856', 'ACTIVE', '2021-08-04 00:28:29.733856', 'GR', 'Captain Class Β΄ Certified by Hellenic Republic', 'LICENCE');
INSERT INTO public.skp_qualification (id, inserted_at, status, updated_at, country, title, type) VALUES (14, '2021-08-04 00:28:29.733856', 'ACTIVE', '2021-08-04 00:28:29.733856', 'GR', 'Captain Class Α΄ Hellenic Republic Ministry Of  Maritime and Insular Policy Seafarers Training Directorate', 'LICENCE');
INSERT INTO public.skp_qualification (id, inserted_at, status, updated_at, country, title, type) VALUES (15, '2021-08-04 00:28:29.733856', 'ACTIVE', '2021-08-04 00:28:29.733856', 'UK', 'RYA/MCA Commercial Endorsement', 'GENERIC');
INSERT INTO public.skp_qualification (id, inserted_at, status, updated_at, country, title, type) VALUES (16, '2021-08-04 00:28:29.733856', 'ACTIVE', '2021-08-04 00:28:29.733856', 'UK', 'RYA/MCA Day Skipper shorebased certificate', 'GENERIC');
INSERT INTO public.skp_qualification (id, inserted_at, status, updated_at, country, title, type) VALUES (17, '2021-08-04 00:28:29.733856', 'ACTIVE', '2021-08-04 00:28:29.733856', 'UK', 'RYA/MCA Yachtmaster™ Ocean shorebased certificate', 'GENERIC');
INSERT INTO public.skp_qualification (id, inserted_at, status, updated_at, country, title, type) VALUES (18, '2021-08-04 00:28:29.733856', 'ACTIVE', '2021-08-04 00:28:29.733856', 'UK', 'RYA/MCA Marine Radio Short Range certificate', 'GENERIC');
INSERT INTO public.skp_qualification (id, inserted_at, status, updated_at, country, title, type) VALUES (19, '2021-08-04 00:28:29.733856', 'ACTIVE', '2021-08-04 00:28:29.733856', 'UK', 'RYA/MCA Basic Sea Survival certificate', 'GENERIC');
INSERT INTO public.skp_qualification (id, inserted_at, status, updated_at, country, title, type) VALUES (20, '2021-08-04 00:28:29.733856', 'ACTIVE', '2021-08-04 00:28:29.733856', 'UK', 'RYA/MCA First Aid certificate', 'GENERIC');
INSERT INTO public.skp_qualification (id, inserted_at, status, updated_at, country, title, type) VALUES (21, '2021-08-04 00:28:29.733856', 'ACTIVE', '2021-08-04 00:28:29.733856', 'UK', 'RYA/MCA Diesel Engine certificate', 'GENERIC');
INSERT INTO public.skp_qualification (id, inserted_at, status, updated_at, country, title, type) VALUES (22, '2021-08-04 00:28:29.733856', 'ACTIVE', '2021-08-04 00:28:29.733856', 'INT', 'STCW  Basic Safety Training ', 'GENERIC');

-- skp_tag
INSERT INTO public.skp_tag (id, inserted_at, status, updated_at, title) VALUES (1, NULL, 'ACTIVE', '2023-07-05 19:05:06.696', 'Party');
INSERT INTO public.skp_tag (id, inserted_at, status, updated_at, title) VALUES (2, NULL, 'ACTIVE', '2023-07-05 19:05:06.713', 'Relax');
INSERT INTO public.skp_tag (id, inserted_at, status, updated_at, title) VALUES (3, NULL, 'ACTIVE', '2023-07-05 19:05:06.713', 'Adventure');
INSERT INTO public.skp_tag (id, inserted_at, status, updated_at, title) VALUES (4, NULL, 'ACTIVE', '2023-07-05 19:05:06.713', 'Night Sailing');

-- skp_area_group
INSERT INTO public.skp_area_group (id, inserted_at, status, updated_at, code) VALUES (2, '2021-08-02 01:29:22', 'ACTIVE', '2021-08-02 01:29:22', 'area.group.dodecanese');
INSERT INTO public.skp_area_group (id, inserted_at, status, updated_at, code) VALUES (3, '2021-08-03 01:29:22', 'ACTIVE', '2021-08-03 01:29:22', 'area.group.ionian');
INSERT INTO public.skp_area_group (id, inserted_at, status, updated_at, code) VALUES (4, '2021-08-04 01:29:22', 'ACTIVE', '2021-08-04 01:29:22', 'area.group.northern-greece');
INSERT INTO public.skp_area_group (id, inserted_at, status, updated_at, code) VALUES (5, '2021-08-05 01:29:22', 'ACTIVE', '2021-08-05 01:29:22', 'area.group.saronic');
INSERT INTO public.skp_area_group (id, inserted_at, status, updated_at, code) VALUES (6, '2021-08-06 01:29:22', 'ACTIVE', '2021-08-06 01:29:22', 'area.group.cyclades');
INSERT INTO public.skp_area_group (id, inserted_at, status, updated_at, code) VALUES (7, '2021-08-07 01:29:22', 'ACTIVE', '2021-08-07 01:29:22', 'area.group.sporades');
INSERT INTO public.skp_area_group (id, inserted_at, status, updated_at, code) VALUES (8, '2021-08-07 01:29:22', 'ACTIVE', '2021-08-07 01:29:22', 'area.group.crete');
INSERT INTO public.skp_area_group (id, inserted_at, status, updated_at, code) VALUES (9, '2021-08-07 01:29:22', 'ACTIVE', '2021-08-07 01:29:22', 'area.group.peloponnese');
INSERT INTO public.skp_area_group (id, inserted_at, status, updated_at, code) VALUES (1, '2021-08-01 01:29:22', 'DISABLED', '2024-02-27 17:38:07.583', 'area.group.main-land');

-- skp_area
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (1, '2021-08-01 01:29:22', 'ACTIVE', '2021-08-01 01:29:22', 'area.athens', 1, NULL, true, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (2, '2021-08-02 01:29:22', 'ACTIVE', '2021-08-02 01:29:22', 'area.volos', 1, NULL, true, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (3, '2021-08-03 01:29:22', 'ACTIVE', '2021-08-03 01:29:22', 'area.lavrio', 1, NULL, true, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (7, '2021-08-07 01:29:22', 'ACTIVE', '2021-08-07 01:29:22', 'area.kalimnos', 2, NULL, true, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (9, '2021-08-09 01:29:22', 'ACTIVE', '2021-08-09 01:29:22', 'area.kasos', 2, NULL, true, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (76, '2021-10-15 01:29:22', 'ACTIVE', '2021-10-15 01:29:22', 'area.santorini', 6, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (77, '2021-10-16 01:29:22', 'ACTIVE', '2021-10-16 01:29:22', 'area.serifos', 6, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (4, '2021-08-04 01:29:22', 'ACTIVE', '2021-08-04 01:29:22', 'area.rodos', 2, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (5, '2021-08-05 01:29:22', 'ACTIVE', '2021-08-05 01:29:22', 'area.karpathos', 2, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (6, '2021-08-06 01:29:22', 'ACTIVE', '2021-08-06 01:29:22', 'area.kos', 2, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (8, '2021-08-08 01:29:22', 'ACTIVE', '2021-08-08 01:29:22', 'area.astipalaia', 2, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (10, '2021-08-10 01:29:22', 'ACTIVE', '2021-08-10 01:29:22', 'area.tilos', 2, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (11, '2021-08-11 01:29:22', 'ACTIVE', '2021-08-11 01:29:22', 'area.symi', 2, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (12, '2021-08-12 01:29:22', 'ACTIVE', '2021-08-12 01:29:22', 'area.leros', 2, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (13, '2021-08-13 01:29:22', 'ACTIVE', '2021-08-13 01:29:22', 'area.nisyros', 2, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (14, '2021-08-14 01:29:22', 'ACTIVE', '2021-08-14 01:29:22', 'area.patmos', 2, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (15, '2021-08-15 01:29:22', 'ACTIVE', '2021-08-15 01:29:22', 'area.chalki', 2, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (16, '2021-08-16 01:29:22', 'ACTIVE', '2021-08-16 01:29:22', 'area.saria', 2, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (17, '2021-08-17 01:29:22', 'ACTIVE', '2021-08-17 01:29:22', 'area.lipsi', 2, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (19, '2021-08-19 01:29:22', 'ACTIVE', '2021-08-19 01:29:22', 'area.agathonisi', 2, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (20, '2021-08-20 01:29:22', 'ACTIVE', '2021-08-20 01:29:22', 'area.levitha', 2, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (21, '2021-08-21 01:29:22', 'ACTIVE', '2021-08-21 01:29:22', 'area.kastelorizo', 2, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (22, '2021-08-22 01:29:22', 'ACTIVE', '2021-08-22 01:29:22', 'area.syrna', 2, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (23, '2021-08-23 01:29:22', 'ACTIVE', '2021-08-23 01:29:22', 'area.alimia', 2, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (24, '2021-08-24 01:29:22', 'ACTIVE', '2021-08-24 01:29:22', 'area.arkoi', 2, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (25, '2021-08-25 01:29:22', 'ACTIVE', '2021-08-25 01:29:22', 'area.nimos', 2, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (26, '2021-08-26 01:29:22', 'ACTIVE', '2021-08-26 01:29:22', 'area.telendos', 2, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (27, '2021-08-27 01:29:22', 'ACTIVE', '2021-08-27 01:29:22', 'area.kinaros', 2, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (28, '2021-08-28 01:29:22', 'ACTIVE', '2021-08-28 01:29:22', 'area.guali', 2, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (29, '2021-08-29 01:29:22', 'ACTIVE', '2021-08-29 01:29:22', 'area.farmakonisi', 2, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (30, '2021-08-30 01:29:22', 'ACTIVE', '2021-08-30 01:29:22', 'area.kefalonia', 3, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (31, '2021-08-31 01:29:22', 'ACTIVE', '2021-08-31 01:29:22', 'area.corfu', 3, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (32, '2021-09-01 01:29:22', 'ACTIVE', '2021-09-01 01:29:22', 'area.zakynthos', 3, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (33, '2021-09-02 01:29:22', 'ACTIVE', '2021-09-02 01:29:22', 'area.leukada', 3, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (34, '2021-09-03 01:29:22', 'ACTIVE', '2021-09-03 01:29:22', 'area.kythira', 3, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (35, '2021-09-04 01:29:22', 'ACTIVE', '2021-09-04 01:29:22', 'area.ithaca', 3, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (36, '2021-09-05 01:29:22', 'ACTIVE', '2021-09-05 01:29:22', 'area.paxos', 3, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (37, '2021-09-06 01:29:22', 'ACTIVE', '2021-09-06 01:29:22', 'area.kalamos', 3, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (38, '2021-09-07 01:29:22', 'ACTIVE', '2021-09-07 01:29:22', 'area.maganisi', 3, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (39, '2021-09-08 01:29:22', 'ACTIVE', '2021-09-08 01:29:22', 'area.antikythira', 3, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (40, '2021-09-09 01:29:22', 'ACTIVE', '2021-09-09 01:29:22', 'area.othonoi', 3, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (41, '2021-09-10 01:29:22', 'ACTIVE', '2021-09-10 01:29:22', 'area.kastos', 3, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (42, '2021-09-11 01:29:22', 'ACTIVE', '2021-09-11 01:29:22', 'area.erikousa', 3, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (43, '2021-09-12 01:29:22', 'ACTIVE', '2021-09-12 01:29:22', 'area.antipaxos', 3, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (44, '2021-09-13 01:29:22', 'ACTIVE', '2021-09-13 01:29:22', 'area.skorpios', 3, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (45, '2021-09-14 01:29:22', 'ACTIVE', '2021-09-14 01:29:22', 'area.lesvos', 4, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (46, '2021-09-15 01:29:22', 'ACTIVE', '2021-09-15 01:29:22', 'area.chios', 4, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (47, '2021-09-16 01:29:22', 'ACTIVE', '2021-09-16 01:29:22', 'area.samos', 4, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (48, '2021-09-17 01:29:22', 'ACTIVE', '2021-09-17 01:29:22', 'area.lemnos', 4, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (49, '2021-09-18 01:29:22', 'ACTIVE', '2021-09-18 01:29:22', 'area.thasos', 4, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (50, '2021-09-19 01:29:22', 'ACTIVE', '2021-09-19 01:29:22', 'area.imbros', 4, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (51, '2021-09-20 01:29:22', 'ACTIVE', '2021-09-20 01:29:22', 'area.ikaria', 4, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (52, '2021-09-21 01:29:22', 'ACTIVE', '2021-09-21 01:29:22', 'area.samothraki', 4, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (53, '2021-09-22 01:29:22', 'ACTIVE', '2021-09-22 01:29:22', 'area.agios-efstratios', 4, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (54, '2021-09-23 01:29:22', 'ACTIVE', '2021-09-23 01:29:22', 'area.psara', 4, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (55, '2021-09-24 01:29:22', 'ACTIVE', '2021-09-24 01:29:22', 'area.tenedos', 4, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (56, '2021-09-25 01:29:22', 'ACTIVE', '2021-09-25 01:29:22', 'area.fourni', 4, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (57, '2021-09-26 01:29:22', 'ACTIVE', '2021-09-26 01:29:22', 'area.oinousses', 4, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (58, '2021-09-27 01:29:22', 'ACTIVE', '2021-09-27 01:29:22', 'area.salamina', 5, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (59, '2021-09-28 01:29:22', 'ACTIVE', '2021-09-28 01:29:22', 'area.aegina', 5, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (60, '2021-09-29 01:29:22', 'ACTIVE', '2021-09-29 01:29:22', 'area.hydra', 5, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (61, '2021-09-30 01:29:22', 'ACTIVE', '2021-09-30 01:29:22', 'area.poros', 5, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (62, '2021-10-01 01:29:22', 'ACTIVE', '2021-10-01 01:29:22', 'area.spetses', 5, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (63, '2021-10-02 01:29:22', 'ACTIVE', '2021-10-02 01:29:22', 'area.dokos', 5, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (64, '2021-10-03 01:29:22', 'ACTIVE', '2021-10-03 01:29:22', 'area.agkistri', 5, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (65, '2021-10-04 01:29:22', 'ACTIVE', '2021-10-04 01:29:22', 'area.naxos', 6, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (66, '2021-10-05 01:29:22', 'ACTIVE', '2021-10-05 01:29:22', 'area.andros', 6, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (67, '2021-10-06 01:29:22', 'ACTIVE', '2021-10-06 01:29:22', 'area.paros', 6, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (68, '2021-10-07 01:29:22', 'ACTIVE', '2021-10-07 01:29:22', 'area.tinos', 6, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (69, '2021-10-08 01:29:22', 'ACTIVE', '2021-10-08 01:29:22', 'area.milos', 6, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (70, '2021-10-09 01:29:22', 'ACTIVE', '2021-10-09 01:29:22', 'area.kea', 6, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (71, '2021-10-10 01:29:22', 'ACTIVE', '2021-10-10 01:29:22', 'area.amorgos', 6, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (72, '2021-10-11 01:29:22', 'ACTIVE', '2021-10-11 01:29:22', 'area.ios', 6, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (73, '2021-10-12 01:29:22', 'ACTIVE', '2021-10-12 01:29:22', 'area.kythnos', 6, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (74, '2021-10-13 01:29:22', 'ACTIVE', '2021-10-13 01:29:22', 'area.mykonos', 6, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (75, '2021-10-14 01:29:22', 'ACTIVE', '2021-10-14 01:29:22', 'area.syros', 6, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (78, '2021-10-17 01:29:22', 'ACTIVE', '2021-10-17 01:29:22', 'area.sifnos', 6, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (79, '2021-10-18 01:29:22', 'ACTIVE', '2021-10-18 01:29:22', 'area.sikinos', 6, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (80, '2021-10-19 01:29:22', 'ACTIVE', '2021-10-19 01:29:22', 'area.anafi', 6, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (81, '2021-10-20 01:29:22', 'ACTIVE', '2021-10-20 01:29:22', 'area.kimolos', 6, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (82, '2021-10-21 01:29:22', 'ACTIVE', '2021-10-21 01:29:22', 'area.antiparos', 6, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (83, '2021-10-22 01:29:22', 'ACTIVE', '2021-10-22 01:29:22', 'area.folegandros', 6, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (84, '2021-10-23 01:29:22', 'ACTIVE', '2021-10-23 01:29:22', 'area.makronisos', 6, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (85, '2021-10-24 01:29:22', 'ACTIVE', '2021-10-24 01:29:22', 'area.polyaigos', 6, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (86, '2021-10-25 01:29:22', 'ACTIVE', '2021-10-25 01:29:22', 'area.irakleia', 6, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (87, '2021-10-26 01:29:22', 'ACTIVE', '2021-10-26 01:29:22', 'area.gyaros', 6, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (88, '2021-10-27 01:29:22', 'ACTIVE', '2021-10-27 01:29:22', 'area.keros', 6, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (89, '2021-10-28 01:29:22', 'ACTIVE', '2021-10-28 01:29:22', 'area.rineia', 6, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (90, '2021-10-29 01:29:22', 'ACTIVE', '2021-10-29 01:29:22', 'area.donousa', 6, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (91, '2021-10-30 01:29:22', 'ACTIVE', '2021-10-30 01:29:22', 'area.therasia', 6, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (92, '2021-10-31 01:29:22', 'ACTIVE', '2021-10-31 01:29:22', 'area.schoinousa', 6, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (93, '2021-11-01 01:29:22', 'ACTIVE', '2021-11-01 01:29:22', 'area.antimilos', 6, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (94, '2021-11-02 01:29:22', 'ACTIVE', '2021-11-02 01:29:22', 'area.despotiko', 6, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (95, '2021-11-03 01:29:22', 'ACTIVE', '2021-11-03 01:29:22', 'area.ano-koufonisi', 6, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (96, '2021-11-04 01:29:22', 'ACTIVE', '2021-11-04 01:29:22', 'area.kato-koufonisi', 6, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (97, '2021-11-05 01:29:22', 'ACTIVE', '2021-11-05 01:29:22', 'area.delos', 6, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (98, '2021-11-06 01:29:22', 'ACTIVE', '2021-11-06 01:29:22', 'area.skyros', 7, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (99, '2021-11-07 01:29:22', 'ACTIVE', '2021-11-07 01:29:22', 'area.skopelos', 7, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (100, '2021-11-08 01:29:22', 'ACTIVE', '2021-11-08 01:29:22', 'area.alonissos', 7, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (101, '2021-11-09 01:29:22', 'ACTIVE', '2021-11-09 01:29:22', 'area.skiathos', 7, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (102, '2021-11-10 01:29:22', 'ACTIVE', '2021-11-10 01:29:22', 'area.kyra-panagia', 7, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (103, '2021-11-11 01:29:22', 'ACTIVE', '2021-11-11 01:29:22', 'area.peristera', 7, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (104, '2021-11-12 01:29:22', 'ACTIVE', '2021-11-12 01:29:22', 'area.gioura', 7, NULL, false, NULL);
INSERT INTO public.skp_area (id, inserted_at, status, updated_at, code, area_group_fk, keywords, is_port, order_no) VALUES (18, '2021-08-18 01:29:22', 'ACTIVE', '2022-03-07 16:38:21.655', 'area.pserimos', 2, NULL, false, NULL);

-- skp_email_template
INSERT INTO public.skp_email_template (id, inserted_at, status, updated_at, event, test_email, test_locale, test_params) VALUES (2, NULL, 'ACTIVE', '2021-08-01 01:29:22.426', 'PASSWORD_FORGOT', NULL, NULL, NULL);
INSERT INTO public.skp_email_template (id, inserted_at, status, updated_at, event, test_email, test_locale, test_params) VALUES (3, NULL, 'ACTIVE', '2021-08-01 01:29:22.426', 'PASSWORD_CHANGE', NULL, NULL, NULL);
INSERT INTO public.skp_email_template (id, inserted_at, status, updated_at, event, test_email, test_locale, test_params) VALUES (1, NULL, 'ACTIVE', '2021-10-25 20:00:12.584', 'REGISTER', 'Stefanos.papagiannopoulos@gmail.com', 'en', '[{"key":"name","value":"Stefanos"},{"key":"confirmationLink","value":"http://skippit.travel/"}]');
INSERT INTO public.skp_email_template (id, inserted_at, status, updated_at, event, test_email, test_locale, test_params) VALUES (4, '2022-02-18 22:05:30.832', 'ACTIVE', '2022-02-18 22:05:30.832', 'NEWSLETTER_SUBSCRIBE', NULL, NULL, NULL);
INSERT INTO public.skp_email_template (id, inserted_at, status, updated_at, event, test_email, test_locale, test_params) VALUES (5, '2022-02-18 22:05:51.286', 'ACTIVE', '2022-02-18 22:05:51.286', 'NEWSLETTER_UNSUBSCRIBE', NULL, NULL, NULL);
INSERT INTO public.skp_email_template (id, inserted_at, status, updated_at, event, test_email, test_locale, test_params) VALUES (6, '2024-04-28 22:41:51.119', 'ACTIVE', '2024-04-28 22:41:51.119', 'BOOKING_REQUEST_USER', NULL, NULL, NULL);
INSERT INTO public.skp_email_template (id, inserted_at, status, updated_at, event, test_email, test_locale, test_params) VALUES (7, '2024-04-28 22:42:15.605', 'ACTIVE', '2024-04-28 22:42:15.605', 'BOOKING_REQUEST_BUSINESS', NULL, NULL, NULL);
INSERT INTO public.skp_email_template (id, inserted_at, status, updated_at, event, test_email, test_locale, test_params) VALUES (8, '2024-04-28 22:42:48.246', 'ACTIVE', '2024-04-28 22:42:48.246', 'BOOKING_REQUEST_APPROVE', NULL, NULL, NULL);
INSERT INTO public.skp_email_template (id, inserted_at, status, updated_at, event, test_email, test_locale, test_params) VALUES (9, '2024-04-28 22:43:43.491', 'ACTIVE', '2024-04-28 22:43:43.491', 'BOOKING_REQUEST_REJECT', NULL, NULL, NULL);
INSERT INTO public.skp_email_template (id, inserted_at, status, updated_at, event, test_email, test_locale, test_params) VALUES (56, '2024-06-15 01:19:45.175', 'ACTIVE', '2024-06-15 01:19:45.175', 'BOOKING_CANCELED', NULL, NULL, NULL);

-- skp_email_translation
INSERT INTO public.skp_email_translation (id, inserted_at, status, updated_at, body, locale, subject, email_template_fk) VALUES (2, NULL, 'ACTIVE', NULL, '<span th:text="|Dear ${firstName},|"></span>
<p>follow the link below to change your password:</p>
<a th:href="${changePasswordLink}">Change password</a>
<p>If it wasn''t you, please ignore this email.</p>', 'en', 'Forgot Password', 2);
INSERT INTO public.skp_email_translation (id, inserted_at, status, updated_at, body, locale, subject, email_template_fk) VALUES (3, NULL, 'ACTIVE', NULL, '<span th:text="''Dear '' + ${firstName} + '',''"></span>
<p>Your password was successfully changed.</p>', 'en', 'Password changed', 3);
INSERT INTO public.skp_email_translation (id, inserted_at, status, updated_at, body, locale, subject, email_template_fk) VALUES (1, NULL, 'ACTIVE', NULL, '<span th:text="|Hi ${name},|"></span>
<p>You have successfully created a Skippit account.</p>
<p>Please click on the link below to verify your email address and complete your registration.</p>
<a th:href="${confirmationLink}">Verify</a>
<p>Team Skippit</p>', 'en', 'Verify email', 1);
INSERT INTO public.skp_email_translation (id, inserted_at, status, updated_at, body, locale, subject, email_template_fk) VALUES (4, NULL, NULL, NULL, '<span>Thanks bro!</span>
<br />
<a th:href="${unsubscribeLink}">Unsubscribe</a>', 'en', 'Skippit Newsletter Subscription', 4);
INSERT INTO public.skp_email_translation (id, inserted_at, status, updated_at, body, locale, subject, email_template_fk) VALUES (5, NULL, NULL, NULL, '<span>Why ma dude?</span>', 'en', 'Skippit unsubscribed from newsletter', 5);
INSERT INTO public.skp_email_translation (id, inserted_at, status, updated_at, body, locale, subject, email_template_fk) VALUES (6, '2024-04-28 22:41:51.153', NULL, '2024-04-28 22:41:51.153', 'Yo thanks for the request.', 'en', 'Booking request sent', 6);
INSERT INTO public.skp_email_translation (id, inserted_at, status, updated_at, body, locale, subject, email_template_fk) VALUES (7, '2024-04-28 22:42:15.607', NULL, '2024-04-28 22:42:15.607', 'Bro you got a request!', 'en', 'New Booking request', 7);
INSERT INTO public.skp_email_translation (id, inserted_at, status, updated_at, body, locale, subject, email_template_fk) VALUES (8, '2024-04-28 22:42:48.247', NULL, '2024-04-28 22:42:48.247', 'Hey your request has been approved!', 'en', 'Booking request approved', 8);
INSERT INTO public.skp_email_translation (id, inserted_at, status, updated_at, body, locale, subject, email_template_fk) VALUES (9, '2024-04-28 22:43:43.492', NULL, '2024-04-28 22:43:43.492', 'Sorry, you ate boot!', 'en', 'Booking request rejected', 9);
INSERT INTO public.skp_email_translation (id, inserted_at, status, updated_at, body, locale, subject, email_template_fk) VALUES (56, '2024-06-15 01:19:45.206', NULL, '2024-06-15 01:19:45.206', 'Your trip has been canceled', 'en', 'Booking canceled', 56);

-- Keep sequences ahead of the inserted ids.
SELECT setval('public.skp_role_seq', (SELECT MAX(id) FROM public.skp_role));
SELECT setval('public.skp_language_seq', (SELECT MAX(id) FROM public.skp_language));
SELECT setval('public.skp_qualification_seq', (SELECT MAX(id) FROM public.skp_qualification));
SELECT setval('public.skp_tag_seq', (SELECT MAX(id) FROM public.skp_tag));
SELECT setval('public.skp_area_group_seq', (SELECT MAX(id) FROM public.skp_area_group));
SELECT setval('public.skp_area_seq', (SELECT MAX(id) FROM public.skp_area));
SELECT setval('public.skp_email_template_seq', (SELECT MAX(id) FROM public.skp_email_template));
SELECT setval('public.skp_email_translation_seq', (SELECT MAX(id) FROM public.skp_email_translation));
