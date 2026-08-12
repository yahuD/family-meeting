/**
 * 育儿风格探索 API
 */
import { get, post } from './request'

/**
 * 提交测评
 */
export function submitAssessment(data) {
  return post('/api/v1/assessments', data)
}

/**
 * 获取最新测评结果（未测过 data 为 null）
 */
export function getLatestAssessment() {
  return get('/api/v1/assessments/latest')
}

/**
 * 风格预言家：基于四型得分 + 孩子年龄预测未来挑战
 */
export function getStyleOracle(childAge) {
  return get('/api/v1/assessments/oracle', { childAge })
}

export default { submitAssessment, getLatestAssessment, getStyleOracle }
