
-- Alter the master role to set a password
ALTER ROLE master WITH PASSWORD 'secret';

-- Create new Database for the application
CREATE DATABASE jessy_security;

-- Create a new role for migration API client
CREATE ROLE migration_user WITH LOGIN PASSWORD 'secret' CREATEDB CREATEROLE NOSUPERUSER NOREPLICATION;
GRANT ALL PRIVILEGES ON DATABASE jessy_security TO migration_user;
ALTER DATABASE jessy_security OWNER TO migration_user;

-- (Optional) Change password for the role if needed
ALTER ROLE migration_user WITH PASSWORD 'secret';
