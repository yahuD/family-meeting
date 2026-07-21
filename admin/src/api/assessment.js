/**
 * 育儿风格测评 API（管理端 + 小程序端）
 */
import { get, post } from './request'

// ==================== 管理端 ====================

// 指定用户最新测评结果 + 累计测评次数
export function getUserLatestAssessment(userId) {
  return get(`/v1/assessments/admin/latest/${userId}`)
}

// 批量查询多用户最新主导风格（用户列表页风格列）
export function getUserStyles(userIds) {
  return get('/v1/assessments/admin/styles', { userIds: userIds.join(',') })
}

// 测评总览列表（每用户最新一条，支持风格/来源筛选）
export function getAssessmentList(params) {
  return get('/v1/assessments/admin/list', params)
}

// 风格分布统计
export function getAssessmentStats() {
  return get('/v1/assessments/admin/stats')
}

// ==================== 小程序端 ====================

// 提交测评
export function submitAssessment(data) {
  return post('/v1/assessments', data)
}

// 获取当前用户最新测评结果
export function getLatestAssessment(type = 'parenting_style') {
  return get('/v1/assessments/latest', { type })
}
