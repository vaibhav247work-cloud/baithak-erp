-- =====================================================
-- Phase 8: Infrastructure Management Schema Migration
-- Tables: infrastructure_categories, infrastructure_items,
--         baithakroom_infrastructure
-- =====================================================

-- --------------------------------------------------
-- 1. INFRASTRUCTURE_CATEGORIES (lookup table)
-- --------------------------------------------------
CREATE TABLE infrastructure_categories (
    category_id INT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by INT,
    updated_by INT,

    FOREIGN KEY (created_by) REFERENCES users(user_id),
    FOREIGN KEY (updated_by) REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------
-- 2. INFRASTRUCTURE_ITEMS (items within a category)
-- --------------------------------------------------
CREATE TABLE infrastructure_items (
    item_id INT AUTO_INCREMENT PRIMARY KEY,
    category_id INT NOT NULL,
    item_name VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by INT,
    updated_by INT,

    FOREIGN KEY (category_id) REFERENCES infrastructure_categories(category_id),
    FOREIGN KEY (created_by) REFERENCES users(user_id),
    FOREIGN KEY (updated_by) REFERENCES users(user_id),
    UNIQUE KEY uk_item_category (item_name, category_id),
    INDEX idx_item_category (category_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------
-- 3. BAITHAKROOM_INFRASTRUCTURE (room ↔ item assignment)
-- --------------------------------------------------
CREATE TABLE baithakroom_infrastructure (
    infra_id INT AUTO_INCREMENT PRIMARY KEY,
    baithakroom_id INT NOT NULL,
    item_id INT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    condition_status VARCHAR(50) DEFAULT 'GOOD',
    notes VARCHAR(255),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by INT,
    updated_by INT,

    FOREIGN KEY (baithakroom_id) REFERENCES baithakrooms(baithakroom_id) ON DELETE CASCADE,
    FOREIGN KEY (item_id) REFERENCES infrastructure_items(item_id),
    FOREIGN KEY (created_by) REFERENCES users(user_id),
    FOREIGN KEY (updated_by) REFERENCES users(user_id),
    UNIQUE KEY uk_room_item (baithakroom_id, item_id),
    INDEX idx_infra_room (baithakroom_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
