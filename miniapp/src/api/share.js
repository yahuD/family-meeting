/**
 * 分享 API
 */
import { get, post } from './request'

/**
 * 记录分享（每日最多记录一次）
 * @returns {Promise} — resolve: { sharedToday, rewardCount, dailyLimit, effectiveLimit, message }
 */
export function recordShare() {
  return post('/api/v1/shares/record')
}

/**
 * 查询分享状态和剩余对话次数
 * @returns {Promise} — resolve: { sharedToday, rewardCount, dailyLimit, effectiveLimit, todayUsed, remaining }
 */
export function getShareStatus() {
  return get('/api/v1/shares/status')
}

export default { recordShare, getShareStatus }
