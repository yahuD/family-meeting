#!/usr/bin/env node
/**
 * TabBar 图标 SVG → PNG 导出脚本
 *
 * 用途：从 app-icon 组件复用手绘 SVG，导出为微信小程序 TabBar 需要的 PNG
 *      每个 tab 生成 2 张：默认色（灰）+ 激活色（peach）
 *      输出尺寸：81×81（微信标准，@3x 高清）
 *
 * 依赖：sharp（npm install --save-dev sharp）
 *
 * 使用：cd miniapp && node scripts/export-tabbar-icons.js
 */

const fs = require('fs')
const path = require('path')
const sharp = require('sharp')

const OUTPUT_DIR = path.resolve(__dirname, '../src/static/tabbar')
const SIZE = 81 // 微信 TabBar 推荐尺寸 (px)，等同于 @3x

// TabBar 图标配置：对应 pages.json 的 tabBar.list
const TABS = [
  { name: 'chat', icon: 'chat-heart' },
  { name: 'moment', icon: 'moment-flower' },
  { name: 'profile', icon: 'user-doodle' }
]

const COLORS = {
  normal: '#999999',
  active: '#E8815A' // fm-peach
}

// SVG 图标库（与 components/app-icon/app-icon.vue 保持一致）
const ICONS = {
  'chat-heart': `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="{color}" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M20.5 3H4C2.8 3 1.8 4 1.8 5.2v10.6C1.8 17 2.8 18 4 18h3l3 3 3-3h7.5c1.2 0 2.2-1 2.2-2.2V5.2C22.7 4 21.7 3 20.5 3z"/><path d="M12 14c-.3 0-3.5-2.3-3.5-4.7 0-1.3.9-2.3 2.2-2.3.7 0 1.3.3 1.7.8.4-.5 1-.8 1.7-.8 1.2 0 2.2 1 2.2 2.3C15.5 11.7 12.2 14 12 14z"/></svg>`,
  'moment-flower': `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="{color}" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M12 7.2c-1.6-2.6-4.3-2.8-5.5-1.3-1.3 1.5-.5 4 2 5.3"/><path d="M12 7.2c1.6-2.6 4.3-2.8 5.5-1.3 1.3 1.5.5 4-2 5.3"/><path d="M12 12c-2.7-1.5-5-.5-5.4 1.3-.4 1.8 1.6 3.7 4.2 3.5"/><path d="M12 12c2.7-1.5 5-.5 5.4 1.3.4 1.8-1.6 3.7-4.2 3.5"/><path d="M12 12v9.5"/><path d="M11.5 12.2c.4.5.5.6.5.6"/></svg>`,
  'user-doodle': `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="{color}" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M12 3.5c-2.5 0-4.5 2-4.5 4.5s2 4.5 4.5 4.5 4.5-2 4.5-4.5-2-4.5-4.5-4.5z"/><path d="M3.5 21c1-4 4-6.5 8.5-6.5s7.5 2.5 8.5 6.5"/></svg>`
}

async function exportIcon(iconName, color, outputPath) {
  const svgTemplate = ICONS[iconName]
  if (!svgTemplate) {
    throw new Error(`Icon "${iconName}" not found in ICONS map`)
  }
  const svg = svgTemplate.replace(/\{color\}/g, color)
  const buffer = Buffer.from(svg, 'utf-8')

  await sharp(buffer, { density: 300 })
    .resize(SIZE, SIZE, { fit: 'contain', background: { r: 0, g: 0, b: 0, alpha: 0 } })
    .png()
    .toFile(outputPath)

  const stat = fs.statSync(outputPath)
  console.log(`  ✓ ${path.relative(process.cwd(), outputPath)} (${(stat.size / 1024).toFixed(1)} KB)`)
}

async function main() {
  if (!fs.existsSync(OUTPUT_DIR)) {
    fs.mkdirSync(OUTPUT_DIR, { recursive: true })
  }

  console.log(`\n🎨 导出 TabBar 手绘图标 (${SIZE}×${SIZE})\n`)

  for (const tab of TABS) {
    console.log(`【${tab.name}】(${tab.icon})`)
    await exportIcon(tab.icon, COLORS.normal, path.join(OUTPUT_DIR, `${tab.name}.png`))
    await exportIcon(tab.icon, COLORS.active, path.join(OUTPUT_DIR, `${tab.name}-active.png`))
  }

  console.log(`\n✅ 完成！共导出 ${TABS.length * 2} 张 PNG 到 ${path.relative(process.cwd(), OUTPUT_DIR)}\n`)
}

main().catch(err => {
  console.error('❌ 导出失败:', err.message)
  process.exit(1)
})
