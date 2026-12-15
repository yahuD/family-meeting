# 家晤 (Family Meeting) — Figma AI 设计提示词

> **版本**: v1.0
> **目标平台**: 微信小程序（375pt 设计宽度，750rpx 逻辑宽度。换算：1pt = 2rpx）
> **设计工具**: Figma AI / Figma Make Design
> **提示词用途**: 此文档作为 Figma AI 设计工具的输入，指导 AI 生成完整的高保真 UI 设计稿
> **最后更新**: 2026-07-13

---

## 一、整体设计方向

### 1.1 产品定位

**"单人 AI 亲子沟通教练"** — 用户打开即用，以自然语言对话方式向 AI（拥有 20 年经验的儿童教育心理学家身份）倾诉育儿困扰，获得即时、结构化、可执行的亲子沟通建议。

### 1.2 目标用户

- 0-18 岁孩子的父母，尤其学龄期儿童家长
- 面临日常亲子沟通困扰，需要即时支持的家长
- 对育儿方法论有学习意愿，但缺乏系统学习时间的家长
- 以妈妈为主要用户群体（约 70%），兼顾爸爸用户

### 1.3 设计风格关键词

**专业信赖风 (Professional Trust Style)** — 在"温暖亲切"和"专业可信"之间取得平衡。避免过于童趣化（不像儿童教育 App），也避免过于冷峻（不像医疗 SaaS）。

- **核心情感**: 信赖、温和、专业、有力量
- **视觉调性**: 干净、克制、通透、有呼吸感
- **差异化**: 不同于通用聊天 App，通过卡片化设计、结构化洞察展示体现"教育专业感"
- **Emoji 策略**: Emoji 作为视觉语言的重要组成部分，用于图标、情绪表达、装饰点缀，但不过度

### 1.4 设计理念

1. **渐进式信息披露**: 冷启动隐藏复杂功能，通过引导逐步展示能力
2. **卡片即信息架构**: 每种信息类型有独立的卡片样式，用户可快速扫描和定位
3. **触觉优先**: 所有可交互元素至少 44pt (88rpx) 点击热区，符合 iOS HIG 和微信小程序规范
4. **状态全覆盖**: 每种组件都有 empty / loading / content / error / disabled 五种状态设计
5. **呼吸感布局**: 大量留白 (16-32pt)，内容密度低，适合在碎片时间阅读

---

## 二、设计系统 Design Tokens

### 2.1 色彩体系

#### 主色系 — Teal 青绿 (专业感)

| 用途 | 色值 | 名称 | 说明 |
|------|------|------|------|
| 主色 | `#0D9488` | `primary` | 按钮、链接、激活态 |
| 浅主色 | `#2DD4BF` | `primary-light` | 渐变、边框高亮 |
| 更浅主色 | `#5EEAD4` | `primary-lighter` | 装饰元素 |
| 深主色 | `#0F766E` | `primary-dark` | 文字强调、按压态 |
| 更深主色 | `#115E59` | `primary-darker` | 极少使用 |
| 50 tint | `#F0FDFA` | `primary-50` | 卡片背景、选中态底色 |
| 100 tint | `#CCFBF1` | `primary-100` | Header 渐变背景 |
| 200 tint | `#99F6E4` | `primary-200` | 边框、分割线 |

#### 辅色系 — Indigo 蓝紫 (智慧感)

| 用途 | 色值 | 名称 |
|------|------|------|
| 辅色 | `#6366F1` | `secondary` |
| 浅辅色 | `#818CF8` | `secondary-light` |
| 深辅色 | `#4F46E5` | `secondary-dark` |

#### 强调色 — Amber 琥珀 (温暖点缀)

| 用途 | 色值 | 名称 |
|------|------|------|
| 强调色 | `#F59E0B` | `accent` |
| 浅强调 | `#FBBF24` | `accent-light` |
| 深强调 | `#D97706` | `accent-dark` |

#### 背景色 — 冷灰白

| 用途 | 色值 | 名称 | 说明 |
|------|------|------|------|
| 页面背景 | `#F8FAFC` | `bg` | 全局底色 |
| 暖调背景 | `#F1F5F9` | `bg-warm` | 卡片悬浮态、区块底色 |
| 卡片白 | `#FFFFFF` | `bg-card` | 所有卡片、列表项 |
| 卡片悬浮 | `#FAFBFC` | `bg-card-hover` | 极少使用 |
| 遮罩 | `rgba(0,0,0,0.50)` | `bg-overlay` | 弹窗遮罩 |

#### 文字色 — Slate 灰蓝系

| 用途 | 色值 | 名称 | 说明 |
|------|------|------|------|
| 主要文字 | `#0F172A` | `text-primary` | 标题、正文 |
| 次要文字 | `#475569` | `text-secondary` | 辅助信息 |
| 三级文字 | `#94A3B8` | `text-tertiary` | 时间戳、提示 |
| 占位符 | `#CBD5E1` | `text-placeholder` | 输入框占位 |
| 反白文字 | `#FFFFFF` | `text-inverse` | 深色背景用 |

#### 语义色

| 用途 | 色值 | 名称 |
|------|------|------|
| 成功 | `#10B981` | `success` |
| 成功浅底 | `#ECFDF5` | `success-light` |
| 警告 | `#F59E0B` | `warning` |
| 警告浅底 | `#FFFBEB` | `warning-light` |
| 危险/错误 | `#EF4444` | `danger` |
| 危险浅底 | `#FEF2F2` | `danger-light` |
| 信息 | `#3B82F6` | `info` |
| 信息浅底 | `#EFF6FF` | `info-light` |

#### 洞察卡片专用色 (Insight Block)

| 模块 | 色值 | 用途 |
|------|------|------|
| 情绪分析 | `#F97316` (橙) | 标签色、左侧竖线条 |
| 沟通脚本 | `#0D9488` (青绿) | 标签色、步骤编号背景 |
| 常见误区 | `#EAB308` (黄) | 标签色、圆点标记 |
| 方法论基础 | `#6366F1` (蓝紫) | 标签色 |
| 核心原则 | `#3B82F6` (蓝) | 标签色 |

#### 渐变色

| 名称 | 渐变 | 用途 |
|------|------|------|
| `gradient-primary` | `135deg, #0D9488 → #2DD4BF` | 主按钮、CTA |
| `gradient-warm` | `135deg, #0D9488 → #14B8A6` | 用户消息气泡 |
| `gradient-cool` | `135deg, #6366F1 → #818CF8` | 辅色渐变 |
| `gradient-sunset` | `160deg, #3B82F6 → #6366F1 → #818CF8` (垂直) | 个人信息卡片背景 |
| `gradient-card` | `145deg, #FFFFFF → #F8FAFC` | 白色卡片渐变 |
| `gradient-nature` | `135deg, #10B981 → #34D399` | 成功态 |

#### 边框色

| 用途 | 色值 | 名称 |
|------|------|------|
| 默认边框 | `#E2E8F0` | `border` / `border-card` |
| 浅边框 | `#F1F5F9` | `border-light` |

### 2.2 圆角系统

| 名称 | Figma pt | rpx | 用途 |
|------|----------|-----|------|
| `radius-xs` | 4pt | 8rpx | 小标签、极小元素 |
| `radius-sm` | 7pt | 14rpx | 缩略图、小按钮 |
| `radius-md` | 10pt | 20rpx | 输入框、列表项、消息气泡基础圆角 |
| `radius-lg` | 13pt | 26rpx | 卡片、面板、弹窗 |
| `radius-xl` | 16pt | 32rpx | 大卡片、底部弹出面板 |
| `radius-2xl` | 20pt | 40rpx | 超大卡片 |
| `radius-full` | 9999px | 9999rpx | 全圆角 Pill 按钮、Chip、头像 |

### 2.3 阴影系统

所有阴影使用冷灰蓝调 (`rgba(15, 23, 42, ...)`) 而非纯黑，透明度极低。

| 名称 | Figma 值 | 用途 |
|------|----------|------|
| `shadow-xs` | `0 1 2 rgba(15,23,42,0.04)` | 极小元素 |
| `shadow-sm` | `0 1 4 rgba(15,23,42,0.06)` | 列表项、时间线卡片 |
| `shadow-md` | `0 4 16 rgba(15,23,42,0.06)` | AI 消息气泡、周报卡片 |
| `shadow-lg` | `0 8 32 rgba(15,23,42,0.08)` | 大弹窗 |
| `shadow-xl` | `0 16 48 rgba(15,23,42,0.10)` | 极少使用 |
| `shadow-glow` | `0 4 20 rgba(13,148,136,0.25)` | 主色发光（主按钮） |
| `shadow-card` | `0 1 8 rgba(15,23,42,0.06)` | 通用卡片 |

### 2.4 间距系统 (Spacing)

| 名称 | Figma pt | rpx | 用途 |
|------|----------|-----|------|
| `space-xs` | 4pt | 8rpx | 极小间距 |
| `space-sm` | 8pt | 16rpx | 小间距、表单内 |
| `space-md` | 12pt | 24rpx | 页面左右边距 |
| `space-lg` | 16pt | 32rpx | 模块间距 |
| `space-xl` | 22pt | 44rpx | 大模块间距 |
| `space-2xl` | 30pt | 60rpx | 页面顶部间距 |
| `space-3xl` | 40pt | 80rpx | 页面底部留白 |

> **重要**: 小程序页面左右统一使用 16pt (32rpx) 边距。卡片内部 padding 使用 14pt-18pt (28-36rpx)。

### 2.5 字体层级 (Typography)

默认字体栈: `-apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif`

| 名称 | Figma pt | rpx | 行高 | 字重 | 用途 |
|------|----------|-----|------|------|------|
| `font-display` | 32pt | 64rpx | 1.2 | 700 | 大图标数字、极少使用 |
| `font-3xl` | 27pt | 54rpx | 1.3 | 700 | 极少使用 |
| `font-2xl` | 22pt | 44rpx | 1.3 | 700 | 重要标题 |
| `font-xl` | 19pt | 38rpx | 1.4 | 700 | Header 标题、卡片大标题 |
| `font-lg` | 17pt | 34rpx | 1.5 | 700 | 板块标题、弹窗标题 |
| `font-md` | 15pt | 30rpx | 1.5 | 500/600 | 菜单项、列表标题 |
| `font-base` | 14pt | 28rpx | 1.65 | 400 | 正文、消息内容、输入框 |
| `font-sm` | 12pt | 24rpx | 1.6 | 400 | 辅助说明、标签、时间戳 |
| `font-xs` | 11pt | 22rpx | 1.5 | 400/500 | 极小文字、Badge |

### 2.6 装饰元素

页面背景使用三层径向渐变叠加，形成柔和的视觉氛围：

- **Layer 1**: `radial-gradient(circle at 15% 10%, rgba(13,148,136,0.05) 0%, transparent 50%)`
- **Layer 2**: `radial-gradient(circle at 85% 85%, rgba(99,102,241,0.04) 0%, transparent 50%)`
- **Layer 3**: `radial-gradient(circle at 50% 50%, rgba(245,158,11,0.03) 0%, transparent 60%)`

---

## 三、全局组件

### 3.1 页面框架

```
+------------------------------------------+
|  Status Bar (系统)        高度: ~20pt     |
+------------------------------------------+
|  Header Bar               高度: 44pt      |
|  (毛玻璃渐变背景)                         |
+------------------------------------------+
|                                          |
|  Content Area (scroll-view)              |
|  flex: 1, overflow-y: auto              |
|                                          |
+------------------------------------------+
|  TabBar (系统)            高度: ~50pt     |
|  + safe-area-inset-bottom                |
+------------------------------------------+
```

### 3.2 Header 导航栏

**规格**:
- 高度: 44pt (88rpx)
- 背景: `linear-gradient(135deg, #F0FDFA, #CCFBF1)` — 主色 50→100 色阶
- 毛玻璃效果: `backdrop-filter: blur(12px)`
- 底部边框: `1px solid #99F6E4` (primary-200)
- 布局: flex row, 垂直居中, 水平居中

**标题样式**:
- 字体: 19pt (38rpx), weight 700
- 颜色: `#0F766E` (primary-dark)
- 字间距: 0.25pt

**后退按钮** (子页面):
- 位置: 左侧 14pt (28rpx)
- 样式: `← 返回`, 14pt, primary-dark, weight 500
- 右侧对称占位 (保证标题居中)

### 3.3 TabBar 标签栏

三个 Tab，使用系统 TabBar，图标 + 文字形式：

| Tab | 名称 | 未选中图标 | 选中图标 | 选中色 |
|-----|------|-----------|---------|--------|
| Tab 1 | AI对话 | 聊天气泡 outline | 聊天气泡 filled | `#0D9488` |
| Tab 2 | 一刻 | 时钟 outline | 时钟 filled | `#0D9488` |
| Tab 3 | 我的 | 用户 outline | 用户 filled | `#0D9488` |

**规格**:
- 高度: 系统默认 (~50pt + safe-area-inset-bottom)
- 背景: `#FFFFFF` 带轻微顶部阴影
- 选中态: 文字和图标的颜色变为主色
- 未选中态: `#94A3B8` (text-tertiary)

### 3.4 底部安全区 (Safe Area)

- 全部固定底部元素必须加上 `padding-bottom: env(safe-area-inset-bottom)`
- 输入栏、底部弹出面板、TabBar 均需适配
- 设计时使用 34pt 作为 safe-area-inset-bottom 的参考值（iPhone X 及以上）

### 3.5 空状态 (Empty State)

通用空状态组件，各页面复用：

```
+------------------------------------------+
|                                          |
|           [图标容器 70pt x 70pt]          |
|           border-radius: 18pt            |
|           bg: primary-50 → primary-100   |
|           shadow: shadow-md              |
|           icon: 32pt emoji               |
|                                          |
|           标题: 17pt, weight 700          |
|           color: text-primary            |
|                                          |
|           描述: 12pt, weight 400          |
|           color: text-tertiary           |
|           line-height: 1.6               |
|           text-align: center             |
|                                          |
+------------------------------------------+
```

图标容器支持呼吸动画 (`breathe`: scale 1→1.03，3s ease-in-out 循环)。

### 3.6 加载态 (Loading)

两种加载样式：

1. **三点脉冲** (用于生成中/思考中):
   - 3 个圆点: 直径 5pt, 间距 4pt, 颜色主色
   - 动画: opacity 0.3→1→0.3, 依次延迟 0.2s, 周期 1.4s

2. **骨架屏 (Skeleton)**:
   - 背景: `#E8ECF1`
   - 动画: shimmer, opacity 0.5→1→0.5, 周期 1.5s
   - 圆角: 7pt (radius-sm)
   - 用于: 洞察卡片加载中、列表加载中

### 3.7 Toast 提示

规格: 居中显示，背景 `rgba(0,0,0,0.75)`, 白色文字 14pt, padding 8pt 16pt, 圆角 10pt, 自动消失 1.5s。

### 3.8 弹窗 (Modal)

```
+------------------------------------------+
|                                          |
|              [半透明遮罩]                  |
|         bg: rgba(0,0,0,0.50)             |
|                                          |
|     +------------------------------+     |
|     |  标题: 17pt, weight 700      |     |
|     |  color: text-primary         |     |
|     |  text-align: center          |     |
|     |                              |     |
|     |  [内容区域]                   |     |
|     |                              |     |
|     |  [取消]        [确认]        |     |
|     +------------------------------+     |
|         border-radius: 16pt              |
|         bg: #FFFFFF                      |
|         padding: 20pt 18pt               |
|         max-width: 310pt                 |
+------------------------------------------+
```

动画: 遮罩 fadeIn 0.35s, 弹窗 scale(0.92)→scale(1) + fadeIn。

### 3.9 底部弹出面板 (Bottom Sheet)

用于孩子选择器、操作菜单。

```
+------------------------------------------+
|  [半透明遮罩 bg-overlay, z-index: 200]    |
|                                          |
|  +------------------------------------+  |
|  |     标题: 15pt, weight 700         |  |
|  +------------------------------------+  |
|  |  列表项: padding 14pt 8pt          |  |
|  |  font: 14pt, border-bottom 分割     |  |
|  |  选中态: ✓ 标记, 主色              |  |
|  +------------------------------------+  |
|  |  [取消按钮]: 全圆角, bg 浅灰       |  |
|  |  padding: 12pt, text-align: center |  |
|  +------------------------------------+  |
|  |  safe-area-inset-bottom (34pt)     |  |
|  +------------------------------------+  |
+------------------------------------------+
```

面板规格:
- 背景: `#FFFFFF`, 顶部圆角 16pt (32rpx)
- 列表最大高度: 240pt (480rpx)
- 动画: slideUp, 从底部平移进入, 0.25s ease-out

### 3.10 按钮系统

| 类型 | 样式 | 用途 |
|------|------|------|
| **主按钮 (Pill)** | 全圆角, gradient-primary 背景, 白色文字 17pt weight 700, shadow-glow | CTA、提交、保存 |
| **主按钮禁用** | 全圆角, #DDD9D2 背景, 白色文字 | 输入为空时的发送/记录按钮 |
| **轮廓按钮** | 全圆角, 2px primary-light 边框, primary 文字 | 次要操作 |
| **文字按钮** | 无背景无边框, primary 文字 | 链接、导航 |
| **危险按钮** | 全圆角, #FFFFFF 背景, danger 色文字, danger 色边框 | 删除 |
| **停止按钮** | 全圆角, 红色渐变 `#E53E3E→#C53030`, 白色文字, 红色 shadow, 脉动动画 | 流式生成中停止 |
| **发送按钮** | 全圆角, gradient-warm 背景, 白色文字, shadow-glow | 发送消息 |
| **重试按钮** | 全圆角, #FFF5F5 背景, #E53E3E 文字, #FC8181 边框 | 消息发送失败重试 |

按压态 (active): `transform: scale(0.96)`, `opacity: 0.85-0.90`, transition 0.15s。

---

## 四、页面 1: AI 对话页 (Chat)

**页面路径**: `/pages/chat/chat`
**设计宽度**: 375pt
**页面状态**: 冷启动态 (Cold Start) / 对话态 (In Chat) / 网络离线

### 4.1 冷启动态 (Cold Start)

用户未开始任何对话时展示。从上到下布局：

```
+-- Status Bar (系统) --+
+-- Header (44pt) ------+
|  [家晤] 居中标题       |
|  字体: 19pt, 700,     |
|  primary-dark          |
+-----------------------+
|                       |
|  [欢迎区]             |
|  - 图标容器: 64pt    |
|    圆角 16pt          |
|    bg: primary-50→100 |
|    emoji: 32pt        |
|    shadow-glow        |
|    breathe 动画       |
|  - 标题: "你好，我是  |
|    你的亲子沟通顾问"  |
|    19pt, 700,         |
|    text-primary       |
|  - 副标题: "有什么我  |
|    可以帮你的吗？     |
|    轻触下方卡片或     |
|    直接输入"          |
|    12pt, text-tertiary|
|                       |
|  [孩子选择器(Pill)]   |
|  居中对齐             |
|  bg: primary-50→      |
|      fun-50 渐变      |
|  border: 1px          |
|     primary-200       |
|  padding: 8pt 16pt    |
|  全圆角               |
|  文字: "🎯 参考 小名  |
|         （5岁）▾"     |
|  13pt, 600,           |
|  primary-dark         |
|  shadow: shadow-sm    |
|                       |
|  [翻书卡片区]         |
|  ┌──┬──────────┬──┐  |
|  │←│  卡片    │→│  |
|  └──┴──────────┴──┘  |
|                       |
|  [页面指示点]         |
|  ● ○ ○ ○ ○ ○ ○ ○     |
|                       |
|  [计数器] 1/8         |
|                       |
|  [自由对话入口]       |
|  pill 按钮            |
|  "💬 直接说说我的      |
|   困扰 →"             |
|                       |
|  [双卡片区]           |
|  ┌──────┐ ┌──────┐   |
|  │卡片1 │ │卡片2 │   |
|  └──────┘ └──────┘   |
|                       |
+-----------------------+
```

#### 4.1.1 欢迎区 (Welcome Section)

- **图标容器**: 64pt x 64pt, 圆角 16pt, `linear-gradient(135deg, #F0FDFA, #CCFBF1)`, shadow-glow
- **Breathe 动画**: scale 1→1.03, 3s ease-in-out 循环
- **标题**: 19pt, weight 700, `#0F172A`, 行高 1.4, 居中
- **副标题**: 12pt, weight 400, `#94A3B8`, 行高 1.6, 居中
- **间距**: 图标→标题 12pt, 标题→副标题 5pt, 欢迎区→孩子选择器 16pt

#### 4.1.2 孩子选择器 (Cold Start Child Picker)

- 容器: Pill 形状 (全圆角), padding 8pt 16pt
- 背景: `linear-gradient(135deg, #F0FDFA, #FFFBEB)`
- 边框: 1px `#FEF3C7`
- 阴影: `0 1 4 rgba(15,23,42,0.06)` (shadow-sm)
- 内容: "🎯 参考 | [孩子名]（[年龄]岁）| ▾"
- 字体: 13pt, weight 600, `#0F766E`
- 按压态: scale 0.97, 背景加深

#### 4.1.3 翻书卡片区 (Book Flip Section)

**布局**: 水平三栏: [左箭头 32pt] [卡片区 flex:1] [右箭头 32pt]

**左右箭头**:
- 圆形: 32pt x 32pt, 白色背景, shadow-sm, 1px border-card
- 箭头文字: "‹" / "›", 22pt, weight 300, `#0F172A`
- 禁用态: opacity 0.25, pointer-events none
- 按压态: 背景变 primary-50, 边框变 primary-200, scale 0.92

**卡片区 (Book Stage)**:
- 透视: `perspective: 500px`
- 高度: 170pt (340rpx), 最大宽度: 280pt (560rpx)
- 3D 翻页动画: transform `rotateY(-82deg) scale(0.96)` (正向) / `rotateY(82deg) scale(0.96)` (反向), 动画时长 0.24s cubic-bezier(0.22, 0.61, 0.36, 1)

**卡片本身 (Book Page)**:
- 背景: `linear-gradient(155deg, #FFFCF8 0%, #FFFFFF 20%, #FFFBF7 100%)` — 暖白纸质感
- 圆角: `radius-lg` (13pt/26rpx)
- 内边距: 18pt 16pt 14pt (上下左右)
- 阴影: `0 6 20 rgba(13,148,136,0.10)`, `0 2 6 rgba(15,23,42,0.06)`, `inset 0 1 0 rgba(255,255,255,0.8)`
- 边框: 1px border-card
- 页面卷角装饰 (Page Curl): 右上角 24ptx24pt, `linear-gradient(135deg, transparent 50%, rgba(28,25,23,0.04) 50%, rgba(28,25,23,0.06) 100%)`
- 页面边缘装饰 (Book Edge): 右侧 4pt 宽渐变条, 模拟多页堆叠效果

**卡片内容**:
- Emoji: 40pt, 居中, drop-shadow 模糊 2px
- 标题 (场景名): 19pt, weight 700, `#0F172A`
- 描述: 12pt, `#94A3B8`, 行高 1.5
- 底部提示: 分割线 + "轻触开始对话 →", 11pt, weight 600, accent 色
- 按压态: 箭头右移 2pt

**场景卡片数据 (8 张)**:
1. 😤 孩子不听话 / 说了一百遍，像没听见一样
2. 😭 情绪爆发 / 我也想冷静，可每次都忍不住吼
3. 📱 手机/游戏沉迷 / 抢走手机会恨我，不抢又怕害了他
4. 📚 学习动力不足 / 陪写作业陪到心累，他比我还痛苦
5. 🥊 兄弟姐妹冲突 / 每天都当裁判，哪个都舍不得委屈
6. 😴 睡眠问题 / 哄了两小时还没睡，我先崩溃了
7. 🫣 社交困难 / 看别的小朋友一起玩，替 ta 心疼
8. 🤥 撒谎问题 / 不是气他撒谎，是担心他为什么不敢说

**页面指示点 (Dots)**:
- 每点: 6pt 直径, 圆形, `#E2E8F0` 背景
- 激活态: 主色 `#0D9488`, 带有光环 `0 0 0 3pt rgba(13,148,136,0.25)`, scale 1.15
- 已读态: `#99F6E4` (primary-200)
- 间距: 7pt

**页面计数器**: "1 / 8", 11pt, text-tertiary, weight 500

#### 4.1.4 自由对话入口 (Free Chat Entry)

- Pill 按钮, 内联居中, padding 12pt 22pt
- 背景: `linear-gradient(135deg, #FFFFFF, #FFFBF7)`
- 边框: 1px `#F59E0B` (accent)
- 阴影: `0 1 8 rgba(13,148,136,0.06)`
- 文字: "💬 直接说说我的困扰 →", 15pt, weight 600, primary 色
- 按压态: scale 0.97, 背景变 primary-50

#### 4.1.5 双卡片区 (Dual Cards)

两列等宽卡片, 间距 10pt。

**卡片 1 (左) — 价值主张**:
- Emoji: 🌱 20pt
- 标题: "你留下的，都会被看见", 13pt, weight 700
- 描述: "每次对话与记录，都在帮你把模糊的焦虑，变成清晰的答案。", 11pt, text-tertiary, 行高 1.6
- 不可点击

**卡片 2 (右) — 周报引导**:
- Emoji: 📊 20pt
- 标题: "成长周报，随时归档", 13pt, weight 700
- 描述: "一周记录 2 次以上，就能一键生成专属周报，把散落的日常串成清晰的成长脉络。", 11pt, text-tertiary, 行高 1.6
- 可点击, 跳转周报列表
- 注（2026-12-15）：周报改为用户手动生成，文案已不再宣称"每周日自动归档"

**卡片规格**:
- 背景: `#FFFFFF`, 圆角 13pt (radius-lg), 1px border-light, shadow-sm
- 内边距: 14pt 12pt
- 按压态: scale 0.97, 背景变 `#FFFBF7`

### 4.2 对话态 (In Chat)

```
+-- Status Bar (系统) --+
+-- Header (44pt) ------+
| [← 返回]  [🎯 孩子名▾]|
| (左对齐)   (右 pill)   |
+-----------------------+
|                       |
|  [消息列表]           |
|  AI 消息左对齐        |
|  用户消息右对齐       |
|                       |
|  [反馈按钮区]         |
|  有帮助 | 不太对      |
|                       |
|  [重试/重新生成]      |
|  pill 按钮            |
|                       |
+-----------------------+
|  [输入栏 (固定底部)]   |
|  [{输入框}] [发送]    |
|  毛玻璃背景            |
|  键盘跟随              |
+-----------------------+
```

#### 4.2.1 对话态 Header

- 取消居中标题, 改为 flex between 布局
- **左侧**: "← 返回" 文字按钮, 13pt, primary 色
- **右侧**: Pill 芯片, primary 背景, 白色文字, "🎯 [孩子名] ▾", 11pt, 600, 全圆角, padding 4pt 10pt, max-width 80pt 截断
- 按压态 pill: 背景 primary-dark

#### 4.2.2 用户消息气泡

- **对齐**: 右对齐, max-width 85%
- **背景**: `gradient-warm` (`linear-gradient(135deg, #0D9488, #14B8A6)`)
- **文字**: 14pt, `#FFFFFF`, 行高 1.65
- **圆角**: 12pt, 但右下角为 4pt (形成气泡尾巴效果)
- **阴影**: `0 3 12 rgba(13,148,136,0.25)`
- **内边距**: 11pt 13pt
- **入场动画**: msgIn (opacity 0→1 + translateY 8pt→0), 0.4s ease-out
- **间距**: 消息之间 16pt

#### 4.2.3 AI 消息（纯文本，无结构化卡片）

- **对齐**: 左对齐, max-width 85%
- **背景**: `bg-card` (`#FFFFFF`)
- **文字**: 14pt, `#0F172A`, 行高 1.65
- **圆角**: 12pt, 但左下角为 4pt
- **阴影**: shadow-md, 1px border-light
- **内边距**: 11pt 13pt

#### 4.2.4 AI 消息中的 Markdown 渲染

- **H1**: 19pt, 700, margin 8pt 0 4pt
- **H2**: 17pt, 700, margin 8pt 0 4pt
- **H3**: 15pt, 700
- **段落**: block, margin-bottom 6pt, 行高 1.7
- **粗体**: weight 700
- **斜体**: italic
- **无序列表**: 缩进 8pt, bullet "·" margin-right 5pt
- **有序列表**: 缩进 8pt
- **分割线**: 1px border-light, margin 8pt 0

#### 4.2.5 结构化洞察卡片 (Insight Block)

当 AI 返回结构化分析时，代替纯文本气泡，使用统一卡片展示。以下三个状态：

##### 状态 1: 加载骨架态 (Skeleton)

卡片内显示各 section 的骨架占位。每个 section:
- Section Header: icon 骨架 (14pt 方块) + title 骨架 (60pt 宽条) + badge 骨架 (30pt 宽条) + arrow 骨架 (9pt 方块)
- Section Body: 根据 section 类型显示不同的骨架内容
- 骨架动画: shimmer, opacity 0.5→1, 1.5s 循环

##### 状态 2: 传统加载态 (无骨架信息时)

- 卡片内单 section: "📄 AI 正在生成回复..."
- 三点脉冲动画 + 文字 "根据您的提问，正在检索最佳实践..."

##### 状态 3: 完成态 (手风琴折叠)

统一白色卡片:
- 背景: `#FFFFFF`, 圆角 10pt, `shadow-md`
- Section 之间 1px 内部分割线 `rgba(0,0,0,0.05)`
- 展开态 section 背景: `#FAFBFF`

**每种 Section 规格**:

**Section Header** (通用):
- padding: 12pt 14pt
- 左侧: 4pt宽竖线(对应模块色) + emoji图标(14pt) + 标题(14pt, 600) + badge(11pt, 浅灰底)
- 右侧: "▼" 箭头(9pt, text-tertiary), 展开时旋转 180deg
- 点击热区: 整行
- 展开动画: 0.25s

**情绪分析 (Emotions)**:
- 左侧竖线色: `#F97316`
- 图标: 😊
- 内容: 情绪标签列表, flex-wrap
- 标签: padding 5pt 12pt, 圆角 12pt, 13pt, 600, 对应情绪色背景+文字

**沟通脚本 (Scripts)**:
- 左侧竖线色: `#0D9488`
- 图标: 📋
- 内容: 步骤卡片列表
- 每步卡片: primary-50 背景, 1px primary-100 边框, 圆角 8pt, padding 10pt 12pt, margin-bottom 7pt
- 步骤编号: 20pt 圆形, gradient-warm 背景, 白色文字 12pt, 700
- 步骤目标: 13pt, 600, text-primary
- 脚本内容: 14pt, italic, primary 色, 行高 1.6, 引号包裹
- 操作按钮行: 右对齐, "复制" + "收藏" 按钮
  - 小按钮: padding 4pt 9pt, 圆角 8pt, 白色背景, 1px 边框
  - 收藏激活态: fun-50 背景, fun 色边框

**常见误区 (Pitfalls)**:
- 左侧竖线色: `#EAB308`
- 图标: ⚠️
- 内容: 误区列表
- 每条: flex row, 4pt 黄色圆点 + 13pt 文字, padding 7pt 0, 底部 1px 分割线

**方法论 (Methodology)**:
- 左侧竖线色: `#6366F1`
- 图标: 📖
- 内容: 13pt 文字, text-secondary, 行高 1.7

**核心原则 (Principle)**:
- 左侧竖线色: `#3B82F6`
- 图标: 💡
- 内容: 14pt 文字, `#3B82F6`, 行高 1.7, weight 500

**查看完整回复 (Full Text)**:
- 左侧竖线色: primary-200
- 图标: 📄
- 标题: 14pt, 700, primary-dark, 带脉动圆点指示器
- 背景: `linear-gradient(180deg, #FFFBF5, #FAFBFF)`
- 边框: 1px primary-100
- 内容: 13pt, text-secondary, 行高 1.75

**流式生成中指示条**:
- 卡片底部: flex row 居中, padding 10pt 14pt
- 背景: `linear-gradient(90deg, rgba(13,148,136,0.04), rgba(13,148,136,0.08), rgba(13,148,136,0.04))`
- 三点脉冲 + 文字 "正在生成完整回复...", 12pt, primary 色

#### 4.2.6 反馈按钮

AI 消息下方（非流式、非思考态）:

- 文字按钮行: "有帮助" | "不太对"
- 字体: 11pt, text-tertiary
- 激活态: primary 色, weight 600
- 间距: 12pt

**👎 原因选择面板** (点击"不太对"后展开):
- 背景: bg-card, 圆角 10pt, 1px border-light, shadow-sm
- 标题: "哪里不太对？", 12pt, 600
- 选项: "太笼统" / "不适用我的情况" / "建议不合适"
  - padding 7pt 8pt, 圆角 7pt, bg 背景, 12pt
  - 选中态: primary-50 背景, primary-dark 文字, primary-light 边框
- 操作: "跳过" | "确认"

#### 4.2.7 消息操作按钮

最后一条 AI 消息下方:

- **重新生成**: pill 按钮, bg-card 背景, 1px border-card 边框, text-secondary 文字, 12pt 600
- **重试发送**: pill 按钮, #FFF5F5 背景, #E53E3E 文字, #FC8181 边框

#### 4.2.8 底部输入栏

- **位置**: 固定底部, z-index 100
- **背景**: `rgba(255,255,255,0.92)` + `backdrop-filter: blur(12px)`
- **顶部边框**: 1px transparent (非对话态) / 1px border-card (对话态)
- **布局**: flex row, gap 8pt, padding 8pt 12pt + safe-area-inset-bottom
- **显示条件**: 仅在对话态显示, transform translateY 动画滑入

**输入框**:
- flex: 1, height: 38pt (76rpx)
- 边框: 1px border-card, 全圆角
- 内边距: 0 14pt, 14pt 字体
- 背景: `#F8FAFC`, focus 态变 `#FFFFFF` + primary-light 边框 + 3pt 主色光晕
- placeholder: "输入你的困扰...", text-placeholder

**发送按钮**:
- padding: 8pt 16pt, 全圆角
- 禁用态 (无输入): `#DDD9D2` 背景, 白色文字
- 激活态 (有输入): gradient-warm 背景, shadow-glow
- 字体: 14pt, 700

**停止按钮** (流式生成中替换发送按钮):
- padding: 8pt 16pt, 全圆角
- 红色渐变 `#E53E3E→#C53030`, 白色文字 14pt 700
- 红色 shadow `0 2 8 rgba(229,62,62,0.35)`
- 脉动动画: shadow 强弱交替 1.8s

**键盘适配**: 输入栏 `bottom` 跟随键盘高度实时调整, transition 0.25s。

### 4.3 网络离线状态

页面顶部固定红色 Banner:
- 背景: `linear-gradient(135deg, #FC8181, #E53E3E)`
- 文字: 白色 "当前网络不可用", 12pt, 600
- padding: 8pt 16pt 6pt (+ statusBarHeight)

### 4.4 新手引导 (Onboarding Overlay)

新用户（无孩子信息）首次进入时，全屏模态引导，3 步 swiper。

**遮罩 + 卡片布局**:
- 遮罩: `rgba(0,0,0,0.55)`, 覆盖全屏
- 卡片: 320pt 宽 (640rpx), 白色背景, 圆角 16pt, padding 24pt 18pt 18pt
- 动画: fadeInScale 0.35s

**右上角**: "跳过" 文字按钮, 13pt, text-tertiary

**Swiper**: 高度 280pt (560rpx), 3 页, 指示点不显示（用自定义 dots）

**Step 1 — 价值主张**:
- Emoji: 🧸 48pt
- 标题: "你好，我是你的\nAI 亲子沟通教练", 17pt, 700, 行高 1.5
- 特性列表 (4条):
  - pill 样式: padding 5pt 12pt, primary-50 背景, 全圆角
  - 文字: 14pt, text-secondary
  - "分析孩子的情绪和行为"
  - "给出分步骤的沟通话术"
  - "提醒常见的育儿误区"
  - "越来越了解你的家庭情况"

**Step 2 — 设置孩子信息**:
- Emoji: 👶 48pt
- 标题: "设置孩子年龄\n我会给出更匹配的建议", 17pt, 700
- 表单:
  - 输入框 "孩子昵称": height 38pt, 1px border-card, 圆角 10pt
  - 输入框 "年龄": 同上
  - 性别选择: 两个 pill 按钮 "男孩" "女孩"
    - 普通态: bg 背景, 1px border-card, text-tertiary
    - 选中态: primary-50 背景, primary 边框, primary-dark 文字, 600

**Step 3 — 准备开始**:
- Emoji: ✨ 48pt
- 标题: "准备好了吗？", 17pt, 700
- 描述: "试试告诉我你的困扰，\n或者点击下方卡片选择常见场景", 14pt, text-secondary
- 提示: "不用担心问得不好——\n你越具体，我能帮得越到位", 12pt, text-tertiary

**自定义 Dots**: 3 个点, 间距 6pt, 激活态变为主色胶囊形 (宽 14pt)

**底部按钮**: "下一步" / "开始对话"
- gradient-primary 背景, 全圆角, 白色 15pt 700
- shadow: `0 3 10 rgba(13,148,136,0.35)`
- 居中, padding 10pt 36pt
- 按压态: scale 0.96, opacity 0.9

---

## 五、页面 2: 一刻页 (Moment)

**页面路径**: `/pages/moment/moment`
**设计宽度**: 375pt

```
+-- Status Bar (系统) --+
+-- Header (44pt) ------+
|  "一刻"       "N 条记录"|
|  居中标题     (badge)  |
+-----------------------+
|                       |
|  [周报卡片区]         |
|  (4 种状态之一)       |
|                       |
|  ── 今天 ⬤ ──        |
|  [日期: 7月13日·周日]  |
|                       |
|  [今日记录区]         |
|  (5 种状态之一)       |
|                       |
|  ── 历史记录 ──       |
|  [时间线组件]         |
|    [日期分组]         |
|      [记录卡片]       |
|      [记录卡片]       |
|    [日期分组]         |
|      ...              |
|                       |
+-----------------------+
```

### 5.1 页面 Header

- 高度: 44pt (88rpx)
- 背景: `linear-gradient(135deg, #F0FDFA, #CCFBF1)`, backdrop-filter: blur(10px)
- 居中标题 "一刻": 19pt, 700, primary-dark
- 右侧 badge: "N 条记录", 11pt, primary 色, primary-50 背景, 全圆角 padding 2pt 8pt

### 5.2 周报卡片 (4 种状态)

#### 状态 1: 周报已生成 (Ready)

```
+------------------------------------------+
|  📊  本周成长周报                   →   |
|       7月7日 — 7月13日                   |
|                                          |
|  [标签1] [标签2] [标签3]                |
|                                          |
|  本周你记录了5个成长瞬间，其中关于情绪   |
|  表达的观察较多。孩子正在学习用语言而非  |
|  哭闹来表达需求...                       |
+------------------------------------------+
```

- 背景: `linear-gradient(135deg, #FFFBF0, #FFFFFF, #FFFCF8)`
- 边框: 1px `#F0D78C` (金色调)
- 圆角: 16pt (radius-xl), 阴影: shadow-md
- 右上角装饰: 50pt 径向渐变金色光斑
- 标题: 15pt, 700, text-primary
- 日期: 11pt, text-tertiary
- 标签: padding 3pt 9pt, `#FFF8E1` 背景, `#B8860B` 文字, 全圆角, 11pt 600
- 摘要预览: 12pt, text-secondary, 行高 1.7, 最大 80 字截断
- 整卡可点击, 跳转周报详情

#### 状态 2: 生成中 (Generating)

```
+------------------------------------------+
|                                          |
|          ● ● ●  (三点脉冲动画)           |
|                                          |
|          正在为你生成周报                 |
|     综合本周的对话和观察记录，            |
|     提炼成长洞察                          |
|                                          |
+------------------------------------------+
```

- 背景: `linear-gradient(135deg, #F8F6FF, #FFFFFF, #F8F4FF)`
- 边框: 1px `#D4C5F0` (紫色调)
- 圆角: 16pt, 居中对齐
- 三点: 直径 7pt, `#B8A0E0`, 脉冲动画 1.4s
- 标题: 15pt, 700, text-primary
- 副标题: 12pt, text-tertiary

#### 状态 3: 可生成 (CTA)

```
+------------------------------------------+
|                                          |
|                📊                        |
|     本周已记录 N 个成长瞬间              |
|     这些记录里，藏着孩子这一周的          |
|     成长故事                              |
|                                          |
|   ┌──────────────────────────────┐       |
|   │      生成成长周报            │       |
|   └──────────────────────────────┘       |
+------------------------------------------+
```

- 背景: `linear-gradient(155deg, #FFFFFF, #FFFBF7)`
- 边框: 1px primary-200
- Emoji: 28pt
- 标题: 17pt, 700, text-primary
- 描述: 12pt, text-tertiary
- 按钮: gradient-primary 背景, 全圆角, 高 44pt, 白色 17pt 700, shadow-glow

#### 状态 4: 数据不足 (Dim)

```
+------------------------------------------+
|              🪴                          |
|     再记录几个瞬间，就能生成周报啦        |
+------------------------------------------+
```

- 背景: bg-card, 1px border-card
- 文字居中: 12pt, text-tertiary

### 5.3 今日记录区

**Section Header**:
- "今天" 标签: 左侧 4pt 主色圆点 + 15pt 700 text-primary + 日期 12pt text-tertiary
- margin-bottom: 10pt

#### 状态 1: 空（未记录）

可点击的大卡片:
- 背景: `linear-gradient(160deg, #FFFFFF, #FFFBF7)`, 圆角 16pt
- 边框: 1px dashed primary-200
- padding: 30pt 24pt, 居中
- 图标容器: 60pt x 60pt, 圆角 15pt, gradient: primary-50→100, 28pt emoji
- 标题: "记录今天的一个瞬间", 17pt, 700
- 描述: "一句话就好，孩子的成长值得被看见", 12pt, text-tertiary
- 按压态: 背景变 primary-50, 边框变 primary 实线

#### 状态 2: 输入态 (Input Card)

```
+------------------------------------------+
|  关于: [👦 小明] [👧 小红] [通用]       |
|                                          |
|  ┌──────────────────────────────────┐   |
|  │ 记录今天观察到的瞬间...         │   |
|  │                                  │   |
|  └──────────────────────────────────┘   |
|                                          |
|  [📷 添加照片]                          |
|                                          |
|  😊 🥹 😟 😤 😌    [取消] [记录]       |
+------------------------------------------+
```

- 背景: `linear-gradient(155deg, #FFFFFF, #FFFCF8)`
- 圆角: 13pt, shadow-md, 1px border-card
- padding: 16pt

**孩子选择器**: 行内 flex-wrap chips
- Chip 普通态: bg 背景, 1px border-card, text-tertiary, 11pt 500, padding 4pt 10pt
- Chip 选中态: primary-50 背景, primary 边框, primary-dark 文字, 600

**文本输入区**: textarea, 最小高度 70pt, 1px border-card 圆角 10pt, 14pt, bg 背景, padding 10pt 12pt, focus 态: primary-light 边框 + 光晕

**照片上传区**:
- 未选照片: 虚线边框按钮 "📷 添加照片", primary-50 背景, 1px dashed primary-200, padding 12pt
- 已选照片: 80pt x 80pt 缩略图, 圆角 7pt, 1px border-card, 右上角圆形删除按钮

**底部行**: flex between
- 左侧 心情选择器: 5 个圆形 emoji 按钮
  - 直径: 30pt, 圆形, bg 背景, 1px border-card
  - 选中态: primary 边框, primary-50 背景, scale 1.12
- 右侧 操作按钮:
  - "取消": pill 小按钮, bg 背景, text-tertiary, 1px border-card
  - "记录"/"保存": pill 小按钮
    - 禁用: #DDD9D2 背景
    - 激活: gradient-primary 背景, shadow

#### 状态 3: 已记录 (Records List)

```
+-- 左侧主色竖线 --+-------------------+
|                  | 😊                |
|                  | 今天主动和我分享了 |
|                  | 学校里的趣事       |
|                  | [📷缩略图]        |
|                  |                   |
|                  | 🎯 小明  🔗已关联 |
|                  | 14:30  💬聊聊     |
|                  |        编辑 删除   |
+------------------+-------------------+
```

- 卡片: linear-gradient(155deg, #FFFFFF, #FFFCF8), 圆角 10pt, shadow-sm
- 左侧装饰: 6rpx (3pt) 宽主色竖线
- padding: 14pt 16pt
- 心情 emoji: 18pt
- 内容文字: 14pt, text-primary, 行高 1.7
- 缩略图: 60pt x 60pt, 圆角 7pt
- Footer: flex row, 11pt
  - 孩子标签: 11pt, primary 色, 500
  - 已关联标记: 11pt, accent 色
  - 时间: 11pt, text-tertiary, flex:1
  - 操作: "💬 聊聊" "编辑" "删除", text-tertiary, 按压变 primary

**再记一条** (记录列表下方):
- 居中, 1px dashed primary-200 边框, primary-50 背景, 圆角 10pt
- 文字: "+ 再记一条", 12pt, primary 色, 600

#### 状态 4: 编辑态

输入框预填已有内容, 按钮变为 "取消" + "保存"。

#### 状态 5: 提交中

记录按钮显示 loading, 提交成功显示 Toast "已记录"。

### 5.4 历史时间线

```
── 历史记录 ──

  ── 7月12日 · 周六 (3条) ──

    ● ┌─────────────────────┐
    │ │ 😊 小明              │
    │ │ 今天主动帮忙收拾玩具  │
    │ │ 10:30  💬聊聊 编辑   │
    │ └─────────────────────┘

    ● ┌─────────────────────┐
    │ │ 另一条记录...        │
    │ └─────────────────────┘

  ── 7月10日 · 周四 (1条) ──

    ● ┌─────────────────────┐
      │ ...                 │
      └─────────────────────┘
```

**Section Header**:
- 左侧: 3pt x 13pt 竖矩形, gradient-warm 背景
- 标题 "历史记录": 17pt, 700, text-primary
- 间距: 7pt

**时间线轨道**:
- 左侧竖线: 1pt, `linear-gradient(180deg, border-card 85%, transparent 100%)`
- 左侧缩进: 14pt

**日期分组 Header**:
- 日期: 12pt, 600, text-secondary
- 计数: 11pt, text-tertiary

**时间线节点**:
- 圆形: 外圈 8pt, border-card 色, 3pt border (与背景同色)
- 内芯: 3pt, primary 色

**时间线卡片**:
- 背景: linear-gradient(155deg, #FFFFFF, #FFFCF8), 圆角 10pt, shadow-sm, 1px border-card
- padding: 12pt 14pt
- 顶部行: 心情 emoji(14pt) + 孩子名(11pt primary) + 时间(11pt text-tertiary 右对齐)
- 内容: 12pt, text-primary, 行高 1.65
- 缩略图: 70pt x 70pt
- 操作行: 11pt text-tertiary

### 5.5 心情选项

5 种心情 (圆形 emoji 按钮):
1. 😊 — 开心
2. 🥹 — 感动
3. 😟 — 担忧
4. 😤 — 生气
5. 😌 — 平常

---

## 六、页面 3: 我的页 (Profile)

**页面路径**: `/pages/profile/profile`
**设计宽度**: 375pt

```
+-- Status Bar (系统) --+
+-- Header (44pt) ------+
|       "我的"          |
+-----------------------+
|                       |
|  [个人信息卡片]       |
|  gradient-sunset 背景  |
|  ┌──────────────────┐ |
|  │    [头像 70pt]   │ |
|  │   圆形, 白色半透  │ |
|  │   边框, breathe   │ |
|  │                   │ |
|  │   昵称 ✎         │ |
|  │   19pt, 700       │ |
|  │                   │ |
|  │   每日家晤,让爱   │ |
|  │   清晰            │ |
|  └──────────────────┘ |
|                       |
|  [功能菜单]           |
|  ┌──────────────────┐ |
|  │ 📤 分享给好友    │ |
|  │    +奖励标签 →   │ |
|  ├──────────────────┤ |
|  │ 🎧 联系客服    → │ |
|  ├──────────────────┤ |
|  │ 💬 对话历史    → │ |
|  ├──────────────────┤ |
|  │ 📊 成长周报    → │ |
|  ├──────────────────┤ |
|  │ ⭐ 我的收藏    → │ |
|  ├──────────────────┤ |
|  │ 👶 孩子信息    → │ |
|  ├──────────────────┤ |
|  │ 🏠 家庭画像    → │ |
|  ├──────────────────┤ |
|  │ 🧹 清理缓存    → │ |
|  ├──────────────────┤ |
|  │ 📋 隐私政策    → │ |
|  ├──────────────────┤ |
|  │ ℹ️ 关于家晤    → │ |
|  └──────────────────┘ |
|                       |
|  [退出登录]          |
|  白色卡片, danger 色  |
|                       |
+-----------------------+
```

### 6.1 页面 Header

- 高度: 44pt (88rpx)
- 背景: `linear-gradient(135deg, #F0FDFA, #CCFBF1)`
- 居中标题 "我的": 19pt, 700, primary-dark

### 6.2 个人信息卡片

- 背景: `gradient-sunset` (`linear-gradient(160deg, #3B82F6 → #6366F1 → #818CF8)`)
- 圆角: 13pt (radius-lg), 阴影: shadow-glow
- padding: 24pt, 居中对齐, margin-bottom: 16pt
- 最小高度: 160pt (320rpx)
- 装饰: 右上角 120pt 直径圆形 `rgba(255,255,255,0.08)` 光斑

**头像**:
- 70pt x 70pt 圆形
- 背景: `rgba(255,255,255,0.25)` + backdrop-filter blur(2px)
- 边框: 2pt `rgba(255,255,255,0.35)`
- 内容: emoji 30pt (默认 👨‍👩‍👧) 或用户头像图片 70pt 圆形
- breathe 动画: 4s

**昵称**:
- 19pt, weight 700, 白色
- 右侧编辑图标 "✎" 13pt, opacity 0.5
- 点击弹出昵称修改弹窗

**Slogan**:
- "每日家晤，让爱清晰", 12pt, 白色, opacity 0.75

### 6.3 功能菜单

**菜单容器**:
- 白色背景, 圆角 16pt (radius-xl), shadow-card, 1px border-light
- 菜单项之间 1px border-light 分割线

**单行菜单项**:
- 高度: 自动 (padding 14pt 18pt)
- flex row: 左侧(图标+文字) | 右侧(箭头/标签)
- 图标: 26pt x 26pt 容器, 圆角 7pt, gradient: primary-50→fun-50, 14pt emoji
- 文字: 15pt, 500, text-primary
- 箭头: "›", 14pt, text-tertiary

**双行菜单项** (我的收藏 / 孩子信息 / 家庭画像):
- 同上, 额外一行副标题
- 副标题: 11pt, text-tertiary, padding-left 36pt (对齐文字)

**特殊菜单项**:

1. **分享给好友**: 使用 open-type="share" 的特殊按钮
   - 副标题 "每日分享可获额外对话次数"
   - 右侧可能显示 "+N" 奖励标签 (danger 色 badge)

2. **孩子信息**: 右侧显示 "未设置" 或孩子名列表标签 (bg-warm 背景, 11pt)

3. **清理缓存**: 右侧显示缓存大小 (12pt, text-tertiary)

**菜单项按压态**: 背景变 `#FFFBF7` (bg-warm)

### 6.4 退出登录按钮

- 全宽白色卡片, padding 14pt, 居中
- 文字: 15pt, 600, danger 色
- 圆角: 10pt, shadow-card, 1px border-light
- 按压态: danger-light 背景, scale 0.98

### 6.5 昵称修改弹窗

居中模态弹窗:
- 遮罩: bg-overlay
- 弹窗: 280pt 宽, 白色, 圆角 12pt, padding 20pt 18pt 14pt
- 标题: "修改昵称", 17pt, 700, 居中
- 输入框: 全宽, 44pt 高, 1px border-light, 圆角 8pt
- 按钮行: "取消" (bg-warm) | "完成" (gradient-primary)

---

## 七、关键子页面

### 7.1 对话历史 (Conversation History)

**页面路径**: `/subpackages/profile/conversation-history`

```
+-- 导航栏 (← 返回 + "对话历史" 标题) --+
+-- 搜索栏 (40pt) ----------------------+
|  🔍 [搜索对话记录...]           ✕     |
+--------------------------------------+
|                                      |
|  [对话卡片列表]                       |
|  ┌──────────────────────────────┐   |
|  │ 孩子不听话                    │   |
|  │ 我的孩子最近总是我说什么都...  │   |
|  │ 3分钟前           5 条消息    │   |
|  └──────────────────────────────┘   |
|  ┌──────────────────────────────┐   |
|  │ 情绪爆发                      │   |
|  │ ...                          │   |
|  └──────────────────────────────┘   |
|                                      |
+--------------------------------------+
```

**搜索栏**:
- 全圆角, 白色背景 `rgba(255,255,255,0.9)`, shadow-card, 1px border-light
- 高度: 38pt, padding 0 14pt
- 🔍 图标 14pt + 输入框 + ✕ 清除按钮

**对话卡片**:
- 白色背景, 圆角 10pt, shadow-card, 1px border-light
- padding: 14pt, margin-bottom: 8pt
- 标题: 15pt, 700, text-primary
- 预览: 12pt, text-tertiary, 单行截断
- Footer: flex between, 11pt, text-tertiary

**空状态**: empty-state 组件, 图标 💬, "暂无对话记录"

**列表底部**: "— 上拉加载更多 —" / "— 已展示全部对话 —", 12pt, text-tertiary

### 7.2 对话详情 (Conversation Detail)

**页面路径**: `/subpackages/chat/conversation-detail`

与对话页"对话态"布局相同，但是只读模式（无输入栏），展示历史消息。顶部显示对话标题和时间。

### 7.3 周报列表 (Weekly Reports)

**页面路径**: `/subpackages/profile/weekly-reports`

```
+-- 导航栏 (← 返回 + "成长周报" 标题) --+
|                                      |
|  本周                                 |
|  ┌──────────────────────────────┐   |
|  │ 📊 7月7日 — 7月13日     ›   │   |
|  │ 本周你记录了...              │   |
|  │ [标签1] [标签2]              │   |
|  └──────────────────────────────┘   |
|   (当前周报卡片带左侧 primary 竖线)   |
|                                      |
|  历史周报                             |
|  ┌──────────────────────────────┐   |
|  │ 📋 6月30日 — 7月6日     ›   │   |
|  │ ...                          │   |
|  └──────────────────────────────┘   |
|                                      |
+--------------------------------------+
```

**当前周报卡片**: 左侧 3pt primary 竖线装饰, 背景 `linear-gradient(155deg, #FFFBF7, #FFFFFF)`

**历史卡片**: 标准白色卡片

**标签**: primary-50 背景, primary-dark 文字, 全圆角, 10pt 600

**空状态**: 📊 80pt emoji, "暂无周报", 引导文字

### 7.4 周报详情 (Weekly Report Detail)

**页面路径**: `/subpackages/moment/weekly-report`

全文内容页, 包含:
- 周期日期范围
- AI 洞察摘要
- 关键词标签
- 关联的观察记录列表
- Markdown 渲染的详细分析

设计风格: 白色卡片连续排列, 大段文字排版。

### 7.5 孩子信息 (Child Profile)

**页面路径**: `/subpackages/profile/child-profile`

```
+-- 导航栏 (← 返回 + "孩子信息") --+
|                                  |
|  💡 提示信息卡片                  |
|  (info-light 背景, 圆角)          |
|                                  |
|  [孩子列表]                       |
|  ┌──────────────────────────┐   |
|  │ (👦) 小明                │   |
|  │      男 · 5 岁           │   |
|  │                 编辑 ›  │   |
|  ├──────────────────────────┤   |
|  │ (👧) 小红                │   |
|  │      女 · 3 岁           │   |
|  │                 编辑 ›  │   |
|  ├──────────────────────────┤   |
|  │   + 添加孩子             │   |
|  └──────────────────────────┘   |
|                                  |
+----------------------------------+
```

**提示卡片**: `💡 设置孩子的年龄后...`, 13pt, text-tertiary, info-light 背景, 圆角 8pt

**孩子行**:
- 头像: 44pt 圆形, primary-light 背景, 20pt emoji
- 信息: 名字(15pt 600) + 性别·年龄(12pt, text-tertiary)
- 编辑按钮: "编辑 ›", 13pt, primary 色
- 分割线: 1px border

**添加按钮**: 2px dashed border, 居中 "+ 添加孩子", 14pt, text-tertiary

**编辑/添加弹窗**:
- 居中模态, 310pt 宽
- 头像选择器: 8 个 emoji 选项 (👦👧🧒👶👲🧑👼🎒)
  - 40pt 圆形, 选中态: primary 边框 + primary-light 背景
- 名字输入框: 40pt 高, 1px border, 圆角 8pt
- 年龄步进器: "− [7 岁] +", 居中对齐
- 性别选择: 两个大按钮 "👦 男孩" / "👧 女孩"
- 保存 + 删除按钮（编辑模式有删除）

### 7.6 家庭画像 (AI Profile)

**页面路径**: `/subpackages/profile/ai-profile`

```
+-- 导航栏 (← 返回 + "家庭画像") --+
|                                  |
|         🏠                       |
|       家庭画像                    |
|  以下信息从你的对话中自动整理...  |
|                                  |
|  [画像卡片列表]                   |
|  ┌──────────────────────────┐   |
|  │ 👶 孩子信息              │   |
|  │ 小明: 5岁 一年级 男      │   |
|  │ 标签标签标签             │   |
|  └──────────────────────────┘   |
|  ┌──────────────────────────┐   |
|  │ 🎯 育儿关注点            │   |
|  │ [标签] [标签] [标签]     │   |
|  └──────────────────────────┘   |
|  ┌──────────────────────────┐   |
|  │ 👨‍👩‍👧‍👦 家庭结构       │   |
|  │ 三口之家，主要由妈妈...   │   |
|  └──────────────────────────┘   |
|  ┌──────────────────────────┐   |
|  │ 💬 沟通风格              │   |
|  │ ...                      │   |
|  └──────────────────────────┘   |
|                                  |
|  ⚠️ 这些信息由系统自动整理...    |
|                                  |
+----------------------------------+
```

每个画像卡片:
- 白色背景, 圆角 10pt, shadow-card, padding 14pt
- 标题行: emoji + 标题(15pt 600), 底部 1px border-light 分割
- 内容区: 标签列表或文字描述

### 7.7 我的收藏 (My Favorites)

**页面路径**: `/subpackages/profile/my-favorites`

收藏的沟通脚本列表, 每个卡片显示:
- 脚本内容 (14pt, italic, primary 色, 引号包裹)
- 使用场景描述
- 时间戳
- 取消收藏操作

### 7.8 设置页 (Settings)

**页面路径**: `/subpackages/profile/settings`

纯文字内容页，展示隐私政策等长文本。

### 7.9 关于页 (About)

**页面路径**: `/subpackages/profile/about`

App 信息展示页。

---

## 八、交互与动效规范

### 8.1 点击按压态

所有可交互元素的按压反馈:
- **按钮**: `transform: scale(0.96)`, `opacity: 0.85-0.90`, transition 0.15s ease
- **卡片/列表项**: 背景色变化 (变 bg-warm `#F1F5F9` 或 primary-50 `#F0FDFA`), transition 0.15s
- **链接文字**: 颜色加深 (primary → primary-dark)
- **点击热区**: 最小 44pt x 44pt

### 8.2 页面过渡动画

| 场景 | 动画 | 时长 | 缓动 |
|------|------|------|------|
| 页面元素入场 | `fadeInUp`: opacity 0→1 + translateY 10pt→0 | 0.45s | cubic-bezier(0.16,1,0.3,1) |
| 弹窗入场 | `fadeInScale`: opacity 0→1 + scale 0.92→1 | 0.35s | ease-out |
| 底部面板入场 | `slideUp`: translateY 100%→0 | 0.25s | ease-out |
| 消息入场 | `msgIn`: opacity 0→1 + translateY 8pt→0 + scale 0.98→1 | 0.4s | ease-out |
| 手风琴展开/折叠 | Section body 显隐 + 箭头旋转 180deg | 0.25s | ease |
| 翻书卡片翻转 | rotateY ±82deg + scale 0.96 + opacity | 0.24s | cubic-bezier(0.22,0.61,0.36,1) |
| Tab 切换 | TabBar 切换, 无自定义动画 | — | — |

### 8.3 循环动画

| 动画 | 效果 | 周期 | 用途 |
|------|------|------|------|
| `breathe` | scale 1 → 1.03 → 1 | 3s / 4s | 欢迎图标、头像 |
| `pulse` (dots) | opacity 0.3 → 1 → 0.3, scale 0.8 → 1 | 1.4s | 三点加载指示器 |
| `pulseStop` (button) | shadow 强弱交替 | 1.8s | 停止按钮 |
| `shimmer` (skeleton) | opacity 0.5 → 1 → 0.5 | 1.5s | 骨架屏 |

### 8.4 流式效果 (AI 打字)

- **流式文字**: 字符逐字出现 (由后端 SSE 推送, 前端实时渲染)
- **流式洞察卡片**: 先显示骨架屏 (约 2-4s), 然后逐 section 替换为真实内容
- **流式指示条**: 卡片底部脉冲三点 + "正在生成完整回复..."
- **自动滚动**: 新内容出现时, 消息列表自动滚动到底部 (smooth scroll)

### 8.5 微交互细节

- **翻书卡片**: 触摸滑动 (左右 40px 阈值触发翻页), 支持连续翻页
- **页面指示点**: 当前页放大 + 发光, 已翻页变色, 点击可跳转
- **输入框聚焦**: 边框颜色过渡 (border-card → primary-light), 出现光晕
- **发送按钮**: 输入为空时灰色禁用, 有内容时渐入激活 (gradient + shadow)
- **收藏按钮**: 点击切换空心☆/实心⭐, toast 反馈
- **下拉刷新**: 小程序原生 refresher, 对话历史页支持
- **TabBar 切换**: 进入对话态隐藏 TabBar (slide down), 退出显示

### 8.6 键盘适配

- 输入栏 `bottom` 属性跟随键盘高度实时变化
- 键盘弹出时, 消息列表自动上推 (通过 input-spacer 占位)
- 键盘收起时, 输入栏归位

---

## 九、设计稿输出清单

建议 Figma AI 按以下顺序生成设计稿：

### 核心页面 (必做)
1. **AI 对话页 — 冷启动态** (完整, 含 8 张翻书卡片各一张图, 可用第一张 😤 孩子不听话 代表)
2. **AI 对话页 — 对话态** (含用户消息 + AI 消息 + 洞察卡片展开态 + 输入栏)
3. **AI 对话页 — 洞察卡片加载骨架态**
4. **AI 对话页 — 新手引导** (3 步 swiper, 各一步)
5. **一刻页 — 完整布局** (含周报已生成 + 今日已记录 + 历史时间线)
6. **一刻页 — 周报 4 种状态单独展示**
7. **一刻页 — 今日输入态 + 心情选择器**
8. **我的页 — 完整布局**

### 子页面 (按需)
9. **对话历史列表页**
10. **周报列表页**
11. **周报详情页**
12. **孩子信息页** (含编辑弹窗)
13. **家庭画像页**
14. **我的收藏页**

### 全局组件 (必做)
15. **设计系统总览** — 色彩、字体、阴影、圆角、间距的 Figma Styles/Library
16. **空状态组件** (3 种场景: 无对话/无记录/无画像)
17. **加载态组件** (三点脉冲 / 骨架屏)
18. **底部弹出面板** (Bottom Sheet)
19. **弹窗组件** (Modal)
20. **按钮状态表** (主按钮/禁用/危险/文字 — 各含 normal / active / disabled 态)

### 组件变体 (Component Variants)

| 组件 | 变体 |
|------|------|
| 翻书卡片 | 8 种场景内容 + 正面/翻页中两种视觉态 |
| 消息气泡 | 用户 / AI 纯文本 / AI Markdown / AI 洞察卡片 |
| 洞察卡片 | 收起态 / 展开态 / 骨架加载态 |
| 周报卡片 | 已生成 / 生成中 / 可生成 / 数据不足 |
| 今日记录区 | 空 / 输入 / 已记录 / 编辑 / 提交中 |
| 按钮 | primary normal / primary disabled / primary active / danger / stop / pill outline |
| 孩子选择芯片 | 选中 / 未选中 |
| 心情选择器 | 未选中 / 选中 (5 种心情) |
| 底部输入栏 | 发送按钮 (有输入/无输入) / 停止按钮 |
| 空状态 | 对话空 / 记录空 / 画像空 |

---

## 十、页面尺寸与适配说明

### 10.1 Figma 画板设置

- **设计宽度**: 375pt
- **设计高度**: 根据内容自适应 (建议使用 Figma Auto Layout)
- **换算关系**: 1pt = 2rpx, 本文档所有 pt 值已从代码中的 rpx 值换算

### 10.2 常用尺寸速查表

| 元素 | rpx | pt (Figma) |
|------|-----|------------|
| 页面宽度 | 750 | 375 |
| Header 高度 | 88 | 44 |
| TabBar 高度 | ~120 (含安全区) | ~60 |
| 标准水平边距 | 32 | 16 |
| 卡片水平 padding | 28-36 | 14-18 |
| 消息气泡 padding | 22-26 | 11-13 |
| 按钮高度 (Pill) | 72-88 | 36-44 |
| 输入框高度 | 76 | 38 |
| 圆角-md | 20 | 10 |
| 圆角-lg | 26 | 13 |
| 圆角-xl | 32 | 16 |
| 正文大小 | 28 | 14 |
| 标题大小 | 38 | 19 |
| 小字 | 22-24 | 11-12 |
| 头像大小 | 140 | 70 |
| 图标容器 | 128 | 64 |
| Safe area bottom | ~68 | ~34 |

### 10.3 状态栏高度

- iPhone 14 Pro: 54pt (动态岛)
- iPhone 14/15: 47pt
- iPhone SE: 20pt
- **设计稿推荐使用**: 44pt (iPhone 14 Pro 标准, 作为 Header padding-top 参考)

---

> **提示词使用说明**: 将此文档作为 Figma AI 设计工具的输入时，建议按章节逐步输入。先输入"一、二、三"建立设计系统和全局组件基础，再逐页面输入"四~八"。如果 Figma AI 支持单次长文本输入，可直接全文输入。
>
> **更新日志**:
> - v1.0 (2026-07-13): 初版，基于代码库实际实现完整提取，涵盖 3 个 Tab 页、8+ 子页面、20+ 组件变体、完整设计 Token。
