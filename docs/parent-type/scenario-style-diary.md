# 场景训练与风格日记

> 上线日期：2026-07-29 · 负责模块：父母型格工具箱页 `pages/toolbox/toolbox` + 后端 `/v1/scenarios/*`
>
> ⚠️ **文档状态对账（2026-09-18）**：第 2.2 / 5.1 / 5.2 / 5.3 节描述的「我的策略 + 风格日记」双 Tab 结构已过时——`toolbox.vue` 于 2026-08-17 重构为「风格实验室」（风格穿越/风格预言/双人剧场 + 策略抽屉），风格日记前端展示于 2026-08-18 下线（后端 diaryText 生成/持久化/管理端保留）。第 3-4、6 节（场景库/API 契约/数据表）仍然有效。**整篇重写列为大改事项，另行安排，本次仅挂状态横幅。**

## 1. 产品背景

「场景训练」是父母型格小程序的核心差异化功能：将 Baumrind 四型教养理论落地到 24 个日常生活场景中，让用户在实际选择中觉察自己的育儿风格，而非抽象答题。每周将训练数据汇总为 AI 叙事的「风格日记」，提供有温度、有洞察的成长回顾。

**核心价值排序**：风格觉察 > 策略沉淀 > 行为改变 > 社交分享。

**产品定位**：训练工具箱——像一个"育儿健身房"，每天练一个场景，每周看一份日记。

## 2. 用户流程

```
首页场景卡片 → 阅读场景描述 → 选择 A/B/C 选项
    → AI 分析反馈（一句话总结 + 结构详情）
    → 收藏策略 → 按类别归入"我的策略"库
    → 每周汇总 → AI 生成"风格日记"叙事
```

### 2.1 场景训练

1. **入口**：首页"今日场景"卡片，展示一个随机育儿场景（标题 + 情境描述）
2. **做选择**：A/B/C 三个选项，分别对应不同的教养风格倾向
3. **AI 反馈**：提交后 AI 返回：
   - `summary`：一句话总结（如"你倾向于先共情再给选择——这是权威型风格的典型反应"）
   - `detail`：JSON 对象（analysis 情景分析 / alternative 换个方式 / styleInsight 风格观察 / weeklyChallenge 本周小挑战）
4. **收藏策略**：用户可将 AI 反馈收藏到"我的策略"库，按 6 大类别整理
5. **标记已尝试**：收藏的策略可标记"已尝试"，帮助追踪实践情况
6. **换个角度（多视角）**：反馈卡底部「再看一次」面板——发展视角（皮亚杰，孩子现在怎么想）/ 沟通视角（PET/NVC，我该怎么开口），或换个选择看平行宇宙（复用风格穿越）。详见 [multi-perspective.md](multi-perspective.md)

### 2.2 风格日记

1. **入口**：工具箱页 → "风格日记" Tab
2. **汇聚逻辑**：每周一 ~ 今日的场景训练记录 + 收藏统计
3. **双路径渲染**：
   - **AI 叙事（优先）**：AI 生成一段温暖的、书信式的本周育儿风格叙事
   - **统计卡片（回退）**：当 AI 叙事生成失败时，展示结构化统计数据
4. **空态**：本周无训练数据时，展示引导文案引导用户去首页做场景训练

## 3. 场景库

### 3.1 分类体系（6 类）

| 类别 Key | 中文名 | 说明 |
|----------|--------|------|
| emotion | 情绪冲突 | 孩子发脾气、哭闹、情绪失控场景 |
| rule | 规则执行 | 约定的边界被挑战（平板时间、超市买玩具等） |
| study | 学习习惯 | 作业磨蹭、成绩波动、兴趣班坚持 |
| habit | 生活习惯 | 挑食、作息、自理能力 |
| social | 社交冲突 | 与同伴争抢、被欺负、分享困难 |
| independence | 自主独立 | 孩子要求自己做决定、拒绝帮助 |

### 3.2 年龄桶

| 桶 | 覆盖年龄 |
|----|----------|
| 3-6 | 3~6 岁（学前期） |
| 7-9 | 7~9 岁（小学低年级） |

### 3.3 题库规模

24 条场景 = 6 类别 × 2 年龄桶 × 2 条/桶

### 3.4 场景展示逻辑

- 按用户孩子年龄匹配对应桶
- 随机选取，排除本周已做过的场景（`exclude` 参数）
- 同一场景不重复出现直到该桶全部完成（可循环）

## 4. 风格日记 API

### 4.1 数据来源

`GET /v1/scenarios/weekly-summary` → 无需参数，从 JWT 自动获取 userId

### 4.2 返回结构

```json
{
  "weekStart": "2026-07-27",
  "weekEnd": "2026-07-29",
  "totalScenes": 3,
  "totalCollections": 2,
  "triedStrategies": 1,
  "categoryBreakdown": {
    "emotion": 1,
    "rule": 1,
    "study": 1
  },
  "latestFeedback": {
    "scenarioTitle": "孩子生气摔玩具",
    "summary": "你倾向于先共情再给选择——这是权威型的典型反应",
    "completedAt": "2026-07-29 10:30:00"
  },
  "diaryText": "#情绪觉察 #温和坚定\n\n亲爱的小树妈妈：\n\n本周你完成了3次场景训练..."
}
```

### 4.3 字段说明

| 字段 | 类型 | 说明 |
|------|------|------|
| weekStart / weekEnd | String | 本周一 ~ 今天的日期范围 |
| totalScenes | int | 本周完成的场景训练次数 |
| totalCollections | int | 累计收藏策略数（非仅本周） |
| triedStrategies | long | 已标记"已尝试"的策略数 |
| categoryBreakdown | Map | 本周训练按类别分布 |
| latestFeedback | Object | 最近一次训练的反馈摘要 |
| diaryText | String | AI 生成的风格日记叙事（可能为 null） |

### 4.4 AI 叙事生成策略

| 项目 | 说明 |
|------|------|
| 触发条件 | `totalScenes > 0`（有本周训练记录即生成） |
| 缓存优先 | Redis Key: `style_diary:{userId}:{weekStart}` |
| TTL | 缓存至本周日 23:59:59，下周自动失效 |
| 生成模型 | 使用 AI 配置（`aiConfig.getModel()`） |
| 格式要求 | 第一行为 `#tag1 #tag2` 格式的关键词，后续为温暖书信体叙事 |
| 降级策略 | AI 调用失败 → diaryText 返回 null → 前端展示统计卡片回退 |

### 4.5 Redis 缓存键

| 常量 | 值 | 说明 |
|------|-----|------|
| `CacheConstants.STYLE_DIARY_KEY` | `style_diary:` | 风格日记缓存前缀 |

## 5. 前端实现

### 5.1 页面结构

`parent-type/src/pages/toolbox/toolbox.vue` — 工具箱页面，单文件包含两个 Tab：

| Tab | 内容 | 数据来源 |
|-----|------|----------|
| 我的策略 | 收藏策略列表 + 类别筛选 | `GET /v1/scenarios/collections` |
| 风格日记 | 双路径渲染 | `GET /v1/scenarios/weekly-summary` |

### 5.2 渲染路径决策树

```
weekly-summary 返回 → totalScenes > 0?
  ├─ No → 空态（引导文案 + 插画）
  └─ Yes → diaryData.diaryText 存在?
       ├─ Yes → AI 叙事日记（关键词 + 叙事正文 + 反馈摘要）
       └─ No  → 统计卡片（核心数据 + 类别分布 + 反馈摘要）
```

### 5.3 数据刷新时机

- Tab 切换到"风格日记"时（`watch(activeTab)`）
- `onShow` 时如果当前 activeTab === 'diary'
- "我的策略"Tab：`onMounted` + `onShow` 时刷新

### 5.4 类别中文映射

```javascript
const labels = {
  emotion: '情绪冲突',
  rule: '规则执行',
  study: '学习习惯',
  habit: '生活习惯',
  social: '社交冲突',
  independence: '自主独立',
  general: '通用'
}
```

### 5.5 iOS 日期兼容性

`formatDate()` 函数使用 `dateStr.replace(/-/g, '/')` 将 "yyyy-MM-dd HH:mm:ss" 转换为 iOS Safari 支持的 "yyyy/MM/dd HH:mm:ss" 格式。

### 5.6 跨小程序跳转

底部 crosslink "有具体的育儿困惑？随时问你的专属教练" → 跳转家晤小程序聊天页（AppID: `wx55340aa5e9d3729c`，路径: `/pages/chat/chat`）

## 6. 数据表

### 6.1 fm_scenario_records

场景训练记录（每次提交一行）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| user_id | bigint | 用户 ID |
| scenario_id | varchar | 场景 ID（如 emotion_3_6_01） |
| scenario_title | varchar | 场景标题 |
| scenario_category | varchar | 场景类别 |
| selected_option | int | 选择的选项（0=A, 1=B, 2=C） |
| feedback_summary | text | AI 反馈一句话总结 |
| feedback_detail | text | AI 反馈详细信息（JSON） |
| age_bucket | varchar | 年龄桶（3-6 / 7-9） |
| created_at | datetime | 创建时间 |

### 6.2 fm_strategy_collections

策略收藏

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| user_id | bigint | 用户 ID |
| scenario_record_id | bigint | 关联的场景记录 ID |
| strategy_title | varchar | 策略标题 |
| strategy_content | text | 策略内容（JSON） |
| category | varchar | 类别 |
| tried | int | 是否已尝试（0/1） |
| created_at | datetime | 创建时间 |

## 7. 后端关键文件

| 文件 | 关键方法/说明 |
|------|--------------|
| `ScenarioService.java` | `getTodaysScene()` — 获取今日场景（按年龄桶 + 排除已做） |
| | `submitChoice()` — 提交选择 → AI 反馈 → 落库 |
| | `getFeedback()` — 查询反馈（轮询用） |
| | `collectStrategy()` — 收藏策略 |
| | `getCollections()` — 获取收藏列表（支持按类别筛选） |
| | `markTried()` — 标记策略已尝试（toggle） |
| | `getWeeklySummary()` — 汇总本周训练数据 + 生成 AI 叙事 |
| | `generateDiaryEntry()` — 缓存优先的 AI 叙事生成 |
| | `callAiForDiary()` — 调用 AI API 生成风格日记 |
| | `parseAiFeedback()` — 解析 AI 反馈（第一行 → summary，剩余 → JSON detail） |
| `ScenarioController.java` | `/v1/scenarios/today` — 获取今日场景 |
| | `/v1/scenarios/{id}/choice` — 提交选择 |
| | `/v1/scenarios/{id}/feedback` — 查询反馈 |
| | `/v1/scenarios/collect` — 收藏策略 |
| | `/v1/scenarios/collections` — 收藏列表 |
| | `/v1/scenarios/collections/{id}/tried` — 标记已尝试 |
| | `/v1/scenarios/weekly-summary` — 风格日记汇总 |
| `CacheConstants.java` | `STYLE_DIARY_KEY = "style_diary:"` |

## 8. 前端关键文件

| 文件 | 说明 |
|------|------|
| `parent-type/src/pages/toolbox/toolbox.vue` | 工具箱页面（"我的策略" + "风格日记"双 Tab） |
| `parent-type/src/api/scenario.js` | 6 个 API 函数封装 |
| `parent-type/src/pages.json` | Tab Bar 配置（底部导航：首页/工具箱/我的） |
| `parent-type/src/static/tabbar/*.png` | Tab Bar 图标（alpha-mask PNG，支持 uni-app 着色） |

## 9. 设计约束

1. **AI 叙事语气**：温暖、个性化（称呼"xx妈妈/爸爸"）、书信体，避免说教感和 AI 味
2. **关键词标签**：AI 叙事第一行以 `#tag` 格式提供 2-3 个关键词，前端提取渲染为彩色标签
3. **缓存策略**：同一用户同一周只生成一次 AI 叙事，缓存至周日后自动刷新
4. **反馈摘要保护**：`latestFeedback.summary` 可能为空（AI 失败时），前端 `v-if` 防护
5. **跨小程序兼容**：底部 crosslink 仅在微信小程序环境（`#ifdef MP-WEIXIN`）下生效

## 10. 成长雷达

> 规划日期：2026-07-30 · 状态（2026-09-18 对账）：**部分已上线**——P0 中聚合端点（`ProfileService.getRadarData` + `/v1/profile/radar`）与「我的」页太阳光芒图（`radar-chart` 组件，`mine.vue` 消费）已实装；首页顶部紧凑雷达卡片、独立半屏抽屉组件（P1）、Canvas 多边形图（P2）未实施。「行动转化」维度升级为真实打卡数据的方案见 `action-loop-prd.md`（2026-09-18 批准开发）。

### 10.1 产品背景

当前产品缺少"成长可视化"——用户完成场景训练后，反馈停留在单次对话层面，无法感知累积成长效应。"我的"页面仅有 3 个数字便签（本周训练 / 累计收藏 / 已尝试策略），没有趋势、对比或完形。成长雷达填补这一空白，将分散在各模块的数据聚合为一个多维成长全景。

**核心原则**：
- 维度代表**成长行为**而非**风格分数**（避免暗示"四种风格应该均等"）
- 叙事基调是"已探索"而非"得分"，"成长中"而非"不足"
- 视觉风格继承"彩铅涂鸦"设计系统，采用**太阳光芒图（Sunburst）**而非标准多边形雷达图

### 10.2 视觉方案：太阳光芒图

选择纯 CSS/View 实现的"太阳光芒图"而非 Canvas 多边形雷达图：

| 理由 | 说明 |
|------|------|
| 零 Canvas 依赖 | 避免小程序 Canvas 2D 兼容问题（部分 Android 设备虚线渲染不一致） |
| 风格契合 | 像小孩画的太阳，彩色蜡笔线条从中心辐射，天然契合涂鸦风格 |
| 开发成本低 | 复用现有设计 Token（虚线边框 / 微旋转 / 剪纸阴影 / 点阵纹理） |

**结构**：中心 = 用户头像（默认小程序 logo，点击可更换）→ 7 条彩色蜡笔柱向不同方向辐射，柱长代表维度值（0-10）。

### 10.3 维度定义（7 维度）

全部归一化到 **0-10**。3 个训练相关维度使用**近 4 周滚动平均**平滑波动（避免每周一"萎缩"的负面体验）。

| # | 维度名称 | 配色 | 数据来源 | 计算逻辑 | 产品释义 |
|---|---------|------|---------|---------|---------|
| 1 | **风格觉察** | 珊瑚粉 `#E8815A` | `GET /assessments/latest` → `scores` | 基线 5 + 主导风格与第二名差异化加分（差 ≤1→0, 差 2-3→+2, 差 4-5→+3, 差 ≥6→+5）。未评估=0。 | 你对自己育儿风格的了解有多清晰。差距越大说明越能辨认自己的独特模式。 |
| 2 | **场景实践** | 薄荷绿 `#7EB8A0` | `fm_scenario_records` 近 4 周 | `min(近4周周均训练次数, 7) / 7 × 10` | 近一个月你平均每周完成多少次场景训练。 |
| 3 | **情绪智慧** | 薰衣草紫 `#9B8EC7` | `fm_scenario_records` category=emotion 近 4 周 | `min(近4周周均情绪类次数, 5) / 5 × 10` | 情绪冲突场景的训练次数。映射 Baumrind 框架的**回应度**轴。 |
| 4 | **边界建立** | 天蓝 `#7EA8C7` | `fm_scenario_records` category=rule 近 4 周 | `min(近4周周均规则类次数, 5) / 5 × 10` | 规则执行场景的训练次数。映射 Baumrind 框架的**要求度**轴。 |
| 5 | **策略沉淀** | 鹅蛋黄 `#F0D875` | `fm_strategy_collections` 累计 | `min(累计收藏数, 50) / 50 × 10`（累计值，不重置） | 你收藏了多少条 AI 育儿策略。每条都是可以随时翻阅的锦囊。 |
| 6 | **行动转化** | 玫瑰粉 `#D98B9E` | `fm_strategy_collections` tried / total | `(已尝试数 / max(累计收藏数, 1)) × 10`（比例） | 你把多少条收藏策略真正用到了生活中。知道和做到之间这一步最重要。 |
| 7 | **伴侣共鸣** | 牛皮纸棕 `#C4A882` | `GET /match/my-status` → `status` | none=0 / pending_sent=2 / pending_received=3 / matched=7 / 看过报告=10 | 你与伴侣的育儿协作连接。匹配成功只是开始，一起看报告才是真正的共鸣。 |

### 10.4 维度设计逻辑

**Q: 为什么只选 2 个类别维度（情绪智慧 + 边界建立）而非全部 6 类？**

全 6 类上雷达图会导致图形拥挤且失去焦点。选择这两个是因为它们直接映射 Baumrind 框架的两个核心轴——**回应度（responsiveness）** ≈ 情绪智慧，**要求度（demandingness）** ≈ 边界建立。权威型风格"高回应+高要求"的操作定义恰好是这两维的平衡。其余 4 个类别（学习习惯、生活习惯、社交冲突、自主独立）是这两个核心能力在不同场景中的应用——数据仍被统计，但不独立占雷达图顶点。

**Q: 为什么"风格觉察"偏向差异化？**

如果用户四型得分 3/3/3/3（完全均分 → mixed），说明风格认知模糊，AI 也无法给出精准个性化建议，"觉察"应为低分。反之 10/1/1/0 说明非常清晰的风格倾向，"觉察"应为高分。这符合产品"了解自己"的价值导向。

**Q: 为什么用"近 4 周滚动平均"而非周重置？**

"场景实践""情绪智慧""边界建立"天然按周波动。如果每周一重置为 0，用户雷达图会出现明显"萎缩"——这对回访动机是负面信号。4 周滑动窗口平滑了波动，用户感知更流畅。

### 10.5 数据覆盖率

| 维度 | 新用户（评估后 0 天） | 1 周活跃用户 | 4 周活跃用户 | 数据就绪度 |
|------|---------------------|------------|------------|-----------|
| 风格觉察 | 5-8 | 5-8（不变） | 5-8（除非重测） | ✅ 就绪 |
| 场景实践 | 0 | 3-7 | 3-7 | ✅ 就绪 |
| 情绪智慧 | 0 | 0-2 | 0-3 | ✅ 就绪 |
| 边界建立 | 0 | 0-2 | 0-3 | ✅ 就绪 |
| 策略沉淀 | 0 | 1-5 | 5-20 | ✅ 就绪 |
| 行动转化 | 0 | 0-50% | 20-70% | ✅ 就绪 |
| 伴侣共鸣 | 0 | 0-7 | 0-10 | ✅ 就绪 |

全部 7 个维度均可从现有 API 获取，无数据缺口。

### 10.6 API 设计

建议新增聚合端点减少前端请求次数：

```
GET /api/v1/profile/radar
```

**返回结构**：
```json
{
  "dimensions": {
    "styleAwareness": 7.5,
    "scenarioPractice": 4.3,
    "emotionalWisdom": 3.0,
    "boundarySetting": 2.0,
    "strategyCollection": 1.2,
    "actionConversion": 0,
    "partnerResonance": 0
  },
  "avatarUrl": "https://...",
  "hasAssessment": true,
  "assessedAt": "2026-07-30",
  "generatedAt": "2026-07-30T12:00:00"
}
```

**数据来源**（后端聚合）：
- `AssessmentService.getLatest(userId)` → 风格觉察
- `ScenarioService.getWeeklySummary(userId)` → 场景实践 + 情绪智慧 + 边界建立 + 策略沉淀 + 行动转化
- `MatchService.getMyStatus(userId)` → 伴侣共鸣

若暂不做后端改动，前端 `Promise.all` 并行 3 个请求也可接受（增加首屏加载约 200-400ms）。

### 10.7 首页布局

```
┌─────────────────────────────────┐
│         成长雷达图                │  ← 新增：约 400rpx 高
│     中心 = 头像 + 虚线圆          │     纯 CSS 光芒图
│     7 条彩色蜡笔辐射柱             │     点击头像可更换
│                                  │
├─────────────────────────────────┤
│  📋 今日场景                     │  ← 保留在首屏可见
│  （现有场景训练卡片）             │     用户下滑即可触达
├─────────────────────────────────┤
│  AI 反馈 / 完成提示              │  ← 保留
└─────────────────────────────────┘
```

**关键交互**：
- 中心头像：默认小程序 logo → 点击 `open-type="chooseAvatar"` 更换 → 同步 `userStore.updateProfile()`
- 维度柱：点击跳转对应功能页（策略沉淀→工具箱 / 伴侣共鸣→匹配报告）
- 训练完成后：对应维度柱触发"生长"动画

### 10.8 新用户引导态

评估后第一周除"风格觉察"外所有维度接近零。需要专门引导态：
- 中心区域显示卡通涂鸦角色 + 文案："来完成第一次训练，解锁你的成长雷达吧"
- "风格觉察"柱正常显示（有评估即有值），其余柱以极短的虚线 stub 呈现

### 10.9 分级实施

| 优先级 | 事项 | 位置 | 工作量 |
|--------|------|------|--------|
| P0 | 新增 `/api/v1/profile/radar` 聚合端点 | `ProfileController` + `ProfileService` | 后端 0.5d |
| P0 | "我的"页面便签区升级为光芒图（A/B 验证） | `mine.vue` | 前端 1d |
| P0 | 首页顶部新增紧凑雷达卡片 | `index.vue` | 前端 1.5d |
| P1 | 半屏抽屉组件（训练完成后扩展入口） | 新建 `components/drawer-sheet/` | 前端 1.5d |
| P1 | 雷达图点击跳转 + 新用户引导态 | `index.vue` + `mine.vue` | 前端 1.5d |
| P2 | Canvas 2D 标准多边形雷达图 + 动效 + 分享卡片 | 前端 | 4-5d |

### 10.10 关键决策记录

1. **采用纯 CSS 光芒图而非 Canvas 多边形雷达图**：兼容性好、风格契合、开发成本低。多边形雷达图降级为 P2 视觉升级项。
2. **7 维度非 4/6/8 维度**：4 维度太少（信息量不足），8 维度太多（拥挤）。7 维度覆盖评估/训练/收藏/尝试/匹配所有模块。
3. **半屏抽屉非训练主入口**：训练入口仍为首页场景卡片（首屏可见）。抽屉作为训练完成后的"本周回顾"扩展入口。
4. **周维度使用 4 周滑动平均**：避免每周一雷达萎缩的负面体验。

## 11. 多理论视角（再看一次）

场景训练反馈后的「再看一次」面板，让同一选择获得多个理论视角的解读。完整产品方案、API 契约、Prompt 定义见 [multi-perspective.md](multi-perspective.md)。

| 能力 | API | 视角/说明 |
|------|-----|----------|
| 换视角 | `POST /v1/scenarios/{id}/perspective` | 发展视角（皮亚杰）/ 沟通视角（PET/NVC），懒加载 + Redis 缓存 |
| 换选择 | `POST /v1/scenarios/{id}/what-if` | 复用风格穿越，看未选选项的平行宇宙 |

- 两个视角都与 Baumrind 风格测评不重叠，差异感强；边界视角（正面管教）留待验证后加。
- 年龄阶段取自场景库 `scene.ageBucket`（非落库值），避免 `childAge` 未传导致的年龄失真。
