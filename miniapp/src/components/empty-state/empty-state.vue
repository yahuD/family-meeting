<template>
  <view class="empty-state">
    <text class="es-icon">{{ icon }}</text>
    <text class="es-title">{{ title }}</text>
    <text class="es-desc">{{ description }}</text>
  </view>
</template>

<script setup>
defineProps({
  icon: {
    type: String,
    default: '📭'
  },
  title: {
    type: String,
    default: '暂无内容'
  },
  description: {
    type: String,
    default: ''
  }
})
</script>

<style scoped>
.empty-state {
  text-align: center;
  padding: 96rpx 64rpx;
}

.es-icon {
  font-size: 112rpx;
  display: block;
  margin-bottom: 24rpx;
}

.es-title {
  font-size: 32rpx;
  font-weight: 600;
  color: var(--text);
  display: block;
  margin-bottom: 12rpx;
}

.es-desc {
  font-size: 26rpx;
  color: var(--text-muted);
  line-height: 1.6;
}
</style>
