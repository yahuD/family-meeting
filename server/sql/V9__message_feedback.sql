-- AI 消息反馈表 (PRD P0-1)
CREATE TABLE IF NOT EXISTS fm_message_feedback (
    id           BIGINT PRIMARY KEY AUTO_INCREMENT,
    message_id   BIGINT NOT NULL,
    user_id      BIGINT NOT NULL,
    feedback     VARCHAR(8) NOT NULL COMMENT 'positive / negative',
    reason       VARCHAR(64) NULL COMMENT '太笼统 / 不适用我的情况 / 建议不合适',
    created_at   DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_msg_user (message_id, user_id),
    INDEX idx_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI消息反馈表';
