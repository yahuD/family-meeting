<template>
  <view class="msg" :class="[isAiMsg ? 'ai' : message.role]">
    <view class="msg-bubble" :class="[isAiMsg ? 'ai' : message.role, { 'has-cards': isAiMsg && (message.isThinking || message.insights) }]">
      <!-- AI 消息：统一走 InsightBlock（含加载态和完成态） -->
      <insight-block
        v-if="isAiMsg && (message.isThinking || message.insights)"
        :insights="message.insights || {}"
        :fullText="message.content"
        :isThinking="message.isThinking || false"
        :streaming="message.isStreaming || false"
        :preSections="message.preInsightSections || []"
        @favorite="onFavorite"
        @copy="onCopy"
      />

      <!-- 流式中无 insights 时显示纯文本 -->
      <text v-else-if="isAiMsg && message.isStreaming">{{ message.content }}</text>

      <!-- 纯文本（用户消息 / AI 无卡片） -->
      <text v-else>{{ message.content }}</text>
    </view>
    <text v-if="!message.isThinking" class="msg-time">{{ formatTime(message.time) }}</text>
  </view>
</template>

<script setup>
import InsightBlock from '@/components/insight-block/insight-block.vue'
import { computed } from 'vue'

const props = defineProps({
  message: {
    type: Object,
    required: true
  }
})

const isAiMsg = computed(() => props.message.role === 'ai' || props.message.role === 'assistant')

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
  animation: msgIn 0.4s ease-out;
}

@keyframes msgIn {
  from { opacity: 0; transform: translateY(16rpx) scale(0.98); }
  to { opacity: 1; transform: translateY(0) scale(1); }
}

.msg.user { align-items: flex-end; }
.msg.ai { align-items: flex-start; }

.msg-bubble {
  max-width: 85%;
  padding: 22rpx 26rpx;
  border-radius: 24rpx;
  font-size: var(--font-base);
  line-height: 1.65;
  word-break: break-word;
}

/* 有卡片时：占满宽度，去掉气泡外壳 */
.msg-bubble.ai.has-cards {
  align-self: stretch;
  width: 100%;
  max-width: none;
  padding: 0;
  background: transparent;
  border: none;
  box-shadow: none;
  border-radius: 0;
}

.msg.user .msg-bubble {
  background: var(--gradient-warm);
  color: #FFFFFF;
  border-bottom-right-radius: 8rpx;
  box-shadow: 0 6px 24px rgba(255, 107, 91, 0.25);
}

.msg.ai .msg-bubble:not(.has-cards) {
  background: var(--bg-card);
  color: var(--text-primary);
  border-bottom-left-radius: 8rpx;
  box-shadow: var(--shadow-md);
  border: 1rpx solid var(--border-light);
}

.msg-time {
  font-size: var(--font-xs);
  color: var(--text-tertiary);
  margin: 6rpx 8rpx 0;
  opacity: 0.8;
}
</style>
