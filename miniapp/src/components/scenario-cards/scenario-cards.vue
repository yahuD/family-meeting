<template>
  <view class="scenario-grid">
    <view
      v-for="card in cards"
      :key="card.id"
      class="scenario-card"
      @click="$emit('select', card)"
    >
      <text class="sc-emoji">{{ card.emoji }}</text>
      <text class="sc-title">{{ card.title }}</text>
      <text class="sc-desc">{{ card.desc }}</text>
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
</script>

<style scoped>
.scenario-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16rpx;
}

.scenario-card {
  background: #FFFFFF;
  border-radius: var(--radius-md);
  padding: 24rpx 20rpx;
  text-align: left;
  box-shadow: var(--shadow-card);
  border: 1rpx solid var(--border-light);
  transition: all 0.15s ease;
  position: relative;
  overflow: hidden;
}

.scenario-card::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 4rpx;
  background: linear-gradient(90deg, var(--color-primary), var(--color-primary-light));
  opacity: 0;
  transition: opacity 0.2s ease;
}

.scenario-card:active {
  transform: scale(0.96);
  box-shadow: var(--shadow-xs);
  background: var(--color-primary-50);
  border-color: var(--color-primary-100);
}

.scenario-card:active::after {
  opacity: 1;
}

.sc-emoji {
  font-size: 40rpx;
  display: block;
  margin-bottom: 10rpx;
}

.sc-title {
  font-size: var(--font-sm);
  font-weight: 700;
  color: var(--text-primary);
  display: block;
  margin-bottom: 6rpx;
}

.sc-desc {
  font-size: var(--font-xs);
  color: var(--text-tertiary);
  line-height: 1.5;
}
</style>
