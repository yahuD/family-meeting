<template>
  <view class="msg" :class="[isAiMsg ? 'ai' : message.role]">
    <view class="msg-bubble" :class="[isAiMsg ? 'ai' : message.role, { 'has-cards': isAiMsg && (message.isThinking || message.insights) }]">
      <insight-block v-if="isAiMsg && (message.isThinking || message.insights)" :insights="message.insights || {}" :fullText="message.content" :isThinking="message.isThinking || false" :streaming="message.isStreaming || false" :preSections="message.preInsightSections || []" :heartbeatCount="message.heartbeatCount || 0" @favorite="onFavorite" @copy="onCopy" />
      <view v-else-if="isAiMsg && !message.isStreaming" class="md-content">
        <block v-for="(block, bi) in parsedBlocks" :key="'b' + bi">
          <text v-if="block.type === 'heading'" :class="'md-h md-h' + block.level">
            <template v-for="(seg, si) in block.content" :key="'hs' + si">
              <text v-if="seg.type === 'bold'" class="md-bold">{{ seg.text }}</text>
              <text v-else-if="seg.type === 'italic'" class="md-italic">{{ seg.text }}</text>
              <text v-else>{{ seg.text }}</text>
            </template>
          </text>
          <text v-else-if="block.type === 'paragraph'" class="md-p">
            <template v-for="(seg, si) in block.content" :key="'ps' + si">
              <text v-if="seg.type === 'bold'" class="md-bold">{{ seg.text }}</text>
              <text v-else-if="seg.type === 'italic'" class="md-italic">{{ seg.text }}</text>
              <text v-else-if="seg.type === 'ref'" class="md-ref" @click="onRefClick(seg)">{{ seg.text }}</text>
              <text v-else>{{ seg.text }}</text>
            </template>
          </text>
          <view v-else-if="block.type === 'list' && !block.ordered" class="md-ul">
            <view v-for="(item, ii) in block.items" :key="'li' + ii" class="md-li">
              <text class="md-li-bullet">·</text>
              <text class="md-li-text"><template v-for="(seg, si) in item" :key="'lis' + si"><text v-if="seg.type === 'bold'" class="md-bold">{{ seg.text }}</text><text v-else-if="seg.type === 'italic'" class="md-italic">{{ seg.text }}</text><text v-else>{{ seg.text }}</text></template></text>
            </view>
          </view>
          <view v-else-if="block.type === 'list' && block.ordered" class="md-ol">
            <view v-for="(item, ii) in block.items" :key="'oli' + ii" class="md-li">
              <text class="md-li-num">{{ ii + 1 }}.</text>
              <text class="md-li-text"><template v-for="(seg, si) in item" :key="'olis' + si"><text v-if="seg.type === 'bold'" class="md-bold">{{ seg.text }}</text><text v-else-if="seg.type === 'italic'" class="md-italic">{{ seg.text }}</text><text v-else>{{ seg.text }}</text></template></text>
            </view>
          </view>
          <view v-else-if="block.type === 'divider'" class="md-hr" />
        </block>
      </view>
      <text v-else-if="isAiMsg && message.isStreaming">{{ message.content }}</text>
      <text v-else>{{ message.content }}</text>
    </view>

    <view v-if="isAiMsg && !message.isThinking && !message.isStreaming" class="feedback-row">
      <text class="fb-btn" :class="{ active: localFeedback === 'positive' }" @click="onFeedback('positive')">有帮助</text>
      <text class="fb-btn" :class="{ active: localFeedback === 'negative' }" @click="onFeedback('negative')">不太对</text>
    </view>

    <text v-if="!message.isThinking" class="msg-time">{{ formatTime(message.time) }}</text>

    <view v-if="showReasonPanel" class="reason-panel" @click.stop>
      <text class="reason-title">哪里不太对？</text>
      <view v-for="r in reasonOptions" :key="r" class="reason-item" :class="{ active: selectedReason === r }" @click="selectedReason = r"><text>{{ r }}</text></view>
      <view class="reason-actions">
        <text class="reason-cancel" @click="closeReasonPanel">跳过</text>
        <text class="reason-confirm" @click="confirmReason">确认</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import InsightBlock from '@/components/insight-block/insight-block.vue'
import { computed, ref } from 'vue'
import chatApi from '@/api/chat'

function parseInline(text) {
  const segments = []; let remaining = text
  const regex = /(\*\*(.+?)\*\*)|(\*(.+?)\*)|(\[ref:(\d+)\](.+?)\[\/ref\])/g; let lastIndex = 0; let match
  while ((match = regex.exec(remaining)) !== null) {
    if (match.index > lastIndex) segments.push({ type: 'text', text: remaining.substring(lastIndex, match.index) })
    if (match[1]) segments.push({ type: 'bold', text: match[2] })
    else if (match[3]) segments.push({ type: 'italic', text: match[4] })
    else if (match[5]) segments.push({ type: 'ref', observationId: parseInt(match[6]), text: match[7] })
    lastIndex = match.index + match[0].length
  }
  if (lastIndex < remaining.length) segments.push({ type: 'text', text: remaining.substring(lastIndex) })
  return segments.length > 0 ? segments : [{ type: 'text', text }]
}

function parseMarkdown(text) {
  if (!text) return []
  const lines = text.split('\n'); const blocks = []; let i = 0
  while (i < lines.length) {
    const line = lines[i]
    if (/^(---|\*\*\*|___)\s*$/.test(line.trim())) { blocks.push({ type: 'divider' }); i++; continue }
    const headingMatch = line.match(/^(#{1,6})\s+(.+)/)
    if (headingMatch) { blocks.push({ type: 'heading', level: headingMatch[1].length, content: parseInline(headingMatch[2]) }); i++; continue }
    if (/^[-*+]\s+/.test(line)) { const items = []; while (i < lines.length && /^[-*+]\s+/.test(lines[i])) { items.push(parseInline(lines[i].replace(/^[-*+]\s+/, ''))); i++ }; blocks.push({ type: 'list', ordered: false, items }); continue }
    if (/^\d+\.\s+/.test(line)) { const items = []; while (i < lines.length && /^\d+\.\s+/.test(lines[i])) { items.push(parseInline(lines[i].replace(/^\d+\.\s+/, ''))); i++ }; blocks.push({ type: 'list', ordered: true, items }); continue }
    if (line.trim() === '') { i++; continue }
    const paraLines = []; while (i < lines.length) { const ln = lines[i]; if (ln.trim() === '') break; if (/^(#{1,6}\s+|[-*+]\s+|\d+\.\s+|---|\*\*\*|___)\s*$/.test(ln)) break; if (/^(---|\*\*\*|___)\s*$/.test(ln.trim())) break; paraLines.push(ln); i++ }
    if (paraLines.length > 0) blocks.push({ type: 'paragraph', content: parseInline(paraLines.join('\n')) })
  }
  return blocks
}

const props = defineProps({ message: { type: Object, required: true } })
const isAiMsg = computed(() => props.message.role === 'ai' || props.message.role === 'assistant')
const emit = defineEmits(['favorite', 'copy', 'refClick'])
const parsedBlocks = computed(() => { if (!props.message.content) return []; try { return parseMarkdown(props.message.content) } catch (e) { return [] } })

const localFeedback = ref(null); const showReasonPanel = ref(false); const selectedReason = ref('')
const reasonOptions = ['太笼统', '不适用我的情况', '建议不合适']; const pendingFeedback = ref(null)

async function onFeedback(type) {
  if (localFeedback.value === type) { localFeedback.value = null; try { await chatApi.deleteFeedback(props.message.messageId || props.message.id); uni.showToast({ title: '已取消反馈', icon: 'none', duration: 1200 }) } catch (e) {}; return }
  if (type === 'negative') { pendingFeedback.value = type; showReasonPanel.value = true; return }
  await doSubmitFeedback(type, null)
}
async function doSubmitFeedback(type, reason) { try { await chatApi.submitFeedback(props.message.messageId || props.message.id, type, reason || undefined); localFeedback.value = type; uni.showToast({ title: '感谢反馈', icon: 'none', duration: 1200 }) } catch (e) { uni.showToast({ title: '反馈失败', icon: 'none' }) } }
function confirmReason() { const reason = selectedReason.value || null; doSubmitFeedback('negative', reason); showReasonPanel.value = false; selectedReason.value = ''; pendingFeedback.value = null }
function closeReasonPanel() { doSubmitFeedback('negative', null); showReasonPanel.value = false; selectedReason.value = ''; pendingFeedback.value = null }
function onRefClick(seg) { emit('refClick', seg) }
function formatTime(ts) { if (!ts) return ''; const d = new Date(ts); const pad = n => String(n).padStart(2, '0'); return `${pad(d.getHours())}:${pad(d.getMinutes())}` }
function onFavorite(insight) { emit('favorite', insight) }
function onCopy(text) { emit('copy', text) }
</script>

<style lang="scss" scoped>
.msg { margin-bottom: 32rpx; display: flex; flex-direction: column; animation: msgIn 0.4s ease-out; }
@keyframes msgIn { from { opacity: 0; transform: translateY(16rpx) scale(0.98); } to { opacity: 1; transform: translateY(0) scale(1); } }
.msg.user { align-items: flex-end; }
.msg.ai { align-items: flex-start; }

.msg-bubble {
  max-width: 85%;
  padding: 22rpx 26rpx;
  border-radius: var(--fm-radius-record);
  font-size: var(--fm-font-base);
  line-height: 1.65;
  word-break: break-word;
}
.msg-bubble.ai.has-cards { align-self: stretch; width: 100%; max-width: none; padding: 0; background: transparent; border: none; box-shadow: none; border-radius: 0; }

.msg.user .msg-bubble {
  background: $fm-peach;
  color: #ffffff;
  border-bottom-right-radius: 6rpx;
  box-shadow: var(--fm-shadow-btn);
}
.msg.ai .msg-bubble:not(.has-cards) {
  background: $fm-mint-soft;
  color: $fm-ink;
  border-bottom-left-radius: 6rpx;
  box-shadow: var(--fm-shadow-card);
  border: var(--fm-border-light);
}

.msg-time { font-size: var(--fm-font-xs); color: $fm-pencil; margin: 6rpx 8rpx 0; opacity: 0.8; }

// ── Markdown ──
.md-content { width: 100%; }
.md-h { display: block; font-weight: 700; margin: 16rpx 0 8rpx; line-height: 1.5; letter-spacing: -0.01em; }
.md-h1 { font-size: 38rpx; } .md-h2 { font-size: 34rpx; } .md-h3 { font-size: 30rpx; } .md-h4 { font-size: 28rpx; } .md-h5 { font-size: 26rpx; } .md-h6 { font-size: 24rpx; }
.md-p { display: block; margin-bottom: 12rpx; line-height: 1.7; }
.md-bold { font-weight: 700; } .md-italic { font-style: italic; }
.md-ul, .md-ol { margin: 8rpx 0 12rpx; padding-left: 16rpx; }
.md-li { display: flex; flex-direction: row; margin-bottom: 6rpx; }
.md-li-bullet { flex-shrink: 0; margin-right: 10rpx; color: $fm-kraft-warm; }
.md-li-num { flex-shrink: 0; margin-right: 10rpx; color: $fm-kraft-warm; font-size: var(--fm-font-sm); font-weight: 600; }
.md-li-text { flex: 1; line-height: 1.65; }
.md-hr {
  height: 6rpx;
  background: repeating-linear-gradient(90deg, transparent, transparent 4rpx, $fm-kraft-border 4rpx, $fm-kraft-border 12rpx);
  margin: 16rpx 0;
  border: none;
}
.md-ref {
  background: $fm-lavender-soft;
  color: $fm-lavender;
  padding: 4rpx 12rpx;
  border-radius: var(--fm-radius-badge);
  font-size: var(--fm-font-xs);
  font-weight: 600;
  border: 1.5rpx dashed $fm-lavender;
}

// ── Feedback ──
.feedback-row { display: flex; gap: 24rpx; margin-top: 10rpx; padding: 0 4rpx; }
.fb-btn {
  font-size: 22rpx;
  color: $fm-pencil;
  padding: 4rpx 12rpx;
  border-radius: var(--fm-radius-badge);
  transition: all 0.15s;
  &.active {
    color: $fm-peach;
    font-weight: 600;
    background: $fm-peach-soft;
  }
  &:active { color: $fm-peach-deep; }
}

// ── Reason Panel ──
.reason-panel {
  margin-top: 12rpx;
  background: $fm-card;
  border-radius: var(--fm-radius-record);
  padding: 20rpx 24rpx;
  border: var(--fm-border-light);
  box-shadow: var(--fm-shadow-card);
}
.reason-title { font-size: var(--fm-font-sm); font-weight: 600; color: $fm-ink; display: block; margin-bottom: 12rpx; }
.reason-item {
  padding: 14rpx 16rpx;
  border-radius: var(--fm-radius-badge);
  font-size: var(--fm-font-sm);
  color: $fm-ink;
  margin-bottom: 8rpx;
  background: $fm-kraft-soft;
  transition: all 0.15s;
  &.active {
    background: $fm-peach-soft;
    color: $fm-peach-deep;
    font-weight: 600;
    border: 1.5rpx dashed $fm-peach;
  }
}
.reason-actions { display: flex; justify-content: flex-end; gap: 20rpx; margin-top: 12rpx; }
.reason-cancel { font-size: var(--fm-font-sm); color: $fm-pencil; padding: 10rpx 20rpx; }
.reason-confirm { font-size: var(--fm-font-sm); color: $fm-peach; font-weight: 600; padding: 10rpx 20rpx; }
</style>
