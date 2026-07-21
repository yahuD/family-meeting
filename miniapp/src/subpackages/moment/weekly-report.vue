<template>
  <view class="wr-page">
    <!-- Header -->
    <view class="wr-header">
      <text class="wr-back" @click="goBack">← 返回</text>
      <text class="wr-header-title">成长周报</text>
      <text class="wr-share" @click="onShare">分享</text>
    </view>

    <scroll-view v-if="report" class="wr-content" scroll-y>
      <!-- Title -->
      <view class="wr-title-section">
        <text class="wr-icon">📊</text>
        <text class="wr-title">第 {{ weekNumber }} 周 · 亲子成长周报</text>
        <text class="wr-date">{{ formatDate(report.weekStart) }} — {{ formatDate(report.weekEnd) }}</text>
      </view>

      <!-- Keywords -->
      <view v-if="tags.length > 0" class="wr-keywords">
        <text v-for="tag in tags" :key="tag" class="wr-tag">{{ tag }}</text>
      </view>

      <!-- Sections -->
      <view class="wr-section" v-if="report.concernsSummary">
        <text class="wr-section-label">你关注了什么</text>
        <text class="wr-section-body">{{ report.concernsSummary }}</text>
      </view>

      <view class="wr-section" v-if="report.observationsSummary">
        <text class="wr-section-label">你观察到了什么</text>
        <text class="wr-section-body">{{ report.observationsSummary }}</text>
      </view>

      <view class="wr-section" v-if="report.aiInsight">
        <text class="wr-section-label">智能观察</text>
        <rich-text :nodes="mdToHtml(report.aiInsight)" class="wr-section-body"></rich-text>
      </view>

      <view class="wr-section" v-if="report.weeklyTip">
        <text class="wr-section-label">下周一个小建议</text>
        <rich-text :nodes="mdToHtml(report.weeklyTip)" class="wr-section-body wr-highlight"></rich-text>
      </view>

      <!-- Full content -->
      <view class="wr-section" v-if="report.fullContent">
        <text class="wr-section-label">完整周报</text>
        <rich-text :nodes="mdToHtml(report.fullContent)" class="wr-section-body"></rich-text>
      </view>

      <!-- 育儿风格实验室引流 -->
      <view class="wr-crosslink" @click="openParentType">
        <text class="wr-crosslink-icon">🔬</text>
        <view class="wr-crosslink-text">
          <text class="wr-crosslink-title">你的育儿风格，这周在哪些场景中发挥优势？</text>
          <text class="wr-crosslink-sub">去育儿风格实验室看看 →</text>
        </view>
      </view>

      <view class="wr-bottom-space" />
    </scroll-view>

    <view v-else class="wr-loading">
      <text>加载中...</text>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onShareAppMessage, onLoad } from '@dcloudio/uni-app'
import chatApi from '@/api/chat'
const { getCurrentReport } = chatApi

const report = ref(null)
const tags = ref([])
const isHistory = ref(false)

const weekNumber = computed(() => {
  if (!report.value) return 0
  if (!report.value.weekStart) return 1
  // 从 weekStart 推算这是今年的第几周
  const d = new Date(report.value.weekStart)
  const jan1 = new Date(d.getFullYear(), 0, 1)
  return Math.ceil(((d - jan1) / 86400000 + jan1.getDay() - 1) / 7)
})

onLoad((options) => {
  const weekStart = options && options.weekStart
  if (weekStart) {
    isHistory.value = true
    loadReport(weekStart)
  } else {
    loadReport()
  }
})

async function loadReport(weekStart) {
  try {
    const res = await getCurrentReport(weekStart || undefined)
    const data = res.data || res
    if (data && data.report) {
      report.value = data.report
      if (data.report.keywords) {
        try {
          tags.value = JSON.parse(data.report.keywords)
        } catch (e) {
          tags.value = []
        }
      }
    }
  } catch (e) {
    uni.showToast({ title: '加载失败', icon: 'none' })
  }
}

function mdToHtml(md) {
  if (!md) return ''
  let text = md.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
  const blocks = text.split(/\n{2,}/)
  const htmlBlocks = []
  for (const rawBlock of blocks) {
    const block = rawBlock.trim()
    if (!block) continue
    if (/^[\-\*]\s/.test(block)) {
      const items = block.split(/\n/).filter(l => /^[\-\*]\s/.test(l.trim()))
      htmlBlocks.push('<ul>' + items.map(li => '<li>' + _mdInline(li.replace(/^[\-\*]\s+/, '')) + '</li>').join('') + '</ul>')
      continue
    }
    if (/^\d+\.\s/.test(block)) {
      const items = block.split(/\n/).filter(l => /^\d+\.\s/.test(l.trim()))
      htmlBlocks.push('<ol>' + items.map(li => '<li>' + _mdInline(li.replace(/^\d+\.\s+/, '')) + '</li>').join('') + '</ol>')
      continue
    }
    const hm = block.match(/^(#{1,3})\s+(.+)$/m)
    if (hm && block.indexOf('\n') === -1) {
      htmlBlocks.push('<h' + hm[1].length + '>' + _mdInline(hm[2]) + '</h' + hm[1].length + '>')
      continue
    }
    htmlBlocks.push('<p>' + _mdInline(block) + '</p>')
  }
  return htmlBlocks.join('')
}

function _mdInline(str) {
  return str.replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>').replace(/\n/g, '<br/>')
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  return `${d.getMonth() + 1}月${d.getDate()}日`
}

function goBack() {
  uni.navigateBack()
}

function onShare() {
  // 触发分享
}

// 跳转父母型格小程序
const PARENT_TYPE_APPID = 'wxc2208ee33835b8fe'

function openParentType() {
  // #ifdef MP-WEIXIN
  uni.navigateToMiniProgram({
    appId: PARENT_TYPE_APPID,
    path: '/pages/index/index',
    fail: (err) => {
      console.error('[家晤] 跳转父母型格失败:', err)
    }
  })
  // #endif
}

onShareAppMessage(() => ({
  title: '我的亲子成长周报',
  path: '/pages/moment/moment'
}))
</script>

<style scoped>
.wr-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: var(--bg);
}

.wr-header {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 88rpx;
  padding: 0 28rpx;
  background: linear-gradient(135deg, var(--color-primary-50), var(--color-primary-100));
  border-bottom: 2rpx solid var(--color-primary-200);
}

.wr-back, .wr-share {
  font-size: var(--font-base);
  color: var(--color-primary-dark);
  font-weight: 500;
}

.wr-header-title {
  font-size: var(--font-lg);
  font-weight: 700;
  color: var(--color-primary-dark);
}

.wr-content {
  flex: 1;
  padding: 40rpx 32rpx;
}

.wr-title-section {
  text-align: center;
  margin-bottom: 36rpx;
}

.wr-icon { font-size: 64rpx; display: block; margin-bottom: 16rpx; }

.wr-title {
  font-size: 36rpx;
  font-weight: 700;
  color: var(--text-primary);
  display: block;
  margin-bottom: 8rpx;
}

.wr-date {
  font-size: var(--font-sm);
  color: var(--text-tertiary);
}

.wr-keywords {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
  justify-content: center;
  margin-bottom: 40rpx;
}

.wr-tag {
  padding: 8rpx 20rpx;
  background: var(--color-primary-50);
  color: var(--color-primary-dark);
  border-radius: var(--radius-full);
  font-size: var(--font-sm);
  font-weight: 600;
}

.wr-section {
  margin-bottom: 32rpx;
}

.wr-section-label {
  font-size: var(--font-sm);
  font-weight: 700;
  color: var(--color-primary);
  margin-bottom: 10rpx;
  display: block;
  text-transform: uppercase;
  letter-spacing: 1rpx;
}

.wr-section-body {
  font-size: var(--font-base);
  color: var(--text-primary);
  line-height: 1.8;
  display: block;
}

.wr-highlight {
  background: var(--color-primary-50);
  padding: 16rpx 20rpx;
  border-radius: var(--radius-md);
  border-left: 4rpx solid var(--color-primary);
  display: block;
}

.wr-bottom-space { height: 80rpx; }

.wr-crosslink {
  display: flex;
  align-items: center;
  padding: 24rpx 28rpx;
  margin: 24rpx 0;
  background: linear-gradient(135deg, #F8FAFF, #F0F3FF);
  border: 2rpx solid rgba(74, 108, 247, 0.15);
  border-radius: 16rpx;
  gap: 16rpx;
}

.wr-crosslink-icon {
  font-size: 40rpx;
  flex-shrink: 0;
}

.wr-crosslink-text {
  flex: 1;
}

.wr-crosslink-title {
  font-size: 26rpx;
  color: #333;
  font-weight: 500;
  display: block;
  margin-bottom: 4rpx;
}

.wr-crosslink-sub {
  font-size: 24rpx;
  color: #4A6CF7;
}

.wr-loading {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--text-tertiary);
}
</style>
