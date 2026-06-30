<template>
  <view class="about-page">
    <scroll-view class="about-content" scroll-y>
      <!-- App info -->
      <view class="app-info">
        <text class="app-icon">🧸</text>
        <text class="app-name">家晤</text>
        <text class="app-version">版本 {{ version }}</text>
        <text class="app-desc">亲子沟通知识库</text>
      </view>

      <!-- Info section -->
      <view class="info-section">
        <view class="info-item">
          <text class="info-label">应用名称</text>
          <text class="info-value">家晤 (Family Meeting)</text>
        </view>
        <view class="info-item">
          <text class="info-label">版本号</text>
          <text class="info-value">{{ version }}</text>
        </view>
        <view class="info-item">
          <text class="info-label">技术框架</text>
          <text class="info-value">Uni-app + Vue3</text>
        </view>
        <view class="info-item">
          <text class="info-label">后端引擎</text>
          <text class="info-value">Spring Boot + 知识引擎</text>
        </view>
      </view>

      <!-- Description -->
      <view class="desc-section">
        <text class="desc-title">关于家晤</text>
        <text class="desc-text">
          家晤是一个聚焦家庭亲子关系成长的智能平台。我们以专业教育心理学为基础，结合前沿研究，为中国家庭提供科学、温暖的亲子沟通指导。
        </text>
        <text class="desc-text">
          无论是日常的教育困惑、情绪管理，还是孩子的行为引导，家晤都会像一个耐心的顾问一样，陪伴你一步步成为更好的父母。
        </text>
      </view>

      <!-- Disclaimer -->
      <view class="disclaimer-section">
        <text class="disclaimer-title">免责声明</text>
        <text class="disclaimer-text">
          家晤提供的建议基于教育心理学理论和专业研究，仅供参考。如需专业的心理健康服务或面对严重亲子关系问题，请寻求专业心理咨询师的帮助。
        </text>
      </view>

      <!-- Copyright -->
      <view class="copyright">
        <text class="copyright-text">Copyright © 2026 家晤团队</text>
        <text class="copyright-text">All Rights Reserved</text>
      </view>

      <!-- 检查更新 -->
      <view class="check-update-btn" @click="checkUpdate">
        <text>检查更新</text>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import manifest from '@/manifest.json'

const version = ref(manifest.versionName)

onMounted(() => {
  uni.setNavigationBarTitle({ title: '关于家晤' })
})

function checkUpdate() {
  const updateManager = uni.getUpdateManager()
  if (!updateManager) {
    uni.showToast({ title: '当前环境不支持', icon: 'none' })
    return
  }

  uni.showLoading({ title: '检查中...' })

  updateManager.onCheckForUpdate((res) => {
    uni.hideLoading()
    if (res.hasUpdate) {
      uni.showModal({
        title: '发现新版本',
        content: '新版本正在下载，下载完成后将提示重启。',
        showCancel: false,
        confirmText: '知道了'
      })
    } else {
      uni.showToast({ title: '已是最新版本', icon: 'success' })
    }
  })

  // 兜底：如果 onCheckForUpdate 长时间没回调（微信可能不触发）
  setTimeout(() => {
    uni.hideLoading()
  }, 3000)
}
</script>

<style scoped>
.about-page {
  height: 100vh;
  background: var(--bg);
}

.about-content {
  height: 100%;
  padding: 32rpx;
}

.app-info {
  text-align: center;
  padding: 64rpx 0 48rpx;
}

.app-icon {
  font-size: 128rpx;
  display: block;
  margin-bottom: 16rpx;
}

.app-name {
  font-size: 44rpx;
  font-weight: 700;
  color: var(--text-primary);
  display: block;
  margin-bottom: 8rpx;
}

.app-version {
  font-size: 26rpx;
  color: var(--text-tertiary);
  display: block;
  margin-bottom: 8rpx;
}

.app-desc {
  font-size: 28rpx;
  color: #FFFFFF;
  display: inline-block;
  padding: 8rpx 32rpx;
  background: var(--color-primary-dark);
  border-radius: 40rpx;
  margin-top: 16rpx;
}

/* Info section */
.info-section {
  background: #FFFFFF;
  border-radius: 24rpx;
  box-shadow: var(--shadow-card);
  overflow: hidden;
  margin-bottom: 24rpx;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24rpx 40rpx;
  border-bottom: 1rpx solid var(--border-light);
}

.info-item:last-child {
  border-bottom: none;
}

.info-label {
  font-size: 28rpx;
  color: var(--text-tertiary);
}

.info-value {
  font-size: 28rpx;
  color: var(--text-primary);
}

/* Description */
.desc-section {
  background: #FFFFFF;
  border-radius: 24rpx;
  padding: 40rpx;
  box-shadow: var(--shadow-card);
  margin-bottom: 24rpx;
}

.desc-title {
  font-size: 30rpx;
  font-weight: 700;
  color: var(--text-primary);
  display: block;
  margin-bottom: 20rpx;
}

.desc-text {
  font-size: 28rpx;
  color: var(--text-secondary);
  line-height: 1.8;
  display: block;
  margin-bottom: 20rpx;
}

.desc-text:last-child {
  margin-bottom: 0;
}

/* Disclaimer */
.disclaimer-section {
  background: var(--color-primary-50);
  border-radius: 24rpx;
  padding: 40rpx;
  border: 2rpx solid var(--color-primary-100);
  margin-bottom: 32rpx;
}

.disclaimer-title {
  font-size: 28rpx;
  font-weight: 700;
  color: var(--text-primary);
  display: block;
  margin-bottom: 16rpx;
}

.disclaimer-text {
  font-size: 26rpx;
  color: var(--text-tertiary);
  line-height: 1.7;
}

/* Copyright */
.copyright {
  text-align: center;
  padding: 32rpx 0 32rpx;
}

.copyright-text {
  font-size: 24rpx;
  color: var(--text-tertiary);
  display: block;
  line-height: 1.8;
}

/* 检查更新 */
.check-update-btn {
  width: 100%;
  padding: 28rpx;
  background: #FFFFFF;
  color: var(--color-primary);
  font-size: var(--font-md);
  font-weight: 600;
  text-align: center;
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-card);
  border: 1rpx solid var(--border-light);
  transition: all 0.15s;
}

.check-update-btn:active {
  background: var(--bg-warm);
  transform: scale(0.98);
}
</style>
