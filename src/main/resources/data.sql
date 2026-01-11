-- Optional: Seed initial data for testing
-- This file will be executed on application startup if hibernate.ddl-auto is set to create or create-drop

-- Note: Uncomment the following lines if you want to create default users
-- Make sure to change passwords after first login in production!

-- Insert default admin user (password: admin123)
-- INSERT INTO users (username, email, password, role) VALUES 
-- ('admin', 'admin@campus.edu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwKNL0I6', 'ADMIN');

-- Insert default organizer user (password: organizer123)
-- INSERT INTO users (username, email, password, role) VALUES 
-- ('organizer', 'organizer@campus.edu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwKNL0I6', 'ORGANIZER');

-- Insert default student user (password: student123)
-- INSERT INTO users (username, email, password, role) VALUES 
-- ('student', 'student@campus.edu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwKNL0I6', 'STUDENT');

-- ===============================
-- Campus Event Management System - PostgreSQL Schema
-- ===============================

-- USERS TABLE
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN', 'ORGANIZER', 'STUDENT'))
);

-- EVENTS TABLE
CREATE TABLE IF NOT EXISTS events (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    date TIMESTAMP NOT NULL,
    venue VARCHAR(200),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED')),
    organizer_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- EVENT_REGISTRATIONS TABLE
CREATE TABLE IF NOT EXISTS event_registrations (
    id BIGSERIAL PRIMARY KEY,
    student_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    event_id BIGINT NOT NULL REFERENCES events(id) ON DELETE CASCADE,
    registered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(student_id, event_id)
);

-- ===============================
-- Optional: Insert Admin User (for testing)
-- Password here should be BCrypt hashed
-- Example BCrypt hash for 'admin123' (Spring Security compatible)
-- 
-- NOTE: This file is typically only executed with H2 database (ddl-auto=create/create-drop)
-- For PostgreSQL production, use migrations or manual SQL scripts
-- ===============================
-- PostgreSQL compatible INSERT (ON CONFLICT DO NOTHING)
INSERT INTO users (username, email, password, role)
VALUES ('admin', 'admin@campus.edu', '$2a$10$X9S8w1H1F8uV4O8sjp9eE.5dDgL3eZf3v1h5KZnM3fPZq1sJ2lKxO', 'ADMIN')
ON CONFLICT (username) DO NOTHING;


