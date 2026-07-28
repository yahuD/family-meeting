<template>
  <view v-if="weeks && weeks > 0" class="fm-streak-badge">
    <app-icon name="star-outline" :size="24" color="#D0704A" />
    <text class="fm-streak-text">连续 {{ weeks }} 周</text>
  </view>
</template>

<script setup>
import AppIcon from '@/components/app-icon/app-icon.vue'

defineProps({
  weeks: {
    type: Number,
    default: 0
  }
})
</script>

<style lang="scss" scoped>
.fm-streak-badge {
  display: inline-flex;
  align-items: center;
  gap: 6rpx;
  background: $fm-butter-soft;
  border: 1.5rpx dashed $fm-butter;
  border-radius: var(--fm-radius-badge);
  padding: 4rpx 16rpx 4rpx 10rpx;
  transform: var(--fm-tilt-right);
  box-shadow: var(--fm-shadow-xs);
}

.fm-streak-text {
  color: $fm-peach-deep;
  font-size: 22rpx;
  font-weight: 700;
  letter-spacing: 0.5rpx;
}
</style>
