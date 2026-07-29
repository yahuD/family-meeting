-- V18: 风格日记持久化表
-- 将 AI 生成的每周风格日记叙事文本落 MySQL，支持历史回顾与季度趋势对比

CREATE TABLE IF NOT EXISTS fm_style_diary (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT       NOT NULL COMMENT '用户ID',
    week_start  DATE         NOT NULL COMMENT '周起始日期（周一）',
    diary_text  TEXT         COMMENT 'AI 生成的风格日记叙事文本',
    total_scenes      INT   DEFAULT 0 COMMENT '本周场景训练次数',
    total_collections INT   DEFAULT 0 COMMENT '累计收藏策略数',
    tried_strategies  INT   DEFAULT 0 COMMENT '已尝试策略数',
    created_at  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '首次生成时间',
    updated_at  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
    UNIQUE KEY uk_user_week (user_id, week_start)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='风格日记周报';
