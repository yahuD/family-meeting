<template>
  <view class="seed-page">
    <scroll-view class="seed-content" scroll-y>
      <!-- 头部说明区 -->
      <view class="seed-intro">
        <text class="seed-emoji">🌱</text>
        <text class="seed-title">成为种子用户</text>
        <text class="seed-desc">和我们一起打磨这款产品，你的每一条反馈都会影响产品方向</text>
      </view>

      <!-- 权益卡片 -->
      <view class="benefits-card">
        <text class="benefits-title">🎁 种子用户权益</text>
        <view class="benefit-item">
          <text class="benefit-icon">💬</text>
          <view class="benefit-texts">
            <text class="benefit-label">无限畅聊</text>
            <text class="benefit-desc">不受每日对话次数限制，随时和 AI 探讨育儿问题</text>
          </view>
        </view>
        <view class="benefit-item">
          <text class="benefit-icon">🌟</text>
          <view class="benefit-texts">
            <text class="benefit-label">身份标识</text>
            <text class="benefit-desc">个人页面展示 🌱 种子用户专属徽章</text>
          </view>
        </view>
      </view>

      <!-- 已申请状态 -->
      <view class="status-card" v-if="seedStatus">
        <view class="status-row">
          <text class="status-icon">{{ statusIcon }}</text>
          <text class="status-text">{{ statusText }}</text>
        </view>
        <text class="status-hint" v-if="seedStatus === 'applied'">审核通常需要 1-2 个工作日，请耐心等待</text>
      </view>

      <!-- 申请表单（未申请时显示） -->
      <view class="form-card" v-if="!seedStatus">
        <text class="form-title">加入我们</text>
        <textarea
          class="form-textarea"
          v-model="note"
          placeholder="说说为什么想加入？有什么建议？（选填）"
          maxlength="500"
          :auto-height="true"
        />
        <text class="form-hint">申请理由非必填，我们更期待你的参与</text>
        <view class="form-actions">
          <view class="submit-btn" @click="handleSubmit">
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

const note = ref('')
const seedStatus = ref(null)
const seedJoinedAt = ref(null)

const statusIcon = computed(() => {
  const icons = {
    applied: '⏳',
    approved: '✅',
    rejected: '❌'
  }
  return icons[seedStatus.value] || ''
})

const statusText = computed(() => {
  const texts = {
    applied: '申请审核中',
    approved: '已通过，你已是种子用户 🌱',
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
  background: var(--bg);
}

.seed-content {
  padding: 48rpx 32rpx 80rpx;
}

// 头部
.seed-intro {
  text-align: center;
  margin-bottom: 40rpx;
}

.seed-emoji {
  font-size: 80rpx;
  display: block;
  margin-bottom: 20rpx;
}

.seed-title {
  font-size: 38rpx;
  font-weight: 700;
  color: var(--text-primary);
  display: block;
  margin-bottom: 12rpx;
}

.seed-desc {
  font-size: 28rpx;
  color: var(--text-secondary);
  line-height: 1.5;
  display: block;
  padding: 0 16rpx;
}

// 权益卡片
.benefits-card {
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  padding: 32rpx;
  margin-bottom: 24rpx;
  box-shadow: var(--shadow-sm);
}

.benefits-title {
  font-size: 30rpx;
  font-weight: 700;
  color: var(--text-primary);
  display: block;
  margin-bottom: 24rpx;
}

.benefit-item {
  display: flex;
  gap: 16rpx;
  margin-bottom: 20rpx;

  &:last-child {
    margin-bottom: 0;
  }
}

.benefit-icon {
  font-size: 36rpx;
  flex-shrink: 0;
  width: 48rpx;
  text-align: center;
}

.benefit-texts {
  flex: 1;
  min-width: 0;
}

.benefit-label {
  font-size: 28rpx;
  font-weight: 600;
  color: var(--text-primary);
  display: block;
  margin-bottom: 4rpx;
}

.benefit-desc {
  font-size: 24rpx;
  color: var(--text-tertiary);
  line-height: 1.4;
}

// 状态卡片
.status-card {
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  padding: 48rpx 32rpx;
  margin-bottom: 24rpx;
  box-shadow: var(--shadow-sm);
  text-align: center;
}

.status-row {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 16rpx;
}

.status-icon {
  font-size: 56rpx;
}

.status-text {
  font-size: 32rpx;
  font-weight: 600;
  color: var(--text-primary);
}

.status-hint {
  font-size: 24rpx;
  color: var(--text-tertiary);
}

// 表单
.form-card {
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  padding: 32rpx;
  margin-bottom: 24rpx;
  box-shadow: var(--shadow-sm);
}

.form-title {
  font-size: 30rpx;
  font-weight: 700;
  color: var(--text-primary);
  display: block;
  margin-bottom: 20rpx;
}

.form-textarea {
  width: 100%;
  min-height: 200rpx;
  border: 1px solid var(--border);
  border-radius: var(--radius-md);
  padding: 20rpx 24rpx;
  font-size: 28rpx;
  color: var(--text-primary);
  background: var(--bg);
  box-sizing: border-box;
  margin-bottom: 12rpx;
}

.form-hint {
  font-size: 22rpx;
  color: var(--text-tertiary);
  display: block;
  margin-bottom: 32rpx;
}

.form-actions {
  text-align: center;
}

.submit-btn {
  display: inline-block;
  padding: 22rpx 80rpx;
  background: var(--gradient-primary);
  border-radius: var(--radius-full);
  box-shadow: var(--shadow-glow);
}

.submit-btn text {
  color: #FFFFFF;
  font-size: 30rpx;
  font-weight: 700;
}

// 底部
.footer-tip {
  text-align: center;
  padding: 32rpx 0;
}

.footer-tip text {
  font-size: 24rpx;
  color: var(--text-tertiary);
}
</style>
