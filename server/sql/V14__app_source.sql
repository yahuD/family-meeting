-- ============================================================
-- V14: fm_users 增加 app_source 字段，区分用户来源小程序
-- ============================================================
ALTER TABLE fm_users
    ADD COLUMN app_source VARCHAR(32) DEFAULT 'family_meeting' COMMENT '用户来源: family_meeting=家晤, parent_type=父母型格';

-- 已有用户默认属于家晤，无需回填
