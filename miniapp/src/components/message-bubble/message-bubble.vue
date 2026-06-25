<template>
  <view class="msg" :class="[message.role]">
    <view class="msg-bubble" :class="[message.role]">
      <!-- 流式输出标记 -->
      <text v-if="message.isStreaming && message.role === 'ai' && !message.content" class="streaming-hint">
        根据您的提问，正在检索最佳实践...
      </text>
      <text v-else-if="message.isStreaming && message.role === 'ai'" class="streaming-cursor">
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
  margin-bottom: 28rpx;
  display: flex;
  flex-direction: column;
  animation: fadeInUp 0.3s ease-out;
}

@keyframes fadeInUp {
  from { opacity: 0; transform: translateY(16rpx); }
  to { opacity: 1; transform: translateY(0); }
}

.msg.user {
  align-items: flex-end;
}

.msg.ai {
  align-items: flex-start;
}

.msg-bubble {
  max-width: 85%;
  padding: 22rpx 26rpx;
  border-radius: 28rpx;
  font-size: var(--font-base);
  line-height: 1.65;
  word-break: break-word;
  position: relative;
}

.msg.user .msg-bubble {
  background: var(--gradient-warm);
  color: #FFFFFF;
  border-bottom-right-radius: 8rpx;
  box-shadow: var(--shadow-glow);
}

.msg.ai .msg-bubble {
  background: #FFFFFF;
  color: var(--text-primary);
  border-bottom-left-radius: 8rpx;
  box-shadow: var(--shadow-card);
  border: 1rpx solid var(--border-light);
}

.msg-time {
  font-size: var(--font-xs);
  color: var(--text-tertiary);
  margin: 6rpx 8rpx 0;
  opacity: 0.8;
}

.streaming-hint {
  color: var(--text-tertiary);
  font-size: var(--font-sm);
  font-style: italic;
}

.streaming-cursor::after {
  content: '\25AE';
  animation: blink 1s step-end infinite;
  color: var(--color-primary);
}

@keyframes blink {
  50% { opacity: 0; }
}
</style>
