-- V17: 添加 unionid 索引，优化跨小程序用户匹配查询
ALTER TABLE fm_users ADD INDEX idx_unionid (unionid);