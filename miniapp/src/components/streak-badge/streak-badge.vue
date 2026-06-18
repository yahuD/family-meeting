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
  gap: 8rpx;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 24rpx;
  padding: 8rpx 20rpx;
  font-size: 24rpx;
  font-weight: 600;
  position: relative;
  z-index: 1;
}

.streak-icon {
  font-size: 28rpx;
}

.streak-text {
  color: #FFFFFF;
}
</style>
