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
 * 风格预言家：基于四型得分 + 孩子年龄/名字/性别预测未来挑战
 */
export function getStyleOracle(childAge, childName, childGender) {
  return get('/api/v1/assessments/oracle', { childAge, childName, childGender })
}

export default { submitAssessment, getLatestAssessment, getStyleOracle }
