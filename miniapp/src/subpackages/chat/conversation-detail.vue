<template>
  <view class="fm-conversation-detail-page">
    <!-- Header info -->
    <view class="fm-conv-info-bar">
      <view class="fm-conv-icon-wrap">
        <app-icon name="chat-heart" :size="36" color="#E8815A" />
      </view>
      <view class="fm-conv-info">
        <text class="fm-conv-title">{{ conversationTitle }}</text>
        <text class="fm-conv-meta">{{ conversationTime }} · {{ messageCount }} 条消息</text>
      </view>
    </view>

    <scroll-view class="fm-conv-messages" scroll-y :scroll-into-view="scrollToBottom">
      <!-- Loading -->
      <view v-if="loading" class="fm-empty-conv">
        <view class="fm-loading-dots"><view class="fm-dot" /><view class="fm-dot" /><view class="fm-dot" /></view>
        <text class="fm-empty-text">加载中...</text>
      </view>

      <!-- Empty -->
      <empty-state
        v-else-if="messages.length === 0"
        icon-name="chat-bubble-doodle"
        icon-color="#B89A6E"
        title="暂无对话内容"
        description="这个对话还没有消息记录"
      />

      <view v-else class="fm-messages-area">
        <message-bubble
          v-for="msg in messages"
          :key="msg.id"
          :message="msg"
          @favorite="onFavoriteInsight"
          @copy="onCopyScript"
          @refClick="onRefClick"
        />
      </view>

      <view id="conv-bottom" style="height: 32rpx;"></view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import MessageBubble from '@/components/message-bubble/message-bubble.vue'
import AppIcon from '@/components/app-icon/app-icon.vue'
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
function onRefClick(seg) {
  if (!seg) return
  uni.switchTab({ url: '/pages/moment/moment' })
  uni.showToast({ title: '查看「一刻」中的这条观察记录', icon: 'none', duration: 1500 })
}
</script>

<style lang="scss" scoped>
.fm-conversation-detail-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: $fm-paper;
}

.fm-conv-info-bar {
  display: flex;
  align-items: center;
  gap: 16rpx;
  background: $fm-card;
  padding: 24rpx 32rpx;
  border-bottom: 2rpx dashed rgba(196, 168, 130, 0.3);
  flex-shrink: 0;
}

.fm-conv-icon-wrap {
  width: 64rpx;
  height: 64rpx;
  border-radius: var(--fm-radius-badge);
  background: $fm-peach-soft;
  border: 1.5rpx dashed $fm-peach;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  transform: var(--fm-tilt-left);
}

.fm-conv-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 4rpx;
}

.fm-conv-title {
  font-size: 30rpx;
  font-weight: 700;
  color: $fm-ink;
  letter-spacing: var(--fm-tracking-tight);
}

.fm-conv-meta {
  font-size: var(--fm-font-xs);
  color: $fm-pencil;
}

.fm-conv-messages {
  flex: 1;
  overflow-y: auto;
  padding: 32rpx;
}

.fm-messages-area {
  display: flex;
  flex-direction: column;
}

.fm-empty-conv {
  text-align: center;
  padding-top: 200rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 24rpx;
}

.fm-empty-text {
  font-size: 28rpx;
  color: $fm-pencil;
}
</style>
