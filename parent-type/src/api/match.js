import { get, post } from './request'

const BASE = '/api/v1/match'

/** 生成匹配邀请码 */
export function generateMatchCode() {
  return post(`${BASE}/invite-code`)
}

/** 通过邀请码获取匹配信息 */
export function getMatchByCode(code) {
  return get(`${BASE}/invite/${code}`)
}

/** 获取匹配报告 */
export function getMatchReport(matchId) {
  if (!matchId) {
    return Promise.resolve(null)
  }
  return get(`${BASE}/report/${matchId}`)
}

/** 获取当前用户的匹配状态（服务端唯一真相来源） */
export function getMyMatchStatus() {
  return get(`${BASE}/my-status`)
}

/** 绑定已有伴侣（已测评用户跳过评估直接匹配） */
export function bindMatch(code) {
  return post(`${BASE}/bind/${code}`)
}

/** 双人剧场：同一场景预测伴侣选择 */
export function getDuetScenario(scenarioId, userChoice, choiceText, sceneTitle, sceneDescription, sceneOptions) {
  return post(`${BASE}/duet-scenario`, { scenarioId, userChoice, choiceText, sceneTitle, sceneDescription, sceneOptions })
}

/** 单人侧写伴侣：凭印象 5 题预测 */
export function predictPartner(answers) {
  return post(`${BASE}/predict-partner`, { answers })
}

/** 确认侧写预测，激活正式匹配 */
export function confirmPrediction(code, corrections) {
  return post(`${BASE}/confirm-prediction`, { code, corrections })
}
