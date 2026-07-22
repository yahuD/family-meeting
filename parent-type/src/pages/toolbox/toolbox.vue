<template>
  <view class="page-container">
    <!-- Tab 切换 -->
    <view class="tab-bar">
      <view
        class="tab-item"
        :class="{ active: activeTab === 'strategies' }"
        @click="activeTab = 'strategies'"
      >
        <text>📦 我的策略</text>
      </view>
      <view
        class="tab-item"
        :class="{ active: activeTab === 'diary' }"
        @click="activeTab = 'diary'"
      >
        <text>📝 风格日记</text>
      </view>
    </view>

    <!-- ===== 策略 Tab ===== -->
    <template v-if="activeTab === 'strategies'">
      <scroll-view scroll-x class="category-bar" :show-scrollbar="false">
        <view
          v-for="cat in categories"
          :key="cat.key"
          class="category-tag"
          :class="{ active: activeCategory === cat.key }"
          @click="switchCategory(cat.key)"
        >
          {{ cat.label }}<text v-if="cat.count !== undefined">({{ cat.count }})</text>
        </view>
      </scroll-view>

      <view class="loading-list" v-if="loading">
        <view v-for="i in 3" :key="i" class="strategy-card skeleton-card">
          <view class="skeleton-line skeleton-title"></view>
          <view class="skeleton-line skeleton-text"></view>
        </view>
      </view>

      <view class="strategy-list" v-else-if="strategies.length > 0">
        <view
          v-for="item in strategies"
          :key="item.id"
          class="strategy-card"
          :class="{ expanded: item._expanded }"
          @click="item._expanded = !item._expanded"
        >
          <view class="strategy-header">
            <text class="strategy-icon">{{ getCategoryIcon(item.category) }}</text>
            <view class="strategy-title-wrap">
              <text class="strategy-title">{{ item.title }}</text>
            </view>
            <text class="strategy-expand-icon">{{ item._expanded ? '▲' : '▼' }}</text>
          </view>
          <view class="strategy-meta">
            <text class="strategy-source">来源场景：{{ item.sceneName || item.sceneTitle || '--' }}</text>
            <text class="strategy-date">收藏于 {{ formatDate(item.collectedAt || item.createdAt) }}</text>
          </view>
          <view class="strategy-detail" v-if="item._expanded">
            <text class="detail-text">{{ item.summary || item.content || '暂无详情' }}</text>
          </view>
          <view class="strategy-footer">
            <view
              class="tried-btn"
              :class="{ tried: item.tried }"
              @click.stop="markTried(item)"
            >
              <text>{{ item.tried ? '✅ 已尝试' : '○ 标记已尝试' }}</text>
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
        <view class="empty-action" @click="goToHome">
          <text>去首页看看</text>
        </view>
      </view>
    </template>

    <!-- ===== 风格日记 Tab ===== -->
    <template v-if="activeTab === 'diary'">
      <view class="diary-card" v-if="diaryText">
        <text class="diary-text">{{ diaryText }}</text>
      </view>
      <view class="diary-card diary-empty" v-else>
        <text class="diary-empty-icon">📋</text>
        <text class="diary-empty-text">完成一周训练后，这里会出现你的风格周报</text>
      </view>

      <view class="crosslink-to-fm" @click="openFamilyMeeting">
        <text class="crosslink-text">有具体的育儿困惑？随时问你的专属教练 →</text>
      </view>
    </template>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getCollections, markStrategyTried } from '@/api/scenario'

const categories = [
  { key: 'all', label: '全部', count: undefined },
  { key: 'emotion', label: '情绪安抚', count: undefined },
  { key: 'rule', label: '规则执行', count: undefined },
  { key: 'study', label: '学习陪伴', count: undefined },
  { key: 'habit', label: '生活习惯', count: undefined },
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
  uni.navigateToMiniProgram({
    appId: FAMILY_MEETING_APPID,
    path: '/pages/chat/chat',
    fail: (err) => {
      console.error('[父母型格] 跳转家晤失败:', err)
    }
  })
  // #endif
}

onMounted(() => {
  loadCollections()
})

async function loadCollections() {
  loading.value = true
  try {
    const params = activeCategory.value !== 'all' ? { category: activeCategory.value } : {}
    const res = await getCollections(params)
    let list = []
    if (res && res.data) {
      list = Array.isArray(res.data) ? res.data : (res.data.list || res.data.records || [])
    } else if (res && Array.isArray(res)) {
      list = res
    }
    // 添加展开状态
    strategies.value = list.map(item => ({ ...item, _expanded: false }))
    // 按分类计数
    categories.forEach(cat => {
      cat.count = list.filter(item => item.category === cat.key).length || undefined
    })
  } catch (e) {
    console.warn('[父母型格] 获取收藏失败:', e)
    strategies.value = []
  } finally {
    loading.value = false
  }
}

function switchCategory(key) {
  if (activeCategory.value === key) return
  activeCategory.value = key
  loadCollections()
}

async function markTried(item) {
  try {
    await markStrategyTried(item.id)
    item.tried = !item.tried
    uni.showToast({ title: item.tried ? '已标记为已尝试' : '已取消标记', icon: 'success' })
  } catch (e) {
    // API 未就绪时本地切换
    console.warn('[父母型格] 标记已尝试 API 失败:', e)
    item.tried = !item.tried
    uni.showToast({ title: item.tried ? '已标记为已尝试' : '已取消标记', icon: 'success' })
  }
}

function getCategoryIcon(category) {
  const icons = {
    emotion: '💛',
    rule: '📏',
    study: '📚',
    habit: '⏰',
    other: '📌'
  }
  return icons[category] || '📌'
}

function formatDate(dateStr) {
  if (!dateStr) return '--'
  try {
    const d = new Date(dateStr)
    const month = d.getMonth() + 1
    const day = d.getDate()
    return `${month}月${day}日`
  } catch (_) {
    return dateStr
  }
}

function goToHome() {
  uni.switchTab({ url: '/pages/index/index' })
}
</script>

<style lang="scss" scoped>
$primary: #4A6CF7;
$primary-light: #EDF1FF;

.page-container {
  padding: 32rpx;
  padding-top: calc(var(--status-bar-height) + 90rpx + 24rpx);
  min-height: 100vh;
  background: #F7F8FC;
}

// ── Tab 切换 ──
.tab-bar {
  display: flex;
  background: #fff;
  border-radius: 16rpx;
  padding: 6rpx;
  margin-bottom: 24rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.04);
}

.tab-item {
  flex: 1;
  text-align: center;
  padding: 18rpx 0;
  border-radius: 12rpx;
  font-size: 28rpx;
  color: #999;
  font-weight: 500;
  transition: all 0.2s;
}

.tab-item.active {
  background: $primary;
  color: #fff;
  font-weight: 700;
}

// ── 分类筛选 ──
.category-bar {
  white-space: nowrap;
  margin-bottom: 28rpx;
  padding-bottom: 4rpx;
}

.category-tag {
  display: inline-block;
  padding: 12rpx 28rpx;
  margin-right: 16rpx;
  border-radius: 32rpx;
  font-size: 26rpx;
  color: #666;
  background: #fff;
  transition: all 0.2s;
  border: 2rpx solid transparent;
}

.category-tag.active {
  color: $primary;
  background: $primary-light;
  border-color: $primary;
  font-weight: 600;
}

// ── 骨架屏 ──
.loading-list {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.skeleton-card {
  background: #fff;
  border-radius: 16rpx;
  padding: 28rpx;
}

.skeleton-line {
  height: 24rpx;
  background: linear-gradient(90deg, #f0f0f0 25%, #e8e8e8 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s ease-in-out infinite;
  border-radius: 8rpx;
  margin-bottom: 16rpx;
}

.skeleton-title { width: 50%; height: 30rpx; }
.skeleton-text { width: 80%; }
.skeleton-text.short { width: 40%; }

@keyframes shimmer {
  0% { background-position: -200% 0; }
  100% { background-position: 200% 0; }
}

// ── 策略卡片 ──
.strategy-list {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.strategy-card {
  background: #fff;
  border-radius: 16rpx;
  padding: 28rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.04);
}

.strategy-header {
  display: flex;
  align-items: flex-start;
  gap: 12rpx;
  margin-bottom: 12rpx;
}

.strategy-icon {
  font-size: 36rpx;
  flex-shrink: 0;
}

.strategy-title-wrap {
  flex: 1;
  min-width: 0;
}

.strategy-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #1a1a1a;
  line-height: 1.5;
}

.strategy-meta {
  margin-bottom: 16rpx;
  padding-left: 48rpx;
}

.strategy-source {
  font-size: 24rpx;
  color: #999;
  display: block;
  margin-bottom: 4rpx;
}

.strategy-date {
  font-size: 22rpx;
  color: #bbb;
  display: block;
}

.strategy-expand-icon {
  font-size: 22rpx;
  color: #ccc;
  flex-shrink: 0;
}

.strategy-detail {
  margin-top: 12rpx;
  padding: 16rpx 20rpx;
  background: #fafafa;
  border-radius: 12rpx;
}

.detail-text {
  font-size: 26rpx;
  color: #555;
  line-height: 1.7;
}

// ── 示例卡片 ──
.example-card {
  background: #fff;
  border: 2rpx dashed #ddd;
  border-radius: 16rpx;
  padding: 32rpx;
  margin-bottom: 24rpx;
  text-align: center;
}

.example-badge {
  display: inline-block;
  font-size: 20rpx;
  color: #999;
  background: #f5f5f5;
  padding: 4rpx 16rpx;
  border-radius: 8rpx;
  margin-bottom: 16rpx;
}

.example-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
  display: block;
  margin-bottom: 8rpx;
}

.example-desc {
  font-size: 24rpx;
  color: #999;
  display: block;
  line-height: 1.5;
}

.strategy-footer {
  display: flex;
  justify-content: flex-end;
}

.tried-btn {
  padding: 8rpx 20rpx;
  border-radius: 8rpx;
  transition: all 0.2s;
}

.tried-btn text {
  font-size: 24rpx;
  color: $primary;
}

.tried-btn.tried {
  background: #f5f5f5;
}

.tried-btn.tried text {
  color: #999;
}

// ── 空态 ──
.empty-guide {
  text-align: center;
  padding: 80rpx 48rpx 40rpx;
}

.empty-icon-wrap {
  width: 120rpx;
  height: 120rpx;
  border-radius: 30rpx;
  background: $primary-light;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 24rpx;
}

.empty-icon {
  font-size: 52rpx;
}

.empty-title {
  font-size: 30rpx;
  font-weight: 700;
  color: #333;
  display: block;
  margin-bottom: 12rpx;
}

.empty-desc {
  font-size: 26rpx;
  color: #999;
  line-height: 1.6;
  display: block;
  white-space: pre-line;
  margin-bottom: 32rpx;
}

.empty-action {
  display: inline-block;
  padding: 18rpx 48rpx;
  background: $primary;
  border-radius: 40rpx;
}

.empty-action text {
  color: #fff;
  font-size: 28rpx;
  font-weight: 600;
}

// ── 风格日记 ──
.diary-section {
  margin-top: 48rpx;
}

.diary-card {
  background: linear-gradient(135deg, #fff, #fafbff);
  border-radius: 16rpx;
  padding: 32rpx;
  border: 1rpx solid #eee;
}

.diary-text {
  font-size: 28rpx;
  color: #555;
  line-height: 1.8;
  display: block;
}

.diary-empty {
  text-align: center;
  padding: 56rpx 32rpx;
}

.diary-empty-icon {
  font-size: 48rpx;
  display: block;
  margin-bottom: 16rpx;
}

.diary-empty-text {
  font-size: 26rpx;
  color: #999;
}

.crosslink-to-fm {
  margin-top: 24rpx;
  padding: 16rpx 24rpx;
  background: linear-gradient(135deg, #F8FAFF, #F0F3FF);
  border-radius: 12rpx;
  text-align: center;
}

.crosslink-text {
  font-size: 26rpx;
  color: #4A6CF7;
}
</style>
