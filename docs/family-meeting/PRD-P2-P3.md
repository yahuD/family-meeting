# PRD Pack: P2-1 → P2-4

**Status**: Draft | **Author**: Alex **Date**: 2026-07-15 **Version**: 1.0
**Stakeholders**: Eng Lead, 小程序开发

---

本文件包含以下 PRD：

| # | PRD | 优先级 | 工作量 |
|---|-----|--------|--------|
| P2-1 | 成长月报 | P1 | ❌ 已取消（2026-12-15） |
| P2-2 | 用户活跃追踪 | P0 | S（1-2 人天） |
| P2-3 | 周报生成提醒（微信订阅消息） | P1 | M（1-2 人周） |
| P2-4 | 沉默用户分层召回 | P2 | M（1-2 人周） |

> P0-1 ~ P1-2 已交付（详见 [PRD-P0-P1.md](PRD-P0-P1.md)），P1-3（限额策略优化）仍待实现。

---

# PRD P2-1: 成长月报（❌ 2026-12-15 已取消）

> **决策记录**：产品评估后决定不做成长月报。理由：周报覆盖率本身尚未稳定（自动生成默认未启用），长周期报表的前置数据密度不足；同时本次收敛下线了收藏洞察/分享奖励等低使用功能，月报会增加新的空数据面。此文件保留作为决策痕迹，后续不再排期。

## 1. Problem Statement

**当前状态**: 成长周报已完整上线（2026-07-02），用户每周日可见一份 AI 生成的周报（**2026-12-15 变更**：周报改为用户手动生成，本文所述"每周日自动生成"为历史口径）。但周报时间窗口仅 7 天，无法提供长周期视角下的趋势性洞察。

**用户痛点**: 周报回答"这周我做了什么"，但家长真正需要的是"这个月孩子在哪个方向成长了"。7 天不足以看到行为变化规律、AI 关注焦点的演变、以及孩子成长的连贯叙事。

**证据**:
- 业内产品对标：几乎所有"周报"类产品都有月报/年报作为自然延伸
- 月报是周报需求的月度时态版本，用户已理解"AI 帮我回顾"这套语言
- 如果用户对周报查看率 > 25%，则对月报的需求是自然衍生，零额外教育成本

**不做月报的代价**: 产品价值停留在"工具"层而非"伙伴"层，长期留存缺少强周期性锚点。

## 2. Goals & Success Metrics

| Goal | Metric | Baseline | Target | Window |
|------|--------|----------|--------|--------|
| 用户查看月报 | 月报查看率（有月报且已查看的用户占比） | 0% | >= 25% | 生成后 30 天 |
| 月报覆盖活跃用户 | 月报覆盖率（活跃用户中有月报的比例） | 0% | >= 60% | 每月 |
| 月报驱动留存 | 月报用户 vs 无月报用户 60 天留存 | — | +8pp | 60 天队列 |
| 用户分享月报 | 月报分享率 | 0% | >= 5% | 生成后 30 天 |
| 生成稳定可靠 | 月报生成成功率 | — | >= 95% | 每月 |

**前置验证**: 如果埋点数据显示周报查看率 < 15%，月报优先级从 P1 降为 P2。

## 3. Product Design

### 3.1 月报 vs 周报：差异化价值

月报不是"汇总 4 份周报"，而是提供周报无法提供的长周期洞察：

| 维度 | 周报 | 月报 |
|------|------|------|
| 时间窗口 | 7 天 | 自然月（28-31 天） |
| 核心问题 | "这周我和孩子经历了什么？" | "这个月孩子在哪些方向上成长了？" |
| 数据粒度 | 每条观察+对话概览 | 聚合趋势 + 关键里程碑 |
| AI 角色 | 观察者（observer） | 分析者（analyst），找模式、找变化 |
| 情感基调 | 实用、即时建议 | 温暖、回顾性叙事、"成长故事" |

### 3.2 月报独有内容（周报没有的）

1. **月度关键词演变**: 本月出现了哪些新关键词？哪些持续？哪些消退？（如"情绪管理"从高频→低频，说明干预有效）
2. **AI 对话主题分布**: 本月你在聊什么？（文本描述：情绪管理占 40%、学习习惯占 25%、社交 15%...）
3. **闪光时刻**: 挑选 2-3 个本月观察记录中的动人瞬间，连成叙事
4. **成长轨迹小记**: 基于全月数据的连贯成长叙事
5. **月度金句**: 从本月 AI 回复中摘取 1-2 条最有启发性的洞察
6. **下月关注方向**: 替代周报的"下周建议"（跨度太大不实用）

### 3.3 月报削减的内容（相比周报）

- 不逐条罗列观察记录（周报已涵盖），只提炼模式
- 不写"下周建议"，改为"下月关注方向"

## 4. Technical Design

### 4.1 数据库

```sql
-- V12__monthly_reports.sql
CREATE TABLE IF NOT EXISTS fm_monthly_reports (
    id                  BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id             BIGINT NOT NULL,
    month_start         DATE NOT NULL COMMENT '报告月第一天',
    month_end           DATE NOT NULL COMMENT '报告月最后一天',
    keywords            JSON NULL COMMENT '关键词+趋势标记',
    theme_distribution  JSON NULL COMMENT '对话主题分布',
    growth_narrative    TEXT NULL COMMENT '成长轨迹小记',
    golden_insights     JSON NULL COMMENT '月度金句',
    highlight_moments   JSON NULL COMMENT '闪光时刻',
    observation_trend   TEXT NULL COMMENT '观察记录趋势总结',
    monthly_direction   TEXT NULL COMMENT '下月关注方向',
    full_content        TEXT NULL COMMENT '完整月报文本（分享用）',
    activity_count      INT DEFAULT 0 COMMENT '当月活动记录数',
    weekly_report_count INT DEFAULT 0 COMMENT '当月关联的周报数',
    status              VARCHAR(20) DEFAULT 'PENDING',
    is_manual           TINYINT DEFAULT 0,
    created_at          DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_month (user_id, month_start),
    INDEX idx_user_created (user_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成长月报表';
```

### 4.2 数据来源

| 数据 | 来源 | 用途 |
|------|------|------|
| 本月对话消息 | `fm_messages` (created_at 在当月) | 分析咨询主题分布、高频关键词 |
| 本月观察记录 | `fm_child_observations` (observed_at 在当月) | 提炼成长轨迹、闪光时刻、情绪趋势 |
| AI 用户画像 | `ai_user_profile` | 注入 system prompt 提供个性化背景 |
| 本月周报 (V2) | `fm_weekly_reports` | 辅助 AI 捕捉周报间的一致性发现 |

### 4.3 生成逻辑

- **触发**: 每月 1 日 09:00 定时任务
- **阈值**: `MIN_MONTHLY_ACTIVITY_COUNT = 4`（当月至少 4 条观察+对话 OR 至少 1 份周报）
- **生成**: 独立调用 DeepSeek API，专用 monthly report prompt，不从周报汇总
- **原因**: AI 需要看完整原始数据才能发现跨周模式，汇总文本会丢失信号

### 4.4 API

```
GET    /api/v1/monthly-report/current?monthStart=
POST   /api/v1/monthly-report/generate
GET    /api/v1/monthly-report/history?page=&pageSize=
GET    /api/v1/monthly-report/{id}
```

### 4.5 定时任务

- 任务名称: `成长月报自动生成`
- 调用目标: `monthlyReportTask.generateMonthlyReports()`
- Cron: `0 0 9 1 * ?`（每月 1 日 09:00）

## 5. UI/UX Design

### 小程序端

**月报详情页** (新增 `subpackages/moment/monthly-report.vue`):
- 顶部: 月份标识 + 温馨插画
- 分段展示:
  1. 本月关键词云 — 气泡式，颜色区分新增/持续/消退
  2. 对话主题分布 — CSS 环形图（不引入第三方图表库）
  3. 闪光时刻 — 卡片轮播（日期+观察摘录+AI 评价）
  4. 成长轨迹小记 — 叙事文本，暖色调背景
  5. 月度金句 — 引用卡片
  6. 下月关注方向 — 简洁建议
- 底部: 分享按钮

**入口**:
1. 周报详情页底部"查看本月成长月报"卡片
2. 历史周报列表页顶部 Tab 切换（本周报/本月报）
3. 我的页"成长报告"统一入口

**复用原则**:
- 状态卡片组件复用（PENDING/READY/FAILED）
- 分享逻辑复用
- 详情页布局结构复用（可抽取 report-detail 通用组件）

### 管理后台

- 仪表盘: 本月周报/月报双指标展示
- 新增菜单 "月报管理": 列表 + 月份/状态/用户筛选 + 手动重新生成 + 详情查看

## 6. User Stories

**Story 1**: 作为连续使用 3 周的家长，我想在月初看到上月成长月报，了解孩子持续性的进步和变化。

**Story 2**: 作为忙碌的家长，我想一眼看出这个月和上个月的核心变化，而不是读一大段文字。

**Story 3**: 作为运营人员，我需要在管理后台查看和手动管理用户的月报。

## 7. 分阶段交付

| 阶段 | 范围 | 工作量 |
|------|------|--------|
| MVP (P1) | 后端 + API + 定时任务 + 小程序详情页 | 2-3 人周 |
| V1 (P2) | 多入口打通 + 管理后台列表 | 1 人周 |
| V2 (P3) | 上月对比、图表组件、分享海报 | 1-2 人周 |

## 8. 风险

| 风险 | 缓解 |
|------|------|
| 周报查看率 < 15%，月报无受众 | 上线前查看实际数据，不满足条件降为 P2 |
| AI 月报质量不如周报（数据量大但更难抓住重点） | 投入 1 天做 prompt engineering + 真实数据测试 |
| 月报生成时间过长（4 倍数据量） | 限制 prompt 输入长度，采用同周报截断策略 |

---

# PRD P2-2: 用户活跃追踪

## 1. Problem Statement

当前 `fm_users` 表没有任何用户活跃追踪字段（无 `last_login`、`last_active`、`login_count`）。所有推送策略、用户分层、沉默召回的前提都是知道用户"什么时候最后来过"。没有活跃追踪，一切推送工作都无法开展。

## 2. Goals

- 为 `fm_users` 表建立用户活跃时间追踪
- 实现方式对现有业务代码零侵入
- 支持后续推送策略的用户分层查询

## 3. Technical Design

### 3.1 数据库改动

```sql
-- V13__user_activity_tracking.sql
ALTER TABLE fm_users
    ADD COLUMN last_active_at   DATETIME NULL COMMENT '最近一次活跃时间',
    ADD COLUMN first_active_at  DATETIME NULL COMMENT '首次活跃时间',
    ADD COLUMN active_day_count INT DEFAULT 0 COMMENT '累计活跃天数',
    ADD COLUMN login_count      INT DEFAULT 0 COMMENT '累计登录次数';

CREATE TABLE IF NOT EXISTS fm_user_activity_log (
    id            BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id       BIGINT NOT NULL,
    activity_type VARCHAR(32) NOT NULL COMMENT 'login|chat|observation|report_view',
    created_at    DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_created (user_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户活跃日志表';
```

### 3.2 实现方式

**方案: AOP 切面 + 异步更新**

```java
// 1. 定义 @TrackActivity(activityType) 注解
// 2. 在目标方法上加注解
// 3. 切面异步更新 fm_users.last_active_at + fm_user_activity_log
// 4. Redis 去重: active:{userId}:{date}（当天过期），同一天只写一次 MySQL
```

### 3.3 活跃判定规则

以下任一操作视为"活跃"：
- 微信登录（`POST /api/v1/auth/wechat-login`）
- 发送 AI 对话消息（`POST /api/v1/chat/stream`）
- 创建观察记录（`POST /api/v1/observations`）
- 查看周报详情（`GET /api/v1/weekly-report/{id}`）
- 查看月报详情（`GET /api/v1/monthly-report/{id}`，月报上线后）

### 3.4 为什么用 AOP 而不是改每个 Controller

- 活跃追踪是横切关注点，AOP 是最合适的解耦方式
- 新增业务接口时只需加注解，不会忘记更新活跃时间
- 出 Bug 只影响切面逻辑，不影响业务
- 配合 Redis 去重，写压力可控

## 4. 工作量

S（1-2 人天），无外部依赖。

## 5. 优先级判定

**P0** — 这是所有推送和用户分析工作的基础设施。没有活跃追踪，后续 P2-3、P2-4 无法开展。

---

# PRD P2-3: 周报生成提醒（微信订阅消息）

## 1. Problem Statement

> **前置条件变更（2026-12-15）**：周报口径已改为"用户手动生成"，默认不再有每周日自动生成（`WeeklyReportTask` 仅作为可选 Quartz 任务保留，迁移不种子化）。若后续要做本推送，需先决定是否恢复自动生成，否则"周报已生成"提醒将失去触发时机。

周报每周日自动生成，但用户不知道。用户唯一看到周报的方式是主动打开小程序——这恰好是育儿类产品最大的流失模式：用户遇到困扰才打开，平时不记得。

**微信订阅消息约束**:
- 用户必须主动点击触发订阅弹窗，不能默认订阅
- 每次订阅授权仅对一次推送有效（一次性订阅）
- 长期订阅模板申请门槛高，可能被拒
- 企业主体可申请，审核 1-7 个工作日

## 2. Goals & Success Metrics

| Goal | Metric | Baseline | Target | Window |
|------|--------|----------|--------|--------|
| 用户订阅提醒 | 有周报的用户中订阅提醒的比例 | 0% | >= 15% | 上线后 30 天 |
| 推送成功触达 | 推送成功数 / 应推总数 | 0% | >= 80% | 每周 |
| 推送驱动回访 | 推送 → 查看周报转化率 | 0% | >= 30% | 每周 |
| 不骚扰用户 | 推送投诉/退订率 | 0% | < 1% | 上线后 90 天 |

## 3. Product Design

### 3.1 用户流程

```
用户看到"订阅提醒"入口 → 点击 → wx.requestSubscribeMessage({ tmplIds })
→ 用户同意 → 后端记录订阅 → 开关变为"已订阅"
→ 每周日 08:10 周报生成完毕 → 后端推送模板消息
→ 用户点击服务通知 → 跳转小程序周报详情页
```

### 3.2 订阅入口（4 处）

1. **周报详情页底部** — "生成后提醒我"开关按钮（铃铛图标）
2. **周报卡片（未生成时）** — "生成后通知我"按钮（与"立即生成"并排）
3. **"我的 → 通知设置"** — 周报提醒/月报提醒开关
4. **AI 对话结束后** — 温和引导："想每周收到成长小结？订阅周报提醒"（不强制弹出）

### 3.3 微信模板消息设计

```
模板名称: 成长报告生成提醒
类目: 教育 > 教育信息服务
示例:
  事项: 本周成长报告已生成
  时间: 2026年7月13日-7月19日
  摘要: 本周记录了5条观察、3次AI对话，关键词：情绪管理、社交能力
  备注: 点击查看完整周报
```

### 3.4 跳转逻辑

- 周报提醒 → `/subpackages/moment/weekly-report?id={reportId}`
- 月报提醒 → `/subpackages/moment/monthly-report?id={reportId}`

## 4. Technical Design

### 4.1 数据库

```sql
-- V14__push_subscriptions.sql
CREATE TABLE IF NOT EXISTS fm_push_subscriptions (
    id             BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id        BIGINT NOT NULL,
    template_id    VARCHAR(64) NOT NULL COMMENT '微信模板ID',
    type           VARCHAR(32) NOT NULL COMMENT 'report|recall|system',
    status         VARCHAR(16) DEFAULT 'active' COMMENT 'active|expired|cancelled',
    subscribed_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    last_push_at   DATETIME NULL,
    push_count     INT DEFAULT 0,
    INDEX idx_user_type (user_id, type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户订阅消息记录';

CREATE TABLE IF NOT EXISTS fm_push_log (
    id             BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id        BIGINT NOT NULL,
    template_id    VARCHAR(64),
    template_type  VARCHAR(32),
    content        TEXT COMMENT '推送内容快照',
    status         VARCHAR(16) COMMENT 'success|fail|rate_limited',
    error_msg      VARCHAR(512),
    created_at     DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_created (user_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='推送日志表';
```

### 4.2 新增 Service

- `WechatSubscribeMessageService`: 封装微信 `subscribeMessage.send` API
- `PushSchedulerService`: 定时推送调度

### 4.3 定时任务

| 任务 | Cron | 逻辑 |
|------|------|------|
| 周报推送 | `0 10 8 ? * SUN` | 周报生成后 10 分钟，向已订阅用户推送 |
| 月报推送 | `0 10 9 1 * ?` | 月报生成后 10 分钟，向已订阅用户推送 |
| 订阅清理 | `0 0 3 * * ?` | 每日凌晨清理过期/取消的订阅 |

### 4.4 sys_config 新增配置

| config_key | 示例值 | 说明 |
|---|---|---|
| `familymeeting.push.enabled` | `true` | 推送总开关 |
| `familymeeting.push.reportTmplId` | `[申请后填入]` | 周报提醒模板ID |
| `familymeeting.push.recallTmplId` | `[申请后填入]` | 用户召回模板ID |
| `familymeeting.push.dailyLimit` | `3` | 每日最大推送数（全局） |
| `familymeeting.push.quietStartHour` | `22` | 免打扰起始（22:00） |
| `familymeeting.push.quietEndHour` | `08` | 免打扰结束（08:00） |

## 5. 分阶段交付

| 阶段 | 范围 | 工作量 | 依赖 |
|------|------|--------|------|
| MVP (P1) | 周报推送（订阅+发送+小程序入口） | 1-2 人周 | P2-2 + 微信模板审核通过 |
| V1 (P2) | 月报推送 + "我的→通知设置" | 0.5 人周 | P2-1 月报上线 |
| V2 (P3) | 管理后台推送配置+日志+效果看板 | 1 人周 | — |

---

# PRD P2-4: 沉默用户分层召回

## 1. Problem Statement

即使产品提供价值，育儿场景的使用频率天然低于遗忘频率。没有召回机制，沉默用户几乎不可能自然回流。但推送召回需要非常谨慎——骚扰用户比不推送更糟糕。

**核心原则**: 先做"正向推送"（周报提醒）建立推送通道和用户信任，再扩展到"召回推送"。正向推送的订阅转化率和接受度远高于召回。

## 2. Goals & Success Metrics

| Goal | Metric | Baseline | Target | Window |
|------|--------|----------|--------|--------|
| 召回沉默用户 | 收到召回推送后 7 天内回访比例 | 0% | >= 8% | 上线后 60 天 |
| 不骚扰用户 | 连续推送未点击自动停止的用户比例 | 0% | < 5% | 上线后 90 天 |
| 降低沉默占比 | 14 天以上未活跃用户的比例 | 待 P2-2 上线 | < 40% | 上线后 60 天 |

## 3. Product Design

### 3.1 用户分层

| 分层 | 天数 | 策略 |
|------|------|------|
| **活跃用户** | ≤7 天 | 仅服务通知（周报生成等），不推送召回内容 |
| **轻度沉默** | 7-14 天 | 不推送——给用户自然回访的时间窗口 |
| **中度沉默** | 14-30 天 | 温和召回，个性化价值提示，30 天内最多 1 次 |
| **重度沉默** | 30-60 天 | 最后一次尝试召回 |
| **流失** | 60+ 天 | 停止推送，不再触达 |

### 3.2 召回消息文案策略

- 用**好奇心**驱动，不用压力感："你关注的'情绪管理'话题有新洞察" > "快回来看看吧"
- **个性化**: 有孩子信息带名字（"小明最近..."）；有话题偏好引用话题
- **不暴露细节**: 不在推送中显示敏感育儿内容

### 3.3 模板设计

```
模板名称: 育儿成长提醒
类目: 教育 > 教育信息服务
示例:
  事项: 小明最近有什么新变化？
  时间: [日期]
  摘要: 你已经两周没记录了，AI 教练准备了一些新的育儿洞察等你发现
  备注: 点击回到家晤
```

## 4. Technical Design

### 4.1 定时任务

| 任务 | Cron | 逻辑 |
|------|------|------|
| 沉默召回 | `0 0 10 * * ?` | 每日 10:00 检查 14-30 天沉默用户，满足条件则推送 |

### 4.2 保护机制

- **夜间免打扰**: 22:00-08:00 不推送
- **频率控制**: 同一用户 30 天内最多 1 次召回推送
- **自动停止**: 连续 3 次推送用户未点击，自动停止向该用户推送
- **全局限额**: 每日最大推送数限制

### 4.3 sys_config 新增

| config_key | 示例值 | 说明 |
|---|---|---|
| `familymeeting.push.recallIntervalDays` | `30` | 同一用户召回最小间隔天数 |
| `familymeeting.push.maxConsecutiveNoClick` | `3` | 连续未点击自动停止阈值 |

## 5. 分阶段交付

| 阶段 | 范围 | 工作量 | 依赖 |
|------|------|--------|------|
| MVP (P2) | 14-30 天温和召回 + 保护机制 | 1-2 人周 | P2-2 + P2-3 流程跑通 |
| V1 (P3) | 个性化召回文案 + 管理后台分层查询 | 1 人周 | — |

---

## 总体依赖关系

```
P2-2 (活跃追踪) ──┬──► P2-3 (周报推送)
                  │        │
                  │        └──► P2-4 (沉默召回)
                  │
                  └──► 用户分层数据
                  
微信模板申请 ────► P2-3 (周报推送)
                  │
                  └──► P2-4 (沉默召回)

P2-1 (月报) — 独立，无外部依赖
```

## 建议执行节奏

| 周次 | 事项 |
|------|------|
| Week 1 | P2-2 活跃追踪 + 微信模板申请提交 |
| Week 2-3 | P2-1 月报 MVP（后端+小程序） |
| Week 3-4 | P2-3 周报推送 MVP（依赖模板审核通过） |
| Week 5+ | P2-4 沉默召回 + P2-1 月报 V1 |
