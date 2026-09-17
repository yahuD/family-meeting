-- V23: 画像提取可观测性 + 对话失败留痕
-- 背景：生产诊断发现画像提取失败完全静默（只写 log），
--       且"无法生成"类失败发生在消息落库前、DB 零痕迹。

-- 1. ai_user_profile 增加最近一次提取状态
ALTER TABLE ai_user_profile
  ADD COLUMN last_extract_status VARCHAR(20) NULL COMMENT '最近提取状态: success/empty/invalid_json/api_error/error',
  ADD COLUMN last_extract_at DATETIME NULL COMMENT '最近一次提取时间',
  ADD COLUMN last_extract_error VARCHAR(500) NULL COMMENT '失败原因（仅失败时有值）';

-- 2. 对话失败留痕表（记录消息持久化之前的失败）
CREATE TABLE IF NOT EXISTS fm_chat_failures (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL COMMENT '用户ID',
  scenario_id INT NULL COMMENT '场景卡ID（场景卡对话时有值）',
  child_age INT NULL COMMENT '请求携带的孩子年龄',
  stage VARCHAR(40) NOT NULL COMMENT '失败阶段: ai_api_mock/ai_api_fallback/stream_dispatch/send_unhandled',
  error VARCHAR(1000) NULL COMMENT '错误摘要',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_user (user_id),
  KEY idx_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI对话失败留痕';
