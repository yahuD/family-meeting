<template>
  <view class="as-page">
    <view v-if="lastLabel && !fromShare" class="as-last-row" @click="goToResult">
      <text class="as-last-text">上次结果：{{ lastLabel }} · 查看 ›</text>
    </view>

    <scroll-view class="as-content" scroll-y>
      <view class="as-progress-row">
        <text class="as-progress-text">第 {{ currentIndex + 1 }}/{{ questions.length }} 题</text>
      </view>
      <view class="as-progress-bar">
        <view class="as-progress-fill" :style="{ width: progressPercent + '%' }" />
      </view>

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

      <view class="as-actions">
        <text v-if="currentIndex > 0" class="as-prev" @click="prevQuestion">‹ 上一题</text>
        <view v-if="isLastQuestion" class="as-submit-btn" :class="{ disabled: !answers[currentQuestion.id] || submitting }" @click="submit">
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
const answers = ref({})
const submitting = ref(false)
const lastLabel = ref('')
const fromShare = ref(false)

const currentQuestion = computed(() => questions[currentIndex.value])
const isLastQuestion = computed(() => currentIndex.value === questions.length - 1)
const progressPercent = computed(() => Math.round(((currentIndex.value + 1) / questions.length) * 100))

onLoad((options) => {
  fromShare.value = options && options.from === 'share'
  const matchInviteCode = options && (options.inviteCode || options.code)
  if (matchInviteCode) uni.setStorageSync('match_invite_code', matchInviteCode)
  try { lastLabel.value = uni.getStorageSync('assessment_primary_label') || '' } catch (_) {}
  if (!lastLabel.value) {
    getLatestAssessment().then((res) => { if (res && res.data && res.data.primaryLabel) { lastLabel.value = res.data.primaryLabel; uni.setStorageSync('assessment_primary_label', res.data.primaryLabel) } }).catch(() => {})
  }
})

function selectOption(opt) { if (submitting.value) return; answers.value[currentQuestion.value.id] = opt.key; if (!isLastQuestion.value) { setTimeout(() => { currentIndex.value++ }, 250) } }
function prevQuestion() { if (currentIndex.value > 0) currentIndex.value-- }

async function submit() {
  if (submitting.value) return
  const answerList = questions.map((q) => { const key = answers.value[q.id]; const opt = q.options.find((o) => o.key === key); return opt ? { questionId: q.id, optionKey: opt.key, style: opt.style } : null })
  if (answerList.some((a) => !a)) { uni.showToast({ title: '还有题目没有选择', icon: 'none' }); return }
  submitting.value = true
  try {
    const payload = { assessmentType: ASSESSMENT_TYPE, assessmentVersion: ASSESSMENT_VERSION, answers: answerList }
    const inviteCode = uni.getStorageSync('match_invite_code'); if (inviteCode) payload.inviteCode = inviteCode
    const res = await submitAssessment(payload)
    if (res && res.data && res.data.primaryLabel) uni.setStorageSync('assessment_primary_label', res.data.primaryLabel)
    uni.removeStorageSync('match_invite_code'); uni.removeStorageSync('match_partner_info'); uni.removeStorageSync('partner_invited')
    uni.redirectTo({ url: '/subpackages/assessment/result' })
  } catch (e) { uni.showToast({ title: '提交失败，请重试', icon: 'none' }) }
  finally { submitting.value = false }
}

function goToResult() { uni.navigateTo({ url: '/subpackages/assessment/result' }) }
onShareAppMessage(() => ({ title: '2 分钟测一测你的育儿风格，让 AI 的建议更懂你', path: '/subpackages/assessment/assessment?from=share' }))
</script>

<style lang="scss" scoped>
.as-page { display: flex; flex-direction: column; height: 100vh; background: $bg; }
.as-last-row { padding: 18rpx 32rpx; background: $accent-soft; text-align: center; }
.as-last-text { font-size: var(--font-sm); color: $accent; font-weight: 550; }
.as-content { flex: 1; padding: 44rpx 32rpx; box-sizing: border-box; }
.as-progress-row { margin-bottom: 14rpx; }
.as-progress-text { font-size: var(--font-sm); color: $muted; letter-spacing: 0.02em; }
.as-progress-bar { height: 10rpx; background: $border-soft; border-radius: 5rpx; overflow: hidden; margin-bottom: 40rpx; }
.as-progress-fill { height: 100%; background: $accent; border-radius: 5rpx; transition: width 0.3s var(--ease-out); }
.as-question-card { background: $surface; border-radius: 24rpx; border: 1px solid $border-soft; box-shadow: 0 2px 12px rgba(45,36,32,0.04); padding: 40rpx 32rpx; }
.as-question-text { display: block; font-size: 34rpx; font-weight: 700; color: $fg; letter-spacing: -0.01em; line-height: 1.6; margin-bottom: 32rpx; }
.as-options { display: flex; flex-direction: column; gap: 20rpx; }
.as-option { display: flex; align-items: flex-start; gap: 18rpx; padding: 28rpx 24rpx; border: 1.5px solid $border-soft; border-radius: 20rpx; background: $bg; transition: all 0.15s; &.active { border-color: $accent; background: $accent-soft; } &:active { transform: scale(0.98); } }
.as-option-key { flex-shrink: 0; width: 44rpx; height: 44rpx; line-height: 44rpx; text-align: center; border-radius: 14rpx; background: $border-soft; color: $muted; font-size: var(--font-sm); font-weight: 700; }
.as-option.active .as-option-key { background: $accent; color: #ffffff; }
.as-option-text { flex: 1; font-size: var(--font-base); color: $fg; line-height: 1.6; }
.as-actions { display: flex; align-items: center; justify-content: space-between; margin-top: 40rpx; min-height: 80rpx; }
.as-prev { font-size: var(--font-base); color: $muted; padding: 16rpx 8rpx; }
.as-submit-btn { margin-left: auto; padding: 22rpx 60rpx; background: $accent; border-radius: 48rpx; box-shadow: 0 4px 14px rgba(224,123,90,0.25); &.disabled { opacity: 0.4; } text { color: #ffffff; font-size: var(--font-base); font-weight: 600; letter-spacing: 0.02em; } }
.as-hint { display: block; text-align: center; margin-top: 36rpx; font-size: var(--font-sm); color: $muted; letter-spacing: 0.01em; }
.as-bottom-space { height: 80rpx; }
</style>
