-- =====================================================
-- Migration V12: Add User Custom Permissions Setup
-- Enables dynamic, fine-grained access control beyond roles.
-- =====================================================

CREATE TABLE IF NOT EXISTS user_permissions (
    user_id INT NOT NULL,
    permission_name VARCHAR(100) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    UNIQUE KEY uk_user_permission (user_id, permission_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
