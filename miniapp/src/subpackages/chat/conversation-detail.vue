<template>
  <view class="conversation-detail-page">
    <!-- Header info -->
    <view class="conv-info-bar">
      <text class="conv-title">{{ conversationTitle }}</text>
      <text class="conv-meta">{{ conversationTime }} · {{ messageCount }} 条消息</text>
    </view>

    <scroll-view class="conv-messages" scroll-y :scroll-into-view="scrollToBottom">
      <!-- Loading -->
      <view v-if="loading" class="empty-conv">
        <text class="empty-text">加载中...</text>
      </view>

      <!-- Empty -->
      <view v-else-if="messages.length === 0" class="empty-conv">
        <text class="empty-icon">💬</text>
        <text class="empty-text">暂无对话内容</text>
      </view>

      <view v-else class="messages-area">
        <message-bubble
          v-for="msg in messages"
          :key="msg.id"
          :message="msg"
          @favorite="onFavoriteInsight"
          @copy="onCopyScript"
        />
      </view>

      <view id="conv-bottom" style="height: 32rpx;"></view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import MessageBubble from '@/components/message-bubble/message-bubble.vue'
import conversationApi from '@/api/conversation'
import insightApi from '@/api/insight'

const conversationTitle = ref('对话详情')
const conversationTime = ref('')
const messageCount = ref(0)
const messages = ref([])
const loading = ref(true)
const scrollToBottom = ref('')

onMounted(() => {
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  const options = currentPage?.$page?.options || currentPage?.options || {}

  const id = options.id || ''
  conversationTitle.value = decodeURIComponent(options.title || '对话详情')
  conversationTime.value = decodeURIComponent(options.time || '')

  uni.setNavigationBarTitle({ title: conversationTitle.value })

  if (id) {
    fetchDetail(id)
  } else {
    loading.value = false
  }
})

async function fetchDetail(id) {
  try {
    loading.value = true
    const res = await conversationApi.getDetail(id)
    const data = res?.data
    const conv = data?.conversation
    const msgs = data?.messages || []

    if (conv) {
      conversationTitle.value = conv.title || conversationTitle.value
      conversationTime.value = formatTimeStr(conv.createdAt) || conversationTime.value
      messageCount.value = conv.messageCount || msgs.length
    }

    messages.value = msgs.map(m => ({
      id: m.id,
      role: m.role,
      content: m.content,
      contentType: m.contentType,
      insights: m.insights || null,
      voiceUrl: m.voiceUrl,
      voiceDuration: m.voiceDuration,
      time: m.createdAt ? new Date(m.createdAt).getTime() : Date.now()
    }))
  } catch (e) {
    console.error('获取对话详情失败:', e)
  } finally {
    loading.value = false
    nextTick(() => {
      scrollToBottom.value = 'conv-bottom'
    })
  }
}

function formatTimeStr(dateStr) {
  if (!dateStr) return ''
  try {
    const d = new Date(dateStr)
    const month = d.getMonth() + 1
    const day = d.getDate()
    const hours = String(d.getHours()).padStart(2, '0')
    const minutes = String(d.getMinutes()).padStart(2, '0')
    return `${month}月${day}日 ${hours}:${minutes}`
  } catch {
    return ''
  }
}

async function onFavoriteInsight(insight) {
  const title = conversationTitle.value || ''
  const prefix = title && title !== '对话详情'
    ? `在「${title}」场景中`
    : `当需要「${insight.goal}」的时候`
  const formattedContent = `${prefix}，我们可以和孩子说："${insight.content}"`
  try {
    await insightApi.save({ content: formattedContent })
  } catch (e) {
    console.warn('[ConvDetail] 收藏失败:', e)
  }
}

function onCopyScript(text) {
  uni.setClipboardData({
    data: text,
    success: () => {
      uni.showToast({ title: '已复制', icon: 'success' })
    }
  })
}
</script>

<style scoped>
.conversation-detail-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: var(--bg);
}

.conv-info-bar {
  background: #FFFFFF;
  padding: 24rpx 32rpx;
  border-bottom: 1rpx solid var(--border-light);
  flex-shrink: 0;
}

.conv-title {
  font-size: 30rpx;
  font-weight: 600;
  color: var(--text-primary);
  display: block;
  margin-bottom: 4rpx;
}

.conv-meta {
  font-size: 24rpx;
  color: var(--text-tertiary);
}

.conv-messages {
  flex: 1;
  overflow-y: auto;
  padding: 32rpx;
}

.messages-area {
  display: flex;
  flex-direction: column;
}

.empty-conv {
  text-align: center;
  padding-top: 200rpx;
}

.empty-icon {
  font-size: 96rpx;
  display: block;
  margin-bottom: 24rpx;
}

.empty-text {
  font-size: 28rpx;
  color: var(--text-tertiary);
}
</style>
