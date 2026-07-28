<template>
  <view class="conversation-history-page">
    <!-- Search bar -->
    <view class="search-bar">
      <view class="search-input-wrapper">
        <text class="search-icon">🔍</text>
        <input
          class="search-input"
          v-model="searchQuery"
          type="text"
          placeholder="搜索对话记录..."
          @input="onSearch"
        />
        <text v-if="searchQuery" class="clear-btn" @click="clearSearch">✕</text>
      </view>
    </view>

    <scroll-view
      class="conv-list"
      scroll-y
      refresher-enabled
      :refresher-triggered="isRefreshing"
      @refresherrefresh="onRefresh"
    >
      <!-- Loading -->
      <view v-if="loading" class="loading-state">
        <text class="loading-text">加载中...</text>
      </view>

      <!-- Empty state -->
      <empty-state
        v-else-if="filteredConversations.length === 0"
        icon-name="chat-heart"
        icon-color="#E8815A"
        title="暂无对话记录"
        description="去对话页面开启第一次沟通吧"
      />

      <!-- Conversation list -->
      <template v-else>
        <view
          v-for="conv in filteredConversations"
          :key="conv.id"
          class="conv-item"
          @click="openDetail(conv)"
        >
          <text class="ci-title">{{ conv.title }}</text>
          <text class="ci-preview">{{ conv.preview }}</text>
          <view class="ci-footer">
            <text class="ci-time">{{ conv.time }}</text>
            <text class="ci-count">{{ conv.messageCount }} 条消息</text>
          </view>
        </view>

        <view class="list-footer">
          <text class="footer-hint">— {{ hasMore ? '上拉加载更多' : '已展示全部对话' }} —</text>
        </view>
      </template>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import EmptyState from '@/components/empty-state/empty-state.vue'
import conversationApi from '@/api/conversation'

const searchQuery = ref('')
const conversations = ref([])
const loading = ref(true)
const isRefreshing = ref(false)
const hasMore = ref(false)

const filteredConversations = computed(() => {
  if (!searchQuery.value) return conversations.value
  const query = searchQuery.value.toLowerCase()
  return conversations.value.filter(c =>
    c.title.includes(query) || c.preview.includes(query)
  )
})

onMounted(() => {
  uni.setNavigationBarTitle({ title: '对话历史' })
  fetchList()
})

async function fetchList() {
  try {
    loading.value = true
    const res = await conversationApi.getList({ page: 1, pageSize: 20 })
    const data = res?.data
    const list = data?.list || []
    conversations.value = list.map(c => ({
      id: c.id,
      title: c.title || '对话',
      preview: c.lastMessage || '',
      time: formatTimeStr(c.createdAt),
      messageCount: c.messageCount || 0
    }))
    hasMore.value = data?.hasMore || false
  } catch (e) {
    // 请求失败保持空列表
    console.error('获取对话列表失败:', e)
  } finally {
    loading.value = false
    isRefreshing.value = false
  }
}

function onRefresh() {
  isRefreshing.value = true
  fetchList()
}

function onSearch() {}

function clearSearch() {
  searchQuery.value = ''
}

function openDetail(conv) {
  uni.navigateTo({
    url: `/subpackages/chat/conversation-detail?id=${conv.id}&title=${encodeURIComponent(conv.title)}&time=${encodeURIComponent(conv.time)}`
  })
}

function formatTimeStr(dateStr) {
  if (!dateStr) return ''
  try {
    const d = new Date(dateStr)
    const now = new Date()
    const diff = now - d
    const minutes = Math.floor(diff / 60000)
    const hours = Math.floor(diff / 3600000)
    const days = Math.floor(diff / 86400000)

    if (minutes < 1) return '刚刚'
    if (minutes < 60) return `${minutes}分钟前`
    if (hours < 24) return `${hours}小时前`
    if (days < 7) return `${days}天前`

    const month = d.getMonth() + 1
    const day = d.getDate()
    return `${month}月${day}日`
  } catch {
    return ''
  }
}
</script>

<style lang="scss" scoped>
.conversation-history-page {
  height: 100vh;
  background: $fm-paper;
  display: flex;
  flex-direction: column;
}

.search-bar {
  padding: 24rpx 32rpx;
  flex-shrink: 0;
}

.search-input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
  background: $fm-card;
  border-radius: var(--fm-radius-btn);
  padding: 0 28rpx;
  box-shadow: var(--fm-shadow-card);
  border: 2rpx dashed $fm-kraft-border;
}

.search-icon {
  font-size: 28rpx;
  margin-right: 12rpx;
  opacity: 0.5;
}

.search-input {
  flex: 1;
  height: 76rpx;
  font-size: var(--fm-font-base);
  border: none;
  outline: none;
  background: transparent;
}

.clear-btn {
  font-size: 28rpx;
  color: $fm-pencil;
  padding: 8rpx;
}

.conv-list {
  flex: 1;
  overflow-y: auto;
  padding: 0 32rpx;
}

.loading-state {
  padding: 120rpx 0;
  text-align: center;
}

.loading-text {
  font-size: var(--fm-font-sm);
  color: $fm-pencil;
}

.conv-item {
  background: $fm-card;
  border-radius: var(--fm-radius-record);
  padding: 28rpx;
  box-shadow: var(--fm-shadow-card);
  border: var(--fm-border-light);
  margin-bottom: 16rpx;
  transition: all var(--fm-duration-fast) var(--fm-ease-out);
}

.conv-item:active {
  background: $fm-peach-soft;
  transform: scale(0.98);
}

.ci-title {
  font-size: var(--fm-font-md);
  font-weight: 700;
  color: $fm-ink;
  display: block;
  margin-bottom: 10rpx;
  letter-spacing: var(--fm-tracking-tight);
}

.ci-preview {
  font-size: var(--fm-font-sm);
  color: $fm-ink-soft;
  display: block;
  margin-bottom: 12rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  line-height: 1.5;
}

.ci-footer {
  display: flex;
  justify-content: space-between;
  padding-top: 10rpx;
  border-top: 1.5rpx dashed rgba(196, 168, 130, 0.3);
}

.ci-time {
  font-size: var(--fm-font-xs);
  color: $fm-pencil;
}

.ci-count {
  font-size: var(--fm-font-xs);
  color: $fm-peach;
  font-weight: 500;
}

.list-footer {
  text-align: center;
  padding: 32rpx 0 48rpx;
}

.footer-hint {
  font-size: var(--fm-font-xs);
  color: $fm-pencil;
}
</style>
