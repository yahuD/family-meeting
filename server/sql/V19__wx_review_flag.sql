ALTER TABLE fm_users
    ADD COLUMN wx_review_flag TINYINT(1) NOT NULL DEFAULT 0
        COMMENT '疑似微信审核用户标记: 0=否, 1=是';
