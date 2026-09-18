-- V24: 「今晚行动」微行动闭环（PRD: docs/parent-type/action-loop-prd.md v1.1）
-- 背景：断点1 microAction 零回流、断点2 行为数据不反哺 AI。
-- 部署顺序：先本 SQL 后 JAR（新代码引用新表）。回滚 = sys_config 关开关，不回滚表。

-- 1. 微行动表：每次场景训练成功生成反馈后 1:1 落一行（UNIQUE 幂等）
CREATE TABLE IF NOT EXISTS fm_micro_actions (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL COMMENT '用户ID',
  scenario_record_id BIGINT NOT NULL COMMENT '关联 fm_scenario_records.id（1:0..1 幂等）',
  scenario_id VARCHAR(64) NOT NULL COMMENT '场景ID快照',
  scenario_category VARCHAR(32) NOT NULL COMMENT '场景类别快照（注入分桶/雷达）',
  action_text VARCHAR(200) NOT NULL COMMENT 'microAction 快照（防反馈 JSON 后续变更）',
  action_source VARCHAR(32) NOT NULL DEFAULT 'scenario' COMMENT '来源，V1 仅 scenario',
  status VARCHAR(16) NOT NULL DEFAULT 'pending' COMMENT 'pending/done/not_done；missed 查询时派生不落库',
  reaction VARCHAR(16) NULL COMMENT 'effective/not_effective，仅 done 时有值',
  note VARCHAR(200) NULL COMMENT '可选一句话（乐观异步审核）',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '行动日 = DATE(created_at)',
  checked_at DATETIME NULL COMMENT '打卡时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_record (scenario_record_id),
  KEY idx_user_status_date (user_id, status, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='今晚行动微行动闭环';

-- 2. 埋点事件表（北极星从 0 到 1：测后回访/复测/分享，SQL 直查不做管理端页面）
CREATE TABLE IF NOT EXISTS fm_user_events (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NULL COMMENT '未登录为空',
  event VARCHAR(64) NOT NULL COMMENT '事件名：app_open/assessment_complete/result_share/...',
  props JSON NULL COMMENT '事件属性',
  app_source VARCHAR(32) NULL COMMENT 'family_meeting / parent_type（与 fm_users.app_source 同枚举）',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_event_created (event, created_at),
  KEY idx_user_event (user_id, event)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='小程序埋点事件';

-- 3. 配置开关
INSERT INTO sys_config (config_name, config_key, config_value, config_type, create_by, remark)
VALUES ('微行动闭环总开关', 'familymeeting.microAction.enabled', 'true', 'Y', 'admin',
        'false 时 choice 不建行、pending 返回 enabled:false、前端全隐藏（秒级回滚）');

INSERT INTO sys_config (config_name, config_key, config_value, config_type, create_by, remark)
VALUES ('雷达行动转化数据源', 'familymeeting.radar.actionConversion', 'tried', 'Y', 'admin',
        'tried=收藏手动标记 / checkin_first=真实打卡数据。切换条件见 PRD §7（上线默认 tried）');
