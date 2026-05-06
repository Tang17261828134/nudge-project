-- 将 avatar_url 从 VARCHAR(512) 扩展为 MEDIUMTEXT，以支持 base64 图片
ALTER TABLE `users` MODIFY COLUMN `avatar_url` MEDIUMTEXT NOT NULL COMMENT '头像URL（支持 http/https URL 或 data: URL base64图片）';
