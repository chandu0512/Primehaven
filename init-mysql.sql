-- PrimeHaven Real Estate Network - MySQL Database Initialization Script
-- Run this script in MySQL Workbench or via MySQL CLI:
-- mysql -u root -p < init-mysql.sql

-- 1. Create Databases for each microservice
CREATE DATABASE IF NOT EXISTS primehaven_auth
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS primehaven_property
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS primehaven_visit
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS primehaven_inquiry
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Optional: ensure privileges for root (or custom user)
-- GRANT ALL PRIVILEGES ON primehaven_auth.* TO 'root'@'localhost';
-- GRANT ALL PRIVILEGES ON primehaven_property.* TO 'root'@'localhost';
-- GRANT ALL PRIVILEGES ON primehaven_visit.* TO 'root'@'localhost';
-- GRANT ALL PRIVILEGES ON primehaven_inquiry.* TO 'root'@'localhost';
-- FLUSH PRIVILEGES;

SELECT 'PrimeHaven Databases initialized successfully!' AS Status;
