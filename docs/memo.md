
  - 1.小程序聚焦于家庭亲子关系的成长，提供一个简单的界面，所有小程序上实现的功能都要聚焦围绕这个目标展开。
  - 2.小程序依赖服务端，服务端负责提供AI能力，AI能力的核心是通过专业的教育专家身份，为用户提供专业的教育建议和日常沟通指导。

> **⚠️ 2026-11-30 起：父母型格小程序已下线。** 本文件为历史工作日志，其中 `parent-type/` 源码、`docs/parent-type/`、`docs/competition/` 路径均已归档至 `docs/archive/`；测评相关文档现存于 `docs/family-meeting/`。历史条目保留原文，勿按旧路径查找。

## 2026-11-30 — 父母型格小程序下线（代码移除，历史数据保留）

### 决策
比赛结束、无运营反响，整体下线父母型格独立小程序（AppID `wxc2208ee33835b8fe`）。保留与家晤共用能力与 6 张历史表，删除独占前后端代码；`docs/parent-type/`、`docs/competition/` 整体归档至 `docs/archive/`，测评文档迁入 `docs/family-meeting/`。

### 交付
- **服务端**：删 `MatchController/Service`、`ScenarioController/Service`、`MicroActionController/Service`、`EventTrackingController`；删 `AssessmentController` 的 inviteCode 自动匹配与 `/oracle`；删 `ProfileController` 雷达端点与 `ProfileService.getRadarData`；删 `DashboardService.getParentTypeStats`；登录拒绝 `parent_type`；微信出码单端化（固定家晤 `pages/chat/chat`、缓存 `poster_qrcode:fam:v2:*`）；`PartnerSourceService` 目标端收敛为 `family_meeting`；5 组 domain/mapper 仅保留给「一键清空」（补 `fm_style_diary`）
- **迁移**：`server/sql/V26__remove_parent_type.sql`（`target_apps` 迁移 + 修正默认值 + 删 2 个父母型格 sys_config）
- **管理端**：删「父母型格」菜单与 5 个页面；仪表盘去 Tab；用户管理去场景训练卡（来源标「父母型格（历史）」）；号主管理单端化；评估总览历史标签
- **家晤小程序**：删「我的」实验室入口与周报 crosslink，版本 2.9.0/290 → 2.9.1/291
- **仓库**：删 `parent-type/` 目录（含 `.env`/`node_modules`/`dist`）、`.scratch/parent-type-loop-audit/`；`.gitignore` 移除 Parent-Type 段

### 保留红线
`ScenarioCacheService`（家晤聊天场景卡缓存）、`ServerEventRecorder` + `fm_user_events`、`fm_assessment_results` 与测评链路、`POSTER_QRCODE_KEY`、6 张历史表数据、`ai-brain-doodle` 图标。

### 部署顺序
先执行 V26 SQL → 部署新 JAR → 部署 admin → 发布家晤 2.9.1 → 清理 Redis/号主旧物料。

## 2026-09-18 — 「今晚行动」微行动闭环：功能诊断定案 + 实现完成（本地验收通过，待生产部署）

### 决策链
针对"父母型格功能点比家晤弱"的判断，产品经理双向钢人论证定案：**弱的不是功能数量，是三处循环断裂**——①microAction 行为回流为 0 ②训练数据不反哺画像（"越用越懂"落空）③风格日记下线后无回访锚。老板裁决：**补闭环、不加功能**；定位查询三选一冻结至赛后；不搬家晤记录功能（差异化自杀）。

### 交付
- **PRD**：`docs/parent-type/action-loop-prd.md`（v1.0→v1.1 拍板→v1.2 勘误，唯一事实来源）
- **后端**：V24 迁移（`fm_micro_actions` + `fm_user_events` + 双开关）、`MicroActionService`、3 核心端点 + 埋点旁路、`submitChoice` 事务内建行动行（失败吞掉不回滚）、近 7 天行为注入主反馈 prompt（what-if/perspective 跨用户缓存禁注入）
- **前端**：首页 butter 行动卡 + 7 天 dot strip、每日一次打卡弹层（逐条≤3，[做了][没做]→[顺][不太顺]+可选一句话）、抽屉"近7天行动"、我的页雷达卡内嵌只读轨迹行、埋点 7 类事件
- **雷达**："行动转化"支持 `checkin_first` 配置切换（默认 `tried`，累计 ≥20 次打卡后经老板确认切换）
- **顺带**：druid profile 删除（缺微信凭据即本地授权失败根因），本地统一 `bash start-local.sh`（DB 强制打回本机防误连生产）；PM 完成 CLAUDE.md/docs 三方对账 16 处

### 状态
本地（local profile + 生产同步副本 `family` 库）验收通过；**生产库 V24 已执行**（纯新增，旧 JAR 零感知），JAR 已构建，待宝塔上传重启后真机回归。回滚 = `familymeeting.microAction.enabled=false` 秒级静默。测试数据用管理端一键清空（已纳入新表）。

## 2026-08-27 — 推广钩子工具方案讨论（三选一，决策中）

### 背景
产品负责人提出：父母型格需要一个"功利的小工具"作为推广钩子——像天气预报/实时定位查询一样**即开即得、结果客观可感受**。核心诉求：交付**客观测量结果**（数值/坐标/统计），而非 AI 生成的软建议。

### 讨论历程
- **否决**：AI 话术库 + 情绪灭火器——本质是 AI 育儿咨询，与家晤主功能高度重合；结果是 AI 软建议，用户无法"客观感受到"
- **三条原则**：① 不与家晤重合（家晤=孩子/答案导向，父母型格=父母/自我认知导向）② 结果客观可感受（测量数据而非 AI 文字）③ 留在"父母认知自己"范围（明确砍学校教育方向）

### 三候选工具
1. **风格定位查询（当前主选 ★）**：6 题反应选择 → 风格坐标定位图 + 四型占比数值，像地图定位查"我在哪"
2. **陪伴时间账本（候选）**：记录陪伴起止 → 今日/本周/30 天真实时长 + 趋势
3. **亲子情绪日历（候选）**：每日 1 秒点选 → 情绪晴雨表（吼叫次数趋势 + 连续记录）

### 文档
详见 `docs/parent-type/hook-tools.md`（完整方案 + 三工具对比表 + 待决策点）。

## 2026-08-21 — 推广策略二次验证（三方专家钢人论证）：聚焦分享裂变，砍日更与铺量 BD

### 背景
对 8/19 小红书主攻 + 8/20 公众号四方向方案做二次验证。激活产品经理 + 微信公众号运营 + 增长黑客三方专家，各自基于 `docs/marketing/` 与 `docs/competition/` 文档独立分析，双向钢人论证。**用户决策：父母型格为主（大赛线），家晤背景承接；北极星=测评完成数×分享裂变率 有效。**

### 结论
**主攻「测评海报 + 小程序码分享裂变」**（唯一获客引擎，P0 已就绪、零成本、目标 K>0.3）；评论区跑完 2 周即收（Day 14 判定 + 出号主筹码）；小红书降级为背景（已排 6-8 篇发完即止，取消隔天一篇）；公众号 BD 不铺量（等评论区数据后只谈 3-5 个已互动号）；内容共创延后至大赛后；家晤零主动投入。

### 核心理由
1. 北极星高杠杆项=分享裂变率；已测用户社交推荐是唯一高转化链路（陌生渠道「搜一搜/小红书/评论区」完成率 <1%）
2. 单人 + 8 周窗口，只有不消耗持续精力的资产能存活（日更/铺量 BD 绑定持续投入、回报周期长于窗口）
3. 测后回访率决定北极星是真指标还是虚荣指标——先埋点，用 5-10 个种子用户访谈拿回访/分享/复测三数，兼作大赛素材

### 下一步（待办）
- [ ] 补「测后回访 / 复测 / 分享」三个埋点
- [ ] 激活种子用户 + 已测用户（"邀请伴侣/朋友测一测"，scene 透传）
- [ ] 评论区 2 周排期跑完 → Day 14 判定
- [ ] 小红书 6-8 篇发完即收
- [ ] 种子用户访谈 5-10 人

### 文档
详见 `docs/marketing/公众号合作执行方案-2026-08-20.md`（新增 ★ 2026-08-21 验证更新节，覆盖原执行节奏）。

## 2026-08-19 — 推广策略决策：小红书内容获客 + 配套开发 P0 完成

### 决策
产品负责人确认根本原因是「推广效果极差、用户样本不足」，选定**小红书内容获客**为主攻线（单人作战），推广 KPI 不只看注册量，更是「进来的人愿意说真话」以验证需求。

### 打法
- 账号人设：育儿风格研究者（非产品号）；三类内容：测测乐 60% / 风格对比 30% / 场景干货 10%；隔天一篇
- 转化：笔记软引导「微信搜一搜：父母型格」，不放二维码避免限流
- 前 2 周发 6-8 篇验证互动信号（是否有人报"我是XX型"）与需求信号（是否有"我家孩子XX怎么办"）

### 配套开发
- **P0 结果页海报适配小红书（✅ 2026-08-19 完成）**：`result.vue` `savePoster(platform)` 增加封面钩子「测一测 你是哪种育儿风格」+ 风格 tagline 特征一句话 + `clipText()` 截断 + `centerX()` 居中布局；分享面板「保存海报到相册」单入口（发小红书/发朋友圈已合并）+ 预览提示；**同日修复"海报缺历史人物图"根因**（原代码从未 drawImage，现 getImageInfo + drawImage 画 84×84 头像）+ **海报预览**（生成→弹预览→确认才存相册，`posterPreview` ref）；构建通过，待真机验证
- **P0.5 海报小程序码（✅ 2026-08-19 完成）**：`WechatService.getAccessToken(appSource)` 支持父母型格独立 token + `getPosterQrcode()`（getUnlimited，scene=poster，Redis 缓存 30 天）；`GET /v1/assessments/poster-qrcode`（@Anonymous，image/png）；前端 `savePoster` 底部绘制 60px 码（Promise.all 组合下载，失败跳过）；测评页识别 scene 渠道。合规：官方能力 + 无诱导文案
- **P1 风格地图「国民报告」（待样本数据，未排期）**：公开聚合端点 `GET /v1/assessments/style-distribution`（匿名 + Redis 缓存防刷）+ 前端彩铅风分布图生成

### 文档
详见 `docs/competition/xiaohongshu-growth-dev-plan.md`（开发计划，唯一事实来源）、`docs/parent-type/product-value-breakthrough-2026-08-19.md`（价值破局讨论）。

## 2026-08-19 — 产品评估：父母型格价值破局讨论

### 背景
行业专家质疑父母型格"无实际价值、父母懒不看长文、无立竿见影价值点"。

### 产品负责人判断（根本原因）
**当下根本问题不是价值定义错，而是推广效果极差、用户样本不足，真实需求未被验证。** 行业专家只是众多潜在用户中的一个样本，不能代表整个市场。专家质疑应视为**待验证假设**而非产品死刑判决。当前正确动作是先用低成本手段获取真实用户反馈，再决定是否动功能主干。

### 产品经理评估结论
- 专家三点质疑大概率成立（价值感弱/长文负担/无即时价值），但"没有实际价值"的结论不成立——教育产品价值感天然滞后，问题是价值点未前置到 3 分钟内可感知。
- 诊断：当前是**知识型产品**（告诉你"你是谁、该怎样"），父母要的是**行为型产品**（"此刻/今晚我具体做什么"）。测评是手段不是终点。
- 关键认知：育儿是**危机驱动**场景，父母在出问题的时刻才迫切需要答案，所以"立竿见影"= 让"此刻有麻烦"的父母 3 秒拿到可执行动作。

### 候选破局方向
- **A 每日微行动引擎（主推）**：每天一个 10 秒可读、回家可做的具体动作 + 次日反馈 + 7 天行为轨迹；所有 AI 输出两层封顶（一句结论 + 一个动词动作）
- B 即时求助优先（首页"你现在遇到什么问题？"，A 的入口变体）
- C 轻量增强（只做首访体验 + 传播钩子，保大赛）
- D 语音化/听内容（优先级低）

### 落地节奏
距离大赛提交（10-17）约 2 个月；测评/场景/匹配骨架不动，若实施改动集中在首页卡片 + AI prompt（低风险高杠杆）。**下一步优先低成本用户验证**（种子用户访谈 + 完成率/回访率/收藏率埋点数据）。

### 决策状态
草案待决策。详见 `docs/parent-type/product-value-breakthrough-2026-08-19.md`（唯一事实来源）。

## 2026-08-17 — 产品评估：多AI人设/多理论视角功能

### 背景
产品负责人提出：当前 AI 问答基于单一专家人设（整合皮亚杰/PET/正面管教/NVC），能否建多个人设，每个基于不同教育学理论，让用户选择不同角度获得回复。

### 产品经理评估结论

**功能价值**：中等偏上。育儿领域无唯一正确答案，多视角对比本身是教育。市面上所有 AI 育儿产品都是"一个专家告诉你答案"，多视角是真正的差异化。但前提是产品化方式要对——不能让用户选"理论流派标签"，而是用他们能理解的 framing。

**产品归属**：放在**父母型格**而非家晤。理由：
- 家晤核心场景是"打开即聊"（用户带着问题找答案），多视角选择增加认知负担
- 父母型格核心场景是"了解风格→训练"，用户已有风格认知，多视角是自然延伸
- 可与场景训练结合：同一场景，不同理论视角给出不同建议

**推荐方案（方案A）**：场景训练中的「换个角度看看」
- 用户做完选择、看到 AI 反馈后，底部出现视角切换卡片
- 3 个视角：发展视角（皮亚杰）、沟通视角（PET/NVC）、边界视角（正面管教）
- 理论标签翻译成用户能理解的语言
- 每个视角 2-3 句话的不同建议，轻量级
- 可与策略收藏打通

**开发成本**：5-8 天（3 套 prompt 编写 + 后端多视角接口 + 前端 UI）

**优先级**：P1.5——P0 成长雷达完成后的下一优先级。建议先做 MVP（2 个视角）验证数据。

**不做**：
- 不在家晤聊天页做多视角
- 不让用户在使用前选择人设

### 决策（2026-08-17 确认）
- MVP 视角：发展视角（皮亚杰）+ 沟通视角（PET/NVC）
- 形态：首页「再看一次」面板（换视角/换选择双 tab），换选择复用现有 `getWhatIf`（零后端改动）
- toolbox「风格穿越」保留，双入口并存（历史回顾 vs 即时多角度）
- 方案文档：`docs/parent-type/multi-perspective.md`（唯一事实来源）

## 2026-08-14 — 管理端对齐：新增伴侣匹配/收藏洞察/成长雷达 + 技术债修复

### 背景
管理端与两个小程序匹配度低。审计结论：父母型格重构（风格实验室/伴侣侧写）的新功能多为即时 AI 生成不落库，管理端无需一一对应；真正缺口是伴侣匹配系统（`fm_match_records`）、收藏洞察（`fm_saved_insights`）与成长雷达调试端点三处在管理端零覆盖。

### 新增：伴侣匹配管理页（父母型格菜单下）
- 后端：`MatchController` 加 `GET /admin/list`（风格/状态筛选）+ `GET /admin/stats`（总数/状态/风格组合分布）；`FmMatchRecordMapper` 加 `findAllForAdmin`（LEFT JOIN 双方用户）/`countPending`/`countByStyleCombo`
- 前端：`views/parent-type/MatchManagement.vue`（统计卡 + 风格组合分布 + 表格 + 匹配报告 Drawer）+ `api/match.js` + 菜单/路由挂载

### 技术债修复
1. **评估总览后端分页**：`/assessments/admin/list` 加 page/pageSize 参数，`FmAssessmentResultMapper` 加 `countLatestForAdmin` + `LIMIT`；前端 `AssessmentOverview.vue` 移除前端 slice 假分页
2. **场景训练记录展示「今晚微行动」**：`FmScenarioRecordMapper.findAllForAdmin` 补 `feedback_detail` 字段，`ScenarioService` 解析 JSON 提取 `microAction`，前端加列

### 新增：收藏洞察管理页（家晤菜单下）
- 后端：`InsightController` 加 `GET /admin/list`（分页 + 用户筛选）；`FmSavedInsightMapper` 加 `findAllForAdmin`（LEFT JOIN 用户昵称）
- 前端：`views/insights/InsightManagement.vue` + `api/insight.js` + 菜单/路由挂载

### 新增：成长雷达调试端点（父母型格菜单下）
- 后端：`ProfileController` 加 `GET /admin/radar/{userId}`（复用 `ProfileService.getRadarData(userId)`）
- 前端：`views/parent-type/RadarDebug.vue`（用户 ID 查询 + 7 维进度条展示）+ `api/profile.js` + 菜单/路由挂载

### 文档判断
两个小程序用户侧产品文档（`scenario-style-diary.md` 等）**无需更新**——本次纯管理端改动，小程序功能零变化。CLAUDE.md 菜单结构/关键 API 已同步。

## 2026-08-14 — 父母型格「风格预言」多孩取错数据缺陷诊断

### 发现：多孩用户点击风格预言，结果固定取第一个孩子

**问题**：多孩用户（如 id=1，小雨 12 岁 + 石头 6 岁）进入实验室「风格预言」时，预言始终按第一个孩子（defaultChild）的年龄生成，且无切换入口，用户误以为取的是缓存数据。

**根因分析**（`parent-type/src/pages/toolbox/toolbox.vue`）：

| 层级 | 状态 | 详情 |
|------|------|------|
| 数据源 | `defaultChild` 恒等于 `children[0]` | `user.js:21`，`childAge` 优先取 `defaultChild.age`（第一个孩子） |
| 拦截失效 | `oracle.loading` 初始为 `true` | 多孩拦截条件 `showChildPicker && !result && !loading` 中 `!loading` 恒为 false，「等用户选孩子」分支被跳过 |
| 结果固定 | `oracle.result` 生成后无切换入口 | 无法换成第二个孩子 |

**修复**：
1. `oracle.loading` 初始 `true → false`
2. 多孩时 `loadOracle` 改用 `oracleChild`（用户显式选择的完整孩子对象），未选则停在孩子选择器
3. 新增「换一个孩子」入口（`switchOracleChild`）

**结论**：非缓存问题，而是多孩拦截逻辑失效导致固定取第一个孩子。

**后续（同日）**：风格预言多孩差异化不足——`getStyleOracle` 仅按「用户主导风格 + 年龄」生成，主导风格是用户级（不区分孩子），多孩切换内容几乎相同。已强化 AI prompt（年龄阶段设为预测核心变量）+ 传孩子名字/性别 + 加 Redis 缓存（`style_oracle:{userId}:{primaryStyle}:{childAge}`，7 天 TTL，仅 AI 成功才写，回退不缓存）。

## 2026-08-14 — 移除 dev-login 开发登录兜底

### 背景
清空开发者工具缓存后微信登录失败，前端原会静默降级到 `/dev-login`（固定 `dev_openid_fixed`），导致用户被「串号」到空账号（如 id=2），看到空数据。

### 改动
- 前端（miniapp + parent-type）：`wechatLogin()` 移除 devLogin 降级，改为失败重试 3 次（重新拿 code）。
- 后端：删除 `AuthController` 的 `/dev-login` 端点及 `dev_openid_fixed` 逻辑。

### 影响
开发时微信登录失败不再有 dev 账号兜底，会明确报错；需保证开发者工具已登录微信。

## 2026-08-14 — AI 配置来源统一（.env 失效 key 坑）

### 现象
风格预言、匹配报告调 AI 失败，而家晤聊天正常。

### 根因
AI 配置有两个来源，调用 AI 的服务必须统一走正确的那个：
- `sys_config` 表（`familymeeting.chat.model/apiKey/apiUrl`）= 火山方舟 Ark，正确
- `aiConfig`（`family-meeting.ai.*`，来自 `.env` 的 `AI_API_KEY`）= 失效的 DeepSeek key

### 修复
统一为「优先 `sys_config`，读不到 fallback `aiConfig`」——注入 `ISysConfigService` + `getEffectiveModel/ApiKey/ApiUrl` 三方法。`AiChatService`/`ScenarioService`/`UserProfileService`/`WeeklyReportService`/`ChatController` 原本已正确；`AssessmentService`（风格预言）与 `MatchService`（匹配报告）漏了，本轮补齐。

## 2026-08-14 — 本地构建 JDK 版本坑（.m2 仓库污染）

### 现象
本地 `start-local.sh` 启动后端报错：`class path resource [org/springframework/security/web/AuthenticationEntryPoint.class] cannot be opened`（spring-security-web 在运行时 classpath 缺失）。

### 根因
Claude Code 的 Bash 工具环境默认 JDK 是 1.8，而项目需要 JDK 17。用 JDK 8 跑 `./mvnw install -pl common` 时，把 common 模块的 jar 及依赖元数据错误写进本地 `.m2` 仓库，导致 admin 解析 common 的传递依赖（`spring-boot-starter-security` → `spring-security-web`）时，spring-security-web 没进运行时 classpath。

### 修复
用 JDK 17 重新全量构建：`export JAVA_HOME="/d/Program Files/Java/jdk-17.0.15" && ./mvnw clean install -DskipTests`，`.m2` 恢复正常。依赖树验证 spring-security-web 7.0.3 正常。

### 教训
- 项目需 JDK 17；任何 Maven 命令必须在 JDK 17 环境下执行（`start-local.sh` 已 `export JAVA_HOME=jdk-17.0.15`）。
- Claude Code Bash 工具默认 JDK 8，跑 Maven 前需显式 `export JAVA_HOME`。

## 2026-07-31 — 家晤成长记录语音输入调研
### 背景
产品负责人提出在"成长记录"页面新增"语音输入"功能，用户可以通过语音输入来记录成长成长。
https://developers.weixin.qq.com/miniprogram/dev/platform-capabilities/extended/translator.html

## 2026-07-30 — 父母型格首页雷达图改版 · 产品方案确认

### 背景
产品负责人提出将首页改造为"多维雷达图 + 半屏抽屉训练"。经产品经理完整评估（探索代码库 → 分析数据指标 → 评估产品价值 → 输出分级方案），结论如下：

### 核心决策

**1. 方案矫正：雷达图不替代首页场景训练**

原方案将首页改为纯雷达图 + 半屏抽屉入口。评估结论：场景训练是全产品最核心的 DAU 闭环，不能被推到二级入口。矫正为：首页顶部新增紧凑雷达卡片（约 400rpx）+ 下方保留场景训练卡片（首屏可见）。半屏抽屉定位为训练完成后的"本周回顾"扩展入口，非主入口。

**2. 视觉方案：太阳光芒图（CSS）而非多边形雷达图（Canvas）**

选择纯 CSS/View 实现的"太阳光芒图"（7 条彩色蜡笔柱从中心辐射），原因：
- 零 Canvas 依赖，避免小程序兼容问题（部分 Android 设备虚线渲染不一致）
- 天然契合"彩铅涂鸦"设计风格（像小孩画的太阳）
- 开发成本低，复用现有设计 Token
- 标准多边形雷达图降级为 P2 视觉升级项

**3. 7 维度非 4/6/8 维度**

维度代表"成长行为"而非"风格分数"（避免暗示"四种风格应该均等"）：
- 风格觉察 / 场景实践 / 情绪智慧 / 边界建立 / 策略沉淀 / 行动转化 / 伴侣共鸣
- 选择"情绪智慧 + 边界建立"两个类别维度（非全 6 类），映射 Baumrind 回应度/要求度双轴
- 训练相关维度使用"近 4 周滚动平均"平滑波动，避免每周一雷达萎缩的负面体验

**4. 分级实施**

| 优先级 | 事项 | 说明 |
|--------|------|------|
| P0 | 聚合 API + "我的"页面光芒图（A/B 验证） | 风险最低的切入点，先验证再扩展 |
| P1 | 半屏抽屉 + 维度点击跳转 + 新用户引导态 | P0 验证通过后推进 |
| P2 | Canvas 多边形雷达图 + 生长动画 + 分享卡片 | 视觉升级，有资源时做 |

**5. 数据就绪度**

全部 7 个维度均可从现有 API（assessments/latest + scenarios/weekly-summary + match/my-status）获取，零后端阻塞。建议新增聚合端点 `GET /api/v1/profile/radar` 减少前端请求次数。

### 详细方案
见 `docs/parent-type/scenario-style-diary.md` 第 10 章「成长雷达」。

## 2026-07-28 — 父母型格「风格日记」功能缺陷诊断

### 发现：风格日记 Tab 永远无数据

**问题**：工具箱 → 风格日记 Tab，在任何情况下都不会显示数据，始终展示空态"完成一周训练后，这里会出现你的风格周报"。

**根因分析**：

| 层级 | 状态 | 详情 |
|------|------|------|
| 后端 API | ✅ 已就绪 | `GET /v1/scenarios/weekly-summary` 返回本周训练统计（totalScenes/categoryBreakdown/totalCollections/triedStrategies/latestFeedback） |
| 前端 API 封装 | ✅ 已就绪 | `parent-type/src/api/scenario.js:39` — `getWeeklySummary()` 方法已定义 |
| 前端调用 | ❌ 未接入 | `toolbox.vue` 的 `loadCollections()` 只调了 `getCollections()`，从未调用 `getWeeklySummary()` |
| 数据绑定 | ❌ 死值 | `diaryText = ref('')` 初始化后从未被赋值，`v-if="diaryText"` 永远为 falsy → 永远走 else 空态分支 |
| 数据形态 | ❌ 不匹配 | 后端返回**结构化统计数据**（counts），前端模板期望**叙事文本**（`diaryText` 字符串），即使接入了也需要转换层 |

**数据库依赖**：`fm_scenario_records`（场景训练记录）+ `fm_strategy_collections`（策略收藏），无独立日记表，数据由 `ScenarioService.getWeeklySummary()` 实时动态聚合（窗口：本周一~今天）。

**修复方向**（两级 Gap）：
1. **Gap 1 — 前端接入**（~0.5h）：`toolbox.vue` 调用 `getWeeklySummary()`，用统计数据渲染有意义 UI
2. **Gap 2 — AI 叙事生成**（~1-2d）：后端新增 AI prompt 将周统计转为叙事性"日记"文本，对标产品设计文档中的"每周趋势总结，看见自己三个月的变化轨迹"

**设计文档引用**：`docs/parent-type/design-prompt.md` 第 687-748 行定义了日记 Tab 的 UI/UX 规范（笔记本纸感、周报叙事文本），当前实现与设计存在 Gap 2 级的差距。

**相关文件**：
- `parent-type/src/pages/toolbox/toolbox.vue` — 前端页面（问题所在）
- `parent-type/src/api/scenario.js` — API 封装（已就绪）
- `server/.../controller/ScenarioController.java:133-137` — 后端接口（已就绪）
- `server/.../service/ScenarioService.java:462-504` — 周报聚合逻辑（已就绪，但只返回统计数字）
- `server/sql/V13__parent_type.sql` — 数据表定义

## 2026-07-27 — 家晤 miniapp 彩铅手绘 UI 重设计 · S1 完成

**目标**：家晤主小程序视觉与父母型格产品线对齐，采用彩铅手绘设计语言（记录场景低敏版）。

**S1 阶段（设计系统底座）** ✅
- 设计规范：`docs/family-meeting/redesign-handdrawn.md`（350 行完整规范）
- 新建 `miniapp/src/styles/fm-tokens.scss`（色彩/圆角/阴影/字体 tokens）
- 新建 `miniapp/src/styles/fm-components.scss`（`fm-card` / `fm-btn-primary` / `fm-pill` 等全局类）
- 新建 `miniapp/src/styles/fm-animations.scss`（`fmCrayonShimmer` / `fmDotBounce` / `fmWiggle` 等手绘动画）
- 重写 `miniapp/src/styles/global.scss`：新 fm token 为主 + 向后兼容层（旧 `--bg` / `.card` / `.btn-primary` 仍可用）
- 归档旧主题到 `miniapp/src/styles/legacy/`（theme-a/theme-b/switch-theme.js 等）

**设计策略要点（对比父母型格）**：
- 3 主色收敛（peach / mint / kraft-warm）+ 4 装饰色 + 6 色心情
- 卡片**移除微旋转**（除成就徽章/空状态），记录场景稳定优先
- 不对称圆角从 4 角差异降到 2 组差值（`fm-radius-record: 22 26 22 24`）
- 剪纸阴影偏移量减半（3rpx → 2rpx），长列表滚动更平稳
- 手绘图标 + 纸张纹理 + 骨架屏 100% 继承父母型格

**下一步**：S2 组件库重构（6 个改造 + 2 个新增：mood-picker / observation-card）→ S3 TabBar+主包 → S4/S5 分包。

## 2026-07-27 — S2 完成：组件库彩铅化重构

**新增 3 个组件**：
- `components/app-icon/` —— 手绘 SVG 图标库（**26 个**：18 个继承父母型格 + 8 个家晤专属）
  - 家晤专属：`moment-flower` / `chat-heart` / `report-book` / `challenge-flag` / `ai-brain-doodle` / `photo-frame` / `mic-doodle` / `share-doodle` / `user-doodle` / `gear-doodle`
- `components/mood-picker/` —— 6 色心情标签选择器（v-model 兼容，允许取消选中）
- `components/observation-card/` —— 一刻观察记录卡（含心情左侧徽章、缩略图、孩子 pill、时间、编辑/删除操作）

**重写 6 个现有组件**（保持所有 props/emit 契约不变）：
- `empty-state` —— 手绘图标 + 微旋转 + wiggle 呼吸动画 + 涂鸦分隔线 + 支持 action slot
- `streak-badge` —— butter 手绘 pill + star-outline 图标（脱离对渐变父容器依赖）
- `scenario-cards` —— 8 卡 6 色轮播（peach/mint/lavender/butter/sky/rose）+ 交替微旋转 + 剪纸阴影
- `challenge-card` —— 手绘 flag 图标 + squiggle 顶部装饰 + 保留 SVG 进度环
- `message-bubble` —— 用户气泡 peach 剪纸阴影 / AI 气泡 mint-soft 底 + 虚线边框 / md-ref 用 lavender 虚线 pill / 分隔线用涂鸦点阵
- `insight-block` —— 6 色 accent bar + 手绘 sec-badge（虚线 pill） + 4 步进度用 3 色 dot bounce + 骨架屏切 kraft 色

**SCSS 语法验证**：8 个组件全部通过 dart-sass 1.86.3 独立编译 ✅

**下一步**：S3 —— TabBar 图标 SVG→PNG 导出 + 主包 5 页面重构（chat/moment/records/activity/profile）。

## 2026-07-27 — S3 完成：TabBar + 主包 5 页面重构

**TabBar 图标（SVG→PNG）**：
- 新增 `miniapp/scripts/export-tabbar-icons.js` 一键导出脚本（依赖 sharp）
- 从 app-icon 复用 3 个手绘 SVG，导出 6 张 81×81 PNG（chat/moment/profile × normal/active）
- 更新 `pages.json` TabBar：selectedColor `#FF6B5B` → `#E8815A`（fm-peach），backgroundColor 换暖米黄 `#FFFEFA`
- 更新 globalStyle 导航栏色系：`#F5F5F5` → `#FDF9F1`（fm-paper）

**主包 5 页面重构**：
- `pages/records/records.vue` —— 用新 empty-state 组件（`report-book` 图标）
- `pages/activity/activity.vue` —— 用新 empty-state 组件（`challenge-flag` 图标）
- `pages/profile/profile.vue` 🔥 —— Hero 用户卡（sparkle 装饰 + 头像微旋转）+ 育儿风格实验室高亮入口（lavender-soft 底 + brain 图标）+ 菜单每项手绘图标（7 色轮播图标框）
- `pages/moment/moment.vue` 🔥 —— 周报 Hero（report-book 图标）+ 用 mood-picker + observation-card 新组件 + 涂鸦点阵 timeline + photo-frame 相框图标
- `pages/chat/chat.vue` 🔥 —— sparkle 欢迎 + 手绘 book flip 场景卡 + 6 色场景 dot + Assessment/Seed Banner 换 lavender/butter 涂鸦卡 + Onboarding 4 步换手绘 icon

**SCSS 语法验证**：5 个页面全部通过 dart-sass 1.86.3 独立编译 ✅

**下一步**：S4 —— 分包核心 3 页（conversation-detail / weekly-report / ai-profile）。

## 2026-07-27 — S4 完成：分包核心 3 页

**页面重构**：
- `subpackages/chat/conversation-detail.vue` —— 顶部对话信息条加 chat-heart 图标框（虚线 + 微旋转）+ 空态用新 empty-state 组件（chat-bubble-doodle 图标）+ Loading 用 3 色 fm-loading-dots
- `subpackages/moment/weekly-report.vue` 🔥 —— **周报封面 Hero**（peach 渐变 + report-book 图标框 + sparkle 右上装饰 + 装饰性圆点背景）+ 关键词 tag 云 6 色轮播（peach/mint/lavender/butter/sky/rose）+ **5 张分节卡**（关注/观察/AI 洞察/建议/完整周报，各配对应色系 accent bar + 手绘图标 header）+ 建议卡的 highlight 用 dashed left border + rich-text markdown 深度样式覆盖（h1/h2/h3、strong 用 peach-deep）+ 育儿风格实验室 crosslink 手绘涂鸦卡 + 底部 squiggle 装饰
- `subpackages/profile/ai-profile.vue` 🔥 —— **Hero Intro**（brain-doodle 大图标 wiggle 呼吸 + sparkle 装饰 + squiggle 分隔）+ **6 张彩铅卡片矩阵**（孩子/关注/家庭/沟通/价值/摘要，各配对应色系图标框 + accent 色 tag）+ 空态用 empty-state 组件 + 底部 disclaimer 卡（kraft 底 + pencil-doodle 图标）

**SCSS 语法验证**：3 个页面全部通过 dart-sass 1.86.3 独立编译 ✅

**下一步**：S5 —— 分包剩余 9 页（child-profile / conversation-history / my-favorites / seed-recruitment / settings / weekly-reports / challenge-detail / about + assessment 2 页）。

## 2026-07-27 — S5 完成：分包剩余 10 页 · 家晤彩铅手绘 UI 重设计**全线上线** 🎉

**S5 页面重构（10 页）**：
- `subpackages/profile/about.vue` —— Hero App Icon 卡（peach 手绘框 + wiggle）+ sparkle 装饰 + squiggle 分隔 + mint 描述卡 + kraft 免责声明卡 + refresh 手绘图标检查更新按钮
- `subpackages/profile/settings.vue` —— section-title 改 fm-peach + 虚线分隔 + 缓存值改 kraft mono pill + switch color 从 `#FF6B5B` → `#E8815A`
- `subpackages/profile/my-favorites.vue` —— rose 手绘 tip 卡（heart-doodle 图标）+ lavender-soft 收藏卡 + peach/warning/lavender 三色手绘按钮 + share 按钮加图标 + empty-state 换 heart-doodle
- `subpackages/profile/conversation-history.vue` —— 搜索框虚线边框 + 卡片 peach-soft 按压态 + count 改 peach + empty-state 换 chat-heart
- `subpackages/profile/weekly-reports.vue` —— 当前周报卡（peach-soft + report-book + 左侧 8rpx 实线 border）+ 历史卡（kraft + document 图标）+ butter 手绘 tag + empty-state 换 report-book
- `subpackages/profile/child-profile.vue` —— 孩子头像框（peach 虚线 + 微旋转）+ 年龄 pill + 添加按钮 peach-soft + 编辑虚线 pill + Modal 全套手绘化（avatar/stepper/gender 按钮）+ empty-state 换 user-doodle
- `subpackages/profile/seed-recruitment.vue` —— **Hero 花朵图标框**（mint + wiggle）+ sparkle 装饰 + butter-soft 权益卡 + 3 状态卡（applied/approved/rejected 三色）+ form 虚线聚焦态
- `subpackages/moment/challenge-detail.vue` —— Hero peach 渐变卡（装饰圆点）+ mint 手绘亮点卡（虚线）+ butter 建议卡 + 统计卡
- `subpackages/assessment/assessment.vue` —— progress-bar 虚线 + peach 渐变 fill + question card 微旋转 + option 虚线选中态 + option-key 手绘小圆 + submit 手绘 primary
- `subpackages/assessment/result.vue` —— peach 渐变 header + Hero lavender-soft 主卡（微旋转）+ butter 小贴士（左侧虚线 border）+ 手绘 CTA 按钮

**SCSS 语法验证**：10 个页面全部通过 dart-sass 1.86.3 独立编译 ✅

---

## 🎉 家晤彩铅手绘 UI 全线重设计 · 完工总结

**5 个阶段全部完成**：
- ✅ S1（0.5 天）— 设计系统底座：4 个 style 文件 + legacy 归档
- ✅ S2（1 天）— 组件库彩铅化：6 个改造 + 2 个新增 + app-icon 26 图标库
- ✅ S3（1.5 天）— TabBar 图标脚本 + 主包 5 页
- ✅ S4（1 天）— 分包核心 3 页（对话详情 + 周报详情 + AI 画像）
- ✅ S5（1 天）— 分包剩余 10 页

**总覆盖**：
- 20 个页面（主包 5 + 分包 15）
- 8 个组件（6 改造 + 2 新增）
- 1 个图标库（26 手绘 SVG）
- 1 个 TabBar 导出脚本（6 张 PNG）
- 4 个 style 文件（fm-tokens/fm-components/fm-animations/global 重写）
- 100% SCSS 编译验证通过（dart-sass）
- 0 breaking change（旧 API/store/事件契约完全兼容）

**关键设计策略**：
- 记录场景低敏版（相比父母型格降 40% 抖动强度）
- 3 主色收敛 + 4 装饰色 + 6 心情色系
- Assessment 保留完整彩铅强度（父母型格入口，产品线视觉一致）
- 双向兼容层：`--bg`/`--accent`/`.card`/`.btn-primary` 老 API 全部映射到新 fm 系统

---

## 2026-07-24 — 父母型格 UI 重设计：彩铅手绘涂鸦风

## 父母型格 UI 重设计
- 方向：从"AI 味太重"的整洁风格 → **蜡笔/彩铅手绘涂鸦风**
- 不使用第三方 UI 库（Wot UI 等），纯手写 CSS
- 核心设计语言：
  - 不对称圆角（`border-radius: 26rpx 30rpx 22rpx 28rpx`）
  - 卡片微旋转（±0.3~0.8deg）
  - 剪纸偏移阴影（硬边暖棕，非模糊投影）
  - 虚线涂鸦边框替代实线
  - 彩铅多色色谱（珊瑚粉 / 薄荷绿 / 薰衣草紫 / 鹅蛋黄 / 天蓝 / 玫瑰粉）
  - CSS 点阵纸张纹理背景
- 图标系统：app-icon.vue 从 12 个几何 SVG → 18 个手绘 SVG（不规则路径 + 圆角端点）
- 设计 Token：新增 `handdrawn-tokens.scss`（CSS 变量 + SCSS 变量 + 向后兼容别名）
- 涉及文件：2 个样式文件（新建 1 + 重写 1）、1 个图标组件（重写）、7 个页面（改造）、2 个组件（改造）、pages.json + App.vue（配色更新）
- 构建验证：`npm run build:mp-weixin` 通过

---


## 种子用户招募（家晤）
- V15 迁移：`fm_users` 加 4 个字段
- `SeedService` + 4 个 API 端点 + 限额豁免
- 小程序：首页横幅、申请表单页、我的页入口 + 徽章
- 管理后台：审核页面、用户列表种子标识

## UnionID 自动补全
- `fetchProfile` 检测缺失 → 静默重新登录（1h 冷却）
- `updateUnionid` SQL：`IS NULL OR = ''`
- `AuthController`：unionid 空串 → null
- `ProfileService`：`needsUnionidUpdate` / `needsLoginDateUpdate` 标记

## Loading 死锁修复
- `login()` finally 兜底 hideLoading + silent 模式
- `fetchProfile()` 直调 `wechatLogin()` 绕过 loginPromise 死锁

## 父母型格大改（11 个文件）

### 登录同步
- `store/user.js`：login silent 模式 + finally hideLoading + unionid/date 检测同步

### 首页（index.vue）
- 分类标签、去重收藏按钮、换场景限量 3 次 + 持久化
- 完成提示、操作按钮差异化
- 后端 `getTodaysScene` 加 `exclude` 参数 + 排除哈希混入种子
- 邀请码输入入口 + 首页安全区 padding

### 工具箱（toolbox.vue）
- 双 Tab（我的策略 / 风格日记）、点击展开详情
- 分类计数、空态示例卡片

### 我的（mine.vue）
- 个人信息卡片（头像上传 + 昵称编辑）+ 风格卡片可读性修复
- 伴侣匹配四态（已匹配 / 收到邀请 / 已发出 / 未邀请）
- 数据卡片（本周训练/累计收藏/已尝试）、联系客服
- 关于弹窗、安全区 padding

### 其他
- `assessment.vue` / `result.vue`：删除冗余自定义 header → 系统导航栏
- `result.vue` / `invite-landing.vue`：邀请码取值修复 `inviteCode`
- `ScenarioController`：加 `exclude` 参数
- `ScenarioService`：排除逻辑 + 排除列表哈希混入随机种子

## 伴侣匹配系统重构（服务端唯一真相来源）

### 问题诊断
- 前端完全依赖 `uni.getStorageSync` 管理匹配状态，清缓存即失联
- `acceptMatch` API 后端已实现但从未被前端调用
- 缺少 `GET /v1/match/my-status` 无服务端状态查询
- `generateInviteCode` 每次点击都 INSERT 新记录 → 垃圾数据

### 后端改动
- `FmMatchRecordMapper`：新增 `findMatchedByUserId` / `findPendingSentByUserId`
- `MatchService`：新增 `getMyStatus(userId)` → matched → pending_sent → none
- `MatchController`：新增 `GET /v1/match/my-status` + `POST /v1/match/bind/{code}`
- `AssessmentSubmitRequest`：新增 `inviteCode` 字段
- `AssessmentController.submit()`：测评成功后自动调用 `acceptMatch` 完成匹配（事务外调用）
- `generateInviteCode`：先查已有 pending → 有则复用（返回 reused:true），无则新建
- V16 迁移：`fm_match_records` 加 `updated_at` 列

### 前端改动
- `api/match.js`：新增 `getMyMatchStatus()` + `bindMatch()`
- `mine.vue`：`loadMatchStatus()` 服务端驱动 + 伴侣卡片 5 态矩阵 + "绑定已有伴侣"入口 + 绑定弹窗
- `index.vue`：`showInviteEntry` 智能控制（`status !== 'matched'`）
- `assessment.vue`：提交后清理 3 个匹配相关本地缓存
- `invite-landing.vue`：已测评用户 → "立即匹配"快捷路径（跳过多余测评）

### 关键设计
- 匹配关系由服务端 `fm_match_records` 表驱动，缓存清除不丢失关系
- `pending_received` 状态（B 输入码但未测评）由本地缓存兜底（DB 层面 user_b_id 为 null）
- 独立用户后期绑定：A 和 B 各自已有测评 → 发码 → 直接 bind（不重做评估）

## 场景训练 + 工具箱 Bug 修复

### 场景训练（index.vue）
- `currentScene.value.id` → `scenarioId`（后端返回字段名是 scenarioId 不是 id）→ 修复"场景不存在: undefined"
- `getFeedback` 加 `recordId` 参数（后端 `@RequestParam Long recordId`）→ 修复"recordId is not present"
- `collectStrategy` API 参数全错：`scenarioId`→`scenarioRecordId`、缺 `strategyTitle`、`strategyContent`(Object)→(JSON String)
- 操作按钮 UI：换场景按钮折行（主/副文字）+ 收藏按钮 flex 居中

### 工具箱（toolbox.vue）
- 模板字段名全错：`item.title`→`strategyTitle`、`item.sceneName`→`getCategoryLabel()`、`item.collectedAt`→`createdAt`
- 展开详情改为结构化渲染（四层：总结/分析/替代/观察/挑战），JSON 在 loadCollections 时预解析
- `onShow` 从 `vue`→`@dcloudio/uni-app`（此前从未触发）+ mine.vue 同步修复
- 分类计数 bug：筛选时只拉该分类数据却更新全部分类计数 → 改为始终拉全量计数、客户端筛选展示
- 补全 `social`/`independence`/`general` 分类，未匹配归入"其他"

### mine.vue 其他修复
- 伴侣卡片邀请状态检查覆盖 else/catch 分支（`checkLocalInviteState()` 统一函数）
- 联系客服对齐：`.contact-btn` 加 `text-align: left`
- `assessmentCount` 初始值 `1`→`0`（新用户显示正确的 0）
- 关于弹窗版本号：`import manifest.json` → `{{ appVersion }}`
- `onShow` 刷新匹配状态 + 统计数字

## 参赛文档
- 新增 `docs/competition-intro-parent-type-v2.md`（约 3500 字，9 节，结构对齐家晤参赛文档）

---

2026-07-17 — 育儿风格探索功能交付

## 育儿风格探索（养育方式自测）MVP 上线（2026-07-17）

12 道自研生活场景单选题（Baumrind 四型理论），规则计分得出主导/次要教养风格，结果写入 `ai_user_profile` 后 AI 对话个性化即刻生效。题库全文、计分规则、合规红线、API 契约详见 [family-meeting/assessment-parenting-style.md](family-meeting/assessment-parenting-style.md)（唯一事实来源）。

- **后端**：`fm_assessment_results` 新表（V12 迁移）+ `AssessmentService`（计分/判型/traits 生成）+ `AssessmentController`（小程序提交/查询 + 管理端 2 个端点）
- **画像联动**：`UserProfileService.mergeExternalProfile()` — 外部片段按顶层键整体替换（非 deepMerge，避免复测 traits 并集混杂），同步执行；`buildProfilePromptSection` 注入"家长教养风格"段落；`isEmptyProfile` 白名单加 `parentingStyle`
- **小程序**：新分包 `subpackages/assessment`（答题页 + 结果页）；chat.vue 三处 — 冷启动引导 3→4 步（测评步可跳过）、双卡片区上方全宽横幅卡（未测/已测双态）、结果页 CTA 经 `pending_style_chat` intent 导流开聊（尊重 aiChatEnabled 审核开关）
- **管理后台**：用户列表"育儿风格"列（批量查询）+ 用户详情"育儿风格"卡片（主/副型、四型得分、测评次数）
- **清空联动**：一键清空用户数据纳入测评记录
- **合规**：对外全程"探索/测一测"措辞，结果页无分数刻度 + 免责声明，分享自愿（落地页为答题页）

**新增文件**：
- `server/sql/V12__assessment.sql`
- `server/.../web/domain/FmAssessmentResult.java`、`web/mapper/FmAssessmentResultMapper.java`、`web/model/AssessmentSubmitRequest.java`
- `server/.../service/AssessmentService.java`、`web/controller/AssessmentController.java`
- `miniapp/src/api/assessment.js`、`miniapp/src/subpackages/assessment/`（assessment.vue / result.vue / data/parenting-style.js）
- `admin/src/api/assessment.js`
- `docs/family-meeting/assessment-parenting-style.md`

**修改文件**：
- `server/.../service/UserProfileService.java` — mergeExternalProfile + prompt 注入 + 白名单
- `server/.../service/ProfileService.java` — 清空联动
- `miniapp/src/pages.json`、`miniapp/src/pages/chat/chat.vue`
- `admin/src/views/users/UserManagement.vue` — 风格列 + 详情卡片 + 清空文案

---

2026-07-17 — 养育方式测评产品评估

## 产品经理评估：父母养育方式测评（PM, 2026-07-17）

### 结论：做「养育方式自测」MVP，砍掉「亲子关系健康度」，上线卡在本次审核通过之后（不与过审版本捆绑）

### 核心论据
- 战略契合：测评结果直接写入 ai_user_profile（复用 JSON 深合并管道），解决新用户画像冷启动慢的痛点——测评是画像系统的冷启动加速器
- 增长价值：身份表达型分享（"我是权威型父母"）优于现有功利型分享奖励；但不得强制分享解锁结果（微信打击诱导分享）
- 成本低：纯规则计分 + 一次画像写入，无 AI 实时调用，约 2-3 人周

### 三条红线
1. **微信审核**：定位"育儿风格探索"，全程避免"量表/测评/诊断/健康度/心理"等临床词汇；结果无分数刻度、无病理化判断；加"非专业心理评估"免责声明；提审前先与微信客服预沟通类目归属
2. **量表版权**：不用 EMBU/PSDQ 原题（授权不明）。基于 Baumrind 四型教养理论（权威/专制/放任/忽视，理论框架无版权）自研 12-15 道生活场景题
3. **医疗边界**：砍掉"亲子关系健康度"命名与形态，结果只讲"倾向 + 可尝试的沟通方式"

### MVP 形态
- 入口分层（「我的」页太深，只做"存放处"，发现靠高流量场景）：
  - 主入口：冷启动引导孩子信息步骤后加一步**可跳过**的"1 分钟了解你的育儿风格"——精准命中画像为空的新用户
  - 高流量入口：聊天页场景卡片区加一张样式区隔的测评卡片，测完直接导流开聊
  - 存放处：「我的」页入口，用于查看历史结果/复测
  - 二期：AI 情境化推荐（聊到管教冲突且画像无风格数据时轻量提及）+ 周报 CTA；不做弹窗强推
- 题量：12-15 题单选，3-5 分钟完成
- 结果页：四型风格卡片（类型名 + 特征 + 2-3 条沟通建议）+ 自愿分享海报 + "让 AI 结合你的风格聊聊"按钮导流对话
- 数据：新增 fm_assessment_results 表（注意：月报规划也占用了 V12 编号，迁移版本号以实际开发顺序为准）；结果 JSON（parentingStyle/styleTraits）深合并写入 ai_user_profile，system prompt 注入零改动生效
- 现阶段不收费（收费掐死获客漏斗 + 触发微信更严资质审查）；远期可作会员权益（深度报告 + 季度复测对比）

### 关于"测评是一次性的、无复用价值"的对策
- 测评核心价值本就不在复用，而在漏斗前端：获客裂变 + 画像冷启动。结果沉淀进画像后，用户**每次 AI 对话都在隐性复用**测评结果
- 让结果"活"起来的三个机制（而非逼用户重测）：
  1. AI 对话中显式引用风格（"结合你偏权威型的沟通方式…"），让用户感知到测评在持续起作用
  2. 周报/月报加入"本周实际回应方式 vs 风格类型"对照，观察/对话数据持续修正风格判断，形成动态画像
  3. 季度复测对比（"3 个月前你是 X，现在更接近 Y"）——用成长叙事赋予复测正当性，放远期
- 反模式警告：不要为留存把测评做成打卡式重复任务；单次测评 + 结果长尾渗透 > 高频测评

### 优先级（对照当前 backlog）
埋点接入 → 订阅消息模板申请 → 重新提审（不加新内容）→ **测评 MVP（新 P1，先于语音输入）** → 语音输入 / 服务通知推送

### 成功指标
完成率 ≥60%、结果分享率 ≥15%、测评用户 7 日留存 +8pp、测评后首次对话转化 ≥50%；上线 30 天不达标则不扩展第二个测评

### 下一步
① 微信客服预沟通类目归属；② 5 次用户访谈验证"愿不愿意做/分享育儿风格测试"（过审等待期并行）；③ 题目初稿交有心理学背景的顾问审校措辞合规性

---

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

> 2026-12-15 变更：本节日志为历史决策记录。周报已改为「用户手动生成」，`WeeklyReportTask` 仅作为可选 Quartz 任务保留，默认不在 `sys_job` 中启用（详见 docs/project.md §8.12）。

### 内容结构
- 本周关键词
- 你关注了什么（咨询主题汇总 + 变化趋势）
- 你观察到了什么（观察记录汇总，突出闪光瞬间）
- AI 的观察（跨对话+观察的关联模式）
- 下周一个小建议

### 技术要点
- 数据源：fm_messages + fm_child_observations
- 生成：AiChatService.generateWeeklyReport() 专用 prompt
- 触发：周日 08:00 定时任务（本周有活动用户）+ 手动触发（2026-12-15 起手动为主链路，定时任务默认不启用）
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
