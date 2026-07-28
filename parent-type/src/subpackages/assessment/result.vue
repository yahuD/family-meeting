<template>
  <view class="rs-page">
    <scroll-view v-if="result" class="rs-content" scroll-y>
      <!-- 主型大卡 — 彩色铅笔涂抹感 -->
      <view class="rs-main-card" :class="'style-' + (result.primaryStyle || 'mixed')">
        <view class="rs-icon-box">
          <AppIcon name="check-circle" :size="48" color="#E8815A" />
        </view>
        <text class="rs-label">{{ primaryCard.label }}</text>
        <text class="rs-tagline">{{ primaryCard.tagline }}</text>
        <text class="rs-desc">{{ primaryCard.description }}</text>
      </view>

      <view v-if="secondaryCard" class="rs-secondary-row">
        <AppIcon name="sparkle" :size="16" color="#E8815A" />
        <text class="rs-secondary-text">你身上还有几分「{{ secondaryCard.label }}」的影子</text>
      </view>

      <view class="rs-section">
        <text class="rs-section-label">
          <AppIcon name="pencil-doodle" :size="16" color="#8B7D6E" />
          可以试试的沟通方式
        </text>
        <view v-for="(tip, i) in primaryCard.tips" :key="i" class="rs-tip" :class="`tip-accent-${i % 4}`">
          <text class="rs-tip-num">{{ i + 1 }}</text>
          <text class="rs-tip-text">{{ tip }}</text>
        </view>
      </view>

      <view class="rs-cta-section">
        <text class="rs-cta-hint">{{ ctaText }}</text>
        <view class="btn-primary rs-cta-btn" @click="goToSceneCoach">
          <AppIcon name="sparkle" :size="18" color="#fff" />
          <text>试试你的风格在真实场景中表现如何</text>
        </view>
        <view class="btn-outline rs-cta-btn" @click="invitePartner">
          <AppIcon name="heart-doodle" :size="18" color="#E8815A" />
          <text>邀请伴侣测一测</text>
        </view>
        <button class="rs-share-btn" open-type="share">
          <AppIcon name="star-outline" :size="16" color="#8B7D6E" />
          分享给好友，一起测一测
        </button>
        <text class="rs-retest" @click="retest">重新测一测</text>
        <view class="rs-crosslink" v-if="!isFirstAssessment" @click="openFamilyMeeting">
          <AppIcon name="chat-bubble-doodle" :size="18" color="#E8815A" />
          <text class="rs-crosslink-text">基于你的风格，获得每日育儿建议</text>
        </view>
      </view>

      <text class="rs-disclaimer">{{ disclaimer }}</text>
      <view class="rs-bottom-space" />
    </scroll-view>

    <view v-else class="rs-loading">
      <view class="loading-dots">
        <view class="dot dot-peach"></view>
        <view class="dot dot-mint"></view>
        <view class="dot dot-lavender"></view>
      </view>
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
import AppIcon from '@/components/app-icon/app-icon.vue'

const result = ref(null)
const disclaimer = DISCLAIMER
const ctaText = CTA_TEXT
const isFirstAssessment = ref(true)
const FAMILY_MEETING_APPID = 'wx55340aa5e9d3729c'

const primaryCard = computed(() => { if (!result.value) return styleCards.mixed; return styleCards[result.value.primaryStyle] || styleCards.mixed })
const secondaryCard = computed(() => { if (!result.value || !result.value.secondaryStyle) return null; return styleCards[result.value.secondaryStyle] || null })

onLoad(() => { loadResult() })

async function loadResult() { try { const res = await getLatestAssessment(); const data = res && res.data; if (!data) { uni.redirectTo({ url: '/subpackages/assessment/assessment' }); return }; result.value = data; isFirstAssessment.value = !data.assessmentCount || data.assessmentCount <= 1; if (data.primaryLabel) uni.setStorageSync('assessment_primary_label', data.primaryLabel) } catch (e) { uni.showToast({ title: '加载失败', icon: 'none' }) } }
function goToSceneCoach() { uni.switchTab({ url: '/pages/index/index' }) }
function openFamilyMeeting() { uni.navigateToMiniProgram({ appId: FAMILY_MEETING_APPID, path: '/pages/chat/chat', fail: (err) => { console.error('[父母型格] 跳转家晤失败:', err) } }) }
async function invitePartner() { try { const res = await generateMatchCode(); const code = (res && res.data && res.data.inviteCode) || ''; if (!code) throw new Error('未获取到邀请码'); uni.setStorageSync('partner_invited', true); uni.setClipboardData({ data: code, success: () => { uni.showModal({ title: '邀请码已生成', content: `邀请码：${code}\n\n已复制到剪贴板，请发送给伴侣。\n伴侣在小程序首页点击"收到伴侣邀请"入口，输入此码即可。`, showCancel: false, confirmText: '知道了' }) }, fail: () => { uni.showToast({ title: `邀请码：${code}，请截图保存`, icon: 'none', duration: 5000 }) } }) } catch (e) { console.warn('[父母型格] 生成邀请码失败:', e); uni.showToast({ title: '生成邀请码失败，请稍后重试', icon: 'none' }) } }
function retest() { uni.redirectTo({ url: '/subpackages/assessment/assessment' }) }
onShareAppMessage(() => ({ title: result.value && result.value.primaryLabel ? `我发现自己的育儿风格是「${result.value.primaryLabel}」，你也来试试` : '2 分钟测一测你的育儿风格，让 AI 的建议更懂你', path: '/subpackages/assessment/assessment?from=share' }))
</script>

<style lang="scss" scoped>
.rs-page { display: flex; flex-direction: column; height: 100vh; background: transparent; }
.rs-content { flex: 1; padding: 44rpx 32rpx; box-sizing: border-box; }

/* ── 主型大卡 — 彩色风格涂抹 ── */
.rs-main-card {
  background: $surface;
  border: var(--border-doodle);
  border-radius: var(--radius-sketchy-lg);
  padding: 52rpx 36rpx;
  text-align: center;
  box-shadow: var(--shadow-doodle-md);
  transform: rotate(-0.4deg);
  position: relative;
  overflow: hidden;

  &::after {
    content: '';
    position: absolute;
    top: -20rpx;
    right: -20rpx;
    width: 120rpx;
    height: 120rpx;
    border-radius: 50%;
    opacity: 0.08;
  }

  &.style-authoritative::after { background: $crayon-peach; }
  &.style-authoritarian::after { background: $crayon-lavender; }
  &.style-permissive::after { background: $crayon-butter; }
  &.style-uninvolved::after { background: $crayon-mint; }
  &.style-mixed::after { background: $crayon-sky; }
}
.rs-icon-box {
  width: 104rpx; height: 104rpx;
  border-radius: var(--radius-sketchy-lg);
  background: $accent-soft;
  border: var(--border-doodle-dashed);
  display: flex; align-items: center; justify-content: center;
  margin: 0 auto 24rpx;
  transform: rotate(-2deg);
}
.rs-label { display: block; font-size: 48rpx; font-weight: 700; color: $fg; letter-spacing: -0.025em; margin-bottom: 14rpx; }
.rs-tagline { display: block; font-size: 28rpx; color: $accent; font-weight: 600; margin-bottom: 28rpx; }
.rs-desc { display: block; font-size: 28rpx; color: $muted; line-height: 1.8; text-align: left; }

/* ── 副型 ── */
.rs-secondary-row {
  margin-top: 22rpx;
  padding: 20rpx 24rpx;
  background: $accent-soft;
  border-radius: var(--radius-sketchy-sm);
  border: 1.5rpx dashed $accent;
  text-align: center;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  transform: rotate(0.3deg);
}
.rs-secondary-text { font-size: 24rpx; color: $accent; font-weight: 550; letter-spacing: 0.01em; }

/* ── 沟通建议 ── */
.rs-section { margin-top: 44rpx; }
.rs-section-label {
  font-size: 24rpx; font-weight: 700; color: $muted;
  letter-spacing: var(--tracking-normal);
  margin-bottom: 20rpx;
  display: flex;
  align-items: center;
  gap: 6rpx;
}
.rs-tip {
  display: flex; align-items: flex-start; gap: 18rpx;
  padding: 24rpx 26rpx;
  background: $surface;
  border: var(--border-doodle-light);
  border-radius: var(--radius-sketchy-md);
  margin-bottom: 16rpx;
  box-shadow: var(--shadow-doodle-xs);
}
.tip-accent-0 { border-left: 4rpx solid $crayon-peach; }
.tip-accent-1 { border-left: 4rpx solid $crayon-mint; }
.tip-accent-2 { border-left: 4rpx solid $crayon-lavender; }
.tip-accent-3 { border-left: 4rpx solid $crayon-butter; }
.rs-tip-num {
  flex-shrink: 0; width: 40rpx; height: 40rpx; line-height: 40rpx; text-align: center;
  border-radius: 50%;
  font-size: 22rpx; font-weight: 700;
}
.tip-accent-0 .rs-tip-num { background: $crayon-peach-soft; color: $crayon-peach; }
.tip-accent-1 .rs-tip-num { background: $crayon-mint-soft; color: $crayon-mint; }
.tip-accent-2 .rs-tip-num { background: $crayon-lavender-soft; color: $crayon-lavender; }
.tip-accent-3 .rs-tip-num { background: $crayon-butter-soft; color: $crayon-warning-deep; }
.rs-tip-text { flex: 1; font-size: 28rpx; color: $fg; line-height: 1.7; }

/* ── CTA ── */
.rs-cta-section { margin-top: 52rpx; text-align: center; display: flex; flex-direction: column; align-items: center; gap: 22rpx; }
.rs-cta-hint { display: block; font-size: 24rpx; color: $muted; letter-spacing: 0.01em; line-height: 1.7; padding: 0 16rpx; width: 100%; }
.rs-cta-btn { width: 100%; padding: 24rpx 48rpx; gap: 8rpx; &:active { transform: scale(0.97); } text { font-size: 28rpx; font-weight: 600; letter-spacing: var(--tracking-normal); } }
.rs-share-btn {
  display: inline-flex; align-items: center; gap: 6rpx;
  width: auto; margin-top: 8rpx;
  padding: 22rpx 64rpx;
  border-radius: var(--radius-btn-outline);
  font-size: 28rpx; font-weight: 550; letter-spacing: var(--tracking-normal);
  background: $surface; border: var(--border-doodle-dashed); color: $fg;
  line-height: 1.4; transition: all var(--duration-fast);

  &::after { border: none; }
  &:active { transform: scale(0.97); background: $bg; }
}
.rs-retest { display: block; margin-top: 32rpx; font-size: 24rpx; color: $muted; letter-spacing: 0.01em; }
.rs-crosslink {
  margin-top: 24rpx; padding: 28rpx;
  background: $accent-soft;
  border: 1.5rpx dashed $accent;
  border-radius: var(--radius-sketchy-md);
  text-align: center; width: 100%;
  display: flex; align-items: center; justify-content: center; gap: 8rpx;
}
.rs-crosslink-text { font-size: 26rpx; color: $accent; font-weight: 550; letter-spacing: var(--tracking-normal); }
.rs-disclaimer { display: block; margin-top: 52rpx; font-size: 22rpx; color: $muted; letter-spacing: 0.01em; line-height: 1.6; text-align: center; padding: 0 16rpx; }
.rs-bottom-space { height: 80rpx; }

/* ── 加载 ── */
.rs-loading { flex: 1; display: flex; flex-direction: column; align-items: center; justify-content: center; color: $muted; font-size: 28rpx; gap: 16rpx; }
.loading-dots { display: flex; gap: 12rpx; }
.loading-dots .dot { width: 16rpx; height: 16rpx; border-radius: 55% 45% 60% 40%; animation: dotBounce 1.4s ease-in-out infinite; }
.dot-peach { background: $crayon-peach; }
.dot-mint { background: $crayon-mint; animation-delay: 0.15s; }
.dot-lavender { background: $crayon-lavender; animation-delay: 0.3s; }
</style>
