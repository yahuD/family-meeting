import { get, put } from './request'

/**
 * 获取 AI 对话开关状态（含 configId）
 */
export function getAiChatSwitch() {
  return get('/v1/app/admin/ai-chat-switch')
}

/**
 * 更新 AI 对话开关
 */
export function updateAiChatSwitch(data) {
  return put('/v1/app/admin/ai-chat-switch', data)
}

export default { getAiChatSwitch, updateAiChatSwitch }
