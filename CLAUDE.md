# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 项目概述

**家晤 (Family Meeting)** — 聚焦家庭亲子关系成长的智能平台。V2 功能完整，处于早期运营与迭代阶段。架构：Uni-app 跨端小程序 + Vue3 管理后台 + Spring Boot 后端。

## 常用命令

### 小程序 (miniapp/)
```bash
cd miniapp && npm install && npm run dev:mp-weixin   # 启动微信小程序开发
npm run dev:mp-alipay                                 # 启动支付宝小程序开发
npm run build:mp-weixin                               # 构建微信小程序
```

### 管理后台 (admin/)
```bash
cd admin && npm install && npm run dev                # 启动开发服务器
npm run build                                         # 构建
```

### 后端 (server/)
```bash
cd server
bash start-local.sh   # 本地启动（local profile；DB 强制打回本机 family，微信凭据取自 .env）
./mvnw test                                               # 运行测试
./mvnw clean package -DskipTests                          # 构建所有模块
./mvnw clean package -pl admin -DskipTests                # 仅构建 admin 模块
```

### 部署（宝塔面板）
```bash
./mvnw clean package -pl admin -DskipTests                   # 构建 JAR
# 将 admin/target/family-meeting-admin.jar 上传至服务器
# 宝塔 → Java 项目 → 重启项目
```

## 架构

### 项目结构

```
family-meeting/
├── miniapp/     # Uni-app (Vue3) 跨端小程序 → 客户端层
├── admin/       # Vue3 + Vite + TDesign Vue → 管理后台
├── server/      # Spring Boot 若依多模块 → REST API + AI 引擎
├── legacy/      # 旧版微信原生小程序 → 迁移参考（勿直接修改）
├── docker/      # Dockerfile + Nginx 配置（历史遗留，已不使用）
├── docs/        # project.md（核心文档）、memo.md（需求备忘录）、family-meeting/ 等主题子目录、archive/ 归档
└── scripts/     # 数据迁移/部署脚本
```

### 数据流

```
Uni-app 小程序 ──► Nginx ──► Spring Boot API ──► MySQL 8.0
Vue3 管理后台 ──►          │                    ├──► Redis 7.x
                            └──► 外部 AI API (DeepSeek/Claude)
```

### 后端多模块 (server/)

基于若依 (RuoYi) 框架，采用 Maven 多模块结构：

| 模块 | artifactId | 职责 |
|------|-----------|------|
| `admin/` | family-meeting-admin | 启动入口、Controller、YML 配置 |
| `common/` | family-meeting-common | 通用工具、注解、异常、BaseEntity、Redis |
| `framework/` | family-meeting-framework | Security/JWT、Filter、AOP、数据源 |
| `system/` | family-meeting-system | 系统业务：用户/角色/菜单/部门 |
| `quartz/` | family-meeting-quartz | 定时任务管理 |

**技术栈**: Spring Boot 4.x + MyBatis + Druid + Spring Security + JWT + SpringDoc

**核心配置前缀**: `family-meeting:` (application.yml，对应 `FamilyMeetingConfig` 类)
**数据库初始化脚本**: `server/sql/` (ry_20260417.sql + quartz.sql)

### API 模块规划

| 路径前缀 | 说明 |
|----------|------|
| `/api/v1/profile` | 小程序用户资料、AI 画像、管理端用户列表 |
| `/api/v1/conversations` | AI 对话会话与消息 |
| `/api/v1/observations` | 孩子观察记录 |
| `/api/v1/shares` | ~~分享奖励配置与记录~~ — **2026-12-15 已整体下线**（后端 `ShareController` 与小程序调用均已删除，`fm_users` 三个分享列保留但不再读写） |
| `/api/v1/ai` | AI 教育咨询、推荐、沟通分析 |
| `/api/v1/weekly-report` | 成长周报（仅小程序侧：生成/查询/历史；管理端 `/admin/*` 端点与后台页面已下线） |
| `/api/v1/assessments` | 育儿风格探索（小程序提交/查询 + 管理端 admin 端点） |
| `/api/v1/partners` | 公众号合作号主归因（`/admin/*` 管理端：号主 CRUD + 每号注册/测评统计 + scene 有效性；`/attribution` 小程序端已登录用户归因补写，COALESCE 不覆盖）— 2026-08-20/08-21；2026-11-30 父母型格下线后单端化：`target_apps` 仅 `family_meeting`（V26 迁移存量 parent_type/both），`/v1/assessments/poster-qrcode` 固定家晤出码（落地 `pages/chat/chat`，缓存 `poster_qrcode:fam:v2:*`）；家晤 miniapp 已补齐 scene/ref 捕获→登录携带→attribution 补写全链路（`miniapp/src/utils/source-channel.js`） |
| `/api/v1/profile/seed/*` | 种子用户申请/状态（小程序） + `/admin/seed/*` 管理端审核 |
| `/system/*` | 系统管理（用户/角色/菜单，复用若依） |
| `/monitor/*` | 监控（在线用户/日志，复用若依） |

### AI 教育引擎

核心设计理念：以专业教育专家身份（20年儿童教育心理学家 Prompt），结合知识库（皮亚杰发展心理学、PET 父母效能训练、正面管教、非暴力沟通等），提供议程生成、活动推荐、亲子沟通分析、成长评估、即时育儿咨询。

#### AI 记忆系统（2026-06-26 上线）

AI 通过三层记忆机制"越来越懂用户"：

| 机制 | 说明 | 存储位置 | 技术实现 |
|------|------|----------|----------|
| **短期记忆** | 每轮对话带最近 N 条历史消息作为上下文（N 可在管理后台配置，默认 20） | `fm_messages` 表 | `AiChatService.buildPriorMessages()` |
| **对话模式感知** | 不同孩子/通用模式的对话自动隔离——切换孩子或回到通用模式时自动创建新对话 | `fm_conversations.child_name` 字段 | `getOrCreateConversation()` 校验 child context |
| **用户画像** | 从对话中异步提取关键信息（孩子年龄/性格、育儿关注点、家庭结构、沟通风格等），JSON 深合并增量更新，拼入 system prompt 以提供个性化回应 | `ai_user_profile` 表 | `UserProfileService.extractAndMergeProfile()` [@Async] |

**关键配置项（`sys_config` 表）**：
- `familymeeting.chat.dailyLimit` — 每日对话限制次数（默认 **5**，0=不限制；2026-12-15 由 2 调整为 5）
- `familymeeting.chat.maxContextMessages` — 上下文消息数（默认 20）
- `familymeeting.chat.model` / `familymeeting.chat.apiKey` / `familymeeting.chat.apiUrl` — AI 核心配置（唯一正确来源，火山方舟 Ark；所有 AI 调用统一「优先 sys_config，fallback aiConfig」，已不再用 `.env` 的 `AI_API_KEY`/`AI_MODEL`）

#### 画像提取与对话失败可观测性（2026-09-17）

针对生产诊断（23 用户仅 4 画像、其中 3 个来自测评写入，对话提取近乎不工作；"场景无法生成"类失败 DB 零痕迹）的四项修复：

| # | 修复 | 说明 |
|---|------|------|
| 1 | 回放路径补挂提取 | `replayCachedResponse` / `chatFromCache` 原样不触发画像提取——新用户首聊多走场景卡回放，注定零画像。现四条路径（实时流式/非流式/流回放/非流回放）全部触发提取 |
| 2 | 提取状态持久化 | `ai_user_profile` 新增 `last_extract_status/at/error` 三列（`success/empty/invalid_json/api_error/error`），`upsertExtractStatus` 落库；`callDeepSeekForExtraction` 失败改抛异常（原静默返 null 与"无信息"混淆）；ChatMonitor.vue 画像区显示"提取状态"行 |
| 3 | children 规则放宽 | 提取 prompt 注入 `fm_child_profiles` 已知孩子作 key 来源；无名字时允许"未命名孩子"占位，不再因缺名字整体丢弃 children |
| 4 | 对话失败留痕 | 新表 `fm_chat_failures` + `ChatFailureRecorder`，落库前/降级路径失败记录（stage: `ai_api_mock/ai_api_fallback/cache_replay/stream_unhandled/send_unhandled`）；端点 `GET /v1/chat/admin/failures/{userId}`；对话详情附最近失败列表 |

**部署顺序**：必须先在生产库应用 `V23__chat_observability.sql` 再部署新 JAR——新代码 SELECT 引用新列，缺列会导致画像查询报错。

**顺带修复**：工作区未提交的 insights 心跳改动存在编译错误（循环内 `Thread.sleep` 未 catch `InterruptedException` + 悬空 catch），已修正。

#### 聊天体验优化（2026-07-16 上线，2026-07-16 修复缓存完整性问题）

针对用户反馈"聊天等待太慢"的四项 P0/P1 改进：

| 改进 | 说明 | 效果 |
|------|------|------|
| **本地骨架屏** | 发送消息后前端立即渲染默认骨架卡片，不等服务端 pre_insights 事件 | 首反馈从 T+3s → <100ms |
| **msgSecCheck 异步化** | 微信内容安全审核改为 @Async 乐观通过策略，不阻塞主流程 | 消除 100~500ms 同步等待 |
| **进度步骤条** | insight-block 展示 4 步进度指示器（理解问题→查阅知识库→分析情况→生成建议） | 等待可理解，焦虑感降低 |
| **场景卡片缓存** | 8 个场景 × 5 个年龄桶 = 40 条预生成缓存，首次 AI 回复自动回写 Redis（7 天 TTL） | 新用户首次 <1s 秒开 |
| **场景卡插画化**（2026-09-17） | 聊天页首页 8 张翻页场景卡由 emoji+文字卡改为整面手绘插画（场景文案已烧在图内），撤掉文字层；翻页手势/圆点/提示条不变 | 插画托管 Nginx 站点根目录 `static/family-meeting/scenario-0{1..8}.jpg`，URL 走 `/static/family-meeting/`（与分享图 family-meeting.png 同通道，后端零改动）；文件名编号=卡片 id=后端 scenarioId，源图压缩副本在 `docs/assets/upload/` |

**缓存命中条件（三重判断）**：
1. `scenarioId != null` — 场景卡片触发
2. `conversationId` 为空 — 新对话首条消息
3. `!hasConversationHistory(userId)` — 用户无对话历史（纯新用户）

回访用户（有对话历史）始终走实时 AI 获取个性化回复，不使用通用缓存。

**缓存回放流程**：`AiChatService.replayCachedResponse()` 完整执行对话创建 → 用户/AI 消息持久化 → SSE 事件（insights + text 分块 + done），行为与实时 AI 流程完全一致。非流式降级路径通过 `chatFromCache()` 同步覆盖。

**cleanContent 修复**：流式状态机 PASSTHROUGH 阶段追加正文到 `ctx.cleanContent`（之前只赋值一次）；`extractInsights()` 三种策略均改为同时捕获 insights 块之前和之后的正文。

**新增服务**：`ScenarioCacheService` — Redis 缓存管理，`scenario:cache:{scenarioId}:{ageBucket}` 键模式
**每日限额语义**：限额只由 `familymeeting.chat.dailyLimit` 决定（种子用户豁免）；分享奖励已下线，不再有"分享解锁额外次数"，超限提示统一为"今日对话次数已用完（N 次），明日再来"。`dailyLimit=0` 表示不限制。

**前端 API 修复**：`miniapp/src/api/chat.js` 的 `sendMessageStream` / `sendMessage` 请求体需显式传递 `scenarioId` 和 `childAge`（之前 store 传了但 API 层漏掉了）。

**模块循环依赖修复（2026-07-28）**：`store/user.js` → `api/profile.js` → `api/request.js` → `store/user.js` 形成闭环，导致 `profileApi undefined` 运行时错误。

- **request.js**（miniapp）：改用 `getActivePinia()._s.get('user')` 获取 store 实例，不再直接 `import { useUserStore }`——Pinia 内部注册表不参与模块依赖图，彻底打破循环
- **user.js**（miniapp）：`needsUnionidUpdate` 重新登录后 `userInfo.value` 改用展开合并 `{ ...userInfo.value, ...res.userInfo }`，防止丢失 `id` 字段
- **chat.vue**（miniapp）：`checkOnboarding()` 重构为 5 层递进检查（children → onboarding_completed 标记 → fetchProfile → 已登录用户兜底 → 真正新用户），不再删除已完成的引导标记；新增 watch 监听 children 到达自动关闭引导

**管理后台菜单结构**（菜单为前端硬编码 `App.vue`，非 sys_menu）：

```
仪表盘（单页，无 Tab）：总用户数、今日对话、本周观察、AI反馈 + 7天趋势/心情分布/观察图表 + 最近对话
├── 家晤
│   ├── 对话监控 → 对话列表（含"对话模式"列）→ 查看详情 → AI 用户画像
│   ├── 一刻管理 → 观察记录列表
│   ├── 种子用户审核
│   └── 评估总览 → 所有用户测评结果列表 + 风格分布统计（支持按风格/来源筛选；来源 `parent_type` 标注「父母型格（历史）」）
├── 公众号合作（一级菜单）→ 号主列表（归因码 bd_/pub_ 自动分配，目标端固定家晤）/每号注册+测评统计/下载家晤小程序码/启停（`/partners`，视图 `views/partners/`）
├── 用户管理 → 用户列表（含来源列/育儿风格列，来源可标「父母型格（历史）」）→ 详情 → 危险操作 → 一键清空用户业务数据
└── 系统设置 → AI 引擎配置 → 上下文消息数
```

**关键 API**：`/v1/chat/admin/max-context-messages`、`/v1/chat/admin/profile/{userId}`、`/v1/assessments/admin/list`、`/v1/assessments/admin/stats`、`/v1/assessments/poster-qrcode`

> 后台「周报管理」（`/reports`）与「收藏洞察」（`/insights`）两个页面已于 2026-12-15 下线：周报仅保留小程序侧闭环，收藏洞察整体停用。

**小程序入口**：我的 → AI 了解的我（`/subpackages/profile/ai-profile`）

#### 用户数据清空（2026-07-03）

管理后台用户详情页支持一键清空指定用户的所有业务数据。需要输入"确认清空"进行二次确认。

- **API**: `DELETE /v1/profile/admin/users/{userId}/data`
- **Service**: `ProfileService.clearUserBusinessData(userId)` [@Transactional]
- **保留**: 用户账号（`fm_users` 记录、openid、昵称、头像）
- **清空**: 对话/消息/观察记录/周报/AI 画像/孩子资料；父母型格历史数据（`fm_scenario_records`/`fm_strategy_collections`/`fm_match_records`/`fm_style_diary`/`fm_micro_actions`/`fm_user_events`）（挑战打卡已随挑战功能下线 2026-08-18；收藏洞察与分享计数已于 2026-12-15 下线）

**数据库迁移**：`V6__user_profile.sql`（新增 `ai_user_profile` 表 + `fm_conversations.child_name` 列）
- `V15__seed_user.sql`：`fm_users` 加 `seed_status`、`seed_joined_at`、`seed_application_note`、`last_login_at`（2026-07-22）
- `V16__match_updated_at.sql`：`fm_match_records` 加 `updated_at` 列（2026-07-22）
- `V21__source_channel.sql`：`fm_users` 加 `source_channel` 列（公众号归因来源短码，2026-08-20）
- `V22__partner_sources.sql`：新增 `fm_partner_sources` 号主归因映射表（scene_code/ref_code/号主名/状态，2026-08-20）
- `V23__chat_observability.sql`：`ai_user_profile` 加画像提取状态三列 + 新增 `fm_chat_failures` 对话失败留痕表（2026-09-17）
- `V24__micro_action_loop.sql`：新增 `fm_micro_actions`（今晚行动，UNIQUE scenario_record_id）+ `fm_user_events`（埋点）+ sys_config 种子 `familymeeting.microAction.enabled` / `familymeeting.radar.actionConversion`（2026-09-18，PRD `docs/archive/parent-type/action-loop-prd.md`）
- `V25__partner_target_apps.sql`：`fm_partner_sources` 加 `target_apps` 列（号主归因码目标小程序，存量默认 parent_type；2026-09-18）
- `V26__remove_parent_type.sql`：父母型格下线——`fm_partner_sources.target_apps` 存量 `parent_type`/`both` 全部迁移为 `family_meeting` 并修正列默认值/注释；删除 `familymeeting.microAction.enabled`、`familymeeting.radar.actionConversion` 两个配置（2026-11-30）——**须先执行再部署新 JAR**
- `V27__retire_share_reward.sql`：分享奖励下线——删除 `familymeeting.share.rewardCount` 配置，`familymeeting.chat.dailyLimit` 由 2 调整为 5（幂等，含缺失行兜底插入；2026-12-15）——与部署无强依赖，建议部署后立即执行

#### 功能下线与降级记录（2026-12-15）

产品决策批量收敛低价值/未闭环功能，代码已同步删除，表结构统一保留：

| 功能 | 处置 | 说明 |
|---|---|---|
| 收藏洞察（`fm_saved_insights`） | **整体下线** | 删除小程序收藏按钮/我的收藏页、后台 `/insights` 页、`InsightController`/`InsightService`/`FmSavedInsightMapper`；表停写保留，未 DROP。**AI 结构化卡片链路（`insight-block` 渲染、`extractInsights`、`message.insights`）不受影响** |
| 分享奖励 | **整体下线** | 删除 `ShareController`、小程序 `api/share.js`、徽标与剩余次数提示、后台分享配置；`fm_users.share_count/last_share_date/last_share_reward` 三列保留不删；每日限额改为 5（见 `V27`） |
| 后台周报管理 | **降级** | 删除 `/reports` 页面与 `api/weekly-report.js`；小程序周报生成/查看/轮询与后端 `WeeklyReportController`/`WeeklyReportService`/`WeeklyReportTask` **全部保留** |
| 对话历史 | **降级保留** | 保留列表与详情页；移除"上拉加载更多"假文案与空 `onSearch`，不新增分页；后端接口未动 |
| 埋点 `fm_user_events` | **停写** | 删除 `ServerEventRecorder`/`FmUserEventMapper`/`FmUserEvent` 及 `AssessmentService` 调用点；表保留 |
| 后台占位页 | **删除** | `views/activities|families|users|settings/index.vue` 四个未注册路由的脚手架 |
| 支付宝小程序端 | **删除** | `manifest.json` 的 `mp-alipay` 与 `dev:mp-alipay` 脚本（appid 一直为空，从未构建发布） |
| 后台"基本设置"与温度/Token | **删除** | `SettingsView` 中的假控件（不落库/后端不读），真实生效的限额、上下文、模型、API 地址、提示词配置保留 |
| 成长月报 | **取消** | 仅存在于 roadmap，代码零实现，已在文档标记取消 |

#### 育儿风格探索（2026-07-17 上线）

12 道自研生活场景单选题（Baumrind 四型教养理论），后端规则计分得出主导/次要风格，结果写入 `ai_user_profile.parentingStyle`，AI 对话个性化即刻生效。题库全文、计分规则、合规红线、API 契约见 `docs/family-meeting/assessment-parenting-style.md`（唯一事实来源）。

- **合规红线**：对外措辞只用"探索/测一测"（禁用"量表/测评/诊断/心理"等临床词汇）；结果页不呈现分数刻度 + 免责声明；分享自愿
- **后端**：`AssessmentService`（计分/判型/traits）+ `AssessmentController`（`/v1/assessments`）+ `fm_assessment_results` 表（V12 迁移，每次提交一行保留历史）
- **画像联动**：`UserProfileService.mergeExternalProfile()` 顶层键整体替换（非 deepMerge），同步执行；`isEmptyProfile` 白名单含 `parentingStyle`
- **小程序入口**：冷启动引导第 3 步（可跳过）、聊天页全宽横幅卡（未测/已测双态）、结果页 CTA 导流开聊（`pending_style_chat` intent，尊重 aiChatEnabled）；分包 `subpackages/assessment`
- **管理后台**：用户管理列表"育儿风格"列 + 详情"育儿风格"卡片（四型得分仅管理端可见）；评估总览页（家晤子菜单，全量测评结果 + 风格分布统计 + 按风格/来源筛选）；一键清空已纳入测评记录

## 项目当前状态

项目处于 **V2 功能完整，早期运营与迭代阶段**。核心功能已上线：AI 对话引擎（流式+记忆系统）、一刻观察记录（含照片）、成长周报（小程序侧）、冷启动引导、反馈闭环、育儿风格探索。管理后台（Vue3 + TDesign Vue）已完成仪表盘、对话监控、用户管理、AI 配置、评估总览、公众号合作等功能（周报管理与收藏洞察于 2026-12-15 下线）。

**父母型格小程序已于 2026-11-30 下线**（比赛结束且无运营反响）：删除 `parent-type/` 源码与独占的匹配/场景训练/雷达/微行动前后端代码，6 张历史表与数据保留（业务代码不再读写，仅「一键清空」会删除）。产品线文档归档至 `docs/archive/parent-type/` 与 `docs/archive/competition/`；测评文档迁至 `docs/family-meeting/assessment-parenting-style.md`。育儿风格探索与 AI 画像 `parentingStyle` 仍在家晤侧生效。

**UnionID 与种子用户**：家晤老用户 `unionid` 可能为空，登录时 `updateUnionid` 自动补齐；种子用户享无限制对话等特权。详见 `docs/family-meeting/unionid-and-seed-users.md`。

**待完成**：
- P2-2 微信服务通知推送（依赖订阅消息模板申请）
- **微信小程序审核**：已解决（企业主体切换完成），可重新提交

#### 安全加固 — 全局异常处理与信息泄露修复（2026-07-28）

在一次自动化扫描攻击中，攻击者先后用 Log4Shell JNDI 注入和 SQL 时间盲注探测了 `/v1/auth/wechat-login` 和 `/v1/conversations` 接口。两次攻击均被 Spring 类型转换层拦截（`URI.create()` / `MethodArgumentTypeMismatchException`），未造成实际危害。

**已完成的全局安全加固**：

| 文件 | 修复内容 |
|------|----------|
| `AuthController.java` | js_code 白名单 `^[A-Za-z0-9_-]{1,128}$` + URLEncoder 防御深度 |
| `GlobalExceptionHandler.java` | `MethodArgumentTypeMismatchException` → 返回通用消息，不再泄露参数名/类型/值 |
| `GlobalExceptionHandler.java` | `RuntimeException` / `Exception` → 返回通用消息，不再泄露异常详情 |
| `GlobalExceptionHandler.java` | `MissingPathVariableException` → 返回通用消息，不再泄露变量名 |
| `ChatController.java` | 修复 2 处 `e.getMessage()` 泄露（文件保存/JSON解析异常） |
| `ChatController.java` | `ChatStreamRequest.message` 添加 `@NotBlank` + `@Size(max=4000)` 校验 |
| `ObservationController.java` | 修复 2 处 `e.getMessage()` 泄露（照片上传异常） |
| `CommonController.java` | 修复 2 处 `e.getMessage()` 泄露（文件上传异常） |
| `CaptchaController.java` | 修复 1 处 `e.getMessage()` 泄露（验证码生成异常） |
| `WeeklyReportController.java` | `LocalDate.parse()` 添加 try-catch 异常处理 |

**已知风险（框架层面，优先级较低）**：
- ~~`TestController`~~ — 2026-08-18 冗余清理已移除（原含硬编码 admin/admin123 凭据且无 `@PreAuthorize`，任何已认证用户可访问）
- `CacheController` 已加**键前缀白名单**（2026-08-18）：`clearCacheKey`/`clearCacheName` 仅允许白名单前缀内业务缓存；`clearCacheAll` 只清白名单键，登录会话 / IP 黑名单受保护
- 部分 Controller 的 `catch (RuntimeException)` 仍使用 `e.getMessage()`——若未来 Service 层抛出含内部信息的异常可能泄露，建议逐步改造为结构化错误码

#### IP 黑名单自动防御（2026-07-28）

基于 Redis 的全局 IP 黑名单机制。当请求参数中检测到高置信度攻击特征（JNDI 注入、SQL 注入探测等）时，自动将攻击者 IP 封禁 1 小时。被禁 IP 在 Filter 层直接返回 403，不进入任何 Controller。

**新增文件**：

| 文件 | 路径 | 说明 |
|------|------|------|
| `AttackDetector.java` | `common/utils/ip/` | 攻击特征检测工具（正则匹配，静态方法） |
| `IpBlacklistService.java` | `common/core/ip/` | Redis 黑名单管理（block/isBlocked/unblock） |
| `IpBlacklistFilter.java` | `common/filter/` | Filter 层 IP 拦截（最高优先级，内网白名单） |

**修改文件**：
- `FilterConfig.java` — 注册 `IpBlacklistFilter`（`HIGHEST_PRECEDENCE`，条件启用 `ip-blacklist.enabled=true`）
- `GlobalExceptionHandler.java` — `MethodArgumentTypeMismatchException` 处理中增加攻击检测 + IP 封禁
- `AuthController.java` — 微信 code 白名单拒绝时，若含攻击特征则自动封禁 IP
- `CacheConstants.java` — 新增 `IP_BLACKLIST_KEY = "ip_blacklist:"`
- `application.yml` — 新增 `ip-blacklist.enabled` / `ip-blacklist.ttl-hours` 配置

**攻击检测规则**：`${jndi:` / `rmi://` / `ldap://` / `SLEEP()` / `BENCHMARK()` / `UNION SELECT` / `EXEC()` / 路径遍历 / 命令注入

**白名单**：内网 IP（`10.x`、`172.16-31.x`、`192.168.x`、`127.0.0.1`）永不被封禁

**Redis 存储**：Key `ip_blacklist:{ip}`，Value JSON `{"reason":"JNDI_INJECTION","blockedAt":"..."}`，TTL 1 小时

**禁用方式**：`ip-blacklist.enabled: false`（Filter 不注册，服务调用封禁为 no-op）

### 关键环境信息

- CloudBase 环境 ID: `family-meeting-1gqrg61m913ef94c` (ap-guangzhou)
- 微信小程序 AppID: `wx55340aa5e9d3729c`
- 代码仓库: https://gitee.com/yahuD/family-meeting.git
- 环境变量：`DB_HOST/PORT/NAME/USER/PASSWORD`、`REDIS_HOST/PORT/PASSWORD`、`JWT_SECRET`、`WX_APPID`、`WX_SECRET`（AI 配置已迁移到 `sys_config` 表的 `familymeeting.chat.*`，不再用 `AI_API_KEY`/`AI_MODEL`）
- 默认管理员: `admin` / `admin123`
- Druid 控制台: `http://localhost:8080/druid/` (admin/admin123)
- Swagger: `http://localhost:8080/swagger-ui.html`

### 迁移策略

旧版云函数（12个，在 `legacy/cloudfunctions/`）的功能已迁移到 Spring Boot Service 层。新版数据库使用 MySQL（迁移 V2~V20），不再依赖 CloudBase 文档数据库。`legacy/` 目录仅作历史参考，**不要再修改其中的代码**。

详细架构和迁移计划见 `docs/project.md`。

## Agent skills

### Issue tracker

Issue 以本地 markdown 文件形式跟踪于 `.scratch/<feature-slug>/`。See `docs/agents/issue-tracker.md`.

### Triage labels

使用五个默认分类标签（needs-triage / needs-info / ready-for-agent / ready-for-human / wontfix）。See `docs/agents/triage-labels.md`.

### Domain docs

单上下文布局：根目录 `GLOSSARY.md` + `docs/adr/`（当前均不存在，技能会静默跳过）。See `docs/agents/domain.md`.
