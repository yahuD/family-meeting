<template>
  <view class="fm-mood-picker">
    <view
      v-for="m in moods"
      :key="m.value"
      class="fm-mood-chip"
      :class="[`mood-${m.value}`, { active: modelValue === m.value }]"
      @click="onSelect(m.value)"
    >
      <text class="fm-mood-emoji">{{ m.emoji }}</text>
      <text v-if="showLabel" class="fm-mood-label">{{ m.label }}</text>
    </view>
  </view>
</template>

<script setup>
/**
 * 心情标签选择器
 * @model value - 当前选中的 mood 值（happy/surprise/calm/sad/angry/proud），null 代表未选
 * @prop showLabel - 是否显示文字标签（默认 false，仅显示 emoji）
 * @prop allowClear - 允许再次点击取消选中（默认 true）
 * @emit update:modelValue
 */

const props = defineProps({
  modelValue: { type: String, default: '' },
  showLabel: { type: Boolean, default: false },
  allowClear: { type: Boolean, default: true },
  // 允许自定义心情列表
  moods: {
    type: Array,
    default: () => [
      { value: 'happy', emoji: '😊', label: '开心' },
      { value: 'surprise', emoji: '🤩', label: '惊喜' },
      { value: 'calm', emoji: '😌', label: '平静' },
      { value: 'sad', emoji: '😢', label: '委屈' },
      { value: 'angry', emoji: '😠', label: '生气' },
      { value: 'proud', emoji: '💪', label: '骄傲' }
    ]
  }
})

const emit = defineEmits(['update:modelValue'])

function onSelect(value) {
  if (props.allowClear && props.modelValue === value) {
    emit('update:modelValue', '')
  } else {
    emit('update:modelValue', value)
  }
}
</script>

<style lang="scss" scoped>
.fm-mood-picker {
  display: flex;
  flex-wrap: wrap;
  gap: 14rpx;
}

.fm-mood-chip {
  display: inline-flex;
  align-items: center;
  gap: 6rpx;
  padding: 10rpx 20rpx;
  border-radius: var(--fm-radius-badge);
  background: $fm-card;
  border: 1.5rpx dashed $fm-kraft-border;
  transition: all var(--fm-duration-fast) var(--fm-ease-out);

  .fm-mood-emoji {
    font-size: 30rpx;
    line-height: 1;
  }

  .fm-mood-label {
    font-size: 22rpx;
    color: $fm-ink-soft;
    font-weight: 500;
  }

  &:active {
    transform: scale(0.94);
  }

  /* 选中态：每种心情用对应色 */
  &.active {
    border-style: solid;
    transform: scale(1.05);
    box-shadow: var(--fm-shadow-xs);

    &.mood-happy {
      background: $fm-mood-happy;
      border-color: $fm-mood-happy;
      .fm-mood-label { color: $fm-peach-deep; font-weight: 700; }
    }
    &.mood-surprise {
      background: $fm-peach-soft;
      border-color: $fm-mood-surprise;
      .fm-mood-label { color: $fm-mood-surprise; font-weight: 700; }
    }
    &.mood-calm {
      background: $fm-sky-soft;
      border-color: $fm-mood-calm;
      .fm-mood-label { color: $fm-mood-calm; font-weight: 700; }
    }
    &.mood-sad {
      background: $fm-lavender-soft;
      border-color: $fm-mood-sad;
      .fm-mood-label { color: $fm-mood-sad; font-weight: 700; }
    }
    &.mood-angry {
      background: $fm-danger-soft;
      border-color: $fm-mood-angry;
      .fm-mood-label { color: $fm-mood-angry; font-weight: 700; }
    }
    &.mood-proud {
      background: $fm-mint-soft;
      border-color: $fm-mood-proud;
      .fm-mood-label { color: $fm-mood-proud; font-weight: 700; }
    }
  }
}
</style>
