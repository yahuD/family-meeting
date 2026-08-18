/**
 * 分享 API
 */
import { get } from './request'

/**
 * 查询分享状态和剩余对话次数
 * @returns {Promise} — resolve: { sharedToday, rewardCount, dailyLimit, effectiveLimit, todayUsed, remaining }
 */
export function getShareStatus() {
  return get('/api/v1/shares/status')
}

export default { getShareStatus }
