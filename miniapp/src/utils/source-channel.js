// 公众号合作归因：捕获小程序码 scene / 图文卡片 ref，统一落到本地 storage
// 归一化规则与后端一致：仅字母数字/短横线/下划线，长度 1-32
import { post } from '../api/request'

const CODE_PATTERN = /^[A-Za-z0-9_-]{1,32}$/
const KEY = 'source_channel'
const REPORTED_KEY = 'source_channel_reported'

/**
 * 捕获归因来源码并持久化。
 * App.onLaunch(options) 的 query 是嵌套对象；Page.onLoad(options) 是扁平对象，两种都兼容。
 * scene（小程序码）优先，ref（图文卡片）兜底。
 * 捕获到与本地不同的新码时，清除「已上报」标记，等待 reportPendingSourceChannel 补写归因。
 */
export function captureSourceChannel(options) {
  if (!options) return
  const q = options.query || options
  let code = null
  if (q.scene && CODE_PATTERN.test(q.scene)) code = q.scene
  else if (q.ref && CODE_PATTERN.test(q.ref)) code = q.ref
  if (code) {
    const prev = uni.getStorageSync(KEY) || ''
    if (prev !== code) {
      uni.setStorageSync(KEY, code)
      // 新来源码：重置已上报标记，等待上报补写归因
      uni.setStorageSync(REPORTED_KEY, '')
    }
  }
}

/** 读取当前归因来源码（可能为空串） */
export function getSourceChannel() {
  try {
    return uni.getStorageSync(KEY) || ''
  } catch (_) {
    return ''
  }
}

/**
 * 上报归因补写（已登录用户扫码场景，登录未触发时的缺口）。
 * 幂等：已上报过的码跳过；失败静默，下次捕获新码时重试。
 * request.js 的 post 会自动 ensureLogin——未登录先登录（登录本身已携带归因，双保险）。
 */
export async function reportPendingSourceChannel() {
  try {
    const code = getSourceChannel()
    if (!code) return
    const reported = uni.getStorageSync(REPORTED_KEY) || ''
    if (code === reported) return
    await post('/api/v1/partners/attribution', { sourceChannel: code })
    uni.setStorageSync(REPORTED_KEY, code)
  } catch (e) {
    console.warn('[归因] 上报失败（静默，下次重试）:', e && e.message)
  }
}
