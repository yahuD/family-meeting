import request from './request'

/**
 * 管理端：收藏洞察列表（分页，可按用户筛选）
 */
export function getInsightList(params) {
  return request.get('/v1/insights/admin/list', { params })
}
