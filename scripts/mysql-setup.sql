-- Sentinel Bot MySQL Setup
CREATE DATABASE IF NOT EXISTS sentinel_bot CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'sentinel'@'localhost' IDENTIFIED BY 'SentinelBot@2024';
GRANT ALL PRIVILEGES ON sentinel_bot.* TO 'sentinel'@'localhost';
FLUSH PRIVILEGES;

SELECT 'Database and user created successfully.' AS status;
SELECT User, Host, plugin FROM mysql.user WHERE User = 'sentinel';
