<script setup lang="ts">
import { ref } from 'vue'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const loading = ref(false)
const hasFamily = ref(false)

// 页面显示时检查登录状态
uni.onShow(() => {
  userStore.restore()
  hasFamily.value = userStore.hasFamily
})

function goToFamily() {
  if (hasFamily.value) {
    uni.navigateTo({ url: '/src/subpackages/family/pages/member-manage' })
  } else {
    uni.navigateTo({ url: '/src/subpackages/family/pages/create-family' })
  }
}

function goToCreateMeeting() {
  uni.navigateTo({ url: '/src/subpackages/meeting/pages/create-meeting' })
}

function goToAi() {
  uni.navigateTo({ url: '/src/subpackages/ai/pages/ai-home' })
}
</script>

<template>
  <view class="container">
    <!-- 欢迎区 -->
    <view class="card welcome-card">
      <image class="welcome-logo" src="/static/images/logo.png" mode="aspectFit" />
      <view class="text-lg text-bold text-orange">欢迎来到家晤</view>
      <view class="text-sm text-light" style="margin-top: 8rpx">时常家晤，让爱清晰</view>
    </view>

    <!-- 快捷入口 -->
    <view class="section-label">
      <view class="section-label-dot" />
      <text>快捷功能</text>
    </view>
    <view class="quick-grid">
      <view class="quick-item card" @tap="goToCreateMeeting">
        <view class="icon-box icon-box-orange">
          <text class="text-lg">📋</text>
        </view>
        <text class="quick-label">创建计划</text>
      </view>
      <view class="quick-item card" @tap="goToFamily">
        <view class="icon-box icon-box-blue">
          <text class="text-lg">👨‍👩‍👧</text>
        </view>
        <text class="quick-label">{{ hasFamily ? '我的家庭' : '创建家庭' }}</text>
      </view>
      <view class="quick-item card" @tap="goToAi">
        <view class="icon-box icon-box-purple">
          <text class="text-lg">🤖</text>
        </view>
        <text class="quick-label">AI 助手</text>
      </view>
    </view>
  </view>
</template>

<style scoped>
.welcome-card { text-align: center; padding: 48rpx 24rpx; }
.welcome-logo { width: 120rpx; height: 120rpx; border-radius: 24rpx; margin-bottom: 16rpx; }

.quick-grid {
  display: flex;
  gap: 24rpx;
}
.quick-item {
  flex: 1;
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16rpx;
}
.quick-label { font-size: 24rpx; color: #6B7280; }
</style>
