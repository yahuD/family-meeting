<template>
  <view class="moment-page">
    <!-- Header -->
    <view class="moment-header">
      <text class="header-title">一刻</text>
    </view>

    <scroll-view class="moment-content" scroll-y>
      <!-- Week Progress Card -->
      <view v-if="challengeStore.currentChallenge" class="fade-in">
        <challenge-card
          :challenge="challengeStore.currentChallenge"
          :progress="challengeStore.currentProgress"
          :dayLabels="challengeStore.dayLabels"
          :getDayStatus="challengeStore.getDayStatus"
          :weekLabel="currentWeekLabel"
        />
      </view>

      <!-- Empty state when no challenge -->
      <view v-else class="no-challenge-card fade-in">
        <view class="no-challenge-glow" />
        <view class="no-challenge-icon">
          <text>🎯</text>
        </view>
        <text class="no-challenge-title">还未开始挑战</text>
        <text class="no-challenge-desc">选择一个亲子成长挑战，\n每天一点点，坚持带来改变</text>
        <view class="start-challenge-btn" @click="challengeStore.openEnrollModal()">
          <text class="sc-btn-text">开始第一个挑战</text>
          <text class="sc-btn-arrow">→</text>
        </view>
      </view>

      <!-- Today Check-in -->
      <view v-if="challengeStore.currentChallenge" class="checkin-section fade-in">
        <view class="section-accent" />
        <view class="checkin-card">
          <view class="cc-header">
            <text class="cc-title">今日打卡</text>
            <text class="cc-date">{{ todayDateStr }} · {{ challengeDayLabel }}</text>
          </view>

          <!-- Toggle buttons -->
          <view class="checkin-toggle">
            <button
              class="toggle-btn done"
              :class="{ active: challengeStore.todayCheckin === 'done' }"
              @click="doCheckin('done')"
              hover-class="none"
            >
              <text class="toggle-icon">✓</text>
              <text>我做到了</text>
            </button>
            <button
              class="toggle-btn miss"
              :class="{ active: challengeStore.todayCheckin === 'miss' }"
              @click="doCheckin('miss')"
              hover-class="none"
            >
              <text class="toggle-icon">—</text>
              <text>今天没做到</text>
            </button>
          </view>

          <!-- Note input -->
          <textarea
            v-if="challengeStore.todayCheckin"
            class="checkin-note"
            v-model="checkinNote"
            placeholder="记录今天的心得（可选）..."
            :maxlength="500"
          />

          <!-- Voice record button -->
          <view
            v-if="challengeStore.todayCheckin"
            class="checkin-voice-row"
          >
            <voice-recorder
              v-if="showCheckinVoiceRecorder"
              @transcribed="onCheckinVoiceTranscribed"
            />
            <button v-else class="checkin-voice-btn" @click="showCheckinVoiceRecorder = true" hover-class="none">
              <text class="voice-icon">🎤</text>
              <text>语音记录</text>
            </button>
          </view>

          <!-- AI encouragement -->
          <view
            v-if="challengeStore.todayCheckin && showEncouragement"
            class="ai-encourage animated"
          >
            <text>💬 "{{ encouragementText }}"</text>
          </view>
        </view>
      </view>

      <!-- History Timeline -->
      <view v-if="challengeStore.history.length > 0" class="history-section">
        <view class="history-title-row">
          <text class="history-dot" />
          <text class="timeline-title">历史挑战</text>
        </view>

        <view class="timeline-track">
          <view
            v-for="(item, idx) in challengeStore.history"
            :key="item.id"
            class="timeline-item"
            :class="{ 'timeline-first': idx === 0, 'timeline-last': idx === challengeStore.history.length - 1 }"
            @click="openChallengeDetail(item)"
          >
            <view class="ti-node">
              <view class="ti-node-inner" />
            </view>
            <view class="ti-card">
              <view class="ti-card-top">
                <text class="ti-week">第{{ item.week }}周 · {{ item.year }}年</text>
                <view class="ti-badge" :class="rateBadgeClass(item.completionRate)">
                  {{ item.completionRate }}/7
                </view>
              </view>
              <text class="ti-title">{{ item.title }}</text>
              <text class="ti-review">{{ item.review }}</text>
            </view>
          </view>
        </view>
      </view>

      <!-- Start new challenge button -->
      <view
        v-if="challengeStore.currentChallenge"
        class="new-challenge-btn"
        @click="challengeStore.openEnrollModal()"
      >
        <text>🎯 开始新挑战</text>
      </view>
    </scroll-view>

    <!-- Challenge Selection Modal -->
    <view
      class="challenge-modal-overlay"
      :class="{ show: challengeStore.showEnrollModal }"
      @click="challengeStore.closeEnrollModal()"
    >
      <view
        class="challenge-modal-content"
        @click.stop
      >
        <view class="modal-handle" />
        <text class="cm-title">选择本周挑战</text>
        <text class="cm-sub">AI 根据你的情况为你推荐以下挑战</text>

        <view
          v-for="tmpl in challengeStore.templates"
          :key="tmpl.id"
          class="cm-template"
          :class="{ selected: challengeStore.selectedTemplate?.id === tmpl.id }"
          @click="challengeStore.selectTemplate(tmpl)"
        >
          <view class="cmt-left">
            <image class="cmt-icon-img" :src="tmpl.categoryIcon" mode="aspectFit" />
          </view>
          <view class="cmt-body">
            <view class="cmt-top-row">
              <text class="cmt-title">{{ tmpl.title }}</text>
              <text class="cmt-cat">{{ tmpl.category }}</text>
            </view>
            <text class="cmt-desc">{{ tmpl.desc }}</text>
            <text class="cmt-meta">{{ difficultyLabel(tmpl.difficulty) }} · {{ tmpl.duration }}</text>
          </view>
          <view v-if="challengeStore.selectedTemplate?.id === tmpl.id" class="cmt-check">
            <text>✓</text>
          </view>
        </view>

        <button
          class="cm-start-btn"
          :disabled="!challengeStore.selectedTemplate"
          @click="onEnroll"
          hover-class="none"
        >
          开始本周挑战
        </button>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useChallengeStore } from '@/store/challenge'
import { useUserStore } from '@/store/user'
import ChallengeCard from '@/components/challenge-card/challenge-card.vue'
import VoiceRecorder from '@/components/voice-recorder/voice-recorder.vue'

const challengeStore = useChallengeStore()
const userStore = useUserStore()

const checkinNote = ref('')
const showCheckinVoiceRecorder = ref(false)
const showEncouragement = ref(false)
const encouragementText = ref('')

// ── Computed ──
const todayDateStr = computed(() => {
  const d = new Date()
  const weekDays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  return `${d.getMonth() + 1}月${d.getDate()}日 · ${weekDays[d.getDay()]}`
})

const challengeDayLabel = computed(() => {
  const now = new Date()
  const start = challengeStore.currentChallenge?.startDate
  if (!start) return '挑战中'
  const startD = new Date(start)
  const diff = Math.floor((now - startD) / 86400000) + 1
  return `挑战第 ${Math.min(diff, 7)} 天`
})

const currentWeekLabel = computed(() => {
  const c = challengeStore.currentChallenge
  if (!c) return ''
  return `${c.year}年 · 第${c.week}周 · ${c.startDate?.replace(/-/g, '.')} - ${c.endDate?.replace(/-/g, '.')}`
})

// ── Init ──
onMounted(async () => {
  if (!userStore.isInitialized) {
    userStore.restoreFromStorage()
  }
  await Promise.all([
    challengeStore.fetchCurrent(),
    challengeStore.fetchHistory(),
    challengeStore.fetchTemplates()
  ])
})

// ── Methods ──
function doCheckin(status) {
  if (challengeStore.todayCheckin === status) {
    challengeStore.todayCheckin = null
    showEncouragement.value = false
    return
  }

  challengeStore.checkin(status, checkinNote.value)
  showCheckinVoiceRecorder.value = false

  if (status === 'done') {
    encouragementText.value = getRandomEncouragement()
    showEncouragement.value = true
  } else if (status === 'miss') {
    encouragementText.value = '没关系，明天又是新的一天。成长不是一条直线，重要的是你一直在路上。'
    showEncouragement.value = true
  }
}

function getRandomEncouragement() {
  const encouragements = [
    '你在有意识地发现孩子的闪光点，这本身就是一种了不起的坚持。每句具体的表扬，都在帮孩子建立自信的基石。',
    '了不起的坚持！注意到孩子闪光点的同时，你也在用行动告诉孩子：用心观察，真诚表达。',
    '今天你有意识地运用了正面管教的技巧。记住，每次小小的实践都在重塑你们的亲子关系。',
    '你不仅是孩子的父母，更是他成长路上的教练。今天的行动让你离理想的亲子关系又近了一步。'
  ]
  return encouragements[Math.floor(Math.random() * encouragements.length)]
}

function difficultyLabel(d) {
  const map = { easy: '简单', medium: '中等', hard: '挑战', '简单': '简单', '中等': '中等', '挑战': '挑战' }
  return map[d] || d || '中等'
}

function rateBadgeClass(rate) {
  if (rate >= 6) return 'badge-high'
  if (rate >= 4) return 'badge-mid'
  return 'badge-low'
}

function onCheckinVoiceTranscribed(text) {
  checkinNote.value = (checkinNote.value ? checkinNote.value + '\n' : '') + text
  showCheckinVoiceRecorder.value = false
}

async function onEnroll() {
  const success = await challengeStore.enroll()
  if (success) {
    uni.showToast({ title: '挑战已开始！', icon: 'success' })
    checkinNote.value = ''
    showEncouragement.value = false
  }
}

function openChallengeDetail(item) {
  uni.navigateTo({
    url: `/subpackages/moment/challenge-detail?week=${item.week}&title=${item.title}&rate=${item.completionRate}&review=${encodeURIComponent(item.review)}&highlights=${encodeURIComponent(item.highlights || '')}&trend=${encodeURIComponent(item.trend || '')}`
  })
}
</script>

<style scoped>
.moment-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: var(--bg);
}

/* ── Header ── */
.moment-header {
  flex-shrink: 0;
  background: rgba(255, 255, 255, 0.94);
  backdrop-filter: blur(24px);
  -webkit-backdrop-filter: blur(24px);
  border-bottom: 2rpx solid var(--border-card);
  height: 88rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.header-title {
  font-size: var(--font-xl);
  font-weight: 700;
  color: var(--text-primary);
  letter-spacing: 1rpx;
}

/* ── Content ── */
.moment-content {
  flex: 1;
  overflow-y: auto;
  padding: var(--space-md);
  padding-bottom: var(--space-3xl);
}

/* ── No Challenge State ── */
.no-challenge-card {
  text-align: center;
  padding: 80rpx 48rpx 64rpx;
  background: linear-gradient(160deg, #FFFFFF 0%, #FFFBF7 100%);
  border-radius: var(--radius-xl);
  box-shadow: var(--shadow-md);
  border: 2rpx solid var(--border-card);
  margin-bottom: var(--space-lg);
  position: relative;
  overflow: hidden;
}

.no-challenge-glow {
  position: absolute;
  top: -80rpx;
  left: 50%;
  transform: translateX(-50%);
  width: 300rpx;
  height: 300rpx;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(255, 107, 91, 0.08) 0%, transparent 70%);
}

.no-challenge-icon {
  width: 136rpx;
  height: 136rpx;
  border-radius: 34rpx;
  background: linear-gradient(135deg, var(--color-primary-50), var(--color-primary-100));
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 28rpx;
  font-size: 60rpx;
  position: relative;
  z-index: 1;
  box-shadow: 0 4px 20px rgba(255, 107, 91, 0.12);
}

.no-challenge-title {
  font-size: var(--font-xl);
  font-weight: 700;
  color: var(--text-primary);
  display: block;
  margin-bottom: 12rpx;
  position: relative;
  z-index: 1;
}

.no-challenge-desc {
  font-size: var(--font-base);
  color: var(--text-tertiary);
  display: block;
  white-space: pre-line;
  margin-bottom: 44rpx;
  line-height: 1.7;
  position: relative;
  z-index: 1;
}

.start-challenge-btn {
  display: inline-flex;
  align-items: center;
  gap: 12rpx;
  padding: 28rpx 56rpx;
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-dark));
  color: #FFFFFF;
  border-radius: var(--radius-full);
  font-size: var(--font-lg);
  font-weight: 700;
  box-shadow: 0 4px 24px rgba(255, 107, 91, 0.32);
  position: relative;
  z-index: 1;
  transition: all 0.2s ease;
}

.start-challenge-btn:active {
  opacity: 0.88;
  transform: scale(0.96);
  box-shadow: 0 2px 12px rgba(255, 107, 91, 0.2);
}

.sc-btn-arrow {
  font-size: var(--font-lg);
  transition: transform 0.2s;
}

.start-challenge-btn:active .sc-btn-arrow {
  transform: translateX(4rpx);
}

/* ── Check-in Section ── */
.checkin-section {
  position: relative;
  margin-bottom: var(--space-lg);
}

.section-accent {
  position: absolute;
  top: 20rpx;
  left: var(--space-md);
  width: 4rpx;
  height: 56rpx;
  border-radius: 2rpx;
  background: var(--gradient-warm);
  z-index: 2;
}

.checkin-card {
  background: linear-gradient(155deg, #FFFFFF 0%, #FFFCF8 100%);
  border-radius: var(--radius-lg);
  padding: 36rpx;
  box-shadow: var(--shadow-md);
  border: 2rpx solid var(--border-card);
}

.cc-header {
  margin-bottom: 28rpx;
}

.cc-title {
  font-size: var(--font-lg);
  font-weight: 700;
  color: var(--text-primary);
  display: block;
  margin-bottom: 6rpx;
}

.cc-date {
  font-size: var(--font-sm);
  color: var(--text-tertiary);
  font-weight: 500;
}

.checkin-toggle {
  display: flex;
  gap: 16rpx;
  margin-bottom: 24rpx;
}

.toggle-btn {
  flex: 1;
  padding: 24rpx 16rpx;
  border-radius: var(--radius-md);
  border: 2rpx solid var(--border-card);
  background: var(--bg-warm);
  font-size: var(--font-base);
  font-weight: 600;
  transition: all 0.2s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  color: var(--text-secondary);
}

.toggle-icon {
  font-size: var(--font-md);
  font-weight: 700;
}

.toggle-btn.done {
  border-color: var(--success);
  color: var(--success-dark);
  background: linear-gradient(135deg, var(--success-light), #E8F5EE);
}

.toggle-btn.done.active {
  background: linear-gradient(135deg, var(--success), var(--success-dark));
  color: #FFFFFF;
  border-color: transparent;
  box-shadow: 0 4px 16px rgba(76, 175, 124, 0.30);
}

.toggle-btn.miss {
  border-color: var(--border-card);
  color: var(--text-secondary);
  background: linear-gradient(135deg, var(--bg-warm), #F5F2EC);
}

.toggle-btn.miss.active {
  background: var(--bg-warm);
  color: var(--text-primary);
  border-color: var(--text-tertiary);
  box-shadow: 0 2px 8px rgba(28, 25, 23, 0.08);
}

.checkin-note {
  width: 100%;
  min-height: 120rpx;
  border: 2rpx solid var(--border-card);
  border-radius: var(--radius-md);
  padding: 20rpx 24rpx;
  font-size: var(--font-sm);
  background: var(--bg);
  margin-bottom: 16rpx;
  box-sizing: border-box;
  transition: border-color 0.2s, background 0.2s;
  line-height: 1.6;
}

.checkin-note:focus {
  border-color: var(--color-primary-light);
  background: #FFFFFF;
  box-shadow: 0 0 0 4rpx rgba(255, 107, 91, 0.06);
}

.checkin-voice-row {
  display: flex;
  gap: 16rpx;
  margin-bottom: 24rpx;
}

.checkin-voice-btn {
  padding: 16rpx 28rpx;
  border-radius: var(--radius-full);
  border: 2rpx solid var(--border-card);
  background: var(--bg);
  font-size: var(--font-sm);
  color: var(--text-secondary);
  display: flex;
  align-items: center;
  gap: 8rpx;
  transition: all 0.15s ease;
  font-weight: 500;
}

.voice-icon {
  font-size: var(--font-md);
}

.checkin-voice-btn:active {
  background: var(--color-primary-50);
  border-color: var(--color-primary-200);
  color: var(--color-primary-dark);
}

.ai-encourage {
  background: linear-gradient(135deg, var(--color-primary-50), #FFF7F0);
  border-radius: var(--radius-md);
  padding: 24rpx;
  font-size: var(--font-sm);
  color: var(--color-primary-dark);
  line-height: 1.7;
  border: 2rpx solid var(--color-primary-100);
  display: none;
}

.ai-encourage.animated {
  display: block;
  animation: fadeInUp 0.35s ease-out;
}

@keyframes fadeInUp {
  from { opacity: 0; transform: translateY(16rpx); }
  to { opacity: 1; transform: translateY(0); }
}

/* ── History Section ── */
.history-section {
  margin-top: 12rpx;
}

.history-title-row {
  display: flex;
  align-items: center;
  gap: 14rpx;
  margin-bottom: 24rpx;
}

.history-dot {
  width: 6rpx;
  height: 26rpx;
  border-radius: 3rpx;
  background: var(--gradient-warm);
}

.timeline-title {
  font-size: var(--font-lg);
  font-weight: 700;
  color: var(--text-primary);
}

.timeline-track {
  position: relative;
  padding-left: 32rpx;
}

.timeline-track::before {
  content: '';
  position: absolute;
  top: 0;
  bottom: 0;
  left: 9rpx;
  width: 2rpx;
  background: linear-gradient(180deg, var(--border-card) 0%, var(--border-card) 85%, transparent 100%);
}

.timeline-item {
  position: relative;
  margin-bottom: 20rpx;
  display: flex;
  gap: 24rpx;
  align-items: flex-start;
}

.ti-node {
  position: absolute;
  left: -23rpx;
  top: 24rpx;
  width: 16rpx;
  height: 16rpx;
  border-radius: 50%;
  background: var(--border-card);
  border: 3rpx solid var(--bg);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1;
}

.ti-node-inner {
  width: 6rpx;
  height: 6rpx;
  border-radius: 50%;
  background: var(--color-primary);
}

.timeline-first .ti-node {
  background: var(--color-primary-100);
  border-color: var(--color-primary-50);
}

.ti-card {
  flex: 1;
  background: linear-gradient(155deg, #FFFFFF 0%, #FFFCF8 100%);
  border-radius: var(--radius-md);
  padding: 28rpx 32rpx;
  box-shadow: var(--shadow-sm);
  border: 2rpx solid var(--border-card);
  transition: all 0.15s ease;
}

.ti-card:active {
  background: var(--bg-warm);
  transform: scale(0.985);
  box-shadow: var(--shadow-xs);
}

.ti-card-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8rpx;
}

.ti-week {
  font-size: var(--font-xs);
  color: var(--text-tertiary);
  font-weight: 500;
}

.ti-badge {
  font-size: 20rpx;
  font-weight: 700;
  padding: 4rpx 14rpx;
  border-radius: var(--radius-full);
}

.ti-badge.badge-high {
  background: var(--success-light);
  color: var(--success-dark);
}

.ti-badge.badge-mid {
  background: var(--warning-light);
  color: var(--warning-dark);
}

.ti-badge.badge-low {
  background: var(--danger-light);
  color: var(--danger-dark);
}

.ti-title {
  font-size: var(--font-md);
  font-weight: 700;
  color: var(--text-primary);
  display: block;
  margin-bottom: 10rpx;
  line-height: 1.4;
}

.ti-review {
  font-size: var(--font-sm);
  color: var(--text-secondary);
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* ── New Challenge Button ── */
.new-challenge-btn {
  width: 100%;
  padding: 32rpx;
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-dark));
  color: #FFFFFF;
  border-radius: var(--radius-lg);
  font-size: var(--font-md);
  font-weight: 700;
  text-align: center;
  margin-top: var(--space-lg);
  box-shadow: 0 4px 24px rgba(255, 107, 91, 0.28);
  transition: all 0.2s ease;
}

.new-challenge-btn:active {
  opacity: 0.88;
  transform: scale(0.98);
  box-shadow: 0 2px 12px rgba(255, 107, 91, 0.18);
}

/* ── Modal ── */
.challenge-modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.50);
  backdrop-filter: blur(6px);
  -webkit-backdrop-filter: blur(6px);
  z-index: 100;
  display: none;
  align-items: flex-end;
  justify-content: center;
}

.challenge-modal-overlay.show {
  display: flex;
  animation: fadeIn 0.2s ease;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.challenge-modal-content {
  background: #FFFFFF;
  border-radius: var(--radius-xl) var(--radius-xl) 0 0;
  width: 100%;
  max-height: 72%;
  overflow-y: auto;
  padding: 28rpx 36rpx 80rpx;
}

.modal-handle {
  width: 60rpx;
  height: 6rpx;
  border-radius: 3rpx;
  background: #DDD8D0;
  margin: 0 auto 32rpx;
}

.cm-title {
  font-size: var(--font-xl);
  font-weight: 700;
  color: var(--text-primary);
  text-align: center;
  display: block;
  margin-bottom: 8rpx;
}

.cm-sub {
  font-size: var(--font-sm);
  color: var(--text-tertiary);
  text-align: center;
  display: block;
  margin-bottom: 36rpx;
}

.cm-template {
  padding: 28rpx;
  border: 2rpx solid var(--border-card);
  border-radius: var(--radius-md);
  margin-bottom: 16rpx;
  transition: all 0.2s ease;
  display: flex;
  gap: 20rpx;
  align-items: flex-start;
  background: linear-gradient(155deg, #FFFFFF 0%, #FFFCF8 100%);
}

.cm-template:active {
  background: var(--bg-warm);
  transform: scale(0.985);
}

.cm-template.selected {
  border-color: var(--color-primary);
  background: linear-gradient(135deg, var(--color-primary-50), #FFF7F0);
  box-shadow: 0 2px 16px rgba(255, 107, 91, 0.10);
}

.cmt-left {
  width: 72rpx;
  height: 72rpx;
  border-radius: 18rpx;
  background: linear-gradient(135deg, var(--color-primary-50), var(--color-primary-100));
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.cmt-icon-img {
  width: 48rpx;
  height: 48rpx;
}

.cmt-body {
  flex: 1;
  min-width: 0;
}

.cmt-top-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-bottom: 6rpx;
}

.cmt-title {
  font-size: var(--font-md);
  font-weight: 700;
  color: var(--text-primary);
  flex: 1;
}

.cmt-cat {
  font-size: var(--font-xs);
  color: var(--color-primary);
  font-weight: 600;
  background: var(--color-primary-50);
  padding: 4rpx 12rpx;
  border-radius: var(--radius-full);
}

.cmt-desc {
  font-size: var(--font-sm);
  color: var(--text-secondary);
  display: block;
  margin-bottom: 8rpx;
  line-height: 1.5;
}

.cmt-meta {
  font-size: var(--font-xs);
  color: var(--text-tertiary);
}

.cmt-check {
  width: 44rpx;
  height: 44rpx;
  border-radius: 50%;
  background: var(--color-primary);
  color: #FFFFFF;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24rpx;
  font-weight: 700;
  flex-shrink: 0;
  align-self: center;
}

.cm-start-btn {
  width: 100%;
  padding: 32rpx;
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-dark));
  color: #FFFFFF;
  border: none;
  border-radius: var(--radius-md);
  font-size: var(--font-lg);
  font-weight: 700;
  margin-top: 24rpx;
  box-shadow: 0 4px 24px rgba(255, 107, 91, 0.28);
  transition: all 0.2s ease;
}

.cm-start-btn:active {
  opacity: 0.9;
  transform: scale(0.98);
}

.cm-start-btn:disabled {
  background: #DDD9D2;
  color: #B0A9A2;
  box-shadow: none;
}
</style>
