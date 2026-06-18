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

    <scroll-view class="conv-list" scroll-y>
      <!-- Empty state -->
      <empty-state
        v-if="filteredConversations.length === 0"
        icon="💬"
        title="暂无对话记录"
        description="去 AI 对话页面开启第一次沟通吧"
      />

      <!-- Conversation list -->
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

      <!-- Pull-down hint -->
      <view v-if="filteredConversations.length > 0" class="list-footer">
        <text class="footer-hint">— 仅展示最近 20 条对话 —</text>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import EmptyState from '@/components/empty-state/empty-state.vue'
import conversationApi from '@/api/conversation'

const searchQuery = ref('')

const conversations = ref([
  {
    id: 'conv-1',
    title: '关于孩子不听话的讨论',
    preview: '你：我的孩子最近总是我说什么都不听...',
    time: '今天 09:32',
    messageCount: 8
  },
  {
    id: 'conv-2',
    title: '孩子在学校被欺负',
    preview: '你：孩子回来说同学打他，我不知道该怎么和老师沟通...',
    time: '6月15日',
    messageCount: 12
  },
  {
    id: 'conv-3',
    title: '二胎相处的困扰',
    preview: '你：大宝最近总是故意惹二宝哭...',
    time: '6月12日',
    messageCount: 6
  },
  {
    id: 'conv-4',
    title: '孩子沉迷手机的应对',
    preview: '你：孩子一回家就抱着手机不放，不给就大哭...',
    time: '6月10日',
    messageCount: 10
  },
  {
    id: 'conv-5',
    title: '学习拖延问题探讨',
    preview: '你：孩子对学习完全没兴趣，每天作业拖到很晚...',
    time: '6月8日',
    messageCount: 7
  }
])

const filteredConversations = computed(() => {
  if (!searchQuery.value) return conversations.value
  const query = searchQuery.value.toLowerCase()
  return conversations.value.filter(c =>
    c.title.includes(query) || c.preview.includes(query)
  )
})

onMounted(async () => {
  uni.setNavigationBarTitle({ title: '对话历史' })

  // Try to fetch from API
  try {
    const res = await conversationApi.getList({ page: 1, size: 20 })
    const data = res.data || res
    if (Array.isArray(data) && data.length > 0) {
      conversations.value = data.map(c => ({
        id: c.id,
        title: c.title || '对话',
        preview: c.preview || '',
        time: c.createTime || '',
        messageCount: c.messageCount || 0
      }))
    }
  } catch (e) {
    // Use mock data
  }
})

function onSearch() {
  // Debounce handled naturally by computed
}

function clearSearch() {
  searchQuery.value = ''
}

function openDetail(conv) {
  uni.navigateTo({
    url: `/subpackages/chat/conversation-detail?id=${conv.id}&title=${encodeURIComponent(conv.title)}&time=${encodeURIComponent(conv.time)}`
  })
}
</script>

<style scoped>
.conversation-history-page {
  height: 100vh;
  background: var(--bg);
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
  background: rgba(255, 255, 255, 0.9);
  border-radius: var(--radius-full);
  padding: 0 28rpx;
  box-shadow: var(--shadow-card);
  border: 1rpx solid var(--border-light);
}

.search-icon {
  font-size: 28rpx;
  margin-right: 12rpx;
  opacity: 0.5;
}

.search-input {
  flex: 1;
  height: 76rpx;
  font-size: var(--font-base);
  border: none;
  outline: none;
  background: transparent;
}

.clear-btn {
  font-size: 28rpx;
  color: var(--text-tertiary);
  padding: 8rpx;
}

.conv-list {
  flex: 1;
  overflow-y: auto;
  padding: 0 32rpx;
}

.conv-item {
  background: #FFFFFF;
  border-radius: var(--radius-md);
  padding: 28rpx;
  box-shadow: var(--shadow-card);
  border: 1rpx solid var(--border-light);
  margin-bottom: 16rpx;
  transition: all 0.15s;
}

.conv-item:active {
  background: var(--bg-warm);
  transform: scale(0.98);
}

.ci-title {
  font-size: var(--font-md);
  font-weight: 700;
  color: var(--text-primary);
  display: block;
  margin-bottom: 10rpx;
}

.ci-preview {
  font-size: var(--font-sm);
  color: var(--text-tertiary);
  display: block;
  margin-bottom: 10rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.ci-footer {
  display: flex;
  justify-content: space-between;
}

.ci-time {
  font-size: var(--font-xs);
  color: var(--text-tertiary);
}

.ci-count {
  font-size: var(--font-xs);
  color: var(--text-tertiary);
}

.list-footer {
  text-align: center;
  padding: 32rpx 0 48rpx;
}

.footer-hint {
  font-size: var(--font-xs);
  color: var(--text-tertiary);
}
</style>
