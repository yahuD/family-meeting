<template>
  <view class="as-page">
    <!-- Header -->
    <view class="as-header">
      <text class="as-back" @click="goBack">← 返回</text>
      <text class="as-header-title">育儿风格探索</text>
      <view class="as-header-space" />
    </view>

    <!-- 已测提示 -->
    <view v-if="lastLabel && !fromShare" class="as-last-row" @click="goToResult">
      <text class="as-last-text">上次结果：{{ lastLabel }} · 查看 ›</text>
    </view>

    <scroll-view class="as-content" scroll-y>
      <!-- 进度 -->
      <view class="as-progress-row">
        <text class="as-progress-text">第 {{ currentIndex + 1 }}/{{ questions.length }} 题</text>
      </view>
      <view class="as-progress-bar">
        <view class="as-progress-fill" :style="{ width: progressPercent + '%' }" />
      </view>

      <!-- 题目 -->
      <view class="as-question-card">
        <text class="as-question-text">{{ currentQuestion.text }}</text>
        <view class="as-options">
          <view
            v-for="opt in currentQuestion.options"
            :key="opt.key"
            class="as-option"
            :class="{ active: answers[currentQuestion.id] === opt.key }"
            @click="selectOption(opt)"
          >
            <text class="as-option-key">{{ opt.key }}</text>
            <text class="as-option-text">{{ opt.text }}</text>
          </view>
        </view>
      </view>

      <!-- 操作区 -->
      <view class="as-actions">
        <text v-if="currentIndex > 0" class="as-prev" @click="prevQuestion">‹ 上一题</text>
        <view
          v-if="isLastQuestion"
          class="as-submit-btn"
          :class="{ disabled: !answers[currentQuestion.id] || submitting }"
          @click="submit"
        >
          <text>{{ submitting ? '正在整理你的风格...' : '查看我的结果' }}</text>
        </view>
      </view>

      <text class="as-hint">凭第一感觉选择，没有对错之分</text>
      <view class="as-bottom-space" />
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad, onShareAppMessage } from '@dcloudio/uni-app'
import { submitAssessment, getLatestAssessment } from '@/api/assessment'
import { questions, ASSESSMENT_VERSION, ASSESSMENT_TYPE } from './data/parenting-style'

const currentIndex = ref(0)
const answers = ref({}) // questionId -> optionKey
const submitting = ref(false)
const lastLabel = ref('')
const fromShare = ref(false)

const currentQuestion = computed(() => questions[currentIndex.value])
const isLastQuestion = computed(() => currentIndex.value === questions.length - 1)
const progressPercent = computed(() => Math.round(((currentIndex.value + 1) / questions.length) * 100))

onLoad((options) => {
  fromShare.value = options && options.from === 'share'
  // 保存匹配邀请码，供提交评估时关联
  const matchInviteCode = options && (options.inviteCode || options.code)
  if (matchInviteCode) {
    uni.setStorageSync('match_invite_code', matchInviteCode)
  }
  try {
    lastLabel.value = uni.getStorageSync('assessment_primary_label') || ''
  } catch (_) {}
  if (!lastLabel.value) {
    getLatestAssessment().then((res) => {
      if (res && res.data && res.data.primaryLabel) {
        lastLabel.value = res.data.primaryLabel
        uni.setStorageSync('assessment_primary_label', res.data.primaryLabel)
      }
    }).catch(() => {})
  }
})

function selectOption(opt) {
  if (submitting.value) return
  answers.value[currentQuestion.value.id] = opt.key
  if (!isLastQuestion.value) {
    setTimeout(() => {
      currentIndex.value++
    }, 250)
  }
}

function prevQuestion() {
  if (currentIndex.value > 0) currentIndex.value--
}

async function submit() {
  if (submitting.value) return
  const answerList = questions.map((q) => {
    const key = answers.value[q.id]
    const opt = q.options.find((o) => o.key === key)
    return opt ? { questionId: q.id, optionKey: opt.key, style: opt.style } : null
  })
  if (answerList.some((a) => !a)) {
    uni.showToast({ title: '还有题目没有选择', icon: 'none' })
    return
  }

  submitting.value = true
  try {
    const payload = {
      assessmentType: ASSESSMENT_TYPE,
      assessmentVersion: ASSESSMENT_VERSION,
      answers: answerList
    }
    // 如果从匹配邀请进入，携带 inviteCode
    const inviteCode = uni.getStorageSync('match_invite_code')
    if (inviteCode) {
      payload.inviteCode = inviteCode
    }
    const res = await submitAssessment(payload)
    const data = res && res.data
    if (data && data.primaryLabel) {
      uni.setStorageSync('assessment_primary_label', data.primaryLabel)
    }
    // 清除匹配码缓存
    uni.removeStorageSync('match_invite_code')
    uni.redirectTo({ url: '/subpackages/assessment/result' })
  } catch (e) {
    uni.showToast({ title: '提交失败，请重试', icon: 'none' })
  } finally {
    submitting.value = false
  }
}

function goToResult() {
  uni.navigateTo({ url: '/subpackages/assessment/result' })
}

function goBack() {
  uni.navigateBack({
    fail: () => uni.switchTab({ url: '/pages/chat/chat' })
  })
}

onShareAppMessage(() => ({
  title: '2 分钟测一测你的育儿风格，让 AI 的建议更懂你',
  path: '/subpackages/assessment/assessment?from=share'
}))
</script>

<style scoped>
.as-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: var(--bg);
}

.as-header {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 88rpx;
  padding: 0 28rpx;
  background: linear-gradient(135deg, var(--color-primary-50), var(--color-primary-100));
  border-bottom: 2rpx solid var(--color-primary-200);
}

.as-back {
  font-size: var(--font-base);
  color: var(--color-primary-dark);
  font-weight: 500;
}

.as-header-title {
  font-size: var(--font-lg);
  font-weight: 700;
  color: var(--color-primary-dark);
}

.as-header-space {
  width: 88rpx;
}

.as-last-row {
  padding: 16rpx 32rpx;
  background: var(--color-primary-50);
  text-align: center;
}

.as-last-text {
  font-size: var(--font-sm);
  color: var(--color-primary-dark);
}

.as-content {
  flex: 1;
  padding: 40rpx 32rpx;
  box-sizing: border-box;
}

.as-progress-row {
  margin-bottom: 12rpx;
}

.as-progress-text {
  font-size: var(--font-sm);
  color: var(--text-tertiary);
}

.as-progress-bar {
  height: 10rpx;
  background: var(--color-primary-50);
  border-radius: var(--radius-full);
  overflow: hidden;
  margin-bottom: 36rpx;
}

.as-progress-fill {
  height: 100%;
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-dark));
  border-radius: var(--radius-full);
  transition: width 0.25s;
}

.as-question-card {
  background: #FFFFFF;
  border-radius: var(--radius-lg);
  border: 1rpx solid var(--border-light);
  box-shadow: var(--shadow-sm);
  padding: 36rpx 30rpx;
}

.as-question-text {
  display: block;
  font-size: 32rpx;
  font-weight: 700;
  color: var(--text-primary);
  line-height: 1.6;
  margin-bottom: 30rpx;
}

.as-options {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.as-option {
  display: flex;
  align-items: flex-start;
  gap: 16rpx;
  padding: 24rpx 22rpx;
  border: 2rpx solid var(--border-light);
  border-radius: var(--radius-md);
  background: var(--bg-warm, #FFFBF7);
  transition: all 0.15s;
}

.as-option.active {
  border-color: var(--color-primary);
  background: var(--color-primary-50);
}

.as-option:active {
  transform: scale(0.98);
}

.as-option-key {
  flex-shrink: 0;
  width: 40rpx;
  height: 40rpx;
  line-height: 40rpx;
  text-align: center;
  border-radius: 50%;
  background: var(--color-primary-100);
  color: var(--color-primary-dark);
  font-size: var(--font-sm);
  font-weight: 700;
}

.as-option.active .as-option-key {
  background: var(--color-primary);
  color: #FFFFFF;
}

.as-option-text {
  flex: 1;
  font-size: var(--font-base);
  color: var(--text-primary);
  line-height: 1.6;
}

.as-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 36rpx;
  min-height: 80rpx;
}

.as-prev {
  font-size: var(--font-base);
  color: var(--text-tertiary);
  padding: 16rpx 8rpx;
}

.as-submit-btn {
  margin-left: auto;
  padding: 20rpx 56rpx;
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-dark));
  border-radius: var(--radius-full);
  box-shadow: 0 6px 20px rgba(74, 108, 247, 0.35);
}

.as-submit-btn.disabled {
  opacity: 0.5;
}

.as-submit-btn text {
  color: #FFFFFF;
  font-size: var(--font-base);
  font-weight: 600;
}

.as-hint {
  display: block;
  text-align: center;
  margin-top: 32rpx;
  font-size: var(--font-sm);
  color: var(--text-tertiary);
}

.as-bottom-space {
  height: 80rpx;
}
</style>
