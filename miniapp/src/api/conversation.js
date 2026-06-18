/**
 * 对话管理 API
 */
import { get, post, put, del } from './request'

/**
 * 获取对话列表
 */
export function getList(params = {}) {
  return get('/api/v1/conversations', params).catch(() => ({
    code: 200,
    data: []
  }))
}

/**
 * 获取对话详情（含消息历史）
 */
export function getDetail(id) {
  return get(`/api/v1/conversations/${id}`).catch(() => ({
    code: 200,
    data: null
  }))
}

/**
 * 删除对话
 */
export function deleteConv(id) {
  return del(`/api/v1/conversations/${id}`)
}

/**
 * 更新对话标题
 */
export function updateTitle(id, title) {
  return put(`/api/v1/conversations/${id}`, { title })
}

export default { getList, getDetail, deleteConv, updateTitle }
