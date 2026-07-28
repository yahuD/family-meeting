<template>
  <view class="fm-week-card" @click="$emit('click')">
    <!-- 顶部装饰：手绘分隔线 -->
    <view class="fm-wc-top-deco">
      <app-icon name="squiggle-divider" :size="80" color="rgba(255,255,255,0.35)" />
    </view>

    <!-- Week info -->
    <view class="fm-wc-header">
      <view class="fm-wc-week-row">
        <app-icon name="challenge-flag" :size="32" color="#FFFFFF" />
        <text class="fm-wc-week">{{ weekLabel }}</text>
      </view>
      <view class="fm-wc-title-row">
        <text class="fm-wc-title">{{ challenge.title }}</text>
        <streak-badge v-if="challenge.streak" :weeks="challenge.streak" />
      </view>
      <text class="fm-wc-template">{{ challenge.category }} · {{ challenge.desc || '' }}</text>
    </view>

    <!-- Progress section -->
    <view class="fm-wc-progress">
      <view class="fm-wc-ring-wrap">
        <svg viewBox="0 0 64 64" style="width: 128rpx; height: 128rpx; transform: rotate(-90deg);">
          <circle
            cx="32" cy="32" r="28"
            fill="none"
            stroke="rgba(255,255,255,0.25)"
            stroke-width="6"
          />
          <circle
            cx="32" cy="32" r="28"
            fill="none"
            stroke="#FFFFFF"
            stroke-width="6"
            stroke-linecap="round"
            :stroke-dasharray="circumference"
            :stroke-dashoffset="dashOffset"
            style="transition: stroke-dashoffset 0.8s;"
          />
        </svg>
        <text class="fm-wc-ring-text">{{ progress.completed }}/{{ progress.total }}</text>
      </view>
      <view class="fm-wc-progress-info">
        <text class="fm-wc-pr-label">本周已完成 {{ progress.completed }} 天</text>
        <text class="fm-wc-pr-sub">共 7 天 · {{ progress.percentage }}%</text>
      </view>
    </view>

    <!-- Week dots -->
    <view class="fm-wc-dots">
      <view
        v-for="(label, idx) in dayLabels"
        :key="idx"
        class="fm-wc-dot"
        :class="{
          checked: getDayStatus(idx).checked,
          today: getDayStatus(idx).isToday
        }"
      >
        {{ label }}
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed } from 'vue'
import AppIcon from '@/components/app-icon/app-icon.vue'
import StreakBadge from '@/components/streak-badge/streak-badge.vue'

const props = defineProps({
  challenge: {
    type: Object,
    default: () => ({})
  },
  progress: {
    type: Object,
    default: () => ({ completed: 0, total: 7, percentage: 0 })
  },
  dayLabels: {
    type: Array,
    default: () => ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
  },
  getDayStatus: {
    type: Function,
    default: () => ({ checked: false, isToday: false })
  },
  weekLabel: {
    type: String,
    default: ''
  }
})

defineEmits(['click'])

const circumference = computed(() => 2 * Math.PI * 28)
const dashOffset = computed(() => {
  const ratio = (props.progress.completed || 0) / (props.progress.total || 7)
  return circumference.value * (1 - ratio)
})
</script>

<style lang="scss" scoped>
.fm-week-card {
  background: linear-gradient(135deg, $fm-peach 0%, $fm-peach-deep 100%);
  border-radius: var(--fm-radius-hero);
  padding: 36rpx;
  color: #FFFFFF;
  margin-bottom: 32rpx;
  position: relative;
  overflow: hidden;
  box-shadow: var(--fm-shadow-hero);
  border: var(--fm-border);
}

/* 装饰圆点背景 */
.fm-week-card::before {
  content: '';
  position: absolute;
  top: -50%;
  right: -20%;
  width: 360rpx;
  height: 360rpx;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.12) 0%, transparent 70%);
}

.fm-week-card::after {
  content: '';
  position: absolute;
  bottom: -20%;
  left: -10%;
  width: 200rpx;
  height: 200rpx;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.06) 0%, transparent 70%);
}

.fm-wc-top-deco {
  margin-bottom: 16rpx;
  opacity: 0.6;
  position: relative;
  z-index: 1;
}

.fm-wc-header {
  position: relative;
  z-index: 1;
}

.fm-wc-week-row {
  display: flex;
  align-items: center;
  gap: 8rpx;
  margin-bottom: 8rpx;
}

.fm-wc-week {
  font-size: 24rpx;
  opacity: 0.85;
  letter-spacing: 1rpx;
}

.fm-wc-title-row {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 6rpx;
}

.fm-wc-title {
  font-size: var(--fm-font-2xl);
  font-weight: 700;
  position: relative;
  z-index: 1;
}

.fm-wc-template {
  font-size: var(--fm-font-sm);
  opacity: 0.75;
  display: block;
  margin-bottom: 20rpx;
  position: relative;
  z-index: 1;
}

.fm-wc-progress {
  display: flex;
  align-items: center;
  gap: 24rpx;
  position: relative;
  z-index: 1;
  margin-top: 24rpx;
}

.fm-wc-ring-wrap {
  width: 120rpx;
  height: 120rpx;
  position: relative;
  flex-shrink: 0;
  filter: drop-shadow(0 0 8px rgba(255, 255, 255, 0.3));
}

.fm-wc-ring-text {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  font-size: var(--fm-font-xl);
  font-weight: 700;
}

.fm-wc-progress-info {
  position: relative;
  z-index: 1;
}

.fm-wc-pr-label {
  font-size: var(--fm-font-base);
  font-weight: 600;
  display: block;
}

.fm-wc-pr-sub {
  font-size: var(--fm-font-sm);
  opacity: 0.8;
}

.fm-wc-dots {
  display: flex;
  gap: 14rpx;
  margin-top: 28rpx;
  position: relative;
  z-index: 1;
}

.fm-wc-dot {
  width: 60rpx;
  height: 60rpx;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
  color: #FFFFFF;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22rpx;
  font-weight: 600;
  transition: all 0.3s ease;

  &.checked {
    background: rgba(255, 255, 255, 0.95);
    color: $fm-peach-deep;
    font-weight: 700;
    box-shadow: 0 2px 8px rgba(255, 255, 255, 0.3);
    transform: scale(1.05);
  }

  &.today {
    background: #FFFFFF;
    color: $fm-peach-deep;
    box-shadow: 0 0 0 6rpx rgba(255, 255, 255, 0.35);
    font-weight: 700;
  }
}
</style>