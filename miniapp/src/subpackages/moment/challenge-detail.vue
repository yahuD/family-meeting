<template>
  <view class="challenge-detail-page">
    <scroll-view class="detail-content" scroll-y>
      <!-- Week summary card -->
      <view class="cd-card">
        <text class="cd-week">2026年 · 第{{ week }}周</text>
        <text class="cd-title">{{ title }}</text>
        <view class="cd-rate">
          {{ completionRate * 10 }}%
          <text class="cd-rate-unit">完成率</text>
        </view>
        <text class="cd-days">{{ completionRate }}/7 天达成</text>

        <!-- Week dots -->
        <view class="week-dots-row">
          <view
            v-for="(label, idx) in dayLabels"
            :key="idx"
            class="week-dot-item"
            :class="{ checked: idx < completionRate, missed: idx >= completionRate }"
          >
            {{ label }}
          </view>
        </view>
      </view>

      <!-- AI Review Card -->
      <view class="ai-review-card">
        <text class="ar-title">📋 每周回顾</text>
        <text class="ar-text">{{ reviewText }}</text>

        <!-- Highlights -->
        <view class="ar-highlights">
          <view class="ar-highlight">
            <text class="ar-hl-label">✨ 最大亮点：</text>
            <text>{{ highlights }}</text>
          </view>
          <view class="ar-highlight">
            <text class="ar-hl-label">📈 趋势观察：</text>
            <text>{{ trend }}</text>
          </view>
        </view>

        <!-- Suggestion -->
        <view class="ar-suggestion">
          💡 <text class="ar-sg-label">下周建议：</text>继续当前挑战，同时注意记录每天的具体实践心得。微小的坚持会带来巨大的改变。
        </view>
      </view>

      <!-- Summary stats -->
      <view class="stats-card">
        <text class="stats-title">本周统计</text>
        <view class="stats-row">
          <view class="stat-item">
            <text class="stat-value">{{ completionRate }}/7</text>
            <text class="stat-label">打卡天数</text>
          </view>
          <view class="stat-item">
            <text class="stat-value">{{ completionRate * 10 }}%</text>
            <text class="stat-label">完成率</text>
          </view>
          <view class="stat-item">
            <text class="stat-value">🔥</text>
            <text class="stat-label">连续坚持</text>
          </view>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const dayLabels = ['一', '二', '三', '四', '五', '六', '日']

const week = ref(23)
const title = ref('挑战详情')
const completionRate = ref(5)
const reviewText = ref('')
const highlights = ref('')
const trend = ref('')

onMounted(() => {
  // Read params from navigation
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  const options = currentPage?.$page?.options || currentPage?.options || {}

  week.value = parseInt(options.week) || 23
  title.value = decodeURIComponent(options.title || '挑战详情')
  completionRate.value = parseInt(options.rate) || 5
  reviewText.value = decodeURIComponent(options.review || '本周挑战完成情况良好。')
  highlights.value = decodeURIComponent(options.highlights || '坚持打卡，积极实践亲子沟通技巧')
  trend.value = decodeURIComponent(options.trend || '整体表现稳定，持续向好')

  // Set navigation title
  uni.setNavigationBarTitle({ title: title.value })
})
</script>

<style lang="scss" scoped>
.challenge-detail-page {
  height: 100vh;
  background: $fm-paper;
}

.detail-content {
  height: 100%;
  padding: 32rpx;
}

/* Challenge card - Hero */
.cd-card {
  position: relative;
  background: linear-gradient(135deg, $fm-peach 0%, $fm-peach-deep 100%);
  border-radius: var(--fm-radius-hero);
  padding: 40rpx;
  color: #FFFFFF;
  margin-bottom: 32rpx;
  border: var(--fm-border);
  box-shadow: var(--fm-shadow-hero);
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    top: -50%;
    right: -20%;
    width: 340rpx;
    height: 340rpx;
    border-radius: 50%;
    background: radial-gradient(circle, rgba(255, 255, 255, 0.15) 0%, transparent 70%);
  }
}

.cd-week {
  font-size: 24rpx;
  opacity: 0.85;
  display: block;
  margin-bottom: 8rpx;
  letter-spacing: 1rpx;
  position: relative;
  z-index: 1;
}

.cd-title {
  font-size: 44rpx;
  font-weight: 700;
  display: block;
  margin-bottom: 24rpx;
  letter-spacing: var(--fm-tracking-tight);
  position: relative;
  z-index: 1;
}

.cd-rate {
  font-size: 72rpx;
  font-weight: 300;
  display: block;
  margin-bottom: 16rpx;
  position: relative;
  z-index: 1;
}

.cd-rate-unit {
  font-size: 32rpx;
  opacity: 0.7;
  margin-left: 8rpx;
}

.cd-days {
  font-size: 24rpx;
  opacity: 0.85;
  position: relative;
  z-index: 1;
}

.week-dots-row {
  display: flex;
  gap: 14rpx;
  margin-top: 28rpx;
  position: relative;
  z-index: 1;
}

.week-dot-item {
  width: 56rpx;
  height: 56rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22rpx;
  font-weight: 600;
}

.week-dot-item.checked {
  background: rgba(255, 255, 255, 0.95);
  color: $fm-peach-deep;
  box-shadow: 0 2rpx 8rpx rgba(255, 255, 255, 0.3);
  transform: scale(1.05);
}

.week-dot-item.missed {
  background: rgba(255, 255, 255, 0.2);
  color: #FFFFFF;
}

/* AI Review */
.ai-review-card {
  background: $fm-card;
  border-radius: var(--fm-radius-record);
  padding: 32rpx;
  box-shadow: var(--fm-shadow-card);
  border: var(--fm-border-light);
  margin-bottom: 32rpx;
}

.ar-title {
  font-size: 30rpx;
  font-weight: 700;
  color: $fm-ink;
  display: block;
  margin-bottom: 20rpx;
  letter-spacing: var(--fm-tracking-tight);
}

.ar-text {
  font-size: 28rpx;
  color: $fm-ink;
  line-height: 1.8;
  display: block;
}

.ar-highlights {
  margin-top: 24rpx;
}

.ar-highlight {
  padding: 16rpx 22rpx;
  background: $fm-mint-soft;
  border: 1.5rpx dashed $fm-mint;
  border-radius: var(--fm-radius-input);
  margin-bottom: 12rpx;
  font-size: 26rpx;
  color: $fm-mint-deep;
  line-height: 1.6;
}

.ar-hl-label {
  font-weight: 700;
  color: $fm-mint-deep;
}

.ar-suggestion {
  margin-top: 24rpx;
  padding: 20rpx 24rpx;
  background: $fm-butter-soft;
  border-radius: var(--fm-radius-input);
  border: 2rpx dashed $fm-butter;
  font-size: 28rpx;
  color: $fm-ink;
  line-height: 1.6;
}

.ar-sg-label {
  font-weight: 700;
  color: $fm-warning;
}

/* Stats card */
.stats-card {
  background: $fm-card;
  border-radius: var(--fm-radius-record);
  padding: 32rpx;
  box-shadow: var(--fm-shadow-card);
  border: var(--fm-border-light);
  margin-bottom: 32rpx;
}

.stats-title {
  font-size: 30rpx;
  font-weight: 700;
  color: $fm-ink;
  display: block;
  margin-bottom: 32rpx;
  letter-spacing: var(--fm-tracking-tight);
}

.stats-row {
  display: flex;
  justify-content: space-around;
}

.stat-item {
  text-align: center;
}

.stat-value {
  font-size: 48rpx;
  font-weight: 700;
  color: $fm-peach;
  display: block;
  margin-bottom: 8rpx;
  letter-spacing: var(--fm-tracking-tight);
}

.stat-label {
  font-size: 22rpx;
  color: $fm-pencil;
}
</style>
