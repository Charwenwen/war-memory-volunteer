CREATE DATABASE IF NOT EXISTS memory_site
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'memory_app'@'127.0.0.1' IDENTIFIED BY 'memory_app_pw';
CREATE USER IF NOT EXISTS 'memory_app'@'localhost' IDENTIFIED BY 'memory_app_pw';

ALTER USER 'memory_app'@'127.0.0.1' IDENTIFIED BY 'memory_app_pw';
ALTER USER 'memory_app'@'localhost' IDENTIFIED BY 'memory_app_pw';

GRANT ALL PRIVILEGES ON memory_site.* TO 'memory_app'@'127.0.0.1';
GRANT ALL PRIVILEGES ON memory_site.* TO 'memory_app'@'localhost';
FLUSH PRIVILEGES;
