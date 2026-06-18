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
  width: 128rpx;
  height: 128rpx;
  border-radius: 32rpx;
  background: linear-gradient(135deg, var(--color-primary-50), var(--color-primary-100));
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 24rpx;
  font-size: 56rpx;
}

.es-title {
  font-size: var(--font-md);
  font-weight: 700;
  color: var(--text-primary);
  display: block;
  margin-bottom: 10rpx;
}

.es-desc {
  font-size: var(--font-sm);
  color: var(--text-tertiary);
  line-height: 1.6;
  max-width: 400rpx;
  margin: 0 auto;
}
</style>
