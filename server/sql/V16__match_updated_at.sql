-- V16: fm_match_records 添加 updated_at 字段（用于追踪更新时间及过期清理）
-- 2026-07-22

ALTER TABLE fm_match_records
    ADD COLUMN updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
        COMMENT '最后更新时间';

-- 为已存在的记录填充默认值
UPDATE fm_match_records SET updated_at = COALESCE(matched_at, created_at) WHERE updated_at IS NULL;
