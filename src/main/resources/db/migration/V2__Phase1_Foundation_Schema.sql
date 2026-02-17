-- =====================================================
-- Phase 1: Foundation Schema Migration
-- Tables: users, roles, user_roles, user_credentials
-- =====================================================

-- Drop old V1 tables in dependency order
DROP TABLE IF EXISTS attendance;
DROP TABLE IF EXISTS baithak_enrollment;
DROP TABLE IF EXISTS baithak;
DROP TABLE IF EXISTS baithak_type;
DROP TABLE IF EXISTS baithakroom;
DROP TABLE IF EXISTS nirupankarte;
DROP TABLE IF EXISTS sadsya;
DROP TABLE IF EXISTS users;

-- --------------------------------------------------
-- 1. ROLES (lookup table)
-- --------------------------------------------------
CREATE TABLE roles (
    role_id INT AUTO_INCREMENT PRIMARY KEY,
    role_name VARCHAR(50) NOT NULL UNIQUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------
-- 2. USERS (base identity for all people)
-- --------------------------------------------------
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    email VARCHAR(255) NOT NULL UNIQUE,
    mobile VARCHAR(20),
    alt_mobile VARCHAR(20),
    address VARCHAR(255),
    area VARCHAR(50),
    city VARCHAR(50),
    state VARCHAR(50),
    pincode VARCHAR(20),
    education VARCHAR(255),
    business_info TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by INT,
    updated_by INT,

    FOREIGN KEY (created_by) REFERENCES users(user_id),
    FOREIGN KEY (updated_by) REFERENCES users(user_id),
    INDEX idx_users_email (email),
    INDEX idx_users_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------
-- 3. USER_ROLES (junction: many-to-many)
-- --------------------------------------------------
CREATE TABLE user_roles (
    user_id INT NOT NULL,
    role_id INT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (role_id) REFERENCES roles(role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------
-- 4. USER_CREDENTIALS (separated auth data)
-- --------------------------------------------------
CREATE TABLE user_credentials (
    user_id INT PRIMARY KEY,
    password_hash VARCHAR(255) NOT NULL,
    hash_algo VARCHAR(50) NOT NULL DEFAULT 'BCRYPT',
    last_login_at TIMESTAMP NULL,
    last_login_ip VARCHAR(45),
    failed_login_attempts INT NOT NULL DEFAULT 0,
    account_locked BOOLEAN NOT NULL DEFAULT FALSE,

    FOREIGN KEY (user_id) REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------
-- 5. SEED DATA
-- --------------------------------------------------

-- Seed roles
INSERT INTO roles (role_name) VALUES
    ('SUPER_ADMIN'),
    ('ADMIN'),
    ('NIRUPANKARTE'),
    ('SADSYA'),
    ('STAFF');

-- Seed super admin user (password: Admin@123)
INSERT INTO users (first_name, last_name, email, is_active)
VALUES ('Super', 'Admin', 'admin@baithak.com', TRUE);

-- Assign SUPER_ADMIN role
INSERT INTO user_roles (user_id, role_id)
SELECT u.user_id, r.role_id
FROM users u, roles r
WHERE u.email = 'admin@baithak.com' AND r.role_name = 'SUPER_ADMIN';

-- Set credentials (BCrypt hash of 'Admin@123')
INSERT INTO user_credentials (user_id, password_hash, hash_algo)
SELECT u.user_id, '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'BCRYPT'
FROM users u
WHERE u.email = 'admin@baithak.com';
