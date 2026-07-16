<template>
  <view class="moment-page">
    <!-- Header -->
    <view class="moment-header">
      <text class="header-title">一刻</text>
      <text v-if="observationStore.totalCount > 0" class="header-count">{{ observationStore.totalCount }} 条记录</text>
    </view>

    <scroll-view class="moment-content" scroll-y>
      <!-- Weekly Report Card (PRD P1-1) -->
      <!-- State 1: 周报已生成 -->
      <view v-if="weekReport && weekReport.status !== 'PENDING'" class="wr-card wr-card-ready fade-in" @click="openWeeklyReport">
        <view class="wr-card-top">
          <text class="wr-ready-icon">📊</text>
          <view class="wr-ready-info">
            <text class="wr-ready-title">本周成长周报</text>
            <text class="wr-ready-date">{{ weekDateRange }}</text>
          </view>
          <text class="wr-ready-arrow">→</text>
        </view>
        <view v-if="weekTags.length > 0" class="wr-tags">
          <text v-for="tag in weekTags" :key="tag" class="wr-tag">{{ tag }}</text>
        </view>
        <text class="wr-preview">{{ weekPreview }}</text>
      </view>

      <!-- State 2: 生成中 -->
      <view v-else-if="weekGenerating || (weekReport && weekReport.status === 'PENDING')" class="wr-card wr-card-generating fade-in">
        <view class="wr-generating-dots">
          <view class="wr-dot" />
          <view class="wr-dot" />
          <view class="wr-dot" />
        </view>
        <text class="wr-generating-title">正在为你生成周报</text>
        <text class="wr-generating-sub">综合本周的对话和观察记录，提炼成长洞察</text>
      </view>

      <!-- State 3: 数据够了，引导生成 -->
      <view v-else-if="weekActivityCount >= 2" class="wr-card wr-card-cta fade-in">
        <text class="wr-cta-icon">📊</text>
        <text class="wr-cta-title">本周已记录 {{ weekActivityCount }} 个成长瞬间</text>
        <text class="wr-cta-desc">这些记录里，藏着孩子这一周的成长故事</text>
        <view class="wr-cta-btn" @click.stop="generateWeekReport">
          <text>生成成长周报</text>
        </view>
      </view>

      <!-- State 4: 数据不足 -->
      <view v-else-if="weekActivityCount > 0" class="wr-card wr-card-dim">
        <text class="wr-dim-icon">🪴</text>
        <text class="wr-dim-text">再记录几个瞬间，就能生成周报啦</text>
      </view>

      <!-- Today's Observation -->
      <view class="today-section fade-in">
        <view class="section-label">
          <text class="section-label-dot" />
          <text>今天</text>
          <text class="section-label-date">{{ todayDateStr }}</text>
        </view>

        <!-- Input card (not yet recorded or adding more) -->
        <view v-if="showInput" class="observation-card input-card">
          <!-- Child picker -->
          <view v-if="userStore.children.length > 0" class="child-picker-row">
            <text class="child-picker-label">关于</text>
            <view
              v-for="child in userStore.children"
              :key="child.id"
              class="child-chip"
              :class="{ active: selectedChildId === child.id }"
              @click="selectedChildId = selectedChildId === child.id ? null : child.id"
            >
              <text>{{ child.avatar }} {{ child.name }}</text>
            </view>
            <view
              class="child-chip"
              :class="{ active: selectedChildId === null }"
              @click="selectedChildId = null"
            >
              <text>通用</text>
            </view>
          </view>

          <!-- Text input -->
          <textarea
            class="obs-textarea"
            v-model="inputContent"
            placeholder="记录今天观察到的瞬间，比如：今天主动和我分享了学校里的趣事"
            :maxlength="500"
            auto-height
            :focus="autoFocus"
          />

          <!-- Photo row -->
          <view class="photo-row">
            <view v-if="selectedImage" class="photo-preview-row">
              <image
                class="photo-preview"
                :src="fullUrl(selectedImage)"
                mode="aspectFill"
                @click="previewPhoto(selectedImage)"
              />
              <view class="photo-preview-overlay" @click="removePhoto">
                <text class="photo-remove-icon">✕</text>
              </view>
            </view>
            <view
              v-else
              class="photo-add-btn"
              @click="choosePhoto"
            >
              <text class="photo-add-icon">📷</text>
              <text class="photo-add-text">添加照片</text>
            </view>
          </view>

          <!-- Bottom row: mood + submit -->
          <view class="input-bottom-row">
            <view class="mood-picker">
              <view
                v-for="m in moods"
                :key="m.value"
                class="mood-chip"
                :class="{ active: inputMood === m.value }"
                @click="inputMood = inputMood === m.value ? '' : m.value"
              >
                {{ m.emoji }}
              </view>
            </view>
            <view class="input-actions">
              <button
                v-if="editingId"
                class="obs-btn cancel-btn"
                @click="cancelEdit"
                hover-class="none"
              >
                取消
              </button>
              <button
                class="obs-btn submit-btn"
                :class="{ active: inputContent.trim() }"
                :disabled="!inputContent.trim() || observationStore.submitting"
                @click="onSubmit"
                hover-class="none"
              >
                {{ editingId ? '保存' : '记录' }}
              </button>
            </view>
          </view>
        </view>

        <!-- Today's records -->
        <view v-if="observationStore.todayRecords.length > 0" class="today-records">
          <view
            v-for="record in observationStore.todayRecords"
            :key="record.id"
            class="record-item fade-in"
          >
            <view class="ri-content">
              <text v-if="record.mood" class="ri-mood">{{ moodEmoji(record.mood) }}</text>
              <view class="ri-text-wrap">
                <text class="ri-text">{{ record.content }}</text>
                <image
                  v-if="record.thumbUrl || record.thumb_url"
                  class="ri-thumb"
                  :src="fullUrl(record.thumbUrl || record.thumb_url)"
                  mode="aspectFill"
                  @click.stop="previewPhoto(fullUrl(record.imageUrl || record.image_url))"
                />
              </view>
            </view>
            <view class="ri-footer">
              <text v-if="childName(record.childProfileId)" class="ri-child">
                🎯 {{ childName(record.childProfileId) }}
              </text>
              <text v-if="isReferenced(record)" class="ri-ref-indicator">🔗 已关联</text>
              <text class="ri-time">{{ formatTime(record.createdAt || record.created_at) }}</text>
              <view class="ri-actions">
                <text class="ri-action" @click="talkAbout(record)">💬 聊聊</text>
                <text class="ri-action" @click="startEdit(record)">编辑</text>
                <text class="ri-action danger" @click="onDelete(record)">删除</text>
              </view>
            </view>
          </view>

          <!-- Add another -->
          <view
            v-if="!showInput"
            class="add-another"
            @click="openInput"
          >
            <text>+ 再记一条</text>
          </view>
        </view>

        <!-- Empty prompt when no record yet -->
        <view
          v-if="!observationStore.todayRecorded && !showInput && !observationStore.submitting"
          class="empty-today fade-in"
          @click="openInput"
        >
          <view class="empty-today-icon">
            <text>📝</text>
          </view>
          <text class="empty-today-title">记录今天的一个瞬间</text>
          <text class="empty-today-desc">一句话就好，孩子的成长值得被看见</text>
        </view>
      </view>

      <!-- History Section -->
      <view v-if="observationStore.groupedByDate.length > 0" class="history-section">
        <view class="history-title-row">
          <text class="history-dot" />
          <text class="timeline-title">历史记录</text>
        </view>

        <view class="timeline-track">
          <view
            v-for="group in observationStore.groupedByDate"
            :key="group.date"
            class="timeline-group"
          >
            <!-- Date header -->
            <view class="tg-header">
              <text class="tg-date">{{ formatGroupDate(group.date) }}</text>
              <text class="tg-count">{{ group.items.length }} 条</text>
            </view>

            <!-- Records -->
            <view
              v-for="record in group.items"
              :key="record.id"
              class="timeline-item"
            >
              <view class="ti-node">
                <view class="ti-node-inner" />
              </view>
              <view class="ti-card">
                <view class="ti-card-top">
                  <text v-if="record.mood" class="ti-mood">{{ moodEmoji(record.mood) }}</text>
                  <text v-if="childName(record.childProfileId)" class="ti-child">
                    {{ childName(record.childProfileId) }}
                  </text>
                  <text v-if="isReferenced(record)" class="ti-ref-indicator">🔗 已关联</text>
                  <text class="ti-time">{{ formatTime(record.createdAt || record.created_at) }}</text>
                </view>
                <text class="ti-content">{{ record.content }}</text>
                <image
                  v-if="record.thumbUrl || record.thumb_url"
                  class="ti-thumb"
                  :src="fullUrl(record.thumbUrl || record.thumb_url)"
                  mode="aspectFill"
                  @click.stop="previewPhoto(fullUrl(record.imageUrl || record.image_url))"
                />
                <view class="ti-actions">
                  <text class="ti-action" @click="talkAbout(record)">💬 聊聊</text>
                  <text class="ti-action" @click="startEdit(record)">编辑</text>
                  <text class="ti-action danger" @click="onDelete(record)">删除</text>
                </view>
              </view>
            </view>
          </view>
        </view>
      </view>

      <!-- Empty history state -->
      <view v-if="!observationStore.loading && observationStore.totalCount === 0 && observationStore.todayRecorded" class="empty-history">
        <text class="empty-history-text">还没有历史记录</text>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { onShareAppMessage, onShareTimeline } from '@dcloudio/uni-app'
import { useObservationStore } from '@/store/observation'
import { useUserStore } from '@/store/user'
import { useChatStore } from '@/store/chat'
import chatApi from '@/api/chat'
const { getCurrentReport, generateReport: genReport } = chatApi

const observationStore = useObservationStore()
const userStore = useUserStore()
const chatStore = useChatStore()

const moods = [
  { value: '开心', emoji: '😊' },
  { value: '感动', emoji: '🥹' },
  { value: '担忧', emoji: '😟' },
  { value: '生气', emoji: '😤' },
  { value: '平常', emoji: '😌' }
]

function moodEmoji(mood) {
  const m = moods.find(x => x.value === mood)
  return m ? m.emoji : ''
}

const IMG_BASE = import.meta.env.VITE_BASE_URL || 'https://fm.demo-dev.cn'

function fullUrl(path) {
  if (!path) return ''
  if (path.startsWith('http')) return path
  if (path.startsWith('wxfile://')) return path
  return IMG_BASE + path
}

// ── Input State ──
const showInput = ref(false)
const autoFocus = ref(false)
const inputContent = ref('')
const inputMood = ref('')
const selectedChildId = ref(null)
const editingId = ref(null)
const selectedImage = ref('')
const pendingImageUrl = ref('')
const pendingThumbUrl = ref('')
const uploading = ref(false)

// ── Weekly Report (PRD P1-1) ──
const weekReport = ref(null)
const weekActivityCount = ref(0)
const weekTags = ref([])
const weekGenerating = ref(false)
let pollTimer = null

const weekPreview = computed(() => {
  if (!weekReport.value) return ''
  const summary = weekReport.value.concernsSummary || weekReport.value.aiInsight || ''
  return summary.length > 80 ? summary.substring(0, 80) + '...' : summary
})

const weekDateRange = computed(() => {
  if (!weekReport.value || !weekReport.value.weekStart) return ''
  const s = weekReport.value.weekStart
  const e = weekReport.value.weekEnd
  const fmt = (d) => {
    if (!d) return ''
    const date = new Date(d)
    return (date.getMonth() + 1) + '月' + date.getDate() + '日'
  }
  return fmt(s) + ' — ' + fmt(e)
})

async function fetchWeekReport() {
  try {
    const res = await getCurrentReport()
    const data = res.data || res
    if (data) {
      const rpt = data.report || null
      weekActivityCount.value = data.activityCount || 0

      if (rpt && rpt.status === 'PENDING') {
        weekReport.value = rpt
        weekGenerating.value = true
        startPolling()
      } else if (rpt && (rpt.status === 'READY' || !rpt.status)) {
        weekReport.value = rpt
        weekGenerating.value = false
        stopPolling()
        if (rpt.keywords) {
          try {
            weekTags.value = JSON.parse(rpt.keywords)
          } catch (e) {
            weekTags.value = []
          }
        }
      } else {
        weekReport.value = null
        weekGenerating.value = false
      }
    }
  } catch (e) {
    console.error('[周报] 获取失败:', e)
  }
}

function startPolling() {
  stopPolling()
  pollTimer = setInterval(async () => {
    try {
      const res = await getCurrentReport()
      const data = res.data || res
      const rpt = data && data.report ? data.report : null
      if (rpt && rpt.status === 'READY') {
        weekReport.value = rpt
        weekGenerating.value = false
        stopPolling()
        if (rpt.keywords) {
          try {
            weekTags.value = JSON.parse(rpt.keywords)
          } catch (e) {
            weekTags.value = []
          }
        }
        uni.showToast({ title: '周报已生成', icon: 'success' })
      } else if (rpt && rpt.status === 'FAILED') {
        weekReport.value = null
        weekGenerating.value = false
        stopPolling()
        uni.showToast({ title: '生成失败，请稍后重试', icon: 'none' })
      }
    } catch (e) {
      // 轮询静默失败
    }
  }, 3000)
}

function stopPolling() {
  if (pollTimer) {
    clearInterval(pollTimer)
    pollTimer = null
  }
}

async function generateWeekReport() {
  weekGenerating.value = true
  try {
    const res = await genReport()
    const data = res.data || res
    if (data && data.report) {
      weekReport.value = data.report
      weekActivityCount.value = data.report.activityCount || weekActivityCount.value
      if (data.report.status === 'PENDING') {
        startPolling()
      } else if (data.report.status === 'READY' || !data.report.status) {
        weekGenerating.value = false
        uni.showToast({ title: '周报已生成', icon: 'success' })
        await fetchWeekReport()
      }
    } else {
      weekGenerating.value = false
      uni.showToast({ title: data.msg || '生成失败', icon: 'none' })
    }
  } catch (e) {
    weekGenerating.value = false
    uni.showToast({ title: '生成失败', icon: 'none' })
  }
}

function openWeeklyReport() {
  uni.navigateTo({ url: '/subpackages/moment/weekly-report' })
}

// ── "聊聊这个" (PRD P1-2) ──
function talkAbout(record) {
  const message = `我记录了「${record.content}」，能帮我分析一下这意味着什么吗？`
  chatStore.startNewChat('观察回顾', message, null)
  uni.switchTab({ url: '/pages/chat/chat' })
}

const todayDateStr = computed(() => {
  const d = new Date()
  const weekDays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  return `${d.getMonth() + 1}月${d.getDate()}日 · ${weekDays[d.getDay()]}`
})

function isReferenced(record) {
  return observationStore.referencedIds.includes(record.id)
}

function childName(childProfileId) {
  if (!childProfileId || !userStore.children.length) return null
  const child = userStore.children.find(c => c.id === childProfileId)
  return child ? child.name : null
}

function formatTime(ts) {
  if (!ts) return ''
  const d = new Date(ts)
  const pad = n => String(n).padStart(2, '0')
  return `${pad(d.getHours())}:${pad(d.getMinutes())}`
}

function formatGroupDate(dateStr) {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  const now = new Date()
  const yesterday = new Date(now)
  yesterday.setDate(yesterday.getDate() - 1)

  const month = d.getMonth() + 1
  const day = d.getDate()
  const weekDays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']

  if (dateStr === now.toISOString().split('T')[0]) return '今天'
  if (dateStr === yesterday.toISOString().split('T')[0]) return '昨天'

  return `${month}月${day}日 · ${weekDays[d.getDay()]}`
}

// ── Share ──
onShareAppMessage(() => ({
  title: '每日家晤，让爱清晰',
  path: '/pages/moment/moment',
  imageUrl: `${import.meta.env.VITE_BASE_URL || 'https://fm.demo-dev.cn'}/static/share-logo.png`
}))

onShareTimeline(() => ({
  title: '每日家晤，让爱清晰',
  imageUrl: `${import.meta.env.VITE_BASE_URL || 'https://fm.demo-dev.cn'}/static/share-logo.png`
}))

// ── Init ──
onMounted(async () => {
  if (!userStore.isInitialized) {
    userStore.restoreFromStorage()
  }
  observationStore.fetchAll()
  await observationStore.checkToday()
  if (observationStore.todayRecorded) {
    observationStore.fetchToday()
  }
  fetchWeekReport()
  observationStore.fetchReferencedIds()
})

onUnmounted(() => {
  stopPolling()
})

// ── Methods ──
async function choosePhoto() {
  try {
    const res = await uni.chooseImage({
      count: 1,
      sizeType: ['compressed'],
      sourceType: ['album', 'camera']
    })
    const filePath = res.tempFilePaths[0]
    selectedImage.value = filePath
    uploading.value = true

    try {
      const urls = await observationStore.uploadImage(filePath)
      pendingImageUrl.value = urls.imageUrl
      pendingThumbUrl.value = urls.thumbUrl
    } catch (e) {
      uni.showToast({ title: '照片上传失败', icon: 'none' })
      selectedImage.value = ''
    } finally {
      uploading.value = false
    }
  } catch (e) {
    // user cancelled
  }
}

function removePhoto() {
  selectedImage.value = ''
  pendingImageUrl.value = ''
  pendingThumbUrl.value = ''
}

function previewPhoto(url) {
  if (!url) return
  const full = fullUrl(url)
  uni.previewImage({
    urls: [full],
    current: full
  })
}

function openInput() {
  showInput.value = true
  autoFocus.value = true
}

function cancelEdit() {
  showInput.value = false
  editingId.value = null
  inputContent.value = ''
  inputMood.value = ''
  selectedChildId.value = null
  removePhoto()
  if (observationStore.todayRecords.length === 0) {
    observationStore.todayRecorded = false
  }
}

async function onSubmit() {
  const content = inputContent.value.trim()
  if (!content) return

  try {
    const imgUrl = pendingImageUrl.value || null
    const thumbUrl = pendingThumbUrl.value || null
    if (editingId.value) {
      await observationStore.editRecord(editingId.value, content, inputMood.value || null, selectedChildId.value, imgUrl, thumbUrl)
    } else {
      await observationStore.submit(content, inputMood.value || null, selectedChildId.value, imgUrl, thumbUrl)
    }
    inputContent.value = ''
    inputMood.value = ''
    selectedChildId.value = null
    editingId.value = null
    removePhoto()
    showInput.value = false
    uni.showToast({ title: '已记录', icon: 'success', duration: 1200 })
  } catch (e) {
    // error toast already shown by request interceptor
  }
}

function startEdit(record) {
  editingId.value = record.id
  inputContent.value = record.content || ''
  inputMood.value = record.mood || ''
  selectedChildId.value = record.childProfileId || record.child_profile_id || null
  const thumb = record.thumbUrl || record.thumb_url || ''
  const img = record.imageUrl || record.image_url || ''
  selectedImage.value = thumb
  pendingImageUrl.value = img
  pendingThumbUrl.value = thumb
  showInput.value = true
  autoFocus.value = false
  // scroll to top
  uni.pageScrollTo({ scrollTop: 0, duration: 200 })
}

function onDelete(record) {
  uni.showModal({
    title: '删除记录',
    content: '确定要删除这条观察记录吗？',
    success: async (res) => {
      if (res.confirm) {
        try {
          await observationStore.deleteRecord(record.id)
          uni.showToast({ title: '已删除', icon: 'success', duration: 1200 })
        } catch (e) {
          uni.showToast({ title: '删除失败', icon: 'none' })
        }
      }
    }
  })
}
</script>

<style scoped>
.moment-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: var(--bg);
  background-image:
    radial-gradient(circle at 10% 20%, var(--deco-primary, rgba(255, 107, 91, 0.05)) 0%, transparent 40%),
    radial-gradient(circle at 90% 80%, var(--deco-secondary, rgba(52, 211, 153, 0.04)) 0%, transparent 40%);
}

/* ── Header ── */
.moment-header {
  flex-shrink: 0;
  background: linear-gradient(135deg, var(--color-primary-50), var(--color-primary-100));
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-bottom: 2rpx solid var(--color-primary-200);
  height: 88rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
}

.moment-header .header-title {
  color: var(--color-primary-dark);
  font-size: var(--font-xl);
  font-weight: 700;
}

.header-count {
  font-size: var(--font-xs);
  color: var(--color-primary);
  background: var(--color-primary-50);
  padding: 4rpx 16rpx;
  border-radius: var(--radius-full);
  font-weight: 500;
}

/* ── Content ── */
.moment-content {
  flex: 1;
  overflow-y: auto;
  padding: var(--space-md);
  padding-bottom: var(--space-3xl);
}

/* ── Weekly Report Card (PRD P1-1) ── */
.wr-card {
  border-radius: var(--radius-xl);
  padding: 36rpx 32rpx;
  margin-bottom: 32rpx;
  box-shadow: var(--shadow-md);
}

/* State 1: 已生成 */
.wr-card-ready {
  background: linear-gradient(135deg, #FFFBF0, #FFFFFF, #FFFCF8);
  border: 2rpx solid #F0D78C;
  position: relative;
  overflow: hidden;
}

.wr-card-ready::before {
  content: '';
  position: absolute;
  top: -20rpx;
  right: -20rpx;
  width: 100rpx;
  height: 100rpx;
  background: radial-gradient(circle, rgba(240, 215, 140, 0.25) 0%, transparent 70%);
  border-radius: 50%;
}

.wr-card-top {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 16rpx;
}

.wr-ready-icon {
  font-size: 44rpx;
}

.wr-ready-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4rpx;
}

.wr-ready-title {
  font-size: var(--font-md);
  font-weight: 700;
  color: var(--text-primary);
}

.wr-ready-date {
  font-size: var(--font-xs);
  color: var(--text-tertiary);
}

.wr-ready-arrow {
  font-size: 32rpx;
  color: #D4A84B;
  font-weight: 700;
}

.wr-tags {
  display: flex;
  gap: 10rpx;
  flex-wrap: wrap;
  margin-bottom: 12rpx;
}

.wr-tag {
  padding: 6rpx 18rpx;
  background: #FFF8E1;
  color: #B8860B;
  border-radius: var(--radius-full);
  font-size: var(--font-xs);
  font-weight: 600;
}

.wr-preview {
  font-size: var(--font-sm);
  color: var(--text-secondary);
  line-height: 1.7;
  display: block;
}

/* State 2: 生成中 */
.wr-card-generating {
  background: linear-gradient(135deg, #F8F6FF, #FFFFFF, #F8F4FF);
  border: 2rpx solid #D4C5F0;
  text-align: center;
  padding: 44rpx 32rpx;
}

.wr-generating-dots {
  display: flex;
  justify-content: center;
  gap: 12rpx;
  margin-bottom: 20rpx;
}

.wr-dot {
  width: 14rpx;
  height: 14rpx;
  border-radius: 50%;
  background: #B8A0E0;
  animation: wrDotPulse 1.4s ease-in-out infinite;
}

.wr-dot:nth-child(2) { animation-delay: 0.2s; }
.wr-dot:nth-child(3) { animation-delay: 0.4s; }

@keyframes wrDotPulse {
  0%, 80%, 100% { opacity: 0.3; transform: scale(0.8); }
  40% { opacity: 1; transform: scale(1); }
}

.wr-generating-title {
  font-size: var(--font-md);
  font-weight: 700;
  color: var(--text-primary);
  display: block;
  margin-bottom: 8rpx;
}

.wr-generating-sub {
  font-size: var(--font-sm);
  color: var(--text-tertiary);
  display: block;
}

/* State 3: 引导生成 */
.wr-card-cta {
  background: linear-gradient(155deg, #FFFFFF 0%, #FFFBF7 100%);
  border: 2rpx solid var(--color-primary-200);
  text-align: center;
  padding: 40rpx 32rpx 36rpx;
}

.wr-cta-icon {
  font-size: 56rpx;
  display: block;
  margin-bottom: 16rpx;
}

.wr-cta-title {
  font-size: var(--font-lg);
  font-weight: 700;
  color: var(--text-primary);
  display: block;
  margin-bottom: 8rpx;
}

.wr-cta-desc {
  font-size: var(--font-sm);
  color: var(--text-tertiary);
  display: block;
  margin-bottom: 24rpx;
  line-height: 1.5;
}

.wr-cta-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 88rpx;
  background: linear-gradient(135deg, var(--color-primary), #FF8A7A);
  border-radius: var(--radius-full);
  box-shadow: 0 8rpx 28rpx rgba(255, 107, 91, 0.30);
  transition: all 0.15s;
}

.wr-cta-btn:active {
  opacity: 0.88;
  transform: scale(0.97);
}

.wr-cta-btn text {
  color: #FFFFFF;
  font-size: var(--font-lg);
  font-weight: 700;
  letter-spacing: 2rpx;
}

/* State 4: 数据不足 */
.wr-card-dim {
  background: var(--bg-card);
  border: 2rpx solid var(--border-card);
  text-align: center;
  padding: 36rpx 32rpx;
}

.wr-dim-icon {
  font-size: 40rpx;
  display: block;
  margin-bottom: 10rpx;
}

.wr-dim-text {
  font-size: var(--font-sm);
  color: var(--text-tertiary);
  line-height: 1.6;
}

/* ── Section Label ── */
.section-label {
  display: flex;
  align-items: center;
  gap: 8rpx;
  font-size: var(--font-md);
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 20rpx;
}

.section-label-dot {
  width: 8rpx;
  height: 8rpx;
  border-radius: 50%;
  background: var(--color-primary);
}

.section-label-date {
  font-size: var(--font-sm);
  font-weight: 400;
  color: var(--text-tertiary);
  margin-left: 4rpx;
}

/* ── Input Card ── */
.observation-card {
  background: linear-gradient(155deg, #FFFFFF 0%, #FFFCF8 100%);
  border-radius: var(--radius-lg);
  padding: 32rpx;
  box-shadow: var(--shadow-md);
  border: 2rpx solid var(--border-card);
}

.child-picker-row {
  display: flex;
  align-items: center;
  gap: 10rpx;
  margin-bottom: 20rpx;
  flex-wrap: wrap;
}

.child-picker-label {
  font-size: var(--font-xs);
  color: var(--text-tertiary);
  margin-right: 4rpx;
}

.child-chip {
  padding: 8rpx 20rpx;
  border-radius: var(--radius-full);
  font-size: 22rpx;
  font-weight: 500;
  background: var(--bg);
  color: var(--text-tertiary);
  border: 2rpx solid var(--border-card);
  transition: all 0.15s;
}

.child-chip.active {
  background: var(--color-primary-50);
  color: var(--color-primary-dark);
  border-color: var(--color-primary);
  font-weight: 600;
}

.obs-textarea {
  width: 100%;
  min-height: 140rpx;
  border: 2rpx solid var(--border-card);
  border-radius: var(--radius-md);
  padding: 20rpx 24rpx;
  font-size: var(--font-base);
  background: var(--bg);
  box-sizing: border-box;
  line-height: 1.7;
  transition: border-color 0.2s, background 0.2s;
  margin-bottom: 20rpx;
}

.obs-textarea:focus {
  border-color: var(--color-primary-light);
  background: #FFFFFF;
  box-shadow: 0 0 0 4rpx rgba(255, 107, 91, 0.06);
}

.input-bottom-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.mood-picker {
  display: flex;
  gap: 8rpx;
}

.mood-chip {
  width: 60rpx;
  height: 60rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32rpx;
  background: var(--bg);
  border: 2rpx solid var(--border-card);
  transition: all 0.15s;
}

.mood-chip.active {
  border-color: var(--color-primary);
  background: var(--color-primary-50);
  transform: scale(1.12);
}

.input-actions {
  display: flex;
  gap: 12rpx;
}

.obs-btn {
  padding: 16rpx 32rpx;
  border-radius: var(--radius-full);
  border: none;
  font-size: var(--font-base);
  font-weight: 700;
  transition: all 0.2s ease;
}

.cancel-btn {
  background: var(--bg);
  color: var(--text-tertiary);
  border: 2rpx solid var(--border-card);
}

.submit-btn {
  background: #DDD9D2;
  color: #FFFFFF;
}

.submit-btn.active {
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-dark));
  box-shadow: 0 4px 16px rgba(255, 107, 91, 0.30);
}

.submit-btn.active:active {
  opacity: 0.85;
  transform: scale(0.96);
}

/* ── Empty Today ── */
.empty-today {
  text-align: center;
  padding: 60rpx 48rpx;
  background: linear-gradient(160deg, #FFFFFF 0%, #FFFBF7 100%);
  border-radius: var(--radius-xl);
  box-shadow: var(--shadow-md);
  border: 2rpx dashed var(--color-primary-200);
  transition: all 0.15s;
}

.empty-today:active {
  background: var(--color-primary-50);
  border-color: var(--color-primary);
}

.empty-today-icon {
  width: 120rpx;
  height: 120rpx;
  border-radius: 30rpx;
  background: linear-gradient(135deg, var(--color-primary-50), var(--color-primary-100));
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 24rpx;
  font-size: 56rpx;
}

.empty-today-title {
  font-size: var(--font-lg);
  font-weight: 700;
  color: var(--text-primary);
  display: block;
  margin-bottom: 10rpx;
}

.empty-today-desc {
  font-size: var(--font-sm);
  color: var(--text-tertiary);
  display: block;
}

/* ── Today Records ── */
.today-records {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.record-item {
  background: linear-gradient(155deg, #FFFFFF 0%, #FFFCF8 100%);
  border-radius: var(--radius-md);
  padding: 28rpx 32rpx;
  box-shadow: var(--shadow-sm);
  border: 2rpx solid var(--border-card);
  border-left: 6rpx solid var(--color-primary);
}

.ri-content {
  display: flex;
  gap: 10rpx;
  align-items: flex-start;
  margin-bottom: 16rpx;
}

.ri-mood {
  font-size: 36rpx;
  flex-shrink: 0;
  margin-top: -2rpx;
}

.ri-text {
  font-size: var(--font-base);
  color: var(--text-primary);
  line-height: 1.7;
  flex: 1;
}

.ri-footer {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.ri-child {
  font-size: var(--font-xs);
  color: var(--color-primary);
  font-weight: 500;
}

.ri-ref-indicator {
  font-size: var(--font-xs);
  color: var(--color-secondary, #F59E4B);
  font-weight: 500;
}

.ti-ref-indicator {
  font-size: var(--font-xs);
  color: var(--color-secondary, #F59E4B);
  font-weight: 500;
}

.ri-time {
  font-size: var(--font-xs);
  color: var(--text-tertiary);
  flex: 1;
}

.ri-actions {
  display: flex;
  gap: 20rpx;
}

.ri-action {
  font-size: var(--font-xs);
  color: var(--text-tertiary);
}

.ri-action:active {
  color: var(--color-primary);
}

.ri-action.danger:active {
  color: #E53E3E;
}

.add-another {
  text-align: center;
  padding: 24rpx;
  color: var(--color-primary);
  font-size: var(--font-sm);
  font-weight: 600;
  border: 2rpx dashed var(--color-primary-200);
  border-radius: var(--radius-md);
  background: var(--color-primary-50);
  transition: all 0.15s;
}

.add-another:active {
  background: var(--color-primary-100);
}

/* ── History Section ── */
.history-section {
  margin-top: 48rpx;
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
  padding-left: 28rpx;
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

.timeline-group {
  margin-bottom: 36rpx;
}

.tg-header {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-bottom: 16rpx;
}

.tg-date {
  font-size: var(--font-sm);
  font-weight: 600;
  color: var(--text-secondary);
}

.tg-count {
  font-size: var(--font-xs);
  color: var(--text-tertiary);
}

.timeline-item {
  position: relative;
  margin-bottom: 16rpx;
  display: flex;
  gap: 20rpx;
}

.ti-node {
  position: absolute;
  left: -19rpx;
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

.ti-card {
  flex: 1;
  background: linear-gradient(155deg, #FFFFFF 0%, #FFFCF8 100%);
  border-radius: var(--radius-md);
  padding: 24rpx 28rpx;
  box-shadow: var(--shadow-sm);
  border: 2rpx solid var(--border-card);
}

.ti-card-top {
  display: flex;
  align-items: center;
  gap: 10rpx;
  margin-bottom: 10rpx;
}

.ti-mood {
  font-size: 28rpx;
}

.ti-child {
  font-size: var(--font-xs);
  color: var(--color-primary);
  font-weight: 500;
}

.ti-time {
  font-size: var(--font-xs);
  color: var(--text-tertiary);
  flex: 1;
  text-align: right;
}

.ti-content {
  font-size: var(--font-sm);
  color: var(--text-primary);
  line-height: 1.65;
  display: block;
  margin-bottom: 12rpx;
}

.ti-actions {
  display: flex;
  gap: 20rpx;
}

.ti-action {
  font-size: var(--font-xs);
  color: var(--text-tertiary);
}

.ti-action:active {
  color: var(--color-primary);
}

.ti-action.danger:active {
  color: #E53E3E;
}

/* ── Photo ── */
.photo-row {
  margin-bottom: 20rpx;
}

.photo-add-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10rpx;
  padding: 24rpx;
  border: 2rpx dashed var(--color-primary-200);
  border-radius: var(--radius-md);
  background: var(--color-primary-50);
  transition: all 0.15s;
}

.photo-add-btn:active {
  background: var(--color-primary-100);
  border-color: var(--color-primary);
}

.photo-add-icon {
  font-size: 36rpx;
}

.photo-add-text {
  font-size: var(--font-sm);
  color: var(--color-primary-dark);
  font-weight: 600;
}

.photo-preview-row {
  position: relative;
  display: inline-block;
  border-radius: var(--radius-md);
  overflow: hidden;
}

.photo-preview {
  width: 160rpx;
  height: 160rpx;
  border-radius: var(--radius-md);
  border: 2rpx solid var(--border-card);
}

.photo-preview-overlay {
  position: absolute;
  top: 6rpx;
  right: 6rpx;
  width: 40rpx;
  height: 40rpx;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.45);
  display: flex;
  align-items: center;
  justify-content: center;
}

.photo-remove-icon {
  color: #FFFFFF;
  font-size: 22rpx;
  font-weight: 700;
}

.ri-text-wrap {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.ri-thumb {
  width: 120rpx;
  height: 120rpx;
  border-radius: var(--radius-sm);
  border: 2rpx solid var(--border-card);
}

.ti-thumb {
  width: 140rpx;
  height: 140rpx;
  border-radius: var(--radius-sm);
  border: 2rpx solid var(--border-card);
  margin-bottom: 12rpx;
}

/* ── Empty History ── */
.empty-history {
  text-align: center;
  padding: 64rpx 32rpx;
}

.empty-history-text {
  font-size: var(--font-sm);
  color: var(--text-tertiary);
}
</style>
