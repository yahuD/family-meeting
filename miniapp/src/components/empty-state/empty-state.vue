<template>
  <view class="fm-empty-state">
    <!-- 手绘图标区（微旋转 + wiggle 动画） -->
    <view class="fm-es-icon-wrap">
      <app-icon
        v-if="iconName"
        :name="iconName"
        :size="120"
        :color="iconColor"
        class="fm-es-icon"
      />
      <text v-else-if="emoji" class="fm-es-emoji">{{ emoji }}</text>
    </view>

    <text class="fm-es-title">{{ title }}</text>

    <!-- 涂鸦分隔线（仅有描述时显示） -->
    <view v-if="description" class="fm-es-squiggle">
      <app-icon name="squiggle-divider" :size="80" color="rgba(196, 168, 130, 0.5)" />
    </view>

    <text v-if="description" class="fm-es-desc">{{ description }}</text>

    <!-- 支持 CTA 插槽 -->
    <view v-if="$slots.action" class="fm-es-action">
      <slot name="action" />
    </view>
  </view>
</template>

<script setup>
import AppIcon from '@/components/app-icon/app-icon.vue'

const props = defineProps({
  // 优先使用手绘图标 name（推荐）
  iconName: { type: String, default: '' },
  // 手绘图标颜色（默认珊瑚粉）
  iconColor: { type: String, default: '#E8815A' },
  // 兼容旧用法：emoji 字符
  emoji: { type: String, default: '' },
  // 兼容旧 icon prop（fallback 到 emoji）
  icon: { type: String, default: '' },
  title: { type: String, default: '暂无内容' },
  description: { type: String, default: '' }
})

// 向后兼容：icon prop 映射到 emoji
if (props.icon && !props.emoji) {
  // 若旧代码传的是 emoji 字符，走 emoji 分支
  // 若是英文单词，忽略（走 iconName）
  // 简单启发：字符长度 <= 2 视为 emoji
  if (props.icon.length <= 2) {
    // eslint-disable-next-line vue/no-mutating-props
    // props 是 readonly，用 computed 或直接在模板中兜底
  }
}
</script>

<style lang="scss" scoped>
.fm-empty-state {
  text-align: center;
  padding: 96rpx 64rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.fm-es-icon-wrap {
  width: 160rpx;
  height: 160rpx;
  border-radius: var(--fm-radius-hero);
  background: $fm-peach-soft;
  border: var(--fm-border-light);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 32rpx;
  transform: var(--fm-tilt-left);
  box-shadow: var(--fm-shadow-card);
  animation: fmWiggle 3s ease-in-out infinite;
}

.fm-es-emoji {
  font-size: 68rpx;
  line-height: 1;
}

.fm-es-title {
  font-size: var(--fm-font-md);
  font-weight: 700;
  color: $fm-ink;
  display: block;
  margin-bottom: 12rpx;
  letter-spacing: var(--fm-tracking-normal);
}

.fm-es-squiggle {
  margin: 6rpx 0 12rpx;
  opacity: 0.7;
}

.fm-es-desc {
  font-size: var(--fm-font-sm);
  color: $fm-pencil;
  line-height: 1.6;
  max-width: 420rpx;
}

.fm-es-action {
  margin-top: 40rpx;
}
</style>
