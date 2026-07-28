<template>
  <view class="fm-wr-page">
    <!-- Header -->
    <view class="fm-wr-header">
      <view class="fm-wr-back" @click="goBack">
        <app-icon name="chevron-right" :size="28" color="#FFFFFF" style="transform: rotate(180deg);" />
        <text>返回</text>
      </view>
      <text class="fm-wr-header-title">成长周报</text>
      <view class="fm-wr-share" @click="onShare">
        <app-icon name="share-doodle" :size="28" color="#FFFFFF" />
        <text>分享</text>
      </view>
    </view>

    <scroll-view v-if="report" class="fm-wr-content" scroll-y>
      <!-- Hero Title Card -->
      <view class="fm-wr-hero fm-fade-in">
        <view class="fm-wr-hero-deco">
          <app-icon name="sparkle" :size="36" color="#F0D875" />
        </view>
        <view class="fm-wr-icon-wrap">
          <app-icon name="report-book" :size="72" color="#FFFFFF" />
        </view>
        <text class="fm-wr-title">第 {{ weekNumber }} 周 · 亲子成长周报</text>
        <text class="fm-wr-date">{{ formatDate(report.weekStart) }} — {{ formatDate(report.weekEnd) }}</text>
      </view>

      <!-- Keywords 涂鸦 Tag 云 -->
      <view v-if="tags.length > 0" class="fm-wr-keywords fm-fade-in">
        <text v-for="(tag, idx) in tags" :key="tag" class="fm-wr-tag" :class="tagColorClass(idx)">{{ tag }}</text>
      </view>

      <!-- Sections -->
      <view class="fm-wr-section fm-fade-in fm-card-peach" v-if="report.concernsSummary">
        <view class="fm-wr-section-head">
          <view class="fm-wr-section-bar peach-bar" />
          <text class="fm-wr-section-label">你关注了什么</text>
        </view>
        <text class="fm-wr-section-body">{{ report.concernsSummary }}</text>
      </view>

      <view class="fm-wr-section fm-fade-in fm-card-mint" v-if="report.observationsSummary">
        <view class="fm-wr-section-head">
          <view class="fm-wr-section-bar mint-bar" />
          <text class="fm-wr-section-label">你观察到了什么</text>
        </view>
        <text class="fm-wr-section-body">{{ report.observationsSummary }}</text>
      </view>

      <view class="fm-wr-section fm-fade-in fm-card-lavender" v-if="report.aiInsight">
        <view class="fm-wr-section-head">
          <view class="fm-wr-section-bar lavender-bar" />
          <app-icon name="ai-brain-doodle" :size="28" color="#9B8EC7" />
          <text class="fm-wr-section-label">智能观察</text>
        </view>
        <rich-text :nodes="mdToHtml(report.aiInsight)" class="fm-wr-section-body"></rich-text>
      </view>

      <view class="fm-wr-section fm-fade-in fm-card-butter" v-if="report.weeklyTip">
        <view class="fm-wr-section-head">
          <view class="fm-wr-section-bar butter-bar" />
          <app-icon name="sparkle" :size="28" color="#D49A4F" />
          <text class="fm-wr-section-label">下周一个小建议</text>
        </view>
        <rich-text :nodes="mdToHtml(report.weeklyTip)" class="fm-wr-section-body fm-wr-highlight"></rich-text>
      </view>

      <!-- Full content -->
      <view class="fm-wr-section fm-fade-in fm-card-kraft" v-if="report.fullContent">
        <view class="fm-wr-section-head">
          <view class="fm-wr-section-bar kraft-bar" />
          <app-icon name="document" :size="28" color="#B89A6E" />
          <text class="fm-wr-section-label">完整周报</text>
        </view>
        <rich-text :nodes="mdToHtml(report.fullContent)" class="fm-wr-section-body"></rich-text>
      </view>

      <!-- 育儿风格实验室引流 -->
      <view class="fm-wr-crosslink fm-fade-in" @click="openParentType">
        <view class="fm-wr-crosslink-icon-wrap">
          <app-icon name="ai-brain-doodle" :size="40" color="#9B8EC7" />
        </view>
        <view class="fm-wr-crosslink-text">
          <text class="fm-wr-crosslink-title">你的育儿风格，这周在哪些场景中发挥优势？</text>
          <text class="fm-wr-crosslink-sub">去育儿风格实验室看看 →</text>
        </view>
      </view>

      <!-- 底部涂鸦装饰 -->
      <view class="fm-wr-bottom-deco">
        <app-icon name="squiggle-divider" width="560" :height="18" color="rgba(196, 168, 130, 0.4)" />
      </view>
    </scroll-view>

    <view v-else class="fm-wr-loading">
      <view class="fm-loading-dots"><view class="fm-dot" /><view class="fm-dot" /><view class="fm-dot" /></view>
      <text class="fm-wr-loading-text">加载中...</text>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onShareAppMessage, onLoad } from '@dcloudio/uni-app'
import chatApi from '@/api/chat'
import AppIcon from '@/components/app-icon/app-icon.vue'
const { getCurrentReport } = chatApi

const report = ref(null)
const tags = ref([])
const isHistory = ref(false)

// 6 色轮播用于关键词 tag
const TAG_COLORS = ['peach', 'mint', 'lavender', 'butter', 'sky', 'rose']
function tagColorClass(idx) {
  return `fm-wr-tag-${TAG_COLORS[idx % TAG_COLORS.length]}`
}

const weekNumber = computed(() => {
  if (!report.value) return 0
  if (!report.value.weekStart) return 1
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

<style lang="scss" scoped>
.fm-wr-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: $fm-paper;
}

/* ─── Header ─── */
.fm-wr-header {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 88rpx;
  padding: 0 28rpx;
  background: linear-gradient(135deg, $fm-peach 0%, $fm-peach-deep 100%);
  box-shadow: var(--fm-shadow-xs);
}

.fm-wr-back, .fm-wr-share {
  display: flex;
  align-items: center;
  gap: 6rpx;
  font-size: var(--fm-font-base);
  color: #ffffff;
  font-weight: 600;
  padding: 8rpx 12rpx;
  border-radius: var(--fm-radius-badge);
  transition: background var(--fm-duration-fast) var(--fm-ease-out);

  &:active { background: rgba(255, 255, 255, 0.15); }
}

.fm-wr-header-title {
  font-size: var(--fm-font-lg);
  font-weight: 700;
  color: #ffffff;
  letter-spacing: var(--fm-tracking-tight);
}

.fm-wr-content {
  flex: 1;
  padding: 40rpx 32rpx;
}

/* ─── Hero Title Card ─── */
.fm-wr-hero {
  position: relative;
  text-align: center;
  padding: 48rpx 32rpx 40rpx;
  background: linear-gradient(135deg, $fm-peach 0%, $fm-peach-deep 100%);
  border-radius: var(--fm-radius-hero);
  border: var(--fm-border);
  box-shadow: var(--fm-shadow-hero);
  margin-bottom: 36rpx;
  overflow: hidden;
  color: #FFFFFF;
}

/* 装饰性圆点背景 */
.fm-wr-hero::before {
  content: '';
  position: absolute;
  top: -60%;
  right: -30%;
  width: 400rpx;
  height: 400rpx;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.15) 0%, transparent 70%);
}

.fm-wr-hero::after {
  content: '';
  position: absolute;
  bottom: -30%;
  left: -20%;
  width: 240rpx;
  height: 240rpx;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.08) 0%, transparent 70%);
}

.fm-wr-hero-deco {
  position: absolute;
  top: 20rpx;
  right: 32rpx;
  transform: rotate(20deg);
  opacity: 0.9;
  z-index: 1;
}

.fm-wr-icon-wrap {
  width: 120rpx;
  height: 120rpx;
  border-radius: var(--fm-radius-hero);
  background: rgba(255, 255, 255, 0.2);
  border: 2rpx dashed rgba(255, 255, 255, 0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20rpx;
  transform: var(--fm-tilt-left);
  position: relative;
  z-index: 1;
  filter: drop-shadow(0 0 12rpx rgba(255, 255, 255, 0.25));
}

.fm-wr-title {
  font-size: 36rpx;
  font-weight: 700;
  display: block;
  margin-bottom: 8rpx;
  letter-spacing: var(--fm-tracking-tight);
  position: relative;
  z-index: 1;
}

.fm-wr-date {
  font-size: var(--fm-font-sm);
  opacity: 0.9;
  position: relative;
  z-index: 1;
}

/* ─── Keywords Tags ─── */
.fm-wr-keywords {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
  justify-content: center;
  margin-bottom: 40rpx;
}

.fm-wr-tag {
  padding: 8rpx 20rpx;
  border-radius: var(--fm-radius-badge);
  font-size: var(--fm-font-sm);
  font-weight: 600;
  border: 1.5rpx dashed currentColor;

  &.fm-wr-tag-peach { background: $fm-peach-soft; color: $fm-peach-deep; }
  &.fm-wr-tag-mint { background: $fm-mint-soft; color: $fm-mint-deep; }
  &.fm-wr-tag-lavender { background: $fm-lavender-soft; color: $fm-lavender; }
  &.fm-wr-tag-butter { background: $fm-butter-soft; color: $fm-warning; }
  &.fm-wr-tag-sky { background: $fm-sky-soft; color: $fm-sky; }
  &.fm-wr-tag-rose { background: $fm-rose-soft; color: $fm-rose; }
}

/* ─── Section Cards ─── */
.fm-wr-section {
  padding: 28rpx 28rpx 28rpx 24rpx;
  border-radius: var(--fm-radius-record);
  border: var(--fm-border-light);
  box-shadow: var(--fm-shadow-card);
  margin-bottom: 24rpx;
  position: relative;
}

.fm-wr-section-head {
  display: flex;
  align-items: center;
  gap: 10rpx;
  margin-bottom: 14rpx;
}

.fm-wr-section-bar {
  width: 6rpx;
  height: 32rpx;
  border-radius: 3rpx;
  flex-shrink: 0;

  &.peach-bar { background: $fm-peach; }
  &.mint-bar { background: $fm-mint; }
  &.lavender-bar { background: $fm-lavender; }
  &.butter-bar { background: $fm-butter; }
  &.kraft-bar { background: $fm-kraft-warm; }
}

.fm-wr-section-label {
  font-size: 28rpx;
  font-weight: 700;
  color: $fm-ink;
  letter-spacing: var(--fm-tracking-tight);
}

.fm-wr-section-body {
  font-size: var(--fm-font-base);
  color: $fm-ink;
  line-height: 1.8;
  display: block;
}

.fm-wr-highlight {
  background: rgba(255, 255, 255, 0.6);
  padding: 16rpx 20rpx;
  border-radius: var(--fm-radius-input);
  border-left: 4rpx dashed $fm-warning;
  display: block;
}

/* ─── Cross Link ─── */
.fm-wr-crosslink {
  display: flex;
  align-items: center;
  padding: 24rpx 28rpx;
  margin: 32rpx 0;
  background: $fm-lavender-soft;
  border: 2rpx dashed $fm-lavender;
  border-radius: var(--fm-radius-record);
  gap: 16rpx;
  box-shadow: var(--fm-shadow-card);
  transition: all var(--fm-duration-fast) var(--fm-ease-out);

  &:active { transform: scale(0.98); background: rgba(155, 142, 199, 0.2); }
}

.fm-wr-crosslink-icon-wrap {
  width: 72rpx;
  height: 72rpx;
  border-radius: var(--fm-radius-badge);
  background: $fm-card;
  border: 1.5rpx dashed $fm-lavender;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  transform: var(--fm-tilt-left);
}

.fm-wr-crosslink-text {
  flex: 1;
  min-width: 0;
}

.fm-wr-crosslink-title {
  font-size: 26rpx;
  color: $fm-lavender;
  font-weight: 700;
  display: block;
  margin-bottom: 4rpx;
  line-height: 1.4;
}

.fm-wr-crosslink-sub {
  font-size: 22rpx;
  color: $fm-ink-soft;
}

/* ─── Bottom Decoration ─── */
.fm-wr-bottom-deco {
  display: flex;
  justify-content: center;
  padding: 40rpx 0 80rpx;
  opacity: 0.6;
}

/* ─── Loading ─── */
.fm-wr-loading {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 20rpx;
  color: $fm-pencil;
}

.fm-wr-loading-text {
  font-size: var(--fm-font-sm);
  color: $fm-pencil;
}

/* ─── Rich Text Overrides ─── */
.fm-wr-section-body :deep() {
  h1, h2, h3 {
    font-weight: 700;
    color: $fm-ink;
    margin: 16rpx 0 10rpx;
    letter-spacing: -0.01em;
  }
  h1 { font-size: 34rpx; }
  h2 { font-size: 30rpx; }
  h3 { font-size: 28rpx; }
  p { margin-bottom: 12rpx; line-height: 1.75; }
  strong { font-weight: 700; color: $fm-peach-deep; }
  ul, ol { padding-left: 32rpx; margin: 8rpx 0 12rpx; }
  li { margin-bottom: 6rpx; line-height: 1.7; }
}
</style>
