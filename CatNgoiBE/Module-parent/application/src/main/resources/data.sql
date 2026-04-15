-- Insert sample data for testing

-- Insert sample users
INSERT INTO users (username, password, email, status, role, failed_login_attempts, created_at, updated_at) VALUES
('admin', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'admin@tntt.com', 'ACTIVE', 'ADMIN', 0, NOW(), NOW()),
('glv1', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'glv1@tntt.com', 'ACTIVE', 'GLV', 0, NOW(), NOW()),
('user1', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'user1@tntt.com', 'ACTIVE', 'USER', 0, NOW(), NOW());

-- Note: Password for all users is "password" (encoded with BCrypt)

-- Insert sample classes
INSERT INTO classes (class_name, grade_level, academic_year, teacher_id, max_students, description, created_at, updated_at) VALUES
('Lop 1A', 1, '2024-2025', 2, 30, 'Lop 1 - Giao Ly A', NOW(), NOW()),
('Lop 2A', 2, '2024-2025', 2, 30, 'Lop 2 - Giao Ly A', NOW(), NOW()),
('Lop 3A', 3, '2024-2025', 2, 30, 'Lop 3 - Giao Ly A', NOW(), NOW());
