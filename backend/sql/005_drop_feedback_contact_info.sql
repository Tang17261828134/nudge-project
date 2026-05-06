-- 迁移：删除 user_feedback 表的 contact_info 列
ALTER TABLE user_feedback DROP COLUMN contact_info;
