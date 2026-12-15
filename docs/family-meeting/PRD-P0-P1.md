# PRD Pack: P0 → P1-2

**Status**: Draft | **Author**: Alex **Date**: 2026-07-02 **Version**: 1.0
**Stakeholders**: Eng Lead, 小程序开发

> **变更说明（2026-12-15，功能下线，与本文原始描述不一致处以本条为准）**
> - 收藏洞察：**整体下线**（小程序收藏按钮、"我的收藏"页、后台"收藏洞察"页、`/v1/insights` 接口全部删除，`fm_saved_insights` 表停写保留）。文中涉及"收藏"作为用户交互手段的表述仅作历史依据。
> - 分享奖励：**整体下线**（`/v1/shares/*` 与分享徽标删除），每日对话限额由 2 调整为 5。
> - 周报管理后台页：**下线**，周报仅保留小程序侧生成/查看，口径为"用户手动生成"。
> - 对话历史：**降级保留**（去掉"上拉加载更多"文案与空搜索回调，不做分页）。
> 完整清单见 `CLAUDE.md` 的「功能下线与降级记录（2026-12-15）」。

---

本文件包含以下 PRD：

| # | PRD | 优先级 | 工作量 |
|---|-----|--------|--------|
| P0-1 | AI 回复反馈按钮 | P0 | S（1-2 人天） |
| P0-2 | 冷启动新手引导 | P0 | M（3-5 人天） |
| P0-3 | Markdown 渲染 | P0 | S（1-2 人天） |
| P1-1 | 成长周报 | P1 | L（3-5 人周） |
| P1-2 | 观察↔对话可见联动 | P1 | S（1 人周） |

---

# PRD P0-1: AI 回复反馈按钮

## 1. Problem Statement

当前用户对 AI 回复的唯一交互是"复制话术"和"收藏"。缺少用户对 AI 回复质量的反馈信号。这意味着：

- 无法区分"回答质量差"和"回答不适用我的场景"
- 用户画像提取完全依赖 AI 自行判断，没有用户纠偏信号
- 没有量化指标来评估 prompt 迭代效果
- 用户无法表达"这个建议帮到我了"或"这不适合我"

**证据**：这是所有成熟 AI 产品（ChatGPT、Perplexity、GitHub Copilot）的基础设施。没有反馈闭环，AI 质量迭代是盲飞。

## 2. Goals & Success Metrics

| Goal | Metric | Baseline | Target | Window |
|------|--------|----------|--------|--------|
| 收集用户反馈 | 收到反馈的 AI 消息占比 | 0% | ≥ 30% | 上线后 30 天 |
| 区分回复质量 | 正向反馈率（👍/总反馈） | N/A | ≥ 60% | 上线后 60 天 |
| 提升画像准确率 | 画像提取后用户手动修正比例 | 未知 | 下降趋势 | 上线后 90 天 |

## 3. Non-Goals

- ❌ 不做详细的反馈分类/标签系统（V1 只做 👍/👎，后续可扩展）
- ❌ 不根据单条反馈自动调整 prompt（先收集数据，后分析模式）
- ❌ 不做 NPS 或满意度调查弹窗（与反馈按钮不同机制）

## 4. User Stories

**Story 1**: 作为用户，当 AI 建议对我有帮助时，我想点 👍 表达认可，以便我知道 AI 收到了我的反馈。

**AC**:
- [ ] Given 一条 AI 消息, when 用户点击消息下方的 👍, then 图标填充为选中态，toast "感谢反馈"
- [ ] Given 用户已对某条消息点 👍, when 再次点击 👍, then 取消反馈（toggle）
- [ ] Given 用户对某条消息点了 👎, when 用户再点 👍, then 取消👎切换到👍

**Story 2**: 作为用户，当 AI 建议不适用时，我想点 👎 并简单说明原因，以便帮助 AI 改进。

**AC**:
- [ ] Given 用户点击 👎, when 点击后, then 弹出简短选项："太笼统" / "不适用我的情况" / "建议不合适"（可跳过直接关闭）
- [ ] Given 用户选了原因, when 确认, then 记录反馈并 toast "感谢反馈，我们会持续改进"
- [ ] Given 用户点 👎 但跳过原因, when 关闭选项面板, then 仅记录 👎 无原因

**Story 3**: 作为 PM，我想在管理后台查看反馈数据分布。

**AC**:
- [ ] 管理后台可查看 7/30/90 天的 👍/👎 数量、比例、按原因分类的 👎 分布
- [ ] 可下钻到具体消息查看反馈详情

## 5. Solution Overview

### 前端

每条 AI 消息气泡下方（`message-bubble.vue` 中 `msg-time` 同行区域），显示两个小按钮：

```
  👍 有帮助   👎 不太对
```

- 默认态：灰色文字，小号（22rpx）
- 选中态：👍 变珊瑚色、👎 变珊瑚色
- 点击 👎 后弹出底部选项面板（3 个选项 + 关闭）
- Toggle 行为：同一条消息 👍/👎 互斥

### 后端

**新增表 `fm_message_feedback`**:
```sql
CREATE TABLE fm_message_feedback (
    id           BIGINT PRIMARY KEY AUTO_INCREMENT,
    message_id   BIGINT NOT NULL,
    user_id      BIGINT NOT NULL,
    feedback     VARCHAR(8) NOT NULL COMMENT 'positive / negative',
    reason       VARCHAR(64) NULL COMMENT '太笼统 / 不适用我的情况 / 建议不合适',
    created_at   DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_msg_user (message_id, user_id),
    INDEX idx_created (created_at)
);
```

**新增 API**:
```
POST /v1/chat/feedback
  Body: { messageId: 87, feedback: "positive" }
  Response: { code: 200 }

POST /v1/chat/feedback
  Body: { messageId: 87, feedback: "negative", reason: "太笼统" }
  Response: { code: 200 }

GET /v1/chat/feedback/stats
  Query: ?days=30
  Response: { positive: 120, negative: 40, reasons: { "太笼统": 15, ... } }
```

### 管理后台

Dashboard 新增"AI 反馈概览"卡片。ChatMonitor 对话详情中消息旁显示反馈状态。

## 6. Technical Considerations

**Dependencies**: 无
**Risks**: 低。纯增量功能，不影响现有逻辑。
**Open Questions**: 无。

## 7. Launch Plan

| Phase | Audience | Success Gate |
|-------|----------|-------------|
| Internal test | 团队 | 反馈流程完整 + API 正常 |
| Full release | 100% | 无 P0 Bug |

---

# PRD P0-2: 冷启动新手引导

## 1. Problem Statement

新用户首次打开小程序后看到的是：欢迎语 + 8 张翻书卡片 + "直接说说我的困扰"按钮。没有产品价值介绍、没有最佳实践提示、没有引导设置孩子年龄（直接影响 AI 建议质量和用户画像）。

用户在不知产品能做什么的情况下就被要求"输入你的困扰"——这就像走进一家诊所，没有人告诉你是来干嘛的，直接递给你一张症状表。

**证据**：
- 产品设计推断：设置孩子年龄的用户，AI 回复会有明显的年龄适配差异（3 岁 vs 15 岁的沟通建议完全不同），未设置则 AI 只能给泛化建议
- 行业基准：主流 AI 产品（ChatGPT 等）在首次使用前都有引导步

## 2. Goals & Success Metrics

| Goal | Metric | Baseline | Target | Window |
|------|--------|----------|--------|--------|
| 提升首次对话发起率 | 冷启动→首次消息发送的转化率 | 待埋点 | ≥ 70% | 上线后 30 天 |
| 提升孩子年龄设置率 | 设置了 ≥1 个孩子年龄的用户占比 | 待埋点 | ≥ 60% | 上线后 30 天 |
| 降低冷启动跳出率 | 打开后未发消息即离开的用户占比 | 待埋点 | ≤ 25% | 上线后 30 天 |

## 3. Non-Goals

- ❌ 不做视频/动画新手引导
- ❌ 不做强制性的"必须设置孩子才能使用"流程（AI 可在通用模式运行）
- ❌ 不改变翻书卡片的交互逻辑

## 4. User Stories

**Story 1**: 作为新用户，首次打开小程序时，我想快速了解产品能帮我做什么，以便决定是否继续使用。

**AC**:
- [ ] Given 用户首次打开（无历史对话）, when 冷启动页加载, then 显示 3 步引导面板（而非当前直接显示卡片）
- [ ] Given 引导面板展示中, when 用户点击"开始使用", then 引导面板消失，显示当前的卡片+输入区
- [ ] Given 引导面板展示中, when 用户点击"跳过", then 直接进入当前冷启动界面

**Story 2**: 作为新用户，我想在引导中设置孩子年龄，以便 AI 给我更匹配的建议。

**AC**:
- [ ] Given 引导第 2 步"设置孩子信息", when 用户看到, then 显示年龄/性别快速设置表单
- [ ] Given 用户填写并确认, when 点击下一步, then 保存孩子信息到后台
- [ ] Given 用户跳过孩子设置, when 点击"稍后设置", then 仍然可以进入对话，后续可在"我的"页面设置

**Story 3**: 作为回访用户（非首次），我不想看到引导。

**AC**:
- [ ] Given 用户已有对话记录 or 已看过引导, when 再次打开聊天页, then 直接显示当前冷启动界面（无引导面板）

## 5. Solution Overview

### 引导面板设计

在现有冷启动界面的**最上方**插入一个引导卡片（swiper 形式，3 页）：

```
┌──────────────────────────────────┐
│  🧸                             │
│  你好，我是你的                 │
│  AI 亲子沟通教练                 │
│                                │
│  我可以帮你：                   │
│  • 分析孩子的情绪和行为          │
│  • 给出分步骤的沟通话术          │
│  • 提醒常见的育儿误区            │
│  • 越来越了解你的家庭情况        │
│                                │
│   ● ○ ○  (dot indicator)       │
│  ┌──────────────────────┐      │
│  │      下一步 →         │      │
│  └──────────────────────┘      │
└──────────────────────────────────┘
```

第 2 页：设置孩子信息

```
┌──────────────────────────────────┐
│  👶                             │
│  设置孩子年龄                   │
│  我会给出更匹配的建议             │
│                                │
│  ┌ 孩子昵称 ___ ┐                │
│  ┌ 年龄 ___   ┐                  │
│  ○ 男孩  ○ 女孩                 │
│  [+ 添加另一个孩子]              │
│                                │
│  ○ ● ○                          │
│  ┌──────┐  ┌──────────┐        │
│  │ 稍后  │  │ 完成，开始│        │
│  └──────┘  └──────────┘        │
└──────────────────────────────────┘
```

第 3 页：试试看

```
┌──────────────────────────────────┐
│  ✨                             │
│  准备好了吗？                   │
│                                │
│  试试告诉我你的困扰，           │
│  或者点击下方卡片选择常见场景    │
│                                │
│  不用担心问得不好——              │
│  你越具体，我能帮得越到位        │
│                                │
│  ○ ○ ●                          │
│  ┌──────────────────────┐      │
│  │    开始对话 →         │      │
│  └──────────────────────┘      │
└──────────────────────────────────┘
```

### 实现

纯前端改动，在 `chat.vue` 的 `<view v-if="!chatStore.isInChat">` 内部、现有欢迎区域上方，新增引导 swiper。

- 引导状态存储于 `uni.getStorageSync('onboarding_completed')`
- 引导面板为覆盖层或内嵌 panel，3 页 swiper 横向滑动
- 「稍后设置」不阻塞进入聊天

**孩子信息提交**：复用现有 `POST /v1/users/children` API。

## 6. Technical Considerations

**Dependencies**: 无
**Risks**: 低
**Open Questions**: 无

---

# PRD P0-3: Markdown 渲染

## 1. Problem Statement

AI 经常输出 Markdown 格式的内容（**加粗**、- 列表、### 标题、`代码` 等），但当前聊天界面以纯文本展示。用户看到的是原始 markdown 标记，影响可读性和专业感。

这是 memo.md 中记录的遗留问题（2026-06-26 #1）。

## 2. Goals & Success Metrics

| Goal | Metric | Baseline | Target | Window |
|------|--------|----------|--------|--------|
| AI 消息可读性 | 含 markdown 标记展示的消息占比 | ~60%（估计） | 0% | 上线当天 |

注：这不是一个量化目标，而是一个二进制改进——markdown 要么被渲染，要么没有。

## 3. Non-Goals

- ❌ 不支持完整 Markdown（表格、图片、HTML 等）——只支持 AI 输出中最常见的 6 种格式
- ❌ 不做富文本编辑器

## 4. User Stories

**Story 1**: 作为用户，当 AI 回复包含加粗、列表、标题时，我想看到格式化后的内容，而不是原始标记符号。

**AC**:
- [ ] Given AI 回复含 `**加粗**`, when 渲染, then 显示为**加粗**样式
- [ ] Given AI 回复含 `- 列表项`, when 渲染, then 显示为带缩进的项目符号列表
- [ ] Given AI 回复含 `### 标题`, when 渲染, then 显示为层级标题样式

**Story 2**: 作为用户，当 AI 回复混合了纯文本和 markdown 时，格式不应影响正常阅读。

**AC**:
- [ ] Given 纯文本段落（无 markdown 标记）, when 渲染, then 与当前展示一致
- [ ] Given markdown 和纯文本混合, when 渲染, then 无异常换行或间距问题

## 5. Solution Overview

### 支持格式范围（6 种，覆盖 AI 输出 95% 场景）

| 格式 | Markdown | 渲染效果 |
|------|----------|---------|
| 加粗 | `**文字**` | `<text class="bold">文字</text>` |
| 斜体 | `*文字*` | `<text class="italic">文字</text>` |
| 无序列表 | `- 项目` | 带缩进的项目符号 |
| 有序列表 | `1. 项目` | 带缩进的数字编号 |
| 标题 | `### 标题` (H3-H6) | 不同字号的层级标题 |
| 分隔线 | `---` | 水平分隔线 |

### 实现方案

**方案 A（推荐）：轻量解析器**

在 `miniapp/src/utils/` 下新增 `markdown-parser.js`，实现一个轻量 markdown → 结构化 JSON 的解析器：

```js
// 输入：AI 原始文本
// 输出：段落数组，每段标注 type
[
  { type: 'heading', level: 3, content: '情绪分析' },
  { type: 'paragraph', content: [{ type: 'text', text: '你的孩子正在经历' }, { type: 'bold', text: '分离焦虑' }] },
  { type: 'list', ordered: false, items: ['项目1', '项目2'] },
  { type: 'divider' }
]
```

`message-bubble.vue` 中的纯文本 `<text>` 替换为 `<rich-text>` 或自定义组件，根据解析后的结构化数据渲染。

**为什么不用现有库**：
- 小程序环境限制（npm 包体积、兼容性）
- AI 输出的 markdown 格式非常有限且可预测
- 自写解析器 < 200 行，零依赖，完全可控

**方案 B（备选）：`<rich-text>` 直接渲染**

将 markdown 文本正则替换为 HTML，用 `<rich-text :nodes="htmlContent">` 渲染。更简单但样式控制力弱。

**推荐方案 A**：对样式控制力更强，特别是脚本话术中引号内的内容需要特殊的强调样式。

### 涉及文件

- 新增 `miniapp/src/utils/markdown-parser.js`
- 修改 `miniapp/src/components/message-bubble/message-bubble.vue`（AI 消息的 `<text>` → 结构化渲染）
- 可能需要新增 `miniapp/src/components/rich-content/rich-content.vue`（可复用的富文本渲染组件）

## 6. Technical Considerations

**Dependencies**: 无
**Risks**: 
- 正则匹配边界情况可能导致渲染错误 → 加 fallback：解析失败时回退到纯文本
- 小程序性能 → 解析在 computed 中完成，不重解析

**Open Questions**: 无

---

# PRD P1-1: 成长周报

## 1. Problem Statement

产品当前有两个独立的高价值数据源——AI 对话（揭示家长的焦虑点和困扰主题）和观察记录（捕捉孩子的日常行为瞬间）——但它们在用户侧完全割裂。

用户周三聊了"孩子不愿意写作业"、周五记录了"孩子主动收拾了书包"——这两个事实在数据库里存在，AI 也知道，但用户没看到它们之间的关联。更关键的是，**用户没有每周回来看的理由**。育儿困扰不是每天发生，产品需要一个被动吸引力的周回访钩子。

**证据**：
- 产品逻辑推断：有对话+观察双重数据的用户，目前没有任何聚合层来提炼意义
- 行业参考：Spotify Wrapped、Screen Time 周报、Duolingo 月度报告——"周期性回顾"是成熟的留存机制
- 竞品空白：国内育儿产品在 AI 驱动的个性化洞察方面几乎空白

## 2. Goals & Success Metrics

| Goal | Metric | Baseline | Target | Window |
|------|--------|----------|--------|--------|
| 提升周留存 | 看过 vs 未看周报用户的 30 天回访率差异 | 待埋点 | +10pp | 上线后 60 天 |
| 周报覆盖 | WAU 中看过至少一次周报的比例 | 0% | ≥ 50% | 上线后 30 天 |
| 内容价值 | 周报查看完成率（滚动到底部） | 0% | ≥ 40% | 上线后 30 天 |
| 传播增长 | 周报分享率（分享/查看） | 0% | ≥ 8% | 上线后 90 天 |

## 3. Non-Goals

- ❌ 不包含孩子发展里程碑评估（需标准化量表）
- ❌ 不包含与其他用户的对比（隐私风险 + 样本量不足）
- ❌ 不做复杂图表可视化（V1 聚焦文字叙事）
- ❌ 不支持视频/音频周报
- ❌ 不允许用户手动编辑周报内容（保持 AI 输出单一信源，避免信任问题）
- ❌ 不做周报的"与上次比较"（V2）

## 4. User Personas & Stories

**Primary Persona**: 活跃家长 — 每周有 ≥2 条对话或观察记录的家长，关心育儿质量，希望看到"我在进步"的证据。

> **2026-12-15 变更**：周报产品口径已改为「用户手动生成」（见下方 Story 3 与 docs/project.md §8.12）。Story 1 及其 AC 中"每周日 08:00 自动生成"为历史需求记录；`WeeklyReportTask` 仅作为可选 Quartz 任务保留，默认未在 `sys_job` 中配置。

**Story 1: 自动生成周报** — 作为用户，每周日我想自动收到一份本周的育儿回顾，了解我这周关注了什么、孩子的状态如何。

**AC**:
- [ ] Given 用户本周有 ≥2 条活动记录（对话+观察合计）, when 周日 08:00, then 系统自动生成周报
- [ ] Given 周报已生成, when 用户进入「一刻」页, then 顶部显示周报摘要卡片"📊 本周成长周报已生成 →"
- [ ] Given 用户本周活动记录 <2 条, when 周日, then 不生成周报（数据不足，提示"多记录几个瞬间，下周日为你生成周报"）

**Story 2: 查看完整周报** — 作为用户，我想阅读一份温暖、有叙事性的周报，而不是冷冰冰的数据报告。

**AC**:
- [ ] Given 用户点击周报卡片, when 进入周报详情页, then 按顺序展示：关键词→你关注了什么→你观察到了什么→AI的观察→下周建议
- [ ] Given 周报内容展示, when 用户滚动, then 内容流畅、格式清晰、有适当留白
- [ ] Given 周报底部, when 用户看到, then 显示"分享给家人"和"保存"按钮

**Story 3: 手动触发** — 作为用户，即使不是周日，我也想手动生成一份本周的周报。

**AC**:
- [ ] Given 用户在「一刻」页, when 点击"生成本周周报", then 调用 API 手动触发生成（不依赖定时任务）
- [ ] Given 本周已有周报, when 用户再次手动触发, then 重新生成并覆盖

**Story 4: 周报分享** — 作为用户，我想把本周的成长洞察分享给配偶。

**AC**:
- [ ] Given 用户点击"分享", when 调用分享, then 生成包含周报摘要的精美分享卡片图片
- [ ] Given 分享卡片, when 好友点击, then 跳转到小程序首页（不暴露具体数据，仅做拉新入口）

## 5. Solution Overview

### 周报 Prompt 设计

```
你是一位温暖、专业的儿童教育心理学家。现在请你为一位家长生成本周的
"亲子成长周报"。

# 数据

## 本周 AI 对话记录（家长提出的问题和关注点）
[按时间排列的用户消息列表，过滤掉过于简短的]

## 本周观察记录
[按时间排列的观察记录：日期、内容、心情]

## 用户画像
[已有的结构化用户信息]

# 要求

请以温暖、非评判、鼓励的口吻，生成一份结构化的周报。遵循以下格式：

1. **本周关键词**（3-5个词，如 #情绪管理 #学习习惯）
2. **你关注了什么**（1-2句话概括本周咨询主题，语气："这周你主要关注了..."）
3. **你观察到了什么**（1-2句话概括观察记录，突出闪光瞬间，语气："你记录了X个瞬间，其中..."）
4. **AI的观察**（1-3句话，跨对话+观察的模式发现，语气："基于本周的记录，我注意到..."）
   注意：如果发现积极模式，强调进步；如果发现挑战，提供希望感而非说教
5. **下周一个小建议**（1句话，具体、轻量、可执行，语气："下周或许可以试试..."）

约束：
- 全文不超过 400 字
- 不要使用"你应该"或"你做错了"等评判性语言
- 如果数据不足以得出某个部分的结论，诚实地说"这周的数据还不足以..."
- 始终传递"你已经在努力了，这本身就值得肯定"的态度
```

### 数据流

> 2026-12-15 变更：主链路改为用户在小程序「一刻」页手动点击生成（`POST /api/v1/weekly-report/generate`，异步 PENDING→READY）；下图"周日 08:00 定时任务"仅为可选路径（`WeeklyReportTask` 保留，默认未在 `sys_job` 配置）。

```
周日 08:00 定时任务
    │
    ▼
┌─────────────────────────────────────┐
│ WeeklyReportJob                     │
│ (Spring @Scheduled cron: 0 0 8 ? * SUN) │
└─────────────┬───────────────────────┘
              │
              ▼
┌─────────────────────────────────────┐
│ AiChatService.generateWeeklyReport() │
│                                     │
│ 1. 查询本周 fm_messages (role=user) │
│ 2. 查询本周 fm_child_observations   │
│ 3. 查询 ai_user_profile             │
│ 4. 组装 prompt → 调用 DeepSeek     │
│ 5. 解析 JSON 结果 → 存入 fm_weekly_reports │
└─────────────┬───────────────────────┘
              │
              ▼
┌─────────────────────────────────────┐
│ 小程序端                            │
│                                     │
│ moment.vue：顶部周报卡片            │
│ subpackages/moment/weekly-report：详情页 │
└─────────────────────────────────────┘
```

### 数据库

```sql
CREATE TABLE fm_weekly_reports (
    id            BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id       BIGINT NOT NULL,
    week_start    DATE NOT NULL,
    week_end      DATE NOT NULL,
    keywords      JSON NULL COMMENT '["情绪管理","学习习惯"]',
    concerns_summary TEXT NULL COMMENT '你关注了什么',
    observations_summary TEXT NULL COMMENT '你观察到了什么',
    ai_insight    TEXT NULL COMMENT 'AI的观察',
    weekly_tip    TEXT NULL COMMENT '下周一个小建议',
    full_content  TEXT NULL COMMENT '完整周报文本（用于分享）',
    activity_count INT DEFAULT 0 COMMENT '本周活动记录数',
    is_manual     TINYINT DEFAULT 0 COMMENT '0=自动生成 1=手动触发',
    created_at    DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_week (user_id, week_start),
    INDEX idx_user_created (user_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成长周报表';
```

### API

```
GET  /v1/weekly-report/current
  Query:  ?weekStart=2026-06-29  (默认本周一)
  Response: {
    report: { id, keywords, concernsSummary, ..., createdAt } | null,
    hasEnoughData: true/false,
    activityCount: 5
  }

POST /v1/weekly-report/generate
  Body:   { weekStart: "2026-06-29" }  (可选，默认本周一)
  Response: { report: {...} }
  Note:   如果已有周报则覆盖

GET  /v1/weekly-report/history
  Query:  ?page=1&pageSize=10
  Response: { list: [...], total: 10 }

GET  /v1/weekly-report/{id}
  Response: { report: {...} }
```

### 前端页面

**moment.vue 顶部周报卡片**（仅当本周有周报 or 可手动生成时显示）：

```
┌──────────────────────────────────┐
│ 📊 本周成长周报                  │
│                                  │
│ #情绪管理 #学习习惯 #兄妹关系     │
│                                  │
│ "你主要关注了孩子的作业习惯..."    │
│                                  │
│           查看完整周报 →          │
└──────────────────────────────────┘
```

如果没有周报但数据够：

```
┌──────────────────────────────────┐
│ 📊 本周已记录 5 个瞬间           │
│                                  │
│ 数据够了，要生成一份周报吗？      │
│                                  │
│     [✨ 生成周报]                │
└──────────────────────────────────┘
```

数据不足时：

```
┌──────────────────────────────────┐
│ 🪴 本周记录还不多                 │
│ 多记录几个瞬间，下周日为你生成    │
└──────────────────────────────────┘
```

### 周报详情页（新增：`subpackages/moment/weekly-report.vue`）

一个干净的单页面，从上到下依次展示：

1. 标题："第 N 周 · 亲子成长周报"（N 从用户首次使用算起）
2. 日期范围："6月29日 — 7月5日"
3. 关键词标签行
4. 各段落（温暖排版，大行距，良好留白）
5. 底部操作栏：分享 / 保存

## 6. Technical Considerations

**Dependencies**:
- Quartz 定时任务模块（若依框架已有，直接复用）
- DeepSeek API（已有集成，新增 prompt 变体）

**Known Risks**:
| Risk | L | I | Mitigation |
|------|---|---|-----------|
| AI 生成质量不稳定 | M | H | 先用离线数据跑批量测试（取 10 个真实用户的过去一周数据，跑 prompt 看输出质量）；上线后加周报 👍👎 反馈 |
| 定时任务遗漏用户 | L | M | 做幂等设计；支持手动触发生成 API |
| 数据不足时周报空洞 | H | M | activity_count ≥ 2 才生成；数据少时不强行分析 |
| 用户隐私顾虑 | L | H | 周报语调温暖非评判；不共享给第三方 |

**Open Questions**:
- [ ] 需要先用 10 个真实用户的一周数据，离线跑 prompt，评估周报质量和一致性
- [ ] 微信服务通知模板是否已申请？→ 如果未申请，V1 不做推送，仅静默生成 + 应用内展示

## 7. Launch Plan

| Phase | Audience | Success Gate |
|-------|----------|-------------|
| Internal alpha | 团队（模拟数据） | Prompt 输出质量评审通过 |
| Internal alpha | 团队（真实数据） | 10 份周报质量 ≥ 8/10 人工评分 |
| Full release | 100% | 无 P0 Bug，查看率 ≥ 20% |

---

# PRD P1-2: 观察↔对话可见联动

## 1. Problem Statement

观察记录已经注入了 AI 对话的 system prompt（后端实现），但这个联动对用户是完全不可见的。用户不知道自己记录的"小明主动收拾了书包"会在 3 天后 AI 回复中被引用。**用户感知不到"记录 → AI 更懂我"这个因果链条**，导致观察记录的价值主张弱——用户自然会想："我为什么要花时间记录？"

## 2. Goals & Success Metrics

| Goal | Metric | Baseline | Target | Window |
|------|--------|----------|--------|--------|
| 用户感知联动 | "知道观察会影响AI对话"的用户比例 | 0%（估计） | ≥ 40% | 上线后 30 天用户访谈 |
| 观察记录活跃率 | 每周至少记录 1 次的 WAU 占比 | 待埋点 | +5pp | 上线后 60 天 |
| 引导对话 | 从观察记录页面点击"问问 AI"的次数 | 0 | — | 上线后 30 天（建立基线） |

## 3. Non-Goals

- ❌ 不改变 AI 如何在 system prompt 中使用观察记录（后端逻辑不变）
- ❌ 不做"基于这条观察推荐相关问题"（那是另一个功能）
- ❌ 不在观察记录中展示完整的 AI 引用上下文（太复杂，V2）

## 4. User Stories

**Story 1: AI 回复中标注观察来源** — 作为用户，当 AI 引用了我的观察记录时，我想在回复中看到明确的引用提示。

**AC**:
- [ ] Given AI 回复中引用了某条观察记录, when 渲染消息, then 在相关段落旁显示一个小标记："💡 基于你周二的观察"
- [ ] Given 用户点击引用标记, when 点击, then 滚动到被引用的观察记录位置（或弹出简短 recall）

**Story 2: 观察记录列表显示引用状态** — 作为用户，我想知道哪些观察记录被 AI 在对话中引用过。

**AC**:
- [ ] Given 观察记录被 AI 引用过, when 在历史时间线中展示, then 显示"已被 AI 引用"小标记（如一个小链接图标 🔗）
- [ ] Given 用户点击引用标记, when 点击, then 跳转到引用该记录的对话

**Story 3: 从观察到对话的快捷入口** — 作为用户，在查看历史观察时，我想直接发起一次关于这条记录的 AI 对话。

**AC**:
- [ ] Given 用户在观察记录详情中, when 点击"聊聊这个", then 自动跳转到聊天页，并预填提示词如"我周二记录了XX，能帮我分析一下吗？"

## 5. Solution Overview

### 核心机制：AI 回复中的观察引用标记

这需要在 AI 回复生成过程中增加一个步骤：

1. AI 生成回复时，像现在一样，system prompt 中已经包含了近 7 天观察记录
2. AI 回复完成后（或流式过程中），后端检查回复文本中是否包含与观察记录高度相似的短语（简单的文本匹配 or AI 分析）
3. 如果匹配，在消息的 `content` 中不修改原文，但在消息结构中新增 `observations_referenced` 字段

**简化方案（推荐 V1 采用）**：不自动检测引用，而是在 AI prompt 中要求 AI 在引用观察记录时主动标注：

在现有 system prompt 中追加：
```
如果你在回复中引用了某条观察记录，请用以下格式标注来源：
[ref:observation_id]观察内容摘要[/ref]
例如："[ref:42]你周二记录的'小明主动收拾了书包'[/ref]说明他的自理能力在提升"
```

后端在解析消息时提取 `[ref:...][/ref]`，记录引用关系，前端渲染时替换为带样式的引用标记。

### 数据库改动

**新增表**：无（用消息中嵌入的标记即可）

或**新增引用关系表**（更干净）：
```sql
CREATE TABLE fm_message_observation_refs (
    id               BIGINT PRIMARY KEY AUTO_INCREMENT,
    message_id       BIGINT NOT NULL,
    observation_id   BIGINT NOT NULL,
    created_at       DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_message (message_id),
    INDEX idx_observation (observation_id)
);
```

### 前端改动

**AI 消息中的引用标记**（in `message-bubble.vue`）:

```
┌──────────────────────────────────┐
│ ...我发现小明最近在自理能力方面   │
│ 有了明显进步。                   │
│                                  │
│ 💡 基于你周二的观察               │  ← 小型引用提示
│    "小明主动收拾了书包"          │
│                                  │
│ 这说明他正在建立...              │
└──────────────────────────────────┘
```

**观察记录中的引用状态**（in `moment.vue` 历史列表）:

```
┌──────────────────────────────────┐
│ 😊 今天主动和我分享了学校里的趣事  │
│ 🎯 小明 · 14:30                  │
│ 🔗 被 AI 引用于 7月3日对话    ←  │  ← 新增
└──────────────────────────────────┘
```

**"聊聊这个"快捷入口**（in `moment.vue` 记录卡片中）:

在每条观察记录的 footer 区域，已有的"编辑""删除"旁边增加：
```
[编辑] [删除] [💬 聊聊这个]
```

点击后跳转到聊天页 `chat.vue`，自动调用：
```js
chatStore.startNewChat('观察回顾', '我记录了「' + record.content + '」，能帮我分析一下这意味着什么吗？', childContext)
```

### 涉及文件

| 文件 | 改动 |
|------|------|
| `server/.../AiChatService.java` | System prompt 追加 ref 标注指令；解析 `[ref:...][/ref]` 并存储引用关系 |
| 新增 `V10__observation_refs.sql` | fm_message_observation_refs 表 |
| `miniapp/src/components/message-bubble/message-bubble.vue` | 渲染引用标记 |
| `miniapp/src/components/insight-block/insight-block.vue` | 洞察中也可能展示引用 |
| `miniapp/src/pages/moment/moment.vue` | 记录列表添加引用状态 + "聊聊这个"按钮 |
| `miniapp/src/store/chat.js` | 支持从外部页面跳转并自动发消息 |

## 6. Technical Considerations

**Dependencies**:
- P0-1（AI 反馈）不影响，可并行开发
- P1-1（成长周报）不影响，可并行开发

**Risks**:
| Risk | L | I | Mitigation |
|------|---|---|-----------|
| AI 不总是按要求使用 `[ref:]` 标记 | M | M | Prompt 中加重约束；后端做正则兜底匹配 |
| 文本匹配误判（匹配到不相关的观察） | L | L | 正则匹配 `[ref:N]...[/ref]` 是确定性解析，无误判 |

**Open Questions**: 无

## 7. Launch Plan

| Phase | Audience | Success Gate |
|-------|----------|-------------|
| Internal test | 团队 | 引用标记渲染正常 + 跳转流畅 |
| Full release | 100% | 无 P0 Bug |

---

# Appendix: 跨 PRD 共享基础设施

以下基础设施在所有 PRD 中被复用：

| 基础设施 | 被哪些 PRD 依赖 | 状态 |
|---------|---------------|------|
| `fm_messages` 表 | P0-1, P1-1, P1-2 | 已有 |
| `fm_child_observations` 表 | P1-1, P1-2 | 已有 |
| `AiChatService` | P1-1, P1-2 | 已有 |
| Quartz 定时任务 | P1-1 | 若依框架已有 |
| `chatStore` (Pinia) | P0-2, P1-2 | 已有 |
| `moment.vue` | P1-1, P1-2 | 已有 |

### 新增表汇总

| 表 | PRD | 说明 |
|----|-----|------|
| `fm_message_feedback` | P0-1 | AI 回复反馈（👍/👎） |
| `fm_weekly_reports` | P1-1 | 成长周报 |
| `fm_message_observation_refs` | P1-2 | 消息↔观察引用关系 |
