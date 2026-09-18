import { get, post } from './request'

const BASE = '/api/v1/scenarios/micro-actions'

/** 今日行动 + 昨日待回一下（失败静默，行动卡整体隐藏即可） */
export function getPendingActions() {
  return get(`${BASE}/pending`, {}, { silent: true })
}

/**
 * 提交"试过了吗"。
 * 40901=已反馈过（静默，调用方刷新列表即可）
 */
export function checkinAction(id, { status, reaction, note }) {
  const body = { status }
  if (reaction) body.reaction = reaction
  if (note) body.note = note
  return post(`${BASE}/${id}/checkin`, body, { silent: true })
}

/** 最近 N 天行为轨迹（days ∈ {3,7}） */
export function getActionTrajectory(days = 7) {
  return get(`${BASE}/trajectory`, { days }, { silent: true })
}
