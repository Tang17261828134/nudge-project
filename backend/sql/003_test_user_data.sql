-- ============================================================
-- Nudge 测试数据 - 用于功能测试的模拟用户和学习记录
-- 说明：包含 10 个测试用户及其完整的学习数据
-- 执行顺序：先执行 001_schema.sql → 002_seed_data.sql → 再执行本文件
-- 注意：002 中已插入了 admin 用户(id=1)，本文件的用户 id 从 2 开始
-- ============================================================
USE nudge;

-- ============================================================
-- 1. 测试用户（10个，密码均为明文，后续可改为加密）
-- type: 0=普通用户  1=管理员  2=超级管理员
-- phone: 未绑定手机号的用户设为 NULL（数据库允许多个NULL，UNIQUE约束不冲突）
-- 注意：admin(id=1) 已在 002_seed_data.sql 中创建
-- ============================================================
INSERT INTO `users` (`username`, `password`, `phone`, `type`) VALUES
('xiaoming',  '123456', '13800138001', 0),    -- id=2,  普通用户，活跃学习者
('lihua',     '123456', '13800138002', 0),    -- id=3,  普通用户，高级学习者
('daren',     '123456', '13800138003', 1),    -- id=4,  管理员，深度学习者
('yingyu',    '123456', NULL,          0),    -- id=5,  普通用户，新手（未绑定手机号）
('kaoyan',    '123456', '13800138005', 2),    -- id=6,  超级管理员，考研备考者
('zhangwei',  '123456', '13900139001', 0),    -- id=7,  普通用户，中等水平
('wangling',  '123456', '13900139002', 0),    -- id=8,  普通用户，刚开始学
('liuyang',   '123456', NULL,          1),    -- id=9,  管理员，未绑定手机
('chenxi',    '123456', '13900139004', 0),    -- id=10, 普通用户，坚持打卡
('sunhao',    '123456', NULL,          0);    -- id=11, 普通用户，断断续续学

-- ============================================================
-- 2. 用户个性化学习设置
-- daily_new_words: 每天想学多少个新词
-- preferred_accent: 发音偏好，us=美式 uk=英式
-- ============================================================
INSERT INTO `user_settings` (`user_id`, `daily_new_words`, `reminder_enabled`, `auto_play_audio`, `preferred_accent`) VALUES
(2,  30, 1, 1, 'us'),    -- 小明：每天30个新词，开启提醒，美式发音
(3,  50, 1, 1, 'uk'),    -- 李华：每天50个新词，英式发音
(4,  20, 0, 1, 'us'),    -- 达人：每天20个新词，关闭提醒
(5,  10, 1, 0, 'us'),    -- 新手：每天10个新词，关闭自动播放
(6,  40, 1, 1, 'uk'),    -- 考研：每天40个新词，英式发音
(7,  25, 1, 1, 'us'),    -- 张伟：每天25个新词
(8,  15, 0, 1, 'us'),    -- 王玲：每天15个新词
(9,  20, 1, 1, 'uk'),    -- 刘洋：每天20个新词
(10, 35, 1, 1, 'us'),    -- 晨曦：每天35个新词
(11, 10, 0, 0, 'us');    -- 孙浩：每天10个新词

-- ============================================================
-- 3. 用户选择词书
-- is_current=1 表示当前在学的词书
-- ============================================================
INSERT INTO `user_word_books` (`user_id`, `word_book_id`, `is_current`) VALUES
(2,  1, 1),    -- 小明正在学 CET-4
(3,  1, 1),    -- 李华正在学 CET-4
(4,  1, 1),    -- 达人正在学 CET-4
(5,  1, 1),    -- 新手正在学 CET-4
(6,  1, 1),    -- 考研正在学 CET-4
(7,  1, 1),    -- 张伟正在学 CET-4
(8,  1, 1),    -- 王玲正在学 CET-4
(9,  2, 1),    -- 刘洋正在学 CET-6
(10, 1, 1),    -- 晨曦正在学 CET-4
(11, 1, 1);    -- 孙浩正在学 CET-4

-- ============================================================
-- 4. 用户单词学习状态（SM-2 算法数据）
-- mastery_level: 0=新词  1=学习中  2=复习中  3=已掌握
-- easiness_factor: 易度因子，越高表示这个词对用户来说越简单
-- interval_days: SM-2 计算出的下次复习间隔天数
-- next_review_date: 下次应该复习的日期
-- ============================================================

-- ---- 用户2 (小明同学) ：活跃学习者，各阶段单词都有 ----
INSERT INTO `user_word_status` (`user_id`, `word_id`, `word_book_id`, `mastery_level`, `easiness_factor`, `interval_days`, `repetitions`, `next_review_date`, `last_review_date`, `total_reviews`, `correct_count`, `wrong_count`) VALUES
-- 已掌握的5个词 (mastery_level=3)：这些词已经记住了，复习间隔很长
(2, 1,  1, 3, 2.80, 30, 6, DATE_ADD(CURDATE(), INTERVAL 30 DAY), CURDATE(),                          8, 7, 1),
(2, 2,  1, 3, 2.90, 25, 5, DATE_ADD(CURDATE(), INTERVAL 25 DAY), CURDATE(),                          7, 7, 0),
(2, 3,  1, 3, 2.60, 20, 5, DATE_ADD(CURDATE(), INTERVAL 20 DAY), DATE_SUB(CURDATE(), INTERVAL 1 DAY), 6, 5, 1),
(2, 11, 1, 3, 2.70, 15, 4, DATE_ADD(CURDATE(), INTERVAL 15 DAY), DATE_SUB(CURDATE(), INTERVAL 2 DAY), 5, 5, 0),
(2, 15, 1, 3, 2.50, 10, 3, DATE_ADD(CURDATE(), INTERVAL 10 DAY), DATE_SUB(CURDATE(), INTERVAL 3 DAY), 4, 3, 1),
-- 复习中的4个词 (mastery_level=2)：正在巩固，间隔较短
(2, 4,  1, 2, 2.40, 7,  3, DATE_ADD(CURDATE(), INTERVAL 2 DAY),  DATE_SUB(CURDATE(), INTERVAL 5 DAY), 5, 4, 1),
(2, 5,  1, 2, 2.30, 4,  2, DATE_ADD(CURDATE(), INTERVAL 1 DAY),  DATE_SUB(CURDATE(), INTERVAL 3 DAY), 4, 3, 1),
(2, 6,  1, 2, 2.50, 6,  3, DATE_ADD(CURDATE(), INTERVAL 3 DAY),  DATE_SUB(CURDATE(), INTERVAL 3 DAY), 4, 4, 0),
(2, 12, 1, 2, 2.20, 3,  2, CURDATE(),                             DATE_SUB(CURDATE(), INTERVAL 3 DAY), 3, 2, 1),
-- 学习中的4个词 (mastery_level=1)：刚开始学，还不太熟
(2, 7,  1, 1, 2.10, 1, 1, CURDATE(),                              DATE_SUB(CURDATE(), INTERVAL 1 DAY), 2, 1, 1),
(2, 8,  1, 1, 2.00, 1, 1, DATE_ADD(CURDATE(), INTERVAL 1 DAY),   CURDATE(),                           2, 1, 1),
(2, 9,  1, 1, 2.50, 2, 1, DATE_ADD(CURDATE(), INTERVAL 2 DAY),   CURDATE(),                           1, 1, 0),
(2, 13, 1, 1, 1.80, 1, 0, CURDATE(),                              DATE_SUB(CURDATE(), INTERVAL 1 DAY), 2, 0, 2),
-- 新词7个 (mastery_level=0)：还没开始学
(2, 10, 1, 0, 2.50, 0, 0, NULL, NULL, 0, 0, 0),
(2, 14, 1, 0, 2.50, 0, 0, NULL, NULL, 0, 0, 0),
(2, 16, 1, 0, 2.50, 0, 0, NULL, NULL, 0, 0, 0),
(2, 17, 1, 0, 2.50, 0, 0, NULL, NULL, 0, 0, 0),
(2, 18, 1, 0, 2.50, 0, 0, NULL, NULL, 0, 0, 0),
(2, 19, 1, 0, 2.50, 0, 0, NULL, NULL, 0, 0, 0),
(2, 20, 1, 0, 2.50, 0, 0, NULL, NULL, 0, 0, 0);

-- ---- 用户3 (学霸李华) ：高级学习者，大部分单词已掌握 ----
INSERT INTO `user_word_status` (`user_id`, `word_id`, `word_book_id`, `mastery_level`, `easiness_factor`, `interval_days`, `repetitions`, `next_review_date`, `last_review_date`, `total_reviews`, `correct_count`, `wrong_count`) VALUES
(3, 1,  1, 3, 2.90, 30, 7, DATE_ADD(CURDATE(), INTERVAL 30 DAY), CURDATE(), 10, 9, 1),
(3, 2,  1, 3, 3.00, 25, 6, DATE_ADD(CURDATE(), INTERVAL 25 DAY), CURDATE(), 8,  8, 0),
(3, 3,  1, 3, 2.80, 20, 5, DATE_ADD(CURDATE(), INTERVAL 20 DAY), CURDATE(), 7,  6, 1),
(3, 4,  1, 3, 2.70, 15, 5, DATE_ADD(CURDATE(), INTERVAL 15 DAY), CURDATE(), 6,  6, 0),
(3, 5,  1, 3, 2.60, 15, 4, DATE_ADD(CURDATE(), INTERVAL 15 DAY), CURDATE(), 5,  5, 0),
(3, 6,  1, 3, 2.80, 20, 5, DATE_ADD(CURDATE(), INTERVAL 20 DAY), CURDATE(), 6,  5, 1),
(3, 7,  1, 3, 2.50, 10, 3, DATE_ADD(CURDATE(), INTERVAL 10 DAY), CURDATE(), 4,  4, 0),
(3, 8,  1, 3, 2.70, 12, 4, DATE_ADD(CURDATE(), INTERVAL 12 DAY), CURDATE(), 5,  4, 1),
(3, 9,  1, 2, 2.40, 6,  3, DATE_ADD(CURDATE(), INTERVAL 3 DAY),  DATE_SUB(CURDATE(), INTERVAL 3 DAY), 4, 3, 1),
(3, 10, 1, 2, 2.30, 4,  2, DATE_ADD(CURDATE(), INTERVAL 1 DAY),  DATE_SUB(CURDATE(), INTERVAL 3 DAY), 3, 2, 1),
(3, 11, 1, 2, 2.50, 5,  2, DATE_ADD(CURDATE(), INTERVAL 2 DAY),  DATE_SUB(CURDATE(), INTERVAL 3 DAY), 3, 3, 0),
(3, 12, 1, 1, 2.10, 1,  1, CURDATE(),                             DATE_SUB(CURDATE(), INTERVAL 1 DAY), 2, 1, 1),
(3, 13, 1, 1, 2.00, 1,  1, CURDATE(),                             DATE_SUB(CURDATE(), INTERVAL 1 DAY), 1, 1, 0),
(3, 14, 1, 0, 2.50, 0,  0, NULL, NULL, 0, 0, 0),
(3, 15, 1, 0, 2.50, 0,  0, NULL, NULL, 0, 0, 0);

-- ---- 用户4 (单词达人) ：深度学习者，几乎全部掌握 ----
INSERT INTO `user_word_status` (`user_id`, `word_id`, `word_book_id`, `mastery_level`, `easiness_factor`, `interval_days`, `repetitions`, `next_review_date`, `last_review_date`, `total_reviews`, `correct_count`, `wrong_count`) VALUES
(4, 1,  1, 3, 2.90, 30, 8, DATE_ADD(CURDATE(), INTERVAL 30 DAY), CURDATE(), 12, 11, 1),
(4, 2,  1, 3, 3.00, 30, 7, DATE_ADD(CURDATE(), INTERVAL 30 DAY), CURDATE(), 10, 10, 0),
(4, 3,  1, 3, 2.80, 25, 6, DATE_ADD(CURDATE(), INTERVAL 25 DAY), CURDATE(), 8,  7,  1),
(4, 4,  1, 3, 2.70, 20, 5, DATE_ADD(CURDATE(), INTERVAL 20 DAY), CURDATE(), 7,  6,  1),
(4, 5,  1, 3, 2.90, 25, 6, DATE_ADD(CURDATE(), INTERVAL 25 DAY), CURDATE(), 8,  8,  0),
(4, 6,  1, 3, 2.60, 15, 4, DATE_ADD(CURDATE(), INTERVAL 15 DAY), CURDATE(), 6,  5,  1),
(4, 7,  1, 3, 2.80, 20, 5, DATE_ADD(CURDATE(), INTERVAL 20 DAY), CURDATE(), 7,  7,  0),
(4, 8,  1, 3, 2.70, 15, 4, DATE_ADD(CURDATE(), INTERVAL 15 DAY), CURDATE(), 5,  5,  0),
(4, 9,  1, 3, 2.50, 10, 3, DATE_ADD(CURDATE(), INTERVAL 10 DAY), CURDATE(), 4,  4,  0),
(4, 10, 1, 3, 2.60, 12, 4, DATE_ADD(CURDATE(), INTERVAL 12 DAY), CURDATE(), 5,  4,  1),
(4, 11, 1, 2, 2.40, 6,  3, DATE_ADD(CURDATE(), INTERVAL 3 DAY),  DATE_SUB(CURDATE(), INTERVAL 3 DAY), 4, 3, 1),
(4, 12, 1, 2, 2.30, 4,  2, DATE_ADD(CURDATE(), INTERVAL 1 DAY),  DATE_SUB(CURDATE(), INTERVAL 3 DAY), 3, 2, 1),
(4, 13, 1, 1, 2.50, 2,  1, DATE_ADD(CURDATE(), INTERVAL 2 DAY),  CURDATE(), 1, 1, 0),
(4, 14, 1, 0, 2.50, 0,  0, NULL, NULL, 0, 0, 0);

-- ---- 用户7 (张伟) ：中等水平，学了一半左右 ----
INSERT INTO `user_word_status` (`user_id`, `word_id`, `word_book_id`, `mastery_level`, `easiness_factor`, `interval_days`, `repetitions`, `next_review_date`, `last_review_date`, `total_reviews`, `correct_count`, `wrong_count`) VALUES
(7, 1,  1, 3, 2.70, 20, 5, DATE_ADD(CURDATE(), INTERVAL 20 DAY), CURDATE(), 7, 6, 1),
(7, 2,  1, 3, 2.60, 15, 4, DATE_ADD(CURDATE(), INTERVAL 15 DAY), CURDATE(), 5, 5, 0),
(7, 3,  1, 2, 2.40, 6,  3, DATE_ADD(CURDATE(), INTERVAL 3 DAY),  DATE_SUB(CURDATE(), INTERVAL 3 DAY), 4, 3, 1),
(7, 4,  1, 2, 2.30, 4,  2, DATE_ADD(CURDATE(), INTERVAL 1 DAY),  DATE_SUB(CURDATE(), INTERVAL 3 DAY), 3, 2, 1),
(7, 5,  1, 1, 2.10, 1,  1, CURDATE(),                             DATE_SUB(CURDATE(), INTERVAL 1 DAY), 2, 1, 1),
(7, 6,  1, 1, 2.00, 1,  1, DATE_ADD(CURDATE(), INTERVAL 1 DAY),  CURDATE(),                           1, 1, 0),
(7, 7,  1, 0, 2.50, 0,  0, NULL, NULL, 0, 0, 0),
(7, 8,  1, 0, 2.50, 0,  0, NULL, NULL, 0, 0, 0),
(7, 9,  1, 0, 2.50, 0,  0, NULL, NULL, 0, 0, 0),
(7, 10, 1, 0, 2.50, 0,  0, NULL, NULL, 0, 0, 0);

-- ---- 用户8 (王玲) ：刚开始学，只学了几个词 ----
INSERT INTO `user_word_status` (`user_id`, `word_id`, `word_book_id`, `mastery_level`, `easiness_factor`, `interval_days`, `repetitions`, `next_review_date`, `last_review_date`, `total_reviews`, `correct_count`, `wrong_count`) VALUES
(8, 1,  1, 1, 2.10, 1, 1, CURDATE(),                             DATE_SUB(CURDATE(), INTERVAL 1 DAY), 1, 1, 0),
(8, 2,  1, 1, 1.90, 1, 0, CURDATE(),                             DATE_SUB(CURDATE(), INTERVAL 1 DAY), 1, 0, 1),
(8, 3,  1, 0, 2.50, 0, 0, NULL, NULL, 0, 0, 0),
(8, 4,  1, 0, 2.50, 0, 0, NULL, NULL, 0, 0, 0);

-- ---- 用户10 (晨曦) ：坚持打卡，学习稳定 ----
INSERT INTO `user_word_status` (`user_id`, `word_id`, `word_book_id`, `mastery_level`, `easiness_factor`, `interval_days`, `repetitions`, `next_review_date`, `last_review_date`, `total_reviews`, `correct_count`, `wrong_count`) VALUES
(10, 1,  1, 3, 2.80, 25, 6, DATE_ADD(CURDATE(), INTERVAL 25 DAY), CURDATE(), 8, 7, 1),
(10, 2,  1, 3, 2.90, 20, 5, DATE_ADD(CURDATE(), INTERVAL 20 DAY), CURDATE(), 6, 6, 0),
(10, 3,  1, 3, 2.70, 18, 5, DATE_ADD(CURDATE(), INTERVAL 18 DAY), CURDATE(), 6, 5, 1),
(10, 4,  1, 2, 2.40, 5,  2, DATE_ADD(CURDATE(), INTERVAL 2 DAY),  DATE_SUB(CURDATE(), INTERVAL 3 DAY), 3, 3, 0),
(10, 5,  1, 2, 2.30, 4,  2, DATE_ADD(CURDATE(), INTERVAL 1 DAY),  DATE_SUB(CURDATE(), INTERVAL 3 DAY), 3, 2, 1),
(10, 6,  1, 1, 2.10, 1,  1, CURDATE(),                             DATE_SUB(CURDATE(), INTERVAL 1 DAY), 2, 1, 1),
(10, 7,  1, 1, 2.00, 1,  1, DATE_ADD(CURDATE(), INTERVAL 1 DAY),  CURDATE(),                           1, 1, 0),
(10, 8,  1, 0, 2.50, 0,  0, NULL, NULL, 0, 0, 0),
(10, 9,  1, 0, 2.50, 0,  0, NULL, NULL, 0, 0, 0),
(10, 10, 1, 0, 2.50, 0,  0, NULL, NULL, 0, 0, 0),
(10, 11, 1, 0, 2.50, 0,  0, NULL, NULL, 0, 0, 0),
(10, 12, 1, 0, 2.50, 0,  0, NULL, NULL, 0, 0, 0);

-- ---- 用户11 (孙浩) ：断断续续学，进度不多 ----
INSERT INTO `user_word_status` (`user_id`, `word_id`, `word_book_id`, `mastery_level`, `easiness_factor`, `interval_days`, `repetitions`, `next_review_date`, `last_review_date`, `total_reviews`, `correct_count`, `wrong_count`) VALUES
(11, 1,  1, 2, 2.30, 4, 2, DATE_ADD(CURDATE(), INTERVAL 2 DAY),  DATE_SUB(CURDATE(), INTERVAL 2 DAY), 3, 2, 1),
(11, 2,  1, 1, 2.00, 1, 1, CURDATE(),                             DATE_SUB(CURDATE(), INTERVAL 1 DAY), 2, 1, 1),
(11, 3,  1, 0, 2.50, 0, 0, NULL, NULL, 0, 0, 0);

-- ============================================================
-- 5. 学习统计数据（聚合数据，记录每个用户的总体学习进度）
-- total_study_seconds 单位是秒，比如 86400秒 = 24小时
-- ============================================================
INSERT INTO `learning_statistics` (`user_id`, `total_words_learned`, `total_words_mastered`, `total_study_days`, `current_streak`, `longest_streak`, `total_study_seconds`, `last_study_date`) VALUES
(2,  145, 52,  28, 14, 21, 86400,  CURDATE()),                          -- 小明：学了145词，掌握52词，连续14天
(3,  230, 108, 45, 7,  30, 162000, CURDATE()),                          -- 李华：学了230词，掌握108词，连续7天
(4,  310, 180, 60, 30, 45, 216000, CURDATE()),                          -- 达人：学了310词，掌握180词，连续30天
(5,  35,  8,   5,  1,  3,  10800,  DATE_SUB(CURDATE(), INTERVAL 1 DAY)),-- 新手：学了35词，掌握8词，仅连续1天
(6,  180, 75,  35, 10, 15, 126000, CURDATE()),                          -- 考研：学了180词，掌握75词，连续10天
(7,  6,   2,   15, 5,  10, 43200,  CURDATE()),                          -- 张伟：学了6词(user_word_status中level>=1)，掌握2词，连续5天
(8,  12,  0,   2,  2,  2,  3600,   CURDATE()),                          -- 王玲：学了12词，刚开始
(9,  0,   0,   0,  0,  0,  0,      NULL),                               -- 刘洋：管理员，没怎么学
(10, 120, 45,  22, 22, 22, 79200,  CURDATE()),                          -- 晨曦：学了120词，掌握45词，连续22天
(11, 28,  3,   6,  0,  3,  7200,   DATE_SUB(CURDATE(), INTERVAL 5 DAY));-- 孙浩：学了28词，断断续续

-- ============================================================
-- 6. 每日打卡数据
-- words_learned: 当天学的新词数
-- words_reviewed: 当天复习的词数
-- duration_seconds: 当天学习总时长（秒）
-- ============================================================

-- 用户2 (小明) ：最近14天连续打卡
INSERT INTO `daily_check_ins` (`user_id`, `check_in_date`, `words_learned`, `words_reviewed`, `duration_seconds`) VALUES
(2, CURDATE(),                              25, 15, 2700),
(2, DATE_SUB(CURDATE(), INTERVAL 1 DAY),    30, 20, 3200),
(2, DATE_SUB(CURDATE(), INTERVAL 2 DAY),    20, 10, 2100),
(2, DATE_SUB(CURDATE(), INTERVAL 3 DAY),    25, 18, 2800),
(2, DATE_SUB(CURDATE(), INTERVAL 4 DAY),    15, 25, 2400),
(2, DATE_SUB(CURDATE(), INTERVAL 5 DAY),    30, 12, 3000),
(2, DATE_SUB(CURDATE(), INTERVAL 6 DAY),    20, 20, 2600),
(2, DATE_SUB(CURDATE(), INTERVAL 7 DAY),    25, 15, 2700),
(2, DATE_SUB(CURDATE(), INTERVAL 8 DAY),    20, 10, 2100),
(2, DATE_SUB(CURDATE(), INTERVAL 9 DAY),    30, 22, 3400),
(2, DATE_SUB(CURDATE(), INTERVAL 10 DAY),   15, 18, 2200),
(2, DATE_SUB(CURDATE(), INTERVAL 11 DAY),   25, 10, 2500),
(2, DATE_SUB(CURDATE(), INTERVAL 12 DAY),   20, 15, 2400),
(2, DATE_SUB(CURDATE(), INTERVAL 13 DAY),   30, 20, 3100);

-- 用户3 (李华) ：最近7天打卡
INSERT INTO `daily_check_ins` (`user_id`, `check_in_date`, `words_learned`, `words_reviewed`, `duration_seconds`) VALUES
(3, CURDATE(),                              45, 30, 4500),
(3, DATE_SUB(CURDATE(), INTERVAL 1 DAY),    50, 25, 4800),
(3, DATE_SUB(CURDATE(), INTERVAL 2 DAY),    40, 35, 4200),
(3, DATE_SUB(CURDATE(), INTERVAL 3 DAY),    45, 20, 4000),
(3, DATE_SUB(CURDATE(), INTERVAL 4 DAY),    50, 30, 5000),
(3, DATE_SUB(CURDATE(), INTERVAL 5 DAY),    35, 25, 3800),
(3, DATE_SUB(CURDATE(), INTERVAL 6 DAY),    45, 30, 4500);

-- 用户4 (达人) ：最近30天打卡（精选部分天数展示）
INSERT INTO `daily_check_ins` (`user_id`, `check_in_date`, `words_learned`, `words_reviewed`, `duration_seconds`) VALUES
(4, CURDATE(),                              20, 40, 3600),
(4, DATE_SUB(CURDATE(), INTERVAL 1 DAY),    20, 35, 3400),
(4, DATE_SUB(CURDATE(), INTERVAL 2 DAY),    15, 45, 3800),
(4, DATE_SUB(CURDATE(), INTERVAL 3 DAY),    20, 30, 3200),
(4, DATE_SUB(CURDATE(), INTERVAL 4 DAY),    25, 35, 3600),
(4, DATE_SUB(CURDATE(), INTERVAL 5 DAY),    20, 40, 3700),
(4, DATE_SUB(CURDATE(), INTERVAL 6 DAY),    15, 30, 3000),
(4, DATE_SUB(CURDATE(), INTERVAL 7 DAY),    20, 35, 3400),
(4, DATE_SUB(CURDATE(), INTERVAL 10 DAY),   20, 30, 3200),
(4, DATE_SUB(CURDATE(), INTERVAL 14 DAY),   25, 25, 3100),
(4, DATE_SUB(CURDATE(), INTERVAL 15 DAY),   20, 30, 3200),
(4, DATE_SUB(CURDATE(), INTERVAL 18 DAY),   15, 35, 3000),
(4, DATE_SUB(CURDATE(), INTERVAL 20 DAY),   20, 40, 3600),
(4, DATE_SUB(CURDATE(), INTERVAL 25 DAY),   25, 30, 3400),
(4, DATE_SUB(CURDATE(), INTERVAL 28 DAY),   20, 25, 2800);

-- 用户5 (新手) ：只打卡了1天
INSERT INTO `daily_check_ins` (`user_id`, `check_in_date`, `words_learned`, `words_reviewed`, `duration_seconds`) VALUES
(5, DATE_SUB(CURDATE(), INTERVAL 1 DAY),    10, 0, 1200);

-- 用户6 (考研) ：最近10天打卡
INSERT INTO `daily_check_ins` (`user_id`, `check_in_date`, `words_learned`, `words_reviewed`, `duration_seconds`) VALUES
(6, CURDATE(),                              35, 25, 3600),
(6, DATE_SUB(CURDATE(), INTERVAL 1 DAY),    40, 20, 3800),
(6, DATE_SUB(CURDATE(), INTERVAL 2 DAY),    30, 30, 3500),
(6, DATE_SUB(CURDATE(), INTERVAL 3 DAY),    40, 15, 3400),
(6, DATE_SUB(CURDATE(), INTERVAL 4 DAY),    35, 25, 3600),
(6, DATE_SUB(CURDATE(), INTERVAL 5 DAY),    30, 20, 3200),
(6, DATE_SUB(CURDATE(), INTERVAL 6 DAY),    35, 30, 3900),
(6, DATE_SUB(CURDATE(), INTERVAL 7 DAY),    40, 15, 3500),
(6, DATE_SUB(CURDATE(), INTERVAL 8 DAY),    30, 25, 3300),
(6, DATE_SUB(CURDATE(), INTERVAL 9 DAY),    35, 20, 3400);

-- 用户7 (张伟) ：最近5天打卡
INSERT INTO `daily_check_ins` (`user_id`, `check_in_date`, `words_learned`, `words_reviewed`, `duration_seconds`) VALUES
(7, CURDATE(),                              20, 10, 2000),
(7, DATE_SUB(CURDATE(), INTERVAL 1 DAY),    25, 15, 2400),
(7, DATE_SUB(CURDATE(), INTERVAL 2 DAY),    15, 10, 1800),
(7, DATE_SUB(CURDATE(), INTERVAL 3 DAY),    20, 12, 2100),
(7, DATE_SUB(CURDATE(), INTERVAL 4 DAY),    25, 8,  2200);

-- 用户8 (王玲) ：只打卡了2天
INSERT INTO `daily_check_ins` (`user_id`, `check_in_date`, `words_learned`, `words_reviewed`, `duration_seconds`) VALUES
(8, CURDATE(),                              8,  0,  900),
(8, DATE_SUB(CURDATE(), INTERVAL 1 DAY),    10, 0,  1100);

-- 用户10 (晨曦) ：最近22天连续打卡（精选部分）
INSERT INTO `daily_check_ins` (`user_id`, `check_in_date`, `words_learned`, `words_reviewed`, `duration_seconds`) VALUES
(10, CURDATE(),                              30, 20, 3200),
(10, DATE_SUB(CURDATE(), INTERVAL 1 DAY),    35, 15, 3400),
(10, DATE_SUB(CURDATE(), INTERVAL 2 DAY),    25, 25, 3000),
(10, DATE_SUB(CURDATE(), INTERVAL 3 DAY),    30, 18, 3100),
(10, DATE_SUB(CURDATE(), INTERVAL 4 DAY),    20, 22, 2800),
(10, DATE_SUB(CURDATE(), INTERVAL 5 DAY),    35, 10, 3300),
(10, DATE_SUB(CURDATE(), INTERVAL 6 DAY),    25, 20, 2900),
(10, DATE_SUB(CURDATE(), INTERVAL 7 DAY),    30, 15, 3100),
(10, DATE_SUB(CURDATE(), INTERVAL 10 DAY),   28, 18, 3000),
(10, DATE_SUB(CURDATE(), INTERVAL 14 DAY),   30, 12, 2800),
(10, DATE_SUB(CURDATE(), INTERVAL 18 DAY),   25, 20, 2900),
(10, DATE_SUB(CURDATE(), INTERVAL 21 DAY),   20, 15, 2400);

-- 用户11 (孙浩) ：零散打卡
INSERT INTO `daily_check_ins` (`user_id`, `check_in_date`, `words_learned`, `words_reviewed`, `duration_seconds`) VALUES
(11, DATE_SUB(CURDATE(), INTERVAL 5 DAY),    10, 5, 1200),
(11, DATE_SUB(CURDATE(), INTERVAL 8 DAY),    8,  3, 900),
(11, DATE_SUB(CURDATE(), INTERVAL 15 DAY),   12, 0, 1400);

-- ============================================================
-- 7. 学习会话数据（记录用户的学习会话详情）
-- session_type: NEW=学新词  REVIEW=复习旧词
-- ============================================================
INSERT INTO `learning_sessions` (`user_id`, `word_book_id`, `session_type`, `total_words`, `correct_count`, `wrong_count`, `duration_seconds`, `status`, `started_at`, `completed_at`) VALUES
(2,  1, 'NEW',    10, 8,  2, 900,  'COMPLETED', DATE_SUB(NOW(), INTERVAL 2 HOUR),  DATE_SUB(NOW(), INTERVAL 1 HOUR)),
(2,  1, 'REVIEW', 15, 12, 3, 1200, 'COMPLETED', DATE_SUB(NOW(), INTERVAL 4 HOUR),  DATE_SUB(NOW(), INTERVAL 3 HOUR)),
(2,  1, 'NEW',    10, 7,  3, 800,  'COMPLETED', DATE_SUB(NOW(), INTERVAL 1 DAY),   DATE_SUB(NOW(), INTERVAL 23 HOUR)),
(3,  1, 'NEW',    20, 18, 2, 1500, 'COMPLETED', DATE_SUB(NOW(), INTERVAL 3 HOUR),  DATE_SUB(NOW(), INTERVAL 2 HOUR)),
(3,  1, 'REVIEW', 25, 22, 3, 1800, 'COMPLETED', DATE_SUB(NOW(), INTERVAL 5 HOUR),  DATE_SUB(NOW(), INTERVAL 4 HOUR)),
(4,  1, 'REVIEW', 30, 28, 2, 2100, 'COMPLETED', DATE_SUB(NOW(), INTERVAL 2 HOUR),  DATE_SUB(NOW(), INTERVAL 1 HOUR)),
(6,  1, 'NEW',    15, 12, 3, 1100, 'COMPLETED', DATE_SUB(NOW(), INTERVAL 1 HOUR),  NOW()),
(7,  1, 'NEW',    10, 7,  3, 800,  'COMPLETED', DATE_SUB(NOW(), INTERVAL 3 HOUR),  DATE_SUB(NOW(), INTERVAL 2 HOUR)),
(7,  1, 'REVIEW', 8,  6,  2, 600,  'COMPLETED', DATE_SUB(NOW(), INTERVAL 5 HOUR),  DATE_SUB(NOW(), INTERVAL 4 HOUR)),
(8,  1, 'NEW',    5,  3,  2, 400,  'COMPLETED', DATE_SUB(NOW(), INTERVAL 2 HOUR),  DATE_SUB(NOW(), INTERVAL 1 HOUR)),
(10, 1, 'NEW',    15, 12, 3, 1100, 'COMPLETED', DATE_SUB(NOW(), INTERVAL 1 HOUR),  NOW()),
(10, 1, 'REVIEW', 20, 18, 2, 1500, 'COMPLETED', DATE_SUB(NOW(), INTERVAL 3 HOUR),  DATE_SUB(NOW(), INTERVAL 2 HOUR));

-- ============================================================
-- 8. 学习记录（每道题的答题详情，不可变日志）
-- question_type: MEANING_SELECT=选释义  SPELLING=拼写
-- quality_score: SM-2质量评分 0-5，5=非常熟练 0=完全不会
-- ============================================================
INSERT INTO `learning_records` (`user_id`, `session_id`, `word_id`, `question_type`, `is_correct`, `response_time_ms`, `quality_score`) VALUES
-- 用户2 的会话1（学新词）
(2, 1, 1,  'MEANING_SELECT', 1, 3200, 5),
(2, 1, 2,  'MEANING_SELECT', 1, 2800, 4),
(2, 1, 3,  'MEANING_SELECT', 1, 4100, 3),
(2, 1, 4,  'MEANING_SELECT', 0, 5500, 1),
(2, 1, 5,  'MEANING_SELECT', 1, 3000, 4),
(2, 1, 6,  'SPELLING',       1, 6200, 3),
(2, 1, 7,  'SPELLING',       1, 4800, 4),
(2, 1, 8,  'SPELLING',       0, 7200, 2),
(2, 1, 9,  'MEANING_SELECT', 1, 2500, 5),
(2, 1, 10, 'MEANING_SELECT', 1, 3100, 4),
-- 用户2 的会话2（复习）
(2, 2, 1,  'MEANING_SELECT', 1, 2000, 5),
(2, 2, 2,  'SPELLING',       1, 3500, 4),
(2, 2, 3,  'MEANING_SELECT', 1, 2200, 5),
(2, 2, 4,  'MEANING_SELECT', 1, 3800, 3),
(2, 2, 5,  'SPELLING',       0, 6000, 2),
(2, 2, 6,  'MEANING_SELECT', 1, 2500, 4),
(2, 2, 7,  'MEANING_SELECT', 1, 3000, 4),
(2, 2, 8,  'SPELLING',       1, 4200, 3),
(2, 2, 9,  'MEANING_SELECT', 0, 5200, 2),
(2, 2, 11, 'MEANING_SELECT', 1, 2800, 5),
(2, 2, 12, 'SPELLING',       1, 4000, 3),
(2, 2, 13, 'MEANING_SELECT', 0, 5800, 1),
(2, 2, 15, 'MEANING_SELECT', 1, 2400, 5),
(2, 2, 3,  'SPELLING',       1, 3600, 4),
(2, 2, 4,  'MEANING_SELECT', 1, 2900, 4),
-- 用户3 的答题记录
(3, 4, 1,  'MEANING_SELECT', 1, 1800, 5),
(3, 4, 2,  'MEANING_SELECT', 1, 2000, 5),
(3, 4, 3,  'MEANING_SELECT', 1, 2200, 5),
(3, 4, 4,  'SPELLING',       1, 3000, 4),
(3, 4, 5,  'SPELLING',       1, 3200, 4),
(3, 4, 6,  'MEANING_SELECT', 1, 2100, 5),
(3, 4, 7,  'MEANING_SELECT', 1, 2500, 4),
(3, 4, 8,  'SPELLING',       0, 5500, 2),
(3, 4, 9,  'MEANING_SELECT', 1, 2300, 5),
(3, 4, 10, 'MEANING_SELECT', 1, 2800, 4),
-- 用户7 的答题记录
(7, 8, 1,  'MEANING_SELECT', 1, 3500, 4),
(7, 8, 2,  'MEANING_SELECT', 1, 3000, 4),
(7, 8, 3,  'SPELLING',       0, 5800, 2),
(7, 8, 4,  'MEANING_SELECT', 1, 3200, 3),
(7, 8, 5,  'MEANING_SELECT', 1, 2800, 4),
(7, 8, 6,  'SPELLING',       1, 4500, 3),
(7, 8, 7,  'MEANING_SELECT', 0, 6000, 1),
(7, 9, 1,  'MEANING_SELECT', 1, 2200, 5),
(7, 9, 2,  'SPELLING',       1, 3800, 4),
(7, 9, 3,  'MEANING_SELECT', 0, 5200, 2),
-- 用户10 的答题记录
(10, 11, 1,  'MEANING_SELECT', 1, 2500, 5),
(10, 11, 2,  'MEANING_SELECT', 1, 2800, 4),
(10, 11, 3,  'SPELLING',       1, 3500, 4),
(10, 11, 4,  'MEANING_SELECT', 0, 5000, 2),
(10, 11, 5,  'MEANING_SELECT', 1, 2600, 4),
(10, 12, 1,  'MEANING_SELECT', 1, 1800, 5),
(10, 12, 2,  'SPELLING',       1, 3200, 4),
(10, 12, 3,  'MEANING_SELECT', 1, 2100, 5),
(10, 12, 4,  'MEANING_SELECT', 1, 2900, 4);

-- ============================================================
-- 9. 用户获得的徽章
-- badge_id 对应 badges 表中的 id
-- ============================================================
INSERT INTO `user_badges` (`user_id`, `badge_id`, `earned_at`) VALUES
-- 用户2 (小明) ：获得了3个徽章
(2, 1, DATE_SUB(NOW(), INTERVAL 25 DAY)),  -- 初露锋芒（连续3天）
(2, 2, DATE_SUB(NOW(), INTERVAL 21 DAY)),  -- 坚持一周（连续7天）
(2, 5, DATE_SUB(NOW(), INTERVAL 14 DAY)),  -- 入门学者（掌握50词）
-- 用户3 (李华) ：获得了5个徽章
(3, 1, DATE_SUB(NOW(), INTERVAL 40 DAY)),  -- 初露锋芒
(3, 2, DATE_SUB(NOW(), INTERVAL 38 DAY)),  -- 坚持一周
(3, 3, DATE_SUB(NOW(), INTERVAL 15 DAY)),  -- 月度达人（连续30天）
(3, 5, DATE_SUB(NOW(), INTERVAL 30 DAY)),  -- 入门学者
(3, 6, DATE_SUB(NOW(), INTERVAL 10 DAY)),  -- 词汇新星（掌握200词）
-- 用户4 (达人) ：获得了6个徽章（最多）
(4, 1, DATE_SUB(NOW(), INTERVAL 55 DAY)),  -- 初露锋芒
(4, 2, DATE_SUB(NOW(), INTERVAL 53 DAY)),  -- 坚持一周
(4, 3, DATE_SUB(NOW(), INTERVAL 30 DAY)),  -- 月度达人
(4, 5, DATE_SUB(NOW(), INTERVAL 45 DAY)),  -- 入门学者
(4, 6, DATE_SUB(NOW(), INTERVAL 20 DAY)),  -- 词汇新星
(4, 9, DATE_SUB(NOW(), INTERVAL 50 DAY)),  -- 学习先锋（累计10天）
-- 用户5 (新手) ：还没有获得任何徽章
-- 用户6 (考研) ：获得了4个徽章
(6, 1, DATE_SUB(NOW(), INTERVAL 30 DAY)),  -- 初露锋芒
(6, 2, DATE_SUB(NOW(), INTERVAL 28 DAY)),  -- 坚持一周
(6, 5, DATE_SUB(NOW(), INTERVAL 20 DAY)),  -- 入门学者
(6, 9, DATE_SUB(NOW(), INTERVAL 25 DAY)),  -- 学习先锋
-- 用户7 (张伟) ：获得了2个徽章
(7, 1, DATE_SUB(NOW(), INTERVAL 10 DAY)),  -- 初露锋芒
(7, 2, DATE_SUB(NOW(), INTERVAL 8 DAY)),   -- 坚持一周
-- 用户10 (晨曦) ：获得了3个徽章
(10, 1, DATE_SUB(NOW(), INTERVAL 20 DAY)), -- 初露锋芒
(10, 2, DATE_SUB(NOW(), INTERVAL 15 DAY)), -- 坚持一周
(10, 9, DATE_SUB(NOW(), INTERVAL 12 DAY)); -- 学习先锋

-- ============================================================
-- 10. 用户反馈数据（用于测试仪表盘的"待处理反馈"统计）
-- status: 0=待处理  1=处理中  2=已解决
-- ============================================================
INSERT INTO `user_feedback` (`user_id`, `content`, `status`) VALUES
(2,  '复习模式下偶尔会闪退',                  0),   -- 待处理
(3,  '希望增加听写模式',                        0),   -- 待处理
(7,  'abandon 的例句翻译有误',                  1),   -- 处理中
(10, '建议增加夜间模式',                        0),   -- 待处理
(2,  '整体使用体验很好，希望能加入更多词书',      2),   -- 已解决
(8,  '新手引导页面加载很慢',                    0);   -- 待处理
