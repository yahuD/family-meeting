import { get, post } from './request'

/**
 * 提交种子用户申请
 * @param {string} note 申请理由（非必填）
 */
export function applySeed(note) {
  return post('/api/v1/profile/seed/apply', { note })
}

/**
 * 查询种子用户申请状态
 */
export function getSeedStatus() {
  return get('/api/v1/profile/seed/status')
}

export default { applySeed, getSeedStatus }
