-- Add full_name and phone_number to users table
ALTER TABLE users
    ADD COLUMN full_name  VARCHAR(100) NULL AFTER email,
    ADD COLUMN phone_number VARCHAR(20)  NULL AFTER full_name;

-- Extend role ENUM to include CUSTOMER
ALTER TABLE users
    MODIFY COLUMN role ENUM('ADMIN', 'QUAN_LY_TNTT', 'GLV', 'USER', 'CUSTOMER') NOT NULL;
