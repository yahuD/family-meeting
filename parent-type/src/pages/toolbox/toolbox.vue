<template>
  <view class="page-container">
    <view class="tab-bar">
      <view class="tab-item" :class="{ active: activeTab === 'strategies' }" @click="activeTab = 'strategies'">
        <text>我的策略</text>
      </view>
      <view class="tab-item" :class="{ active: activeTab === 'diary' }" @click="activeTab = 'diary'">
        <text>风格日记</text>
      </view>
    </view>

    <template v-if="activeTab === 'strategies'">
      <scroll-view scroll-x class="category-bar" :show-scrollbar="false">
        <view v-for="cat in categories" :key="cat.key" class="category-tag" :class="{ active: activeCategory === cat.key }" @click="switchCategory(cat.key)">
          {{ cat.label }}<text v-if="cat.count !== undefined">（{{ cat.count }}）</text>
        </view>
      </scroll-view>

      <view class="loading-list" v-if="loading">
        <view v-for="i in 3" :key="i" class="strategy-card skeleton-card">
          <view class="skeleton-line skeleton-title"></view>
          <view class="skeleton-line skeleton-text"></view>
        </view>
      </view>

      <view class="strategy-list" v-else-if="strategies.length > 0">
        <view v-for="item in strategies" :key="item.id" class="card strategy-card" :class="{ expanded: item._expanded }">
          <view class="strategy-header" @click="item._expanded = !item._expanded">
            <view class="strategy-dot" :class="'dot-' + (item.category || 'general')"></view>
            <view class="strategy-title-wrap">
              <text class="strategy-title">{{ item.strategyTitle }}</text>
            </view>
            <text class="strategy-expand-icon">{{ item._expanded ? '▲' : '▼' }}</text>
          </view>
          <view class="strategy-meta">
            <text class="strategy-source">{{ getCategoryLabel(item.category) }}</text>
            <text class="strategy-date">收藏于 {{ formatDate(item.createdAt) }}</text>
          </view>
          <view class="strategy-detail" v-if="item._expanded">
            <view class="detail-block" v-if="item.detail.summary">
              <text class="detail-label">一句话总结</text>
              <text class="detail-text">{{ item.detail.summary }}</text>
            </view>
            <view class="detail-block" v-if="item.detail.analysis">
              <text class="detail-label">情景分析</text>
              <text class="detail-text">{{ item.detail.analysis }}</text>
            </view>
            <view class="detail-block" v-if="item.detail.alternative">
              <text class="detail-label">换个方式试试</text>
              <text class="detail-text">{{ item.detail.alternative }}</text>
            </view>
            <view class="detail-block" v-if="item.detail.styleInsight">
              <text class="detail-label">风格观察</text>
              <text class="detail-text">{{ item.detail.styleInsight }}</text>
            </view>
            <view class="detail-block" v-if="item.detail.weeklyChallenge">
              <text class="detail-label">本周小挑战</text>
              <text class="detail-text">{{ item.detail.weeklyChallenge }}</text>
            </view>
          </view>
          <view class="strategy-footer">
            <view class="tried-btn" :class="{ tried: item.tried }" @click="markTried(item)">
              <text>{{ item.tried ? '已尝试' : '标记已尝试' }}</text>
            </view>
          </view>
        </view>
      </view>

      <view class="empty-guide" v-else>
        <view class="example-card">
          <text class="example-badge">示例</text>
          <text class="example-title">"先蹲下来平视孩子"</text>
          <text class="example-desc">完成场景训练并收藏策略后，好的方法会自动汇集到这里</text>
        </view>
        <view class="btn-primary empty-action" @click="goToHome">
          <text>去首页看看</text>
        </view>
      </view>
    </template>

    <template v-if="activeTab === 'diary'">
      <view class="card diary-card" v-if="diaryText">
        <text class="diary-text">{{ diaryText }}</text>
      </view>
      <view class="card diary-card diary-empty" v-else>
        <view class="diary-empty-icon">
          <AppIcon name="document" :size="34" color="#8b7d72" />
        </view>
        <text class="diary-empty-text">完成一周训练后，这里会出现你的风格周报</text>
      </view>
      <view class="crosslink-to-fm" @click="openFamilyMeeting">
        <text class="crosslink-text">有具体的育儿困惑？随时问你的专属教练</text>
      </view>
    </template>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getCollections, markStrategyTried } from '@/api/scenario'
import AppIcon from '@/components/app-icon/app-icon.vue'

const categories = [
  { key: 'all', label: '全部', count: undefined },
  { key: 'emotion', label: '情绪冲突', count: undefined },
  { key: 'rule', label: '规则执行', count: undefined },
  { key: 'study', label: '学习习惯', count: undefined },
  { key: 'habit', label: '生活习惯', count: undefined },
  { key: 'social', label: '社交冲突', count: undefined },
  { key: 'independence', label: '自主独立', count: undefined },
  { key: 'other', label: '其他', count: undefined }
]

const activeTab = ref('strategies')
const activeCategory = ref('all')
const strategies = ref([])
const loading = ref(true)
const diaryText = ref('')
const FAMILY_MEETING_APPID = 'wx55340aa5e9d3729c'

function openFamilyMeeting() {
  // #ifdef MP-WEIXIN
  uni.navigateToMiniProgram({ appId: FAMILY_MEETING_APPID, path: '/pages/chat/chat', fail: (err) => { console.error('[父母型格] 跳转家晤失败:', err) } })
  // #endif
}

onMounted(() => { loadCollections() })
onShow(() => { loadCollections() })

async function loadCollections() {
  loading.value = true
  try {
    const allRes = await getCollections({})
    let allList = []
    if (allRes && allRes.data) { allList = Array.isArray(allRes.data) ? allRes.data : (allRes.data.list || allRes.data.records || []) }
    else if (allRes && Array.isArray(allRes)) { allList = allRes }
    categories.forEach(cat => { if (cat.key === 'all') return; const count = allList.filter(item => item.category === cat.key).length; cat.count = count > 0 ? count : undefined })
    let list = allList
    if (activeCategory.value !== 'all') {
      list = allList.filter(item => item.category === activeCategory.value)
      if (activeCategory.value === 'other') { const knownKeys = categories.filter(c => c.key !== 'all' && c.key !== 'other').map(c => c.key); list = allList.filter(item => !knownKeys.includes(item.category)) }
    }
    strategies.value = list.map(item => {
      let parsedContent = {}
      if (item.strategyContent) { try { parsedContent = typeof item.strategyContent === 'string' ? JSON.parse(item.strategyContent) : item.strategyContent } catch (_) {} }
      return { ...item, _expanded: false, summary: parsedContent.summary || '', detail: parsedContent }
    })
  } catch (e) { console.warn('[父母型格] 获取收藏失败:', e); strategies.value = [] }
  finally { loading.value = false }
}

function switchCategory(key) { if (activeCategory.value === key) return; activeCategory.value = key; loadCollections() }
async function markTried(item) {
  try { await markStrategyTried(item.id); item.tried = !item.tried; uni.showToast({ title: item.tried ? '已标记为已尝试' : '已取消标记', icon: 'success' }) }
  catch (e) { console.warn('[父母型格] 标记已尝试 API 失败:', e); item.tried = !item.tried; uni.showToast({ title: item.tried ? '已标记为已尝试' : '已取消标记', icon: 'success' }) }
}
function formatDate(dateStr) { if (!dateStr) return '--'; try { const d = new Date(dateStr); return `${d.getMonth() + 1}月${d.getDate()}日` } catch (_) { return dateStr } }
function getCategoryLabel(category) { const labels = { emotion: '情绪冲突', rule: '规则执行', study: '学习习惯', habit: '生活习惯', social: '社交冲突', independence: '自主独立', general: '通用' }; return labels[category] || '通用' }
function goToHome() { uni.switchTab({ url: '/pages/index/index' }) }
</script>

<style lang="scss" scoped>
.page-container {
  padding: 32rpx;
  padding-top: calc(var(--status-bar-height) + 90rpx + 24rpx);
  min-height: 100vh;
  background: $bg;
}

// ── Tab 切换 ──
.tab-bar {
  display: flex; background: $surface; border-radius: 28rpx;
  padding: 6rpx; margin-bottom: 28rpx;
  border: 1px solid $border-soft;
  box-shadow: 0 2px 8px rgba(45, 36, 32, 0.04);
}
.tab-item {
  flex: 1; text-align: center; padding: 20rpx 0; border-radius: 24rpx;
  font-size: 28rpx; color: $muted; font-weight: 550; letter-spacing: 0.02em; transition: all 0.2s var(--ease-out);
  &.active { background: $accent; color: #ffffff; font-weight: 700; box-shadow: 0 4px 12px rgba(224,123,90,0.2); }
}

// ── 分类筛选 ──
.category-bar { white-space: nowrap; margin-bottom: 28rpx; padding-bottom: 4rpx; }
.category-tag {
  display: inline-block; padding: 14rpx 28rpx; margin-right: 14rpx; border-radius: 32rpx;
  font-size: 24rpx; color: $muted; letter-spacing: 0.02em;
  background: $surface; border: 1px solid $border-soft; transition: all 0.15s;
  &.active { color: $accent; background: $accent-soft; border-color: $accent; font-weight: 600; }
}

// ── 骨架屏 ──
.loading-list { display: flex; flex-direction: column; gap: 16rpx; }
.skeleton-card { background: $surface; padding: 28rpx; }
.skeleton-line { height: 24rpx; background: linear-gradient(90deg, $border-soft 25%, $border 50%, $border-soft 75%); background-size: 200% 100%; animation: shimmer 1.5s ease-in-out infinite; border-radius: 12rpx; margin-bottom: 16rpx; }
.skeleton-title { width: 50%; height: 30rpx; }
.skeleton-text { width: 80%; }

// ── 策略卡片 ──
.strategy-list { display: flex; flex-direction: column; gap: 16rpx; }
.strategy-card { padding: 28rpx; }
.strategy-header { display: flex; align-items: flex-start; gap: 14rpx; margin-bottom: 12rpx; }
.strategy-dot { flex-shrink: 0; width: 12rpx; height: 12rpx; border-radius: 50%; margin-top: 10rpx; }
.dot-emotion { background: $accent; }
.dot-rule { background: #8b7ec7; }
.dot-study { background: #6b9ec7; }
.dot-habit { background: $success; }
.dot-social { background: #d47b8a; }
.dot-independence { background: #5b9ec7; }
.dot-general, .dot-other { background: $muted; }
.strategy-title-wrap { flex: 1; min-width: 0; }
.strategy-title { font-size: 30rpx; font-weight: 700; color: $fg; line-height: 1.5; letter-spacing: -0.005em; }
.strategy-expand-icon { font-size: 20rpx; color: $muted; flex-shrink: 0; margin-top: 6rpx; }
.strategy-meta { margin-bottom: 16rpx; padding-left: 26rpx; }
.strategy-source { font-size: 24rpx; color: $muted; letter-spacing: 0.02em; display: block; margin-bottom: 4rpx; }
.strategy-date { font-size: 22rpx; color: #bbb; display: block; }
.strategy-detail { margin-top: 12rpx; padding: 20rpx 24rpx; background: $bg; border-radius: 16rpx; }
.detail-block { margin-bottom: 20rpx; &:last-child { margin-bottom: 0; } }
.detail-label { font-size: 24rpx; font-weight: 700; color: $muted; letter-spacing: 0.02em; display: block; margin-bottom: 8rpx; }
.detail-text { font-size: 26rpx; color: $fg; line-height: 1.7; }
.strategy-footer { display: flex; justify-content: flex-end; margin-top: 12rpx; }
.tried-btn { padding: 10rpx 24rpx; border-radius: 32rpx; font-size: 24rpx; color: $accent; letter-spacing: 0.02em; font-weight: 550; border: 1.5px solid $accent; background: transparent; transition: all 0.15s; &.tried { color: $muted; background: $bg; border-color: $border-soft; } }

// ── 空态 ──
.empty-guide { text-align: center; padding: 80rpx 48rpx 40rpx; }
.example-card { background: $surface; border: 1.5px dashed $border; border-radius: 24rpx; padding: 36rpx; margin-bottom: 28rpx; text-align: center; }
.example-badge { display: inline-block; font-size: 22rpx; color: $muted; background: $bg; padding: 6rpx 18rpx; border-radius: 32rpx; letter-spacing: 0.02em; margin-bottom: 18rpx; font-weight: 550; }
.example-title { font-size: 28rpx; font-weight: 700; color: $fg; display: block; margin-bottom: 8rpx; }
.example-desc { font-size: 24rpx; color: $muted; display: block; line-height: 1.5; }
.empty-action { display: inline-flex; padding: 24rpx 56rpx; font-size: 28rpx; }

// ── 风格日记 ──
.diary-card { padding: 32rpx; }
.diary-text { font-size: 28rpx; color: $fg; line-height: 1.8; display: block; }
.diary-empty { text-align: center; padding: 60rpx 32rpx; }
.diary-empty-icon { width: 84rpx; height: 84rpx; border-radius: 24rpx; background: $bg; border: 1px solid $border-soft; display: flex; align-items: center; justify-content: center; margin: 0 auto 24rpx; }
.diary-empty-text { font-size: 26rpx; color: $muted; letter-spacing: 0.01em; }
.crosslink-to-fm { margin-top: 24rpx; padding: 28rpx; background: $accent-soft; border-radius: 20rpx; text-align: center; }
.crosslink-text { font-size: 26rpx; color: $accent; font-weight: 550; letter-spacing: 0.02em; }
</style>
