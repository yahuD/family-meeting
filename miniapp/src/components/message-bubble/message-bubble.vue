<template>
  <view class="msg" :class="[message.role]">
    <view class="msg-bubble" :class="[message.role]">
      <!-- 流式输出标记 -->
      <text v-if="message.isStreaming && message.role === 'ai'" class="streaming-cursor">
        {{ message.content }}
      </text>
      <text v-else>{{ message.content }}</text>

      <!-- AI 回复中的结构化洞察 -->
      <view v-if="message.role === 'ai' && message.insights && !message.isStreaming">
        <insight-block
          :insights="message.insights"
          @favorite="onFavorite"
          @copy="onCopy"
        />
      </view>
    </view>
    <text class="msg-time">{{ formatTime(message.time) }}</text>
  </view>
</template>

<script setup>
import { defineProps, defineEmits } from 'vue'
import InsightBlock from '@/components/insight-block/insight-block.vue'

const props = defineProps({
  message: {
    type: Object,
    required: true
    // { id, role: 'user'|'ai', content, isStreaming, insights, time }
  }
})

const emit = defineEmits(['favorite', 'copy'])

function formatTime(ts) {
  if (!ts) return ''
  const d = new Date(ts)
  const pad = n => String(n).padStart(2, '0')
  return `${pad(d.getHours())}:${pad(d.getMinutes())}`
}

function onFavorite(insight) {
  emit('favorite', insight)
}

function onCopy(text) {
  emit('copy', text)
}
</script>

<style scoped>
.msg {
  margin-bottom: 32rpx;
  display: flex;
  flex-direction: column;
}

.msg.user {
  align-items: flex-end;
}

.msg.ai {
  align-items: flex-start;
}

.msg-bubble {
  max-width: 85%;
  padding: 24rpx 28rpx;
  border-radius: 32rpx;
  font-size: 28rpx;
  line-height: 1.6;
  word-break: break-word;
  position: relative;
}

.msg.user .msg-bubble {
  background: var(--primary);
  color: #FFFFFF;
  border-bottom-right-radius: 8rpx;
}

.msg.ai .msg-bubble {
  background: #FFFFFF;
  color: var(--text);
  border-bottom-left-radius: 8rpx;
  box-shadow: var(--shadow);
}

.msg-time {
  font-size: 22rpx;
  color: var(--text-muted);
  margin: 8rpx 8rpx 0;
}

.streaming-cursor::after {
  content: '\25AE';
  animation: blink 1s step-end infinite;
  color: var(--primary);
}

@keyframes blink {
  50% { opacity: 0; }
}
</style>
