<script setup lang="ts">
// 活动页 - 后续对接 API
</script>

<template>
  <view class="fm-page">
    <view class="fm-header-bar">
      <text class="fm-header-title">亲子活动</text>
    </view>

    <scroll-view class="fm-page-body" scroll-y>
      <empty-state
        icon-name="challenge-flag"
        icon-color="#7EB8A0"
        title="活动加载中"
        description="丰富的亲子活动正在筹备中，敬请期待"
        class="fm-fade-in"
      />
    </scroll-view>
  </view>
</template>

<style lang="scss" scoped>
.fm-page {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background: $fm-paper;
}

.fm-header-bar {
  padding: 32rpx 32rpx 20rpx;
}

.fm-header-title {
  font-size: var(--fm-font-2xl);
  font-weight: 700;
  color: $fm-ink;
  letter-spacing: var(--fm-tracking-tight);
}

.fm-page-body {
  flex: 1;
  padding: var(--fm-space-md);
}
</style>
