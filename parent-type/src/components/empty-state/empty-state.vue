<template>
  <view class="empty-state">
    <view class="es-icon-box">
      <AppIcon :name="icon" :size="36" color="#8b7d72" />
    </view>
    <text class="es-title">{{ title }}</text>
    <text class="es-desc" v-if="description">{{ description }}</text>
  </view>
</template>

<script setup>
import AppIcon from '@/components/app-icon/app-icon.vue'

defineProps({
  icon: { type: String, default: 'empty' },
  title: { type: String, default: '暂无内容' },
  description: { type: String, default: '' }
})
</script>

<style lang="scss" scoped>
.empty-state {
  text-align: center;
  padding: 96rpx 64rpx;
}

.es-icon-box {
  width: 104rpx;
  height: 104rpx;
  border-radius: var(--radius-sketchy-lg);
  background: $bg;
  border: var(--border-doodle-dashed);
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 28rpx;
  box-shadow: var(--shadow-doodle-xs);
  transform: rotate(-0.8deg);
}

.es-title {
  font-size: 30rpx;
  font-weight: 700;
  color: $fg;
  letter-spacing: var(--tracking-normal);
  display: block;
  margin-bottom: 12rpx;
}

.es-desc {
  font-size: 24rpx;
  color: $muted;
  letter-spacing: 0.01em;
  line-height: 1.6;
  max-width: 400rpx;
  margin: 0 auto;
}
</style>
