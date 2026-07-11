-- Database Schema for TNTT Management System
-- MySQL 8.0+ compatible

-- Create database
CREATE DATABASE IF NOT EXISTS cat_ngoi 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

USE cat_ngoi;

-- Users table (from auth module)
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'QUAN_LY_TNTT', 'GLV', 'USER') NOT NULL,
    glv_position ENUM('TRUONG_GLV', 'GLV', 'HUYNH_TRUONG', 'TRUONG_XU_DOAN') NULL,
    status ENUM('ACTIVE', 'LOCKED', 'DISABLED', 'PENDING_VERIFICATION') NOT NULL DEFAULT 'ACTIVE',
    failed_login_attempts INT DEFAULT 0,
    locked_until TIMESTAMP NULL,
    last_login_at TIMESTAMP NULL,
    otp_secret VARCHAR(255) NULL,
    otp_expires_at TIMESTAMP NULL,
    email_verified BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50) NULL,
    updated_by VARCHAR(50) NULL,
    is_deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0,

    INDEX idx_users_username (username),
    INDEX idx_users_email (email),
    INDEX idx_users_status (status),
    INDEX idx_users_glv_position (glv_position),
    INDEX idx_users_created_at (created_at)
);

-- Classes table (from tntt module)
CREATE TABLE IF NOT EXISTS classes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    class_name VARCHAR(100) NOT NULL,
    grade_level INT NOT NULL,
    academic_year VARCHAR(20) NOT NULL,
    teacher_id BIGINT NULL,
    max_students INT DEFAULT 30,
    description TEXT NULL,
    leader_glv_id BIGINT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50) NULL,
    updated_by VARCHAR(50) NULL,
    is_deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0,
    
    INDEX idx_classes_name_year (class_name, academic_year),
    INDEX idx_classes_grade_level (grade_level),
    INDEX idx_classes_academic_year (academic_year),
    INDEX idx_classes_teacher_id (teacher_id),
    INDEX idx_classes_leader_glv_id (leader_glv_id),
    INDEX idx_classes_created_at (created_at),
    UNIQUE KEY uk_classes_name_year (class_name, academic_year)
);

-- Students table (from tntt module)
CREATE TABLE IF NOT EXISTS students (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_code VARCHAR(20) NOT NULL UNIQUE,
    qr_code VARCHAR(255) NOT NULL UNIQUE,
    christian_name VARCHAR(50) NULL,
    full_name VARCHAR(100) NOT NULL,
    date_of_birth DATE NULL,
    parent_phone VARCHAR(20) NULL,
    parent_email VARCHAR(100) NULL,
    address TEXT NULL,
    status ENUM('ACTIVE', 'INACTIVE', 'GRADUATED') NOT NULL DEFAULT 'ACTIVE',
    join_date DATE NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50) NULL,
    updated_by VARCHAR(50) NULL,
    is_deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0,
    
    INDEX idx_students_student_code (student_code),
    INDEX idx_students_qr_code (qr_code),
    INDEX idx_students_status (status),
    INDEX idx_students_full_name (full_name),
    INDEX idx_students_join_date (join_date),
    INDEX idx_students_created_at (created_at)
);

-- GLV table (from tntt module)
CREATE TABLE IF NOT EXISTS glv (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    christian_name VARCHAR(100) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone_number VARCHAR(20) NOT NULL UNIQUE,
    position ENUM('TRUONG_GLV', 'GLV', 'HUYNH_TRUONG', 'TRUONG_XU_DOAN') NOT NULL,
    responsible_class VARCHAR(100) NULL,
    responsible_subject VARCHAR(100) NULL,
    truong_nghanh ENUM('CHIEN', 'AU', 'THIEU', 'NGHIA') NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50) NULL,
    updated_by VARCHAR(50) NULL,
    is_deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0,
    
    INDEX idx_glv_email (email),
    INDEX idx_glv_phone_number (phone_number),
    INDEX idx_glv_position (position),
    INDEX idx_glv_responsible_class (responsible_class),
    INDEX idx_glv_truong_nghanh (truong_nghanh),
    INDEX idx_glv_created_at (created_at)
);

-- Attendance table (from tntt module)
CREATE TABLE IF NOT EXISTS attendance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    attendance_date DATE NOT NULL,
    status ENUM('PRESENT', 'ABSENT', 'LATE', 'EXCUSED') NOT NULL DEFAULT 'PRESENT',
    check_in_time TIMESTAMP NULL,
    notes TEXT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50) NULL,
    updated_by VARCHAR(50) NULL,
    is_deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0,
    
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    INDEX idx_attendance_student_date (student_id, attendance_date),
    INDEX idx_attendance_date (attendance_date),
    INDEX idx_attendance_status (status),
    INDEX idx_attendance_created_at (created_at),
    UNIQUE KEY uk_attendance_student_date (student_id, attendance_date)
);

CREATE TABLE attendance_config (
                                   id BIGINT PRIMARY KEY AUTO_INCREMENT,

                                   day_of_week INT NOT NULL,
                                   start_time TIME NOT NULL,
                                   late_threshold TIME NOT NULL,

                                   is_active BOOLEAN NOT NULL DEFAULT TRUE,

                                   description VARCHAR(255),
                                   deleted BOOLEAN NOT NULL DEFAULT FALSE,
                                   version BIGINT DEFAULT 0,

                                   created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                   updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

                                   created_by VARCHAR(255),
                                   updated_by VARCHAR(255)
);

-- Enrollments table (from tntt module)
CREATE TABLE IF NOT EXISTS enrollments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    class_id BIGINT NOT NULL,
    academic_year VARCHAR(20) NOT NULL,
    enroll_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50) NULL,
    updated_by VARCHAR(50) NULL,
    is_deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0,

    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (class_id) REFERENCES classes(id) ON DELETE CASCADE,
    INDEX idx_enrollments_student (student_id),
    INDEX idx_enrollments_class (class_id),
    INDEX idx_enrollments_academic_year (academic_year),
    INDEX idx_enrollments_student_year (student_id, academic_year),
    INDEX idx_enrollments_created_at (created_at),
    UNIQUE KEY uk_enrollments_student_year (student_id, academic_year)
);

-- Class Attendance Summary table (from tntt module)
CREATE TABLE IF NOT EXISTS class_attendance_summary (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    class_id BIGINT NOT NULL,
    attendance_date DATE NOT NULL,
    total_students INT NOT NULL,
    present_count INT NOT NULL,
    late_count INT NOT NULL,
    absent_count INT NOT NULL,
    excused_count INT NOT NULL DEFAULT 0,
    notes TEXT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50) NULL,
    updated_by VARCHAR(50) NULL,
    is_deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0,

    FOREIGN KEY (class_id) REFERENCES classes(id) ON DELETE CASCADE,
    INDEX idx_class_summary_class_date (class_id, attendance_date),
    INDEX idx_class_summary_date (attendance_date),
    INDEX idx_class_summary_created_at (created_at),
    UNIQUE KEY uk_class_summary_class_date (class_id, attendance_date)
);

-- Insert sample data
INSERT INTO users (username, email, password, role, status, created_by, updated_by) VALUES
('admin', 'admin@tntt.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'ADMIN', 'ACTIVE', 'system', 'system'),
('glv1', 'glv1@tntt.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'GLV', 'ACTIVE', 'system', 'system'),
('user1', 'user1@tntt.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'USER', 'ACTIVE', 'system', 'system');

INSERT INTO classes (class_name, grade_level, academic_year, max_students, description, created_by, updated_by) VALUES
('Lop 1A', 1, '2024-2025', 30, 'Lop 1 - Giao Ly A', 'system', 'system'),
('Lop 2A', 2, '2024-2025', 30, 'Lop 2 - Giao Ly A', 'system', 'system'),
('Lop 3A', 3, '2024-2025', 30, 'Lop 3 - Giao Ly A', 'system', 'system');

INSERT INTO students (student_code, qr_code, full_name, date_of_birth, parent_phone, parent_email, address, status, join_date, created_by, updated_by) VALUES
('STU202401001', UUID(), 'Nguyen Van A', '2010-05-15', '0912345678', 'parent1@email.com', '123 Street A', 'ACTIVE', CURDATE(), 'system', 'system'),
('STU202401002', UUID(), 'Tran Thi B', '2011-03-20', '0912345679', 'parent2@email.com', '456 Street B', 'ACTIVE', CURDATE(), 'system', 'system'),
('STU202401003', UUID(), 'Le Van C', '2009-07-10', '0912345670', 'parent3@email.com', '789 Street C', 'ACTIVE', CURDATE(), 'system', 'system');

INSERT INTO glv (christian_name, full_name, email, phone_number, position, responsible_class, responsible_subject, truong_nghanh, created_by, updated_by) VALUES
('Gioan', 'Nguyen Van A', 'admin@tntt.com', '0912345678', 'TRUONG_GLV', 'Lop 1A', 'Giao Ly', 'CHIEN', 'system', 'system'),
('Maria', 'Tran Thi B', 'glv1@tntt.com', '0912345679', 'GLV', 'Lop 1A', 'Giao Ly', NULL, 'system', 'system'),
('Phaolo', 'Le Van C', 'user1@tntt.com', '0912345670', 'TRUONG_GLV', 'Lop 2A', 'Giao Ly', 'THIEU', 'system', 'system');

INSERT INTO enrollments (student_id, class_id, academic_year, created_by, updated_by) VALUES
(1, 1, '2024-2025', 'system', 'system'),
(2, 1, '2024-2025', 'system', 'system'),
(3, 2, '2024-2025', 'system', 'system');

-- Create user for testing (password: "password")
-- Note: In production, use proper password hashing
INSERT INTO users (username, email, password, role, status, created_by, updated_by) VALUES
('test', 'test@tntt.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'USER', 'ACTIVE', 'system', 'system');
