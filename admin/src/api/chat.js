import { get } from './request'

export function getConversations(params) {
  return get('/v1/chats/conversations', params)
}

export function getConversationDetail(id) {
  return get(`/v1/chats/conversations/${id}`)
}

export function getChatMessages(conversationId) {
  return get(`/v1/chats/conversations/${conversationId}/messages`)
}

export function getChatStats() {
  return get('/v1/chats/stats')
}
