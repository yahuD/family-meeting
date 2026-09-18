<template>
  <view class="fm-page">
    <view class="fm-header-bar" :style="{ paddingTop: (statusBarHeight + 12) + 'px' }">
      <text class="fm-header-title">一刻</text>
      <text v-if="observationStore.totalCount > 0" class="fm-header-count">{{ observationStore.totalCount }} 条记录</text>
    </view>

    <scroll-view class="fm-content" scroll-y>
      <!-- Skeleton — 加载中且无缓存数据时显示 -->
      <view v-if="observationStore.loading && observationStore.totalCount === 0" class="fm-skeleton">
        <view class="fm-skel-card fm-skel-card--hero" />
        <view class="fm-skel-card" />
        <view class="fm-skel-card fm-skel-card--short" />
        <view class="fm-skel-card fm-skel-card--medium" />
      </view>

      <!-- Weekly Report Card -->
      <view v-if="weekReport && weekReport.status !== 'PENDING'" class="fm-card-hero fm-fade-in" @click="openWeeklyReport">
        <view class="fm-wr-top">
          <view class="fm-wr-icon-wrap">
            <app-icon name="report-book" :size="44" color="#E8815A" />
          </view>
          <view class="fm-wr-info">
            <text class="fm-wr-title">本周成长周报</text>
            <text class="fm-wr-date">{{ weekDateRange }}</text>
          </view>
          <app-icon name="chevron-right" :size="32" color="#E8815A" />
        </view>
        <view v-if="weekTags.length > 0" class="fm-wr-tags">
          <text v-for="tag in weekTags" :key="tag" class="fm-wr-tag">{{ tag }}</text>
        </view>
        <text class="fm-wr-preview">{{ weekPreview }}</text>
      </view>

      <view v-else-if="weekGenerating || (weekReport && weekReport.status === 'PENDING')" class="fm-card-hero fm-fade-in fm-wr-generating">
        <view class="fm-loading-dots"><view class="fm-dot" /><view class="fm-dot" /><view class="fm-dot" /></view>
        <text class="fm-wr-gen-title">正在为你生成周报</text>
        <text class="fm-wr-gen-sub">综合本周的对话和观察记录，提炼成长洞察</text>
      </view>

      <view v-else-if="weekActivityCount >= 2" class="fm-card-hero fm-fade-in fm-text-center">
        <text class="fm-wr-cta-title">本周已记录 {{ weekActivityCount }} 个成长瞬间</text>
        <text class="fm-wr-cta-desc">这些记录里，藏着孩子这一周的成长故事</text>
        <view class="fm-btn-primary fm-wr-cta-btn" @click.stop="generateWeekReport"><text>生成成长周报</text></view>
      </view>

      <view v-else-if="weekActivityCount > 0" class="fm-card-hero fm-fade-in fm-text-center">
        <text class="fm-wr-cta-desc">再记录几个瞬间，就能生成周报啦</text>
      </view>

      <!-- Today Section -->
      <view class="fm-today-section fm-fade-in">
        <text class="fm-section-label">今天 · {{ todayDateStr }}</text>

        <!-- Input Card -->
        <view v-if="showInput" class="fm-card fm-input-card">
          <view v-if="userStore.children.length > 0" class="fm-child-row">
            <text class="fm-child-label">关于</text>
            <view
              v-for="child in userStore.children"
              :key="child.id"
              class="fm-child-chip"
              :class="{ active: selectedChildId === child.id }"
              @click="selectedChildId = selectedChildId === child.id ? null : child.id"
            >
              <text>{{ child.avatar }} {{ child.name }}</text>
            </view>
            <view class="fm-child-chip" :class="{ active: selectedChildId === null }" @click="selectedChildId = null"><text>通用</text></view>
          </view>

          <textarea
            class="fm-obs-input"
            v-model="inputContent"
            placeholder="记录今天观察到的瞬间，比如：今天主动和我分享了学校里的趣事"
            :maxlength="500"
            auto-height
            :focus="autoFocus"
          />

          <view class="fm-photo-row">
            <view v-if="selectedImage" class="fm-photo-preview-wrap">
              <image class="fm-photo-preview" :src="fullUrl(selectedImage)" mode="aspectFill" @click="previewPhoto(selectedImage)" />
              <view class="fm-photo-remove" @click="removePhoto"><text>✕</text></view>
            </view>
            <view v-else class="fm-photo-add" @click="choosePhoto">
              <app-icon name="photo-frame" :size="28" color="#E8815A" />
              <text>添加照片</text>
            </view>
          </view>

          <view class="fm-input-bottom">
            <mood-picker v-model="inputMood" />
            <view class="fm-input-actions">
              <button v-if="editingId" class="fm-btn-ghost" @click="cancelEdit" hover-class="none">取消</button>
              <button class="fm-btn-primary" :class="{ disabled: !inputContent.trim() }" :disabled="!inputContent.trim() || observationStore.submitting" @click="onSubmit" hover-class="none">{{ editingId ? '保存' : '记录' }}</button>
            </view>
          </view>
        </view>

        <!-- Today Records -->
        <view v-if="observationStore.todayRecords.length > 0" class="fm-today-list">
          <observation-card
            v-for="record in observationStore.todayRecords"
            :key="record.id"
            :content="record.content"
            :mood="record.mood"
            :thumb-url="fullUrl(record.thumbUrl || record.thumb_url)"
            :child-name="childName(record.childProfileId)"
            :created-at="record.createdAt || record.created_at"
            :show-actions="true"
            @preview="previewPhoto(fullUrl(record.imageUrl || record.image_url))"
            @edit="startEdit(record)"
            @delete="onDelete(record)"
          />
          <view v-if="!showInput" class="fm-add-more" @click="openInput">
            <app-icon name="pencil-doodle" :size="28" color="#E8815A" />
            <text>再记一条</text>
          </view>
        </view>

        <!-- Empty Today -->
        <view
          v-if="!observationStore.todayRecorded && !showInput && !observationStore.submitting"
          class="fm-card fm-empty-today fm-fade-in"
          @click="openInput"
        >
          <view class="fm-empty-icon-wrap">
            <app-icon name="pencil-doodle" :size="64" color="#E8815A" />
          </view>
          <text class="fm-empty-title">记录今天的一个瞬间</text>
          <text class="fm-empty-desc">一句话就好，孩子的成长值得被看见</text>
        </view>
      </view>

      <!-- History Timeline -->
      <view v-if="observationStore.groupedByDate.length > 0" class="fm-history-section">
        <text class="fm-section-label">历史记录</text>
        <view class="fm-timeline">
          <view v-for="group in observationStore.groupedByDate" :key="group.date" class="fm-tl-group">
            <view class="fm-tl-date-row">
              <view class="fm-tl-date-dot" />
              <text class="fm-tl-date">{{ formatGroupDate(group.date) }}</text>
              <text class="fm-tl-count">{{ group.items.length }} 条</text>
            </view>
            <view v-for="record in group.items" :key="record.id" class="fm-tl-item">
              <view class="fm-tl-dot" />
              <view class="fm-card fm-tl-card">
                <view class="fm-tl-card-top">
                  <text v-if="record.mood" class="fm-tl-mood">{{ moodEmoji(record.mood) }}</text>
                  <text v-if="childName(record.childProfileId)" class="fm-tl-child">{{ childName(record.childProfileId) }}</text>
                  <text v-if="isReferenced(record)" class="fm-tl-ref">已关联</text>
                  <text class="fm-tl-time">{{ formatTime(record.createdAt || record.created_at) }}</text>
                </view>
                <text class="fm-tl-content">{{ record.content }}</text>
                <image
                  v-if="record.thumbUrl || record.thumb_url"
                  class="fm-tl-thumb"
                  :src="fullUrl(record.thumbUrl || record.thumb_url)"
                  mode="aspectFill"
                  @click.stop="previewPhoto(fullUrl(record.imageUrl || record.image_url))"
                />
                <view class="fm-tl-actions">
                  <text class="fm-tl-action" @click="talkAbout(record)">聊聊</text>
                  <text class="fm-tl-action" @click="startEdit(record)">编辑</text>
                  <text class="fm-tl-action danger" @click="onDelete(record)">删除</text>
                </view>
              </view>
            </view>
          </view>
        </view>
      </view>

      <view v-if="!observationStore.loading && observationStore.totalCount === 0 && observationStore.todayRecorded" class="fm-text-center" style="padding:64rpx;">
        <text class="fm-text-muted" style="font-size:24rpx;">还没有历史记录</text>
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
import AppIcon from '@/components/app-icon/app-icon.vue'
import MoodPicker from '@/components/mood-picker/mood-picker.vue'
import ObservationCard from '@/components/observation-card/observation-card.vue'
const { getCurrentReport, generateReport: genReport } = chatApi

const observationStore = useObservationStore()
const userStore = useUserStore()
const chatStore = useChatStore()

// mood-picker 存英文 value（现行），历史数据为中文 value——两套都要映射
const moods = [
  { value: 'happy', emoji: '😊' }, { value: 'surprise', emoji: '🤩' }, { value: 'calm', emoji: '😌' },
  { value: 'sad', emoji: '😢' }, { value: 'angry', emoji: '😠' }, { value: 'proud', emoji: '💪' },
  { value: '开心', emoji: '😊' }, { value: '感动', emoji: '🥹' }, { value: '担忧', emoji: '😟' },
  { value: '生气', emoji: '😤' }, { value: '平常', emoji: '😌' }
]
function moodEmoji(mood) { const m = moods.find(x => x.value === mood); return m ? m.emoji : '' }

const IMG_BASE = import.meta.env.VITE_BASE_URL || 'https://fm.demo-dev.cn'
function fullUrl(path) { if (!path) return ''; if (path.startsWith('http')) return path; if (path.startsWith('wxfile://')) return path; return IMG_BASE + path }

const statusBarHeight = ref(0)
const showInput = ref(false); const autoFocus = ref(false); const inputContent = ref(''); const inputMood = ref('')
const selectedChildId = ref(null); const editingId = ref(null); const selectedImage = ref('')
const pendingImageUrl = ref(''); const pendingThumbUrl = ref(''); const uploading = ref(false)

const weekReport = ref(null); const weekActivityCount = ref(0); const weekTags = ref([]); const weekGenerating = ref(false)
let pollTimer = null

const weekPreview = computed(() => { if (!weekReport.value) return ''; const summary = weekReport.value.concernsSummary || weekReport.value.aiInsight || ''; return summary.length > 80 ? summary.substring(0, 80) + '...' : summary })
const weekDateRange = computed(() => { if (!weekReport.value || !weekReport.value.weekStart) return ''; const s = weekReport.value.weekStart; const e = weekReport.value.weekEnd; const fmt = (d) => { if (!d) return ''; const date = new Date(d); return (date.getMonth() + 1) + '月' + date.getDate() + '日' }; return fmt(s) + ' — ' + fmt(e) })

async function fetchWeekReport() { try { const res = await getCurrentReport(); const data = res.data || res; if (data) { const rpt = data.report || null; weekActivityCount.value = data.activityCount || 0; if (rpt && rpt.status === 'PENDING') { weekReport.value = rpt; weekGenerating.value = true; startPolling() } else if (rpt && (rpt.status === 'READY' || !rpt.status)) { weekReport.value = rpt; weekGenerating.value = false; stopPolling(); if (rpt.keywords) { try { weekTags.value = JSON.parse(rpt.keywords) } catch (e) { weekTags.value = [] } } } else { weekReport.value = null; weekGenerating.value = false } } } catch (e) { console.error('[周报] 获取失败:', e) } }
function startPolling() { stopPolling(); pollTimer = setInterval(async () => { try { const res = await getCurrentReport(); const data = res.data || res; const rpt = data && data.report ? data.report : null; if (rpt && rpt.status === 'READY') { weekReport.value = rpt; weekGenerating.value = false; stopPolling(); if (rpt.keywords) { try { weekTags.value = JSON.parse(rpt.keywords) } catch (e) { weekTags.value = [] } }; uni.showToast({ title: '周报已生成', icon: 'success' }) } else if (rpt && rpt.status === 'FAILED') { weekReport.value = null; weekGenerating.value = false; stopPolling(); uni.showToast({ title: '生成失败，请稍后重试', icon: 'none' }) } } catch (e) {} }, 3000) }
function stopPolling() { if (pollTimer) { clearInterval(pollTimer); pollTimer = null } }
async function generateWeekReport() { weekGenerating.value = true; try { const res = await genReport(); const data = res.data || res; if (data && data.report) { weekReport.value = data.report; weekActivityCount.value = data.report.activityCount || weekActivityCount.value; if (data.report.status === 'PENDING') { startPolling() } else if (data.report.status === 'READY' || !data.report.status) { weekGenerating.value = false; uni.showToast({ title: '周报已生成', icon: 'success' }); await fetchWeekReport() } } else { weekGenerating.value = false; uni.showToast({ title: data.msg || '生成失败', icon: 'none' }) } } catch (e) { weekGenerating.value = false; uni.showToast({ title: '生成失败', icon: 'none' }) } }
function openWeeklyReport() { uni.navigateTo({ url: '/subpackages/moment/weekly-report' }) }
function talkAbout(record) { const message = `我记录了「${record.content}」，能帮我分析一下这意味着什么吗？`; const childId = record.childProfileId || record.child_profile_id; const child = childId ? userStore.children.find(c => c.id === childId) : null; chatStore.startNewChat('观察回顾', message, child); uni.switchTab({ url: '/pages/chat/chat' }) }

const todayDateStr = computed(() => { const d = new Date(); const weekDays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']; return `${d.getMonth() + 1}月${d.getDate()}日 · ${weekDays[d.getDay()]}` })
function isReferenced(record) { return observationStore.referencedIds.includes(record.id) }
function childName(childProfileId) { if (!childProfileId || !userStore.children.length) return null; const child = userStore.children.find(c => c.id === childProfileId); return child ? child.name : null }
function formatTime(ts) { if (!ts) return ''; const d = new Date(ts); const pad = n => String(n).padStart(2, '0'); return `${pad(d.getHours())}:${pad(d.getMinutes())}` }
function formatGroupDate(dateStr) { if (!dateStr) return ''; const d = new Date(dateStr); const now = new Date(); const yesterday = new Date(now); yesterday.setDate(yesterday.getDate() - 1); const month = d.getMonth() + 1; const day = d.getDate(); const weekDays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']; if (dateStr === now.toISOString().split('T')[0]) return '今天'; if (dateStr === yesterday.toISOString().split('T')[0]) return '昨天'; return `${month}月${day}日 · ${weekDays[d.getDay()]}` }

onShareAppMessage(() => ({ title: '每日家晤，让爱清晰', path: '/pages/moment/moment', imageUrl: `${import.meta.env.VITE_BASE_URL || 'https://fm.demo-dev.cn'}/static/family-meeting.png` }))
onShareTimeline(() => ({ title: '每日家晤，让爱清晰', imageUrl: `${import.meta.env.VITE_BASE_URL || 'https://fm.demo-dev.cn'}/static/family-meeting.png` }))

onMounted(async () => {
  uni.getSystemInfo({ success: (info) => { statusBarHeight.value = info.statusBarHeight || 0 } })
  if (!userStore.isInitialized) userStore.restoreFromStorage()
  // 先渲染缓存，让用户立即看到内容
  observationStore.restoreFromStorage()
  // 后台刷新数据
  observationStore.fetchAll()
  await observationStore.checkToday()
  if (observationStore.todayRecorded) observationStore.fetchToday()
  fetchWeekReport()
  observationStore.fetchReferencedIds()
})
onUnmounted(() => { stopPolling() })

async function choosePhoto() { try { const res = await uni.chooseImage({ count: 1, sizeType: ['compressed'], sourceType: ['album', 'camera'] }); const filePath = res.tempFilePaths && res.tempFilePaths[0]; if (!filePath) return; selectedImage.value = filePath; uploading.value = true; try { const urls = await observationStore.uploadImage(filePath); pendingImageUrl.value = urls.imageUrl; pendingThumbUrl.value = urls.thumbUrl } catch (e) { uni.showToast({ title: '照片上传失败', icon: 'none' }); selectedImage.value = '' } finally { uploading.value = false } } catch (e) { const errMsg = (e && e.errMsg) || ''; if (errMsg.indexOf('cancel') === -1) { console.error('[一刻] 选择照片失败:', e); uni.showToast({ title: '无法打开相册，请检查相机/相册权限', icon: 'none' }) } } }
function removePhoto() { selectedImage.value = ''; pendingImageUrl.value = ''; pendingThumbUrl.value = '' }
function previewPhoto(url) { if (!url) return; const full = fullUrl(url); uni.previewImage({ urls: [full], current: full }) }
function openInput() { showInput.value = true; autoFocus.value = true }
function cancelEdit() { showInput.value = false; editingId.value = null; inputContent.value = ''; inputMood.value = ''; selectedChildId.value = null; removePhoto(); if (observationStore.todayRecords.length === 0) observationStore.todayRecorded = false }
async function onSubmit() { const content = inputContent.value.trim(); if (!content) return; try { const imgUrl = pendingImageUrl.value || null; const thumbUrl = pendingThumbUrl.value || null; if (editingId.value) { await observationStore.editRecord(editingId.value, content, inputMood.value || null, selectedChildId.value, imgUrl, thumbUrl) } else { await observationStore.submit(content, inputMood.value || null, selectedChildId.value, imgUrl, thumbUrl) }; inputContent.value = ''; inputMood.value = ''; selectedChildId.value = null; editingId.value = null; removePhoto(); showInput.value = false; uni.showToast({ title: '已记录', icon: 'success', duration: 1200 }) } catch (e) {} }
function startEdit(record) { editingId.value = record.id; inputContent.value = record.content || ''; inputMood.value = record.mood || ''; selectedChildId.value = record.childProfileId || record.child_profile_id || null; const thumb = record.thumbUrl || record.thumb_url || ''; const img = record.imageUrl || record.image_url || ''; selectedImage.value = thumb; pendingImageUrl.value = img; pendingThumbUrl.value = thumb; showInput.value = true; autoFocus.value = false; uni.pageScrollTo({ scrollTop: 0, duration: 200 }) }
function onDelete(record) { uni.showModal({ title: '删除记录', content: '确定要删除这条观察记录吗？', success: async (res) => { if (res.confirm) { try { await observationStore.deleteRecord(record.id); uni.showToast({ title: '已删除', icon: 'success', duration: 1200 }) } catch (e) { uni.showToast({ title: '删除失败', icon: 'none' }) } } } }) }
</script>

<style lang="scss" scoped>
.fm-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: $fm-paper;
}

.fm-header-bar {
  flex-shrink: 0;
  padding: 0 32rpx 20rpx;  /* top 由动态 statusBarHeight 处理 */
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.fm-header-title {
  font-size: var(--fm-font-2xl);
  font-weight: 700;
  color: $fm-ink;
  letter-spacing: var(--fm-tracking-tight);
}

.fm-header-count {
  font-size: 22rpx;
  color: $fm-peach;
  background: $fm-peach-soft;
  padding: 4rpx 16rpx;
  border: 1.5rpx dashed $fm-peach;
  border-radius: var(--fm-radius-badge);
  font-weight: 600;
}

.fm-content {
  flex: 1;
  overflow-y: auto;
  padding: var(--fm-space-md);
  padding-bottom: var(--fm-space-xl);
}

/* ─── Weekly Report ─── */
.fm-wr-top {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 16rpx;
}

.fm-wr-icon-wrap {
  width: 64rpx;
  height: 64rpx;
  border-radius: var(--fm-radius-badge);
  background: $fm-peach-soft;
  border: 1.5rpx dashed $fm-peach;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  transform: var(--fm-tilt-left);
}

.fm-wr-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4rpx;
}

.fm-wr-title {
  font-size: var(--fm-font-md);
  font-weight: 700;
  color: $fm-ink;
}

.fm-wr-date {
  font-size: var(--fm-font-xs);
  color: $fm-pencil;
}

.fm-wr-tags {
  display: flex;
  gap: 10rpx;
  flex-wrap: wrap;
  margin-bottom: 12rpx;
}

.fm-wr-tag {
  padding: 6rpx 18rpx;
  background: $fm-butter-soft;
  color: $fm-warning;
  border: 1.5rpx dashed $fm-butter;
  border-radius: var(--fm-radius-badge);
  font-size: 22rpx;
  font-weight: 600;
}

.fm-wr-preview {
  font-size: var(--fm-font-sm);
  color: $fm-ink-soft;
  line-height: 1.7;
  display: block;
}

.fm-wr-generating {
  text-align: center;
  padding: 48rpx 32rpx;
}

.fm-wr-gen-title {
  font-size: var(--fm-font-md);
  font-weight: 700;
  color: $fm-ink;
  display: block;
  margin-top: 20rpx;
  margin-bottom: 8rpx;
}

.fm-wr-gen-sub {
  font-size: var(--fm-font-sm);
  color: $fm-pencil;
  display: block;
}

.fm-wr-cta-title {
  font-size: var(--fm-font-lg);
  font-weight: 700;
  color: $fm-ink;
  display: block;
  margin-bottom: 8rpx;
}

.fm-wr-cta-desc {
  font-size: var(--fm-font-sm);
  color: $fm-pencil;
  display: block;
  margin-bottom: 24rpx;
  line-height: 1.5;
}

.fm-wr-cta-btn {
  display: inline-flex;
  padding: 22rpx 48rpx;
}

/* ─── Today Section ─── */
.fm-today-section {
  margin-top: 32rpx;
  margin-bottom: 48rpx;
}

.fm-section-label {
  font-size: var(--fm-font-md);
  font-weight: 700;
  color: $fm-ink;
  letter-spacing: var(--fm-tracking-tight);
  display: block;
  margin-bottom: 20rpx;
}

/* ─── Input Card ─── */
.fm-input-card {
  margin-bottom: 20rpx;
}

.fm-child-row {
  display: flex;
  align-items: center;
  gap: 10rpx;
  margin-bottom: 20rpx;
  flex-wrap: wrap;
}

.fm-child-label {
  font-size: var(--fm-font-xs);
  color: $fm-pencil;
  margin-right: 4rpx;
}

.fm-child-chip {
  padding: 8rpx 20rpx;
  border-radius: var(--fm-radius-badge);
  font-size: 22rpx;
  font-weight: 500;
  background: $fm-kraft-soft;
  color: $fm-ink-soft;
  border: 1.5rpx dashed $fm-kraft-border;
  transition: all var(--fm-duration-fast) var(--fm-ease-out);

  &.active {
    background: $fm-peach-soft;
    color: $fm-peach-deep;
    border-color: $fm-peach;
    border-style: solid;
    font-weight: 600;
  }
}

.fm-obs-input {
  width: 100%;
  min-height: 140rpx;
  border: 2rpx dashed $fm-kraft-border;
  border-radius: var(--fm-radius-input);
  padding: 20rpx 24rpx;
  font-size: var(--fm-font-base);
  background: $fm-paper;
  box-sizing: border-box;
  line-height: 1.7;
  transition: border-color 0.2s;
  margin-bottom: 20rpx;

  &:focus {
    border-color: $fm-peach;
    background: $fm-peach-soft;
  }
}

.fm-photo-row {
  margin-bottom: 20rpx;
}

.fm-photo-add {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10rpx;
  padding: 24rpx;
  border: 2rpx dashed $fm-kraft-border;
  border-radius: var(--fm-radius-input);
  background: $fm-paper;
  font-size: var(--fm-font-sm);
  color: $fm-peach;
  font-weight: 600;
  transition: all var(--fm-duration-fast) var(--fm-ease-out);

  &:active {
    background: $fm-peach-soft;
    border-color: $fm-peach;
  }
}

.fm-photo-preview-wrap {
  position: relative;
  display: inline-block;
  border-radius: var(--fm-radius-badge);
  overflow: hidden;
}

.fm-photo-preview {
  width: 160rpx;
  height: 160rpx;
  border-radius: var(--fm-radius-badge);
  border: var(--fm-border-light);
  box-shadow: var(--fm-shadow-xs);
}

.fm-photo-remove {
  position: absolute;
  top: 6rpx;
  right: 6rpx;
  width: 40rpx;
  height: 40rpx;
  border-radius: 50%;
  background: rgba(61, 50, 40, 0.55);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 22rpx;
  font-weight: 700;
}

.fm-input-bottom {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.fm-input-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12rpx;
}

.fm-btn-primary.disabled {
  background: $fm-kraft-border;
  box-shadow: none;
  opacity: 0.6;
}

/* ─── Empty Today ─── */
.fm-empty-today {
  padding: 60rpx 48rpx !important;
  text-align: center;
  border: 2rpx dashed $fm-kraft-border;
  transition: all var(--fm-duration-fast) var(--fm-ease-out);
  background: $fm-card;

  &:active {
    background: $fm-peach-soft;
    border-color: $fm-peach;
  }
}

.fm-empty-icon-wrap {
  width: 112rpx;
  height: 112rpx;
  border-radius: var(--fm-radius-hero);
  background: $fm-peach-soft;
  border: var(--fm-border-light);
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 24rpx;
  transform: var(--fm-tilt-left);
  box-shadow: var(--fm-shadow-card);
}

.fm-empty-title {
  font-size: var(--fm-font-lg);
  font-weight: 700;
  color: $fm-ink;
  letter-spacing: var(--fm-tracking-tight);
  display: block;
  margin-bottom: 10rpx;
}

.fm-empty-desc {
  font-size: var(--fm-font-sm);
  color: $fm-pencil;
  display: block;
}

/* ─── Today Records ─── */
.fm-today-list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.fm-add-more {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10rpx;
  padding: 24rpx;
  color: $fm-peach;
  font-size: var(--fm-font-sm);
  font-weight: 600;
  border: 2rpx dashed $fm-kraft-border;
  border-radius: var(--fm-radius-record);
  background: $fm-peach-soft;
  transition: all var(--fm-duration-fast) var(--fm-ease-out);

  &:active {
    background: $fm-peach-soft;
    border-color: $fm-peach;
  }
}

/* ─── History Timeline ─── */
.fm-history-section {
  margin-top: 48rpx;
}

.fm-timeline {
  position: relative;
  padding-left: 28rpx;

  &::before {
    content: '';
    position: absolute;
    top: 0;
    bottom: 0;
    left: 9rpx;
    width: 2rpx;
    background: repeating-linear-gradient(
      to bottom,
      $fm-kraft-border 0,
      $fm-kraft-border 4rpx,
      transparent 4rpx,
      transparent 8rpx
    );
  }
}

.fm-tl-group {
  margin-bottom: 36rpx;
}

.fm-tl-date-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-bottom: 16rpx;
  position: relative;
}

.fm-tl-date-dot {
  position: absolute;
  left: -19rpx;
  width: 16rpx;
  height: 16rpx;
  border-radius: 50%;
  background: $fm-peach-soft;
  border: 3rpx solid $fm-peach;
  z-index: 1;
}

.fm-tl-date {
  font-size: var(--fm-font-sm);
  font-weight: 600;
  color: $fm-peach-deep;
  padding-left: 8rpx;
}

.fm-tl-count {
  font-size: var(--fm-font-xs);
  color: $fm-pencil;
}

.fm-tl-item {
  position: relative;
  margin-bottom: 16rpx;
  display: flex;
  gap: 20rpx;
}

.fm-tl-dot {
  position: absolute;
  left: -19rpx;
  top: 24rpx;
  width: 14rpx;
  height: 14rpx;
  border-radius: 50%;
  background: $fm-kraft-soft;
  border: 2rpx dashed $fm-kraft-border;
  z-index: 1;
}

.fm-tl-card {
  flex: 1;
  padding: 24rpx 28rpx !important;
}

.fm-tl-card-top {
  display: flex;
  align-items: center;
  gap: 10rpx;
  margin-bottom: 10rpx;
}

.fm-tl-mood {
  font-size: 28rpx;
}

.fm-tl-child {
  font-size: 22rpx;
  color: $fm-peach;
  background: $fm-peach-soft;
  padding: 2rpx 14rpx;
  border-radius: var(--fm-radius-badge);
  font-weight: 600;
  border: 1.5rpx dashed $fm-peach;
}

.fm-tl-ref {
  font-size: 22rpx;
  color: $fm-mint;
  background: $fm-mint-soft;
  padding: 2rpx 14rpx;
  border-radius: var(--fm-radius-badge);
  font-weight: 600;
  border: 1.5rpx dashed $fm-mint;
}

.fm-tl-time {
  font-size: var(--fm-font-xs);
  color: $fm-pencil;
  flex: 1;
  text-align: right;
}

.fm-tl-content {
  font-size: var(--fm-font-sm);
  color: $fm-ink;
  line-height: 1.65;
  display: block;
  margin-bottom: 12rpx;
}

.fm-tl-thumb {
  width: 140rpx;
  height: 140rpx;
  border-radius: var(--fm-radius-badge);
  border: var(--fm-border-light);
  margin-bottom: 12rpx;
  box-shadow: var(--fm-shadow-xs);
}

.fm-tl-actions {
  display: flex;
  gap: 20rpx;
}

.fm-tl-action {
  font-size: 22rpx;
  color: $fm-pencil;
  padding: 4rpx 12rpx;
  border-radius: var(--fm-radius-badge);

  &:active { background: $fm-kraft-soft; color: $fm-peach; }
  &.danger:active { color: $fm-danger; }
}

.fm-text-center { text-align: center; }
.fm-text-muted { color: $fm-pencil; }

/* ─── 骨架屏 ─── */
.fm-skeleton {
  padding: 0 0 32rpx;
}

.fm-skel-card {
  height: 160rpx;
  border-radius: var(--fm-radius-record);
  background: linear-gradient(90deg, $fm-kraft-soft 0%, $fm-peach-soft 50%, $fm-kraft-soft 100%);
  background-size: 300% 100%;
  animation: shimmer 1.8s ease-in-out infinite;
  margin-bottom: 24rpx;

  &--hero {
    height: 200rpx;
    background: linear-gradient(90deg, $fm-peach-soft 0%, $fm-kraft-soft 50%, $fm-peach-soft 100%);
    background-size: 300% 100%;
  }

  &--short {
    height: 120rpx;
    width: 65%;
  }

  &--medium {
    height: 140rpx;
    width: 80%;
  }
}
</style>