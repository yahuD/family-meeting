SET NAMES utf8mb4;

-- =====================================================
-- 家晤 (Family Meeting) 应用数据表
-- 版本: V2
-- 日期: 2026-06-17
-- =====================================================

-- 用户表（扩展微信登录）
CREATE TABLE IF NOT EXISTS fm_users (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    openid      VARCHAR(64) NOT NULL UNIQUE,
    unionid     VARCHAR(64),
    nickname    VARCHAR(64),
    avatar_url  VARCHAR(512),
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='小程序用户表';

-- 孩子资料表
CREATE TABLE IF NOT EXISTS fm_child_profiles (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id     BIGINT NOT NULL,
    name        VARCHAR(32) NOT NULL,
    age         INT DEFAULT 0,
    gender      VARCHAR(10) DEFAULT NULL,
    avatar      VARCHAR(10) DEFAULT '👦',
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='孩子资料表';

-- 对话会话表
CREATE TABLE IF NOT EXISTS fm_conversations (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id         BIGINT NOT NULL,
    title           VARCHAR(128),
    last_message    TEXT,
    message_count   INT DEFAULT 0,
    is_deleted      TINYINT DEFAULT 0,
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='对话会话表';

-- 消息表
CREATE TABLE IF NOT EXISTS fm_messages (
    id                BIGINT PRIMARY KEY AUTO_INCREMENT,
    conversation_id   BIGINT NOT NULL,
    role              VARCHAR(16) NOT NULL,
    content           TEXT NOT NULL,
    content_type      VARCHAR(16) DEFAULT 'text',
    voice_url         VARCHAR(512),
    voice_duration    INT,
    tokens_used       INT DEFAULT 0,
    created_at        DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_conversation_id (conversation_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='对话消息表';

-- 收藏洞察表
CREATE TABLE IF NOT EXISTS fm_saved_insights (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id     BIGINT NOT NULL,
    message_id  BIGINT,
    content     TEXT NOT NULL,
    source      VARCHAR(128),
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏洞察表';

-- 挑战模板表
CREATE TABLE IF NOT EXISTS fm_challenge_templates (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    title           VARCHAR(64) NOT NULL,
    description     VARCHAR(256),
    category        VARCHAR(32),
    difficulty      VARCHAR(16) DEFAULT 'medium',
    age_range_min   INT DEFAULT 3,
    age_range_max   INT DEFAULT 18,
    sort_order      INT DEFAULT 0,
    status          VARCHAR(16) DEFAULT 'active',
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='挑战模板表';

-- 用户挑战表
CREATE TABLE IF NOT EXISTS fm_user_challenges (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id         BIGINT NOT NULL,
    template_id     BIGINT,
    title           VARCHAR(64) NOT NULL,
    week_start      DATE NOT NULL,
    week_end        DATE NOT NULL,
    total_days      INT DEFAULT 7,
    checked_days    INT DEFAULT 0,
    status          VARCHAR(16) DEFAULT 'active',
    ai_review       TEXT,
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_week_start (week_start)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户挑战表';

-- 每日打卡记录表
CREATE TABLE IF NOT EXISTS fm_challenge_checkins (
    id                  BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_challenge_id   BIGINT NOT NULL,
    user_id             BIGINT NOT NULL,
    checkin_date        DATE NOT NULL,
    completed           TINYINT DEFAULT 1,
    note                TEXT,
    note_type           VARCHAR(16) DEFAULT 'text',
    voice_url           VARCHAR(512),
    ai_encouragement    TEXT,
    created_at          DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_challenge_id (user_challenge_id),
    INDEX idx_user_id_date (user_id, checkin_date),
    UNIQUE KEY uk_challenge_date (user_challenge_id, checkin_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='挑战打卡记录表';

-- =====================================================
-- 预置挑战模板数据
-- =====================================================
INSERT INTO fm_challenge_templates (title, description, category, difficulty, sort_order) VALUES
('每日具体表扬', '每天给孩子一个具体的行为表扬（不是"你真棒"而是描述具体行为）', '沟通', 'easy', 1),
('不吼不叫', '本周每次想发火时，先深呼吸三次再说话', '情绪', 'medium', 2),
('专注陪伴', '每天放下手机，专注陪伴孩子至少 15 分钟', '习惯', 'easy', 3),
('每日倾听', '每天问孩子一个开放性问题，认真听 ta 的回答', '沟通', 'easy', 4),
('情绪命名', '当孩子有情绪时，帮 ta 说出情绪的名字（你看起来很生气/难过…）', '情绪', 'medium', 5),
('发现闪光点', '每天记录孩子做得好的三件事', '习惯', 'easy', 6),
('共情练习', '每次纠正孩子前，先说一句共情的话再表达期望', '沟通', 'medium', 7),
('睡前感恩', '睡前和孩子一起说一件今天感恩的事', '联结', 'easy', 8);
