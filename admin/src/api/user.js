import { get } from './request'

export function getUsers(params) {
  return get('/system/user/list', params, { baseURL: '' })
}

export function getUserDetail(id) {
  return get(`/system/user/${id}`, {}, { baseURL: '' })
}

export function getChildren(userId) {
  return get(`/v1/users/${userId}/children`)
}

export function getUserConversations(userId, params) {
  return get(`/v1/users/${userId}/conversations`, params)
}

export function getUserChallenges(userId, params) {
  return get(`/v1/users/${userId}/challenges`, params)
}
