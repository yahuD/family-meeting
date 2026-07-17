/**
 * 育儿风格测评 API（管理端）
 */
import { get } from './request'

// 指定用户最新测评结果 + 累计测评次数
export function getUserLatestAssessment(userId) {
  return get(`/v1/assessments/admin/latest/${userId}`)
}

// 批量查询多用户最新主导风格（用户列表页风格列）
export function getUserStyles(userIds) {
  return get('/v1/assessments/admin/styles', { userIds: userIds.join(',') })
}
