<template>
  <view class="page-container">
    <!-- 顶部入口栏：实验室标题 + 策略锦囊入口 -->
    <view class="lab-header">
      <text class="lab-title">风格实验室</text>
      <view class="lab-strategy-entry" @click="showStrategies = true">
        <AppIcon name="star-outline" :size="16" color="#E8815A" />
        <text>我的策略</text>
        <text class="strategy-count" v-if="strategyCount > 0">{{ strategyCount }}</text>
      </view>
    </view>

    <!-- 三个实验 Tab -->
    <view class="tab-bar">
      <view class="tab-item" :class="{ active: activeTab === 'timetravel' }" @click="activeTab = 'timetravel'">
        <AppIcon name="refresh" :size="16" :color="activeTab === 'timetravel' ? '#fff' : '#8B7D6E'" />
        <text>风格穿越</text>
      </view>
      <view class="tab-item" :class="{ active: activeTab === 'oracle' }" @click="activeTab = 'oracle'">
        <AppIcon name="sparkle" :size="16" :color="activeTab === 'oracle' ? '#fff' : '#8B7D6E'" />
        <text>风格预言</text>
      </view>
      <view class="tab-item" :class="{ active: activeTab === 'duet' }" @click="activeTab = 'duet'">
        <AppIcon name="heart-doodle" :size="16" :color="activeTab === 'duet' ? '#fff' : '#8B7D6E'" />
        <text>双人剧场</text>
      </view>
    </view>

    <!-- Tab 内容区 — 统一滚动容器 -->
    <scroll-view scroll-y class="tab-content-scroll" :show-scrollbar="false" v-if="activeTab === 'timetravel' || activeTab === 'oracle' || activeTab === 'duet'">

    <!-- ═══════════════════════════════════════════════ -->
    <!-- 实验一：风格穿越 -->
    <!-- ═══════════════════════════════════════════════ -->
    <template v-if="activeTab === 'timetravel'">
      <!-- 加载骨架 -->
      <view class="lab-skeleton" v-if="timeTravel.loading">
        <view class="skel-card" v-for="i in 3" :key="i">
          <view class="skel-line skel-title"></view>
          <view class="skel-line skel-desc"></view>
        </view>
      </view>

      <!-- 空态：无训练记录 -->
      <view class="lab-empty" v-else-if="timeTravel.scenes.length === 0">
        <view class="empty-icon-box">
          <AppIcon name="refresh" :size="36" color="#8b7d72" />
        </view>
        <text class="empty-title">还没有可以穿越的场景</text>
        <text class="empty-desc">完成至少 1 次场景训练后，来这里看看"如果选了别的选项会怎样"</text>
        <view class="btn-primary empty-action" @click="goToHome">
          <AppIcon name="sparkle" :size="16" color="#fff" />
          <text>去首页训练</text>
        </view>
      </view>

      <!-- 场景列表 + 穿越结果 -->
      <template v-else>
        <!-- 提示文字 -->
        <view class="lab-hint" v-if="!timeTravel.selectedScene">
          <AppIcon name="pencil-doodle" :size="14" color="#8B7D6E" />
          <text>选一个你做过的场景，看看换种风格会怎样</text>
        </view>

        <!-- 历史场景卡片列表 -->
        <view class="lab-scroll" v-if="!timeTravel.selectedScene">
          <view
            v-for="scene in timeTravel.scenes"
            :key="scene.id"
            class="card history-card"
            :class="scene._tilt"
            @click="startTimeTravel(scene)"
          >
            <view class="history-badge" :class="'cat-' + (scene.category || 'general')">
              {{ getCategoryLabel(scene.category) }}
            </view>
            <text class="history-title">{{ scene.scenarioTitle || scene.title }}</text>
            <view class="history-choice">
              <text class="history-choice-label">上次选了：</text>
              <text class="history-choice-text">{{ getOptionLabel(scene.selectedOption) }}</text>
            </view>
            <text class="history-date">{{ formatDate(scene.createdAt) }}</text>
          </view>
        </view>

        <!-- 穿越结果展示 -->
        <view class="timetravel-result" v-if="timeTravel.selectedScene">
          <!-- 返回按钮 -->
          <view class="result-back" @click="timeTravel.selectedScene = null; timeTravel.result = null; timeTravel.error = false">
            <view class="result-back-inner">
              <AppIcon name="chevron-right" :size="16" color="#E8815A" style="transform:rotate(180deg)" />
              <text>换一个场景</text>
            </view>
          </view>

          <!-- 原选择回顾 -->
          <view class="card review-card card-tilt-left">
            <text class="review-label">上一次的你（{{ formatDate(timeTravel.selectedScene.createdAt) }}）</text>
            <text class="review-scene-title">{{ timeTravel.selectedScene.scenarioTitle || timeTravel.selectedScene.title }}</text>
            <view class="review-original-choice">
              <text class="choice-marker">你选了</text>
              <text class="choice-content">{{ getOptionDesc(timeTravel.selectedScene) }}</text>
            </view>
          </view>

          <!-- 换种风格看看 -->
          <view class="card alt-options-card card-tilt-right" v-if="!timeTravel.result && !timeTravel.generating && !timeTravel.error">
            <text class="alt-title">🕳️ 换一种风格试试看？</text>
            <view
              v-for="opt in timeTravel.altOptions"
              :key="opt.index"
              class="alt-option"
              @click="doTimeTravel(opt.index)"
            >
              <text class="alt-option-label">{{ opt.label }}</text>
              <text class="alt-option-text">{{ opt.text }}</text>
            </view>
            <text class="alt-option-text" v-if="timeTravel.altOptions.length === 0">这条记录暂时取不到当时的选项，换一个场景试试吧。</text>
          </view>

          <!-- 穿越失败：如实告知 + 可重试，不伪造结果 -->
          <view class="card alt-options-card card-tilt-right" v-if="timeTravel.error && !timeTravel.generating">
            <text class="alt-title">😥 这次没穿过去</text>
            <text class="alt-option-text">AI 暂时没能生成平行宇宙，稍后再试一次吧。</text>
            <view class="btn-primary retry-btn" @click="startTimeTravel(timeTravel.selectedScene)">
              <text>重新选择</text>
            </view>
          </view>

          <!-- AI 生成中 -->
          <view class="card generating-card" v-if="timeTravel.generating">
            <view class="loading-dots">
              <view class="dot dot-peach"></view>
              <view class="dot dot-mint"></view>
              <view class="dot dot-lavender"></view>
            </view>
            <text class="generating-text">AI 正在穿越平行宇宙...</text>
          </view>

          <!-- 穿越结果 -->
          <view class="card result-card card-tilt-left" v-if="timeTravel.result">
            <view class="result-section">
              <text class="result-section-title">🪞 平行宇宙里的你</text>
              <text class="result-text">{{ timeTravel.result.alternativeOutcome }}</text>
            </view>
            <view class="result-section">
              <text class="result-section-title">💡 两种选择的核心差异</text>
              <text class="result-text">{{ timeTravel.result.keyInsight }}</text>
            </view>
            <view class="result-section">
              <text class="result-section-title">🎨 风格对比</text>
              <text class="result-text">{{ timeTravel.result.styleComparison }}</text>
            </view>
          </view>
        </view>
      </template>
    </template>

    <!-- ═══════════════════════════════════════════════ -->
    <!-- 实验二：风格预言家 -->
    <!-- ═══════════════════════════════════════════════ -->
    <template v-if="activeTab === 'oracle'">
      <!-- 需要评估才能使用 -->
      <view class="lab-empty" v-if="!hasAssessment">
        <view class="empty-icon-box">
          <AppIcon name="compass" :size="36" color="#8b7d72" />
        </view>
        <text class="empty-title">先完成风格探索</text>
        <text class="empty-desc">完成 2 分钟的评估后，AI 可以预测你的风格在未来会遇到什么挑战</text>
        <view class="btn-primary empty-action" @click="goToAssessment">
          <text>去评估</text>
        </view>
      </view>

      <!-- 加载中 -->
      <view class="lab-skeleton" v-else-if="oracle.loading">
        <view class="skel-card" style="height:400rpx;">
          <view class="skel-line skel-title" style="width:50%"></view>
          <view class="skel-line skel-desc"></view>
          <view class="skel-line skel-desc skel-short"></view>
        </view>
      </view>

      <!-- 预言卡 -->
      <template v-else>
        <view class="card oracle-card card-tilt-left" v-if="oracle.result">
          <view class="oracle-header">
            <AppIcon name="sparkle" :size="28" color="#E8815A" />
            <text class="oracle-title">风格预言</text>
          </view>

          <text class="oracle-context" v-if="oracle.result.context">
            你的孩子现在 {{ oracle.result.context }}。一年后，TA 将进入新的发展阶段。
          </text>

          <!-- 你的优势 -->
          <view class="oracle-section advantage">
            <text class="oracle-section-label">✅ 你的优势将会是</text>
            <text class="oracle-section-text">{{ oracle.result.advantage }}</text>
          </view>

          <!-- 可能的挑战 -->
          <view class="oracle-section challenge">
            <text class="oracle-section-label">⚠️ 你可能会遇到的新挑战</text>
            <text class="oracle-section-text">{{ oracle.result.challenge }}</text>
          </view>

          <!-- 现在可以做的 -->
          <view class="oracle-section preparation">
            <text class="oracle-section-label">🌱 现在就可以开始准备的</text>
            <text class="oracle-section-text">{{ oracle.result.preparation }}</text>
          </view>

          <view class="oracle-footer">
            <text class="oracle-refresh-hint">孩子年龄变化时将自动刷新</text>
            <view class="oracle-switch" v-if="showChildPicker" @click="switchOracleChild">
              <AppIcon name="refresh" :size="14" color="#E8815A" />
              <text>换一个孩子</text>
            </view>
          </view>
        </view>

        <!-- 多孩子：先选择为哪个孩子生成预言 -->
        <view class="card oracle-age-card card-tilt-left" v-else-if="showChildPicker && !oracle.result && !oracle.loading">
          <text class="oracle-age-title">为哪个孩子生成预言？</text>
          <text class="oracle-age-desc">每个孩子处于不同的发展阶段，AI 的预测也会不同</text>
          <view class="oracle-child-list">
            <view
              v-for="child in allChildren"
              :key="child.id"
              class="oracle-child-item"
              :class="{ active: oracleChild?.age === child.age }"
              @click="oracleChild = child"
            >
              <text class="child-name">{{ child.name || '孩子' }}</text>
              <text class="child-age">{{ child.age || '?' }} 岁</text>
            </view>
          </view>
          <view class="btn-primary oracle-age-submit" :class="{ disabled: !oracleChild }" @click="loadOracleWithAge(oracleChild?.age, oracleChild?.name, oracleChild?.gender)">
            <AppIcon name="sparkle" :size="16" color="#fff" />
            <text>生成预言</text>
          </view>
        </view>

        <!-- 单孩子/无孩子：年龄选择器 -->
        <view class="card oracle-age-card card-tilt-left" v-else-if="!childAge && !showChildPicker">
          <text class="oracle-age-title">先告诉我孩子的年龄</text>
          <text class="oracle-age-desc">AI 需要知道孩子的年龄，才能预测你的风格在下个发展阶段会遇到什么</text>
          <view class="oracle-age-picker">
            <view
              v-for="age in ageOptions"
              :key="age"
              class="oracle-age-btn"
              :class="{ active: selectedAge === age }"
              @click="selectAge(age)"
            >
              <text>{{ age }} 岁</text>
            </view>
          </view>
          <view class="btn-primary oracle-age-submit" :class="{ disabled: !selectedAge }" @click="saveChildAge">
            <AppIcon name="sparkle" :size="16" color="#fff" />
            <text>生成预言</text>
          </view>
        </view>
      </template>
    </template>

    <!-- ═══════════════════════════════════════════════ -->
    <!-- 实验三：双人剧场 -->
    <!-- ═══════════════════════════════════════════════ -->
    <template v-if="activeTab === 'duet'">
      <!-- 未匹配：引导 -->
      <view class="lab-empty" v-if="!partnerMatched && !duet.loading">
        <view class="empty-icon-box">
          <AppIcon name="heart-doodle" :size="36" color="#8b7d72" />
        </view>
        <text class="empty-title">先和伴侣完成匹配</text>
        <text class="empty-desc">匹配后，这里会变成你们的"风格对话"剧场——同一场景，看看你们各自会怎么做</text>
        <view class="btn-primary empty-action" @click="goToMine">
          <AppIcon name="heart-doodle" :size="16" color="#fff" />
          <text>去邀请伴侣</text>
        </view>
      </view>

      <!-- 加载中 -->
      <view class="lab-skeleton" v-else-if="duet.loading">
        <view class="skel-card" style="height:300rpx;">
          <view class="skel-line skel-title"></view>
          <view class="skel-line skel-desc"></view>
          <view class="skel-line skel-desc skel-short"></view>
        </view>
      </view>

      <!-- 已匹配：双人剧场 -->
      <template v-else-if="partnerMatched">
        <view class="lab-hint">
          <AppIcon name="heart-doodle" :size="14" color="#E8815A" />
          <text>同一场景，看看你们分别会怎么做</text>
        </view>

        <!-- 场景卡 -->
        <view class="card duet-scene-card card-tilt-left" v-if="!duet.result && !duet.generating">
          <text class="duet-scene-title">{{ duetScene.title }}</text>
          <text class="duet-scene-desc">{{ duetScene.description }}</text>
          <view class="duet-options">
            <view
              v-for="(opt, oi) in duetScene.options"
              :key="oi"
              class="duet-option"
              :class="{ selected: duet.userChoice === oi }"
              @click="selectDuetOption(oi)"
            >
              <text class="opt-label">{{ ['A', 'B', 'C'][oi] }}</text>
              <text class="opt-text">{{ typeof opt === 'string' ? opt : opt.text || opt }}</text>
            </view>
          </view>
        </view>

        <!-- 生成中 -->
        <view class="card generating-card" v-if="duet.generating">
          <view class="loading-dots">
            <view class="dot dot-peach"></view>
            <view class="dot dot-mint"></view>
            <view class="dot dot-lavender"></view>
          </view>
          <text class="generating-text">AI 正在分析你们的风格差异...</text>
        </view>

        <!-- 双人剧场结果 -->
        <view class="card duet-result-card card-tilt-right" v-if="duet.result">
          <view class="duet-comparison">
            <view class="duet-person you">
              <text class="duet-person-label">👤 你</text>
              <text class="duet-person-choice">{{ duet.result.myChoice || '选择了更温暖的方式' }}</text>
            </view>
            <view class="duet-vs">vs</view>
            <view class="duet-person partner">
              <text class="duet-person-label">👤 伴侣（预测）</text>
              <text class="duet-person-choice">{{ duet.result.partnerLikelyChoice || '可能选择更直接的方式' }}</text>
            </view>
          </view>

          <view class="result-section">
            <text class="result-section-title">⚡ 差异分析</text>
            <text class="result-text">{{ duet.result.differenceAnalysis }}</text>
          </view>

          <view class="result-section">
            <text class="result-section-title">💡 协作策略</text>
            <text class="result-text">{{ duet.result.collaborationStrategy }}</text>
          </view>

          <view class="duet-actions">
            <button class="btn-primary duet-share-btn" open-type="share">
              <AppIcon name="heart-doodle" :size="16" color="#fff" />
              <text>分享给伴侣看看</text>
            </button>
            <view class="btn-outline duet-retry-btn" @click="resetDuet">
              <text>换一个场景</text>
            </view>
          </view>
        </view>
      </template>
    </template>

    </scroll-view>

    <!-- ═══════════════════════════════════════════════ -->
    <!-- 策略收藏抽屉 — 半屏固定高度 -->
    <!-- ═══════════════════════════════════════════════ -->
    <view class="strategy-overlay" v-if="showStrategies" @click="showStrategies = false">
      <view class="strategy-drawer" @click.stop>
        <!-- 固定头部：标题 + 分类 -->
        <view class="drawer-fixed-head">
          <view class="drawer-header">
            <text class="drawer-title">我的策略锦囊</text>
            <text class="drawer-count" v-if="strategyCount > 0">{{ strategyCount }} 条</text>
            <view class="drawer-close" @click="showStrategies = false">
              <AppIcon name="close-circle" :size="22" color="#C4A882" />
            </view>
          </view>
          <scroll-view scroll-x class="category-bar" :show-scrollbar="false">
            <view
              v-for="cat in categories"
              :key="cat.key"
              class="category-tag"
              :class="{ active: activeCategory === cat.key, [`cat-${cat.key}`]: true }"
              @click="switchCategory(cat.key)"
            >
              {{ cat.label }}<text v-if="cat.count !== undefined">（{{ cat.count }}）</text>
            </view>
          </scroll-view>
        </view>

        <!-- 可滚动内容 -->
        <scroll-view scroll-y class="strategy-scroll" v-if="!stratLoading && strategies.length > 0">
          <!-- 本周微行动清单 -->
          <view class="weekly-actions" v-if="weeklyActions.length > 0">
            <view class="weekly-actions-head">
              <AppIcon name="sparkle" :size="18" color="#E8815A" />
              <text class="weekly-actions-title">本周待尝试</text>
              <text class="weekly-actions-count">{{ weeklyActions.length }} 条</text>
            </view>
            <view class="weekly-action-item" v-for="(act, ai) in weeklyActions" :key="ai">
              <text class="weekly-action-num">{{ ai + 1 }}</text>
              <text class="weekly-action-text">{{ act }}</text>
            </view>
            <view class="weekly-divider" />
          </view>

          <!-- 策略卡片：场景 + 微行动 双行极简 -->
          <view
            v-for="(item, idx) in strategies"
            :key="item.id"
            class="card strategy-card"
            :class="{ 'card-tilt-left': idx % 2 === 0, 'card-tilt-right': idx % 2 === 1 }"
          >
            <view class="strategy-meta-top">
              <text class="strategy-cat-tag" :class="'cat-' + (item.category || 'general')">{{ getCategoryLabel(item.category) }}</text>
              <text class="strategy-date-text">{{ formatDate(item.createdAt) }}</text>
            </view>
            <text class="strategy-scene-title">{{ item.strategyTitle }}</text>
            <text class="strategy-action-text" v-if="item.microAction || item.summary">{{ item.microAction || item.summary }}</text>
            <view class="strategy-footer">
              <view class="tried-btn" :class="{ tried: item.tried }" @click="markTried(item)">
                <AppIcon :name="item.tried ? 'check-circle' : 'star-outline'" :size="14" :color="item.tried ? '#7EB8A0' : '#E8815A'" />
                <text>{{ item.tried ? '已尝试' : '标记已尝试' }}</text>
              </view>
            </view>
          </view>
        </scroll-view>

        <!-- 加载骨架 -->
        <view class="strat-loading" v-if="stratLoading">
          <view v-for="i in 3" :key="i" class="card strategy-card sketchy-skeleton">
            <view class="skel-line skel-title"></view>
            <view class="skel-line skel-text"></view>
          </view>
        </view>

        <!-- 空态：示例策略卡片预览 -->
        <view class="strat-empty" v-if="!stratLoading && strategies.length === 0">
          <AppIcon name="star-outline" :size="28" color="#C4A882" />
          <text class="strat-empty-text">收藏的策略会出现在这里</text>
          <text class="strat-empty-sub">在首页完成场景训练后，点击"收藏策略"即可</text>

          <!-- 示例策略卡 — 预览收藏后的样子 -->
          <view class="example-strategy">
            <view class="example-badge">示例</view>
            <view class="strategy-meta-top">
              <text class="strategy-cat-tag cat-study">学习习惯</text>
              <text class="strategy-date-text">今天</text>
            </view>
            <text class="strategy-scene-title">孩子写作业拖到很晚，说"我好累不想写"</text>
            <text class="strategy-action-text">"我知道你今天很累，我们先休息 5 分钟，喝点水，然后再一起看看作业有什么，好吗？"</text>
            <view class="strategy-footer">
              <view class="tried-btn">
                <AppIcon name="star-outline" :size="14" color="#E8815A" />
                <text>标记已尝试</text>
              </view>
            </view>
          </view>
          <text class="example-hint">👆 收藏策略后会长这样</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { onShow, onShareAppMessage, onShareTimeline } from '@dcloudio/uni-app'
import { getScenarioHistory, getWhatIf, getCollections, markStrategyTried } from '@/api/scenario'
import { getStyleOracle, getLatestAssessment } from '@/api/assessment'
import { getMyMatchStatus, getDuetScenario } from '@/api/match'
import { useUserStore } from '@/store/user'
import AppIcon from '@/components/app-icon/app-icon.vue'

const userStore = useUserStore()

const CATEGORY_LABELS = {
  emotion: '情绪冲突', rule: '规则执行', study: '学习习惯',
  habit: '生活习惯', social: '社交冲突', independence: '自主独立'
}

// ── Tab 状态 ──
const activeTab = ref('timetravel')
const hasAssessment = ref(false)
const partnerMatched = ref(false)

// ── 实验一：风格穿越 ──
const timeTravel = reactive({
  loading: true,
  scenes: [],
  selectedScene: null,
  altOptions: [],
  generating: false,
  error: false,
  result: null
})

// ── 实验二：风格预言家 ──
const oracle = reactive({
  loading: false,
  result: null
})

// ── 实验三：双人剧场 ──
// 场景库：id 与后端 MatchService.DUET_SCENE_TEMPLATES 的 key 一一对应
const DUET_SCENES = [
  {
    id: 'study',
    category: 'study',
    title: '孩子写作业拖到很晚，说"我好累不想写"',
    description: '晚饭后你提醒孩子该写作业了，他趴在沙发上说不想写。',
    partnerDefault: 'TA可能先和孩子约定规则，比如写不完就取消动画片',
    options: [
      '先共情他的疲惫，聊聊今天学校发生了什么，再一起定个小目标',
      '严肃告诉他作业必须完成，累不是借口',
      '看他的确挺辛苦，今天就先不写了'
    ]
  },
  {
    id: 'emotion',
    category: 'emotion',
    title: '孩子在商场因为玩具大哭大闹',
    description: '路过玩具店，孩子非要买新玩具，被拒绝后躺在地上大哭，引来围观。',
    partnerDefault: 'TA可能选择先带孩子离开现场，事后再讲道理',
    options: [
      '蹲下来先安抚情绪，承诺回家后好好商量',
      '抱起孩子直接离开现场，事后再讲道理',
      '当场妥协买下玩具，尽快平息尴尬'
    ]
  },
  {
    id: 'rule',
    category: 'rule',
    title: '孩子看电视超时，关了又偷偷打开',
    description: '约好看 20 分钟动画片，时间到了你关掉电视，一转身他又偷偷打开。',
    partnerDefault: 'TA可能坚持按约定执行，超时就关，不给第二次机会',
    options: [
      '直接没收遥控器，并说明明天也不能看',
      '再给一次机会，同时解释为什么必须遵守约定',
      '睁一只眼闭一只眼，不想因为小事争吵'
    ]
  },
  {
    id: 'habit',
    category: 'habit',
    title: '早上赖床磨蹭，上学总是踩着铃声到',
    description: '每天早上叫孩子起床都要反复催，穿衣刷牙能吃一小时，经常踩着铃声进教室。',
    partnerDefault: 'TA可能用明确的起床时间表来管住节奏，到点就出门',
    options: [
      '提前一晚约定起床流程，第二天按步骤打卡',
      '每天早上大声催促加快节奏，效率优先',
      '帮他穿好衣服挤好牙膏，保证不迟到'
    ]
  },
  {
    id: 'social',
    category: 'social',
    title: '孩子被同学抢了玩具，回家委屈巴巴',
    description: '孩子回家说同桌总是抢他的彩笔，他不敢要回来，越说越委屈。',
    partnerDefault: 'TA可能教孩子直接说"这是我的，请还给我"',
    options: [
      '教他下次直接说"这是我的，请还给我"',
      '告诉他要学会分享，同学不是故意的',
      '找老师沟通，请老师帮忙协调'
    ]
  },
  {
    id: 'independence',
    category: 'independence',
    title: '孩子想自己挑衣服，搭配得很奇怪',
    description: '孩子坚持自己搭配衣服，颜色花哨不搭调，你觉得穿出门不合适。',
    partnerDefault: 'TA可能先给出建议，再帮孩子做最终决定',
    options: [
      '尊重他的选择，让他自己决定穿什么',
      '指出问题并帮他重新搭配好再出门',
      '限定范围：周末可以自由穿，上学按你搭配的来'
    ]
  }
]

const duet = reactive({
  loading: true,
  userChoice: -1,
  generating: false,
  result: null
})
const duetSceneIndex = ref(0)
const duetScene = ref(DUET_SCENES[0])

// ── 策略抽屉 ──
const showStrategies = ref(false)
const strategyCount = ref(0)
const activeCategory = ref('all')
const strategies = ref([])
const stratLoading = ref(true)

// 本周待尝试微行动（从所有未尝试策略中提取）
const weeklyActions = computed(() => {
  return strategies.value
    .filter(s => !s.tried && (s.microAction || s.summary))
    .slice(0, 5)
    .map(s => s.microAction || s.summary)
})

const categories = [
  { key: 'all', label: '全部', count: undefined },
  { key: 'emotion', label: '情绪冲突', count: undefined },
  { key: 'rule', label: '规则执行', count: undefined },
  { key: 'study', label: '学习习惯', count: undefined },
  { key: 'habit', label: '生活习惯', count: undefined },
  { key: 'social', label: '社交冲突', count: undefined },
  { key: 'independence', label: '自主独立', count: undefined }
]

const childAge = computed(() => {
  // 优先从 store 获取
  const storeAge = userStore.defaultChild?.age
  if (storeAge) return storeAge
  // 其次从本地缓存
  const localAge = uni.getStorageSync('pt_oracle_child_age')
  return localAge || null
})

// 多个孩子时的选择
const allChildren = computed(() => userStore.children || [])
const showChildPicker = computed(() => allChildren.value.length > 1)
const oracleChild = ref(null)  // 用户在多孩子场景下选择的完整孩子对象

const ageOptions = [2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12]
const selectedAge = ref(null)

function selectAge(age) {
  selectedAge.value = age
}

async function saveChildAge() {
  if (!selectedAge.value) return
  uni.setStorageSync('pt_oracle_child_age', selectedAge.value)
  await loadOracleWithAge(selectedAge.value)
}

async function loadOracleWithAge(age, name, gender) {
  if (!age || !hasAssessment.value) return
  oracle.loading = true
  oracle.result = null
  // 先用本地模板兜底，避免 API 不可用时空等待
  const fallback = generateLocalOracle(age)
  try {
    const res = await getStyleOracle(age, name, gender)
    if (res && res.data) {
      // 合并：API 有值的字段用 API，空字段用 fallback
      oracle.result = {
        context: res.data.context || fallback.context,
        advantage: res.data.advantage || fallback.advantage,
        challenge: res.data.challenge || fallback.challenge,
        preparation: res.data.preparation || fallback.preparation
      }
    } else {
      oracle.result = fallback
    }
  } catch (e) {
    console.warn('[风格实验室] 预言家 API 失败，使用本地模板:', e)
    oracle.result = fallback
  } finally {
    oracle.loading = false
  }
}

async function loadOracle() {
  if (!hasAssessment.value) { oracle.loading = false; return }
  // 多孩：必须显式选择孩子，不自动用 defaultChild（第一个孩子）
  if (showChildPicker.value) {
    if (oracleChild.value == null) {
      oracle.loading = false
      return
    }
    if (!oracle.result) await loadOracleWithAge(oracleChild.value?.age, oracleChild.value?.name, oracleChild.value?.gender)
    return
  }
  // 单孩：用默认孩子或本地缓存的年龄
  const age = childAge.value
  if (!age) { oracle.loading = false; return }
  await loadOracleWithAge(age)
}

function switchOracleChild() {
  oracleChild.value = null
  oracle.result = null
}

const dataReady = ref(false)

// ── 生命周期 ──
onMounted(async () => {
  await initLab()
  dataReady.value = true
})

onShow(async () => {
  if (!dataReady.value) return
  // 回访时刷新各实验数据
  loadTimeTravelScenes()
  if (activeTab.value === 'oracle') loadOracle()
  if (activeTab.value === 'duet') checkMatchStatus()
  loadStrategyCount()
})

watch(activeTab, (tab) => {
  if (tab === 'oracle') loadOracle()
  if (tab === 'duet') checkMatchStatus()
})

async function initLab() {
  try {
    const assessRes = await getLatestAssessment()
    hasAssessment.value = !!(assessRes && assessRes.data)
  } catch (_) {}
  await loadTimeTravelScenes()
  await loadStrategyCount()
}

// ── 风格穿越：加载历史场景 ──
async function loadTimeTravelScenes() {
  timeTravel.loading = true
  try {
    const res = await getScenarioHistory({ limit: 20 })
    let list = []
    if (res && res.data) {
      list = Array.isArray(res.data) ? res.data : (res.data.list || res.data.records || [])
    }
    const tilts = ['card-tilt-left', 'card-tilt-right']
    timeTravel.scenes = list.map((s, i) => ({ ...s, _tilt: tilts[i % 2] }))
  } catch (e) {
    console.warn('[风格实验室] 加载历史场景失败:', e)
    timeTravel.scenes = []
  } finally {
    timeTravel.loading = false
  }
}

function startTimeTravel(scene) {
  timeTravel.selectedScene = scene
  timeTravel.result = null
  timeTravel.generating = false
  timeTravel.error = false
  // 用场景真实选项生成「另外两个选择」。
  // 关键：保留选项在场景中的原始下标——后端 what-if 按原始下标取选项拼 prompt，
  // 若传去掉原选择后的新下标，选到最后一项时会指向用户原本的选择，AI 分析的内容与点击不符。
  const options = Array.isArray(scene.options) ? scene.options : []
  const selected = scene.selectedOption
  timeTravel.altOptions = options
    .map((opt, i) => ({
      index: i,
      label: opt.label || ['A', 'B', 'C', 'D'][i] || String(i + 1),
      text: opt.text || ''
    }))
    .filter(o => o.index !== selected)
}

async function doTimeTravel(altIdx) {
  timeTravel.generating = true
  timeTravel.result = null
  timeTravel.error = false
  try {
    const sceneId = timeTravel.selectedScene.scenarioId || timeTravel.selectedScene.id
    const res = await getWhatIf(sceneId, altIdx)
    if (res && res.data) {
      timeTravel.result = res.data
    } else {
      timeTravel.error = true
    }
  } catch (e) {
    console.warn('[风格实验室] 风格穿越失败:', e)
    timeTravel.error = true
  } finally {
    timeTravel.generating = false
  }
}

// ── 风格预言家 ──
function generateLocalOracle(age) {
  const a = age || 4
  return {
    context: `${a} 岁`,
    advantage: '你「温和而坚定」的沟通方式，恰好是这个阶段孩子最需要的。进入新阶段后，孩子需要更多的自主权，而你已经擅长在规则和共情之间找平衡。',
    challenge: '当学校开始有更多作业和考试压力时，你可能会在「坚持要求」和「不想给孩子压力」之间反复纠结。你的「要求度」维度可能成为这个阶段的成长空间。',
    preparation: '在日常小事中练习「给出清晰的边界」：约定好 10 分钟画画时间，闹钟响了就收玩具。这些小事积累的「边界感」会在孩子上学后自然迁移到作业习惯中。'
  }
}

// ── 双人剧场 ──
async function checkMatchStatus() {
  duet.loading = true
  try {
    const res = await getMyMatchStatus()
    if (res && res.data && res.data.status === 'matched') {
      partnerMatched.value = true
    } else {
      partnerMatched.value = false
    }
  } catch (e) {
    partnerMatched.value = false
  } finally {
    duet.loading = false
  }
}

function selectDuetOption(idx) {
  if (duet.userChoice >= 0) return
  duet.userChoice = idx
  doDuetTheater()
}

async function doDuetTheater() {
  duet.generating = true
  duet.result = null
  try {
    const scene = duetScene.value
    const choiceText = duet.userChoice >= 0 ? (scene.options[duet.userChoice] || '') : ''
    const res = await getDuetScenario(scene.id, duet.userChoice, choiceText, scene.title, scene.description, scene.options)
    if (res && res.data) {
      duet.result = res.data
    } else {
      duet.result = generateLocalDuet()
    }
  } catch (e) {
    console.warn('[风格实验室] 双人剧场失败:', e)
    duet.result = generateLocalDuet()
  } finally {
    duet.generating = false
  }
}

function generateLocalDuet() {
  const scene = duetScene.value
  const choiceText = duet.userChoice >= 0 ? (scene.options[duet.userChoice] || '') : ''
  return {
    myChoice: choiceText ? '你选择了：「' + choiceText + '」' : '你选择了你的方式',
    partnerLikelyChoice: scene.partnerDefault || 'TA可能更倾向于直接而明确的处理方式',
    differenceAnalysis: '这就是你们的「注意区」——一个倾向于先理解再行动，一个倾向于先建立规则。在这种场景中，你们可能给孩子的信号不一致，孩子会困惑到底听谁的。',
    collaborationStrategy: '试试「接力」模式：一方先用自己擅长的方式回应，另一方观察几秒再补充。孩子同时得到规则和温暖，两种方式的益处都不落下。'
  }
}

function resetDuet() {
  // 随机切换到不同场景
  if (DUET_SCENES.length > 1) {
    let next = duetSceneIndex.value
    while (next === duetSceneIndex.value) {
      next = Math.floor(Math.random() * DUET_SCENES.length)
    }
    duetSceneIndex.value = next
    duetScene.value = DUET_SCENES[next]
  }
  duet.userChoice = -1
  duet.result = null
  duet.generating = false
}

// ── 策略抽屉 ──
async function loadStrategyCount() {
  try {
    const res = await getCollections({})
    let list = []
    if (res && res.data) {
      list = Array.isArray(res.data) ? res.data : (res.data.list || res.data.records || [])
    } else if (res && Array.isArray(res)) {
      list = res
    }
    strategyCount.value = list.length
  } catch (_) {
    strategyCount.value = 0
  }
}

async function loadCollections() {
  stratLoading.value = true
  try {
    const res = await getCollections({})
    let list = []
    if (res && res.data) {
      list = Array.isArray(res.data) ? res.data : (res.data.list || res.data.records || [])
    } else if (res && Array.isArray(res)) {
      list = res
    }

    // 更新分类计数
    categories.forEach(cat => {
      if (cat.key === 'all') return
      const count = list.filter(item => item.category === cat.key).length
      cat.count = count > 0 ? count : undefined
    })

    // 筛选
    if (activeCategory.value !== 'all') {
      list = list.filter(item => item.category === activeCategory.value)
    }

    strategies.value = list.map(item => {
      let parsedContent = {}
      if (item.strategyContent) {
        try { parsedContent = typeof item.strategyContent === 'string' ? JSON.parse(item.strategyContent) : item.strategyContent } catch (_) {}
      }
      return {
        ...item,
        summary: parsedContent.summary || '',
        microAction: parsedContent.microAction || ''
      }
    }).sort((a, b) => {
      if (a.tried !== b.tried) return a.tried ? 1 : -1
      return (b.createdAt || '').localeCompare(a.createdAt || '')
    })
  } catch (e) {
    console.warn('[风格实验室] 加载策略失败:', e)
    strategies.value = []
  } finally {
    stratLoading.value = false
  }
}

function switchCategory(key) {
  if (activeCategory.value === key) return
  activeCategory.value = key
  loadCollections()
}

async function markTried(item) {
  const target = !item.tried
  try {
    // 目标状态传服务端真实落库（雷达 tried 口径依赖此标记，取消必须同步）
    await markStrategyTried(item.id, target)
    item.tried = target
    uni.showToast({ title: target ? '已标记为已尝试' : '已取消标记', icon: 'success' })
  } catch (e) {
    // 服务端未落库：不翻转本地状态，明确告知失败
    console.warn('[风格实验室] 标记已尝试失败:', e)
    uni.showToast({ title: '网络不佳，稍后再试', icon: 'none' })
  }
}

// ── 工具函数 ──
function getCategoryLabel(cat) { return CATEGORY_LABELS[cat] || '通用' }
function getOptionLabel(idx) { return ['A', 'B', 'C', 'D'][idx] || '?' }
function getOptionDesc(scene) {
  // 优先展示后端返回的场景真实选项文字；取不到时才回退到通用标签（不伪造具体内容）
  const idx = scene.selectedOption
  const option = Array.isArray(scene.options) ? scene.options[idx] : null
  if (option && option.text) return `${option.label || ''}. ${option.text}`
  return '选项 ' + getOptionLabel(idx)
}
function formatDate(dateStr) {
  if (!dateStr) return '--'
  try {
    // 后端返回格式可能是 "yyyy-MM-dd HH:mm:ss" 或 "yyyy-MM-ddTHH:mm:ss"
    const d = new Date(dateStr.replace(/-/g, '/').replace('T', ' '))
    if (isNaN(d.getTime())) return dateStr
    return `${d.getMonth() + 1}月${d.getDate()}日`
  } catch (_) { return dateStr }
}
function goToHome() { uni.switchTab({ url: '/pages/index/index' }) }
function goToMine() { uni.switchTab({ url: '/pages/mine/mine' }) }
function goToAssessment() { uni.navigateTo({ url: '/subpackages/assessment/assessment' }) }

// 打开策略抽屉时加载数据
watch(showStrategies, (v) => { if (v) loadCollections() })

onShareAppMessage(() => {
  // 双人剧场结果页：分享给伴侣看两人在同一场景的选择差异
  if (activeTab.value === 'duet' && duet.result) {
    return {
      title: '我们在同一育儿场景下的选择差异，你也来看看',
      path: '/pages/toolbox/toolbox',
      imageUrl: 'https://fm.demo-dev.cn/static/parent-type.png'
    }
  }
  return { title: '父母型格 — 风格实验室', path: '/pages/toolbox/toolbox', imageUrl: 'https://fm.demo-dev.cn/static/parent-type.png' }
})
onShareTimeline(() => ({ title: '父母型格 — 风格实验室', imageUrl: 'https://fm.demo-dev.cn/static/parent-type.png' }))
</script>

<style lang="scss" scoped>
.page-container {
  padding: 32rpx;
  padding-top: calc(var(--status-bar-height) + 120rpx + 24rpx);
  height: 100vh;
  background: transparent;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  box-sizing: border-box;
}

/* ── 顶部栏 ── */
.lab-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20rpx;
}

.lab-title {
  font-size: 36rpx;
  font-weight: 700;
  color: $fg;
  letter-spacing: var(--tracking-tight);
}

.lab-strategy-entry {
  display: flex;
  align-items: center;
  gap: 6rpx;
  padding: 10rpx 20rpx;
  background: $accent-soft;
  border: 1.5rpx dashed $accent;
  border-radius: var(--radius-sketchy-sm);
  font-size: 24rpx;
  color: $accent;
  font-weight: 550;
}

.strategy-count {
  background: $accent;
  color: #fff;
  font-size: 20rpx;
  font-weight: 700;
  padding: 2rpx 10rpx;
  border-radius: 20rpx;
  min-width: 30rpx;
  text-align: center;
}

/* ── 实验 Tab ── */
.tab-bar {
  display: flex;
  background: $surface;
  border-radius: var(--radius-sketchy-lg);
  padding: 6rpx;
  margin-bottom: 24rpx;
  border: var(--border-doodle);
  box-shadow: var(--shadow-card);
}

.tab-item {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6rpx;
  padding: 18rpx 0;
  border-radius: var(--radius-sketchy-md);
  font-size: 26rpx;
  color: $muted;
  font-weight: 550;
  letter-spacing: var(--tracking-normal);
  transition: all var(--duration-base) var(--ease-out);

  &.active {
    background: $accent;
    color: #ffffff;
    font-weight: 700;
    box-shadow: var(--shadow-btn-press);
  }
}

/* ── 通用 ── */
.lab-hint {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 16rpx 0 24rpx;
  font-size: 24rpx;
  color: $muted;
}

.lab-skeleton {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.skel-card {
  padding: 28rpx;
  background: $surface;
  border-radius: var(--radius-sketchy-md);
  border: 1.5rpx dashed $border;
}

.skel-line {
  height: 22rpx;
  background: linear-gradient(90deg, $crayon-peach-soft 0%, $crayon-lavender-soft 50%, $crayon-peach-soft 100%);
  background-size: 300% 100%;
  animation: crayonShimmer 2s ease-in-out infinite;
  border-radius: var(--radius-sketchy-xs);
  margin-bottom: 16rpx;
}

.skel-title { width: 55%; height: 28rpx; }
.skel-desc { width: 80%; }
.skel-short { width: 45%; }

.lab-empty {
  text-align: center;
  padding: 100rpx 48rpx 40rpx;
}

.empty-icon-box {
  width: 104rpx; height: 104rpx;
  border-radius: var(--radius-sketchy-lg);
  background: $bg;
  border: var(--border-doodle-dashed);
  display: flex; align-items: center; justify-content: center;
  margin: 0 auto 24rpx;
  transform: rotate(-2deg);
}

.empty-title {
  font-size: 30rpx;
  font-weight: 700;
  color: $fg;
  display: block;
  margin-bottom: 12rpx;
}

.empty-desc {
  font-size: 26rpx;
  color: $muted;
  line-height: 1.6;
  display: block;
  margin-bottom: 36rpx;
}

.empty-action {
  display: inline-flex;
  gap: 8rpx;
  padding: 24rpx 48rpx;
  font-size: 28rpx;
}

/* Tab 内容统一滚动容器 */
.tab-content-scroll {
  flex: 1;
  overflow-y: auto;
  -webkit-overflow-scrolling: touch;
  padding-bottom: 32rpx;
}

.lab-scroll {
  padding-bottom: 16rpx;
}

/* ── 风格穿越：历史场景卡 ── */
.history-card {
  padding: 26rpx 28rpx;
  margin-bottom: 16rpx;
  position: relative;
}

.history-badge {
  display: inline-block;
  padding: 6rpx 16rpx;
  border-radius: var(--radius-sketchy-sm);
  font-size: 20rpx;
  font-weight: 600;
  margin-bottom: 12rpx;
  letter-spacing: 0.02em;
  &.cat-emotion { background: $crayon-peach-soft; color: $crayon-peach; }
  &.cat-rule { background: $crayon-lavender-soft; color: $crayon-lavender; }
  &.cat-study { background: $crayon-sky-soft; color: $crayon-sky; }
  &.cat-habit { background: $crayon-mint-soft; color: $crayon-mint; }
  &.cat-social { background: $crayon-rose-soft; color: $crayon-rose; }
  &.cat-independence { background: rgba(#C4A882, 0.15); color: $crayon-kraft; }
  &.cat-general { background: $bg; color: $muted; }
}

.history-title {
  font-size: 28rpx;
  font-weight: 700;
  color: $fg;
  display: block;
  margin-bottom: 10rpx;
  line-height: 1.4;
}

.history-choice {
  display: flex;
  align-items: center;
  gap: 6rpx;
  margin-bottom: 6rpx;
}

.history-choice-label { font-size: 22rpx; color: $muted; }
.history-choice-text { font-size: 22rpx; color: $accent; font-weight: 600; }

.history-date {
  font-size: 22rpx;
  color: $muted;
  display: block;
}

/* ── 穿越结果 ── */
.result-back {
  display: flex;
  justify-content: center;
  padding: 4rpx 0 24rpx;
}
.result-back-inner {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 14rpx 32rpx;
  background: $accent-soft;
  border: 2rpx dashed $accent;
  border-radius: var(--radius-sketchy-sm);
  font-size: 26rpx;
  font-weight: 600;
  color: $accent;
}

.review-card {
  padding: 28rpx;
  margin-bottom: 20rpx;
}

.review-label {
  font-size: 22rpx;
  color: $muted;
  display: block;
  margin-bottom: 8rpx;
}

.review-scene-title {
  font-size: 30rpx;
  font-weight: 700;
  color: $fg;
  display: block;
  margin-bottom: 16rpx;
  line-height: 1.4;
}

.review-original-choice {
  background: $accent-soft;
  padding: 16rpx 20rpx;
  border-radius: var(--radius-sketchy-sm);
  display: flex;
  gap: 8rpx;
  align-items: center;
}

.choice-marker { font-size: 24rpx; color: $accent; font-weight: 600; }
.choice-content { font-size: 26rpx; color: $fg; flex: 1; }

.alt-options-card {
  padding: 28rpx;
  margin-bottom: 20rpx;
}

.retry-btn {
  margin-top: 24rpx;
}

.alt-title {
  font-size: 28rpx;
  font-weight: 700;
  color: $fg;
  display: block;
  margin-bottom: 20rpx;
}

.alt-option {
  padding: 22rpx 20rpx;
  border: 2rpx dashed $border;
  border-radius: var(--radius-sketchy-sm);
  margin-bottom: 12rpx;
  display: flex;
  align-items: flex-start;
  gap: 14rpx;
  background: $bg;
  transition: all var(--duration-fast);

  &:active { background: $accent-soft; border-color: $accent; }
}

.alt-option-label {
  flex-shrink: 0;
  width: 40rpx; height: 40rpx;
  border-radius: 50%;
  background: $accent-soft;
  color: $accent;
  display: flex; align-items: center; justify-content: center;
  font-size: 22rpx; font-weight: 700;
}

.alt-option-text {
  flex: 1;
  font-size: 26rpx;
  color: $fg;
  line-height: 1.5;
}

/* ── 通用生成中 ── */
.generating-card {
  padding: 48rpx 32rpx;
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16rpx;
}

.generating-text {
  font-size: 26rpx;
  color: $muted;
}

.loading-dots {
  display: flex;
  gap: 10rpx;
}

.loading-dots .dot {
  width: 14rpx; height: 14rpx;
  border-radius: 55% 45% 60% 40%;
  animation: dotBounce 1.4s ease-in-out infinite;
}

.dot-peach { background: $crayon-peach; }
.dot-mint { background: $crayon-mint; animation-delay: 0.15s; }
.dot-lavender { background: $crayon-lavender; animation-delay: 0.3s; }

/* ── 结果卡片 ── */
.result-card {
  padding: 28rpx;
  margin-bottom: 20rpx;
}

.result-section {
  margin-bottom: 20rpx;
  padding-bottom: 18rpx;
  border-bottom: 1.5rpx dashed $border-soft;

  &:last-child { margin-bottom: 0; padding-bottom: 0; border-bottom: none; }
}

.result-section-title {
  font-size: 26rpx;
  font-weight: 700;
  color: $accent;
  display: block;
  margin-bottom: 12rpx;
}

.result-text {
  font-size: 28rpx;
  color: $fg;
  line-height: 1.8;
  display: block;
}

/* ── 风格预言家卡片 ── */
.oracle-card {
  padding: 36rpx 32rpx;
}

.oracle-header {
  display: flex;
  align-items: center;
  gap: 8rpx;
  margin-bottom: 24rpx;
  padding-bottom: 20rpx;
  border-bottom: 2rpx dashed $border;
}

.oracle-title {
  font-size: 32rpx;
  font-weight: 700;
  color: $fg;
}

.oracle-context {
  font-size: 26rpx;
  color: $muted;
  line-height: 1.6;
  display: block;
  margin-bottom: 24rpx;
}

.oracle-section {
  margin-bottom: 24rpx;
  padding: 24rpx;
  border-radius: var(--radius-sketchy-sm);

  &.advantage { background: $crayon-mint-soft; border-left: 4rpx solid $crayon-mint; }
  &.challenge { background: $crayon-butter-soft; border-left: 4rpx solid $crayon-warning; }
  &.preparation { background: $crayon-lavender-soft; border-left: 4rpx solid $crayon-lavender; }
}

.oracle-section-label {
  font-size: 26rpx;
  font-weight: 700;
  color: $fg;
  display: block;
  margin-bottom: 10rpx;
}

.oracle-section-text {
  font-size: 28rpx;
  color: $fg;
  line-height: 1.8;
  display: block;
}

.oracle-footer {
  margin-top: 24rpx;
  text-align: center;
}

.oracle-refresh-hint {
  font-size: 22rpx;
  color: $muted;
}

.oracle-switch {
  margin-top: 20rpx;
  display: inline-flex;
  align-items: center;
  gap: 8rpx;
  padding: 12rpx 28rpx;
  border: 2rpx dashed #E8815A;
  border-radius: 999rpx;
  font-size: 24rpx;
  color: #E8815A;
}

/* 年龄设置卡片 */
.oracle-age-card {
  padding: 36rpx 32rpx;
  text-align: center;
}

.oracle-age-title {
  font-size: 30rpx;
  font-weight: 700;
  color: $fg;
  display: block;
  margin-bottom: 10rpx;
}

.oracle-age-desc {
  font-size: 24rpx;
  color: $muted;
  line-height: 1.5;
  display: block;
  margin-bottom: 28rpx;
}

.oracle-age-picker {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 16rpx;
  margin-bottom: 32rpx;
}

.oracle-age-btn {
  width: 100rpx;
  height: 72rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2rpx dashed $border;
  border-radius: var(--radius-sketchy-sm);
  background: $surface;
  font-size: 26rpx;
  color: $muted;
  font-weight: 550;
  transition: all var(--duration-fast);

  &.active {
    border-color: $accent;
    border-style: solid;
    background: $accent-soft;
    color: $accent;
    font-weight: 700;
  }
}

.oracle-age-submit {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  width: 100%;
  padding: 24rpx;
  font-size: 28rpx;
  font-weight: 600;

  &.disabled { opacity: 0.4; pointer-events: none; }
}

/* 多孩子选择 */
.oracle-child-list {
  display: flex;
  flex-direction: column;
  gap: 14rpx;
  margin-bottom: 32rpx;
}

.oracle-child-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx 26rpx;
  border: 2rpx dashed $border;
  border-radius: var(--radius-sketchy-sm);
  background: $surface;
  transition: all var(--duration-fast);

  &.active {
    border-color: $accent;
    border-style: solid;
    background: $accent-soft;
  }
}

.child-name {
  font-size: 28rpx;
  color: $fg;
  font-weight: 550;
}

.child-age {
  font-size: 24rpx;
  color: $muted;
  font-weight: 600;
}

/* ── 双人剧场 ── */
.duet-scene-card {
  padding: 28rpx;
  margin-bottom: 20rpx;
}

.duet-scene-title {
  font-size: 32rpx;
  font-weight: 700;
  color: $fg;
  display: block;
  margin-bottom: 12rpx;
  line-height: 1.4;
}

.duet-scene-desc {
  font-size: 26rpx;
  color: $muted;
  line-height: 1.6;
  display: block;
  margin-bottom: 24rpx;
}

.duet-options {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.duet-option {
  padding: 20rpx;
  border: 2rpx solid $border;
  border-radius: var(--radius-sketchy-sm);
  background: $bg;
  display: flex;
  align-items: flex-start;
  gap: 12rpx;
  transition: all var(--duration-fast);

  &.selected {
    border-color: $accent;
    border-style: dashed;
    background: $accent-soft;
    pointer-events: none;
  }

  &:active { background: $accent-soft; }
}

.opt-label {
  flex-shrink: 0;
  width: 36rpx; height: 36rpx;
  border-radius: 50%;
  background: $accent-soft;
  color: $accent;
  display: flex; align-items: center; justify-content: center;
  font-size: 20rpx; font-weight: 700;
}

.opt-text {
  flex: 1;
  font-size: 26rpx;
  color: $fg;
  line-height: 1.5;
}

/* ── 双人结果 ── */
.duet-result-card {
  padding: 28rpx;
}

.duet-comparison {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 24rpx;
  padding: 20rpx;
  background: $bg;
  border-radius: var(--radius-sketchy-md);
}

.duet-person {
  flex: 1;
  text-align: center;

  &.you { padding-right: 12rpx; }
  &.partner { padding-left: 12rpx; }
}

.duet-person-label {
  font-size: 22rpx;
  color: $muted;
  display: block;
  margin-bottom: 8rpx;
}

.duet-person-choice {
  font-size: 26rpx;
  color: $fg;
  font-weight: 550;
  line-height: 1.5;
}

.duet-vs {
  font-size: 28rpx;
  font-weight: 700;
  color: $accent;
  flex-shrink: 0;
}

.duet-actions {
  display: flex;
  gap: 16rpx;
  margin-top: 24rpx;
}

.duet-share-btn {
  flex: 1;
  padding: 22rpx;
  gap: 8rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0;
  line-height: 1.4;
  border-radius: var(--radius-btn-primary);

  &::after { border: none; }
}

.duet-retry-btn {
  flex: 1;
  padding: 22rpx;
  text-align: center;
}

/* ═══════════════════════════════════════════════ */
/* 策略抽屉 — 半屏固定 */
/* ═══════════════════════════════════════════════ */
.strategy-overlay {
  position: fixed;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(61, 50, 40, 0.4);
  z-index: 1000;
}

.strategy-drawer {
  position: absolute;
  left: 0; right: 0; bottom: 0;
  height: 55vh;
  background: #FFFEF9;
  border-radius: 32rpx 32rpx 0 0;
  box-shadow: 0 -4rpx 20rpx rgba(61, 50, 40, 0.15);
  display: flex;
  flex-direction: column;
  animation: slideUp 0.3s ease-out;
  overflow: hidden;
}

@keyframes slideUp {
  from { transform: translateY(100%); }
  to { transform: translateY(0); }
}

/* 固定头部 */
.drawer-fixed-head {
  flex-shrink: 0;
  padding-bottom: 8rpx;
  border-bottom: 1rpx solid $border-soft;
}

.drawer-header {
  display: flex;
  align-items: center;
  gap: 12rpx;
  padding: 24rpx 32rpx 10rpx;
}

.drawer-title {
  font-size: 32rpx;
  font-weight: 700;
  color: $fg;
}

.drawer-count {
  font-size: 22rpx;
  color: $accent;
  font-weight: 600;
  background: $accent-soft;
  padding: 4rpx 14rpx;
  border-radius: 20rpx;
}

.drawer-close {
  margin-left: auto;
  padding: 8rpx;
}

.category-bar {
  white-space: nowrap;
  padding: 4rpx 32rpx 14rpx;
}

.category-tag {
  display: inline-block;
  padding: 12rpx 22rpx;
  margin-right: 12rpx;
  border-radius: var(--radius-sketchy-sm);
  font-size: 22rpx;
  color: $muted;
  background: $surface;
  border: 1.5rpx dashed $border;
  transition: all var(--duration-fast);

  &.active { font-weight: 600; border-style: solid; }
  &.cat-emotion.active { color: $crayon-peach; background: $crayon-peach-soft; border-color: $crayon-peach; }
  &.cat-rule.active { color: $crayon-lavender; background: $crayon-lavender-soft; border-color: $crayon-lavender; }
  &.cat-study.active { color: $crayon-sky; background: $crayon-sky-soft; border-color: $crayon-sky; }
  &.cat-habit.active { color: $crayon-mint; background: $crayon-mint-soft; border-color: $crayon-mint; }
  &.cat-social.active { color: $crayon-rose; background: $crayon-rose-soft; border-color: $crayon-rose; }
  &.cat-independence.active { color: $crayon-sky; background: $crayon-sky-soft; border-color: $crayon-sky; }
  &.cat-all.active { color: $accent; background: $accent-soft; border-color: $accent; }
}

/* 可滚动内容 */
.strategy-scroll {
  flex: 1;
  padding: 16rpx 32rpx 32rpx;
  overflow-y: auto;
  -webkit-overflow-scrolling: touch;
}

/* 策略卡片 — 场景+微行动 双行极简 */
.strategy-card {
  padding: 24rpx 26rpx;
  margin-bottom: 14rpx;
}

.strategy-meta-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12rpx;
}

.strategy-cat-tag {
  font-size: 20rpx;
  font-weight: 600;
  padding: 4rpx 14rpx;
  border-radius: var(--radius-sketchy-sm);
  letter-spacing: 0.02em;
  &.cat-emotion { background: $crayon-peach-soft; color: $crayon-peach; }
  &.cat-rule { background: $crayon-lavender-soft; color: $crayon-lavender; }
  &.cat-study { background: $crayon-sky-soft; color: $crayon-sky; }
  &.cat-habit { background: $crayon-mint-soft; color: $crayon-mint; }
  &.cat-social { background: $crayon-rose-soft; color: $crayon-rose; }
  &.cat-independence { background: $crayon-sky-soft; color: $crayon-sky; }
  &.cat-general, &.cat-other { background: $bg; color: $muted; }
}

.strategy-date-text {
  font-size: 20rpx;
  color: $muted;
}

.strategy-scene-title {
  font-size: 28rpx;
  font-weight: 700;
  color: $fg;
  line-height: 1.4;
  display: block;
  margin-bottom: 10rpx;
}

.strategy-action-text {
  font-size: 26rpx;
  color: $accent;
  line-height: 1.7;
  display: block;
  padding: 14rpx 18rpx;
  background: $accent-soft;
  border-radius: var(--radius-sketchy-sm);
  border-left: 4rpx solid $accent;
}

/* 本周微行动清单 */
.weekly-actions {
  background: linear-gradient(135deg, $accent-soft, #FFF5F3);
  border-radius: var(--radius-sketchy-md);
  padding: 24rpx;
  margin-bottom: 20rpx;
  border: 1.5rpx dashed $accent;
}

.weekly-actions-head {
  display: flex;
  align-items: center;
  gap: 8rpx;
  margin-bottom: 18rpx;
}

.weekly-actions-title {
  font-size: 26rpx;
  font-weight: 700;
  color: $accent;
}

.weekly-actions-count {
  font-size: 20rpx;
  color: $muted;
  background: $bg;
  padding: 2rpx 12rpx;
  border-radius: 16rpx;
}

.weekly-action-item {
  display: flex;
  align-items: flex-start;
  gap: 12rpx;
  padding: 10rpx 0;
}

.weekly-action-num {
  flex-shrink: 0;
  width: 32rpx;
  height: 32rpx;
  line-height: 32rpx;
  text-align: center;
  border-radius: 50%;
  background: $accent;
  color: #fff;
  font-size: 20rpx;
  font-weight: 700;
}

.weekly-action-text {
  flex: 1;
  font-size: 24rpx;
  color: $fg;
  line-height: 1.5;
}

.weekly-divider {
  height: 1rpx;
  background: $border-soft;
  margin: 16rpx 0 4rpx;
}

.strategy-footer { display: flex; justify-content: flex-end; margin-top: 8rpx; }

.tried-btn {
  display: flex;
  align-items: center;
  gap: 4rpx;
  padding: 8rpx 18rpx;
  border-radius: var(--radius-sketchy-sm);
  font-size: 22rpx;
  color: $accent;
  font-weight: 550;
  border: 2rpx dashed $accent;
  background: transparent;
  transition: all var(--duration-fast);

  &.tried { color: $muted; background: $bg; border-color: $border-soft; }
}

/* 加载 / 空态 */
.strat-loading {
  flex: 1;
  padding: 16rpx 32rpx;
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.strat-empty {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: flex-start;
  gap: 12rpx;
  padding: 48rpx 32rpx 32rpx;
}

.strat-empty-text { font-size: 26rpx; color: $muted; font-weight: 550; }
.strat-empty-sub { font-size: 22rpx; color: $muted; }

/* 空态示例策略卡 — 预览收藏后的样子 */
.example-strategy {
  width: 100%;
  margin-top: 28rpx;
  padding: 24rpx 26rpx;
  background: $surface;
  border: 1.5rpx dashed $border;
  border-radius: var(--radius-sketchy-md);
  opacity: 0.65;
  position: relative;
}

.example-badge {
  position: absolute;
  top: 0;
  right: 0;
  font-size: 18rpx;
  font-weight: 600;
  color: #fff;
  background: $crayon-kraft;
  border-radius: 0 var(--radius-sketchy-md) 0 var(--radius-sketchy-sm);
  padding: 4rpx 14rpx;
}

.example-hint {
  margin-top: 16rpx;
  font-size: 22rpx;
  color: $muted;
}

.sketchy-skeleton { padding: 22rpx 24rpx; background: $surface; border-radius: var(--radius-sketchy-md); }
.skel-text { width: 75%; }
</style>
