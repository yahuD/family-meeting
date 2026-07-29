# 场景训练与风格日记

> 上线日期：2026-07-29 · 负责模块：父母型格工具箱页 `pages/toolbox/toolbox` + 后端 `/v1/scenarios/*`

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
