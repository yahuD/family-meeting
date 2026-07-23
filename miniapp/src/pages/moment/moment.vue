<template>
  <view class="page">
    <view class="header-bar">
      <text class="header-title">一刻</text>
      <text v-if="observationStore.totalCount > 0" class="header-count">{{ observationStore.totalCount }} 条记录</text>
    </view>

    <scroll-view class="content" scroll-y>
      <!-- Weekly Report Card -->
      <view v-if="weekReport && weekReport.status !== 'PENDING'" class="card wr-ready fade-in" @click="openWeeklyReport">
        <view class="wr-top">
          <view class="wr-icon-box"><view class="icon-report"></view></view>
          <view class="wr-info">
            <text class="wr-title">本周成长周报</text>
            <text class="wr-date">{{ weekDateRange }}</text>
          </view>
          <text class="wr-arrow">→</text>
        </view>
        <view v-if="weekTags.length > 0" class="wr-tags">
          <text v-for="tag in weekTags" :key="tag" class="wr-tag">{{ tag }}</text>
        </view>
        <text class="wr-preview">{{ weekPreview }}</text>
      </view>

      <view v-else-if="weekGenerating || (weekReport && weekReport.status === 'PENDING')" class="card wr-generating fade-in">
        <view class="wr-dots"><view class="wr-dot" /><view class="wr-dot" /><view class="wr-dot" /></view>
        <text class="wr-gen-title">正在为你生成周报</text>
        <text class="wr-gen-sub">综合本周的对话和观察记录，提炼成长洞察</text>
      </view>

      <view v-else-if="weekActivityCount >= 2" class="card wr-cta fade-in text-center">
        <text class="wr-cta-title">本周已记录 {{ weekActivityCount }} 个成长瞬间</text>
        <text class="wr-cta-desc">这些记录里，藏着孩子这一周的成长故事</text>
        <view class="btn-primary wr-cta-btn" @click.stop="generateWeekReport"><text>生成成长周报</text></view>
      </view>

      <view v-else-if="weekActivityCount > 0" class="card wr-dim text-center">
        <text class="wr-dim-text">再记录几个瞬间，就能生成周报啦</text>
      </view>

      <!-- Today -->
      <view class="today-section fade-in">
        <text class="section-label">今天 · {{ todayDateStr }}</text>

        <view v-if="showInput" class="card input-card">
          <view v-if="userStore.children.length > 0" class="child-row">
            <text class="child-label">关于</text>
            <view v-for="child in userStore.children" :key="child.id" class="child-chip" :class="{ active: selectedChildId === child.id }" @click="selectedChildId = selectedChildId === child.id ? null : child.id">
              <text>{{ child.avatar }} {{ child.name }}</text>
            </view>
            <view class="child-chip" :class="{ active: selectedChildId === null }" @click="selectedChildId = null"><text>通用</text></view>
          </view>

          <textarea class="obs-input" v-model="inputContent" placeholder="记录今天观察到的瞬间，比如：今天主动和我分享了学校里的趣事" :maxlength="500" auto-height :focus="autoFocus" />

          <view class="photo-row">
            <view v-if="selectedImage" class="photo-preview-wrap">
              <image class="photo-preview" :src="fullUrl(selectedImage)" mode="aspectFill" @click="previewPhoto(selectedImage)" />
              <view class="photo-remove" @click="removePhoto"><text>✕</text></view>
            </view>
            <view v-else class="photo-add" @click="choosePhoto"><text>添加照片</text></view>
          </view>

          <view class="input-bottom">
            <view class="mood-row">
              <view v-for="m in moods" :key="m.value" class="mood-chip" :class="{ active: inputMood === m.value }" @click="inputMood = inputMood === m.value ? '' : m.value">{{ m.emoji }}</view>
            </view>
            <view class="input-actions">
              <button v-if="editingId" class="btn-text" @click="cancelEdit" hover-class="none">取消</button>
              <button class="btn-primary btn-submit" :class="{ active: inputContent.trim() }" :disabled="!inputContent.trim() || observationStore.submitting" @click="onSubmit" hover-class="none">{{ editingId ? '保存' : '记录' }}</button>
            </view>
          </view>
        </view>

        <view v-if="observationStore.todayRecords.length > 0" class="today-list">
          <view v-for="record in observationStore.todayRecords" :key="record.id" class="card record-item fade-in">
            <view class="ri-top">
              <text v-if="record.mood" class="ri-mood">{{ moodEmoji(record.mood) }}</text>
              <text class="ri-text">{{ record.content }}</text>
              <image v-if="record.thumbUrl || record.thumb_url" class="ri-thumb" :src="fullUrl(record.thumbUrl || record.thumb_url)" mode="aspectFill" @click.stop="previewPhoto(fullUrl(record.imageUrl || record.image_url))" />
            </view>
            <view class="ri-footer">
              <text v-if="childName(record.childProfileId)" class="ri-child">{{ childName(record.childProfileId) }}</text>
              <text v-if="isReferenced(record)" class="ri-ref">已关联</text>
              <text class="ri-time">{{ formatTime(record.createdAt || record.created_at) }}</text>
              <text class="ri-action" @click="talkAbout(record)">聊聊</text>
              <text class="ri-action" @click="startEdit(record)">编辑</text>
              <text class="ri-action danger" @click="onDelete(record)">删除</text>
            </view>
          </view>
          <view v-if="!showInput" class="add-more" @click="openInput"><text>+ 再记一条</text></view>
        </view>

        <view v-if="!observationStore.todayRecorded && !showInput && !observationStore.submitting" class="card empty-today fade-in text-center" @click="openInput">
          <view class="empty-icon-box"><view class="icon-pen"></view></view>
          <text class="empty-title">记录今天的一个瞬间</text>
          <text class="empty-desc">一句话就好，孩子的成长值得被看见</text>
        </view>
      </view>

      <!-- History -->
      <view v-if="observationStore.groupedByDate.length > 0" class="history-section">
        <text class="section-label">历史记录</text>
        <view class="timeline">
          <view v-for="group in observationStore.groupedByDate" :key="group.date" class="tl-group">
            <view class="tl-date-row">
              <text class="tl-date">{{ formatGroupDate(group.date) }}</text>
              <text class="tl-count">{{ group.items.length }} 条</text>
            </view>
            <view v-for="record in group.items" :key="record.id" class="tl-item">
              <view class="tl-dot"></view>
              <view class="card tl-card">
                <view class="tl-card-top">
                  <text v-if="record.mood" class="tl-mood">{{ moodEmoji(record.mood) }}</text>
                  <text v-if="childName(record.childProfileId)" class="tl-child">{{ childName(record.childProfileId) }}</text>
                  <text v-if="isReferenced(record)" class="tl-ref">已关联</text>
                  <text class="tl-time">{{ formatTime(record.createdAt || record.created_at) }}</text>
                </view>
                <text class="tl-content">{{ record.content }}</text>
                <image v-if="record.thumbUrl || record.thumb_url" class="tl-thumb" :src="fullUrl(record.thumbUrl || record.thumb_url)" mode="aspectFill" @click.stop="previewPhoto(fullUrl(record.imageUrl || record.image_url))" />
                <view class="tl-actions">
                  <text class="tl-action" @click="talkAbout(record)">聊聊</text>
                  <text class="tl-action" @click="startEdit(record)">编辑</text>
                  <text class="tl-action danger" @click="onDelete(record)">删除</text>
                </view>
              </view>
            </view>
          </view>
        </view>
      </view>

      <view v-if="!observationStore.loading && observationStore.totalCount === 0 && observationStore.todayRecorded" class="text-center" style="padding:64rpx;">
        <text class="muted" style="font-size:24rpx;">还没有历史记录</text>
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
  { value: '开心', emoji: '😊' }, { value: '感动', emoji: '🥹' }, { value: '担忧', emoji: '😟' },
  { value: '生气', emoji: '😤' }, { value: '平常', emoji: '😌' }
]
function moodEmoji(mood) { const m = moods.find(x => x.value === mood); return m ? m.emoji : '' }

const IMG_BASE = import.meta.env.VITE_BASE_URL || 'https://fm.demo-dev.cn'
function fullUrl(path) { if (!path) return ''; if (path.startsWith('http')) return path; if (path.startsWith('wxfile://')) return path; return IMG_BASE + path }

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
function talkAbout(record) { const message = `我记录了「${record.content}」，能帮我分析一下这意味着什么吗？`; chatStore.startNewChat('观察回顾', message, null); uni.switchTab({ url: '/pages/chat/chat' }) }

const todayDateStr = computed(() => { const d = new Date(); const weekDays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']; return `${d.getMonth() + 1}月${d.getDate()}日 · ${weekDays[d.getDay()]}` })
function isReferenced(record) { return observationStore.referencedIds.includes(record.id) }
function childName(childProfileId) { if (!childProfileId || !userStore.children.length) return null; const child = userStore.children.find(c => c.id === childProfileId); return child ? child.name : null }
function formatTime(ts) { if (!ts) return ''; const d = new Date(ts); const pad = n => String(n).padStart(2, '0'); return `${pad(d.getHours())}:${pad(d.getMinutes())}` }
function formatGroupDate(dateStr) { if (!dateStr) return ''; const d = new Date(dateStr); const now = new Date(); const yesterday = new Date(now); yesterday.setDate(yesterday.getDate() - 1); const month = d.getMonth() + 1; const day = d.getDate(); const weekDays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']; if (dateStr === now.toISOString().split('T')[0]) return '今天'; if (dateStr === yesterday.toISOString().split('T')[0]) return '昨天'; return `${month}月${day}日 · ${weekDays[d.getDay()]}` }

onShareAppMessage(() => ({ title: '每日家晤，让爱清晰', path: '/pages/moment/moment', imageUrl: `${import.meta.env.VITE_BASE_URL || 'https://fm.demo-dev.cn'}/static/share-logo.png` }))
onShareTimeline(() => ({ title: '每日家晤，让爱清晰', imageUrl: `${import.meta.env.VITE_BASE_URL || 'https://fm.demo-dev.cn'}/static/share-logo.png` }))

onMounted(async () => { if (!userStore.isInitialized) userStore.restoreFromStorage(); observationStore.fetchAll(); await observationStore.checkToday(); if (observationStore.todayRecorded) observationStore.fetchToday(); fetchWeekReport(); observationStore.fetchReferencedIds() })
onUnmounted(() => { stopPolling() })

async function choosePhoto() { try { const res = await uni.chooseImage({ count: 1, sizeType: ['compressed'], sourceType: ['album', 'camera'] }); const filePath = res.tempFilePaths[0]; selectedImage.value = filePath; uploading.value = true; try { const urls = await observationStore.uploadImage(filePath); pendingImageUrl.value = urls.imageUrl; pendingThumbUrl.value = urls.thumbUrl } catch (e) { uni.showToast({ title: '照片上传失败', icon: 'none' }); selectedImage.value = '' } finally { uploading.value = false } } catch (e) {} }
function removePhoto() { selectedImage.value = ''; pendingImageUrl.value = ''; pendingThumbUrl.value = '' }
function previewPhoto(url) { if (!url) return; const full = fullUrl(url); uni.previewImage({ urls: [full], current: full }) }
function openInput() { showInput.value = true; autoFocus.value = true }
function cancelEdit() { showInput.value = false; editingId.value = null; inputContent.value = ''; inputMood.value = ''; selectedChildId.value = null; removePhoto(); if (observationStore.todayRecords.length === 0) observationStore.todayRecorded = false }
async function onSubmit() { const content = inputContent.value.trim(); if (!content) return; try { const imgUrl = pendingImageUrl.value || null; const thumbUrl = pendingThumbUrl.value || null; if (editingId.value) { await observationStore.editRecord(editingId.value, content, inputMood.value || null, selectedChildId.value, imgUrl, thumbUrl) } else { await observationStore.submit(content, inputMood.value || null, selectedChildId.value, imgUrl, thumbUrl) }; inputContent.value = ''; inputMood.value = ''; selectedChildId.value = null; editingId.value = null; removePhoto(); showInput.value = false; uni.showToast({ title: '已记录', icon: 'success', duration: 1200 }) } catch (e) {} }
function startEdit(record) { editingId.value = record.id; inputContent.value = record.content || ''; inputMood.value = record.mood || ''; selectedChildId.value = record.childProfileId || record.child_profile_id || null; const thumb = record.thumbUrl || record.thumb_url || ''; const img = record.imageUrl || record.image_url || ''; selectedImage.value = thumb; pendingImageUrl.value = img; pendingThumbUrl.value = thumb; showInput.value = true; autoFocus.value = false; uni.pageScrollTo({ scrollTop: 0, duration: 200 }) }
function onDelete(record) { uni.showModal({ title: '删除记录', content: '确定要删除这条观察记录吗？', success: async (res) => { if (res.confirm) { try { await observationStore.deleteRecord(record.id); uni.showToast({ title: '已删除', icon: 'success', duration: 1200 }) } catch (e) { uni.showToast({ title: '删除失败', icon: 'none' }) } } } }) }
</script>

<style lang="scss" scoped>
.page { display: flex; flex-direction: column; height: 100vh; background: $bg; }
.header-bar { flex-shrink: 0; background: $surface; border-bottom: 1px solid $border-soft; height: 88rpx; display: flex; align-items: center; justify-content: center; gap: 12rpx; }
.header-title { font-size: var(--font-xl); font-weight: 700; color: $fg; letter-spacing: -0.01em; }
.header-count { font-size: var(--font-xs); color: $accent; background: $accent-soft; padding: 4rpx 16rpx; border-radius: var(--radius-full); font-weight: 500; }
.content { flex: 1; overflow-y: auto; padding: var(--space-md); padding-bottom: var(--space-xl); }

// ── Weekly Report ──
.wr-ready { position: relative; overflow: hidden; margin-bottom: 32rpx; }
.wr-top { display: flex; align-items: center; gap: 16rpx; margin-bottom: 16rpx; }
.wr-icon-box { width: 56rpx; height: 56rpx; border-radius: 16rpx; background: $accent-soft; display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
.icon-report { width: 28rpx; height: 28rpx; border: 2px solid $accent; border-radius: 6rpx; position: relative; &::after { content: ''; position: absolute; top: 8rpx; left: 6rpx; right: 6rpx; height: 1.5px; background: $accent; box-shadow: 0 6rpx 0 $accent; } }
.wr-info { flex: 1; display: flex; flex-direction: column; gap: 4rpx; }
.wr-title { font-size: var(--font-md); font-weight: 700; color: $fg; }
.wr-date { font-size: var(--font-xs); color: $muted; }
.wr-arrow { font-size: 32rpx; color: $accent; font-weight: 700; }
.wr-tags { display: flex; gap: 10rpx; flex-wrap: wrap; margin-bottom: 12rpx; }
.wr-tag { padding: 6rpx 18rpx; background: $warning-soft; color: $warning; border-radius: var(--radius-full); font-size: var(--font-xs); font-weight: 600; letter-spacing: 0.02em; }
.wr-preview { font-size: var(--font-sm); color: $muted; line-height: 1.7; display: block; }
.wr-generating { padding: 44rpx 32rpx; text-align: center; margin-bottom: 32rpx; }
.wr-dots { display: flex; justify-content: center; gap: 12rpx; margin-bottom: 20rpx; }
.wr-dot { width: 14rpx; height: 14rpx; border-radius: 50%; background: $accent; opacity: 0.3; animation: dotPulse 1.4s ease-in-out infinite; &:nth-child(2) { animation-delay: 0.2s; } &:nth-child(3) { animation-delay: 0.4s; } }
.wr-gen-title { font-size: var(--font-md); font-weight: 700; color: $fg; display: block; margin-bottom: 8rpx; }
.wr-gen-sub { font-size: var(--font-sm); color: $muted; display: block; }
.wr-cta { margin-bottom: 32rpx; padding: 40rpx 32rpx 36rpx; }
.wr-cta-title { font-size: var(--font-lg); font-weight: 700; color: $fg; display: block; margin-bottom: 8rpx; }
.wr-cta-desc { font-size: var(--font-sm); color: $muted; display: block; margin-bottom: 24rpx; line-height: 1.5; }
.wr-cta-btn { display: inline-flex; padding: 22rpx 48rpx; }
.wr-dim { margin-bottom: 32rpx; padding: 36rpx 32rpx; }
.wr-dim-text { font-size: var(--font-sm); color: $muted; line-height: 1.6; }

// ── Today Section ──
.today-section { margin-bottom: 48rpx; }
.section-label { font-size: var(--font-md); font-weight: 700; color: $fg; letter-spacing: -0.01em; display: block; margin-bottom: 20rpx; }

// ── Input Card ──
.input-card { margin-bottom: 20rpx; }
.child-row { display: flex; align-items: center; gap: 10rpx; margin-bottom: 20rpx; flex-wrap: wrap; }
.child-label { font-size: var(--font-xs); color: $muted; margin-right: 4rpx; }
.child-chip { padding: 8rpx 20rpx; border-radius: var(--radius-full); font-size: 22rpx; font-weight: 500; background: $bg; color: $muted; border: 1.5px solid $border; transition: all 0.15s; &.active { background: $accent-soft; color: $accent; border-color: $accent; font-weight: 600; } }
.obs-input { width: 100%; min-height: 140rpx; border: 1.5px solid $border; border-radius: var(--radius-md); padding: 20rpx 24rpx; font-size: var(--font-base); background: $bg; box-sizing: border-box; line-height: 1.7; transition: border-color 0.2s; margin-bottom: 20rpx; &:focus { border-color: $accent; background: $surface; } }
.photo-row { margin-bottom: 20rpx; }
.photo-add { display: flex; align-items: center; justify-content: center; padding: 24rpx; border: 1.5px dashed $border; border-radius: var(--radius-md); background: $bg; font-size: var(--font-sm); color: $accent; font-weight: 600; transition: all 0.15s; &:active { background: $accent-soft; border-color: $accent; } }
.photo-preview-wrap { position: relative; display: inline-block; border-radius: var(--radius-md); overflow: hidden; }
.photo-preview { width: 160rpx; height: 160rpx; border-radius: var(--radius-md); border: 1.5px solid $border; }
.photo-remove { position: absolute; top: 6rpx; right: 6rpx; width: 40rpx; height: 40rpx; border-radius: 50%; background: rgba(0,0,0,0.45); display: flex; align-items: center; justify-content: center; color: #fff; font-size: 22rpx; font-weight: 700; }
.input-bottom { display: flex; align-items: center; justify-content: space-between; }
.mood-row { display: flex; gap: 8rpx; }
.mood-chip { width: 60rpx; height: 60rpx; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 32rpx; background: $bg; border: 1.5px solid $border; transition: all 0.15s; &.active { border-color: $accent; background: $accent-soft; transform: scale(1.12); } }
.input-actions { display: flex; gap: 12rpx; }
.btn-text { padding: 16rpx 32rpx; border: none; background: transparent; color: $muted; font-size: var(--font-base); font-weight: 600; letter-spacing: 0.02em; }
.btn-submit { padding: 16rpx 32rpx; font-size: var(--font-base); background: $border; box-shadow: none; &.active { background: $accent; box-shadow: 0 4px 14px rgba(224,123,90,0.22); } }

// ── Empty Today ──
.empty-today { padding: 60rpx 48rpx !important; border: 1.5px dashed $border; transition: all 0.15s; &:active { background: $accent-soft; border-color: $accent; } }
.empty-icon-box { width: 104rpx; height: 104rpx; border-radius: 28rpx; background: $accent-soft; display: flex; align-items: center; justify-content: center; margin: 0 auto 24rpx; }
.icon-pen { width: 36rpx; height: 36rpx; border: 2px solid $accent; border-radius: 4rpx 4rpx 0 0; position: relative; &::after { content: ''; position: absolute; bottom: -12rpx; left: 50%; width: 2px; height: 14rpx; background: $accent; clip-path: polygon(0 0, 100% 0, 60% 100%, 40% 100%); } }
.empty-title { font-size: var(--font-lg); font-weight: 700; color: $fg; letter-spacing: -0.01em; display: block; margin-bottom: 10rpx; }
.empty-desc { font-size: var(--font-sm); color: $muted; display: block; }

// ── Today Records ──
.today-list { display: flex; flex-direction: column; gap: 16rpx; }
.record-item { padding: 28rpx 32rpx !important; border-top: 3rpx solid $accent; }
.ri-top { display: flex; gap: 10rpx; align-items: flex-start; margin-bottom: 16rpx; }
.ri-mood { font-size: 36rpx; flex-shrink: 0; }
.ri-text { font-size: var(--font-base); color: $fg; line-height: 1.7; flex: 1; }
.ri-thumb { width: 120rpx; height: 120rpx; border-radius: var(--radius-sm); border: 1.5px solid $border; }
.ri-footer { display: flex; align-items: center; gap: 16rpx; }
.ri-child { font-size: var(--font-xs); color: $accent; font-weight: 500; }
.ri-ref { font-size: var(--font-xs); color: $warning; font-weight: 500; }
.ri-time { font-size: var(--font-xs); color: $muted; flex: 1; }
.ri-action { font-size: var(--font-xs); color: $muted; &:active { color: $accent; } &.danger:active { color: $danger; } }
.add-more { text-align: center; padding: 24rpx; color: $accent; font-size: var(--font-sm); font-weight: 600; border: 1.5px dashed $border; border-radius: var(--radius-md); background: $accent-soft; &:active { background: $accent-soft; border-color: $accent; } }

// ── History ──
.history-section { margin-top: 48rpx; }
.timeline { position: relative; padding-left: 28rpx; &::before { content: ''; position: absolute; top: 0; bottom: 0; left: 9rpx; width: 2rpx; background: $border; } }
.tl-group { margin-bottom: 36rpx; }
.tl-date-row { display: flex; align-items: center; gap: 12rpx; margin-bottom: 16rpx; }
.tl-date { font-size: var(--font-sm); font-weight: 600; color: $muted; }
.tl-count { font-size: var(--font-xs); color: $muted; }
.tl-item { position: relative; margin-bottom: 16rpx; display: flex; gap: 20rpx; }
.tl-dot { position: absolute; left: -19rpx; top: 24rpx; width: 16rpx; height: 16rpx; border-radius: 50%; background: $border; border: 3px solid $bg; z-index: 1; &::after { content: ''; position: absolute; top: 50%; left: 50%; width: 6rpx; height: 6rpx; border-radius: 50%; background: $accent; transform: translate(-50%,-50%); } }
.tl-card { flex: 1; padding: 24rpx 28rpx !important; }
.tl-card-top { display: flex; align-items: center; gap: 10rpx; margin-bottom: 10rpx; }
.tl-mood { font-size: 28rpx; }
.tl-child { font-size: var(--font-xs); color: $accent; font-weight: 500; }
.tl-ref { font-size: var(--font-xs); color: $warning; font-weight: 500; }
.tl-time { font-size: var(--font-xs); color: $muted; flex: 1; text-align: right; }
.tl-content { font-size: var(--font-sm); color: $fg; line-height: 1.65; display: block; margin-bottom: 12rpx; }
.tl-thumb { width: 140rpx; height: 140rpx; border-radius: var(--radius-sm); border: 1.5px solid $border; margin-bottom: 12rpx; }
.tl-actions { display: flex; gap: 20rpx; }
.tl-action { font-size: var(--font-xs); color: $muted; &:active { color: $accent; } &.danger:active { color: $danger; } }

.text-center { text-align: center; }
.muted { color: $muted; }
</style>
