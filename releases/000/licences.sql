INSERT INTO skp_licence (id, status, inserted_at, title, country)
VALUES
    --------------
    -- SAILBOAT --
    --------------

    -- INTERNATIONAL
    (1, 'ACTIVE', now(), 'International Certificate of Competence (ΙCC)', 'INT'),

    -- UK
    (2, 'ACTIVE', now(), 'RYA/MCA Yachtmaster™ Ocean certificate of competence', 'UK'),
    (3, 'ACTIVE', now(), 'RYA/MCA Yachtmaster™ Offshore certificate of competence', 'UK'),
    (4, 'ACTIVE', now(), 'RYA/MCA Yachtmaster™ Coastal', 'UK'),
    (5, 'ACTIVE', now(), 'RYA/MCA Day Skipper Practical certificate', 'UK'),

    -- GR
    (6, 'ACTIVE', now(), 'GR Offshore Sailing Certification/Certificate', 'GR'),


    ---------------
    -- POWERBOAT --
    ---------------

    -- UK
    (7, 'ACTIVE', now(), 'RYA/MCA Advanced Powerboat certificate of competence', 'UK'),
    (8, 'ACTIVE', now(), 'RYA/MCA Powerboat Level 2 certificate', 'UK'),
    (9, 'ACTIVE', now(), 'RYA/MCA Commercial Endorsement', 'UK'),

    -- GR
    (10, 'ACTIVE', now(), 'GR motorboat Certificate/Certification', 'GR'),


    -------------------------
    -- SAILBOAT, POWERBOAT --
    -------------------------

    -- INTERNATIONAL
    (11, 'ACTIVE', now(), 'International Certificate of Competence (ΙCC)', 'INT'),

    -- GR
    (12, 'ACTIVE', now(), 'Captain Class C΄', 'GR'),
    (13, 'ACTIVE', now(), 'Captain Class Β΄ Certified by Hellenic Republic', 'GR'),
    (14, 'ACTIVE', now(), 'Captain Class Α΄ Hellenic Republic Ministry Of  Maritime and Insular Policy Seafarers Training Directorate', 'GR');