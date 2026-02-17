-- =====================================================
-- Phase 2: Baithakroom Schema Migration
-- Tables: baithakrooms
-- =====================================================

CREATE TABLE baithakrooms (
    baithakroom_id INT AUTO_INCREMENT PRIMARY KEY,
    room_name VARCHAR(150) NOT NULL,
    district VARCHAR(100) NOT NULL,
    village_city VARCHAR(100) NOT NULL,
    address VARCHAR(255),
    state VARCHAR(50),
    pincode VARCHAR(20),
    latitude DECIMAL(10, 8),
    longitude DECIMAL(11, 8),
    capacity INT,
    internet_type VARCHAR(50),
    internet_speed_mbps DECIMAL(6, 2),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by INT,
    updated_by INT,

    FOREIGN KEY (created_by) REFERENCES users(user_id),
    FOREIGN KEY (updated_by) REFERENCES users(user_id),
    INDEX idx_baithakrooms_district (district),
    INDEX idx_baithakrooms_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
