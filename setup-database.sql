-- PostgreSQL Database Setup Script for Lombard Application
-- Run this script as PostgreSQL superuser (postgres)

-- Create database if not exists
SELECT 'CREATE DATABASE lombard'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'lombard')\gexec

-- Connect to the database
\c lombard;

-- Create user if not exists (optional)
-- CREATE USER lombard_user WITH PASSWORD 'lombard_pass';

-- Grant privileges
-- GRANT ALL PRIVILEGES ON DATABASE lombard TO lombard_user;

-- Create extensions if needed
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pg_trgm";

-- Verify database creation
SELECT current_database() as database_name;

-- Show database info
\l lombard; 