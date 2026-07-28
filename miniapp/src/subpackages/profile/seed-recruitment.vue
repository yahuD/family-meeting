<template>
  <view class="seed-page">
    <scroll-view class="seed-content" scroll-y>
      <!-- 头部说明区 -->
      <view class="seed-intro fm-fade-in">
        <view class="seed-intro-deco">
          <app-icon name="sparkle" :size="32" color="#F0D875" />
        </view>
        <view class="seed-icon-wrap">
          <app-icon name="moment-flower" :size="72" color="#7EB8A0" />
        </view>
        <text class="seed-title">成为种子用户</text>
        <text class="seed-desc">和我们一起打磨这款产品，你的每一条反馈都会影响产品方向</text>
        <view class="seed-squiggle">
          <app-icon name="squiggle-divider" width="560" :height="18" color="rgba(196, 168, 130, 0.5)" />
        </view>
      </view>

      <!-- 权益卡片 -->
      <view class="benefits-card fm-fade-in">
        <view class="benefits-title-row">
          <app-icon name="sparkle" :size="28" color="#D49A4F" />
          <text class="benefits-title">种子用户权益</text>
        </view>
        <view class="benefit-item">
          <view class="benefit-icon-wrap peach-bg">
            <app-icon name="chat-heart" :size="32" color="#E8815A" />
          </view>
          <view class="benefit-texts">
            <text class="benefit-label">无限畅聊</text>
            <text class="benefit-desc">不受每日对话次数限制，随时和 AI 探讨育儿问题</text>
          </view>
        </view>
        <view class="benefit-item">
          <view class="benefit-icon-wrap butter-bg">
            <app-icon name="star-outline" :size="32" color="#D49A4F" />
          </view>
          <view class="benefit-texts">
            <text class="benefit-label">身份标识</text>
            <text class="benefit-desc">个人页面展示种子用户专属徽章</text>
          </view>
        </view>
      </view>

      <!-- 已申请状态 -->
      <view class="status-card fm-fade-in" v-if="seedStatus" :class="statusClass">
        <view class="status-row">
          <view class="status-icon-wrap">
            <app-icon :name="statusIconName" :size="52" :color="statusIconColor" />
          </view>
          <text class="status-text">{{ statusText }}</text>
        </view>
        <text class="status-hint" v-if="seedStatus === 'applied'">审核通常需要 1-2 个工作日，请耐心等待</text>
      </view>

      <!-- 申请表单（未申请时显示） -->
      <view class="form-card fm-fade-in" v-if="!seedStatus">
        <view class="form-title-row">
          <app-icon name="pencil-doodle" :size="28" color="#E8815A" />
          <text class="form-title">加入我们</text>
        </view>
        <textarea
          class="form-textarea"
          v-model="note"
          placeholder="说说为什么想加入？有什么建议？（选填）"
          maxlength="500"
          :auto-height="true"
        />
        <text class="form-hint">申请理由非必填，我们更期待你的参与</text>
        <view class="form-actions">
          <view class="submit-btn fm-btn-primary" @click="handleSubmit">
            <text>提交申请</text>
          </view>
        </view>
      </view>

      <!-- 底部提示 -->
      <view class="footer-tip">
        <text>如有疑问，可通过「我的」→「联系客服」咨询</text>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getSeedStatus, applySeed } from '@/api/recruitment'
import AppIcon from '@/components/app-icon/app-icon.vue'

const note = ref('')
const seedStatus = ref(null)
const seedJoinedAt = ref(null)

const statusIconName = computed(() => {
  const map = {
    applied: 'refresh',
    approved: 'check-circle',
    rejected: 'close-circle'
  }
  return map[seedStatus.value] || 'sparkle'
})

const statusIconColor = computed(() => {
  const map = {
    applied: '#E0A860',
    approved: '#7EB8A0',
    rejected: '#D97676'
  }
  return map[seedStatus.value] || '#E8815A'
})

const statusClass = computed(() => {
  const map = {
    applied: 'status-applied',
    approved: 'status-approved',
    rejected: 'status-rejected'
  }
  return map[seedStatus.value] || ''
})

const statusText = computed(() => {
  const texts = {
    applied: '申请审核中',
    approved: '已通过，你已是种子用户',
    rejected: '申请未通过，感谢你的关注'
  }
  return texts[seedStatus.value] || ''
})

onMounted(async () => {
  try {
    const res = await getSeedStatus()
    if (res && res.data) {
      seedStatus.value = res.data.seedStatus
      seedJoinedAt.value = res.data.seedJoinedAt
    }
  } catch (e) {
    // 未申请时 API 正常返回，静默处理
  }
})

async function handleSubmit() {
  try {
    await applySeed(note.value.trim())
    seedStatus.value = 'applied'
    uni.showToast({ title: '申请已提交', icon: 'success' })
  } catch (e) {
    uni.showToast({ title: e.msg || '提交失败，请稍后重试', icon: 'none' })
  }
}
</script>

<style lang="scss" scoped>
.seed-page {
  min-height: 100vh;
  background: $fm-paper;
}

.seed-content {
  padding: 48rpx 32rpx 80rpx;
}

/* 头部 */
.seed-intro {
  position: relative;
  text-align: center;
  margin-bottom: 40rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.seed-intro-deco {
  position: absolute;
  top: 0;
  right: 40rpx;
  transform: rotate(15deg);
  opacity: 0.9;
}

.seed-icon-wrap {
  width: 132rpx;
  height: 132rpx;
  border-radius: var(--fm-radius-hero);
  background: $fm-mint-soft;
  border: 2rpx dashed $fm-mint;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 20rpx;
  transform: var(--fm-tilt-left);
  box-shadow: var(--fm-shadow-card);
  animation: fmWiggle 4s ease-in-out infinite;
}

.seed-title {
  font-size: 38rpx;
  font-weight: 700;
  color: $fm-mint-deep;
  display: block;
  margin-bottom: 12rpx;
  letter-spacing: var(--fm-tracking-tight);
}

.seed-desc {
  font-size: 26rpx;
  color: $fm-ink-soft;
  line-height: 1.6;
  display: block;
  padding: 0 16rpx;
}

.seed-squiggle {
  margin-top: 24rpx;
  opacity: 0.7;
}

/* 权益卡片 */
.benefits-card {
  background: $fm-butter-soft;
  border-radius: var(--fm-radius-record);
  padding: 32rpx;
  margin-bottom: 24rpx;
  border: 2rpx dashed $fm-butter;
  box-shadow: var(--fm-shadow-card);
}

.benefits-title-row {
  display: flex;
  align-items: center;
  gap: 10rpx;
  margin-bottom: 24rpx;
}

.benefits-title {
  font-size: 30rpx;
  font-weight: 700;
  color: $fm-warning;
  letter-spacing: var(--fm-tracking-tight);
}

.benefit-item {
  display: flex;
  gap: 16rpx;
  align-items: center;
  margin-bottom: 20rpx;

  &:last-child { margin-bottom: 0; }
}

.benefit-icon-wrap {
  width: 64rpx;
  height: 64rpx;
  border-radius: var(--fm-radius-badge);
  background: $fm-card;
  border: 1.5rpx dashed transparent;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  transform: var(--fm-tilt-left);

  &.peach-bg { border-color: $fm-peach; }
  &.butter-bg { border-color: $fm-butter; }
}

.benefit-texts {
  flex: 1;
  min-width: 0;
}

.benefit-label {
  font-size: 28rpx;
  font-weight: 700;
  color: $fm-ink;
  display: block;
  margin-bottom: 4rpx;
}

.benefit-desc {
  font-size: 22rpx;
  color: $fm-ink-soft;
  line-height: 1.5;
}

/* 状态卡片 */
.status-card {
  border-radius: var(--fm-radius-record);
  padding: 48rpx 32rpx;
  margin-bottom: 24rpx;
  box-shadow: var(--fm-shadow-card);
  text-align: center;
  border: 2rpx dashed transparent;

  &.status-applied { background: $fm-butter-soft; border-color: $fm-warning; }
  &.status-approved { background: $fm-mint-soft; border-color: $fm-mint; }
  &.status-rejected { background: $fm-danger-soft; border-color: $fm-danger; }
}

.status-row {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 16rpx;
}

.status-icon-wrap {
  transform: var(--fm-tilt-left);
  animation: fmWiggle 3s ease-in-out infinite;
}

.status-text {
  font-size: 32rpx;
  font-weight: 700;
  color: $fm-ink;
  letter-spacing: var(--fm-tracking-tight);
}

.status-hint {
  font-size: 22rpx;
  color: $fm-ink-soft;
}

/* 表单 */
.form-card {
  background: $fm-card;
  border-radius: var(--fm-radius-record);
  padding: 32rpx;
  margin-bottom: 24rpx;
  border: var(--fm-border-light);
  box-shadow: var(--fm-shadow-card);
}

.form-title-row {
  display: flex;
  align-items: center;
  gap: 10rpx;
  margin-bottom: 20rpx;
}

.form-title {
  font-size: 30rpx;
  font-weight: 700;
  color: $fm-peach;
  letter-spacing: var(--fm-tracking-tight);
}

.form-textarea {
  width: 100%;
  min-height: 200rpx;
  border: 2rpx dashed $fm-kraft-border;
  border-radius: var(--fm-radius-input);
  padding: 20rpx 24rpx;
  font-size: 28rpx;
  color: $fm-ink;
  background: $fm-paper;
  box-sizing: border-box;
  margin-bottom: 12rpx;

  &:focus {
    border-color: $fm-peach;
    background: $fm-peach-soft;
  }
}

.form-hint {
  font-size: 22rpx;
  color: $fm-pencil;
  display: block;
  margin-bottom: 32rpx;
}

.form-actions {
  text-align: center;
}

.submit-btn {
  display: inline-flex;
  padding: 22rpx 80rpx;
  text {
    font-size: 30rpx;
    font-weight: 700;
  }
}

/* 底部 */
.footer-tip {
  text-align: center;
  padding: 32rpx 0;
}

.footer-tip text {
  font-size: 22rpx;
  color: $fm-pencil;
}
</style>
