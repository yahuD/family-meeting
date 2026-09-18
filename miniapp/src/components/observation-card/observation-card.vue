<template>
  <view class="fm-obs-card">
    <!-- 顶部：心情徽章 + 内容 + 缩略图 -->
    <view class="fm-obs-top">
      <!-- 心情左侧徽章（如果有 mood） -->
      <view v-if="mood" class="fm-obs-mood-badge" :class="`mood-${mood}`">
        <text class="fm-obs-mood-emoji">{{ moodEmoji }}</text>
      </view>

      <!-- 正文 -->
      <text class="fm-obs-content">{{ content }}</text>

      <!-- 缩略图（有照片） -->
      <image
        v-if="thumbUrl"
        class="fm-obs-thumb"
        :src="thumbUrl"
        mode="aspectFill"
        @click.stop="$emit('preview')"
      />
    </view>

    <!-- 底部：孩子标签 + 时间 + 操作 -->
    <view class="fm-obs-bottom">
      <view class="fm-obs-meta">
        <view v-if="childName" class="fm-obs-child-pill" :style="{ color: childColor }">
          <text>{{ childName }}</text>
        </view>
        <text class="fm-obs-time">{{ timeStr }}</text>
      </view>

      <view v-if="showActions" class="fm-obs-actions">
        <text class="fm-obs-action-btn" @click.stop="$emit('edit')">编辑</text>
        <text class="fm-obs-action-btn danger" @click.stop="$emit('delete')">删除</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  content: { type: String, required: true },
  mood: { type: String, default: '' },
  thumbUrl: { type: String, default: '' },
  childName: { type: String, default: '' },
  childColor: { type: String, default: '#B89A6E' },
  createdAt: { type: [String, Number, Date], default: '' },
  showActions: { type: Boolean, default: false }
})

defineEmits(['preview', 'edit', 'delete'])

const MOOD_MAP = {
  happy: '😊',
  surprise: '🤩',
  calm: '😌',
  sad: '😢',
  angry: '😠',
  proud: '💪',
  // 历史数据中文词表
  '开心': '😊',
  '感动': '🥹',
  '担忧': '😟',
  '生气': '😤',
  '平常': '😌'
}

const moodEmoji = computed(() => MOOD_MAP[props.mood] || '')

const timeStr = computed(() => {
  if (!props.createdAt) return ''
  const d = new Date(props.createdAt)
  if (isNaN(d.getTime())) return String(props.createdAt)
  const pad = n => String(n).padStart(2, '0')
  return `${pad(d.getHours())}:${pad(d.getMinutes())}`
})
</script>

<style lang="scss" scoped>
.fm-obs-card {
  background: $fm-card;
  border-radius: var(--fm-radius-record);
  padding: 24rpx 28rpx;
  border: var(--fm-border-light);
  box-shadow: var(--fm-shadow-card);
  transition: transform var(--fm-duration-fast) var(--fm-ease-out);

  &:active {
    transform: scale(0.99);
  }
}

.fm-obs-top {
  display: flex;
  align-items: flex-start;
  gap: 14rpx;
}

.fm-obs-mood-badge {
  width: 56rpx;
  height: 56rpx;
  border-radius: var(--fm-radius-badge);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  transform: var(--fm-tilt-left);
  border: 1.5rpx dashed transparent;

  &.mood-happy { background: $fm-butter-soft; border-color: $fm-mood-happy; }
  &.mood-surprise { background: $fm-peach-soft; border-color: $fm-mood-surprise; }
  &.mood-calm { background: $fm-sky-soft; border-color: $fm-mood-calm; }
  &.mood-sad { background: $fm-lavender-soft; border-color: $fm-mood-sad; }
  &.mood-angry { background: $fm-danger-soft; border-color: $fm-mood-angry; }
  &.mood-proud { background: $fm-mint-soft; border-color: $fm-mood-proud; }
}

.fm-obs-mood-emoji {
  font-size: 32rpx;
  line-height: 1;
}

.fm-obs-content {
  flex: 1;
  font-size: var(--fm-font-base);
  color: $fm-ink;
  line-height: 1.65;
  word-break: break-word;
}

.fm-obs-thumb {
  width: 120rpx;
  height: 120rpx;
  border-radius: var(--fm-radius-badge);
  border: var(--fm-border-light);
  flex-shrink: 0;
  box-shadow: var(--fm-shadow-xs);
}

.fm-obs-bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 18rpx;
  padding-top: 14rpx;
  border-top: 1.5rpx dashed rgba(196, 168, 130, 0.3);
}

.fm-obs-meta {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.fm-obs-child-pill {
  display: inline-block;
  padding: 4rpx 14rpx;
  border-radius: var(--fm-radius-badge);
  border: 1.5rpx dashed currentColor;
  font-size: 20rpx;
  font-weight: 600;
}

.fm-obs-time {
  font-size: var(--fm-font-xs);
  color: $fm-pencil;
}

.fm-obs-actions {
  display: flex;
  gap: 24rpx;
}

.fm-obs-action-btn {
  font-size: var(--fm-font-xs);
  color: $fm-ink-soft;
  padding: 4rpx 12rpx;
  border-radius: var(--fm-radius-badge);

  &.danger { color: $fm-danger; }
  &:active { background: $fm-kraft-soft; }
}
</style>
