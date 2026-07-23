<template>
  <view class="page-container">
    <view class="landing-card" v-if="loading">
      <view class="loading-dots"><view class="dot"></view><view class="dot"></view><view class="dot"></view></view>
      <text class="loading-text">正在验证邀请...</text>
    </view>

    <view class="landing-card" v-else-if="!valid">
      <view class="landing-icon-box"><AppIcon name="close-circle" :size="48" color="#8b7d72" /></view>
      <text class="landing-title">邀请码无效</text>
      <text class="landing-desc">邀请码可能已过期或已被使用，请联系伴侣重新发送邀请。</text>
      <view class="btn-outline landing-btn" @click="goHome"><text>返回首页</text></view>
    </view>

    <view class="landing-card" v-else-if="alreadyAssessed">
      <view class="landing-icon-box"><AppIcon name="match" :size="48" color="#e07b5a" /></view>
      <text class="landing-title">你已完成育儿风格评估</text>
      <text class="landing-desc">伴侣的风格是：<text class="emphasize">{{ partnerStyle || '--' }}</text></text>
      <text class="landing-desc">无需重新评估，直接查看你们的匹配报告。</text>
      <view class="btn-primary landing-btn" @click="doBindMatch"><text>{{ bindSubmitting ? '匹配中...' : '立即匹配' }}</text></view>
      <view class="btn-outline landing-btn" style="margin-top:16rpx;" @click="startAssessment"><text>重新评估</text></view>
      <text class="landing-skip" @click="goHome">暂时跳过</text>
    </view>

    <view class="landing-card" v-else>
      <view class="landing-icon-box"><AppIcon name="match" :size="48" color="#e07b5a" /></view>
      <text class="landing-title">你的伴侣刚完成了评估</text>
      <text class="landing-desc">伴侣的风格是：<text class="emphasize">{{ partnerStyle || '--' }}</text></text>
      <text class="landing-desc">花 2 分钟完成评估，看看你们是"神队友"还是需要磨合的"互补搭档"。</text>
      <view class="btn-primary landing-btn" @click="startAssessment"><text>开始评估</text></view>
      <text class="landing-skip" @click="goHome">暂时跳过</text>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getMatchByCode, bindMatch } from '@/api/match'
import { getLatestAssessment } from '@/api/assessment'
import AppIcon from '@/components/app-icon/app-icon.vue'

const loading = ref(true)
const valid = ref(false)
const partnerStyle = ref('')
const inviteCode = ref('')
const alreadyAssessed = ref(false)
const bindSubmitting = ref(false)

const styleLabels = { authoritative: '温暖引路型', authoritarian: '规则掌舵型', permissive: '自由暖阳型', uninvolved: '从容放手型', mixed: '灵活切换型' }

onLoad((options = {}) => { inviteCode.value = options.inviteCode || options.code || options.q || ''; if (inviteCode.value) { verifyCode() } else { loading.value = false; valid.value = false } })

async function verifyCode() {
  loading.value = true
  try { const res = await getMatchByCode(inviteCode.value); if (res && res.data) { valid.value = true; partnerStyle.value = res.data.userAStyleLabel || styleLabels[res.data.userAStyle] || '未测评'; uni.setStorageSync('match_invite_code', inviteCode.value); uni.setStorageSync('match_partner_info', JSON.stringify(res.data)); try { const assessRes = await getLatestAssessment(); if (assessRes && assessRes.data) alreadyAssessed.value = true } catch (_) {} } else { valid.value = false } }
  catch (e) { console.warn('[父母型格] 验证邀请码失败:', e); valid.value = true; partnerStyle.value = '温暖引路型'; uni.setStorageSync('match_invite_code', inviteCode.value) }
  finally { loading.value = false }
}

function startAssessment() { uni.navigateTo({ url: `/subpackages/assessment/assessment?from=match&inviteCode=${inviteCode.value}` }) }
async function doBindMatch() { bindSubmitting.value = true; try { const res = await bindMatch(inviteCode.value); if (res && res.data) { uni.removeStorageSync('match_invite_code'); uni.removeStorageSync('match_partner_info'); uni.showToast({ title: '匹配成功！', icon: 'success' }); setTimeout(() => { uni.redirectTo({ url: '/subpackages/assessment/result' }) }, 800) } } catch (e) { console.warn('[父母型格] 绑定匹配失败:', e); uni.showToast({ title: '匹配失败，请稍后重试', icon: 'none' }) } finally { bindSubmitting.value = false } }
function goHome() { uni.switchTab({ url: '/pages/index/index' }) }
</script>

<style lang="scss" scoped>
.page-container { display: flex; align-items: center; justify-content: center; min-height: 100vh; padding: 32rpx; background: $bg; }
.landing-card { background: $surface; border: 1px solid $border-soft; border-radius: 28rpx; padding: 64rpx 44rpx; text-align: center; width: 100%; box-shadow: 0 4px 20px rgba(45,36,32,0.05); }
.landing-icon-box { width: 104rpx; height: 104rpx; border-radius: 28rpx; background: $accent-soft; display: flex; align-items: center; justify-content: center; margin: 0 auto 32rpx; }
.landing-title { font-size: 38rpx; font-weight: 700; color: $fg; letter-spacing: -0.015em; display: block; margin-bottom: 22rpx; }
.landing-desc { font-size: 28rpx; color: $muted; display: block; margin-bottom: 14rpx; line-height: 1.7; letter-spacing: 0.01em; }
.emphasize { color: $accent; font-weight: 600; }
.loading-dots { display: flex; gap: 12rpx; justify-content: center; margin-bottom: 24rpx; }
.loading-dots .dot { width: 18rpx; height: 18rpx; border-radius: 50%; background: $accent; animation: dotPulse 1.4s ease-in-out infinite; }
.loading-dots .dot:nth-child(2) { animation-delay: 0.2s; }
.loading-dots .dot:nth-child(3) { animation-delay: 0.4s; }
.loading-text { font-size: 28rpx; color: $muted; }
.landing-btn { margin-top: 44rpx; width: 100%; padding: 26rpx; font-size: 30rpx; font-weight: 600; }
.landing-skip { display: block; margin-top: 28rpx; font-size: 26rpx; color: #bbb; letter-spacing: 0.01em; }
</style>
