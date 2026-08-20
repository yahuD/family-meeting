// 公众号合作归因：捕获小程序码 scene / 图文卡片 ref，统一落到本地 storage
// 归一化规则与后端一致：仅字母数字/短横线/下划线，长度 1-32
const CODE_PATTERN = /^[A-Za-z0-9_-]{1,32}$/
const KEY = 'source_channel'

/**
 * 捕获归因来源码并持久化。
 * App.onLaunch(options) 的 query 是嵌套对象；Page.onLoad(options) 是扁平对象，两种都兼容。
 * scene（小程序码）优先，ref（图文卡片）兜底。
 */
export function captureSourceChannel(options) {
  if (!options) return
  const q = options.query || options
  let code = null
  if (q.scene && CODE_PATTERN.test(q.scene)) code = q.scene
  else if (q.ref && CODE_PATTERN.test(q.ref)) code = q.ref
  if (code) uni.setStorageSync(KEY, code)
}

/** 读取当前归因来源码（可能为空串） */
export function getSourceChannel() {
  try {
    return uni.getStorageSync(KEY) || ''
  } catch (_) {
    return ''
  }
}
