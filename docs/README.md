# 📚 家晤项目文档导航

> 本项目包含两条产品线，共用同一套后端。文档按产品线 + 主题分类组织，便于快速定位。

## 🗺️ 快速索引

| 我想查看... | 去哪里 |
|---|---|
| 项目架构、技术栈、部署 | [`project.md`](./project.md) |
| 最新工作日志、变更备忘 | [`memo.md`](./memo.md) |
| 家晤 APP 的 PRD 与规划 | [`family-meeting/`](./family-meeting/) |
| 父母型格小程序的设计与规则 | [`parent-type/`](./parent-type/) |
| 微信小程序开发大赛资料 | [`competition/`](./competition/) |
| HTML 原型、UI 设计资源包 | [`assets/`](./assets/) |
| 已过期的旧版本文档 | [`archive/`](./archive/) |

---

## 📁 目录结构说明

### 🏠 根目录（全项目通用）

| 文件 | 说明 |
|---|---|
| `project.md` | 项目总览、架构设计、迁移计划（**核心文档**，CLAUDE.md 引用） |
| `memo.md` | 工作日志与需求备忘录（高频访问） |
| `README.md` | 本文件——文档导航索引 |

### 🏠 `family-meeting/` — 家晤 APP 产品线

聚焦亲子关系成长的智能平台（AI 对话、观察记录、成长周报）。

| 文件 | 说明 |
|---|---|
| `PRD-P0-P1.md` | P0/P1 优先级需求文档 |
| `PRD-P2-P3.md` | P2/P3 优先级需求文档 |
| `product-roadmap.md` | 产品路线图 |
| `chat-ux-optimization.md` | 聊天体验优化方案（2026-07-16 上线） |
| `commercialization.md` | 商业化策略 |
| `figma-design-prompt.md` | Figma 设计 Prompt |

### 👨‍👩‍👧 `parent-type/` — 父母型格产品线

基于 Baumrind 四型教养理论的育儿风格探索独立小程序（参赛 2026 微信小程序开发大赛）。

| 文件 | 说明 |
|---|---|
| `assessment-parenting-style.md` | **育儿风格探索唯一事实来源**（题库/计分/合规红线/API 契约，CLAUDE.md 引用） |
| `design-prompt.md` | 父母型格视觉设计 Prompt |
| `ai-design-prompts.md` | AI 生成设计资源的 Prompt 集合 |
| `competition-intro.md` | 父母型格参赛介绍（v2 最新版） |

### 🏆 `competition/` — 微信小程序开发大赛

竞赛相关的策略、介绍、宣传物料。

| 文件 | 说明 |
|---|---|
| `competition-strategy-discussion.md` | **竞赛策略讨论**（含 UnionID 合并、种子用户策略，CLAUDE.md 引用） |
| `intro-family-meeting.md` | 家晤竞赛介绍（Markdown 源文档） |
| `intro-family-meeting.html` | HTML 渲染版 |
| `intro-family-meeting.pdf` | PDF 打印版 |
| `miniapp-qrcode.jpg` | 小程序二维码 |
| `generate-pdf.js` | PDF 生成脚本 |

### 📦 `assets/` — 资源附件

大型二进制资源与静态原型。

| 文件 | 说明 |
|---|---|
| `prototype.html` | HTML 原型（独立可预览） |
| `小程序-UI-重新设计.zip` | UI 重设计资源包（2026-07-23） |

### 🗄️ `archive/` — 归档

已被新版完全替代的旧文档，保留仅供历史追溯，**请勿使用**。

| 文件 | 归档原因 |
|---|---|
| `competition-intro-parent-type.md` | 已被 `parent-type/competition-intro.md`（v2）替代 |

---

## 🔧 维护约定

- **新增文档时**：先判断归属产品线，放入对应子目录；跨产品线的通用内容放根目录
- **重命名 / 移动核心文档时**：同步更新 `CLAUDE.md` 中的路径引用（当前引用点：`project.md`、`memo.md`、`parent-type/assessment-parenting-style.md`、`competition/competition-strategy-discussion.md`）
- **文档过期时**：不删除，移入 `archive/` 并在本 README 标注归档原因
- **命名规范**：子目录内不重复目录前缀（如 `parent-type/design-prompt.md` 而非 `parent-type/parent-type-design-prompt.md`）

_最近整理时间：2026-07-27_
