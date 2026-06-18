<template>
  <view class="profile-page">
    <!-- Header -->
    <view class="profile-header-bar">
      <text class="header-title">我的</text>
    </view>

    <scroll-view class="profile-content" scroll-y>
      <!-- User Profile Card -->
      <view class="profile-header-card">
        <view class="profile-avatar">
          <text class="avatar-text">{{ avatarEmoji }}</text>
        </view>
        <text class="profile-name">{{ userStore.userInfo.nickname || '家晤用户' }}</text>
        <text class="profile-id">家晤用户</text>
      </view>

      <!-- Menu Section -->
      <view class="menu-section">
        <!-- 对话历史 -->
        <view class="menu-item" @click="goToPage('/subpackages/profile/conversation-history')">
          <view class="mi-left">
            <text class="mi-icon">💬</text>
            <text class="mi-label">对话历史</text>
          </view>
          <text class="mi-arrow">›</text>
        </view>

        <!-- 我的收藏 -->
        <view class="menu-item menu-item-stacked" @click="goToPage('/subpackages/profile/my-favorites')">
          <view class="mi-main-row">
            <view class="mi-left">
              <text class="mi-icon">⭐</text>
              <text class="mi-label">我的收藏</text>
            </view>
            <view class="mi-right">
              <text class="mi-badge" v-if="favoriteCount > 0">{{ favoriteCount }}</text>
              <text class="mi-arrow">›</text>
            </view>
          </view>
          <text class="mi-sub">保存的沟通话术和育儿建议</text>
        </view>

        <!-- 孩子信息 -->
        <view class="menu-item menu-item-stacked" @click="goToPage('/subpackages/profile/child-profile')">
          <view class="mi-main-row">
            <view class="mi-left">
              <text class="mi-icon">👶</text>
              <text class="mi-label">孩子信息</text>
            </view>
            <view class="mi-right">
              <text class="mi-child-tag">{{ childTags }}</text>
              <text class="mi-arrow">›</text>
            </view>
          </view>
          <text class="mi-sub">设置年龄，让 AI 给你更精准的建议</text>
        </view>

        <!-- 清理缓存 -->
        <view class="menu-item" @click="clearCache">
          <view class="mi-left">
            <text class="mi-icon">🧹</text>
            <text class="mi-label">清理缓存</text>
          </view>
          <text class="mi-right-text" v-if="cacheSize">{{ cacheSize }}</text>
          <text class="mi-arrow">›</text>
        </view>

        <!-- 隐私政策 -->
        <view class="menu-item" @click="goToSettings('privacy')">
          <view class="mi-left">
            <text class="mi-icon">📋</text>
            <text class="mi-label">隐私政策</text>
          </view>
          <text class="mi-arrow">›</text>
        </view>

        <!-- 关于家晤 -->
        <view class="menu-item" @click="goToPage('/subpackages/profile/about')">
          <view class="mi-left">
            <text class="mi-icon">ℹ️</text>
            <text class="mi-label">关于家晤</text>
          </view>
          <text class="mi-arrow">›</text>
        </view>
      </view>

      <!-- Logout -->
      <view class="logout-btn" @click="handleLogout">
        退出登录
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/store/user'
import insightApi from '@/api/insight'

const userStore = useUserStore()

const favoriteCount = ref(0)
const cacheSize = ref('')

// ── Computed ──
const avatarEmoji = computed(() => {
  return userStore.userInfo.avatar || '👨‍👩‍👧'
})

const childTags = computed(() => {
  const children = userStore.children
  if (children.length === 0) return '未设置'
  return children.map(c => `${c.avatar}${c.name}`).join(' · ')
})

// ── Init ──
onMounted(async () => {
  if (!userStore.isInitialized) {
    userStore.restoreFromStorage()
  }

  // Get favorite count
  try {
    const res = await insightApi.list({ page: 1, size: 1 })
    const data = res.data || res
    if (Array.isArray(data)) {
      favoriteCount.value = data.length
    }
  } catch (e) {
    // ignore
  }

  // Get cache size
  try {
    const res = await uni.getStorageInfo()
    const size = res.currentSize || 0
    if (size > 1024) {
      cacheSize.value = (size / 1024).toFixed(1) + 'MB'
    } else {
      cacheSize.value = size + 'KB'
    }
  } catch (e) {
    // ignore
  }
})

// ── Methods ──
function goToPage(url) {
  uni.navigateTo({ url })
}

function goToSettings(type) {
  uni.navigateTo({ url: `/subpackages/profile/settings?type=${type}` })
}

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

function handleLogout() {
  uni.showModal({
    title: '退出登录',
    content: '确定要退出登录吗？',
    success: (res) => {
      if (res.confirm) {
        userStore.logout()
        uni.showToast({ title: '已退出登录', icon: 'success' })
        // 回到首页
        uni.switchTab({ url: '/pages/chat/chat' })
      }
    }
  })
}
</script>

<style scoped>
.profile-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: var(--bg);
}

/* Header */
.profile-header-bar {
  flex-shrink: 0;
  background: #FFFFFF;
  border-bottom: 1px solid var(--border);
  height: 88rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.header-title {
  font-size: 34rpx;
  font-weight: 700;
  color: var(--text);
}

/* Content */
.profile-content {
  flex: 1;
  overflow-y: auto;
  padding: 32rpx;
}

/* Profile header card */
.profile-header-card {
  background: linear-gradient(135deg, var(--primary), var(--primary-dark));
  border-radius: 32rpx;
  padding: 48rpx;
  text-align: center;
  color: #FFFFFF;
  margin-bottom: 32rpx;
}

.profile-avatar {
  width: 144rpx;
  height: 144rpx;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.3);
  margin: 0 auto 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 6rpx solid rgba(255, 255, 255, 0.5);
}

.avatar-text {
  font-size: 64rpx;
}

.profile-name {
  font-size: 36rpx;
  font-weight: 700;
  display: block;
  margin-bottom: 8rpx;
}

.profile-id {
  font-size: 24rpx;
  opacity: 0.7;
}

/* Menu section */
.menu-section {
  background: #FFFFFF;
  border-radius: 32rpx;
  box-shadow: var(--shadow);
  overflow: hidden;
  margin-bottom: 32rpx;
}

.menu-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 32rpx 40rpx;
  border-bottom: 1px solid var(--border);
  font-size: 30rpx;
  color: var(--text);
}

.menu-item:last-child {
  border-bottom: none;
}

.menu-item:active {
  background: var(--bg);
}

.mi-left {
  display: flex;
  align-items: center;
  gap: 24rpx;
}

.mi-icon {
  font-size: 40rpx;
  width: 56rpx;
  text-align: center;
}

.mi-label {
  font-size: 30rpx;
}

.mi-arrow {
  color: var(--text-muted);
  font-size: 28rpx;
}

.mi-right {
  display: flex;
  align-items: center;
  gap: 12rpx;
  flex-shrink: 0;
}

.mi-right-text {
  font-size: 24rpx;
  color: var(--text-muted);
}

.mi-badge {
  background: var(--danger);
  color: #FFFFFF;
  font-size: 22rpx;
  padding: 4rpx 16rpx;
  border-radius: 20rpx;
}

/* Stacked menu item */
.menu-item-stacked {
  flex-direction: column;
  align-items: stretch;
  gap: 8rpx;
}

.mi-main-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.mi-sub {
  font-size: 24rpx;
  color: var(--text-muted);
  padding-left: 80rpx;
  line-height: 1.4;
}

.mi-child-tag {
  font-size: 24rpx;
  color: var(--text-secondary);
  white-space: nowrap;
}

/* Logout */
.logout-btn {
  width: 100%;
  padding: 28rpx;
  background: #FFFFFF;
  color: var(--danger);
  font-size: 30rpx;
  font-weight: 600;
  text-align: center;
  border-radius: 24rpx;
  box-shadow: var(--shadow);
  margin-top: 16rpx;
}

.logout-btn:active {
  opacity: 0.8;
}
</style>
