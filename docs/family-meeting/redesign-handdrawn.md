# 家晤 miniapp「彩铅手绘（记录场景低敏版）」重设计规范

> **版本**：v1.0 · 2026-07-27
> **决策**：全端重设计（17 页面 + 6 组件）· 继承父母型格 token 降强度 · 先设计后实施
> **原则**：产品线视觉一脉相承 · 记录场景「稳定 > 跳跃」· 长期使用抗审美疲劳
>
> **⚠️ 2026-11-30 注**：父母型格小程序已下线，本文仅保留设计史；文中「育儿风格实验室」独立入口与跳转父母型格的设计已移除，设计语言（token/图标/手绘风）仍在家晤沿用。

---

## 一、设计策略：为什么是「降强度版」

父母型格是**测评类工具**（低频、几分钟一次、需要"有趣感"驱动完成），用户容忍度高。
家晤是**记录型陪伴产品**（高频、每日多次、需要"稳定感"信任），用户每天回访，视觉不能"跳"。

因此本次重设计**继承父母型格的设计语言**，但**克制强度**：

| 维度 | 父母型格 | 家晤（记录场景） | 理由 |
|---|---|---|---|
| **配色** | 6 色彩铅色谱完整 | 主色收敛到 3 色（珊瑚/薄荷/暖棕） | 长文阅读时降低色彩噪音 |
| **卡片微旋转** | ±0.5° 每卡不同 | **移除**（除了空状态/成就徽章外） | 记录列表长时间浏览，微旋转会引起视觉疲劳 |
| **不对称圆角** | 4 角各不相同 | **降到 2 组差值**（更微妙的不对称） | 保留手绘感但不"跳" |
| **虚线边框** | pill/按钮虚线 | **仅用于装饰性 pill/badge** | 输入框/主卡片用实线 |
| **手绘图标** | 18 个 SVG | **完整继承 + 家晤专属新增 8 个** | 视觉词汇统一 |
| **纸张纹理背景** | 有 | **有**（透明度略降低） | 保留温度感 |
| **剪纸偏移阴影** | 强偏移 | **保留但降强度**（3rpx → 2rpx） | 长列表滚动更平稳 |
| **手绘 keyframes** | crayonShimmer/dotBounce/wiggle | **保留**（骨架屏/加载） | 等待场景保留趣味 |

**一句话总结**：图标 + 配色 + 纸张感 100% 继承，卡片"抖动"降到 40%。

---

## 二、色彩系统 · 家晤专属版

### 2.1 主色（收敛到 3 主色）

```scss
// 家晤主色 —— 继承父母型格 crayon 色谱，但只用 3 主色 + 3 装饰色
$fm-peach: #E8815A;         // 主 CTA / 情感强调（继承）
$fm-peach-soft: #FDF0EA;
$fm-peach-deep: #D0704A;

$fm-mint: #7EB8A0;          // 成功 / 观察成长（继承）
$fm-mint-soft: #EDF6F2;

$fm-kraft-warm: #B89A6E;    // 家晤专属：暖棕主色，用于长文本区（比父母型格 kraft 更暖）
$fm-kraft-soft: #F5EEE0;
```

### 2.2 装饰色（限时/特殊场景使用）

```scss
// 仅用于：周报封面/成就徽章/心情标签/AI 洞察卡
$fm-lavender: #9B8EC7;      // AI 洞察 · 收藏
$fm-butter: #F0D875;        // 挑战徽章 · 高亮
$fm-sky: #7EA8C7;           // 冷静提示 · 链接
$fm-rose: #D98B9E;          // 情绪温馨 · 女性向内容
```

### 2.3 中性色 · 记录场景加强

```scss
$fm-ink: #3D3228;           // 正文（继承）
$fm-ink-soft: #5A4A3D;      // 家晤新增：次级正文，长文阅读更柔和
$fm-pencil: #8B7D6E;        // 辅助文（继承）
$fm-paper: #FDF9F1;         // 页面背景（比父母型格 #FFF8F0 略暖）
$fm-card: #FFFEFA;          // 卡片表面
$fm-kraft-border: #C4A882;  // 边框（继承）
```

### 2.4 心情标签色系（家晤独有）

对应现有 mood 选项（观察记录）：

| 心情 | 色 | soft | Emoji |
|---|---|---|---|
| 开心 `happy` | `#F0D875` | `#FDF8E8` | 😊 |
| 惊喜 `surprise` | `#E8815A` | `#FDF0EA` | 🤩 |
| 平静 `calm` | `#7EA8C7` | `#EDF3F8` | 😌 |
| 委屈 `sad` | `#9B8EC7` | `#F3F1FA` | 😢 |
| 生气 `angry` | `#D97676` | `#FEF3F3` | 😠 |
| 骄傲 `proud` | `#7EB8A0` | `#EDF6F2` | 💪 |

---

## 三、圆角系统 · 家晤专属

```scss
/* 记录卡专用：微妙不对称，保留手绘感但不跳 */
--fm-radius-record: 22rpx 26rpx 22rpx 24rpx;    // 观察卡/对话卡
--fm-radius-input: 18rpx 20rpx 16rpx 18rpx;     // 输入框
--fm-radius-btn: 40rpx 44rpx 38rpx 42rpx;       // 按钮
--fm-radius-badge: 12rpx 14rpx 10rpx 12rpx;     // 标签/pill

/* 特殊场景保留完整不对称 */
--fm-radius-hero: 34rpx 40rpx 30rpx 36rpx;      // 周报/挑战大卡
--fm-radius-avatar: 40rpx 44rpx 40rpx 44rpx;    // 头像框
```

## 四、阴影系统 · 记录场景平稳版

```scss
/* 卡片阴影：剪纸感保留，偏移量减半 */
--fm-shadow-card: 1rpx 2rpx 0 rgba(61, 50, 40, 0.06),
                  0 2px 8px rgba(61, 50, 40, 0.03);

/* 主 CTA 按钮：保留剪纸按压感 */
--fm-shadow-btn: 2rpx 3rpx 0 rgba(61, 50, 40, 0.10);
--fm-shadow-btn-active: 1rpx 1rpx 0 rgba(61, 50, 40, 0.08);

/* Hero 卡片：周报/挑战徽章 */
--fm-shadow-hero: 3rpx 5rpx 0 rgba(61, 50, 40, 0.10),
                  0 4px 16px rgba(61, 50, 40, 0.04);
```

---

## 五、图标系统

**完整继承** `parent-type/src/components/app-icon` 的 18 个手绘 SVG，家晤**新增 8 个**记录场景专属图标：

| 图标 name | 场景 | 视觉描述 |
|---|---|---|
| `moment-flower` | 一刻观察 | 手绘小花，不规则花瓣（对应"记录成长瞬间"） |
| `chat-heart` | 对话（TabBar） | 对话气泡内嵌小心 |
| `report-book` | 成长周报 | 手绘翻开的册子，带涂鸦装饰线 |
| `challenge-flag` | 挑战打卡 | 涂鸦小旗子，flag 上有对勾 |
| `ai-brain-doodle` | AI 画像 | 涂鸦大脑轮廓，几笔勾勒 |
| `photo-frame` | 照片添加 | 手绘相框，四角不对称 |
| `mic-doodle` | 语音输入（P2） | 手绘话筒轮廓 |
| `share-doodle` | 分享 | 三个圆点连线，涂鸦风 |

**规范**：所有 SVG 使用 `stroke-linecap="round"` + 不规则路径，与父母型格保持一致视觉语言。

---

## 六、组件规范（6 个 → 8 个）

### 6.1 保留并重设计

| 组件 | 变更点 |
|---|---|
| `empty-state` | 换手绘 SVG 图标（`app-icon`），文案下加涂鸦分隔线 |
| `challenge-card` | 卡片改 fm-radius-record + 剪纸阴影 + 手绘 flag 图标 |
| `insight-block` | AI 洞察卡改薰衣草紫背景 + 手绘 brain 图标 + 4 步进度改为彩色点点 |
| `message-bubble` | 用户气泡（珊瑚）+ AI 气泡（薄荷 soft）+ 涂鸦尾巴 |
| `scenario-cards` | 场景卡改剪纸偏移阴影 + 微妙不对称圆角 |
| `streak-badge` | 完全采用父母型格徽章风格（butter 色 + 手绘星星） |

### 6.2 新增

| 组件 | 用途 |
|---|---|
| `mood-picker` | 心情标签选择器（6 色 chip，选中放大） |
| `observation-card` | 一刻观察记录卡（含照片、心情、日期、编辑/删除） |

---

## 七、页面重设计清单（17 页）

### 主包 · 5 页

#### 7.1 `pages/chat/chat.vue` — 对话首页 🔥 核心

**当前**：现代圆角卡片 + 珊瑚色按钮 + 场景卡片
**改造**：
- 顶部欢迎区改**手绘装饰**：昵称右侧加 `sparkle` 涂鸦，头像用不对称头像框
- 冷启动引导卡改**卡纸风格**（`fm-radius-hero` + 剪纸阴影）
- 场景卡片矩阵：8 个场景卡 = 6 色轮播（peach/mint/lavender/butter/sky/rose 循环），每卡 1 个手绘 emoji 图标
- "对话次数剩余"改为**手绘 pill**（虚线边框 + butter 色）
- 骨架屏用 `crayonShimmer` 多色扫光
- 输入框：`fm-radius-input` + 虚线聚焦态

#### 7.2 `pages/moment/moment.vue` — 一刻观察 🔥 核心

**改造**：
- 周报卡片（Hero）：`fm-radius-hero` + 剪纸阴影 + 手绘 `report-book` 图标 + butter 色左侧竖条
- 生成中状态：3 个彩色点跳动（`dotBounce`）替代当前 pulse
- 今天区块：`section-label` 加涂鸦下划线（`doodle-underline`）
- 输入卡：child chip 用手绘 pill（虚线），mood chip 使用 6 色对应色
- 记录卡（`observation-card` 新组件）：`fm-radius-record` + 心情左边贴 emoji 徽章
- 照片缩略图：改**不对称圆角 photo-frame**（不再是正圆角）
- 底部快捷记录按钮（FAB）：改成**手绘涂鸦按钮**（+ 号是手绘线条）

#### 7.3 `pages/records/records.vue` — 记录首页

**当前**：只有 emoji + "即将上线"占位
**改造**：换手绘 `moment-flower` 图标 + 涂鸦分隔线

#### 7.4 `pages/activity/activity.vue` — 亲子活动

**改造**：同上，换手绘图标占位

#### 7.5 `pages/profile/profile.vue` — 我的 🔥 核心

**改造**：
- 用户卡：头像框改`fm-radius-avatar`，"种子"徽章改 butter 手绘 pill
- 菜单卡：每个 menu-item 图标改手绘 SVG（分享/客服/对话历史/周报/画像/孩子/设置/关于 各配一个）
- "育儿风格实验室"入口（跳父母型格）改**高亮涂鸦卡**（lavender soft 底 + 虚线边框 + NEW 涂鸦徽章）
- 昵称弹窗：`fm-radius-hero` + 虚线输入框

### 分包 · 12 页

#### 7.6 `subpackages/chat/conversation-detail.vue` — 对话历史详情

**改造**：
- 用户气泡：peach 色 + `fm-radius-record` + 剪纸阴影
- AI 气泡：mint-soft 底 + kraft 边框 + 手绘 chat-heart 尾巴
- 时间线：涂鸦虚线连接

#### 7.7 `subpackages/moment/challenge-detail.vue` — 挑战详情

**改造**：
- 挑战 Hero：butter soft 底 + 手绘 `challenge-flag`
- 打卡列表：每条打卡记录 = 剪纸小卡 + 日期 pill
- 完成率进度条：改**涂鸦手绘进度条**（不规则色块拼接）

#### 7.8 `subpackages/moment/weekly-report.vue` — 周报详情 🔥 重点

**改造**：
- 封面：`fm-radius-hero` + peach 主色 + 手绘 `report-book`
- Markdown 渲染：h2 加涂鸦下划线，quote 块用 kraft-warm 左边框（虚线）
- 数据卡：4 张数据卡（对话数/观察数/心情分布/挑战完成）用 4 种色（peach/mint/lavender/butter）
- 底部"再看看"按钮：手绘 outline 按钮

#### 7.9 `subpackages/profile/about.vue` — 关于家晤

**改造**：Logo 区加手绘装饰（sparkle + squiggle-divider），版本号用 mono 字体 + 虚线 pill

#### 7.10 `subpackages/profile/ai-profile.vue` — AI 了解的我 🔥 重点

**改造**：
- 每个画像维度改**手绘卡片矩阵**（4-6 个维度：孩子年龄、性格、育儿关注点、家庭结构、沟通风格、育儿风格）
- 每卡不同颜色（6 色轮播）
- 顶部加手绘 `ai-brain-doodle` 图标 + "我们认识 XX 天了" 涂鸦文案
- 无数据态：换 empty-state 组件

#### 7.11 `subpackages/profile/child-profile.vue` — 孩子资料

**改造**：
- 孩子卡片：`fm-radius-hero` + rose 色（如果配偶/母亲视角）或 sky 色（父亲视角）
- 头像框：不对称手绘框
- 表单：所有 input 改 `fm-radius-input` + 虚线聚焦态
- 添加孩子按钮：手绘 outline + `+` 涂鸦

#### 7.12 `subpackages/profile/conversation-history.vue` — 对话历史列表

**改造**：
- 每条对话 = 剪纸小卡（`fm-radius-record`）
- 对话模式 pill：通用（kraft）/ 孩子名（rose/sky 根据配置）
- 时间倒序，日期分组用涂鸦分隔线

#### 7.13 `subpackages/profile/my-favorites.vue` — 收藏洞察

**改造**：
- 每条收藏 = lavender-soft 底卡（AI 洞察色系）
- 顶部手绘 `heart-doodle` 图标

#### 7.14 `subpackages/profile/seed-recruitment.vue` — 种子用户招募

**改造**：
- Hero：butter 主色 + 手绘 `sparkle` + `pencil-doodle` 装饰
- 特权卡：3 张卡横向排列（无限对话/专属徽章/优先反馈），每卡不同色
- 申请按钮：手绘 primary + 剪纸阴影

#### 7.15 `subpackages/profile/settings.vue` — 系统设置

**改造**：菜单项手绘化（同 profile.vue）

#### 7.16 `subpackages/profile/weekly-reports.vue` — 周报列表

**改造**：
- 每份周报 = 小卡（`fm-radius-record`）+ 封面缩略
- 未生成状态用 empty-state
- 按月份分组，月份标签用涂鸦下划线

#### 7.17 `subpackages/assessment/*` — 育儿风格探索（2 页）

**改造**：与父母型格完全同风（因为本质是父母型格产品在家晤内的入口），使用完整彩铅色谱 + 微旋转（这是唯一保留完整强度的模块）。

---

## 八、TabBar 重设计

当前家晤 TabBar 4 个 tab（对话/一刻/记录/我的）图标是简单 PNG。

**改造**：使用父母型格 `app-icon` 风格的 SVG（但 TabBar 需 PNG，导出 2 套 —— normal 灰色 + selected peach 色）：

| Tab | 图标 name | 描述 |
|---|---|---|
| 对话 | `chat-heart` | 对话气泡内嵌小心 |
| 一刻 | `moment-flower` | 手绘小花瓣（观察成长的意象） |
| 记录 | `report-book` | 翻开的册子涂鸦 |
| 我的 | `user-doodle` | 手绘人像轮廓（父母型格已有 person 图标） |

---

## 九、样式文件组织

```
miniapp/src/styles/
├── global.scss                    # 保留，作为汇总入口
├── fm-tokens.scss                 # 🆕 家晤 token（继承 handdrawn 结构，家晤色系）
├── fm-components.scss             # 🆕 全局组件类（card/btn/pill/badge）
├── fm-animations.scss             # 🆕 手绘动画（crayonShimmer/dotBounce/wiggle）
└── legacy/                        # 🆕 归档旧主题文件
    ├── theme-a-warm-playful.scss
    ├── theme-a-young-parent.scss
    ├── theme-b-candy-vivid.scss
    ├── theme-b-professional.scss
    └── theme-switcher.scss
```

`vite.config.ts` 使用 `additionalData` 全局注入 tokens（参考父母型格）。

---

## 十、实施路线图

分 **5 个阶段**，每阶段独立可合并、独立可回滚：

| Stage | 内容 | 页数 | 预计工作量 | 依赖 |
|---|---|---|---|---|
| **S1** | 设计系统底座 | 0 | 0.5 天 | — |
| **S2** | 组件库重构 | 6+2 组件 | 1 天 | S1 |
| **S3** | TabBar 图标 + 主包 5 页 | 5 | 1.5 天 | S2 |
| **S4** | 分包核心页（对话详情/周报/AI 画像） | 3 | 1 天 | S2 |
| **S5** | 分包剩余页（孩子/收藏/历史/设置/种子/挑战/关于/周报列表/评估×2） | 9 | 1 天 | S2 |

**S1 详细内容**：
- 新建 `styles/fm-tokens.scss`、`fm-components.scss`、`fm-animations.scss`
- 移动 legacy 主题到 `legacy/` 子目录
- `vite.config.ts` 配置 additionalData 全局注入
- 更新 `global.scss` 引用新 token
- **产出**：一个空白页应用 token 后的效果验证

**S2 详细内容**：
- 重写 6 个现有组件（保持 props/emit 契约不变）
- 新增 `mood-picker`、`observation-card` 2 个组件
- 新增 8 个家晤专属 `app-icon` name（复用父母型格组件源码，扩充 icons 集合）
- **产出**：`docs/family-meeting/component-showcase.md`（组件展示页）

**S3-S5**：按页面清单逐一改造，每页产出前后对比截图记录到 `memo.md`。

---

## 十一、验收标准

每页面改造完成后需通过 4 项检查：

1. ✅ **视觉一致性**：与父母型格并排看不"违和"（同一家族，非同一产品）
2. ✅ **阅读舒适性**：滚动一分钟后眼睛不累（记录场景关键）
3. ✅ **功能等价**：所有 props/emit/store 交互与改造前一致，无功能丢失
4. ✅ **响应性能**：卡片渲染 < 16ms，动画 60fps

---

## 十二、风险与规避

| 风险 | 规避策略 |
|---|---|
| 家晤老用户不适应新风格 | 分阶段灰度：先内测群 20 人 → 种子用户 → 全量 |
| 长列表性能受手绘 SVG 影响 | app-icon 组件用内联 SVG（父母型格已验证），不影响性能 |
| TabBar PNG 图标导出繁琐 | 用 SVG → PNG 工具批量导出 2 套（默认灰 / 激活 peach），提交前一次性完成 |
| 现有主题文件被其他代码引用 | S1 阶段先 grep 所有 `theme-` 引用点，确认可移动后再归档 |

---

## 十三、待确认（如有）

- [ ] **配色最终确认**：3 主色（peach/mint/kraft-warm）是否 OK？还是希望 4 主色（加 lavender 到主色）？
- [ ] **TabBar 图标**：是否接受 SVG → PNG 手工导出（微信不支持 TabBar 用 SVG）？
- [ ] **legacy 主题**：`theme-*.scss` 目前 `switch-theme.js` 中是否有运行时引用？（S1 会先 grep 确认）
- [ ] **实施优先级**：是否按 S1→S2→S3→S4→S5 顺序，还是希望某个高优先页面先做（如 chat + moment）？

---

_下一步：确认此规范后，进入 S1 阶段实施（设计系统底座 + 样式文件重组）。_
