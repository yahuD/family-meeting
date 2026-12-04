# 📚 家晤项目文档导航

> 本项目当前仅一条产品线（家晤 APP）。父母型格小程序已于 2026-11-30 下线，相关文档归档至 `archive/`。

## 🗺️ 快速索引

| 我想查看... | 去哪里 |
|---|---|
| 项目架构、技术栈、部署 | [`project.md`](./project.md) |
| 最新工作日志、变更备忘 | [`memo.md`](./memo.md) |
| 家晤 APP 的 PRD 与规划 | [`family-meeting/`](./family-meeting/) |
| 微信公众号合作与投放 | [`marketing/`](./marketing/) |
| HTML 原型、UI 设计资源包 | [`assets/`](./assets/) |
| 已下线产品 / 过期文档 | [`archive/`](./archive/) |

---

## 📁 目录结构说明

### 🏠 根目录（全项目通用）

| 文件 | 说明 |
|---|---|
| `project.md` | 项目总览、架构设计、迁移计划（**核心文档**，CLAUDE.md 引用） |
| `memo.md` | 工作日志与需求备忘录（高频访问） |
| `README.md` | 本文件——文档导航索引 |

### 🏠 `family-meeting/` — 家晤 APP 产品线

聚焦亲子关系成长的智能平台（AI 对话、观察记录、成长周报、育儿风格探索）。

| 文件 | 说明 |
|---|---|
| `PRD-P0-P1.md` | P0/P1 优先级需求文档 |
| `PRD-P2-P3.md` | P2/P3 优先级需求文档 |
| `product-roadmap.md` | 产品路线图 |
| `chat-ux-optimization.md` | 聊天体验优化方案（2026-07-16 上线） |
| `assessment-parenting-style.md` | **育儿风格探索唯一事实来源**（题库/计分/合规红线/API 契约，CLAUDE.md 引用） |
| `unionid-and-seed-users.md` | UnionID 合并策略与种子用户招募方案 |
| `commercialization.md` | 商业化策略 |
| `figma-design-prompt.md` | Figma 设计 Prompt |
| `redesign-handdrawn.md` | 手绘涂鸦风设计史（含父母型格时期） |
| `user-faq.md` | 用户常见问题 |

### 📣 `marketing/` — 公众号合作与增长

| 文件 | 说明 |
|---|---|
| `公众号合作执行方案-2026-08-20.md` | 号主合作全流程 |
| `公众号评论区引流.md` | 评论区引流玩法 |
| `公众号聚合功能评估-2026-08-20.md` | 聚合评估 |
| `2周投放排期表.md` | 投放排期（父母型格部分已失效） |
| `评论区文案-备忘录速查.txt` | 文案速查 |

### 📦 `assets/` — 资源附件

大型二进制资源与静态原型。

| 文件 | 说明 |
|---|---|
| `prototype.html` | HTML 原型（独立可预览） |
| `小程序-UI-重新设计.zip` | UI 重设计资源包（2026-07-23，含两端资源） |

### 🗄️ `archive/` — 归档

已下线产品或已被替代的文档，保留仅供历史追溯，**请勿使用**。

| 文件 / 目录 | 归档原因 |
|---|---|
| `parent-type/` | 父母型格小程序已下线（2026-11-30），PRD/设计/评审资料整体归档 |
| `competition/` | 2026 微信小程序开发大赛已结束，参赛材料归档 |
| `competition-intro-parent-type.md` | 已被 `archive/parent-type/competition-intro.md`（v2）替代 |
| `GLOSSARY.md` | 全篇为父母型格术语，随身产品下线归档 |

---

## 🔧 维护约定

- **新增文档时**：按主题放入对应子目录；跨主题的通用内容放根目录
- **重命名 / 移动核心文档时**：同步更新 `CLAUDE.md` 中的路径引用（当前引用点：`project.md`、`memo.md`、`family-meeting/assessment-parenting-style.md`）
- **文档过期时**：不删除，移入 `archive/` 并在本 README 标注归档原因
- **命名规范**：子目录内不重复目录前缀（如 `family-meeting/redesign-handdrawn.md` 而非 `family-meeting/family-meeting-redesign.md`）

_最近整理时间：2026-11-30（父母型格下线归档）_