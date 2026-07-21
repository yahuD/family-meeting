-- V13: 父母型格 — 场景训练、策略收藏、双人匹配
-- 2026-07-21

-- 场景训练记录表
CREATE TABLE IF NOT EXISTS fm_scenario_records (
    id                 BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id            BIGINT NOT NULL COMMENT '用户ID',
    scenario_id        VARCHAR(64) NOT NULL COMMENT '场景标识',
    scenario_title     VARCHAR(255) NOT NULL COMMENT '场景标题',
    scenario_category  VARCHAR(32) NOT NULL COMMENT '类别: emotion/rule/study/habit/social/independence',
    selected_option    INT NOT NULL COMMENT '用户选择的选项索引 0/1/2',
    feedback_summary   TEXT COMMENT 'AI 一句话反馈',
    feedback_detail    TEXT COMMENT 'AI 手风琴展开详细反馈 JSON',
    age_bucket         VARCHAR(16) NOT NULL COMMENT '年龄段: 3-6/7-9/10-12',
    created_at         DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_scenario (user_id, scenario_id),
    INDEX idx_user_created (user_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='场景训练记录';

-- 策略收藏表
CREATE TABLE IF NOT EXISTS fm_strategy_collections (
    id                  BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id             BIGINT NOT NULL COMMENT '用户ID',
    scenario_record_id  BIGINT COMMENT '来源场景记录ID',
    strategy_title      VARCHAR(255) NOT NULL COMMENT '策略标题',
    strategy_content    TEXT NOT NULL COMMENT '策略内容',
    category            VARCHAR(32) NOT NULL COMMENT '分类',
    tried               TINYINT NOT NULL DEFAULT 0 COMMENT '0=未尝试 1=已尝试',
    created_at          DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_category (user_id, category),
    INDEX idx_user_tried (user_id, tried),
    INDEX idx_record (scenario_record_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='策略收藏';

-- 双人匹配记录表
CREATE TABLE IF NOT EXISTS fm_match_records (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    invite_code     VARCHAR(16) NOT NULL UNIQUE COMMENT '邀请码',
    user_a_id       BIGINT NOT NULL COMMENT '发起者用户ID',
    user_b_id       BIGINT COMMENT '受邀者用户ID',
    user_a_style    VARCHAR(32) COMMENT '发起者风格类型',
    user_b_style    VARCHAR(32) COMMENT '受邀者风格类型',
    match_report    TEXT COMMENT '匹配报告 JSON',
    status          VARCHAR(16) NOT NULL DEFAULT 'pending' COMMENT 'pending/matched/expired',
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    matched_at      DATETIME COMMENT '匹配时间',
    INDEX idx_invite_code (invite_code),
    INDEX idx_user_a (user_a_id),
    INDEX idx_user_b (user_b_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='双人匹配记录';
