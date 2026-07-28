<template>
  <image
    class="app-icon"
    :src="dataUri"
    :style="iconStyle"
    mode="aspectFit"
  />
</template>

<script>
/* ═══════════════════════════════════════════════════
   家晤手绘涂鸦图标库 — 蜡笔/彩铅风格
   继承父母型格 18 个 + 家晤新增 8 个专属图标
   每个图标故意带轻微不规则，模拟手绘笔触
   ═══════════════════════════════════════════════════ */
const ICONS = {
  /* ══════════════════════════════════════════════════
     Part 1 · 通用图标（与父母型格保持一致视觉词汇）
     ══════════════════════════════════════════════════ */

  // ── 探索/指南针 ──
  compass: `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="{color}" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M12 2.3C6.8 2.8 2.5 6.9 2.3 12.1 2 17.5 6.3 21.8 11.8 21.7c5.5-.1 9.9-4.7 9.7-10.2C21.3 6.5 17.1 2.4 12 2.3z"/><path d="M16.2 7.8l-8.4 2.2 2.4 4 4 2z"/></svg>`,

  // ── 完成/确认 ──
  'check-circle': `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="{color}" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M12 2.5C6.9 2.3 2.6 6.4 2.4 11.6c-.2 5.4 4.1 9.9 9.5 9.9 5.5 0 9.8-4.5 9.7-10-.1-5.3-4.5-9.5-9.8-9.3z"/><path d="M7.2 12.1l2.8 3.1 6.6-7.3"/></svg>`,

  // ── 风格/人物 ──
  style: `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="{color}" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M12 4.3c-2 0-3.7 1.5-3.8 3.6 0 2 1.6 3.8 3.7 3.8 2.1-.1 3.8-1.8 3.7-3.9 0-2-1.6-3.6-3.6-3.5z"/><path d="M5.1 18.5c1.3-2.8 3.8-4.5 6.8-4.4 3 .1 5.6 1.8 6.8 4.5"/><path d="M18.8 21.8v-4.2"/></svg>`,

  // ── 搜索/探索 ──
  search: `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="{color}" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M11 3.3c-4.2-.1-7.7 3.2-7.8 7.5 0 4.3 3.5 7.8 7.8 7.7 4.2 0 7.7-3.6 7.6-7.8 0-4.2-3.4-7.5-7.6-7.4z"/><path d="M21.2 21l-4.5-4.3"/></svg>`,

  // ── 文档/笔记 ──
  document: `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="{color}" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M13.8 2H6.3C5 2 4 3 4 4.2v15.6c0 1.2 1 2.2 2.2 2.2h11.5c1.3 0 2.3-1 2.3-2.2V7.8z"/><path d="M13.8 2v5.8H19.8"/><path d="M8 13.2h8"/><path d="M8 17h5.5"/></svg>`,

  // ── 匹配/重叠 ──
  match: `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="{color}" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M9.2 3.3c-3.3.2-5.8 2.9-5.7 6.2 0 3.3 2.8 5.9 6 5.8 3.4 0 6-2.7 6-6 0-3.2-2.8-5.8-6-5.9z"/><path d="M15 15c3.3-.2 5.9 2.3 5.8 5.7-.1 3.3-2.7 5.9-6 5.8-3.3 0-5.8-2.7-5.8-6"/></svg>`,

  // ── 关闭/错误 ──
  'close-circle': `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="{color}" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M12 2.5c-5.2-.2-9.5 3.8-9.7 9-.1 5.3 4.2 9.8 9.5 9.7 5.3 0 9.7-4.3 9.7-9.5.1-5.3-4.1-9.6-9.4-9.5z"/><path d="M15 8.8l-6.2 6.4"/><path d="M8.8 8.8l6.4 6.4"/></svg>`,

  // ── 空态/占位 ──
  empty: `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="{color}" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M3.3 3.2h17.4c1.2 0 2.1.9 2.1 2.1v13.4c0 1.2-.9 2.1-2.1 2.1H3.3c-1.2 0-2.1-.9-2.1-2.1V5.3c0-1.2.9-2.1 2.1-2.1z"/><path d="M8.8 9h6.5"/><path d="M8.8 12.8h4.8"/></svg>`,

  // ── 箭头右 ──
  'arrow-right': `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="{color}" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12h13.5"/><path d="M12.3 5.2l6.5 6.6-6.2 7"/></svg>`,

  // ── 下箭头 ──
  'chevron-down': `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="{color}" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M6 9.2l6.2 6.5 5.8-6.7"/></svg>`,

  // ── 右箭头（小） ──
  'chevron-right': `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="{color}" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M9 5.8l6.2 6-5.8 6.5"/></svg>`,

  // ── 刷新 ──
  refresh: `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="{color}" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M17.2 1.3l3.8 3.7-3.6 4"/><path d="M3.2 11V9.2c0-5 4-9 8.8-8.8L21 5"/><path d="M6.8 22.7l-3.8-3.7 3.6-4"/><path d="M20.8 13v1.8c0 5-4 9-8.8 8.8L3 19"/></svg>`,

  // ── 星星涂鸦 ──
  sparkle: `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="{color}" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M12 2.5l1.5 5 5 .5-3.8 3.5 1.2 5.2-4-3.3-4.2 3.3 1-5-3.5-3.5 4.8-.7z"/></svg>`,

  // ── 爱心涂鸦 ──
  'heart-doodle': `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="{color}" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M12 21c-.5 0-8-5.2-8-10.8 0-3 2.2-5.3 5-5.3 1.6 0 3 .7 4 1.9 1-1.2 2.4-2 4-1.9 2.8 0 5 2.3 5 5.3C22 15.8 14.5 21 12 21z"/></svg>`,

  // ── 波浪分隔线 ──
  'squiggle-divider': `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 120 8" fill="none" stroke="{color}" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M2 4c8-3 12 3 20 0S30 1 38 4s12 3 20 0 12-3 20 0 12 3 20 0 12-3 20 0"/></svg>`,

  // ── 铅笔涂鸦 ──
  'pencil-doodle': `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="{color}" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M16.5 3l4.3 4.2L8 20.2H3.8V16L16.2 3.3z"/><path d="M14 5.5l4.2 4.2"/></svg>`,

  // ── 星形轮廓 ──
  'star-outline': `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="{color}" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M12 2.8l2.2 5.3 5.7.5-4.3 3.8 1.3 5.7-5-3.1-5.2 3.1 1-5.8-4-4 5.5-.5z"/></svg>`,

  // ── 对话气泡涂鸦 ──
  'chat-bubble-doodle': `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="{color}" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M20.5 2.5H3.8c-1.2 0-2.2.9-2.2 2.1v12c0 1.2 1 2.1 2.2 2.1h2.8l3.2 3.5 3.2-3.5h7.3c1.2 0 2.2-.9 2.2-2.1V4.6c0-1.2-1-2.1-2.2-2.1z"/></svg>`,

  /* ══════════════════════════════════════════════════
     Part 2 · 家晤专属图标（记录场景语义）
     ══════════════════════════════════════════════════ */

  // ── 一刻观察 · 手绘小花瓣 ──
  'moment-flower': `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="{color}" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M12 7.2c-1.6-2.6-4.3-2.8-5.5-1.3-1.3 1.5-.5 4 2 5.3"/><path d="M12 7.2c1.6-2.6 4.3-2.8 5.5-1.3 1.3 1.5.5 4-2 5.3"/><path d="M12 12c-2.7-1.5-5-.5-5.4 1.3-.4 1.8 1.6 3.7 4.2 3.5"/><path d="M12 12c2.7-1.5 5-.5 5.4 1.3.4 1.8-1.6 3.7-4.2 3.5"/><path d="M12 12v9.5"/><path d="M11.5 12.2c.4.5.5.6.5.6"/></svg>`,

  // ── 对话（心） · 气泡内嵌爱心 ──
  'chat-heart': `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="{color}" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M20.5 3H4C2.8 3 1.8 4 1.8 5.2v10.6C1.8 17 2.8 18 4 18h3l3 3 3-3h7.5c1.2 0 2.2-1 2.2-2.2V5.2C22.7 4 21.7 3 20.5 3z"/><path d="M12 14c-.3 0-3.5-2.3-3.5-4.7 0-1.3.9-2.3 2.2-2.3.7 0 1.3.3 1.7.8.4-.5 1-.8 1.7-.8 1.2 0 2.2 1 2.2 2.3C15.5 11.7 12.2 14 12 14z"/></svg>`,

  // ── 成长周报 · 手绘翻开册子 ──
  'report-book': `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="{color}" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M3 4.5h7c1.2 0 2 .8 2 2v14.5"/><path d="M21 4.5h-7c-1.2 0-2 .8-2 2v14.5"/><path d="M3 4.5v14c0 .5.4 1 1 1h6c1.2 0 2 .8 2 2"/><path d="M21 4.5v14c0 .5-.4 1-1 1h-6c-1.2 0-2 .8-2 2"/><path d="M5.5 9h4"/><path d="M5.5 12h3"/><path d="M14.5 9h4"/><path d="M14.5 12h3"/></svg>`,

  // ── 挑战 · 涂鸦小旗 ──
  'challenge-flag': `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="{color}" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M5 3v18.5"/><path d="M5 4.5c3-1.5 6 1.5 9 0s5-.8 6.8 0v9c-1.8-.8-4 .8-6.8 0S8 12 5 13.5"/><path d="M9 8l1.5 1.5L14 6.5"/></svg>`,

  // ── AI 画像 · 涂鸦大脑 ──
  'ai-brain-doodle': `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="{color}" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M12 3.5c-3 0-5 2.2-5 4.7 0 1 .3 1.8.8 2.5-.5.7-.8 1.5-.8 2.5 0 2.5 2 4.7 5 4.7 3 0 5-2.2 5-4.7 0-1-.3-1.8-.8-2.5.5-.7.8-1.5.8-2.5 0-2.5-2-4.7-5-4.7z"/><path d="M12 3.5v14.5"/><path d="M9 8.5c1 .5 2 .5 3 0"/><path d="M9 12.5c1 .5 2 .5 3 0"/><path d="M15 8.5c-1 .5-2 .5-3 0"/><path d="M15 12.5c-1 .5-2 .5-3 0"/></svg>`,

  // ── 相框 · 手绘不对称照片框 ──
  'photo-frame': `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="{color}" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M4 4.5h16.5c.5 0 .8.4.8.8v13.5c0 .5-.4.8-.8.8H3.5c-.5 0-.8-.4-.8-.8V5.3c0-.5.4-.8.8-.8z"/><path d="M8 10c1.2 0 2-.9 2-2s-.8-2-2-2-2 .9-2 2 .8 2 2 2z"/><path d="M3 17l5-5 4 4 3-3 6 6"/></svg>`,

  // ── 话筒 · 手绘轮廓 ──
  'mic-doodle': `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="{color}" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M12 2.5c-1.7 0-3 1.4-3 3v6c0 1.6 1.4 3 3 3s3-1.4 3-3v-6c0-1.6-1.4-3-3-3z"/><path d="M5.5 10.5c0 3.5 3 6.5 6.5 6.5s6.5-3 6.5-6.5"/><path d="M12 17v4"/><path d="M8.5 21h7"/></svg>`,

  // ── 分享 · 涂鸦连线圆点 ──
  'share-doodle': `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="{color}" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M18 2.5c-1.5 0-2.5 1-2.5 2.5s1 2.5 2.5 2.5 2.5-1 2.5-2.5-1-2.5-2.5-2.5z"/><path d="M6 9c-1.5 0-2.5 1-2.5 2.5S4.5 14 6 14s2.5-1 2.5-2.5S7.5 9 6 9z"/><path d="M18 16c-1.5 0-2.5 1-2.5 2.5S16.5 21 18 21s2.5-1 2.5-2.5S19.5 16 18 16z"/><path d="M8 10.5l7.5-4.5"/><path d="M8 12l7.5 5"/></svg>`,

  // ── 用户涂鸦（TabBar 我的） ──
  'user-doodle': `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="{color}" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M12 3.5c-2.5 0-4.5 2-4.5 4.5s2 4.5 4.5 4.5 4.5-2 4.5-4.5-2-4.5-4.5-4.5z"/><path d="M3.5 21c1-4 4-6.5 8.5-6.5s7.5 2.5 8.5 6.5"/></svg>`,

  // ── 齿轮（设置） ──
  'gear-doodle': `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="{color}" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M12 15.5c1.9 0 3.5-1.6 3.5-3.5s-1.6-3.5-3.5-3.5-3.5 1.6-3.5 3.5 1.6 3.5 3.5 3.5z"/><path d="M19.5 12c0-.7-.1-1.4-.3-2l2-1.5-2-3.5-2.4 1c-1-.9-2.1-1.5-3.3-1.8L13 1.5h-4l-.5 2.7c-1.2.3-2.3.9-3.3 1.8l-2.4-1-2 3.5 2 1.5c-.2.6-.3 1.3-.3 2s.1 1.4.3 2l-2 1.5 2 3.5 2.4-1c1 .9 2.1 1.5 3.3 1.8l.5 2.7h4l.5-2.7c1.2-.3 2.3-.9 3.3-1.8l2.4 1 2-3.5-2-1.5c.2-.6.3-1.3.3-2z"/></svg>`
}

// All valid icon names
const VALID_NAMES = Object.keys(ICONS)
</script>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  name: {
    type: String,
    required: true,
    validator: (v) => VALID_NAMES.includes(v)
  },
  size: { type: [Number, String], default: 48 },
  width: { type: [Number, String], default: '' },
  height: { type: [Number, String], default: '' },
  color: { type: String, default: '' }
})

/**
 * 将字符串转为 ArrayBuffer（UTF-8）
 * 微信小程序不支持 TextEncoder，用纯 JS 实现
 */
function stringToArrayBuffer(str) {
  const bytes = new Uint8Array(str.length)
  for (let i = 0; i < str.length; i++) {
    bytes[i] = str.charCodeAt(i) & 0xFF
  }
  return bytes.buffer
}

/**
 * 将 SVG 字符串转为 Base64 Data URI
 * 兼容微信小程序（uni.arrayBufferToBase64）和 H5（btoa）
 */
function svgToDataUri(svg, color) {
  const filled = svg.replace(/\{color\}/g, color)
  const encoded = uni.arrayBufferToBase64
    ? uni.arrayBufferToBase64(stringToArrayBuffer(filled))
    : btoa(unescape(encodeURIComponent(filled)))
  return `data:image/svg+xml;base64,${encoded}`
}

const svgColor = computed(() => props.color || 'currentColor')

const dataUri = computed(() => {
  const svg = ICONS[props.name]
  return svg ? svgToDataUri(svg, svgColor.value) : ''
})

const iconStyle = computed(() => {
  const toRpx = (v) => {
    if (v) return typeof v === 'number' ? `${v}rpx` : v
    const s = typeof props.size === 'number' ? `${props.size}rpx` : props.size
    return s
  }
  return { width: toRpx(props.width), height: toRpx(props.height) }
})
</script>

<style scoped>
.app-icon {
  display: block;
  flex-shrink: 0;
}
</style>
