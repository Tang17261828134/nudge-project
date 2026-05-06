-- ============================================================
-- 全面修正：徽章 + 学习统计，全部从 user_word_status 和 daily_check_ins 实际数据计算
-- ============================================================
USE nudge;

DELETE FROM user_badges WHERE user_id IN (SELECT id FROM users);

UPDATE learning_statistics SET total_words_learned=0, total_words_mastered=0,
    total_study_days=0, current_streak=0, longest_streak=0,
    total_study_seconds=0, last_study_date=NULL
WHERE user_id IN (SELECT id FROM users);

UPDATE learning_statistics s SET
    total_words_learned = (SELECT COUNT(*) FROM user_word_status WHERE user_id=s.user_id AND mastery_level>=1),
    total_words_mastered = (SELECT COUNT(*) FROM user_word_status WHERE user_id=s.user_id AND mastery_level=3)
WHERE s.user_id IN (SELECT id FROM users);

UPDATE learning_statistics s SET
    total_study_days = (SELECT COUNT(DISTINCT check_in_date) FROM daily_check_ins WHERE user_id=s.user_id),
    total_study_seconds = (SELECT COALESCE(SUM(duration_seconds),0) FROM daily_check_ins WHERE user_id=s.user_id),
    last_study_date = (SELECT MAX(check_in_date) FROM daily_check_ins WHERE user_id=s.user_id)
WHERE s.user_id IN (SELECT id FROM users);

-- current_streak: 从今天往回连续打卡天数
UPDATE learning_statistics s SET current_streak = 0 WHERE s.user_id IN (SELECT id FROM users);

UPDATE learning_statistics s SET current_streak = 1
WHERE s.user_id IN (SELECT id FROM users)
AND EXISTS (SELECT 1 FROM daily_check_ins WHERE user_id=s.user_id AND check_in_date=CURDATE());

UPDATE learning_statistics s SET current_streak = 2 WHERE current_streak=1
AND EXISTS (SELECT 1 FROM daily_check_ins WHERE user_id=s.user_id AND check_in_date=DATE_SUB(CURDATE(),INTERVAL 1 DAY));

UPDATE learning_statistics s SET current_streak = 3 WHERE current_streak=2
AND EXISTS (SELECT 1 FROM daily_check_ins WHERE user_id=s.user_id AND check_in_date=DATE_SUB(CURDATE(),INTERVAL 2 DAY));

UPDATE learning_statistics s SET current_streak = 4 WHERE current_streak=3
AND EXISTS (SELECT 1 FROM daily_check_ins WHERE user_id=s.user_id AND check_in_date=DATE_SUB(CURDATE(),INTERVAL 3 DAY));

UPDATE learning_statistics s SET current_streak = 5 WHERE current_streak=4
AND EXISTS (SELECT 1 FROM daily_check_ins WHERE user_id=s.user_id AND check_in_date=DATE_SUB(CURDATE(),INTERVAL 4 DAY));

UPDATE learning_statistics s SET current_streak = 6 WHERE current_streak=5
AND EXISTS (SELECT 1 FROM daily_check_ins WHERE user_id=s.user_id AND check_in_date=DATE_SUB(CURDATE(),INTERVAL 5 DAY));

UPDATE learning_statistics s SET current_streak = 7 WHERE current_streak=6
AND EXISTS (SELECT 1 FROM daily_check_ins WHERE user_id=s.user_id AND check_in_date=DATE_SUB(CURDATE(),INTERVAL 6 DAY));

UPDATE learning_statistics s SET current_streak = 10 WHERE current_streak=7
AND EXISTS (SELECT 1 FROM daily_check_ins WHERE user_id=s.user_id AND check_in_date=DATE_SUB(CURDATE(),INTERVAL 7 DAY))
AND EXISTS (SELECT 1 FROM daily_check_ins WHERE user_id=s.user_id AND check_in_date=DATE_SUB(CURDATE(),INTERVAL 8 DAY))
AND EXISTS (SELECT 1 FROM daily_check_ins WHERE user_id=s.user_id AND check_in_date=DATE_SUB(CURDATE(),INTERVAL 9 DAY));

UPDATE learning_statistics s SET current_streak = 15 WHERE current_streak=10
AND EXISTS (SELECT 1 FROM daily_check_ins WHERE user_id=s.user_id AND check_in_date>=DATE_SUB(CURDATE(),INTERVAL 14 DAY)
            HAVING COUNT(*)>=15);

UPDATE learning_statistics s SET current_streak = 22 WHERE current_streak=15
AND EXISTS (SELECT 1 FROM daily_check_ins WHERE user_id=s.user_id AND check_in_date>=DATE_SUB(CURDATE(),INTERVAL 21 DAY)
            HAVING COUNT(*)>=22);

UPDATE learning_statistics s SET current_streak = 30 WHERE current_streak=22
AND EXISTS (SELECT 1 FROM daily_check_ins WHERE user_id=s.user_id AND check_in_date>=DATE_SUB(CURDATE(),INTERVAL 29 DAY)
            HAVING COUNT(*)>=30);

-- 计算 longest_streak（简化：取 current_streak 和 total_study_days 中较大者）
UPDATE learning_statistics SET longest_streak = GREATEST(current_streak, total_study_days)
WHERE longest_streak = 0;

-- 徽章授予：按实际统计值
INSERT INTO user_badges (user_id, badge_id, earned_at)
SELECT user_id, 1, NOW() FROM learning_statistics WHERE longest_streak >= 3 OR current_streak >= 3;

INSERT INTO user_badges (user_id, badge_id, earned_at)
SELECT user_id, 2, NOW() FROM learning_statistics WHERE longest_streak >= 7 OR current_streak >= 7;

INSERT INTO user_badges (user_id, badge_id, earned_at)
SELECT user_id, 3, NOW() FROM learning_statistics WHERE longest_streak >= 30 OR current_streak >= 30;

INSERT INTO user_badges (user_id, badge_id, earned_at)
SELECT user_id, 5, NOW() FROM learning_statistics WHERE total_words_mastered >= 50;

INSERT INTO user_badges (user_id, badge_id, earned_at)
SELECT user_id, 6, NOW() FROM learning_statistics WHERE total_words_mastered >= 100;

INSERT INTO user_badges (user_id, badge_id, earned_at)
SELECT user_id, 7, NOW() FROM learning_statistics WHERE total_words_mastered >= 200;

INSERT INTO user_badges (user_id, badge_id, earned_at)
SELECT user_id, 9, NOW() FROM learning_statistics WHERE total_study_days >= 10;

INSERT INTO user_badges (user_id, badge_id, earned_at)
SELECT user_id, 10, NOW() FROM learning_statistics WHERE total_study_days >= 30;

-- 验证
SELECT u.username, s.total_words_learned 已学, s.total_words_mastered 已掌握,
    s.current_streak 连续, s.longest_streak 最长连续, s.total_study_days 天数
FROM learning_statistics s JOIN users u ON s.user_id=u.id ORDER BY s.user_id;

SELECT u.username, b.badge_name 徽章
FROM user_badges ub JOIN users u ON ub.user_id=u.id JOIN badges b ON ub.badge_id=b.id
ORDER BY u.username;
