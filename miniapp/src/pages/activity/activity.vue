<script setup lang="ts">
// 活动页 - 后续对接 API
</script>

<template>
  <view class="page-container">
    <view class="header-bar">
      <text class="header-bar-title">亲子活动</text>
    </view>

    <scroll-view class="page-body" scroll-y>
      <view class="empty-state fade-in">
        <view class="ec-icon-box">
          <text class="ec-emoji">🎯</text>
        </view>
        <text class="ec-title">活动加载中</text>
        <text class="ec-desc">丰富的亲子活动正在筹备中，敬请期待</text>
      </view>
    </scroll-view>
  </view>
</template>

<style scoped>
.page-container {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background: var(--bg);
}

.page-body {
  flex: 1;
  padding: var(--space-md);
}

.ec-icon-box {
  width: 128rpx;
  height: 128rpx;
  border-radius: 32rpx;
  background: linear-gradient(135deg, var(--color-primary-50), var(--color-primary-100));
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 24rpx;
}

.ec-emoji {
  font-size: 56rpx;
}

.ec-title {
  font-size: var(--font-md);
  font-weight: 600;
  color: var(--text-secondary);
  display: block;
  margin-bottom: 8rpx;
}

.ec-desc {
  font-size: var(--font-sm);
  color: var(--text-tertiary);
  line-height: 1.6;
}
</style>
