INSERT INTO users (id_number, first_name, last_name, date_of_birth, email, mobile, password_hash, locale, created_at, updated_at)
VALUES ('DNI1234567', 'Ada', 'Lovelace', '1990-01-01', 'ada@example.com', '+54-11-5555-0000', '$2a$10$hashDeEjemplo', 'es_AR', NOW(), NOW());
INSERT INTO users (id_number, first_name, last_name, date_of_birth, email, mobile, password_hash, locale, created_at, updated_at)
VALUES ('DNI1234562', 'Ada', 'Lovelace', '1990-01-01', 'ada2@example.com', '+54-11-5555-0001', '$2a$10$hashDeEjemplo', 'es_AR', NOW(), NOW());

INSERT INTO users (id_number, first_name, last_name, date_of_birth, email, mobile, password_hash, locale, created_at, updated_at)
VALUES ('DNI1111111', 'John', 'Lovelace', '1990-01-01', 'john@example.com', '+54-11-1111-1111', '$2a$10$hashDeEjemplo', 'es_AR', NOW(), NOW());
INSERT INTO users (id_number, first_name, last_name, date_of_birth, email, mobile, password_hash, locale, created_at, updated_at)
VALUES ('DNI2222222', 'Jane', 'Lovelace', '1990-01-01', 'jane@example.com', '+54-11-2222-2222', '$2a$10$hashDeEjemplo', 'es_AR', NOW(), NOW());
INSERT INTO users (id_number, first_name, last_name, date_of_birth, email, mobile, password_hash, locale, created_at, updated_at)
VALUES ('DNI3333333', 'Bob', 'Lovelace', '1990-01-01', 'bob@example.com', '+54-11-3333-3333', '$2a$10$hashDeEjemplo', 'es_AR', NOW(), NOW());


INSERT INTO users (id_number, first_name, last_name, date_of_birth, email, mobile, password_hash, locale, created_at, updated_at)
VALUES ('DNI2345678', 'Marie', 'Curie', '1985-11-07', 'marie@example.com', '+54-11-5555-0002', '$2a$10$hashDeEjemplo', 'es_AR', NOW(), NOW());

INSERT INTO users (id_number, first_name, last_name, date_of_birth, email, mobile, password_hash, locale, created_at, updated_at)
VALUES ('DNI3456789', 'Albert', 'Einstein', '1979-03-14', 'albert@example.com', '+54-11-5555-0003', '$2a$10$hashDeEjemplo', 'es_AR', NOW(), NOW());

INSERT INTO medics (id, user_id, license_number, specialty, appointment_duration, appointment_price, created_at, updated_at)
SELECT uuid_generate_v4(), id, 'MED123456', 'Cardiology', TIME '00:30:00', 30000.00, NOW(), NOW()
FROM users WHERE email = 'albert@example.com';

INSERT INTO patients (id, user_id, coverage_name, coverage_plan, affiliate_number, created_at, updated_at)
SELECT uuid_generate_v4(), id, 'HealthPlus', 'Plan 210', 'AFF123456', NOW(), NOW()
FROM users WHERE email = 'marie@example.com';

INSERT INTO users (id_number, first_name, last_name, date_of_birth, email, mobile, password_hash, locale, created_at, updated_at)
VALUES ('DNI4567890', 'Luis', 'Gomez', '1992-05-12', 'luis@example.com', '+54-11-5555-0007', '$2a$10$hashDeEjemplo', 'es_AR', NOW(), NOW());

INSERT INTO users (id_number, first_name, last_name, date_of_birth, email, mobile, password_hash, locale, created_at, updated_at)
VALUES ('DNI5678901', 'Sofia', 'Perez', '1994-08-21', 'sofia@example.com', '+54-11-5555-0004', '$2a$10$hashDeEjemplo', 'es_AR', NOW(), NOW());

INSERT INTO users (id_number, first_name, last_name, date_of_birth, email, mobile, password_hash, locale, created_at, updated_at)
VALUES ('DNI6789012', 'Carlos', 'Santana', '1980-02-20', 'carlos@example.com', '+54-11-5555-0005', '$2a$10$hashDeEjemplo', 'es_AR', NOW(), NOW());

INSERT INTO users (id_number, first_name, last_name, date_of_birth, email, mobile, password_hash, locale, created_at, updated_at)
VALUES ('DNI7890123', 'Lucia', 'Ramos', '1988-07-09', 'lucia@example.com', '+54-11-5555-0006', '$2a$10$hashDeEjemplo', 'es_AR', NOW(), NOW());

INSERT INTO medics (id, user_id, license_number, specialty, appointment_duration, appointment_price, created_at, updated_at)
SELECT uuid_generate_v4(), id, 'MED654321', 'Cardiology', TIME '00:30:00', 30000.00, NOW(), NOW()
FROM users WHERE email = 'carlos@example.com';

INSERT INTO medics (id, user_id, license_number, specialty, appointment_duration, appointment_price, created_at, updated_at)
SELECT uuid_generate_v4(), id, 'MED987654', 'Pediatrics', TIME '00:30:00', 30000.00, NOW(), NOW()
FROM users WHERE email = 'lucia@example.com';

INSERT INTO patients (id, user_id, coverage_name, coverage_plan, affiliate_number, created_at, updated_at)
SELECT uuid_generate_v4(), id, 'HealthPlus', 'Plan A', 'AFF654321', NOW(), NOW()
FROM users WHERE email = 'luis@example.com';

INSERT INTO patients (id, user_id, coverage_name, coverage_plan, affiliate_number, created_at, updated_at)
SELECT uuid_generate_v4(), id, 'PremiumHealth', 'Plan B', 'AFF987654', NOW(), NOW()
FROM users WHERE email = 'sofia@example.com';

INSERT INTO folders (id, created_at, updated_at) VALUES ('00000000-0000-0000-0000-000000000001', NOW(), NOW());
INSERT INTO folders (id, created_at, updated_at) VALUES ('00000000-0000-0000-0000-000000000002', NOW(), NOW());
INSERT INTO folders (id, created_at, updated_at) VALUES ('00000000-0000-0000-0000-000000000003', NOW(), NOW());
INSERT INTO folders (id, created_at, updated_at) VALUES ('00000000-0000-0000-0000-000000000004', NOW(), NOW());

INSERT INTO appointments (id, medic_id, patient_id, appointment_at, reason, duration, created_at, updated_at)
SELECT uuid_generate_v4(), m.id, p.id, TIMESTAMP '2025-10-26 10:00:00', 'Follow-up', TIME '00:30:00', NOW(), NOW()
FROM medics m JOIN users mu ON m.user_id = mu.id
JOIN patients p ON 1=1 JOIN users pu ON p.user_id = pu.id
WHERE mu.email = 'albert@example.com' AND pu.email = 'marie@example.com';

INSERT INTO appointments (id, medic_id, patient_id, appointment_at, reason, duration, created_at, updated_at)
SELECT uuid_generate_v4(), m.id, p.id, TIMESTAMP '2025-10-27 11:30:00', 'Initial consult', TIME '00:30:00', NOW(), NOW()
FROM medics m JOIN users mu ON m.user_id = mu.id
JOIN patients p ON 1=1 JOIN users pu ON p.user_id = pu.id
WHERE mu.email = 'carlos@example.com' AND pu.email = 'luis@example.com';

INSERT INTO appointments (id, medic_id, patient_id, appointment_at, reason, duration, created_at, updated_at)
SELECT uuid_generate_v4(), m.id, p.id, TIMESTAMP '2025-10-28 09:00:00', 'Vaccination', TIME '00:15:00', NOW(), NOW()
FROM medics m JOIN users mu ON m.user_id = mu.id
JOIN patients p ON 1=1 JOIN users pu ON p.user_id = pu.id
WHERE mu.email = 'lucia@example.com' AND pu.email = 'sofia@example.com';

INSERT INTO appointments (id, medic_id, patient_id, appointment_at, reason, duration, created_at, updated_at)
SELECT uuid_generate_v4(), m.id, p.id, TIMESTAMP '2025-10-29 14:00:00', 'Cross consult', TIME '00:20:00', NOW(), NOW()
FROM medics m JOIN users mu ON m.user_id = mu.id
JOIN patients p ON 1=1 JOIN users pu ON p.user_id = pu.id
WHERE mu.email = 'carlos@example.com' AND pu.email = 'marie@example.com';

INSERT INTO appointments (id, medic_id, patient_id, appointment_at, reason, duration, created_at, updated_at)
SELECT uuid_generate_v4(), m.id, p.id, TIMESTAMP '2025-10-30 15:30:00', 'Cross consult', TIME '00:20:00', NOW(), NOW()
FROM medics m JOIN users mu ON m.user_id = mu.id
JOIN patients p ON 1=1 JOIN users pu ON p.user_id = pu.id
WHERE mu.email = 'albert@example.com' AND pu.email = 'luis@example.com';

INSERT INTO prescriptions (id, patient_id, medic_id, appointment_id, frequency, description, prescription_folder_id, is_bought, created_at, updated_at)
SELECT uuid_generate_v4(), p.id, m.id, a.id, 'Once a day', 'Take one tablet after breakfast', '00000000-0000-0000-0000-000000000004', false, NOW(), NOW()
FROM patients p
JOIN users pu ON p.user_id = pu.id
JOIN medics m ON 1=1
JOIN users mu ON m.user_id = mu.id
JOIN appointments a ON a.medic_id = m.id AND a.patient_id = p.id AND a.appointment_at = TIMESTAMP '2025-10-26 10:00:00'
WHERE pu.email = 'marie@example.com' AND mu.email = 'albert@example.com';

INSERT INTO prescriptions (id, patient_id, medic_id, appointment_id, frequency, description, prescription_folder_id, is_bought, created_at, updated_at)
SELECT uuid_generate_v4(), p.id, m.id, a.id, 'Twice a day', 'Apply ointment to affected area', '00000000-0000-0000-0000-000000000004', false, NOW(), NOW()
FROM patients p
JOIN users pu ON p.user_id = pu.id
JOIN medics m ON 1=1
JOIN users mu ON m.user_id = mu.id
JOIN appointments a ON a.medic_id = m.id AND a.patient_id = p.id AND a.appointment_at = TIMESTAMP '2025-10-29 14:00:00'
WHERE pu.email = 'marie@example.com' AND mu.email = 'carlos@example.com';

INSERT INTO prescriptions (id, patient_id, medic_id, appointment_id, frequency, description, prescription_folder_id, is_bought, created_at, updated_at)
SELECT uuid_generate_v4(), p.id, m.id, a.id, 'Twice a day', 'Apply ointment to affected area', '00000000-0000-0000-0000-000000000004', false, NOW(), NOW()
FROM patients p
JOIN users pu ON p.user_id = pu.id
JOIN medics m ON 1=1
JOIN users mu ON m.user_id = mu.id
JOIN appointments a ON a.medic_id = m.id AND a.patient_id = p.id AND a.appointment_at = TIMESTAMP '2025-10-27 11:30:00'
WHERE pu.email = 'luis@example.com' AND mu.email = 'carlos@example.com';


INSERT INTO exams (id, appointment_id, patient_id, medic_id, description, type, order_folder_id, result_folder_id, created_at, updated_at)
SELECT uuid_generate_v4(), a.id, p.id, m.id, 'Blood test request', 'LAB', '00000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000002', NOW(), NOW()
FROM patients p
JOIN users pu ON p.user_id = pu.id
JOIN medics m ON 1=1
JOIN users mu ON m.user_id = mu.id
JOIN appointments a ON a.medic_id = m.id AND a.patient_id = p.id AND a.appointment_at = TIMESTAMP '2025-10-26 10:00:00'
WHERE pu.email = 'marie@example.com' AND mu.email = 'albert@example.com';

INSERT INTO exams (id, appointment_id, patient_id, medic_id, description, type, order_folder_id, result_folder_id, created_at, updated_at)
SELECT uuid_generate_v4(), a.id, p.id, m.id, 'Blood test request', 'LAB', '00000000-0000-0000-0000-000000000003', '00000000-0000-0000-0000-000000000002', NOW(), NOW()
FROM patients p
JOIN users pu ON p.user_id = pu.id
JOIN medics m ON 1=1
JOIN users mu ON m.user_id = mu.id
JOIN appointments a ON a.medic_id = m.id AND a.patient_id = p.id AND a.appointment_at = TIMESTAMP '2025-10-29 14:00:00'
WHERE pu.email = 'marie@example.com' AND mu.email = 'carlos@example.com';

INSERT INTO exams (id, appointment_id, patient_id, medic_id, description, type, order_folder_id, result_folder_id, created_at, updated_at)
SELECT uuid_generate_v4(), a.id, p.id, m.id, 'X-ray request', 'IMG', '00000000-0000-0000-0000-000000000002', NULL, NOW(), NOW()
FROM patients p
JOIN users pu ON p.user_id = pu.id
JOIN medics m ON 1=1
JOIN users mu ON m.user_id = mu.id
JOIN appointments a ON a.medic_id = m.id AND a.patient_id = p.id AND a.appointment_at = TIMESTAMP '2025-10-27 11:30:00'
WHERE pu.email = 'luis@example.com' AND mu.email = 'carlos@example.com';


INSERT INTO request_prescriptions (id, old_prescription_id, new_prescription_id, medic_id, patient_id, patient_reason, doctor_notes, status, created_at, updated_at)
SELECT uuid_generate_v4(), pr.id, NULL, m.id, p.id, 'Patient requests refill', NULL, 'PENDING', NOW(), NOW()
FROM prescriptions pr
JOIN patients p ON pr.patient_id = p.id
JOIN users pu ON p.user_id = pu.id
JOIN medics m ON pr.medic_id = m.id
JOIN users mu ON m.user_id = mu.id
WHERE mu.email = 'albert@example.com' AND pu.email = 'marie@example.com';

INSERT INTO request_prescriptions (id, old_prescription_id, new_prescription_id, medic_id, patient_id, patient_reason, doctor_notes, status, created_at, updated_at)
SELECT uuid_generate_v4(), oldpr.id, newpr.id, m.id, p.id, 'Need modification', 'Approved with slight change', 'APPROVED', NOW(), NOW()
FROM prescriptions oldpr
JOIN patients p ON oldpr.patient_id = p.id
JOIN users pu ON p.user_id = pu.id
JOIN medics m ON oldpr.medic_id = m.id
JOIN users mu ON m.user_id = mu.id
JOIN prescriptions newpr ON newpr.patient_id = p.id AND newpr.description <> oldpr.description
WHERE mu.email = 'albert@example.com' AND pu.email = 'marie@example.com'
LIMIT 1;
