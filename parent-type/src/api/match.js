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
  return get(`${BASE}/report/${matchId}`)
}
