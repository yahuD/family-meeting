import request from './request'

/**
 * 管理端：获取用户场景训练统计
 */
export function getUserScenarioStats(userId) {
  return request.get(`/v1/scenarios/admin/stats/${userId}`)
}
