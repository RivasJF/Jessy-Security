-- Create a new role for API client
CREATE ROLE api_client WITH LOGIN PASSWORD 'secret';

-- Set permissions for the API client role
GRANT CONNECT ON DATABASE jessy_security to api_client;
GRANT USAGE ON SCHEMA public TO api_client;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO api_client;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO api_client;
ALTER DEFAULT PRIVILEGES IN SCHEMA public
    GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO api_client;
ALTER DEFAULT PRIVILEGES IN SCHEMA public
    GRANT USAGE, SELECT ON SEQUENCES TO api_client;

-- (Optional) Change password for the role if needed
ALTER ROLE api_client WITH PASSWORD 'secret';

-- (Optional) Revoke permissions for the API client role if needed
REVOKE SELECT, INSERT, UPDATE, DELETE
    ON ALL TABLES IN SCHEMA public
    FROM api_client;
REVOKE USAGE, SELECT
    ON ALL SEQUENCES IN SCHEMA public
    FROM api_client;
ALTER DEFAULT PRIVILEGES IN SCHEMA public
    REVOKE SELECT, INSERT, UPDATE, DELETE
    ON TABLES FROM api_client;
ALTER DEFAULT PRIVILEGES IN SCHEMA public
    REVOKE USAGE, SELECT
    ON SEQUENCES FROM api_client;