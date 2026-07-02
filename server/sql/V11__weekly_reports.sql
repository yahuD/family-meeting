-- 成长周报表 (PRD P1-1)
CREATE TABLE IF NOT EXISTS fm_weekly_reports (
    id            BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id       BIGINT NOT NULL,
    week_start    DATE NOT NULL,
    week_end      DATE NOT NULL,
    keywords      JSON NULL COMMENT '["情绪管理","学习习惯"]',
    concerns_summary TEXT NULL COMMENT '你关注了什么',
    observations_summary TEXT NULL COMMENT '你观察到了什么',
    ai_insight    TEXT NULL COMMENT 'AI的观察',
    weekly_tip    TEXT NULL COMMENT '下周一个小建议',
    full_content  TEXT NULL COMMENT '完整周报文本（用于分享）',
    activity_count INT DEFAULT 0 COMMENT '本周活动记录数',
    status        VARCHAR(20) DEFAULT 'READY' COMMENT 'PENDING|READY|FAILED',
    is_manual     TINYINT DEFAULT 0 COMMENT '0=自动生成 1=手动触发',
    created_at    DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_week (user_id, week_start),
    INDEX idx_user_created (user_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成长周报表';
