# 多理论视角「再看一次」功能方案

> 产品线：父母型格小程序 · 归属页面：首页场景训练（`index.vue`）
> 状态：已上线（2026-08-17，MVP 双视角：发展 + 沟通；即时生成不落库，跨用户 Redis 缓存）
> 唯一事实来源：本文档 + 代码

## 1. 背景与定位

当前场景训练做完选择后，AI 以「整合专家」单一视角给出反馈（皮亚杰 + PET + 正面管教 + NVC 揉在一起）。产品负责人提出：能否按不同教育学理论拆出多个人设，让用户从不同角度获得回复。

**结论**：不做"理论流派标签"选择（用户看不懂、增加认知负担），而是把理论翻译成用户能理解的两个视角，嵌在场景训练反馈之后。

## 2. 产品交互

场景训练（首页 `index.vue`）做完选择、看到主反馈卡片后，卡片底部出现「再看一次」入口。点击展开面板，两个 Tab：

```
┌─────────────────────────────────────┐
│ 💖 情绪拥抱 + 🪞 模式识别            │
│ ✏️ 今晚就能用：「xxx话术」           │
│ 看看风格分析 ▾                       │
│ [ 换个场景 ]  [ ❤️ 收藏策略 ]        │
│  👀 再看一次：换个角度看同一个选择     │
│ ┌─────────────────────────────────┐ │
│ │ [换个视角]  [换个选择]            │ │
│ │ 发展视角(孩子怎么想)│沟通视角(我怎么说)│
│ └─────────────────────────────────┘ │
└─────────────────────────────────────┘
```

- **换个视角（新功能）**：两个视角按钮，点哪个懒加载哪个，AI 即时生成该视角的解读。
- **换个选择（复用）**：展示用户未选的那两个选项，点一个走现有 `getWhatIf` 看平行宇宙。

**与 toolbox「风格穿越」的关系**：保留双入口并存。toolbox 的「风格穿越」Tab 继续承担「历史场景回顾（翻旧账）」，首页「再看一次」面板承担「即时场景多角度」。两者定位不同，互不干扰。

## 3. 两个视角定义（MVP）

| 视角 | 理论来源 | 回答的问题 | 前端标题 | 差异化定位 |
|------|---------|-----------|---------|-----------|
| 发展视角 | 皮亚杰认知发展理论 | 孩子的大脑现在能理解什么 | 发展视角 · 孩子现在怎么想 | 补「理解孩子」 |
| 沟通视角 | PET 父母效能 + NVC 非暴力沟通 | 这句话怎么说到孩子心里 | 沟通视角 · 我该怎么开口 | 补「自己怎么行动」 |

两个视角都与 Baumrind 风格测评**不重叠**（风格测评讲父母的教养方式，发展视角讲孩子的认知阶段，沟通视角讲具体话术），差异感强。

**边界视角（正面管教）** 因与 Baumrind「要求度」轴高度重叠，差异感弱，留待 MVP 验证后再加。

## 4. 后端 API 契约

### 4.1 新增端点：`POST /api/v1/scenarios/{scenarioId}/perspective`

请求体：

```json
{ "perspective": "developmental" }
```

`perspective` 枚举：`developmental`（发展视角）| `communicative`（沟通视角）。

响应（`AjaxResult.data`）：

```json
{
  "perspective": "developmental",
  "insight": "2-3 句不同视角的洞察",
  "microAction": "可选的一句话行动建议（可为空字符串）"
}
```

**实现要点**：
- 复用 `scenarioRecordMapper.findByUserSince(userId, ...)` 定位用户最近一次该场景记录，取其 `selectedOption`；无记录则报错。
- 按 `perspective` 选择对应 system prompt 调 AI，解析 JSON 返回。
- **年龄阶段取自场景库 `scene.ageBucket`**（非落库值——落库值可能因历史 bug 失真）：`3-6` → 前运算阶段，`7-9` → 具体运算阶段。
- **不落库**，结果走 Redis 缓存（见第 5 节）。

### 4.2 复用端点（零改动）

「换个选择」复用现有 `POST /{scenarioId}/what-if`，参数 `{ alternativeOption }`，返回 `alternativeOutcome/keyInsight/styleComparison`。

## 5. 数据落库与缓存策略

- 主反馈：`fm_scenario_records` 已落库（`feedback_summary` + `feedback_detail`），现状不变。
- 视角/换选择结果：**不落库**，走 Redis 缓存（**跨用户共享**，7 天 TTL）：
  - 换视角：`scenario:perspective:{scenarioId}:{selectedOption}:{perspective}`
  - 换选择：`scenario:whatif:{scenarioId}:{selectedOption}:{alternativeOption}`
  - 缓存命中直接返回、不调 AI；仅 AI 成功时写缓存（兜底回退不缓存）。
  - 跨用户共享的依据：视角解读仅依赖「场景 + 选择 + 视角」，与用户画像无关。

## 6. 文件索引

| 文件 | 改动 |
|------|------|
| `server/.../service/ScenarioService.java` | 新增 `getPerspective()` + `DEVELOPMENTAL_PERSPECTIVE_PROMPT` / `COMMUNICATIVE_PERSPECTIVE_PROMPT` 常量 |
| `server/.../controller/ScenarioController.java` | 新增 `POST /{scenarioId}/perspective` 端点 |
| `parent-type/src/api/scenario.js` | 新增 `getPerspective(scenarioId, perspective)` |
| `parent-type/src/pages/index/index.vue` | feedback 卡片底部新增「再看一次」入口 + 双 tab 面板 |

## 7. 后续迭代（P1+）

- 边界视角（正面管教），凑齐 3 视角
- 视角结果可收藏（与「策略收藏」打通）
- 视角切换的埋点（验证哪个视角点击率更高）

## 8. 已知坑（避免回归）

- **`submitChoice` 必须传 `childAge`**：前端曾漏传，导致后端 `getAgeBucket(null)` 兜底返回 `"3-6"`，8 岁孩子的场景落库成 `3-6`，视角 prompt 说错年龄。前端 `api/scenario.js` 与 `index.vue` 已补传 `childAge`。
- **视角年龄阶段取自 `scene.ageBucket`，不取自 `record.ageBucket`**：前者是场景库权威值（场景 id 已编码年龄），后者是落库值（可能因上述 bug 失真）。
