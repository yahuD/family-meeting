/**
 * 对话管理 API
 */
import { get } from './request'

/**
 * 获取对话列表
 * @returns {Promise} — resolve: { list, total, hasMore }
 */
export function getList(params = {}) {
  return get('/api/v1/conversations', params)
}

/**
 * 获取对话详情（含消息历史）
 * @returns {Promise} — resolve: { conversation, messages }
 */
export function getDetail(id) {
  return get(`/api/v1/conversations/${id}`)
}

export default { getList, getDetail }
