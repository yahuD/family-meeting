# 家晤 (Family Meeting) — 项目文档

> 最后更新：2026-06-03

---

## 目录

1. [项目概述](#1-项目概述)
2. [旧版架构（legacy/ — 已归档）](#2-旧版架构legacy--已归档)
3. [目标架构（进行中 🚧）](#3-目标架构进行中-)
4. [功能清单](#4-功能清单)
5. [数据库设计](#5-数据库设计)
6. [云函数清单](#6-云函数清单)
7. [AI 能力](#7-ai-能力)
8. [小程序页面路由](#8-小程序页面路由)
9. [迁移计划](#9-迁移计划)
10. [部署方案](#10-部署方案)
11. [环境信息](#11-环境信息)

---

## 1. 项目概述

**家晤**（Family Meeting）是一款聚焦于**家庭亲子关系成长**的微信小程序。核心理念是"时常家晤，让爱清晰"——通过家庭计划、亲子活动、AI 教育建议等功能，帮助家庭成员增进沟通、共同成长。

- **小程序名称**：家晤
- **AppID**：`wx55340aa5e9d3729c`
- **云开发环境**：`family-meeting-1gqrg61m913ef94c`
- **代码仓库**：https://gitee.com/yahuD/family-meeting.git

### 核心定位

> 小程序聚焦于家庭亲子关系的成长，所有功能围绕"家庭成员共同参与、AI 教育专家指导、亲子活动激励成长"展开。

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
4. **无管理后台**：家庭管理、数据统计等需求无法满足
5. **小程序绑定微信**：无法扩展到其他平台（支付宝、抖音等）
6. **无缓存层**：热点数据每次查询数据库，性能受限

---

## 3. 目标架构（进行中 🚧）

### 3.1 技术栈

| 层面 | 技术选型 | 说明 |
|------|----------|------|
| **小程序** | Uni-app (Vue3) | 跨端能力，一套代码多端运行 |
| **管理后台前端** | Vue3 + TDesign Vue | 数据统计、用户管理、内容管理 |
| **后端服务** | Java Spring Boot 3.x | RESTful API，业务逻辑集中管理 |
| **数据库** | MySQL 8.0 | 关系型数据库，支持事务和关联查询 |
| **缓存** | Redis 7.x | 热点数据缓存、Session管理 |
| **AI 服务** | Spring Boot 集成 AI SDK | 教育专家身份 Prompt 工程 |
| **容器化** | Docker + Docker Compose | 标准化部署 |
| **云平台** | 腾讯云 CloudBase | 混合架构部署 |

### 3.2 目标架构图

```
┌─────────────────────────────────────────────────────────────┐
│                        客户端层                               │
│  ┌──────────────────┐          ┌──────────────────────────┐ │
│  │ Uni-app 小程序     │          │ Vue3 管理后台              │ │
│  │ (微信/支付宝/抖音)   │          │ (TDesign Vue)             │ │
│  └────────┬─────────┘          └───────────┬──────────────┘ │
└───────────┼────────────────────────────────┼────────────────┘
            │                                │
            ▼                                ▼
┌─────────────────────────────────────────────────────────────┐
│                    Nginx (反向代理 + HTTPS)                     │
└─────────────────────────┬───────────────────────────────────┘
                          │
                          ▼
┌─────────────────────────────────────────────────────────────┐
│              Spring Boot 3.x (RESTful API)                    │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌───────────────┐  │
│  │ 用户模块  │ │ 家庭模块  │ │ 计划模块  │ │ AI 教育引擎    │  │
│  │ User     │ │ Family   │ │ Meeting  │ │ AI Engine     │  │
│  ├──────────┤ ├──────────┤ ├──────────┤ ├───────────────┤  │
│  │ 活动模块  │ │ 积分模块  │ │ 任务模块  │ │ 统计分析       │  │
│  │ Activity │ │ Points   │ │ Task     │ │ Analytics     │  │
│  └──────────┘ └──────────┘ └──────────┘ └───────────────┘  │
│                                                              │
│  ┌──────────────────────────────────────────────────────┐   │
│  │              AI 教育专家 Prompt 层                      │   │
│  │  - 专业教育心理学知识库                                 │   │
│  │  - 分年龄段沟通策略                                     │   │
│  │  - 家庭关系评估模型                                     │   │
│  │  - 个性化成长建议生成                                   │   │
│  └──────────────────────────────────────────────────────┘   │
└──────────┬────────────────────────────┬─────────────────────┘
           │                            │
           ▼                            ▼
┌──────────────────┐        ┌──────────────────┐
│   MySQL 8.0      │        │   Redis 7.x       │
│   (主数据库)      │        │   (缓存/Session)   │
│   - 用户表        │        │   - 热点数据       │
│   - 家庭表        │        │   - Token 管理     │
│   - 计划表        │        │   - 频率限制       │
│   - 活动表        │        │   - AI 结果缓存    │
│   - 积分表        │        │                    │
│   - 任务表        │        │                    │
└──────────────────┘        └──────────────────┘
           │
           ▼
┌──────────────────┐
│   外部 AI API     │
│   (DeepSeek/其他) │
└──────────────────┘
```

### 3.3 Docker 部署架构

```
┌─────────────────────────────────────────┐
│        Docker: family-meeting            │
│                                          │
│  ┌────────┐ ┌────────┐ ┌─────────────┐ │
│  │ Nginx  │ │ JAR    │ │ Config/Env   │ │
│  │ :80    │ │ :8080  │ │              │ │
│  └────────┘ └────────┘ └─────────────┘ │
│                                          │
│  依赖（外部或 Sidecar）：                   │
│  ┌────────┐ ┌────────┐                  │
│  │ MySQL  │ │ Redis  │                  │
│  └────────┘ └────────┘                  │
└─────────────────────────────────────────┘
```

---

## 4. 功能清单

### 4.1 现有功能

#### 用户与家庭
| 功能 | 描述 | 状态 |
|------|------|------|
| 微信自动登录 | wx.login → 云函数获取 OpenID | ✅ 已实现 |
| 创建家庭 | 输入家庭名称，生成邀请码 | ✅ 已实现 |
| 加入家庭 | 输入邀请码，提交审核申请 | ✅ 已实现 |
| 审核申请 | 管理员通过/拒绝加入请求 | ✅ 已实现 |
| 成员管理 | 查看/删除家庭成员 | ✅ 已实现 |
| 注销家庭 | 创建人可解散家庭及所有数据 | ✅ 已实现 |
| 绑定成员 | 将离线成员绑定到微信用户 | ✅ 已实现 (bind) |
| 头像/昵称 | 修改个人信息 | ✅ 已实现 |

#### 计划与议程
| 功能 | 描述 | 状态 |
|------|------|------|
| 创建计划 | 标题、描述、时间、议程列表 | ✅ 已实现 |
| AI 生成议程 | DeepSeek 自动生成议程建议 | ✅ 已实现 (含规则兜底) |
| 查看计划详情 | 查看计划各议程的状态 | ✅ 已实现 |
| 待办事项 | 为议程添加待办，标记完成 | ✅ 已实现 |
| 单人模式 | 无家庭也能创建个人计划 | ✅ 已实现 |

#### 亲子活动
| 功能 | 描述 | 状态 |
|------|------|------|
| 活动浏览 | 按分类浏览 21+ 预设活动 | ✅ 已实现 |
| 参与活动 | 选择家庭成员、上传照片 | ✅ 已实现 |
| 活动收藏 | 收藏/取消收藏活动 | ✅ 已实现 |
| AI 活动推荐 | 根据孩子状态智能推荐 | ✅ 已实现 (含规则兜底) |
| 活动记录 | 查看历史参与记录 | ✅ 已实现 |

#### 积分与激励
| 功能 | 描述 | 状态 |
|------|------|------|
| 活动积分 | 参与活动自动获取积分 | ✅ 已实现 |
| 任务积分 | 完成任务获取积分 | ✅ 已实现 |
| 积分展示 | 首页成员列表分类展示积分 | ✅ 已实现 |
| 卡片兑换 | 积分兑换奖励卡片 | ✅ 已实现 |
| 任务确认 | 家长确认儿童任务完成 | ✅ 已实现 |

#### AI 沟通助手 (package-ai)
| 功能 | 描述 | 状态 |
|------|------|------|
| 议题录入 | 文字/语音输入亲子困扰 | ⚠️ UI 完成，依赖后端 |
| AI 分析 | 情绪洞察、沟通话术、避坑指南 | ⚠️ UI 完成，依赖后端 |
| 历史记录 | 查看历史议题分析 | ⚠️ UI 完成，依赖后端 |
| 关联分析 | 多议题关联分析 | ⚠️ UI 完成，依赖后端 |
| 录音转文字 | 语音输入转文字分析 | ⚠️ UI 完成，依赖后端 |

#### 儿童专属页面 (package-kid)
| 功能 | 描述 | 状态 |
|------|------|------|
| 儿童首页 | 专属任务和活动视图 | ✅ 已实现 |
| 卡片确认 | 家长确认兑换请求 | ✅ 已实现 |
| 任务确认 | 家长确认任务完成 | ✅ 已实现 |

### 4.2 待迁移/重构功能（按新架构）

> 根据 memo.md 要求，必要情况下可推翻小程序现有功能，重新编排需求和计划。

#### 核心保留功能
1. **家庭管理**：创建家庭、邀请码加入、成员管理
2. **计划管理**：创建计划、议程管理、待办追踪
3. **亲子活动**：活动浏览、AI 推荐、参与记录、积分激励
4. **AI 沟通助手**：**核心升级**——专业教育专家身份

#### 计划新增功能
1. **AI 教育专家对话**：以专业教育心理学家身份提供育儿咨询
2. **成长记录**：儿童成长里程碑记录与回顾
3. **家庭教育报告**：基于数据的家庭教育质量评估
4. **管理后台**：用户管理、数据统计、内容审核
5. **消息推送**：亲子活动提醒、成长建议推送

---

## 5. 数据库设计

### 5.1 现有集合（CloudBase 文档数据库）

| 集合名 | 用途 | 关键字段 |
|--------|------|----------|
| `families` | 家庭信息 | name, inviteCode, memberCount, createMemberId, createUserId |
| `members` | 家庭成员 | familyId, userId, name, avatar, role, memberRole, points |
| `meetings` | 会议/计划 | familyId, title, description, status, agendaItems, scheduledTime |
| `agendas` | 议程详情 | meetingId, content, status, assigneeId |
| `todos` | 待办事项 | familyId, meetingId, content, assigneeId, done |
| `activities` | 自定义活动 | category, title, description, points, status |
| `activity_participations` | 活动参与记录 | familyId, activityId, memberIds, photoUrls |
| `activity_favorites` | 活动收藏 | activityId |
| `points` | 积分记录 | memberId, points, type, reason |
| `users` | 用户信息 | _openid, createTime, lastLoginTime |
| `join_requests` | 加入申请 | familyId, userId, status (pending/approved/rejected) |
| `interactions` | 互动记录 | - |
| `tasks` | 任务 | familyId, assignedTo, rewardPoints, status |
| `user_cards` | 用户卡片 | familyId, userId, status |
| `ai_logs` | AI 调用日志 | type, topic, success, mock |

### 5.2 目标 MySQL 表结构（规划）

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

-- 家庭表
CREATE TABLE families (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    name            VARCHAR(64) NOT NULL,
    invite_code     VARCHAR(8) NOT NULL UNIQUE,
    member_count    INT DEFAULT 1,
    creator_id      BIGINT NOT NULL,
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (creator_id) REFERENCES users(id)
);

-- 家庭成员表
CREATE TABLE family_members (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    family_id   BIGINT NOT NULL,
    user_id     BIGINT NOT NULL,
    role        ENUM('admin', 'member') DEFAULT 'member',
    member_role VARCHAR(32) DEFAULT 'other',  -- dad/mom/child1/child2/child3/other
    name        VARCHAR(32),
    avatar_url  VARCHAR(512),
    points      INT DEFAULT 0,
    joined_at   DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (family_id) REFERENCES families(id),
    FOREIGN KEY (user_id)   REFERENCES users(id)
);

-- 计划表
CREATE TABLE meetings (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    family_id       BIGINT,
    title           VARCHAR(128) NOT NULL,
    description     TEXT,
    status          ENUM('pending', 'in_progress', 'completed') DEFAULT 'pending',
    scheduled_time  DATETIME,
    start_time      DATETIME,
    end_time        DATETIME,
    creator_id      BIGINT NOT NULL,
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (family_id) REFERENCES families(id)
);

-- 议程表
CREATE TABLE agenda_items (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    meeting_id  BIGINT NOT NULL,
    title       VARCHAR(256) NOT NULL,
    sort_order  INT DEFAULT 0,
    status      ENUM('pending', 'discussing', 'completed') DEFAULT 'pending',
    FOREIGN KEY (meeting_id) REFERENCES meetings(id)
);

-- 待办事项表
CREATE TABLE todos (
    id            BIGINT PRIMARY KEY AUTO_INCREMENT,
    meeting_id    BIGINT NOT NULL,
    family_id     BIGINT,
    agenda_id     BIGINT,
    content       VARCHAR(512) NOT NULL,
    assignee_id   BIGINT,
    done          BOOLEAN DEFAULT FALSE,
    created_at    DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (meeting_id)  REFERENCES meetings(id),
    FOREIGN KEY (assignee_id) REFERENCES family_members(id)
);

-- 活动表
CREATE TABLE activities (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    category    VARCHAR(32),
    title       VARCHAR(128) NOT NULL,
    description TEXT,
    points      INT DEFAULT 10,
    duration    VARCHAR(32),
    age_range   VARCHAR(32),
    family_count INT DEFAULT 0,
    status      ENUM('active', 'inactive') DEFAULT 'active',
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 活动参与记录
CREATE TABLE activity_participations (
    id            BIGINT PRIMARY KEY AUTO_INCREMENT,
    family_id     BIGINT NOT NULL,
    activity_id   BIGINT NOT NULL,
    member_ids    JSON,                -- 参与的成员ID数组
    member_names  VARCHAR(256),
    photo_urls    JSON,
    points_earned INT DEFAULT 0,
    created_at    DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (family_id)   REFERENCES families(id),
    FOREIGN KEY (activity_id) REFERENCES activities(id)
);

-- 积分记录
CREATE TABLE points_records (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    member_id   BIGINT NOT NULL,
    points      INT NOT NULL,
    type        ENUM('add', 'deduct') DEFAULT 'add',
    reason      VARCHAR(256),
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (member_id) REFERENCES family_members(id)
);

-- AI 议题分析记录
CREATE TABLE ai_topics (
    id            BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id       BIGINT NOT NULL,
    content       TEXT NOT NULL,
    child_age     INT,
    analysis      JSON,       -- AI 分析结果 (情绪/话术/建议)
    input_type    ENUM('text', 'voice') DEFAULT 'text',
    voice_url     VARCHAR(512),
    created_at    DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- 加入申请
CREATE TABLE join_requests (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    family_id       BIGINT NOT NULL,
    user_id         BIGINT NOT NULL,
    status          ENUM('pending', 'approved', 'rejected') DEFAULT 'pending',
    request_type    VARCHAR(16) DEFAULT 'create',  -- create/bind
    target_member_id BIGINT,
    member_role     VARCHAR(32) DEFAULT 'other',
    reviewed_at     DATETIME,
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (family_id) REFERENCES families(id),
    FOREIGN KEY (user_id)   REFERENCES users(id)
);
```

---

## 6. 云函数清单

### 6.1 现有云函数

| 云函数 | 文件位置 | 功能 | 状态 |
|--------|----------|------|------|
| `login` | `cloudfunctions/login/` | 获取微信 OpenID，记录用户 | 保留/迁移 |
| `aiActivity` | `cloudfunctions/aiActivity/` | AI 亲子活动推荐（DeepSeek + 规则兜底） | 迁移到 Spring Boot |
| `aiAgenda` | `cloudfunctions/aiAgenda/` | AI 议程生成（DeepSeek + 模拟兜底） | 迁移到 Spring Boot |
| `dissolveFamily` | `cloudfunctions/dissolveFamily/` | 服务端删除家庭所有数据 | 迁移到 Spring Boot |
| `deleteMember` | `cloudfunctions/deleteMember/` | 删除家庭成员 | 迁移到 Spring Boot |
| `clearAllData` | `cloudfunctions/clearAllData/` | 清除所有数据 | 迁移到 Spring Boot |
| `reviewRequest` | `cloudfunctions/reviewRequest/` | 审核加入申请 | 迁移到 Spring Boot |
| `drawCard` | `cloudfunctions/drawCard/` | 抽取奖励卡片 | 迁移到 Spring Boot |
| `initCards` | `cloudfunctions/initCards/` | 初始化卡片 | 一次性脚本 |
| `init-db` | `cloudfunctions/init-db/` | 初始化数据库集合 | 一次性脚本 |
| `generateKidQrcode` | `cloudfunctions/generateKidQrcode/` | 生成儿童专属二维码 | 迁移到 Spring Boot |
| `bindFamilyToRecords` | `cloudfunctions/bindFamilyToRecords/` | 绑定家庭到历史记录 | 数据迁移脚本 |

### 6.2 迁移后服务端模块

所有云函数逻辑将迁移到 Spring Boot 的对应 Service 层：

```
com.familymeeting
├── controller/
│   ├── UserController.java
│   ├── FamilyController.java
│   ├── MeetingController.java
│   ├── ActivityController.java
│   ├── PointsController.java
│   └── AiController.java
├── service/
│   ├── UserService.java
│   ├── FamilyService.java
│   ├── MeetingService.java
│   ├── ActivityService.java
│   ├── PointsService.java
│   ├── AiEducationService.java    (AI 教育引擎核心)
│   └── NotificationService.java
├── repository/
│   └── (JPA Repositories)
├── config/
│   ├── RedisConfig.java
│   ├── AiConfig.java
│   └── SecurityConfig.java
└── model/
    └── (Entity Classes)
```

---

## 7. AI 能力

### 7.1 现有 AI 能力

| 能力 | 实现方式 | 模型 |
|------|----------|------|
| AI 议程生成 | 云函数调用 DeepSeek API | deepseek-chat |
| AI 活动推荐 | 云函数调用 DeepSeek API + 规则引擎兜底 | deepseek-chat |
| AI 沟通分析 | ⚠️ 前端 UI 已完成，后端未实现 | 待实现 |

### 7.2 目标 AI 架构

核心升级方向：**以专业教育专家身份，为用户提供专业的教育建议和日常沟通指导。**

```
┌─────────────────────────────────────────────────────┐
│                 AI 教育引擎 (AiEducationService)      │
│                                                      │
│  ┌───────────────────────────────────────────────┐  │
│  │           System Prompt 层                      │  │
│  │  "你是一位拥有20年经验的儿童教育心理学家，        │  │
│  │   专注于亲子关系、儿童发展和家庭沟通。             │  │
│  │   请基于以下知识框架提供专业建议..."              │  │
│  └───────────────────────────────────────────────┘  │
│                         │                            │
│  ┌───────────────────────────────────────────────┐  │
│  │           知识库 / RAG 层                       │  │
│  │   - 皮亚杰/维果茨基 发展心理学理论                │  │
│  │   - PET 父母效能训练                             │  │
│  │   - 正面管教 (Positive Discipline)               │  │
│  │   - 非暴力沟通 (NVC)                             │  │
│  │   - 蒙特梭利/瑞吉欧 教育理念                      │  │
│  └───────────────────────────────────────────────┘  │
│                         │                            │
│  ┌───────────────────────────────────────────────┐  │
│  │            能力模块                             │  │
│  │                                                │  │
│  │  ├─ 议程生成：根据家庭状况生成会议议程             │  │
│  │  ├─ 活动推荐：基于儿童发展阶段推荐活动             │  │
│  │  ├─ 沟通分析：亲子对话情绪分析 + 话术建议          │  │
│  │  ├─ 成长评估：定期生成家庭成长报告                 │  │
│  │  └─ 即时咨询：育儿问题实时解答                     │  │
│  └───────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────┘
```

### 7.3 AI 能力 API 设计

```
POST   /api/v1/ai/agendas/generate      # 生成议程
POST   /api/v1/ai/activities/recommend   # 推荐活动
POST   /api/v1/ai/communication/analyze  # 沟通分析
POST   /api/v1/ai/consult                # 即时咨询
GET    /api/v1/ai/growth-report          # 成长报告
```

---

## 8. 小程序页面路由

### 8.1 主包页面 (TabBar)

| 路径 | 页面 | 说明 |
|------|------|------|
| `pages/index/index` | 首页 | 家庭信息、AI入口、成员列表 |
| `pages/records/records` | 记录 | 计划记录、待办、活动记录 |
| `pages/activity/activity` | 活动 | 活动浏览、AI推荐、参与活动 |
| `pages/profile/profile` | 我的 | 个人中心、家庭管理、设置 |

### 8.2 子包页面

| 子包 | 页面 | 说明 |
|------|------|------|
| `package-family/` | `create-family`, `join-family`, `review-requests`, `member-manage` | 家庭管理 |
| `package-meeting/` | `create-meeting`, `meeting-detail` | 计划管理 |
| `package-profile/` | `settings`, `about`, `admin-dashboard` | 设置与后台 |
| `package-activity/` | `my-favorites` | 活动收藏 |
| `package-kid/` | `kid-home`, `card-confirm`, `task-confirm` | 儿童专区 |
| `package-system/` | `init-db` | 系统初始化 |
| `package-ai/` | `ai-home`, `topic-create`, `topic-detail`, `topic-history`, `correlation` | AI助手 |

---

## 9. 迁移计划

### 9.1 迁移策略

```
阶段〇：项目重组（✅ 已完成）
├── ✅ 0.1 设计 Monorepo 目录结构
├── ✅ 0.2 旧代码移入 legacy/（git mv 保留历史）
├── ✅ 0.3 创建 miniapp/ admin/ server/ docker/ 目录骨架
├── ✅ 0.4 更新 .gitignore
└── ✅ 0.5 各模块 README 文档

阶段一：基础设施搭建（1-2周）
├── ⬜ 1.1 搭建 Spring Boot 项目骨架
├── ⬜ 1.2 设计 MySQL 数据库并建表
├── ⬜ 1.3 配置 Redis 缓存
├── ⬜ 1.4 编写 Dockerfile 和 docker-compose.yml
└── ⬜ 1.5 搭建 Vue3 管理后台项目骨架

阶段二：核心业务迁移（2-3周）
├── 2.1 用户认证模块（微信登录 → JWT Token）
├── 2.2 家庭管理模块（CRUD）
├── 2.3 计划/会议模块（CRUD + 状态流转）
├── 2.4 活动模块（活动库 + 参与记录）
├── 2.5 积分模块（积分记录 + 排行榜）
└── 2.6 数据迁移脚本（CloudBase → MySQL）

阶段三：AI 能力升级（1-2周）
├── 3.1 AI 教育引擎核心（System Prompt + 知识库）
├── 3.2 沟通分析能力（情绪洞察 + 话术生成）
├── 3.3 议程生成能力（增强版）
├── 3.4 活动推荐能力（增强版）
└── 3.5 AI 结果缓存（Redis）

阶段四：小程序重构（2-3周）
├── 4.1 基于 Uni-app 重新搭建小程序框架
├── 4.2 迁移所有页面到 Uni-app
├── 4.3 对接新版 RESTful API
├── 4.4 UI/UX 优化
└── 4.5 多端适配（微信、支付宝）

阶段五：管理后台开发（1-2周）
├── 5.1 用户管理页面
├── 5.2 数据统计看板
├── 5.3 活动/内容管理
└── 5.4 管理员权限系统

阶段六：测试部署（1周）
├── 6.1 单元测试 + 集成测试
├── 6.2 Docker 镜像构建
├── 6.3 CloudBase 部署
└── 6.4 灰度发布 + 全量上线
```

### 9.2 数据迁移注意事项

1. **OpenID 映射**：CloudBase 的 `_openid` 需映射为 MySQL 的 `openid` 字段
2. **时间戳转换**：CloudBase ServerDate 对象需转为 MySQL DATETIME
3. **JSON 字段**：`agendaItems` 等数组字段在 MySQL 中使用 JSON 类型或拆表
4. **文件迁移**：云存储文件可保留在 CloudBase，仅迁移元数据到 MySQL

---

## 10. 部署方案

### 10.1 Docker 镜像结构

```dockerfile
FROM openjdk:17-slim
WORKDIR /app
COPY target/family-meeting.jar app.jar
COPY docker-resources/ entrypoint.sh /
RUN chmod +x /entrypoint.sh
EXPOSE 8080
ENTRYPOINT ["/entrypoint.sh"]
```

### 10.2 CloudBase 部署配置

```yaml
# cloudbaserc.json (扩展)
{
  "envId": "family-meeting-1gqrg61m913ef94c",
  "framework": {
    "name": "family-meeting",
    "plugins": {
      "container": {
        "use": "builtin",
        "inputs": {
          "serviceName": "family-meeting",
          "servicePath": "/",
          "image": "family-meeting:latest",
          "containerPort": 8080,
          "cpu": 1,
          "mem": 2,
          "minNum": 1,
          "maxNum": 5,
          "envVariables": {
            "DB_HOST": "xxx.mysql.tencentcdb.com",
            "DB_PORT": "3306",
            "DB_NAME": "family_meeting",
            "REDIS_HOST": "xxx.redis.tencentcdb.com",
            "REDIS_PORT": "6379",
            "AI_API_KEY": "${DEEPSEEK_API_KEY}"
          }
        }
      }
    }
  }
}
```

### 10.3 环境变量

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
| `AI_API_KEY` | DeepSeek API Key | `sk-***` |
| `AI_MODEL` | AI 模型名称 | `deepseek-chat` |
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
| 基础库版本 | `>= 3.14.3` |
| 云开发环境版本 | `2.0` |
| 代码仓库 | https://gitee.com/yahuD/family-meeting.git |
| UI 组件库 | TDesign Miniprogram 1.13.1 |

---

## 附录 A：当前项目文件结构（2026-06-03 重组后）

```
family-meeting/
├── README.md                     # 项目入口文档
├── .gitignore                    # Git 忽略规则（已更新）
│
├── miniapp/                      # Uni-app 跨端小程序 🚧
│   ├── src/
│   │   ├── pages/                # 主包页面（TabBar）
│   │   │   ├── index/            # 首页
│   │   │   ├── records/          # 记录
│   │   │   ├── activity/         # 活动
│   │   │   └── profile/          # 我的
│   │   ├── subpackages/          # 分包
│   │   │   ├── family/           # 家庭管理
│   │   │   ├── meeting/          # 计划管理
│   │   │   ├── kid/              # 儿童专区
│   │   │   ├── ai/               # AI 助手
│   │   │   └── profile/          # 设置相关
│   │   ├── components/           # 公共组件
│   │   ├── api/                  # API 请求层
│   │   ├── store/                # Pinia 状态管理
│   │   ├── utils/                # 工具函数
│   │   ├── styles/               # 全局样式
│   │   └── static/               # 静态资源
│   └── README.md
│
├── admin/                        # Vue3 管理后台 🚧
│   ├── src/
│   │   ├── views/                # 页面视图
│   │   │   ├── dashboard/        # 数据看板
│   │   │   ├── users/            # 用户管理
│   │   │   ├── families/         # 家庭管理
│   │   │   ├── activities/       # 活动管理
│   │   │   └── settings/         # 系统设置
│   │   ├── components/           # 公共组件
│   │   ├── api/                  # API 请求层
│   │   ├── store/                # Pinia 状态管理
│   │   ├── router/               # Vue Router
│   │   ├── utils/                # 工具函数
│   │   └── styles/               # 全局样式
│   └── README.md
│
├── server/                       # Spring Boot 后端 🚧
│   ├── src/main/java/com/familymeeting/
│   │   ├── controller/           # REST 控制器
│   │   ├── service/              # 业务逻辑层
│   │   │   └── ai/               # AI 教育引擎（核心）
│   │   ├── repository/           # JPA Repository
│   │   ├── model/
│   │   │   ├── entity/           # 数据库实体
│   │   │   ├── dto/              # 数据传输对象
│   │   │   └── vo/               # 视图对象
│   │   ├── config/               # Spring 配置
│   │   ├── security/             # 安全认证
│   │   └── common/               # 公共工具/异常
│   ├── src/main/resources/
│   │   └── db/migration/         # Flyway 数据库迁移脚本
│   └── README.md
│
├── docker/                       # Docker 部署 🚧
│   ├── nginx/                    # Nginx 配置
│   └── README.md
│
├── docs/                         # 项目文档
│   ├── project.md                # 本文档
│   └── memo.md                   # 需求备忘录
│
├── scripts/                      # 工具脚本
│   ├── db-migrate/               # 数据迁移
│   └── deploy/                   # 部署脚本
│
├── legacy/                       # 旧版微信原生小程序（迁移参考）
│   ├── app.js / app.json / app.wxss
│   ├── pages/                    # 主包页面
│   ├── package-*/                # 7 个子包
│   ├── cloudfunctions/           # 12 个云函数
│   ├── utils/db.js               # 数据库工具（核心）
│   ├── images/                   # 图片资源
│   └── README.md                 # 迁移状态追踪
│
└── .claude/ / .trae/ / .workbuddy/  # 开发工具配置
```

> 🚧 = 待实现，✅ = 已完成。旧版代码在 `legacy/` 中，通过 `git mv` 保留完整历史。

---

## 附录 B：关键待确认事项

1. **DeepSeek API Key**：当前配置在云函数环境变量，迁移后需在 Spring Boot 中管理
2. **CloudBase 云存储**：现有头像/照片是否保留在 CloudBase 还是迁移到其他对象存储
3. **微信支付**：未来是否需要积分兑换、付费订阅等支付能力
4. **管理后台用户量级**：预估管理员用户量以确定服务器配置
5. **AI 模型选择**：是否继续使用 DeepSeek 还是考虑其他模型（GPT-4o、Claude 等）
6. **多平台优先级**：支付宝、抖音、H5 等平台的支持优先级
