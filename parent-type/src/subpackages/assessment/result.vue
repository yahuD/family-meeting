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
        <!-- 主 CTA：场景教练 -->
        <view class="rs-cta-btn rs-cta-primary" @click="goToSceneCoach">
          <text>试试你的风格在真实场景中表现如何 →</text>
        </view>
        <!-- 次 CTA：邀请伴侣 -->
        <view class="rs-cta-btn rs-cta-partner" @click="invitePartner">
          <text>👫 邀请伴侣测一测</text>
        </view>
        <button class="rs-share-btn rs-share-btn--secondary" open-type="share">
          分享给好友，一起测一测
        </button>
        <text class="rs-retest" @click="retest">重新测一测</text>

        <!-- 反向引流：父母型格 → 家晤 -->
        <view class="rs-crosslink" v-if="!isFirstAssessment" @click="openFamilyMeeting">
          <text class="rs-crosslink-text">基于你的风格，获得每日育儿建议 →</text>
        </view>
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
import { getLatestAssessment } from '@/api/assessment'
import { generateMatchCode } from '@/api/match'
import { styleCards, DISCLAIMER, CTA_TEXT } from './data/parenting-style'

const result = ref(null)
const disclaimer = DISCLAIMER
const ctaText = CTA_TEXT
const isFirstAssessment = ref(true)
const FAMILY_MEETING_APPID = 'wx55340aa5e9d3729c'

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
    isFirstAssessment.value = !data.assessmentCount || data.assessmentCount <= 1
    if (data.primaryLabel) {
      uni.setStorageSync('assessment_primary_label', data.primaryLabel)
    }
  } catch (e) {
    uni.showToast({ title: '加载失败', icon: 'none' })
  }
}

function goToSceneCoach() {
  uni.switchTab({ url: '/pages/index/index' })
}

function openFamilyMeeting() {
  // #ifdef MP-WEIXIN
  uni.navigateToMiniProgram({
    appId: FAMILY_MEETING_APPID,
    path: '/pages/chat/chat',
    fail: (err) => {
      console.error('[父母型格] 跳转家晤失败:', err)
    }
  })
  // #endif
}

async function invitePartner() {
  try {
    const res = await generateMatchCode()
    const code = res.data?.code || res.code || ''
    uni.setStorageSync('partner_invited', true)
    // 复制邀请码到剪贴板
    uni.setClipboardData({
      data: code,
      success: () => {
        uni.showModal({
          title: '邀请码已生成',
          content: `邀请码：${code}\n\n已复制到剪贴板，请发送给伴侣。\n伴侣在小程序首页点击"收到伴侣邀请"入口，输入此码即可。`,
          showCancel: false,
          confirmText: '知道了'
        })
      },
      fail: () => {
        uni.showToast({ title: `邀请码：${code}`, icon: 'none', duration: 3000 })
      }
    })
  } catch (e) {
    console.warn('[父母型格] 生成邀请码失败:', e)
    uni.showToast({ title: '生成邀请码失败，请重试', icon: 'none' })
  }
}

function retest() {
  uni.redirectTo({ url: '/subpackages/assessment/assessment' })
}

function goBackHome() {
  uni.switchTab({ url: '/pages/index/index' })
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
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20rpx;
}

.rs-cta-hint {
  display: block;
  font-size: var(--font-sm);
  color: var(--text-secondary);
  line-height: 1.7;
  margin-bottom: 24rpx;
  padding: 0 16rpx;
  width: 100%;
}

.rs-cta-btn {
  display: block;
  width: 100%;
  padding: 22rpx 48rpx;
  border-radius: var(--radius-full);
  transition: all 0.15s;
  text-align: center;
}

.rs-cta-btn:active {
  transform: scale(0.97);
}

.rs-cta-btn text {
  font-size: var(--font-base);
  font-weight: 600;
}

.rs-cta-primary {
  background: linear-gradient(135deg, #4A6CF7, #6B8AFF);
  box-shadow: 0 6px 20px rgba(74, 108, 247, 0.35);
}

.rs-cta-primary text {
  color: #FFFFFF;
}

.rs-cta-partner {
  background: transparent;
  border: 2rpx solid #4A6CF7;
  box-shadow: none;
}

.rs-cta-partner text {
  color: #4A6CF7;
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
  border: 2rpx solid #4A6CF7;
  color: #4A6CF7;
}

.rs-share-btn--primary {
  background: linear-gradient(135deg, #4A6CF7, #6B8AFF);
  border: none;
  color: #FFFFFF;
  box-shadow: 0 6px 20px rgba(74, 108, 247, 0.35);
}

.rs-retest {
  display: block;
  margin-top: 28rpx;
  font-size: var(--font-sm);
  color: var(--text-tertiary);
  text-decoration: underline;
}

.rs-crosslink {
  margin-top: 24rpx;
  padding: 16rpx 24rpx;
  background: linear-gradient(135deg, #F8FAFF, #F0F3FF);
  border-radius: 12rpx;
  text-align: center;
}

.rs-crosslink-text {
  font-size: 26rpx;
  color: #4A6CF7;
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
