<template>
  <view class="profile-page">
    <!-- Header -->
    <view class="profile-header-bar">
      <text class="header-title">我的</text>
    </view>

    <scroll-view class="profile-content" scroll-y>
      <!-- User Profile Card -->
      <view class="profile-header-card">
        <button class="profile-avatar-btn" open-type="chooseAvatar" @chooseavatar="onChooseAvatar">
          <image v-if="userStore.userInfo.avatarUrl" class="avatar-image" :src="userStore.userInfo.avatarUrl" mode="aspectFill" />
          <text v-else class="avatar-text">{{ avatarEmoji }}</text>
        </button>
        <text class="profile-name" @click="showNicknamePopup = true">
          {{ userStore.userInfo.nickname || '家晤用户' }}<text class="name-edit-icon"> ✎</text>
          <text class="seed-badge" v-if="seedStatus === 'approved'">🌱</text>
        </text>
        <text class="profile-id">每日家晤，让爱清晰</text>
      </view>

      <!-- Nickname Popup -->
      <view class="popup-mask" v-if="showNicknamePopup" @click="showNicknamePopup = false">
        <view class="popup-box" @click.stop>
          <text class="popup-title">修改昵称</text>
          <input
            class="nickname-input"
            type="nickname"
            :value="userStore.userInfo.nickname"
            @blur="onNicknameBlur"
            @confirm="onNicknameConfirm"
            placeholder="输入昵称"
            focus
          />
          <view class="popup-actions">
            <view class="popup-btn cancel-btn" @click="showNicknamePopup = false">取消</view>
            <view class="popup-btn confirm-btn" @click="showNicknamePopup = false">完成</view>
          </view>
        </view>
      </view>

      <!-- Menu Section -->
      <view class="menu-section">
        <!-- 分享给好友 -->
        <button class="menu-item share-menu-btn" open-type="share" hover-class="menu-item-active">
          <view class="mi-left">
            <text class="mi-icon">📤</text>
            <view class="mi-label-group">
              <text class="mi-label">分享给好友</text>
              <text class="mi-sub" style="padding-left: 0;">每日分享可获额外对话次数</text>
            </view>
          </view>
          <view class="mi-right">
            <text class="mi-badge share-badge" v-if="shareStatus && !shareStatus.sharedToday">+{{ shareStatus.rewardCount }}</text>
            <text class="mi-arrow">›</text>
          </view>
        </button>

        <!-- 联系客服 -->
        <button class="menu-item contact-menu-btn" open-type="contact" hover-class="menu-item-active">
          <view class="mi-left">
            <text class="mi-icon">🎧</text>
            <view class="mi-label-group">
              <text class="mi-label">联系客服</text>
              <text class="mi-sub" style="padding-left: 0;">遇到问题？随时联系我们</text>
            </view>
          </view>
          <text class="mi-arrow">›</text>
        </button>
        <!-- 对话历史 -->
        <view class="menu-item" @click="goToPage('/subpackages/profile/conversation-history')">
          <view class="mi-left">
            <text class="mi-icon">💬</text>
            <text class="mi-label">对话历史</text>
          </view>
          <text class="mi-arrow">›</text>
        </view>

        <!-- 成长周报 -->
        <view class="menu-item" @click="goToPage('/subpackages/profile/weekly-reports')">
          <view class="mi-left">
            <text class="mi-icon">📊</text>
            <text class="mi-label">成长周报</text>
          </view>
          <text class="mi-arrow">›</text>
        </view>

        <!-- 育儿风格实验室 → 父母型格小程序 -->
        <view class="menu-item menu-item-highlight" @click="openParentType">
          <view class="mi-left">
            <text class="mi-icon">🔬</text>
            <view class="mi-label-group">
              <text class="mi-label">育儿风格实验室</text>
              <text class="mi-sub" style="padding-left: 0;">发现你的育儿风格，每日场景练习</text>
            </view>
          </view>
          <text class="mi-badge new-badge">NEW</text>
          <text class="mi-arrow">›</text>
        </view>

        <!-- 种子用户 -->
        <view class="menu-item menu-item-stacked" @click="goToPage('/subpackages/profile/seed-recruitment')">
          <view class="mi-main-row">
            <view class="mi-left">
              <text class="mi-icon">🌱</text>
              <text class="mi-label">种子用户</text>
            </view>
            <view class="mi-right">
              <text class="mi-badge new-badge" v-if="!seedStatus">招募中</text>
              <text class="mi-badge seed-pending" v-else-if="seedStatus === 'applied'">审核中</text>
              <text class="mi-badge seed-approved" v-else-if="seedStatus === 'approved'">已通过</text>
              <text class="mi-arrow">›</text>
            </view>
          </view>
          <text class="mi-sub" v-if="seedStatus === 'approved'">享无限对话等专属权益</text>
          <text class="mi-sub" v-else>成为种子用户，享无限对话等权益</text>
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
          <text class="mi-sub">设置年龄，获得更精准的建议</text>
        </view>

        <!-- 家庭画像 -->
        <view class="menu-item menu-item-stacked" @click="goToPage('/subpackages/profile/ai-profile')">
          <view class="mi-main-row">
            <view class="mi-left">
              <text class="mi-icon">🏠</text>
              <text class="mi-label">家庭画像</text>
            </view>
            <text class="mi-arrow">›</text>
          </view>
          <text class="mi-sub">从对话中了解到的家庭信息</text>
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
import { onShareAppMessage, onShareTimeline } from '@dcloudio/uni-app'
import { useUserStore } from '@/store/user'
import insightApi from '@/api/insight'
import profileApi from '@/api/profile'
import recruitmentApi from '@/api/recruitment'
import shareApi from '@/api/share'

const userStore = useUserStore()

const favoriteCount = ref(0)
const cacheSize = ref('')
const showNicknamePopup = ref(false)
const shareStatus = ref(null)
const seedStatus = ref(null)

onShareAppMessage(() => {
  // 分享时记录（fire-and-forget，API 内部做每日去重）
  shareApi.recordShare().then(res => {
    if (res && res.code === 200) {
      fetchShareStatus()
    }
  }).catch(() => {})
  return {
    title: '每日家晤，让爱清晰',
    path: '/pages/chat/chat',
    imageUrl: `${import.meta.env.VITE_BASE_URL || 'https://fm.demo-dev.cn'}/static/share-logo.png`
  }
})

onShareTimeline(() => {
  return {
    title: '每日家晤，让爱清晰',
    imageUrl: `${import.meta.env.VITE_BASE_URL || 'https://fm.demo-dev.cn'}/static/share-logo.png`
  }
})

// ── Computed ──
const avatarEmoji = computed(() => {
  return userStore.userInfo.avatarUrl || '👨‍👩‍👧'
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

  // Get share status
  fetchShareStatus()

  // Get seed status
  fetchSeedStatus()
})

async function fetchShareStatus() {
  try {
    const res = await shareApi.getShareStatus()
    if (res && res.code === 200) {
      shareStatus.value = res.data
    }
  } catch (e) {
    // ignore
  }
}

async function fetchSeedStatus() {
  try {
    const res = await recruitmentApi.getSeedStatus()
    if (res && res.data) {
      seedStatus.value = res.data.seedStatus
    }
  } catch (e) {
    // ignore
  }
}

// ── Methods ──
async function onChooseAvatar(e) {
  const tempPath = e.detail?.avatarUrl
  if (!tempPath) return

  uni.showLoading({ title: '上传中...' })
  try {
    const uploadRes = await profileApi.uploadAvatar(tempPath)
    const permanentUrl = uploadRes.data?.url || uploadRes.url
    if (permanentUrl) {
      const ok = await userStore.updateProfile({ avatarUrl: permanentUrl })
      if (ok) uni.showToast({ title: '头像已更新', icon: 'success' })
    }
  } catch (err) {
    uni.showToast({ title: '上传失败，请重试', icon: 'none' })
  } finally {
    uni.hideLoading()
  }
}

function onNicknameBlur(e) {
  const nickname = e.detail?.value
  if (nickname) {
    userStore.updateProfile({ nickname })
  }
}

async function onNicknameConfirm(e) {
  const nickname = e.detail?.value
  if (nickname) {
    const ok = await userStore.updateProfile({ nickname })
    if (ok) {
      showNicknamePopup.value = false
      uni.showToast({ title: '昵称已更新', icon: 'success' })
    }
  }
}

function goToPage(url) {
  uni.navigateTo({ url })
}

function goToSettings(type) {
  uni.navigateTo({ url: `/subpackages/profile/settings?type=${type}` })
}

// 跳转父母型格小程序
const PARENT_TYPE_APPID = 'wxc2208ee33835b8fe'

function openParentType() {
  // #ifdef MP-WEIXIN
  uni.navigateToMiniProgram({
    appId: PARENT_TYPE_APPID,
    path: '/pages/index/index',
    success: () => {
      console.log('[家晤] 跳转父母型格成功')
    },
    fail: (err) => {
      console.error('[家晤] 跳转父母型格失败:', err)
      uni.showToast({ title: '跳转失败，请稍后再试', icon: 'none' })
    }
  })
  // #endif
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

async function handleLogout() {
  uni.showModal({
    title: '退出登录',
    content: '确定要退出登录吗？',
    success: async (res) => {
      if (res.confirm) {
        userStore.logout()
        uni.showToast({ title: '已退出登录', icon: 'none', duration: 1500 })
        // 立即重新自动登录
        setTimeout(async () => {
          await userStore.login()
          uni.showToast({ title: '已重新登录', icon: 'success', duration: 1500 })
        }, 1500)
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
  background-image:
    radial-gradient(circle at 20% 10%, var(--deco-primary, rgba(255, 107, 91, 0.04)) 0%, transparent 40%),
    radial-gradient(circle at 80% 90%, var(--deco-secondary, rgba(245, 158, 75, 0.04)) 0%, transparent 40%);
}

/* ── Header ── */
.profile-header-bar {
  flex-shrink: 0;
  background: linear-gradient(135deg, var(--color-primary-50), var(--color-primary-100));
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-bottom: 1rpx solid var(--color-primary-200);
  height: 88rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.header-title {
  font-size: var(--font-xl);
  font-weight: 700;
  color: var(--color-primary-dark);
}

/* ── Content ── */
.profile-content {
  flex: 1;
  overflow-y: auto;
  padding: var(--space-md);
}

/* ── Profile Card ── */
.profile-header-card {
  background: var(--gradient-sunset);
  border-radius: var(--radius-lg);
  padding: 48rpx;
  text-align: center;
  color: #FFFFFF;
  margin-bottom: var(--space-lg);
  position: relative;
  overflow: hidden;
  box-shadow: var(--shadow-glow);
  min-height: 320rpx;
}

.profile-header-card::after {
  content: '';
  position: absolute;
  top: -80rpx;
  right: -60rpx;
  width: 240rpx;
  height: 240rpx;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.08);
}

.profile-avatar-btn {
  width: 140rpx;
  height: 140rpx;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.25);
  backdrop-filter: blur(4px);
  margin: 0 auto 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 4rpx solid rgba(255, 255, 255, 0.35);
  position: relative;
  z-index: 1;
  padding: 0;
  line-height: 1;
  animation: breathe 4s ease-in-out infinite;
}

.profile-avatar-btn::after {
  border: none;
}

.avatar-text {
  font-size: 60rpx;
}

.avatar-image {
  width: 140rpx;
  height: 140rpx;
  border-radius: 50%;
}

.profile-name {
  font-size: var(--font-xl);
  font-weight: 700;
  display: block;
  margin-bottom: 6rpx;
  position: relative;
  z-index: 1;
}

.name-edit-icon {
  font-size: 26rpx;
  opacity: 0.5;
  font-weight: 400;
}

.seed-badge {
  font-size: 28rpx;
  margin-left: 8rpx;
  vertical-align: middle;
}

.profile-id {
  font-size: var(--font-sm);
  opacity: 0.75;
  position: relative;
  z-index: 1;
}

/* ── Menu button reset ── */
.share-menu-btn,
.contact-menu-btn {
  width: 100%;
  box-sizing: border-box;
  text-align: left;
  background: none;
  line-height: 1;
}

.share-menu-btn::after,
.contact-menu-btn::after {
  border: none;
}

.share-menu-btn:active,
.contact-menu-btn:active {
  background: var(--bg-warm);
}

.mi-label-group {
  display: flex;
  flex-direction: column;
  gap: 4rpx;
}

.menu-item-active {
  background: var(--bg-warm) !important;
}

.share-badge {
  background: var(--color-primary) !important;
}

/* ── Menu Section ── */
.menu-section {
  background: #FFFFFF;
  border-radius: var(--radius-xl);
  box-shadow: var(--shadow-card);
  border: 1rpx solid var(--border-light);
  overflow: hidden;
  margin-bottom: var(--space-lg);
}

.menu-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 28rpx 36rpx;
  border-bottom: 1rpx solid var(--border-light);
  font-size: var(--font-md);
  color: var(--text-primary);
  transition: background 0.15s;
}

.menu-item:last-child {
  border-bottom: none;
}

.menu-item:active {
  background: var(--bg-warm);
}

.mi-left {
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.mi-icon {
  width: 52rpx;
  height: 52rpx;
  border-radius: 14rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28rpx;
  background: linear-gradient(135deg, var(--color-primary-50), var(--color-fun-50, #FFFCF0));
}

.mi-label {
  font-size: var(--font-md);
  font-weight: 500;
}

.mi-arrow {
  color: var(--text-tertiary);
  font-size: 28rpx;
}

.mi-right {
  display: flex;
  align-items: center;
  gap: 12rpx;
  flex-shrink: 0;
}

.mi-right-text {
  font-size: var(--font-sm);
  color: var(--text-tertiary);
}

.mi-badge {
  background: var(--danger);
  color: #FFFFFF;
  font-size: 20rpx;
  padding: 4rpx 14rpx;
  border-radius: var(--radius-full);
  font-weight: 600;
  min-width: 36rpx;
  text-align: center;
}

.new-badge {
  background: linear-gradient(135deg, #4A6CF7, #6B8AFF);
  color: #fff;
  font-size: 18rpx;
  padding: 2rpx 12rpx;
  border-radius: 8rpx;
  margin-right: 8rpx;
}

.seed-pending {
  background: #FFF7ED;
  color: #F59E0B;
  font-size: 18rpx;
  padding: 2rpx 12rpx;
  border-radius: 8rpx;
  margin-right: 8rpx;
}

.seed-approved {
  background: #ECFDF5;
  color: #10B981;
  font-size: 18rpx;
  padding: 2rpx 12rpx;
  border-radius: 8rpx;
  margin-right: 8rpx;
}

.menu-item-highlight {
  background: linear-gradient(135deg, #F8FAFF, #F0F3FF);
  border: 2rpx solid rgba(74, 108, 247, 0.15);
  border-radius: 16rpx;
  margin: 4rpx 0;
}

/* Stacked menu item */
.menu-item-stacked {
  flex-direction: column;
  align-items: stretch;
  gap: 6rpx;
}

.mi-main-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.mi-sub {
  font-size: var(--font-xs);
  color: var(--text-tertiary);
  padding-left: 72rpx;
  line-height: 1.5;
}

.mi-child-tag {
  font-size: var(--font-xs);
  color: var(--text-secondary);
  white-space: nowrap;
  background: var(--bg-warm);
  padding: 4rpx 12rpx;
  border-radius: var(--radius-xs);
}

/* ── Logout ── */
.logout-btn {
  width: 100%;
  padding: 28rpx;
  background: #FFFFFF;
  color: var(--danger);
  font-size: var(--font-md);
  font-weight: 600;
  text-align: center;
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-card);
  border: 1rpx solid var(--border-light);
  transition: all 0.15s;
}

.logout-btn:active {
  background: var(--danger-light);
  transform: scale(0.98);
}

/* ── Nickname Popup ── */
.popup-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.popup-box {
  width: 560rpx;
  background: #FFFFFF;
  border-radius: 24rpx;
  padding: 40rpx 36rpx 28rpx;
}

.popup-title {
  font-size: var(--font-lg);
  font-weight: 700;
  color: var(--text-primary);
  text-align: center;
  display: block;
  margin-bottom: 28rpx;
}

.nickname-input {
  width: 100%;
  height: 88rpx;
  border: 2rpx solid var(--border-light);
  border-radius: 16rpx;
  padding: 0 24rpx;
  font-size: var(--font-md);
  color: var(--text-primary);
  box-sizing: border-box;
}

.popup-actions {
  display: flex;
  gap: 20rpx;
  margin-top: 32rpx;
}

.popup-btn {
  flex: 1;
  height: 80rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 40rpx;
  font-size: var(--font-md);
  font-weight: 600;
}

.cancel-btn {
  background: var(--bg-warm);
  color: var(--text-secondary);
}

.confirm-btn {
  background: var(--gradient-primary);
  color: #FFFFFF;
}
</style>
