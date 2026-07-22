ALTER TABLE fm_users
    ADD COLUMN seed_status VARCHAR(20) DEFAULT NULL
        COMMENT '种子用户状态: NULL=未申请, applied=待审核, approved=已通过, rejected=已拒绝',
    ADD COLUMN seed_joined_at DATETIME DEFAULT NULL
        COMMENT '成为种子用户的时间（审核通过时写入）',
    ADD COLUMN seed_application_note VARCHAR(500) DEFAULT NULL
        COMMENT '申请理由（非必填）',
    ADD COLUMN last_login_at DATETIME DEFAULT NULL
        COMMENT '最近一次微信登录时间';
