# 小红书推广配套开发计划（2026-08-19）

> **背景**：产品负责人判断当下根本问题是「推广效果极差、用户样本不足、真实需求未验证」，选定**小红书内容获客**为主攻线（单人作战）。本文件记录支撑该推广线的配套开发计划。详见 `docs/parent-type/product-value-breakthrough-2026-08-19.md`（价值破局讨论）。

## 一、现状盘点

| 项目 | 现状 |
|---|---|
| 结果页海报 | ✅ 原有 canvas 375×500（3:4，小红书标准竖图比例），仅用于"存相册发朋友圈" |
| 后端风格分布 | ✅ 已有 `GET /v1/assessments/admin/stats` → `AssessmentService.getAdminStats()`（管理端分布统计），聚合逻辑可复用 |
| 缺口 | ① 海报的小红书封面感 + 分享入口区分；② 公开风格分布聚合端点；③ 风格地图报告图 |

## 二、P0 · 结果页海报适配小红书 — ✅ 已完成（2026-08-19）

**目标**：海报从小红书场景看"想点进来测"，用户明确知道存下来可发小红书。

### 改动清单（`parent-type/src/subpackages/assessment/result.vue`）

| 改动 | 说明 |
|---|---|
| `savePoster()` 海报内容增强 | 顶部加封面主钩子文案「测一测 你是哪种育儿风格」（23px）+ 风格特征一句话（`styleCards[style].tagline`，13px，超长自动截断） + 人物称号降为小字 |
| 文本截断工具 `clipText()` | 新增，canvas 文本超出宽度时尾部截断补省略号 |
| 分享面板单入口 | 「保存海报到相册」（sparkle 图标 / 薄荷绿）；发小红书/朋友圈已合并，预览浮层提示「保存后可分享到朋友圈或小红书」 |
| `savePoster(platform)` | `xiaohongshu` / `moments` 两平台，保存成功 toast 文案区分 |
| 样式 | 新增 `.share-to-xhs`（`$crayon-peach-soft`） |

**同日迭代（修复"海报纯文字、缺历史人物图" + 预览）**：
| 改动 | 说明 |
|---|---|
| 历史人物头像入图 | 修复根因——原海报**从未 `drawImage`**，只有文字。现用 `uni.getImageInfo` 下载 `figure.image` 为本地路径后居中绘制 84×84 头像（失败则纯文字兜底） |
| 居中布局 | 封面钩子 → 头像 → "我是"+风格名 → tagline → 人物称号 → 引导语，全部水平居中（新增 `centerX()`） |
| **海报预览** | 交互改为「生成 → 弹预览 → 确认保存」：新增 `posterPreview` ref + 预览浮层（`poster-preview-overlay`，z-index 1001），`confirmSavePoster()` 确认才存相册，避免"存了才发现难看" |
| **合并单入口** | 发小红书/发朋友圈行为完全一致，合并为「保存海报到相册」单按钮（去除 `savePoster(platform)` 参数与 `posterPlatform` ref），预览浮层加提示「保存后可分享到朋友圈或小红书」 |

### 验证
- ✅ `npm run build:mp-weixin` 构建通过
- 待真机验证：canvas 字体/排版、头像下载、预览浮层在各机型表现（微信开发者工具勾"不校验合法域名" + 真机预览）；`fm.demo-dev.cn` 需为 downloadFile 合法域名（结果页主卡图正常说明大概率已配）

## P0.5 · 海报小程序码（✅ 2026-08-19 完成）

**目的**：海报底部加小程序码，朋友圈/微信群扫码直达测评页，缩短转化链路；`scene=poster` 做渠道区分。

### 合规
微信官方 `getUnlimited` 接口是标准能力，海报**不带诱导分享文案**（"转发解锁/集赞"等）即合规；海报育儿措辞仍守"探索/测一测"。

### 改动清单
| 端 | 位置 | 说明 |
|---|---|---|
| 后端 | `WechatService` | `getAccessToken(appSource)` 支持按小程序取 token（父母型格独立 Redis key `wechat:access_token:parent_type`，不污染家晤安全检测缓存）；`getPosterQrcode()` 调 `getUnlimited`（scene=poster, page=`subpackages/assessment/assessment`, width=430），Redis 缓存 30 天（`poster_qrcode:poster`，base64 存储） |
| 后端 | `CacheConstants` | 新增 `POSTER_QRCODE_KEY = "poster_qrcode:"` |
| 后端 | `AssessmentController` | `GET /v1/assessments/poster-qrcode`（`@Anonymous`，返回 `image/png` + `Cache-Control: public, max-age=86400`） |
| 前端 | `result.vue` `savePoster()` | `Promise.all([loadImage, loadQrcode])` 组合头像+码下载；底部绘制 60px 小程序码（下载失败跳过，海报仍可用） |
| 前端 | `assessment.vue` onLoad | 识别 `options.scene` 渠道（日志级；正式统计用**微信公众平台「小程序码分析」**，自带 scene 维度） |

### 验证
- ✅ 后端 `mvnw compile -pl admin -am` 通过
- ✅ 前端 `build:mp-weixin` 通过
- 待真机：扫码落地测评页 + 码在开发者工具显示（需"不校验合法域名"）

## 三、P1 · 风格地图「国民报告」 — 待实施（等样本数据）

**目标**：官方发布「中国父母育儿风格分布」报告笔记，小红书强传播内容 + 大赛叙事加分。

> ⚠️ **前置条件**：需一定测评样本量（建议 ≥50），否则分布无意义且暴露冷清。推广跑出基础数据后再上线。

### 后端（估 1~1.5 天）

| 改动 | 位置 | 说明 |
|---|---|---|
| 新增公开聚合端点 `GET /v1/assessments/style-distribution`（`@Anonymous`） | `AssessmentController` / `AssessmentService` | 复用 `getAdminStats()` 聚合逻辑，返回精简字段：各风格数量+占比、总样本数、更新时间 |
| Redis 缓存 + 防滥用 | `AssessmentService` / `CacheConstants` | 公开接口加短 TTL 缓存（如 1h），匿名接口防刷；样本量 < 阈值时返回"样本积累中"占位 |

### 前端（估 2~3 天）

| 改动 | 位置 | 说明 |
|---|---|---|
| 风格地图报告图生成 | 新建页面（如 `pages/style-map/`）或复用结果页 canvas 逻辑 | 拉公开数据 → canvas 绘制彩铅风分布图（5 风格横向占比条）→ 存相册发小红书 |
| 入口 | 结果页 / 我的页 | 低优先级弱入口，主用途是官方出物料 |

## 四、优先级与依赖

```
P0 海报适配（1.5天）✅ → 立刻可用，小红书内容马上能出
                        ↓
推广启动、样本积累（2周+）
                        ↓
P1 风格地图后端（1.5天） → 前端报告图（2-3天） → 官方报告笔记
```

## 五、风险与注意

1. **合规**：海报/报告文案沿用"探索/测一测"，不出现"测评/诊断/心理"等词（`parenting-style.js` 头部约束 + `DISCLAIMER`）
2. **公开端点防滥用**：匿名接口必须缓存 + 频率限制（延续项目安全加固习惯）
3. **样本门槛**：风格地图发布时机掐在有数据后，宁晚勿早
4. **小红书引流规则**：笔记只做软引导（"微信搜一搜：父母型格"），不放二维码/微信号，避免限流

---

*关联文档：* `docs/parent-type/product-value-breakthrough-2026-08-19.md`、`docs/memo.md`（2026-08-19 条目）
