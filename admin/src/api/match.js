import request from './request'

/**
 * 管理端：匹配对列表（支持风格/状态筛选）
 */
export function getMatchList(params) {
  return request.get('/v1/match/admin/list', { params })
}

/**
 * 管理端：匹配统计（总数 + 状态 + 风格组合分布）
 */
export function getMatchStats() {
  return request.get('/v1/match/admin/stats')
}
