<template>
  <view class="page-container">
    <!-- Tab 切换 — 涂鸦风格 -->
    <view class="tab-bar">
      <view class="tab-item" :class="{ active: activeTab === 'strategies' }" @click="activeTab = 'strategies'">
        <AppIcon name="star-outline" :size="18" :color="activeTab === 'strategies' ? '#fff' : '#8B7D6E'" />
        <text>我的策略</text>
      </view>
      <view class="tab-item" :class="{ active: activeTab === 'diary' }" @click="activeTab = 'diary'">
        <AppIcon name="document" :size="18" :color="activeTab === 'diary' ? '#fff' : '#8B7D6E'" />
        <text>风格日记</text>
      </view>
    </view>

    <template v-if="activeTab === 'strategies'">
      <!-- 分类筛选 — 彩色铅笔标签 -->
      <scroll-view scroll-x class="category-bar" :show-scrollbar="false">
        <view
          v-for="cat in categories"
          :key="cat.key"
          class="category-tag"
          :class="{
            active: activeCategory === cat.key,
            [`cat-${cat.key}`]: true
          }"
          @click="switchCategory(cat.key)"
        >
          {{ cat.label }}<text v-if="cat.count !== undefined">（{{ cat.count }}）</text>
        </view>
      </scroll-view>

      <!-- 加载骨架 -->
      <view class="loading-list" v-if="loading">
        <view v-for="i in 3" :key="i" class="strategy-card sketchy-skeleton">
          <view class="skel-line skel-title"></view>
          <view class="skel-line skel-text"></view>
        </view>
      </view>

      <!-- 策略列表 -->
      <view class="strategy-list" v-else-if="strategies.length > 0">
        <view
          v-for="(item, idx) in strategies"
          :key="item.id"
          class="card strategy-card"
          :class="{
            expanded: item._expanded,
            'card-tilt-left': idx % 2 === 0,
            'card-tilt-right': idx % 2 === 1
          }"
        >
          <view class="strategy-header" @click="item._expanded = !item._expanded">
            <view class="strategy-dot" :class="'dot-' + (item.category || 'general')"></view>
            <view class="strategy-title-wrap">
              <text class="strategy-title">{{ item.strategyTitle }}</text>
            </view>
            <AppIcon :name="item._expanded ? 'chevron-down' : 'chevron-right'" :size="16" color="#8B7D6E" />
          </view>
          <view class="strategy-meta">
            <text class="strategy-source">{{ getCategoryLabel(item.category) }}</text>
            <text class="strategy-date">收藏于 {{ formatDate(item.createdAt) }}</text>
          </view>
          <view class="strategy-detail" v-if="item._expanded">
            <view
              class="detail-block"
              :class="`detail-accent-${di}`"
              v-for="(block, di) in getDetailBlocks(item)"
              :key="di"
            >
              <text class="detail-label">{{ block.label }}</text>
              <text class="detail-text">{{ block.text }}</text>
            </view>
          </view>
          <view class="strategy-footer">
            <view class="tried-btn" :class="{ tried: item.tried }" @click="markTried(item)">
              <AppIcon :name="item.tried ? 'check-circle' : 'star-outline'" :size="16" :color="item.tried ? '#7EB8A0' : '#E8815A'" />
              <text>{{ item.tried ? '已尝试' : '标记已尝试' }}</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 空态 -->
      <view class="empty-guide" v-else>
        <view class="example-card">
          <text class="example-badge">
            <AppIcon name="sparkle" :size="14" color="#8B7D6E" /> 示例
          </text>
          <text class="example-title">"先蹲下来平视孩子"</text>
          <text class="example-desc">完成场景训练并收藏策略后，好的方法会自动汇集到这里</text>
        </view>
        <view class="btn-primary empty-action" @click="goToHome">
          <AppIcon name="arrow-right" :size="18" color="#fff" />
          <text>去首页看看</text>
        </view>
      </view>
    </template>

    <!-- 风格日记 — 笔记本纸感 -->
    <template v-if="activeTab === 'diary'">
      <!-- AI 生成进度提示 -->
      <view class="card diary-card diary-generating card-tilt-left" v-if="diaryLoading">
        <view class="generating-icon">
          <AppIcon name="sparkle" :size="32" color="#E8815A" />
        </view>
        <text class="generating-title">AI 正在为你生成风格日记</text>
        <text class="generating-sub">正在分析你本周的训练数据，请稍候...</text>
        <view class="generating-dots">
          <view class="g-dot" v-for="i in 3" :key="i" :style="{ animationDelay: (i * 0.3) + 's' }"></view>
        </view>
        <text class="generating-hint" v-if="waitSeconds > 8">数据较多，AI 正在仔细分析，感谢耐心等待</text>
      </view>
      <!-- 有数据：AI 叙事日记（优先）或统计卡片（回退） -->
      <template v-else-if="diaryData && diaryData.totalScenes > 0">
        <!-- AI 叙事日记 -->
        <view class="card diary-card diary-narrative card-tilt-left" v-if="diaryData.diaryText">
          <view class="diary-week-label">
            <AppIcon name="document" :size="16" color="#8B7D6E" />
            <text>{{ diaryData.weekStart }} ~ {{ diaryData.weekEnd }}</text>
          </view>
          <view class="diary-keywords" v-if="extractDiaryKeywords(diaryData.diaryText).length">
            <view class="diary-kw-tag" v-for="(kw, i) in extractDiaryKeywords(diaryData.diaryText)" :key="i" :style="{ backgroundColor: kwColors[i % kwColors.length] }">
              {{ kw }}
            </view>
          </view>
          <text class="diary-narrative-text">{{ extractDiaryBody(diaryData.diaryText) }}</text>
          <!-- 最近一次训练反馈摘要 -->
          <view class="diary-latest" v-if="diaryData.latestFeedback">
            <text class="diary-section-label">最近一次训练</text>
            <text class="diary-latest-title">{{ diaryData.latestFeedback.scenarioTitle }}</text>
            <text class="diary-latest-summary" v-if="diaryData.latestFeedback.summary">{{ diaryData.latestFeedback.summary }}</text>
          </view>
        </view>
        <!-- 统计卡片（无 AI 叙事时回退） -->
        <view class="card diary-card card-tilt-left" v-else>
          <view class="diary-week-label">
            <AppIcon name="document" :size="16" color="#8B7D6E" />
            <text>{{ diaryData.weekStart }} ~ {{ diaryData.weekEnd }}</text>
          </view>
          <!-- 三列核心数据 -->
          <view class="diary-stats-row">
            <view class="diary-stat">
              <text class="diary-stat-num">{{ diaryData.totalScenes }}</text>
              <text class="diary-stat-label">训练场景</text>
            </view>
            <view class="diary-stat">
              <text class="diary-stat-num">{{ diaryData.totalCollections }}</text>
              <text class="diary-stat-label">收藏策略</text>
            </view>
            <view class="diary-stat">
              <text class="diary-stat-num">{{ diaryData.triedStrategies }}</text>
              <text class="diary-stat-label">已尝试</text>
            </view>
          </view>
          <!-- 类别分布 -->
          <view class="diary-categories" v-if="diaryData.categoryBreakdown && Object.keys(diaryData.categoryBreakdown).length > 0">
            <text class="diary-section-label">训练分布</text>
            <view class="diary-tag-row">
              <view
                class="diary-cat-tag"
                :class="'cat-' + cat"
                v-for="(count, cat) in diaryData.categoryBreakdown"
                :key="cat"
              >
                {{ getCategoryLabel(cat) }} ×{{ count }}
              </view>
            </view>
          </view>
          <!-- 最近一次训练 -->
          <view class="diary-latest" v-if="diaryData.latestFeedback">
            <text class="diary-section-label">最近一次训练</text>
            <text class="diary-latest-title">{{ diaryData.latestFeedback.scenarioTitle }}</text>
            <text class="diary-latest-summary" v-if="diaryData.latestFeedback.summary">{{ diaryData.latestFeedback.summary }}</text>
          </view>
        </view>
      </template>
      <!-- 无数据 / 生成超时：空态 -->
      <view class="card diary-card diary-empty card-tilt-left" v-else>
        <view class="diary-empty-icon">
          <AppIcon name="pencil-doodle" :size="34" color="#8b7d72" />
        </view>
        <text class="diary-empty-text" v-if="diaryData && diaryData.diaryStatus === 'generating'">AI 暂时无法生成日记，稍后再来看看吧</text>
        <text class="diary-empty-text" v-else>完成一周训练后，这里会出现你的风格周报</text>
      </view>
      <view class="crosslink-to-fm" @click="openFamilyMeeting">
        <AppIcon name="chat-bubble-doodle" :size="18" color="#E8815A" />
        <text class="crosslink-text">有具体的育儿困惑？随时问你的专属教练</text>
      </view>
    </template>
  </view>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'
import { onShow, onHide } from '@dcloudio/uni-app'
import { getCollections, getWeeklySummary, markStrategyTried } from '@/api/scenario'
import AppIcon from '@/components/app-icon/app-icon.vue'

const categories = [
  { key: 'all', label: '全部', count: undefined },
  { key: 'emotion', label: '情绪冲突', count: undefined },
  { key: 'rule', label: '规则执行', count: undefined },
  { key: 'study', label: '学习习惯', count: undefined },
  { key: 'habit', label: '生活习惯', count: undefined },
  { key: 'social', label: '社交冲突', count: undefined },
  { key: 'independence', label: '自主独立', count: undefined },
  { key: 'other', label: '其他', count: undefined }
]

const activeTab = ref('strategies')
const activeCategory = ref('all')
const strategies = ref([])
const loading = ref(true)
const diaryData = ref(null)
const diaryLoading = ref(false)
const waitSeconds = ref(0)
let pollTimer = null
let waitTicker = null
const FAMILY_MEETING_APPID = 'wx55340aa5e9d3729c'

function openFamilyMeeting() {
  // #ifdef MP-WEIXIN
  uni.navigateToMiniProgram({ appId: FAMILY_MEETING_APPID, path: '/pages/chat/chat', fail: (err) => { console.error('[父母型格] 跳转家晤失败:', err) } })
  // #endif
}

const dataReady = ref(false)
onMounted(() => { loadCollections(); dataReady.value = true })
onShow(() => {
  if (!dataReady.value) return
  loadCollections()
  if (activeTab.value === 'diary') loadDiary()
})

// 切换到日记 Tab 时拉取数据
watch(activeTab, (tab) => { if (tab === 'diary') loadDiary() })

async function loadDiary() {
  if (diaryLoading.value) return
  diaryLoading.value = true
  waitSeconds.value = 0
  // 启动等待计时器
  waitTicker = setInterval(() => { waitSeconds.value++ }, 1000)
  try {
    const res = await getWeeklySummary()
    diaryData.value = (res && res.data) ? res.data : res
    // 如果是异步生成中，启动轮询
    if (diaryData.value && diaryData.value.diaryStatus === 'generating') {
      startPolling()
    } else {
      diaryLoading.value = false
    }
  } catch (e) {
    console.warn('[父母型格] 获取风格日记失败:', e)
    diaryData.value = null
    diaryLoading.value = false
  } finally {
    clearInterval(waitTicker)
  }
}

function startPolling() {
  let pollCount = 0
  const maxPolls = 10 // 最多轮询 30 秒

  pollTimer = setInterval(async () => {
    pollCount++
    try {
      const res = await getWeeklySummary()
      if (res && res.data && res.data.diaryStatus === 'ready') {
        diaryData.value = res.data
        diaryLoading.value = false
        clearInterval(pollTimer)
        pollTimer = null
        clearInterval(waitTicker)
      } else if (pollCount >= maxPolls) {
        // 超时——保持统计卡片（diaryData 中已有 stats）
        diaryLoading.value = false
        clearInterval(pollTimer)
        pollTimer = null
        clearInterval(waitTicker)
      }
    } catch (e) {
      if (pollCount >= maxPolls) {
        diaryLoading.value = false
        clearInterval(pollTimer)
        pollTimer = null
        clearInterval(waitTicker)
      }
    }
  }, 3000)
}

// 页面隐藏时停止轮询和计时器
onHide(() => {
  if (pollTimer) { clearInterval(pollTimer); pollTimer = null }
  if (waitTicker) { clearInterval(waitTicker); waitTicker = null }
})

async function loadCollections() {
  loading.value = true
  try {
    const allRes = await getCollections({})
    let allList = []
    if (allRes && allRes.data) { allList = Array.isArray(allRes.data) ? allRes.data : (allRes.data.list || allRes.data.records || []) }
    else if (allRes && Array.isArray(allRes)) { allList = allRes }
    categories.forEach(cat => { if (cat.key === 'all') return; const count = allList.filter(item => item.category === cat.key).length; cat.count = count > 0 ? count : undefined })
    let list = allList
    if (activeCategory.value !== 'all') {
      list = allList.filter(item => item.category === activeCategory.value)
      if (activeCategory.value === 'other') { const knownKeys = categories.filter(c => c.key !== 'all' && c.key !== 'other').map(c => c.key); list = allList.filter(item => !knownKeys.includes(item.category)) }
    }
    strategies.value = list.map(item => {
      let parsedContent = {}
      if (item.strategyContent) { try { parsedContent = typeof item.strategyContent === 'string' ? JSON.parse(item.strategyContent) : item.strategyContent } catch (_) {} }
      return { ...item, _expanded: false, summary: parsedContent.summary || '', detail: parsedContent }
    })
  } catch (e) { console.warn('[父母型格] 获取收藏失败:', e); strategies.value = [] }
  finally { loading.value = false }
}

function getDetailBlocks(item) {
  const d = item.detail || {}
  const blocks = []
  if (d.summary) blocks.push({ label: '一句话总结', text: d.summary })
  if (d.analysis) blocks.push({ label: '情景分析', text: d.analysis })
  if (d.alternative) blocks.push({ label: '换个方式试试', text: d.alternative })
  if (d.styleInsight) blocks.push({ label: '风格观察', text: d.styleInsight })
  if (d.weeklyChallenge) blocks.push({ label: '本周小挑战', text: d.weeklyChallenge })
  return blocks
}

function switchCategory(key) { if (activeCategory.value === key) return; activeCategory.value = key; loadCollections() }
async function markTried(item) {
  try { await markStrategyTried(item.id); item.tried = !item.tried; uni.showToast({ title: item.tried ? '已标记为已尝试' : '已取消标记', icon: 'success' }) }
  catch (e) { console.warn('[父母型格] 标记已尝试 API 失败:', e); item.tried = !item.tried; uni.showToast({ title: item.tried ? '已标记为已尝试' : '已取消标记', icon: 'success' }) }
}
function formatDate(dateStr) { if (!dateStr) return '--'; try { const d = new Date(dateStr.replace(/-/g, '/')); return `${d.getMonth() + 1}月${d.getDate()}日` } catch (_) { return dateStr } }
function getCategoryLabel(category) { const labels = { emotion: '情绪冲突', rule: '规则执行', study: '学习习惯', habit: '生活习惯', social: '社交冲突', independence: '自主独立', general: '通用' }; return labels[category] || '通用' }
function goToHome() { uni.switchTab({ url: '/pages/index/index' }) }

// 风格日记：从 AI 叙事文本中提取关键词（第一行 #tag1 #tag2）
function extractDiaryKeywords(text) {
  if (!text) return []
  const firstLine = text.split('\n')[0] || ''
  const matches = firstLine.match(/#[^\s#]+/g)
  return matches ? matches.slice(0, 3) : []
}
// 风格日记：提取正文（跳过第一行关键词和空行）
function extractDiaryBody(text) {
  if (!text) return ''
  const lines = text.split('\n')
  // 跳过关键词行和紧随的空行
  let start = 0
  if (lines[0] && lines[0].startsWith('#')) start = 1
  if (lines[start] && lines[start].trim() === '') start++
  return lines.slice(start).join('\n').trim()
}
const kwColors = ['#FDF0EB', '#F0F7F4', '#F3F1F9', '#FDF8E8', '#EEF4F8', '#F9EDF1']
</script>

<style lang="scss" scoped>
.page-container {
  padding: 32rpx;
  padding-top: calc(var(--status-bar-height) + 90rpx + 44rpx);
  min-height: 100vh;
  background: transparent;
}

/* ── Tab 切换 ── */
.tab-bar {
  display: flex;
  background: $surface;
  border-radius: var(--radius-sketchy-lg);
  padding: 6rpx;
  margin-bottom: 28rpx;
  border: var(--border-doodle);
  box-shadow: var(--shadow-card);
}
.tab-item {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  text-align: center;
  padding: 20rpx 0;
  border-radius: var(--radius-sketchy-md);
  font-size: 28rpx;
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

/* ── 分类筛选 — 彩色铅笔标签 ── */
.category-bar { white-space: nowrap; margin-bottom: 28rpx; padding-bottom: 4rpx; }
.category-tag {
  display: inline-block;
  padding: 14rpx 28rpx;
  margin-right: 14rpx;
  border-radius: var(--radius-sketchy-sm);
  font-size: 24rpx;
  color: $muted;
  letter-spacing: var(--tracking-normal);
  background: $surface;
  border: 1.5rpx dashed $border;
  transition: all var(--duration-fast);

  &.active {
    font-weight: 600;
    border-style: solid;
  }

  &.cat-emotion.active { color: $crayon-peach; background: $crayon-peach-soft; border-color: $crayon-peach; }
  &.cat-rule.active { color: $crayon-lavender; background: $crayon-lavender-soft; border-color: $crayon-lavender; }
  &.cat-study.active { color: $crayon-sky; background: $crayon-sky-soft; border-color: $crayon-sky; }
  &.cat-habit.active { color: $crayon-mint; background: $crayon-mint-soft; border-color: $crayon-mint; }
  &.cat-social.active { color: $crayon-rose; background: $crayon-rose-soft; border-color: $crayon-rose; }
  &.cat-independence.active { color: $crayon-sky; background: $crayon-sky-soft; border-color: $crayon-sky; }
  &.cat-other.active, &.cat-all.active { color: $accent; background: $accent-soft; border-color: $accent; }
}

/* ── 骨架 ── */
.loading-list { display: flex; flex-direction: column; gap: 16rpx; }
.sketchy-skeleton { padding: 22rpx 24rpx; }
.skel-line {
  height: 22rpx;
  background: linear-gradient(90deg, $crayon-peach-soft 0%, $crayon-lavender-soft 50%, $crayon-peach-soft 100%);
  background-size: 300% 100%;
  animation: crayonShimmer 2s ease-in-out infinite;
  border-radius: var(--radius-sketchy-xs);
  margin-bottom: 16rpx;
}
.skel-title { width: 50%; height: 30rpx; }
.skel-text { width: 80%; }

/* ── 策略卡片 ── */
.strategy-list { display: flex; flex-direction: column; gap: 14rpx; }
.strategy-card { padding: 22rpx 24rpx; }
.strategy-header { display: flex; align-items: flex-start; gap: 12rpx; margin-bottom: 8rpx; }
.strategy-dot {
  flex-shrink: 0;
  width: 12rpx; height: 12rpx;
  border-radius: 45% 55% 50% 50%;
  margin-top: 8rpx;
}
.dot-emotion { background: $crayon-peach; }
.dot-rule { background: $crayon-lavender; }
.dot-study { background: $crayon-sky; }
.dot-habit { background: $crayon-mint; }
.dot-social { background: $crayon-rose; }
.dot-independence { background: $crayon-sky; }
.dot-general, .dot-other { background: $muted; }
.strategy-title-wrap { flex: 1; min-width: 0; }
.strategy-title { font-size: 28rpx; font-weight: 700; color: $fg; line-height: 1.4; letter-spacing: var(--tracking-tight); }
.strategy-meta { margin-bottom: 10rpx; padding-left: 24rpx; }
.strategy-source { font-size: 22rpx; color: $muted; letter-spacing: var(--tracking-normal); display: block; margin-bottom: 2rpx; }
.strategy-date { font-size: 22rpx; color: $muted; display: block; }
.strategy-detail { margin-top: 8rpx; padding: 16rpx 20rpx; background: $bg; border-radius: var(--radius-sketchy-sm); }
.detail-block { margin-bottom: 14rpx; padding-left: 14rpx; border-left: 4rpx solid $border; &:last-child { margin-bottom: 0; } }
.detail-accent-0 { border-left-color: $crayon-peach; }
.detail-accent-1 { border-left-color: $crayon-mint; }
.detail-accent-2 { border-left-color: $crayon-lavender; }
.detail-accent-3 { border-left-color: $crayon-butter; }
.detail-accent-4 { border-left-color: $crayon-sky; }
.detail-label { font-size: 22rpx; font-weight: 700; color: $muted; letter-spacing: var(--tracking-normal); display: block; margin-bottom: 6rpx; }
.detail-text { font-size: 24rpx; color: $fg; line-height: 1.6; }
.strategy-footer { display: flex; justify-content: flex-end; margin-top: 8rpx; }
.tried-btn {
  display: flex;
  align-items: center;
  gap: 6rpx;
  padding: 8rpx 20rpx;
  border-radius: var(--radius-sketchy-sm);
  font-size: 24rpx;
  color: $accent;
  letter-spacing: var(--tracking-normal);
  font-weight: 550;
  border: 2rpx dashed $accent;
  background: transparent;
  transition: all var(--duration-fast);

  &.tried {
    color: $muted;
    background: $bg;
    border-color: $border-soft;
  }
}

/* ── 空态 ── */
.empty-guide { text-align: center; padding: 80rpx 48rpx 40rpx; }
.example-card {
  background: $surface;
  border: 2rpx dashed $border;
  border-radius: var(--radius-sketchy-md);
  padding: 36rpx;
  margin-bottom: 28rpx;
  text-align: center;
  transform: rotate(-0.4deg);
}
.example-badge {
  display: inline-flex;
  align-items: center;
  gap: 4rpx;
  font-size: 22rpx;
  color: $muted;
  background: $bg;
  padding: 6rpx 18rpx;
  border-radius: var(--radius-sketchy-sm);
  letter-spacing: var(--tracking-normal);
  margin-bottom: 18rpx;
  font-weight: 550;
}
.example-title { font-size: 28rpx; font-weight: 700; color: $fg; display: block; margin-bottom: 8rpx; }
.example-desc { font-size: 24rpx; color: $muted; display: block; line-height: 1.5; }
.empty-action { display: inline-flex; gap: 8rpx; padding: 24rpx 56rpx; font-size: 28rpx; }

/* ── 风格日记 — 笔记本纸感 ── */
.diary-card {
  padding: 32rpx;
  background: repeating-linear-gradient(
    transparent, transparent 47rpx, rgba(196,168,130,0.08) 47rpx, rgba(196,168,130,0.08) 48rpx
  );
}
.diary-week-label {
  display: flex;
  align-items: center;
  gap: 8rpx;
  font-size: 24rpx;
  color: $muted;
  letter-spacing: var(--tracking-normal);
  margin-bottom: 24rpx;
  padding-bottom: 16rpx;
  border-bottom: 1.5rpx dashed $border;
}
.diary-stats-row {
  display: flex;
  justify-content: space-around;
  margin-bottom: 24rpx;
  padding: 20rpx 0;
}
.diary-stat {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6rpx;
}
.diary-stat-num {
  font-size: 44rpx;
  font-weight: 800;
  color: $accent;
  letter-spacing: var(--tracking-tight);
  line-height: 1.1;
}
.diary-stat-label {
  font-size: 22rpx;
  color: $muted;
  letter-spacing: var(--tracking-normal);
}
.diary-section-label {
  font-size: 24rpx;
  font-weight: 600;
  color: $muted;
  letter-spacing: var(--tracking-normal);
  display: block;
  margin-bottom: 12rpx;
}
.diary-tag-row {
  display: flex;
  flex-wrap: wrap;
  gap: 10rpx;
  margin-bottom: 10rpx;
}
.diary-cat-tag {
  font-size: 22rpx;
  padding: 8rpx 18rpx;
  border-radius: var(--radius-sketchy-sm);
  background: $bg;
  border: 1.5rpx dashed $border;
  color: $muted;
  font-weight: 550;
  letter-spacing: var(--tracking-normal);

  &.cat-emotion { color: $crayon-peach; border-color: rgba($crayon-peach, 0.4); background: $crayon-peach-soft; }
  &.cat-rule { color: $crayon-lavender; border-color: rgba($crayon-lavender, 0.4); background: $crayon-lavender-soft; }
  &.cat-study { color: $crayon-sky; border-color: rgba($crayon-sky, 0.4); background: $crayon-sky-soft; }
  &.cat-habit { color: $crayon-mint; border-color: rgba($crayon-mint, 0.4); background: $crayon-mint-soft; }
  &.cat-social { color: $crayon-rose; border-color: rgba($crayon-rose, 0.4); background: $crayon-rose-soft; }
  &.cat-independence { color: $crayon-sky; border-color: rgba($crayon-sky, 0.4); background: $crayon-sky-soft; }
}
.diary-categories {
  margin-bottom: 20rpx;
  padding-top: 16rpx;
  border-top: 1.5rpx dashed $border;
}
.diary-latest {
  padding-top: 16rpx;
  border-top: 1.5rpx dashed $border;
}
.diary-latest-title {
  font-size: 28rpx;
  font-weight: 700;
  color: $fg;
  display: block;
  margin-bottom: 8rpx;
  letter-spacing: var(--tracking-tight);
}
.diary-latest-summary {
  font-size: 26rpx;
  color: $fg;
  line-height: 1.7;
  display: block;
}
.diary-skeleton {
  padding: 40rpx 32rpx;
}
/* ── AI 生成进度提示 ── */
.diary-generating {
  padding: 48rpx 32rpx 40rpx;
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16rpx;
}
.generating-icon {
  width: 72rpx; height: 72rpx;
  border-radius: 50%;
  background: $accent-soft;
  display: flex; align-items: center; justify-content: center;
  margin-bottom: 8rpx;
}
.generating-title {
  font-size: 28rpx;
  font-weight: 700;
  color: $fg;
  letter-spacing: var(--tracking-normal);
}
.generating-sub {
  font-size: 24rpx;
  color: $muted;
  letter-spacing: var(--tracking-normal);
}
.generating-dots {
  display: flex;
  gap: 12rpx;
  margin-top: 8rpx;
}
.g-dot {
  width: 10rpx; height: 10rpx;
  border-radius: 50%;
  background: $accent;
  animation: dotBounce 1.2s ease-in-out infinite;
}
.generating-hint {
  font-size: 22rpx;
  color: $muted;
  margin-top: 8rpx;
  opacity: 0.8;
}
.diary-narrative {
  padding: 36rpx 32rpx 32rpx;
}
.diary-keywords {
  display: flex;
  flex-wrap: wrap;
  gap: 10rpx;
  margin-bottom: 20rpx;
}
.diary-kw-tag {
  font-size: 22rpx;
  padding: 6rpx 16rpx;
  border-radius: var(--radius-sketchy-sm);
  color: $fg;
  font-weight: 600;
  letter-spacing: var(--tracking-normal);
}
.diary-narrative-text {
  font-size: 28rpx;
  color: $fg;
  line-height: 1.9;
  display: block;
  white-space: pre-wrap;
}
.diary-text { font-size: 28rpx; color: $fg; line-height: 1.8; display: block; }
.diary-empty { text-align: center; padding: 60rpx 32rpx; }
.diary-empty-icon {
  width: 84rpx; height: 84rpx;
  border-radius: var(--radius-sketchy-lg);
  background: $bg;
  border: var(--border-doodle-dashed);
  display: flex; align-items: center; justify-content: center;
  margin: 0 auto 24rpx;
}
.diary-empty-text { font-size: 26rpx; color: $muted; letter-spacing: 0.01em; }
.crosslink-to-fm {
  margin-top: 24rpx;
  padding: 28rpx;
  background: $accent-soft;
  border-radius: var(--radius-sketchy-md);
  border: 1.5rpx dashed $accent;
  text-align: center;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
}
.crosslink-text { font-size: 26rpx; color: $accent; font-weight: 550; letter-spacing: var(--tracking-normal); }
</style>
