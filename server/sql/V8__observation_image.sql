-- 观察记录表增加照片字段
ALTER TABLE fm_child_observations
ADD COLUMN image_url VARCHAR(512) COMMENT '原图URL',
ADD COLUMN thumb_url VARCHAR(512) COMMENT '缩略图URL';
