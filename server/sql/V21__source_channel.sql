-- V21: fm_users 增加 source_channel，记录公众号合作归因来源
-- 2026-08-20

ALTER TABLE fm_users
    ADD COLUMN source_channel VARCHAR(32) DEFAULT NULL
        COMMENT '注册来源渠道: poster=海报默认, bd_001..=公众号小程序码scene, pub_001..=公众号图文卡片ref, NULL=自然/未知';

ALTER TABLE fm_users
    ADD INDEX idx_source_channel (source_channel);
