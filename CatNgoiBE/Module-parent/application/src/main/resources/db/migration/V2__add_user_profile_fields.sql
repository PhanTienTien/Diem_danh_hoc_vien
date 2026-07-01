-- Add full_name and phone_number to users table
-- IF NOT EXISTS makes this safe to re-run after a partial failure
ALTER TABLE users
    ADD COLUMN IF NOT EXISTS full_name    VARCHAR(100) NULL AFTER email,
    ADD COLUMN IF NOT EXISTS phone_number VARCHAR(20)  NULL AFTER full_name;
