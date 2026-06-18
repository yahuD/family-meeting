<template>
  <view class="conversation-detail-page">
    <!-- Header info -->
    <view class="conv-info-bar">
      <text class="conv-title">{{ conversationTitle }}</text>
      <text class="conv-meta">{{ conversationTime }} · {{ messageCount }} 条消息</text>
    </view>

    <scroll-view class="conv-messages" scroll-y :scroll-into-view="scrollToBottom">
      <view v-if="messages.length === 0" class="empty-conv">
        <text class="empty-icon">💬</text>
        <text class="empty-text">暂无对话内容</text>
      </view>

      <view v-else class="messages-area">
        <message-bubble
          v-for="msg in messages"
          :key="msg.id"
          :message="msg"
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

const conversationTitle = ref('对话详情')
const conversationTime = ref('')
const messageCount = ref(0)
const messages = ref([])
const scrollToBottom = ref('')

onMounted(() => {
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  const options = currentPage?.$page?.options || currentPage?.options || {}

  const id = options.id || ''
  conversationTitle.value = decodeURIComponent(options.title || '对话详情')
  conversationTime.value = decodeURIComponent(options.time || '')

  // Load mock messages
  messages.value = [
    {
      id: 'msg-1',
      role: 'user',
      content: '我的孩子最近总是我说什么都不听，怎么办？',
      time: new Date().getTime() - 3600000
    },
    {
      id: 'msg-2',
      role: 'ai',
      content: '非常感谢你的信任。我理解你的困扰——当孩子"不听话"时，我们往往会感到无力、焦虑。让我从专业角度帮你分析这个问题。',
      time: new Date().getTime() - 3590000,
      insights: {
        emotions: [
          { type: 'child', label: '孩子：可能在试探边界', color: '#FFF5F3', textColor: '#E55A4A' },
          { type: 'parent', label: '家长：感到失控和焦虑', color: '#EEF0FF', textColor: '#7C5CFC' }
        ],
        scripts: [
          {
            step: 1,
            goal: '建立连接，让孩子感受到被关注',
            content: '"宝贝，我注意到你刚才没有回应我。能告诉我你现在在想什么吗？"'
          },
          {
            step: 2,
            goal: '表达自己的感受而非指责',
            content: '"当妈妈说话没有回应的时候，我有点难过。我们能一起想个办法吗？"'
          }
        ],
        pitfalls: [
          '避免在孩子面前反复说同一件事——这会让孩子"选择性失聪"',
          '不要用物质奖励来换取听话——这会削弱内在动机',
          '避免在公众场合训斥孩子——私下沟通效果更好'
        ],
        methodology: '基于正面管教中的"连接-纠正"模型：先建立情感连接，再进行行为引导。'
      }
    }
  ]
  messageCount.value = messages.value.length

  uni.setNavigationBarTitle({ title: conversationTitle.value })

  nextTick(() => {
    scrollToBottom.value = 'conv-bottom'
  })
})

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
  border-bottom: 1px solid var(--border);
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
