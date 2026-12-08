-- One-time local setup. Run as the "postgres" superuser, e.g. in pgAdmin's
-- Query Tool or with:  psql -U postgres -f database/create-local-db.sql
--
-- Replace change-me with your own password and put the same value in .env
-- as DB_PASSWORD. Do not commit the real password.

CREATE ROLE polishflow WITH LOGIN PASSWORD 'change-me';
CREATE DATABASE polishflow OWNER polishflow;

-- Tables are NOT created here. Flyway creates them when the backend starts.
