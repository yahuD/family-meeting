-- V26: 父母型格小程序下线（2026-11-30）
-- 表与历史数据保留，仅收敛号主目标端、清理父母型格专属配置。
-- 部署顺序：先执行本 SQL，再部署新 JAR。
-- 回滚：用迁移前备份恢复 fm_partner_sources / sys_config。

UPDATE fm_partner_sources
   SET target_apps = 'family_meeting'
 WHERE target_apps IS NULL
    OR target_apps IN ('parent_type', 'both');

ALTER TABLE fm_partner_sources
  MODIFY COLUMN target_apps VARCHAR(32) NOT NULL DEFAULT 'family_meeting'
  COMMENT '目标小程序: family_meeting=家晤（parent_type/both 为历史值，已迁移）';

DELETE FROM sys_config
 WHERE config_key IN ('familymeeting.microAction.enabled',
                      'familymeeting.radar.actionConversion');