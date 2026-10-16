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
├── docs/        # project.md（核心文档）、memo.md（需求备忘录）、按产品线分子目录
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
| `/api/v1/shares` | 分享奖励配置与记录 |
| `/api/v1/ai` | AI 教育咨询、推荐、沟通分析 |
| `/api/v1/weekly-report` | 成长周报（小程序 + 管理端 admin 端点） |
| `/api/v1/assessments` | 育儿风格探索（小程序提交/查询 + 管理端 admin 端点） |
| `/api/v1/match` | 双人伴侣匹配（生成邀请码/查询/绑定/匹配报告/我的状态/双人剧场） |
| `/api/v1/scenarios` | 场景训练（今日场景/提交选择/AI反馈/策略收藏/周统计） |
| `/api/v1/partners` | 公众号合作号主归因（`/admin/*` 管理端：号主 CRUD + 每号注册/测评统计（含 countsByApp 分端）+ scene 有效性；`/attribution` 小程序端已登录用户归因补写，COALESCE 不覆盖）— 2026-08-20/08-21；2026-09-18 加 `target_apps`（parent_type/family_meeting/both）：一码两端共用，`/v1/assessments/poster-qrcode` 加 `app` 参按端出码（家晤落地 `pages/chat/chat`），归因校验按端核对 target_apps；家晤 miniapp 已补齐 scene/ref 捕获→登录携带→attribution 补写全链路（`miniapp/src/utils/source-channel.js`） |
| `/api/v1/profile/radar` | 成长雷达聚合端点（7 维度数据，聚合评估/训练/收藏/匹配）— 已上线（`ProfileService.getRadarData()`；附管理端调试端点 `/v1/profile/admin/radar/{userId}`，2026-08-14） |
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
- `familymeeting.chat.dailyLimit` — 每日对话限制次数（默认 2，0=不限制）
- `familymeeting.chat.maxContextMessages` — 上下文消息数（默认 20）
- `familymeeting.share.rewardCount` — 分享奖励次数（默认 5）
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
**baseLimit=0 语义**：`GET /v1/shares/status` 返回 `remaining=-1`（哨兵值，表示无限制），小程序不显示"剩余X次"

**前端 API 修复**：`miniapp/src/api/chat.js` 的 `sendMessageStream` / `sendMessage` 请求体需显式传递 `scenarioId` 和 `childAge`（之前 store 传了但 API 层漏掉了）。

**模块循环依赖修复（2026-07-28）**：`store/user.js` → `api/profile.js` → `api/request.js` → `store/user.js` 形成闭环，导致 `profileApi undefined` 运行时错误。

- **request.js**（miniapp + parent-type）：改用 `getActivePinia()._s.get('user')` 获取 store 实例，不再直接 `import { useUserStore }`——Pinia 内部注册表不参与模块依赖图，彻底打破循环
- **user.js**（miniapp + parent-type）：`needsUnionidUpdate` 重新登录后 `userInfo.value` 改用展开合并 `{ ...userInfo.value, ...res.userInfo }`，防止丢失 `id` 字段
- **chat.vue**（miniapp）：`checkOnboarding()` 重构为 5 层递进检查（children → onboarding_completed 标记 → fetchProfile → 已登录用户兜底 → 真正新用户），不再删除已完成的引导标记；新增 watch 监听 children 到达自动关闭引导

**管理后台菜单结构**（左侧栏按产品分组；菜单为前端硬编码 `App.vue`，非 sys_menu）：

```
仪表盘（Tab 切换：家晤 / 父母型格）
│  家晤：总用户数、今日对话、本周观察、AI反馈 + 7天趋势/心情分布/观察图表 + 最近对话
│  父母型格：已测评用户、训练次数、收藏数、匹配对 + 风格分布饼图/柱图 + 最近测评
├── 家晤
│   ├── 对话监控 → 对话列表（含"对话模式"列）→ 查看详情 → AI 用户画像
│   ├── 一刻管理 → 观察记录列表
│   ├── 周报管理 → 周报列表（含用户/状态筛选）→ 点击详情 → Drawer 展示完整周报（Markdown 渲染，与小程序一致）
│   └── 收藏洞察 → 全量 AI 洞察收藏列表（可按用户筛选，后端分页）
├── 父母型格
│   ├── 评估总览 → 所有用户测评结果列表 + 风格分布统计（支持按风格/来源筛选，后端分页）
│   ├── 场景训练记录 → 全量场景训练列表（支持按类别筛选，含"今晚微行动"列）
│   ├── 策略收藏 → 全量策略收藏列表
│   ├── 风格日记 → 全局统计 + 场景/收藏类别分布
│   ├── 伴侣匹配 → 匹配对列表（双方风格/状态）+ 风格组合分布 + 匹配报告 Drawer
│   └── 成长雷达 → 单用户 7 维雷达调试端点（输入用户 ID 查看）
├── 公众号合作（一级菜单，跨产品）→ 号主列表（归因码 bd_/pub_ 自动分配 + 目标小程序多选：家晤/父母型格/双端）/每号注册+测评统计（双端拆分）/按端下载专属小程序码/启停（`/partners`，视图 `views/partners/`）
├── 用户管理 → 用户列表（含来源列/育儿风格列）→ 详情 → 危险操作 → 一键清空用户业务数据
└── 系统设置 → AI 引擎配置 → 上下文消息数
```

**关键 API**：`/v1/chat/admin/max-context-messages`、`/v1/chat/admin/profile/{userId}`、`/v1/weekly-report/admin/list`、`/v1/weekly-report/admin/{id}`、`/v1/assessments/admin/list`、`/v1/assessments/admin/stats`、`/v1/assessments/poster-qrcode`、`/v1/insights/admin/list`、`/v1/match/admin/list`、`/v1/match/admin/stats`、`/v1/match/my-status`、`/v1/match/bind/{code}`、`/v1/match/duet-scenario`、`/v1/scenarios/today`、`/v1/scenarios/{id}/choice`、`/v1/scenarios/{id}/feedback`、`/v1/scenarios/{id}/what-if`、`/v1/scenarios/{id}/perspective`、`/v1/scenarios/collect`、`/v1/profile/radar`、`/v1/profile/admin/radar/{userId}`

**小程序入口**：我的 → AI 了解的我（`/subpackages/profile/ai-profile`）

#### 用户数据清空（2026-07-03）

管理后台用户详情页支持一键清空指定用户的所有业务数据。需要输入"确认清空"进行二次确认。

- **API**: `DELETE /v1/profile/admin/users/{userId}/data`
- **Service**: `ProfileService.clearUserBusinessData(userId)` [@Transactional]
- **保留**: 用户账号（`fm_users` 记录、openid、昵称、头像）
- **清空**: 对话/消息/收藏洞察/观察记录/周报/AI 画像/孩子资料，重置分享计数（挑战打卡已随挑战功能下线，2026-08-18）

**数据库迁移**：`V6__user_profile.sql`（新增 `ai_user_profile` 表 + `fm_conversations.child_name` 列）
- `V15__seed_user.sql`：`fm_users` 加 `seed_status`、`seed_joined_at`、`seed_application_note`、`last_login_at`（2026-07-22）
- `V16__match_updated_at.sql`：`fm_match_records` 加 `updated_at` 列（2026-07-22）
- `V21__source_channel.sql`：`fm_users` 加 `source_channel` 列（公众号归因来源短码，2026-08-20）
- `V22__partner_sources.sql`：新增 `fm_partner_sources` 号主归因映射表（scene_code/ref_code/号主名/状态，2026-08-20）
- `V23__chat_observability.sql`：`ai_user_profile` 加画像提取状态三列 + 新增 `fm_chat_failures` 对话失败留痕表（2026-09-17）
- `V24__micro_action_loop.sql`：新增 `fm_micro_actions`（今晚行动，UNIQUE scenario_record_id）+ `fm_user_events`（埋点）+ sys_config 种子 `familymeeting.microAction.enabled` / `familymeeting.radar.actionConversion`（2026-09-18，PRD `docs/parent-type/action-loop-prd.md`）
- `V25__partner_target_apps.sql`：`fm_partner_sources` 加 `target_apps` 列（号主归因码目标小程序，存量默认 parent_type；2026-09-18）——**须先执行再部署新 JAR**（insert/update/统计 SQL 已引用该列）

#### 育儿风格探索（2026-07-17 上线）

12 道自研生活场景单选题（Baumrind 四型教养理论），后端规则计分得出主导/次要风格，结果写入 `ai_user_profile.parentingStyle`，AI 对话个性化即刻生效。题库全文、计分规则、合规红线、API 契约见 `docs/parent-type/assessment-parenting-style.md`（唯一事实来源）。

- **合规红线**：对外措辞只用"探索/测一测"（禁用"量表/测评/诊断/心理"等临床词汇）；结果页不呈现分数刻度 + 免责声明；分享自愿
- **后端**：`AssessmentService`（计分/判型/traits）+ `AssessmentController`（`/v1/assessments`）+ `fm_assessment_results` 表（V12 迁移，每次提交一行保留历史）
- **画像联动**：`UserProfileService.mergeExternalProfile()` 顶层键整体替换（非 deepMerge），同步执行；`isEmptyProfile` 白名单含 `parentingStyle`
- **小程序入口**：冷启动引导第 3 步（可跳过）、聊天页全宽横幅卡（未测/已测双态）、结果页 CTA 导流开聊（`pending_style_chat` intent，尊重 aiChatEnabled）；分包 `subpackages/assessment`
- **管理后台**：用户管理列表"育儿风格"列 + 详情"育儿风格"卡片（四型得分仅管理端可见）；评估总览页（独立菜单，全量测评结果 + 风格分布统计 + 按风格/来源筛选）；一键清空已纳入测评记录

#### 场景训练与风格日记（2026-07-29 上线；风格日记前端展示 2026-08-18 确认下线）

> ⚠️ **2026-08-18 状态更新**：`toolbox.vue` 已于 2026-08-17 重构为「风格实验室」（风格穿越/风格预言/双人剧场 + 策略抽屉），**「风格日记」AI 叙事的前端展示被有意移除**（产品决策，用户已确认）。后端 `diaryText` 生成/持久化/管理端页面全部保留，`getWeeklySummary()` 仍返回 `diaryText`，但小程序端不再渲染。首页「本周训练回顾」抽屉仅使用其统计字段（totalScenes/categoryBreakdown/totalCollections/triedStrategies）。

详细产品文档见 `docs/parent-type/scenario-style-diary.md`（题库、API 契约、数据表、文件索引）。

场景训练是父母型格小程序的核心互动功能：用户在生活场景中做选择 → AI 反馈育儿风格 → 收藏策略。当前工具箱页面（`toolbox.vue`）已重构为「风格实验室」，策略收藏展示在策略抽屉中。

**场景训练核心流程**：

| 步骤 | API | 说明 |
|------|-----|------|
| 获取今日场景 | `GET /v1/scenarios/today?childAge=X&exclude=id1,id2` | 按年龄桶（3-6/7-9岁）随机返回未做过的场景，含标题、描述、3 个选项（A/B/C） |
| 提交选择 | `POST /v1/scenarios/{id}/choice` | 调用 AI 生成反馈，落库 `fm_scenario_records`（含 `feedback_summary` + `feedback_detail` JSON） |
| AI 反馈结构 | — | 第一行为一句话总结（summary），后续为 JSON 对象（analysis / alternative / styleInsight / weeklyChallenge） |
| 收藏策略 | `POST /v1/scenarios/collect` | 将 AI 反馈保存到 `fm_strategy_collections`，策略按类别归类 |
| 策略列表 | `GET /v1/scenarios/collections` | 按类别筛选、展开查看详情（5 个 detail block）、标记已尝试 |

**再看一次（多理论视角，2026-08-17 上线）**：

| 能力 | API | 说明 |
|------|-----|------|
| 换视角 | `POST /v1/scenarios/{id}/perspective` | 参数 `{perspective: developmental\|communicative}`，复用 record 的 selectedOption 用不同理论视角重读（即时生成不落库） |
| 换选择 | `POST /v1/scenarios/{id}/what-if` | 复用现有风格穿越，返回 alternativeOutcome/keyInsight/styleComparison |

- **两个视角（MVP）**：发展视角（皮亚杰认知发展理论）、沟通视角（PET/NVC）。位于首页 `index.vue` 反馈卡底部「再看一次」面板（换视角/换选择双 tab）
- **与 toolbox「风格穿越」关系**：双入口并存——toolbox 承担历史场景回顾，首页面板承担即时场景多角度
- **方案文档**：`docs/parent-type/multi-perspective.md`（唯一事实来源）

**风格日记（Style Diary）**：

- **API**：`GET /v1/scenarios/weekly-summary` → 返回本周一至今日的场景记录汇总
- **数据结构**：`{ weekStart, weekEnd, totalScenes, categoryBreakdown, totalCollections, triedStrategies, latestFeedback: { scenarioTitle, summary, completedAt }, diaryText }`
- **双路径渲染**（~~`toolbox.vue`~~，已下线 2026-08-18，历史实现仅供参考）：

| 路径 | 条件 | 展示内容 |
|------|------|----------|
| AI 叙事日记（优先） | `diaryData.diaryText` 不为空 | 关键词标签 + AI 叙事正文 + 最近一次训练反馈摘要 |
| 统计卡片回退 | `diaryData.diaryText` 为空 | 三列核心数据（训练场景/收藏策略/已尝试）+ 类别分布 + 最近反馈摘要 |
| 空态 | `totalScenes === 0` | 引导文案 + pencil-doodle 插画 |

- **AI 叙事生成**：`ScenarioService.generateDiaryEntry()` → Redis 优先读取（Key: `style_diary:{userId}:{weekStart}`，TTL 至本周日 23:59:59），未命中则调 AI 生成
- **AI 叙事 Prompt**：`DIARY_SYSTEM_PROMPT`（常量），以温暖书信格式输出本周育儿风格叙事，第一行包含 `#tag1 #tag2` 关键词
- **反馈摘要**：取自 `fm_scenario_records.feedback_summary`（AI 反馈第一行），在两种渲染路径下均展示
- **缓存键**：`CacheConstants.STYLE_DIARY_KEY = "style_diary:"`

**关键数据表**：

| 表名 | 关键字段 | 说明 |
|------|----------|------|
| `fm_scenario_records` | user_id, scenario_id, scenario_title, scenario_category, selected_option, feedback_summary, feedback_detail, age_bucket | 每次场景训练一行 |
| `fm_strategy_collections` | user_id, scenario_record_id, strategy_title, strategy_content, category, tried | 收藏策略，tried=1 表示已尝试 |

**关键文件**：

| 文件 | 说明 |
|------|------|
| `server/.../service/ScenarioService.java` | submitChoice / getFeedback / collectStrategy / getCollections / getWeeklySummary / generateDiaryEntry / callAiForDiary / parseAiFeedback / triggerAsyncDiaryGeneration / getScenarioRecordsForAdmin / getCollectionsForAdmin / getAdminStats |
| `server/.../controller/ScenarioController.java` | `/v1/scenarios/*` 全部 9 个端点（基础 7 + what-if + perspective）+ `/admin/records` `/admin/collections` `/admin/overview` 管理端端点（「今晚行动」将再 +3，见 action-loop-prd.md） |
| `server/.../constant/CacheConstants.java` | `STYLE_DIARY_KEY = "style_diary:"` / `STYLE_DIARY_PENDING_KEY = "style_diary:pending:"` |
| `server/.../domain/FmStyleDiary.java` | 风格日记实体类（持久化到 `fm_style_diary` 表） |
| `server/.../mapper/FmStyleDiaryMapper.java` | upsert / findByUserAndWeek / findByUser |
| `server/sql/V18__style_diary.sql` | `fm_style_diary` 表迁移 |
| `parent-type/src/pages/toolbox/toolbox.vue` | 工具箱页面（已重构为「风格实验室」：风格穿越/预言/双人剧场 + 策略抽屉；风格日记 Tab 已移除） |
| `parent-type/src/api/scenario.js` | API 函数封装：getTodaysScene / submitChoice / getFeedback / collectStrategy / getCollections / getWeeklySummary / getWhatIf / getPerspective |
| `admin/src/views/parent-type/ScenarioRecords.vue` | 管理端：场景训练记录列表（支持按类别筛选） |
| `admin/src/views/parent-type/StrategyCollections.vue` | 管理端：策略收藏列表 |
| `admin/src/views/parent-type/StyleDiary.vue` | 管理端：风格日记全局统计 + 分布 |

**风格日记异步生成与持久化**（2026-07-29；后端保留，前端消费已下线）：
- **异步模式**：`getWeeklySummary()` 立即返回 stats + `diaryStatus`（`ready`/`generating`/`empty`），不阻塞 HTTP 响应
- **Redis 防重**：`STYLE_DIARY_PENDING_KEY`（TTL 60s）标记正在生成中，防止缓存击穿导致重复 AI 调用
- **MySQL 持久化**：`@Async triggerAsyncDiaryGeneration()` 生成完成后 → Redis 缓存 + `fm_style_diary` upsert（`ON DUPLICATE KEY UPDATE`）
- **查询回退**：`checkDiaryCache()` 优先 Redis → 未命中查 MySQL → 都未命中才触发异步生成
- **前端轮询**：~~`diaryStatus === "generating"` 进度卡片 + 3s 轮询~~（已下线 2026-08-18）
- **管理端**：3 个新页面（场景训练记录 / 策略收藏 / 风格日记）在父母型格菜单下；`StyleDiary.vue` 仍消费 `diaryText`

**前后端交互要点**：
- ~~`getWeeklySummary()` 在 Tab 切换到"风格日记"时触发~~（风格日记 Tab 已下线，2026-08-18；`getWeeklySummary()` 现由首页抽屉"本周训练回顾"消费，前端仅用统计字段）
- `latestFeedback.summary` 可能为空（AI 生成失败或摘要提取失败），前端用 `v-if` 保护
- 类别标签中文映射：emotion=情绪冲突 / rule=规则执行 / study=学习习惯 / habit=生活习惯 / social=社交冲突 / independence=自主独立
- 底部 crosslink 可跳转家晤小程序聊天页（`wx55340aa5e9d3729c` → `/pages/chat/chat`）
- **首页抽屉"本周训练回顾"**（`index.vue` 的 `drawerCategories`/`drawerStats`）：数据源为 `getWeeklySummary()` 返回的 `categoryBreakdown`（本周实际训练类别分布）/`totalScenes`/`totalCollections`/`triedStrategies`。2026-08-14 修复——原实现误用成长雷达 `radarDimensions` 维度（仅 emotion/rule 有对应维度，其余四类恒 false，且是"近 4 周"而非"本周"），导致只做一次 study 类训练时 6 个类别全部无高亮

#### 成长雷达（2026-07-30 产品方案确认；P0/P1 主体已上线，Canvas 多边形图 P2 未启动）

7 维成长雷达将分散在各模块的数据聚合为一个多维成长全景，填补当前产品"成长可视化"的空白。采用纯 CSS **太阳光芒图**（7 条彩色蜡笔柱从中心辐射）而非 Canvas 多边形雷达图——兼容性好、契合涂鸦风格。

**7 个维度**（全部 0-10，训练相关维度使用近 4 周滚动平均）：

| 维度 | 配色 | 数据来源 | 关键计算 |
|------|------|---------|---------|
| 风格觉察 | peach | assessments/latest → scores | 基线 5 + 主导-第二差异化加分 |
| 场景实践 | mint | fm_scenario_records 近 4 周 | min(周均次数, 7)/7×10 |
| 情绪智慧 | lavender | category=emotion 近 4 周 | min(周均情绪类, 5)/5×10 |
| 边界建立 | sky | category=rule 近 4 周 | min(周均规则类, 5)/5×10 |
| 策略沉淀 | butter | fm_strategy_collections 累计 | min(累计收藏, 50)/50×10 |
| 行动转化 | rose | 默认 `tried`/totalCollections；`checkin_first`＝fm_micro_actions 近 28 天 done÷(done+not_done+missed)×10，分母 0 回退 tried | 配置 `familymeeting.radar.actionConversion`（切换条件见 PRD §7.4，免发版可回滚） |
| 伴侣共鸣 | kraft | match/my-status | none=0/…/看过报告=10 |

**API**: `GET /api/v1/profile/radar`（聚合端点，已上线，返回 `dimensions` 7 维对象）— 小程序端经 `parent-type/src/api/profile.js` 的 `getRadarData()` 由 `mine.vue` 消费渲染光芒图。

**首页布局（已实施，2026-09-18 读码确认）**: 已测评态首页顶部为紧凑光芒图（`RadarChart` `:mini` 态，点击 `@expand` 展开为 compact 态）+ 下方保留场景训练卡。维度点击跳转（DIM_ROUTES）：风格觉察→结果页 / 策略沉淀、行动转化→实验室 / 伴侣共鸣→我的页 / 训练三类维度不跳转。「本周训练回顾」半屏抽屉已独立为 `components/drawer-sheet/` 组件（含"再来一题"footer）。

**关键文件**（状态对账 2026-09-18）:
| 文件 | 说明 | 状态 |
|------|------|------|
| `parent-type/src/pages/index/index.vue` | 首页顶部紧凑雷达卡片（mini→expand 两态）+ 保留场景训练 | ✅ 已实装 |
| `parent-type/src/pages/mine/mine.vue` | "我的"页光芒图 + 内嵌"近7天行动"只读行 | ✅ 已实装 |
| `parent-type/src/components/radar-chart/radar-chart.vue` | 太阳光芒图组件（mini/compact 模式 + dimensionClick） | ✅ 已实装 |
| `parent-type/src/components/drawer-sheet/` | 半屏抽屉独立组件（本周训练回顾） | ✅ 已实装 |
| `server/.../controller/ProfileController.java` | `/radar` 聚合端点 + `/admin/radar/{userId}` 调试端点 | ✅ 已上线 |
| `server/.../service/ProfileService.java` | `getRadarData()` 聚合查询逻辑 | ✅ 已上线 |
| `docs/parent-type/scenario-style-diary.md` | 第 10 章「成长雷达」完整产品方案 | ✅ 文档（10 章状态已对账） |

**设计决策**: 见 `docs/memo.md` 2026-07-30 条目。

## 项目当前状态

项目处于 **V2 功能完整，早期运营与迭代阶段**。四个迁移阶段基本完成（阶段一~四），核心功能已上线：AI 对话引擎（流式+记忆系统）、一刻观察记录（含照片）、成长周报、冷启动引导、反馈闭环。管理后台（Vue3 + TDesign Vue）已完成仪表盘、对话监控、用户管理、AI 配置、周报管理等功能。管理后台菜单已按产品分组（家晤/父母型格），新增评估总览页。

**新产品线**：父母型格小程序（`parent-type/`）——基于 Baurnrind 四型理论的育儿风格探索独立产品，参赛 2026 微信小程序开发大赛。与家晤共用后端，通过 `app_source` 字段区分用户来源，UnionID 跨小程序打通。**产品线唯一事实总纲（逐模块细节/入口/边界态/坑）见 `docs/parent-type/product-overview.md`**；策略史见 `docs/competition/competition-strategy-discussion.md`。

**父母型格 UI 设计系统**（2026-07-24）：「彩铅手绘涂鸦风」— 完全自定义风格，不使用第三方 UI 库。
- **设计理念**：模拟蜡笔/彩色铅笔的涂鸦质感——不对称圆角、卡片微旋转、虚线边框、剪纸偏移阴影
- **配色**：多色彩铅色谱 — 珊瑚粉 `#E8815A` / 薄荷绿 `#7EB8A0` / 薰衣草紫 `#9B8EC7` / 鹅蛋黄 `#F0D875` / 天蓝 `#7EA8C7` / 玫瑰粉 `#D98B9E`
- **图标**：`app-icon.vue` — 18 个手绘 SVG（不规则路径 + `stroke-linecap="round"`），其中 6 个为新增涂鸦装饰图标（sparkle / heart-doodle / squiggle-divider / pencil-doodle / star-outline / chat-bubble-doodle）
- **设计 Token**：`styles/handdrawn-tokens.scss` — CSS 自定义属性 + SCSS 变量（含向后兼容别名 `$accent` `$bg` `$surface` 等），通过 `vite.config.ts` additionalData 注入全局
- **全局样式**：`styles/global.scss` — 纸张纹理背景（CSS 点阵）、手绘卡片/按钮/pill 基础类、涂鸦动画（crayonShimmer / dotBounce / wiggle）
- **页面**：8 页面（index / mine / toolbox / assessment / result / invite-landing / match-report / predict-partner 侧写伴侣）+ 3 组件（app-icon / empty-state / radar-chart），全部采用不对称圆角 + 微旋转 + 彩铅配色

**UnionID 用户合并**：家晤老用户 unionid 可能为空，父母型格上线前需先完成开放平台绑定 + 1-2 周静默补全期，避免同一真人产生两条记录。详见 `docs/competition/competition-strategy-discussion.md` 第九节。

**种子用户招募**：家晤首页增加种子用户招募入口，种子用户享无限制对话等特权。详见 `docs/competition/competition-strategy-discussion.md` 第十节。

**双人伴侣匹配系统**（2026-07-22 重构）：父母型格的核心社交功能。A 生成邀请码 → B 输入码完成测评 → 后端自动匹配 + AI 生成兼容性报告。匹配状态由服务端 `GET /v1/match/my-status` API 驱动（非本地缓存），清除缓存后关系不丢失。支持独立用户后期绑定（`POST /v1/match/bind/{code}`），已测评用户可跳过重做直接匹配。`generateInviteCode` 复用已有 pending 记录，避免垃圾数据。`fm_match_records` 表记录完整匹配链（邀请码/双方风格/AI 报告/状态）。未测评用户 `getUserStyle()` 返回 `"unknown"`，`styleLabel()` 统一映射为「未测评」（2026-08-20 修复管理端匹配数据显示 unknown，所有用户可见 label 调用点均走 `styleLabel()`）。

**双人剧场**（风格实验室实验三，2026-08-18 升级为真实 AI + 缓存）：前端 `toolbox.vue` 内置 6 类别场景库（study/emotion/rule/habit/social/independence），「换一个场景」随机切换。后端 `MatchService.getDuetScenario()` 输入双方真实风格 + 场景 + **用户真实选择**，AI 生成 `partnerLikelyChoice`/`differenceAnalysis`/`collaborationStrategy`——差异分析真实对比「我的选择 vs 伴侣预测」，prompt 禁止输出风格标签与选项编号、`partnerLikelyChoice` 为完整自然句（后端不拼前缀）。缓存 key `duet:scene:{styleA}:{styleB}:{scenarioId}:{userChoice}`（`CacheConstants.DUET_SCENE_KEY`），TTL 30 天；AI 失败回退场景模板，Redis 不可用自动跳过缓存。分享按钮均为真实微信转发（`open-type="share"` + `onShareAppMessage`）；结果页（`subpackages/assessment/result.vue`）支持微信好友 + 朋友圈 + **小红书海报**（`onShareTimeline` + canvas 海报 3:4 居中布局，含历史人物头像 `drawImage`；分享面板「保存海报到相册」单入口 + **海报预览**「生成→预览→确认保存」+ 提示可分享朋友圈/小红书 + 底部**小程序码**（`GET /v1/assessments/poster-qrcode`，scene=poster 扫码进入 tabBar 首页——2026-08-20 调整：原指向测评分包页导致无 tabbar，现改 `page=pages/index/index` + 缓存 key 升级 `poster:v2` + **scene 参数化归因**：支持 `?scene=bd_001`/`pub_001` 每号一码，落地页 `pages/index/index` onLoad/onShow 捕获 scene/ref 落 `fm_users.source_channel`，登录接口携带归因（新用户写入/老用户 COALESCE 补写），result.vue 生成海报透传当前来源实现分享裂变溯源；2026-08-19 为小红书推广适配），有伴侣（matched）时隐藏「邀请伴侣测一测」；匹配报告已移除仅写本地缓存 `match_report` 的「保存报告」按钮。

#### 赛前修复批（2026-10-16，提交截止前一日）

7 处（2 P0 + 5 P1），均为读码复核后修复，非子代理报告直接采信：

| # | 级别 | 文件 | 问题 | 修复 |
|---|------|------|------|------|
| 1 | P0 越权 | `MatchService.getMatchReport` + `MatchController` | **IDOR**：报告含邀请码、双方昵称头像与风格，`matchId` 为自增 Long，任意登录用户遍历 id 即可读他人隐私 | 方法加 `viewerUserId` 参，校验调用方为 `userAId`/`userBId`；越权与「记录不存在」同样返回 `null`，不暴露记录是否存在。全仓唯一调用方已同步 |
| 2 | P0 功能 | `ScenarioService.getRecentByUser` + `toolbox.vue` | `/v1/scenarios/history` 只返回 `selectedOption` 下标不含选项文字，「风格穿越」只能硬编码占位文案且下标错位（选到最后一项时 what-if 指向用户原本的选择） | 后端附场景真实 `options`；前端用真实选项生成「另外两个选择」并**保留原始下标**，标签取 `opt.label`/`opt.text`；删掉 `generateLocalWhatIf()` 两段硬编码假 AI 叙事，失败改为显式失败卡；`getOptionDesc` 优先用真实选项文字，取不到才回退通用标签 |
| 3 | P1 | `toolbox.vue` | 风格预言家按钮 `loadOracleWithAge(oracleChild.age, ...)` 无 optional chaining，`oracleChild = ref(null)` 时空点抛 `TypeError`；`.disabled` 只有 `opacity` 没有 `pointer-events: none`，禁用态仍可点 | 改 `oracleChild?.age` 等；补 `pointer-events: none` |
| 4 | P1 | `index.vue` | 场景加载失败时 catch 分支设 `hasAssessment=true` + `useMockScene()`，**伪造已测评态**，且 mock 分支会照常计入「训练完成」北极星埋点（往必补数据灌假样本） | 改为 `loadFailed` 失败卡 + 重新加载；mock 分支加 `trainingSaved = false` |
| 5 | P1 | `result.vue` | `loadResult()` catch 只 toast，`result` 保持 null → `v-else` 永久渲染「加载中…」（该页在 `pages.json` 未设 `navigationStyle: custom`，有原生返回按钮，故降为 P1 而非 P0） | 加 `loadError` + 重试分支 |
| 6 | P1 | `mine.vue` | 2 处 `<AppIcon color="$muted">` 把 SCSS 变量当字面量传进模板，SVG `stroke="$muted"` 非法 → 图标不可见 | 改 `color="#8B7D6E"`（= `$crayon-pencil`） |
| 7 | — | `manifest.json` | 版本号 | `1.0.6` → `1.0.7`（`versionCode` 106 → 107） |

**部署顺序依赖**：前端依赖后端新返回的 `options` 字段，**JAR 必须先于小程序部署**；前端已加空态降级（「这条记录暂时取不到当时的选项」）兜底。

**验证**：JDK 17 编译 EXIT=0；`javap` 确认 JAR 含 `getMatchReport(Long, Long)` 与 `lambda$getRecentByUser$5`；`dist` 确认 `generateLocalWhatIf` 零命中、`#8B7D6E` 出现 2 次。

**参赛文件同步（同日）**：修正 `competition-intro.md` 3 处事实错误（雷达图位置「风格实验室」→「我的」页；「5 种风格色板 Coral/Indigo/Amber/Teal/Violet」→ 实际彩铅五色，且**只应用于结果页主卡 + 我的页风格画像卡**，反馈卡描边是四色轮转不绑风格）；`competition-qa.md` 修正「19 次 Flyway 迁移」→ 24 次版本化迁移 V2–V25，且项目**未用 Flyway**（`server/sql/` 手工按序执行）；QA 手册与演示脚本补「今晚行动」次日回访闭环与双人剧场，`demo-video-script.md` 升至 v1.1；`competition-strategy-discussion.md` 修正失效路径 `docs/competition-intro-parent-type.md`。PDF/HTML 由 `docs/competition/md-to-pdf.py` 重新生成（Python 3.12 + markdown 3.10 + Edge headless，12 页，小程序码已内嵌）。

**待完成**：
- ~~P2-1 语音输入~~（2026-08-18 冗余清理移除 VoiceController/Service——返回模拟文本，无真实 STT 集成；如未来需 STT 需重新实现）
- P2-2 微信服务通知推送（依赖订阅消息模板申请）
- **微信小程序审核**：已解决（企业主体切换完成），可重新提交

**下一步重点**（2026-10-16 更新，提交截止 10-17）：赛前修复批已完成并构建（JAR 11:51 / 小程序 dist 已重建为 v1.0.7），**待人工执行**：① 上传 `server/admin/target/family-meeting-admin.jar` 至宝塔并重启（必须先于小程序发布）；② 微信开发者工具上传 v1.0.7；③ 核实 MP 后台 **downloadFile 合法域名**是否含 `fm.demo-dev.cn`（影响结果页人物卡图、我的页画像卡图、海报 `getImageInfo`/`downloadFile`——失败静默返回空串，表现为「海报生成成功但没有小程序码」）。**遗留红线：三个必补数据样本近乎为零（生产仅 5 父母型格用户、result_share 0 条），需立即开闸拉量**；待办：演示视频拍摄、§9 验收清单核对。风格定位查询三选一冻结至赛后（`docs/parent-type/hook-tools.md`）。

> 2026-10-08 赛前修复批：北极星埋点 `assessment_complete`/`match_invite` 改服务端落库（新组件 `ServerEventRecorder`，前端上报移除防双计）、新增 `scenario_training_complete` 埋点、修复 4 处假成功/假数据（markTried/match-report/invite-landing/index 训练未保存标注，PRD §15）。「今晚行动」闭环已上线生产（V24/V25 已应用、JAR 已部署）。~~解决审核问题~~（企业主体切换已完成）。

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
