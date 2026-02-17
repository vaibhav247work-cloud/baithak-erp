-- =====================================================
-- Phase 7: Type + Schedule + Session Schema Migration
-- Tables: type, baithak_schedules, baithak_sessions,
--         nirupankarte_session_attendance, session_staff_assignment
-- =====================================================

-- --------------------------------------------------
-- 1. TYPE (Male / Female categories for sessions)
-- --------------------------------------------------
CREATE TABLE type (
    type_id INT AUTO_INCREMENT PRIMARY KEY,
    type_name VARCHAR(50) NOT NULL UNIQUE,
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
-- 2. BAITHAK_SCHEDULES (recurring timetable entries)
-- --------------------------------------------------
CREATE TABLE baithak_schedules (
    schedule_id INT AUTO_INCREMENT PRIMARY KEY,
    baithak_id INT NOT NULL,
    type_id INT NOT NULL,
    day_of_week ENUM('MONDAY','TUESDAY','WEDNESDAY','THURSDAY','FRIDAY','SATURDAY','SUNDAY') NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by INT,
    updated_by INT,

    FOREIGN KEY (baithak_id) REFERENCES baithak(baithak_id),
    FOREIGN KEY (type_id) REFERENCES type(type_id),
    FOREIGN KEY (created_by) REFERENCES users(user_id),
    FOREIGN KEY (updated_by) REFERENCES users(user_id),
    INDEX idx_schedule_baithak (baithak_id),
    INDEX idx_schedule_day (day_of_week)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------
-- 3. BAITHAK_SESSIONS (actual session instances)
-- --------------------------------------------------
CREATE TABLE baithak_sessions (
    session_id INT AUTO_INCREMENT PRIMARY KEY,
    schedule_id INT NOT NULL,
    session_date DATE NOT NULL,
    topic VARCHAR(255),
    notes TEXT,
    status ENUM('SCHEDULED','COMPLETED','CANCELLED') NOT NULL DEFAULT 'SCHEDULED',
    primary_nirupankarte_id INT,
    substitute_nirupankarte_id INT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by INT,
    updated_by INT,

    FOREIGN KEY (schedule_id) REFERENCES baithak_schedules(schedule_id),
    FOREIGN KEY (primary_nirupankarte_id) REFERENCES nirupankarte(nirupankarte_id),
    FOREIGN KEY (substitute_nirupankarte_id) REFERENCES nirupankarte(nirupankarte_id),
    FOREIGN KEY (created_by) REFERENCES users(user_id),
    FOREIGN KEY (updated_by) REFERENCES users(user_id),
    UNIQUE KEY uk_session_schedule_date (schedule_id, session_date),
    INDEX idx_session_date (session_date),
    INDEX idx_session_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------
-- 4. NIRUPANKARTE_SESSION_ATTENDANCE
-- --------------------------------------------------
CREATE TABLE nirupankarte_session_attendance (
    attendance_id INT AUTO_INCREMENT PRIMARY KEY,
    session_id INT NOT NULL,
    nirupankarte_id INT NOT NULL,
    is_present BOOLEAN NOT NULL DEFAULT FALSE,
    role_type ENUM('PRIMARY','SUBSTITUTE') NOT NULL,
    remarks VARCHAR(255),
    marked_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    marked_by INT,

    FOREIGN KEY (session_id) REFERENCES baithak_sessions(session_id),
    FOREIGN KEY (nirupankarte_id) REFERENCES nirupankarte(nirupankarte_id),
    FOREIGN KEY (marked_by) REFERENCES users(user_id),
    UNIQUE KEY uk_attendance_session_nirupankarte (session_id, nirupankarte_id),
    INDEX idx_attendance_session (session_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------
-- 5. SESSION_STAFF_ASSIGNMENT
-- --------------------------------------------------
CREATE TABLE session_staff_assignment (
    assignment_id INT AUTO_INCREMENT PRIMARY KEY,
    session_id INT NOT NULL,
    staff_id INT NOT NULL,
    role_description VARCHAR(100),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by INT,

    FOREIGN KEY (session_id) REFERENCES baithak_sessions(session_id),
    FOREIGN KEY (staff_id) REFERENCES staff(staff_id),
    FOREIGN KEY (created_by) REFERENCES users(user_id),
    UNIQUE KEY uk_staff_session (session_id, staff_id),
    INDEX idx_staff_assignment_session (session_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
