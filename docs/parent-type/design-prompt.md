# 父母型格 -- AI 页面设计提示词工程文档

> **版本**: v3.0
> **用途**: 输入 AI 设计工具 (Figma AI / Midjourney / DALL-E) 生成高品质微信小程序 UI
> **基准**: 微信小程序 375pt 宽度, 依据 PSA 层级 (Parenting Style Awareness)
> **品牌**: 父母型格 | Slogan: "懂你，不定义你"

---

## 一、设计哲学：三项核心原则

### 原则 1: AI 镜子，不是 AI 裁判

**用户在此产品中的核心体验不是"被评价"，而是"被看见"。**

视觉语言的每一个决策都应服务于此：
- **反射/映照**：多使用柔光、半透明材质、玻璃拟态 (glassmorphism)，让界面像镜子而非告示牌
- **非评判**：决不用红/绿对错色编码。反馈的正面不是绿色，是 indigo 的洞察；需要注意的不是红色，是 amber 的目光
- **邀请而非命令**：所有 CTA 使用邀请语气：试试、看看、发现。按钮文案决不用"立即""必须""提交"

### 原则 2: 风格即色彩叙事

五种育儿风格不是五个标签，是**五条完整的色彩体系**。用户确定风格后，该色彩应在所有触点渗透 -- 首页的场景卡片、我的页的风格画像卡、评估结果页的 Hero、甚至空状态的插画色调。

```
温暖引路型 → Coral Warm    #FF8C69 → #FF6B8A  (圆润光斑、柔和扩散)
规则掌舵型 → Indigo Deep   #4A6CF7 → #6366F1  (几何框架、直线网格)
自由暖阳型 → Amber Glow    #F59E0B → #FBBF24  (发散光线、不规则椭圆)
从容放手型 → Teal Calm     #10B981 → #6EE7B7  (水波纹、透明叠层)
灵活切换型 → Violet Weave  #8B5CF6 → #A78BFA  (交织渐变、半透明叠加)
```

每种风格配有一套完整的色板 (主色/浅色/深色/50/100/200 tint), 而非仅有渐变。

### 原则 3: 呼吸感优先于信息密度

这是一个**自我认知工具**，不是效率工具。页面应有"停下来想一想"的空间。

- 每个页面的顶部呼吸区至少 40rpx
- 卡片间距不小于 24rpx
- 正文行高不低于 1.7
- 一个视口内可见的功能入口不超过 3 个
- 大面积留白是设计的意图，不是浪费

---

## 二、问题-解法映射：八大 UI 问题逐一击破

| # | 问题 | 根因 | 解法 | 判断标准 |
|---|------|------|------|---------|
| 1 | **Emoji 滥用** | 缺乏图标设计语言 | 建立 3 层图标体系 (品牌标识/功能线性/情绪插画)，0 个 Emoji 在 UI chrome 中 | 截图去掉 Emoji 后，界面信息量不丢失 |
| 2 | **卡片同质化** | 只用一种卡片样式 | 5 种卡片类型各有独立视觉 DNA: 主操作卡/信息卡/反馈卡/入口卡/列表项卡 | 5 种卡片并排放置，无需文字即可分辨类型 |
| 3 | **色彩单调** | 只用一种主色渐变 | 五风格专属渐变 x 七场景分类专属色，形成 35 种色彩组合 | 切换风格类型时，整个页面的色调随之改变 |
| 4 | **排版缺节奏** | 字号有但层级弱 | 标题/正文/辅助文字之间建立三倍对比 (字号差 ≥8rpx, 字重差 ≥200, 颜色深浅差) | 模糊页面内容后，仍可辨认信息层级 |
| 5 | **空间缺意图** | 间距等距均分 | 按功能亲疏用大小不同的间距分组: 8rpx(紧密) / 16rpx(相关) / 32rpx(分组) / 60rpx(换区) | 去掉边框线后，仅凭间距即可分辨信息模块 |
| 6 | **微交互缺失** | 没描述交互 | 每个触控节点都定义: 过渡时长 + 缓动函数 + 状态序列。关键页面有交错入场动画 | 页面静态截图也能看出"这里可以交互" |
| 7 | **装饰缺失** | 没品牌视觉记忆点 | 品牌几何图案 (同心圆+柔光) + 5 种风格专属纹理 + 页面背景三层径向渐变 | 用户能在 2 秒内识别这是"父母型格"而非其他 App |
| 8 | **渐变单一** | 全部 135deg 双色 | 使用径向渐变 + 多角度线性 (160deg/170deg/180deg) + 多色标 (3+ 色标) + opacity 叠加 | 渐变看起来像自然光而非 CSS demo |

---

## 三、全局设计系统

### 3.1 五风格专属完整色板

#### 温暖引路型 (Warm Guide) -- Coral

| 色阶 | 色值 | 用途 |
|------|------|------|
| Primary | `#FF8C69` | CTA 按钮、主强调 |
| Light | `#FFAB91` | 渐变第二色标 |
| Lighter | `#FFCCBB` | 图标容器背景 |
| Dark | `#E87355` | 文字强调 |
| Darker | `#CC6043` | 按压态 |
| 50 | `#FFF5F3` | 卡片背景 |
| 100 | `#FFEBE6` | 选中态/标签背景 |
| 200 | `#FFD6CC` | 边框 |
| Gradient | `160deg, #FF8C69 0%, #FF6B8A 100%` | Hero card |
| Texture | 柔焦圆形光斑, 高斯模糊 | 装饰 |
| Mood | 温暖, 包容, 柔软 | -- |

#### 规则掌舵型 (Rule Steer) -- Indigo

| 色阶 | 色值 | 用途 |
|------|------|------|
| Primary | `#4A6CF7` | CTA 按钮 |
| Light | `#6B8AFF` | 渐变第二色标 |
| Dark | `#3451D1` | 文字强调 |
| 50 | `#EDF1FF` | 卡片背景 |
| 100 | `#D6DEFF` | 选中态背景 |
| 200 | `#B1C0FF` | 边框 |
| Gradient | `160deg, #4A6CF7 0%, #6366F1 50%, #6B8AFF 100%` | Hero card |
| Texture | 直线网格, 几何框架线 | 装饰 |
| Mood | 稳定, 专业, 结构 | -- |

#### 自由暖阳型 (Free Sun) -- Amber

| 色阶 | 色值 | 用途 |
|------|------|------|
| Primary | `#F59E0B` | CTA 按钮 |
| Light | `#FBBF24` | 渐变第二色标 |
| Dark | `#D97706` | 文字强调 |
| 50 | `#FFFBEB` | 卡片背景 |
| 100 | `#FEF3C7` | 选中态背景 |
| 200 | `#FDE68A` | 边框 |
| Gradient | `160deg, #F59E0B 0%, #FBBF24 50%, #FDE68A 100%` | Hero card |
| Texture | 发散光线, 不规则椭圆 | 装饰 |
| Mood | 活力, 自由, 温暖 | -- |

#### 从容放手型 (Easy Release) -- Teal

| 色阶 | 色值 | 用途 |
|------|------|------|
| Primary | `#10B981` | CTA 按钮 |
| Light | `#34D399` | 渐变第二色标 |
| Dark | `#059669` | 文字强调 |
| 50 | `#ECFDF5` | 卡片背景 |
| 100 | `#D1FAE5` | 选中态背景 |
| 200 | `#A7F3D0` | 边框 |
| Gradient | `160deg, #10B981 0%, #34D399 50%, #6EE7B7 100%` | Hero card |
| Texture | 水波纹, 透明叠层 | 装饰 |
| Mood | 平静, 信任, 放松 | -- |

#### 灵活切换型 (Flex Switch) -- Violet

| 色阶 | 色值 | 用途 |
|------|------|------|
| Primary | `#8B5CF6` | CTA 按钮 |
| Light | `#A78BFA` | 渐变第二色标 |
| Dark | `#7C3AED` | 文字强调 |
| 50 | `#F5F3FF` | 卡片背景 |
| 100 | `#EDE9FE` | 选中态背景 |
| 200 | `#DDD6FE` | 边框 |
| Gradient | `160deg, #8B5CF6 0%, #A78BFA 50%, #C4B5FD 100%` | Hero card |
| Texture | 交织渐变线条, 半透明叠加 | 装饰 |
| Mood | 多元, 适应, 灵动 | -- |

### 3.2 七场景分类专属色

场景训练覆盖 6 大类别 + 1 个兜底分类，每个有独立色：

| 分类 | 色值 | 情感 |
|------|------|------|
| 情绪管理 (emotion) | `#F97316` Orange | 热烈、需要被看见 |
| 规则执行 (discipline) | `#4A6CF7` Indigo | 坚定但有温度 |
| 学习习惯 (learning) | `#8B5CF6` Violet | 专注、启发 |
| 社交关系 (social) | `#10B981` Teal | 连接、成长 |
| 生活习惯 (habit) | `#F59E0B` Amber | 日常、温暖 |
| 独立自主 (independence) | `#6366F1` Slate Blue | 信任、放手 |
| 其他 (general) | `#64748B` Slate Gray | 中性、兜底 |

### 3.3 五类卡片视觉 DNA

| 类型 | 背景 | 边框 | 阴影 | 圆角 | 识别特征 | 用途 |
|------|------|------|------|------|---------|------|
| **主操作卡** (Primary Action) | 风格专属渐变 + 白色底 | 无 | `0 6px 24px rgba(style,0.25)` | 24rpx | 顶部 60rpx 风格渐变条 + 品牌几何图案 | 评估结果 Hero, 匹配邀请 CTA |
| **信息卡** (Info) | `#FFFFFF` | `1rpx #E2E8F0` | `0 1px 4px rgba(15,23,42,0.06)` | 20rpx | 简洁白底, 内部分割线 | 策略列表, 日记条目 |
| **反馈卡** (Feedback) | `linear-gradient(155deg, #FFFFFF, #FAFBFF)` | `1rpx #E2E8F0` + 左侧 `4rpx` 模块色 | `0 2px 12px rgba(74,108,247,0.08)` | 20rpx | 多色左竖线 (4 色), 手风琴结构 | AI 情景分析反馈 |
| **入口卡** (Entry) | `linear-gradient(160deg, #FFFFFF, style-50)` | `1rpx dashed style-200` | `0 4px 20px rgba(style,0.12)` | 20rpx | 虚线边框 + 中心插画, 引导性 | 未测评引导, 伴侣邀请 |
| **列表项卡** (List Item) | `#FFFFFF` | 内部分割线 `1rpx #F1F5F9` | 无 (父容器统一阴影) | 跟随父容器 | 图标+文字+箭头的紧凑行内布局 | 功能菜单, 设置列表 |

### 3.4 三层图标体系

```
T1 -- 品牌标识图标 (Brand Identity)
  规格: 原创 SVG, 48-88rpx
  风格: 对应 5 种风格纹理的抽象图形
  用途: 评估结果页 Hero, 我的页风格画像, 加载页品牌露出
  禁止: 用 Emoji 替代

T2 -- 功能线性图标 (Functional)
  规格: 24x24pt 网格, stroke-width 2pt, round cap/join, Lucide 风格
  颜色: 单色 #475569 (默认) / 风格色 (激活)
  用途: 所有功能按钮、分类标签、状态指示
  禁止: 用 Emoji 替代

T3 -- 情绪氛围插画 (Emotional)
  规格: 柔和半抽象图形, 64-120rpx
  颜色: 风格色的 5-15% opacity + 白色底
  用途: 空状态、引导页、结果页的氛围渲染
  可用场景: 可保留少量 Emoji 作为情绪点缀，但仅在 T3 插画层级
```

### 3.5 页面背景氛围 (三层径向渐变)

所有页面共享此背景，替代 `#F8FAFC` 纯色：

```css
page {
  background-color: #F8FAFC;
  background-image:
    radial-gradient(ellipse 60% 50% at 10% 5%, rgba(74,108,247,0.04) 0%, transparent 60%),
    radial-gradient(ellipse 50% 40% at 85% 90%, rgba(99,102,241,0.03) 0%, transparent 55%),
    radial-gradient(ellipse 40% 30% at 50% 50%, rgba(245,158,11,0.02) 0%, transparent 50%);
}
```

确定风格后的用户，第三层光晕颜色替换为风格专属色 (5% opacity)。

### 3.6 品牌几何图案

在关键页面 (评估结果 Hero、我的个人信息卡、空状态) 使用品牌几何图案作为装饰：

**核心图案**: "镜中之光" -- 两组同心圆 + 一条斜向柔光光束
- 外圆: 120rpx 直径, `rgba(style, 0.08)`, 无填充
- 内圆: 60rpx 直径, `rgba(style, 0.15)`, 无填充
- 光束: 160deg 方向, 60rpx 宽, 300rpx 长, `linear-gradient(160deg, rgba(style,0.12) 0%, transparent 100%)`, 从内圆中心射出

位置: 卡片右上角, 增加卡片视觉层次而不干扰内容阅读。

### 3.7 Spacing by Intention (意图间距系统)

```
8rpx   -- 紧密关联 (标签+值, icon+文字)
16rpx  -- 相关但可区分 (列表项间, 按钮行)
32rpx  -- 功能分组边界 (卡片间, 不同功能区间)
60rpx  -- 页面区域转换 (Header→内容, 内容→CTA, 内容→免责)
```

### 3.8 排版对比度矩阵

标题/正文/辅助文字之间确保至少两维度差异：

| 层级 | 字号 | 字重 | 颜色 | 用途 |
|------|------|------|------|------|
| H0 | 44rpx | 800 | `#0F172A` | 评估结果风格名称 |
| H1 | 36rpx | 700 | `#0F172A` | 页面主标题 |
| H2 | 32rpx | 700 | `#0F172A` | 卡片大标题 |
| H3 | 30rpx | 600 | `#0F172A` | 板块标题 |
| Body-L | 28rpx | 500 | `#475569` | 强调正文 |
| Body | 28rpx | 400 | `#475569` | 标准正文 |
| Caption | 24rpx | 400 | `#94A3B8` | 辅助说明 |
| Tiny | 20rpx | 600 | 可变 | 标签/徽章 |

---

## 四、页面设计提示词

### 阅读指南

每个页面包含:
- **闭环位置**: 用户在产品旅程中处于"发现/训练/进化"的哪个阶段
- **用户情感状态**: 此刻用户的心理感受, 指导视觉情绪基调
- **记忆点**: 该页面独特的、用户会记住的视觉瞬间
- **上下游连贯性**: 从哪来、到哪去, 视觉如何衔接
- **状态矩阵**: 完整覆盖空态/加载态/正常态/错误态
- **反AI味检查**: 针对 8 大问题逐一审查
- **全英文 Design Prompt**: 可直接复制到 AI 设计工具

### 页面优先级

```
P0: 首页场景教练 + 评估结果页     (核心闭环, 最高频)
P1: 我的 (个人中心) + 匹配报告页   (高频, 品牌定调)
P2: 工具箱                       (辅助, 较低频)
```

评估页和邀请落地页为功能型页面，按需设计。

---

### 页面 P0-1: 首页 -- 场景教练

#### 闭环位置: 训练层 (Discover → **Train** → Evolve)
用户已完成风格探索 (Discover)，进入日常训练 (Train)。每次回来，都是一次"看见自己"的练习。

#### 用户情感状态
- **打开时**: 轻微的期待 + 好奇 -- "今天会遇到什么场景？"
- **选择时**: 自我审视 -- "我确实会这样做..."
- **看到反馈时**: 被理解的惊喜 -- "AI 居然说中了"
- **收藏时**: 收获感 -- "这个方法我要记住"

#### 核心操作视觉层级
```
一级 (最突显): 场景内容区 -- 标题 + 选项
二级 (自然注意): AI 反馈区 -- 一句洞察 + 手风琴详情
三级 (辅助操作): 换场景 + 查看策略 + 邀请入口
```

#### 页面特有色彩叙事
- 未测评用户: 使用品牌默认 Indigo (#4A6CF7) 色系
- 已测评用户: 场景卡片顶部 4rpx 渐变线使用用户风格色
- AI 反馈四模块: 分析(Orange #F97316) + 替代(Indigo #4A6CF7) + 风格观察(用户风格色) + 挑战(Teal #10B981)

#### 记忆点
**"镜子时刻"**: 用户选择选项后, 未选中的选项淡出 (opacity→0.3), 选中的选项亮起, 左侧浮现一条 3rpx 的风格色竖线 -- 然后反馈卡片从下方滑入, 顶部一句话洞察以"你习惯..."开头。这个从"选择"到"被反射"的 0.6 秒过渡是此页面最重要的品牌体验。

#### 上下游连贯性
- **从评估结果页来** (首次测评后): 结果页 CTA "试试你的风格在真实场景中表现如何" 直接跳转此处, 此时场景卡片顶部显示风格色渐变, 让用户感知到"测评结果在这里被用上了"
- **到工具箱去**: AI 反馈中的"收藏这个策略"收藏后, 策略自动出现在工具箱
- **到邀请落地页去**: 顶部邀请入口可跳转

#### 状态矩阵

| 状态 | 条件 | 视觉 |
|------|------|------|
| 未测评引导 | `hasAssessment=false` | Entry 卡 + 插画 + "发现你的育儿风格" CTA |
| 场景加载中 | 获取今日场景 | 场景卡片 skeleton (标题+3条选项骨架) |
| 场景已就绪 | 场景已加载 | 完整场景卡片 + 可点击选项 |
| 选项已选择 | 用户点击选项 | 选中项高亮 + 其余淡出 + 反馈区滑入 |
| 反馈加载中 | AI 生成中 | 反馈卡片 shimmer + 底部脉冲点 |
| 反馈已完成 | AI 返回 | 一句洞察 + 手风琴四层详情 |
| 换场景受限 | `dailyRefreshLeft=0` | 换场景按钮置灰 |
| 网络错误 | 请求失败 | Toast + 场景卡片保留上次数据 |

#### 反AI味检查

| 问题 | 本页解法 |
|------|---------|
| Emoji 滥用 | 场景标题/分类标签用 T2 线性图标, 反馈模块用 T1 风格图形, 心情表达用 T3 插画 |
| 卡片同质化 | 场景卡片 (Info 变体) vs 反馈卡片 (Feedback) vs 引导卡片 (Entry) -- 三种截然不同 |
| 色彩单调 | 四模块四色竖线, 场景分类色, 风格色渐变线 |
| 排版缺节奏 | 场景标题 H2(32rpx/700) vs 选项 Body-L(28rpx/500) vs 一句洞察 Body-L(28rpx/600) 色不同 |
| 空间缺意图 | 场景区→反馈区 32rpx 分组间距; 反馈内模块间 1rpx 分割线, 模块间 0 间距 (紧密关联) |
| 微交互缺失 | 选项选中过渡 0.15s + 未选中淡出 0.25s + 反馈卡片 slideUp 0.45s |
| 装饰缺失 | 反馈卡片左上角品牌同心圆光斑; 场景卡片顶部风格色渐变线 |
| 渐变单一 | 页面背景用径向三层; 反馈卡片用 155deg 暖白渐变; 风格线用用户风格色渐变 |

#### 全英文 Design Prompt

```
Design a WeChat Mini Program home page for "ParentType" -- the daily "Scene Coach." Design width: 375pt. This is the TRAINING layer of the product: users have discovered their parenting style, now they practice self-awareness daily.

EMOTIONAL STATE: Mild anticipation, self-reflection, "I feel seen" surprise moment.

VISUAL IDENTITY: A mirror, not a judge. Soft, reflective, warm-professional. Glassmorphism headers, radial gradient atmosphere, color-coded insight sections.

CRITICAL "MIRROR MOMENT": When the user taps an option, the unselected options fade to 30% opacity over 0.25s. A 3rpx accent bar in the user's style color appears on the left of the selected option. Then a feedback card slides up from below (translateY 30rpx→0, opacity 0→1, 0.45s cubic-bezier(0.16,1,0.3,1)) with a one-liner insight starting with "You tend to..." -- this 0.6s transition IS the brand experience.

LAYOUT (top to bottom, 32rpx horizontal padding):
1. Header (44rpt): Frosted glass (backdrop-filter: blur(20px), bg: rgba(248,250,252,0.85)). Left: brand wordmark "父母型格" (30rpx, 700, #4A6CF7). Right: small invite-code icon (T2, 24pt, outlined circular button).

TWO MAIN STATES:

STATE A -- NO ASSESSMENT YET:
Entry Card (Type 入口): bg linear-gradient(160deg, #FFFFFF, #EDF1FF), border 1rpx dashed #B1C0FF, border-radius 20rpx, shadow 0 4px 20px rgba(74,108,247,0.12), padding 60rpx 40rpx. Centered. Brand geometric pattern (concentric circles + light beam) in top-right at 15% opacity. Abstract mirror illustration (T3, 100rpx). Headline: "发现你的育儿风格" (32rpx, 700, #0F172A). Subtitle: "完成 2 分钟的风格探索后，AI 将为你定制每日场景训练" (28rpx, 400, #475569). Pill button: "开始探索" (96rpx, full-width, gradient #4A6CF7→#6B8AFF, white 32rpx 700, border-radius 48rpx, shadow 0 6px 24px rgba(74,108,247,0.35)).

STATE B -- DAILY SCENE COACH:
2. Scene Card (Info variant with style accent):
   - Top: 4rpx gradient bar in the user's style color (e.g., #FF8C69→#FF6B8A if Warm Guide).
   - Body: bg linear-gradient(170deg, #FFFFFF, #FAFBFF), border-radius 20rpx, shadow 0 2px 16px rgba(15,23,42,0.06) + 0 0 0 1px rgba(226,232,240,0.8), padding 40rpx 32rpx 32rpx.
   - Badge row: "今日场景" (bg #EDF1FF, text #4A6CF7, 22rpx 600) + category tag (bg #F1F5F9, text #475569, 22rpx 600, with T2 icon colored per the 7-category palette in section 3.2).
   - Scene title: 32rpx, 700, #0F172A, line-height 1.4, margin-top 20rpx.
   - Scene description: 28rpx, 400, #475569, line-height 1.65.
   - Three options (vertical, gap 16rpx, margin-top 32rpx):
     - Default: bg #F8FAFC, border 2rpx #E2E8F0, border-radius 16rpx, padding 24rpx 20rpx, min-height 88rpx. Layout: [Circle A/B/C 40rpx, bg #EDF1FF, text #3451D1 24rpx 700] + [Option text 28rpx 500 #0F172A].
     - Selected: border becomes style-color, bg becomes style-50. Label circle becomes solid style-primary with white text. Non-selected fade to opacity 0.3 over 0.25s.
   - Refresh link: "换一个" (24rpx, #94A3B8) + remaining count. Top-right of card.

3. AI Feedback Area (appears after selection, Feedback Card):
   - Top one-liner: padding 28rpx 32rpx. Decorative left quote glyph (T1). Text: 28rpx, 600, style-dark color. Right: "展开更多 ▼" toggle (24rpx, #94A3B8).
   - Accordion (expands on tap, arrow rotates 0→180deg, 0.25s):
     a) 情景分析: 4rpx left bar #F97316. Title 28rpx 600. Body 28rpx 400 #475569, line-height 1.7.
     b) 换个方式试试: 4rpx left bar #4A6CF7.
     c) 风格观察: 4rpx left bar in user style color.
     d) 本周小挑战: 4rpx left bar #10B981.
   - Collect button: 64rpx height, border 1rpx #E2E8F0, border-radius 32rpx. When collected: bg #FFFBEB, border #F59E0B. Heart icon (T2) transition: outline→solid, scale 0.8→1.05→1, 0.4s spring.

4. Action Buttons (below feedback, gap 16rpx):
   - "换个场景": full-width, 88rpx, transparent + 2rpx #4A6CF7 border, text #4A6CF7 30rpx 600.
   - "查看我的策略": full-width, 88rpx, gradient #4A6CF7→#6B8AFF, white 30rpx 600, shadow-glow, border-radius 44rpx.

BACKGROUND: Three-layer radial gradient (see 3.5). For assessed users, third layer uses style color at 5% opacity.

INTERACTIONS: Option tap→highlight 0.15s + others dim 0.25s. After 400ms, feedback card slideUp 0.45s. Accordion arrow rotate 0.25s. Module stagger-entry at 0.08s each.

ICONS: T2 linear icons for category/scene tags. T3 abstract illustrations for empty states. T2 heart icon for collect. ZERO emoji in UI chrome.

DO NOT USE: emoji icons anywhere in functional UI, same card style for scene card vs feedback card, red/green correct/wrong indicators, flat #F8FAFC background, 135deg-only gradients.
```

---

### 页面 P0-2: 评估结果页 -- 风格画像结果

#### 闭环位置: 发现层 (Discover → Train → Evolve)
用户从"不知道自己是什么风格"到"看见自己的风格"。这是整个产品的"揭晓时刻", 也是从发现层进入训练层的转折点。

#### 用户情感状态
- **揭晓瞬间**: "原来我是这种风格!" -- 被看穿的惊喜 + 认同感 + 分享冲动
- **阅读描述时**: "说到我心坎里了" -- 被理解的温暖
- **看到建议时**: "嗯, 这个可以试试" -- 被赋能的方向感
- **看到 CTA 时**: "然后呢? 给我看看" -- 继续探索的好奇

#### 核心操作视觉层级
```
一级 (视觉重心): 主型 Hero 大卡 -- 88rpx 风格插画 + 44rpx 风格名称 + 描述
二级 (自然视线): 沟通建议列表 -- 3-4 条具体可操作建议
三级 (行动): CTA 按钮组 -- 场景教练(主) > 邀请伴侣(次) > 分享(弱)
```

#### 页面特有色彩叙事
- 此页面是**风格色彩叙事的最强表达**。Hero 卡片的顶部渐变条、插画色调、tagline 颜色、主 CTA 渐变全部使用用户专属风格色
- 5 种风格, 5 种完全不同的页面视觉体验
- 副型 (如有) 使用副型风格色 + 50 tint 背景, 是对比也是补充

#### 记忆点
**"揭晓时刻"动画**: 页面入场时, Hero 卡片从缩放模糊到清晰的过程: scale(0.94)→scale(1) + opacity(0)→opacity(1), 持续 0.5s。然后风格插画开始柔和的呼吸动画 (scale 1→1.03, 4s)。这个"聚焦变清晰"的体验模拟了"镜子对焦"的瞬间 -- 品牌核心理念的终极可视化。

#### 上下游连贯性
- **从评估页来**: 评估页最后一道题提交后, 提交按钮变为 loading, 然后页面 transition 到此。Hero 卡片与评估页最后一题卡片在宽度和圆角上保持一致, 形成视觉连续性。
- **到首页去**: 主 CTA "试试你的风格在真实场景中表现如何" 跳转首页, 首页场景卡片顶部会出现相同风格色渐变线, 让用户感知到"测评结果在训练中在工作"。
- **到邀请落地页去**: 次 CTA "邀请伴侣测一测" 生成邀请码, 分享给对方。

#### 状态矩阵

| 状态 | 条件 | 视觉 |
|------|------|------|
| 加载中 | 获取评估结果 | Hero 卡 skeleton (大渐变条 + 标题骨架 + 描述骨架) |
| 首次评估 | `assessmentCount=1` | 完整内容 + 不显示反向引流区域 |
| 复测 | `assessmentCount>1` | 完整内容 + 显示反向引流区域 (可以跳转家晤) |
| 有副型 | `secondaryStyle != null` | 显示副型提示卡片 |
| 无副型 | `secondaryStyle = null` | 隐藏副型提示卡片 |

#### 反AI味检查

| 问题 | 本页解法 |
|------|---------|
| Emoji 滥用 | 风格插画是 T1 原创 SVG (非 Emoji), 建议编号用 T2 圆形数字 |
| 卡片同质化 | Hero 卡 (Primary Action) vs 建议卡 (Info 变体) vs 副型卡 (Entry 变体) |
| 色彩单调 | 5 种风格 5 种完整视觉体验, 同页面内有主色+副色 (如有副型) |
| 排版缺节奏 | 44rpx/700 vs 28rpx/600 vs 28rpx/400 vs 20rpx/400 -- 跨越 3 个层级 |
| 空间缺意图 | Hero→副型 16rpx (相关), 副型→建议 32rpx (分组), 建议→CTA 60rpx (换区) |
| 微交互缺失 | fadeInScale 入场 0.5s + 插画 breathe 4s 循环 + 建议 stagger 入场 |
| 装饰缺失 | Hero 卡右上角品牌同心圆 + 光束; 5 种风格有 5 种不同纹理 |
| 渐变单一 | Hero 卡渐变 160deg 三色标 + 径向光斑叠加 |

#### 全英文 Design Prompt

```
Design a WeChat Mini Program assessment result page for "ParentType" -- the "REVEAL MOMENT" where users discover their parenting style. Design width: 375pt. This is the DISCOVERY layer's climax and the bridge to the TRAINING layer.

EMOTIONAL STATE: "I've been seen!" -- surprised recognition, warmth of being understood, empowered with new self-knowledge, impulse to share.

CRITICAL "MIRROR FOCUS" MOMENT: The Hero card enters with fadeInScale (opacity 0→1 + scale 0.94→1, 0.5s cubic-bezier(0.16,1,0.3,1)). The style illustration then breathes subtly (scale 1→1.03, 4s cycle). This "snapping into focus" experience is the ultimate visualization of the brand concept -- a mirror coming into clarity.

PAGE USES 5 COMPLETELY DIFFERENT COLOR SYSTEMS depending on user's style. Design for your chosen example style, but note the system:

Warm Guide → Coral (#FF8C69→#FF6B8A), Round light spots texture
Rule Steer → Indigo (#4A6CF7→#6366F1→#6B8AFF), Geometric grid texture
Free Sun → Amber (#F59E0B→#FBBF24→#FDE68A), Radiating rays texture
Easy Release → Teal (#10B981→#34D399→#6EE7B7), Water ripple texture
Flex Switch → Violet (#8B5CF6→#A78BFA→#C4B5FD), Interwoven gradient texture

LAYOUT (32rpx horizontal padding, 40rpx top):

3. MAIN STYLE HERO (Primary Action Card):
   - Top gradient bar: 60rpx height, style gradient (160deg, 3 color stops).
   - Brand geometric pattern (concentric circles + light beam) in top-right corner at 12% opacity in style color.
   - Body: bg linear-gradient(160deg, #FFFFFF, style-50), border-radius 24rpx, shadow 0 4px 24px rgba(15,23,42,0.08), padding 48rpx 36rpx 40rpx. Text-align: center.
   - Style abstract illustration (T1, 88rpx x 88rpx, centered). This is an original SVG abstract shape -- NOT an emoji. For Warm Guide: soft overlapping circles with warm glow. For Rule Steer: structured geometric diamond. For Free Sun: radiating curved rays. For Easy Release: concentric ripples. For Flex Switch: interwoven gradient ribbons.
   - Style name: e.g. "温暖引路型" (44rpx, weight 800, #0F172A). Margin-top 24rpx.
   - Tagline: e.g. "用共情引导, 用理解搭建" (28rpx, weight 600, style-primary color). Margin-top 8rpx.
   - Description: 28rpx, weight 400, #475569, line-height 1.8, text-align left, margin-top 24rpx. 3-4 sentences explaining the style.

4. SECONDARY STYLE HINT (if user has secondary style, Entry Card variant):
   - bg style-secondary-50, border-radius 16rpx, padding 18rpx 24rpx, centered. Margin-top 16rpx (closely related to Hero).
   - "你身上还有几分「规则掌舵型」的影子" (24rpx, 400, style-secondary-dark).
   - Uses the SECONDARY style's color, creating a two-color conversation on this page.

5. COMMUNICATION TIPS (Info Card variant):
   - Section label: "可以试试的沟通方式" (24rpx, weight 700, #4A6CF7, letter-spacing 1rpx) with 4rpx x 20rpx left accent bar in style color. Margin-top 32rpx (new section), margin-bottom 16rpx.
   - 3-4 tip items, gap 16rpx:
     Each: bg #FFFFFF, border-radius 16rpx, border-left 4rpx solid style-primary, shadow 0 1px 4px rgba(15,23,42,0.06), padding 20rpx 24rpx.
     Layout: [Number circle 36rpx, bg style-100, text style-dark, 22rpx 700] + [Tip text 28rpx 400 #0F172A, line-height 1.7].
     Items enter with stagger (0.1s delay each, fadeInUp 0.4s).

6. CTA SECTION (margin-top 60rpx -- major section change, gap 20rpx):
   - Primary CTA: "试试你的风格在真实场景中表现如何 →" -- full-width 96rpx height, style gradient background, white text 30rpx 700, border-radius 48rpx, shadow in style color at 35% opacity. This is the bridge to the TRAINING layer.
   - Secondary CTA: "邀请伴侣测一测" -- full-width 88rpx, transparent bg, 2rpx border style-primary, text style-primary 30rpx 600.
   - Share button: "分享给好友，一起测一测" -- full-width 88rpx, transparent, 2rpx #4A6CF7 border, text #4A6CF7 30rpx 600.
   - Retest link: "重新测一测" (24rpx, #94A3B8, underlined, centered, margin-top 28rpx).

7. CROSS-LINK (only for re-testers, assessmentCount > 1):
   - "基于你的风格，获得每日育儿建议 →" -- bg linear-gradient(135deg, #F8FAFF, #F0F3FF), padding 16rpx 24rpx, border-radius 12rpx, text 26rpx #4A6CF7, margin-top 24rpx.

8. DISCLAIMER (margin-top 60rpx):
   - "以上内容基于 Baumrind 教养理论...仅供参考，非专业心理评估。" (20rpx, 400, #CBD5E1, centered text). Deliberately low-contrast and small.

BACKGROUND: Three-layer radial gradient. Third layer uses user's style color at 5% opacity.

INTERACTIONS:
- Hero card: fadeInScale 0.5s cubic-bezier(0.16,1,0.3,1).
- Style illustration: breathe animation (scale 1→1.03, 4s ease-in-out loop).
- Tip items: stagger fadeInUp, each 0.1s delayed.
- CTAs: fadeInUp at 0.8s delay.
- Buttons: scale(0.96) + opacity(0.9) on press, 0.15s.

VISUAL CONTINUITY: Hero card width and border-radius match the assessment page's question card. The style gradient bar on top previews the same gradient that will appear on the home page's scene card.

DO NOT USE: score numbers or percentages; radar/bar/pie charts; diagnostic labels ("あなたはX型です"); red/orange for "warning" -- use amber; emojis for style icons; flat single-color backgrounds; uniform card shapes.
```

---

### 页面 P1-1: 我的 -- 个人中心

#### 闭环位置: 进化层 (Discover → Train → **Evolve**)
"我的"页面是用户的风格成长档案。用户在此查看风格画像、伴侣匹配状态、训练统计、管理个人设置。这是"回头看自己"的地方。

#### 用户情感状态
- **打开时**: 归属感 -- "这是我的空间"
- **看风格卡片时**: 认同感 -- "这就是我"
- **看数据统计时**: 成就感 -- "我已经走了这么远"
- **看伴侣状态时**: 连接感 -- "我们在一起成长"

#### 核心操作视觉层级
```
一级 (顶部视觉重心): 个人信息卡片 -- 头像 + 昵称 + Slogan
二级 (身份标识): 风格画像卡片 -- 风格类型 + 查看完整报告
三级 (关系与数据): 伴侣匹配卡片 + 统计三栏
四级 (辅助功能): 联系客服 + 关于
```

#### 页面特有色彩叙事
- 个人信息卡: 使用品牌 gradient-sunset `160deg, #4A6CF7 → #6366F1 → #818CF8`, 不随风格变化 (这是"父母型格"品牌本身的颜色)
- 风格画像卡 (已测评): 根据用户风格类型动态切换色彩
- 风格画像卡 (未测评): 品牌 Indigo 引导色
- 伴侣匹配: 已匹配时显示双方风格色 tag

#### 记忆点
**"我的空间"仪式感**: 个人信息卡片使用玻璃态头像 (`rgba(255,255,255,0.25)` + `backdrop-filter: blur(2px)`), 在深蓝紫渐变背景上呈现半透明质感。头像带着微弱的呼吸动画 (4s 周期), 整个卡片像一个发光的个人名片。这是用户每次打开 App 都会看到的"我的专属区域"。

#### 上下游连贯性
- **所有页面都可以回到这里**: 这是 TabBar 的一级页面
- **到评估结果页去**: 点击风格画像卡 → 跳转评估结果
- **到匹配报告页去**: 伴侣已匹配 → 查看匹配报告
- **到邀请落地页去**: 伴侣未邀请 → 生成邀请码, 引导对方进入

#### 状态矩阵

| 状态 | 条件 | 视觉 |
|------|------|------|
| 加载中 | 获取用户数据 | 个人信息卡 + 风格卡 skeleton |
| 头像未设置 | 无头像 | 默认风格抽象插画 (T1) |
| 风格已测评 | 有评估结果 | 风格卡显示专属色 + 完整信息 |
| 风格未测评 | 无评估结果 | Entry 引导卡片 + "花 2 分钟..." |
| 伴侣已匹配 | `matchStatus=matched` | 双方风格 tag + 查看报告 |
| 伴侣收到邀请 | `matchStatus=pending_received` | 暖色提示 + 操作按钮 |
| 伴侣已发出邀请 | `matchStatus=pending_sent` | 等待态 |
| 伴侣未邀请 | `matchStatus=none` | CTA 按钮 |

#### 反AI味检查

| 问题 | 本页解法 |
|------|---------|
| Emoji 滥用 | 风格 icon 用 T1 SVG, 菜单 icon 用 T2 线性 |
| 卡片同质化 | 个人信息卡 (Primary Action) vs 风格卡 (Info/Entry) vs 伴侣卡 (Info) vs 统计行 -- 各不相同 |
| 色彩单调 | 品牌蓝渐变 + 用户风格色 + 伴侣风格色 + 7 种分类色的统计数 |
| 排版缺节奏 | 44rpx 统计数字 vs 28rpx 菜单 vs 22rpx 标签 -- 清晰三层 |
| 空间缺意图 | 个人信息→风格卡 24rpx, 风格卡→伴侣 24rpx, 伴侣→统计 24rpx (同层), 统计→菜单 32rpx (不同功能区) |
| 微交互缺失 | 统计数字 count-up 动画, 风格卡色条切换 |
| 装饰缺失 | 个人信息卡右上角品牌光斑 + 左下角小光斑 |
| 渐变单一 | gradient-sunset 三色标 160deg + 玻璃态叠加 |

#### 全英文 Design Prompt

```
Design a WeChat Mini Program "My Profile" page for "ParentType" -- the user's personal sanctuary and growth archive. Design width: 375pt. This is the EVOLVE layer: users come here to see their style, stats, and partner status.

EMOTIONAL STATE: Belonging ("this is my space"), identity ("this IS me"), pride ("I've come this far"), connection ("we grow together").

CRITICAL MEMORY POINT: The personal info card uses a deep brand gradient (gradient-sunset: 160deg, #4A6CF7→#6366F1→#818CF8) with a glassmorphism avatar (bg rgba(255,255,255,0.25) + backdrop-filter blur(2px), border 2rpx rgba(255,255,255,0.35)). The avatar breathes subtly (scale 1→1.03, 4s). Brand geometric pattern (concentric circles + light beam) in top-right at 8% white opacity. This card feels like a glowing personal ID card -- the user's "home" in the app.

LAYOUT (32rpx horizontal padding, 40rpx top):

2. PERSONAL INFO CARD:
   - Background: gradient-sunset (160deg, #4A6CF7 0%, #6366F1 40%, #818CF8 100%).
   - Border-radius: 24rpx. Min-height: 280rpx. Padding: 48rpx 32rpx 36rpx. Centered.
   - Decor: 120pt circular glow rgba(255,255,255,0.08) top-right. Smaller one bottom-left. Brand pattern at top-right.
   - Avatar: 140rpx circle with glassmorphism (see above). Shows user photo or T1 abstract style illustration (NOT emoji).
   - Nickname: 36rpx, 700, #FFFFFF. Editable (✎ icon, 0.5 opacity). Margin-top 20rpx.
   - Tagline: "懂你，不定义你" (24rpx, 400, rgba(255,255,255,0.75)). Margin-top 8rpx.

3. STYLE PROFILE CARD (margin-top 24rpx):
   - HAS ASSESSMENT: Info card with 60rpx top gradient bar in user's style color (opacity 0.4). bg #FFFFFF, border-radius 20rpx, shadow-card, padding 32rpx. Left: T1 style illustration (48rpx, colored per style). Center: "你的育儿风格" (22rpx #94A3B8) + style name (30rpx 600 #0F172A) + tagline (24rpx 400 #475569). Right: › arrow. Entire card tappable → assessment result.
   - NO ASSESSMENT: Entry card. Border 1rpx dashed #B1C0FF, bg linear-gradient(160deg, #FFFFFF, #EDF1FF). Text "认识一下你的育儿风格" + "花 2 分钟，让 AI 的建议更懂你" (28rpx 400 #475569). CTA arrow.

4. PARTNER MATCH CARD (margin-top 24rpx):
   - Title row: T2 couple icon (24pt, #475569) + "伴侣匹配" (28rpx 600 #0F172A). Padding 0 4rpx.
   - Card: bg #FFFFFF, border-radius 20rpx, shadow-card, padding 28rpx. Margin-top 12rpx.
   - FOUR STATES (conditional rendering):
     a) MATCHED: Two style tag pills with × separator. "你" tag (padding 8rpx 24rpx, bg style-user-50, text style-user, 26rpx 600). × (28rpx #CCC). "伴侣" tag (padding 8rpx 24rpx, bg style-partner-50, text style-partner, 26rpx 600). Below: "查看匹配报告 →" (28rpx 600 #4A6CF7, margin-top 16rpx).
     b) RECEIVED INVITE: Amber hint area (bg #FFFBEB, border-radius 12rpx, padding 20rpx). T2 mail icon + "伴侣邀请你进行风格匹配" (28rpx 500). Two buttons: "开始评估" (primary gradient) + "忽略" (text link 26rpx #94A3B8).
     c) INVITE SENT: Neutral. "已发送邀请，等待伴侣完成评估" (28rpx #475569). "再次邀请" link (26rpx #4A6CF7).
     d) NOT INVITED: "邀请伴侣测一测" (full-width, 88rpx, outline button: 2rpx #4A6CF7 border, text #4A6CF7 30rpx 600).

5. STATS ROW (margin-top 24rpx):
   - bg #FFFFFF, border-radius 20rpx, shadow-card. Height 120rpx. Flex row, equal columns.
   - Columns separated by 1rpx #F1F5F9 vertical dividers.
   - Each: centered. Number (44rpx, 800, #0F172A, tabular figures -- monospace alignment) on top. Label (22rpx, 400, #94A3B8) below. Gap 4rpx.
   - Three columns: "本周训练" / "累计收藏" / "已尝试场景".
   - Numbers animate with count-up effect on page load (0.8s ease-out).

6. MENU (margin-top 32rpx -- different functional area):
   - bg #FFFFFF, border-radius 20rpx, shadow-card.
   - Two items, each 96rpx height, padding 0 28rpx:
     a) "联系客服": T2 chat icon (24pt container) + text (30rpx 500 #0F172A) + › arrow. Divider (1rpx #F1F5F9) below.
     b) "关于父母型格": T2 info icon + text + ›.
   - Press: bg transitions to #F1F5F9, 0.15s.

BACKGROUND: Three-layer radial gradient (see 3.5).

VISUAL CONTINUITY: Same 32rpx padding as home page. Same border-radius (20-24rpx) language. Style card gradient bar previews the same gradient seen on home page scene card.

INTERACTIONS: Stats count-up animation. Style card tap → result page with shared element (style color). Avatar press → scale(0.95), 0.15s.

DO NOT USE: emoji icons; flat single-color backgrounds; cards with identical visual treatment; menus without breathing space; generic settings-page aesthetic.
```

---

### 页面 P1-2: 匹配报告页 -- 双人兼容性报告

#### 闭环位置: 进化层 (Discover → Train → **Evolve**)
用户在完成评估（或伴侣完成评估）后，查看双方的风格匹配分析。这是"关系洞察"的交付页面。

#### 用户情感状态
- **看到双方风格并排**: "原来你是这样的" -- 理解对方
- **看到互补区**: "这个角度我没想过" -- 新的认知
- **看到注意区**: "确实, 我们这里容易吵" -- 共鸣
- **看完报告**: "我们各有特点, 但可以一起走" -- 被赋能的连接感

#### 记忆点
**"风格对话"并排视觉**: 报告顶部双方风格 tag 并排展示, "你"的 tag 使用用户风格色, "伴侣"的 tag 使用伴侣风格色, 中间用 "×" 连接 (不是 "+" 或 "&", "×" 表示的是相互作用而非简单相加)。两色 tag 的颜色对比本身就是"你们是不同的, 但这没关系"的视觉隐喻。

#### 反AI味检查
参见全英文 Prompt (直接覆盖所有 8 点)。

#### 全英文 Design Prompt

```
Design a WeChat Mini Program match/compatibility report page for "ParentType". Design width: 375pt. This is an AI-generated analysis showing how two partners' parenting styles interact.

EMOTIONAL STATE: Understanding ("so THAT'S your style"), new perspective ("I never thought of it this way"), resonance ("yes, we DO clash here"), empowered connection ("we're different but we can grow together").

CRITICAL MEMORY POINT: The "Style Dialogue" header: two style tags placed side by side with a "×" (multiplication sign, not + or &) between them. The "×" represents interaction, not addition. Your tag uses YOUR style color. Partner's tag uses PARTNER's style color. The visual contrast between the two colors IS the metaphor: "You are different. That's OK."

LAYOUT (32rpx horizontal padding, 40rpx top):

2. REPORT HEADER:
   - T1 abstract illustration (72rpx, indigo tones) representing connection between two styles. Centered.
   - Title: "你们的匹配报告" (40rpx, 700, #0F172A). Margin-top 16rpx.
   - Style tag row (margin-top 20rpx, centered, gap 16rpx):
     - "你：温暖引路型": padding 8rpx 24rpx, bg style-user-50, text style-user, border-radius 8rpx, 26rpx 600.
     - "×": 28rpx, #CCC, weight 300. NOT "+".
     - "伴侣：规则掌舵型": padding 8rpx 24rpx, bg style-partner-50, text style-partner, border-radius 8rpx, 26rpx 600.
   - Margin-bottom 40rpx.

3. THREE ANALYSIS SECTIONS (stacked, gap 16rpx):
   Each: bg #FFFFFF, border-radius 16rpx, shadow 0 2px 12px rgba(0,0,0,0.04), padding 28rpx, with 6rpx left accent border of the section's semantic color. Sections enter with stagger (0.15s delay each, slideUp 0.4s).

   a) COMPLEMENTARY ZONE (left accent: 6rpx #10B981):
      - Header: [8rpx #10B981 dot] + "✅ 互补区" (30rpx, 600, #0F172A). Margin-bottom 14rpx.
      - Body: 28rpx, 400, #475569, line-height 1.85. 2-3 paragraphs.
      - Green = positive framing. Content about how styles naturally complement.

   b) ATTENTION ZONE (left accent: 6rpx #F59E0B):
      - Header: [8rpx #F59E0B dot] + "⚠️ 注意区" (30rpx, 600, #0F172A).
      - Body: Same text specs. AMBER, not red. This is "pay attention to" not "danger zone."
      - Content about potential friction points.

   c) AI ADVICE (left accent: 6rpx #4A6CF7):
      - Header: [8rpx #4A6CF7 dot] + "💡 AI 建议" (30rpx, 600, #0F172A).
      - Body: Same text specs. Numbered suggestions (1. 2. 3.)
      - Indigo = constructive, forward-looking.

4. ACTION BUTTONS (flex row, gap 16rpx, margin-top 32rpx):
   - "💾 保存报告": flex 1, 88rpx, bg #FFFFFF, border 2rpx #E2E8F0, text #475569 28rpx, border-radius 44rpx. T2 save icon.
   - "📤 分享给对方": flex 1, 88rpx, bg #4A6CF7, text #FFF 28rpx 600, border-radius 44rpx. T2 share icon.
   - Both use T2 icons, NOT emoji.

5. DISCLAIMER (margin-top 60rpx):
   - "以上内容基于你们的评估结果生成，仅供参考和交流。" (22rpx, #CBD5E1, centered).

LOADING: Centered three-dot pulse + "正在生成匹配报告..." (28rpx #94A3B8). T2 loading indicator.

EMPTY: Centered T3 illustration (abstract two-figure shape) + "暂无匹配报告" + "你和伴侣都完成评估后才能查看匹配报告" + "返回首页" outline button.

BACKGROUND: Three-layer radial gradient.

DO NOT USE: compatibility percentage scores; "match score: 85%"; red danger indicators for attention zone; language frameing one style as better/worse; complex charts or graphs; emoji icons.
```

---

### 页面 P2: 工具箱 -- 我的策略 + 风格日记

#### 闭环位置: 进化层 (Discover → Train → **Evolve**)
用户保存的 AI 策略和 AI 生成的风格日记汇总。这是"回头看自己的积累"的地方。

#### 用户情感状态
- **打开策略 Tab**: 翻阅感 -- "这些都是我收集的好方法"
- **打开日记 Tab**: 时间感 -- "一周过去了, 我有什么变化"
- **空态时**: 引导性期待 -- "多训练几次就有了"

#### 记忆点
**"翻阅日记本"的触感**: 策略卡片使用略微暖色调的纸张质感背景 (`linear-gradient(155deg, #FFFFFF, #FFFCF7)`), 左侧 4rpx 竖线标记, 展开详情时手风琴动画模拟"翻开书页"的感觉。分类 chips 使用 7 种场景分类色, 视觉上像标签贴纸。

#### 全英文 Design Prompt

```
Design a WeChat Mini Program "Toolbox" page for "ParentType" -- a dual-tab archive of collected strategies and style diaries. Design width: 375pt. This is the EVOLVE layer: users browse their accumulated growth artifacts.

EMOTIONAL STATE: Browsing a personal collection ("I saved these gems"), time-awareness ("a week passed, what changed?"), guided anticipation ("keep training and this will fill up").

CRITICAL MEMORY POINT: "Flipping through a journal" tactility. Strategy cards use warm paper-like gradients (linear-gradient(155deg, #FFFFFF, #FFFCF7)), with 4rpx left accent bars. The accordion expand mimics opening a folded page. Category chips use the 7 category colors like sticky-note tabs. Empty state shows an example card -- not "nothing here" but "here's what this COULD look like."

LAYOUT:
1. Header (44pt): Frosted glass, title "工具箱" (34rpx, 700, #0F172A).
2. Tab switcher (88rpx): Two equal tabs -- "我的策略" (with count badge) + "风格日记". Active: text #4A6CF7 weight 600, bottom indicator bar 34rpx×4rpx #4A6CF7 sliding with 0.3s cubic-bezier(0.4,0,0.2,1). Inactive: text #94A3B8 weight 400.
3. Content area (32rpx padding).

TAB 1 -- MY STRATEGIES:
- Category filter chips (horizontal scroll, gap 12rpx, padding-bottom 24rpx):
  Each: height 56rpx, padding 0 24rpx, border-radius 28rpx, font 24rpx 500.
  Default: bg #F1F5F9 text #475569. Active: bg [category-50] text [category-dark].
  7 categories each use their exclusive color (see 3.2).
  Show count: "全部(12)" "情绪管理(4)" etc.

- Strategy cards (Info Card, gap 16rpx):
  - bg linear-gradient(155deg, #FFFFFF, #FFFCF7), border-radius 20rpx, shadow 0 1px 4px rgba(15,23,42,0.06), padding 28rpx.
  - Header: [56rpx rounded container with T2 category icon in category color] + [Title 30rpx 600 #0F172A] + [expand arrow ▼].
  - Meta: category label + "收藏于" date, both 22rpx 400 #94A3B8.
  - Expanded accordion: same 4-section structure as home page AI feedback. Arrow rotates 180deg, 0.25s. Details use 26rpx font (slightly smaller than home page).
  - "标记已尝试" toggle: default outline circle + text #94A3B8; tried = solid #10B981 checkmark, 0.25s transition.

- EMPTY STATE (no strategies):
  Example card with dashed border. "完成场景训练并收藏策略后，好的方法会自动汇集到这里" (28rpx). "去首页看看 →" link.

TAB 2 -- STYLE DIARY:
- Diary cards (Info Card variant, gap 16rpx):
  - bg linear-gradient(155deg, #FFFFFF, #FFFBFA), padding 32rpx 28rpx, border-left 4rpx #4A6CF7.
  - Date: "7月14日 - 7月20日" (24rpx 400 #94A3B8).
  - "风格周报" (30rpx 600 #0F172A).
  - Preview text: 28rpx 400 #475569, line-height 1.7, max 4 lines.
  - Right arrow ›.

- EMPTY: T3 illustration (calendar with subtle style-color glow) + "完成一周训练后，这里会出现你的风格周报" (28rpx #94A3B8). Bottom: crosslink to 家晤 "有具体的育儿困惑？随时问你的专属教练 →" (bg linear-gradient(135deg, #F8FAFF, #F0F3FF), 26rpx #4A6CF7).

BACKGROUND: Three-layer radial gradient.

INTERACTIONS: Tab indicator slides 0.3s ease. Chips bg/color transition 0.2s. Cards expand with accordion 0.35s.

VISUAL CONTINUITY: Same 32rpx padding as all pages. Strategy card structure mirrors AI feedback on home page. Category colors match home page category tags.

DO NOT USE: emoji icons; tabs without sliding indicator; uniform white backgrounds; identical card styling for strategies vs diary entries.
```

---

## 五、补充页面 (按需设计)

### 评估页 (Assessment)

12 题问答页的核心是 **"不制造考试感"**:
- 进度条用圆润短条 + 渐变填充 (不是长条百分比, 那太像考试)
- 选项标签使用字母圆标 (A/B/C/D), 不是数字 (1/2/3/4 像打分)
- 选中后 250ms 自动推进, 减少用户操作摩擦
- 最后一题才显示"查看我的结果"按钮, 此前不暴露提交按钮
- 提示文字 "凭第一感觉选择, 没有对错之分" 确保用户放松

### 邀请落地页 (Invite Landing)

三种状态 (验证中/无效/有效) 各用一张居中卡片表达, 卡片间距页面边缘 60rpx 形成安全感。无效状态使用"破损信封"T3 插画 (灰色调, 不是红色警告), 降低用户挫败感。

---

## 六、交付清单

### 核心页面 (13 张)
1. 首页 -- 未测评引导态
2. 首页 -- 场景卡片 + 选项 (以温暖引路型为例)
3. 首页 -- AI 反馈展开态 (4 层全展开)
4. 评估结果页 -- 温暖引路型 (完整)
5. 评估结果页 -- 规则掌舵型 (展示色彩系统差异)
6. 评估结果页 -- 灵活切换型 (展示第三变体)
7. 我的 -- 已测评 + 已匹配 (完整)
8. 我的 -- 未测评 + 未邀请 (Entry 卡变体)
9. 匹配报告 -- 温暖引路型 × 规则掌舵型
10. 工具箱 -- 我的策略 (有数据 + 一项展开)
11. 工具箱 -- 风格日记 (有数据)
12. 工具箱 -- 空态 (双 Tab 空态并排)
13. 评估页 -- 中间题 (含进度条, 非最后一题)

### 全局组件 (10 张)
14. 设计系统总览 (色彩/字体/阴影/圆角/间距)
15. 5 种卡片类型并排对比
16. 5 种风格专属色板 + 纹理 + 插画
17. 7 种场景分类色板
18. 按钮系统 (主按钮/轮廓/文字 x normal+active+disabled)
19. 选项按钮组 (默认 + 选中 + 禁用)
20. 进度条状态 (0%/25%/50%/75%/100%)
21. Chips (默认 + 多分类激活)
22. T1 品牌标识图标 (5 风格 × 1)
23. T2 功能图标组 (24pt 网格, 20+ 图标)

---

## 七、快速使用

### Figma AI
1. 先输入第三章"全局设计系统"建立 Design Tokens
2. 逐页复制 Section 4 中的 `全英文 Design Prompt` 代码块
3. 每个页面生成 3-5 个 variant
4. 用 Figma Component Properties 建立组件变体

### Midjourney (灵感探索)
```
Mobile UI mockup for a parenting self-discovery app, indigo and coral gradient, glassmorphism header with backdrop-filter blur, soft radial gradient atmosphere on background, 4-section accordion insight card with orange/indigo/teal left accent bars, warm paper-texture scenario card, elegant typography with clear hierarchy, 375pt width --ar 375:812 --style raw --v 6.1
```

### 提示词自查
- [ ] 每个页面都包含具体 Hex 色值
- [ ] 尺寸使用 pt/rpx 明确指定
- [ ] 圆角和阴影有具体数值
- [ ] 字重使用 400/500/600/700/800 精确值
- [ ] 间距按意图分层 (8/16/32/60rpx)
- [ ] 覆盖了空态/加载态/错误态
- [ ] 有 "DO NOT USE" 反例指令
- [ ] 关键交互有 transition 时长和 easing
- [ ] 英文 prompt 可独立使用

---

> **版本**: v3.0 | **日期**: 2026-07-22
> **依据**: 产品经理分析报告 (核心三原则、八大问题、页面优先级、情感状态框架)
> **Scope**: 7 页面 + 全局设计系统 + 5 风格色彩体系 + 3 层图标体系 + 10 全局组件
