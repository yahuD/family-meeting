-- V25: 号主归因码支持目标小程序（公众号合作推广复用到家晤）
-- 2026-09-18

ALTER TABLE fm_partner_sources
    ADD COLUMN target_apps VARCHAR(32) NOT NULL DEFAULT 'parent_type'
        COMMENT '目标小程序: parent_type=父母型格 / family_meeting=家晤 / both=两端共用'
    AFTER channel_type;
