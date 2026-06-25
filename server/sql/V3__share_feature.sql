-- =====================================================
-- 家晤 (Family Meeting) V3 分享功能
-- 日期: 2026-06-25
-- =====================================================

-- fm_users 增加分享相关字段
ALTER TABLE fm_users
    ADD COLUMN share_count      INT DEFAULT 0      COMMENT '累计分享次数',
    ADD COLUMN last_share_date  DATE DEFAULT NULL   COMMENT '最近一次分享日期';

-- 分享奖励次数系统配置
INSERT INTO sys_config (config_name, config_key, config_value, config_type, create_by)
VALUES ('每日分享奖励对话次数', 'familymeeting.share.rewardCount', '5', 'Y', 'admin')
ON DUPLICATE KEY UPDATE config_value = '5';
