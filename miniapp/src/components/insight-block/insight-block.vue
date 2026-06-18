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
          :style="{ background: em.color || '#FFF5F3', color: em.textColor || '#E55A4A' }"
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
  gap: 16rpx;
}

.insight-block {
  margin-top: 16rpx;
  background: linear-gradient(135deg, #FFFBF9, var(--color-primary-50));
  border-radius: var(--radius-md);
  padding: 24rpx;
  border-left: 6rpx solid var(--color-primary);
  box-shadow: var(--shadow-xs);
}

.insight-label {
  font-size: var(--font-xs);
  font-weight: 700;
  color: var(--color-primary-dark);
  margin-bottom: 12rpx;
  text-transform: uppercase;
  letter-spacing: 1rpx;
}

.insight-text {
  font-size: var(--font-sm);
  color: var(--text-primary);
  line-height: 1.7;
}

/* Emotion tags */
.emotion-tags {
  display: flex;
  gap: 12rpx;
  flex-wrap: wrap;
}

.emotion-tag {
  padding: 8rpx 20rpx;
  border-radius: var(--radius-full);
  font-size: var(--font-xs);
  font-weight: 600;
}

/* Script steps */
.script-step {
  display: flex;
  gap: 16rpx;
  margin-bottom: 16rpx;
  align-items: flex-start;
}

.script-num {
  width: 40rpx;
  height: 40rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-dark));
  color: #FFFFFF;
  font-size: 22rpx;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  box-shadow: var(--shadow-glow);
}

.script-body { flex: 1; }

.script-goal {
  font-size: var(--font-xs);
  color: var(--text-tertiary);
  margin-bottom: 4rpx;
}

.script-line {
  font-size: var(--font-sm);
  color: var(--text-primary);
  font-style: italic;
  background: var(--color-primary-50);
  padding: 14rpx 18rpx;
  border-radius: 12rpx;
  border: 1rpx solid var(--color-primary-100);
}

.script-actions {
  display: flex;
  gap: 10rpx;
  justify-content: flex-end;
  margin-top: 12rpx;
}

.script-btn {
  border: none;
  border-radius: 20rpx;
  padding: 8rpx 18rpx;
  font-size: 20rpx;
  display: flex;
  align-items: center;
  gap: 4rpx;
  line-height: 1;
  font-weight: 600;
  transition: all 0.15s;
}

.script-btn:active {
  transform: scale(0.95);
}

.script-btn.copy {
  background: var(--color-primary);
  color: #FFFFFF;
}

.script-btn.favorite {
  background: #FFF9F0;
  color: #D48806;
  border: 1rpx solid #FFE0B0;
}

.script-btn.favorited {
  background: var(--warning);
  color: #FFFFFF;
}

/* Pitfalls */
.pitfall-item {
  font-size: var(--font-sm);
  color: var(--text-primary);
  padding: 8rpx 0;
  display: flex;
  gap: 10rpx;
  align-items: flex-start;
  line-height: 1.6;
}

.pitfall-item::before {
  content: '\26A0\FE0F';
  font-size: 26rpx;
  flex-shrink: 0;
}

/* Principle */
.principle-block {
  background: linear-gradient(135deg, #FFFBF5, #FFF9E6);
  border-left-color: var(--warning);
}

.principle-text { font-weight: 500; }
</style>
