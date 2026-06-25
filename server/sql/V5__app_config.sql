-- 小程序功能开关配置
INSERT INTO sys_config (config_name, config_key, config_value, config_type, create_by, create_time, remark)
VALUES ('AI对话功能开关', 'app.ai_chat_enabled', 'true', 'Y', 'admin', NOW(), '控制小程序首页"AI对话"菜单的显示/隐藏，用于审核时临时关闭');
