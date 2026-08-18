<template>
  <view class="pp-page">
    <scroll-view class="pp-content" scroll-y>
      <!-- 说明卡片 -->
      <view class="card intro-card card-tilt-left" v-if="!submitted">
        <view class="intro-icon">
          <AppIcon name="heart-doodle" :size="36" color="#E8815A" />
        </view>
        <text class="intro-title">凭印象侧写伴侣</text>
        <text class="intro-desc">用你的观察回答 5 道题，AI 会预测伴侣的育儿风格，生成你们的《育儿模式碰撞预测》</text>
      </view>

      <!-- 5 道侧写题 -->
      <template v-if="!submitted">
        <view class="card question-card card-tilt-right" v-for="(q, qi) in questions" :key="qi">
          <view class="q-num">第 {{ qi + 1 }}/{{ questions.length }} 题</view>
          <text class="q-text">{{ q.text }}</text>
          <view class="q-options">
            <view
              v-for="opt in q.options"
              :key="opt.key"
              class="q-option"
              :class="{ active: answers[qi] === opt.key, [`opt-${opt.key}`]: true }"
              @click="answers[qi] = opt.key"
            >
              <text class="q-opt-key">{{ opt.key }}</text>
              <text class="q-opt-text">{{ opt.text }}</text>
            </view>
          </view>
        </view>

        <view
          class="btn-primary submit-btn"
          :class="{ disabled: !allAnswered || generating }"
          @click="submit"
        >
          <AppIcon name="sparkle" :size="18" color="#fff" />
          <text>{{ generating ? 'AI 正在分析...' : '生成碰撞预测' }}</text>
        </view>
        <text class="pp-hint">你的印象越接近真实，预测就越准</text>
      </template>

      <!-- 生成中 -->
      <view class="generating-card" v-if="generating">
        <view class="loading-dots">
          <view class="dot dot-peach"></view>
          <view class="dot dot-mint"></view>
          <view class="dot dot-lavender"></view>
          <view class="dot dot-butter"></view>
        </view>
        <text class="generating-text">AI 正在分析你们的潜在碰撞...</text>
      </view>

      <!-- 预测报告 -->
      <template v-if="submitted && !generating && report">
        <view class="card report-card card-tilt-left">
          <view class="report-header-icon">
            <AppIcon name="match" :size="40" color="#E8815A" />
          </view>
          <text class="report-title">你们家的育儿模式碰撞预测</text>

          <!-- 双方风格 -->
          <view class="report-styles">
            <view class="report-person you">
              <text class="report-role">你</text>
              <text class="report-style-tag mine">{{ myStyleLabel }}</text>
            </view>
            <text class="report-vs">×</text>
            <view class="report-person partner">
              <text class="report-role">预测伴侣</text>
              <text class="report-style-tag partner-tag">{{ report.predictedStyleLabel || '未确定' }}</text>
            </view>
          </view>

          <!-- 互补与碰撞 -->
          <view class="report-section complement">
            <text class="report-section-title">✅ 可能互补的地方</text>
            <text class="report-section-text">{{ report.complementAreas }}</text>
          </view>

          <view class="report-section conflict">
            <text class="report-section-title">⚠️ 可能的碰撞点</text>
            <text class="report-section-text">{{ report.conflictAreas }}</text>
          </view>

          <view class="report-section advice">
            <text class="report-section-title">💡 给你们的建议</text>
            <text class="report-section-text">{{ report.advice }}</text>
          </view>
        </view>

        <!-- 分享给伴侣验证 -->
        <view class="card share-card card-tilt-right">
          <text class="share-title">推给 TA 看看？</text>
          <text class="share-desc">AI 觉得伴侣可能是"{{ report.predictedStyleLabel || '...' }}型"，发给他/她来验证一下？</text>
          <view class="share-actions">
            <button class="btn-primary share-btn" open-type="share">
              <AppIcon name="heart-doodle" :size="18" color="#fff" />
              <text>分享给伴侣验证</text>
            </button>
            <view class="btn-outline confirm-btn" @click="confirmAndInvite">
              <AppIcon name="check-circle" :size="16" color="#E8815A" />
              <text>{{ confirming ? '确认中...' : '预测准 · 邀请 TA 匹配' }}</text>
            </view>
            <text class="share-skip" @click="goHome">先不分享</text>
          </view>
        </view>
      </template>

      <!-- 空态/错误 -->
      <view class="card empty-card" v-if="submitted && !generating && !report">
        <text class="empty-text">生成预测报告失败</text>
        <view class="btn-outline retry-btn" @click="retry">
          <text>重新生成</text>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad, onShareAppMessage } from '@dcloudio/uni-app'
import { predictPartner, confirmPrediction, generateMatchCode } from '@/api/match'
import { getLatestAssessment } from '@/api/assessment'
import AppIcon from '@/components/app-icon/app-icon.vue'

const questions = [
  {
    text: '孩子哭闹要买玩具时，TA 通常会怎么做？',
    options: [
      { key: 'A', text: '蹲下来讲道理，约定下次表现好再买' },
      { key: 'B', text: '直接拉走，明确说不行' },
      { key: 'C', text: '妥协买下来，孩子开心最重要' },
      { key: 'D', text: '不理睬，等孩子自己停下来' }
    ]
  },
  {
    text: '关于孩子的作业，TA 的态度更接近？',
    options: [
      { key: 'A', text: '每天检查，错了必须改，对成绩很在意' },
      { key: 'B', text: '偶尔问问写得怎么样，但不强制' },
      { key: 'C', text: '从不检查，觉得学习是孩子自己的事' },
      { key: 'D', text: '会在旁边陪着，但不过分干涉' }
    ]
  },
  {
    text: '孩子说"我讨厌你"时，TA 会怎么反应？',
    options: [
      { key: 'A', text: '很受伤，但会试着沟通"你为什么这么说"' },
      { key: 'B', text: '严厉批评"不许这么跟大人说话"' },
      { key: 'C', text: '笑笑不当回事，觉得孩子气话不用认真' },
      { key: 'D', text: '走开，给孩子和自己冷静的空间' }
    ]
  },
  {
    text: '你觉得 TA 管孩子的方式和你相比？',
    options: [
      { key: 'A', text: '比我严格得多，更看重规矩和习惯' },
      { key: 'B', text: '比我宽松得多，更看重孩子的自由' },
      { key: 'C', text: '我们差不多，想法和做法比较一致' },
      { key: 'D', text: '完全不同——我说东 TA 往西' }
    ]
  },
  {
    text: '周末 TA 和孩子在一起时，通常是怎样的？',
    options: [
      { key: 'A', text: '安排得明明白白：公园→午餐→兴趣班' },
      { key: 'B', text: '随孩子高兴，想去哪就去哪' },
      { key: 'C', text: '各自做各自的事，不太特意安排' },
      { key: 'D', text: '会陪孩子玩一会儿，但也会给孩子独处空间' }
    ]
  }
]

const answers = ref({})
const submitted = ref(false)
const generating = ref(false)
const confirming = ref(false)
const report = ref(null)
const myStyleLabel = ref('')

const allAnswered = computed(() => {
  return Object.keys(answers.value).length === questions.length
})

const styleLabels = { authoritative: '温暖引路型', authoritarian: '规则掌舵型', permissive: '自由暖阳型', uninvolved: '从容放手型', mixed: '灵活切换型' }

onLoad(async () => {
  try {
    const res = await getLatestAssessment()
    if (res && res.data) {
      myStyleLabel.value = res.data.primaryLabel || styleLabels[res.data.primaryStyle] || ''
    }
  } catch (_) {}
})

async function submit() {
  if (!allAnswered.value || generating.value) return
  generating.value = true
  submitted.value = true
  try {
    const answerList = questions.map((q, i) => ({
      questionId: i,
      choice: answers.value[i]
    }))
    const res = await predictPartner(answerList)
    if (res && res.data) {
      report.value = res.data
    } else {
      report.value = generateLocalReport()
    }
  } catch (e) {
    console.warn('[侧写伴侣] 生成失败:', e)
    report.value = generateLocalReport()
  } finally {
    generating.value = false
  }
}

function generateLocalReport() {
  return {
    predictedStyleLabel: '规则掌舵型',
    complementAreas: '你们在"情绪回应"上有天然的互补。你倾向于先理解再行动，伴侣可能更关注立刻建立规则。这种组合如果配合好，孩子能同时获得安全感和边界感。',
    conflictAreas: '在"规则执行的时机"上可能出现碰撞。你可能觉得伴侣太急，伴侣可能觉得你太软。尤其是在孩子哭闹时，一个想先抱抱，一个想先立规矩。',
    advice: '试试"分场景协作"：情绪激烈的场景由你的方式主导（先共情），规则明确的场景由伴侣主导（先立边界）。关键是——在孩子面前，不要当场否定对方的方式。'
  }
}

// 确认侧写预测 → 生成邀请码 → 激活正式匹配
async function confirmAndInvite() {
  if (confirming.value) return
  confirming.value = true
  try {
    const codeRes = await generateMatchCode()
    const code = (codeRes && codeRes.data && codeRes.data.inviteCode) || ''
    if (!code) throw new Error('未获取到邀请码')
    await confirmPrediction(code, [])
    uni.setStorageSync('partner_invited', true)
    uni.showToast({ title: '预测已确认，邀请码已生成', icon: 'success' })
    setTimeout(() => { uni.switchTab({ url: '/pages/mine/mine' }) }, 800)
  } catch (e) {
    console.warn('[侧写伴侣] 确认预测失败:', e)
    uni.showToast({ title: '确认失败，请重试', icon: 'none' })
  } finally {
    confirming.value = false
  }
}

function goHome() { uni.switchTab({ url: '/pages/index/index' }) }
function retry() { submitted.value = false; generating.value = false; report.value = null; answers.value = {} }

onShareAppMessage(() => {
  return {
    title: `AI 预测了我们的育儿风格组合，来看看准不准？`,
    path: '/subpackages/match/predict-partner',
    imageUrl: 'https://fm.demo-dev.cn/static/parent-type.png'
  }
})
</script>

<style lang="scss" scoped>
.pp-page { display: flex; flex-direction: column; height: 100vh; background: transparent; }
.pp-content { flex: 1; padding: 44rpx 32rpx; box-sizing: border-box; }

.intro-card {
  padding: 40rpx 32rpx;
  text-align: center;
  margin-bottom: 24rpx;
}

.intro-icon {
  width: 88rpx; height: 88rpx;
  border-radius: var(--radius-sketchy-lg);
  background: $accent-soft;
  border: var(--border-doodle-dashed);
  display: flex; align-items: center; justify-content: center;
  margin: 0 auto 20rpx;
}

.intro-title {
  font-size: 34rpx;
  font-weight: 700;
  color: $fg;
  display: block;
  margin-bottom: 12rpx;
}

.intro-desc {
  font-size: 26rpx;
  color: $muted;
  line-height: 1.6;
  display: block;
}

/* 题目 */
.question-card {
  padding: 28rpx;
  margin-bottom: 20rpx;
}

.q-num {
  font-size: 22rpx;
  color: $accent;
  font-weight: 600;
  margin-bottom: 14rpx;
}

.q-text {
  font-size: 30rpx;
  font-weight: 700;
  color: $fg;
  line-height: 1.5;
  display: block;
  margin-bottom: 24rpx;
}

.q-options {
  display: flex;
  flex-direction: column;
  gap: 14rpx;
}

.q-option {
  display: flex;
  align-items: center;
  gap: 14rpx;
  padding: 18rpx 20rpx;
  border: 2rpx solid $border;
  border-radius: var(--radius-sketchy-sm);
  background: $bg;
  transition: all var(--duration-fast);

  &.active {
    border-style: dashed;
    background: $accent-soft;
  }

  &.opt-A.active { border-color: $crayon-peach; .q-opt-key { background: $crayon-peach; color: #fff; } }
  &.opt-B.active { border-color: $crayon-mint; .q-opt-key { background: $crayon-mint; color: #fff; } }
  &.opt-C.active { border-color: $crayon-lavender; .q-opt-key { background: $crayon-lavender; color: #fff; } }
  &.opt-D.active { border-color: $crayon-butter; .q-opt-key { background: $crayon-warning; color: #fff; } }
}

.q-opt-key {
  flex-shrink: 0;
  width: 40rpx; height: 40rpx;
  border-radius: 50%;
  background: $bg;
  color: $muted;
  display: flex; align-items: center; justify-content: center;
  font-size: 22rpx; font-weight: 700;
  transition: all var(--duration-fast);
}

.opt-A .q-opt-key { background: $crayon-peach-soft; color: $crayon-peach; }
.opt-B .q-opt-key { background: $crayon-mint-soft; color: $crayon-mint; }
.opt-C .q-opt-key { background: $crayon-lavender-soft; color: $crayon-lavender; }
.opt-D .q-opt-key { background: $crayon-butter-soft; color: $crayon-warning-deep; }

.q-opt-text {
  flex: 1;
  font-size: 26rpx;
  color: $fg;
  line-height: 1.5;
}

.submit-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  padding: 26rpx;
  font-size: 30rpx;
  font-weight: 600;
  margin-top: 28rpx;

  &.disabled { opacity: 0.4; }
}

.pp-hint {
  display: block;
  text-align: center;
  font-size: 24rpx;
  color: $muted;
  margin: 20rpx 0 60rpx;
}

/* 生成中 */
.generating-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 100rpx 48rpx;
  gap: 20rpx;
}

.loading-dots { display: flex; gap: 12rpx; }
.loading-dots .dot {
  width: 16rpx; height: 16rpx;
  border-radius: 55% 45% 60% 40%;
  animation: dotBounce 1.4s ease-in-out infinite;
}

.dot-peach { background: $crayon-peach; }
.dot-mint { background: $crayon-mint; animation-delay: 0.15s; }
.dot-lavender { background: $crayon-lavender; animation-delay: 0.3s; }
.dot-butter { background: $crayon-butter; animation-delay: 0.45s; }

.generating-text { font-size: 26rpx; color: $muted; }

/* 报告 */
.report-card {
  padding: 36rpx 32rpx;
  margin-bottom: 24rpx;
  text-align: center;
}

.report-header-icon {
  width: 88rpx; height: 88rpx;
  border-radius: var(--radius-sketchy-lg);
  background: $accent-soft;
  border: var(--border-doodle-dashed);
  display: flex; align-items: center; justify-content: center;
  margin: 0 auto 20rpx;
}

.report-title {
  font-size: 36rpx;
  font-weight: 700;
  color: $fg;
  display: block;
  margin-bottom: 28rpx;
}

.report-styles {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 20rpx;
  margin-bottom: 28rpx;
}

.report-person {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8rpx;
}

.report-role {
  font-size: 22rpx;
  color: $muted;
}

.report-style-tag {
  padding: 10rpx 24rpx;
  border-radius: var(--radius-sketchy-sm);
  font-size: 24rpx;
  font-weight: 600;

  &.mine { background: $crayon-peach-soft; color: $crayon-peach; border: 1.5rpx dashed $crayon-peach; }
  &.partner-tag { background: $crayon-lavender-soft; color: $crayon-lavender; border: 1.5rpx dashed $crayon-lavender; }
}

.report-vs {
  font-size: 32rpx;
  font-weight: 300;
  color: $border;
}

.report-section {
  text-align: left;
  margin-bottom: 22rpx;
  padding: 22rpx;
  border-radius: var(--radius-sketchy-sm);

  &.complement { background: $crayon-mint-soft; border-left: 4rpx solid $crayon-mint; }
  &.conflict { background: $crayon-butter-soft; border-left: 4rpx solid $crayon-warning; }
  &.advice { background: $crayon-lavender-soft; border-left: 4rpx solid $crayon-lavender; }
}

.report-section-title {
  font-size: 26rpx;
  font-weight: 700;
  color: $fg;
  display: block;
  margin-bottom: 8rpx;
}

.report-section-text {
  font-size: 26rpx;
  color: $fg;
  line-height: 1.7;
  display: block;
}

/* 分享 */
.share-card {
  padding: 32rpx;
  text-align: center;
  margin-bottom: 60rpx;
}

.share-title {
  font-size: 30rpx;
  font-weight: 700;
  color: $fg;
  display: block;
  margin-bottom: 12rpx;
}

.share-desc {
  font-size: 26rpx;
  color: $muted;
  line-height: 1.6;
  display: block;
  margin-bottom: 24rpx;
}

.share-actions {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16rpx;
}

.share-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  padding: 22rpx 48rpx;
  margin: 0;
  line-height: 1.4;
  border-radius: var(--radius-btn-primary);
  font-size: 28rpx;

  &::after { border: none; }
}

.share-skip {
  font-size: 24rpx;
  color: $muted;
}

.confirm-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  padding: 20rpx 40rpx;
  font-size: 26rpx;
  border-color: $crayon-peach;
  color: $crayon-peach;
}

.empty-card {
  padding: 60rpx 32rpx;
  text-align: center;
}

.empty-text { font-size: 28rpx; color: $muted; display: block; margin-bottom: 24rpx; }

.retry-btn {
  display: inline-flex;
  padding: 18rpx 40rpx;
  font-size: 26rpx;
}
</style>
