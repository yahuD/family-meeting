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
        <text class="no-challenge-icon">🎯</text>
        <text class="no-challenge-title">还未开始挑战</text>
        <text class="no-challenge-desc">选择一个亲子成长挑战，\n每天一点点，坚持带来改变</text>
        <view class="start-challenge-btn" @click="challengeStore.openEnrollModal()">
          开始第一个挑战
        </view>
      </view>

      <!-- Today Check-in -->
      <view v-if="challengeStore.currentChallenge" class="checkin-card fade-in">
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
            ✅ 我做到了
          </button>
          <button
            class="toggle-btn miss"
            :class="{ active: challengeStore.todayCheckin === 'miss' }"
            @click="doCheckin('miss')"
            hover-class="none"
          >
            💪 今天没做到
          </button>
        </view>

        <!-- Note input -->
        <textarea
          v-if="challengeStore.todayCheckin"
          class="checkin-note"
          v-model="checkinNote"
          placeholder="记录今天的心得（可选）...\n比如：今天孩子主动收拾了书包，我说'你今天自己收拾了书包，很有条理，妈妈很开心'"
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
            🎤 语音记录
          </button>
        </view>

        <!-- AI encouragement -->
        <view
          v-if="challengeStore.todayCheckin && showEncouragement"
          class="ai-encourage animated"
        >
          💬 "{{ encouragementText }}"
        </view>
      </view>

      <!-- History Timeline -->
      <view v-if="challengeStore.history.length > 0" class="history-section">
        <text class="timeline-title">📅 历史挑战</text>

        <view
          v-for="item in challengeStore.history"
          :key="item.id"
          class="timeline-item"
          @click="openChallengeDetail(item)"
        >
          <text class="ti-week">第{{ item.week }}周 · {{ item.year }}年</text>
          <text class="ti-title">{{ item.title }}</text>
          <view class="ti-meta">
            <text class="ti-rate">完成率 {{ item.completionRate * 10 }}%</text>
            <text>{{ item.completionRate }}/7 天</text>
          </view>
          <text class="ti-review">{{ item.review }}</text>
        </view>
      </view>

      <!-- Start new challenge button -->
      <view
        v-if="challengeStore.currentChallenge"
        class="new-challenge-btn"
        @click="challengeStore.openEnrollModal()"
      >
        🎯 开始新挑战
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
        <text class="cm-title">选择本周挑战</text>
        <text class="cm-sub">AI 根据你的情况为你推荐以下挑战</text>

        <view
          v-for="tmpl in challengeStore.templates"
          :key="tmpl.id"
          class="cm-template"
          :class="{ selected: challengeStore.selectedTemplate?.id === tmpl.id }"
          @click="challengeStore.selectTemplate(tmpl)"
        >
          <text class="cmt-cat">{{ tmpl.categoryIcon }} {{ tmpl.category }}</text>
          <text class="cmt-title">{{ tmpl.title }}</text>
          <text class="cmt-desc">{{ tmpl.desc }}</text>
          <text class="cmt-meta">{{ tmpl.difficulty }} · {{ tmpl.duration }}</text>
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
    // Un-toggle
    challengeStore.todayCheckin = null
    showEncouragement.value = false
    return
  }

  challengeStore.checkin(status, checkinNote.value)
  showCheckinVoiceRecorder.value = false

  // Show AI encouragement when done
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

/* Header */
.moment-header {
  flex-shrink: 0;
  background: #FFFFFF;
  border-bottom: 1px solid var(--border);
  height: 88rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.header-title {
  font-size: 34rpx;
  font-weight: 700;
  color: var(--text);
}

/* Content */
.moment-content {
  flex: 1;
  overflow-y: auto;
  padding: 32rpx;
}

/* No challenge state */
.no-challenge-card {
  text-align: center;
  padding: 96rpx 48rpx;
  background: #FFFFFF;
  border-radius: 32rpx;
  box-shadow: var(--shadow);
  margin-bottom: 32rpx;
}

.no-challenge-icon {
  font-size: 112rpx;
  display: block;
  margin-bottom: 24rpx;
}

.no-challenge-title {
  font-size: 36rpx;
  font-weight: 700;
  color: var(--text);
  display: block;
  margin-bottom: 16rpx;
}

.no-challenge-desc {
  font-size: 28rpx;
  color: var(--text-muted);
  display: block;
  white-space: pre-line;
  margin-bottom: 40rpx;
  line-height: 1.6;
}

.start-challenge-btn {
  display: inline-block;
  padding: 28rpx 64rpx;
  background: linear-gradient(135deg, var(--primary), var(--primary-dark));
  color: #FFFFFF;
  border-radius: 40rpx;
  font-size: 32rpx;
  font-weight: 600;
}

.start-challenge-btn:active {
  opacity: 0.85;
}

/* Checkin card */
.checkin-card {
  background: #FFFFFF;
  border-radius: 32rpx;
  padding: 40rpx;
  box-shadow: var(--shadow);
  margin-bottom: 32rpx;
}

.cc-header {
  margin-bottom: 28rpx;
}

.cc-title {
  font-size: 32rpx;
  font-weight: 700;
  color: var(--text);
  display: block;
  margin-bottom: 8rpx;
}

.cc-date {
  font-size: 26rpx;
  color: var(--text-muted);
}

.checkin-toggle {
  display: flex;
  gap: 24rpx;
  margin-bottom: 28rpx;
}

.toggle-btn {
  flex: 1;
  padding: 28rpx;
  border-radius: 24rpx;
  border: 4rpx solid var(--border);
  background: #FFFFFF;
  font-size: 30rpx;
  font-weight: 600;
  transition: all 0.2s;
}

.toggle-btn.done {
  border-color: var(--success);
  color: var(--success);
}

.toggle-btn.done.active {
  background: var(--success);
  color: #FFFFFF;
}

.toggle-btn.miss {
  border-color: var(--text-muted);
  color: var(--text-muted);
}

.toggle-btn.miss.active {
  background: var(--text-muted);
  color: #FFFFFF;
}

.checkin-note {
  width: 100%;
  min-height: 120rpx;
  border: 1px solid var(--border);
  border-radius: 20rpx;
  padding: 20rpx 24rpx;
  font-size: 26rpx;
  background: var(--bg);
  margin-bottom: 16rpx;
  box-sizing: border-box;
}

.checkin-voice-row {
  display: flex;
  gap: 16rpx;
  margin-bottom: 24rpx;
}

.checkin-voice-btn {
  padding: 16rpx 32rpx;
  border-radius: 40rpx;
  border: 1px solid var(--border);
  background: #FFFFFF;
  font-size: 26rpx;
  color: var(--text-secondary);
  display: flex;
  align-items: center;
  gap: 8rpx;
}

.ai-encourage {
  background: var(--primary-light);
  border-radius: 20rpx;
  padding: 24rpx;
  font-size: 26rpx;
  color: var(--primary-dark);
  line-height: 1.6;
  display: none;
}

.ai-encourage.animated {
  display: block;
  animation: fadeInUp 0.3s ease-out;
}

@keyframes fadeInUp {
  from { opacity: 0; transform: translateY(16px); }
  to { opacity: 1; transform: translateY(0); }
}

/* History */
.history-section {
  margin-top: 8rpx;
}

.timeline-title {
  font-size: 32rpx;
  font-weight: 700;
  color: var(--text);
  display: block;
  margin-bottom: 24rpx;
}

.timeline-item {
  background: #FFFFFF;
  border-radius: 24rpx;
  padding: 32rpx;
  box-shadow: var(--shadow);
  margin-bottom: 20rpx;
}

.ti-week {
  font-size: 24rpx;
  color: var(--text-muted);
  display: block;
  margin-bottom: 8rpx;
}

.ti-title {
  font-size: 30rpx;
  font-weight: 600;
  color: var(--text);
  display: block;
  margin-bottom: 12rpx;
}

.ti-meta {
  display: flex;
  gap: 32rpx;
  font-size: 24rpx;
  color: var(--text-secondary);
  align-items: center;
}

.ti-rate {
  color: var(--primary);
  font-weight: 600;
}

.ti-review {
  font-size: 26rpx;
  color: var(--text-secondary);
  margin-top: 16rpx;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* New challenge button */
.new-challenge-btn {
  width: 100%;
  padding: 28rpx;
  background: var(--primary);
  color: #FFFFFF;
  border-radius: 24rpx;
  font-size: 30rpx;
  font-weight: 600;
  text-align: center;
  margin-top: 32rpx;
}

.new-challenge-btn:active {
  opacity: 0.85;
}

/* Modal overlay */
.challenge-modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: 100;
  display: none;
  align-items: flex-end;
  justify-content: center;
}

.challenge-modal-overlay.show {
  display: flex;
}

.challenge-modal-content {
  background: #FFFFFF;
  border-radius: 40rpx 40rpx 0 0;
  width: 100%;
  max-height: 70%;
  overflow-y: auto;
  padding: 48rpx 40rpx 80rpx;
}

.cm-title {
  font-size: 36rpx;
  font-weight: 700;
  color: var(--text);
  text-align: center;
  display: block;
  margin-bottom: 12rpx;
}

.cm-sub {
  font-size: 26rpx;
  color: var(--text-muted);
  text-align: center;
  display: block;
  margin-bottom: 40rpx;
}

.cm-template {
  padding: 32rpx;
  border: 4rpx solid var(--border);
  border-radius: 24rpx;
  margin-bottom: 20rpx;
  transition: border-color 0.2s;
}

.cm-template.selected {
  border-color: var(--primary);
  background: var(--primary-light);
}

.cmt-cat {
  font-size: 22rpx;
  color: var(--primary);
  display: block;
  margin-bottom: 8rpx;
}

.cmt-title {
  font-size: 30rpx;
  font-weight: 600;
  color: var(--text);
  display: block;
  margin-bottom: 8rpx;
}

.cmt-desc {
  font-size: 26rpx;
  color: var(--text-secondary);
  display: block;
  margin-bottom: 12rpx;
  line-height: 1.5;
}

.cmt-meta {
  font-size: 22rpx;
  color: var(--text-muted);
}

.cm-start-btn {
  width: 100%;
  padding: 32rpx;
  background: var(--primary);
  color: #FFFFFF;
  border: none;
  border-radius: 24rpx;
  font-size: 32rpx;
  font-weight: 700;
  margin-top: 24rpx;
}

.cm-start-btn:disabled {
  background: #CCC;
}
</style>
