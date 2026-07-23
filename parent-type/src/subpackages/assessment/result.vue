<template>
  <view class="rs-page">
    <scroll-view v-if="result" class="rs-content" scroll-y>
      <!-- 主型大卡 -->
      <view class="rs-main-card">
        <view class="rs-icon-box">
          <AppIcon name="check-circle" :size="48" color="#e07b5a" />
        </view>
        <text class="rs-label">{{ primaryCard.label }}</text>
        <text class="rs-tagline">{{ primaryCard.tagline }}</text>
        <text class="rs-desc">{{ primaryCard.description }}</text>
      </view>

      <view v-if="secondaryCard" class="rs-secondary-row">
        <text class="rs-secondary-text">你身上还有几分「{{ secondaryCard.label }}」的影子</text>
      </view>

      <view class="rs-section">
        <text class="rs-section-label">可以试试的沟通方式</text>
        <view v-for="(tip, i) in primaryCard.tips" :key="i" class="rs-tip">
          <text class="rs-tip-num">{{ i + 1 }}</text>
          <text class="rs-tip-text">{{ tip }}</text>
        </view>
      </view>

      <view class="rs-cta-section">
        <text class="rs-cta-hint">{{ ctaText }}</text>
        <view class="btn-primary rs-cta-btn" @click="goToSceneCoach"><text>试试你的风格在真实场景中表现如何</text></view>
        <view class="btn-outline rs-cta-btn" @click="invitePartner"><text>邀请伴侣测一测</text></view>
        <button class="rs-share-btn" open-type="share">分享给好友，一起测一测</button>
        <text class="rs-retest" @click="retest">重新测一测</text>
        <view class="rs-crosslink" v-if="!isFirstAssessment" @click="openFamilyMeeting">
          <text class="rs-crosslink-text">基于你的风格，获得每日育儿建议</text>
        </view>
      </view>

      <text class="rs-disclaimer">{{ disclaimer }}</text>
      <view class="rs-bottom-space" />
    </scroll-view>

    <view v-else class="rs-loading"><text>加载中...</text></view>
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
.rs-page { display: flex; flex-direction: column; height: 100vh; background: $bg; }
.rs-content { flex: 1; padding: 44rpx 32rpx; box-sizing: border-box; }

// ── 主型大卡 ──
.rs-main-card { background: $surface; border: 1px solid $border-soft; border-radius: 28rpx; padding: 52rpx 36rpx; text-align: center; box-shadow: 0 4px 16px rgba(45,36,32,0.05); }
.rs-icon-box { width: 104rpx; height: 104rpx; border-radius: 28rpx; background: $accent-soft; display: flex; align-items: center; justify-content: center; margin: 0 auto 24rpx; }
.rs-label { display: block; font-size: 48rpx; font-weight: 700; color: $fg; letter-spacing: -0.025em; margin-bottom: 14rpx; }
.rs-tagline { display: block; font-size: 28rpx; color: $accent; font-weight: 600; margin-bottom: 28rpx; }
.rs-desc { display: block; font-size: 28rpx; color: $muted; line-height: 1.8; text-align: left; }

// ── 副型 ──
.rs-secondary-row { margin-top: 22rpx; padding: 20rpx 24rpx; background: $accent-soft; border-radius: 16rpx; text-align: center; }
.rs-secondary-text { font-size: 24rpx; color: $accent; font-weight: 550; letter-spacing: 0.01em; }

// ── 沟通建议 ──
.rs-section { margin-top: 44rpx; }
.rs-section-label { font-size: 24rpx; font-weight: 700; color: $muted; letter-spacing: 0.02em; margin-bottom: 20rpx; display: block; }
.rs-tip { display: flex; align-items: flex-start; gap: 18rpx; padding: 24rpx 26rpx; background: $surface; border: 1px solid $border-soft; border-radius: 20rpx; margin-bottom: 16rpx; box-shadow: 0 2px 8px rgba(45,36,32,0.03); }
.rs-tip-num { flex-shrink: 0; width: 40rpx; height: 40rpx; line-height: 40rpx; text-align: center; border-radius: 14rpx; background: $accent-soft; color: $accent; font-size: 22rpx; font-weight: 700; }
.rs-tip-text { flex: 1; font-size: 28rpx; color: $fg; line-height: 1.7; }

// ── CTA ──
.rs-cta-section { margin-top: 52rpx; text-align: center; display: flex; flex-direction: column; align-items: center; gap: 22rpx; }
.rs-cta-hint { display: block; font-size: 24rpx; color: $muted; letter-spacing: 0.01em; line-height: 1.7; padding: 0 16rpx; width: 100%; }
.rs-cta-btn { width: 100%; padding: 24rpx 48rpx; &:active { transform: scale(0.97); } text { font-size: 28rpx; font-weight: 600; letter-spacing: 0.02em; } }
.rs-share-btn { display: inline-block; width: auto; margin-top: 8rpx; padding: 22rpx 64rpx; border-radius: 48rpx; font-size: 28rpx; font-weight: 550; letter-spacing: 0.02em; background: $surface; border: 1.5px solid $border; color: $fg; line-height: 1.4; transition: all 0.15s; &::after { border: none; } &:active { transform: scale(0.97); background: $bg; } }
.rs-retest { display: block; margin-top: 32rpx; font-size: 24rpx; color: $muted; letter-spacing: 0.01em; }
.rs-crosslink { margin-top: 24rpx; padding: 28rpx; background: $accent-soft; border-radius: 20rpx; text-align: center; width: 100%; }
.rs-crosslink-text { font-size: 26rpx; color: $accent; font-weight: 550; letter-spacing: 0.02em; }
.rs-disclaimer { display: block; margin-top: 52rpx; font-size: 22rpx; color: $muted; letter-spacing: 0.01em; line-height: 1.6; text-align: center; padding: 0 16rpx; }
.rs-bottom-space { height: 80rpx; }
.rs-loading { flex: 1; display: flex; align-items: center; justify-content: center; color: $muted; font-size: 28rpx; }
</style>
