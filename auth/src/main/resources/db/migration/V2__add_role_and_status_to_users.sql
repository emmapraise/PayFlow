-- V2__add_role_and_status_to_users.sql

-- Make created_by nullable so anonymous registrations can succeed
ALTER TABLE users ALTER COLUMN created_by DROP NOT NULL;

-- Add role and user status columns
ALTER TABLE users ADD COLUMN role VARCHAR(50) NOT NULL DEFAULT 'USER';
ALTER TABLE users ADD COLUMN enabled BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE users ADD COLUMN email_verified BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE users ADD COLUMN phone_verified BOOLEAN NOT NULL DEFAULT FALSE;
