<template>
  <view class="page-container">
    <!-- 加载骨架屏 — 彩色涂鸦 placeholder -->
    <view class="card sketchy-skeleton" v-if="loading">
      <view class="skel-line skel-title"></view>
      <view class="skel-line skel-desc"></view>
      <view class="skel-line skel-desc skel-short"></view>
      <view class="skel-option" v-for="i in 3" :key="i"></view>
    </view>

    <!-- 加载失败：如实告知 + 可重试（不伪造已测评态） -->
    <view class="card load-failed-card" v-else-if="loadFailed">
      <AppIcon name="close-circle" :size="40" color="#E8815A" />
      <text class="load-failed-title">没能加载出来</text>
      <text class="load-failed-desc">网络好像不太稳定，检查一下再试试吧</text>
      <view class="btn-primary load-failed-btn" @click="initPage">
        <text>重新加载</text>
      </view>
    </view>

    <!-- 空态：未完成评估 -->
    <view class="empty-guide" v-else-if="!hasAssessment">
      <view class="empty-guide-icon">
        <AppIcon name="compass" :size="56" color="#E8815A" />
      </view>
      <text class="empty-guide-title">发现你的育儿风格</text>
      <text class="empty-guide-desc">完成 2 分钟的风格探索，AI 将为你定制每日场景训练</text>
      <view class="btn-primary empty-guide-btn" @click="goToAssessment">
        <AppIcon name="sparkle" :size="20" color="#fff" />
        <text>开始探索</text>
      </view>
    </view>

    <!-- 已评估状态：雷达图 + 场景训练 -->
    <template v-else>
      <!-- 成长雷达图 — 紧凑模式 -->
      <view class="radar-section">
        <RadarChart
          :dimensions="radarDimensions"
          :avatarUrl="userStore.userInfo.avatarUrl"
          :mini="!radarExpanded"
          :compact="radarExpanded"
          @expand="radarExpanded = true"
          @dimensionClick="onRadarDimensionClick"
        />
      </view>

      <!-- 今日场景卡 -->
      <template v-if="currentScene">
        <!-- 涂鸦波浪分隔 -->
        <view class="doodle-divider" />

        <view class="card scene-card card-tilt-left" id="scene-card">
        <view class="scene-header">
          <view class="scene-badges">
            <text class="pill pill-scene">今日场景</text>
            <text class="pill pill-category" v-if="currentScene.categoryLabel">{{ currentScene.categoryLabel }}</text>
          </view>
          <text class="scene-refresh" @click="refreshScene">
            换一个<text v-if="dailyRefreshLeft > 0">（{{ dailyRefreshLeft }} 次）</text>
          </text>
        </view>

        <view class="scene-body">
          <text class="scene-title">{{ currentScene.title }}</text>
          <text class="scene-description" v-if="currentScene.description">{{ currentScene.description }}</text>
        </view>

        <view class="scene-options">
          <view
            v-for="(option, idx) in currentScene.options"
            :key="idx"
            class="option-item"
            :class="{
              'option-selected': selectedOption === idx,
              'option-disabled': selectedOption >= 0,
              [`option-color-${idx}`]: true
            }"
            @click="selectOption(idx)"
          >
            <text class="option-label">{{ ['A', 'B', 'C', 'D'][idx] }}</text>
            <text class="option-text">{{ typeof option === 'string' ? option : option.text || option }}</text>
          </view>
        </view>
      </view>

      <!-- AI 反馈区 — 精简 2 层卡片 -->
      <view class="card feedback-card card-tilt-right" v-if="feedbackVisible" id="feedback-card">
        <!-- 第一层：情绪拥抱 + 模式识别（一句话） -->
        <view class="feedback-embrace">
          <AppIcon name="sparkle" :size="18" color="#E8815A" />
          <text class="feedback-text">{{ feedbackSummary }}</text>
        </view>

        <!-- 第二层：今晚微行动 — 独立高亮卡片 -->
        <view class="micro-action-card" v-if="microAction">
          <view class="micro-action-label">
            <AppIcon name="pencil-doodle" :size="14" color="#fff" />
            <text>今晚就能用</text>
          </view>
          <text class="micro-action-text">{{ microAction }}</text>
        </view>

        <!-- 展开详情 — 3 层折叠 -->
        <view class="feedback-expand" @click="expanded = !expanded">
          <text class="feedback-expand-text">{{ expanded ? '收起分析' : '看看风格分析' }}</text>
          <AppIcon :name="expanded ? 'chevron-down' : 'chevron-right'" :size="14" color="#8B7D6E" />
        </view>

        <view class="feedback-detail" v-if="expanded && feedbackDetail">
          <view class="detail-block" :class="`detail-accent-${bi}`" v-for="(block, bi) in detailBlocks" :key="bi">
            <text class="detail-title">{{ block.label }}</text>
            <text class="detail-text">{{ block.text }}</text>
          </view>
        </view>

        <view class="feedback-actions">
          <view class="action-btn secondary" @click="refreshScene">
            <text>换个场景</text>
          </view>
          <view class="action-btn primary" @click="doCollect">
            <AppIcon :name="isCollected ? 'heart-doodle' : 'star-outline'" :size="18" color="#fff" />
            <text>{{ isCollected ? '已收藏' : '收藏策略' }}</text>
          </view>
        </view>

        <!-- 再看一次：换个角度 -->
        <view class="rethink-entry" @click="rethinkOpen = !rethinkOpen">
          <view class="rethink-entry-inner">
            <AppIcon name="chat-bubble-doodle" :size="16" color="#9B8EC7" />
            <text class="rethink-entry-text">再看一次：换个角度看同一个选择</text>
            <AppIcon :name="rethinkOpen ? 'chevron-down' : 'chevron-right'" :size="14" color="#8B7D6E" />
          </view>
        </view>

        <view class="rethink-panel" v-if="rethinkOpen">
          <view class="rethink-tabs">
            <view class="rethink-tab" :class="{ active: rethinkTab === 'perspective' }" @click="rethinkTab = 'perspective'">
              <text>换个视角</text>
            </view>
            <view class="rethink-tab" :class="{ active: rethinkTab === 'choice' }" @click="rethinkTab = 'choice'">
              <text>换个选择</text>
            </view>
          </view>

          <!-- 换视角 -->
          <template v-if="rethinkTab === 'perspective'">
            <view class="perspective-options">
              <view
                class="perspective-btn"
                :class="{ active: perspectiveActive === 'developmental' }"
                @click="loadPerspective('developmental')"
              >
                <text class="perspective-btn-title">发展视角 · 孩子现在怎么想</text>
                <text class="perspective-btn-desc">从认知发展阶段理解孩子的行为</text>
              </view>
              <view
                class="perspective-btn"
                :class="{ active: perspectiveActive === 'communicative' }"
                @click="loadPerspective('communicative')"
              >
                <text class="perspective-btn-title">沟通视角 · 我该怎么开口</text>
                <text class="perspective-btn-desc">把话说进孩子心里</text>
              </view>
            </view>

            <view class="perspective-loading" v-if="perspectiveLoading">
              <view class="loading-dots">
                <view class="dot dot-peach"></view>
                <view class="dot dot-mint"></view>
                <view class="dot dot-lavender"></view>
              </view>
              <text class="loading-text">AI 正在换个角度看...</text>
            </view>

            <view class="perspective-result" v-if="perspectiveResult && !perspectiveLoading">
              <text class="perspective-result-title">{{ PERSPECTIVE_TITLES[perspectiveActive] }}</text>
              <text class="perspective-result-text">{{ perspectiveResult.insight }}</text>
              <view class="perspective-micro-action" v-if="perspectiveResult.microAction">
                <text class="perspective-micro-label">试试这么说</text>
                <text class="perspective-micro-text">{{ perspectiveResult.microAction }}</text>
              </view>
            </view>
          </template>

          <!-- 换选择 -->
          <template v-if="rethinkTab === 'choice'">
            <view class="choice-options" v-if="!whatIfResult && !whatIfLoading">
              <view
                class="choice-btn"
                v-for="opt in unselectedOptions"
                :key="opt.index"
                @click="loadWhatIfOption(opt.index)"
              >
                <text class="choice-btn-label">{{ opt.label }}</text>
                <text class="choice-btn-text">{{ opt.text }}</text>
              </view>
            </view>

            <view class="perspective-loading" v-if="whatIfLoading">
              <view class="loading-dots">
                <view class="dot dot-peach"></view>
                <view class="dot dot-mint"></view>
                <view class="dot dot-lavender"></view>
              </view>
              <text class="loading-text">AI 正在穿越平行宇宙...</text>
            </view>

            <view class="whatif-result" v-if="whatIfResult && !whatIfLoading">
              <view class="whatif-section" v-if="whatIfResult.alternativeOutcome">
                <text class="whatif-title">🪞 平行宇宙里的你</text>
                <text class="whatif-text">{{ whatIfResult.alternativeOutcome }}</text>
              </view>
              <view class="whatif-section" v-if="whatIfResult.keyInsight">
                <text class="whatif-title">💡 核心差异</text>
                <text class="whatif-text">{{ whatIfResult.keyInsight }}</text>
              </view>
              <view class="whatif-section" v-if="whatIfResult.styleComparison">
                <text class="whatif-title">🎨 风格对比</text>
                <text class="whatif-text">{{ whatIfResult.styleComparison }}</text>
              </view>
            </view>
          </template>
        </view>

        <view class="completion-hint" v-if="scenesCompleted">
          <AppIcon name="sparkle" :size="16" color="#7EB8A0" />
          <text>{{ trainingSaved ? '今日训练完成' : '网络不佳，本次训练未保存' }}</text>
          <text class="completion-link" @click="showDrawer = true">查看本周回顾</text>
        </view>
      </view>

      <!-- 提交中加载 — 彩色铅笔屑 -->
      <view class="feedback-loading" v-if="submitting">
        <view class="loading-dots">
          <view class="dot dot-peach"></view>
          <view class="dot dot-mint"></view>
          <view class="dot dot-lavender"></view>
          <view class="dot dot-butter"></view>
        </view>
        <text class="loading-text">AI 正在分析你的选择...</text>
      </view>
    </template>

    <!-- 无场景（异常） -->
    <view class="empty-state" v-else>
      <AppIcon name="empty" :size="40" color="#8B7D6E" />
      <text class="empty-state-title">暂无场景</text>
      <text class="empty-state-desc">今天的场景正在准备中，稍后再来看看</text>
    </view>

      <!-- 今晚行动卡 — butter 虚线 + 7 天点条（PRD §7.1；开关关闭/无数据/已忽略时整体不渲染） -->
      <view class="card tonight-card" v-if="actionCardVisible">
        <view class="tonight-head">
          <text class="pill pill-tonight">{{ tonightCard.isYesterday ? '昨晚说好的一件事' : '🌙 今晚行动' }}</text>
        </view>
        <text class="tonight-text">{{ tonightCard.actionText }}</text>
        <view class="tonight-strip" v-if="trajectory && trajectory.days && trajectory.days.length">
          <view
            v-for="d in trajectory.days"
            :key="d.date"
            class="strip-dot"
            :class="`strip-${d.state}`"
          />
        </view>
        <view class="tonight-foot">
          <view class="tonight-cta" v-if="tonightCard.isYesterday" @click="openSheetFromCard">
            <text>顺手回一下</text>
          </view>
          <text class="tonight-streak" v-if="trajectory && trajectory.streakDone > 0">连着 {{ trajectory.streakDone }} 天有行动</text>
          <text class="tonight-dismiss" @click="dismissTonight">稍后再说</text>
        </view>
      </view>
    </template>

    <!-- 试过了吗弹层 — 每日一次，逐条 ≤3（PRD §7.2） -->
    <view class="checkin-overlay" v-if="sheetVisible" @touchmove.stop.prevent>
      <view class="checkin-sheet">
        <template v-if="currentCheckin">
          <text class="checkin-question">昨晚说的「{{ currentCheckin.actionText }}」，做了吗？</text>
          <view class="checkin-btns" v-if="sheetStep === 'ask'">
            <view class="checkin-btn checkin-yes" @click="answerDone">
              <text>做了</text>
            </view>
            <view class="checkin-btn checkin-no" @click="answerNotDone">
              <text>没做</text>
            </view>
          </view>
          <template v-else>
            <text class="checkin-sub">孩子接得怎么样？</text>
            <view class="checkin-btns">
              <view class="checkin-btn checkin-smooth" @click="submitCheckin('done', 'effective')">
                <text>顺</text>
              </view>
              <view class="checkin-btn checkin-rough" @click="submitCheckin('done', 'not_effective')">
                <text>不太顺</text>
              </view>
            </view>
            <input
              class="checkin-note-input"
              v-model="checkinNote"
              placeholder="想说一句也可以（可选）"
              :maxlength="200"
            />
          </template>
          <view class="checkin-meta">
            <text class="checkin-count" v-if="sheetQueue.length > 1">{{ sheetIndex + 1 }}/{{ sheetQueue.length }}</text>
            <text class="checkin-skip" @click="closeSheet">先不回了</text>
          </view>
        </template>
      </view>
    </view>

    <!-- 伴侣邀请入口 — 涂鸦链接 -->
    <view class="invite-entry" v-if="!loading && showInviteEntry" @click="enterInviteCode">
      <AppIcon name="arrow-right" :size="16" color="#E8815A" />
      <text class="invite-entry-text">收到伴侣邀请？点此输入邀请码</text>
    </view>

    <!-- 半屏抽屉：本周训练回顾 -->
    <DrawerSheet
      :visible="showDrawer"
      title="本周训练回顾"
      @update:visible="showDrawer = $event"
    >
      <view class="drawer-review">
        <view class="review-stats">
          <view class="review-stat" v-for="s in drawerStats" :key="s.label">
            <text class="review-num" :style="{ color: s.color }">{{ s.value }}</text>
            <text class="review-label">{{ s.label }}</text>
          </view>
        </view>
        <view class="review-categories" v-if="drawerCategories.length > 0">
          <text class="review-section-title">本周训练覆盖</text>
          <view class="review-tags">
            <text class="review-tag" v-for="cat in drawerCategories" :key="cat.key"
              :style="{ background: cat.covered ? cat.color : 'transparent', color: cat.covered ? '#fff' : '#8b7d72', borderColor: cat.color }">
              {{ cat.label }}
            </text>
          </view>
        </view>
        <view class="review-tip" v-if="drawerTip">
          <AppIcon name="sparkle" :size="16" color="#E8815A" />
          <text>{{ drawerTip }}</text>
        </view>
      </view>
      <template #footer>
        <view class="drawer-footer-btn" @click="showDrawer = false; refreshScene()">
          <AppIcon name="refresh" :size="16" color="#E8815A" />
          <text>再来一题</text>
        </view>
      </template>
    </DrawerSheet>
  </view>
</template>

<script setup>
import { ref, onMounted, computed, nextTick, watch } from 'vue'
import { onLoad, onShow, onShareAppMessage, onShareTimeline } from '@dcloudio/uni-app'
import { captureSourceChannel, getSourceChannel } from '@/utils/source-channel'
import { getTodaysScene, submitChoice, getFeedback, collectStrategy, getWeeklySummary, getPerspective, getWhatIf } from '@/api/scenario'
import { getLatestAssessment } from '@/api/assessment'
import { getMyMatchStatus } from '@/api/match'
import { getRadarData } from '@/api/profile'
import { getPendingActions, checkinAction, getActionTrajectory } from '@/api/microAction'
import { trackEvent } from '@/api/events'
import { useUserStore } from '@/store/user'
import AppIcon from '@/components/app-icon/app-icon.vue'
import RadarChart from '@/components/radar-chart/radar-chart.vue'
import DrawerSheet from '@/components/drawer-sheet/drawer-sheet.vue'

const userStore = useUserStore()

// 归因捕获：海报/卡片落地页（tabBar 首页）；onLoad 覆盖冷启动，onShow 覆盖 tabBar 复用实例热启动
onLoad((options) => captureSourceChannel(options))
onShow((options) => captureSourceChannel(options))

// 微行动闭环：每日 app_open 埋点 + 热启动刷新行动数据/弹层
onShow(() => {
  trackAppOpen()
  if (hasAssessment.value) loadMicroActions()
})

const CATEGORY_LABELS = {
  emotion: '情绪冲突', rule: '规则执行', study: '学习习惯',
  habit: '生活习惯', social: '社交冲突', independence: '自主独立'
}

const loading = ref(true)
const loadFailed = ref(false)
const submitting = ref(false)
const radarDimensions = ref({})
const weeklySummary = ref(null)
const hasAssessment = ref(false)
const currentScene = ref(null)
const selectedOption = ref(-1)
const feedbackVisible = ref(false)
const feedbackSummary = ref('')
const microAction = ref('')
const feedbackDetail = ref(null)
const currentRecordId = ref(null)
const expanded = ref(false)
const isCollected = ref(false)
const dailyRefreshLeft = ref(3)
const scenesCompleted = ref(false)
const trainingSaved = ref(true)
const excludedSceneIds = ref([])
const showInviteEntry = ref(true)
const showDrawer = ref(false)
const radarExpanded = ref(false)
const rethinkOpen = ref(false)
const rethinkTab = ref('perspective')
const perspectiveLoading = ref('')
const perspectiveActive = ref('')
const perspectiveResult = ref(null)
const whatIfLoading = ref(false)
const whatIfResult = ref(null)

// ── 今晚行动（微行动闭环，PRD action-loop v1.1）──
const microEnabled = ref(false)
const todayActions = ref([])
const yesterdayUncheckin = ref([])
const trajectory = ref(null)
const dismissedToday = ref(false)
const sheetVisible = ref(false)
const sheetQueue = ref([])
const sheetIndex = ref(0)
const sheetStep = ref('ask')       // ask → reaction（仅"做了"）
const checkinNote = ref('')
const checkinSubmitting = ref(false)

const tonightCard = computed(() => {
  if (!microEnabled.value) return null
  if (yesterdayUncheckin.value.length > 0) {
    return { ...yesterdayUncheckin.value[0], isYesterday: true }
  }
  const pendingToday = todayActions.value.filter(a => a.status === 'pending')
  if (pendingToday.length > 0) return { ...pendingToday[0], isYesterday: false }
  return null
})
const actionCardVisible = computed(() => !!tonightCard.value && !dismissedToday.value)
const currentCheckin = computed(() => sheetQueue.value[sheetIndex.value] || null)

function getSheetSeenKey() {
  const d = new Date()
  return `ma_sheet_seen_${d.getFullYear()}-${d.getMonth() + 1}-${d.getDate()}`
}

async function loadMicroActions() {
  try {
    const res = await getPendingActions()
    const data = res && res.data
    if (!data) return
    microEnabled.value = !!data.enabled
    todayActions.value = data.todayActions || []
    yesterdayUncheckin.value = data.yesterdayUncheckin || []
    if (!microEnabled.value) { trajectory.value = null; return }
    if (!dismissedToday.value) {
      const d = new Date()
      dismissedToday.value = !!uni.getStorageSync(`ma_dismiss_${d.getFullYear()}-${d.getMonth() + 1}-${d.getDate()}`)
    }
    loadTrajectory()
    maybeAutoOpenSheet()
    if (actionCardVisible.value && tonightCard.value) {
      const showKey = `ma_shown_${tonightCard.value.id}`
      if (!uni.getStorageSync(showKey)) {
        uni.setStorageSync(showKey, 1)
        trackEvent('micro_action_show', { id: tonightCard.value.id, category: tonightCard.value.scenarioCategory })
      }
    }
  } catch (e) {
    console.warn('[父母型格] 微行动数据加载失败（静默隐藏）:', e)
  }
}

async function loadTrajectory() {
  try {
    const res = await getActionTrajectory(7)
    if (res && res.data) trajectory.value = res.data
  } catch (_) {}
}

// 每日一次自动弹层：有昨日未回且当日未弹过 → 逐条（≤3）
function maybeAutoOpenSheet() {
  if (!microEnabled.value || yesterdayUncheckin.value.length === 0) return
  if (uni.getStorageSync(getSheetSeenKey())) return
  uni.setStorageSync(getSheetSeenKey(), 1)
  openSheet(yesterdayUncheckin.value.slice(0, 3))
  trackEvent('micro_action_sheet_show', { count: Math.min(yesterdayUncheckin.value.length, 3) })
}

function openSheet(queue) {
  if (!queue || queue.length === 0) return
  sheetQueue.value = queue
  sheetIndex.value = 0
  sheetStep.value = 'ask'
  checkinNote.value = ''
  sheetVisible.value = true
}

function openSheetFromCard() {
  if (tonightCard.value && tonightCard.value.isYesterday) {
    openSheet(yesterdayUncheckin.value.slice(0, 3))
  }
}

function answerDone() {
  sheetStep.value = 'reaction'
}

function answerNotDone() {
  submitCheckin('not_done', null)
}

async function submitCheckin(status, reaction) {
  if (checkinSubmitting.value) return
  const item = currentCheckin.value
  if (!item) { closeSheet(); return }
  checkinSubmitting.value = true
  try {
    const note = sheetStep.value === 'reaction' ? checkinNote.value.trim() : ''
    await checkinAction(item.id, { status, reaction, note })
    trackEvent('micro_action_checkin_submit', { id: item.id, status, reaction: reaction || null, has_note: !!note })
  } catch (err) {
    if (err && err.bizCode === 40901) {
      // 已反馈过 → 静默前进
    } else {
      console.warn('[父母型格] 行动回复提交失败:', err)
      uni.showToast({ title: '没保存上，稍后再试一次', icon: 'none' })
      checkinSubmitting.value = false
      return
    }
  }
  checkinSubmitting.value = false
  if (sheetIndex.value < sheetQueue.value.length - 1) {
    sheetIndex.value++
    sheetStep.value = 'ask'
    checkinNote.value = ''
  } else {
    closeSheet()
  }
  loadMicroActions()
}

function closeSheet() {
  sheetVisible.value = false
  sheetQueue.value = []
  sheetIndex.value = 0
  sheetStep.value = 'ask'
  checkinNote.value = ''
}

function dismissTonight() {
  dismissedToday.value = true
  const d = new Date()
  uni.setStorageSync(`ma_dismiss_${d.getFullYear()}-${d.getMonth() + 1}-${d.getDate()}`, 1)
}

// app_open：每日首次进首页上报一次
function trackAppOpen() {
  const d = new Date()
  const key = `ma_open_${d.getFullYear()}-${d.getMonth() + 1}-${d.getDate()}`
  if (!uni.getStorageSync(key)) {
    uni.setStorageSync(key, 1)
    trackEvent('app_open', { source_channel: getSourceChannel() })
  }
}

// 抽屉统计 — 基于雷达维度数据
const CAT_LABELS = { emotion: '情绪冲突', rule: '规则执行', study: '学习习惯', habit: '生活习惯', social: '社交冲突', independence: '自主独立' }
const CAT_COLORS = { emotion: '#9B8EC7', rule: '#7EA8C7', study: '#7EB8A0', habit: '#F0D875', social: '#E8815A', independence: '#D98B9E' }
const drawerStats = computed(() => {
  const s = weeklySummary.value || {}
  const stats = [
    { label: '本周训练', value: s.totalScenes || 0, color: '#7EB8A0' },
    { label: '累计收藏', value: s.totalCollections || 0, color: '#F0D875' },
    { label: '已尝试', value: s.triedStrategies || 0, color: '#D98B9E' }
  ]
  if (microEnabled.value && trajectory.value) {
    stats.push({ label: '近7天行动', value: `${trajectory.value.doneCount}/${trajectory.value.totalCount}`, color: '#E8815A' })
  }
  return stats
})
const drawerCategories = computed(() => {
  const breakdown = weeklySummary.value?.categoryBreakdown || {}
  return Object.entries(CAT_LABELS).map(([key, label]) => ({
    key, label,
    covered: (breakdown[key] || 0) > 0,
    color: CAT_COLORS[key]
  }))
})
const drawerTip = computed(() => {
  if (!scenesCompleted.value) return ''
  const uncovered = drawerCategories.value.filter(c => !c.covered)
  if (uncovered.length > 0) return `试试"${uncovered[0].label}"类场景，丰富你的育儿视角`
  return '你已覆盖主要训练类别，继续保持！'
})

async function loadWeeklySummary() {
  try {
    const res = await getWeeklySummary()
    if (res && res.data) weeklySummary.value = res.data
  } catch (e) {
    console.warn('[父母型格] 获取本周训练回顾失败:', e)
  }
}

// 打开抽屉时加载最新本周数据
watch(showDrawer, (v) => { if (v) loadWeeklySummary() })

const childAge = computed(() => {
  return userStore.defaultChild?.age || null
})

const detailBlocks = computed(() => {
  const d = feedbackDetail.value
  if (!d) return []
  const blocks = []
  if (d.analysis) blocks.push({ label: '情景分析', text: d.analysis })
  if (d.styleInsight) blocks.push({ label: '风格观察', text: d.styleInsight })
  if (d.weeklyChallenge) blocks.push({ label: '本周小挑战', text: d.weeklyChallenge })
  return blocks
})

// ── 再看一次：换视角 / 换选择 ──
const PERSPECTIVE_TITLES = {
  developmental: '发展视角 · 孩子现在怎么想',
  communicative: '沟通视角 · 我该怎么开口'
}
const unselectedOptions = computed(() => {
  const scene = currentScene.value
  if (!scene || !scene.options || selectedOption.value < 0) return []
  return scene.options
    .map((opt, idx) => ({
      index: idx,
      label: ['A', 'B', 'C', 'D'][idx],
      text: typeof opt === 'string' ? opt : opt.text || opt
    }))
    .filter(o => o.index !== selectedOption.value)
})

async function loadPerspective(perspective) {
  if (perspectiveLoading.value) return
  perspectiveLoading.value = perspective
  perspectiveActive.value = perspective
  perspectiveResult.value = null
  try {
    const res = await getPerspective(currentScene.value.scenarioId, perspective)
    if (res && res.data) {
      perspectiveResult.value = res.data
    } else {
      perspectiveResult.value = { insight: '换个角度看，也许会有新的发现。', microAction: '' }
    }
  } catch (e) {
    console.warn('[父母型格] 获取视角失败:', e)
    perspectiveResult.value = { insight: '换个角度看，也许会有新的发现。', microAction: '' }
  } finally {
    perspectiveLoading.value = ''
  }
}

async function loadWhatIfOption(optionIndex) {
  if (whatIfLoading.value) return
  whatIfLoading.value = true
  whatIfResult.value = null
  try {
    const res = await getWhatIf(currentScene.value.scenarioId, optionIndex)
    if (res && res.data) {
      whatIfResult.value = res.data
    } else {
      whatIfResult.value = { alternativeOutcome: '换一种选择，故事可能会不一样。', keyInsight: '', styleComparison: '' }
    }
  } catch (e) {
    console.warn('[父母型格] 换选择失败:', e)
    whatIfResult.value = { alternativeOutcome: '换一种选择，故事可能会不一样。', keyInsight: '', styleComparison: '' }
  } finally {
    whatIfLoading.value = false
  }
}

onMounted(async () => {
  await initPage()
})

async function initPage() {
  loading.value = true
  loadFailed.value = false
  try {
    const assessRes = await getLatestAssessment()
    if (assessRes && assessRes.data) {
      hasAssessment.value = true
      // 并行加载雷达数据和场景
      getRadarData().then(res => {
        if (res && res.data && res.data.dimensions) radarDimensions.value = res.data.dimensions
      }).catch(() => {})
      loadWeeklySummary()
      loadMicroActions()
      const todayKey = getTodayKey()
      const savedRefresh = uni.getStorageSync(`pt_refresh_${todayKey}`)
      dailyRefreshLeft.value = savedRefresh !== '' ? savedRefresh : 3
      const savedExcluded = uni.getStorageSync(`pt_excluded_${todayKey}`)
      if (savedExcluded) excludedSceneIds.value = JSON.parse(savedExcluded)
      await loadScene()
    } else {
      hasAssessment.value = false
    }
    try {
      const matchRes = await getMyMatchStatus()
      if (matchRes && matchRes.data) {
        showInviteEntry.value = (matchRes.data.status !== 'matched')
      }
    } catch (_) {
      showInviteEntry.value = true
    }
  } catch (e) {
    // 加载失败时无法判断是否已测评，展示失败态可重试——
    // 不再伪造「已测评」首页（雷达 + 场景卡）误导用户
    console.warn('[父母型格] 加载评估状态失败:', e)
    loadFailed.value = true
  } finally {
    loading.value = false
  }
}

async function loadScene() {
  try {
    const res = await getTodaysScene(childAge.value, excludedSceneIds.value)
    if (res && res.data) {
      currentScene.value = res.data
      currentScene.value.categoryLabel = CATEGORY_LABELS[res.data.category] || ''
    } else if (res) {
      currentScene.value = res
      currentScene.value.categoryLabel = CATEGORY_LABELS[res.category] || ''
    } else {
      useMockScene()
    }
  } catch (e) {
    console.warn('[父母型格] 获取今日场景失败，使用 mock:', e)
    useMockScene()
  }
}

function useMockScene() {
  currentScene.value = {
    id: 1,
    isMock: true,
    title: '孩子不想写作业，说"我好累"',
    description: '晚饭后，你提醒孩子该写作业了，他趴在沙发上说「我好累，今天不想写」。',
    category: 'study',
    categoryLabel: '学习习惯',
    options: [
      '先共情他的疲惫，聊聊今天学校发生了什么，再一起定个小目标',
      '严肃告诉他作业必须完成，累不是借口，可以写完再休息',
      '看他的确挺辛苦，今天就先不写了，明天再说',
      '随他自己决定，你继续忙自己的事'
    ]
  }
}

function getTodayKey() {
  const d = new Date()
  return `${d.getFullYear()}-${d.getMonth() + 1}-${d.getDate()}`
}

async function selectOption(idx) {
  if (selectedOption.value >= 0 || submitting.value) return
  selectedOption.value = idx
  submitting.value = true
  trainingSaved.value = true
  // 立刻滚到场景卡片底部，让用户看到加载动画
  nextTick(() => {
    uni.createSelectorQuery().select('#scene-card').boundingClientRect().exec((res) => {
      if (res[0]) {
        uni.pageScrollTo({ scrollTop: res[0].bottom + 120, duration: 350 })
      }
    })
  })
  try {
    // 离线 mock 场景（后端不可用时兜底）：跳过 API 提交/拉取，直接本地反馈（数据不落库）
    if (currentScene.value.isMock) {
      // 未落库 → 不能计入「训练完成」北极星埋点（否则会往必补数据里灌假样本）
      trainingSaved.value = false
      useMockFeedback(idx)
    } else {
      try {
        const choiceRes = await submitChoice(currentScene.value.scenarioId, idx, childAge.value)
        if (choiceRes && choiceRes.data) currentRecordId.value = choiceRes.data.recordId
      } catch (e) {
        // 提交失败：本地 mock 反馈照常展示（离线体验设计），但训练记录未落库需如实标注
        console.warn('[父母型格] 提交选择 API 失败:', e)
        trainingSaved.value = false
        uni.showToast({ title: '网络不佳，本次训练暂未保存', icon: 'none', duration: 2500 })
      }
      try {
        const res = await getFeedback(currentScene.value.scenarioId, currentRecordId.value)
        if (res && res.data) {
          const fb = res.data
          feedbackSummary.value = fb.summary || fb.feedbackSummary || generateLocalSummary(idx)
          // 尝试从 feedbackDetail JSON 中提取 microAction
          let detailObj = {}
          try {
            const rawDetail = fb.feedbackDetail || fb.detail || '{}'
            detailObj = typeof rawDetail === 'string' ? JSON.parse(rawDetail) : rawDetail
          } catch (_) {}
          microAction.value = fb.microAction || detailObj.microAction || ''
          feedbackDetail.value = {
            analysis: detailObj.analysis || fb.analysis || '',
            styleInsight: detailObj.styleInsight || fb.styleInsight || '',
            weeklyChallenge: detailObj.weeklyChallenge || fb.weeklyChallenge || ''
          }
        } else if (res) {
          feedbackSummary.value = res.summary || res.feedbackSummary || generateLocalSummary(idx)
          let detailObj = {}
          try {
            const rawDetail = res.feedbackDetail || res.detail || '{}'
            detailObj = typeof rawDetail === 'string' ? JSON.parse(rawDetail) : rawDetail
          } catch (_) {}
          microAction.value = res.microAction || detailObj.microAction || ''
          feedbackDetail.value = {
            analysis: detailObj.analysis || res.analysis || '',
            styleInsight: detailObj.styleInsight || res.styleInsight || '',
            weeklyChallenge: detailObj.weeklyChallenge || res.weeklyChallenge || ''
          }
        } else {
          useMockFeedback(idx)
        }
      } catch (e) { console.warn('[父母型格] 获取反馈失败:', e); useMockFeedback(idx) }
    }
    feedbackVisible.value = true
    expanded.value = false
    scenesCompleted.value = true
    // 训练完成埋点：仅真实落库的训练计入（离线 mock 不计）
    if (trainingSaved.value) {
      trackEvent('scenario_training_complete', { category: currentScene.value.category || 'general' })
    }
    // 训练成功后行动记录已生成 → 后台刷新行动卡与轨迹（不阻塞反馈展示）
    loadMicroActions()
    // 后台刷新雷达数据
    getRadarData().then(res => {
      if (res && res.data && res.data.dimensions) radarDimensions.value = res.data.dimensions
    }).catch(() => {})
  } finally { submitting.value = false }
}

function useMockFeedback(idx) {
  const feedbacks = {
    0: { summary: '抱抱你，连续喊了三次都没反应，任何家长都会着急——你选择了先理解再引导，这是高共情的温暖型反应。', microAction: '"我知道你今天很累，我们先休息 5 分钟，喝点水，然后再一起看看作业有什么，好吗？"', detail: { analysis: '当孩子表达疲惫时，"先共情再行动"的方式能有效降低孩子的防御心理。你选择先理解他的感受，这让接下来的沟通有了一个好的起点。', styleInsight: '你的回应中体现了"高回应度"的温暖型特质。建议在日常沟通中保持这份共情力，同时有意识地加入一点"温和的边界"。', weeklyChallenge: '本周试试每天睡前给孩子一个"描述式肯定"：不说"你真棒"，而是说出你观察到的一个具体行为。' } },
    1: { summary: '规则清晰的家长是孩子安全感的重要来源——你选择了直接行动，这体现了你对"秩序和效率"的高要求。', microAction: '"我知道你还想玩，同时已经到了约定的时间。现在是你自己关，还是我来关？"', detail: { analysis: '规则导向的回应虽然能快速解决问题，但可能让孩子觉得自己的感受未被重视。', styleInsight: '你的回应体现了"高要求度"的特质。清晰明确的规则让孩子有安全感。如果能偶尔在规则前先接住孩子的情绪，你的引导力量会加倍。', weeklyChallenge: '本周试试每天至少有 1 次，在下指令前先说一句共情的话。' } },
    2: { summary: '心疼孩子是爱的本能——你选择了给孩子空间，这来自于你内心对孩子的深深信任。', microAction: '"你今天真的很累，那我们只把最重要的那道题完成，完成了妈妈给你一个大大的拥抱，好不好？"', detail: { analysis: '允许孩子跳过作业是出于爱和体谅。但孩子可能逐渐形成"累了就可以不做"的模式。', styleInsight: '你的回应体现了"高回应度"的自由暖阳型特质。如果能偶尔加入一条小小的边界，孩子会更有方向感。', weeklyChallenge: '本周挑 1 条最重要的底线，温和而坚定地守住它。' } },
    3: { summary: '给孩子自主权是一种难得的育儿智慧——你选择了不干预，这培养了他的独立性。', microAction: '"你觉得自己今天还有精力写作业吗？如果需要我帮忙就叫我，我在旁边陪你。"', detail: { analysis: '放手让孩子自己决定是他的成长机会。但如果长期缺少关注，孩子可能会把"自主"理解为"不被在意"。', styleInsight: '你的回应体现了"低干预"的放手型特质。每天花哪怕 10 分钟的"专属时间"，就能让孩子感受到你的关注。', weeklyChallenge: '本周试试每天给孩子 10 分钟的"专属时间"——放下手机，他说了算。' } }
  }
  const fb = feedbacks[idx] || feedbacks[0]
  feedbackSummary.value = fb.summary; microAction.value = fb.microAction; feedbackDetail.value = fb.detail
}

function generateLocalSummary(idx) {
  const summaries = ['你习惯先"接住情绪"再解决问题，这在亲子沟通中是非常有效的一步。', '你更关注规则和结果。偶尔先问问孩子的感受，再给出要求，效果会更好。', '你很心疼孩子，不想给他太大压力。不过偶尔的"温和坚持"能帮孩子建立重要习惯。', '你给孩子空间自主决定，这培养了他的独立性。偶尔多一点关注和陪伴，会让孩子感受到更多支持。']
  return summaries[idx] || summaries[0]
}

async function doCollect() {
  if (isCollected.value) return
  if (!currentRecordId.value) { uni.showToast({ title: '离线场景暂不能收藏', icon: 'none' }); return }
  try {
    await collectStrategy(currentRecordId.value, currentScene.value.title, JSON.stringify({ summary: feedbackSummary.value, analysis: feedbackDetail.value?.analysis || '', alternative: feedbackDetail.value?.alternative || '', styleInsight: feedbackDetail.value?.styleInsight || '', weeklyChallenge: feedbackDetail.value?.weeklyChallenge || '' }), currentScene.value.category || 'general')
    isCollected.value = true
    uni.showToast({ title: '已收藏到工具箱', icon: 'success' })
  } catch (e) { console.warn('[父母型格] 收藏 API 失败:', e); isCollected.value = false; uni.showToast({ title: '收藏失败，请稍后重试', icon: 'none' }) }
}

async function refreshScene() {
  if (dailyRefreshLeft.value <= 0) { uni.showToast({ title: '今日换场景次数已用完', icon: 'none' }); return }
  if (currentScene.value) excludedSceneIds.value.push(currentScene.value.scenarioId)
  dailyRefreshLeft.value--
  selectedOption.value = -1; feedbackVisible.value = false; expanded.value = false; isCollected.value = false; feedbackSummary.value = ''; microAction.value = ''; feedbackDetail.value = null
  rethinkOpen.value = false; rethinkTab.value = 'perspective'; perspectiveLoading.value = ''; perspectiveActive.value = ''; perspectiveResult.value = null; whatIfLoading.value = false; whatIfResult.value = null
  const todayKey = getTodayKey()
  uni.setStorageSync(`pt_refresh_${todayKey}`, dailyRefreshLeft.value)
  uni.setStorageSync(`pt_excluded_${todayKey}`, JSON.stringify(excludedSceneIds.value))
  await loadScene()
  uni.pageScrollTo({ scrollTop: 0, duration: 200 })
}

function goToAssessment() { uni.navigateTo({ url: '/subpackages/assessment/assessment' }) }

// 雷达图维度点击 → 跳转相关功能页
const DIM_ROUTES = {
  styleAwareness: '/subpackages/assessment/result',
  scenarioPractice: null,
  emotionalWisdom: null,
  boundarySetting: null,
  strategyCollection: '/pages/toolbox/toolbox',
  actionConversion: '/pages/toolbox/toolbox',
  partnerResonance: '/pages/mine/mine'
}
function onRadarDimensionClick(dimKey) {
  const url = DIM_ROUTES[dimKey]
  if (!url) return  // null = 无跳转（留在当前页）
  if (url === '/pages/mine/mine' || url === '/pages/toolbox/toolbox') {
    uni.switchTab({ url })
  } else {
    uni.navigateTo({ url })
  }
}

function enterInviteCode() {
  uni.showModal({ title: '输入邀请码', editable: true, placeholderText: '请输入伴侣发送的邀请码', success: (res) => { if (res.confirm && res.content) { uni.navigateTo({ url: `/subpackages/match/invite-landing?inviteCode=${res.content.trim().toUpperCase()}` }) } } })
}

onShareAppMessage(() => ({ title: '父母型格 — 发现你的育儿风格', path: '/pages/index/index', imageUrl: 'https://fm.demo-dev.cn/static/parent-type.png' }))
onShareTimeline(() => ({ title: '父母型格 — 发现你的育儿风格', imageUrl: 'https://fm.demo-dev.cn/static/parent-type.png' }))
</script>

<style lang="scss" scoped>
.page-container {
  padding: 32rpx;
  padding-top: calc(var(--status-bar-height) + 90rpx + 24rpx);
  min-height: 100vh;
  background: transparent;
}

/* ── 成长雷达 — 紧凑模式 ── */
.radar-section {
  margin-top: 16rpx;
  margin-bottom: 24rpx;
  padding: 8rpx;
  background: $surface;
  border-radius: var(--radius-sketchy-md);
  border: 2rpx dashed rgba($color: #C4A882, $alpha: 0.3);
  box-shadow: var(--shadow-doodle-sm);
}

/* ── 彩铅骨架屏 ── */
.sketchy-skeleton {
  padding: 40rpx;
  transform: var(--tilt-left);
}
.skel-line {
  height: 26rpx;
  background: linear-gradient(90deg,
    $crayon-peach-soft 0%, $crayon-lavender-soft 30%, $crayon-mint-soft 60%, $crayon-peach-soft 100%);
  background-size: 300% 100%;
  animation: crayonShimmer 2s ease-in-out infinite;
  border-radius: var(--radius-sketchy-xs);
  margin-bottom: 20rpx;
}
.skel-title { width: 60%; height: 34rpx; }
.skel-desc { width: 85%; }
.skel-short { width: 50%; }
.skel-option {
  height: 84rpx;
  background: linear-gradient(90deg,
    $crayon-butter-soft 0%, $crayon-sky-soft 30%, $crayon-butter-soft 100%);
  background-size: 300% 100%;
  animation: crayonShimmer 2s ease-in-out infinite;
  animation-delay: 0.3s;
  border-radius: var(--radius-sketchy-sm);
  margin-bottom: 16rpx;
}

/* ── 空态引导 ── */
.load-failed-card {
  margin: 120rpx 32rpx 40rpx;
  padding: 48rpx 32rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}
.load-failed-title {
  font-size: 32rpx;
  font-weight: 700;
  color: $fg;
  margin-top: 20rpx;
}
.load-failed-desc {
  font-size: 26rpx;
  color: $muted;
  margin-top: 12rpx;
  line-height: 1.6;
}
.load-failed-btn {
  margin-top: 32rpx;
}

.empty-guide {
  text-align: center;
  padding: 120rpx 48rpx 40rpx;
}
.empty-guide-icon {
  width: 136rpx;
  height: 136rpx;
  border-radius: var(--radius-sketchy-xl);
  background: $crayon-peach-soft;
  border: var(--border-doodle-dashed);
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 36rpx;
  box-shadow: var(--shadow-doodle-sm);
  transform: rotate(-0.6deg);
}
.empty-guide-title {
  font-size: 40rpx;
  font-weight: 700;
  color: $fg;
  letter-spacing: var(--tracking-normal);
  display: block;
  margin-bottom: 16rpx;
}
.empty-guide-desc {
  font-size: 28rpx;
  color: $muted;
  line-height: 1.6;
  display: block;
  margin-bottom: 52rpx;
}
.empty-guide-btn {
  display: inline-flex;
  gap: 12rpx;
  padding: 26rpx 72rpx;
  font-size: 30rpx;
}

/* ── 场景卡 ── */
.scene-card {
  margin-bottom: 32rpx;
}
.scene-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 28rpx;
}
.scene-badges {
  display: flex;
  align-items: center;
  gap: 12rpx;
}
.pill {
  padding: 8rpx 22rpx;
  border-radius: var(--radius-sketchy-sm);
  font-size: 22rpx;
  font-weight: 600;
  letter-spacing: var(--tracking-normal);
}
.pill-scene {
  background: $crayon-peach-soft;
  color: $crayon-peach;
  border: 1.5rpx dashed $crayon-peach;
}
.pill-category {
  background: $crayon-butter-soft;
  color: $crayon-warning;
  border: 1.5rpx dashed $crayon-warning;
}
.scene-refresh {
  font-size: 24rpx;
  color: $muted;
}
.scene-body {
  margin-bottom: 32rpx;
}
.scene-title {
  font-size: 38rpx;
  font-weight: 700;
  color: $fg;
  line-height: 1.4;
  letter-spacing: var(--tracking-tight);
  display: block;
  margin-bottom: 14rpx;
}
.scene-description {
  font-size: 28rpx;
  color: $muted;
  line-height: 1.7;
  display: block;
}

/* ── 选项按钮 — 四色涂鸦 ── */
.scene-options {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}
.option-item {
  display: flex;
  align-items: flex-start;
  gap: 18rpx;
  padding: 28rpx;
  border: 2rpx solid $border;
  border-radius: var(--radius-sketchy-sm);
  background: $surface;
  transition: all var(--duration-fast) var(--ease-out);
  transform: rotate(0deg);

  &:active {
    transform: scale(0.98) rotate(-0.2deg);
  }
}
/* 每个选项不同的铅笔颜色点缀 */
.option-color-0 .option-label { background: $crayon-peach-soft; color: $crayon-peach; }
.option-color-1 .option-label { background: $crayon-mint-soft; color: $crayon-mint; }
.option-color-2 .option-label { background: $crayon-lavender-soft; color: $crayon-lavender; }
.option-color-3 .option-label { background: $crayon-butter-soft; color: $crayon-warning-deep; }

.option-selected {
  border-color: $accent;
  border-style: dashed;
  background: $accent-soft;

  &.option-color-0 .option-label { background: $crayon-peach; color: #ffffff; }
  &.option-color-1 .option-label { background: $crayon-mint; color: #ffffff; }
  &.option-color-2 .option-label { background: $crayon-lavender; color: #ffffff; }
  &.option-color-3 .option-label { background: $crayon-warning; color: #ffffff; }
}
.option-disabled {
  opacity: 0.45;
  pointer-events: none;
}
.option-label {
  flex-shrink: 0;
  width: 48rpx;
  height: 48rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24rpx;
  font-weight: 700;
}
.option-text {
  flex: 1;
  font-size: 28rpx;
  color: $fg;
  line-height: 1.6;
}

/* ── 提交中 — 彩色铅笔屑 ── */
.feedback-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 48rpx;
}
.loading-dots {
  display: flex;
  gap: 14rpx;
  margin-bottom: 20rpx;
}
.loading-dots .dot {
  width: 16rpx;
  height: 16rpx;
  border-radius: 55% 45% 60% 40%;
  animation: dotBounce 1.4s ease-in-out infinite;
}
.dot-peach { background: $crayon-peach; }
.dot-mint { background: $crayon-mint; animation-delay: 0.15s; }
.dot-lavender { background: $crayon-lavender; animation-delay: 0.3s; }
.dot-butter { background: $crayon-butter; animation-delay: 0.45s; }
.loading-text {
  font-size: 26rpx;
  color: $muted;
}

/* ── 反馈卡 ── */
.feedback-card {
  animation: fadeInUp 0.5s var(--ease-out);
}

/* 第一层：情绪拥抱 */
.feedback-embrace {
  display: flex;
  align-items: flex-start;
  gap: 12rpx;
  padding-bottom: 20rpx;
  margin-bottom: 8rpx;
}

.feedback-text {
  flex: 1;
  font-size: 30rpx;
  color: $fg;
  line-height: 1.8;
  font-weight: 500;
}

/* 第二层：今晚微行动 — 高亮独立卡片 */
.micro-action-card {
  background: linear-gradient(135deg, $accent 0%, #6366F1 100%);
  border-radius: var(--radius-sketchy-md);
  padding: 24rpx 28rpx;
  margin-bottom: 16rpx;
  box-shadow: 0 4rpx 16rpx rgba($color: #4A6CF7, $alpha: 0.2);
}

.micro-action-label {
  display: flex;
  align-items: center;
  gap: 6rpx;
  margin-bottom: 10rpx;
  font-size: 22rpx;
  font-weight: 600;
  color: rgba(255, 255, 255, 0.85);
  letter-spacing: 1rpx;
}

.micro-action-text {
  font-size: 30rpx;
  font-weight: 600;
  color: #ffffff;
  line-height: 1.6;
  letter-spacing: 0.02em;
}

.feedback-expand {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6rpx;
  padding: 12rpx 0 20rpx;
}

.feedback-expand-text {
  font-size: 24rpx;
  color: $muted;
}

/* ── 详细反馈 — 彩色铅笔左划线 ── */
.feedback-detail {
  padding-top: 24rpx;
}
.detail-block {
  margin-bottom: 24rpx;
  padding-left: 20rpx;
  border-left: 4rpx solid $border;
  position: relative;

  &:last-of-type { margin-bottom: 16rpx; }
}
/* 每个 detail block 不同颜色的左边线 */
.detail-accent-0 { border-left-color: $crayon-peach; }
.detail-accent-1 { border-left-color: $crayon-mint; }
.detail-accent-2 { border-left-color: $crayon-lavender; }
.detail-accent-3 { border-left-color: $crayon-butter; }
.detail-title {
  font-size: 24rpx;
  font-weight: 700;
  color: $muted;
  letter-spacing: var(--tracking-normal);
  display: block;
  margin-bottom: 10rpx;
}
.detail-text {
  font-size: 26rpx;
  color: $fg;
  line-height: 1.8;
  display: block;
}

/* ── 收藏按钮 ── */
.collect-row {
  display: flex;
  justify-content: center;
  padding: 8rpx 0 4rpx;
}
.collect-btn {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 16rpx 40rpx;
  border-radius: var(--radius-btn-outline);
  border: 2rpx dashed $border;
  font-size: 26rpx;
  color: $muted;
  letter-spacing: var(--tracking-normal);
  transition: all var(--duration-fast);

  &.collected {
    border-color: $accent;
    border-style: solid;
    background: $accent-soft;
    color: $accent;
  }
}

/* ── 操作按钮 ── */
.feedback-actions {
  display: flex;
  gap: 16rpx;
  margin-top: 28rpx;
}
.action-btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  text-align: center;
  padding: 24rpx 16rpx;
  border-radius: var(--radius-btn-primary);
  font-size: 28rpx;
  font-weight: 600;
  letter-spacing: var(--tracking-normal);

  &.primary {
    background: $accent;
    color: #ffffff;
    box-shadow: var(--shadow-btn-press);
    border: none;

    &:active {
      background: $accent-deep;
      transform: translate(1rpx, 2rpx) scale(0.96);
      box-shadow: var(--shadow-btn-active);
    }
  }

  &.secondary {
    background: $surface;
    color: $fg;
    border: var(--border-doodle-dashed);

    &:active {
      background: $bg;
    }
  }
}

/* ── 再看一次：换视角 / 换选择 ── */
.rethink-entry-inner {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10rpx;
  padding: 16rpx 0 4rpx;
  border-top: 1.5rpx dashed $border;
}
.rethink-entry-text {
  font-size: 26rpx;
  color: $crayon-lavender;
  font-weight: 600;
  letter-spacing: var(--tracking-normal);
}
.rethink-panel {
  margin-top: 16rpx;
  padding: 24rpx;
  border-radius: var(--radius-sketchy-md);
  background: $surface;
  border: var(--border-doodle-dashed);
}
.rethink-tabs {
  display: flex;
  gap: 12rpx;
  margin-bottom: 24rpx;
}
.rethink-tab {
  flex: 1;
  text-align: center;
  padding: 16rpx 0;
  border-radius: var(--radius-sketchy-sm);
  border: 1.5rpx dashed $border;
  font-size: 26rpx;
  color: $muted;
  transition: all var(--duration-fast);

  &.active {
    background: $crayon-lavender-soft;
    color: $crayon-lavender;
    border-style: solid;
    border-color: $crayon-lavender;
    font-weight: 600;
  }
}
.perspective-options {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}
.perspective-btn {
  padding: 22rpx 24rpx;
  border-radius: var(--radius-sketchy-sm);
  border: 2rpx solid $border;
  background: $surface;
  transition: all var(--duration-fast);

  &:active {
    transform: scale(0.98);
  }

  &.active {
    border-color: $crayon-mint;
    border-style: dashed;
    background: $crayon-mint-soft;
  }
}
.perspective-btn-title {
  display: block;
  font-size: 28rpx;
  font-weight: 600;
  color: $fg;
  margin-bottom: 6rpx;
}
.perspective-btn-desc {
  display: block;
  font-size: 22rpx;
  color: $muted;
}
.perspective-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 36rpx 0;
}
.perspective-result {
  margin-top: 20rpx;
  padding: 22rpx 24rpx;
  border-radius: var(--radius-sketchy-sm);
  background: $crayon-lavender-soft;
}
.perspective-result-title {
  display: block;
  font-size: 26rpx;
  font-weight: 700;
  color: $crayon-lavender;
  margin-bottom: 12rpx;
}
.perspective-result-text {
  display: block;
  font-size: 26rpx;
  color: $fg;
  line-height: 1.8;
}
.perspective-micro-action {
  margin-top: 16rpx;
  padding: 16rpx 20rpx;
  border-radius: var(--radius-sketchy-sm);
  background: $crayon-mint-soft;
}
.perspective-micro-label {
  display: block;
  font-size: 20rpx;
  color: $crayon-mint;
  font-weight: 600;
  margin-bottom: 6rpx;
}
.perspective-micro-text {
  display: block;
  font-size: 26rpx;
  color: $fg;
  line-height: 1.7;
}
.choice-options {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}
.choice-btn {
  display: flex;
  align-items: flex-start;
  gap: 14rpx;
  padding: 22rpx 24rpx;
  border-radius: var(--radius-sketchy-sm);
  border: 2rpx solid $border;
  background: $surface;
  transition: all var(--duration-fast);

  &:active {
    transform: scale(0.98);
  }
}
.choice-btn-label {
  flex-shrink: 0;
  width: 40rpx;
  height: 40rpx;
  border-radius: 50%;
  background: $crayon-butter-soft;
  color: $crayon-warning;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22rpx;
  font-weight: 700;
}
.choice-btn-text {
  flex: 1;
  font-size: 26rpx;
  color: $fg;
  line-height: 1.6;
}
.whatif-result {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}
.whatif-section {
  padding: 20rpx 22rpx;
  border-radius: var(--radius-sketchy-sm);
  background: $crayon-butter-soft;
}
.whatif-title {
  display: block;
  font-size: 24rpx;
  font-weight: 700;
  color: $crayon-warning;
  margin-bottom: 10rpx;
}
.whatif-text {
  display: block;
  font-size: 26rpx;
  color: $fg;
  line-height: 1.8;
}

/* ── 完成提示 ── */
.completion-hint {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  margin-top: 24rpx;
  padding: 22rpx;
  background: $crayon-mint-soft;
  border-radius: var(--radius-sketchy-sm);
  border: 1.5rpx dashed $crayon-mint;
  font-size: 26rpx;
  color: $crayon-mint;
  font-weight: 550;
}

.completion-link {
  color: $crayon-peach;
  margin-left: 8rpx;
  text-decoration: underline;
  text-decoration-style: dashed;
  text-underline-offset: 4rpx;
}

/* ── 抽屉内容 ── */
.drawer-review { display: flex; flex-direction: column; gap: 24rpx; }
.review-stats { display: flex; gap: 16rpx; }
.review-stat {
  flex: 1; text-align: center; padding: 20rpx 8rpx;
  border-radius: var(--radius-sketchy-sm); border: 1.5rpx dashed $border; background: $surface;
}
.review-num { display: block; font-size: 40rpx; font-weight: 700; letter-spacing: -0.02em; }
.review-label { font-size: 22rpx; color: $muted; margin-top: 4rpx; }
.review-section-title { font-size: 24rpx; font-weight: 600; color: $muted; display: block; margin-bottom: 12rpx; }
.review-tags { display: flex; flex-wrap: wrap; gap: 10rpx; }
.review-tag {
  font-size: 22rpx; padding: 8rpx 16rpx; border-radius: var(--radius-sketchy-sm);
  border: 1.5rpx dashed; font-weight: 500;
}
.review-tip {
  display: flex; align-items: center; gap: 8rpx; padding: 16rpx 20rpx;
  background: $crayon-peach-soft; border-radius: var(--radius-sketchy-sm);
  font-size: 24rpx; color: $crayon-peach; font-weight: 500;
}
.drawer-footer-btn {
  display: flex; align-items: center; justify-content: center; gap: 8rpx;
  padding: 18rpx; background: rgba($color: #E8815A, $alpha: 0.08);
  border: 2rpx dashed $crayon-peach; border-radius: var(--radius-sketchy-sm);
  font-size: 28rpx; font-weight: 600; color: $crayon-peach;
}

/* ── 通用空态 ── */
.empty-state {
  text-align: center;
  padding: 60rpx 48rpx 40rpx;

  &-title {
    font-size: 30rpx;
    font-weight: 600;
    color: $muted;
    display: block;
    margin: 16rpx 0 12rpx;
  }

  &-desc {
    font-size: 26rpx;
    color: $muted;
    display: block;
  }
}

/* ── 今晚行动卡 — butter 系（PRD §7.1）── */
.tonight-card {
  margin-top: 28rpx;
  padding: 28rpx 30rpx;
  background: $crayon-butter-soft;
  border: 2rpx dashed $crayon-warning;
  border-radius: var(--radius-sketchy-md);
  box-shadow: var(--shadow-doodle-sm);
  transform: rotate(0.4deg);
  animation: fadeInUp 0.5s var(--ease-out);
}
.tonight-head { margin-bottom: 14rpx; }
.pill-tonight {
  background: rgba($color: #E0B93F, $alpha: 0.22);
  color: $crayon-warning-deep;
  border: 1.5rpx dashed $crayon-warning;
}
.tonight-text {
  display: block;
  font-size: 32rpx;
  font-weight: 600;
  color: $fg;
  line-height: 1.6;
  margin-bottom: 18rpx;
}
.tonight-strip {
  display: flex;
  align-items: center;
  gap: 14rpx;
  margin-bottom: 18rpx;
}
.strip-dot {
  width: 18rpx;
  height: 18rpx;
  border-radius: 55% 45% 60% 40%;
  border: 2rpx solid transparent;
}
.strip-done { background: $crayon-rose; }
.strip-not_done { background: transparent; border-color: $crayon-rose; }
.strip-missed { background: #D8CDBE; }
.strip-pending { background: transparent; border-color: $crayon-warning-deep; animation: dotBounce 1.4s ease-in-out infinite; }
.strip-empty { background: rgba($color: #8B7D6E, $alpha: 0.12); }
.tonight-foot {
  display: flex;
  align-items: center;
  gap: 20rpx;
}
.tonight-cta {
  display: inline-flex;
  padding: 14rpx 34rpx;
  border-radius: var(--radius-btn-primary);
  background: $crayon-warning-deep;
  color: #fff;
  font-size: 26rpx;
  font-weight: 600;

  &:active { transform: scale(0.96); }
}
.tonight-streak {
  font-size: 22rpx;
  color: $crayon-warning-deep;
  font-weight: 550;
}
.tonight-dismiss {
  margin-left: auto;
  font-size: 24rpx;
  color: $muted;
  text-decoration: underline;
  text-decoration-style: dashed;
  text-underline-offset: 4rpx;
}

/* ── 试过了吗弹层（PRD §7.2）── */
.checkin-overlay {
  position: fixed;
  inset: 0;
  z-index: 999;
  background: rgba($color: #3A3226, $alpha: 0.45);
  display: flex;
  align-items: center;
  justify-content: center;
}
.checkin-sheet {
  width: 600rpx;
  padding: 44rpx 36rpx 30rpx;
  background: $surface;
  border-radius: var(--radius-sketchy-lg);
  border: 2rpx dashed $crayon-warning;
  box-shadow: var(--shadow-doodle-md);
  transform: rotate(-0.4deg);
}
.checkin-question {
  display: block;
  font-size: 30rpx;
  font-weight: 600;
  color: $fg;
  line-height: 1.7;
  margin-bottom: 32rpx;
}
.checkin-sub {
  display: block;
  font-size: 26rpx;
  color: $muted;
  margin-bottom: 20rpx;
}
.checkin-btns {
  display: flex;
  gap: 20rpx;
}
.checkin-btn {
  flex: 1;
  text-align: center;
  padding: 24rpx 0;
  border-radius: var(--radius-btn-primary);
  font-size: 30rpx;
  font-weight: 600;
  transition: all var(--duration-fast);

  &:active { transform: scale(0.96); }
}
.checkin-yes {
  background: $crayon-mint;
  color: #fff;
}
.checkin-no {
  background: $surface;
  color: $muted;
  border: 2rpx dashed $border;
}
.checkin-smooth {
  background: $crayon-rose;
  color: #fff;
}
.checkin-rough {
  background: $crayon-sky-soft;
  color: $crayon-sky;
  border: 1.5rpx dashed $crayon-sky;
}
.checkin-note-input {
  margin-top: 24rpx;
  padding: 18rpx 22rpx;
  background: $bg;
  border: 1.5rpx dashed $border;
  border-radius: var(--radius-sketchy-sm);
  font-size: 26rpx;
  color: $fg;
}
.checkin-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 28rpx;
}
.checkin-count {
  font-size: 22rpx;
  color: $muted;
}
.checkin-skip {
  font-size: 24rpx;
  color: $muted;
  text-decoration: underline;
  text-decoration-style: dashed;
  text-underline-offset: 4rpx;
}

/* ── 伴侣邀请入口 ── */
.invite-entry {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6rpx;
  padding: 20rpx 32rpx 32rpx;

  &-text {
    font-size: 26rpx;
    color: $accent;
    font-weight: 550;
  }
}
</style>
