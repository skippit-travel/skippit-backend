INSERT INTO skp_qualification (id, status, inserted_at, updated_at, title, country, type)
VALUES
    --------------
    -- LICENCES --
    --------------

    --------------
    -- SAILBOAT --
    --------------

    -- INTERNATIONAL
    (1, 'ACTIVE', now(), now(), 'International Certificate of Competence (ΙCC)', 'INT', 'LICENCE'),

    -- UK
    (2, 'ACTIVE', now(), now(), 'RYA/MCA Yachtmaster™ Ocean certificate of competence', 'UK', 'LICENCE'),
    (3, 'ACTIVE', now(), now(), 'RYA/MCA Yachtmaster™ Offshore certificate of competence', 'UK', 'LICENCE'),
    (4, 'ACTIVE', now(), now(), 'RYA/MCA Yachtmaster™ Coastal', 'UK', 'LICENCE'),
    (5, 'ACTIVE', now(), now(), 'RYA/MCA Day Skipper Practical certificate', 'UK', 'LICENCE'),

    -- GR
    (6, 'ACTIVE', now(), now(), 'GR Offshore Sailing Certification/Certificate', 'GR', 'LICENCE'),


    ---------------
    -- POWERBOAT --
    ---------------

    -- UK
    (7, 'ACTIVE', now(), now(), 'RYA/MCA Advanced Powerboat certificate of competence', 'UK', 'LICENCE'),
    (8, 'ACTIVE', now(), now(), 'RYA/MCA Powerboat Level 2 certificate', 'UK', 'LICENCE'),
    (9, 'ACTIVE', now(), now(), 'RYA/MCA Commercial Endorsement', 'UK', 'LICENCE'),

    -- GR
    (10, 'ACTIVE', now(), now(), 'GR motorboat Certificate/Certification', 'GR', 'LICENCE'),


    -------------------------
    -- SAILBOAT, POWERBOAT --
    -------------------------

    -- INTERNATIONAL
    (11, 'ACTIVE', now(), now(), 'International Certificate of Competence (ΙCC)', 'INT', 'LICENCE'),

    -- GR
    (12, 'ACTIVE', now(), now(), 'Captain Class C΄', 'GR', 'LICENCE'),
    (13, 'ACTIVE', now(), now(), 'Captain Class Β΄ Certified by Hellenic Republic', 'GR', 'LICENCE'),
    (14, 'ACTIVE', now(), now(), 'Captain Class Α΄ Hellenic Republic Ministry Of  Maritime and Insular Policy Seafarers Training Directorate', 'GR', 'LICENCE'),

    --------------------------
    -- OTHER QUALIFICATIONS --
    --------------------------
    (15, 'ACTIVE', now(), now(), 'RYA/MCA Commercial Endorsement', 'UK', 'GENERIC'),
    (16, 'ACTIVE', now(), now(), 'RYA/MCA Day Skipper shorebased certificate', 'UK', 'GENERIC'),
    (17, 'ACTIVE', now(), now(), 'RYA/MCA Yachtmaster™ Ocean shorebased certificate', 'UK', 'GENERIC'),
    (18, 'ACTIVE', now(), now(), 'RYA/MCA Marine Radio Short Range certificate', 'UK', 'GENERIC'),
    (19, 'ACTIVE', now(), now(), 'RYA/MCA Basic Sea Survival certificate', 'UK', 'GENERIC'),
    (20, 'ACTIVE', now(), now(), 'RYA/MCA First Aid certificate', 'UK', 'GENERIC'),
    (21, 'ACTIVE', now(), now(), 'RYA/MCA Diesel Engine certificate', 'UK', 'GENERIC'),
    (22, 'ACTIVE', now(), now(), 'STCW  Basic Safety Training ', 'INT', 'GENERIC');