-- STEP 8 demo seed data for viva flow.

INSERT IGNORE INTO patients (id, name, age, gender, phone_number)
VALUES (1, 'Vikram Rao', 29, 'Male', '9876543210');

INSERT IGNORE INTO doctors (id, name, specialization, email)
VALUES (1, 'Dr. Meena Iyer', 'General Medicine', 'meena.iyer@hospital.com');

INSERT IGNORE INTO users (id, username, password, full_name, role, linked_patient_id, linked_doctor_id)
VALUES
    (1, 'admin', 'admin123', 'System Admin', 'ADMIN', NULL, NULL),
    (2, 'doctor1', 'doctor123', 'Dr. Meena Iyer', 'DOCTOR', NULL, 1),
    (3, 'patient1', 'patient123', 'Vikram Rao', 'PATIENT', 1, NULL);

INSERT IGNORE INTO appointments (id, patient_id, doctor_id, appointment_type, appointment_date, appointment_time, status, symptoms, created_at)
VALUES
    (1, 1, 1, 'CONSULTATION', '2026-04-16', '10:30 AM', 'BOOKED', 'Fever and cough', CURRENT_TIMESTAMP),
    (2, 1, 1, 'FOLLOW_UP', '2026-04-14', '11:00 AM', 'COMPLETED', 'Routine checkup', CURRENT_TIMESTAMP);
