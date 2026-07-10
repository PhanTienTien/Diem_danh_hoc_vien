-- Add full_name and phone_number to users table.
-- "IF NOT EXISTS" is not valid MySQL syntax for ADD COLUMN, so this must be a
-- plain ALTER TABLE — idempotency for re-runs is instead handled by
-- V4__EnsureUserColumns.java, which adds these columns via INFORMATION_SCHEMA
-- checks if this migration didn't apply cleanly.
ALTER TABLE users
    ADD COLUMN full_name    VARCHAR(100) NULL AFTER email,
    ADD COLUMN phone_number VARCHAR(20)  NULL AFTER full_name;
