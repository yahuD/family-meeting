<template>
  <!-- 进度步骤条：让用户知道 AI 正在做什么 -->
  <view v-if="isThinking" class="progress-steps">
    <view v-for="(step, idx) in progressSteps" :key="idx" class="progress-step">
      <view class="step-indicator" :class="{ done: idx < currentStep, active: idx === currentStep }">
        <text v-if="idx < currentStep" class="step-check">✓</text>
        <view v-else class="step-dot" />
      </view>
      <text class="step-label" :class="{ active: idx <= currentStep, muted: idx > currentStep }">{{ step }}</text>
      <view v-if="idx < progressSteps.length - 1" class="step-connector" :class="{ done: idx < currentStep }" />
    </view>
  </view>

  <!-- 骨架态：pre_insights 已到达，真实 insights 尚未完成 -->
  <view v-if="isThinking && preSections && preSections.length > 0" class="insight-card skeleton-card">
    <view v-for="section in preSections" :key="section" class="section">
      <view class="section-header">
        <view class="section-header-left">
          <view class="accent" :class="'accent-' + section" />
          <view class="skeleton-icon" />
          <view class="skeleton-text skeleton-text-title" />
          <view v-if="section === 'scripts' || section === 'pitfalls'" class="skeleton-badge" />
        </view>
        <view class="skeleton-arrow" />
      </view>
      <view class="section-body">
        <!-- Emotions skeleton -->
        <view v-if="section === 'emotions'" class="emotion-tags">
          <view class="skeleton-tag" v-for="i in 2" :key="i" />
        </view>
        <!-- Scripts skeleton -->
        <view v-if="section === 'scripts'" class="skeleton-script-card" v-for="i in 2" :key="i">
          <view class="skeleton-script-header">
            <view class="skeleton-step-badge" />
            <view class="skeleton-text skeleton-text-goal" />
          </view>
          <view class="skeleton-text skeleton-text-content" />
        </view>
        <!-- Pitfalls skeleton -->
        <view v-if="section === 'pitfalls'" v-for="i in 2" :key="i" class="pitfall-row">
          <view class="pitfall-marker" />
          <view class="skeleton-text skeleton-text-pitfall" />
        </view>
        <!-- Methodology skeleton -->
        <view v-if="section === 'methodology'" class="skeleton-text skeleton-text-methodology" />
        <!-- Principle skeleton -->
        <view v-if="section === 'principle'" class="skeleton-text skeleton-text-principle" />
      </view>
    </view>
  </view>

  <!-- 加载态：无骨架信息，显示传统等待动画 -->
  <view v-else-if="isThinking" class="insight-card">
    <view class="section section-fulltext">
      <view class="section-header">
        <view class="section-header-left">
          <text class="section-icon">📄</text>
          <text class="section-title">AI 正在生成回复...</text>
        </view>
      </view>
      <view class="section-body">
        <view class="thinking-inline">
          <view class="thinking-dots">
            <view class="dot" />
            <view class="dot" />
            <view class="dot" />
          </view>
          <text class="thinking-label">根据您的提问，正在检索最佳实践...</text>
        </view>
      </view>
    </view>
  </view>

  <!-- 完成态：统一单卡片，手风琴式折叠 -->
  <view v-else-if="hasAnySection" class="insight-card">
    <!-- 情绪分析 -->
    <view v-if="insights.emotions && insights.emotions.length > 0" class="section" :class="{ 'is-open': activeSection === 'emotions' }">
      <view class="section-header" @click="toggle('emotions')">
        <view class="section-header-left">
          <view class="accent accent-emotions" />
          <text class="section-icon">😊</text>
          <text class="section-title">情绪分析</text>
        </view>
        <text class="section-arrow" :class="{ open: activeSection === 'emotions' }">▼</text>
      </view>
      <view class="section-body" v-show="activeSection === 'emotions'">
        <view class="emotion-tags">
          <view
            v-for="(em, i) in insights.emotions"
            :key="i"
            class="emotion-tag"
            :style="{ background: em.color || '#FFF5F3', color: em.textColor || '#E55A4A' }"
          >
            {{ em.label }}
          </view>
        </view>
      </view>
    </view>

    <!-- 沟通脚本 -->
    <view v-if="insights.scripts && insights.scripts.length > 0" class="section" :class="{ 'is-open': activeSection === 'scripts' }">
      <view class="section-header" @click="toggle('scripts')">
        <view class="section-header-left">
          <view class="accent accent-scripts" />
          <text class="section-icon">📋</text>
          <text class="section-title">沟通脚本</text>
          <text class="section-badge">{{ insights.scripts.length }}步</text>
        </view>
        <text class="section-arrow" :class="{ open: activeSection === 'scripts' }">▼</text>
      </view>
      <view class="section-body" v-show="activeSection === 'scripts'">
        <view v-for="(step, i) in insights.scripts" :key="i" class="script-card">
          <view class="script-card-header">
            <view class="script-step-badge">{{ step.step }}</view>
            <text class="script-goal">{{ step.goal }}</text>
          </view>
          <view class="script-card-body">
            <text class="script-content">"{{ step.content }}"</text>
          </view>
          <view class="script-card-actions">
            <view class="script-action" @click.stop="copyScript(step.content)">
              <text class="action-icon">📋</text>
              <text class="action-label">复制</text>
            </view>
            <view
              class="script-action"
              :class="{ active: favoritedSet.has(step.step) }"
              @click.stop="toggleFavorite(step)"
            >
              <text class="action-icon">{{ favoritedSet.has(step.step) ? '⭐' : '☆' }}</text>
              <text class="action-label">{{ favoritedSet.has(step.step) ? '已收藏' : '收藏' }}</text>
            </view>
          </view>
        </view>
      </view>
    </view>

    <!-- 常见误区 -->
    <view v-if="insights.pitfalls && insights.pitfalls.length > 0" class="section" :class="{ 'is-open': activeSection === 'pitfalls' }">
      <view class="section-header" @click="toggle('pitfalls')">
        <view class="section-header-left">
          <view class="accent accent-pitfalls" />
          <text class="section-icon">⚠️</text>
          <text class="section-title">常见误区</text>
          <text class="section-badge">{{ insights.pitfalls.length }}条</text>
        </view>
        <text class="section-arrow" :class="{ open: activeSection === 'pitfalls' }">▼</text>
      </view>
      <view class="section-body" v-show="activeSection === 'pitfalls'">
        <view v-for="(pf, i) in insights.pitfalls" :key="i" class="pitfall-row">
          <view class="pitfall-marker" />
          <text class="pitfall-text">{{ pf }}</text>
        </view>
      </view>
    </view>

    <!-- 方法论 -->
    <view v-if="insights.methodology" class="section" :class="{ 'is-open': activeSection === 'methodology' }">
      <view class="section-header" @click="toggle('methodology')">
        <view class="section-header-left">
          <view class="accent accent-methodology" />
          <text class="section-icon">📖</text>
          <text class="section-title">方法论基础</text>
        </view>
        <text class="section-arrow" :class="{ open: activeSection === 'methodology' }">▼</text>
      </view>
      <view class="section-body" v-show="activeSection === 'methodology'">
        <text class="methodology-text">{{ insights.methodology }}</text>
      </view>
    </view>

    <!-- 核心原则 -->
    <view v-if="insights.principle" class="section" :class="{ 'is-open': activeSection === 'principle' }">
      <view class="section-header" @click="toggle('principle')">
        <view class="section-header-left">
          <view class="accent accent-principle" />
          <text class="section-icon">💡</text>
          <text class="section-title">核心原则</text>
        </view>
        <text class="section-arrow" :class="{ open: activeSection === 'principle' }">▼</text>
      </view>
      <view class="section-body" v-show="activeSection === 'principle'">
        <text class="principle-text">{{ insights.principle }}</text>
      </view>
    </view>

    <!-- 查看完整回复 -->
    <view v-if="fullText" class="section section-fulltext fulltext-highlight" :class="{ 'is-open': activeSection === 'fullText' }">
      <view class="section-header" @click="toggle('fullText')">
        <view class="section-header-left">
          <view class="accent accent-fulltext" />
          <text class="section-icon">📄</text>
          <text class="section-title fulltext-title">查看完整回复</text>
          <view class="fulltext-dot" />
        </view>
        <text class="section-arrow" :class="{ open: activeSection === 'fullText' }">▼</text>
      </view>
      <view class="section-body" v-show="activeSection === 'fullText'">
        <text class="fulltext-content">{{ fullText }}</text>
      </view>
    </view>

    <!-- Streaming 提示：卡片已展示，完整回复仍在生成中 -->
    <view v-if="streaming" class="streaming-bar">
      <view class="streaming-dots">
        <view class="sdot" />
        <view class="sdot" />
        <view class="sdot" />
      </view>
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
  preSections: { type: Array, default: () => [] }
})

const emit = defineEmits(['favorite', 'copy'])

const favoritedSet = new Set()

const activeSection = ref(null)

const hasAnySection = computed(() => {
  const i = props.insights
  return (i.emotions?.length > 0) ||
    (i.scripts?.length > 0) ||
    (i.pitfalls?.length > 0) ||
    i.methodology ||
    i.principle ||
    props.fullText
})

// ── 进度步骤条 ──
const progressSteps = ['理解你的问题', '查阅育儿知识库', '结合孩子情况分析', '生成个性化建议']
const currentStep = ref(0)
let stepTimer = null

function startProgressTimer() {
  stopProgressTimer()
  currentStep.value = 0
  // 模拟步骤推进：T+0=步骤0, T+1.5s=步骤1, T+3.5s=步骤2, T+6s=步骤3
  const delays = [1500, 3500, 6000]
  stepTimer = delays.map((delay, idx) => {
    return setTimeout(() => {
      currentStep.value = idx + 1
    }, delay)
  })
}

function stopProgressTimer() {
  if (stepTimer) {
    stepTimer.forEach(t => clearTimeout(t))
    stepTimer = null
  }
}

watch(() => props.isThinking, (thinking) => {
  if (thinking) {
    startProgressTimer()
  } else {
    // AI 回复完成时，所有步骤标记完成
    currentStep.value = progressSteps.length
    stopProgressTimer()
  }
}, { immediate: true })

onUnmounted(() => {
  stopProgressTimer()
})

function toggle(key) {
  activeSection.value = activeSection.value === key ? null : key
}

function toggleFavorite(step) {
  if (favoritedSet.has(step.step)) {
    favoritedSet.delete(step.step)
  } else {
    favoritedSet.add(step.step)
    uni.showToast({ title: '已添加到收藏', icon: 'success', duration: 1500 })
  }
  emit('favorite', { content: step.content, goal: step.goal, step: step.step })
}

function copyScript(text) {
  uni.setClipboardData({
    data: text,
    success: () => {
      uni.showToast({ title: '已复制到剪贴板', icon: 'success', duration: 1500 })
    }
  })
  emit('copy', text)
}
</script>

<style scoped>
/* ── Card Shell ── */
.insight-card {
  background: #FFFFFF;
  border-radius: 20rpx;
  box-shadow: 0 2rpx 16rpx rgba(0, 0, 0, 0.06);
  overflow: hidden;
}

/* ── Section ── */
.section + .section {
  border-top: 1rpx solid rgba(0, 0, 0, 0.05);
}

.section.is-open {
  background: #FAFBFF;
}

/* ── Section Header ── */
.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx 28rpx;
}

.section-header:active {
  background: rgba(0, 0, 0, 0.015);
}

.section-header-left {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

/* Colored accent bar */
.accent {
  width: 4rpx;
  height: 32rpx;
  border-radius: 2rpx;
  flex-shrink: 0;
}

.accent-emotions  { background: var(--insight-emotions, #FF8E7A); }
.accent-scripts   { background: var(--insight-scripts, #F59E4B); }
.accent-pitfalls  { background: var(--insight-pitfalls, #FFD93D); }
.accent-methodology { background: var(--insight-methodology, #6DBB8A); }
.accent-principle { background: var(--insight-principle, #E8B84B); }
.accent-fulltext  { background: var(--color-primary-200, #FFD5CE); }

.section-icon {
  font-size: 28rpx;
  line-height: 1;
}

.section-title {
  font-size: 28rpx;
  font-weight: 600;
  color: var(--text-primary);
}

.section-title.muted {
  color: var(--text-tertiary);
  font-weight: 500;
}

.section-badge {
  font-size: 22rpx;
  color: var(--text-tertiary);
  background: rgba(0, 0, 0, 0.04);
  padding: 2rpx 14rpx;
  border-radius: 20rpx;
}

.section-arrow {
  font-size: 18rpx;
  color: var(--text-tertiary);
  transition: transform 0.25s;
}

.section-arrow.open {
  transform: rotate(180deg);
}

/* ── Section Body ── */
.section-body {
  padding: 0 28rpx 28rpx 56rpx;
  animation: fadeSlideIn 0.2s ease-out;
}

@keyframes fadeSlideIn {
  from { opacity: 0; transform: translateY(-6rpx); }
  to { opacity: 1; transform: translateY(0); }
}

/* ── Emotion Tags ── */
.emotion-tags {
  display: flex;
  gap: 14rpx;
  flex-wrap: wrap;
}

.emotion-tag {
  padding: 10rpx 24rpx;
  border-radius: 24rpx;
  font-size: 26rpx;
  font-weight: 600;
}

/* ── Script Cards ── */
.script-card {
  background: var(--color-primary-50, #FFF5F3);
  border-radius: 16rpx;
  padding: 20rpx 24rpx;
  margin-bottom: 14rpx;
  border: 1rpx solid var(--color-primary-100, #FFE8E4);
}

.script-card:last-child { margin-bottom: 0; }

.script-card-header {
  display: flex;
  align-items: center;
  gap: 14rpx;
  margin-bottom: 14rpx;
}

.script-step-badge {
  width: 40rpx;
  height: 40rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--insight-scripts, #F59E4B), var(--color-secondary-dark, #D4853A));
  color: #FFF;
  font-size: 24rpx;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.script-goal {
  font-size: 26rpx;
  font-weight: 600;
  color: var(--text-primary);
}

.script-card-body {
  margin-bottom: 16rpx;
}

.script-content {
  font-size: 28rpx;
  color: var(--insight-scripts, #F59E4B);
  line-height: 1.6;
  font-style: italic;
}

.script-card-actions {
  display: flex;
  justify-content: flex-end;
  gap: 20rpx;
}

.script-action {
  display: flex;
  align-items: center;
  gap: 6rpx;
  padding: 8rpx 18rpx;
  border-radius: 16rpx;
  background: #FFF;
  border: 1rpx solid rgba(0, 0, 0, 0.08);
}

.script-action:active { background: #F0F0F0; }

.script-action.active {
  background: var(--color-fun-50, #FFFCF0);
  border-color: var(--color-fun, #FFD93D);
}

.action-icon { font-size: 24rpx; }

.action-label {
  font-size: 22rpx;
  color: var(--text-secondary);
  font-weight: 500;
}

/* ── Pitfalls ── */
.pitfall-row {
  display: flex;
  align-items: flex-start;
  gap: 16rpx;
  padding: 14rpx 0;
  border-bottom: 1rpx solid rgba(0, 0, 0, 0.04);
}

.pitfall-row:last-child { border-bottom: none; }

.pitfall-marker {
  width: 8rpx;
  height: 8rpx;
  border-radius: 50%;
  background: var(--insight-pitfalls, #FFD93D);
  margin-top: 10rpx;
  flex-shrink: 0;
}

.pitfall-text {
  font-size: 26rpx;
  color: var(--text-primary);
  line-height: 1.6;
  flex: 1;
}

/* ── Methodology ── */
.methodology-text {
  font-size: 26rpx;
  color: var(--text-secondary);
  line-height: 1.7;
}

/* ── Principle ── */
.principle-text {
  font-size: 28rpx;
  color: var(--insight-principle, #E8B84B);
  line-height: 1.7;
  font-weight: 500;
}

/* ── Full Text ── */
.section-fulltext.fulltext-highlight {
  background: linear-gradient(180deg, #FFFBF5 0%, #FAFBFF 100%);
  border: 2rpx solid var(--color-primary-100, #FFE8E4);
  border-radius: 16rpx;
  margin: 8rpx 12rpx 12rpx;
}

.fulltext-title {
  color: var(--color-primary-dark, #D43D2E) !important;
  font-weight: 700 !important;
}

.fulltext-dot {
  width: 14rpx;
  height: 14rpx;
  border-radius: 50%;
  background: var(--color-primary, #FF6B5B);
  animation: fulltextPulse 2s ease-in-out infinite;
}

@keyframes fulltextPulse {
  0%, 100% { opacity: 0.3; transform: scale(0.8); }
  50% { opacity: 1; transform: scale(1.1); }
}

.section-fulltext .section-body {
  padding-left: 56rpx;
}

/* ── Streaming Bar ── */
.streaming-bar {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 14rpx;
  padding: 20rpx 28rpx;
  background: linear-gradient(90deg, rgba(255, 107, 91, 0.04), rgba(255, 107, 91, 0.08), rgba(255, 107, 91, 0.04));
  border-top: 1rpx solid rgba(255, 107, 91, 0.12);
}

.streaming-dots {
  display: flex;
  gap: 8rpx;
}

.sdot {
  width: 10rpx;
  height: 10rpx;
  border-radius: 50%;
  background: var(--color-primary, #FF6B5B);
  animation: pulse 1.4s ease-in-out infinite;
}

.sdot:nth-child(2) { animation-delay: 0.2s; }
.sdot:nth-child(3) { animation-delay: 0.4s; }

.streaming-label {
  font-size: 24rpx;
  color: var(--color-primary, #FF6B5B);
  font-weight: 500;
}

.fulltext-content {
  font-size: 26rpx;
  color: var(--text-secondary);
  line-height: 1.75;
  white-space: pre-wrap;
  word-break: break-word;
}

/* ── Thinking Inline ── */
.thinking-inline {
  display: flex;
  align-items: center;
  gap: 16rpx;
  padding-left: 28rpx;
}

.thinking-dots {
  display: flex;
  gap: 8rpx;
}

.dot {
  width: 12rpx;
  height: 12rpx;
  border-radius: 50%;
  background: var(--color-primary, #FF6B5B);
  animation: pulse 1.4s ease-in-out infinite;
}

.dot:nth-child(2) { animation-delay: 0.2s; }
.dot:nth-child(3) { animation-delay: 0.4s; }

@keyframes pulse {
  0%, 80%, 100% { opacity: 0.3; transform: scale(0.8); }
  40% { opacity: 1; transform: scale(1); }
}

.thinking-label {
  font-size: 26rpx;
  color: var(--text-tertiary);
}

/* ── Skeleton / Shimmer ── */
.skeleton-card .section-header {
  opacity: 0.7;
}

.skeleton-icon {
  width: 28rpx;
  height: 28rpx;
  border-radius: 6rpx;
  background: var(--shimmer-base, #E8ECF1);
  animation: shimmer 1.5s ease-in-out infinite;
}

.skeleton-text {
  height: 24rpx;
  border-radius: 6rpx;
  background: var(--shimmer-base, #E8ECF1);
  animation: shimmer 1.5s ease-in-out infinite;
}

.skeleton-text-title { width: 120rpx; }
.skeleton-text-goal { width: 100rpx; }
.skeleton-text-content { width: 100%; height: 48rpx; margin-top: 12rpx; }
.skeleton-text-pitfall { flex: 1; height: 28rpx; }
.skeleton-text-methodology { width: 240rpx; height: 28rpx; }
.skeleton-text-principle { width: 200rpx; height: 32rpx; }

.skeleton-badge {
  width: 60rpx;
  height: 24rpx;
  border-radius: 20rpx;
  background: var(--shimmer-base, #E8ECF1);
  animation: shimmer 1.5s ease-in-out infinite;
}

.skeleton-arrow {
  width: 18rpx;
  height: 18rpx;
  border-radius: 4rpx;
  background: var(--shimmer-base, #E8ECF1);
  animation: shimmer 1.5s ease-in-out infinite;
}

.skeleton-tag {
  width: 100rpx;
  height: 44rpx;
  border-radius: 24rpx;
  background: var(--shimmer-base, #E8ECF1);
  animation: shimmer 1.5s ease-in-out infinite;
}

.skeleton-script-card {
  background: var(--shimmer-base, #E8ECF1);
  border-radius: 16rpx;
  padding: 20rpx 24rpx;
  margin-bottom: 14rpx;
  animation: shimmer 1.5s ease-in-out infinite;
}

.skeleton-script-header {
  display: flex;
  align-items: center;
  gap: 14rpx;
  margin-bottom: 12rpx;
}

.skeleton-step-badge {
  width: 40rpx;
  height: 40rpx;
  border-radius: 50%;
  background: var(--shimmer-bar, #DDE2E8);
}

@keyframes shimmer {
  0% { opacity: 0.5; }
  50% { opacity: 1; }
  100% { opacity: 0.5; }
}

/* ── Progress Steps ── */
.progress-steps {
  display: flex;
  align-items: flex-start;
  justify-content: center;
  padding: 16rpx 24rpx 8rpx;
  gap: 0;
}

.progress-step {
  display: flex;
  flex-direction: column;
  align-items: center;
  flex: 1;
  position: relative;
}

.step-indicator {
  width: 40rpx;
  height: 40rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20rpx;
  font-weight: 600;
  background: rgba(0, 0, 0, 0.04);
  color: var(--text-tertiary);
  transition: all 0.3s ease;
}

.step-indicator.active {
  background: linear-gradient(135deg, var(--color-primary, #FF6B5B), var(--color-primary-dark, #E55A4A));
  color: #FFF;
  box-shadow: 0 2rpx 12rpx rgba(255, 107, 91, 0.3);
}

.step-indicator.done {
  background: var(--color-primary, #FF6B5B);
  color: #FFF;
}

.step-check {
  font-size: 18rpx;
  font-weight: 700;
}

.step-dot {
  width: 10rpx;
  height: 10rpx;
  border-radius: 50%;
  background: currentColor;
}

.step-label {
  font-size: 18rpx;
  margin-top: 8rpx;
  text-align: center;
  line-height: 1.3;
  max-width: 100rpx;
  word-break: break-all;
  transition: color 0.3s ease;
}

.step-label.active {
  color: var(--text-primary);
  font-weight: 600;
}

.step-label.muted {
  color: var(--text-quaternary, #B0B0B0);
}

.step-connector {
  position: absolute;
  top: 20rpx;
  left: calc(50% + 28rpx);
  width: calc(100% - 56rpx);
  height: 2rpx;
  background: rgba(0, 0, 0, 0.06);
  transition: background 0.3s ease;
}

.step-connector.done {
  background: var(--color-primary, #FF6B5B);
}
</style>
