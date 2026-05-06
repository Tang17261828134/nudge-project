-- 头像存储表 + 默认头像预置 + users表改用外键
-- 执行方式: mysql -u root -p nudge < 003_avatar_images.sql

CREATE TABLE IF NOT EXISTS `avatar_images` (
    `id`         BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    `data_uri`   MEDIUMTEXT  NOT NULL                 COMMENT 'base64 PNG data URI',
    `created_at` DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='头像图片表';

-- 默认头像由后端 AvatarController 启动时自动生成并插入，无需手动插入

-- users表: 新增外键列 avatar_image_id，删除旧列 avatar_url
ALTER TABLE `users` ADD COLUMN `avatar_image_id` BIGINT DEFAULT NULL COMMENT '头像图片ID' AFTER `phone`;
ALTER TABLE `users` DROP COLUMN `avatar_url`;
DELETE FROM avatar_images WHERE user_id IS NULL;