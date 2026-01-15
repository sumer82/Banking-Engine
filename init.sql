-- Create databases for the bank application
CREATE DATABASE bank_user_db;
CREATE DATABASE notification_db;

-- Create users for notification service
CREATE USER bankuser WITH PASSWORD 'bankpass';
GRANT ALL PRIVILEGES ON DATABASE notification_db TO bankuser;
GRANT ALL PRIVILEGES ON DATABASE bank_user_db TO postgres; 