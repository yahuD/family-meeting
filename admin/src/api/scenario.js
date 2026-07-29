import request from './request'

/**
 * 管理端：获取用户场景训练统计
 */
export function getUserScenarioStats(userId) {
  return request.get(`/v1/scenarios/admin/stats/${userId}`)
}

/**
 * 管理端：场景训练记录列表
 */
export function getScenarioRecords(params) {
  return request.get('/v1/scenarios/admin/records', { params })
}

/**
 * 管理端：策略收藏列表
 */
export function getStrategyCollections() {
  return request.get('/v1/scenarios/admin/collections')
}

/**
 * 管理端：父母型格全局统计
 */
export function getOverview() {
  return request.get('/v1/scenarios/admin/overview')
}
