<template>
  <view class="page-container">
    <!-- 加载骨架屏 -->
    <view class="card skeleton-card" v-if="loading">
      <view class="skeleton-line skeleton-title"></view>
      <view class="skeleton-line skeleton-desc"></view>
      <view class="skeleton-line skeleton-desc short"></view>
      <view class="skeleton-option"></view>
      <view class="skeleton-option"></view>
      <view class="skeleton-option"></view>
    </view>

    <!-- 空态：未完成评估 -->
    <view class="empty-guide" v-else-if="!hasAssessment">
      <view class="empty-guide-icon">
        <AppIcon name="compass" :size="52" color="#e07b5a" />
      </view>
      <text class="empty-guide-title">发现你的育儿风格</text>
      <text class="empty-guide-desc">完成 2 分钟的风格探索，AI 将为你定制每日场景训练</text>
      <view class="btn-primary empty-guide-btn" @click="goToAssessment">
        <text>开始探索</text>
      </view>
    </view>

    <!-- 今日场景卡 -->
    <template v-else-if="currentScene">
      <view class="card scene-card">
        <view class="scene-header">
          <view class="scene-badges">
            <text class="pill pill-scene">今日场景</text>
            <text class="pill pill-category" v-if="currentScene.categoryLabel">{{ currentScene.categoryLabel }}</text>
          </view>
          <text class="scene-refresh" @click="refreshScene">换一个<text v-if="dailyRefreshLeft > 0">（{{ dailyRefreshLeft }} 次）</text></text>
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
              'option-disabled': selectedOption >= 0
            }"
            @click="selectOption(idx)"
          >
            <text class="option-label">{{ ['A', 'B', 'C', 'D'][idx] }}</text>
            <text class="option-text">{{ typeof option === 'string' ? option : option.text || option }}</text>
          </view>
        </view>
      </view>

      <!-- AI 反馈区 -->
      <view class="card feedback-card" v-if="feedbackVisible">
        <view class="feedback-summary" @click="expanded = !expanded">
          <text class="feedback-text">{{ feedbackSummary }}</text>
          <view class="feedback-expand">
            <text class="feedback-expand-text">{{ expanded ? '收起' : '展开详情' }}</text>
            <text class="feedback-expand-arrow">{{ expanded ? '▲' : '▼' }}</text>
          </view>
        </view>

        <view class="feedback-detail" v-if="expanded && feedbackDetail">
          <view class="detail-block" v-if="feedbackDetail.analysis">
            <text class="detail-title">情景分析</text>
            <text class="detail-text">{{ feedbackDetail.analysis }}</text>
          </view>
          <view class="detail-block" v-if="feedbackDetail.alternative">
            <text class="detail-title">换个方式试试</text>
            <text class="detail-text">{{ feedbackDetail.alternative }}</text>
          </view>
          <view class="detail-block" v-if="feedbackDetail.styleInsight">
            <text class="detail-title">风格观察</text>
            <text class="detail-text">{{ feedbackDetail.styleInsight }}</text>
          </view>
          <view class="detail-block" v-if="feedbackDetail.weeklyChallenge">
            <text class="detail-title">本周小挑战</text>
            <text class="detail-text">{{ feedbackDetail.weeklyChallenge }}</text>
          </view>

          <view class="collect-row">
            <view class="collect-btn" :class="{ collected: isCollected }" @click.stop="doCollect">
              <text>{{ isCollected ? '已收藏' : '收藏这个策略' }}</text>
            </view>
          </view>
        </view>

        <view class="feedback-actions">
          <view class="action-btn secondary" @click="refreshScene">
            <text>换个场景</text>
          </view>
          <view class="action-btn primary" @click="doCollect">
            <text>{{ isCollected ? '已收藏' : '收藏策略' }}</text>
          </view>
        </view>

        <view class="completion-hint" v-if="scenesCompleted">
          <text>今日训练完成，明天见</text>
        </view>
      </view>

      <!-- 提交中加载 -->
      <view class="feedback-loading" v-if="submitting">
        <view class="loading-dots">
          <view class="dot"></view>
          <view class="dot"></view>
          <view class="dot"></view>
        </view>
        <text class="loading-text">AI 正在分析你的选择...</text>
      </view>
    </template>

    <!-- 无场景（异常） -->
    <view class="empty-state" v-else-if="!loading">
      <text class="empty-state-title">暂无场景</text>
      <text class="empty-state-desc">今天的场景正在准备中，稍后再来看看</text>
    </view>

    <!-- 伴侣邀请入口 -->
    <view class="invite-entry" v-if="!loading && showInviteEntry">
      <text class="invite-entry-text" @click="enterInviteCode">收到伴侣邀请？点此输入邀请码</text>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { getTodaysScene, submitChoice, getFeedback, collectStrategy } from '@/api/scenario'
import { getLatestAssessment } from '@/api/assessment'
import { getMyMatchStatus } from '@/api/match'
import { useUserStore } from '@/store/user'
import AppIcon from '@/components/app-icon/app-icon.vue'

const userStore = useUserStore()

const CATEGORY_LABELS = {
  emotion: '情绪冲突', rule: '规则执行', study: '学习习惯',
  habit: '生活习惯', social: '社交冲突', independence: '自主独立'
}

const loading = ref(true)
const submitting = ref(false)
const hasAssessment = ref(false)
const currentScene = ref(null)
const selectedOption = ref(-1)
const feedbackVisible = ref(false)
const feedbackSummary = ref('')
const feedbackDetail = ref(null)
const currentRecordId = ref(null)
const expanded = ref(false)
const isCollected = ref(false)
const dailyRefreshLeft = ref(3)
const scenesCompleted = ref(false)
const excludedSceneIds = ref([])
const showInviteEntry = ref(true)

const childAge = computed(() => {
  return userStore.defaultChild?.age || null
})

onMounted(async () => {
  await initPage()
})

async function initPage() {
  loading.value = true
  try {
    const assessRes = await getLatestAssessment()
    if (assessRes && assessRes.data) {
      hasAssessment.value = true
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
    console.warn('[父母型格] 加载评估状态失败，使用 mock:', e)
    hasAssessment.value = true
    useMockScene()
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
  try {
    try {
      const choiceRes = await submitChoice(currentScene.value.scenarioId, idx)
      if (choiceRes && choiceRes.data) currentRecordId.value = choiceRes.data.recordId
    } catch (e) { console.warn('[父母型格] 提交选择 API 失败:', e) }
    try {
      const res = await getFeedback(currentScene.value.scenarioId, currentRecordId.value)
      if (res && res.data) {
        const fb = res.data
        feedbackSummary.value = fb.summary || fb.feedbackSummary || generateLocalSummary(idx)
        feedbackDetail.value = { analysis: fb.analysis || '', alternative: fb.alternative || '', styleInsight: fb.styleInsight || '', weeklyChallenge: fb.weeklyChallenge || '' }
      } else if (res) {
        feedbackSummary.value = res.summary || res.feedbackSummary || generateLocalSummary(idx)
        feedbackDetail.value = { analysis: res.analysis || '', alternative: res.alternative || '', styleInsight: res.styleInsight || '', weeklyChallenge: res.weeklyChallenge || '' }
      } else {
        useMockFeedback(idx)
      }
    } catch (e) { console.warn('[父母型格] 获取反馈失败:', e); useMockFeedback(idx) }
    feedbackVisible.value = true
    expanded.value = false
    scenesCompleted.value = true
  } finally { submitting.value = false }
}

function useMockFeedback(idx) {
  const feedbacks = {
    0: { summary: '你习惯先"接住情绪"再解决问题，这在亲子沟通中是非常有效的一步。', detail: { analysis: '当孩子表达疲惫时，"先共情再行动"的方式能有效降低孩子的防御心理。你选择先理解他的感受，这让接下来的沟通有了一个好的起点。', alternative: '可以试试："我注意到你今天真的很累，那我们休息 5 分钟，喝点水，然后再一起看看作业有什么，好吗？"——这样既有共情，又有温和的边界。', styleInsight: '你的回应中体现了"高回应度"的温暖型特质。建议在日常沟通中保持这份共情力，同时有意识地加入一点"温和的边界"，让孩子知道你的理解和规则是可以并存的。', weeklyChallenge: '本周试试每天睡前给孩子一个"描述式肯定"：不说"你真棒"，而是说出你观察到的一个具体行为。' } },
    1: { summary: '你更关注规则和结果。偶尔先问问孩子的感受，再给出要求，效果会更好。', detail: { analysis: '规则导向的回应虽然能快速解决问题，但可能让孩子觉得自己的感受未被重视。', alternative: '可以试试："我知道你很累，作业确实要完成。要不我们先休息 10 分钟，然后你用 20 分钟把最难的科目做完？"——既共情了，也守住了底线。', styleInsight: '你的回应体现了"高要求度"的特质。清晰明确的规则让孩子有安全感。如果能偶尔在规则前先接住孩子的情绪，你的引导力量会加倍。', weeklyChallenge: '本周试试每天至少有 1 次，在下指令前先说一句共情的话。' } },
    2: { summary: '你很心疼孩子，不想给他太大压力。不过偶尔的"温和坚持"能帮孩子建立重要习惯。', detail: { analysis: '允许孩子跳过作业是出于爱和体谅。但孩子可能逐渐形成"累了就可以不做"的模式。', alternative: '可以试试："你今天真的很累，那我们不写全部，只把最重要的那道题完成，好不好？完成了妈妈给你一个大大的拥抱。"', styleInsight: '你的回应体现了"高回应度"的自由暖阳型特质。如果能偶尔加入一条小小的边界，孩子会更有方向感。', weeklyChallenge: '本周挑 1 条最重要的底线，温和而坚定地守住它。' } },
    3: { summary: '你给孩子空间自主决定，这培养了他的独立性。偶尔多一点关注和陪伴，会让孩子感受到更多支持。', detail: { analysis: '放手让孩子自己决定是他的成长机会。但如果长期缺少关注，孩子可能会把"自主"理解为"不被在意"。', alternative: '可以试试："你觉得自己今天还有精力写作业吗？如果需要我帮忙就叫我，我在旁边陪你。"', styleInsight: '你的回应体现了"低干预"的放手型特质。每天花哪怕 10 分钟的"专属时间"，就能让孩子感受到你的关注。', weeklyChallenge: '本周试试每天给孩子 10 分钟的"专属时间"——放下手机，他说了算。' } }
  }
  const fb = feedbacks[idx] || feedbacks[0]
  feedbackSummary.value = fb.summary; feedbackDetail.value = fb.detail
}

function generateLocalSummary(idx) {
  const summaries = ['你习惯先"接住情绪"再解决问题，这在亲子沟通中是非常有效的一步。', '你更关注规则和结果。偶尔先问问孩子的感受，再给出要求，效果会更好。', '你很心疼孩子，不想给他太大压力。不过偶尔的"温和坚持"能帮孩子建立重要习惯。', '你给孩子空间自主决定，这培养了他的独立性。偶尔多一点关注和陪伴，会让孩子感受到更多支持。']
  return summaries[idx] || summaries[0]
}

async function doCollect() {
  if (isCollected.value) return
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
  selectedOption.value = -1; feedbackVisible.value = false; expanded.value = false; isCollected.value = false; feedbackSummary.value = ''; feedbackDetail.value = null
  const todayKey = getTodayKey()
  uni.setStorageSync(`pt_refresh_${todayKey}`, dailyRefreshLeft.value)
  uni.setStorageSync(`pt_excluded_${todayKey}`, JSON.stringify(excludedSceneIds.value))
  await loadScene()
  uni.pageScrollTo({ scrollTop: 0, duration: 200 })
}

function goToAssessment() { uni.navigateTo({ url: '/subpackages/assessment/assessment' }) }
function enterInviteCode() {
  uni.showModal({ title: '输入邀请码', editable: true, placeholderText: '请输入伴侣发送的邀请码', success: (res) => { if (res.confirm && res.content) { uni.navigateTo({ url: `/subpackages/match/invite-landing?inviteCode=${res.content.trim().toUpperCase()}` }) } } })
}
</script>

<style lang="scss" scoped>
.page-container {
  padding: 32rpx;
  padding-top: calc(var(--status-bar-height) + 90rpx + 24rpx);
  min-height: 100vh;
  background: $bg;
}

// ── 骨架屏 ──
.skeleton-card { padding: 40rpx; }
.skeleton-line {
  height: 28rpx;
  background: linear-gradient(90deg, $border-soft 25%, $border 50%, $border-soft 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s ease-in-out infinite;
  border-radius: 12rpx;
  margin-bottom: 20rpx;
}
.skeleton-title { width: 60%; height: 36rpx; }
.skeleton-desc { width: 85%; }
.skeleton-desc.short { width: 50%; }
.skeleton-option {
  height: 84rpx;
  background: linear-gradient(90deg, $border-soft 25%, $border 50%, $border-soft 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s ease-in-out infinite;
  border-radius: 16rpx;
  margin-bottom: 16rpx;
}

// ── 空态引导 ──
.empty-guide { text-align: center; padding: 120rpx 48rpx 40rpx; }
.empty-guide-icon {
  width: 128rpx; height: 128rpx; border-radius: 36rpx;
  background: $accent-soft; display: flex; align-items: center; justify-content: center;
  margin: 0 auto 36rpx;
}
.empty-guide-title { font-size: 40rpx; font-weight: 700; color: $fg; letter-spacing: -0.02em; display: block; margin-bottom: 16rpx; }
.empty-guide-desc { font-size: 28rpx; color: $muted; line-height: 1.6; display: block; margin-bottom: 52rpx; }
.empty-guide-btn { display: inline-flex; padding: 26rpx 72rpx; border-radius: 52rpx; font-size: 30rpx; }

// ── 场景卡 ──
.scene-card { margin-bottom: 32rpx; }
.scene-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 28rpx; }
.scene-badges { display: flex; align-items: center; gap: 12rpx; }
.pill {
  padding: 8rpx 22rpx; border-radius: 32rpx;
  font-size: 22rpx; font-weight: 600; letter-spacing: 0.02em;
}
.pill-scene { background: $accent-soft; color: $accent; }
.pill-category { background: $warning-soft; color: $warning; }
.scene-refresh { font-size: 24rpx; color: $muted; }
.scene-body { margin-bottom: 32rpx; }
.scene-title { font-size: 38rpx; font-weight: 700; color: $fg; line-height: 1.4; letter-spacing: -0.015em; display: block; margin-bottom: 14rpx; }
.scene-description { font-size: 28rpx; color: $muted; line-height: 1.7; display: block; }

// ── 选项 ──
.scene-options { display: flex; flex-direction: column; gap: 16rpx; }
.option-item {
  display: flex; align-items: flex-start; gap: 18rpx;
  padding: 28rpx 28rpx; border: 1.5px solid $border-soft; border-radius: 20rpx;
  background: $surface; transition: all 0.15s var(--ease-out);
  &:active { transform: scale(0.98); }
}
.option-selected { border-color: $accent; background: $accent-soft; }
.option-disabled { opacity: 0.4; pointer-events: none; }
.option-label {
  flex-shrink: 0; width: 48rpx; height: 48rpx; border-radius: 14rpx;
  background: $bg; display: flex; align-items: center; justify-content: center;
  font-size: 24rpx; color: $muted; font-weight: 700;
}
.option-selected .option-label { background: $accent; color: #ffffff; }
.option-text { flex: 1; font-size: 28rpx; color: $fg; line-height: 1.6; }

// ── 提交中 ──
.feedback-loading { display: flex; flex-direction: column; align-items: center; padding: 48rpx; }
.loading-dots { display: flex; gap: 12rpx; margin-bottom: 20rpx; }
.loading-dots .dot { width: 18rpx; height: 18rpx; border-radius: 50%; background: $accent; animation: dotPulse 1.4s ease-in-out infinite; }
.loading-dots .dot:nth-child(2) { animation-delay: 0.2s; }
.loading-dots .dot:nth-child(3) { animation-delay: 0.4s; }
.loading-text { font-size: 26rpx; color: $muted; }

// ── 反馈卡 ──
.feedback-card { animation: fadeInUp 0.5s var(--ease-out); }
.feedback-summary { padding-bottom: 24rpx; border-bottom: 1px solid $border-soft; margin-bottom: 8rpx; }
.feedback-text { font-size: 32rpx; color: $fg; line-height: 1.8; display: block; font-weight: 500; }
.feedback-expand { display: flex; align-items: center; justify-content: center; gap: 8rpx; margin-top: 20rpx; padding: 8rpx 0; }
.feedback-expand-text { font-size: 26rpx; color: $accent; font-weight: 550; }
.feedback-expand-arrow { font-size: 20rpx; color: $accent; }

// ── 详细反馈 ──
.feedback-detail { padding-top: 24rpx; }
.detail-block { margin-bottom: 24rpx; &:last-of-type { margin-bottom: 16rpx; } }
.detail-title { font-size: 24rpx; font-weight: 700; color: $muted; letter-spacing: 0.02em; display: block; margin-bottom: 10rpx; }
.detail-text { font-size: 26rpx; color: $fg; line-height: 1.8; display: block; }
.collect-row { display: flex; justify-content: center; padding: 8rpx 0 4rpx; }
.collect-btn {
  padding: 16rpx 40rpx; border-radius: 48rpx; border: 1.5px solid $border;
  font-size: 26rpx; color: $muted; letter-spacing: 0.02em; transition: all 0.15s;
  &.collected { border-color: $accent; background: $accent-soft; color: $accent; }
}

// ── 操作按钮 ──
.feedback-actions { display: flex; gap: 16rpx; margin-top: 28rpx; }
.action-btn {
  flex: 1; text-align: center; padding: 24rpx 16rpx; border-radius: 48rpx;
  font-size: 28rpx; font-weight: 600; letter-spacing: 0.02em;
  &.primary { background: $accent; color: #ffffff; box-shadow: 0 4px 14px rgba(224,123,90,0.22); &:active { background: $accent-deep; transform: scale(0.97); } }
  &.secondary { background: $surface; color: $fg; border: 1.5px solid $border; &:active { background: $bg; } }
}

// ── 完成提示 ──
.completion-hint { text-align: center; margin-top: 24rpx; padding: 22rpx; background: $success-soft; border-radius: 20rpx; font-size: 26rpx; color: $success; font-weight: 550; }

// ── 通用空态 ──
.empty-state { text-align: center; padding: 60rpx 48rpx 40rpx; &-title { font-size: 30rpx; font-weight: 600; color: $muted; display: block; margin-bottom: 12rpx; } &-desc { font-size: 26rpx; color: #bbb; display: block; } }

// ── 伴侣邀请入口 ──
.invite-entry { text-align: center; padding: 20rpx 32rpx 32rpx; &-text { font-size: 26rpx; color: $accent; font-weight: 550; } }
</style>
