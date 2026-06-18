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
  background: linear-gradient(135deg, var(--primary), var(--primary-dark));
  border-radius: 32rpx;
  padding: 40rpx;
  color: #FFFFFF;
  margin-bottom: 32rpx;
  position: relative;
  overflow: hidden;
}

.week-card::after {
  content: '';
  position: absolute;
  top: -60rpx;
  right: -60rpx;
  width: 240rpx;
  height: 240rpx;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 50%;
}

.wc-header {
  position: relative;
  z-index: 1;
}

.wc-week {
  font-size: 26rpx;
  opacity: 0.85;
  display: block;
  margin-bottom: 12rpx;
}

.wc-title-row {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 8rpx;
}

.wc-title {
  font-size: 40rpx;
  font-weight: 700;
  position: relative;
  z-index: 1;
}

.wc-template {
  font-size: 24rpx;
  opacity: 0.75;
  display: block;
  margin-bottom: 24rpx;
  position: relative;
  z-index: 1;
}

.progress-row {
  display: flex;
  align-items: center;
  gap: 28rpx;
  position: relative;
  z-index: 1;
  margin-top: 28rpx;
}

.progress-ring {
  width: 128rpx;
  height: 128rpx;
  position: relative;
  flex-shrink: 0;
}

.pr-text {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  font-size: 36rpx;
  font-weight: 700;
}

.progress-info {
  position: relative;
  z-index: 1;
}

.pr-label {
  font-size: 28rpx;
  font-weight: 600;
  display: block;
}

.pr-sub {
  font-size: 24rpx;
  opacity: 0.8;
}

.week-dots {
  display: flex;
  gap: 16rpx;
  margin-top: 32rpx;
  position: relative;
  z-index: 1;
}

.week-dot {
  width: 64rpx;
  height: 64rpx;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
  color: #FFFFFF;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24rpx;
  font-weight: 600;
}

.week-dot.checked {
  background: rgba(255, 255, 255, 0.9);
  color: var(--primary);
}

.week-dot.today {
  background: #FFFFFF;
  color: var(--primary);
  box-shadow: 0 0 0 6rpx rgba(255, 255, 255, 0.3);
}
</style>
