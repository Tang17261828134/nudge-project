-- ============================================================
-- Nudge 微学习词汇记忆系统 - 数据库建表脚本
-- MySQL 5.7+ / 8.0+
-- 说明：本脚本会创建数据库和所有业务表
--       已移除原有的 admin_users、roles、permissions 等 RBAC 相关表
--       管理员登录统一使用 users 表，通过 type 字段区分角色
-- ============================================================

-- 创建数据库（如果不存在），使用 utf8mb4 字符集支持中文和 emoji
CREATE DATABASE IF NOT EXISTS nudge DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE nudge;

-- ============================================================
-- 1. 用户系统（统一用户表，管理员和普通用户共用）
-- ============================================================

-- 用户表：系统中所有用户（包括管理员和普通用户）都在这张表中
-- type 字段用来区分角色：0=普通用户, 1=管理员, 2=超级管理员
-- 管理员(type>=1)可以登录管理后台，普通用户(type=0)只能使用小程序
CREATE TABLE IF NOT EXISTS `users` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT           COMMENT '用户ID，自增主键',
    `username`      VARCHAR(32)  NOT NULL                          COMMENT '用户名，只允许大小写字母和数字，3-20位，用于登录和昵称',
    `password`      VARCHAR(256) NOT NULL DEFAULT ''               COMMENT '登录密码（目前明文存储，后续可改为BCrypt加密）',
    `phone`         VARCHAR(20)           DEFAULT NULL              COMMENT '手机号，用户登录后可自行绑定，未绑定时为NULL',
    `avatar_image_id` BIGINT    DEFAULT NULL             COMMENT '头像图片ID，关联 avatar_images 表',
    `type`          TINYINT      NOT NULL DEFAULT 0                COMMENT '用户类型：0=普通用户 1=管理员 2=超级管理员',
    `last_login_at` DATETIME              DEFAULT NULL             COMMENT '最后登录时间',
    `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    `updated_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_users_username` (`username`),        -- 用户名唯一
    UNIQUE KEY `uk_users_phone` (`phone`)               -- 手机号唯一（绑定后不能重复）
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表（管理员+普通用户统一）';

-- ============================================================
-- 2. 词汇系统
-- ============================================================

-- 单词表：存储所有单词的详细信息
CREATE TABLE IF NOT EXISTS `words` (
    `id`               BIGINT       NOT NULL AUTO_INCREMENT        COMMENT '单词ID',
    `spelling`         VARCHAR(128) NOT NULL                       COMMENT '单词拼写，如 abandon',
    `phonetic_uk`      VARCHAR(128) NOT NULL DEFAULT ''            COMMENT '英式音标，如 /əˈbændən/',
    `phonetic_us`      VARCHAR(128) NOT NULL DEFAULT ''            COMMENT '美式音标',
    `meanings`         JSON         NOT NULL                       COMMENT '释义数组，格式: [{"pos":"n.","def":"含义","def_en":"meaning"}]',
    `example_sentences` JSON                 DEFAULT NULL          COMMENT '例句数组，格式: [{"en":"...","zh":"..."}]',
    `audio_uk_url`     VARCHAR(512) NOT NULL DEFAULT ''            COMMENT '英式发音音频URL',
    `audio_us_url`     VARCHAR(512) NOT NULL DEFAULT ''            COMMENT '美式发音音频URL',
    `tags`             VARCHAR(512) NOT NULL DEFAULT ''            COMMENT '标签，逗号分隔，如 CET4,高频',
    `stage`            TINYINT      NOT NULL DEFAULT 0             COMMENT '阶段：0-8，初始值0，学习进度标记',
    `easiness_factor`  DECIMAL(4,2) NOT NULL DEFAULT 2.50          COMMENT '易度因子EF：1.30-2.50，初始值2.50',
    `next_review_at`   DATETIME              DEFAULT NULL          COMMENT '下次复习时间（学习过的单词才会有值）',
    `created_at`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_words_spelling` (`spelling`),          -- 单词拼写唯一
    KEY `idx_words_stage` (`stage`)                      -- 按阶段查询索引
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='单词表';

-- 词书表：一本词书包含多个单词，如 CET-4、CET-6 等
CREATE TABLE IF NOT EXISTS `word_books` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT             COMMENT '词书ID',
    `name`        VARCHAR(128) NOT NULL                            COMMENT '词书名称，如 CET-4 核心词汇',
    `description` VARCHAR(512) NOT NULL DEFAULT ''                 COMMENT '词书描述',
    `cover_url`   VARCHAR(512) NOT NULL DEFAULT ''                 COMMENT '封面图片URL',
    `total_words` INT          NOT NULL DEFAULT 0                  COMMENT '单词总数（冗余字段，方便前端展示）',
    `category`    VARCHAR(64)  NOT NULL DEFAULT ''                 COMMENT '分类，如 考试词汇、基础词汇',
    `sort_order`  INT          NOT NULL DEFAULT 0                  COMMENT '排序权重，数字越小越靠前',
    `status`      TINYINT      NOT NULL DEFAULT 1                  COMMENT '状态：0=隐藏 1=已发布',
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='词书表';

-- 词书-单词关联表：记录哪些单词属于哪本词书
CREATE TABLE IF NOT EXISTS `word_book_items` (
    `id`           BIGINT NOT NULL AUTO_INCREMENT                  COMMENT '关联ID',
    `word_book_id` BIGINT NOT NULL                                 COMMENT '词书ID',
    `word_id`      BIGINT NOT NULL                                 COMMENT '单词ID',
    `sort_order`   INT    NOT NULL DEFAULT 0                       COMMENT '单词在词书中的排序',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_book_word` (`word_book_id`, `word_id`),         -- 同一本词书中不能重复添加同一个单词
    KEY `idx_word_id` (`word_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='词书单词关联表';

-- ============================================================
-- 3. 学习系统（基于 SM-2 间隔重复算法）
-- ============================================================

-- 用户单词状态表：SM-2 算法的核心数据表
-- 记录每个用户对每个单词的学习进度、掌握程度、下次复习时间等
-- mastery_level 掌握等级：0=新词 → 1=学习中 → 2=复习中 → 3=已掌握
CREATE TABLE IF NOT EXISTS `user_word_status` (
    `id`              BIGINT        NOT NULL AUTO_INCREMENT        COMMENT '记录ID',
    `user_id`         BIGINT        NOT NULL                       COMMENT '用户ID',
    `word_id`         BIGINT        NOT NULL                       COMMENT '单词ID',
    `word_book_id`    BIGINT        NOT NULL DEFAULT 0             COMMENT '所属词书ID',
    `mastery_level`   TINYINT       NOT NULL DEFAULT 0             COMMENT '掌握等级：0=新词 1=学习中 2=复习中 3=已掌握',
    `easiness_factor` DECIMAL(4,2)  NOT NULL DEFAULT 2.50          COMMENT 'SM-2 易度因子，默认2.50，最小1.30，越大表示越容易记住',
    `interval_days`   INT           NOT NULL DEFAULT 0             COMMENT '当前复习间隔天数，由SM-2算法计算',
    `repetitions`     INT           NOT NULL DEFAULT 0             COMMENT '连续正确次数',
    `next_review_date` DATE                  DEFAULT NULL          COMMENT '下次复习日期，SM-2算法计算的推荐复习时间',
    `last_review_date` DATE                  DEFAULT NULL          COMMENT '上次复习日期',
    `total_reviews`   INT           NOT NULL DEFAULT 0             COMMENT '总复习次数',
    `correct_count`   INT           NOT NULL DEFAULT 0             COMMENT '回答正确次数',
    `wrong_count`     INT           NOT NULL DEFAULT 0             COMMENT '回答错误次数',
    `created_at`      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_word` (`user_id`, `word_id`),              -- 每个用户对每个单词只有一条状态记录
    KEY `idx_uws_user_next_review` (`user_id`, `next_review_date`),-- 查询到期需要复习的单词
    KEY `idx_uws_user_mastery` (`user_id`, `mastery_level`),       -- 按掌握等级统计
    KEY `idx_uws_user_book` (`user_id`, `word_book_id`)            -- 按词书查询
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户单词状态表(SM-2算法核心)';

-- 学习会话表：记录每次学习的概况（学新词 or 复习）
CREATE TABLE IF NOT EXISTS `learning_sessions` (
    `id`               BIGINT      NOT NULL AUTO_INCREMENT         COMMENT '会话ID',
    `user_id`          BIGINT      NOT NULL                        COMMENT '用户ID',
    `word_book_id`     BIGINT               DEFAULT NULL           COMMENT '本次学习的词书ID',
    `session_type`     VARCHAR(20) NOT NULL                        COMMENT '会话类型：NEW=学新词 REVIEW=复习',
    `total_words`      INT         NOT NULL DEFAULT 0              COMMENT '本次学习/复习的单词数',
    `correct_count`    INT         NOT NULL DEFAULT 0              COMMENT '回答正确数',
    `wrong_count`      INT         NOT NULL DEFAULT 0              COMMENT '回答错误数',
    `duration_seconds` INT         NOT NULL DEFAULT 0              COMMENT '本次学习耗时（秒）',
    `status`           VARCHAR(16) NOT NULL DEFAULT 'IN_PROGRESS'  COMMENT '会话状态：IN_PROGRESS=进行中 COMPLETED=已完成 ABANDONED=已放弃',
    `started_at`       DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '开始时间',
    `completed_at`     DATETIME             DEFAULT NULL           COMMENT '完成时间',
    PRIMARY KEY (`id`),
    KEY `idx_ls_user_date` (`user_id`, `started_at`)               -- 按用户和时间查询
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习会话表';

-- 学习记录表：每道题的答题详情（不可变日志，只追加不修改）
CREATE TABLE IF NOT EXISTS `learning_records` (
    `id`               BIGINT      NOT NULL AUTO_INCREMENT         COMMENT '记录ID',
    `user_id`          BIGINT      NOT NULL                        COMMENT '用户ID',
    `session_id`       BIGINT               DEFAULT NULL           COMMENT '所属会话ID',
    `word_id`          BIGINT      NOT NULL                        COMMENT '单词ID',
    `question_type`    VARCHAR(32) NOT NULL DEFAULT ''              COMMENT '题型：MEANING_SELECT=选释义 SPELLING=拼写 LISTENING=听力 SENTENCE_FILL=填空',
    `is_correct`       TINYINT     NOT NULL                        COMMENT '是否正确：0=错误 1=正确',
    `response_time_ms` INT         NOT NULL DEFAULT 0              COMMENT '作答时间（毫秒）',
    `quality_score`    TINYINT     NOT NULL DEFAULT 0              COMMENT 'SM-2质量评分：0-5分，0=完全不会 5=非常熟练',
    `created_at`       DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_lr_user_word` (`user_id`, `word_id`),                 -- 按用户和单词查询
    KEY `idx_lr_session` (`session_id`)                            -- 按会话查询
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习记录表（不可变日志）';

-- 复习计划表：由SM-2算法生成的每日复习计划
CREATE TABLE IF NOT EXISTS `review_plans` (
    `id`          BIGINT      NOT NULL AUTO_INCREMENT              COMMENT '计划ID',
    `user_id`     BIGINT      NOT NULL                             COMMENT '用户ID',
    `word_id`     BIGINT      NOT NULL                             COMMENT '单词ID',
    `review_date` DATE        NOT NULL                             COMMENT '计划复习日期',
    `status`      VARCHAR(16) NOT NULL DEFAULT 'PENDING'           COMMENT '状态：PENDING=待复习 DONE=已完成 SKIPPED=已跳过',
    `created_at`  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_word_date` (`user_id`, `word_id`, `review_date`),
    KEY `idx_rp_user_date_status` (`user_id`, `review_date`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='复习计划表';

-- ============================================================
-- 4. 统计与激励系统
-- ============================================================

-- 每日打卡表：记录用户每天的学习概况
CREATE TABLE IF NOT EXISTS `daily_check_ins` (
    `id`               BIGINT  NOT NULL AUTO_INCREMENT             COMMENT '打卡ID',
    `user_id`          BIGINT  NOT NULL                            COMMENT '用户ID',
    `check_in_date`    DATE    NOT NULL                            COMMENT '打卡日期',
    `words_learned`    INT     NOT NULL DEFAULT 0                  COMMENT '当日学习新词数',
    `words_reviewed`   INT     NOT NULL DEFAULT 0                  COMMENT '当日复习词数',
    `duration_seconds` INT     NOT NULL DEFAULT 0                  COMMENT '当日学习总时长（秒）',
    `created_at`       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_date` (`user_id`, `check_in_date`)         -- 每个用户每天只有一条打卡记录
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='每日打卡表';

-- 学习统计表：去规范化的聚合数据，避免每次都做复杂统计查询
CREATE TABLE IF NOT EXISTS `learning_statistics` (
    `id`                   BIGINT  NOT NULL AUTO_INCREMENT         COMMENT '统计ID',
    `user_id`              BIGINT  NOT NULL                        COMMENT '用户ID',
    `total_words_learned`  INT     NOT NULL DEFAULT 0              COMMENT '累计学习单词数（学过的总数）',
    `total_words_mastered` INT     NOT NULL DEFAULT 0              COMMENT '累计掌握单词数（mastery_level=3）',
    `total_study_days`     INT     NOT NULL DEFAULT 0              COMMENT '累计学习天数',
    `current_streak`       INT     NOT NULL DEFAULT 0              COMMENT '当前连续打卡天数',
    `longest_streak`       INT     NOT NULL DEFAULT 0              COMMENT '历史最长连续打卡天数',
    `total_study_seconds`  INT     NOT NULL DEFAULT 0              COMMENT '累计学习时长（秒）',
    `last_study_date`      DATE             DEFAULT NULL           COMMENT '最后一次学习的日期',
    `updated_at`           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`)                            -- 每个用户只有一条统计记录
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习统计表（聚合数据）';

-- 徽章定义表：系统中有哪些徽章可以获得
CREATE TABLE IF NOT EXISTS `badges` (
    `id`              BIGINT       NOT NULL AUTO_INCREMENT         COMMENT '徽章ID',
    `badge_code`      VARCHAR(64)  NOT NULL                        COMMENT '徽章编码，如 STREAK_3',
    `badge_name`      VARCHAR(128) NOT NULL                        COMMENT '徽章名称，如 初露锋芒',
    `badge_desc`      VARCHAR(256) NOT NULL DEFAULT ''             COMMENT '徽章描述，如 连续学习3天',
    `icon_url`        VARCHAR(512) NOT NULL DEFAULT ''             COMMENT '徽章图标URL',
    `condition_type`  VARCHAR(64)  NOT NULL                        COMMENT '达成条件类型：STREAK_DAYS=连续天数 WORDS_MASTERED=掌握词数 TOTAL_DAYS=累计天数',
    `condition_value` INT          NOT NULL DEFAULT 0              COMMENT '条件阈值，如 STREAK_DAYS+3 表示连续3天',
    `created_at`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_badge_code` (`badge_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='徽章定义表';

-- 用户徽章表：记录用户获得了哪些徽章
CREATE TABLE IF NOT EXISTS `user_badges` (
    `id`        BIGINT   NOT NULL AUTO_INCREMENT                   COMMENT '记录ID',
    `user_id`   BIGINT   NOT NULL                                  COMMENT '用户ID',
    `badge_id`  BIGINT   NOT NULL                                  COMMENT '徽章ID',
    `earned_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP        COMMENT '获得时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_badge` (`user_id`, `badge_id`)             -- 同一个徽章只能获得一次
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户徽章表';

-- ============================================================
-- 5. 反馈与设置
-- ============================================================

-- 用户反馈表：用户可以提交反馈
CREATE TABLE IF NOT EXISTS `user_feedback` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT            COMMENT '反馈ID',
    `user_id`      BIGINT       NOT NULL                           COMMENT '提交反馈的用户ID',
    `content`      TEXT         NOT NULL                           COMMENT '反馈内容',
    `images`       JSON                  DEFAULT NULL              COMMENT '截图URL数组，如 ["url1","url2"]',
    `status`       TINYINT      NOT NULL DEFAULT 0                 COMMENT '处理状态：0=待处理 1=处理中 2=已解决',
    `created_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_feedback_user` (`user_id`),
    KEY `idx_feedback_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户反馈表';

-- 用户设置表：每个用户的个性化学习设置
CREATE TABLE IF NOT EXISTS `user_settings` (
    `id`               BIGINT      NOT NULL AUTO_INCREMENT         COMMENT '设置ID',
    `user_id`          BIGINT      NOT NULL                        COMMENT '用户ID',
    `daily_new_words`  INT         NOT NULL DEFAULT 20             COMMENT '每日新词数量目标',
    `reminder_enabled` TINYINT     NOT NULL DEFAULT 0              COMMENT '是否开启学习提醒：0=关闭 1=开启',
    `reminder_time`    TIME        NOT NULL DEFAULT '08:00:00'     COMMENT '每日提醒时间',
    `auto_play_audio`  TINYINT     NOT NULL DEFAULT 1              COMMENT '是否自动播放发音：0=关闭 1=开启',
    `preferred_accent` VARCHAR(10) NOT NULL DEFAULT 'us'           COMMENT '发音偏好：us=美式 uk=英式',
    `created_at`       DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`       DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户设置表';

-- 用户词书选择表：记录用户选择了哪些词书，以及当前正在学习哪一本
CREATE TABLE IF NOT EXISTS `user_word_books` (
    `id`           BIGINT   NOT NULL AUTO_INCREMENT                COMMENT '记录ID',
    `user_id`      BIGINT   NOT NULL                               COMMENT '用户ID',
    `word_book_id` BIGINT   NOT NULL                               COMMENT '词书ID',
    `is_current`   TINYINT  NOT NULL DEFAULT 0                     COMMENT '是否为当前学习的词书：0=否 1=是（同一用户只能有一本当前词书）',
    `started_at`   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP     COMMENT '开始学习时间',
    `created_at`   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_book` (`user_id`, `word_book_id`),         -- 同一用户不能重复选择同一本词书
    KEY `idx_user_current` (`user_id`, `is_current`)               -- 快速查询用户当前词书
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户词书选择表';
