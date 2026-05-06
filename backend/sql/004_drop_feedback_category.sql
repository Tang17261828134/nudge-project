-- 迁移：删除 user_feedback 表的 category 列
-- 执行前请备份数据库
ALTER TABLE user_feedback DROP COLUMN category;
