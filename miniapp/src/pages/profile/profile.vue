<script setup lang="ts">
import { ref } from 'vue'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const userInfo = ref<any>(null)

uni.onShow(() => {
  userStore.restore()
  userInfo.value = userStore.userInfo
})

function goToFamily() {
  uni.navigateTo({ url: '/src/subpackages/family/pages/member-manage' })
}

function goToSettings() {
  uni.navigateTo({ url: '/src/subpackages/profile/pages/settings' })
}

function goToFavorites() {
  uni.navigateTo({ url: '/src/subpackages/profile/pages/my-favorites' })
}
</script>

<template>
  <view class="container">
    <!-- 用户信息 -->
    <view class="card profile-card">
      <view class="avatar">
        <text style="font-size: 48rpx">{{ userInfo?.nickname?.[0] || '👤' }}</text>
      </view>
      <text class="text-lg text-bold">{{ userInfo?.nickname || '未登录' }}</text>
      <text class="text-sm text-light" style="margin-top: 4rpx">点击头像登录</text>
    </view>

    <!-- 菜单 -->
    <view class="card menu-list">
      <view class="menu-item" @tap="goToFamily">
        <text>👨‍👩‍👧 我的家庭</text>
        <text class="text-light">›</text>
      </view>
      <view class="menu-item" @tap="goToFavorites">
        <text>❤️ 我的收藏</text>
        <text class="text-light">›</text>
      </view>
      <view class="menu-item" @tap="goToSettings">
        <text>⚙️ 设置</text>
        <text class="text-light">›</text>
      </view>
    </view>
  </view>
</template>

<style scoped>
.profile-card {
  text-align: center;
  padding: 48rpx 24rpx;
}
.avatar {
  width: 120rpx;
  height: 120rpx;
  border-radius: 60rpx;
  background: #FFF0E5;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 16rpx;
}
.menu-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24rpx 0;
  border-bottom: 1rpx solid #F3F4F6;
}
.menu-item:last-child { border-bottom: none; }
</style>
