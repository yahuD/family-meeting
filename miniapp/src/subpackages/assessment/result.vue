<template>
  <view class="rs-page">
    <!-- Header -->
    <view class="rs-header">
      <text class="rs-back" @click="goBackHome">← 返回</text>
      <text class="rs-header-title">我的育儿风格</text>
      <view class="rs-header-space" />
    </view>

    <scroll-view v-if="result" class="rs-content" scroll-y>
      <!-- 主型大卡 -->
      <view class="rs-main-card">
        <text class="rs-emoji">{{ primaryCard.emoji }}</text>
        <text class="rs-label">{{ primaryCard.label }}</text>
        <text class="rs-tagline">{{ primaryCard.tagline }}</text>
        <text class="rs-desc">{{ primaryCard.description }}</text>
      </view>

      <!-- 副型点缀 -->
      <view v-if="secondaryCard" class="rs-secondary-row">
        <text class="rs-secondary-text">你身上还有几分「{{ secondaryCard.label }}」{{ secondaryCard.emoji }} 的影子</text>
      </view>

      <!-- 沟通建议 -->
      <view class="rs-section">
        <text class="rs-section-label">可以试试的沟通方式</text>
        <view v-for="(tip, i) in primaryCard.tips" :key="i" class="rs-tip">
          <text class="rs-tip-num">{{ i + 1 }}</text>
          <text class="rs-tip-text">{{ tip }}</text>
        </view>
      </view>

      <!-- CTA -->
      <view class="rs-cta-section">
        <text class="rs-cta-hint">{{ ctaText }}</text>
        <template v-if="aiChatEnabled">
          <view class="rs-cta-btn" @click="chatWithStyle">
            <text>让 AI 结合你的风格聊聊 →</text>
          </view>
          <button class="rs-share-btn rs-share-btn--secondary" open-type="share">
            分享给好友，一起测一测
          </button>
        </template>
        <template v-else>
          <button class="rs-share-btn rs-share-btn--primary" open-type="share">
            分享给好友，一起测一测
          </button>
          <view class="rs-cta-btn rs-cta-btn--ghost" @click="goBackHome">
            <text>返回</text>
          </view>
        </template>
        <text class="rs-retest" @click="retest">重新测一测</text>
      </view>

      <!-- 免责 -->
      <text class="rs-disclaimer">{{ disclaimer }}</text>
      <view class="rs-bottom-space" />
    </scroll-view>

    <view v-else class="rs-loading">
      <text>加载中...</text>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad, onShareAppMessage } from '@dcloudio/uni-app'
import { useAppStore } from '@/store/app'
import { getLatestAssessment } from '@/api/assessment'
import { styleCards, DISCLAIMER, CTA_TEXT } from './data/parenting-style'

const appStore = useAppStore()

const result = ref(null)
const disclaimer = DISCLAIMER
const ctaText = CTA_TEXT

const aiChatEnabled = computed(() => appStore.aiChatEnabled)
const primaryCard = computed(() => {
  if (!result.value) return styleCards.mixed
  return styleCards[result.value.primaryStyle] || styleCards.mixed
})
const secondaryCard = computed(() => {
  if (!result.value || !result.value.secondaryStyle) return null
  return styleCards[result.value.secondaryStyle] || null
})

onLoad(() => {
  loadResult()
})

async function loadResult() {
  try {
    const res = await getLatestAssessment()
    const data = res && res.data
    if (!data) {
      uni.redirectTo({ url: '/subpackages/assessment/assessment' })
      return
    }
    result.value = data
    if (data.primaryLabel) {
      uni.setStorageSync('assessment_primary_label', data.primaryLabel)
    }
  } catch (e) {
    uni.showToast({ title: '加载失败', icon: 'none' })
  }
}

function chatWithStyle() {
  if (!result.value) return
  uni.setStorageSync('pending_style_chat', JSON.stringify({
    styleLabel: result.value.primaryLabel
  }))
  uni.switchTab({ url: '/pages/chat/chat' })
}

function retest() {
  uni.redirectTo({ url: '/subpackages/assessment/assessment' })
}

function goBackHome() {
  uni.switchTab({ url: '/pages/chat/chat' })
}

onShareAppMessage(() => ({
  title: result.value && result.value.primaryLabel
    ? `我发现自己的育儿风格是「${result.value.primaryLabel}」，你也来试试`
    : '2 分钟测一测你的育儿风格，让 AI 的建议更懂你',
  path: '/subpackages/assessment/assessment?from=share',
  imageUrl: `${import.meta.env.VITE_BASE_URL || 'https://fm.demo-dev.cn'}/static/family-meeting.png`
}))
</script>

<style lang="scss" scoped>
.rs-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: $fm-paper;
}

.rs-header {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 88rpx;
  padding: 0 28rpx;
  background: linear-gradient(135deg, $fm-peach 0%, $fm-peach-deep 100%);
  box-shadow: var(--fm-shadow-xs);
}

.rs-back {
  font-size: 28rpx;
  color: #FFFFFF;
  font-weight: 600;
  padding: 8rpx 16rpx;
  border-radius: var(--fm-radius-badge);

  &:active { background: rgba(255, 255, 255, 0.15); }
}

.rs-header-title {
  font-size: 32rpx;
  font-weight: 700;
  color: #FFFFFF;
  letter-spacing: var(--fm-tracking-tight);
}

.rs-header-space {
  width: 88rpx;
}

.rs-content {
  flex: 1;
  padding: 40rpx 32rpx;
  box-sizing: border-box;
}

.rs-main-card {
  background: linear-gradient(160deg, $fm-card 0%, $fm-lavender-soft 100%);
  border-radius: var(--fm-radius-hero);
  border: 2rpx dashed $fm-lavender;
  box-shadow: var(--fm-shadow-hero);
  padding: 48rpx 36rpx;
  text-align: center;
  transform: var(--fm-tilt-right);
}

.rs-emoji {
  font-size: 88rpx;
  display: block;
  margin-bottom: 16rpx;
  line-height: 1;
}

.rs-label {
  display: block;
  font-size: 44rpx;
  font-weight: 700;
  color: $fm-lavender;
  margin-bottom: 12rpx;
  letter-spacing: var(--fm-tracking-tight);
}

.rs-tagline {
  display: block;
  font-size: 28rpx;
  color: $fm-peach-deep;
  font-weight: 600;
  margin-bottom: 24rpx;
}

.rs-desc {
  display: block;
  font-size: 28rpx;
  color: $fm-ink;
  line-height: 1.8;
  text-align: left;
}

.rs-secondary-row {
  margin-top: 20rpx;
  padding: 16rpx 24rpx;
  background: $fm-mint-soft;
  border: 1.5rpx dashed $fm-mint;
  border-radius: var(--fm-radius-input);
  text-align: center;
}

.rs-secondary-text {
  font-size: 24rpx;
  color: $fm-mint-deep;
  font-weight: 500;
}

.rs-section {
  margin-top: 40rpx;
}

.rs-section-label {
  font-size: 24rpx;
  font-weight: 700;
  color: $fm-peach;
  margin-bottom: 16rpx;
  display: block;
  letter-spacing: var(--fm-tracking-wide);
}

.rs-tip {
  display: flex;
  align-items: flex-start;
  gap: 16rpx;
  padding: 20rpx 24rpx;
  background: $fm-butter-soft;
  border-radius: var(--fm-radius-record);
  border-left: 6rpx dashed $fm-butter;
  box-shadow: var(--fm-shadow-card);
  margin-bottom: 14rpx;
}

.rs-tip-num {
  flex-shrink: 0;
  width: 40rpx;
  height: 40rpx;
  line-height: 40rpx;
  text-align: center;
  border-radius: 50%;
  background: $fm-butter;
  color: $fm-peach-deep;
  font-size: 22rpx;
  font-weight: 700;
  border: 1.5rpx solid $fm-warning;
}

.rs-tip-text {
  flex: 1;
  font-size: 28rpx;
  color: $fm-ink;
  line-height: 1.7;
}

.rs-cta-section {
  margin-top: 48rpx;
  text-align: center;
}

.rs-cta-hint {
  display: block;
  font-size: 24rpx;
  color: $fm-ink-soft;
  line-height: 1.7;
  margin-bottom: 24rpx;
  padding: 0 16rpx;
}

.rs-cta-btn {
  display: inline-block;
  padding: 22rpx 64rpx;
  background: $fm-peach;
  border-radius: var(--fm-radius-btn);
  box-shadow: var(--fm-shadow-btn);
  transition: all var(--fm-duration-fast) var(--fm-ease-out);

  &:active {
    background: $fm-peach-deep;
    transform: translate(1rpx, 2rpx) scale(0.97);
  }
}

.rs-cta-btn text {
  color: #FFFFFF;
  font-size: 28rpx;
  font-weight: 700;
  letter-spacing: var(--fm-tracking-wide);
}

.rs-cta-btn--ghost {
  margin-top: 20rpx;
  background: transparent;
  border: 2rpx dashed $fm-peach;
  box-shadow: none;
}

.rs-cta-btn--ghost text {
  color: $fm-peach-deep;
}

.rs-share-btn {
  display: inline-block;
  width: auto;
  margin-top: 20rpx;
  padding: 20rpx 64rpx;
  border-radius: var(--fm-radius-btn);
  font-size: 28rpx;
  font-weight: 700;
  line-height: 1.4;
  transition: all var(--fm-duration-fast) var(--fm-ease-out);

  &::after { border: none; }
  &:active { transform: scale(0.97); }
}

.rs-share-btn--secondary {
  background: transparent;
  border: 2rpx dashed $fm-peach;
  color: $fm-peach-deep;
}

.rs-share-btn--primary {
  background: $fm-peach;
  border: none;
  color: #FFFFFF;
  box-shadow: var(--fm-shadow-btn);
}

.rs-retest {
  display: block;
  margin-top: 28rpx;
  font-size: 24rpx;
  color: $fm-pencil;
  text-decoration: underline;
}

.rs-disclaimer {
  display: block;
  margin-top: 48rpx;
  font-size: 22rpx;
  color: $fm-pencil;
  line-height: 1.6;
  text-align: center;
  padding: 0 16rpx;
}

.rs-bottom-space {
  height: 80rpx;
}

.rs-loading {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  color: $fm-pencil;
}
</style>
