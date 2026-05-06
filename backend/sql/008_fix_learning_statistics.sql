-- ============================================================
-- 修正 learning_statistics — 所有数值从实际数据计算
-- ============================================================
USE nudge;

-- 1. 词汇统计：从 user_word_status 实际记录逐用户计算
UPDATE learning_statistics s
SET
    total_words_learned = (SELECT COUNT(*) FROM user_word_status WHERE user_id = s.user_id AND mastery_level >= 1),
    total_words_mastered = (SELECT COUNT(*) FROM user_word_status WHERE user_id = s.user_id AND mastery_level = 3)
WHERE s.user_id IN (SELECT id FROM users);

-- 2. 天数及时长：从 daily_check_ins 实际记录逐用户计算
UPDATE learning_statistics s
SET
    total_study_days = (SELECT COUNT(DISTINCT check_in_date) FROM daily_check_ins WHERE user_id = s.user_id),
    total_study_seconds = (SELECT COALESCE(SUM(duration_seconds), 0) FROM daily_check_ins WHERE user_id = s.user_id),
    last_study_date = (SELECT MAX(check_in_date) FROM daily_check_ins WHERE user_id = s.user_id)
WHERE s.user_id IN (SELECT id FROM users);

-- 3. 验证
SELECT
    u.username 用户,
    s.total_words_learned 已学,
    s.total_words_mastered 已掌握,
    s.total_study_days 学习天数,
    s.total_study_seconds 总时长秒,
    s.last_study_date 最后学习
FROM learning_statistics s
JOIN users u ON s.user_id = u.id
ORDER BY s.user_id;
