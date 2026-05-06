-- 清除重复单词（保留最小 id）+ 加唯一约束
USE nudge;

DELETE w1 FROM words w1 INNER JOIN words w2
WHERE w1.id > w2.id AND w1.spelling = w2.spelling;

ALTER TABLE words ADD UNIQUE KEY uk_words_spelling (spelling);
