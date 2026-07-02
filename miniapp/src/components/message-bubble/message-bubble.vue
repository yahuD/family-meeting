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

      <!-- AI消息 Markdown 渲染 -->
      <view v-else-if="isAiMsg && !message.isStreaming" class="md-content">
        <block v-for="(block, bi) in parsedBlocks" :key="'b' + bi">
          <!-- 标题 -->
          <text v-if="block.type === 'heading'" :class="'md-h md-h' + block.level">
            <template v-for="(seg, si) in block.content" :key="'hs' + si">
              <text v-if="seg.type === 'bold'" class="md-bold">{{ seg.text }}</text>
              <text v-else-if="seg.type === 'italic'" class="md-italic">{{ seg.text }}</text>
              <text v-else>{{ seg.text }}</text>
            </template>
          </text>

          <!-- 段落 -->
          <text v-else-if="block.type === 'paragraph'" class="md-p">
            <template v-for="(seg, si) in block.content" :key="'ps' + si">
              <text v-if="seg.type === 'bold'" class="md-bold">{{ seg.text }}</text>
              <text v-else-if="seg.type === 'italic'" class="md-italic">{{ seg.text }}</text>
              <text v-else-if="seg.type === 'ref'" class="md-ref" @click="onRefClick(seg)">💡 {{ seg.text }}</text>
              <text v-else>{{ seg.text }}</text>
            </template>
          </text>

          <!-- 无序列表 -->
          <view v-else-if="block.type === 'list' && !block.ordered" class="md-ul">
            <view v-for="(item, ii) in block.items" :key="'li' + ii" class="md-li">
              <text class="md-li-bullet">•</text>
              <text class="md-li-text">
                <template v-for="(seg, si) in item" :key="'lis' + si">
                  <text v-if="seg.type === 'bold'" class="md-bold">{{ seg.text }}</text>
                  <text v-else-if="seg.type === 'italic'" class="md-italic">{{ seg.text }}</text>
                  <text v-else>{{ seg.text }}</text>
                </template>
              </text>
            </view>
          </view>

          <!-- 有序列表 -->
          <view v-else-if="block.type === 'list' && block.ordered" class="md-ol">
            <view v-for="(item, ii) in block.items" :key="'oli' + ii" class="md-li">
              <text class="md-li-num">{{ ii + 1 }}.</text>
              <text class="md-li-text">
                <template v-for="(seg, si) in item" :key="'olis' + si">
                  <text v-if="seg.type === 'bold'" class="md-bold">{{ seg.text }}</text>
                  <text v-else-if="seg.type === 'italic'" class="md-italic">{{ seg.text }}</text>
                  <text v-else>{{ seg.text }}</text>
                </template>
              </text>
            </view>
          </view>

          <!-- 分隔线 -->
          <view v-else-if="block.type === 'divider'" class="md-hr" />
        </block>
      </view>

      <!-- 流式中无 insights 时显示纯文本 -->
      <text v-else-if="isAiMsg && message.isStreaming">{{ message.content }}</text>

      <!-- 纯文本（用户消息 / AI 无卡片） -->
      <text v-else>{{ message.content }}</text>
    </view>

    <!-- 反馈按钮 (PRD P0-1) — 仅 AI 消息非流式非思考态 -->
    <view v-if="isAiMsg && !message.isThinking && !message.isStreaming" class="feedback-row">
      <text
        class="fb-btn"
        :class="{ active: localFeedback === 'positive' }"
        @click="onFeedback('positive')"
      >有帮助</text>
      <text
        class="fb-btn"
        :class="{ active: localFeedback === 'negative' }"
        @click="onFeedback('negative')"
      >不太对</text>
    </view>

    <text v-if="!message.isThinking" class="msg-time">{{ formatTime(message.time) }}</text>

    <!-- 👎 原因选择面板 -->
    <view v-if="showReasonPanel" class="reason-panel" @click.stop>
      <text class="reason-title">哪里不太对？</text>
      <view
        v-for="r in reasonOptions"
        :key="r"
        class="reason-item"
        :class="{ active: selectedReason === r }"
        @click="selectedReason = r"
      >
        <text>{{ r }}</text>
      </view>
      <view class="reason-actions">
        <text class="reason-cancel" @click="closeReasonPanel">跳过</text>
        <text class="reason-confirm" @click="confirmReason">确认</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import InsightBlock from '@/components/insight-block/insight-block.vue'
import { computed, ref, watch } from 'vue'
import chatApi from '@/api/chat'

// ── 轻量 Markdown 解析（内联，避免小程序的模块加载问题）──
function parseInline(text) {
  const segments = []
  let remaining = text
  const regex = /(\*\*(.+?)\*\*)|(\*(.+?)\*)|(\[ref:(\d+)\](.+?)\[\/ref\])/g
  let lastIndex = 0
  let match

  while ((match = regex.exec(remaining)) !== null) {
    if (match.index > lastIndex) {
      segments.push({ type: 'text', text: remaining.substring(lastIndex, match.index) })
    }
    if (match[1]) {
      segments.push({ type: 'bold', text: match[2] })
    } else if (match[3]) {
      segments.push({ type: 'italic', text: match[4] })
    } else if (match[5]) {
      segments.push({ type: 'ref', observationId: parseInt(match[6]), text: match[7] })
    }
    lastIndex = match.index + match[0].length
  }

  if (lastIndex < remaining.length) {
    segments.push({ type: 'text', text: remaining.substring(lastIndex) })
  }

  return segments.length > 0 ? segments : [{ type: 'text', text }]
}

function parseMarkdown(text) {
  if (!text) return []

  const lines = text.split('\n')
  const blocks = []
  let i = 0

  while (i < lines.length) {
    const line = lines[i]

    // 分隔线
    if (/^(---|\*\*\*|___)\s*$/.test(line.trim())) {
      blocks.push({ type: 'divider' })
      i++
      continue
    }

    // 标题 (H1-H6)
    const headingMatch = line.match(/^(#{1,6})\s+(.+)/)
    if (headingMatch) {
      blocks.push({
        type: 'heading',
        level: headingMatch[1].length,
        content: parseInline(headingMatch[2])
      })
      i++
      continue
    }

    // 无序列表
    if (/^[-*+]\s+/.test(line)) {
      const items = []
      while (i < lines.length && /^[-*+]\s+/.test(lines[i])) {
        items.push(parseInline(lines[i].replace(/^[-*+]\s+/, '')))
        i++
      }
      blocks.push({ type: 'list', ordered: false, items })
      continue
    }

    // 有序列表
    if (/^\d+\.\s+/.test(line)) {
      const items = []
      while (i < lines.length && /^\d+\.\s+/.test(lines[i])) {
        items.push(parseInline(lines[i].replace(/^\d+\.\s+/, '')))
        i++
      }
      blocks.push({ type: 'list', ordered: true, items })
      continue
    }

    // 空行
    if (line.trim() === '') {
      i++
      continue
    }

    // 普通段落
    const paraLines = []
    while (i < lines.length) {
      const ln = lines[i]
      if (ln.trim() === '') break
      if (/^(#{1,6}\s+|[-*+]\s+|\d+\.\s+|---|\*\*\*|___)\s*$/.test(ln)) break
      if (/^(---|\*\*\*|___)\s*$/.test(ln.trim())) break
      paraLines.push(ln)
      i++
    }
    if (paraLines.length > 0) {
      blocks.push({
        type: 'paragraph',
        content: parseInline(paraLines.join('\n'))
      })
    }
  }

  return blocks
}

const props = defineProps({
  message: {
    type: Object,
    required: true
  }
})

const isAiMsg = computed(() => props.message.role === 'ai' || props.message.role === 'assistant')

const emit = defineEmits(['favorite', 'copy', 'refClick'])

// ── Markdown 渲染 ──
const parsedBlocks = computed(() => {
  if (!props.message.content) return []
  try {
    return parseMarkdown(props.message.content)
  } catch (e) {
    return []
  }
})

// ── 反馈 (PRD P0-1) ──
const localFeedback = ref(null)
const showReasonPanel = ref(false)
const selectedReason = ref('')
const reasonOptions = ['太笼统', '不适用我的情况', '建议不合适']

// 初始加载已有反馈（如果有的话暂不从 API 查，仅在本地状态维护）
const pendingFeedback = ref(null)

async function onFeedback(type) {
  if (localFeedback.value === type) {
    // toggle off
    localFeedback.value = null
    try {
      await chatApi.deleteFeedback(props.message.messageId || props.message.id)
      uni.showToast({ title: '已取消反馈', icon: 'none', duration: 1200 })
    } catch (e) { /* ignore */ }
    return
  }

  if (type === 'negative') {
    pendingFeedback.value = type
    showReasonPanel.value = true
    return
  }

  // positive — 直接提交
  await doSubmitFeedback(type, null)
}

async function doSubmitFeedback(type, reason) {
  try {
    await chatApi.submitFeedback(props.message.messageId || props.message.id, type, reason || undefined)
    localFeedback.value = type
    uni.showToast({ title: '感谢反馈', icon: 'none', duration: 1200 })
  } catch (e) {
    uni.showToast({ title: '反馈失败', icon: 'none' })
  }
}

function confirmReason() {
  const reason = selectedReason.value || null
  doSubmitFeedback('negative', reason)
  showReasonPanel.value = false
  selectedReason.value = ''
  pendingFeedback.value = null
}

function closeReasonPanel() {
  doSubmitFeedback('negative', null)
  showReasonPanel.value = false
  selectedReason.value = ''
  pendingFeedback.value = null
}

function onRefClick(seg) {
  emit('refClick', seg)
}

// ── Time Format ──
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

/* ── Markdown 渲染样式 ── */
.md-content { width: 100%; }

.md-h { display: block; font-weight: 700; margin: 16rpx 0 8rpx; line-height: 1.5; }
.md-h1 { font-size: 38rpx; }
.md-h2 { font-size: 34rpx; }
.md-h3 { font-size: 30rpx; }
.md-h4 { font-size: 28rpx; }
.md-h5 { font-size: 26rpx; }
.md-h6 { font-size: 24rpx; }

.md-p { display: block; margin-bottom: 12rpx; line-height: 1.7; }

.md-bold { font-weight: 700; }
.md-italic { font-style: italic; }

.md-ul, .md-ol { margin: 8rpx 0 12rpx; padding-left: 16rpx; }
.md-li { display: flex; flex-direction: row; margin-bottom: 6rpx; }
.md-li-bullet { flex-shrink: 0; margin-right: 10rpx; color: var(--text-tertiary); }
.md-li-num { flex-shrink: 0; margin-right: 10rpx; color: var(--text-tertiary); font-size: var(--font-sm); }
.md-li-text { flex: 1; line-height: 1.65; }

.md-hr { height: 2rpx; background: var(--border-light); margin: 16rpx 0; }

/* 观察引用标记 (PRD P1-2) */
.md-ref {
  background: var(--color-primary-50);
  color: var(--color-primary-dark);
  padding: 4rpx 12rpx;
  border-radius: var(--radius-sm);
  font-size: var(--font-xs);
  font-weight: 500;
}

/* ── 反馈按钮 (PRD P0-1) ── */
.feedback-row {
  display: flex;
  gap: 24rpx;
  margin-top: 10rpx;
  padding: 0 4rpx;
}

.fb-btn {
  font-size: 22rpx;
  color: var(--text-tertiary);
  padding: 4rpx 0;
  transition: color 0.15s;
}

.fb-btn.active {
  color: var(--color-primary);
  font-weight: 600;
}

.fb-btn:active {
  color: var(--color-primary-dark);
}

/* ── 👎 原因面板 ── */
.reason-panel {
  margin-top: 12rpx;
  background: var(--bg-card);
  border-radius: var(--radius-md);
  padding: 20rpx 24rpx;
  border: 1rpx solid var(--border-light);
  box-shadow: var(--shadow-sm);
}

.reason-title {
  font-size: var(--font-sm);
  font-weight: 600;
  color: var(--text-primary);
  display: block;
  margin-bottom: 12rpx;
}

.reason-item {
  padding: 14rpx 16rpx;
  border-radius: var(--radius-sm);
  font-size: var(--font-sm);
  color: var(--text-secondary);
  margin-bottom: 8rpx;
  background: var(--bg);
  transition: all 0.15s;
}

.reason-item.active {
  background: var(--color-primary-50);
  color: var(--color-primary-dark);
  font-weight: 600;
  border: 2rpx solid var(--color-primary-light);
}

.reason-actions {
  display: flex;
  justify-content: flex-end;
  gap: 20rpx;
  margin-top: 12rpx;
}

.reason-cancel {
  font-size: var(--font-sm);
  color: var(--text-tertiary);
  padding: 10rpx 20rpx;
}

.reason-confirm {
  font-size: var(--font-sm);
  color: var(--color-primary);
  font-weight: 600;
  padding: 10rpx 20rpx;
}
</style>
