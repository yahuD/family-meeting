<template>
  <view class="page-container">
    <!-- 风格画像卡片 -->
    <view class="profile-card" v-if="hasAssessment && assessmentResult" :class="'style-' + (assessmentResult.primaryStyle || 'mixed')">
      <view class="profile-inner">
        <view class="profile-emoji">{{ styleEmoji }}</view>
        <view class="profile-info">
          <text class="profile-label">你的育儿风格</text>
          <text class="profile-style-type">{{ styleLabel }}</text>
          <text class="profile-tagline">{{ styleTagline }}</text>
        </view>
        <text class="profile-arrow">›</text>
      </view>
      <view class="profile-action-row" @click="goToResult">
        <text>查看完整报告</text>
      </view>
    </view>

    <view class="profile-card empty-card" v-else-if="!loading" @click="startAssessment">
      <view class="profile-inner">
        <view class="profile-emoji">🔍</view>
        <view class="profile-info">
          <text class="profile-label">认识一下你的育儿风格</text>
          <text class="profile-tagline">花 2 分钟，让 AI 的建议更懂你</text>
        </view>
        <text class="profile-arrow">›</text>
      </view>
    </view>

    <!-- 加载骨架 -->
    <view class="profile-card skeleton-profile" v-else>
      <view class="profile-inner">
        <view class="skeleton-avatar"></view>
        <view class="profile-info">
          <view class="skeleton-line skeleton-label"></view>
          <view class="skeleton-line skeleton-style"></view>
        </view>
      </view>
    </view>

    <!-- 伴侣匹配 -->
    <view class="section-card">
      <text class="section-title">👫 伴侣匹配</text>

      <!-- 已匹配 -->
      <view v-if="partnerMatched" class="partner-matched">
        <view class="partner-row">
          <view class="partner-item">
            <text class="partner-role">你</text>
            <text class="partner-style-tag">{{ styleLabel }}</text>
          </view>
          <view class="partner-vs">
            <text class="vs-icon">×</text>
          </view>
          <view class="partner-item">
            <text class="partner-role">伴侣</text>
            <text class="partner-style-tag partner-tag">{{ partnerStyleLabel }}</text>
          </view>
        </view>
        <view class="partner-report-btn" @click="goToMatchReport">
          <text>查看匹配报告 →</text>
        </view>
      </view>

      <!-- 已邀请等待中 -->
      <view v-else-if="partnerInvited" class="partner-waiting">
        <text class="waiting-icon">📨</text>
        <text class="waiting-text">已发送邀请，等待伴侣完成评估</text>
        <view class="invite-again-btn" @click="doGenerateCode">
          <text>再次邀请</text>
        </view>
      </view>

      <!-- 未邀请 -->
      <view v-else class="partner-invite">
        <text class="invite-desc">邀请伴侣测一测，看看你们的匹配度</text>
        <view class="invite-btn" @click="doGenerateCode">
          <text>📤 邀请伴侣测一测</text>
        </view>
      </view>
    </view>

    <!-- 风格趋势 -->
    <view class="section-card">
      <text class="section-title">📊 风格趋势</text>
      <view class="trend-placeholder">
        <text class="trend-icon">📈</text>
        <text class="trend-text" v-if="assessmentCount > 1">
          你已完成 {{ assessmentCount }} 次评估，趋势图即将上线
        </text>
        <text class="trend-text" v-else>
          完成第二次评估后解锁趋势图
        </text>
      </view>
    </view>

    <!-- 重新评估 -->
    <view class="retest-btn" @click="startAssessment">
      <text>🔄 重新评估</text>
    </view>

    <!-- 分享码弹窗 -->
    <view class="share-overlay" v-if="showShareModal" @click="showShareModal = false">
      <view class="share-modal" @click.stop>
        <text class="share-modal-title">邀请伴侣</text>
        <text class="share-modal-desc">将此邀请码发送给伴侣</text>
        <view class="share-code-box">
          <text class="share-code">{{ inviteCode }}</text>
        </view>
        <view class="share-modal-hint">
          <text>请伴侣在小程序首页点击"收到伴侣邀请"入口，输入此码开始评估</text>
        </view>
        <view class="share-modal-btn" @click="copyInviteCode">
          <text>复制邀请码</text>
        </view>
        <view class="share-modal-close" @click="showShareModal = false">
          <text>关闭</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getLatestAssessment } from '@/api/assessment'
import { generateMatchCode, getMatchReport } from '@/api/match'

const loading = ref(true)
const hasAssessment = ref(false)
const assessmentResult = ref(null)
const assessmentCount = ref(1)

const partnerMatched = ref(false)
const partnerInvited = ref(false)
const partnerStyleLabel = ref('')
const partnerMatchId = ref('')

const showShareModal = ref(false)
const inviteCode = ref('')

// 从 storage 恢复本地缓存
onMounted(async () => {
  await loadData()
})

async function loadData() {
  loading.value = true
  try {
    const res = await getLatestAssessment()
    if (res && res.data) {
      hasAssessment.value = true
      assessmentResult.value = res.data
      assessmentCount.value = res.data.assessmentCount || 1
      // 检查是否有匹配信息
      try {
        const matchRes = await getMatchReport()
        if (matchRes && matchRes.data) {
          partnerMatched.value = true
          partnerStyleLabel.value = matchRes.data.partnerStyleLabel || ''
          partnerMatchId.value = matchRes.data.matchId || ''
        }
      } catch (_) {
        // 无匹配信息，检查是否已邀请
        const invited = uni.getStorageSync('partner_invited')
        if (invited) {
          partnerInvited.value = true
        }
      }
    } else {
      hasAssessment.value = false
    }
  } catch (e) {
    console.warn('[父母型格] 加载数据失败:', e)
    // 从本地缓存恢复
    const cached = uni.getStorageSync('assessment_result')
    if (cached) {
      hasAssessment.value = true
      assessmentResult.value = cached
    }
    const invited = uni.getStorageSync('partner_invited')
    if (invited) partnerInvited.value = true
  } finally {
    loading.value = false
  }
}

// ── 计算属性 ──
const styleLabel = computed(() => {
  if (!assessmentResult.value) return ''
  return assessmentResult.value.primaryLabel || styleLabels[assessmentResult.value.primaryStyle] || ''
})

const styleEmoji = computed(() => {
  const map = {
    authoritative: '🤝',
    authoritarian: '⚓',
    permissive: '☀️',
    uninvolved: '🍃',
    mixed: '🎨'
  }
  return map[assessmentResult.value?.primaryStyle] || '🎨'
})

const styleTagline = computed(() => {
  const map = {
    authoritative: '有规则也有拥抱，孩子心里特有底气',
    authoritarian: '爱得深、盼得切，希望孩子少走弯路',
    permissive: '满满的爱与自由，孩子如沐春风',
    uninvolved: '给孩子空间，相信成长自有节奏',
    mixed: '看情况出招，你的育儿工具箱很丰富'
  }
  return map[assessmentResult.value?.primaryStyle] || ''
})

const styleLabels = {
  authoritative: '温暖引路型',
  authoritarian: '规则掌舵型',
  permissive: '自由暖阳型',
  uninvolved: '从容放手型',
  mixed: '灵活切换型'
}

// ── 操作 ──
function startAssessment() {
  uni.navigateTo({ url: '/subpackages/assessment/assessment' })
}

function goToResult() {
  uni.navigateTo({ url: '/subpackages/assessment/result' })
}

async function doGenerateCode() {
  try {
    const res = await generateMatchCode()
    inviteCode.value = res.data?.code || res.code || ''
    showShareModal.value = true
    uni.setStorageSync('partner_invited', true)
    partnerInvited.value = true
  } catch (e) {
    console.warn('[父母型格] 生成匹配码失败:', e)
    // mock 邀请码
    inviteCode.value = 'PT' + Date.now().toString(36).toUpperCase()
    showShareModal.value = true
    uni.setStorageSync('partner_invited', true)
    partnerInvited.value = true
  }
}

function copyInviteCode() {
  uni.setClipboardData({
    data: inviteCode.value,
    success: () => {
      uni.showToast({ title: '已复制邀请码', icon: 'success' })
      showShareModal.value = false
    }
  })
}

function goToMatchReport() {
  if (partnerMatchId.value) {
    uni.navigateTo({ url: `/subpackages/match/match-report?matchId=${partnerMatchId.value}` })
  }
}
</script>

<style lang="scss" scoped>
$primary: #4A6CF7;
$primary-light: #EDF1FF;

.page-container {
  padding: 32rpx;
  min-height: 100vh;
  background: #F7F8FC;
}

// ── 骨架屏 ──
.skeleton-profile {
  background: #fff;
  border-radius: 24rpx;
  padding: 40rpx;
  margin-bottom: 24rpx;
}

.skeleton-avatar {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  background: linear-gradient(90deg, #f0f0f0 25%, #e8e8e8 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s ease-in-out infinite;
  flex-shrink: 0;
}

.skeleton-line {
  height: 22rpx;
  background: linear-gradient(90deg, #f0f0f0 25%, #e8e8e8 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s ease-in-out infinite;
  border-radius: 8rpx;
  margin-bottom: 16rpx;
}

.skeleton-label { width: 160rpx; }
.skeleton-style { width: 220rpx; height: 36rpx; }

@keyframes shimmer {
  0% { background-position: -200% 0; }
  100% { background-position: 200% 0; }
}

// ── 风格画像卡片 ──
.profile-card {
  border-radius: 24rpx;
  padding: 40rpx;
  margin-bottom: 24rpx;
  color: #fff;
  position: relative;
  overflow: hidden;
}

// 四种风格的渐变背景
.profile-card.style-authoritative {
  background: linear-gradient(135deg, #4A6CF7, #6B8AFF);
}
.profile-card.style-authoritarian {
  background: linear-gradient(135deg, #3B5998, #5B7EC7);
}
.profile-card.style-permissive {
  background: linear-gradient(135deg, #FF9A56, #FFB88C);
}
.profile-card.style-uninvolved {
  background: linear-gradient(135deg, #6B8E7B, #8BA89A);
}
.profile-card.style-mixed {
  background: linear-gradient(135deg, #7C5CBF, #A78BFA);
}

// 默认渐变（兼容未匹配到风格的情况）
.profile-card:not([class*='style-']) {
  background: linear-gradient(135deg, #4A6CF7, #6B8AFF);
}

.empty-card {
  background: #f0f3ff;
  color: $primary;
}

.profile-inner {
  display: flex;
  align-items: center;
  gap: 24rpx;
}

.profile-emoji {
  font-size: 64rpx;
  flex-shrink: 0;
}

.profile-info {
  flex: 1;
  min-width: 0;
}

.profile-label {
  font-size: 24rpx;
  opacity: 0.8;
  display: block;
  margin-bottom: 8rpx;
}

.profile-style-type {
  font-size: 40rpx;
  font-weight: 700;
  display: block;
  margin-bottom: 8rpx;
}

.profile-tagline {
  font-size: 24rpx;
  opacity: 0.85;
  display: block;
  line-height: 1.4;
}

.profile-arrow {
  font-size: 40rpx;
  opacity: 0.6;
  flex-shrink: 0;
}

.profile-action-row {
  margin-top: 24rpx;
  padding-top: 20rpx;
  border-top: 1rpx solid rgba(255, 255, 255, 0.25);
  text-align: right;
}

.profile-action-row text {
  font-size: 24rpx;
  opacity: 0.9;
}

.empty-card .profile-action-row {
  border-top-color: rgba($primary, 0.15);
}

.empty-card .profile-action-row text {
  color: $primary;
  opacity: 1;
}

// ── 通用 Section Card ──
.section-card {
  background: #fff;
  border-radius: 16rpx;
  padding: 28rpx;
  margin-bottom: 16rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.04);
}

.section-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #1a1a1a;
  display: block;
  margin-bottom: 20rpx;
}

// ── 伴侣匹配 ──
.partner-matched {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.partner-row {
  display: flex;
  align-items: center;
  gap: 24rpx;
  margin-bottom: 24rpx;
}

.partner-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8rpx;
}

.partner-role {
  font-size: 24rpx;
  color: #999;
}

.partner-style-tag {
  font-size: 28rpx;
  font-weight: 600;
  color: $primary;
  background: $primary-light;
  padding: 6rpx 20rpx;
  border-radius: 8rpx;
}

.partner-tag {
  color: #F59E0B;
  background: #FFF7ED;
}

.vs-icon {
  font-size: 40rpx;
  color: #ddd;
  font-weight: 300;
}

.partner-report-btn {
  padding: 16rpx 48rpx;
  background: $primary;
  border-radius: 32rpx;
}

.partner-report-btn text {
  color: #fff;
  font-size: 28rpx;
  font-weight: 600;
}

// 等待中
.partner-waiting {
  text-align: center;
  padding: 16rpx 0;
}

.waiting-icon {
  font-size: 48rpx;
  display: block;
  margin-bottom: 12rpx;
}

.waiting-text {
  font-size: 26rpx;
  color: #999;
  display: block;
  margin-bottom: 16rpx;
}

.invite-again-btn {
  display: inline-block;
  padding: 12rpx 32rpx;
  border: 1rpx solid $primary;
  border-radius: 24rpx;
}

.invite-again-btn text {
  font-size: 24rpx;
  color: $primary;
}

// 邀请
.partner-invite {
  text-align: center;
  padding: 12rpx 0;
}

.invite-desc {
  font-size: 26rpx;
  color: #999;
  display: block;
  margin-bottom: 20rpx;
}

.invite-btn {
  display: inline-block;
  padding: 18rpx 40rpx;
  background: $primary;
  border-radius: 32rpx;
}

.invite-btn text {
  color: #fff;
  font-size: 28rpx;
  font-weight: 600;
}

// ── 趋势 ──
.trend-placeholder {
  text-align: center;
  padding: 32rpx 0;
}

.trend-icon {
  font-size: 48rpx;
  display: block;
  margin-bottom: 12rpx;
}

.trend-text {
  font-size: 24rpx;
  color: #bbb;
}

// ── 重新评估 ──
.retest-btn {
  text-align: center;
  padding: 28rpx;
  background: #fff;
  border-radius: 16rpx;
  margin-top: 32rpx;
  font-size: 28rpx;
  color: #666;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.04);
}

// ── 分享码弹窗 ──
.share-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 999;
}

.share-modal {
  background: #fff;
  border-radius: 24rpx;
  padding: 48rpx 40rpx;
  width: 580rpx;
  text-align: center;
}

.share-modal-title {
  font-size: 34rpx;
  font-weight: 700;
  color: #1a1a1a;
  display: block;
  margin-bottom: 8rpx;
}

.share-modal-desc {
  font-size: 26rpx;
  color: #999;
  display: block;
  margin-bottom: 32rpx;
}

.share-code-box {
  background: $primary-light;
  border-radius: 16rpx;
  padding: 28rpx;
  margin-bottom: 20rpx;
  border: 2rpx dashed $primary;
}

.share-code {
  font-size: 44rpx;
  font-weight: 700;
  color: $primary;
  letter-spacing: 6rpx;
}

.share-modal-hint {
  margin-bottom: 32rpx;
}

.share-modal-hint text {
  font-size: 24rpx;
  color: #bbb;
  line-height: 1.5;
}

.share-modal-btn {
  padding: 22rpx;
  background: $primary;
  border-radius: 16rpx;
  margin-bottom: 16rpx;
}

.share-modal-btn text {
  color: #fff;
  font-size: 30rpx;
  font-weight: 600;
}

.share-modal-close {
  padding: 16rpx;
}

.share-modal-close text {
  font-size: 26rpx;
  color: #999;
}
</style>
