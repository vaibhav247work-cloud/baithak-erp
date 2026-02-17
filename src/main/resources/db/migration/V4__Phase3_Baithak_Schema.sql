-- =====================================================
-- Phase 3: Baithak Schema Migration
-- Tables: baithak
-- =====================================================

CREATE TABLE baithak (
    baithak_id INT AUTO_INCREMENT PRIMARY KEY,
    baithak_name VARCHAR(150) NOT NULL UNIQUE,
    baithak_type ENUM('MAIN', 'SUB_BAL') NOT NULL,
    approve_status ENUM('Pending', 'Approved', 'Rejected', 'Deactive') NOT NULL DEFAULT 'Pending',
    parent_baithak_id INT,
    baithakroom_id INT,
    mukhya_sadsya_name VARCHAR(150),
    contact_mobile VARCHAR(20),
    contact_email VARCHAR(255),
    registration_date DATE,
    total_male INT NOT NULL DEFAULT 0,
    total_female INT NOT NULL DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by INT,
    updated_by INT,

    FOREIGN KEY (parent_baithak_id) REFERENCES baithak(baithak_id),
    FOREIGN KEY (baithakroom_id) REFERENCES baithakrooms(baithakroom_id),
    FOREIGN KEY (created_by) REFERENCES users(user_id),
    FOREIGN KEY (updated_by) REFERENCES users(user_id),
    INDEX idx_baithak_name (baithak_name),
    INDEX idx_baithak_type (baithak_type),
    INDEX idx_baithak_status (approve_status),
    INDEX idx_baithak_parent (parent_baithak_id),
    INDEX idx_baithak_room (baithakroom_id),
    INDEX idx_baithak_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
