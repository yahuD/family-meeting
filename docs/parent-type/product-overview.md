# 父母型格 产品总纲（Product Overview）

> **定位**：父母型格产品线**唯一事实总纲**——"一页纸全景 + 逐模块细节"。CLAUDE.md 提供架构/命令视角，本文提供产品视角；冲突时**以代码为准**，本文随之更新。
> **版本**：1.0 · 2026-09-18 · 维护人：PM Alex · 读者：老板本人
> **核对基础**：本轮逐文件读码核对——`pages/index、toolbox、mine` 全文、`api/scenario|match|profile|assessment|microAction|events`、`utils/source-channel`、`pages.json`；分包 5 页与后端以 CLAUDE.md（08-18/08-20 两轮对账）及 `action-loop-prd.md`（今日 v1.2 验证）为据，未逐行重读处标 ⚠️。

---

## §0 一页纸全景

**一句话**：看见你的育儿方式，理解它，进化它。Slogan：**懂你，不定义你**（mine.vue 实码确认）。

| 维度 | 父母型格 | 家晤 |
|---|---|---|
| 用户心智 | "我是怎样的父母"（向内看自己） | "我该怎么办"（向外求答案） |
| AI 角色 | 镜子 + 教练（解读你的选择） | 咨询师（给你的问题答案） |
| 核心资产 | 风格认知 + 训练记录 + 行为轨迹 | 对话 + 观察 + 画像 + 周报 |
| 连接 | 底部 crosslink「问家晤」navigateToMiniProgram（`wx55340aa5e9d3729c/pages/chat/chat`，mine.vue）；UnionID 同一人、画像共用底层 | 我的页「育儿风格实验室」入口 |

**页面地图**（pages.json 实码）：
```
主包 3 Tab          分包 assessment            分包 match
├ 首页 index        ├ assessment（12题答题）    ├ invite-landing（伴侣承接）
│  雷达卡+场景训练   └ result（结果+海报分享）    ├ match-report（匹配报告）
│  +今晚行动+弹层+抽屉                           └ predict-partner（侧写伴侣5题）
├ 实验室 toolbox（风格穿越/预言/双人剧场 + 策略抽屉）
└ 我的 mine（风格卡+光芒图+近7天行动+伴侣条+菜单）
组件 3：app-icon / radar-chart / drawer-sheet（empty-state 已不存在，空态为各页面内联——2026-10-10 对账修正）
```

**核心循环**（今晚行动闭环上线后，2026-09-18）：
```
测评(2分钟) ──写入画像──► 今日场景训练(三选一) ──AI反馈──► 「今晚行动」卡
   ▲                         │                            │
   │                    再看一次(双视角)                  次日弹层：做了吗？
   │                    收藏策略(锦囊)                    顺/不太顺 + 一句话
   │                                                    │
   └────── 季度复测 ◄── 成长雷达(7维) ◄── 近7天轨迹 ◄────┘
                    ▲
                    └ 打卡行为注入下一次 AI 反馈（"越用越懂你"，PRD §5.2）
裂变外环：结果海报/好友卡/伴侣邀请码/公众号码（不阻塞主循环）
```

**北极星**：测评完成数 × 分享裂变率（K 因子），目标 K>0.3——** attainability 见 §5.3，结论是"现有机制达不到，0.3 是 aspirational"**。

---

## §1 用户与价值

**主画像**：3-9 岁孩子的家长（当前年龄桶仅 3-6 / 7-9），晚间自责型——白天在管教上踩了坑，带着"我是不是不对"的情绪打开产品。冷启动场景：公众号文章卡片/海报小程序码进来"测一测"。

**核心承诺（三层，频率递增）**：
| 层 | 给什么 | 频率 |
|---|---|---|
| 发现 | 2 分钟知道自己属哪种风格（历史人物化表达，不说教） | 首次/季度 |
| 训练 | 每天一个场景"被看穿"的镜子时刻 + 一个今晚就能用的话术 | 每周 2-3 次 |
| 进化 | 真实行为被看见（打卡→轨迹→AI 引用→雷达生长） | 每日 |

**调性**：内硬外软。AI 陈述事实不评判来源；品牌永远正向（用户已在自责，产品不再撒盐）。

**反模式红线（产品 + 合规双重）**：
- 不做：打卡任务化/中断惩罚/红点催促（07-17 评估红线）、强制分享解锁、学校学科方向、临床诊断感
- 对外禁词：**量表、测评、诊断、心理、健康度、测试、得分**——只用"探索/测一测/风格/占比/倾向/位置"（内部命名不受限）
- 结果页必须保留免责声明；忽视型文案永远温暖非病理（"从容放手型"）

---

## §2 逐模块详解

> 每模块统一结构：**老板速答 → 入口 → 流程 → 状态机/边界态 → 文件 → API → 数据 → AI 行为 → 已知坑**。

### 2.1 风格测评（12 题）

**老板速答**：12 道四选一生活场景题，纯规则计分（零 AI 调用），出主导/次要风格；结果写 `ai_user_profile.parentingStyle`，两端 AI 即刻个性化。数据在 `fm_assessment_results`（每次一行保历史）。

- **入口**：首页未测评空态「开始探索」→ 分包答题；我的页「重新评估」；invite-landing B 侧首测；分享落地（`?from=share` 到答题页，结果私有不直达）。
- **流程**：答 12 题 → `POST /v1/assessments`（前端只传每题命中的 style，后端计分）→ result.vue 渲染。
- **计分**（`AssessmentService`）：每题 1 分入对应型；均衡特判（最高≤4 且并列→`mixed`）；并列优先 威>放>专>忽；副型=差距≤1；不造组合名。
- **结果表达**：五型友好名（温暖引路/规则掌舵/自由暖阳/从容放手/灵活切换）+ **历史人物皮肤**（东坡型·豁达引路人/诸葛型·秩序守护者/太白型·自由陪伴者/阳明型·觉察放手者/鲁班型·巧手应变者，mine.vue `figureTitle` + `figure-1..5.jpg`）。⚠️ `assessment-parenting-style.md` §5 仍是 emoji 版描述，人物化是其后的升级，文档未回写。
- **画像联动**：`mergeExternalProfile()` **顶层键整体替换**（防复测 traits 并集混杂）、同步执行；traits 规则含 Q5/Q6/Q12 信号题，忽视型不出负面短语。
- **数据表**：`fm_assessment_results`（V12）。**API**：POST /v1/assessments、GET /v1/assessments/latest（未测 data=null）、GET /v1/assessments/oracle（复用本 api 文件，属 2.5 预言）。
- **已知坑**：改题/映射/计分必升 `ASSESSMENT_VERSION`；"犹豫题"设计**从未实现**——参赛材料别写。

### 2.2 今日场景训练（核心引擎）

**老板速答**：每天一张按孩子年龄桶抽的场景卡，三选一 → AI 实时反馈（镜子）。这是全产品 DAU 锚点。数据在 `fm_scenario_records`。

- **入口**：首页唯一主区（已测评态）。
- **流程（index.vue 实码）**：`GET /today?childAge&exclude` → 选 A/B/C（选中即锁定其余置灰）→ `POST /{id}/choice`（传 choiceIndex+childAge）→ `GET /{id}/feedback?recordId` → 反馈卡渲染。
- **反馈卡结构（实码，比旧文档细）**：第一层 情绪拥抱一句话（summary）；第二层 **「今晚就能用」microAction 高亮卡**（indigo 渐变 #4A6CF7→#6366F1，与今日行动 butter 卡**是两张卡、两种颜色**——microAction 从 `feedback_detail` JSON 解析容错）；展开区仅 3 块（情景分析/风格观察/本周小挑战，**没有 alternative 块**，与 v1.2 勘误"prompt 已无 alternative"一致）；底部 [换个场景][收藏策略]；再看一次入口；completion-hint「今日训练完成 + 查看本周回顾」。
- **边界态**：未测评→空态卡；`getLatestAssessment` 抛错→**离线体验模式**（hasAssessment=true + 4 选 mock 场景 + 纯本地 mock 反馈，不落库、禁收藏"离线场景暂不能收藏"）；换场景日限 3 次（本地 `pt_refresh_{date}`，抽屉"再来一题"同样消耗）；反馈失败→本地 mock 反馈兜底。
- **数据表**：`fm_scenario_records`（feedback_summary + feedback_detail JSON + age_bucket）。
- **已知坑**：`submitChoice` 必须传 childAge（漏传→8 岁落 3-6 桶，视角说错年龄）；题库 24 条（6 类×2 桶×2），8-24 天枯竭是内容侧天花板，赛前不动（§6）。

### 2.3 再看一次（双视角，08-17 上线）

**老板速答**：同一选择换理论视角重读（发展=皮亚杰"孩子怎么想" / 沟通=PET·NVC"我怎么说"），或换选择看平行宇宙。即时生成不落库。

- **位置**：首页反馈卡底部 rethink 面板，双 tab。
- **换视角**：`POST /{id}/perspective {developmental|communicative}` → `{perspective, insight, microAction}`（microAction 显示为"试试这么说"mint 块）；懒加载，点哪个拉哪个；失败/空→前端固定文案"换个角度看，也许会有新的发现。"
- **换选择**：`POST /{id}/what-if {alternativeOption}` → `{alternativeOutcome, keyInsight, styleComparison}`，失败→本地兜底句。
- **缓存**：`scenario:perspective:{sid}:{opt}:{persp}`、`scenario:whatif:{sid}:{opt}:{alt}`——**跨用户共享 7 天**，故禁止注入用户级数据（行动数据只进主反馈）。
- **已知坑**：年龄阶段取场景库 `scene.ageBucket` 非落库值；边界视角（正面管教）在 P1+ 清单未做。

### 2.4 策略收藏（锦囊）

**老板速答**：把 AI 反馈存成按 6 类归置的策略卡，可标"已尝试"。数据在 `fm_strategy_collections`，展示在实验室策略抽屉。

- **入口**：首页反馈卡 [收藏策略]（离线保护，见 2.2）；查看=实验室右上「我的策略 N」→ 55vh 底部抽屉。
- **抽屉（toolbox 实码）**：固定头（标题+计数+分类横滑带 `(count)`）；**"本周待尝试"清单**=未尝试策略的前 5 条 microAction||summary；列表排序未尝试优先、再按日期倒序；卡片双行极简（场景标题 + 行动句）；[标记已尝试] toggle；空态带"示例"策略卡预览。
- **数据**：`POST /collect`（strategyContent 为 JSON **字符串**）；`GET /collections`；`POST /collections/{id}/tried?tried=true|false`（toggle 真实落库，2026-10-10 起）。
- **已知坑**：① ~~`markTried` 的 catch 分支也 toggle + 报成功 toast~~ 已修——PRD v1.3（10-08）修 catch 假成功；2026-10-10 又修"取消已尝试假成功"（原 SQL 恒置 1，现传目标值落库，雷达 tried 口径可回退）；② 收藏 JSON 里仍带 `alternative: ''` 冗余键（无害）。

### 2.5 风格实验室（toolbox 三实验）

**老板速答**：训练层的三个变体——穿越（历史场景换选择）、预言（一年后你会遇到什么）、剧场（和已匹配伴侣同场景对比）。全部 AI 生成 + 本地模板兜底。

| 实验 | 流程 | API / 缓存 | 边界态 |
|---|---|---|---|
| 穿越 | 历史场景列表（`GET /scenarios/history?limit=20`）→ 选一个 → "换一种风格试试看" → what-if 结果三段 | 同 2.3 what-if | 无记录→空态导首页训练；**alt 选项文案硬编码通用三句**，非题库原文（坑） |
| 预言 | 孩子年龄（多孩先选/单孩 2-12 选择器存 `pt_oracle_child_age`）→ 4 段卡（context/advantage/challenge/preparation） | `GET /assessments/oracle`；Redis `style_oracle:{userId}:{primaryStyle}:{childAge}` 7 天 | 未测评→空态；API 失败→本地模板**按字段合并**；"换一个孩子"入口；loading 默认 true 的老 bug 已修（08-14） |
| 剧场 | 6 内置场景（id=类别，与后端 `DUET_SCENE_TEMPLATES` 对齐）选 A/B/C → 你 vs 伴侣（预测）对比 + 差异分析 + 协作策略 | `POST /match/duet-scenario`（整场景 6 参数上送）；缓存 `duet:scene:{A}:{B}:{sid}:{choice}` 30 天 | 未匹配→空态"去邀请伴侣"；AI 失败→场景自带 `partnerDefault` 文案兜底；[分享给伴侣]真实转发（专属分享标题）；换一个=随机不重复 |

**已知坑**：预言的多孩差异化靠 prompt 把年龄设为核心变量（08-14 强化）；剧场 prompt 禁输出风格标签与选项编号、`partnerLikelyChoice` 为完整自然句（后端不拼前缀）。

### 2.6 今晚行动 · 微行动闭环（今日上线，PRD `action-loop-prd.md`）

**老板速答**：每次训练生成一条"今晚就能用的动作"，次日两按钮回收"做了没/孩子接得顺不顺"。这是产品从知识型转行为型的第一块砖，也是雷达"行动转化"和 AI 反哺的数据源。数据在 `fm_micro_actions`。

- **生成**：训练成功且 `microAction` 非空 → `createFromFeedback` 事务内建行（**失败吞掉不回滚**，v1.2 勘误 1）；快照存 `action_text`。
- **首页行动卡**：优先级=昨日待回 > 今日 pending 第一条；butter 虚线卡 + 近 7 天 dot strip（done 实心rose/not_done 空心/missed 灰/pending pulse/empty 淡）+ streak"连着 N 天有行动" + [顺手回一下]（仅昨日条）+ [稍后再说]（`ma_dismiss_{date}` 当日不再显）。
- **弹层**：每日一次（`ma_sheet_seen_{date}`）、逐条 ≤3；ask[做了/没做]→做了进 reaction[顺/不太顺]+可选一句话（≤200 字，msgSecCheckAsync）；40901 已反馈→静默前进；失败 toast"没保存上，稍后再试一次"；"先不回了"关。
- **反哺 AI**：`buildRecentBehaviorSection()` 近 7 天已打卡事实（≤5 条）注入主反馈 prompt（片段见 PRD §5.2）；what-if/perspective **不注入**（跨用户缓存）。
- **API**：`GET /scenarios/micro-actions/pending`→{enabled, todayActions[], yesterdayUncheckin[]}；`POST /{id}/checkin`→{ok, trajectory}；`GET /trajectory?days=3|7`。全部 silent 请求，失败整体静默。
- **雷达**：配置 `familymeeting.radar.actionConversion`——默认 `tried`（与上线前口径一致）；经老板确认累计 ≥20 次打卡后切 `checkin_first`（近 28 天 done÷(done+not_done+missed)×10，分母 0 自动回退 tried）；改配置免发版可回滚。
- **埋点**：micro_action_show / sheet_show / checkin_submit（§5）。
- **边界态**：开关 `familymeeting.microAction.enabled=false` → 后端不建行 + pending 返回 enabled=false → 前端卡/弹层/我的页行全隐；mock 场景不生成；旧版前端无感。
- **已知坑**：microAction 空率（空则不生成，SQL 监控）；`missed` 不落库、纯查询派生。

### 2.7 双人匹配（传播引擎）

**老板速答**：A 出邀请码 → B 测评 → 服务端自动匹配 + AI 兼容性报告。清缓存不丢关系（服务端真相）。数据在 `fm_match_records`。

- **正向链**：结果页/我的页 [邀请伴侣] → `POST /match/invite-code`（有 pending **复用**不新建，toast"已为你复用邀请码"）→ 弹窗复制码 → B 首页"收到伴侣邀请？"modal 输入（自动 toUpperCase）→ `invite-landing?inviteCode`（文案"你的伴侣刚完成了评估…"）→ B 测评 → 提交即 `acceptMatch` 自动绑定 → `GET /match/report/{id}`。
- **快捷路径**：B 已测评 → landing 页"立即匹配"跳过重做；独立用户后期 `POST /match/bind/{code}`。
- **侧写伴侣（predict-partner）**：我的页菜单「侧写伴侣·5 题预测 TA 的风格」→ 凭印象答 5 题 `POST /match/predict-partner` → [确认并邀请] `POST /match/confirm-prediction`（生成邀请码→激活 pending 匹配，08-18 从死函数接线成活）。⚠️ 页面细节未读码。
- **状态机**：`GET /match/my-status` → matched / pending_sent / none（+本地兜底 pending_received）；我的页伴侣条四态、首页邀请入口仅 `status!=matched` 显示；剧场解锁条件=matched。
- **数据表**：`fm_match_records`（邀请码/双方风格/AI 报告/状态/updated_at）。
- **已知坑**：`pending_received`（B 输入码未测）仅本地缓存——清缓存后该提示消失但 B 测完仍自动挂上；未测评用户 `getUserStyle()`="unknown"，所有可见 label 必须走 `styleLabel()`→"未测评"（08-20 修过管理端漏网）；匹配报告的"保存报告到相册"按钮已移除。

### 2.8 成长雷达（7 维太阳光芒图）

**老板速答**：把评估/训练/收藏/行动/匹配聚合成一张"我长大了"的全景图；后端一个聚合端点，前端两处展示。

- **展示位**：首页顶部（mini 态，点 `@expand` 展开 compact 态）；我的页（compact + 内嵌"近 7 天行动"只读行：点条+`X/Y`，`totalCount>0` 才显示、点击不跳、失败静默——v1.1 §7.5 老板拍板"进我的页"的最小形态）；管理端 RadarDebug 页。
- **维度与公式**：见 CLAUDE.md 表；本轮变化=行动转化新增 `checkin_first` 真实打卡口径（配置切换，默认仍 `tried`，切换条件见 PRD §7.4）。
- **跳转（DIM_ROUTES）**：风格觉察→结果页；策略沉淀/行动转化→实验室；伴侣共鸣→我的页；场景实践/情绪智慧/边界建立→不跳。
- **数据**：`GET /v1/profile/radar`→`{dimensions{7}, avatarUrl, hasAssessment, ...}`；未测评返回空态由前端 `v-if` 控制。
- **已知坑**：中心头像可换（chooseAvatar→updateProfile）；训练维度用近 4 周滚动平均（防周一萎缩）；首页抽屉 6 类高亮**必须用 weekly-summary 的 categoryBreakdown**，08-14 曾误用雷达维度致 5/6 类恒不亮。

### 2.9 分享裂变

**老板速答**：三个出口——好友卡、朋友圈、小红书海报（带归因码）。分享全自愿。

- **好友/朋友圈**：各页 onShareAppMessage/onShareTimeline 默认卡（首页/实验室/我的/剧场专属标题）。
- **小红书海报**（result.vue）：canvas 3:4——封面钩子「测一测 你是哪种育儿风格」+ 风格 tagline + 历史人物头像 drawImage + 居中布局；流程"生成→预览→确认保存"，单入口；底部小程序码 60px。⚠️ 依 CLAUDE.md 08-19/20 已验证描述。
- **归因码**：`GET /v1/assessments/poster-qrcode?scene=X`（getUnlimited，Redis 缓存 key `poster:v2`，30 天）；scene=poster 默认 / `bd_xxx`/`pub_xxx` 每号一码；落地页=tabBar 首页（08-20 从分包页修正，否则无底栏）。
- **合规**：无诱导分享文案；不得强制分享解锁。

### 2.10 公众号合作归因

**老板速答**：号主挂我们的码/卡片带粉，`source_channel` 记来源，管理端出每号数据。

- **捕获（source-channel.js）**：App.onLaunch + index.vue onLoad/onShow 双覆盖冷/热启动；**scene 优先、ref 兜底**；`^[A-Za-z0-9_-]{1,32}$` 校验；storage `source_channel`，新码重置已上报标记。
- **上报**：登录接口携带（新用户写入/老用户不覆盖）+ 已登录扫码缺口走 `POST /v1/partners/attribution`（`reportPendingSourceChannel`，幂等、request 层 ensureLogin 双保险）。后端 COALESCE 补写 `fm_users.source_channel`。
- **管理端**：公众号合作页——号主 CRUD（自动分配 bd_/pub_ 码）、每号注册+测评统计、专属码下载、启停。

### 2.11 冷启动与引导

**老板速答**：无多步向导（家晤才有）；父母型格的冷启动=一张空态卡 + 2 分钟测评 + 结果页双 CTA，前 7 分钟"被教育"不被解释。

- **链路**：扫码/分享落地（归因捕获）→ 静默登录 → 首页空态「发现你的育儿风格」→ 答题 → 结果页（[试试我的风格]+[邀请伴侣]+分享）→ 首页首练 → 今晚行动卡 → 次日弹层。
- **孩子信息**：无独立录入页——预言用 `pt_oracle_child_age` 本地年龄；家晤侧 `fm_child_profiles`（UnionID 同人共享）供 childAge 默认值 `userStore.defaultChild?.age`。⚠️ 多孩管理在父母型格无入口（仅家晤 child-profile 页）。
- **已知边界**：`aiChatEnabled`（审核模式）是家晤侧开关，父母型格无聊天故不受影响。

---

## §3 跨模块机制

**双端区分**：`fm_users.app_source`（jiawu / parent_type）+ `WX_PARENT_TYPE_APPID/SECRET` 环境变量 + `WechatService.getAccessToken(appSource)` 分 token。
**UnionID**：开放平台已绑定；老用户 fetchProfile 检测缺失→静默重登补全（1h 冷却）；合并兜底=管理端人工合并（未建）。

**sys_config 全清单（父母型格相关）**：
| key | 默认 | 消费方 |
|---|---|---|
| familymeeting.chat.model / apiKey / apiUrl | Ark | 全部 AI 调用（优先 sys_config，fallback aiConfig——08-14 教训） |
| familymeeting.microAction.enabled | true | 行动闭环总开关（关=全静默） |
| familymeeting.radar.actionConversion | tried | 雷达行动转化数据源：tried / checkin_first（分母 0 回退 tried） |
| familymeeting.chat.dailyLimit / maxContextMessages / share.rewardCount | 2 / 20 / 5 | 家晤侧（父母型格无聊天配额） |

**Redis 缓存键总表**：
| key 模式 | TTL | 作用域 | 出处 |
|---|---|---|---|
| scenario:perspective:{sid}:{opt}:{p} | 7d | 跨用户共享 | 再看一次 |
| scenario:whatif:{sid}:{opt}:{alt} | 7d | 跨用户共享 | 换选择 |
| style_oracle:{userId}:{primaryStyle}:{childAge} | 7d | 用户级 | 预言 |
| duet:scene:{A}:{B}:{sid}:{choice} | 30d | 风格组合级 | 剧场 |
| style_diary:{userId}:{weekStart} | 至周日 | 用户级 | 日记（仅后端） |
| poster:v2 系 | 30d | 码级 | 归因码 |

**规则**：用户级/画像相关内容永不进跨用户缓存（行动注入只做主反馈即此因）。
**限流**：换场景 3 次/日（**纯本地 storage，清缓存重置**——防薅不是目的，记此坑）；弹层 1 次/日；埋点批 20 条/500ms fire-and-forget（永不 toast）。

---

## §4 数据模型（父母型格写入/消费视角）

| 表 | 写入方 | 消费方 |
|---|---|---|
| fm_users | 登录（+source_channel 归因、app_source） | 全端 |
| fm_child_profiles | 家晤侧录入 | 父母型格读 defaultChild.childAge（预言/场景分桶） |
| fm_assessment_results | POST /assessments（每次一行） | latest/结果页/雷达·风格觉察/管理端评估总览/预言 |
| fm_scenario_records | POST /{id}/choice | history/what-if/perspective 定位/周统计/雷达 |
| fm_strategy_collections | POST /collect、tried toggle | 锦囊抽屉/周统计/雷达（回退口径） |
| **fm_micro_actions**（V24） | choice 事务内（吞错）+ checkin | 行动卡/弹层/轨迹/近 7 天行动行/雷达 checkin_first/prompt 注入 |
| **fm_user_events**（V24） | POST /common/events | 北极星 SQL 直查（无管理端页，红线） |
| fm_match_records | invite-code/accept/bind/confirm-prediction | my-status/报告/雷达·伴侣共鸣/剧场解锁/管理端 |
| fm_style_diary | @Async 日记生成 | 管理端（小程序不消费） |
| ai_user_profile | 测评 merge + 家晤对话提取 | 两端 AI prompt |
| fm_partner_sources | 管理端 | 归因映射/合作统计 |

一键清空：对话/观察/周报/画像/孩子资料/**测评/训练/收藏/匹配/行动/事件**均纳入（新增表上线时同步过）。

---

## §5 指标体系

**北极星**：测评完成数 × 分享裂变率（2026-08-21 三方验证定）。K = i（人均有效邀请）× c（每邀请转化率）。

### 5.1 埋点事件（fm_user_events，今日已上线可查）
`app_open` / `assessment_complete`(primary_style,is_retest) / `result_share`(channel) / `micro_action_show` / `micro_action_sheet_show` / `micro_action_checkin_submit` / `match_invite` / `scenario_training_complete`(category)——8 类。

**落库通道（2026-10-08 起双轨）**：`assessment_complete`、`match_invite` 由**服务端兜底落库**（`ServerEventRecorder`，分别在 AssessmentService.submit / MatchService.generateInviteCode 内，前端上报已移除防双计——旧版小程序与新 JAR 并存窗口期可能双计，统计时按 user_id+event+日期去重）；其余事件仍走前端旁路端点（`events.js` → `POST /v1/common/events`）。`scenario_training_complete` 仅真实落库的训练计入（离线 mock 不计）。

### 5.2 SQL 直查示例
```sql
-- 分享裂变率分子（去重）
SELECT COUNT(DISTINCT user_id) FROM fm_user_events WHERE event='result_share' AND created_at>='2026-09-18';
-- 测后 7 日回访率
SELECT COUNT(DISTINCT a.user_id) / b.total
FROM fm_user_events a JOIN (SELECT user_id FROM fm_user_events WHERE event='assessment_complete') t
  ON a.user_id=t.user_id AND a.event='app_open'
  AND a.created_at BETWEEN t.ts AND t.ts+INTERVAL 7 DAY, (SELECT COUNT(DISTINCT user_id) total FROM fm_user_events WHERE event='assessment_complete') b;
-- 次日打卡完成率
SELECT SUM(status!='pending')/COUNT(*) FROM fm_micro_actions WHERE created_at>=CURDATE()-INTERVAL 3 DAY AND created_at<CURDATE();
```

### 5.3 北极星 K>0.3 可达性分析（2026-09-18，老板点名评估）

**结论先行：以当前三条裂变链的结构，K>0.3 不可达；0.3 是"全杠杆拉满"的 stretch 线，不应作为预期，更不应写进参赛承诺。** 判断置信度：高（结构性），数值区间：低（无任何实测样本）。

- **结构拆解**（K = i × c）：
| 链 | i（人均发出有效邀请） | c（邀请→完成测评） | 链 K 估计 | 依据 |
|---|---|---|---|---|
| 伴侣邀请码 | 15-25%（结果页/我的页双 CTA 驱动，动机=互补/冲突好奇心，全链最强） | 20-40%（受邀者是亲密关系人，完成动机远高于陌生人） | 0.03-0.10 | 07-17 指标目标"分享率≥15%"+ 匹配为强理由转发 |
| 自我表达海报（朋友圈/小红书） | 10-15% | **<1%**（08-21 自家验证：陌生渠道搜一搜/笔记完成率 <1%） | 0.001-0.002 | memo 08-21 |
| 公众号号主卡片 | 非 K——渠道分发，不进入用户对用户的 K 公式 | — | 计入分子"测评完成数" | hook-tools §2 |
- **为什么 0.3 够不着**：K>0.3 意味着每 10 个测评用户至少再带 3 个新用户且可多代传递。本品的最强链（伴侣）天然**链深≈1**（一个人的伴侣只有一个），海报链 c 被平台冷流量特性钉死。<1%。要摸到 0.3 需 i≥50% 且 c≥60%，或出现"行动轨迹/报告"这类带社交货币的多层转发——后者正是被冻结/延后的赛后项。
- **务实口径**：① 参赛材料写 **K>0 且给出伴侣链实测转化**（哪怕 n 很小），比承诺 0.3 可信得多；② 北极星的绝对值贡献主要来自**测评完成数**（分子=渠道分发+裂变），K 是乘数不是引擎——与 08-21"唯一高转化链路是已测用户社交推荐"一致；③ 若赛后真拉 K，优先序=定位查询降门槛（i↑）→ 轨迹/报告分享卡（多层化）→ confirm-prediction 双边确认（c↑）。
- **可证伪条件**：埋点上线满 2 周后若实测 c（好友卡→完成）>25%，上述估计需上修，届时重议。

### 5.4 三个必补数据（competition-facts，评审"实用性"权重最高）
| 数据 | 目标 | 现状（09-18） | 动作 |
|---|---|---|---|
| 测评完成率 | ≥60% | 埋点今日才有 | 本周投放拉量，SQL 周报 |
| 结果分享率 | ≥15% | 同上 | 同上 |
| 测后对话转化/7 日留存 | — | 同上 | app_open×assessment_complete 关联 |

**红色提醒：数据积累需 4-6 周，距 10-17 仅 4 周——埋点必须随今晚构建立即部署生产并开闸拉量，每晚一天=样本少一天，此项不可逆。**

---

## §6 历史与边界

**已下线编年**：
| 日期 | 项 | 原因 | 残留 |
|---|---|---|---|
| 08-17/18 | 风格日记前端（toolbox 双 Tab） | 长文没人看（内部验证"父母不看长文"） | 后端 diaryText/管理端全保留 |
| 08-18 | 挑战/打卡全链路（家晤） | 伪需求，V20 删表 | — |
| 08-18 | 语音输入（两端） | 假 STT，删 Controller/Service | 真 STT 需重做 |
| 08-18 | TestController / dev-login | 安全/串号 | — |
| 08-18 | 匹配报告"保存报告"本地按钮 | 伪功能 | — |
| 09-18 | what-if 的 `alternative` 反馈块 | prompt 结构已无该字段 | 收藏 JSON 冗余键 |

**冻结项**：风格定位查询/陪伴账本/情绪日历三选一（09-18 裁决，解冻条件见 hook-tools）；家晤零主动投入。
**文档债（对账清单）**：`scenario-style-diary.md` 整篇重写待排（横幅已挂）；`assessment-parenting-style.md` §5 补历史人物版；本总纲 §2.1/2.7/2.9/2.11 标 ⚠️ 的分包页面细节待下轮读码收口；memo.md 补 09-18 条目（行动闭环上线 + 本总纲）。
**赛后候选**（不进 10-17 范围）：题库 24→48+10-12 岁桶、订阅消息召回、轨迹分享卡、边界视角、收藏联动视角、checkin 数据喂家晤画像、风格地图国民报告、markTried 假成功修复、换场景本地限额改服务端。
**闭环盘点（2026-10-10）**：全链对账完成，P0×3（markTried 取消假成功[区别于上面那条 v1.3 已修的 catch 分支]/predict-partner 假报告/invite-landing 验证失败放行）+ 一行 app_open 补 prop，P1×6——完整断点与裁决见 `.scratch/parent-type-loop-audit/`（spec + 9 tickets）。

**维护规则**：父母型格任何功能增删改，PRD/勘误 → 更新本总纲对应模块节 → 必要时同步 CLAUDE.md 摘要行。本文件是"产品心智地图"，CLAUDE.md 是"工程地图"，两者以代码为共同上游。
