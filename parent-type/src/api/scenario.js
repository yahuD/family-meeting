import { get, post } from './request'

const BASE = '/api/v1/scenarios'

/** 获取今日场景 */
export function getTodaysScene(childAge, excludeIds) {
  const params = {}
  if (childAge) params.childAge = childAge
  if (excludeIds && excludeIds.length > 0) params.exclude = excludeIds.join(',')
  return get(`${BASE}/today`, params)
}

/** 提交场景选择 */
export function submitChoice(scenarioId, choiceIndex, childAge) {
  return post(`${BASE}/${scenarioId}/choice`, { choiceIndex, childAge })
}

/** 获取 AI 反馈 */
export function getFeedback(scenarioId, recordId) {
  return get(`${BASE}/${scenarioId}/feedback`, { recordId })
}

/** 收藏策略 */
export function collectStrategy(scenarioRecordId, strategyTitle, strategyContent, category) {
  return post(`${BASE}/collect`, { scenarioRecordId, strategyTitle, strategyContent, category })
}

/** 获取收藏列表 */
export function getCollections(params = {}) {
  return get(`${BASE}/collections`, params)
}

/** 标记/取消标记策略已尝试（tried=false 为取消标记） */
export function markStrategyTried(collectionId, tried = true) {
  return post(`${BASE}/collections/${collectionId}/tried?tried=${tried}`)
}

/** 获取每周训练统计 */
export function getWeeklySummary() {
  return get(`${BASE}/weekly-summary`)
}

/** 风格穿越：换种风格看平行宇宙 */
export function getWhatIf(scenarioId, alternativeOption) {
  return post(`${BASE}/${scenarioId}/what-if`, { alternativeOption })
}

/** 换个视角：同一选择用不同理论视角解读 */
export function getPerspective(scenarioId, perspective) {
  return post(`${BASE}/${scenarioId}/perspective`, { perspective })
}

/** 获取历史场景记录列表（供风格穿越选择） */
export function getScenarioHistory(params = {}) {
  return get(`${BASE}/history`, params)
}
