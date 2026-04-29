SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

CREATE TABLE IF NOT EXISTS user_account (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    account_type VARCHAR(16) NOT NULL,
    account VARCHAR(64) NOT NULL,
    password_hash CHAR(64) NOT NULL,
    role VARCHAR(16) NOT NULL DEFAULT 'PATIENT',
    auth_token VARCHAR(64) DEFAULT NULL,
    last_login_at DATETIME DEFAULT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_account (account),
    UNIQUE KEY uk_auth_token (auth_token)
);

CREATE TABLE IF NOT EXISTS patient_profile (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    name VARCHAR(32) NOT NULL,
    id_card VARCHAR(32) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    relation_label VARCHAR(20) NOT NULL DEFAULT 'SELF',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_patient_profile_id_card (id_card),
    KEY idx_patient_profile_user (user_id),
    CONSTRAINT fk_patient_profile_user FOREIGN KEY (user_id) REFERENCES user_account (id)
);

CREATE TABLE IF NOT EXISTS department (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(32) NOT NULL,
    description VARCHAR(255) NOT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_department_name (name)
);

CREATE TABLE IF NOT EXISTS doctor (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    department_id BIGINT NOT NULL,
    name VARCHAR(32) NOT NULL,
    title VARCHAR(32) NOT NULL,
    specialty VARCHAR(255) NOT NULL,
    introduction TEXT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_doctor_department (department_id),
    KEY idx_doctor_name (name),
    CONSTRAINT fk_doctor_department FOREIGN KEY (department_id) REFERENCES department (id)
);

CREATE TABLE IF NOT EXISTS schedule_slot (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    doctor_id BIGINT NOT NULL,
    schedule_date DATE NOT NULL,
    time_period VARCHAR(8) NOT NULL,
    total_count INT NOT NULL,
    available_count INT NOT NULL,
    slot_status VARCHAR(16) NOT NULL DEFAULT 'AVAILABLE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_schedule_slot (doctor_id, schedule_date, time_period),
    KEY idx_schedule_date (schedule_date),
    KEY idx_schedule_status (slot_status),
    CONSTRAINT fk_schedule_slot_doctor FOREIGN KEY (doctor_id) REFERENCES doctor (id)
);

CREATE TABLE IF NOT EXISTS appointment_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    appointment_no VARCHAR(32) NOT NULL,
    user_id BIGINT NOT NULL,
    patient_profile_id BIGINT NOT NULL,
    department_id BIGINT NOT NULL,
    doctor_id BIGINT NOT NULL,
    schedule_slot_id BIGINT NOT NULL,
    visit_date DATE NOT NULL,
    time_period VARCHAR(8) NOT NULL,
    status VARCHAR(16) NOT NULL,
    notice_sent TINYINT(1) NOT NULL DEFAULT 0,
    active_booking TINYINT DEFAULT 1,
    cancel_reason VARCHAR(255) DEFAULT NULL,
    cancelled_at DATETIME DEFAULT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_appointment_no (appointment_no),
    UNIQUE KEY uk_active_same_day_dept (patient_profile_id, department_id, visit_date, active_booking),
    KEY idx_appointment_user (user_id),
    KEY idx_appointment_status (status),
    KEY idx_appointment_visit_date (visit_date),
    CONSTRAINT fk_appointment_user FOREIGN KEY (user_id) REFERENCES user_account (id),
    CONSTRAINT fk_appointment_profile FOREIGN KEY (patient_profile_id) REFERENCES patient_profile (id),
    CONSTRAINT fk_appointment_department FOREIGN KEY (department_id) REFERENCES department (id),
    CONSTRAINT fk_appointment_doctor FOREIGN KEY (doctor_id) REFERENCES doctor (id),
    CONSTRAINT fk_appointment_schedule FOREIGN KEY (schedule_slot_id) REFERENCES schedule_slot (id)
);

DELETE FROM appointment_record;
DELETE FROM schedule_slot;
DELETE FROM doctor;
DELETE FROM department;
DELETE FROM patient_profile;
DELETE FROM user_account;

ALTER TABLE appointment_record AUTO_INCREMENT = 1;
ALTER TABLE schedule_slot AUTO_INCREMENT = 1;
ALTER TABLE doctor AUTO_INCREMENT = 1;
ALTER TABLE department AUTO_INCREMENT = 1;
ALTER TABLE patient_profile AUTO_INCREMENT = 1;
ALTER TABLE user_account AUTO_INCREMENT = 1;

INSERT INTO user_account (account_type, account, password_hash, role)
VALUES ('EMAIL', 'admin@example.com', SHA2('Admin123!', 256), 'ADMIN');

INSERT INTO department (name, description, sort_order)
VALUES ('Internal Medicine', 'General internal medicine and chronic disease follow-up.', 1),
       ('Surgery', 'General surgery consultation and post-operative follow-up.', 2),
       ('Pediatrics', 'Common pediatric conditions and growth consultation.', 3),
       ('Orthopedics', 'Bone and joint pain, sports injury, and rehab.', 4);

INSERT INTO doctor (department_id, name, title, specialty, introduction)
VALUES
    (1, 'Dr. Wang', 'Chief Physician', 'Hypertension, diabetes, respiratory disease', '18 years of practice with strong chronic disease management experience.'),
    (1, 'Dr. Li', 'Associate Chief Physician', 'Digestive disease and gut health', 'Focuses on lifestyle intervention and long-term follow-up.'),
    (2, 'Dr. Zhou', 'Chief Physician', 'Minimally invasive surgery and appendix care', 'Experienced in surgical evaluation and perioperative planning.'),
    (2, 'Dr. Chen', 'Attending Physician', 'Thyroid and breast disease', 'Strong outpatient assessment and post-operative continuity.'),
    (3, 'Dr. Zhao', 'Chief Physician', 'Pediatric respiratory and allergic disease', 'Experienced in common pediatric respiratory conditions.'),
    (3, 'Dr. Sun', 'Associate Chief Physician', 'Child development and nutrition guidance', 'Focuses on growth assessment and family education.'),
    (4, 'Dr. He', 'Chief Physician', 'Sports injury and joint pain', 'Experienced in conservative treatment and rehabilitation planning.'),
    (4, 'Dr. Lin', 'Attending Physician', 'Spine pain and osteoporosis', 'Focuses on outpatient evaluation of common orthopedic conditions.');

INSERT INTO schedule_slot (doctor_id, schedule_date, time_period, total_count, available_count, slot_status)
WITH RECURSIVE seq AS (
    SELECT 1 AS day_offset
    UNION ALL
    SELECT day_offset + 1 FROM seq WHERE day_offset < 7
)
SELECT d.id,
       DATE_ADD(CURDATE(), INTERVAL seq.day_offset DAY) AS schedule_date,
       period.time_period,
       period.total_count,
       period.total_count,
       'AVAILABLE'
FROM doctor d
CROSS JOIN seq
CROSS JOIN (
    SELECT 'AM' AS time_period, 12 AS total_count
    UNION ALL
    SELECT 'PM' AS time_period, 10 AS total_count
) AS period;

SET FOREIGN_KEY_CHECKS = 1;
