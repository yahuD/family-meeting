/**
 * 挑战 (Moment) API
 */
import { get, post, del } from './request'

/**
 * 获取挑战模板列表
 */
export function getTemplates() {
  return get('/api/v1/challenges/templates')
}

/**
 * 获取当前进行的挑战
 */
export function getCurrent() {
  return get('/api/v1/challenges/current')
}

/**
 * 参与/切换挑战
 */
export function enroll(templateId) {
  return post('/api/v1/challenges/enroll', { templateId })
}

/**
 * 每日打卡
 */
export function checkin(data) {
  return post('/api/v1/challenges/checkin', data)
}

/**
 * 获取挑战历史
 */
export function getHistory() {
  return get('/api/v1/challenges/history')
}

/**
 * 生成 AI 周度回顾
 */
export function generateReview(challengeId) {
  return post(`/api/v1/challenges/${challengeId}/review`)
}

export default { getTemplates, getCurrent, enroll, checkin, getHistory, generateReview }
