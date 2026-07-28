<template>
  <view class="wrp-page">
    <scroll-view class="wrp-content" scroll-y @scrolltolower="loadMore">
      <!-- 当前周报 -->
      <view v-if="currentReport" class="wrp-current fm-fade-in">
        <text class="wrp-section-title">本周</text>
        <view class="wrp-card current" @click="openReport(currentReport.weekStart)">
          <view class="wrp-card-top">
            <view class="wrp-card-icon-wrap peach-bg">
              <app-icon name="report-book" :size="36" color="#E8815A" />
            </view>
            <view class="wrp-card-info">
              <text class="wrp-card-date">{{ formatRange(currentReport.weekStart, currentReport.weekEnd) }}</text>
              <text class="wrp-card-preview">{{ previewText(currentReport) }}</text>
            </view>
            <app-icon name="chevron-right" :size="28" color="#E8815A" />
          </view>
          <view v-if="currentReport.keywords" class="wrp-card-tags">
            <text v-for="tag in parseTags(currentReport.keywords)" :key="tag" class="wrp-tag">{{ tag }}</text>
          </view>
        </view>
      </view>

      <!-- 历史列表 -->
      <view v-if="historyList.length > 0" class="wrp-history">
        <text class="wrp-section-title">历史周报</text>
        <view
          v-for="item in historyList"
          :key="item.id"
          class="wrp-card fm-fade-in"
          @click="openReport(item.weekStart)"
        >
          <view class="wrp-card-top">
            <view class="wrp-card-icon-wrap kraft-bg">
              <app-icon name="document" :size="32" color="#B89A6E" />
            </view>
            <view class="wrp-card-info">
              <text class="wrp-card-date">{{ formatRange(item.weekStart, item.weekEnd) }}</text>
              <text class="wrp-card-preview">{{ previewText(item) }}</text>
            </view>
            <app-icon name="chevron-right" :size="24" color="#C4A882" />
          </view>
          <view v-if="item.keywords" class="wrp-card-tags">
            <text v-for="tag in parseTags(item.keywords)" :key="tag" class="wrp-tag">{{ tag }}</text>
          </view>
        </view>
      </view>

      <!-- 加载更多 -->
      <view v-if="loading" class="wrp-loading">
        <view class="fm-loading-dots"><view class="fm-dot" /><view class="fm-dot" /><view class="fm-dot" /></view>
        <text>加载中...</text>
      </view>

      <!-- 空状态 -->
      <empty-state
        v-if="!loading && historyList.length === 0 && !currentReport"
        icon-name="report-book"
        icon-color="#E8815A"
        title="暂无周报"
        description="在一刻页面多记录几个瞬间，每周日自动为你生成成长周报"
      />

      <view v-if="!loading && historyList.length > 0 && !hasMore" class="wrp-end">
        <text>— 已经到底了 —</text>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import chatApi from '@/api/chat'
import AppIcon from '@/components/app-icon/app-icon.vue'
import EmptyState from '@/components/empty-state/empty-state.vue'
const { getCurrentReport, getReportHistory } = chatApi

const currentReport = ref(null)
const historyList = ref([])
const loading = ref(false)
const page = ref(1)
const hasMore = ref(true)

onLoad(() => {
  fetchCurrent()
  fetchHistory()
})

async function fetchCurrent() {
  try {
    const res = await getCurrentReport()
    const data = res.data || res
    if (data && data.report && data.report.status !== 'PENDING') {
      currentReport.value = data.report
    }
  } catch (e) {
    // ignore
  }
}

async function fetchHistory() {
  if (loading.value || !hasMore.value) return
  loading.value = true
  try {
    const res = await getReportHistory(page.value, 10)
    const data = res.data || res
    const list = data.list || data || []
    if (Array.isArray(list) && list.length > 0) {
      const filtered = list.filter(item => {
        if (!currentReport.value) return true
        return item.weekStart !== currentReport.value.weekStart
      })
      historyList.value = [...historyList.value, ...filtered]
      page.value++
      if (list.length < 10) {
        hasMore.value = false
      }
    } else {
      hasMore.value = false
    }
  } catch (e) {
    // ignore
  } finally {
    loading.value = false
  }
}

function loadMore() {
  fetchHistory()
}

function openReport(weekStart) {
  uni.navigateTo({ url: `/subpackages/moment/weekly-report?weekStart=${weekStart}` })
}

function formatRange(start, end) {
  const fmt = (d) => {
    if (!d) return ''
    const date = new Date(d)
    return (date.getMonth() + 1) + '月' + date.getDate() + '日'
  }
  return fmt(start) + ' — ' + fmt(end)
}

function previewText(report) {
  if (!report) return ''
  const text = report.concernsSummary || report.aiInsight || ''
  return text.length > 60 ? text.substring(0, 60) + '...' : text
}

function parseTags(keywords) {
  if (!keywords) return []
  try {
    return JSON.parse(keywords)
  } catch (e) {
    return []
  }
}

</script>

<style lang="scss" scoped>
.wrp-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: $fm-paper;
}

.wrp-content {
  flex: 1;
  padding: 32rpx;
}

.wrp-section-title {
  font-size: 22rpx;
  font-weight: 700;
  color: $fm-peach;
  margin-bottom: 16rpx;
  display: block;
  letter-spacing: var(--fm-tracking-wide);
}

/* ── Cards ── */
.wrp-card {
  background: $fm-card;
  border-radius: var(--fm-radius-record);
  padding: 24rpx 28rpx;
  margin-bottom: 16rpx;
  box-shadow: var(--fm-shadow-card);
  border: var(--fm-border-light);
  transition: all var(--fm-duration-fast) var(--fm-ease-out);
}

.wrp-card:active {
  background: $fm-peach-soft;
  transform: scale(0.98);
}

.wrp-card.current {
  background: $fm-peach-soft;
  border: 2rpx dashed $fm-peach;
  border-left-width: 8rpx;
  border-left-style: solid;
}

.wrp-card-top {
  display: flex;
  align-items: center;
  gap: 14rpx;
}

.wrp-card-icon-wrap {
  width: 60rpx;
  height: 60rpx;
  border-radius: var(--fm-radius-badge);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  border: 1.5rpx dashed transparent;
  transform: var(--fm-tilt-left);

  &.peach-bg { background: $fm-card; border-color: $fm-peach; }
  &.kraft-bg { background: $fm-kraft-soft; border-color: $fm-kraft-border; }
}

.wrp-card-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4rpx;
  overflow: hidden;
}

.wrp-card-date {
  font-size: var(--fm-font-sm);
  font-weight: 700;
  color: $fm-ink;
  letter-spacing: var(--fm-tracking-tight);
}

.wrp-card-preview {
  font-size: var(--fm-font-xs);
  color: $fm-ink-soft;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  line-height: 1.5;
}

.wrp-card-tags {
  display: flex;
  gap: 10rpx;
  flex-wrap: wrap;
  margin-top: 12rpx;
  padding-left: 74rpx;
}

.wrp-tag {
  padding: 4rpx 14rpx;
  background: $fm-butter-soft;
  color: $fm-warning;
  border: 1.5rpx dashed $fm-butter;
  border-radius: var(--fm-radius-badge);
  font-size: 20rpx;
  font-weight: 600;
}

/* ── Current section ── */
.wrp-current {
  margin-bottom: 36rpx;
}

/* ── Loading / Empty ── */
.wrp-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12rpx;
  padding: 32rpx;
  color: $fm-pencil;
  font-size: var(--fm-font-sm);
}

.wrp-end {
  text-align: center;
  padding: 32rpx;
  font-size: var(--fm-font-xs);
  color: $fm-pencil;
}
</style>
