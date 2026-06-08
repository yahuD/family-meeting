<script setup lang="ts">
// 记录页 - 后续对接 API 实现会议记录、待办、活动记录
const tabs = ['计划记录', '我的待办', '活动记录']
</script>

<template>
  <view class="container">
    <view class="section-label">
      <view class="section-label-dot" />
      <text>记录</text>
    </view>
    <view class="empty-state">
      <text style="font-size: 64rpx">📝</text>
      <text style="margin-top: 16rpx">暂无记录</text>
      <text class="text-sm text-light" style="margin-top: 8rpx">功能迁移中，敬请期待</text>
    </view>
  </view>
</template>
