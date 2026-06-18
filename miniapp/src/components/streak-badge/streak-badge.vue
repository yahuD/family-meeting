<template>
  <view class="streak-badge" v-if="weeks && weeks > 0">
    <text class="streak-icon">🔥</text>
    <text class="streak-text">连续 {{ weeks }} 周</text>
  </view>
</template>

<script setup>
defineProps({
  weeks: {
    type: Number,
    default: 0
  }
})
</script>

<style scoped>
.streak-badge {
  display: inline-flex;
  align-items: center;
  gap: 6rpx;
  background: rgba(255, 255, 255, 0.22);
  backdrop-filter: blur(8px);
  border-radius: var(--radius-full);
  padding: 6rpx 18rpx;
  font-size: 22rpx;
  font-weight: 600;
  position: relative;
  z-index: 1;
  border: 1rpx solid rgba(255, 255, 255, 0.25);
}

.streak-icon {
  font-size: 24rpx;
}

.streak-text {
  color: #FFFFFF;
  letter-spacing: 0.5rpx;
}
</style>
