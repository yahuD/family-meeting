import { get, put, del } from './request'

// ── 微信小程序用户（管理端）──
export function getWechatUsers(params) {
  return get('/v1/profile/admin/users', params)
}

export function getWechatUserChildren(userId) {
  return get(`/v1/profile/admin/users/${userId}/children`)
}

export function getUserConversations(userId, params) {
  return get(`/v1/conversations/admin/by-user/${userId}`, params)
}

// ── 分享管理 ──
export function getShareConfig() {
  return get('/v1/shares/admin/config')
}

export function updateShareConfig(data) {
  return put('/v1/shares/admin/config', data)
}

// ── 数据清理 ──
export function clearUserData(userId) {
  return del(`/v1/profile/admin/users/${userId}/data`)
}

// ── 疑似审核标记 ──
export function markWxReview(userId, flag) {
  return put(`/v1/profile/admin/users/${userId}/wx-review`, { flag })
}
