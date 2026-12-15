# 家晤 (Family Meeting) — 项目文档

> 最后更新：2026-07-06

---

## 目录

1. [项目概述](#1-项目概述)
2. [旧版架构（legacy/ — 已归档）](#2-旧版架构legacy--已归档)
3. [目标架构（进行中 🚧）](#3-目标架构进行中-)
4. [功能清单](#4-功能清单)
5. [数据库设计](#5-数据库设计)
6. [AI 能力](#6-ai-能力)
7. [小程序页面路由](#7-小程序页面路由)
8. [API 设计](#8-api-设计)
9. [迁移计划](#9-迁移计划)
10. [部署方案](#10-部署方案)
11. [环境信息](#11-环境信息)

---

## 1. 项目概述

**家晤** — 你的 AI 亲子沟通教练。以专业教育心理学家身份，为父母提供即时、结构化、可执行的亲子沟通建议。

核心理念：**打开即聊**，无需创建家庭、无需邀请成员、无需填写表单。用户以自然语言倾诉育儿困扰，AI 以对话方式回应，在回复中嵌入情绪分析、沟通脚本和避坑指南。

- **小程序名称**：家晤
- **AppID**：`wx55340aa5e9d3729c`
- **云开发环境**：`family-meeting-1gqrg61m913ef94c`
- **代码仓库**：https://gitee.com/yahuD/family-meeting.git

### 核心定位（2026-06-17 重定位）

> 单人 AI 对话教练工具。用户打开即用，以对话方式获得专业亲子沟通指导。所有功能围绕"降低使用门槛、即时获得洞察"展开。

### 相比旧版的根本变化

| 旧版 | 新版 |
|------|------|
| 需要创建/加入家庭才能完整体验 | 单人开箱即用 |
| 议题录入表单（textarea + 年龄选择） | 对话式聊天，自然语言输入 |
| 4 个 Tab（首页/记录/活动/我的） | 3 个 Tab（AI对话/一刻/我的） |
| 多个功能模块松散关联 | 聚焦 AI 对话一个核心 |
| AI 非流式返回、等待时间长 | SSE 流式回复、实时感 |

---

## 2. 旧版架构（legacy/ — 已归档）

> ⚠️ 以下为旧版微信原生小程序架构，代码已移入 `legacy/` 目录，仅作迁移参考。新版架构见第 3 节。

### 2.1 技术栈（旧版）

| 层面 | 技术选型 |
|------|----------|
| **前端框架** | 微信小程序原生框架 |
| **UI 组件库** | TDesign Miniprogram v1.13.1 |
| **后端服务** | 微信云开发 CloudBase（Serverless） |
| **云函数运行时** | Node.js（wx-server-sdk） |
| **数据库** | CloudBase 文档型数据库（类 MongoDB） |
| **文件存储** | CloudBase 云存储 |
| **AI 服务** | DeepSeek API（chat/completions） |
| **用户认证** | 微信 OpenID（自动登录） |

### 2.2 架构图（旧版）

```
┌──────────────────────────────────────────────────────┐
│                    微信小程序客户端                     │
│  ┌─────────┐ ┌──────────┐ ┌─────────┐ ┌───────────┐ │
│  │ 首页     │ │ 记录      │ │ 活动     │ │ 我的       │ │
│  │ index   │ │ records  │ │ activity│ │ profile   │ │
│  └────┬────┘ └────┬─────┘ └────┬────┘ └─────┬─────┘ │
│       └────────────┴────────────┴────────────┘       │
│                         │                             │
│              7 个子包 (subPackages)                    │
│       family/meeting/profile/activity/kid/system/ai   │
└─────────────────────────┬────────────────────────────┘
                          │ wx.cloud.callFunction()
                          │ wx.cloud.database()
                          ▼
┌──────────────────────────────────────────────────────┐
│                微信云开发 CloudBase                     │
│  ┌──────────────┐  ┌──────────────┐  ┌────────────┐  │
│  │ 云函数        │  │ 文档数据库    │  │ 云存储      │  │
│  │ (12个函数)    │  │ (16个集合)    │  │ (头像/照片)  │  │
│  └──────┬───────┘  └──────────────┘  └────────────┘  │
│         │                                              │
│         │ HTTPS (Node.js https module)                 │
│         ▼                                              │
│  ┌──────────────┐                                     │
│  │ DeepSeek API  │ (AI 议程/活动推荐)                   │
│  └──────────────┘                                     │
└──────────────────────────────────────────────────────┘
```

### 2.3 旧版存在的问题

1. **无独立后端服务**：所有逻辑在云函数中，难以做复杂业务编排和事务管理
2. **数据库局限性**：文档型数据库不支持关联查询、事务能力弱
3. **AI 能力薄弱**：仅调用 DeepSeek 做简单推荐，无专业教育领域知识注入
4. **无管理后台**：数据统计、用户管理等需求无法满足
5. **小程序绑定微信**：无法扩展到其他平台（支付宝、抖音等）
6. **无缓存层**：热点数据每次查询数据库，性能受限
7. **议题录入门槛高**：用户需要离开聊天语境、组织语言、填写表单后才能获得 AI 建议，认知负担过重
8. **功能臃肿**：家庭管理、计划议程、亲子活动、积分奖励等功能使用频率低，增加用户学习成本
9. **身份混淆**：儿童专属页面导致使用者在家长/儿童身份间切换，操作体验混乱

---

## 3. 目标架构（已完成 ✅）

### 3.1 技术栈

| 层面 | 技术选型 | 说明 |
|------|----------|------|
| **小程序** | Uni-app (Vue3) | 跨端能力，一套代码多端运行 |
| **后端服务** | Java Spring Boot 3.x（若依框架） | RESTful API + JSONL 流式响应 |
| **数据库** | MySQL 8.0 | 关系型数据库，支持事务和关联查询 |
| **缓存** | Redis 7.x | Token 管理、频率限制、AI 上下文缓存 |
| **AI 服务** | Spring Boot 集成 AI SDK | 教育专家身份 Prompt 工程 + SSE 流式 |
| **部署** | 宝塔面板 + Nginx | Java 项目托管 + 反向代理 |
| **云平台** | 腾讯云 CloudBase | 混合架构部署 |

> 管理后台（Vue3 + TDesign Vue）已完成。包含仪表盘(ECharts图表)、对话监控(含用户画像查看)、用户管理(含一键清空数据)、观察记录管理、系统设置(AI引擎配置)。

### 3.2 目标架构图

```
┌─────────────────────────────────────────────────────────────┐
│                        客户端层                               │
│  ┌──────────────────────────────────────────────────────┐   │
│  │  Uni-app 小程序 (3 Tab: AI对话 / 一刻 / 我的)           │   │
│  └────────────────────────┬─────────────────────────────┘   │
└───────────────────────────┼─────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                    Nginx (反向代理 + HTTPS)                     │
└─────────────────────────┬───────────────────────────────────┘
                          │
                          ▼
┌─────────────────────────────────────────────────────────────┐
│              Spring Boot 3.x (RESTful API + SSE)              │
│  ┌──────────┐ ┌──────────────┐ ┌──────────┐ ┌───────────┐ ┌──────────┐  │
│  │ 认证模块  │ │ AI 聊天引擎   │ │ 对话管理  │ │ 用户资料   │ │ 育儿挑战   │  │
│  │ Auth     │ │ AiChatService│ │ Conv CRUD│ │ Profile   │ │ Challenge│  │
│  └──────────┘ └──────┬───────┘ └──────────┘ └───────────┘ └──────────┘  │
│                      │                                       │           │
│  ┌───────────────────┼───────────────────────────────────┐   │           │
│  │            AI 教育专家 Prompt 层                        │   │           │
│  │  - 系统提示词：20年儿童教育心理学家                        │   │           │
│  │  - 上下文管理：保留最近 N 条对话                          │   │           │
│  │  - 结构化回复：共情→情绪分析→沟通脚本→避坑指南              │   │           │
│  │  - 子代年龄注入：根据孩子发展阶段给出适配建议               │   │           │
│  │  - 快捷场景卡片：预设 8-12 个常见育儿场景                  │   │           │
│  │  - 挑战回顾生成：周打卡数据 → AI 趋势分析 + 下周建议        │   │           │
│  └─────────────────────────────────────────────────────┘   │
└──────────┬────────────────────────────┬─────────────────────┘
           │                            │
           ▼                            ▼
┌──────────────────┐        ┌──────────────────┐
│   MySQL 8.0      │        │   Redis 7.x       │
│   - 用户表        │        │   - Token 管理     │
│   - 对话表        │        │   - 频率限制       │
│   - 消息表        │        │   - AI 上下文缓存   │
│   - 孩子资料表    │        │   - AI 结果缓存    │
│   - 收藏洞察表    │        │                    │
└──────────────────┘        └──────────────────┘
           │
           ▼
┌──────────────────┐
│   外部 AI API     │
│   (DeepSeek/Claude)│
└──────────────────┘
```

### 3.3 部署架构（宝塔面板）

```
                          ┌── Nginx (宝塔) ──┐
                          │  :80/:443         │
                          │  反向代理 + HTTPS  │
                          └────────┬──────────┘
                                   │
                          ┌────────▼──────────┐
                          │  Java 项目 (JAR)   │
                          │  :8080             │
                          │  Spring Boot       │
                          └────────┬──────────┘
                                   │
                    ┌──────────────┼──────────────┐
                    │              │              │
              ┌─────▼─────┐ ┌─────▼─────┐ ┌─────▼─────┐
              │ MySQL 8.0  │ │ Redis 7.x  │ │ 静态文件    │
              └───────────┘ └───────────┘ └───────────┘
```

---

## 4. 功能清单

### 4.1 核心功能（新版）

#### AI 对话（Tab 1：AI对话）

| 功能 | 描述 | 状态 |
|------|------|------|
| 对话式聊天 | 自然语言输入育儿困扰，AI 以教育心理学家身份对话回应 | ✅ 已实现 |
| SSE 流式回复 | AI 回复逐字流式展示，降低等待感 | ✅ 已实现 |
| 快捷场景卡片 | 预设 8 个常见场景（不听话/情绪/手机/学习…），点击即发起对话 | ✅ 已实现 |
| Markdown 渲染 | AI 回复支持加粗、斜体、列表、标题、分隔线格式化展示 (P0-3) | ✅ 已实现 |
| 结构化洞察 | AI 回复中内嵌：共情确认、情绪分析、分步沟通脚本（含话术）、避坑指南 | ✅ 已实现 |
| 对话上下文 | 保留最近 20 条消息作为上下文，支持多轮深入讨论 | ✅ 已实现 |
| AI 反馈按钮 | 每条 AI 消息支持 👍/👎 反馈 + 👎 原因选择 (P0-1) | ✅ 已实现 |
| 冷启动新手引导 | 新用户 3 步引导 swiper（产品价值 → 孩子信息 → 开始对话）(P0-2) | ✅ 已实现 |
| 语音输入 | 录音 → 上传 → 转写 → 进入聊天管道 | 🚧 待实现 |

#### 一刻（Tab 2：一刻）—— 观察记录

**当前实现（2026-07-02 更新）**：家长每日观察记录模式。家长用一句话记录孩子日常的某个瞬间，积累为全年成长记录。观察内容自动注入 AI 对话上下文，使 AI 建议更贴合孩子真实生活场景。

| 功能 | 描述 | 状态 |
|------|------|------|
| 每日观察记录 | 一句话记录孩子日常瞬间，可选心情（😊😟等）+ 关联孩子 + 照片 | ✅ 已实现 |
| 历史时间线 | 按日期分组展示所有观察记录，支持编辑/删除 | ✅ 已实现 |
| AI 上下文联动 | 近7天观察记录自动注入 system prompt，AI 回复关联真实场景 | ✅ 已实现 |
| 观察↔对话联动 | AI 回复中 `[ref:ID]` 标注引用来源 + 观察记录"被AI引用"状态 + "聊聊"快捷入口 (P1-2) | ✅ 已实现 |
| 成长周报 | 手动生成 AI 周报（关键词/关注/观察/洞察/建议），moment 顶部卡片 + 详情页 (P1-1)；**2026-12-15 起口径为"用户手动生成"，后端 `WeeklyReportTask` 仅作为可选的手工 Quartz 任务保留，默认不在 `sys_job` 中启用** | ✅ 已实现（仅小程序侧） |
| 全年成长记录 | 基于观察记录生成年度成长报告 | 🔮 远期规划 |

**原挑战系统**（fm_user_challenges / fm_challenge_checkins / fm_challenge_templates）保留不动，待后续评估是否清理。

**观察记录数据表**：`fm_child_observations`（V7__child_observations.sql）
- `child_profile_id` FK → `fm_child_profiles.id`（可空，空=通用记录）
- API 路径：`/v1/observations`（CRUD + 今日检查 + 引用状态）

#### 个人（Tab 3：我的）

| 功能 | 描述 | 状态 |
|------|------|------|
| 微信自动登录 | wx.login → 后端获取 JWT Token | ✅ 已实现 |
| 头像/昵称 | 修改个人信息 | ✅ 已实现 |
| 孩子资料 | 添加/编辑孩子年龄和性别，用于 AI 个性化建议 | ✅ 已实现 |
| 对话历史 | 按时间浏览过往 AI 对话，搜索（可回看只读，不做分页加载与删除入口） | ✅ 已实现（2026-12-15 降级保留） |
| 收藏洞察 | ~~查看已保存的 AI 回复洞察片段~~ | ❌ 已下线（2026-12-15，`fm_saved_insights` 停写保留） |
| AI 了解的我 | 查看 AI 提取的用户画像（孩子信息/育儿关注点/家庭结构等） | ✅ 已实现 |
| 系统设置 | 清理缓存、隐私政策、关于 | ✅ 已实现 |

### 4.2 明确移除的功能

以下功能在新版中**不再保留**：

- ❌ 家庭创建/加入/成员管理（初期推广门槛过高）
- ❌ 计划与议程管理（使用频率极低）
- ❌ 亲子活动浏览/推荐/参与记录（功能薄弱）
- ❌ 积分/奖励/卡片兑换（非核心需求）
- ❌ 儿童专属页面（kid-home/card-confirm/task-confirm，造成身份混淆）
- ❌ AI 议程生成 / AI 活动推荐（旧版 AI 云函数）
- ❌ 关联分析（跨议题，不再是对话模型的一部分）

---

## 5. 数据库设计

### 5.1 现有集合（CloudBase 文档数据库 — 仅历史参考，不再迁移）

旧版有 16 个集合（families, members, meetings, agendas, todos, activities, activity_participations, activity_favorites, points, users, join_requests, interactions, tasks, user_cards, ai_logs）。新版不再迁移这些数据，全新开始。

### 5.2 MySQL 表结构（新版）

```sql
-- 用户表
CREATE TABLE users (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    openid      VARCHAR(64) NOT NULL UNIQUE,
    unionid     VARCHAR(64),
    nickname    VARCHAR(64),
    avatar_url  VARCHAR(512),
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 孩子资料（用于 AI 个性化建议的年龄上下文）
CREATE TABLE user_child_profiles (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id     BIGINT NOT NULL,
    name        VARCHAR(32),
    age         INT,
    gender      ENUM('male', 'female') DEFAULT NULL,
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- 对话会话
CREATE TABLE conversations (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id         BIGINT NOT NULL,
    title           VARCHAR(128),
    last_message    TEXT,
    message_count   INT DEFAULT 0,
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- 消息（对话中的每条消息）
CREATE TABLE messages (
    id                BIGINT PRIMARY KEY AUTO_INCREMENT,
    conversation_id   BIGINT NOT NULL,
    role              ENUM('user', 'assistant') NOT NULL,
    content           TEXT NOT NULL,
    content_type      ENUM('text', 'voice') DEFAULT 'text',
    voice_url         VARCHAR(512),
    voice_duration    INT,
    tokens_used       INT DEFAULT 0,
    created_at        DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (conversation_id) REFERENCES conversations(id)
);

-- 收藏洞察（用户保存的 AI 回复片段）
CREATE TABLE saved_insights (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id     BIGINT NOT NULL,
    message_id  BIGINT,
    content     TEXT NOT NULL,
    tags        JSON,
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id)   REFERENCES users(id),
    FOREIGN KEY (message_id) REFERENCES messages(id)
);

-- 挑战模板（预置数据，管理后台可扩展）
CREATE TABLE challenge_templates (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    title           VARCHAR(64) NOT NULL,
    description     VARCHAR(256),
    category        VARCHAR(32),              -- communication/emotion/habit/connection
    difficulty      ENUM('easy', 'medium', 'hard') DEFAULT 'medium',
    age_range_min   INT DEFAULT 3,
    age_range_max   INT DEFAULT 18,
    sort_order      INT DEFAULT 0,
    status          ENUM('active', 'inactive') DEFAULT 'active'
);

-- 用户挑战（每个用户每周一条）
CREATE TABLE user_challenges (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id         BIGINT NOT NULL,
    template_id     BIGINT,
    title           VARCHAR(64) NOT NULL,
    week_start      DATE NOT NULL,
    week_end        DATE NOT NULL,
    total_days      INT DEFAULT 7,
    checked_days    INT DEFAULT 0,
    status          ENUM('active', 'completed') DEFAULT 'active',
    ai_review       TEXT,                     -- AI 每周回顾（周结束时生成）
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id)     REFERENCES users(id),
    FOREIGN KEY (template_id) REFERENCES challenge_templates(id)
);

-- 每日打卡记录
CREATE TABLE challenge_checkins (
    id                  BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_challenge_id   BIGINT NOT NULL,
    user_id             BIGINT NOT NULL,
    checkin_date        DATE NOT NULL,
    completed           BOOLEAN DEFAULT TRUE,
    note                TEXT,                 -- 可选日记/心得
    note_type           ENUM('text', 'voice') DEFAULT 'text',
    voice_url           VARCHAR(512),
    ai_encouragement    TEXT,                 -- AI 当日鼓励语
    created_at          DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_challenge_id) REFERENCES user_challenges(id),
    FOREIGN KEY (user_id)           REFERENCES users(id),
    UNIQUE KEY uk_challenge_date (user_challenge_id, checkin_date)
);
```

**设计说明**：
- `conversations` + `messages` 构成 AI 对话核心数据模型。每次对话是一个 conversation，包含有序的 user/assistant 消息。
- `user_child_profiles` 是唯一的用户上下文字段。孩子年龄在每次 AI 调用时注入到系统提示词中。
- `saved_insights` 替代旧的 `ai_topics` 表。区别在于洞察是从对话流中提取收藏的，而非独立表单提交。
- `user_challenges` + `challenge_checkins` 构成本应用的**留存钩子数据层**。每周一条 user_challenge，每日一条 checkin。`ai_review` 在周结束时由 AI 生成并缓存。

### 5.3 实际表结构补充（2026-06-26 上线）

以下为开发过程中对 5.2 节设计表的调整和新增：

**fm_conversations 增加对话模式字段**：
```sql
ALTER TABLE fm_conversations ADD COLUMN child_name VARCHAR(50) DEFAULT NULL
    COMMENT '对话针对的孩子姓名，NULL表示通用模式';
```

**AI 用户画像表（新增）**：
```sql
CREATE TABLE ai_user_profile (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id         BIGINT NOT NULL UNIQUE,
    profile_json    JSON NOT NULL,
    version         INT DEFAULT 1,
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI用户画像表';
```

**画像 JSON 结构**（`profile_json` 字段内容，支持多孩子）：
```json
{
  "children": {
    "小明": { "age": 8, "grade": "二年级", "gender": "boy", "personality": ["好奇心强", "敏感"] }
  },
  "parentingConcerns": ["作业拖拉", "情绪管理"],
  "familyStructure": "三口之家",
  "communicationStyle": "正面管教",
  "parentingValues": "培养自主性",
  "interactionSummary": "最近在关注孩子的学习习惯养成"
}
```

**对话模式感知**：`child_name` 列确保不同模式（通用/针对特定孩子）的对话相互隔离。切换孩子上下文时，后端 `getOrCreateConversation()` 会校验 `child_name` 匹配，不匹配则创建新对话。小程序 `chatStore.setChildContext()` 同时清除 `currentConversationId`，确保前端也开启新会话。

### 5.4 P0-P1 新增表（2026-07-02 上线）

**AI 消息反馈表（V9__message_feedback.sql）**：
```sql
CREATE TABLE fm_message_feedback (
    id           BIGINT PRIMARY KEY AUTO_INCREMENT,
    message_id   BIGINT NOT NULL,
    user_id      BIGINT NOT NULL,
    feedback     VARCHAR(8) NOT NULL COMMENT 'positive / negative',
    reason       VARCHAR(64) NULL COMMENT '太笼统 / 不适用我的情况 / 建议不合适',
    created_at   DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_msg_user (message_id, user_id),
    INDEX idx_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI消息反馈表';
```

**消息↔观察引用关系表（V10__observation_refs.sql）**：
```sql
CREATE TABLE fm_message_observation_refs (
    id               BIGINT PRIMARY KEY AUTO_INCREMENT,
    message_id       BIGINT NOT NULL,
    observation_id   BIGINT NOT NULL,
    created_at       DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_message (message_id),
    INDEX idx_observation (observation_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息观察引用关系表';
```

**成长周报表（V11__weekly_reports.sql）**：
```sql
CREATE TABLE fm_weekly_reports (
    id                  BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id             BIGINT NOT NULL,
    week_start          DATE NOT NULL,
    week_end            DATE NOT NULL,
    keywords            JSON NULL COMMENT '["情绪管理","学习习惯"]',
    concerns_summary    TEXT NULL COMMENT '你关注了什么',
    observations_summary TEXT NULL COMMENT '你观察到了什么',
    ai_insight          TEXT NULL COMMENT 'AI的观察',
    weekly_tip          TEXT NULL COMMENT '下周一个小建议',
    full_content        TEXT NULL COMMENT '完整周报文本',
    activity_count      INT DEFAULT 0,
    is_manual           TINYINT DEFAULT 0 COMMENT '0=自动生成 1=手动触发',
    created_at          DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_week (user_id, week_start),
    INDEX idx_user_created (user_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成长周报表';
```

---

## 6. AI 能力

### 6.1 AI 记忆系统（2026-06-26 上线）

新版 AI 引擎具备四层记忆架构，使 AI 在对话中越来越懂用户：

```
AI 记忆系统
├── 短期记忆（Short-term Memory）✅ 已实现
│     + 每次 API 调用携带最近 N 条历史消息（默认 20，可配置）
│     + 消息按时间正序排列，过滤空内容
│     + 配置键：familymeeting.chat.maxContextMessages
│     + 管理后台 Settings → AI 引擎设置 → 上下文消息数（0-50，0 表示不带历史）
│
├── 对话模式感知（Child Context Awareness）✅ 已实现
│     + fm_conversations.child_name 标记对话模式
│     + 切换孩子自动创建新对话，上下文隔离
│     + 管理后台 ChatMonitor 显示"对话模式"列（通用模式 / 孩子姓名）
│
├── 用户画像（User Profile）✅ 已实现
│     + ai_user_profile 表存储结构化 JSON
│     + 每次对话后异步提取关键信息，增量合并（深合并策略）
│     + 画像注入 system prompt，使 AI 回复个性化
│     + 小程序"AI 了解的我"页面可查看画像
│     + 管理后台 ChatMonitor 对话详情中可查看/编辑画像
│
└── 中长期记忆（Medium-term / Vector RAG）🔜 规划中
      + 对话摘要（每 N 轮生成一次）
      + 向量检索（相关历史片段召回）
```

**画像提取流程**：
1. 用户发送消息 → AI 回复
2. 异步触发 `UserProfileService.extractAndMergeProfile()`（@Async，fire-and-forget）
3. 调用 DeepSeek（temperature=0.3, max_tokens=500）提取用户关键信息
4. 提取 prompt 包含现有画像 → LLM 只输出新增/变化的信息
5. 返回的 JSON 与现有画像**深合并**：标量非 null 覆盖、数组去重合并、对象递归合并
6. Upsert 回 `ai_user_profile` 表

**JSON 深合并策略**：
- 标量字段（age, grade, gender 等）：incoming 非 null 时覆盖，null 不覆盖已有数据
- 数组字段（personality, parentingConcerns）：去重合并（union）
- 对象字段（children）：按 key 递归合并，新孩子追加
- 空对象 / 空数组：不覆盖已有数据

### 6.2 旧版 AI（已归档）

旧版提供三个 AI 功能：议程生成（aiAgenda 云函数）、活动推荐（aiActivity 云函数）、沟通分析（package-ai，依赖独立 Java 后端）。其中沟通分析的议题录入流程繁琐，用户需要离开聊天语境、组织语言填写表单，心智负担过重。

### 6.3 新版 AI 架构

核心引擎 `AiChatService`，包含以下层次：

```
AiChatService
  │
  ├── System Prompt 层
  │     "你是一位拥有20年经验的儿童教育心理学家，
  │      专注于亲子关系、儿童发展和家庭沟通。
  │      你以温暖、专业、非评判的方式与家长对话。"
  │     + 孩子年龄上下文注入
  │     + 对话模式感知（通用/针对特定孩子）
  │     + 用户画像注入（AI 提取的结构化用户信息）
  │     + 结构化回复格式指引
  │
  ├── 记忆管理器 (Memory Manager)
  │     + 短期记忆：携带最近 N 条历史消息（默认 20，可配置 0-50）
  │     + 对话模式感知：child_name 标记，切换孩子自动隔离
  │     + 用户画像：异步提取 + 增量深合并，注入 system prompt
  │     + buildPriorMessages()：查 fm_messages DESC → reverse → List<Map>
  │
  ├── 上下文管理器 (Context Manager)
  │     + Token 计数与截断策略
  │     + 跨对话上下文隔离
  │
  ├── 快捷场景模板 (Prompt Templates)
  │     + 8-12 个常见育儿场景卡片
  │     + 每个模板：标题 + 描述 + 示例提示词
  │
  ├── 语音管道 (Voice Pipeline)
  │     + 接收音频文件 (mp3, 16kHz, mono)
  │     + 调用语音转文字 API
  │     + 将转写文本送入聊天管道
  │
  └── 流式响应优化器 (Stream Optimizer)
        + 2KB 初始填充：冲开微信 enableChunked 客户端内部缓冲（避免首字节延迟）
        + 骨架卡片 (pre_insights)：msgSecCheck 通过后立即用关键词分析预测卡片结构
        + 紧凑 JSON 提示词：单行格式 + 字段长度约束，insights JSON 生成从 ~300 token 降至 ~80
        + 状态机解析：等 ``` 结束标记后一次性解析 JSON，避免渐进式解析的噪音
```

### 6.4 系统提示词设计

提示词分层结构（共 5 层）：

1. **身份层**："你是一位拥有20年经验的儿童教育心理学家，专注于亲子关系、儿童发展和家庭沟通。你以温暖、专业、非评判的方式与家长对话。"
2. **约束层**："请不要给出医疗建议。如果问题涉及严重心理健康问题，请建议寻求专业帮助。保持回答在 300 字以内，除非用户要求更详细的分析。"
3. **上下文注入**（动态）：若用户设置了孩子年龄："这位家长的孩子年龄为 {age} 岁。请根据该年龄段的发展特点给出建议。"
4. **对话模式感知**（动态）：若当前对话针对特定孩子："当前对话是家长关于孩子「{name}」的咨询。"
5. **用户画像注入**（动态）：若用户有 AI 提取的画像数据，以结构化段落注入："# 用户画像\n## 孩子信息\n...\n## 育儿关注点\n...\n## 家庭结构\n..."
6. **回复格式指引**："请在回复中结构化地包含以下内容（如适用）：1) 共情确认 — 先接纳家长的感受 2) 情绪分析 — 分析家长和孩子双方可能的情绪 3) 分步骤的沟通脚本 — 包含可直接使用的话术 4) 需要避免的常见误区。"

### 6.5 快捷场景卡片

预置 8-12 个高频育儿场景，降低冷启动门槛：

| 卡片标题 | 描述 | 示例提示词 |
|----------|------|-----------|
| 孩子不听话 | 说了很多遍还是不改 | "我的孩子最近总是我说什么都不听，怎么办？" |
| 情绪爆发 | 动不动就大哭大闹 | "孩子最近情绪很不稳定，稍微不顺心就大哭大闹…" |
| 手机/游戏沉迷 | 回家就抱着手机不放 | "孩子一回家就抱着手机，怎么沟通比较好？" |
| 学习动力不足 | 不愿写作业、拖延 | "孩子对学习完全提不起兴趣，每天作业都拖到很晚…" |
| 兄弟姐妹冲突 | 天天吵架争抢 | "家里两个孩子总是因为小事争吵，我该怎么处理？" |
| 睡眠问题 | 晚上不肯睡、入睡困难 | "孩子每天晚上都要折腾很久才肯睡觉…" |
| 社交困难 | 不敢交朋友、内向 | "孩子在幼儿园/学校不太敢和其他小朋友玩…" |
| 撒谎问题 | 孩子开始撒谎 | "发现孩子最近总是撒谎，我不知道该怎么处理…" |

### 6.6 语音转写管道

1. 小程序端通过 `wx.getRecorderManager` 录制（16kHz, mp3, mono，最长 5 分钟）
2. `wx.uploadFile` 上传至 `/api/v1/voice/transcribe`
3. 服务端暂存音频文件
4. 调用语音转文字 API 获取转写文本
5. 返回转写文本给小程序
6. 小程序将文本送入聊天管道（同文字输入流程）
7. 服务端 7 天后清理暂存音频

---

## 7. 小程序页面路由

### 7.1 TabBar（3 个 Tab）

| 路径 | 页面 | 说明 |
|------|------|------|
| `pages/chat/chat` | AI对话 | 主聊天界面，流式 AI 回复、快捷卡片、语音输入 |
| `pages/moment/moment` | 一刻 | 今日打卡 + 本周挑战进度 + 历史挑战时间线 + 每周 AI 回顾 |
| `pages/profile/profile` | 我的 | 个人资料 + 孩子年龄 + 对话历史 + 收藏洞察 + 设置 |

### 7.2 子包页面

| 子包 | 页面 | 说明 |
|------|------|------|
| `subpackages/chat/` | `conversation-detail` | 从"我的→对话历史"深链进入特定对话 |
| `subpackages/moment/` | `challenge-detail` | 查看某周挑战详情 + AI 每周回顾 |
| `subpackages/profile/` | `settings` | 清理缓存、清除数据、隐私政策/用户协议（订阅消息未实现，原"通知"开关已隐藏，2026-12-15） |
| `subpackages/profile/` | `child-profile` | 添加/编辑孩子年龄和性别 |
| `subpackages/profile/` | `about` | 版本信息、法律声明 |
| `subpackages/profile/` | `conversation-history` | 对话历史列表（原"记录"Tab 内容） |

### 7.3 页面 UI 要点

**AI对话页 (pages/chat/chat)**：
- 冷启动状态：欢迎语 "你好，我是你的 AI 亲子沟通教练，有什么我可以帮你的吗？" + 快捷场景卡片网格
- 对话状态：消息气泡列表（用户右对齐，AI 左对齐），最新 AI 消息流式展示
- 底部栏：文字输入框 + 语音切换按钮
- 语音模式：按住录音按钮（替换输入框），波形动画 + 计时器
- AI 回复内部：可展开卡片（情绪分析 / 沟通脚本 / 避坑指南），脚本行带复制按钮

**一刻页 (pages/moment/moment)**：
- 顶部：本周报卡片（3 种状态：未生成/已生成/查看详情）
- 观察输入区：一句话记录孩子日常 + 心情选择（😊😟等）+ 关联孩子 + 可选照片
- 下方：观察历史时间线（按日期分组），每项显示内容/心情/孩子/照片缩略图
- 观察与对话联动：被 AI 引用过的记录显示"🔗 被AI引用"标记 + "💬 聊聊"快捷入口
- 周报由用户在小程序内手动点击生成（2026-12-15 起产品口径改为手动；后端 `WeeklyReportTask` 保留为可选 Quartz 任务，默认未在 `sys_job` 中配置，前端只做 PENDING→READY 轮询）

**我的页 (pages/profile/profile)**：
- 头像和昵称
- "我的孩子"区域（年龄/性别设置）
- 功能入口列表：对话历史、清理缓存、隐私政策、关于、分享给好友（收藏洞察已于 2026-12-15 下线）
- 退出登录

---

## 8. API 设计

> 客户端版本检测方案（规划中 📋）见 [8.9 客户端版本检测](#89-客户端版本检测规划中-)。服务端从微信自动注入的 Referer 头中解析小程序版本号，无需客户端改动。

### 8.1 认证

```
POST   /api/v1/auth/wechat-login
  Body:   { code: "wx_login_code" }
  Response: { token: "jwt...", user: { id, nickname, avatarUrl } }
```

流程：`wx.login()` 获取 code → 发送到后端 → 后端调用微信 API 换取 openid → 签发 JWT Token。

### 8.2 AI 聊天

```
POST   /api/v1/chat/stream
  Headers: Authorization: Bearer <token>
  Body:   {
    conversationId: number | null,
    message: string,
    childAge: number | null,
    childContext: { name: string, age: number, grade: string, gender: string } | null
  }
  Response: text/plain (JSONL 流式，兼容微信 enableChunked)

  响应时序（优化后）：
    0ms:  {"type":"stream_started"}           // 2KB 填充后立即发送，冲开微信客户端缓冲
    ~2s:  {"type":"pre_insights","sections":["emotions","scripts","pitfalls","principle"]}
                                              // 关键词预测骨架卡片，前端即时渲染 shimmer
    ~5s:  {"type":"insights","data":{...}}     // AI 生成的结构化数据，填充骨架卡片
          {"type":"text","content":"..."}       // 对话正文流式输出（逐 token）
          {"type":"text","content":"..."}
          ...
          {"type":"done","conversationId":42,"messageId":87,"insights":{...}}
                                              // 兜底：done 中携带 insights（如之前未发送）

  错误事件：
    {"type":"error","code":400,"msg":"内容含违规信息，请修改后重新发送"}
    {"type":"error","code":429,"msg":"当日对话超出最大次数（2次），请明日再使用"}

GET    /api/v1/chat/prompts
  Response: { cards: [{ id, title, description, promptText, icon }] }

GET    /api/v1/chat/admin/max-context-messages     # 管理后台：获取上下文消息数
  Response: { code: 200, data: 20 }

PUT    /api/v1/chat/admin/max-context-messages     # 管理后台：设置上下文消息数
  Body:   { value: 10 }
  Response: { code: 200, msg: "已更新" }
```

### 8.3 对话管理

```
GET    /api/v1/conversations          # 列表（分页）
  Query:  ?page=1&pageSize=20
  Response: { list: [...], total, hasMore }

GET    /api/v1/conversations/{id}     # 详情（含消息列表）

DELETE /api/v1/conversations/{id}     # 软删除

PATCH  /api/v1/conversations/{id}     # 更新标题
  Body:   { title: "关于孩子不听话的讨论" }
```

### 8.4 语音转写

```
POST   /api/v1/voice/transcribe
  Content-Type: multipart/form-data
  Fields:  file (audio/mp3), duration (int)
  Response: { transcript: "识别出的文字..." }
```

### 8.5 用户资料

```
GET    /api/v1/profile                     # 获取用户信息 + 孩子列表
PUT    /api/v1/profile                     # 更新昵称/头像
  Body:   { nickname, avatarUrl }

GET    /api/v1/profile/ai-profile          # 获取当前用户的 AI 画像（小程序"AI了解的我"）
  Response: { profile: {...}, version: 3, updatedAt: "2026-06-26 10:30:00" }

POST   /api/v1/child-profiles              # 添加孩子
  Body:   { name, age, gender }

PUT    /api/v1/child-profiles/{id}          # 更新孩子资料

DELETE /api/v1/child-profiles/{id}          # 删除孩子资料
```

### 8.6 收藏洞察（❌ 已于 2026-12-15 下线）

> 产品决策整体下线：小程序收藏按钮、"我的收藏"页、后台"收藏洞察"页与 `InsightController`/`InsightService` 均已删除，`fm_saved_insights` 表停写保留（未 DROP）。**AI 结构化卡片链路（`insight-block` 渲染、`extractInsights`、`message.insights`）不受影响。**
> 下列接口契约仅作历史参考，代码中已不存在。

```
POST   /api/v1/insights                     # 保存洞察
  Body:   { messageId, content }

GET    /api/v1/insights                      # 列表（分页）
  Query:  ?page=1&pageSize=20

DELETE /api/v1/insights/{id}                 # 取消收藏
```

### 8.7 育儿挑战

```
GET    /api/v1/challenges/templates          # 获取挑战模板列表
  Response: { templates: [{ id, title, description, category, difficulty }] }

GET    /api/v1/challenges/current            # 获取当前进行中的挑战 + 本周打卡记录
  Response: {
    challenge: { id, title, weekStart, weekEnd, totalDays, checkedDays, status },
    checkins: [{ date, completed, note, aiEncouragement }],
    progress: { checked: 3, total: 7 }
  }

POST   /api/v1/challenges/enroll            # 开始一个新挑战（如已有本周挑战则返回冲突）
  Body:   { templateId: number, customTitle?: string }
  Response: { challenge: { id, title, weekStart, weekEnd } }

POST   /api/v1/challenges/checkin            # 每日打卡
  Body:   { userChallengeId: number, completed: boolean, note?: string, noteType?: "text"|"voice", voiceUrl?: string }
  Response: { encouragement: "..." }         # AI 即时鼓励（短句）

GET    /api/v1/challenges/history            # 历史挑战列表（分页）
  Query:  ?page=1&pageSize=10
  Response: {
    list: [{ challenge: {...}, checkins: [...], aiReview: "..." }],
    total: number,
    streakWeeks: number                      # 连续挑战周数
  }

POST   /api/v1/challenges/{id}/review       # 触发 AI 生成每周回顾（周结束时调用或手动触发）
  Response: {
    review: "...",                           # 完整回顾文本
    highlights: ["亮点1", "亮点2"],          # 关键发现
    suggestion: "..."                        # 下周建议
  }
```

### 8.8 管理后台 — AI 用户画像

```
GET    /api/v1/chat/admin/profile/{userId}     # 查看用户画像
  Response: { code: 200, data: { profile: {...}, version: 3, updatedAt: "..." } }

PUT    /api/v1/chat/admin/profile/{userId}     # 编辑用户画像（校验 JSON 合法性）
  Body:   { profileJson: "{...}" }
  Response: { code: 200, msg: "已更新" }

DELETE /api/v1/chat/admin/profile/{userId}     # 删除用户画像
  Response: { code: 200, msg: "已删除" }
```

### 8.9 客户端版本检测（规划中 📋）

微信平台自动在每个 `wx.request` 的 HTTP 请求中注入 `Referer` 头，格式为：

```
https://servicewechat.com/{appid}/{version}/page-frame.html
```

不同版本的 Referer 示例：
- 正式版 2.3.0：`https://servicewechat.com/wx55340aa5e9d3729c/2.3.0/page-frame.html`
- 正式版 2.4.0：`https://servicewechat.com/wx55340aa5e9d3729c/2.4.0/page-frame.html`
- 开发版：`https://servicewechat.com/wx55340aa5e9d3729c/devtools/page-frame.html`
- 体验版：`https://servicewechat.com/wx55340aa5e9d3729c/trial/page-frame.html`

**方案**（纯服务端改动，无需修改小程序代码）：

1. 新增 `ClientVersionInterceptor` 或扩展 `RefererFilter`，从 Referer 中正则提取版本号
2. 存入 `request.setAttribute("clientVersion", "2.3.0")`
3. Controller/Service 通过 `@RequestAttribute` 或 `request.getAttribute("clientVersion")` 获取
4. 可进一步写入 `sys_config` 表或缓存，配合管理后台实现按版本的功能开关、灰度发布、API 兼容降级

**兜底处理**：开发版/体验版 Referer 不含版本号，需在解析失败时赋予默认值（如 `"dev"` 或 `"unknown"`）。

### 8.10 管理后台 — 对话监控

对话列表 API 返回数据中新增 `childName` / `childMode` 字段：

```json
{
  "id": 42,
  "title": "...",
  "childName": "小明",        // null 表示通用模式
  "childMode": "小明",        // 前端展示用别名
  "messageCount": 15,
  ...
}
```

### 8.11 AI 消息反馈（P0-1）

```
POST   /api/v1/chat/feedback
  Body:   { messageId: 87, feedback: "positive" }
  Response: { code: 200 }

POST   /api/v1/chat/feedback
  Body:   { messageId: 87, feedback: "negative", reason: "太笼统" }
  Response: { code: 200 }

DELETE /api/v1/chat/feedback
  Body:   { messageId: 87 }
  Response: { code: 200 }   // 取消反馈（toggle off）

GET    /api/v1/chat/feedback/stats
  Query:  ?days=30
  Response: { positive: 120, negative: 40, reasons: { "太笼统": 15, "不适用我的情况": 18, "建议不合适": 7 } }
```

### 8.12 成长周报（P1-1）

```
GET    /api/v1/weekly-report/current
  Query:  ?weekStart=2026-06-29  (默认本周一)
  Response: {
    report: { id, keywords, concernsSummary, observationsSummary, aiInsight, weeklyTip, fullContent, createdAt } | null,
    activityCount: 5
  }

POST   /api/v1/weekly-report/generate
  Body:   { weekStart: "2026-06-29" }  (可选，默认本周一)
  Response: { report: {...} }
  Note:   如果已有周报则覆盖；activityCount < 2 时返回 null

GET    /api/v1/weekly-report/history
  Query:  ?page=1&pageSize=10
  Response: { list: [...], total: 10 }

GET    /api/v1/weekly-report/{id}
  Response: { report: {...} }
```

**定时任务（2026-12-15 起降级为可选，默认不启用）**：产品口径已改为"用户手动生成"。`WeeklyReportTask` 类保留，若确需自动生成，由运维在若依 `sys_job` 表手工新增：
- 任务名称：`成长周报自动生成`
- 调用目标字符串：`weeklyReportTask.generateWeeklyReports()`
- Cron 表达式：`0 0 8 ? * SUN`
- 注意：迁移脚本不包含该 job 种子，新环境默认不会自动生成；执行前需确认业务是否接受 AI 成本与用户在未查看时被自动生成覆盖。

### 8.13 观察引用状态（P1-2）

```
GET    /api/v1/observations/referenced-ids
  Response: [42, 87, 103]  // 当前用户被 AI 引用过的观察记录 ID 列表
```

---

## 9. 迁移计划

### 9.1 迁移策略

新版功能聚焦，迁移路径大幅简化：

```
阶段〇：项目重组（✅ 已完成）
├── ✅ 0.1 旧代码移入 legacy/（git mv 保留历史）
├── ✅ 0.2 创建 miniapp/ admin/ server/ 目录骨架
└── ✅ 0.3 产品重定位、project.md 更新

阶段一：后端基础设施（✅ 已完成）
├── ✅ 1.1 设计并创建 MySQL 新表（V2__app_tables.sql 至 V11__weekly_reports.sql）
├── ✅ 1.2 添加 SSE/AI SDK Maven 依赖
├── ✅ 1.3 实现微信登录 → JWT Token 签发
├── ✅ 1.4 实现语音文件上传接口（multipart）
├── ✅ 1.5 配置 Redis 缓存策略

阶段二：AI 核心引擎（✅ 基本完成，仅语音转写待实现）
├── ✅ 2.1 设计并实现系统提示词（含孩子年龄注入 + 用户画像注入）
├── ✅ 2.2 实现 SSE 流式聊天端点（SseEmitter）+ 流式响应优化（2KB 填充/骨架卡片/紧凑 JSON）
├── ✅ 2.3 实现对话上下文管理（短期记忆：最近 N 条消息 + Token 截断）
├── ✅ 2.4 实现快捷场景卡片接口
├── ✅ 2.5 AI 用户画像系统（异步提取 + 增量深合并 + system prompt 注入）
├── ✅ 2.6 对话模式感知（child_name 标记 + 上下文隔离）
├── 🚧 2.7 实现语音转写管道（STT API 集成，P2-1，后端接口已预留）

阶段三：小程序开发（✅ 已完成）
├── ✅ 3.1 搭建 Uni-app 项目（pages.json 配置 3 Tab）
├── ✅ 3.2 AI对话页：消息气泡、流式文本、输入栏 + Markdown 渲染
├── ✅ 3.3 语音录制：wx.getRecorderManager 集成
├── ✅ 3.4 快捷场景卡片 UI + 冷启动新手引导
├── ✅ 3.5 一刻页：观察记录输入 + 心情选择 + 孩子关联 + 历史时间线 + 周报卡片
├── ✅ 3.6 我的页：用户资料、孩子年龄、对话历史、AI了解的我（收藏洞察已于 2026-12-15 下线）
├── ✅ 3.7 子包页面：周报详情、观察详情、设置、关于、AI画像
├── ✅ 3.8 API 请求层 + JWT 拦截器

阶段四：部署上线（✅ 已完成，审核被驳回待解决）
├── ✅ 4.1 端到端测试（聊天流、语音、历史记录）
├── ✅ 4.2 宝塔面板部署（JAR 包 + Nginx 反向代理）
├── ✅ 4.3 上线验证
└── ❌ 4.4 微信小程序审核提交 → 被驳回（个人主体不支持社交-笔记类目）
```

### 9.2 与旧计划的差异

| | 旧计划 | 新计划 |
|---|--------|--------|
| 迁移模块 | 用户/家庭/计划/活动/积分 5 个 | 认证 + AI 聊天 + 观察记录 |
| AI 功能 | 4 个（议程/活动/沟通/报告） | 对话 + 周报 + 画像（3 个已上线） |
| 小程序页面 | 迁移全部旧页面 | 3 个 Tab 页面 + 子页面（已完成） |
| 管理后台 | 独立 Vue3 项目 | 已完成（仪表盘 + 对话监控 + 用户管理 + AI 配置） |
| 数据迁移 | CloudBase → MySQL | 无需迁移（全新开始） |
| 预估周期 | 7-9 周 | 已完成（2026-07 上线） |

---

## 10. 部署方案

### 10.1 宝塔面板部署

生产环境使用宝塔面板管理，典型部署流程：

```bash
# 1. 构建 JAR
cd server && ./mvnw clean package -pl admin -DskipTests

# 2. 上传 admin/target/family-meeting-admin.jar 至服务器

# 3. 宝塔面板操作：
#    - 网站 → Java 项目 → 添加 Java 项目
#    - 选择 JAR 路径，端口 8080
#    - Nginx 反向代理：宝塔网站 → 添加站点 → 反向代理到 127.0.0.1:8080
#    - SSL：宝塔 → 网站 → SSL 证书（Let's Encrypt 一键申请）
```

> `docker/` 目录为历史遗留，保留作容器化参考，当前生产不使用。

### 10.2 环境变量

| 变量名 | 说明 | 示例 |
|--------|------|------|
| `DB_HOST` | MySQL 主机地址 | `xxx.mysql.tencentcdb.com` |
| `DB_PORT` | MySQL 端口 | `3306` |
| `DB_NAME` | 数据库名 | `family_meeting` |
| `DB_USER` | 数据库用户 | `family_meeting` |
| `DB_PASSWORD` | 数据库密码 | `***` |
| `REDIS_HOST` | Redis 主机 | `xxx.redis.tencentcdb.com` |
| `REDIS_PORT` | Redis 端口 | `6379` |
| `REDIS_PASSWORD` | Redis 密码 | `***` |
| `AI_API_KEY` | ~~AI 模型 API Key~~（已废弃，AI 配置迁移到 `sys_config` 表 `familymeeting.chat.apiKey`） | — |
| `AI_MODEL` | ~~AI 模型名称~~（已废弃，AI 配置迁移到 `sys_config` 表 `familymeeting.chat.model`） | — |
| `AI_STT_MODEL` | 语音转文字模型（如需独立配置） | `whisper-1` |
| `AI_MAX_CONTEXT_MESSAGES` | 对话上下文窗口大小 | `20` |
| `JWT_SECRET` | JWT 签名密钥 | `***` |
| `WX_APPID` | 微信小程序 AppID | `wx55340aa5e9d3729c` |
| `WX_SECRET` | 微信小程序 Secret | `***` |

---

## 11. 环境信息

| 项目 | 值 |
|------|-----|
| CloudBase 环境 ID | `family-meeting-1gqrg61m913ef94c` |
| CloudBase 区域 | `ap-guangzhou` |
| 微信 AppID | `wx55340aa5e9d3729c` |
| 代码仓库 | https://gitee.com/yahuD/family-meeting.git |
| 默认管理员 | `admin` / `admin123` |
| Druid 控制台 | `http://localhost:8080/druid/` (admin/admin123) |
| Swagger | `http://localhost:8080/swagger-ui.html` |

---

## 附录 A：当前项目文件结构（2026-06-17 更新）

```
family-meeting/
├── README.md
├── .gitignore
│
├── miniapp/                          # Uni-app 小程序 🚧
│   ├── src/
│   │   ├── pages/                    # 主包页面（TabBar）
│   │   │   ├── chat/                 # AI对话
│   │   │   ├── moment/               # 一刻（育儿挑战打卡）
│   │   │   └── profile/              # 我的
│   │   ├── subpackages/              # 分包
│   │   │   ├── chat/                 # conversation-detail
│   │   │   ├── moment/               # challenge-detail
│   │   │   └── profile/              # settings, child-profile, about, conversation-history, my-favorites, ai-profile
│   │   ├── components/               # 公共组件
│   │   │   ├── message-bubble/       # 聊天气泡
│   │   │   ├── voice-recorder/       # 语音录制按钮
│   │   │   ├── scenario-cards/       # 快捷场景卡片
│   │   │   ├── insight-block/        # AI 结构化洞察卡片
│   │   │   ├── challenge-card/       # 本周挑战进度卡片
│   │   │   ├── checkin-button/       # 每日打卡按钮
│   │   │   ├── weekly-timeline/      # 历史挑战时间线
│   │   │   ├── streak-badge/         # 连续周数徽章
│   │   │   └── empty-state/          # 空状态占位
│   │   ├── api/                      # API 请求层
│   │   │   ├── request.js            # 基础请求 + JWT 拦截器
│   │   │   ├── chat.js               # 聊天 SSE
│   │   │   ├── conversation.js       # 对话 CRUD
│   │   │   ├── voice.js              # 语音上传
│   │   │   ├── profile.js            # 用户 + 孩子资料
│   │   │   └── challenge.js          # 挑战 + 打卡
│   │   ├── store/                    # Pinia 状态管理
│   │   │   ├── user.js               # 认证状态
│   │   │   ├── chat.js               # 当前对话状态
│   │   │   └── challenge.js          # 当前挑战状态
│   │   ├── utils/                    # 工具函数
│   │   ├── styles/                   # 全局样式
│   │   └── static/                   # 静态资源
│   └── README.md
│
├── admin/                            # Vue3 管理后台 ✅
│   (仪表盘/对话监控/用户管理/观察记录/系统设置)
│
├── server/                           # Spring Boot 后端 🚧
│   ├── admin/src/main/java/com/familymeeting/web/controller/
│   │   ├── chat/                     # ChatController (NEW)
│   │   ├── conversation/             # ConversationController (NEW)
│   │   ├── profile/                  # ProfileController (NEW)
│   │   ├── insight/                  # InsightController (NEW)
│   │   ├── challenge/                # ChallengeController (NEW)
│   │   ├── auth/                     # WechatLoginController (NEW)
│   │   ├── voice/                    # VoiceController (NEW)
│   │   ├── system/                   # 系统管理（若依内置）
│   │   ├── monitor/                  # 监控管理（若依内置）
│   │   ├── common/                   # 通用接口
│   │   └── tool/                     # 测试工具
│   ├── admin/src/main/java/com/familymeeting/service/
│   │   ├── ai/                       # AiChatService (NEW)
│   │   ├── voice/                    # VoiceService (NEW)
│   │   ├── challenge/                # ChallengeService (NEW)
│   │   └── profile/                  # UserProfileService — AI 用户画像 (NEW)
│   ├── admin/src/main/java/com/familymeeting/domain/
│   │   └── AiUserProfile.java        # 用户画像 POJO (NEW)
│   ├── admin/src/main/java/com/familymeeting/mapper/
│   │   └── AiUserProfileMapper.java  # 用户画像映射器 (NEW)
│   ├── admin/src/main/resources/
│   │   └── db/migration/
│   │       ├── V2__app_tables.sql    # 新版建表脚本
│   │       └── V6__user_profile.sql  # AI 用户画像 + 对话模式字段 (NEW)
│   └── 模块：common, framework, system, quartz（保持）
│
├── docker/                           # 历史遗留（Docker 配置参考）
│   ├── nginx/                        # Nginx 配置
│   └── docker-compose.yml
│
├── docs/                             # 项目文档
│   ├── project.md                    # 本文档
│   └── memo.md                       # 需求备忘录
│
├── scripts/                          # 工具脚本
│   ├── db-migrate/                   # 数据迁移
│   └── deploy/                       # 部署脚本
│
├── legacy/                           # 旧版微信原生小程序（归档，只读）
│   ├── pages/                        # 原 4 个 Tab 页面
│   ├── package-ai/                   # AI 沟通助手（UI 参考）
│   ├── package-family/               # 家庭管理（已废弃）
│   ├── package-meeting/              # 计划管理（已废弃）
│   ├── package-activity/             # 活动（已废弃）
│   ├── package-kid/                  # 儿童专区（已废弃）
│   ├── cloudfunctions/               # 12 个云函数（仅 aiActivity/aiAgenda 废弃）
│   └── README.md
│
└── .claude/ / .trae/ / .workbuddy/   # 开发工具配置
```

> 🚧 = 待实现，✅ = 已完成，❌ = 受阻。

---

## 附录 B：Legacy 代码可参考的部分

| Legacy 组件 | 可复用内容 | 适配方式 |
|------------|-----------|---------|
| `topic-create.js` — 语音录制 | `wx.getRecorderManager` 设置模式（16kHz, mp3, mono），录制计时器，停止/删除流程 | 抽取为 `voice-recorder` Vue 组件，嵌入聊天页面底部栏 |
| `topic-detail.wxml` — 结构化洞察展示 | 可折叠卡片：情绪分析（孩子/家长情绪标签、风险等级）、分步沟通脚本（带复制按钮）、方法论标签、核心原则、推荐用语、避坑清单 | 抽取为 `insight-block` 组件，在 AI 消息气泡内内联渲染 |
| `topic-detail.wxml` — 年龄选择器 | 年龄选择器 UI（3-18 岁） | 移至孩子资料设置页，聊天页作为快速上下文选择器 |
| `api.js` — 基础请求封装 | Promise 风格 HTTP 客户端，JWT Header 注入模式 | 适配 Uni-app `uni.request()`，新增 SSE 支持。Header 从 `X-User-Id` 改为 `Authorization: Bearer <token>` |
| `app.js` — 微信登录流程 | `wx.login()` → 获取 code → 发送服务端 → 获取 userId → 存储 | 适配为：`wx.login()` → `/api/v1/auth/wechat-login` → 获取 JWT → `uni.setStorageSync('token')`。`onLoginReady` 回调模式保留 |
| `topic-history.js` — 分页列表 | 下拉刷新、触底加载更多、滑动删除模式 | 复用于对话历史列表，模式一致（页码计数器、数据追加、hasMore 标志） |
| `ai-home.wxml` — 空状态 UI | 空状态图标 + 标题 + 描述布局 | 复用于聊天页冷启动状态（无任何对话时） |
| `topic-create.wxml` — 文字输入 + 提交 | 文字输入区和提交逻辑 | 改为聊天输入栏，提交后消息插入当前对话流 |

**不再复用**：
- "议题"(topic) 概念本身 → 替换为对话(conversation) + 消息(message)模型
- 表单提交 UX 模式 → 替换为聊天输入
- 关联分析（correlation） → 不再是独立功能
- 订阅方案展示（plan tier） → 延后
