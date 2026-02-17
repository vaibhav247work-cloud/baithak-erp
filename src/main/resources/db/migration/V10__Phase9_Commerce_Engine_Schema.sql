-- =====================================================
-- Phase 9: Commerce Engine Schema Migration
-- 15+ tables for the full commerce lifecycle
-- =====================================================

-- --------------------------------------------------
-- 1. VENDORS
-- --------------------------------------------------
CREATE TABLE vendors (
    vendor_id INT AUTO_INCREMENT PRIMARY KEY,
    vendor_name VARCHAR(150) NOT NULL,
    contact_person VARCHAR(100),
    email VARCHAR(100),
    mobile VARCHAR(20),
    address TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by INT,
    updated_by INT,

    FOREIGN KEY (created_by) REFERENCES users(user_id),
    FOREIGN KEY (updated_by) REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------
-- 2. INVENTORY_ITEMS
-- --------------------------------------------------
CREATE TABLE inventory_items (
    item_id INT AUTO_INCREMENT PRIMARY KEY,
    item_name VARCHAR(150) NOT NULL,
    item_code VARCHAR(50) UNIQUE,
    item_type ENUM('STOCK','SPECIAL') NOT NULL DEFAULT 'STOCK',
    category VARCHAR(100),
    unit VARCHAR(30) DEFAULT 'PCS',
    sadsya_price DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    vendor_price DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    quantity_on_hand INT NOT NULL DEFAULT 0,
    reorder_level INT DEFAULT 0,
    vendor_id INT,
    requires_advance BOOLEAN NOT NULL DEFAULT FALSE,
    advance_percentage DECIMAL(5,2) DEFAULT 0.00,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by INT,
    updated_by INT,

    FOREIGN KEY (vendor_id) REFERENCES vendors(vendor_id),
    FOREIGN KEY (created_by) REFERENCES users(user_id),
    FOREIGN KEY (updated_by) REFERENCES users(user_id),
    INDEX idx_inv_item_type (item_type),
    INDEX idx_inv_item_code (item_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------
-- 3. INVENTORY_LEDGER (audit trail for stock changes)
-- --------------------------------------------------
CREATE TABLE inventory_ledger (
    ledger_id INT AUTO_INCREMENT PRIMARY KEY,
    item_id INT NOT NULL,
    transaction_type ENUM('PURCHASE','ISSUE','ADJUSTMENT','RETURN') NOT NULL,
    reference_type VARCHAR(50),
    reference_id INT,
    quantity INT NOT NULL,
    balance_after INT NOT NULL,
    notes VARCHAR(255),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by INT,

    FOREIGN KEY (item_id) REFERENCES inventory_items(item_id),
    FOREIGN KEY (created_by) REFERENCES users(user_id),
    INDEX idx_ledger_item (item_id),
    INDEX idx_ledger_date (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------
-- 4. BAITHAK_CREDIT_LIMITS
-- --------------------------------------------------
CREATE TABLE baithak_credit_limits (
    credit_limit_id INT AUTO_INCREMENT PRIMARY KEY,
    baithak_id INT NOT NULL UNIQUE,
    credit_limit DECIMAL(14,2) NOT NULL DEFAULT 0.00,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by INT,

    FOREIGN KEY (baithak_id) REFERENCES baithak(baithak_id),
    FOREIGN KEY (updated_by) REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------
-- 5. BAITHAK_REQUESTS
-- --------------------------------------------------
CREATE TABLE baithak_requests (
    request_id INT AUTO_INCREMENT PRIMARY KEY,
    baithak_id INT NOT NULL,
    raised_by_sadsya_id INT NOT NULL,
    status ENUM('ORDER_RECEIVED','PROCESSING','READY','PARTIALLY_DELIVERED','DELIVERED','CANCELLED') NOT NULL DEFAULT 'ORDER_RECEIVED',
    remarks TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by INT,
    updated_by INT,

    FOREIGN KEY (baithak_id) REFERENCES baithak(baithak_id),
    FOREIGN KEY (raised_by_sadsya_id) REFERENCES sadsya(sadsya_id),
    FOREIGN KEY (created_by) REFERENCES users(user_id),
    FOREIGN KEY (updated_by) REFERENCES users(user_id),
    INDEX idx_request_baithak (baithak_id),
    INDEX idx_request_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------
-- 6. BAITHAK_REQUEST_ITEMS
-- --------------------------------------------------
CREATE TABLE baithak_request_items (
    request_item_id INT AUTO_INCREMENT PRIMARY KEY,
    request_id INT NOT NULL,
    item_id INT NOT NULL,
    requested_quantity INT NOT NULL,
    allocated_quantity INT NOT NULL DEFAULT 0,
    delivered_quantity INT NOT NULL DEFAULT 0,
    vendor_status ENUM('PENDING','CONFIRMED','REJECTED') DEFAULT NULL,
    status ENUM('PENDING','ALLOCATED','PARTIALLY_DELIVERED','DELIVERED','CANCELLED') NOT NULL DEFAULT 'PENDING',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (request_id) REFERENCES baithak_requests(request_id),
    FOREIGN KEY (item_id) REFERENCES inventory_items(item_id),
    INDEX idx_req_item_request (request_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------
-- 7. BAITHAK_ALLOCATIONS
-- --------------------------------------------------
CREATE TABLE baithak_allocations (
    allocation_id INT AUTO_INCREMENT PRIMARY KEY,
    request_item_id INT NOT NULL,
    quantity INT NOT NULL,
    allocated_by INT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (request_item_id) REFERENCES baithak_request_items(request_item_id),
    FOREIGN KEY (allocated_by) REFERENCES users(user_id),
    INDEX idx_alloc_req_item (request_item_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------
-- 8. BAITHAK_DELIVERIES
-- --------------------------------------------------
CREATE TABLE baithak_deliveries (
    delivery_id INT AUTO_INCREMENT PRIMARY KEY,
    request_id INT NOT NULL,
    status ENUM('CREATED','IN_TRANSIT','DELIVERED','CANCELLED') NOT NULL DEFAULT 'CREATED',
    delivery_date DATE,
    remarks VARCHAR(255),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by INT,
    updated_by INT,

    FOREIGN KEY (request_id) REFERENCES baithak_requests(request_id),
    FOREIGN KEY (created_by) REFERENCES users(user_id),
    FOREIGN KEY (updated_by) REFERENCES users(user_id),
    INDEX idx_delivery_request (request_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------
-- 9. BAITHAK_DELIVERY_ITEMS
-- --------------------------------------------------
CREATE TABLE baithak_delivery_items (
    delivery_item_id INT AUTO_INCREMENT PRIMARY KEY,
    delivery_id INT NOT NULL,
    request_item_id INT NOT NULL,
    item_id INT NOT NULL,
    quantity INT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (delivery_id) REFERENCES baithak_deliveries(delivery_id),
    FOREIGN KEY (request_item_id) REFERENCES baithak_request_items(request_item_id),
    FOREIGN KEY (item_id) REFERENCES inventory_items(item_id),
    UNIQUE KEY uk_delivery_req_item (delivery_id, request_item_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------
-- 10. BAITHAK_BILLS
-- --------------------------------------------------
CREATE TABLE baithak_bills (
    bill_id INT AUTO_INCREMENT PRIMARY KEY,
    baithak_id INT NOT NULL,
    bill_number VARCHAR(50) NOT NULL UNIQUE,
    delivery_id INT,
    total_amount DECIMAL(14,2) NOT NULL DEFAULT 0.00,
    paid_amount DECIMAL(14,2) NOT NULL DEFAULT 0.00,
    status ENUM('GENERATED','PARTIALLY_PAID','PAID','CANCELLED') NOT NULL DEFAULT 'GENERATED',
    bill_date DATE NOT NULL,
    due_date DATE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by INT,
    updated_by INT,

    FOREIGN KEY (baithak_id) REFERENCES baithak(baithak_id),
    FOREIGN KEY (delivery_id) REFERENCES baithak_deliveries(delivery_id),
    FOREIGN KEY (created_by) REFERENCES users(user_id),
    FOREIGN KEY (updated_by) REFERENCES users(user_id),
    INDEX idx_bill_baithak (baithak_id),
    INDEX idx_bill_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------
-- 11. BAITHAK_BILL_ITEMS
-- --------------------------------------------------
CREATE TABLE baithak_bill_items (
    bill_item_id INT AUTO_INCREMENT PRIMARY KEY,
    bill_id INT NOT NULL,
    item_id INT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(12,2) NOT NULL,
    total_price DECIMAL(14,2) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (bill_id) REFERENCES baithak_bills(bill_id),
    FOREIGN KEY (item_id) REFERENCES inventory_items(item_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------
-- 12. BAITHAK_BILL_PAYMENTS
-- --------------------------------------------------
CREATE TABLE baithak_bill_payments (
    payment_id INT AUTO_INCREMENT PRIMARY KEY,
    bill_id INT NOT NULL,
    amount DECIMAL(14,2) NOT NULL,
    payment_mode ENUM('CASH','UPI','BANK_TRANSFER','CHEQUE','OTHER') NOT NULL,
    reference_note VARCHAR(255),
    payment_date DATE NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by INT,

    FOREIGN KEY (bill_id) REFERENCES baithak_bills(bill_id),
    FOREIGN KEY (created_by) REFERENCES users(user_id),
    INDEX idx_payment_bill (bill_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------
-- 13. BAITHAK_ADVANCE_PAYMENTS
-- --------------------------------------------------
CREATE TABLE baithak_advance_payments (
    advance_id INT AUTO_INCREMENT PRIMARY KEY,
    request_item_id INT NOT NULL,
    baithak_id INT NOT NULL,
    amount DECIMAL(14,2) NOT NULL,
    payment_mode ENUM('CASH','UPI','BANK_TRANSFER','CHEQUE','OTHER') NOT NULL,
    reference_note VARCHAR(255),
    payment_date DATE NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by INT,

    FOREIGN KEY (request_item_id) REFERENCES baithak_request_items(request_item_id),
    FOREIGN KEY (baithak_id) REFERENCES baithak(baithak_id),
    FOREIGN KEY (created_by) REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------
-- 14. PURCHASE_ORDERS
-- --------------------------------------------------
CREATE TABLE purchase_orders (
    po_id INT AUTO_INCREMENT PRIMARY KEY,
    vendor_id INT NOT NULL,
    status ENUM('CREATED','APPROVED','ORDERED','RECEIVED','CANCELLED') NOT NULL DEFAULT 'CREATED',
    total_amount DECIMAL(14,2) NOT NULL DEFAULT 0.00,
    order_date DATE,
    expected_delivery_date DATE,
    remarks VARCHAR(255),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by INT,
    updated_by INT,

    FOREIGN KEY (vendor_id) REFERENCES vendors(vendor_id),
    FOREIGN KEY (created_by) REFERENCES users(user_id),
    FOREIGN KEY (updated_by) REFERENCES users(user_id),
    INDEX idx_po_vendor (vendor_id),
    INDEX idx_po_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------
-- 15. PURCHASE_ORDER_ITEMS
-- --------------------------------------------------
CREATE TABLE purchase_order_items (
    po_item_id INT AUTO_INCREMENT PRIMARY KEY,
    po_id INT NOT NULL,
    item_id INT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(12,2) NOT NULL,
    total_price DECIMAL(14,2) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (po_id) REFERENCES purchase_orders(po_id),
    FOREIGN KEY (item_id) REFERENCES inventory_items(item_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------
-- 16. VENDOR_BILLS
-- --------------------------------------------------
CREATE TABLE vendor_bills (
    vendor_bill_id INT AUTO_INCREMENT PRIMARY KEY,
    po_id INT NOT NULL,
    vendor_id INT NOT NULL,
    bill_number VARCHAR(50),
    total_amount DECIMAL(14,2) NOT NULL DEFAULT 0.00,
    paid_amount DECIMAL(14,2) NOT NULL DEFAULT 0.00,
    status ENUM('PENDING','PARTIALLY_PAID','PAID') NOT NULL DEFAULT 'PENDING',
    bill_date DATE NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by INT,

    FOREIGN KEY (po_id) REFERENCES purchase_orders(po_id),
    FOREIGN KEY (vendor_id) REFERENCES vendors(vendor_id),
    FOREIGN KEY (created_by) REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------
-- 17. COMMUNICATION_LOGS
-- --------------------------------------------------
CREATE TABLE communication_logs (
    log_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    channel ENUM('WHATSAPP','EMAIL','SMS') NOT NULL,
    recipient VARCHAR(150),
    subject VARCHAR(255),
    body TEXT,
    status ENUM('SENT','FAILED','PENDING') NOT NULL DEFAULT 'PENDING',
    reference_type VARCHAR(50),
    reference_id INT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id) REFERENCES users(user_id),
    INDEX idx_comm_user (user_id),
    INDEX idx_comm_channel (channel)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------
-- 18. NOTIFICATIONS
-- --------------------------------------------------
CREATE TABLE notifications (
    notification_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    title VARCHAR(255) NOT NULL,
    message TEXT,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    reference_type VARCHAR(50),
    reference_id INT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id) REFERENCES users(user_id),
    INDEX idx_notif_user (user_id),
    INDEX idx_notif_read (is_read)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
