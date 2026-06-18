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
  gap: 20rpx;
}

.scenario-card {
  background: #FFFFFF;
  border-radius: 24rpx;
  padding: 28rpx 24rpx;
  text-align: left;
  box-shadow: var(--shadow);
  border: 2rpx solid transparent;
  transition: transform 0.15s, box-shadow 0.15s;
}

.scenario-card:active {
  transform: scale(0.97);
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}

.sc-emoji {
  font-size: 44rpx;
  display: block;
  margin-bottom: 12rpx;
}

.sc-title {
  font-size: 28rpx;
  font-weight: 600;
  color: var(--text);
  display: block;
  margin-bottom: 8rpx;
}

.sc-desc {
  font-size: 22rpx;
  color: var(--text-muted);
  line-height: 1.4;
}
</style>
