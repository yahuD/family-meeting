-- ============================================================
-- 家晤 (Family Meeting) — 数据库初始化脚本
-- 仅在 docker-compose.yml 首次启动时执行
-- ============================================================

CREATE TABLE IF NOT EXISTS users (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    openid      VARCHAR(64) NOT NULL UNIQUE,
    unionid     VARCHAR(64),
    nickname    VARCHAR(64),
    avatar_url  VARCHAR(512),
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS families (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    name            VARCHAR(64) NOT NULL,
    invite_code     VARCHAR(8) NOT NULL UNIQUE,
    member_count    INT DEFAULT 1,
    creator_id      BIGINT NOT NULL,
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_invite_code (invite_code),
    INDEX idx_creator (creator_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS family_members (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    family_id   BIGINT NOT NULL,
    user_id     BIGINT NOT NULL,
    role        VARCHAR(16) DEFAULT 'member',
    member_role VARCHAR(32) DEFAULT 'other',
    name        VARCHAR(32),
    avatar_url  VARCHAR(512),
    points      INT DEFAULT 0,
    joined_at   DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_family (family_id),
    INDEX idx_user (user_id),
    UNIQUE KEY uk_family_user (family_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS meetings (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    family_id       BIGINT,
    title           VARCHAR(128) NOT NULL,
    description     TEXT,
    status          VARCHAR(16) DEFAULT 'pending',
    scheduled_time  DATETIME,
    start_time      DATETIME,
    end_time        DATETIME,
    creator_id      BIGINT NOT NULL,
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_family_status (family_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS activities (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    category    VARCHAR(32),
    title       VARCHAR(128) NOT NULL,
    description TEXT,
    points      INT DEFAULT 10,
    duration    VARCHAR(32),
    age_range   VARCHAR(32),
    family_count INT DEFAULT 0,
    status      VARCHAR(16) DEFAULT 'active',
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_category (category),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
