<template>
  <!-- Mini 模式：水平折叠条 -->
  <view class="radar-mini" v-if="mini" @click="$emit('expand')">
    <view class="mini-dots">
      <view
        v-for="dim in dimensionList"
        :key="dim.key"
        class="mini-dot"
        :style="{ background: dim.color, opacity: dim.value > 0 ? 1 : 0.3 }"
      />
    </view>
    <text class="mini-label">{{ topDim.label }} <text class="mini-val">{{ topDim.displayValue }}</text></text>
    <AppIcon name="chevron-down" :size="14" color="#C4A882" />
  </view>

  <!-- 完整雷达图 -->
  <view class="radar-container" :class="{ 'radar-compact': compact }" v-else>
    <!-- 纸张纹理网格背景 -->
    <view class="radar-grid">
      <view class="grid-ring" v-for="r in 3" :key="r"
        :style="{ width: (r * 33) + '%', height: (r * 33) + '%' }" />
    </view>

    <!-- 7 条维度辐射线 -->
    <view class="radar-axes">
      <view
        v-for="dim in dimensionList"
        :key="dim.key"
        class="axis-wrapper axis-clickable"
        :style="{ transform: 'rotate(' + dim.angle + 'deg)' }"
        @click.stop="onDimClick(dim)"
      >
        <!-- 背景线（虚线全长） -->
        <view class="axis-track" />
        <!-- 填充线（实色，按值增长） -->
        <view
          class="axis-fill"
          :style="{
            height: (dim.value / 10 * maxRadius) + 'rpx',
            background: dim.color
          }"
        />
        <!-- 末端节点 -->
        <view
          class="axis-dot"
          :style="{
            top: (-dim.value / 10 * maxRadius - 8) + 'rpx',
            background: dim.color
          }"
        />
        <!-- 维度标签 -->
        <text
          class="axis-label"
          :style="{
            top: (-maxRadius - 40) + 'rpx',
            color: dim.color
          }"
        >{{ dim.label }}</text>
      </view>
    </view>

    <!-- 中心头像区域 -->
    <view class="radar-center" @click="handleAvatarClick">
      <button
        v-if="clickable"
        class="center-avatar-btn"
        open-type="chooseAvatar"
        @chooseavatar="onChooseAvatar"
      >
        <image
          v-if="avatarUrl"
          class="center-avatar-img"
          :src="avatarUrl"
          mode="aspectFill"
        />
        <AppIcon v-else name="style" :size="compact ? 26 : 36" color="#E8815A" />
      </button>
      <view v-else class="center-avatar-static" @click="$emit('avatarClick')">
        <image
          v-if="avatarUrl"
          class="center-avatar-img"
          :src="avatarUrl"
          mode="aspectFill"
        />
        <AppIcon v-else name="style" :size="compact ? 26 : 36" color="#E8815A" />
      </view>
    </view>

    <!-- 新用户引导态 — 有评估但几乎无训练数据 -->
    <view class="radar-guide" v-if="showGuide && !compact">
      <view class="guide-illustration">
        <!-- 涂鸦发芽图标 — 蜡笔线条的小苗 -->
        <view class="guide-sprout">
          <view class="sprout-stem" />
          <view class="sprout-leaf leaf-left" />
          <view class="sprout-leaf leaf-right" />
        </view>
      </view>
      <text class="guide-title">你的成长雷达已激活</text>
      <text class="guide-sub">完成第一次场景训练，点亮更多维度</text>
      <view class="guide-action" @click="$emit('guideAction')">
        <text>去训练</text>
        <AppIcon name="arrow-right" :size="14" color="#E8815A" />
      </view>
    </view>

    <!-- 全零空态（未评估用户，正常不显示雷达） -->
    <view class="radar-empty" v-else-if="isEmpty && !compact && !showGuide">
      <AppIcon name="compass" :size="36" color="#C4A882" />
      <text class="empty-text">完成评估和训练</text>
      <text class="empty-sub">解锁你的成长雷达</text>
    </view>
  </view>
</template>

<script setup>
import { computed } from 'vue'
import AppIcon from '@/components/app-icon/app-icon.vue'

const props = defineProps({
  /** 维度数据 { styleAwareness: 7.5, scenarioPractice: 4.3, ... } */
  dimensions: {
    type: Object,
    default: () => ({})
  },
  /** 用户头像 URL */
  avatarUrl: {
    type: String,
    default: ''
  },
  /** 是否显示紧凑模式 */
  compact: {
    type: Boolean,
    default: false
  },
  /** 头像是否可点击更换（仅"我的"页面启用） */
  clickable: {
    type: Boolean,
    default: false
  },
  /** 是否显示新用户引导态（有评估但无训练数据时） */
  showGuide: {
    type: Boolean,
    default: false
  },
  /** Mini 折叠条模式（首页默认使用） */
  mini: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['dimensionClick', 'avatarClick', 'avatarChange', 'guideAction', 'expand'])

// 维度配置：key、中文标签、颜色、角度
const DIM_CONFIG = [
  { key: 'styleAwareness',   label: '风格觉察', color: '#E8815A', angle: 0 },
  { key: 'scenarioPractice', label: '场景实践', color: '#7EB8A0', angle: 51 },
  { key: 'emotionalWisdom',  label: '情绪智慧', color: '#9B8EC7', angle: 103 },
  { key: 'boundarySetting',  label: '边界建立', color: '#7EA8C7', angle: 154 },
  { key: 'strategyCollection', label: '策略沉淀', color: '#F0D875', angle: 206 },
  { key: 'actionConversion', label: '行动转化', color: '#D98B9E', angle: 257 },
  { key: 'partnerResonance', label: '伴侣共鸣', color: '#C4A882', angle: 309 }
]

const maxRadius = computed(() => props.compact ? 100 : 144)

const dimensionList = computed(() => {
  return DIM_CONFIG.map(d => ({
    ...d,
    value: props.dimensions[d.key] || 0
  }))
})

const isEmpty = computed(() => {
  return dimensionList.value.every(d => d.value === 0)
})

// mini 模式下显示的最高分维度
const topDim = computed(() => {
  const list = dimensionList.value
  let best = list[0]
  for (const d of list) {
    if (d.value > best.value) best = d
  }
  return { ...best, displayValue: best.value > 0 ? best.value.toFixed(1) : '--' }
})

function handleAvatarClick() {
  emit('avatarClick')
}

function onDimClick(dim) {
  emit('dimensionClick', dim.key)
}

function onChooseAvatar(e) {
  emit('avatarChange', e)
}
</script>

<style lang="scss" scoped>
/* ── Mini 折叠条 ── */
.radar-mini {
  display: flex;
  align-items: center;
  gap: 12rpx;
  padding: 20rpx 24rpx;
  height: 80rpx;
  border: 1.5rpx dashed rgba($color: #C4A882, $alpha: 0.35);
  border-radius: var(--radius-sketchy-sm);
  background: $surface;
  box-shadow: var(--shadow-doodle-sm);
  transform: rotate(-0.2deg);
}

.mini-dots {
  display: flex;
  gap: 8rpx;
  flex-shrink: 0;
}

.mini-dot {
  width: 14rpx;
  height: 14rpx;
  border-radius: 50%;
  transition: opacity 0.3s;
}

.mini-label {
  flex: 1;
  font-size: 24rpx;
  font-weight: 600;
  color: $fg;
  letter-spacing: 0.02em;
}

.mini-val {
  font-weight: 700;
  color: $crayon-peach;
}

/* ── 完整雷达图 ── */
.radar-container {
  position: relative;
  width: 100%;
  height: 560rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.radar-compact {
  height: 360rpx;
}

// 网格背景（涂鸦草稿纸风格）
.radar-grid {
  position: absolute;
  left: 50%;
  top: 50%;
  transform: translate(-50%, -50%);
  width: 360rpx;
  height: 360rpx;
}

.radar-compact .radar-grid {
  width: 240rpx;
  height: 240rpx;
}

.grid-ring {
  position: absolute;
  left: 50%;
  top: 50%;
  transform: translate(-50%, -50%);
  border-radius: 50%;
  border: 1.5rpx dashed rgba($color: #C4A882, $alpha: 0.3);
}

// 辐射线容器
.radar-axes {
  position: absolute;
  left: 50%;
  top: 50%;
  width: 0;
  height: 0;
}

.axis-wrapper {
  position: absolute;
  left: 0;
  top: 0;
  width: 0;
  height: 0;
  transform-origin: 0 0;
}

.axis-clickable {
  // 扩大点击热区：用伪元素在辐射方向上覆盖更大区域
  &::after {
    content: '';
    position: absolute;
    left: -30rpx;
    top: -4rpx;
    width: 60rpx;
    height: v-bind('maxRadius + 50 + "rpx"');
    // 透明热区，调试时可改为半透明色查看范围
  }
}

// 背景虚线（全长）
.axis-track {
  position: absolute;
  left: -3rpx;
  top: -4rpx;
  width: 6rpx;
  height: v-bind('maxRadius + "rpx"');
  background: repeating-linear-gradient(
    to bottom,
    rgba($color: #C4A882, $alpha: 0.25) 0,
    rgba($color: #C4A882, $alpha: 0.25) 8rpx,
    transparent 8rpx,
    transparent 16rpx
  );
  border-radius: 3rpx;
  transform-origin: center 4rpx;
}

// 填充线（实色，动态长度）
.axis-fill {
  position: absolute;
  left: -4rpx;
  top: -4rpx;
  width: 8rpx;
  border-radius: 4rpx 4rpx 2rpx 2rpx;
  transform-origin: center 4rpx;
  transition: height 0.6s cubic-bezier(0.34, 1.56, 0.64, 1);
  // 涂鸦笔触纹理
  filter: drop-shadow(1rpx 1rpx 0 rgba($color: #3D3228, $alpha: 0.1));
}

// 末端节点（不规则小圆）
.axis-dot {
  position: absolute;
  left: -9rpx;
  width: 18rpx;
  height: 18rpx;
  border-radius: 55% 45% 60% 40%;
  transform-origin: center 4rpx;
  transition: top 0.6s cubic-bezier(0.34, 1.56, 0.64, 1);
  filter: drop-shadow(1rpx 2rpx 0 rgba($color: #3D3228, $alpha: 0.12));
}

// 维度标签
.axis-label {
  position: absolute;
  left: 50%;
  transform: translateX(-50%);
  font-size: 22rpx;
  font-weight: 600;
  letter-spacing: 1rpx;
  white-space: nowrap;
  text-shadow: 0 1rpx 0 rgba(255,255,255,0.8);
}

.radar-compact .axis-label {
  font-size: 18rpx;
}

// 中心区域
.radar-center {
  position: absolute;
  left: 50%;
  top: 50%;
  transform: translate(-50%, -50%);
  z-index: 10;
}

.center-avatar-btn,
.center-avatar-static {
  width: 108rpx;
  height: 108rpx;
  border-radius: 50%;
  border: 3rpx dashed #C4A882;
  background: #FFFEF9;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  padding: 0;
  margin: 0;
  line-height: 1;
  // 剪纸阴影
  box-shadow: 2rpx 2rpx 0 rgba($color: #3D3228, $alpha: 0.08);
}

.center-avatar-btn::after {
  border: none;
}

.radar-compact .center-avatar-btn,
.radar-compact .center-avatar-static {
  width: 80rpx;
  height: 80rpx;
  border-width: 2rpx;
}

.center-avatar-img {
  width: 100%;
  height: 100%;
  border-radius: 50%;
}

// 空态引导
.radar-empty {
  position: absolute;
  left: 50%;
  top: 50%;
  transform: translate(-50%, -50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8rpx;
  pointer-events: none;
  z-index: 5;
}

.empty-text {
  font-size: 28rpx;
  color: #8b7d72;
  font-weight: 600;
}

.empty-sub {
  font-size: 22rpx;
  color: #b0a599;
}

// 新用户引导态
.radar-guide {
  position: absolute;
  left: 50%;
  top: 50%;
  transform: translate(-50%, -50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10rpx;
  z-index: 15;
  background: rgba(255, 254, 249, 0.92);
  padding: 40rpx 48rpx;
  border-radius: var(--radius-sketchy-md);
  border: 2rpx dashed rgba($color: #C4A882, $alpha: 0.4);
  text-align: center;
  pointer-events: auto;
}

.guide-illustration {
  margin-bottom: 8rpx;
}

// 涂鸦发芽图标 — 纯 CSS
.guide-sprout {
  position: relative;
  width: 48rpx;
  height: 60rpx;
}

.sprout-stem {
  position: absolute;
  left: 50%;
  bottom: 0;
  transform: translateX(-50%);
  width: 5rpx;
  height: 36rpx;
  background: $crayon-mint;
  border-radius: 3rpx 3rpx 0 0;
}

.sprout-leaf {
  position: absolute;
  width: 16rpx;
  height: 10rpx;
  background: $crayon-mint;
  border-radius: 60% 40% 50% 50%;
  bottom: 18rpx;
  opacity: 0.85;
}

.leaf-left {
  left: 4rpx;
  transform: rotate(-30deg);
  border-radius: 70% 30% 60% 40%;
}

.leaf-right {
  right: 4rpx;
  transform: rotate(30deg);
  border-radius: 30% 70% 40% 60%;
}

.guide-title {
  font-size: 28rpx;
  font-weight: 700;
  color: $fg;
  letter-spacing: 0.02em;
}

.guide-sub {
  font-size: 22rpx;
  color: #8b7d72;
  line-height: 1.5;
}

.guide-action {
  margin-top: 8rpx;
  display: flex;
  align-items: center;
  gap: 6rpx;
  padding: 12rpx 28rpx;
  background: rgba($color: #E8815A, $alpha: 0.08);
  border: 2rpx dashed $crayon-peach;
  border-radius: var(--radius-sketchy-sm);
  font-size: 24rpx;
  font-weight: 600;
  color: $crayon-peach;
}
</style>
