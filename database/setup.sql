-- Run through scripts/setup-database.ps1 as the PostgreSQL 18 administrator.
SELECT 'CREATE ROLE chapathi_app LOGIN'
WHERE NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'chapathi_app')
\gexec
\password chapathi_app
SELECT 'CREATE DATABASE chapathi_orders OWNER chapathi_app'
WHERE NOT EXISTS (SELECT 1 FROM pg_database WHERE datname = 'chapathi_orders')
\gexec
