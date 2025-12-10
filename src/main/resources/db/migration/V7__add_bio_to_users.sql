-- Flyway migration: add bio column to USERS
ALTER TABLE USERS
  ADD COLUMN IF NOT EXISTS bio TEXT;

