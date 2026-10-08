# PRD: 「今晚行动」微行动闭环（Action Loop）

**Status**: Approved — 定稿 **Version**: 1.2（2026-09-18 代码完成后勘误，见 §14；§4/§11 与本节冲突处以 §14 为准）
**Author**: PM Alex **Last Updated**: 2026-09-18
**Stakeholders**: 老板（开发 DRI，单人全栈）、管理后台（本次不涉及）
**唯一事实来源**：本文档 + 代码。定位：父母型格赛前窗口（10-17 提交前）唯一功能主线。

---

## 1. Problem Statement

父母型格核心循环在两处断裂（诊断依据 `docs/parent-type/product-value-breakthrough-2026-08-19.md` + 2026-09-18 功能诊断报告）：

- **断点 1（价值闭环止步认知层）**：AI 反馈已生成 `weeklyChallenge`/`microAction`（"今晚微行动"，管理端 08-14 已加展示列），但用户拿去真实世界做没做、孩子什么反应——**零回流**。产品宣称训练行为改变，却没有任何行为数据。
- **断点 2（数据飞轮死）**：07-21 数据策略仅"测评结果写画像"，训练/收藏/匹配均不反哺 AI。用 1 次和第 50 次，反馈个性化程度不变——与大赛主题「与 AI 共生」正面冲突。
- **断点 3（回访锚缺失，本 PRD 部分修复）**：风格日记前端下线（08-18）后无周叙事锚；24 题场景库 8-24 天枯竭；无任何推送。

**Evidence**：代码事实（microAction 字段存在无回流、radar-chart 已上线、日记 Tab 已移除）+ 文档事实（08-21 三项埋点待办零完成、08-19"知识型 vs 行为型"诊断）+ 运营事实（生产用户样本小，行为数据空白，本功能同时承担埋点从 0 到 1）。
**决策姿态**：不等验证数据直接投（老板 09-18 裁决；下行风险由大赛叙事价值对冲）。

## 2. Goals & Success Metrics

样本 <200 用户，指标为**方向性验证 + 大赛素材**，不做显著性判决。

| Goal | Metric | Baseline | Target | Window |
|---|---|---|---|---|
| 价值闭环 | 次日打卡完成率（done+not_done / 昨日应打卡数） | 0（无此数据） | ≥40% | 上线后 4 周 |
| 回访锚 | D1 回访率（完成训练用户次日再打开） | 无埋点 | 建立基线，方向 ≥30% | 4 周 |
| AI 共生（断点 2） | 同题材反馈中引用真实行为的比例（人工评审 3 场景×5 次） | 0 | ≥50% | 上线验收 |
| 北极星从 0 到 1 | 测后回访 / 复测 / 分享三类事件可查询 | 无 | 上线即查 | 发布日 |
| 雷达真实性 | 行动转化维度有打卡数据用户 / 训练活跃用户 | 0 | ≥60% | 30 天 |

## 3. Non-Goals（范围红线，防蔓延）

- 不做即时求助入口（方向 B）、不做新场景生成/题库扩容（赛后）
- 不做任何推送/打卡提醒（订阅消息 P2-2 独立排期，赛后）
- 不做连续打卡中断警示、成就、红点催促——反模式"打卡式任务"（07-17 PM 评估红线，文案见 §6.4）
- 不做轨迹分享海报（赛后结合裂变数据评估）
- 打卡数据**不写** `ai_user_profile`、不注入家晤 AiChatService（二期的事，见 §5.2）
- 不为风格实验室（穿越/预言/剧场）生成行动卡——V1 仅场景训练
- 不做管理端新页面（赛前用 SQL/Druid 查 `fm_micro_actions`）
- 风格定位查询三选一冻结至赛后（`hook-tools.md` 2026-09-18 裁决）

## 4. User Personas & Stories

**Primary Persona**：「晚间自责型家长」——小学低龄孩子父母，白天踩了教养坑（吼了/没收平板），晚上刷到父母型格，做完场景训练被 AI"看穿"，愿意为"今晚试一次"付出 10 秒。

**Story 1 — 行动卡显性化**：作为完成训练的用户，我想立刻拿到"今晚就这一个动作"，以便把反馈变成今天的行为。
AC：
- [ ] Given AI 反馈生成成功且 `feedback_detail.microAction` 非空, when 返回反馈并展开手风琴, then 反馈卡下方渲染「今晚行动」卡并自动创建一条行动记录（事务内）
- [ ] Given microAction 为空（AI 失败回退模板）, when 提交选择, then 不生成行动、不显示卡，主流程零影响
- [ ] 收藏/再看一次/换个场景现有交互无回归（响应仅新增 `action` 字段，旧版前端忽略）

**Story 2 — 1 秒打卡**：作为昨天拿到动作的家长，我想用两个按钮回答"做了没、孩子啥反应"，以便让产品知道有没有用。
AC：
- [ ] Given 存在昨日未打卡行动, when 打开小程序首页, then 当日首次弹出打卡弹层（同日只弹一次，本地 `ma_sheet_seen_{yyyyMMdd}`），逐条呈现（≤3 条）
- [ ] Given 点击[做了], then 出两选一反应（`effective` / `not_effective`）+ 可选一句话（≤200 字，trim），提交后 status/reaction/checked_at 落库，dot strip 即时更新
- [ ] Given 点击[没做], then 跳过反应直接提交，reaction=null（不追问原因——不制造愧疚）
- [ ] Given 重复提交, when 状态≠pending, then 返回业务码 40901"已反馈过"，前端静默刷新
- [ ] note 走现有 msgSecCheckAsync 乐观审核，不阻塞

**Story 3 — 行为轨迹**：作为连续训练的用户，我想随时看见最近 7 天的行动点条（首页 + 我的页），以便确认"我在变好"。
AC：
- [ ] days ∈ {3,7}；missed（过期未打卡）由查询时计算，不落库、不标注惩罚文案
- [ ] streakDone = 截至今日连续完成（done）的自然日数
- [ ] 「本周训练回顾」抽屉增加一行"本周行动 X/Y"统计
- [ ] mine.vue 展示 7 天轨迹：内嵌于「成长雷达」光芒图卡片底部一行（同源 `GET /micro-actions/trajectory?days=7`，在 onShow 并行分支加载），**只读点条 + 文字"近 7 天做了 X/Y"，无详情页、无 3/7 切换、点击不跳转**（最小方案，取舍见 §7.5）

**Story 4 — AI 引用我的行为（断点 2）**：作为回访用户，我想反馈引用我上周真实做过/没做过的动作，以便感觉 AI 真的认识我。
AC：
- [ ] Given 近 7 天有已打卡行为且当前场景同类别, when 生成主反馈, then analysis 段引用至少一条真实行为（回归人工评审）
- [ ] Given 无行为数据/查询异常, when 生成反馈, then 该段整体省略，行为与现状一致，绝不阻塞主流程

## 5. Solution Overview

训练完成 → `fm_micro_actions` 生成一行（action_text 快照）→ 首页「今晚行动」卡 + 7 天点条 → 次日 onShow 打卡弹层（2+1 步交互）→ 轨迹聚合回传刷新点条 + 抽屉 → `buildRecentBehaviorSection()` 把近 7 天事实注入下一次主反馈 prompt → 雷达"行动转化"升级真实数据。北极星埋点（app_open / assessment_complete / result_share）顺带全线接通。

### 5.1 Key Design Decisions（取舍摆到明面）

| 决策 | 选择 | 放弃了什么 |
|---|---|---|
| 行动生成源 | 每次训练一条，首页卡一次只显 1 条（优先昨日待打卡） | 放弃"每天仅 1 条"的更简模型——高频用户训练密度不丢失 |
| 打卡形态 | 两选一按钮 + 可选一句话 | 放弃量表/评分/原因追问——防"作业感"，提高真实上报 |
| action_text 快照 | 落库时复制进行动表 | 反馈记录 JSON 后续变更/what-if 不影响历史卡 |
| missed 计算 | 查询时派生（pending 且日期<今天），无 cron | 放弃精确物化——省定时任务，语义无差 |
| 数据流向 | 打卡只进 prompt 拼接，不进画像 | 放弃家晤侧即时个性化——不污染 `mergeExternalProfile` 顶层替换管道（画像是稳定特质，打卡是瞬事流）；二期若要家晤消费，走 `UserProfileService` 异步提取管道另评 |

### 5.2 断点 2 注入设计（prompt 拼接）

- **位置**：`ScenarioService` 主反馈 prompt 构建处（submitChoice 实时生成路径）。
- **取数**：`MicroActionService.buildRecentBehaviorSection(userId)` — 近 7 天 `status != 'pending'` 最多 5 条倒序。
- **注入片段示例**：

```text
【近 7 天行动（用户自报事实，非推断）】
- 09-15 情绪冲突：「先蹲下来看着孩子再说话」→ 做了，反应=顺
- 09-13 规则执行：「提前 5 分钟预告收平板」→ 没做
- 09-11 学习习惯：「作业拆三段」→ 做了，反应=不顺
规则：若当前场景与上述同类别——做过且顺，analysis 先肯定该具体话术再深化；
做过但不顺，换一个不同机制而不是重复建议；没做，不评判不自责化（禁用"懒/坚持不够"）。
无数据时省略本段。只引用列出的事实。
```

- **缓存边界（硬约束）**：只注入 submitChoice 主反馈（每用户实时生成、无跨用户缓存）；`what-if`/`perspective` 是跨用户共享 Redis 缓存（key 无 userId），**禁止注入用户级数据**，否则串号；`DIARY` 路径前端已下线不动。

## 6. Data Design & API Contract

### 6.1 新表 `fm_micro_actions`（迁移 `V24__micro_action_loop.sql`，V23 已占用）

| 字段 | 类型 | 说明 |
|---|---|---|
| id | bigint PK AI | |
| user_id | bigint NOT NULL | FK fm_users；一键清空纳入 |
| scenario_record_id | bigint NOT NULL **UNIQUE** | 1:0..1 `fm_scenario_records.id`（同记录幂等） |
| scenario_id / scenario_category | varchar(64) / varchar(32) | 冗余快照，供注入与雷达分桶 |
| action_text | varchar(200) NOT NULL | microAction 快照 |
| action_source | varchar(32) DEFAULT 'scenario' | V1 仅此值；预留实验室扩展 |
| status | varchar(16) DEFAULT 'pending' | `pending/done/not_done`；missed 派生 |
| reaction | varchar(16) NULL | `effective/not_effective`，仅 done |
| note | varchar(200) NULL | 可选一句话 |
| created_at / checked_at | datetime | 行动日 = DATE(created_at) |

索引：`idx_user_status_date(user_id, status, created_at)`。
另新增埋点表 `fm_user_events`：id, user_id(NULL), event varchar(64), props JSON, app_source varchar(32), created_at；索引 `(event, created_at)`、`(user_id, event)`。

### 6.2 API（3 个核心新端点 + 1 埋点旁路 + 1 改造）

| 端点 | 请求 | 响应 data |
|---|---|---|
| `GET /v1/scenarios/micro-actions/pending` | — | `{ enabled, todayActions:[{id,actionText,scenarioTitle,scenarioCategory,status,createdAt}], yesterdayUncheckin:[同上] }` |
| `POST /v1/scenarios/micro-actions/{id}/checkin` | `{ status: done\|not_done, reaction?: effective\|not_effective, note?: "≤200字" }`（枚举/长度后端校验，越界 400；**前端文案定稿：[顺]=`effective` / [不太顺]=`not_effective`**，见 §6.4） | `{ ok, trajectory: { days:[{date,state,reaction,category}], doneCount, totalCount, streakDone } }` |
| `GET /v1/scenarios/micro-actions/trajectory?days=7` | days∈{3,7} | 同上 trajectory 结构 |
| `POST /v1/common/events`（埋点旁路，批量≤20，fire-and-forget） | `{ events:[{event, props}] }` | `{ accepted }`（失败静默，永不 toast） |
| `POST /v1/scenarios/{id}/choice`（改造） | 不变 | +`action?: {id, actionText}`；反馈成功且 microAction 非空时事务内建行 |

### 6.3 配置（sys_config）

- `familymeeting.microAction.enabled` = true/false — 总开关；false 时 choice 不建行、pending 返回 `enabled:false`、前端全隐藏（回滚 = 关开关，秒级）
- `familymeeting.radar.actionConversion` = `tried` / `checkin_first` — 雷达数据源切换，**上线默认 tried**，切换条件见 §7

### 6.4 合规与文案（v1.1 定稿）

对外禁用"打卡/任务/成就/坚持"，用"今晚行动 / 顺手回一下 / 试过了吗"；无中断警示、无红点。免责口径不变。
**reaction 二选一文案（老板 2026-09-18 拍板）：[顺] [不太顺]**——低防御性、不指向孩子评价；枚举落库仍为 `effective` / `not_effective`。

## 7. UI 要点（彩铅体系，零新组件库）

1. **今晚行动卡**（index.vue 反馈卡下方）：butter `#F0D875` 系、虚线边、剪纸阴影、+0.4deg 旋转；结构 =「🌙 今晚行动」标签 + action_text（10 秒读完）+ 近 7 天 dot strip（done=rose 实心点 / not_done=空心点 / missed=灰点 / 今天=pulse 待办点）+ [稍后再说]（当日不再打扰）。
2. **打卡弹层**：复用现有 overlay/popup-box 模式；文案"昨晚说的『…』，做了吗？"→ [做了][没做] →（仅做了）反应两选一 + 可选一句话。多条昨日未打卡：逐条，最多 3。
3. **轨迹**：卡下点条 + 抽屉"本周训练回顾"加一行"本周行动 X/Y"；不做新页面。
4. **雷达升级切换**：`checkin_first` 模式行动转化 = 近 28 天 done ÷（已打卡+missed）×10，分母 0 回退 tried 公式。切换条件：连续 7 天累计 ≥20 次打卡且无慢查询告警后，由老板确认改配置（免发版，回滚同路）。
5. **「我的」页轨迹条（v1.1 新增，老板拍板）**：mine.vue「成长雷达」卡片（radar-section）**内部底边内嵌一行**——7 天 dot strip（与首页同款样式）+ 文字"近 7 天做了 X/Y"。取舍（明确）：**不做独立卡片**——避免页面再增约 72rpx 高度、且防止"光芒图与伴侣状态条之间双卡堆叠"的视觉碎裂；固定 7 天不做 3/7 切换；**只读、点击不跳转**（轨迹详情入口保留在首页，避免第二维护点）；数据失败 `v-if` 静默隐藏本行，不影响页面其余模块；复用既有 onShow `Promise.allSettled` 并行分支 +3 端点 trajectory 接口，后端零改动。

## 8. 埋点事件表（覆盖北极星）

| event | 触发点 | props |
|---|---|---|
| `app_open` | 每日首次进首页 | source_channel |
| `assessment_complete` | 结果页渲染成功（次数>1 即复测） | primary_style, is_retest |
| `result_share` | 分享面板点击 | channel: friend/moments/xhs_poster |
| `micro_action_show` / `micro_action_sheet_show` | 行动卡曝光/弹层弹出 | id, category |
| `micro_action_checkin_submit` | 提交打卡 | status, reaction, has_note |
| `match_invite` | 邀请码生成 | reused |

测后回访 = `assessment_complete`(user, t) 关联 `app_open`(t+1..t+7)；分享裂变率 = result_share 去重 UV / assessment_complete UV；SQL 直查，不做管理端页面。

## 9. 验收清单（发布门槛）

- [ ] Story 1-4 全部 AC 通过；choice 响应向后兼容（旧版前端零报错）
- [ ] 部署顺序演练：**先生产库 V24 → 后 JAR**（09-17 教训：新代码引用新表/列）
- [ ] 开关演练：`enabled=false` 全链路静默；`actionConversion=tried` 回退生效
- [ ] 同场景 3 次 AI 实测：注入组能引用真实行为且无性格化评判；无数据组与现状 diff 仅一段之差
- [ ] pending/checkin P95<200ms；主反馈端到端新增 ≤150ms；注入查询异常自动降级
- [ ] 埋点 6 类事件真机可查；旧版小程序冒烟（无行动用户）

## 10. 排期拆解（约 5.5 人日；并行项标注）

| # | 任务 | 估时 | 依赖 | 并行 |
|---|---|---|---|---|
| B1 | V24 迁移（两表）+ 实体/Mapper | 0.6d | — | 起点 |
| B2 | 3 端点 + choice 改造 + 开关 | 0.7d | B1 | — |
| B3 | 埋点 `events` 端点 + app_open | 0.3d | B1 | 可与 prompt 并行 |
| P1 | `buildRecentBehaviorSection` + prompt 片段 | 0.8d | B1 | **与 B2 并行** |
| P2 | AI 实测回归（3 场景×5）+ 措辞调优 | 0.7d | P1,B2 | 可与 FE 收尾并行 |
| F1 | 行动卡 + dot strip（mock 数据） | 1.0d | **契约冻结=本文档** | **Day1 即与 B1 并行** |
| F2 | 打卡弹层 + 抽屉统计行 | 0.8d | F1 | — |
| F3 | 去 mock 接真接口 + 埋点接线 | 0.4d | B2,B3,F2 | — |
| F4 | 「我的」页轨迹条（mine.vue 内嵌行，复用 F1 点条样式 + trajectory 端点，§7.5） | 0.3d | B2,F1 | **与 P2 并行，无串行依赖** |
| Q1 | 雷达升级 + 配置（B4） | 0.2d | B1 | 最后做，低风险 |
| Z1 | 真机回归 + 开关演练 + 发布 | 0.7d | ALL | — |
| — | 合计 | ≈5.7d | 单人串行日历约 8 工作日 | — |

日历（v1.1，含 F4）：09-21 开工 → 09-30 开发+回归完成 → 10-08 前真机稳定 + 参赛材料截图 → 10-17 提交。**F4 的 +0.3d 与 P2 并行可吸收，09-30/10-08 两个节点均不变，缓冲 ≥1 周未吃掉**；即使并行失败按串行计，也仅压缩缓冲 0.3 天，不触碰 10-08 红线。**不挤占**：素材制作、修 Bug 窗口优先于任何新范围。

## 11. 风险与缓解

| 风险 | 可能性 | 影响 | 缓解 |
|---|---|---|---|
| AI 反馈 microAction 为空率高 | Med | 行动供给不足 | 不做 alternative 回补（v1.2 勘误：现行 prompt 已无 alternative 字段，按 Story 1 AC"空则不生成"执行）；SQL 监控空率，持续偏高再评估回补策略 |
| 样本太小，指标不可读 | High | 决策噪声 | 指标定位为"方向 + 个案截图"（大赛素材口径），不做数值化承诺 |
| 弹层打扰感 | Low | 卸载/关开关 | 每日一次 + 稍后再说 + 可关总开关 |
| prompt 注入拉长反馈 | Low | 体验 | 单查询 LIMIT 5 + try-catch 静默降级 |

## 12. 已拍板记录（2026-09-18 老板裁决，落入 v1.1）

1. reaction 文案 → **定稿 [顺] [不太顺]**（枚举仍 `effective`/`not_effective`，§6.4）
2. 弹层策略 → **定稿逐条弹、最多 3 条**（§4 Story 2 不变）
3. 轨迹进「我的」页 → **老板否决 PM"V1 不进"推荐，拍板"同步进我的页"**。以最小方案实现（§7.5：雷达卡内嵌只读行，无独立卡片/无详情页/无 3/7 切换），工时由 F4 吸收（0.3d），不消耗赛前缓冲。决策痕迹保留于此，供赛后复盘"只读内嵌 vs 独立模块"的实际效果。

## 13. Appendix

- 诊断报告（2026-09-18）/ 价值破局：`product-value-breakthrough-2026-08-19.md` §八 已记录裁决
- 题库与反馈结构：`scenario-style-diary.md` §2-4；画像管道：`assessment-parenting-style.md` §7
- 钩子三选一（冻结）：`hook-tools.md`；迁移序号锚：`V23__chat_observability.sql`

## 14. v1.2 勘误（2026-09-18 代码完成后 PM 补记；§4 原文保留作决策痕迹，以下为实现真相）

| # | PRD v1.1 原文 | 实际实现 | 理由 |
|---|---|---|---|
| 1 | §4 Story 1"……**自动创建一条行动记录（事务内）**" | `MicroActionService.createFromFeedback` **事务内尝试、全程 try-catch 吞失败不回滚**——行动行插入失败仅记日志，训练反馈正常返回；幂等仍由 `UNIQUE(scenario_record_id)` 保证 | 降级方向明确：训练反馈是用户此刻的核心资产，行动卡只是增益——宁可少一张卡，不让用户丢反馈 |
| 2 | §4 Story 3"「本周训练回顾」抽屉增加一行'**本周行动 X/Y**'统计" | "**近7天行动 X/Y**"（7 天滚动窗），抽屉统计行标签同步改为"近7天行动" | trajectory 端点按 PRD 仅支持 days∈{3,7}，与"本周一至今"口径不一致；为不再加端点/双口径统计，与首页点条（本就固定 7 天）统一口径 |
| 3 | §11 缓解"microAction 为空则回退用 `alternative` 首句" | **作废撤回**：现行 AI prompt 已无 alternative 字段；按 Story 1 AC 执行——空则不生成行动行、不显示卡 | §11 该行已同步修正；虚假回补（非"今晚可做"语义的句子）比无供给更伤行动卡信任度 |

验收清单（§9）与发布顺序（先生产库 V24 再部署 JAR）不因上述偏差变化；范围红线不变。

## 15. v1.3 变更（2026-10-08 赛前修复，代码已完成）

| # | 变更 | 说明 |
|---|------|------|
| 1 | `assessment_complete` / `match_invite` 改服务端落库 | 新增 `ServerEventRecorder`（照 ChatFailureRecorder 模式，写入失败静默）。北极星两数不再单押前端上报——旧版客户端/漏报不缺数。前端 result 页 / mine 页上报已移除防双计；**新旧端并存窗口期可能双计，统计按 user_id+event+日期去重** |
| 2 | 新增埋点 `scenario_training_complete`(category) | 场景训练完成此前漏埋（核心行为）；仅真实落库的训练计入，离线 mock 不计 |
| 3 | 假成功/假数据修复（4 处） | toolbox `markTried` catch 不再假成功；match-report 拉取失败改失败态+重试（原硬编码假报告）；invite-landing 验证失败不再编造「温暖引路型」；index 提交失败标注「本次训练未保存」+ toast（离线 mock 反馈照常展示，符合 2.2 离线体验设计） |
