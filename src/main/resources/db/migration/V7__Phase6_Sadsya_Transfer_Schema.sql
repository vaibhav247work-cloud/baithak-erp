-- =====================================================
-- Phase 6: Sadsya & Transfer History Schema Migration
-- Tables: sadsya, sadsya_transfer_history
-- =====================================================

-- --------------------------------------------------
-- 1. SADSYA (extends users via Table-Per-Subclass)
-- --------------------------------------------------
CREATE TABLE sadsya (
    sadsya_id INT PRIMARY KEY,
    sadsya_no VARCHAR(50) NOT NULL UNIQUE,
    baithak_id INT NOT NULL,
    gender ENUM('male', 'female') NOT NULL,
    date_of_birth DATE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by INT,
    updated_by INT,

    FOREIGN KEY (sadsya_id) REFERENCES users(user_id),
    FOREIGN KEY (baithak_id) REFERENCES baithak(baithak_id),
    FOREIGN KEY (created_by) REFERENCES users(user_id),
    FOREIGN KEY (updated_by) REFERENCES users(user_id),
    INDEX idx_sadsya_no (sadsya_no),
    INDEX idx_sadsya_baithak (baithak_id),
    INDEX idx_sadsya_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------
-- 2. SADSYA_TRANSFER_HISTORY
-- --------------------------------------------------
CREATE TABLE sadsya_transfer_history (
    transfer_id INT AUTO_INCREMENT PRIMARY KEY,
    sadsya_id INT NOT NULL,
    from_baithak_id INT NOT NULL,
    to_baithak_id INT NOT NULL,
    transfer_date DATE NOT NULL,
    reason VARCHAR(255),
    transferred_by INT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (sadsya_id) REFERENCES sadsya(sadsya_id),
    FOREIGN KEY (from_baithak_id) REFERENCES baithak(baithak_id),
    FOREIGN KEY (to_baithak_id) REFERENCES baithak(baithak_id),
    FOREIGN KEY (transferred_by) REFERENCES users(user_id),
    INDEX idx_transfer_sadsya (sadsya_id),
    INDEX idx_transfer_date (transfer_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
