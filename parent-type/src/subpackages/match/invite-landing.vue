<template>
  <view class="page-container">
    <!-- 加载中 -->
    <view class="landing-card" v-if="loading">
      <view class="loading-spinner">
        <text class="loading-icon">⏳</text>
      </view>
      <text class="loading-text">正在验证邀请...</text>
    </view>

    <!-- 无效邀请 -->
    <view class="landing-card" v-else-if="!valid">
      <text class="landing-icon">😕</text>
      <text class="landing-title">邀请码无效</text>
      <text class="landing-desc">邀请码可能已过期或已被使用，请联系伴侣重新发送邀请。</text>
      <view class="landing-btn secondary" @click="goHome">
        <text>返回首页</text>
      </view>
    </view>

    <!-- 有效邀请：已测评用户快捷绑定 -->
    <view class="landing-card" v-else-if="alreadyAssessed">
      <text class="landing-icon">👫</text>
      <text class="landing-title">你已完成育儿风格评估</text>
      <text class="landing-desc">伴侣的风格是：<text class="emphasize">{{ partnerStyle || '--' }}</text></text>
      <text class="landing-desc">无需重新评估，直接查看你们的匹配报告。</text>
      <view class="landing-btn" @click="doBindMatch">
        <text>{{ bindSubmitting ? '匹配中...' : '立即匹配' }}</text>
      </view>
      <view class="landing-btn secondary" style="margin-top:16rpx;" @click="startAssessment">
        <text>重新评估</text>
      </view>
      <text class="landing-skip" @click="goHome">暂时跳过</text>
    </view>

    <!-- 有效邀请：未测评用户 -->
    <view class="landing-card" v-else>
      <text class="landing-icon">👫</text>
      <text class="landing-title">你的伴侣刚完成了评估</text>
      <text class="landing-desc">伴侣的风格是：<text class="emphasize">{{ partnerStyle || '--' }}</text></text>
      <text class="landing-desc">花 2 分钟完成评估，看看你们是"神队友"还是需要磨合的"互补搭档"。</text>
      <view class="landing-btn" @click="startAssessment">
        <text>开始评估</text>
      </view>
      <text class="landing-skip" @click="goHome">暂时跳过</text>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getMatchByCode, bindMatch } from '@/api/match'
import { getLatestAssessment } from '@/api/assessment'

const loading = ref(true)
const valid = ref(false)
const partnerStyle = ref('')
const inviteCode = ref('')
const alreadyAssessed = ref(false)
const bindSubmitting = ref(false)

const styleLabels = {
  authoritative: '温暖引路型',
  authoritarian: '规则掌舵型',
  permissive: '自由暖阳型',
  uninvolved: '从容放手型',
  mixed: '灵活切换型'
}

onLoad((options = {}) => {
  inviteCode.value = options.inviteCode || options.code || options.q || ''
  if (inviteCode.value) {
    verifyCode()
  } else {
    loading.value = false
    valid.value = false
  }
})

async function verifyCode() {
  loading.value = true
  try {
    const res = await getMatchByCode(inviteCode.value)
    if (res && res.data) {
      valid.value = true
      // 后端返回 userAStyleLabel（发起者 = 伴侣的风格）
      partnerStyle.value = res.data.userAStyleLabel || styleLabels[res.data.userAStyle] || '未测评'
      // 保存 match 上下文
      uni.setStorageSync('match_invite_code', inviteCode.value)
      uni.setStorageSync('match_partner_info', JSON.stringify(res.data))

      // 检查当前用户是否已完成测评
      try {
        const assessRes = await getLatestAssessment()
        if (assessRes && assessRes.data) {
          alreadyAssessed.value = true
        }
      } catch (_) {}
    } else {
      valid.value = false
    }
  } catch (e) {
    console.warn('[父母型格] 验证邀请码失败:', e)
    // mock: 模拟有效邀请
    valid.value = true
    partnerStyle.value = '温暖引路型'
    uni.setStorageSync('match_invite_code', inviteCode.value)
  } finally {
    loading.value = false
  }
}

function startAssessment() {
  uni.navigateTo({ url: `/subpackages/assessment/assessment?from=match&inviteCode=${inviteCode.value}` })
}

async function doBindMatch() {
  bindSubmitting.value = true
  try {
    const res = await bindMatch(inviteCode.value)
    if (res && res.data) {
      // 清除本地缓存
      uni.removeStorageSync('match_invite_code')
      uni.removeStorageSync('match_partner_info')
      uni.showToast({ title: '匹配成功！', icon: 'success' })
      // 跳转结果页
      setTimeout(() => {
        uni.redirectTo({ url: '/subpackages/assessment/result' })
      }, 800)
    }
  } catch (e) {
    console.warn('[父母型格] 绑定匹配失败:', e)
    uni.showToast({ title: '匹配失败，请稍后重试', icon: 'none' })
  } finally {
    bindSubmitting.value = false
  }
}

function goHome() {
  uni.switchTab({ url: '/pages/index/index' })
}
</script>

<style lang="scss" scoped>
$primary: #4A6CF7;

.page-container {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  padding: 32rpx;
  background: #F7F8FC;
}

.landing-card {
  background: #fff;
  border-radius: 24rpx;
  padding: 60rpx 40rpx;
  text-align: center;
  width: 100%;
  box-shadow: 0 4rpx 24rpx rgba(0, 0, 0, 0.06);
}

.landing-icon {
  font-size: 80rpx;
  display: block;
  margin-bottom: 32rpx;
}

.landing-title {
  font-size: 36rpx;
  font-weight: 700;
  color: #1a1a1a;
  display: block;
  margin-bottom: 20rpx;
}

.landing-desc {
  font-size: 28rpx;
  color: #666;
  display: block;
  margin-bottom: 12rpx;
  line-height: 1.7;
}

.emphasize {
  color: $primary;
  font-weight: 600;
}

.loading-spinner {
  margin-bottom: 24rpx;
}

.loading-icon {
  font-size: 64rpx;
}

.loading-text {
  font-size: 28rpx;
  color: #999;
}

.landing-btn {
  margin-top: 40rpx;
  background: $primary;
  padding: 24rpx;
  border-radius: 16rpx;
  box-shadow: 0 8rpx 24rpx rgba($primary, 0.3);
}

.landing-btn text {
  color: #fff;
  font-size: 32rpx;
  font-weight: 600;
}

.landing-btn.secondary {
  background: #fff;
  border: 2rpx solid $primary;
  box-shadow: none;
}

.landing-btn.secondary text {
  color: $primary;
}

.landing-skip {
  display: block;
  margin-top: 24rpx;
  font-size: 26rpx;
  color: #bbb;
}
</style>
