<script setup lang="ts">
// 记录页 - 后续对接 API 实现会议记录、待办、活动记录
</script>

<template>
  <view class="fm-page">
    <view class="fm-header-bar">
      <text class="fm-header-title">记录</text>
    </view>

    <scroll-view class="fm-page-body" scroll-y>
      <empty-state
        icon-name="report-book"
        icon-color="#B89A6E"
        title="暂无记录"
        description="会议记录、待办事项和活动记录即将上线"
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
