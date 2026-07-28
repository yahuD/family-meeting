# 父母型格 -- AI 设计提示词工程文档

> **版本**: v2.0
> **目标**: 将当前"AI 味过重、视觉粗糙"的小程序 UI 提升为"专业信赖 + 温暖支持"的高品质设计
> **设计工具**: Figma AI / Midjourney / DALL-E / 其他 AI 设计工具
> **基准平台**: 微信小程序 (375pt = 750rpx)

---

## 第一部分：提示词工程方法论

### 1.1 为什么需要提示词工程来设计 UI

AI 设计工具的输出质量不取决于你"想要多好看"，而取决于你给它的 prompt 包含了多少**精确、可量化、可执行的约束**。当前父母型格 UI 的 10 个核心问题，本质上都是 prompt 信息密度不足导致的：

| 当前问题 | 根本原因 | Prompt 层面的修复策略 |
|---------|---------|---------------------|
| Emoji 替代图标 | 没有指定图标系统 | 明确要求 "custom SVG icon set, no emoji in UI chrome" |
| 卡片同质化 | 只描述了"卡片"这一个概念 | 为每种卡片定义独立的视觉身份 (identity) |
| 色彩叙事单一 | 只给了主色一个变量 | 定义 5 种风格的独立渐变体系 + 情景色板 |
| 排版无节奏 | 只给了字号 | 定义字重/字间距/行高/对比度的层次矩阵 |
| 留白粗糙 | 只给了 padding | 定义空间节奏：紧凑区、呼吸区、留白区 |
| 无微交互 | 没提及动画 | 为每个交互节点定义 transition timing + easing |
| 无品牌装饰 | 没描述视觉 DNA | 定义品牌特有的图案、纹理、几何符号 |
| 渐变单调 | 只用了 135deg 双色 | 指定多角度、多色标、径向 + 线性混合 |
| 无玻璃态 | 没提现代技法 | 在特定场景明确要求 glassmorphism |
| 纯文字+Emoji | 没要求插图 | 指定每个页面的插画/视觉元素内容 |

### 1.2 提示词四层架构

每一页的设计 prompt 都遵循以下四层结构，从抽象到具象逐层递进：

```
Layer 1: 情感基调 (Emotional Tone)
  → 回答"用户看到这个页面时应该感受到什么"
  → 3 个形容词：e.g. "reassuring, insightful, warm"

Layer 2: 空间叙事 (Spatial Narrative)
  → 回答"视觉元素如何引导用户的注意力流动"
  → 描述视觉重心、信息层级、浏览路径

Layer 3: 组件规格 (Component Spec)
  → 回答"每个 UI 元素长什么样"
  → 精确到色值、尺寸、圆角、阴影、字重

Layer 4: 微交互脚本 (Micro-interaction Script)
  → 回答"用户触碰时发生什么"
  → 过渡时长、缓动函数、状态变化序列
```

### 1.3 设计 Token 优先级排序

在 prompt 中，以下信息的优先级从高到低排列（越靠前越容易被 AI 准确执行）：

1. **色彩值 (Hex)** -- 最精确，歧义最小
2. **尺寸 (pt/px)** -- 高度精确
3. **空间关系 (margin/padding/gap)** -- 较精确
4. **圆角/阴影数值** -- 较精确
5. **字重 (100-900)** -- 精确
6. **布局方向 (flex direction/alignment)** -- 中等精确
7. **"感觉"类描述词 (warm/elegant/modern)** -- 模糊，仅用于 Layer 1
8. **类比 ("像 Apple Music 那样的卡片")** -- 非常模糊，仅作为辅助

**原则：能用数字的不用形容词，能用色值的不用色名。**

### 1.4 父母型格专属设计哲学

品牌定位"懂你，不定义你"对应三条设计原则，每条都在 prompt 中有具体体现：

| 设计原则 | 视觉体现 | Prompt 指令 |
|---------|---------|------------|
| **镜子而非老师** | 反馈是反射而非评判。卡片不使用红/绿色"正确/错误"语义，使用中性 indigio/amber 表示"这是你的模式" | "Avoid red/green correctness indicators; use indigo for insight, amber for attention" |
| **内硬外软** | 底层是严谨的四型理论框架，外层是温暖的生活场景表达。卡片内部逻辑严密（左竖线+结构化层级），外部视觉柔和（圆角、暖色渐变、模糊阴影） | "Cards have sharp internal structure (left accent bar, numbered sections) but soft external edges (large radii, warm shadows, subtle gradients)" |
| **陪伴而非教导** | 所有 CTA 使用邀请语气而非命令语气。按钮文案用"试试""看看""发现"而非"立即""必须" | "Button labels use invitational language: 'Try', 'Discover', 'See' rather than 'Start', 'Submit', 'Complete'" |

---

## 第二部分：全局设计升级指令

在对每个页面进行单独设计之前，先建立以下全局设计升级规则。这些规则适用于所有 7 个页面。

### 2.1 Emoji 替换为自定义图标系统

**当前问题**: 所有页面大量使用原生 Emoji 作为功能图标（🔍🔄📦📝❤️🤍👫💌📨🎯⚠️💡📄📊📋🪞🌱🧭等）。

**升级方案**: 建立 3 层图标体系：

```
Tier 1 -- 品牌标识图标 (Brand Identity Icons)
  用于：风格类型、伴侣匹配入口、核心导航
  要求：原创 SVG，5 种风格各有独立 icon（非 emoji）
  风格：线条粗细 1.5pt，圆角端点，indigo (#4A6CF7) 单色

Tier 2 -- 功能图标 (Functional Icons)
  用于：操作按钮、分类标签、状态指示
  要求：Lucide-style 线性图标，24x24pt 网格
  风格：stroke-width 2pt，round linecap/linejoin

Tier 3 -- 情绪表达图标 (Emotional Icons)
  用于：空状态、引导页、结果页的氛围渲染
  要求：柔和插画风格的半抽象图形
  风格：圆润形状，柔和渐变，不透明度 0.15-0.25
```

### 2.2 5 种风格类型的独立视觉身份

当前 5 种育儿风格（温暖引路型/规则掌舵型/自由暖阳型/从容放手型/灵活切换型）共用同一套视觉语言，缺乏辨识度。

**升级方案**: 每种风格分配独立的渐变色 + 装饰图案：

| 风格 | 渐变 | 装饰元素 | 情感 |
|------|------|---------|------|
| 温暖引路型 | `#FF8C69 → #FF6B8A` (Warm Coral) | 圆形光斑、柔和扩散阴影 | 温暖、包容 |
| 规则掌舵型 | `#4A6CF7 → #6366F1` (Indigo) | 直线网格、几何框架线 | 稳定、可靠 |
| 自由暖阳型 | `#F59E0B → #FBBF24` (Amber) | 发散光线、不规则椭圆 | 自由、活力 |
| 从容放手型 | `#10B981 → #6EE7B7` (Teal) | 水波纹、渐变透明层 | 平静、信任 |
| 灵活切换型 | `#8B5CF6 → #A78BFA` (Violet) | 渐变交织、半透明叠加 | 多元、适应 |

### 2.3 卡片差异化策略

**当前问题**: 所有卡片 `bg-card + border-radius-lg + shadow-card` 完全同质。

**升级方案**: 4 类卡片各有独立视觉语言：

```
Type A -- 信息展示卡 (Info Card)
  bg: #FFFFFF, border: 1rpx #E2E8F0
  shadow: 0 1px 4px rgba(15,23,42,0.06)
  用途: 策略列表、日记条目、历史记录

Type B -- 洞察反馈卡 (Insight Card)
  bg: linear-gradient(155deg, #FFFFFF, #F8FAFF)
  border-left: 4rpx solid (根据模块色变化)
  shadow: 0 2px 12px rgba(74,108,247,0.08)
  用途: AI 反馈、情景分析、风格观察

Type C -- 状态引导卡 (CTA Card)
  bg: linear-gradient(160deg, #FFFFFF, var(--color-primary-50))
  border: 1rpx dashed var(--color-primary-200)
  shadow: 0 4px 20px rgba(74,108,247,0.12)
  用途: 未测评引导、周报生成、伴侣邀请

Type D -- 报告展示卡 (Report Card)
  bg: #FFFFFF
  border: 1rpx #E2E8F0
  shadow: 0 4px 24px rgba(15,23,42,0.08)
  顶部装饰: 微渐变色条 (60rpx 高)
  用途: 匹配报告、评估结果、风格日记
```

### 2.4 背景氛围升级

**当前问题**: 全局背景 `#F8FAFC` 纯色，缺乏层次。

**升级方案**: 三层叠加的径向渐变背景：

```css
/* Layer 1 -- 左上角主色光晕 */
radial-gradient(ellipse 60% 50% at 10% 5%, rgba(74,108,247,0.04) 0%, transparent 60%)

/* Layer 2 -- 右下角辅色光晕 */
radial-gradient(ellipse 50% 40% at 85% 90%, rgba(99,102,241,0.03) 0%, transparent 55%)

/* Layer 3 -- 中心暖色光晕 */
radial-gradient(ellipse 40% 30% at 50% 50%, rgba(245,158,11,0.02) 0%, transparent 50%)
```

### 2.5 排版层次矩阵

**当前问题**: 字号定义了但层级感不够，所有文字权重集中在 400/600/700 三个值。

**升级方案**:

| 层级 | 用途 | 字号 | 字重 | 行高 | 字间距 | 颜色 |
|------|------|------|------|------|--------|------|
| H0 | 页面 Hero 数字 | 64rpx | 800 | 1.1 | -0.5rpx | text-primary |
| H1 | 页面主标题 | 44rpx | 700 | 1.25 | 0 | text-primary |
| H2 | 卡片大标题 | 36rpx | 700 | 1.3 | 0 | text-primary |
| H3 | 板块标题 | 32rpx | 600 | 1.4 | 0.25rpx | text-primary |
| Body-L | 强调正文 | 30rpx | 500 | 1.65 | 0 | text-primary |
| Body | 标准正文 | 28rpx | 400 | 1.7 | 0 | text-secondary |
| Caption | 辅助说明 | 24rpx | 400 | 1.55 | 0 | text-tertiary |
| Tiny | 标签/徽章 | 20rpx | 600 | 1.3 | 0.5rpx | 可变 |

### 2.6 页面容器与安全区

```css
/* 所有页面统一容器 */
.page-container {
  min-height: 100vh;
  padding: 0 32rpx calc(env(safe-area-inset-bottom) + 32rpx);
}

/* 页面顶部呼吸区 -- 每个页面内容区顶部留白 */
.page-content-top {
  padding-top: 40rpx; /* 统一的内容区顶部间距 */
}
```

---

## 第三部分：7 个页面的精细设计提示词

---

### 页面 1: 首页 -- 场景教练

#### 1-1 页面概述

用户每天打开看到的第一个页面。核心功能：展示今日育儿场景卡片，用户三选一做出回应，AI 给出四层结构化反馈。需要在"每日打卡感"和"教练陪伴感"之间找到平衡。

#### 1-2 设计风格关键词

**Mirror-like coaching** (镜子般的教练), **warm precision** (温暖精准), **breathing rhythm** (呼吸感节奏), **card-as-conversation** (卡片即对话)

#### 1-3 布局结构描述

```
┌── Status Bar ──────────────────────────┐
├── Header (毛玻璃) ──────────────────────┤
│  左侧: "父母型格" 品牌字标 + slogan    │
│  右侧: 邀请码入口 icon                 │
├────────────────────────────────────────┤
│                                        │
│  [未测评引导区] (仅 hasAssessment=F)   │
│  Type C CTA 卡片                       │
│  ┌────────────────────────────────┐    │
│  │  [柔光插画: 镜子+光束]         │    │
│  │  发现你的育儿风格 →           │    │
│  └────────────────────────────────┘    │
│                                        │
│  [今日场景区] (hasAssessment=T)       │
│  ┌────────────────────────────────┐    │
│  │  场景标签行                    │    │
│  │  ┌──────────┐ ┌────────┐      │    │
│  │  │ 今日场景 │ │ 分类标签│      │    │
│  │  └──────────┘ └────────┘      │    │
│  │                                │    │
│  │  场景标题 (H2)                 │    │
│  │  场景描述 (Body)               │    │
│  │                                │    │
│  │  [选项列表]                    │    │
│  │  选项 A ○ ──────────────────   │    │
│  │  选项 B ○ ──────────────────   │    │
│  │  选项 C ○ ──────────────────   │    │
│  │                                │    │
│  │  [换场景] 按钮 (今日剩余 N 次) │    │
│  └────────────────────────────────┘    │
│                                        │
│  [AI 反馈区] (optionSelected=T)       │
│  ┌────────────────────────────────┐    │
│  │  🪞 一句话洞察                │    │
│  │  "你习惯先接住情绪…"          │    │
│  │  [展开更多 ▼]                 │    │
│  │                                │    │
│  │  [展开后] Type B 四层卡片     │    │
│  │  ┃ 情景分析 (左竖线 #F97316)  │    │
│  │  ┃ 换个方式试试 (#4A6CF7)     │    │
│  │  ┃ 风格观察 (#6366F1)         │    │
│  │  ┃ 本周小挑战 (#10B981)       │    │
│  │  [收藏这个策略]               │    │
│  └────────────────────────────────┘    │
│                                        │
│  [操作按钮区]                          │
│  [🔄 换个场景]  [📋 查看我的策略]      │
│                                        │
└────────────────────────────────────────┘
```

#### 1-4 配色方案

| 元素 | 色值 | 说明 |
|------|------|------|
| 页面背景 | 三层径向渐变叠加 (见 2.4) | 柔和氛围 |
| Header 背景 | `rgba(248,250,252,0.85)` + `backdrop-filter: blur(20px)` | 毛玻璃 |
| 场景卡片背景 | `linear-gradient(170deg, #FFFFFF 0%, #FAFBFF 100%)` | 微蓝色调 |
| 场景卡片阴影 | `0 2px 16px rgba(15,23,42,0.06), 0 0 0 1px rgba(226,232,240,0.8)` | 双层阴影 |
| 选项默认态 | `#F8FAFC` 背景, `#E2E8F0` 边框 | 低调 |
| 选项选中态 | `#EDF1FF` 背景, `#4A6CF7` 边框, 左侧 3rpx accent bar | 专业强调 |
| 选项 A/B/C 标签 | 选中态 `#4A6CF7` 填充 + 白色文字 | 圆形标签 |
| 反馈卡片背景 | `linear-gradient(155deg, #FFFFFF, #F8FAFF)` | 柔和 |
| 模块竖线色 | 分析 `#F97316`, 替代 `#4A6CF7`, 风格 `#6366F1`, 挑战 `#10B981` | 四色 |
| 收藏按钮 | 默认 `#E2E8F0` 边框, 已收藏 `#F59E0B` 背景 | amber |

#### 1-5 关键 UI 组件规格

**场景卡片**:
- 宽度: `100%` (686rpx), 最大宽度 `720rpx`
- 圆角: `24rpx` (radius-2xl)
- 内边距: `40rpx 32rpx 32rpx`
- 选项间距: `16rpx`
- 选项高度: 最小 `88rpx`, 内边距 `24rpx 20rpx`
- 选项圆角: `16rpx`
- 选项标签圆形: `40rpx x 40rpx`, fontSize `24rpx`, weight `700`

**反馈卡片**:
- 顶部一句洞察: padding `28rpx 32rpx`, 左侧装饰性引号图形
- 展开模块: 每个模块 padding `24rpx 28rpx`, 模块间 `1rpx solid rgba(0,0,0,0.04)` 分割
- 左竖线: `4rpx x 28rpx`, 圆角 `2rpx`
- 模块标题: `28rpx`, weight `600`, 与竖线间距 `12rpx`

**操作按钮**:
- 换场景: 全宽, `88rpx` 高, 透明背景 + `2rpx solid #4A6CF7` 边框, 文字 `#4A6CF7`
- 查看策略: 全宽, `88rpx` 高, `linear-gradient(135deg, #4A6CF7, #6B8AFF)` 背景

#### 1-6 排版规范

| 元素 | 字号 | 字重 | 行高 | 颜色 |
|------|------|------|------|------|
| 场景标题 | 36rpx | 700 | 1.4 | `#0F172A` |
| 场景描述 | 28rpx | 400 | 1.65 | `#475569` |
| 选项文字 | 28rpx | 500 | 1.55 | `#0F172A` |
| 一句洞察 | 30rpx | 600 | 1.6 | `#3451D1` |
| 模块标题 | 28rpx | 600 | 1.4 | `#0F172A` |
| 模块正文 | 28rpx | 400 | 1.7 | `#475569` |
| 场景标签 | 22rpx | 600 | 1.3 | `#4A6CF7` |
| 按钮文字 | 30rpx | 600 | 1.3 | 可变 |
| 换场景次数 | 22rpx | 400 | 1.3 | `#94A3B8` |

#### 1-7 状态变体

| 状态 | 触发条件 | 视觉变化 |
|------|---------|---------|
| 加载态 | 获取今日场景中 | 场景卡片区域显示 skeleton (3 个选项骨架条 + 标题骨架) |
| 场景正常态 | 场景已加载，未选择 | 三个选项交互可用 |
| 选项选中态 | 用户点击某选项 | 选中项亮起，其余项 opacity 0.4，选项标签从圆框变为实心 |
| 反馈加载态 | 等待 AI 返回 | 反馈卡片显示 shimmer 加载 (3 条骨架线 + 脉冲点) |
| 反馈完成态 | AI 返回完成 | 反馈卡片从 shimmer 渐变为内容，fadeIn 0.4s |
| 换场景限制 | 今日无剩余次数 | 按钮颜色变为 `#E2E8F0`, 文字 `#CBD5E1`, 不可点击 |
| 收藏态切换 | 点击收藏按钮 | 心形图标从空心→实心, 0.3s scale(0.8)→scale(1) 弹性动画 |
| 未测评引导 | `hasAssessment=false` | 展示 Type C 引导卡片而非场景卡片 |

#### 1-8 微交互描述

```
1. 选项点击:
   - 选中项: border 0.15s 从 #E2E8F0 → #4A6CF7, background 0.15s 从 #F8FAFC → #EDF1FF
   - 标签圆: background 0.2s 从 #EDF1FF → #4A6CF7, 文字色同步变化
   - 非选中项: opacity 0.25s 从 1 → 0.4
   - 选中后 0.5s delay 反馈卡片 slideUp 入场 (translateY 30rpx → 0, opacity 0→1, 0.45s ease-out)

2. 手风琴展开:
   - 箭头旋转: transform rotate(0→180deg), 0.25s ease
   - 详情区: max-height 0→auto, opacity 0→1, 0.35s ease-out
   - 各模块依次 stagger 入场，每个延迟 0.08s

3. 页面入场:
   - 场景卡片: fadeInUp, 0.5s ease-out, 无延迟
   - 反馈卡片: fadeInUp, 0.5s ease-out, 0.1s 延迟 (如果有)

4. 换场景:
   - 旧卡片: slideUp + fadeOut, 0.2s
   - 新卡片: slideUp + fadeIn, 0.3s, 0.15s delay
```

#### 1-9 全英文 Design Prompt (可直接复制)

```
Design a WeChat Mini Program home page for "ParentType", a parenting self-discovery tool. Design width: 375pt.

VISUAL IDENTITY: Mirror-like coaching. Not an app that teaches, but one that reflects. Professional yet warm -- the tone of a trusted parenting coach, not a school teacher.

LAYOUT (top to bottom):
1. Header (44pt): Frosted glass effect (backdrop-filter: blur(20px), bg: rgba(248,250,252,0.85)). Left: brand wordmark "父母型格" in 34pt weight-700 Indigo (#4A6CF7). Right: a small invite-code icon button (24pt, circular, outlined).
2. Content area with 32rpx horizontal padding, top padding 40rpx.

TWO MAIN STATES:

STATE A -- Pre-assessment (user hasn't completed the parenting style quiz):
- A large CTA card (Type C): bg linear-gradient(160deg, #FFFFFF, #EDF1FF), border 1px dashed #B1C0FF, border-radius 24rpx, shadow 0 4px 20px rgba(74,108,247,0.12).
- Inside: A soft abstract illustration of a mirror with a gentle light beam (opacity 0.15, indigo tones). Below it: headline "发现你的育儿风格" (36rpx, 700, #0F172A). Subtitle "完成 2 分钟的风格探索后，AI 将为你定制每日场景训练" (28rpx, 400, #475569). A pill button: "开始探索" (88rpx height, full-width, gradient #4A6CF7→#6B8AFF, white text 30rpx 600, shadow 0 4px 20px rgba(74,108,247,0.25)).

STATE B -- Has assessment (main daily scene coach view):
- SCENE CARD: bg linear-gradient(170deg, #FFFFFF, #FAFBFF), border-radius 24rpx, shadow 0 2px 16px rgba(15,23,42,0.06) + 0 0 0 1px rgba(226,232,240,0.8), padding 40rpx 32rpx 32rpx.
  - Top row: Two small tags -- "今日场景" (bg #EDF1FF, text #4A6CF7, 22rpx 600) and a category tag (bg #F1F5F9, text #475569, 22rpx 600). Gap 12rpx.
  - Scene title: 36rpx, weight 700, color #0F172A, line-height 1.4, margin-top 20rpx.
  - Scene description: 28rpx, weight 400, color #475569, line-height 1.65, margin-top 8rpx.
  - Three option buttons (vertical stack, gap 16rpx, margin-top 32rpx):
    - Default: bg #F8FAFC, border 2rpx #E2E8F0, border-radius 16rpx, padding 24rpx 20rpx, min-height 88rpx.
    - Layout: [Circle label A/B/C, 40rpx diameter, bg #EDF1FF, text #3451D1, 24rpx 700] + [Option text 28rpx 500 #0F172A].
    - Selected: border changes to #4A6CF7, bg changes to #EDF1FF. Circle label becomes solid #4A6CF7 with white text. Non-selected options fade to opacity 0.4.
  - Bottom: "🔄 换一个" text link (24rpx, #94A3B8) with remaining count.

- AI FEEDBACK AREA (appears after selection, Type B card):
  - One-liner insight at top: padding 28rpx 32rpx, decorative left quote mark glyph. Text 30rpx weight 600 color #3451D1. Right side: "展开更多 ▼" toggle (24rpx, #94A3B8).
  - Expanded accordion sections, each separated by 1px solid rgba(0,0,0,0.04):
    a) "情景分析" -- left accent bar 4rpx #F97316, title 28rpx 600 #0F172A, body 28rpx 400 #475569 line-height 1.7
    b) "换个方式试试" -- left accent bar 4rpx #4A6CF7
    c) "风格观察" -- left accent bar 4rpx #6366F1
    d) "本周小挑战" -- left accent bar 4rpx #10B981
  - Bottom of feedback: "收藏这个策略" button -- 64rpx height, border 1px #E2E8F0, border-radius 16rpx, centered. When collected: bg #FFFBEB, border #F59E0B, text #D97706.

- ACTION BUTTONS (below feedback):
  - "换个场景": full-width, 88rpx height, transparent bg, border 2rpx #4A6CF7, text #4A6CF7 30rpx 600.
  - "查看我的策略": full-width, 88rpx height, gradient #4A6CF7→#6B8AFF, white text 30rpx 600, shadow 0 4px 20px rgba(74,108,247,0.25), border-radius 44rpx. Margin-top 16rpx.

INTERACTIONS:
- Option tap: border transition 0.15s, bg transition 0.15s, non-selected dim to 0.4 opacity over 0.25s.
- Feedback card enters via slideUp: translateY(30rpx→0) + opacity(0→1), 0.45s cubic-bezier(0.16,1,0.3,1).
- Accordion arrow rotates 0→180deg over 0.25s ease. Content sections stagger-enter at 0.08s intervals.
- Collect button heart icon: scale(0.8)→scale(1.05)→scale(1) spring animation over 0.4s.

BACKGROUND: Three-layer radial gradient atmosphere (see global section 2.4).

TEXT HIERARCHY: Scene title 36rpx/700, body 28rpx/400, insight one-liner 30rpx/600, tags 22rpx/600, buttons 30rpx/600.

ICONS: Use custom linear SVG icons (Lucide-style, 2pt stroke, round caps). NO emoji in UI chrome. Acceptable: small emoji-like visual elements inside illustrations only.

DO NOT USE: pure white flat cards, single-gradient backgrounds, default system fonts without hierarchy, emoji as functional icons, red/green correctness color coding.
```

---

### 页面 2: 工具箱 -- 我的策略 + 风格日记

#### 2-1 页面概述

双 Tab 页面："我的策略"展示收藏的 AI 反馈策略（分类筛选 + 展开详情 + 尝试标记），"风格日记"展示每周 AI 生成的风格周报。是用户的"成长档案库"。

#### 2-2 设计风格关键词

**Curated archive** (精选档案), **tactile organization** (触感整理), **growing collection** (生长的收藏)

#### 2-3 布局结构描述

```
┌── Status Bar ──────────────────────────┐
├── Header (毛玻璃) ──────────────────────┤
│  "工具箱"                              │
├────────────────────────────────────────┤
│  [Tab 切换区]                          │
│  ┌────────────────┬────────────────┐   │
│  │  [icon] 我的策略 │  [icon] 风格日记│   │
│  │    (数字badge)  │                │   │
│  └────────────────┴────────────────┘   │
│  ▶ 激活指示条滑动                      │
├────────────────────────────────────────┤
│                                        │
│  [分类筛选栏] (仅策略 Tab)             │
│  ← 水平滚动 chips →                    │
│  全部(12)  情绪(4)  习惯(3)  ...       │
│                                        │
│  [策略卡片列表] (Type A)               │
│  ┌────────────────────────────────┐    │
│  │ [分类icon] 策略标题             │    │
│  │ 来源分类 · 收藏于 7月22日       │    │
│  │ [展开后] 四层详情               │    │
│  │ [标记已尝试]                    │    │
│  └────────────────────────────────┘    │
│                                        │
│  [日记卡片] (仅日记 Tab)              │
│  ┌────────────────────────────────┐    │
│  │  7月14日 - 7月20日              │    │
│  │  风格周报                       │    │
│  │  本周你在情绪管理场景中...      │    │
│  └────────────────────────────────┘    │
│                                        │
│  [空态引导] (无数据时)                 │
│  ┌────────────────────────────────┐    │
│  │  [示例卡片]                     │    │
│  │  "完成场景训练并收藏策略后..."   │    │
│  │  [去首页看看 →]                │    │
│  └────────────────────────────────┘    │
│                                        │
└────────────────────────────────────────┘
```

#### 2-4 配色方案

| 元素 | 色值 | 说明 |
|------|------|------|
| Tab 背景 | `#FFFFFF`, 底部阴影 `0 1px 0 #E2E8F0` |  |
| Tab 激活态 | 文字 `#4A6CF7` weight 600, 底部指示条 `34rpx x 4rpx` `#4A6CF7` 圆角 | 滑动过渡 |
| Tab 非激活 | 文字 `#94A3B8` weight 400 |  |
| 分类 chips | 默认: bg `#F1F5F9` text `#475569`, 激活: bg `#EDF1FF` text `#3451D1` | 全圆角 |
| 策略卡片 | bg `#FFFFFF`, 圆角 `20rpx`, shadow `0 1px 4px rgba(15,23,42,0.06)` | Type A |
| 策略标题 | `30rpx` weight `600` `#0F172A` |  |
| 策略元信息 | `22rpx` weight `400` `#94A3B8` |  |
| 分类图标容器 | `56rpx x 56rpx`, 圆角 `14rpx`, bg 根据分类色 |  |
| 已尝试标记 | 默认: 空心圆 + `#94A3B8`, 已尝试: 实心 `#10B981` + 对勾 |  |

#### 2-5 关键 UI 组件规格

**Tab 切换器**:
- 高度: `88rpx`
- 背景: `#FFFFFF`, 底部 `1rpx solid #F1F5F9`
- 每个 Tab: flex `1`, 居中, 字体 `30rpx`
- 激活指示条: `34rpx x 4rpx`, bg `#4A6CF7`, border-radius `2rpx`, 绝对定位底部
- 指示条滑动: `transform translateX`, `0.3s cubic-bezier(0.4,0,0.2,1)`

**分类 Chips**:
- 高度: `56rpx`, 内边距 `0 24rpx`
- 圆角: `28rpx` (全圆角)
- 间距: `12rpx`
- 字体: `24rpx` weight `500`
- 激活过渡: background `0.2s ease`, text color `0.2s ease`

**策略卡片**:
- 内边距: `28rpx`
- 卡片间距: `16rpx`
- Header: flex row, 分类图标 `56rpx` 容器 + 标题
- 展开详情: 同首页反馈的四层结构，字体略小 (`26rpx`)
- Footer: "标记已尝试" 按钮 `56rpx` 高, `24rpx` 字, 右对齐

**日记卡片**:
- 内边距: `32rpx 28rpx`
- 顶部: 日期范围 `24rpx` `#94A3B8`
- 标题: "风格周报" `30rpx` weight `600`
- 内容预览: `28rpx` `#475569`, 最大 4 行截断
- 右侧: 箭头 `›` 指示可点击

#### 2-6 排版规范

| 元素 | 字号 | 字重 | 颜色 |
|------|------|------|------|
| Tab 文字 | 30rpx | 400/600 | `#94A3B8` / `#4A6CF7` |
| Chips 文字 | 24rpx | 500 | `#475569` / `#3451D1` |
| 策略标题 | 30rpx | 600 | `#0F172A` |
| 元信息 | 22rpx | 400 | `#94A3B8` |
| 展开正文 | 26rpx | 400 | `#475569` |
| 日记日期 | 24rpx | 400 | `#94A3B8` |
| 日记标题 | 30rpx | 600 | `#0F172A` |

#### 2-7 状态变体

| 状态 | 触发条件 | 视觉变化 |
|------|---------|---------|
| 加载态 | 首次加载数据 | 3 个 skeleton 卡片 (标题骨架+描述骨架+footer骨架) |
| 策略列表正常 | 有已收藏策略 | 按分类筛选展示卡片列表 |
| 策略展开 | 点击卡片 | 手风琴展开详情, 箭头旋转 180deg |
| 已尝试切换 | 点击"标记已尝试" | 图标 `○` → `✓` + 文字色变 `#10B981`, 0.25s transition |
| 空态 | 无收藏 | 展示示例卡片 + "去首页看看" CTA |
| 筛选切换 | 点击分类 chip | chip 激活态切换 + 列表 fade 过渡 |

#### 2-8 微交互描述

```
1. Tab 切换:
   - 指示条 slide: translateX, 0.3s cubic-bezier(0.4,0,0.2,1)
   - 内容区: crossfade + slide (方向跟随 tab 顺序), 0.25s

2. 分类筛选:
   - Chip tap: bg 0.2s ease #F1F5F9→#EDF1FF, text 0.2s ease #475569→#3451D1
   - 列表刷新: 旧内容 fadeOut 0.15s → 新内容 fadeIn 0.25s

3. 策略卡片展开:
   - 箭头旋转 180deg, 0.25s ease
   - 详情区: max-height 动画 0.35s ease-out
```

#### 2-9 全英文 Design Prompt

```
Design a WeChat Mini Program "Toolbox" page for "ParentType". Design width: 375pt.

VISUAL IDENTITY: A curated personal archive. Like browsing a well-organized notebook of parenting insights you've collected over time. Tactile, organized, calm.

LAYOUT:
1. Header (44pt): Frosted glass, centered title "工具箱" (34rpx, 700, #0F172A).
2. Tab switcher (88rpx): Two tabs ("我的策略" with count badge, "风格日记"), equal width. Active tab: text #4A6CF7 weight 600, with a 34rpx x 4rpx sliding indicator bar (bg #4A6CF7, border-radius 2rpx) at bottom. Inactive: text #94A3B8 weight 400. Indicator slides with 0.3s cubic-bezier(0.4,0,0.2,1).
3. Content area.

TAB 1 -- MY STRATEGIES:
- Category filter: Horizontal scrollable chip row (gap 12rpx, padding 8rpx 0 24rpx). Each chip: height 56rpx, padding 0 24rpx, border-radius 28rpx, font 24rpx 500. Default: bg #F1F5F9 text #475569. Active: bg #EDF1FF text #3451D1. Show count in parentheses.
- Strategy cards (Type A): bg #FFFFFF, border-radius 20rpx, shadow 0 1px 4px rgba(15,23,42,0.06), padding 28rpx, margin-bottom 16rpx.
  - Card header: [56rpx rounded-square category icon container bg varies by category] + [strategy title 30rpx 600 #0F172A] + [expand arrow ▼].
  - Meta row: category source label + "收藏于" date, both 22rpx 400 #94A3B8.
  - Expanded detail (accordion): Same 4-section structure as home page feedback (analysis/alternative/style-insight/challenge), font 26rpx.
  - Footer: "标记已尝试" toggle -- default: circle outline + text #94A3B8; tried: solid #10B981 checkmark + green text. Transition 0.25s.
- Empty state: An example card with dashed border showing a sample strategy. Below: "去首页看看 →" link button.

TAB 2 -- STYLE DIARY:
- Diary cards (Type A, slightly warmer): bg linear-gradient(155deg, #FFFFFF, #FFFBFA), padding 32rpx 28rpx, border-left 4rpx #4A6CF7 accent.
  - Date range: 24rpx 400 #94A3B8.
  - "风格周报" title: 30rpx 600 #0F172A.
  - Content preview: 28rpx 400 #475569, line-height 1.7, max 4 lines with ellipsis.
  - Right arrow › for navigation.
- Empty: "完成一周训练后，这里会出现你的风格周报" with a calendar illustration.

INTERACTIONS:
- Tab switch: bottom indicator slides horizontally with 0.3s ease. Content crossfades.
- Chip selection: bg and text transition 0.2s ease.
- Card expand: arrow rotates 180deg (0.25s ease), detail expands with max-height animation 0.35s ease-out.
- Tried toggle: icon transforms circle→checkmark, color transitions 0.25s.

ICONS: Lucide-style linear SVG icons. Category icons use distinct subtle colors. NO emoji in UI.

DO NOT USE: tab underline without sliding animation, cards without internal visual hierarchy, uniform white backgrounds for all card types.
```

---

### 页面 3: 我的 -- 个人中心

#### 3-1 页面概述

用户的个人中心。包含个人信息卡、风格画像卡、伴侣匹配区、本周训练/累计收藏/已尝试场景统计数据、功能菜单（联系客服、关于等）。是整个小程序的"家"。

#### 3-2 设计风格关键词

**Personal sanctuary** (个人庇护所), **composed depth** (克制的深度), **elegant utility** (优雅实用)

#### 3-3 布局结构描述

```
┌── Status Bar ──────────────────────────┐
├── Header (毛玻璃) ──────────────────────┤
│  "我的"                                │
├────────────────────────────────────────┤
│                                        │
│  [个人信息卡片]                         │
│  gradient-sunset 背景, 圆角 24rpx       │
│  ┌────────────────────────────────┐    │
│  │         [头像 70pt 圆形]        │    │
│  │        白色半透边框             │    │
│  │                                │    │
│  │        昵称 ✎                  │    │
│  │        懂你，不定义你            │    │
│  └────────────────────────────────┘    │
│                                        │
│  [风格画像卡片]                         │
│  ┌────────────────────────────────┐    │
│  │ [风格icon] 你的育儿风格         │    │
│  │            温暖引路型            │    │
│  │            "用共情引导..."      │    │
│  │                    查看完整报告 ›│    │
│  └────────────────────────────────┘    │
│  (未测评: 引导卡片, Type C 样式)       │
│                                        │
│  [伴侣匹配卡片]                         │
│  ┌────────────────────────────────┐    │
│  │ 状态1: 已匹配                   │    │
│  │  [你的风格] × [伴侣风格]        │    │
│  │  [查看匹配报告 →]             │    │
│  │                                │    │
│  │ 状态2: 收到邀请                 │    │
│  │  伴侣邀请你进行风格匹配         │    │
│  │  [开始评估] [忽略]             │    │
│  │                                │    │
│  │ 状态3: 已邀请等待中             │    │
│  │  已发送邀请... [再次邀请]       │    │
│  │                                │    │
│  │ 状态4: 未邀请                   │    │
│  │  [邀请伴侣测一测 →]            │    │
│  └────────────────────────────────┘    │
│                                        │
│  [数据统计卡片] (三栏)                  │
│  ┌──────┬──────┬──────┐             │
│  │ 本周 │ 累计 │ 已尝 │             │
│  │ 训练 │ 收藏 │ 试场 │             │
│  │  3   │  12  │  8   │             │
│  └──────┴──────┴──────┘             │
│                                        │
│  [功能菜单]                             │
│  ┌────────────────────────────────┐    │
│  │ 📞 联系客服                  › │    │
│  │ ℹ️ 关于父母型格              › │    │
│  └────────────────────────────────┘    │
│                                        │
└────────────────────────────────────────┘
```

#### 3-4 配色方案

| 元素 | 色值 | 说明 |
|------|------|------|
| 个人信息卡背景 | `linear-gradient(160deg, #4A6CF7 0%, #6366F1 40%, #818CF8 100%)` | gradient-sunset |
| 个人信息卡装饰 | 右上角 120pt 直径 `rgba(255,255,255,0.08)` 圆形光斑 |  |
| 头像背景 | `rgba(255,255,255,0.25)` + `backdrop-filter: blur(2px)` | 玻璃态 |
| 头像边框 | `2rpx solid rgba(255,255,255,0.35)` |  |
| 昵称文字 | `#FFFFFF`, `36rpx` weight `700` |  |
| Slogan | `#FFFFFF` opacity `0.75`, `24rpx` |  |
| 风格画像卡 | 根据用户风格类型动态变化渐变色 (见 2.2) | 5 种风格 5 种色 |
| 风格画像卡未测评 | `#FFFFFF` + `#E2E8F0` 边框 | 引导态 |
| 伴侣匹配卡 | bg `#FFFFFF`, 圆角 `20rpx`, shadow `0 1px 4px rgba(15,23,42,0.06)` | Type A |
| 统计卡片 | bg `#FFFFFF`, 圆角 `20rpx`, 每栏间 `1rpx #F1F5F9` 分割线 | 三栏等分 |
| 统计数字 | `44rpx` weight `800` `#0F172A` | 大字 |
| 统计标签 | `22rpx` weight `400` `#94A3B8` | 小字 |
| 菜单项 | 分割线 `1rpx solid #F1F5F9` |  |

#### 3-5 关键 UI 组件规格

**个人信息卡片**:
- 高度: 最小 `280rpx`
- 圆角: `24rpx`
- 内边距: `48rpx 32rpx 36rpx`
- 居中布局
- 装饰: 右上角光斑 + 左下角更小的光斑

**头像**:
- `140rpx x 140rpx` 圆形 (70pt)
- 默认显示风格相关插画 icon (非 emoji)
- 可点击更换头像 (open-type="chooseAvatar")

**风格画像卡片**:
- 内边距: `28rpx` (未测评) / `32rpx` (已测评)
- 已测评: 顶部根据风格类型显示微弱的风格专属渐变色条 (60rpx 高, opacity 0.4)
- 布局: flex row, 左 icon + 中信息 + 右箭头
- 未测评: Type C 引导样式, 虚线边框

**伴侣匹配卡片**:
- 5 种状态各不同视觉:
  - 已匹配: 双方风格 tag 并排 + 查看报告 CTA
  - 收到邀请: 暖色提示 bg `#FFFBEB` + 操作按钮
  - 已邀请: 中性等待态 + 再次邀请链接
  - 未邀请: 主色 CTA 按钮

**统计三栏**:
- 每栏: 数字上方 + 标签下方, 居中对齐
- 高度: `120rpx`
- 数字使用 Tabular Figures (等宽数字), 确保对齐

**菜单**:
- 每项: 高度 `96rpx`, padding `0 28rpx`
- flex row: icon `48rpx` 容器 + 文字 + 右箭头

#### 3-6 排版规范

| 元素 | 字号 | 字重 | 颜色 |
|------|------|------|------|
| Header 标题 | 34rpx | 700 | `#0F172A` |
| 昵称 | 36rpx | 700 | `#FFFFFF` |
| Slogan | 24rpx | 400 | `rgba(255,255,255,0.75)` |
| 风格标签 | 30rpx | 600 | 根据风格动态 |
| 风格描述 | 24rpx | 400 | `#475569` |
| 统计数字 | 44rpx | 800 | `#0F172A` |
| 统计标签 | 22rpx | 400 | `#94A3B8` |
| 菜单文字 | 30rpx | 500 | `#0F172A` |
| 伴侣状态文字 | 28rpx | 500 | 可变 |

#### 3-7 状态变体

| 状态 | 触发条件 | 视觉变化 |
|------|---------|---------|
| 个人信息加载 | 获取用户信息中 | 头像和昵称显示 skeleton |
| 头像未设置 | 无头像 | 显示默认风格插画 icon |
| 风格已测评 | 有评估结果 | 风格卡显示对应渐变色 + 完整信息 |
| 风格未测评 | 无评估结果 | Type C 引导卡片 |
| 伴侣已匹配 | matchStatus='matched' | 双方风格 tag + 查看报告 |
| 伴侣收到邀请 | matchStatus='pending_received' | 暖色提示 + 操作按钮 |
| 伴侣已发出邀请 | matchStatus='pending_sent' | 等待态 |
| 伴侣未邀请 | matchStatus='none' | CTA 按钮 |
| 统计加载 | 数据获取中 | 数字显示 skeleton (24rpx 短线) |

#### 3-8 微交互描述

```
1. 头像点击:
   - 按压态: scale 0.95, opacity 0.8, 0.15s
   - 更换后: 新头像 fadeIn 0.3s

2. 风格卡片:
   - 已测评: 卡片顶部渐变条随风格类型切换颜色, 0.5s color transition
   - 未测评→已测评 (首次测评后): 卡片从 Type C 过渡到完整样式, morph 动画 0.5s

3. 统计数字:
   - 页面加载时数字从 0 递增到目标值 (count-up animation), 0.8s ease-out

4. 菜单项:
   - 按压态: bg 过渡到 `#F1F5F9`, 0.15s ease
```

#### 3-9 全英文 Design Prompt

```
Design a WeChat Mini Program "Profile/My" page for "ParentType". Design width: 375pt.

VISUAL IDENTITY: A personal sanctuary -- the user's home base in the app. Composed, elegant, with moments of warmth. Think of a personal dashboard that feels like a well-designed wallet card rather than a settings screen.

LAYOUT (vertical scroll, 32rpx horizontal padding):

1. Header (44pt): Frosted glass, centered title "我的" (34rpx, 700, #0F172A).

2. PERSONAL INFO CARD (top, full-width):
   - Background: linear-gradient(160deg, #4A6CF7 0%, #6366F1 40%, #818CF8 100%)
   - Border-radius: 24rpx, min-height: 280rpx
   - Decorative: Large 120pt diameter circular glow at top-right, rgba(255,255,255,0.08). Smaller one at bottom-left.
   - Padding: 48rpx 32rpx 36rpx, fully centered.
   - Avatar: 140rpx circle. Glassmorphism effect -- bg rgba(255,255,255,0.25) + backdrop-filter blur(2px). Border: 2rpx solid rgba(255,255,255,0.35). Shows user photo or a default abstract parenting-style illustration (NOT emoji).
   - Nickname: 36rpx weight 700 color #FFFFFF. Editable (small ✎ icon at 0.5 opacity).
   - Tagline: "懂你，不定义你" 24rpx weight 400 color rgba(255,255,255,0.75). Margin-top 8rpx.

3. STYLE PROFILE CARD:
   - Has assessment: Card with subtle top gradient bar (60rpx height, opacity 0.4) colored per the user's parenting style (see 5-style palette in section 2.2). bg #FFFFFF, border-radius 20rpx, shadow-card. Padding 32rpx. Left: custom SVG style icon (48rpx, colored per style). Center: "你的育儿风格" label (22rpx #94A3B8) + style name (30rpx 600 #0F172A) + style tagline (24rpx 400 #475569). Right: › arrow.
   - No assessment: Type C CTA card. Border 1px dashed #B1C0FF, bg linear-gradient(160deg, #FFFFFF, #EDF1FF). Text: "认识一下你的育儿风格" + "花 2 分钟，让 AI 的建议更懂你".

4. PARTNER MATCH CARD:
   - Title: "👫 伴侣匹配" (using custom SVG icon, not emoji) -- 28rpx 600 #0F172A.
   - bg #FFFFFF, border-radius 20rpx, shadow-card, padding 28rpx. Margin-top 24rpx.
   - FOUR STATES:
     a) Matched: Two style tag pills side by side with × between them. "你" tag bg #EDF1FF text #4A6CF7. "伴侣" tag bg #FFF7ED text #F59E0B. Below: "查看匹配报告 →" link (28rpx 600 #4A6CF7).
     b) Received invite: Warm amber hint area (bg #FFFBEB, border-radius 12rpx). Icon + "伴侣邀请你进行风格匹配" (28rpx 500). Two buttons: "开始评估" (primary gradient pill) + "忽略" (text link).
     c) Invite sent: Neutral state. "已发送邀请，等待伴侣完成评估" (28rpx #475569). "再次邀请" link.
     d) Not invited: "邀请伴侣测一测" full-width outline button (88rpx height, border 2rpx #4A6CF7, text #4A6CF7 30rpx 600).

5. STATS ROW (3-column):
   - bg #FFFFFF, border-radius 20rpx, shadow-card. Height 120rpx.
   - Columns separated by 1rpx #F1F5F9 vertical dividers.
   - Each column: centered. Number (44rpx weight 800 #0F172A, tabular figures) on top, label (22rpx 400 #94A3B8) below with 4rpx gap.
   - Columns: "本周训练" / "累计收藏" / "已尝试场景".

6. MENU SECTION:
   - bg #FFFFFF, border-radius 20rpx, shadow-card. Margin-top 24rpx.
   - Two menu items, each 96rpx height, padding 0 28rpx:
     a) [Custom icon 48rpx container] + "联系客服" (30rpx 500 #0F172A) + › arrow. Divider below.
     b) [Custom icon 48rpx container] + "关于父母型格" (30rpx 500 #0F172A) + › arrow.
   - Press state: bg transitions to #F1F5F9 over 0.15s.

INTERACTIONS:
- Stats numbers animate with count-up effect (0.8s ease-out) on page load.
- Profile card avatar: press scale(0.95) + opacity(0.8), 0.15s.
- Style card: top gradient bar color transitions smoothly (0.5s) when style changes.
- Menu items: subtle bg press feedback.

ICONS: All icons are custom SVG (linear, 2pt stroke, Lucide-style). NO emoji in UI -- use abstract illustrations for avatar placeholder and style type indicators.

DO NOT USE: flat single-color cards, emoji icons, uniform card styling without visual hierarchy, centered layout without breathing space.
```

---

### 页面 4: 评估页 -- 12 题问答

#### 4-1 页面概述

12 道生活场景单选题。用户阅读场景描述后，从 4 个选项中选一个最接近自己反应的那个。需要降低用户的"被评判感"。

#### 4-2 设计风格关键词

**Guided reflection** (引导式反思), **calm progression** (平静推进), **non-judgmental** (非评判)

#### 4-3 布局结构描述

```
┌── Status Bar ──────────────────────────┐
├── Header (毛玻璃) ──────────────────────┤
│  "父母型格"              [关闭 ×]       │
├────────────────────────────────────────┤
│  [进度区]                               │
│  第 3/12 题                             │
│  ████████░░░░░░░░░░░░ (进度条)          │
│  (带圆角 + 渐变填充 + 过渡动画)          │
├────────────────────────────────────────┤
│                                        │
│  [题目卡片]                             │
│  ┌────────────────────────────────┐    │
│  │                                │    │
│  │  孩子把牛奶洒了一地。            │    │
│  │  你正在赶时间出门，             │    │
│  │  这时候你会...                  │    │
│  │                                │    │
│  │  [选项 A] 先安抚孩子情绪...     │    │
│  │  [选项 B] 立即指出错误...       │    │
│  │  [选项 C] 快速收拾，不谈...     │    │
│  │  [选项 D] 让孩子自己收拾...     │    │
│  │                                │    │
│  └────────────────────────────────┘    │
│                                        │
│  [操作区]                               │
│  ‹ 上一题           [选择后自动下一题]   │
│                 (最后: 查看我的结果)     │
│                                        │
│  "凭第一感觉选择，没有对错之分"           │
│                                        │
│  [首次评估提示] (仅已测用户可见)        │
│  上次结果: 温暖引路型 · 查看 ›          │
│                                        │
└────────────────────────────────────────┘
```

#### 4-4 配色方案

| 元素 | 色值 | 说明 |
|------|------|------|
| 页面背景 | `#F8FAFC` | 干净 |
| 进度文字 | `22rpx` `#94A3B8` | 低调 |
| 进度条背景 | `#EDF1FF`, 高度 `8rpx`, 圆角 `4rpx` | 柔和 |
| 进度条填充 | `linear-gradient(90deg, #4A6CF7, #6B8AFF)` | 渐变 |
| 题目卡片 | `#FFFFFF`, 圆角 `24rpx`, shadow `0 2px 16px rgba(15,23,42,0.06)` | Type A 升级 |
| 题目文字 | `32rpx` weight `700` `#0F172A`, 行高 `1.6` | 清晰 |
| 选项背景 | `linear-gradient(160deg, #FFFFFF, #FAFBFF)` | 微调 |
| 选项边框 | `2rpx solid #E2E8F0` | 默认 |
| 选项选中边框 | `2rpx solid #4A6CF7` | 激活 |
| 选项选中背景 | `#EDF1FF` | 激活 |
| 选项标签圆 | 默认: `#EDF1FF` bg + `#3451D1` text, 选中: `#4A6CF7` bg + `#FFFFFF` text |  |
| 提示文字 | `24rpx` `#94A3B8`, 居中 | 降低焦虑 |

#### 4-5 关键 UI 组件规格

**进度条**:
- 高度: `8rpx`
- 圆角: `4rpx`
- 背景: `#EDF1FF`
- 填充: `linear-gradient(90deg, #4A6CF7, #6B8AFF)`
- 宽度过渡: `0.4s cubic-bezier(0.4,0,0.2,1)`
- 上方: 步骤文字 `22rpx` `#94A3B8`

**题目卡片**:
- 内边距: `48rpx 36rpx 40rpx`
- 题目文字: `32rpx` weight `700` `#0F172A`, 行高 `1.6`, margin-bottom `40rpx`
- 选项间距: `20rpx`

**选项按钮**:
- 内边距: `28rpx 24rpx`
- 圆角: `16rpx`
- 布局: flex row, 标签圆 `48rpx x 48rpx` (比首页大) + 文字
- 标签圆: `28rpx` weight `700`
- 选项文字: `28rpx` weight `500` `#0F172A`, 行高 `1.55`
- 选中过渡: `0.15s ease` border + background

**"上一题"按钮**:
- 文字链接样式, `28rpx` `#94A3B8`
- 第一题时隐藏

**提交按钮** (最后一题):
- 全宽, `96rpx` 高
- `linear-gradient(135deg, #4A6CF7, #6B8AFF)` 背景
- 白色文字 `32rpx` weight `700`
- 阴影: `0 6px 24px rgba(74,108,247,0.35)`
- 圆角: `48rpx` (全圆角)

**已测提示条**:
- bg `#EDF1FF`, padding `16rpx 32rpx`, 居中
- 文字: `24rpx` `#3451D1`

#### 4-6 排版规范

| 元素 | 字号 | 字重 | 颜色 |
|------|------|------|------|
| 步骤文字 | 22rpx | 400 | `#94A3B8` |
| 题目 | 32rpx | 700 | `#0F172A` |
| 选项文字 | 28rpx | 500 | `#0F172A` |
| 选项标签 | 28rpx | 700 | 可变 |
| 提交按钮 | 32rpx | 700 | `#FFFFFF` |
| 提示文字 | 24rpx | 400 | `#94A3B8` |

#### 4-7 状态变体

| 状态 | 触发条件 | 视觉变化 |
|------|---------|---------|
| 首题 | currentIndex=0 | "上一题" 隐藏, 进度条在 0 |
| 中间题 | 0 < idx < 11 | "上一题" 显示, 进度条在 idx/12 |
| 末题 | currentIndex=11 | "查看我的结果" 按钮显示 (替代自动跳转) |
| 选项选中 | 用户点击 | 选中项高亮, 0.25s 后自动跳转下一题 |
| 提交中 | 点击提交 | 按钮显示 loading + "正在整理你的风格..." |
| 首次评估 | 无历史结果 | 不显示"上次结果"提示条 |
| 复测 | 有历史结果 | 显示"上次结果: xxx"提示条 |

#### 4-8 微交互描述

```
1. 选项点击:
   - 选中项: border 0.15s ease #E2E8F0→#4A6CF7, bg 0.15s ease →#EDF1FF
   - 标签圆: fill 0.2s ease, 从空心变实心
   - 250ms 后自动推进到下一题 (非最后一题时)

2. 题目切换:
   - 旧题: slideOutLeft + fadeOut, 0.2s
   - 新题: slideInRight + fadeIn, 0.25s, delay 0.05s
   - 进度条: width 过渡 0.4s cubic-bezier(0.4,0,0.2,1)

3. 提交:
   - 按钮文字变为 loading 状态
   - 提交成功后整个页面 scaleDown + fadeOut, 0.3s, 跳转结果页
```

#### 4-9 全英文 Design Prompt

```
Design a WeChat Mini Program assessment/quiz page for "ParentType" -- "Discover Your Parenting Style". Design width: 375pt. This is a 12-question scenario-based quiz where users pick the response closest to their own behavior. NO right or wrong answers.

VISUAL IDENTITY: Guided self-reflection. Calm, non-judgmental, inviting. This is NOT a test -- it's a mirror. The UI should feel like answering thoughtful questions from a wise friend, not taking an exam.

LAYOUT:
1. Header (44pt): Frosted glass. Left: "父母型格" brand wordmark. Right: × close button (24rpx, circular, outlined).
2. Content area padded 32rpx horizontally, 40rpx top.

3. PROGRESS SECTION:
   - Step text: "第 3/12 题" (22rpx, 400, #94A3B8). Left-aligned.
   - Progress bar: width 100%, height 8rpx, bg #EDF1FF, border-radius 4rpx. Fill: linear-gradient(90deg, #4A6CF7, #6B8AFF), width animated with 0.4s cubic-bezier(0.4,0,0.2,1).
   - Margin-bottom: 48rpx.

4. QUESTION CARD:
   - bg #FFFFFF, border-radius 24rpx, shadow 0 2px 16px rgba(15,23,42,0.06), padding 48rpx 36rpx 40rpx.
   - Question text: 32rpx, weight 700, color #0F172A, line-height 1.6. Margin-bottom 40rpx.
   - Scenario examples: "孩子把牛奶洒了一地。你正在赶时间出门，这时候你会..."

5. OPTION BUTTONS (4 per question, vertical stack, gap 20rpx):
   - Default state: bg linear-gradient(160deg, #FFFFFF, #FAFBFF), border 2rpx solid #E2E8F0, border-radius 16rpx, padding 28rpx 24rpx, min-height 88rpx.
   - Layout: [Circle label 48rpx diameter with A/B/C/D letter, 28rpx 700, bg #EDF1FF, text #3451D1] + [Option text 28rpx 500 #0F172A, line-height 1.55]. Gap 20rpx.
   - Selected state: border changes to #4A6CF7, bg changes to #EDF1FF. Circle label becomes solid fill #4A6CF7 with white text.
   - Transition: border and bg 0.15s ease.

6. NAVIGATION ROW:
   - "‹ 上一题" (28rpx, #94A3B8, shown only when not on first question). Left-aligned.
   - On last question (q12): Full-width submit button "查看我的结果" (96rpx height, gradient #4A6CF7→#6B8AFF, white text 32rpx 700, border-radius 48rpx, shadow 0 6px 24px rgba(74,108,247,0.35)). Loading state shows "正在整理你的风格...".
   - Non-last questions: auto-advance 250ms after selection.

7. HINT TEXT (centered below):
   - "凭第一感觉选择，没有对错之分" (24rpx, 400, #94A3B8). Margin-top 32rpx.

8. RETEST BANNER (top, only if user has prior result):
   - Subtle bar: bg #EDF1FF, padding 16rpx 32rpx, text "上次结果：温暖引路型 · 查看 ›" (24rpx, #3451D1).

INTERACTIONS:
- Option tap: highlight animation 0.15s, then auto-advance (non-last) or show submit (last).
- Question transition: old slides out left (0.2s), new slides in from right (0.25s delay 0.05s).
- Progress bar: smooth width transition 0.4s cubic-bezier(0.4,0,0.2,1).
- Submit: button transitions to loading text, page fades out on success.

ICONS: Custom linear SVG. Close button is simple × icon. NO emoji in UI.

DO NOT USE: exam-like numbering (big red numbers), "correct/wrong" color coding, stressful progress indicators (countdown timers, red warnings), clinical/medical visual language.
```

---

### 页面 5: 评估结果页 -- 风格画像结果

#### 5-1 页面概述

用户完成 12 题后看到的结果页。展示主导风格大卡、副型提示、沟通建议列表、以及三个 CTA（场景教练/邀请伴侣/分享）。这是"被看见"的关键时刻。

#### 5-2 设计风格关键词

**Reveal moment** (揭晓时刻), **warm insight** (温暖洞察), **empowered reflection** (被赋能的反观)

#### 5-3 布局结构描述

```
┌── Status Bar ──────────────────────────┐
├── Header (毛玻璃) ──────────────────────┤
│  "我的风格画像"                         │
├────────────────────────────────────────┤
│                                        │
│  [主型大卡]                             │
│  ┌────────────────────────────────┐    │
│  │                                │    │
│  │     [风格专属插画 88rpx]       │    │
│  │                                │    │
│  │     温暖引路型                  │    │
│  │     "用共情引导，用理解搭建"     │    │
│  │                                │    │
│  │  "你是一位善于倾听和共情的家长。│    │
│  │   在面对孩子的情绪时，你的第一反│    │
│  │   应是安抚和理解，而不是急于纠正│    │
│  │   或说教。这种风格让孩子感受到安│    │
│  │   全和被接纳..."                │    │
│  │                                │    │
│  └────────────────────────────────┘    │
│                                        │
│  [副型点缀] (如有)                      │
│  ┌────────────────────────────────┐    │
│  │  你身上还有几分「规则掌舵型」   │    │
│  │  的影子                        │    │
│  └────────────────────────────────┘    │
│                                        │
│  [沟通建议]                             │
│  ┌────────────────────────────────┐    │
│  │  可以试试的沟通方式              │    │
│  │                                │    │
│  │  ❶ 在安抚情绪后，记得设定明确   │    │
│  │     的行为边界                  │    │
│  │  ❷ ...                        │    │
│  │  ❸ ...                        │    │
│  └────────────────────────────────┘    │
│                                        │
│  [CTA 区域]                             │
│  ┌────────────────────────────────┐    │
│  │  [试试你的风格在真实场景中      │    │
│  │   表现如何 →]   (主 CTA)       │    │
│  │                                │    │
│  │  [👫 邀请伴侣测一测]            │    │
│  │   (次 CTA, 轮廓按钮)           │    │
│  │                                │    │
│  │  [分享给好友，一起测一测]       │    │
│  │   (分享按钮)                   │    │
│  │                                │    │
│  │  [重新测一测]                   │    │
│  │   (文字链接)                   │    │
│  └────────────────────────────────┘    │
│                                        │
│  [免责声明]                             │
│  "以上内容基于 Baumrind 教养理论..."   │
│                                        │
│  [反向引流] (非首次评估)                │
│  基于你的风格，获得每日育儿建议 →      │
│                                        │
└────────────────────────────────────────┘
```

#### 5-4 配色方案

主型大卡使用**5 种风格专属渐变色** (见 2.2 节)。以"温暖引路型"为例：

| 元素 | 色值 | 说明 |
|------|------|------|
| 主型卡背景 | `linear-gradient(160deg, #FFFFFF, #FFF5F3)` | 风格专属微调 |
| 主型卡渐变顶条 | `linear-gradient(90deg, #FF8C69, #FF6B8A)` | 温暖引路型专属 |
| 风格名称 | `44rpx` weight `700` `#0F172A` |  |
| 风格 tagline | `28rpx` weight `600` `#FF6B8A` (风格色) |  |
| 风格描述 | `28rpx` weight `400` `#475569`, 行高 `1.8` |  |
| 副型卡片 | bg `#FFF5F3` (风格色的 50 tint) | 柔和 |
| 沟通建议标题 | `24rpx` weight `700` `#4A6CF7`, 字间距 `1rpx` | 分组标签 |
| 建议项 | bg `#FFFFFF`, 左侧 `4rpx` 主色竖线, 圆角 `16rpx` | 卡片列表 |
| 建议编号 | 圆形 `36rpx`, bg 风格色-100, text 风格色-dark |  |
| 主 CTA | `linear-gradient(135deg, #FF8C69, #FF6B8A)` (风格色渐变) | 风格专属 |
| 次 CTA | 透明 + `2rpx` 风格色边框 | 轮廓 |
| 免责声明 | `20rpx` `#CBD5E1`, 居中 | 极低调 |

#### 5-5 关键 UI 组件规格

**主型大卡**:
- 顶部渐变条: `60rpx` 高, 风格专属色
- 内边距: `48rpx 36rpx 40rpx`
- 圆角: `24rpx`
- 阴影: `0 4px 24px rgba(15,23,42,0.08)`
- 风格插画: `88rpx x 88rpx`, 居中, margin-bottom `24rpx`
  - 5 种风格各有一个抽象 SVG 插画 (非 emoji)
- 风格名称: `44rpx` weight `700`, 居中, margin-bottom `8rpx`
- Tagline: `28rpx` weight `600`, 居中, margin-bottom `24rpx`

**沟通建议列表**:
- Section 标题: 分组标签样式, 带主色左边竖条
- 每项: 左 `4rpx` 竖线 (主色) + 编号圆 + 文字
- 间隔: `16rpx`
- 内边距: `20rpx 24rpx`

**CTA 按钮**:
- 主 CTA (场景教练): 全宽, `96rpx` 高, 专属风格渐变, 白色文字 `30rpx` 700, 圆角 `48rpx`
- 次 CTA (邀请伴侣): 全宽, `88rpx` 高, 透明 + `2rpx` 风格色边框, text 风格色
- 分享按钮: 全宽, `88rpx` 高, 透明 + `2rpx` 主色边框, text 主色
- 重测链接: 文字链接, `24rpx` `#94A3B8`, 下划线

#### 5-6 排版规范

| 元素 | 字号 | 字重 | 颜色 |
|------|------|------|------|
| 风格名称 | 44rpx | 700 | `#0F172A` |
| Tagline | 28rpx | 600 | 风格色 |
| 风格描述 | 28rpx | 400 | `#475569` |
| 副型文字 | 24rpx | 400 | 风格色-dark |
| 建议标题 | 24rpx | 700 | `#4A6CF7` |
| 建议文字 | 28rpx | 400 | `#0F172A` |
| CTA 文字 | 30rpx | 600/700 | 可变 |
| 免责 | 20rpx | 400 | `#CBD5E1` |

#### 5-7 状态变体

| 状态 | 触发条件 | 视觉变化 |
|------|---------|---------|
| 加载态 | 获取结果中 | 主型大卡显示 skeleton |
| 首次评估 | assessmentCount=1 | 不显示"反向引流"区域 |
| 复测 | assessmentCount>1 | 显示"反向引流" + 上次结果对比(将来) |
| 有副型 | secondaryStyle != null | 显示副型提示卡片 |
| 无副型 | secondaryStyle = null | 隐藏副型提示卡片 |
| 5 种风格 | primaryStyle 不同 | 主型大卡颜色/渐变/插画全部切换 |

#### 5-8 微交互描述

```
1. 页面入场:
   - 主型大卡: fadeInScale (opacity 0→1, scale 0.94→1), 0.5s cubic-bezier(0.16,1,0.3,1)
   - 沟通建议: 各条目 stagger 入场, 每个延迟 0.1s, fadeInUp 0.4s
   - CTA 按钮: fadeInUp, 0.8s delay

2. 风格插画:
   - 呼吸动画: scale 1→1.03→1, 4s ease-in-out 循环

3. CTA 点击:
   - 按压态: scale 0.96, opacity 0.9, 0.15s
```

#### 5-9 全英文 Design Prompt

```
Design a WeChat Mini Program assessment result page for "ParentType" -- showing the user's parenting style profile. Design width: 375pt.

VISUAL IDENTITY: The "reveal moment" -- like opening a mirror and truly seeing yourself for the first time. Warm, insightful, empowering. NOT a medical report or test score. The user should feel understood, not diagnosed.

CRITICAL: This page uses 5 different color palettes depending on which parenting style the user gets. Design for one style as primary example (温暖引路型 / Warm Guide style: coral gradient #FF8C69→#FF6B8A), but note the system supports 5.

LAYOUT:
1. Header (44pt): Frosted glass, centered title "我的风格画像" (34rpx, 700, #0F172A).
2. Content: 32rpx horizontal padding, 40rpx top.

3. MAIN STYLE HERO CARD (full-width):
   - Top gradient bar: 60rpx height, gradient #FF8C69→#FF6B8A (style-specific).
   - Card body: bg linear-gradient(160deg, #FFFFFF, #FFF5F3), border-radius 24rpx, shadow 0 4px 24px rgba(15,23,42,0.08), padding 48rpx 36rpx 40rpx.
   - Abstract SVG illustration (88rpx x 88rpx, centered) representing the style. Each of the 5 styles has a unique abstract illustration. NOT emoji. This one: warm circular shapes with soft glow.
   - Style name: "温暖引路型" (44rpx, weight 700, #0F172A, centered). Margin-top 24rpx.
   - Tagline: "用共情引导，用理解搭建" (28rpx, weight 600, #FF6B8A, centered). Margin-top 8rpx.
   - Description paragraph: 28rpx, weight 400, #475569, line-height 1.8, text-align left, margin-top 24rpx. "你是一位善于倾听和共情的家长。在面对孩子的情绪时..."

4. SECONDARY STYLE HINT (if applicable):
   - Subtle card: bg #FFF5F3, border-radius 16rpx, padding 18rpx 24rpx, centered text.
   - "你身上还有几分「规则掌舵型」的影子" (24rpx, 400, style-dark color). Margin-top 20rpx.

5. COMMUNICATION TIPS SECTION:
   - Section label: "可以试试的沟通方式" (24rpx, weight 700, #4A6CF7, letter-spacing 1rpx). Margin-top 40rpx, margin-bottom 16rpx. With small left accent bar (4rpx x 20rpx, style color).
   - Tip items (3-4 items, gap 16rpx):
     - bg #FFFFFF, border-radius 16rpx, border-left 4rpx solid style-color, shadow 0 1px 4px rgba(15,23,42,0.06), padding 20rpx 24rpx.
     - Layout: [Number circle 36rpx, bg style-100, text style-dark, 22rpx 700] + [Tip text 28rpx 400 #0F172A, line-height 1.7]. Gap 16rpx.

6. CTA SECTION (margin-top 48rpx, vertical stack, gap 20rpx):
   - Primary CTA: "试试你的风格在真实场景中表现如何 →" -- full-width, 96rpx height, gradient #FF8C69→#FF6B8A (style-specific), white text 30rpx 700, border-radius 48rpx, shadow 0 6px 24px rgba(255,140,105,0.35).
   - Secondary CTA: "👫 邀请伴侣测一测" -- full-width, 88rpx height, transparent bg, 2rpx border style-color, text style-color 30rpx 600, border-radius 44rpx. Use custom SVG couple icon, not emoji.
   - Share button: "分享给好友，一起测一测" -- same outline style, indigo (#4A6CF7) border and text.
   - Retest link: "重新测一测" -- 24rpx, #94A3B8, underlined, centered. Margin-top 28rpx.

7. DISCLAIMER (bottom):
   - "以上内容基于 Baumrind 教养理论..." (20rpx, 400, #CBD5E1, centered). Margin-top 48rpx. Keep very subtle.

8. CROSSLINK (non-first assessment only):
   - "基于你的风格，获得每日育儿建议 →" -- bg linear-gradient(135deg, #F8FAFF, #F0F3FF), padding 16rpx 24rpx, border-radius 12rpx, text 26rpx #4A6CF7.

INTERACTIONS:
- Hero card enters with fadeInScale: opacity 0→1 + scale 0.94→1, 0.5s cubic-bezier(0.16,1,0.3,1).
- Tip items stagger in at 0.1s intervals, each fadeInUp 0.4s.
- CTA buttons fadeInUp with 0.8s delay.
- Style illustration has subtle breathe animation (scale 1→1.03, 4s cycle).
- Button press: scale(0.96), opacity(0.9), 0.15s.

5 STYLE PALETTES (apply to gradient bar, tagline color, tip accent, primary CTA):
- 温暖引路型: #FF8C69→#FF6B8A (coral)
- 规则掌舵型: #4A6CF7→#6366F1 (indigo)
- 自由暖阳型: #F59E0B→#FBBF24 (amber)
- 从容放手型: #10B981→#6EE7B7 (teal)
- 灵活切换型: #8B5CF6→#A78BFA (violet)

ICONS: Custom SVG abstract illustrations for each style. NO emoji for style representation. Use Lucide-style icons for UI elements.

DO NOT USE: score numbers, percentage scales, "you are X% authoritative" displays, diagnostic/clinical language, red/yellow/green traffic-light color coding, bar charts or radar charts.
```

---

### 页面 6: 邀请落地页 -- 匹配邀请验证

#### 6-1 页面概述

伴侣 B 通过邀请码进入此页面。系统验证邀请码后展示 3 种状态：验证中、无效邀请、有效邀请（已测评/未测评两个子态）。

#### 6-2 设计风格关键词

**Gentle threshold** (温柔的门槛), **clear state clarity** (清晰的状态表达), **low-friction invitation** (低摩擦邀请)

#### 6-3 布局结构描述

```
┌── Status Bar ──────────────────────────┐
├── Header (毛玻璃) ──────────────────────┤
│  "父母型格"                             │
├────────────────────────────────────────┤
│                                        │
│  [验证中]                               │
│  ● ● ● (三点脉冲)                       │
│  正在验证邀请...                        │
│                                        │
│  ──── OR ────                          │
│                                        │
│  [无效邀请]                             │
│  ┌────────────────────────────────┐    │
│  │    [插画: 破损信封]            │    │
│  │                                │    │
│  │    邀请码无效                   │    │
│  │    可能已过期或已被使用...      │    │
│  │    [返回首页]                  │    │
│  └────────────────────────────────┘    │
│                                        │
│  ──── OR ────                          │
│                                        │
│  [有效邀请 -- 已测评用户]               │
│  ┌────────────────────────────────┐    │
│  │    [插画: 两个人物]            │    │
│  │                                │    │
│  │    你已完成育儿风格评估         │    │
│  │    伴侣的风格是：温暖引路型      │    │
│  │                                │    │
│  │    [立即匹配]  (主按钮)         │    │
│  │    [重新评估]  (次按钮)         │    │
│  │    暂时跳过                    │    │
│  └────────────────────────────────┘    │
│                                        │
│  ──── OR ────                          │
│                                        │
│  [有效邀请 -- 未测评用户]               │
│  ┌────────────────────────────────┐    │
│  │    [插画: 两个人物]            │    │
│  │                                │    │
│  │    你的伴侣刚完成了评估         │    │
│  │    伴侣的风格是：温暖引路型      │    │
│  │    花 2 分钟完成评估...         │    │
│  │                                │    │
│  │    [开始评估]  (主按钮)         │    │
│  │    暂时跳过                    │    │
│  └────────────────────────────────┘    │
│                                        │
└────────────────────────────────────────┘
```

#### 6-4 配色方案

| 元素 | 色值 |
|------|------|
| 页面背景 | `#F8FAFC`, 垂直居中布局 |
| 状态卡片 | bg `#FFFFFF`, 圆角 `24rpx`, shadow `0 4px 24px rgba(15,23,42,0.08)`, padding `60rpx 40rpx` |
| 插画 | 柔和 SVG 插画, 80rpx 高 |
| 标题 | `36rpx` weight `700` `#0F172A` |
| 描述 | `28rpx` weight `400` `#475569`, 行高 `1.7` |
| 伴侣风格 | `28rpx` weight `600` `#4A6CF7` (强调色) |
| 主按钮 | `linear-gradient(135deg, #4A6CF7, #6B8AFF)`, 白色文字 |
| 次按钮 | 透明 + `2rpx #4A6CF7` 边框, text `#4A6CF7` |
| 跳过链接 | `26rpx` `#CBD5E1` |
| 无效图标 | `80rpx` 灰色调插画 + 灰色文字 |

#### 6-5 全英文 Design Prompt

```
Design a WeChat Mini Program invite landing page for "ParentType" -- where a partner arrives via an invitation code to complete style matching. Design width: 375pt.

VISUAL IDENTITY: A gentle threshold -- welcoming, clear, low-pressure. Not a login gate or verification wall. The user should feel invited, not interrogated.

LAYOUT: Vertically centered card on page (min-height: 100vh). bg #F8FAFC with subtle radial gradient atmosphere.

THREE STATES (mutually exclusive):

STATE 1 -- VERIFYING:
- Center card (Type A, padding 60rpx 40rpx, text-align center).
- Three-dot pulse animation: 3 dots (8rpx diameter, #4A6CF7, gap 8rpx), opacity pulse 0.3→1→0.3, 1.4s cycle.
- Text below: "正在验证邀请..." (28rpx, 400, #94A3B8).

STATE 2 -- INVALID:
- Center card with a soft illustration of a torn/disconnected envelope (80rpx, muted grays, opacity 0.6).
- Title: "邀请码无效" (36rpx, 700, #0F172A).
- Description: "邀请码可能已过期或已被使用，请联系伴侣重新发送邀请。" (28rpx, 400, #475569, line-height 1.7).
- Button: "返回首页" -- full-width, 88rpx height, bg #F1F5F9, text #475569 30rpx 600, border-radius 44rpx.

STATE 3A -- VALID (user already assessed):
- Center card with a soft illustration of two abstract human figures connected by a subtle line (80rpx, indigo tones).
- Title: "你已完成育儿风格评估" (36rpx, 700, #0F172A).
- Partner style reveal: "伴侣的风格是：温暖引路型" where style name is highlighted in #4A6CF7 weight 600.
- Description: "无需重新评估，直接查看你们的匹配报告。" (28rpx, 400, #475569).
- Primary button: "立即匹配" -- full-width, 96rpx, gradient #4A6CF7→#6B8AFF, white text 32rpx 700, shadow 0 6px 24px rgba(74,108,247,0.35), border-radius 48rpx.
- Secondary button: "重新评估" -- full-width, 88rpx, transparent + 2rpx #4A6CF7 border, text #4A6CF7 30rpx 600.
- Skip link: "暂时跳过" (26rpx, #CBD5E1, centered).

STATE 3B -- VALID (user not yet assessed):
- Same card style. Different title: "你的伴侣刚完成了评估" (36rpx, 700).
- Partner style reveal same as 3A.
- Description: "花 2 分钟完成评估，看看你们是'神队友'还是需要磨合的'互补搭档'。" (28rpx, 400, #475569).
- Primary button: "开始评估" -- same primary style as 3A.
- Skip link: "暂时跳过" (26rpx, #CBD5E1).

INTERACTIONS:
- Three-dot pulse: sequential opacity animation, 0.2s stagger, 1.4s cycle.
- Card enters: fadeInScale 0.4s ease-out.
- Button press: scale(0.96) 0.15s, bg darkens slightly.

ICONS: Custom SVG illustrations for envelope, figures, loading dots. NO emoji.

DO NOT USE: scary error icons (big red ×), cluttered layout, multiple competing CTAs.
```

---

### 页面 7: 匹配报告页 -- 双人兼容性报告

#### 7-1 页面概述

展示双人风格匹配的 AI 分析报告。包含双方风格、互补区、注意区、AI 建议、保存和分享操作。

#### 7-2 设计风格关键词

**Relational insight** (关系洞察), **balanced perspective** (平衡视角), **constructive framing** (建设性框架)

#### 7-3 布局结构描述

```
┌── Status Bar ──────────────────────────┐
├── Header (毛玻璃) ──────────────────────┤
│  "你们的匹配报告"                       │
├────────────────────────────────────────┤
│                                        │
│  [报告头部]                             │
│       🎯 (SVG icon)                    │
│     你们的匹配报告                      │
│  ┌──────────┐ × ┌──────────┐          │
│  │你: 温暖引路│   │伴侣: 规则掌舵│         │
│  └──────────┘   └──────────┘          │
│                                        │
│  [互补区] (Type D 卡片, 左边绿线)       │
│  ┃ ✅ 互补区                           │
│  ┃ "你们在情绪回应和规则设定两个维度..."  │
│                                        │
│  [注意区] (Type D 卡片, 左边黄线)       │
│  ┃ ⚠️ 注意区                           │
│  ┃ "在作业监督和屏幕时间管理上..."       │
│                                        │
│  [AI 建议] (Type D 卡片, 左边蓝线)      │
│  ┃ 💡 AI 建议                          │
│  ┃ "1. 建立家庭规则共识会..."          │
│                                        │
│  [操作按钮]                             │
│  [💾 保存报告] [📤 分享给对方]         │
│                                        │
│  [免责声明]                             │
│                                        │
└────────────────────────────────────────┘
```

#### 7-4 配色方案

| 元素 | 色值 | 说明 |
|------|------|------|
| 你风格 tag | bg `#EDF1FF`, text `#4A6CF7` | indigo |
| 伴侣风格 tag | bg `#FFF7ED`, text `#F59E0B` | amber |
| 互补区左边线 | `#10B981` | 绿色 = 积极 |
| 注意区左边线 | `#F59E0B` | 黄色 = 关注 |
| 建议区左边线 | `#4A6CF7` | 蓝色 = 建设性 |
| 卡片背景 | `#FFFFFF`, 圆角 `16rpx`, shadow `0 2px 12px rgba(0,0,0,0.04)` | Type D |
| 报告标题 | `40rpx` weight `700` `#0F172A` | 居中 |

#### 7-5 全英文 Design Prompt

```
Design a WeChat Mini Program match report page for "ParentType" -- showing AI-generated compatibility analysis between two partners' parenting styles. Design width: 375pt.

VISUAL IDENTITY: Relational insight -- not a compatibility score or "you're X% compatible." This is a mirror for two people to see each other's styles clearly. Constructive, balanced, never judgmental.

LAYOUT:
1. Header (44pt): Frosted glass, centered title "你们的匹配报告" (34rpx, 700, #0F172A).
2. Content: 32rpx horizontal padding, 40rpx top.

3. REPORT HEADER (centered):
   - Abstract SVG icon (72rpx, indigo tones, representing connection between two styles).
   - Title: "你们的匹配报告" (40rpx, weight 700, #0F172A). Margin-top 16rpx.
   - Style tag row (margin-top 20rpx, flex row centered, gap 16rpx):
     - "你：温暖引路型" tag: padding 8rpx 24rpx, bg #EDF1FF, text #4A6CF7, border-radius 8rpx, 26rpx 600.
     - "×" separator: 28rpx, #CCC, weight 300.
     - "伴侣：规则掌舵型" tag: padding 8rpx 24rpx, bg #FFF7ED, text #F59E0B, border-radius 8rpx, 26rpx 600.
   - Margin-bottom 40rpx.

4. THREE ANALYSIS SECTIONS (stacked, gap 16rpx):
   Each section is a Type D card: bg #FFFFFF, border-radius 16rpx, shadow 0 2px 12px rgba(0,0,0,0.04), padding 28rpx, with a 6rpx left accent border.

   a) COMPLEMENTARY ZONE:
      - Left accent: 6rpx solid #10B981 (green).
      - Section header: [small green dot 8rpx] + "✅ 互补区" (30rpx, 600, #0F172A). Gap 8rpx. Margin-bottom 14rpx.
      - Body text: 28rpx, 400, #555, line-height 1.8. Content about how their styles complement each other.
      - Example: "你们在'情绪回应'和'规则设定'两个维度形成了天然的分工互补..."

   b) ATTENTION ZONE:
      - Left accent: 6rpx solid #F59E0B (amber).
      - Section header: [small amber dot 8rpx] + "⚠️ 注意区" (30rpx, 600, #0F172A).
      - Body text: same specs.
      - Example: "在'作业监督'和'屏幕时间管理'上，你们的标准可能存在较大差异..."

   c) AI ADVICE:
      - Left accent: 6rpx solid #4A6CF7 (indigo).
      - Section header: [small indigo dot 8rpx] + "💡 AI 建议" (30rpx, 600, #0F172A).
      - Body text: same specs, numbered suggestions.
      - Example: "1. 建立'家庭规则共识会'：每周选一个固定时间..."

5. ACTION BUTTONS (flex row, gap 16rpx, margin-top 32rpx):
   - "💾 保存报告": flex 1, 88rpx height, bg #FFFFFF, border 2rpx #E2E8F0, text #666 28rpx, border-radius 16rpx.
   - "📤 分享给对方": flex 1, 88rpx height, bg #4A6CF7, text #FFF 28rpx 600, border-radius 16rpx.
   - Use custom SVG icons, not emoji.

6. DISCLAIMER (bottom):
   - "以上内容基于你们的评估结果生成，仅供参考和交流。" (22rpx, #BBB, centered, margin-top 32rpx).

LOADING STATE:
- Centered three-dot pulse + "正在生成匹配报告..." (28rpx, #999).

EMPTY STATE:
- Centered icon + "暂无匹配报告" + "你和伴侣都完成评估后才能查看匹配报告" + "返回首页" button.

INTERACTIONS:
- Sections enter with stagger: each slideUp + fadeIn 0.4s, 0.1s intervals.
- Save button shows toast confirmation.
- Share button triggers native share sheet.

ICONS: Custom SVG for report header icon, section icons, action button icons. NO emoji in UI.

DO NOT USE: compatibility percentage scores, "match score" numbers, progress bars for compatibility, red warning symbols for attention zone (use amber), language that judges either partner's style as "better" or "worse."
```

---

## 第四部分：设计稿输出清单

### 4.1 核心页面 (必出)

| 序号 | 页面 | 关键状态数 |
|------|------|-----------|
| 1 | 首页 -- 未测评引导态 | 1 |
| 2 | 首页 -- 场景卡片 + 选项 | 1 |
| 3 | 首页 -- AI 反馈展开态 (4 层全展开) | 1 |
| 4 | 工具箱 -- 我的策略 (有数据 + 展开一项) | 1 |
| 5 | 工具箱 -- 风格日记 (有数据) | 1 |
| 6 | 工具箱 -- 空态 | 1 |
| 7 | 我的 -- 已测评 + 已匹配 | 1 |
| 8 | 我的 -- 未测评 + 未邀请 | 1 |
| 9 | 评估页 -- 中间题 (含进度条) | 1 |
| 10 | 评估结果页 -- 温暖引路型 (完整) | 1 |
| 11 | 邀请落地页 -- 有效邀请 (未测评) | 1 |
| 12 | 邀请落地页 -- 无效邀请 | 1 |
| 13 | 匹配报告页 -- 有报告 | 1 |

### 4.2 全局组件 (必出)

| 序号 | 组件 | 变体 |
|------|------|------|
| 14 | 设计系统总览 (色彩/字体/阴影/圆角/间距) | 1 |
| 15 | 按钮系统 (主按钮/轮廓按钮/文字链接 x normal+active+disabled) | 9 |
| 16 | 4 种卡片类型 (Info/Insight/CTA/Report) | 4 |
| 17 | 选项按钮 (默认+选中) | 2 |
| 18 | 进度条 (0%/33%/66%/100%) | 4 |
| 19 | 分类 Chips (默认+激活) | 2 |
| 20 | 5 种风格专属色彩主题 | 5 |

---

## 第五部分：快速使用指南

### 5.1 在 Figma AI 中使用

1. 先输入第二部分"全局设计升级指令"建立设计基础
2. 逐页复制`全英文 Design Prompt`到 Figma AI
3. 期望每个页面生成 3-5 个变体 (variant)
4. 用 Figma 的 Component Properties 建立组件变体

### 5.2 在 Midjourney 中使用 (生成灵感参考)

```
A mobile UI mockup for a parenting style discovery app, Indigo Blue #4A6CF7 as primary color, warm professional design with glassmorphism header, soft radial gradient background atmosphere, 4-section accordion insight card with color-coded left accent bars, scenario choice card with 3 rounded option buttons, 375pt width WeChat Mini Program screen --ar 375:812 --style raw --v 6.1
```

### 5.3 提示词质量自检清单

向 AI 设计工具提交 prompt 前，对照以下清单：

- [ ] 是否包含了具体的 Hex 色值？
- [ ] 是否指定了精确的尺寸和间距 (pt/rpx)?
- [ ] 是否定义了圆角、阴影的具体数值？
- [ ] 是否指定了字重 (400/500/600/700/800)?
- [ ] 是否描述了组件之间的空间关系 (margin/gap/padding)?
- [ ] 是否覆盖了该页面的所有状态 (loading/empty/error)?
- [ ] 是否给出了"不要做什么"的反面指令 (DO NOT USE)?
- [ ] 是否对关键交互给出了过渡时长和缓动函数？
- [ ] 英文 prompt 是否可独立使用（不依赖上下文）?

---

> **文档更新日志**:
> - v2.0 (2026-07-22): 完全重写。基于代码库实际实现分析，针对 10 个 UI 核心问题逐一定制提示词策略。覆盖全部 7 个页面 + 全局设计系统升级。每页附可直接复制使用的英文 AI Design Prompt。
