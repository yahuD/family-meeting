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

<style scoped>
.challenge-detail-page {
  height: 100vh;
  background: var(--bg);
}

.detail-content {
  height: 100%;
  padding: 32rpx;
}

/* Challenge card */
.cd-card {
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-dark));
  border-radius: 32rpx;
  padding: 48rpx;
  color: #FFFFFF;
  margin-bottom: 32rpx;
}

.cd-week {
  font-size: 26rpx;
  opacity: 0.8;
  display: block;
  margin-bottom: 8rpx;
}

.cd-title {
  font-size: 44rpx;
  font-weight: 700;
  display: block;
  margin-bottom: 24rpx;
}

.cd-rate {
  font-size: 72rpx;
  font-weight: 300;
  display: block;
  margin-bottom: 16rpx;
}

.cd-rate-unit {
  font-size: 32rpx;
  opacity: 0.7;
  margin-left: 8rpx;
}

.cd-days {
  font-size: 26rpx;
  opacity: 0.8;
}

.week-dots-row {
  display: flex;
  gap: 16rpx;
  margin-top: 24rpx;
}

.week-dot-item {
  width: 56rpx;
  height: 56rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24rpx;
  font-weight: 600;
}

.week-dot-item.checked {
  background: rgba(255, 255, 255, 0.9);
  color: var(--color-primary);
}

.week-dot-item.missed {
  background: rgba(255, 255, 255, 0.2);
  color: #FFFFFF;
}

/* AI Review */
.ai-review-card {
  background: #FFFFFF;
  border-radius: 32rpx;
  padding: 40rpx;
  box-shadow: var(--shadow-card);
  margin-bottom: 32rpx;
}

.ar-title {
  font-size: 32rpx;
  font-weight: 700;
  color: var(--text-primary);
  display: block;
  margin-bottom: 24rpx;
}

.ar-text {
  font-size: 28rpx;
  color: var(--text-secondary);
  line-height: 1.8;
  display: block;
}

.ar-highlights {
  margin-top: 24rpx;
}

.ar-highlight {
  padding: 16rpx 24rpx;
  background: var(--color-primary-light);
  border-radius: 16rpx;
  margin-bottom: 16rpx;
  font-size: 26rpx;
  color: var(--color-primary-dark);
  line-height: 1.6;
}

.ar-hl-label {
  font-weight: 700;
}

.ar-suggestion {
  margin-top: 24rpx;
  padding: 24rpx;
  background: var(--color-primary-50);
  border-radius: 16rpx;
  border: 1rpx solid var(--color-primary-100);
  font-size: 28rpx;
  color: var(--text-primary);
  line-height: 1.6;
}

.ar-sg-label {
  font-weight: 700;
}

/* Stats card */
.stats-card {
  background: #FFFFFF;
  border-radius: 32rpx;
  padding: 40rpx;
  box-shadow: var(--shadow-card);
  margin-bottom: 32rpx;
}

.stats-title {
  font-size: 30rpx;
  font-weight: 700;
  color: var(--text-primary);
  display: block;
  margin-bottom: 32rpx;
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
  color: var(--color-primary);
  display: block;
  margin-bottom: 8rpx;
}

.stat-label {
  font-size: 24rpx;
  color: var(--text-tertiary);
}
</style>
