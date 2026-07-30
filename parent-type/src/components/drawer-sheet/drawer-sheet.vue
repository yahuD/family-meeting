<template>
  <view class="drawer-overlay" :class="{ 'drawer-open': visible }" @click="onOverlayClick" catchtouchmove="true">
    <!-- 遮罩层 -->
    <view class="drawer-mask" :class="{ 'mask-visible': visible }" />

    <!-- 抽屉主体 -->
    <view
      class="drawer-sheet"
      :class="{ 'sheet-open': visible }"
      @click.stop
    >
      <!-- 拖拽手柄 -->
      <view class="sheet-handle" @touchstart="onTouchStart" @touchmove="onTouchMove" @touchend="onTouchEnd">
        <view class="handle-bar" />
      </view>

      <!-- 标题区 -->
      <view class="sheet-header" v-if="title || $slots.header">
        <slot name="header">
          <text class="sheet-title">{{ title }}</text>
        </slot>
        <view class="sheet-close" @click="close">
          <AppIcon name="close-circle" :size="22" color="#C4A882" />
        </view>
      </view>

      <!-- 内容区 -->
      <scroll-view class="sheet-body" scroll-y enhanced show-scrollbar="false">
        <slot>
          <!-- 默认内容：雷达维度详情 -->
          <view class="default-content">
            <text class="default-hint">点击雷达图上的维度查看详情</text>
          </view>
        </slot>
      </scroll-view>

      <!-- 底部操作区 -->
      <view class="sheet-footer" v-if="$slots.footer">
        <slot name="footer" />
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, watch } from 'vue'
import AppIcon from '@/components/app-icon/app-icon.vue'

const props = defineProps({
  visible: { type: Boolean, default: false },
  title: { type: String, default: '' },
  /** 是否允许点击遮罩关闭 */
  closeOnOverlay: { type: Boolean, default: true }
})

const emit = defineEmits(['update:visible', 'close'])

// 拖拽关闭
const startY = ref(0)
const currentY = ref(0)

function onTouchStart(e) {
  startY.value = e.touches[0].clientY
}

function onTouchMove(e) {
  currentY.value = e.touches[0].clientY - startY.value
}

function onTouchEnd() {
  if (currentY.value > 60) {
    close()
  }
  currentY.value = 0
}

function onOverlayClick() {
  if (props.closeOnOverlay) close()
}

function close() {
  emit('update:visible', false)
  emit('close')
}

// 打开时禁止页面滚动
watch(() => props.visible, (v) => {
  // #ifdef MP-WEIXIN
  // 小程序通过 catchtouchmove 处理
  // #endif
})
</script>

<style lang="scss" scoped>
.drawer-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 1000;
  pointer-events: none;
  &.drawer-open {
    pointer-events: auto;
  }
}

.drawer-mask {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(61, 50, 40, 0.35);
  opacity: 0;
  transition: opacity 0.3s ease;
  &.mask-visible {
    opacity: 1;
  }
}

.drawer-sheet {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  max-height: 75vh;
  min-height: 320rpx;
  background: #FFFEF9;
  border-radius: 32rpx 32rpx 0 0;
  box-shadow: 0 -4rpx 20rpx rgba(61, 50, 40, 0.12);
  transform: translateY(100%);
  transition: transform 0.35s cubic-bezier(0.32, 0.72, 0, 1);
  display: flex;
  flex-direction: column;

  // 涂鸦纸纹理
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 12rpx;
    right: 12rpx;
    height: 4rpx;
    background: repeating-linear-gradient(
      to right,
      $crayon-peach 0,
      $crayon-peach 3rpx,
      transparent 3rpx,
      transparent 6rpx
    );
    border-radius: 0 0 2rpx 2rpx;
    opacity: 0.5;
  }

  &.sheet-open {
    transform: translateY(0);
  }
}

// 拖拽手柄
.sheet-handle {
  display: flex;
  justify-content: center;
  padding: 16rpx 0 8rpx;
}

.handle-bar {
  width: 64rpx;
  height: 8rpx;
  background: #C4A882;
  border-radius: 4rpx;
  opacity: 0.6;
}

// 标题区
.sheet-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12rpx 32rpx 16rpx;
}

.sheet-title {
  font-size: 32rpx;
  font-weight: 700;
  color: $fg;
  letter-spacing: 0.02em;
}

.sheet-close {
  padding: 8rpx;
}

// 内容区
.sheet-body {
  flex: 1;
  padding: 0 32rpx 32rpx;
  max-height: 55vh;
}

.default-content {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60rpx 0;
}

.default-hint {
  font-size: 26rpx;
  color: #b0a599;
}

// 底部操作区
.sheet-footer {
  padding: 16rpx 32rpx;
  padding-bottom: calc(16rpx + env(safe-area-inset-bottom));
  border-top: 1.5rpx dashed rgba($color: #C4A882, $alpha: 0.3);
}
</style>
