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
  path: '/subpackages/assessment/assessment?from=share'
}))
</script>

<style scoped>
.rs-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: var(--bg);
}

.rs-header {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 88rpx;
  padding: 0 28rpx;
  background: linear-gradient(135deg, var(--color-primary-50), var(--color-primary-100));
  border-bottom: 2rpx solid var(--color-primary-200);
}

.rs-back {
  font-size: var(--font-base);
  color: var(--color-primary-dark);
  font-weight: 500;
}

.rs-header-title {
  font-size: var(--font-lg);
  font-weight: 700;
  color: var(--color-primary-dark);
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
  background: linear-gradient(160deg, #FFFFFF, var(--color-primary-50));
  border-radius: var(--radius-lg);
  border: 1rpx solid var(--color-primary-200);
  box-shadow: var(--shadow-sm);
  padding: 48rpx 36rpx;
  text-align: center;
}

.rs-emoji {
  font-size: 88rpx;
  display: block;
  margin-bottom: 16rpx;
}

.rs-label {
  display: block;
  font-size: 44rpx;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 12rpx;
}

.rs-tagline {
  display: block;
  font-size: var(--font-base);
  color: var(--color-primary-dark);
  font-weight: 600;
  margin-bottom: 24rpx;
}

.rs-desc {
  display: block;
  font-size: var(--font-base);
  color: var(--text-secondary);
  line-height: 1.8;
  text-align: left;
}

.rs-secondary-row {
  margin-top: 20rpx;
  padding: 18rpx 24rpx;
  background: var(--color-primary-50);
  border-radius: var(--radius-md);
  text-align: center;
}

.rs-secondary-text {
  font-size: var(--font-sm);
  color: var(--color-primary-dark);
}

.rs-section {
  margin-top: 40rpx;
}

.rs-section-label {
  font-size: var(--font-sm);
  font-weight: 700;
  color: var(--color-primary);
  margin-bottom: 16rpx;
  display: block;
  letter-spacing: 1rpx;
}

.rs-tip {
  display: flex;
  align-items: flex-start;
  gap: 16rpx;
  padding: 20rpx 24rpx;
  background: #FFFFFF;
  border-radius: var(--radius-md);
  border-left: 4rpx solid var(--color-primary);
  box-shadow: var(--shadow-sm);
  margin-bottom: 16rpx;
}

.rs-tip-num {
  flex-shrink: 0;
  width: 36rpx;
  height: 36rpx;
  line-height: 36rpx;
  text-align: center;
  border-radius: 50%;
  background: var(--color-primary-100);
  color: var(--color-primary-dark);
  font-size: var(--font-xs, 20rpx);
  font-weight: 700;
}

.rs-tip-text {
  flex: 1;
  font-size: var(--font-base);
  color: var(--text-primary);
  line-height: 1.7;
}

.rs-cta-section {
  margin-top: 48rpx;
  text-align: center;
}

.rs-cta-hint {
  display: block;
  font-size: var(--font-sm);
  color: var(--text-secondary);
  line-height: 1.7;
  margin-bottom: 24rpx;
  padding: 0 16rpx;
}

.rs-cta-btn {
  display: inline-block;
  padding: 22rpx 64rpx;
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-dark));
  border-radius: var(--radius-full);
  box-shadow: 0 6px 20px rgba(255, 107, 91, 0.35);
  transition: all 0.15s;
}

.rs-cta-btn:active {
  transform: scale(0.97);
}

.rs-cta-btn text {
  color: #FFFFFF;
  font-size: var(--font-base);
  font-weight: 600;
}

.rs-cta-btn--ghost {
  margin-top: 20rpx;
  background: transparent;
  border: 2rpx solid var(--color-primary-200);
  box-shadow: none;
}

.rs-cta-btn--ghost text {
  color: var(--color-primary-dark);
}

.rs-share-btn {
  display: inline-block;
  width: auto;
  margin-top: 20rpx;
  padding: 20rpx 64rpx;
  border-radius: var(--radius-full);
  font-size: var(--font-base);
  font-weight: 600;
  line-height: 1.4;
  transition: all 0.15s;
}

.rs-share-btn::after {
  border: none;
}

.rs-share-btn:active {
  transform: scale(0.97);
}

.rs-share-btn--secondary {
  background: transparent;
  border: 2rpx solid var(--color-primary);
  color: var(--color-primary-dark);
}

.rs-share-btn--primary {
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-dark));
  border: none;
  color: #FFFFFF;
  box-shadow: 0 6px 20px rgba(255, 107, 91, 0.35);
}

.rs-retest {
  display: block;
  margin-top: 28rpx;
  font-size: var(--font-sm);
  color: var(--text-tertiary);
  text-decoration: underline;
}

.rs-disclaimer {
  display: block;
  margin-top: 48rpx;
  font-size: var(--font-xs, 20rpx);
  color: var(--text-tertiary);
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
  color: var(--text-tertiary);
}
</style>
