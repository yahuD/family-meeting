<template>
  <view class="insight-container">
    <!-- 情绪标签 -->
    <view v-if="insights.emotions && insights.emotions.length > 0" class="insight-block">
      <view class="insight-label">情绪分析</view>
      <view class="emotion-tags">
        <view
          v-for="(em, i) in insights.emotions"
          :key="i"
          class="emotion-tag"
          :style="{ background: em.color || '#FFF0E5', color: em.textColor || '#E6732A' }"
        >
          {{ em.label }}
        </view>
      </view>
    </view>

    <!-- 沟通脚本 -->
    <view v-if="insights.scripts && insights.scripts.length > 0" class="insight-block">
      <view class="insight-label">沟通脚本</view>
      <view
        v-for="(step, i) in insights.scripts"
        :key="i"
        class="script-step"
      >
        <view class="script-num">{{ step.step }}</view>
        <view class="script-body">
          <text class="script-goal">{{ step.goal }}</text>
          <view class="script-line">{{ step.content }}</view>
          <view class="script-actions">
            <button
              class="script-btn copy"
              @click="copyScript(step.content)"
              hover-class="none"
            >
              📋 复制
            </button>
            <button
              class="script-btn"
              :class="isFavorited(step) ? 'favorited' : 'favorite'"
              @click="toggleFavorite(step)"
              hover-class="none"
            >
              {{ isFavorited(step) ? '⭐ 已收藏' : '☆ 收藏' }}
            </button>
          </view>
        </view>
      </view>
    </view>

    <!-- 常见误区 -->
    <view v-if="insights.pitfalls && insights.pitfalls.length > 0" class="insight-block">
      <view class="insight-label">常见误区</view>
      <view
        v-for="(pf, i) in insights.pitfalls"
        :key="i"
        class="pitfall-item"
      >
        {{ pf }}
      </view>
    </view>

    <!-- 方法论 -->
    <view v-if="insights.methodology" class="insight-block">
      <view class="insight-label">方法论基础</view>
      <text class="insight-text">{{ insights.methodology }}</text>
    </view>

    <!-- 原则 -->
    <view v-if="insights.principle" class="insight-block principle-block">
      <text class="insight-text principle-text">💡 {{ insights.principle }}</text>
    </view>
  </view>
</template>

<script setup>
import { defineProps, defineEmits } from 'vue'

const props = defineProps({
  insights: {
    type: Object,
    default: () => ({})
    // { emotions, scripts, pitfalls, methodology, principle }
  }
})

const emit = defineEmits(['favorite', 'copy'])

const favoritedSet = new Set()

function isFavorited(step) {
  return favoritedSet.has(step.step)
}

function toggleFavorite(step) {
  if (favoritedSet.has(step.step)) {
    favoritedSet.delete(step.step)
  } else {
    favoritedSet.add(step.step)
    uni.showToast({ title: '已添加到收藏', icon: 'success', duration: 1500 })
  }
  emit('favorite', { content: step.content, goal: step.goal, step: step.step })
}

function copyScript(text) {
  uni.setClipboardData({
    data: text,
    success: () => {
      uni.showToast({ title: '已复制到剪贴板', icon: 'success', duration: 1500 })
    }
  })
  emit('copy', text)
}
</script>

<style scoped>
.insight-container {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.insight-block {
  margin-top: 20rpx;
  background: var(--primary-light);
  border-radius: 20rpx;
  padding: 24rpx;
  border-left: 6rpx solid var(--primary);
}

.insight-label {
  font-size: 24rpx;
  font-weight: 700;
  color: var(--primary-dark);
  margin-bottom: 12rpx;
}

.insight-text {
  font-size: 26rpx;
  color: var(--text);
  line-height: 1.6;
}

/* Emotion tags */
.emotion-tags {
  display: flex;
  gap: 16rpx;
  flex-wrap: wrap;
}

.emotion-tag {
  padding: 8rpx 24rpx;
  border-radius: 40rpx;
  font-size: 24rpx;
  font-weight: 500;
}

/* Script steps */
.script-step {
  display: flex;
  gap: 16rpx;
  margin-bottom: 16rpx;
  align-items: flex-start;
}

.script-num {
  width: 44rpx;
  height: 44rpx;
  border-radius: 50%;
  background: var(--primary);
  color: #FFFFFF;
  font-size: 24rpx;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.script-body {
  flex: 1;
}

.script-goal {
  font-size: 22rpx;
  color: var(--text-muted);
  margin-bottom: 4rpx;
}

.script-line {
  font-size: 26rpx;
  color: var(--text);
  font-style: italic;
  background: rgba(255, 140, 66, 0.08);
  padding: 16rpx 20rpx;
  border-radius: 12rpx;
}

.script-actions {
  display: flex;
  gap: 12rpx;
  justify-content: flex-end;
  margin-top: 12rpx;
}

.script-btn {
  border: none;
  border-radius: 8rpx;
  padding: 8rpx 20rpx;
  font-size: 22rpx;
  display: flex;
  align-items: center;
  gap: 6rpx;
  line-height: 1;
}

.script-btn.copy {
  background: var(--primary);
  color: #FFFFFF;
}

.script-btn.favorite {
  background: #FFF7E6;
  color: #D48806;
  border: 1px solid #FFD591;
}

.script-btn.favorited {
  background: var(--warning);
  color: #FFFFFF;
}

/* Pitfalls */
.pitfall-item {
  font-size: 26rpx;
  color: var(--text);
  padding: 8rpx 0;
  display: flex;
  gap: 12rpx;
  align-items: flex-start;
  line-height: 1.5;
}

.pitfall-item::before {
  content: '\26A0\FE0F';
  font-size: 28rpx;
  flex-shrink: 0;
}

/* Principle */
.principle-block {
  background: #FFF9F0;
  border-left-color: var(--warning);
}

.principle-text {
  font-weight: 500;
}
</style>
