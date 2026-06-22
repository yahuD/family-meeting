import { get, put } from './request'

export function getConversations(params) {
  return get('/v1/conversations/admin/list', params)
}

export function getConversationDetail(id) {
  return get(`/v1/conversations/admin/${id}`)
}

export function getConversationMessages(conversationId) {
  return get(`/v1/conversations/admin/${conversationId}/messages`)
}

export function getDailyLimit() {
  return get('/v1/chat/admin/daily-limit')
}

export function setDailyLimit(dailyLimit) {
  return put('/v1/chat/admin/daily-limit', { dailyLimit })
}
