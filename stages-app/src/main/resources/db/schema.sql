-- University internship management - PostgreSQL schema (Hibernate also keeps it in sync with hbm2ddl=update).
CREATE TABLE IF NOT EXISTS students (
    id BIGSERIAL PRIMARY KEY,
    last_name VARCHAR(120) NOT NULL,
    first_name VARCHAR(120) NOT NULL,
    email VARCHAR(180) NOT NULL UNIQUE,
    program VARCHAR(80) NOT NULL,
    phone VARCHAR(30)
);

CREATE TABLE IF NOT EXISTS companies (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(180) NOT NULL,
    siret VARCHAR(30) UNIQUE,
    address VARCHAR(255),
    contact_email VARCHAR(180),
    contact_phone VARCHAR(30)
);

CREATE TABLE IF NOT EXISTS supervisors (
    id BIGSERIAL PRIMARY KEY,
    last_name VARCHAR(120) NOT NULL,
    first_name VARCHAR(120) NOT NULL,
    email VARCHAR(180) NOT NULL,
    supervisor_type VARCHAR(30) NOT NULL,
    department VARCHAR(120)
);

CREATE TABLE IF NOT EXISTS internships (
    id BIGSERIAL PRIMARY KEY,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    subject VARCHAR(255) NOT NULL,
    monthly_allowance NUMERIC(10,2),
    status VARCHAR(30) NOT NULL,
    student_id BIGINT NOT NULL REFERENCES students(id),
    company_id BIGINT NOT NULL REFERENCES companies(id),
    academic_supervisor_id BIGINT REFERENCES supervisors(id),
    company_supervisor_id BIGINT REFERENCES supervisors(id)
);

CREATE TABLE IF NOT EXISTS app_users (
    id BIGSERIAL PRIMARY KEY,
    login VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    role VARCHAR(30) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    student_id BIGINT REFERENCES students(id)
);

ALTER TABLE app_users ADD COLUMN IF NOT EXISTS student_id BIGINT REFERENCES students(id);
CREATE UNIQUE INDEX IF NOT EXISTS uq_app_users_student_id ON app_users(student_id);
