<script setup lang="ts">
import { ref } from 'vue'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const loading = ref(false)
const hasFamily = ref(false)

// 页面显示时检查登录状态
uni.onShow(() => {
  userStore.restore()
  hasFamily.value = userStore.hasFamily
})

function goToFamily() {
  if (hasFamily.value) {
    uni.navigateTo({ url: '/src/subpackages/family/pages/member-manage' })
  } else {
    uni.navigateTo({ url: '/src/subpackages/family/pages/create-family' })
  }
}

function goToCreateMeeting() {
  uni.navigateTo({ url: '/src/subpackages/meeting/pages/create-meeting' })
}

function goToAi() {
  uni.navigateTo({ url: '/src/subpackages/ai/pages/ai-home' })
}
</script>

<template>
  <view class="home-page">
    <scroll-view class="home-body" scroll-y>
      <!-- 欢迎区 -->
      <view class="welcome-card fade-in">
        <view class="welcome-bg-decor" />
        <view class="welcome-content">
          <view class="welcome-avatar">
            <text class="welcome-emoji">🧸</text>
          </view>
          <text class="welcome-title">欢迎来到家晤</text>
          <text class="welcome-subtitle">时常家晤，让爱清晰</text>
        </view>
        <view class="welcome-wave">
          <view class="wave-bar" v-for="i in 5" :key="i" :style="{ animationDelay: (i * 0.12) + 's' }" />
        </view>
      </view>

      <!-- 快捷功能 -->
      <view class="section-label">
        <view class="section-label-dot" />
        <text>快捷功能</text>
      </view>

      <view class="quick-grid">
        <view class="quick-card" @tap="goToCreateMeeting">
          <view class="qc-icon-box qc-orange">
            <text class="qc-emoji">📋</text>
          </view>
          <text class="qc-title">创建计划</text>
          <text class="qc-desc">制定家庭会议</text>
        </view>

        <view class="quick-card" @tap="goToFamily">
          <view class="qc-icon-box qc-blue">
            <text class="qc-emoji">👨‍👩‍👧</text>
          </view>
          <text class="qc-title">{{ hasFamily ? '我的家庭' : '创建家庭' }}</text>
          <text class="qc-desc">{{ hasFamily ? '管理家庭成员' : '开启成长之旅' }}</text>
        </view>

        <view class="quick-card" @tap="goToAi">
          <view class="qc-icon-box qc-purple">
            <text class="qc-emoji">🤖</text>
          </view>
          <text class="qc-title">AI 助手</text>
          <text class="qc-desc">智能育儿教练</text>
        </view>
      </view>

      <!-- 灵感提示 -->
      <view class="tips-card fade-in">
        <view class="tips-icon">💡</view>
        <view class="tips-content">
          <text class="tips-title">每日育儿灵感</text>
          <text class="tips-text">孩子的每个行为背后，都有一个未被看见的需求。</text>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<style scoped>
.home-page {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background: var(--bg);
}

.home-body {
  flex: 1;
  padding: var(--space-md);
}

/* ── Welcome Card ── */
.welcome-card {
  background: var(--gradient-sunset);
  border-radius: var(--radius-lg);
  padding: 48rpx 32rpx 32rpx;
  margin-bottom: var(--space-xl);
  position: relative;
  overflow: hidden;
  box-shadow: 0 8px 32px rgba(255, 107, 91, 0.22);
}

.welcome-bg-decor {
  position: absolute;
  top: -60rpx;
  right: -40rpx;
  width: 200rpx;
  height: 200rpx;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.12);
}

.welcome-content {
  position: relative;
  z-index: 1;
  text-align: center;
}

.welcome-avatar {
  width: 120rpx;
  height: 120rpx;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.25);
  border: 4rpx solid rgba(255, 255, 255, 0.35);
  margin: 0 auto 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  backdrop-filter: blur(4px);
}

.welcome-emoji {
  font-size: 60rpx;
}

.welcome-title {
  font-size: var(--font-2xl);
  font-weight: 700;
  color: #FFFFFF;
  display: block;
  margin-bottom: 8rpx;
  letter-spacing: 1rpx;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.welcome-subtitle {
  font-size: var(--font-base);
  color: rgba(255, 255, 255, 0.85);
  display: block;
}

.welcome-wave {
  display: flex;
  align-items: flex-end;
  justify-content: center;
  gap: 6rpx;
  margin-top: 28rpx;
  height: 32rpx;
  position: relative;
  z-index: 1;
}

.wave-bar {
  width: 6rpx;
  border-radius: 3rpx;
  background: rgba(255, 255, 255, 0.6);
  animation: waveBar 1.2s ease-in-out infinite;
}

.wave-bar:nth-child(1) { height: 20rpx; }
.wave-bar:nth-child(2) { height: 32rpx; animation-delay: 0.12s; }
.wave-bar:nth-child(3) { height: 24rpx; animation-delay: 0.24s; }
.wave-bar:nth-child(4) { height: 32rpx; animation-delay: 0.36s; }
.wave-bar:nth-child(5) { height: 20rpx; animation-delay: 0.48s; }

@keyframes waveBar {
  0%, 100% { transform: scaleY(1); }
  50% { transform: scaleY(0.3); }
}

/* ── Section Label ── */
.section-label {
  display: flex;
  align-items: center;
  gap: 14rpx;
  margin-bottom: 24rpx;
  padding: 0 4rpx;
}

.section-label-dot {
  width: 6rpx;
  height: 26rpx;
  border-radius: 3rpx;
  background: var(--gradient-warm);
}

.section-label text {
  font-size: var(--font-lg);
  font-weight: 700;
  color: var(--text-primary);
  letter-spacing: 0.5rpx;
}

/* ── Quick Actions ── */
.quick-grid {
  display: flex;
  gap: 20rpx;
  margin-bottom: var(--space-xl);
}

.quick-card {
  flex: 1;
  background: var(--bg-card);
  border-radius: var(--radius-md);
  padding: 36rpx 20rpx 28rpx;
  text-align: center;
  box-shadow: var(--shadow-md);
  border: 2rpx solid var(--border-card);
  transition: all 0.2s ease;
  position: relative;
  overflow: hidden;
}

.quick-card::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4rpx;
  background: var(--gradient-warm);
  opacity: 0.5;
}

.quick-card:active {
  transform: scale(0.96);
  box-shadow: var(--shadow-sm);
}

.qc-icon-box {
  width: 88rpx;
  height: 88rpx;
  border-radius: 22rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 16rpx;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.qc-orange {
  background: linear-gradient(135deg, #FFF5F3 0%, #FFE8E4 100%);
}

.qc-blue {
  background: linear-gradient(135deg, #EDF6F3 0%, #D6EBFF 100%);
}

.qc-purple {
  background: linear-gradient(135deg, #F5F3FF 0%, #E8E0FF 100%);
}

.qc-emoji {
  font-size: 40rpx;
}

.qc-title {
  font-size: var(--font-base);
  font-weight: 700;
  color: var(--text-primary);
  display: block;
  margin-bottom: 6rpx;
}

.qc-desc {
  font-size: var(--font-xs);
  color: var(--text-tertiary);
  line-height: 1.3;
}

/* ── Tips Card ── */
.tips-card {
  background: linear-gradient(135deg, #FFFBF7 0%, #FFF7ED 100%);
  border-radius: var(--radius-md);
  padding: 28rpx 32rpx;
  display: flex;
  align-items: center;
  gap: 20rpx;
  border: 2rpx solid var(--color-primary-100);
  box-shadow: var(--shadow-sm);
}

.tips-icon {
  font-size: 48rpx;
  flex-shrink: 0;
}

.tips-content {
  flex: 1;
}

.tips-title {
  font-size: var(--font-sm);
  font-weight: 700;
  color: var(--color-primary-dark);
  display: block;
  margin-bottom: 4rpx;
}

.tips-text {
  font-size: var(--font-xs);
  color: var(--text-secondary);
  line-height: 1.5;
}
</style>
