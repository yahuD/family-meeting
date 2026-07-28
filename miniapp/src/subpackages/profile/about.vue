<template>
  <view class="fm-about-page">
    <scroll-view class="fm-about-content" scroll-y>
      <!-- App info Hero -->
      <view class="fm-app-info fm-fade-in">
        <view class="fm-app-info-deco">
          <app-icon name="sparkle" :size="32" color="#F0D875" />
        </view>
        <view class="fm-app-icon-wrap">
          <text class="fm-app-icon-emoji">🧸</text>
        </view>
        <text class="fm-app-name">家晤</text>
        <text class="fm-app-version">版本 {{ version }}</text><br>
        <text class="fm-app-desc">亲子沟通知识库</text>
        <view class="fm-app-squiggle">
          <app-icon name="squiggle-divider" width="580" :height="20" color="rgba(196, 168, 130, 0.5)" />
        </view>
      </view>

      <!-- Info section -->
      <view class="fm-info-section fm-fade-in">
        <view class="fm-info-item">
          <text class="fm-info-label">应用名称</text>
          <text class="fm-info-value">家晤 (Family Meeting)</text>
        </view>
        <view class="fm-info-item">
          <text class="fm-info-label">版本号</text>
          <text class="fm-info-value">{{ version }}</text>
        </view>
        <view class="fm-info-item">
          <text class="fm-info-label">技术框架</text>
          <text class="fm-info-value">Uni-app + Vue3</text>
        </view>
        <view class="fm-info-item">
          <text class="fm-info-label">后端引擎</text>
          <text class="fm-info-value">Spring Boot + 知识引擎</text>
        </view>
      </view>

      <!-- Description -->
      <view class="fm-desc-section fm-card-mint fm-fade-in">
        <view class="fm-desc-title-row">
          <app-icon name="heart-doodle" :size="28" color="#7EB8A0" />
          <text class="fm-desc-title">关于家晤</text>
        </view>
        <text class="fm-desc-text">
          家晤是一个聚焦家庭亲子关系成长的智能平台。我们以专业教育心理学为基础，结合前沿研究，为中国家庭提供科学、温暖的亲子沟通指导。
        </text>
        <text class="fm-desc-text">
          无论是日常的教育困惑、情绪管理，还是孩子的行为引导，家晤都会像一个耐心的顾问一样，陪伴你一步步成为更好的父母。
        </text>
      </view>

      <!-- Disclaimer -->
      <view class="fm-disclaimer-section fm-fade-in">
        <view class="fm-disc-title-row">
          <app-icon name="pencil-doodle" :size="28" color="#B89A6E" />
          <text class="fm-disclaimer-title">免责声明</text>
        </view>
        <text class="fm-disclaimer-text">
          家晤提供的建议基于教育心理学理论和专业研究，仅供参考。如需专业的心理健康服务或面对严重亲子关系问题，请寻求专业心理咨询师的帮助。
        </text>
      </view>

      <!-- Check update -->
      <view class="fm-check-update-btn fm-btn-outline fm-fade-in" @click="checkUpdate">
        <app-icon name="refresh" :size="24" color="#E8815A" />
        <text>检查更新</text>
      </view>

      <!-- Copyright -->
      <view class="fm-copyright">
        <text class="fm-copyright-text">Copyright © 2026 家晤团队</text>
        <text class="fm-copyright-text">All Rights Reserved</text>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import manifest from '@/manifest.json'
import AppIcon from '@/components/app-icon/app-icon.vue'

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

  setTimeout(() => {
    uni.hideLoading()
  }, 3000)
}
</script>

<style lang="scss" scoped>
.fm-about-page {
  height: 100vh;
  background: $fm-paper;
}

.fm-about-content {
  height: 100%;
  padding: 32rpx;
}

/* ─── App info Hero ─── */
.fm-app-info {
  position: relative;
  text-align: center;
  padding: 32rpx 0 32rpx;
}

.fm-app-info-deco {
  position: absolute;
  top: 0;
  right: 20rpx;
  transform: rotate(20deg);
  opacity: 0.9;
}

.fm-app-icon-wrap {
  width: 152rpx;
  height: 152rpx;
  margin: 0 auto 20rpx;
  border-radius: var(--fm-radius-hero);
  background: $fm-peach-soft;
  border: 2rpx dashed $fm-peach;
  display: flex;
  align-items: center;
  justify-content: center;
  transform: var(--fm-tilt-left);
  box-shadow: var(--fm-shadow-card);
  animation: fmWiggle 4s ease-in-out infinite;
}

.fm-app-icon-emoji {
  font-size: 84rpx;
  line-height: 1;
}

.fm-app-name {
  font-size: 44rpx;
  font-weight: 700;
  color: $fm-ink;
  display: block;
  margin-bottom: 8rpx;
  letter-spacing: var(--fm-tracking-tight);
}

.fm-app-version {
  font-size: 22rpx;
  color: $fm-pencil;
  display: inline-block;
  padding: 4rpx 16rpx;
  background: $fm-kraft-soft;
  border: 1.5rpx dashed $fm-kraft-border;
  border-radius: var(--fm-radius-badge);
  margin-bottom: 12rpx;
  font-family: var(--fm-font-mono);
}

.fm-app-desc {
  font-size: 26rpx;
  color: #FFFFFF;
  display: inline-block;
  padding: 8rpx 24rpx;
  background: $fm-peach;
  border-radius: var(--fm-radius-badge);
  margin-top: 12rpx;
  font-weight: 600;
  box-shadow: var(--fm-shadow-xs);
}

.fm-app-squiggle {
  margin-top: 24rpx;
  opacity: 0.7;
}

/* ─── Info section ─── */
.fm-info-section {
  background: $fm-card;
  border-radius: var(--fm-radius-record);
  border: var(--fm-border-light);
  box-shadow: var(--fm-shadow-card);
  overflow: hidden;
  margin-bottom: 24rpx;
}

.fm-info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24rpx 32rpx;
  border-bottom: 1.5rpx dashed rgba(196, 168, 130, 0.3);
}

.fm-info-item:last-child {
  border-bottom: none;
}

.fm-info-label {
  font-size: 26rpx;
  color: $fm-pencil;
}

.fm-info-value {
  font-size: 26rpx;
  color: $fm-ink;
  font-weight: 500;
}

/* ─── Description ─── */
.fm-desc-section {
  padding: 32rpx;
  border-radius: var(--fm-radius-record);
  border: var(--fm-border-light);
  box-shadow: var(--fm-shadow-card);
  margin-bottom: 24rpx;
}

.fm-desc-title-row {
  display: flex;
  align-items: center;
  gap: 10rpx;
  margin-bottom: 16rpx;
}

.fm-desc-title {
  font-size: 30rpx;
  font-weight: 700;
  color: $fm-mint-deep;
  letter-spacing: var(--fm-tracking-tight);
}

.fm-desc-text {
  font-size: 28rpx;
  color: $fm-ink;
  line-height: 1.8;
  display: block;
  margin-bottom: 16rpx;
}

.fm-desc-text:last-child { margin-bottom: 0; }

/* ─── Disclaimer ─── */
.fm-disclaimer-section {
  background: $fm-kraft-soft;
  border-radius: var(--fm-radius-record);
  padding: 28rpx 32rpx;
  border: 2rpx dashed $fm-kraft-border;
  margin-bottom: 32rpx;
}

.fm-disc-title-row {
  display: flex;
  align-items: center;
  gap: 10rpx;
  margin-bottom: 12rpx;
}

.fm-disclaimer-title {
  font-size: 28rpx;
  font-weight: 700;
  color: $fm-kraft-warm;
  letter-spacing: var(--fm-tracking-tight);
}

.fm-disclaimer-text {
  font-size: 24rpx;
  color: $fm-ink-soft;
  line-height: 1.7;
}

/* ─── Check update ─── */
.fm-check-update-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10rpx;
  margin-bottom: 32rpx;
}

/* ─── Copyright ─── */
.fm-copyright {
  text-align: center;
  padding: 24rpx 0 64rpx;
}

.fm-copyright-text {
  font-size: 22rpx;
  color: $fm-pencil;
  display: block;
  line-height: 1.8;
}
</style>
