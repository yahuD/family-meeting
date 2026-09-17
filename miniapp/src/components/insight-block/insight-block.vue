<template>
  <!-- Progress Steps -->
  <view v-if="isThinking" class="progress-steps">
    <view v-for="(step, idx) in progressSteps" :key="idx" class="step">
      <view class="step-dot" :class="{ done: idx < currentStep, active: idx === currentStep }">
        <text v-if="idx < currentStep" class="step-check">✓</text>
        <view v-else class="step-inner" />
      </view>
      <text class="step-label" :class="{ on: idx <= currentStep }">{{ step }}</text>
      <view v-if="idx < progressSteps.length - 1" class="step-line" :class="{ done: idx < currentStep }" />
    </view>
  </view>

  <!-- Skeleton -->
  <view v-if="isThinking && preSections && preSections.length > 0" class="card skeleton-card">
    <view v-for="section in preSections" :key="section" class="sec">
      <view class="sec-hd">
        <view class="sec-hd-left">
          <view class="accent-bar" :class="'bar-' + section" />
          <view class="sk-icon" />
          <view class="sk-line sk-title" />
          <view v-if="section === 'scripts' || section === 'pitfalls'" class="sk-badge" />
        </view>
        <view class="sk-arrow" />
      </view>
      <view class="sec-bd">
        <view v-if="section === 'emotions'" class="emotion-tags"><view class="sk-tag" v-for="i in 2" :key="i" /></view>
        <view v-if="section === 'scripts'" v-for="i in 2" :key="i" class="sk-script"><view class="sk-step" /><view class="sk-line sk-goal" /><view class="sk-line sk-content" /></view>
        <view v-if="section === 'pitfalls'" v-for="i in 2" :key="i" class="pit-row"><view class="pit-dot" /><view class="sk-line sk-pit" /></view>
        <view v-if="section === 'methodology'" class="sk-line sk-meth" />
        <view v-if="section === 'principle'" class="sk-line sk-prin" />
      </view>
    </view>
  </view>

  <!-- Simple thinking -->
  <view v-else-if="isThinking" class="card thinking-card">
    <view class="thinking-row">
      <view class="thinking-dots"><view class="tdot" /><view class="tdot" /><view class="tdot" /></view>
      <text class="thinking-text">AI 正在生成回复...</text>
    </view>
  </view>

  <!-- Completed: Accordion -->
  <view v-else-if="hasAnySection" class="card insight-card">
    <view v-if="insights.emotions && insights.emotions.length > 0" class="sec" :class="{ open: activeSection === 'emotions' }">
      <view class="sec-hd" @click="toggle('emotions')">
        <view class="sec-hd-left">
          <view class="accent-bar bar-emotions" />
          <text class="sec-title">情绪分析</text>
        </view>
        <text class="sec-arrow" :class="{ open: activeSection === 'emotions' }">▼</text>
      </view>
      <view class="sec-bd" v-show="activeSection === 'emotions'">
        <view class="emotion-tags"><view v-for="(em, i) in insights.emotions" :key="i" class="emotion-tag" :style="{ background: (em.color || '#fdf0ea'), color: (em.textColor || '#c56a4a') }">{{ em.label }}</view></view>
      </view>
    </view>

    <view v-if="insights.scripts && insights.scripts.length > 0" class="sec" :class="{ open: activeSection === 'scripts' }">
      <view class="sec-hd" @click="toggle('scripts')">
        <view class="sec-hd-left">
          <view class="accent-bar bar-scripts" />
          <text class="sec-title">沟通脚本</text>
          <text class="sec-badge">{{ insights.scripts.length }}步</text>
        </view>
        <text class="sec-arrow" :class="{ open: activeSection === 'scripts' }">▼</text>
      </view>
      <view class="sec-bd" v-show="activeSection === 'scripts'">
        <view v-for="(step, i) in insights.scripts" :key="i" class="script-card">
          <view class="script-hd"><view class="script-num">{{ step.step }}</view><text class="script-goal">{{ step.goal }}</text></view>
          <view class="script-bd"><text class="script-content">"{{ step.content }}"</text></view>
          <view class="script-actions">
            <view class="script-act" @click.stop="copyScript(step.content)"><text>复制</text></view>
            <view class="script-act" :class="{ active: favoritedSet.has(step.step) }" @click.stop="toggleFavorite(step)"><text>{{ favoritedSet.has(step.step) ? '已收藏' : '收藏' }}</text></view>
          </view>
        </view>
      </view>
    </view>

    <view v-if="insights.pitfalls && insights.pitfalls.length > 0" class="sec" :class="{ open: activeSection === 'pitfalls' }">
      <view class="sec-hd" @click="toggle('pitfalls')">
        <view class="sec-hd-left">
          <view class="accent-bar bar-pitfalls" />
          <text class="sec-title">常见误区</text>
          <text class="sec-badge">{{ insights.pitfalls.length }}条</text>
        </view>
        <text class="sec-arrow" :class="{ open: activeSection === 'pitfalls' }">▼</text>
      </view>
      <view class="sec-bd" v-show="activeSection === 'pitfalls'">
        <view v-for="(pf, i) in insights.pitfalls" :key="i" class="pit-row"><view class="pit-dot" /><text class="pit-text">{{ pf }}</text></view>
      </view>
    </view>

    <view v-if="insights.methodology" class="sec" :class="{ open: activeSection === 'methodology' }">
      <view class="sec-hd" @click="toggle('methodology')">
        <view class="sec-hd-left"><view class="accent-bar bar-methodology" /><text class="sec-title">方法论基础</text></view>
        <text class="sec-arrow" :class="{ open: activeSection === 'methodology' }">▼</text>
      </view>
      <view class="sec-bd" v-show="activeSection === 'methodology'"><text class="meth-text">{{ insights.methodology }}</text></view>
    </view>

    <view v-if="insights.principle" class="sec" :class="{ open: activeSection === 'principle' }">
      <view class="sec-hd" @click="toggle('principle')">
        <view class="sec-hd-left"><view class="accent-bar bar-principle" /><text class="sec-title">核心原则</text></view>
        <text class="sec-arrow" :class="{ open: activeSection === 'principle' }">▼</text>
      </view>
      <view class="sec-bd" v-show="activeSection === 'principle'"><text class="prin-text">{{ insights.principle }}</text></view>
    </view>

    <view v-if="fullText" class="sec ft-sec" :class="{ open: activeSection === 'fullText' }">
      <view class="sec-hd" @click="toggle('fullText')">
        <view class="sec-hd-left"><view class="accent-bar bar-fulltext" /><text class="sec-title ft-title">查看完整回复</text></view>
        <text class="sec-arrow" :class="{ open: activeSection === 'fullText' }">▼</text>
      </view>
      <view class="sec-bd" v-show="activeSection === 'fullText'"><text class="ft-content">{{ fullText }}</text></view>
    </view>

    <view v-if="streaming" class="streaming-bar">
      <view class="streaming-dots"><view class="sdot" /><view class="sdot" /><view class="sdot" /></view>
      <text class="streaming-label">正在生成完整回复...</text>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, watch, onUnmounted } from 'vue'

const props = defineProps({
  insights: { type: Object, default: () => ({}) },
  fullText: { type: String, default: '' },
  isThinking: { type: Boolean, default: false },
  streaming: { type: Boolean, default: false },
  preSections: { type: Array, default: () => [] },
  heartbeatCount: { type: Number, default: 0 }
})

const emit = defineEmits(['favorite', 'copy'])
const favoritedSet = new Set()
const activeSection = ref(null)

const hasAnySection = computed(() => {
  const i = props.insights
  return (i.emotions?.length > 0) || (i.scripts?.length > 0) || (i.pitfalls?.length > 0) || i.methodology || i.principle || props.fullText
})

const progressSteps = ['理解你的问题', '查阅育儿知识库', '结合孩子情况分析', '生成个性化建议']
const currentStep = ref(0); let stepTimer = null

function startProgressTimer() { stopProgressTimer(); currentStep.value = 0; const delays = [1500, 3500, 6000]; stepTimer = delays.map((delay, idx) => setTimeout(() => { currentStep.value = idx + 1 }, delay)) }
function stopProgressTimer() { if (stepTimer) { stepTimer.forEach(t => clearTimeout(t)); stepTimer = null } }

watch(() => props.isThinking, (thinking) => { if (thinking) startProgressTimer(); else { currentStep.value = progressSteps.length; stopProgressTimer() } }, { immediate: true })

// 后端心跳事件驱动进度条前进，但不超过倒数第二步（保留"生成建议"给 insights 到达时）
watch(() => props.heartbeatCount, () => {
  if (props.isThinking && currentStep.value < progressSteps.length - 1) {
    currentStep.value = Math.min(currentStep.value + 1, progressSteps.length - 1)
  }
})

onUnmounted(() => { stopProgressTimer() })

function toggle(key) { activeSection.value = activeSection.value === key ? null : key }
function toggleFavorite(step) { if (favoritedSet.has(step.step)) favoritedSet.delete(step.step); else { favoritedSet.add(step.step); uni.showToast({ title: '已添加到收藏', icon: 'success', duration: 1500 }) }; emit('favorite', { content: step.content, goal: step.goal, step: step.step }) }
function copyScript(text) { uni.setClipboardData({ data: text, success: () => { uni.showToast({ title: '已复制到剪贴板', icon: 'success', duration: 1500 }) } }); emit('copy', text) }
</script>

<style lang="scss" scoped>
// ── Card ──
.card {
  background: $surface;
  border-radius: var(--fm-radius-record);
  border: var(--fm-border-light);
  box-shadow: var(--fm-shadow-card);
  overflow: hidden;
}

// ── Section ──
.sec { border-bottom: 1.5rpx dashed rgba(196, 168, 130, 0.35); &:last-child { border-bottom: none; } &.open { background: $accent-soft; } }
.sec-hd { display: flex; align-items: center; justify-content: space-between; padding: 24rpx 28rpx; &:active { background: rgba(0,0,0,0.02); } }
.sec-hd-left { display: flex; align-items: center; gap: 12rpx; }
.accent-bar { width: 6rpx; height: 30rpx; border-radius: 3rpx; flex-shrink: 0; }
.bar-emotions { background: $fm-peach; }
.bar-scripts { background: $fm-butter; }
.bar-pitfalls { background: $fm-warning; }
.bar-methodology { background: $fm-mint; }
.bar-principle { background: $fm-lavender; }
.bar-fulltext { background: $fm-peach; }
.sec-title { font-size: 28rpx; font-weight: 600; color: $fg; }
.sec-badge {
  font-size: 22rpx;
  color: $fm-kraft-warm;
  background: $fm-kraft-soft;
  padding: 2rpx 14rpx;
  border-radius: var(--fm-radius-badge);
  border: 1.5rpx dashed $fm-kraft-warm;
  font-weight: 600;
}
.sec-arrow { font-size: 18rpx; color: $muted; transition: transform 0.25s; &.open { transform: rotate(180deg); } }
.sec-bd { padding: 0 28rpx 28rpx 56rpx; animation: fadeSlideIn 0.2s ease-out; }
@keyframes fadeSlideIn { from { opacity: 0; transform: translateY(-6rpx); } to { opacity: 1; transform: translateY(0); } }

// ── Emotions ──
.emotion-tags { display: flex; gap: 14rpx; flex-wrap: wrap; }
.emotion-tag {
  padding: 8rpx 22rpx;
  border-radius: var(--fm-radius-badge);
  font-size: 24rpx;
  font-weight: 600;
  border: 1.5rpx dashed currentColor;
}

// ── Script Cards ──
.script-card {
  background: $fm-butter-soft;
  border-radius: var(--fm-radius-input);
  padding: 20rpx 24rpx;
  margin-bottom: 14rpx;
  border: 1.5rpx dashed rgba(240, 216, 117, 0.6);
  &:last-child { margin-bottom: 0; }
}
.script-hd { display: flex; align-items: center; gap: 14rpx; margin-bottom: 14rpx; }
.script-num {
  width: 44rpx;
  height: 44rpx;
  border-radius: var(--fm-radius-avatar);
  background: $fm-peach;
  color: #fff;
  font-size: 24rpx;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  box-shadow: var(--fm-shadow-xs);
}
.script-goal { font-size: 26rpx; font-weight: 600; color: $fg; }
.script-bd { margin-bottom: 16rpx; }
.script-content { font-size: 28rpx; color: $fm-peach-deep; line-height: 1.6; font-style: italic; }
.script-actions { display: flex; justify-content: flex-end; gap: 20rpx; }
.script-act {
  display: flex;
  align-items: center;
  gap: 6rpx;
  padding: 8rpx 20rpx;
  border-radius: var(--fm-radius-badge);
  background: $fm-card;
  border: 1.5rpx dashed $fm-kraft-border;
  font-size: 22rpx;
  color: $fm-ink-soft;
  font-weight: 500;
  &:active { background: $fm-kraft-soft; }
  &.active {
    background: $fm-warning-soft;
    border-color: $fm-warning;
    color: $fm-warning;
  }
}

// ── Pitfalls ──
.pit-row {
  display: flex;
  align-items: flex-start;
  gap: 16rpx;
  padding: 14rpx 0;
  border-bottom: 1.5rpx dashed rgba(196, 168, 130, 0.3);
  &:last-child { border-bottom: none; }
}
.pit-dot { width: 10rpx; height: 10rpx; border-radius: 50%; background: $fm-warning; margin-top: 10rpx; flex-shrink: 0; }
.pit-text { font-size: 26rpx; color: $fg; line-height: 1.6; flex: 1; }

// ── Methodology / Principle ──
.meth-text { font-size: 26rpx; color: $fm-ink-soft; line-height: 1.7; }
.prin-text { font-size: 28rpx; color: $fm-lavender; line-height: 1.7; font-weight: 500; }

// ── Full Text ──
.ft-sec {
  background: $fm-peach-soft;
  border-radius: var(--fm-radius-input);
  margin: 8rpx 12rpx 12rpx;
  border: 1.5rpx dashed rgba(232, 129, 90, 0.35);
}
.ft-title { color: $fm-peach-deep !important; font-weight: 700 !important; }
.ft-content { font-size: 26rpx; color: $fg; line-height: 1.75; white-space: pre-wrap; word-break: break-word; }

// ── Streaming ──
.streaming-bar {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 14rpx;
  padding: 20rpx 28rpx;
  background: $fm-peach-soft;
  border-top: 1.5rpx dashed rgba(232, 129, 90, 0.3);
}
.streaming-dots { display: flex; gap: 8rpx; }
.sdot {
  width: 12rpx;
  height: 12rpx;
  border-radius: 50%;
  animation: fmDotBounce 1.4s ease-in-out infinite;
  &:nth-child(1) { background: $fm-peach; animation-delay: -0.32s; }
  &:nth-child(2) { background: $fm-mint; animation-delay: -0.16s; }
  &:nth-child(3) { background: $fm-lavender; }
}
.streaming-label { font-size: 24rpx; color: $fm-peach-deep; font-weight: 500; }

// ── Thinking ──
.thinking-card { padding: 44rpx; text-align: center; }
.thinking-row { display: flex; align-items: center; justify-content: center; gap: 16rpx; }
.thinking-dots { display: flex; gap: 8rpx; }
.tdot {
  width: 14rpx;
  height: 14rpx;
  border-radius: 50%;
  animation: fmDotBounce 1.4s ease-in-out infinite;
  &:nth-child(1) { background: $fm-peach; animation-delay: -0.32s; }
  &:nth-child(2) { background: $fm-mint; animation-delay: -0.16s; }
  &:nth-child(3) { background: $fm-lavender; }
}
.thinking-text { font-size: 26rpx; color: $muted; }

@keyframes pulse { 0%, 80%, 100% { opacity: 0.2; transform: scale(0.8); } 40% { opacity: 1; transform: scale(1); } }

// ── Skeleton ──
.skeleton-card .sec-hd { opacity: 0.7; }
.sk-icon { width: 28rpx; height: 28rpx; border-radius: 6rpx; background: $fm-kraft-soft; animation: shimmer 1.5s ease-in-out infinite; }
.sk-line { height: 24rpx; border-radius: 6rpx; background: $fm-kraft-soft; animation: shimmer 1.5s ease-in-out infinite; }
.sk-title { width: 120rpx; } .sk-goal { width: 100rpx; } .sk-content { width: 100%; height: 48rpx; margin-top: 12rpx; }
.sk-pit { flex: 1; height: 28rpx; } .sk-meth { width: 240rpx; height: 28rpx; } .sk-prin { width: 200rpx; height: 32rpx; }
.sk-badge { width: 60rpx; height: 24rpx; border-radius: var(--fm-radius-badge); background: $fm-kraft-soft; animation: shimmer 1.5s ease-in-out infinite; }
.sk-arrow { width: 18rpx; height: 18rpx; border-radius: 4rpx; background: $fm-kraft-soft; animation: shimmer 1.5s ease-in-out infinite; }
.sk-tag { width: 100rpx; height: 44rpx; border-radius: var(--fm-radius-badge); background: $fm-kraft-soft; animation: shimmer 1.5s ease-in-out infinite; }
.sk-script { background: $fm-kraft-soft; border-radius: var(--fm-radius-input); padding: 20rpx 24rpx; margin-bottom: 14rpx; animation: shimmer 1.5s ease-in-out infinite; }
.sk-step { width: 40rpx; height: 40rpx; border-radius: 50%; background: $fm-kraft-border; }

@keyframes shimmer { 0% { opacity: 0.5; } 50% { opacity: 1; } 100% { opacity: 0.5; } }

// ── Progress Steps ──
.progress-steps { display: flex; align-items: flex-start; justify-content: center; padding: 16rpx 24rpx 8rpx; gap: 0; }
.step { display: flex; flex-direction: column; align-items: center; flex: 1; position: relative; }
.step-dot {
  width: 44rpx;
  height: 44rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20rpx;
  font-weight: 600;
  background: $fm-kraft-soft;
  color: $fm-pencil;
  transition: all 0.3s ease;
  border: 1.5rpx dashed $fm-kraft-border;
  &.active {
    background: $fm-peach;
    color: #fff;
    border-color: $fm-peach;
    border-style: solid;
    box-shadow: var(--fm-shadow-btn);
  }
  &.done {
    background: $fm-peach;
    color: #fff;
    border-color: $fm-peach;
    border-style: solid;
  }
}
.step-check { font-size: 18rpx; font-weight: 700; }
.step-inner { width: 10rpx; height: 10rpx; border-radius: 50%; background: currentColor; }
.step-label { font-size: 18rpx; margin-top: 8rpx; text-align: center; line-height: 1.3; max-width: 100rpx; word-break: break-all; transition: color 0.3s ease; color: $muted; &.on { color: $fg; font-weight: 600; } }
.step-line { position: absolute; top: 22rpx; left: calc(50% + 32rpx); width: calc(100% - 64rpx); height: 2rpx; background: repeating-linear-gradient(90deg, transparent, transparent 3rpx, $fm-kraft-border 3rpx, $fm-kraft-border 6rpx); transition: background 0.3s ease; &.done { background: $fm-peach; } }
</style>
