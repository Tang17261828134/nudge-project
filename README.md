# Nudge - 微学习词汇记忆系统

基于**微学习 + 艾宾浩斯遗忘曲线 (SM-2 算法)** 的英语词汇记忆系统，支持 3-5 分钟碎片化学习，通过科学间隔重复帮助用户高效记忆单词。

## 项目架构

```
Nudge/
├── backend/     # 后端服务 - Java SpringBoot + MyBatis + MySQL
├── miniprogram/ # 微信小程序 - uni-app + Vue3 + Pinia
└── admin/       # PC管理端 - Vue3 + Element Plus + Vite
```

## 技术栈

| 层级 | 技术选型 |
|------|----------|
| 后端框架 | SpringBoot 2.7.18 + Spring Security |
| ORM | MyBatis + PageHelper |
| 数据库 | MySQL 5.7+ / 8.0 |
| 认证 | JWT (双Token策略: 用户端7天 / 管理端2小时) |
| 密码存储 | 明文存储（开发阶段，后续可升级为 BCrypt） |
| 权限控制 | 基于 users 表 type 字段的角色区分（0=普通用户 1=管理员 2=超级管理员） |
| 小程序 | uni-app + Vue3 + Pinia + Sass |
| 管理端 | Vue3 + Element Plus + Vue Router + Axios |
| 构建工具 | Maven (后端) / Vite (前端) |
| API文档 | SpringDoc OpenAPI (Swagger UI) |

## 核心功能

### 用户端 (微信小程序)

- **SM-2 间隔复习**: 基于艾宾浩斯遗忘曲线，自动计算每个单词的最佳复习时间
- **微学习模式**: 支持 3-5 分钟碎片化学习，每次学习指定数量的新词
- **学习流程**: 开始学习 → 单词练习（选择/拼写） → 完成会话 → 学习总结
- **词书选择**: 支持 CET-4、CET-6、考研英语等多词书
- **每日打卡**: 连续学习天数统计 + 成就徽章系统
- **个性化设置**: 每日新词数、发音偏好 (美式/英式)、学习提醒
- **意见反馈**: 分类提交反馈，管理员通过状态流转处理

### 管理端 (PC Web)

- **仪表盘**: 系统概览统计
- **单词管理**: CRUD + 搜索筛选 + 分页
- **词书管理**: 词书 CRUD + 双面板单词分配
- **用户管理**: 用户列表（搜索/筛选/排序）+ 创建用户 + 删除用户 + 用户详情（含学习数据、当前词书、打卡日历、记忆曲线、勋章）
- **超级管理员权限**: 修改用户类型（普通用户/管理员/超级管理员）
- **个人中心**: 查看/修改个人资料、修改密码、绑定手机号
- **反馈管理**: 状态流转处理（待处理 → 处理中 → 已解决）

## 用户角色说明

系统采用统一的 `users` 表，通过 `type` 字段区分角色（已移除独立的管理员表和 RBAC 权限系统）：

| type 值 | 角色 | 说明 |
|---------|------|------|
| 0 | 普通用户 | 只能使用小程序端 |
| 1 | 管理员 | 可以登录管理后台，管理用户/单词/词书/反馈 |
| 2 | 超级管理员 | 在管理员基础上，额外拥有"修改其他用户类型"的权限 |

## 环境要求

- **JDK**: 11+
- **Maven**: 3.6+
- **MySQL**: 5.7+ 或 8.0
- **Node.js**: 18+ (推荐 LTS)
- **微信开发者工具** (小程序调试)

## 快速开始

### 1. 初始化数据库

```bash
# 登录 MySQL，依次执行建表和种子数据脚本
mysql -u root -p < backend/sql/001_schema.sql   # 建表（14张表）
mysql -u root -p < backend/sql/002_seed_data.sql # 基础数据（管理员、徽章、词书、20个单词）
mysql -u root -p < backend/sql/003_test_user_data.sql # 测试数据（10个用户 + 完整学习记录）
mysql -u root -p < backend/sql/007_test_words.sql # 额外100个测试单词
```

> 默认创建数据库 `nudge`，包含 14 张表 + 超级管理员账号 + 示例词书和单词数据。

### 2. 配置后端

编辑 `backend/src/main/resources/application.yml`，修改数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/nudge?useUnicode=true&characterEncoding=UTF-8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root        # 改为你的 MySQL 用户名
    password: root        # 改为你的 MySQL 密码
```

### 3. 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端启动后运行在 `http://localhost:8080`，API 文档地址: `http://localhost:8080/swagger-ui.html`

### 4. 启动管理端

```bash
cd admin
npm install
npm run dev
```

浏览器访问 `http://localhost:3000`，使用管理员账号登录:

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | admin123 | 超级管理员 |

### 5. 启动小程序

```bash
cd miniprogram
npm install
npm run dev:mp-weixin
```

用**微信开发者工具**导入 `miniprogram/dist/dev/mp-weixin` 目录即可预览。

> 小程序需在微信开发者工具中配置合法请求域名，开发阶段可在「详情 → 本地设置」中勾选「不校验合法域名」。

### 6. 测试用户

执行 `003_test_user_data.sql` 后可用以下测试账号：

**管理端登录**（type ≥ 1 才能登录管理后台）：

| 用户名 | 密码 | 类型 | 特征 |
|--------|------|------|------|
| admin | admin123 | 超管 (type=2) | 最高权限，id=1 |
| daren | 123456 | 管理员 (type=1) | 深度学习者，30天打卡 |
| kaoyan | 123456 | 超管 (type=2) | 考研备考，10天打卡 |
| liuyang | 123456 | 管理员 (type=1) | 未绑定手机，无学习记录 |

**仅小程序端**（type=0，无法登录管理后台）：

| 用户名 | 密码 | 特征 |
|--------|------|------|
| xiaoming | 123456 | 活跃学习者，14天连续打卡 |
| lihua | 123456 | 高级学习者，108词已掌握 |
| yingyu | 123456 | 新手，1天打卡，未绑定手机 |
| zhangwei | 123456 | 中等水平，5天打卡 |
| wangling | 123456 | 刚开始，2天打卡 |
| chenxi | 123456 | 坚持打卡22天 |
| sunhao | 123456 | 断断续续，零散3天打卡 |

## 项目结构详解

### 后端模块划分

```
backend/src/main/java/com/nudge/backend/
├── NudgeBackendApplication.java     # 启动类
├── common/
│   ├── constant/AppConstants.java   # 全局常量
│   ├── exception/                   # 统一异常处理
│   ├── result/                      # 统一响应封装 R<T>、PageResult
│   └── util/
│       ├── JwtUtil.java             # JWT 工具 (双Token)
│       └── SM2Util.java             # SM-2 算法 (纯函数)
├── config/
│   ├── SecurityConfig.java          # Spring Security 双FilterChain
│   ├── JwtAuthenticationFilter.java # JWT 认证过滤器
│   └── CorsConfig.java             # 跨域配置
└── module/
    ├── auth/       # 认证模块 (用户名密码登录 + Token刷新)
    ├── admin/      # 管理端 (用户管理 + 个人中心)
    ├── user/       # 用户信息
    ├── word/       # 单词 + 词书管理
    ├── learning/   # 学习会话 + SM-2 计算 (核心)
    ├── stats/      # 打卡统计 + 徽章系统
    ├── feedback/   # 用户反馈
    └── settings/   # 用户设置
```

### SM-2 算法说明

系统采用 SuperMemo SM-2 间隔重复算法，核心逻辑位于 `SM2Util.java`:

- **输入**: 连续正确次数 (repetitions)、易度因子 (EF)、当前间隔天数、质量评分 (0-5)
- **输出**: 新的 repetitions、EF、间隔天数、下次复习日期
- **质量评分推导**: 根据作答正确性 + 反应时间自动计算 (< 4秒 → 5分, 4-10秒 → 4分, > 10秒 → 3分, 错误 → 1分)
- **掌握等级**: 0=新词, 1=学习中, 2=复习中, 3=已掌握 (连续正确 ≥ 5 次且 EF ≥ 2.0)

### 数据库表结构 (14张表)

| 分类 | 表名 | 说明 |
|------|------|------|
| 用户系统 | users | 统一用户表（含用户名、密码、type角色字段） |
| 词汇系统 | words | 单词 (JSON释义+例句) |
| | word_books | 词书 |
| | word_book_items | 词书-单词关联 |
| 学习系统 | user_word_status | 用户单词状态 (SM-2核心) |
| | learning_sessions | 学习会话 |
| | learning_records | 学习记录 (不可变日志) |
| | review_plans | 复习计划 |
| 统计激励 | daily_check_ins | 每日打卡 |
| | learning_statistics | 学习统计聚合 |
| | badges / user_badges | 徽章定义 / 用户徽章 |
| 其他 | user_feedback | 用户反馈 |
| | user_settings | 用户设置 |
| | user_word_books | 用户词书选择 |

### API 接口文档

统一响应格式：`{ code: 0, message: "ok", data: ... }`（code=0 成功，非0 业务错误）
分页响应：`{ code: 0, data: { list: [...], total: 100 } }`
认证方式：请求头携带 `Authorization: Bearer <token>`

#### 用户端 API（/api/v1）

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| POST | `/auth/register` | 用户注册（用户名+密码） | 否 |
| POST | `/auth/login` | 用户登录，返回双Token | 否 |
| POST | `/auth/token/refresh` | 刷新Token | 否 |
| GET | `/user/profile` | 查看个人资料 | 是 |
| PUT | `/user/profile/username` | 修改用户名 | 是 |
| PUT | `/user/profile/password` | 修改密码（需旧密码） | 是 |
| PUT | `/user/profile/avatar` | 修改头像 | 是 |
| PUT | `/user/profile/phone` | 绑定/修改手机号 | 是 |
| POST | `/learning/sessions/start` | 开始学习会话 | 是 |
| POST | `/learning/sessions/{id}/submit` | 提交单题答案（触发SM-2计算） | 是 |
| GET | `/learning/sessions/{id}/result` | 学习会话结果 | 是 |
| GET | `/review/today` | 今日待复习单词列表 | 是 |
| POST | `/review/submit` | 提交复习答案 | 是 |
| GET | `/word-books` | 词书列表 | 是 |
| GET | `/word-books/{id}` | 词书详情（含进度） | 是 |
| POST | `/stats/check-in` | 每日打卡 | 是 |
| GET | `/stats/dashboard` | 学习数据看板 | 是 |
| GET | `/stats/calendar?year=&month=` | 学习日历（按月） | 是 |
| GET | `/stats/badges` | 已获徽章列表 | 是 |
| POST | `/feedback` | 提交反馈 | 是 |
| GET | `/feedback/mine` | 查看我的反馈 | 是 |
| GET | `/settings` | 查看学习设置 | 是 |
| PUT | `/settings` | 更新学习设置 | 是 |

#### 管理端 API（/api/v1/admin）

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | `/auth/login` | 管理员登录 | 否 |
| POST | `/auth/token/refresh` | 刷新Token | 否 |
| GET | `/dashboard/stats` | 仪表盘统计数据 | 管理员 |
| GET | `/app-users` | 用户列表（分页+搜索+排序） | 管理员 |
| GET | `/app-users/{id}/detail` | 用户详情（学习数据+日历） | 管理员 |
| POST | `/app-users` | 创建用户 | 管理员 |
| DELETE | `/app-users/{id}` | 删除用户 | 管理员 |
| PUT | `/app-users/{id}/type` | 修改用户类型 | 超管 |
| GET | `/profile` | 查看个人资料 | 管理员 |
| PUT | `/profile` | 修改个人资料 | 管理员 |
| PUT | `/profile/password` | 修改密码 | 管理员 |
| PUT | `/profile/phone` | 绑定手机号 | 管理员 |
| PUT | `/profile/avatar` | 修改头像 | 管理员 |
| GET | `/words` | 单词列表（分页+搜索+排序） | 管理员 |
| POST | `/words` | 新增单词 | 管理员 |
| GET | `/words/{id}` | 单词详情 | 管理员 |
| PUT | `/words/{id}` | 编辑单词 | 管理员 |
| DELETE | `/words/{id}` | 删除单词 | 管理员 |
| GET | `/word-books` | 词书列表 | 管理员 |
| POST | `/word-books` | 创建词书 | 管理员 |
| PUT | `/word-books/{id}` | 编辑词书 | 管理员 |
| DELETE | `/word-books/{id}` | 删除词书 | 管理员 |
| GET | `/word-books/{id}/words` | 词书内单词列表 | 管理员 |
| POST | `/word-books/{id}/words` | 词书批量添加单词 | 管理员 |
| DELETE | `/word-books/{id}/words/{wordId}` | 从词书移除单词 | 管理员 |
| GET | `/feedback` | 反馈列表（可按状态筛选） | 管理员 |
| PUT | `/feedback/{id}/status` | 更新反馈状态（0→1→2） | 管理员 |

> Swagger UI 地址：`http://localhost:8080/swagger-ui.html`，启动后端后可在线调试所有接口。

## 默认数据

种子数据 (`002_seed_data.sql`) 包含:

- 1 个超级管理员: `admin / admin123` (type=2)
- 10 个成就徽章 (连续打卡、掌握单词数、累计学习天数)
- 4 本示例词书: CET-4 核心词汇、CET-6 核心词汇、考研英语词汇、日常基础词汇
- 20 个 CET-4 示例单词 (含音标、JSON释义、例句)

测试数据 (`003_test_user_data.sql` + `007_test_words.sql`) 额外包含:

- 10 个测试用户（覆盖三种角色类型，含已绑定/未绑定手机号的混合场景）
- 多样化的学习进度数据（新词→学习中→复习中→已掌握各阶段分散在不同用户）
- 连续打卡记录（14天/30天/22天/零散等多种模式）
- 学习会话和答题记录（含不同题型和SM-2质量评分）
- 徽章获得记录（2-6个徽章不等，覆盖各种达成条件）
- 用户反馈数据（含待处理/处理中/已解决三种状态）
- 100个额外测试单词（用于填充CET-6和考研词书）

## 生产部署注意

1. **修改 JWT 密钥**: `application.yml` 中的 `jwt.secret` 务必更换为随机强密钥
2. **密码加密**: 当前密码为明文存储（开发阶段），生产环境应改为 BCrypt 加密
3. **修改管理员密码**: 首次登录后立即修改超级管理员密码
4. **CORS 配置**: `CorsConfig.java` 当前允许所有来源，生产环境应限制为实际域名
6. **HTTPS**: 生产环境务必启用 HTTPS

## License

本项目仅供学习交流使用。
