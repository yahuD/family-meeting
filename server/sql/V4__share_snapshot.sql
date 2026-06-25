-- =====================================================
-- 家晤 (Family Meeting) V4 分享快照
-- 日期: 2026-06-25
-- =====================================================

-- fm_users 增加分享时奖励次数快照字段
ALTER TABLE fm_users
    ADD COLUMN last_share_reward INT DEFAULT 0 COMMENT '最近一次分享时的奖励次数快照';
