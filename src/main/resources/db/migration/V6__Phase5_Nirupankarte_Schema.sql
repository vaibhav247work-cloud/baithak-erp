-- =====================================================
-- Phase 5: Nirupankarte (Teacher) Schema Migration
-- Tables: nirupankarte
-- =====================================================

CREATE TABLE nirupankarte (
    nirupankarte_id INT PRIMARY KEY,
    lecture_roll VARCHAR(50) NOT NULL UNIQUE,
    specialization ENUM('male', 'female', 'both') NOT NULL,
    experience_years INT NOT NULL DEFAULT 0,
    qualification VARCHAR(255),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by INT,
    updated_by INT,

    FOREIGN KEY (nirupankarte_id) REFERENCES users(user_id),
    FOREIGN KEY (created_by) REFERENCES users(user_id),
    FOREIGN KEY (updated_by) REFERENCES users(user_id),
    INDEX idx_nirupankarte_roll (lecture_roll),
    INDEX idx_nirupankarte_spec (specialization),
    INDEX idx_nirupankarte_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
