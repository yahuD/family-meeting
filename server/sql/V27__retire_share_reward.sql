-- ============================================================
-- V27: 分享奖励下线 + 每日对话限额调整（2026-12-15）
-- ============================================================
-- 背景：分享奖励闭环从未接通（小程序端未调用 /v1/shares/record），
--       产品决策整体下线该功能，改为直接放宽每日对话限额。
--
-- 本脚本只改配置，不动表结构：
--   1) 删除分享奖励配置项 familymeeting.share.rewardCount
--   2) 每日对话限额由 2 调整为 5（0 = 不限制）
--
-- 保留不动的对象（代码已不再读写，表结构删除留待后续版本）：
--   - fm_users.share_count / last_share_date / last_share_reward 三列
--   - fm_saved_insights 表（收藏洞察停写保留）
--
-- 幂等性：可重复执行；同时适用于全新库（ry_20260417.sql → V2 → ... → V27）
--         与已执行过 V3 的存量生产库。
-- 执行顺序：与代码部署无强依赖——
--   先执行本脚本：旧 JAR 的 getShareRewardCount() 读不到配置会回落默认 5，行为可控；
--   先部署新 JAR：新 JAR 已不再读 share.rewardCount，限额缺行时用 DEFAULT_DAILY_LIMIT=5 兜底。
--   建议部署后立即执行，避免配置项长期悬空。
-- ============================================================

-- 1. 删除分享奖励配置（存量库可能不存在，DELETE 天然幂等）
DELETE FROM sys_config WHERE config_key = 'familymeeting.share.rewardCount';

-- 2. 每日对话限额：2 → 5
UPDATE sys_config SET config_value = '5' WHERE config_key = 'familymeeting.chat.dailyLimit';

-- 3. 兜底：若存量库缺失该配置行则补一条（避免 UPDATE 影响 0 行导致限额回落默认值）
SET @daily_limit_exists := (
    SELECT COUNT(*) FROM (
        SELECT 1 FROM sys_config WHERE config_key = 'familymeeting.chat.dailyLimit'
    ) AS t
);
INSERT INTO sys_config (config_name, config_key, config_value, config_type, create_by, create_time, remark)
SELECT '每日AI对话限制', 'familymeeting.chat.dailyLimit', '5', 'Y', 'admin', NOW(),
       '每个用户每天最多与AI对话的次数（含用户消息和AI回复），0为不限制'
FROM DUAL
WHERE @daily_limit_exists = 0;
