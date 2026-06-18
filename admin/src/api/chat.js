import { get } from './request'

export function getConversations(params) {
  return get('/v1/conversations/admin/list', params)
}

export function getConversationDetail(id) {
  return get(`/v1/conversations/admin/${id}`)
}

export function getConversationMessages(conversationId) {
  return get(`/v1/conversations/admin/${conversationId}/messages`)
}
