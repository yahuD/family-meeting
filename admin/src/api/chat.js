import { get, put, post } from './request'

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

export function getMaxContextMessages() {
  return get('/v1/chat/admin/max-context-messages')
}

export function setMaxContextMessages(maxContextMessages) {
  return put('/v1/chat/admin/max-context-messages', { maxContextMessages })
}

export function getUserProfile(userId) {
  return get(`/v1/chat/admin/profile/${userId}`)
}

export function getChatFailures(userId) {
  return get(`/v1/chat/admin/failures/${userId}`)
}

/**
 * 下载系统提示词文件（带 auth token 触发浏览器下载）
 */
export async function downloadSystemPrompt() {
  const token = localStorage.getItem('admin_token')
  const res = await fetch('/api/v1/chat/admin/system-prompt/download', {
    headers: { Authorization: `Bearer ${token}` }
  })
  if (!res.ok) throw new Error('下载失败')
  const blob = await res.blob()
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = 'system-prompt.md'
  a.click()
  URL.revokeObjectURL(url)
}

/**
 * 上传系统提示词文件
 * @param {File} file - .md 文件对象
 */
export function uploadSystemPrompt(file) {
  const formData = new FormData()
  formData.append('file', file)
  return post('/v1/chat/admin/system-prompt/upload', formData)
}

/**
 * 批量获取消息反馈状态
 * @param {number[]} messageIds
 */
export function getAiConfig() {
  return get('/v1/chat/admin/ai-config')
}

export function setAiConfig(data) {
  return put('/v1/chat/admin/ai-config', data)
}

export function getFeedbackBatch(messageIds) {
  return get('/v1/chat/feedback/batch', { ids: messageIds.join(',') })
}
