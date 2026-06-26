-- =====================================================
-- 家晤 (Family Meeting) V6 AI 记忆系统
-- 日期: 2026-06-26
-- =====================================================

-- 1. 为对话增加模式字段（记录对话针对的孩子）
ALTER TABLE fm_conversations
    ADD COLUMN child_name VARCHAR(50) DEFAULT NULL COMMENT '对话针对的孩子姓名，NULL表示通用模式';

-- 2. AI 用户画像表
CREATE TABLE IF NOT EXISTS ai_user_profile (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id         BIGINT NOT NULL UNIQUE COMMENT '用户ID',
    profile_json    JSON NOT NULL COMMENT '用户画像JSON',
    version         INT DEFAULT 1 COMMENT '画像版本号',
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI用户画像表，存储从对话中自动提取的用户信息';
