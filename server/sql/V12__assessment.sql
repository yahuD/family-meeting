-- V12: 育儿风格探索（养育方式自测）
-- 测评结果表：每次提交插入一行，最新结果以 id 最大者为准

CREATE TABLE IF NOT EXISTS fm_assessment_results (
    id                 BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id            BIGINT NOT NULL COMMENT '用户ID',
    assessment_type    VARCHAR(32) NOT NULL DEFAULT 'parenting_style' COMMENT '测评类型',
    assessment_version INT NOT NULL DEFAULT 1 COMMENT '题库版本号',
    answers_json       JSON NOT NULL COMMENT '答案明细 [{questionId,optionKey,style}]',
    scores_json        JSON NOT NULL COMMENT '四型得分 {"authoritative":6,...}',
    primary_style      VARCHAR(32) NOT NULL COMMENT '主导风格',
    secondary_style    VARCHAR(32) DEFAULT NULL COMMENT '次要风格',
    created_at         DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '完成时间',
    INDEX idx_user_type (user_id, assessment_type, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户自助测评结果';
