<template>
  <view class="as-page">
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
    const res = await submitAssessment({
      assessmentType: ASSESSMENT_TYPE,
      assessmentVersion: ASSESSMENT_VERSION,
      answers: answerList
    })
    const data = res && res.data
    if (data && data.primaryLabel) {
      uni.setStorageSync('assessment_primary_label', data.primaryLabel)
    }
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

// 使用系统导航栏返回按钮

onShareAppMessage(() => ({
  title: '2 分钟测一测你的育儿风格，让 AI 的建议更懂你',
  path: '/subpackages/assessment/assessment?from=share',
  imageUrl: `${import.meta.env.VITE_BASE_URL || 'https://fm.demo-dev.cn'}/static/family-meeting.png`
}))
</script>

<style lang="scss" scoped>
.as-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: $fm-paper;
}

.as-last-row {
  padding: 16rpx 32rpx;
  background: $fm-lavender-soft;
  border-bottom: 1.5rpx dashed $fm-lavender;
  text-align: center;
}

.as-last-text {
  font-size: 24rpx;
  color: $fm-lavender;
  font-weight: 500;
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
  font-size: 24rpx;
  color: $fm-pencil;
  font-weight: 500;
}

.as-progress-bar {
  height: 12rpx;
  background: $fm-kraft-soft;
  border: 1.5rpx dashed $fm-kraft-border;
  border-radius: var(--fm-radius-badge);
  overflow: hidden;
  margin-bottom: 36rpx;
}

.as-progress-fill {
  height: 100%;
  background: linear-gradient(135deg, $fm-peach, $fm-peach-deep);
  border-radius: var(--fm-radius-badge);
  transition: width 0.25s;
}

.as-question-card {
  background: $fm-card;
  border-radius: var(--fm-radius-record);
  border: var(--fm-border-light);
  box-shadow: var(--fm-shadow-card);
  padding: 36rpx 30rpx;
  transform: var(--fm-tilt-right);
}

.as-question-text {
  display: block;
  font-size: 32rpx;
  font-weight: 700;
  color: $fm-ink;
  line-height: 1.6;
  margin-bottom: 30rpx;
  letter-spacing: var(--fm-tracking-tight);
}

.as-options {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.as-option {
  display: flex;
  align-items: flex-start;
  gap: 16rpx;
  padding: 22rpx 20rpx;
  border: 2rpx dashed $fm-kraft-border;
  border-radius: var(--fm-radius-record);
  background: $fm-paper;
  transition: all var(--fm-duration-fast) var(--fm-ease-out);
}

.as-option.active {
  border-color: $fm-peach;
  border-style: solid;
  background: $fm-peach-soft;
  box-shadow: var(--fm-shadow-xs);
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
  background: $fm-kraft-soft;
  color: $fm-ink-soft;
  font-size: 24rpx;
  font-weight: 700;
  border: 1.5rpx dashed $fm-kraft-border;
}

.as-option.active .as-option-key {
  background: $fm-peach;
  color: #FFFFFF;
  border-color: $fm-peach;
  border-style: solid;
}

.as-option-text {
  flex: 1;
  font-size: 28rpx;
  color: $fm-ink;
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
  font-size: 28rpx;
  color: $fm-pencil;
  padding: 12rpx 20rpx;
  border-radius: var(--fm-radius-badge);
  border: 1.5rpx dashed $fm-kraft-border;

  &:active { background: $fm-kraft-soft; }
}

.as-submit-btn {
  margin-left: auto;
  padding: 20rpx 56rpx;
  background: $fm-peach;
  border-radius: var(--fm-radius-btn);
  box-shadow: var(--fm-shadow-btn);
  transition: all var(--fm-duration-fast) var(--fm-ease-out);

  &:active { background: $fm-peach-deep; transform: translate(1rpx, 2rpx); }
}

.as-submit-btn.disabled {
  opacity: 0.5;
  background: $fm-kraft-border;
  box-shadow: none;
}

.as-submit-btn text {
  color: #FFFFFF;
  font-size: 28rpx;
  font-weight: 700;
  letter-spacing: var(--fm-tracking-wide);
}

.as-hint {
  display: block;
  text-align: center;
  margin-top: 32rpx;
  font-size: 22rpx;
  color: $fm-pencil;
}

.as-bottom-space {
  height: 80rpx;
}
</style>
