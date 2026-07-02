<template>
  <view class="wrp-page">
    <!-- Header -->
    <view class="wrp-header">
      <text class="wrp-back" @click="goBack">← 返回</text>
      <text class="wrp-header-title">成长周报</text>
      <text class="wrp-placeholder" />
    </view>

    <scroll-view class="wrp-content" scroll-y @scrolltolower="loadMore">
      <!-- 当前周报 -->
      <view v-if="currentReport" class="wrp-current fade-in">
        <text class="wrp-section-title">本周</text>
        <view class="wrp-card current" @click="openReport(currentReport.weekStart)">
          <view class="wrp-card-top">
            <text class="wrp-card-icon">📊</text>
            <view class="wrp-card-info">
              <text class="wrp-card-date">{{ formatRange(currentReport.weekStart, currentReport.weekEnd) }}</text>
              <text class="wrp-card-preview">{{ previewText(currentReport) }}</text>
            </view>
            <text class="wrp-card-arrow">›</text>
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
          class="wrp-card"
          @click="openReport(item.weekStart)"
        >
          <view class="wrp-card-top">
            <text class="wrp-card-icon">📋</text>
            <view class="wrp-card-info">
              <text class="wrp-card-date">{{ formatRange(item.weekStart, item.weekEnd) }}</text>
              <text class="wrp-card-preview">{{ previewText(item) }}</text>
            </view>
            <text class="wrp-card-arrow">›</text>
          </view>
          <view v-if="item.keywords" class="wrp-card-tags">
            <text v-for="tag in parseTags(item.keywords)" :key="tag" class="wrp-tag">{{ tag }}</text>
          </view>
        </view>
      </view>

      <!-- 加载更多 -->
      <view v-if="loading" class="wrp-loading">
        <text>加载中...</text>
      </view>

      <!-- 空状态 -->
      <view v-if="!loading && historyList.length === 0 && !currentReport" class="wrp-empty">
        <text class="wrp-empty-icon">📊</text>
        <text class="wrp-empty-title">暂无周报</text>
        <text class="wrp-empty-desc">在一刻页面多记录几个瞬间，每周日自动为你生成成长周报</text>
      </view>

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
      // 过滤掉当前周的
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

function goBack() {
  uni.navigateBack()
}
</script>

<style scoped>
.wrp-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: var(--bg);
}

.wrp-header {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 88rpx;
  padding: 0 28rpx;
  background: linear-gradient(135deg, var(--color-primary-50), var(--color-primary-100));
  border-bottom: 2rpx solid var(--color-primary-200);
}

.wrp-back {
  font-size: var(--font-base);
  color: var(--color-primary-dark);
  font-weight: 500;
}

.wrp-header-title {
  font-size: var(--font-lg);
  font-weight: 700;
  color: var(--color-primary-dark);
}

.wrp-placeholder {
  width: 80rpx;
}

.wrp-content {
  flex: 1;
  padding: 32rpx;
}

.wrp-section-title {
  font-size: var(--font-sm);
  font-weight: 700;
  color: var(--text-tertiary);
  margin-bottom: 16rpx;
  display: block;
  text-transform: uppercase;
  letter-spacing: 2rpx;
}

/* ── Cards ── */
.wrp-card {
  background: #FFFFFF;
  border-radius: var(--radius-md);
  padding: 28rpx 32rpx;
  margin-bottom: 16rpx;
  box-shadow: var(--shadow-sm);
  border: 1rpx solid var(--border-light);
  transition: all 0.15s;
}

.wrp-card:active {
  background: var(--bg-warm, #FFFBF7);
}

.wrp-card.current {
  border-left: 6rpx solid var(--color-primary);
  background: linear-gradient(155deg, #FFFBF7 0%, #FFFFFF 100%);
}

.wrp-card-top {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.wrp-card-icon {
  font-size: 36rpx;
  flex-shrink: 0;
}

.wrp-card-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4rpx;
  overflow: hidden;
}

.wrp-card-date {
  font-size: var(--font-sm);
  font-weight: 600;
  color: var(--text-primary);
}

.wrp-card-preview {
  font-size: var(--font-xs);
  color: var(--text-tertiary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.wrp-card-arrow {
  font-size: 28rpx;
  color: var(--text-tertiary);
  flex-shrink: 0;
}

.wrp-card-tags {
  display: flex;
  gap: 10rpx;
  flex-wrap: wrap;
  margin-top: 14rpx;
  padding-left: 52rpx;
}

.wrp-tag {
  padding: 4rpx 14rpx;
  background: var(--color-primary-50);
  color: var(--color-primary-dark);
  border-radius: var(--radius-full);
  font-size: 20rpx;
  font-weight: 600;
}

/* ── Current section ── */
.wrp-current {
  margin-bottom: 36rpx;
}

/* ── Loading / Empty ── */
.wrp-loading {
  text-align: center;
  padding: 32rpx;
  color: var(--text-tertiary);
  font-size: var(--font-sm);
}

.wrp-empty {
  text-align: center;
  padding: 120rpx 48rpx;
}

.wrp-empty-icon {
  font-size: 80rpx;
  display: block;
  margin-bottom: 24rpx;
}

.wrp-empty-title {
  font-size: var(--font-lg);
  font-weight: 700;
  color: var(--text-primary);
  display: block;
  margin-bottom: 12rpx;
}

.wrp-empty-desc {
  font-size: var(--font-sm);
  color: var(--text-tertiary);
  line-height: 1.6;
}

.wrp-end {
  text-align: center;
  padding: 32rpx;
  font-size: var(--font-xs);
  color: var(--text-tertiary);
}
</style>
