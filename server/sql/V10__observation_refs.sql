-- 消息↔观察引用关系表 (PRD P1-2)
CREATE TABLE IF NOT EXISTS fm_message_observation_refs (
    id               BIGINT PRIMARY KEY AUTO_INCREMENT,
    message_id       BIGINT NOT NULL,
    observation_id   BIGINT NOT NULL,
    created_at       DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_message (message_id),
    INDEX idx_observation (observation_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息观察引用关系表';
