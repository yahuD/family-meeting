<template>
  <view class="settings-page">
    <scroll-view class="settings-content" scroll-y>
      <!-- Cache section -->
      <view class="settings-section">
        <view class="section-title">存储</view>
        <view class="setting-item" @click="clearCache">
          <view class="si-left">
            <text class="si-label">清理缓存</text>
            <text class="si-desc">清除临时文件和图片缓存</text>
          </view>
          <view class="si-right">
            <text class="si-value">{{ cacheSize }}</text>
            <text class="si-arrow">›</text>
          </view>
        </view>
        <view class="setting-item" @click="clearAllData">
          <view class="si-left">
            <text class="si-label danger">清除所有数据</text>
            <text class="si-desc">包括对话记录和本地设置</text>
          </view>
          <text class="si-arrow">›</text>
        </view>
      </view>

      <!-- Notification section -->
      <view class="settings-section">
        <view class="section-title">通知</view>
        <view class="setting-item">
          <view class="si-left">
            <text class="si-label">打卡提醒</text>
            <text class="si-desc">每天提醒完成亲子挑战</text>
          </view>
          <switch :checked="notifyCheckin" @change="notifyCheckin = $event.detail.value" color="#E8815A" />
        </view>
        <view class="setting-item">
          <view class="si-left">
            <text class="si-label">回复通知</text>
            <text class="si-desc">收到新回答时提醒</text>
          </view>
          <switch :checked="notifyAI" @change="notifyAI = $event.detail.value" color="#E8815A" />
        </view>
      </view>

      <!-- Privacy section -->
      <view class="settings-section">
        <view class="section-title">隐私</view>
        <view class="setting-item" @click="showPrivacy">
          <view class="si-left">
            <text class="si-label">隐私政策</text>
          </view>
          <text class="si-arrow">›</text>
        </view>
        <view class="setting-item" @click="showUserAgreement">
          <view class="si-left">
            <text class="si-label">用户协议</text>
          </view>
          <text class="si-arrow">›</text>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const cacheSize = ref('计算中...')
const notifyCheckin = ref(true)
const notifyAI = ref(true)

onMounted(() => {
  uni.setNavigationBarTitle({ title: '设置' })

  // Get cache size
  try {
    uni.getStorageInfo({
      success: (res) => {
        const size = res.currentSize || 0
        if (size > 1024) {
          cacheSize.value = (size / 1024).toFixed(1) + 'MB'
        } else {
          cacheSize.value = size + 'KB'
        }
      },
      fail: () => {
        cacheSize.value = '未知'
      }
    })
  } catch (e) {
    cacheSize.value = '未知'
  }
})

function clearCache() {
  uni.showModal({
    title: '清理缓存',
    content: '确认清理所有本地缓存数据吗？这不会删除你的账号数据。',
    success: (res) => {
      if (res.confirm) {
        uni.clearStorage()
        cacheSize.value = '0KB'
        uni.showToast({ title: '缓存已清理', icon: 'success' })
      }
    }
  })
}

function clearAllData() {
  uni.showModal({
    title: '清除所有数据',
    content: '这将清除所有本地存储的数据，包括对话记录和设置。此操作不可恢复。确定继续吗？',
    confirmText: '确认清除',
    confirmColor: '#FF4D4F',
    success: (res) => {
      if (res.confirm) {
        uni.clearStorage()
        cacheSize.value = '0KB'
        uni.showToast({ title: '所有数据已清除', icon: 'success' })
      }
    }
  })
}

function showPrivacy() {
  uni.navigateTo({ url: '/subpackages/profile/about?tab=privacy' })
}

function showUserAgreement() {
  uni.navigateTo({ url: '/subpackages/profile/about?tab=agreement' })
}
</script>

<style lang="scss" scoped>
.settings-page {
  height: 100vh;
  background: $fm-paper;
}

.settings-content {
  height: 100%;
  padding: 32rpx;
}

.settings-section {
  background: $fm-card;
  border-radius: var(--fm-radius-record);
  border: var(--fm-border-light);
  box-shadow: var(--fm-shadow-card);
  overflow: hidden;
  margin-bottom: 24rpx;
}

.section-title {
  font-size: 22rpx;
  font-weight: 700;
  color: $fm-peach;
  padding: 20rpx 32rpx 8rpx;
  letter-spacing: var(--fm-tracking-wide);
  border-bottom: 1.5rpx dashed rgba(196, 168, 130, 0.3);
}

.setting-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx 32rpx;
  border-bottom: 1.5rpx dashed rgba(196, 168, 130, 0.3);
  transition: background var(--fm-duration-fast) var(--fm-ease-out);

  &:last-child { border-bottom: none; }
  &:active { background: $fm-kraft-soft; }
}

.si-left {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4rpx;
}

.si-label {
  font-size: 28rpx;
  color: $fm-ink;
  font-weight: 500;
}

.si-label.danger {
  color: $fm-danger;
}

.si-desc {
  font-size: 22rpx;
  color: $fm-pencil;
}

.si-right {
  display: flex;
  align-items: center;
  gap: 8rpx;
}

.si-value {
  font-size: 22rpx;
  color: $fm-kraft-warm;
  background: $fm-kraft-soft;
  padding: 4rpx 14rpx;
  border-radius: var(--fm-radius-badge);
  border: 1.5rpx dashed $fm-kraft-border;
  font-family: var(--fm-font-mono);
}

.si-arrow {
  color: $fm-kraft-border;
  font-size: 28rpx;
}
</style>
