import { get, post, put, del } from './request'

// ── 微信小程序用户（管理端）──
export function getWechatUsers(params) {
  return get('/v1/profile/admin/users', params)
}

export function getWechatUserChildren(userId) {
  return get(`/v1/profile/admin/users/${userId}/children`)
}

// ── 系统用户（若依框架）──
export function getUsers(params) {
  return get('/system/user/list', params)
}

export function getUserDetail(id) {
  return get(`/system/user/${id}`)
}

export function getChildren(userId) {
  return get(`/v1/users/${userId}/children`)
}

export function getUserConversations(userId, params) {
  return get(`/v1/conversations/admin/by-user/${userId}`, params)
}

export function getUserChallenges(userId, params) {
  return get(`/v1/challenges/admin/by-user/${userId}`, params)
}
