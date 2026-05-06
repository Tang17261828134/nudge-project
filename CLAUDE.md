# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 项目概述

Nudge 是基于微学习 + SM-2 间隔重复算法的英语词汇记忆系统，包含微信小程序用户端、PC Web 管理端和 Java SpringBoot 后端。

## 常用命令

### 后端 (Java SpringBoot + Maven)

```bash
cd backend
mvn spring-boot:run          # 启动后端 (localhost:8080)
mvn compile                   # 编译
mvn test                      # 运行测试
mvn clean package             # 打包
```

API 文档: http://localhost:8080/swagger-ui.html

### 管理端 (Vue3 + Vite)

```bash
cd admin
npm install                   # 安装依赖
npm run dev                   # 启动开发服务器 (localhost:3000)
npm run build                 # 生产构建
```

### 小程序端 (uni-app + Vue3)

```bash
cd miniprogram
npm install                   # 安装依赖
npm run dev:mp-weixin         # 编译到微信小程序
```

用微信开发者工具导入 `miniprogram/dist/dev/mp-weixin` 目录预览。

### 数据库初始化

```bash
mysql -u root -p < backend/sql/001_schema.sql
mysql -u root -p < backend/sql/002_seed_data.sql
mysql -u root -p < backend/sql/003_test_user_data.sql
mysql -u root -p < backend/sql/007_test_words.sql
```

## 项目架构

```
Nudge/
├── backend/                  # Java SpringBoot 2.7.18 后端
│   └── src/main/java/com/nudge/backend/
│       ├── config/           # SecurityConfig (双FilterChain), JWT过滤器, CORS
│       ├── common/           # JwtUtil, SM2Util, 统一响应(R<T>), 异常处理
│       └── module/           # auth, admin, user, word, learning, stats, feedback, settings
├── admin/                    # Vue3 + Element Plus + TypeScript 管理端
└── miniprogram/              # uni-app + Vue3 + Pinia 微信小程序
```

## 核心技术要点

### SM-2 间隔重复算法 (`common/util/SM2Util.java`)

纯函数实现，输入: repetitions、EF(易度因子)、间隔天数、质量评分(0-5) → 输出: 新的参数 + 下次复习日期。质量评分由作答正确性 + 反应时间自动推导。

### 双 JWT 过滤器链 (`config/SecurityConfig.java`)

用户端 Token 7天有效，管理端 Token 2小时有效。通过 `type` 字段区分角色 (users 表的 type=0/1/2)，无独立管理员表。

### 数据库 (14张表)

用户系统: users。词汇系统: words, word_books, word_book_items。学习核心: user_word_status(SM-2), learning_sessions, learning_records, review_plans。统计: daily_check_ins, learning_statistics, badges, user_badges。其他: user_feedback, user_settings, user_word_books。

## 注意事项

- 密码当前为明文存储（开发阶段），生产环境应改为 BCrypt
- JWT 密钥在 `application.yml` 中，生产务必更换
- CORS 当前允许所有来源
- 后端需 JDK 17+，MySQL 5.7+/8.0
- 小程序调试需在微信开发者工具中勾选「不校验合法域名」
