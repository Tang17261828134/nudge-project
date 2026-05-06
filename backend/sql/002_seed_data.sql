-- ============================================================
-- Nudge 种子数据（基础数据）
-- 说明：这些是系统正常运行所必需的基础数据
--       包括：默认管理员、词书、示例单词、徽章定义
-- 执行顺序：先执行 001_schema.sql，再执行本文件
-- ============================================================
USE nudge;

-- ============================================================
-- 1. 默认超级管理员
-- 用户名: admin  密码: admin123（明文存储，后续可改为BCrypt加密）
-- type=2 表示超级管理员，拥有最高权限
-- ============================================================
INSERT INTO `users` (`username`, `password`, `type`) VALUES
('admin', 'admin123', 2);

-- ============================================================
-- 2. 预置徽章定义（10个成就徽章）
-- condition_type 条件类型：
--   STREAK_DAYS   = 连续打卡天数达到阈值
--   WORDS_MASTERED = 掌握单词数达到阈值
--   TOTAL_DAYS    = 累计学习天数达到阈值
-- ============================================================
INSERT INTO `badges` (`badge_code`, `badge_name`, `badge_desc`, `condition_type`, `condition_value`) VALUES
('STREAK_3',   '初露锋芒', '连续学习3天',     'STREAK_DAYS',    3),
('STREAK_7',   '坚持一周', '连续学习7天',     'STREAK_DAYS',    7),
('STREAK_30',  '月度达人', '连续学习30天',    'STREAK_DAYS',    30),
('STREAK_100', '百日冲刺', '连续学习100天',   'STREAK_DAYS',    100),
('WORDS_50',   '入门学者', '掌握50个单词',    'WORDS_MASTERED', 50),
('WORDS_200',  '词汇新星', '掌握200个单词',   'WORDS_MASTERED', 200),
('WORDS_500',  '词汇达人', '掌握500个单词',   'WORDS_MASTERED', 500),
('WORDS_1000', '词汇大师', '掌握1000个单词',  'WORDS_MASTERED', 1000),
('DAYS_10',    '学习先锋', '累计学习10天',    'TOTAL_DAYS',     10),
('DAYS_50',    '学习标兵', '累计学习50天',    'TOTAL_DAYS',     50);

-- ============================================================
-- 3. 预置词书（4本示例词书）
-- status=1 表示已发布，用户可以看到和选择
-- sort_order 数字越小排序越靠前
-- ============================================================
INSERT INTO `word_books` (`name`, `description`, `category`, `total_words`, `sort_order`, `status`) VALUES
('CET-4 核心词汇', '大学英语四级核心高频词汇', '考试词汇', 0, 1, 1),
('CET-6 核心词汇', '大学英语六级核心高频词汇', '考试词汇', 0, 2, 1),
('考研英语词汇',   '考研英语核心必背词汇',     '考试词汇', 0, 3, 1),
('日常基础词汇',   '日常生活常用基础词汇',     '基础词汇', 0, 4, 1);

-- ============================================================
-- 4. 示例单词（20个常见英语单词，归入 CET-4 词书）
-- meanings 字段是 JSON 格式：pos=词性, def=中文释义, def_en=英文释义
-- example_sentences 字段也是 JSON 格式：en=英文例句, zh=中文翻译
-- ============================================================
INSERT INTO `words` (`spelling`, `phonetic_uk`, `phonetic_us`, `meanings`, `example_sentences`) VALUES
('abandon',     '/əˈbændən/',     '/əˈbændən/',     '[{"pos":"vt.","def":"放弃，抛弃","def_en":"to give up completely"}]',              '[{"en":"He abandoned his plan.","zh":"他放弃了他的计划。"}]'),
('ability',     '/əˈbɪlɪti/',     '/əˈbɪləti/',     '[{"pos":"n.","def":"能力，才能","def_en":"the power or skill to do something"}]',  '[{"en":"She has the ability to solve complex problems.","zh":"她有解决复杂问题的能力。"}]'),
('abroad',      '/əˈbrɔːd/',      '/əˈbrɔːd/',      '[{"pos":"adv.","def":"在国外，到国外","def_en":"in or to a foreign country"}]',    '[{"en":"He went abroad to study.","zh":"他出国留学了。"}]'),
('absence',     '/ˈæbsəns/',      '/ˈæbsəns/',      '[{"pos":"n.","def":"缺席，不在","def_en":"the state of being away"}]',             '[{"en":"His absence was noticed.","zh":"他的缺席被注意到了。"}]'),
('absolute',    '/ˈæbsəluːt/',    '/ˈæbsəluːt/',    '[{"pos":"adj.","def":"绝对的，完全的","def_en":"complete and total"}]',             '[{"en":"It is an absolute truth.","zh":"这是一个绝对的事实。"}]'),
('absorb',      '/əbˈzɔːb/',      '/əbˈzɔːrb/',     '[{"pos":"vt.","def":"吸收，吸引","def_en":"to take in or soak up"}]',              '[{"en":"Plants absorb water from the soil.","zh":"植物从土壤中吸收水分。"}]'),
('abstract',    '/ˈæbstrækt/',    '/ˈæbstrækt/',    '[{"pos":"adj.","def":"抽象的","def_en":"existing in thought or as an idea"}]',     '[{"en":"The concept is too abstract.","zh":"这个概念太抽象了。"}]'),
('abundant',    '/əˈbʌndənt/',    '/əˈbʌndənt/',    '[{"pos":"adj.","def":"丰富的，充裕的","def_en":"existing in large quantities"}]',   '[{"en":"The country has abundant natural resources.","zh":"这个国家有丰富的自然资源。"}]'),
('academic',    '/ˌækəˈdemɪk/',   '/ˌækəˈdemɪk/',   '[{"pos":"adj.","def":"学术的，学院的","def_en":"relating to education and scholarship"}]', '[{"en":"Her academic performance is excellent.","zh":"她的学术表现非常出色。"}]'),
('accelerate',  '/əkˈseləreɪt/',  '/əkˈseləreɪt/',  '[{"pos":"v.","def":"加速，促进","def_en":"to increase in speed"}]',                '[{"en":"The car began to accelerate.","zh":"汽车开始加速。"}]'),
('accept',      '/əkˈsept/',      '/əkˈsept/',      '[{"pos":"vt.","def":"接受，认可","def_en":"to agree to receive something"}]',       '[{"en":"She accepted the job offer.","zh":"她接受了这份工作。"}]'),
('access',      '/ˈækses/',       '/ˈækses/',       '[{"pos":"n.","def":"进入，通道；使用权","def_en":"the means or opportunity to approach"}]', '[{"en":"Students have access to the library.","zh":"学生可以使用图书馆。"}]'),
('accompany',   '/əˈkʌmpəni/',    '/əˈkʌmpəni/',    '[{"pos":"vt.","def":"陪伴，伴随","def_en":"to go somewhere with someone"}]',        '[{"en":"He accompanied her to the station.","zh":"他陪她去了车站。"}]'),
('accomplish',  '/əˈkʌmplɪʃ/',    '/əˈkɑːmplɪʃ/',   '[{"pos":"vt.","def":"完成，实现","def_en":"to succeed in doing something"}]',       '[{"en":"She accomplished her goal.","zh":"她实现了她的目标。"}]'),
('account',     '/əˈkaʊnt/',      '/əˈkaʊnt/',      '[{"pos":"n.","def":"账户；叙述","def_en":"a record of financial transactions"}]',   '[{"en":"I opened a bank account.","zh":"我开了一个银行账户。"}]'),
('accumulate',  '/əˈkjuːmjəleɪt/', '/əˈkjuːmjəleɪt/', '[{"pos":"v.","def":"积累，堆积","def_en":"to gather together or acquire"}]',     '[{"en":"Dust accumulated on the shelf.","zh":"灰尘积在架子上。"}]'),
('accurate',    '/ˈækjərət/',     '/ˈækjərət/',     '[{"pos":"adj.","def":"准确的，精确的","def_en":"correct in all details"}]',          '[{"en":"The report is accurate.","zh":"这份报告是准确的。"}]'),
('achieve',     '/əˈtʃiːv/',      '/əˈtʃiːv/',      '[{"pos":"vt.","def":"达到，取得","def_en":"to succeed in reaching a goal"}]',       '[{"en":"He achieved great success.","zh":"他取得了巨大的成功。"}]'),
('acknowledge', '/əkˈnɒlɪdʒ/',   '/əkˈnɑːlɪdʒ/',   '[{"pos":"vt.","def":"承认，致谢","def_en":"to accept or admit the truth of"}]',    '[{"en":"He acknowledged his mistake.","zh":"他承认了他的错误。"}]'),
('acquire',     '/əˈkwaɪər/',     '/əˈkwaɪər/',     '[{"pos":"vt.","def":"获得，学到","def_en":"to gain possession of"}]',               '[{"en":"She acquired a new skill.","zh":"她学到了一项新技能。"}]');

-- 将以上 20 个示例单词关联到 CET-4 词书（id=1）
-- sort_order 用单词 id 作为排序，保持字母序
INSERT INTO `word_book_items` (`word_book_id`, `word_id`, `sort_order`)
SELECT 1, id, id FROM `words`;

-- 更新 CET-4 词书的单词总数（冗余字段，保持与实际数据一致）
UPDATE `word_books` SET `total_words` = (SELECT COUNT(*) FROM `word_book_items` WHERE `word_book_id` = 1) WHERE `id` = 1;
