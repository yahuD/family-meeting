<template>
  <view class="fm-scenario-grid">
    <view
      v-for="(card, idx) in cards"
      :key="card.id"
      class="fm-scenario-card"
      :class="[colorClass(idx), tiltClass(idx)]"
      @click="$emit('select', card)"
    >
      <text class="fm-sc-emoji">{{ card.emoji }}</text>
      <text class="fm-sc-title">{{ card.title }}</text>
      <text class="fm-sc-desc">{{ card.desc }}</text>
    </view>
  </view>
</template>

<script setup>
defineProps({
  cards: {
    type: Array,
    default: () => []
    // [{ id, emoji, title, desc }]
  }
})

defineEmits(['select'])

// 6 色循环（peach → mint → lavender → butter → sky → rose）
const COLORS = ['peach', 'mint', 'lavender', 'butter', 'sky', 'rose']
function colorClass(idx) {
  return `fm-sc-${COLORS[idx % COLORS.length]}`
}

// 轻微倾斜：偶数右倾，奇数左倾
function tiltClass(idx) {
  return idx % 2 === 0 ? 'tilt-right' : 'tilt-left'
}
</script>

<style lang="scss" scoped>
.fm-scenario-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20rpx;
}

.fm-scenario-card {
  border-radius: var(--fm-radius-record);
  padding: 26rpx 22rpx;
  text-align: left;
  box-shadow: var(--fm-shadow-card);
  border: var(--fm-border-light);
  transition: all var(--fm-duration-fast) var(--fm-ease-out);
  position: relative;
  overflow: hidden;

  &:active {
    transform: scale(0.97) rotate(0deg) !important;
    box-shadow: var(--fm-shadow-xs);
  }
}

.tilt-right { transform: var(--fm-tilt-right); }
.tilt-left { transform: var(--fm-tilt-left); }

/* 6 色底 —— 每卡不同色 soft 底 */
.fm-sc-peach { background: $fm-peach-soft; border-color: rgba(232, 129, 90, 0.3); }
.fm-sc-mint { background: $fm-mint-soft; border-color: rgba(126, 184, 160, 0.3); }
.fm-sc-lavender { background: $fm-lavender-soft; border-color: rgba(155, 142, 199, 0.3); }
.fm-sc-butter { background: $fm-butter-soft; border-color: rgba(240, 216, 117, 0.4); }
.fm-sc-sky { background: $fm-sky-soft; border-color: rgba(126, 168, 199, 0.3); }
.fm-sc-rose { background: $fm-rose-soft; border-color: rgba(217, 139, 158, 0.3); }

.fm-sc-emoji {
  font-size: 44rpx;
  display: block;
  margin-bottom: 10rpx;
  line-height: 1.2;
}

.fm-sc-title {
  font-size: var(--fm-font-sm);
  font-weight: 700;
  color: $fm-ink;
  display: block;
  margin-bottom: 6rpx;
  letter-spacing: var(--fm-tracking-normal);
}

.fm-sc-desc {
  font-size: var(--fm-font-xs);
  color: $fm-ink-soft;
  line-height: 1.5;
}
</style>
