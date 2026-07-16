/**
 * 轻量 Markdown → HTML 转换（与小程序 miniapp/src/utils/markdown-parser.js 渲染结果等价）
 * 支持：标题 H1-H6、粗体、斜体、无序列表、有序列表、段落
 */
export function mdToHtml(md) {
  if (!md) return ''

  let html = md

  // 标题（# ~ ######）
  html = html.replace(/^###### (.+)$/gm, '<h6>$1</h6>')
  html = html.replace(/^##### (.+)$/gm, '<h5>$1</h5>')
  html = html.replace(/^#### (.+)$/gm, '<h4>$1</h4>')
  html = html.replace(/^### (.+)$/gm, '<h3>$1</h3>')
  html = html.replace(/^## (.+)$/gm, '<h2>$1</h2>')
  html = html.replace(/^# (.+)$/gm, '<h1>$1</h1>')

  // 粗体 + 斜体
  html = html.replace(/\*\*\*(.+?)\*\*\*/g, '<strong><em>$1</em></strong>')
  html = html.replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
  html = html.replace(/\*(.+?)\*/g, '<em>$1</em>')

  // 无序列表
  html = html.replace(/^[\-\*] (.+)$/gm, '<li>$1</li>')
  html = html.replace(/((?:<li>.*<\/li>\n?)+)/g, '<ul>$1</ul>')

  // 有序列表
  html = html.replace(/^\d+\. (.+)$/gm, '<li>$1</li>')

  // 分隔线
  html = html.replace(/^\-{3,}$/gm, '<hr>')

  // 段落：双换行分隔
  const blocks = html.split(/\n\n+/)
  html = blocks.map(block => {
    const trimmed = block.trim()
    if (!trimmed) return ''
    if (/^<(h[1-6]|ul|ol|hr|li)/.test(trimmed)) return trimmed
    return `<p>${trimmed.replace(/\n/g, '<br>')}</p>`
  }).join('\n')

  return html
}

/**
 * 解析 keywords JSON 数组字符串为标签数组
 * 如 '["#情绪管理","#学习习惯"]' → ["#情绪管理", "#学习习惯"]
 */
export function parseKeywords(keywords) {
  if (!keywords) return []
  try {
    return JSON.parse(keywords)
  } catch {
    // 兜底：按逗号拆分
    return keywords.replace(/[\[\]"]/g, '').split(',').filter(Boolean)
  }
}
