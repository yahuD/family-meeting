-- V22: 公众号合作号主归因映射表
-- 2026-08-20

CREATE TABLE IF NOT EXISTS fm_partner_sources (
    id            BIGINT PRIMARY KEY AUTO_INCREMENT,
    scene_code    VARCHAR(32) DEFAULT NULL COMMENT '形态B 小程序码 scene 短码，如 bd_001',
    ref_code      VARCHAR(32) DEFAULT NULL COMMENT '形态A 图文卡片 path query ref，如 pub_001',
    partner_name  VARCHAR(64) NOT NULL COMMENT '号主/公众号名称',
    channel_type  VARCHAR(16) NOT NULL DEFAULT 'both' COMMENT '合作形态: scene=仅小程序码 / ref=仅卡片 / both=两者',
    status        VARCHAR(16) NOT NULL DEFAULT 'active' COMMENT 'active=合作中 / paused=暂停 / ended=已结束',
    remark        VARCHAR(255) DEFAULT NULL COMMENT '备注/话题偏好',
    created_at    DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at    DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_scene_code (scene_code),
    UNIQUE KEY uk_ref_code (ref_code),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公众号合作号主归因映射';
