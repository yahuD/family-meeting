
  - 1.小程序聚焦于家庭亲子关系的成长，提供一个简单的界面，所有小程序上实现的功能都要聚焦围绕这个目标展开。
  - 2.小程序依赖服务端，服务端负责提供AI能力，AI能力的核心是通过专业的教育专家身份，为用户提供专业的教育建议和日常沟通指导。

2026-07-16 — 管理端周报查看功能

## 管理端周报管理（2026-07-16）

管理后台新增周报管理页面，管理员可查看所有用户生成的成长周报。

- **后端**：`WeeklyReportController` 新增 `/admin/list`（分页+用户/状态筛选）和 `/admin/{id}`（详情）
- **Mapper**：`FmWeeklyReportMapper` 新增 `findAllWithUser`、`countAll`、`findByIdWithUser` 三个查询方法，LEFT JOIN fm_users 获取用户昵称
- **前端页面**：新增 `views/reports/WeeklyReportManagement.vue` — 表格式列表 + Drawer 详情
- **Markdown 渲染**：新增 `utils/markdown.js` — `mdToHtml()` 函数将周报的 Markdown 字段渲染为 HTML，与小程序的 `mdToHtml()` 渲染结果完全一致
- **数据一致性**：管理端读取同一张 `fm_weekly_reports` 表，6 个结构化字段（keywords/concernsSummary/observationsSummary/aiInsight/weeklyTip/fullContent）原样返回，`aiInsight`/`weeklyTip`/`fullContent` 三个 Markdown 字段经 mdToHtml 渲染后与小程序用户所见完全一致

**新增文件**：
- `admin/src/views/reports/WeeklyReportManagement.vue`
- `admin/src/api/weekly-report.js`
- `admin/src/utils/markdown.js`

**修改文件**：
- `server/.../controller/WeeklyReportController.java` — 新增 2 个 admin 端点
- `admin/src/router/index.js` — 新增 /reports 路由
- `admin/src/App.vue` — 新增侧边栏"周报管理"菜单项 + 路由监听

---

2026-07-16 — 聊天等待体验优化 & baseLimit=0 修复

## baseLimit=0 显示修复
- 问题：服务端 baseLimit=0（无限制）时，ShareController 返回 remaining=0，小程序误显示"剩余0次"
- 修复：
  1. ShareController.shareStatus()：dailyLimit<=0 时返回 remaining=-1 哨兵值
  2. chat.vue：显示条件增加 && quotaRemaining >= 0，过滤 -1

## 聊天等待体验 P0/P1 优化（详见 docs/chat-ux-optimization.md）

### P0-1: 前端本地骨架屏
- chat.js sendMessage()：AI 占位消息预设 preInsightSections 默认 5 个板块
- 发送后 <100ms 立即渲染骨架卡片，不等服务端 pre_insights 事件
- onPreInsights 回调：服务端返回非空 sections 时替换默认骨架

### P0-2: msgSecCheck 异步化
- WechatService：新增 @Async msgSecCheckAsync() 方法，乐观通过策略
- ChatController.chatStream() + chatSend()：同步调用改为异步，不再阻塞主流程
- 审核不通过时记录日志，后续可扩展为标记消息

### P1-1: 进度步骤条
- insight-block.vue：新增 4 步进度指示器
- 步骤：理解你的问题 → 查阅育儿知识库 → 结合孩子情况分析 → 生成个性化建议
- 前端定时器模拟步骤推进（1.5s / 3.5s / 6s），isThinking=false 时全部标记完成

### P1-2: 场景卡片秒开缓存
- 新增 ScenarioCacheService：按 scenarioId + ageBucket 缓存 AI 回复到 Redis
- 年龄桶：0=通用, 1=0-2岁, 2=3-5岁, 3=6-8岁, 4=9-12岁, 5=13+岁
- ChatStreamRequest 新增 scenarioId 字段
- chat.js：新增 currentScenarioId 状态，startNewChat() 接受 scenarioId 参数
- 缓存键格式：scenario:cache:{scenarioId}:{ageBucket}，TTL 7 天

### P1-2 修复（同日）：缓存完整性问题
- **Bug 1 — scenarioId 未传递**：chat.js API 层 sendMessageStream / sendMessage 请求体漏掉了 scenarioId 和 childAge，后端始终收到 null。修复：显式传递两个字段。
- **Bug 2 — 缓存命中时消息未持久化**：ChatController 缓存命中后直接裸写 SSE 返回，跳过了对话/消息的 DB 保存。修复：新增 AiChatService.replayCachedResponse() 完整执行持久化+SSE；chatFromCache() 覆盖非流式降级路径；buildCachedRawResponse() 重构原始 AI 回复格式使历史记录可解析。
- **Bug 3 — cleanContent 为空**：流式状态机 PASSTHROUGH 阶段只 writeJsonLine 未追加到 ctx.cleanContent；extractInsights() 三种策略都只取 insights 块之前的文本，丢弃块之后的正文。修复：状态机 state 2 追加 ctx.cleanContent += text；extractInsights 各策略改为 前置文本 + 后置文本 拼接。
- **Bug 4 — 同一用户重复命中缓存**：缓存条件只看 scenarioId + conversationId，回访用户再次点同一卡片也会命中缓存，无法获取个性化回复。修复：三重条件 — scenarioId 匹配 + conversationId 为空 + hasConversationHistory(userId)==false（纯新用户才走缓存）。新增 FmConversationMapper.countByUserId() + AiChatService.hasConversationHistory()。
- **验证**：修复后需清除 Redis 旧缓存（`KEYS scenario:cache:* | xargs DEL`），第一次实时 AI 写入正确缓存后第二次可验证。

### 文档
- 新增 docs/chat-ux-optimization.md（完整产品方案，含 P2-P3 远期规划）

---

2026-07-15 — 审核资质解决 & 每日限额/分享奖励 Bug 修复

## Bug 修复：每日限额 & 分享奖励

### Bug 1: 限额错误消息显示错误数字（ChatController）
- 问题：isDailyLimitExceeded 返回 true 时，错误消息中显示的限额来自 getDailyLimit()（基础限额），
  而非 effectiveLimit（基础+分享奖励）。用户分享后获得 5 次额外次数（共 7 次），
  用满 7 次被拒时却看到"超出 2 次"，造成困惑。
- 修复：
  1. AiChatService 新增 getEffectiveDailyLimit(userId) 方法，计算含分享奖励的有效限额
  2. ChatController.chatStream() 和 chatSend() 两处改用 getEffectiveDailyLimit()
  3. 错误消息优化为"今日对话次数已用完（7次），分享可获额外次数，或明日再来"

### Bug 2: 流式接口 429 返回触发降级重试导致重复 toast
- 问题：chatStream 超限时返回 HTTP 429 + JSON，uni.request 将非 2xx 视为请求失败
  → fail 回调 → onError → sendMessageFallback → sendMessage 同样超限 → 两次 toast
- 修复：
  1. chatStream 限额检查移到 2KB padding 之后，通过 chunk error 事件返回而非 HTTP 429
  2. chat.js sendMessageStream 在 error 事件中附带 err.code
  3. chat.js store onError 对 code===429 直接标记 isError 不触发降级

### 改进：聊天页显示剩余对话次数
- 聊天输入栏左侧新增"剩余N次"提示（剩余 ≤3 次时显示）
- 页面 onMounted / onShow / 消息发送后 / isLoading 变化后 自动刷新配额

---

2026-07-15 — 审核资质解决 & 月报/推送产品规划

## 微信小程序审核 — 资质问题已解决
- ✅ 账号主体已从个人切换为企业主体
- 企业主体支持"社交-笔记"类目，原审核驳回障碍已清除
- 可重新提交审核

## 产品规划：成长月报 & 用户召回推送（PM Alex, 2026-07-15）

### 背景
V2 核心功能已上线，但缺少两个关键能力：
1. 长周期回顾：周报只覆盖 7 天，用户缺少月度视角的成长趋势
2. 用户触达：无任何推送/通知机制，用户流失后零召回路径

### 月报核心设计
- 月报不是"4 份周报汇总"——独立 AI 生成，提供周报无法覆盖的长周期洞察
- 独有内容：关键词趋势演变（新增/持续/消退）、AI 对话主题分布、闪光时刻叙事链、月度金句
- 数据来源：同周报（fm_messages + fm_child_observations + ai_user_profile），时间窗口扩大到自然月
- 生成：每月 1 日 09:00 定时任务，独立 DeepSeek prompt
- 存储：新增 fm_monthly_reports 表（V12 迁移）
- MVP 范围：后端 + API + 定时任务 + 小程序月报详情页（2-3 人周）
- 前置验证：如果周报查看率 < 15%，月报优先级降为 P2

### 推送体系设计
三层构建：
- MV-0 (P0)：用户活跃追踪 — fm_users 加 last_active_at 等字段 + AOP 切面零侵入（1-2 人天）
- MVP (P1)：周报生成提醒 — 微信订阅消息，周日推送已订阅用户（1-2 人周）
- V1 (P2)：沉默用户分层召回 — 14-30 天温和召回，含保护机制（1-2 人周）

沉默分层策略：
| 分层 | 天数 | 策略 |
|------|------|------|
| 活跃 | ≤7 天 | 仅服务通知 |
| 轻度沉默 | 7-14 天 | 不推送（自然回访窗口） |
| 中度沉默 | 14-30 天 | 温和召回（个性化价值提示，30 天最多 1 次） |
| 重度沉默 | 30-60 天 | 最后一次尝试 |
| 流失 | 60+ 天 | 停止推送 |

### 立即启动的 P0 事项
1. 微信订阅消息模板申请（审核 1-7 工作日不可控），申请 3 个模板
2. 用户活跃追踪（1-2 人天，阻塞所有推送工作）

### 详细 PRD
见 [PRD-P2-P3.md](PRD-P2-P3.md)

---

2026-07-06 — 微信小程序审核驳回 & 项目文档更新

## 微信小程序审核驳回（已于 2026-07-15 解决）
- 驳回理由：小程序涉及用户自行生成内容（文字、图片、音频）的记录、分享，属"社交-笔记"范畴，个人主体小程序未开放此类目
- 触发功能分析：
  - 「一刻」观察记录（文字 + 照片上传）
  - 周报分享功能
  - AI 对话中的用户输入内容记录
- ~~可能解决方案~~ → ✅ 已解决：切换为企业主体

## 项目文档更新
- project.md：修正产品阶段（阶段一→V2功能完整）、管理后台状态（延后→已完成）、迁移计划状态
- CLAUDE.md：修正项目当前状态描述
- memo.md（本文件）：补充审核驳回记录

## 产品经理评估（PM Alex, 2026-07-06）
- 项目当前阶段：V2 功能完整，进入早期运营与迭代
- 三件优先事项：① 接入埋点 + 限额策略优化 ② 启动微信订阅消息模板申请 + 验证周报效果 ③ 5 次轻量用户访谈
- 关键风险：「一刻」价值主张模糊、AI画像质量无人验证、无降级策略、无监控告警

---

2026-06-26
1.✅ AI输出的内容好像是md格式的，怎么在聊天界面里面显示出来md格式的内容 — 已实现：markdown-parser.js (P0-3, 2026-07-02)
2.管理后台，系统设置，AI引擎设置，温度有什么用，最大token确认下有没有起作用，为什么我设置了别的数值，刷新后又是2000了
3.怎么设置合适的token和温度
4.✅ 对话监控，增加一列，显示使用的是什么模式，是通用还是针对指定的孩子（已实现：fm_conversations.child_name + ChatMonitor.vue 对话模式列）
5.✅ 管理后台，仪表盘，需要更新各项数据

2026-06-26 晚间
✅ AI 记忆系统一期上线：
  - 短期记忆：每次 API 调用携带最近 N 条历史消息（默认20，可配置0-50）
  - 用户画像：每次对话后异步提取用户关键信息，JSON 增量深合并，注入 system prompt
  - 对话模式感知：fm_conversations.child_name 标记，切换孩子自动隔离上下文
  - 小程序：新增"AI 了解的我"页面（subpackages/profile/ai-profile）
  - 管理后台：Settings 可配置上下文消息数，ChatMonitor 显示对话模式 + 用户画像
  待后续迭代：
  - 中长期记忆（对话摘要 + 向量 RAG）
  - 画像准确性优化（用户反馈纠偏机制）

2026-07-01
📋 客户端版本检测方案（规划中，待后续实现）
  - 需求：服务端需要知道当前用户使用的小程序版本（2.3.0 / 2.4.0），以便按版本控制功能开关、灰度发布、API 兼容
  - 原理：微信平台自动在每个 wx.request 的 HTTP Referer 头中注入版本号
    格式：https://servicewechat.com/{appid}/{version}/page-frame.html
    例如：https://servicewechat.com/wx55340aa5e9d3729c/2.3.0/page-frame.html
  - 实现：纯服务端改动，无需修改小程序代码
    1. 新增 ClientVersionInterceptor 或扩展现有 RefererFilter，从 Referer 中正则提取版本号
    2. 存入 request attribute（request.setAttribute("clientVersion", "2.3.0")）
    3. Controller / Service 通过 @RequestAttribute 或 request.getAttribute 获取
    4. 可进一步写入 sys_config 或缓存，配合管理后台做版本化功能开关
  - 注意：开发版 Referer 含 "devtools"、体验版含 "trial"，不含版本号，需兜底处理
  - 参考：server/common/.../filter/RefererFilter.java 已有 Referer 读取逻辑，可复用思路

✅ 「一刻」重大改版：家长挑战 → 家长观察记录
  - 核心方向：从"每周挑战打卡"转变为"每日观察记录"（一句话记录孩子日常瞬间）
  - 数据库：新增 fm_child_observations 表（user_id + child_profile_id + content + mood + observed_at）
  - 后端：ObservationController + ObservationService + Mapper（完整 CRUD API，/v1/observations）
  - 小程序：重写 moment.vue（观察输入框 + 心情选择 + 孩子关联 + 历史时间线）
  - AI 联动：buildSystemPrompt 自动注入近7天观察记录，AI 回复关联家长真实记录的场景
  - 设计决策：观察通过 child_profile_id（FK → fm_child_profiles.id）关联孩子，避免跨家庭同名问题
  - 原挑战系统保留不动，后续评估是否 soft-deprecate
  - ✅ 照片功能：观察记录支持可选照片上传
    - 数据库：V8__observation_image.sql — fm_child_observations 加 image_url + thumb_url 字段
    - 后端：ObservationService.uploadImage() + POST /v1/observations/upload-image
    - 缩略图：Thumbnailator 200×200 等比缩放
    - 存储路径：{profile}/observations/{userId}/{yyyyMMdd}/{uuid}.jpg（通过 /profile/ 映射访问）
    - 小程序：moment.vue — 输入区照片选择按钮 + 预览 + 删除，记录列表缩略图展示 + 点击预览原图

---

2026-07-02 — 产品复盘 & 新功能规划

## 现有功能复盘（PM Alex）

### 产品阶段
"能用但还没形成习惯" — 核心 AI 对话技术基础扎实，产品化包装不足。

### 六大关键问题
1. 每日对话限制（2次）是当前最紧瓶颈 — 多轮深入对话不可能
2. 「一刻」价值主张不清晰 — "记录"和"AI懂我"之间的因果链用户看不见
3. 缺少反馈闭环 — 无法评价AI回复，画像提取无纠偏信号
4. 留存机制薄弱 — 唯一回访动力是"遇到育儿困扰"，不是每日发生
5. 两个核心模块（对话/观察）缺乏可见连接
6. 冷启动缺少新手引导 — 新用户不知道产品价值

## 新核心功能：成长周报

### 核心概念
每周日自动生成一份「成长周报」，AI 综合本周对话和观察记录，
输出有温度的个性化分析。用户可查看、分享给配偶。

### 内容结构
- 本周关键词
- 你关注了什么（咨询主题汇总 + 变化趋势）
- 你观察到了什么（观察记录汇总，突出闪光瞬间）
- AI 的观察（跨对话+观察的关联模式）
- 下周一个小建议

### 技术要点
- 数据源：fm_messages + fm_child_observations
- 生成：AiChatService.generateWeeklyReport() 专用 prompt
- 触发：周日 08:00 定时任务（本周有活动用户）+ 手动触发
- 存储：fm_weekly_reports 新表
- 通知：微信服务通知（需订阅消息模板）
- 展示：moment 页顶部卡片 + 子包页面

### V1 不做
- 发展里程碑评估、用户对标、复杂图表、视频报告、手动编辑

### 成功指标
- 上线 7 天查看率 >= 30%
- 上线 30 天 WAU 覆盖率 >= 50%
- 上线 60 天 看周报 vs 未看留存 +10pp
- 上线 90 天 分享率 >= 8%

### 待解决
- [ ] 获取实际用户行为数据验证频率假设
- [ ] 微信服务通知模板申请
- [ ] 至少 5 次用户访谈验证需求

## 待开发功能优先级

详见 docs/product-roadmap.md

P0（✅ 已完成 2026-07-02）：AI反馈按钮、Markdown渲染、冷启动引导
P1（✅ 已完成 2026-07-02）：成长周报、观察↔对话联动
P1（待实现）：限额策略优化
P2（Q3）：语音输入、服务通知推送、长按菜单
P3（Q4+）：向量RAG、年度报告、伴侣共享、学习路径

---

2026-07-02 — P0-P1 功能交付

✅ P0-1 AI 回复反馈按钮：
  - 后端：fm_message_feedback 表 + POST/DELETE /v1/chat/feedback + GET /v1/chat/feedback/stats
  - 前端：message-bubble.vue — 有帮助/不太对 按钮 + 👎 原因选择面板
  - 管理后台 Dashboard 可查看反馈统计

✅ P0-2 冷启动新手引导：
  - chat.vue — 3 步 swiper 引导（价值主张 → 孩子信息 → 准备对话）
  - 首次判断基于 uni.getStorageSync('onboarding_completed')
  - 第 2 步可设置孩子昵称/年龄/性别，提交到 POST /v1/profile/children

✅ P0-3 Markdown 渲染：
  - miniapp/src/utils/markdown-parser.js — 轻量解析器（< 200 行）
  - 支持：加粗/斜体/无序列表/有序列表/标题(H1-H6)/分隔线/[ref:ID]引用标记
  - message-bubble.vue — 结构化渲染 parsedBlocks，解析失败回退到纯文本

✅ P1-1 成长周报：
  - 后端：fm_weekly_reports 表 + WeeklyReportService(DDeepSeek生成) + 4 个 API
  - 定时任务：weeklyReportTask.generateWeeklyReports()，cron: 0 0 8 ? * SUN
  - 小程序：moment.vue 顶部周报卡片（3 状态）+ weekly-report.vue 详情页
  - 手动触发：POST /v1/weekly-report/generate

✅ P1-2 观察↔对话联动：
  - AI prompt 指示用 [ref:ID]...[/ref] 标注引用来源
  - 后端解析并存入 fm_message_observation_refs 表
  - message-bubble.vue 渲染引用标记为 💡 样式
  - moment.vue：观察记录显示"🔗 被AI引用"状态 + "💬 聊聊"快捷入口
  - API：GET /v1/observations/referenced-ids
