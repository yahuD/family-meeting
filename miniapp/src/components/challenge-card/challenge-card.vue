<template>
  <view class="week-card" @click="$emit('click')">
    <!-- Week info -->
    <view class="wc-header">
      <text class="wc-week">{{ weekLabel }}</text>
      <view class="wc-title-row">
        <text class="wc-title">{{ challenge.title }}</text>
      </view>
      <text class="wc-template">{{ challenge.category }} · {{ challenge.desc || '' }}</text>
      <streak-badge v-if="challenge.streak" :weeks="challenge.streak" />
    </view>

    <!-- Progress section -->
    <view class="progress-row">
      <view class="progress-ring">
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
        <text class="pr-text">{{ progress.completed }}/{{ progress.total }}</text>
      </view>
      <view class="progress-info">
        <text class="pr-label">本周已完成 {{ progress.completed }} 天</text>
        <text class="pr-sub">共 7 天 · {{ progress.percentage }}%</text>
      </view>
    </view>

    <!-- Week dots -->
    <view class="week-dots">
      <view
        v-for="(label, idx) in dayLabels"
        :key="idx"
        class="week-dot"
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

<style scoped>
.week-card {
  background: var(--gradient-sunset);
  border-radius: var(--radius-lg);
  padding: 36rpx;
  color: #FFFFFF;
  margin-bottom: 32rpx;
  position: relative;
  overflow: hidden;
  box-shadow: var(--shadow-glow);
}

.week-card::before {
  content: '';
  position: absolute;
  top: -50%;
  right: -30%;
  width: 360rpx;
  height: 360rpx;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.15) 0%, transparent 70%);
}

.week-card::after {
  content: '';
  position: absolute;
  bottom: -30%;
  left: -10%;
  width: 200rpx;
  height: 200rpx;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.06) 0%, transparent 70%);
}

.wc-header {
  position: relative;
  z-index: 1;
}

.wc-week {
  font-size: 24rpx;
  opacity: 0.85;
  display: block;
  margin-bottom: 10rpx;
  letter-spacing: 1rpx;
}

.wc-title-row {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 6rpx;
}

.wc-title {
  font-size: var(--font-2xl);
  font-weight: 700;
  position: relative;
  z-index: 1;
}

.wc-template {
  font-size: var(--font-sm);
  opacity: 0.75;
  display: block;
  margin-bottom: 20rpx;
  position: relative;
  z-index: 1;
}

.progress-row {
  display: flex;
  align-items: center;
  gap: 24rpx;
  position: relative;
  z-index: 1;
  margin-top: 24rpx;
}

.progress-ring {
  width: 120rpx;
  height: 120rpx;
  position: relative;
  flex-shrink: 0;
  filter: drop-shadow(0 0 8px rgba(255, 255, 255, 0.3));
}

.pr-text {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  font-size: var(--font-xl);
  font-weight: 700;
}

.progress-info {
  position: relative;
  z-index: 1;
}

.pr-label {
  font-size: var(--font-base);
  font-weight: 600;
  display: block;
}

.pr-sub {
  font-size: var(--font-sm);
  opacity: 0.8;
}

.week-dots {
  display: flex;
  gap: 14rpx;
  margin-top: 28rpx;
  position: relative;
  z-index: 1;
}

.week-dot {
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
}

.week-dot.checked {
  background: rgba(255, 255, 255, 0.95);
  color: var(--color-primary);
  font-weight: 700;
  box-shadow: 0 2px 8px rgba(255, 255, 255, 0.3);
  transform: scale(1.05);
}

.week-dot.today {
  background: #FFFFFF;
  color: var(--color-primary);
  box-shadow: 0 0 0 6rpx rgba(255, 255, 255, 0.35);
  font-weight: 700;
}
</style>
