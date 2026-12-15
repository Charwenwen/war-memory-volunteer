CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(64) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    display_name VARCHAR(100) NOT NULL,
    role VARCHAR(24) NOT NULL,
    contact VARCHAR(160),
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS auth_sessions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    token CHAR(36) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_session_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_session_token (token),
    INDEX idx_session_expiry (expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS volunteer_activities (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(180) NOT NULL,
    summary VARCHAR(500) NOT NULL,
    description TEXT NOT NULL,
    location VARCHAR(200) NOT NULL,
    theme VARCHAR(40) NOT NULL DEFAULT 'MEMORY',
    start_at DATETIME(6) NOT NULL,
    end_at DATETIME(6) NOT NULL,
    organizer_id BIGINT NOT NULL,
    status VARCHAR(30) NOT NULL,
    admin_note VARCHAR(500),
    reviewed_by BIGINT,
    reviewed_at DATETIME(6),
    created_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_activity_organizer FOREIGN KEY (organizer_id) REFERENCES users(id),
    CONSTRAINT fk_activity_reviewer FOREIGN KEY (reviewed_by) REFERENCES users(id),
    INDEX idx_activity_status (status),
    INDEX idx_activity_dates (start_at, end_at),
    INDEX idx_activity_organizer (organizer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS activity_applications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    activity_id BIGINT NOT NULL,
    volunteer_id BIGINT NOT NULL,
    note VARCHAR(500),
    status VARCHAR(30) NOT NULL,
    organizer_note VARCHAR(500),
    created_at DATETIME(6) NOT NULL,
    reviewed_at DATETIME(6),
    CONSTRAINT fk_application_activity FOREIGN KEY (activity_id) REFERENCES volunteer_activities(id) ON DELETE CASCADE,
    CONSTRAINT fk_application_volunteer FOREIGN KEY (volunteer_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY uk_activity_volunteer (activity_id, volunteer_id),
    INDEX idx_application_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS activity_submissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    activity_id BIGINT NOT NULL,
    volunteer_id BIGINT NOT NULL,
    comment_text TEXT,
    image_path VARCHAR(320),
    original_filename VARCHAR(255),
    status VARCHAR(30) NOT NULL,
    organizer_note VARCHAR(500),
    reviewed_by BIGINT,
    created_at DATETIME(6) NOT NULL,
    reviewed_at DATETIME(6),
    CONSTRAINT fk_submission_activity FOREIGN KEY (activity_id) REFERENCES volunteer_activities(id) ON DELETE CASCADE,
    CONSTRAINT fk_submission_volunteer FOREIGN KEY (volunteer_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_submission_reviewer FOREIGN KEY (reviewed_by) REFERENCES users(id),
    INDEX idx_submission_activity_status (activity_id, status),
    INDEX idx_submission_volunteer (volunteer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
