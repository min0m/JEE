-- Optional, repeatable demo dataset. Passwords are demo-only:
-- admin123 for admin, teacher123 for teacher accounts, student123 for student accounts.
INSERT INTO students (last_name, first_name, email, program, phone) VALUES
    ('Ben Ali', 'Sara', 'sara@esen.tn', '3BIS', '+216 20 123 456'),
    ('Trabelsi', 'Mohamed', 'mohamed@esen.tn', '3BIS', '+216 22 234 567'),
    ('Khelifi', 'Ines', 'ines@esen.tn', '3INFO', '+216 23 345 678'),
    ('Ben Salem', 'Youssef', 'youssef@esen.tn', '3BIS', '+216 24 456 789'),
    ('Gharbi', 'Mariem', 'mariem@esen.tn', '3INFO', '+216 25 567 890'),
    ('Mansour', 'Ahmed', 'ahmed@esen.tn', '3BIS', '+216 26 678 901'),
    ('Bouzid', 'Nour', 'nour@esen.tn', '3DATA', '+216 27 789 012'),
    ('Jaziri', 'Fares', 'fares@esen.tn', '3INFO', '+216 28 890 123'),
    ('Chaabane', 'Salma', 'salma@esen.tn', '3BIS', '+216 29 901 234'),
    ('Dridi', 'Kais', 'kais@esen.tn', '3DATA', '+216 20 112 233'),
    ('Saidi', 'Amira', 'amira@esen.tn', '3INFO', '+216 21 223 344'),
    ('Ben Amor', 'Walid', 'walid@esen.tn', '3BIS', '+216 22 334 455'),
    ('Ben Youssef', 'Hiba', 'hiba@esen.tn', '3DATA', '+216 23 445 566'),
    ('Ltaief', 'Seif', 'seif@esen.tn', '3INFO', '+216 24 556 677')
ON CONFLICT (email) DO NOTHING;

INSERT INTO companies (name, siret, address, contact_email, contact_phone) VALUES
    ('Tech Solutions', '123456789', 'Tunis', 'contact@tech.tn', '+216 71 123 456'),
    ('DataCorp', '987654321', 'Sfax', 'hr@datacorp.tn', '+216 74 234 567'),
    ('Carthage Digital', '110000001', 'Tunis', 'contact@carthagedigital.tn', '+216 71 345 678'),
    ('MedinaSoft', '110000002', 'Sousse', 'hello@medinasoft.tn', '+216 73 456 789'),
    ('OliveCode', '110000003', 'Monastir', 'jobs@olivecode.tn', '+216 73 567 890')
ON CONFLICT (siret) DO NOTHING;

INSERT INTO supervisors (last_name, first_name, email, supervisor_type, department)
SELECT sample.last_name, sample.first_name, sample.email, sample.supervisor_type, sample.department
FROM (VALUES
    ('Hammami', 'Oumaima', 'o.hammami@esen.tn', 'ACADEMIC', 'IT'),
    ('Slimi', 'Karim', 'k.slimi@esen.tn', 'ACADEMIC', 'IT'),
    ('Ben Salem', 'Amina', 'a.bensalem@esen.tn', 'ACADEMIC', 'Business'),
    ('Jlassi', 'Rami', 'r.jlassi@esen.tn', 'ACADEMIC', 'Data'),
    ('Jaziri', 'Ghada', 'g.jaziri@esen.tn', 'ACADEMIC', 'Networks'),
    ('Bouzid', 'Lina', 'l.bouzid@tech.tn', 'COMPANY', 'R&D'),
    ('Ghariani', 'Amine', 'a.ghariani@datacorp.tn', 'COMPANY', 'Data'),
    ('Ghannouchi', 'Mariem', 'm.ghannouchi@carthagedigital.tn', 'COMPANY', 'Software'),
    ('Trabelsi', 'Sami', 's.trabelsi@medinasoft.tn', 'COMPANY', 'Engineering'),
    ('Chaabane', 'Faten', 'f.chaabane@olivecode.tn', 'COMPANY', 'Analytics')
) AS sample(last_name, first_name, email, supervisor_type, department)
WHERE NOT EXISTS (SELECT 1 FROM supervisors s WHERE s.email = sample.email);

WITH demo_internships(start_date, end_date, subject, monthly_allowance, status,
                      student_email, company_siret, academic_email, company_email) AS (
    VALUES
    (DATE '2026-01-15', DATE '2026-06-30', 'Java EE web application', 800, 'APPROVED',
        'sara@esen.tn', '123456789', 'o.hammami@esen.tn', 'l.bouzid@tech.tn'),
    (DATE '2026-02-01', DATE '2026-07-01', 'Data warehouse reporting', 600, 'PENDING',
        'mohamed@esen.tn', '987654321', NULL, NULL),
    (DATE '2026-03-01', DATE '2026-08-01', 'Mobile app development', 500, 'REJECTED',
        'ines@esen.tn', '123456789', 'k.slimi@esen.tn', 'l.bouzid@tech.tn'),
    (DATE '2026-09-01', DATE '2026-12-31', 'REST API integration', 700, 'APPROVED',
        'ines@esen.tn', '987654321', 'k.slimi@esen.tn', 'a.ghariani@datacorp.tn'),
    (DATE '2026-01-15', DATE '2026-06-30', 'E-commerce platform modernization', 950, 'APPROVED',
        'youssef@esen.tn', '110000001', 'a.bensalem@esen.tn', 'm.ghannouchi@carthagedigital.tn'),
    (DATE '2027-01-01', DATE '2027-06-30', 'Mobile inventory system', 650, 'PENDING',
        'mariem@esen.tn', '110000002', NULL, NULL),
    (DATE '2025-02-01', DATE '2025-06-30', 'Quality management portal', 700, 'COMPLETED',
        'ahmed@esen.tn', '110000003', 'o.hammami@esen.tn', 'f.chaabane@olivecode.tn'),
    (DATE '2026-09-01', DATE '2027-01-31', 'Business intelligence dashboard', 1000, 'APPROVED',
        'nour@esen.tn', '110000001', 'r.jlassi@esen.tn', 'm.ghannouchi@carthagedigital.tn'),
    (DATE '2027-02-01', DATE '2027-07-31', 'Cloud migration prototype', 800, 'PENDING',
        'fares@esen.tn', '987654321', NULL, NULL),
    (DATE '2026-03-01', DATE '2026-08-31', 'Customer support workflow', 550, 'REJECTED',
        'salma@esen.tn', '123456789', 'k.slimi@esen.tn', 'l.bouzid@tech.tn'),
    (DATE '2026-03-01', DATE '2026-07-31', 'Payment services integration', 900, 'APPROVED',
        'kais@esen.tn', '110000002', 'g.jaziri@esen.tn', 's.trabelsi@medinasoft.tn'),
    (DATE '2026-10-01', DATE '2027-03-31', 'Predictive analytics study', 750, 'PENDING',
        'amira@esen.tn', '110000003', NULL, NULL),
    (DATE '2025-10-01', DATE '2026-01-31', 'Network monitoring platform', 800, 'COMPLETED',
        'walid@esen.tn', '987654321', 'r.jlassi@esen.tn', 'a.ghariani@datacorp.tn'),
    (DATE '2027-03-01', DATE '2027-08-31', 'Portfolio management portal', 850, 'PENDING',
        'hiba@esen.tn', '110000001', NULL, NULL),
    (DATE '2026-09-01', DATE '2027-02-28', 'Security event visualization', 900, 'APPROVED',
        'seif@esen.tn', '110000002', 'g.jaziri@esen.tn', 's.trabelsi@medinasoft.tn')
)
INSERT INTO internships (start_date, end_date, subject, monthly_allowance, status,
                         student_id, company_id, academic_supervisor_id, company_supervisor_id)
SELECT d.start_date, d.end_date, d.subject, d.monthly_allowance, d.status,
       (SELECT s.id FROM students s WHERE s.email = d.student_email),
       (SELECT c.id FROM companies c WHERE c.siret = d.company_siret),
       (SELECT s.id FROM supervisors s WHERE s.email = d.academic_email),
       (SELECT s.id FROM supervisors s WHERE s.email = d.company_email)
FROM demo_internships d
WHERE NOT EXISTS (SELECT 1 FROM internships i WHERE i.subject = d.subject)
  AND EXISTS (SELECT 1 FROM students s WHERE s.email = d.student_email)
  AND EXISTS (SELECT 1 FROM companies c WHERE c.siret = d.company_siret)
  AND (d.academic_email IS NULL OR EXISTS (SELECT 1 FROM supervisors s WHERE s.email = d.academic_email))
  AND (d.company_email IS NULL OR EXISTS (SELECT 1 FROM supervisors s WHERE s.email = d.company_email));

-- BCrypt hashes for the documented development-only demo passwords (cost 12).
INSERT INTO app_users (login, password_hash, role, active)
SELECT 'admin', '$2a$12$BgduB.qwfnCKiIm1uSB4U.QNds6KqydmF5G9VdJdNeoKRRS7CRCga', 'ADMIN', TRUE
WHERE NOT EXISTS (SELECT 1 FROM app_users WHERE login = 'admin');
INSERT INTO app_users (login, password_hash, role, active)
SELECT 'teacher', '$2a$12$4quh.QAZCr4l1qCICd2t3OQ8ai2tK2eZqbTFw8eRTK0Ga1EpJmjjW', 'TEACHER', TRUE
WHERE NOT EXISTS (SELECT 1 FROM app_users WHERE login = 'teacher');
INSERT INTO app_users (login, password_hash, role, active)
SELECT 'teacher2', '$2a$12$4quh.QAZCr4l1qCICd2t3OQ8ai2tK2eZqbTFw8eRTK0Ga1EpJmjjW', 'TEACHER', TRUE
WHERE NOT EXISTS (SELECT 1 FROM app_users WHERE login = 'teacher2');
INSERT INTO app_users (login, password_hash, role, active)
SELECT 'student', '$2a$12$gHe7PtqM1bw0msAlQIu5ueyWj4edMDTwo.xTH7fK6IhrdlEcl2j1S', 'STUDENT', TRUE
WHERE NOT EXISTS (SELECT 1 FROM app_users WHERE login = 'student');

WITH demo_student_accounts(login, email) AS (
    VALUES
    ('sara', 'sara@esen.tn'),
    ('ines', 'ines@esen.tn'),
    ('youssef', 'youssef@esen.tn'),
    ('mariem', 'mariem@esen.tn'),
    ('ahmed', 'ahmed@esen.tn'),
    ('nour', 'nour@esen.tn'),
    ('fares', 'fares@esen.tn'),
    ('salma', 'salma@esen.tn'),
    ('kais', 'kais@esen.tn'),
    ('amira', 'amira@esen.tn'),
    ('walid', 'walid@esen.tn'),
    ('hiba', 'hiba@esen.tn'),
    ('seif', 'seif@esen.tn')
)
INSERT INTO app_users (login, password_hash, role, active, student_id)
SELECT a.login, '$2a$12$gHe7PtqM1bw0msAlQIu5ueyWj4edMDTwo.xTH7fK6IhrdlEcl2j1S',
       'STUDENT', TRUE, s.id
FROM demo_student_accounts a
JOIN students s ON s.email = a.email
WHERE NOT EXISTS (SELECT 1 FROM app_users u WHERE u.login = a.login)
  AND NOT EXISTS (SELECT 1 FROM app_users u WHERE u.student_id = s.id);

WITH demo_student_accounts(login, email) AS (
    VALUES
    ('student', 'mohamed@esen.tn'),
    ('sara', 'sara@esen.tn'),
    ('ines', 'ines@esen.tn'),
    ('youssef', 'youssef@esen.tn'),
    ('mariem', 'mariem@esen.tn'),
    ('ahmed', 'ahmed@esen.tn'),
    ('nour', 'nour@esen.tn'),
    ('fares', 'fares@esen.tn'),
    ('salma', 'salma@esen.tn'),
    ('kais', 'kais@esen.tn'),
    ('amira', 'amira@esen.tn'),
    ('walid', 'walid@esen.tn'),
    ('hiba', 'hiba@esen.tn'),
    ('seif', 'seif@esen.tn')
)
UPDATE app_users u
SET student_id = s.id
FROM demo_student_accounts a
JOIN students s ON s.email = a.email
WHERE u.login = a.login
  AND u.role = 'STUDENT'
  AND u.student_id IS NULL
  AND NOT EXISTS (SELECT 1 FROM app_users existing WHERE existing.student_id = s.id);
