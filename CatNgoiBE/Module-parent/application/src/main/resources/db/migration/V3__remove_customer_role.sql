-- Remove CUSTOMER from users.role ENUM (added in V2, reverted here)
-- Safe to run only when no rows have role = 'CUSTOMER'
ALTER TABLE users
    MODIFY COLUMN role ENUM('ADMIN', 'QUAN_LY_TNTT', 'GLV', 'USER') NOT NULL;
