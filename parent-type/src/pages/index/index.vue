<template>
  <view class="page-container">
    <!-- 加载骨架屏 -->
    <view class="scene-card skeleton-card" v-if="loading">
      <view class="skeleton-line skeleton-title"></view>
      <view class="skeleton-line skeleton-desc"></view>
      <view class="skeleton-line skeleton-desc short"></view>
      <view class="skeleton-option"></view>
      <view class="skeleton-option"></view>
      <view class="skeleton-option"></view>
    </view>

    <!-- 空态：未完成评估 -->
    <view class="empty-guide" v-else-if="!hasAssessment">
      <view class="empty-guide-icon">🧭</view>
      <text class="empty-guide-title">发现你的育儿风格</text>
      <text class="empty-guide-desc">完成 2 分钟的风格探索后，AI 将为你定制每日场景训练</text>
      <view class="empty-guide-btn" @click="goToAssessment">
        <text>开始探索</text>
      </view>
    </view>

    <!-- 今日场景卡 -->
    <template v-else-if="currentScene">
      <view class="scene-card">
        <view class="scene-header">
          <view class="scene-badge">
            <text class="scene-day">今日场景</text>
            <text class="scene-category" v-if="currentScene.categoryLabel">{{ currentScene.categoryLabel }}</text>
          </view>
          <text class="scene-refresh" @click="refreshScene">🔄 换一个（今日还可换 {{ dailyRefreshLeft }} 次）</text>
        </view>

        <view class="scene-body">
          <text class="scene-title">{{ currentScene.title }}</text>
          <text class="scene-description" v-if="currentScene.description">{{ currentScene.description }}</text>
        </view>

        <!-- 选项列表 -->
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
            <view class="option-label-wrap">
              <text class="option-label">{{ ['A', 'B', 'C', 'D'][idx] }}</text>
            </view>
            <text class="option-text">{{ typeof option === 'string' ? option : option.text || option }}</text>
          </view>
        </view>
      </view>

      <!-- AI 反馈区 -->
      <view class="feedback-card" v-if="feedbackVisible">
        <!-- 一句话反馈 -->
        <view class="feedback-mirror">
          <text class="feedback-icon">🪞</text>
          <text class="feedback-one-liner">{{ feedbackSummary }}</text>
          <view class="feedback-expand-btn" @click="expanded = !expanded">
            <text>{{ expanded ? '收起 ▲' : '展开更多 ▼' }}</text>
          </view>
        </view>

        <!-- 手风琴展开：详细反馈 -->
        <view class="feedback-detail" v-if="expanded && feedbackDetail">
          <!-- 分析 -->
          <view class="detail-block" v-if="feedbackDetail.analysis">
            <view class="detail-block-header">
              <text class="detail-dot dot-analysis"></text>
              <text class="detail-block-title">情景分析</text>
            </view>
            <text class="detail-block-text">{{ feedbackDetail.analysis }}</text>
          </view>

          <!-- 替代方案 -->
          <view class="detail-block" v-if="feedbackDetail.alternative">
            <view class="detail-block-header">
              <text class="detail-dot dot-alternative"></text>
              <text class="detail-block-title">换个方式试试</text>
            </view>
            <text class="detail-block-text">{{ feedbackDetail.alternative }}</text>
          </view>

          <!-- 风格画像关联 -->
          <view class="detail-block" v-if="feedbackDetail.styleInsight">
            <view class="detail-block-header">
              <text class="detail-dot dot-style"></text>
              <text class="detail-block-title">风格观察</text>
            </view>
            <text class="detail-block-text">{{ feedbackDetail.styleInsight }}</text>
          </view>

          <!-- 本周挑战 -->
          <view class="detail-block" v-if="feedbackDetail.weeklyChallenge">
            <view class="detail-block-header">
              <text class="detail-dot dot-challenge"></text>
              <text class="detail-block-title">本周小挑战</text>
            </view>
            <text class="detail-block-text">{{ feedbackDetail.weeklyChallenge }}</text>
          </view>

          <!-- 收藏按钮 -->
          <view class="collect-row">
            <view class="collect-btn" :class="{ collected: isCollected }" @click="doCollect">
              <text>{{ isCollected ? '❤️ 已收藏' : '🤍 收藏这个策略' }}</text>
            </view>
          </view>
        </view>

        <!-- 操作按钮 -->
        <view class="feedback-actions">
          <view class="action-btn" @click="refreshScene">
            <text class="action-btn-main">🔄 换个场景</text>
            <text class="action-btn-sub">今日还可换 {{ dailyRefreshLeft }} 次</text>
          </view>
          <view class="action-btn primary" @click="doCollect">
            <text>{{ isCollected ? '❤️ 已收藏' : '📌 收藏策略' }}</text>
          </view>
        </view>

        <!-- 完成提示 -->
        <view class="completion-hint" v-if="scenesCompleted">
          <text>✅ 今日训练完成，明天见 🌱</text>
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

    <!-- 收到伴侣邀请入口 -->
    <view class="invite-entry" v-if="!loading && showInviteEntry">
      <text class="invite-entry-text" @click="enterInviteCode">📨 收到伴侣邀请？点此输入邀请码</text>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { getTodaysScene, submitChoice, getFeedback, collectStrategy } from '@/api/scenario'
import { getLatestAssessment } from '@/api/assessment'
import { getMyMatchStatus } from '@/api/match'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

// 类别映射
const CATEGORY_LABELS = {
  emotion: '情绪冲突', rule: '规则执行', study: '学习习惯',
  habit: '生活习惯', social: '社交冲突', independence: '自主独立'
}

// ── 状态 ──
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
const dailyRefreshLeft = ref(3)  // 每日最多换 3 次场景
const scenesCompleted = ref(false)
const excludedSceneIds = ref([])  // 本日已展示过的场景 ID，避免"换一个"返回同一个
const showInviteEntry = ref(true) // 默认显示，服务端查询后按状态控制

// 从 store 获取孩子年龄
const childAge = computed(() => {
  return userStore.defaultChild?.age || null
})

onMounted(async () => {
  await initPage()
})

async function initPage() {
  loading.value = true
  try {
    // 检查是否完成评估
    const assessRes = await getLatestAssessment()
    if (assessRes && assessRes.data) {
      hasAssessment.value = true
      // 从 local 恢复今日状态
      const todayKey = getTodayKey()
      const savedRefresh = uni.getStorageSync(`pt_refresh_${todayKey}`)
      dailyRefreshLeft.value = savedRefresh !== '' ? savedRefresh : 3
      const savedExcluded = uni.getStorageSync(`pt_excluded_${todayKey}`)
      if (savedExcluded) excludedSceneIds.value = JSON.parse(savedExcluded)
      await loadScene()
    } else {
      hasAssessment.value = false
    }

    // 查询匹配状态，智能控制邀请入口显示
    try {
      const matchRes = await getMyMatchStatus()
      if (matchRes && matchRes.data) {
        const status = matchRes.data.status
        // 已匹配的用户不显示入口（其他人：none / pending_sent 都显示）
        showInviteEntry.value = (status !== 'matched')
      }
    } catch (_) {
      // API 不可用时不阻挡用户
      showInviteEntry.value = true
    }
  } catch (e) {
    // API 未就绪时，使用 mock 数据确保页面可渲染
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

// ── 选择选项 ──
async function selectOption(idx) {
  if (selectedOption.value >= 0 || submitting.value) return
  selectedOption.value = idx
  submitting.value = true

  try {
    // 提交选择
    try {
      const choiceRes = await submitChoice(currentScene.value.scenarioId, idx)
      if (choiceRes && choiceRes.data) {
        currentRecordId.value = choiceRes.data.recordId
      }
    } catch (e) {
      console.warn('[父母型格] 提交选择 API 失败:', e)
    }

    // 获取反馈
    try {
      const res = await getFeedback(currentScene.value.scenarioId, currentRecordId.value)
      if (res && res.data) {
        const fb = res.data
        feedbackSummary.value = fb.summary || fb.feedbackSummary || generateLocalSummary(idx)
        feedbackDetail.value = {
          analysis: fb.analysis || '',
          alternative: fb.alternative || '',
          styleInsight: fb.styleInsight || '',
          weeklyChallenge: fb.weeklyChallenge || ''
        }
      } else if (res) {
        feedbackSummary.value = res.summary || res.feedbackSummary || generateLocalSummary(idx)
        feedbackDetail.value = {
          analysis: res.analysis || '',
          alternative: res.alternative || '',
          styleInsight: res.styleInsight || '',
          weeklyChallenge: res.weeklyChallenge || ''
        }
      } else {
        useMockFeedback(idx)
      }
    } catch (e) {
      console.warn('[父母型格] 获取反馈失败:', e)
      useMockFeedback(idx)
    }

    feedbackVisible.value = true
    expanded.value = false
    scenesCompleted.value = true
  } finally {
    submitting.value = false
  }
}

function useMockFeedback(idx) {
  const feedbacks = {
    0: {
      summary: '你习惯先"接住情绪"再解决问题，这在亲子沟通中是非常有效的一步。',
      detail: {
        analysis: '当孩子表达疲惫时，"先共情再行动"的方式能有效降低孩子的防御心理。你选择先理解他的感受，这让接下来的沟通有了一个好的起点。',
        alternative: '可以试试："我注意到你今天真的很累，那我们先休息 5 分钟，喝点水，然后再一起看看作业有什么，好吗？"——这样既有共情，又有温和的边界。',
        styleInsight: '你的回应中体现了"高回应度"的温暖型特质。建议在日常沟通中保持这份共情力，同时有意识地加入一点"温和的边界"，让孩子知道你的理解和规则是可以并存的。',
        weeklyChallenge: '本周试试每天睡前给孩子一个"描述式肯定"：不说"你真棒"，而是说出你观察到的一个具体行为。比如"今天看到你自己收拾了书包"。'
      }
    },
    1: {
      summary: '你更关注规则和结果。偶尔先问问孩子的感受，再给出要求，效果会更好。',
      detail: {
        analysis: '规则导向的回应虽然能快速解决问题，但可能让孩子觉得自己的感受未被重视。长期来看，孩子可能因为害怕批评而隐藏真实情绪。',
        alternative: '可以试试："我知道你很累，作业确实要完成。要不我们先休息 10 分钟，然后你用 20 分钟把最难的科目做完，简单的留在后面？"——既共情了，也守住了底线。',
        styleInsight: '你的回应体现了"高要求度"的特质。清晰明确的规则让孩子有安全感。如果能偶尔在规则前先接住孩子的情绪，你的引导力量会加倍。',
        weeklyChallenge: '本周试试每天至少有 1 次，在下指令前先说一句共情的话。比如"我知道你还想玩"→然后才说"现在该洗澡了"。'
      }
    },
    2: {
      summary: '你很心疼孩子，不想给他太大压力。不过偶尔的"温和坚持"能帮孩子建立重要习惯。',
      detail: {
        analysis: '允许孩子跳过作业是出于爱和体谅。但孩子可能逐渐形成"累了就可以不做的"模式，久而久之影响学习习惯的建立。',
        alternative: '可以试试："你今天真的很累，那我们不写全部，只把最重要的那道题完成，好不好？完成了妈妈给你一个大大的拥抱。"——既回应了疲惫，也种下了"坚持"的小种子。',
        styleInsight: '你的回应体现了"高回应度"的自由暖阳型特质。你家的氛围温暖又安全，这是非常珍贵的。如果能偶尔加入一条小小的边界，孩子会更有方向感。',
        weeklyChallenge: '本周挑 1 条最重要的底线（比如睡觉时间或屏幕时间），温和而坚定地守住它。每次孩子遵守了，给他一个大大的肯定。'
      }
    },
    3: {
      summary: '你给孩子空间自主决定，这培养了他的独立性。偶尔多一点关注和陪伴，会让孩子感受到更多支持。',
      detail: {
        analysis: '放手让孩子自己决定是他的成长机会。但如果长期缺少关注，孩子可能会把"自主"理解为"不被在意"。',
        alternative: '可以试试："你觉得自己今天还有精力写作业吗？如果需要我帮忙就叫我，我在旁边陪你。"——既尊重了他的自主权，也传递了"我在关注你"的信号。',
        styleInsight: '你的回应体现了"低干预"的放手型特质。孩子在这样的环境下常常发展出不错的自主能力。每天花哪怕 10 分钟的"专属时间"，就能让孩子感受到你的关注和支持。',
        weeklyChallenge: '本周试试每天给孩子 10 分钟的"专属时间"——放下手机，他说了算。可以是聊天、玩游戏、一起做个小事。'
      }
    }
  }

  const fb = feedbacks[idx] || feedbacks[0]
  feedbackSummary.value = fb.summary
  feedbackDetail.value = fb.detail
}

function generateLocalSummary(idx) {
  const summaries = [
    '你习惯先"接住情绪"再解决问题，这在亲子沟通中是非常有效的一步。',
    '你更关注规则和结果。偶尔先问问孩子的感受，再给出要求，效果会更好。',
    '你很心疼孩子，不想给他太大压力。不过偶尔的"温和坚持"能帮孩子建立重要习惯。',
    '你给孩子空间自主决定，这培养了他的独立性。偶尔多一点关注和陪伴，会让孩子感受到更多支持。'
  ]
  return summaries[idx] || summaries[0]
}

// ── 收藏 ──
async function doCollect() {
  if (isCollected.value) return
  try {
    await collectStrategy(
      currentRecordId.value,
      currentScene.value.title,
      JSON.stringify({
        summary: feedbackSummary.value,
        analysis: feedbackDetail.value?.analysis || '',
        alternative: feedbackDetail.value?.alternative || '',
        styleInsight: feedbackDetail.value?.styleInsight || '',
        weeklyChallenge: feedbackDetail.value?.weeklyChallenge || ''
      }),
      currentScene.value.category || 'general'
    )
    isCollected.value = true
    uni.showToast({ title: '已收藏到工具箱', icon: 'success' })
  } catch (e) {
    console.warn('[父母型格] 收藏 API 失败:', e)
    isCollected.value = false
    uni.showToast({ title: '收藏失败，请稍后重试', icon: 'none' })
  }
}

// ── 换场景 ──
async function refreshScene() {
  if (dailyRefreshLeft.value <= 0) {
    uni.showToast({ title: '今日换场景次数已用完', icon: 'none' })
    return
  }
  // 记录当前场景到排除列表
  if (currentScene.value) {
    excludedSceneIds.value.push(currentScene.value.scenarioId)
  }
  dailyRefreshLeft.value--
  selectedOption.value = -1
  feedbackVisible.value = false
  expanded.value = false
  isCollected.value = false
  feedbackSummary.value = ''
  feedbackDetail.value = null
  // 持久化
  const todayKey = getTodayKey()
  uni.setStorageSync(`pt_refresh_${todayKey}`, dailyRefreshLeft.value)
  uni.setStorageSync(`pt_excluded_${todayKey}`, JSON.stringify(excludedSceneIds.value))
  await loadScene()
  uni.pageScrollTo({ scrollTop: 0, duration: 200 })
}

// ── 跳转评估 ──
function goToAssessment() {
  uni.navigateTo({ url: '/subpackages/assessment/assessment' })
}

function enterInviteCode() {
  uni.showModal({
    title: '输入邀请码',
    editable: true,
    placeholderText: '请输入伴侣发送的邀请码',
    success: (res) => {
      if (res.confirm && res.content) {
        const code = res.content.trim().toUpperCase()
        uni.navigateTo({ url: `/subpackages/match/invite-landing?inviteCode=${code}` })
      }
    }
  })
}
</script>

<style lang="scss" scoped>
$primary: #4A6CF7;
$primary-light: #EDF1FF;

.page-container {
  padding: 32rpx;
  padding-top: calc(var(--status-bar-height) + 90rpx + 24rpx);
  min-height: 100vh;
  background: #F7F8FC;
}

// ── 骨架屏 ──
.skeleton-card {
  background: #fff;
  border-radius: 24rpx;
  padding: 40rpx;
}
.skeleton-line {
  height: 28rpx;
  background: linear-gradient(90deg, #f0f0f0 25%, #e8e8e8 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s ease-in-out infinite;
  border-radius: 8rpx;
  margin-bottom: 20rpx;
}
.skeleton-title { width: 60%; height: 36rpx; }
.skeleton-desc { width: 85%; }
.skeleton-desc.short { width: 50%; }
.skeleton-option {
  height: 80rpx;
  background: linear-gradient(90deg, #f0f0f0 25%, #e8e8e8 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s ease-in-out infinite;
  border-radius: 16rpx;
  margin-bottom: 16rpx;
}

@keyframes shimmer {
  0% { background-position: -200% 0; }
  100% { background-position: 200% 0; }
}

// ── 空态引导 ──
.empty-guide {
  text-align: center;
  padding: 120rpx 48rpx 40rpx;
}
.empty-guide-icon {
  font-size: 88rpx;
  display: block;
  margin-bottom: 24rpx;
}
.empty-guide-title {
  font-size: 36rpx;
  font-weight: 700;
  color: #1a1a1a;
  display: block;
  margin-bottom: 16rpx;
}
.empty-guide-desc {
  font-size: 28rpx;
  color: #666;
  line-height: 1.6;
  display: block;
  margin-bottom: 48rpx;
}
.empty-guide-btn {
  display: inline-block;
  padding: 24rpx 64rpx;
  background: linear-gradient(135deg, $primary, #6B8AFF);
  border-radius: 48rpx;
  box-shadow: 0 8rpx 24rpx rgba($primary, 0.3);
}
.empty-guide-btn text {
  color: #fff;
  font-size: 32rpx;
  font-weight: 600;
}

// ── 场景卡 ──
.scene-card {
  background: #fff;
  border-radius: 24rpx;
  padding: 40rpx;
  box-shadow: 0 4rpx 24rpx rgba(0, 0, 0, 0.06);
  margin-bottom: 32rpx;
}

.scene-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 28rpx;
}

.scene-badge {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.scene-badge .scene-day,
.scene-badge .scene-category {
  background: $primary-light;
  padding: 8rpx 20rpx;
  border-radius: 8rpx;
  font-size: 24rpx;
  font-weight: 600;
}

.scene-day {
  color: $primary;
}

.scene-category {
  color: #F59E0B;
  background: #FFFBEB;
}

.scene-refresh {
  font-size: 24rpx;
  color: #999;
}

.scene-body {
  margin-bottom: 32rpx;
}

.scene-title {
  font-size: 36rpx;
  font-weight: 700;
  color: #1a1a1a;
  line-height: 1.5;
  display: block;
  margin-bottom: 12rpx;
}

.scene-description {
  font-size: 28rpx;
  color: #666;
  line-height: 1.7;
  display: block;
}

// ── 选项 ──
.scene-options {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.option-item {
  display: flex;
  align-items: flex-start;
  gap: 16rpx;
  padding: 24rpx 24rpx;
  border: 2rpx solid #eee;
  border-radius: 16rpx;
  transition: all 0.2s ease;
  background: #fafafa;
}

.option-item:active {
  transform: scale(0.98);
}

.option-selected {
  border-color: $primary;
  background: $primary-light;
}

.option-disabled {
  opacity: 0.5;
  pointer-events: none;
}

.option-label-wrap {
  flex-shrink: 0;
  width: 44rpx;
  height: 44rpx;
  border-radius: 50%;
  background: #eee;
  display: flex;
  align-items: center;
  justify-content: center;
}

.option-selected .option-label-wrap {
  background: $primary;
}

.option-label {
  font-size: 24rpx;
  color: #999;
  font-weight: 700;
}

.option-selected .option-label {
  color: #fff;
}

.option-text {
  flex: 1;
  font-size: 28rpx;
  color: #333;
  line-height: 1.6;
}

// ── 提交中 ──
.feedback-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 48rpx;
}

.loading-dots {
  display: flex;
  gap: 12rpx;
  margin-bottom: 20rpx;
}

.loading-dots .dot {
  width: 16rpx;
  height: 16rpx;
  border-radius: 50%;
  background: $primary;
  animation: dotPulse 1.4s ease-in-out infinite;
}
.loading-dots .dot:nth-child(2) { animation-delay: 0.2s; }
.loading-dots .dot:nth-child(3) { animation-delay: 0.4s; }

@keyframes dotPulse {
  0%, 80%, 100% { opacity: 0.3; transform: scale(0.8); }
  40% { opacity: 1; transform: scale(1.2); }
}

.loading-text {
  font-size: 26rpx;
  color: #999;
}

// ── 反馈卡 ──
.feedback-card {
  background: #fff;
  border-radius: 24rpx;
  padding: 40rpx;
  box-shadow: 0 4rpx 24rpx rgba(0, 0, 0, 0.06);
  animation: fadeInUp 0.4s ease-out;
}

@keyframes fadeInUp {
  from { opacity: 0; transform: translateY(24rpx); }
  to { opacity: 1; transform: translateY(0); }
}

.feedback-mirror {
  text-align: center;
  margin-bottom: 24rpx;
}

.feedback-icon {
  font-size: 56rpx;
  display: block;
  margin-bottom: 16rpx;
}

.feedback-one-liner {
  font-size: 30rpx;
  color: #333;
  line-height: 1.8;
  white-space: pre-line;
  display: block;
  padding: 0 8rpx;
}

.feedback-expand-btn {
  margin-top: 20rpx;
  text-align: center;
}

.feedback-expand-btn text {
  font-size: 26rpx;
  color: $primary;
  font-weight: 500;
}

// ── 详细反馈 ──
.feedback-detail {
  margin-top: 8rpx;
  border-top: 1rpx solid #f0f0f0;
  padding-top: 28rpx;
}

.detail-block {
  margin-bottom: 24rpx;
}

.detail-block-header {
  display: flex;
  align-items: center;
  gap: 10rpx;
  margin-bottom: 10rpx;
}

.detail-dot {
  width: 10rpx;
  height: 10rpx;
  border-radius: 50%;
}
.dot-analysis { background: #4A6CF7; }
.dot-alternative { background: #10B981; }
.dot-style { background: #F59E0B; }
.dot-challenge { background: #EF4444; }

.detail-block-title {
  font-size: 26rpx;
  font-weight: 700;
  color: #1a1a1a;
}

.detail-block-text {
  font-size: 26rpx;
  color: #555;
  line-height: 1.8;
  display: block;
  padding-left: 20rpx;
}

.collect-row {
  display: flex;
  justify-content: center;
  padding: 16rpx 0 8rpx;
}

.collect-btn {
  padding: 16rpx 40rpx;
  border-radius: 32rpx;
  border: 2rpx solid #eee;
  transition: all 0.2s;
}

.collect-btn text {
  font-size: 26rpx;
  color: #999;
}

.collect-btn.collected {
  border-color: #FF6B6B;
  background: #FFF5F5;
}

.collect-btn.collected text {
  color: #FF6B6B;
}

// ── 操作按钮 ──
.feedback-actions {
  display: flex;
  gap: 16rpx;
  margin-top: 32rpx;
}

.action-btn {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 22rpx 16rpx;
  border-radius: 16rpx;
  font-size: 28rpx;
  border: 2rpx solid #ddd;
  color: #666;
  background: #fff;
}

.action-btn-main {
  font-size: 28rpx;
  display: block;
}

.action-btn-sub {
  font-size: 22rpx;
  color: #999;
  display: block;
  margin-top: 6rpx;
}

.action-btn.primary {
  background: $primary;
  color: #fff;
  border-color: $primary;

  .action-btn-sub {
    color: rgba(255, 255, 255, 0.7);
  }
}

// ── 完成提示 ──
.completion-hint {
  text-align: center;
  margin-top: 24rpx;
  padding: 20rpx;
  background: #ECFDF5;
  border-radius: 16rpx;
}

.completion-hint text {
  font-size: 26rpx;
  color: #059669;
  font-weight: 500;
}

// ── 通用空态 ──
.empty-state {
  text-align: center;
  padding: 60rpx 48rpx 40rpx;
}
.empty-state-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #999;
  display: block;
  margin-bottom: 12rpx;
}
.empty-state-desc {
  font-size: 26rpx;
  color: #bbb;
  display: block;
}

// ── 伴侣邀请入口 ──
.invite-entry {
  text-align: center;
  padding: 20rpx 32rpx 32rpx;
}
.invite-entry-text {
  font-size: 26rpx;
  color: $primary;
  font-weight: 500;
}
</style>
