<template>
  <view class="as-page">
    <view v-if="lastLabel && !fromShare" class="as-last-row" @click="goToResult">
      <AppIcon name="chevron-right" :size="14" color="#E8815A" />
      <text class="as-last-text">上次结果：{{ lastLabel }} · 查看 ›</text>
    </view>

    <scroll-view class="as-content" scroll-y>
      <!-- 涂鸦进度 — 彩色圆点 -->
      <view class="as-progress-dots">
        <view
          v-for="(_, i) in questions"
          :key="i"
          class="as-dot"
          :class="{
            done: i < currentIndex,
            current: i === currentIndex,
            [`dot-color-${i % 4}`]: true
          }"
        />
      </view>
      <text class="as-progress-text">第 {{ currentIndex + 1 }}/{{ questions.length }} 题</text>

      <view class="card as-question-card card-tilt-left">
        <text class="as-question-text">{{ currentQuestion.text }}</text>
        <view class="as-options">
          <view
            v-for="opt in currentQuestion.options"
            :key="opt.key"
            class="as-option"
            :class="{
              active: answers[currentQuestion.id] === opt.key,
              [`opt-color-${opt.key}`]: true
            }"
            @click="selectOption(opt)"
          >
            <text class="as-option-key">{{ opt.key }}</text>
            <text class="as-option-text">{{ opt.text }}</text>
          </view>
        </view>
      </view>

      <view class="as-actions">
        <text v-if="currentIndex > 0" class="as-prev" @click="prevQuestion">‹ 上一题</text>
        <view
          v-if="isLastQuestion"
          class="as-submit-btn"
          :class="{ disabled: !answers[currentQuestion.id] || submitting }"
          @click="submit"
        >
          <AppIcon name="sparkle" :size="18" color="#fff" />
          <text>{{ submitting ? '正在整理你的风格...' : '查看我的结果' }}</text>
        </view>
      </view>

      <text class="as-hint">
        <AppIcon name="pencil-doodle" :size="14" color="#8B7D6E" />
        凭第一感觉选择，没有对错之分
      </text>
      <view class="as-bottom-space" />
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad, onShareAppMessage } from '@dcloudio/uni-app'
import { submitAssessment, getLatestAssessment } from '@/api/assessment'
import { questions, ASSESSMENT_VERSION, ASSESSMENT_TYPE } from './data/parenting-style'
import AppIcon from '@/components/app-icon/app-icon.vue'

const currentIndex = ref(0)
const answers = ref({})
const submitting = ref(false)
const lastLabel = ref('')
const fromShare = ref(false)

const currentQuestion = computed(() => questions[currentIndex.value])
const isLastQuestion = computed(() => currentIndex.value === questions.length - 1)

onLoad((options) => {
  fromShare.value = options && options.from === 'share'
  // 渠道识别：海报小程序码 scene=poster 扫码进入（统计以微信公众平台「小程序码分析」为准）
  const scene = options && options.scene
  if (scene) {
    console.log('[父母型格] 测评页渠道进入: scene =', scene)
  }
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
onShareAppMessage(() => ({ title: '2 分钟测一测你的育儿风格，让 AI 的建议更懂你', path: '/subpackages/assessment/assessment?from=share', imageUrl: 'https://fm.demo-dev.cn/static/parent-type.png' }))
</script>

<style lang="scss" scoped>
.as-page { display: flex; flex-direction: column; height: 100vh; background: transparent; }
.as-last-row {
  padding: 18rpx 32rpx;
  background: $crayon-peach-soft;
  text-align: center;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4rpx;
}
.as-last-text { font-size: var(--font-sm); color: $accent; font-weight: 550; }
.as-content { flex: 1; padding: 44rpx 32rpx; box-sizing: border-box; }

/* ── 涂鸦进度圆点 ── */
.as-progress-dots {
  display: flex;
  justify-content: center;
  gap: 12rpx;
  margin-bottom: 14rpx;
}
.as-dot {
  width: 16rpx;
  height: 16rpx;
  border-radius: 45% 55% 50% 50%;
  background: $border-soft;
  transition: all var(--duration-base) var(--ease-out);
}
.as-dot.done { transform: scale(0.8); }
.dot-color-0.done, .dot-color-0.current { background: $crayon-peach; }
.dot-color-1.done, .dot-color-1.current { background: $crayon-mint; }
.dot-color-2.done, .dot-color-2.current { background: $crayon-lavender; }
.dot-color-3.done, .dot-color-3.current { background: $crayon-butter; }
.as-dot.current { transform: scale(1.3); box-shadow: 0 0 0 4rpx currentColor; opacity: 0.3; }
.as-progress-text { display: block; text-align: center; font-size: var(--font-sm); color: $muted; letter-spacing: var(--tracking-normal); margin-bottom: 36rpx; }

/* ── 题目卡片 ── */
.as-question-card { padding: 40rpx 32rpx; }
.as-question-text { display: block; font-size: 34rpx; font-weight: 700; color: $fg; letter-spacing: var(--tracking-tight); line-height: 1.6; margin-bottom: 32rpx; }
.as-options { display: flex; flex-direction: column; gap: 20rpx; }
.as-option {
  display: flex; align-items: flex-start; gap: 18rpx;
  padding: 28rpx 24rpx;
  border: 2rpx solid $border;
  border-radius: var(--radius-sketchy-sm);
  background: $bg;
  transition: all var(--duration-fast);

  &.active {
    border-style: dashed;
    background: $surface;
  }

  &:active { transform: scale(0.98) rotate(-0.2deg); }
}
/* 四色选项 */
.opt-color-A .as-option-key { background: $crayon-peach-soft; color: $crayon-peach; }
.opt-color-B .as-option-key { background: $crayon-mint-soft; color: $crayon-mint; }
.opt-color-C .as-option-key { background: $crayon-lavender-soft; color: $crayon-lavender; }
.opt-color-D .as-option-key { background: $crayon-butter-soft; color: $crayon-warning-deep; }

.opt-color-A.active { border-color: $crayon-peach; background: $crayon-peach-soft; .as-option-key { background: $crayon-peach; color: #fff; } }
.opt-color-B.active { border-color: $crayon-mint; background: $crayon-mint-soft; .as-option-key { background: $crayon-mint; color: #fff; } }
.opt-color-C.active { border-color: $crayon-lavender; background: $crayon-lavender-soft; .as-option-key { background: $crayon-lavender; color: #fff; } }
.opt-color-D.active { border-color: $crayon-warning; background: $crayon-butter-soft; .as-option-key { background: $crayon-warning; color: #fff; } }

.as-option-key {
  flex-shrink: 0; width: 44rpx; height: 44rpx; line-height: 44rpx; text-align: center;
  border-radius: 50%;
  font-size: var(--font-sm); font-weight: 700;
}
.as-option-text { flex: 1; font-size: var(--font-base); color: $fg; line-height: 1.6; }

/* ── 操作 ── */
.as-actions { display: flex; align-items: center; justify-content: space-between; margin-top: 40rpx; min-height: 80rpx; }
.as-prev { font-size: var(--font-base); color: $muted; padding: 16rpx 8rpx; }
.as-submit-btn {
  margin-left: auto;
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 22rpx 60rpx;
  background: $accent;
  border-radius: var(--radius-btn-primary);
  box-shadow: var(--shadow-btn-press);

  &.disabled { opacity: 0.4; }

  text { color: #ffffff; font-size: var(--font-base); font-weight: 600; letter-spacing: var(--tracking-normal); }
}
.as-hint { display: flex; align-items: center; justify-content: center; gap: 6rpx; margin-top: 36rpx; font-size: var(--font-sm); color: $muted; letter-spacing: 0.01em; }
.as-bottom-space { height: 80rpx; }
</style>
