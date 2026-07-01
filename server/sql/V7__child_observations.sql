-- 孩子观察记录表
-- 家长每日记录对孩子的观察（一句话），替代挑战打卡模式
CREATE TABLE IF NOT EXISTS fm_child_observations (
    id               BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id          BIGINT NOT NULL,
    child_profile_id BIGINT NULL,
    content          TEXT NOT NULL COMMENT '观察内容',
    mood             VARCHAR(16) NULL COMMENT '心情：开心/感动/担忧/生气/平常',
    observed_at      DATE NOT NULL COMMENT '观察日期',
    created_at       DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_observed (user_id, observed_at),
    INDEX idx_child_observed (child_profile_id, observed_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='孩子观察记录表';
