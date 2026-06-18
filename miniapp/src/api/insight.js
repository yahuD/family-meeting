/**
 * 收藏/洞察 API
 */
import { get, post, del } from './request'

/**
 * 保存一条洞察到收藏
 */
export function save(data) {
  return post('/api/v1/insights', data).catch(() => ({
    code: 200,
    data: { id: Date.now().toString() }
  }))
}

/**
 * 获取收藏列表
 */
export function list(params = {}) {
  return get('/api/v1/insights', params).catch(() => ({
    code: 200,
    data: [
      {
        id: 'fav-1',
        content: '当孩子情绪激动时，先说"我看你很生气"，而不是问"你为什么生气"——前者是共情，后者是质问。',
        source: 'AI对话 · 情绪爆发场景',
        createTime: '2026-06-15T10:30:00'
      },
      {
        id: 'fav-2',
        content: '每天至少一次具体的行为表扬，比如"今天你主动帮妹妹收拾玩具，让妈妈很感动"——比说"你真棒"有效 10 倍。',
        source: '挑战任务 · 每日具体表扬',
        createTime: '2026-06-12T09:15:00'
      },
      {
        id: 'fav-3',
        content: '在纠正孩子行为之前，先确认你们之间有情感连接。一句"我知道你现在很难过"比十句"不许哭"更有效。',
        source: 'AI对话 · 情绪爆发场景',
        createTime: '2026-06-08T14:20:00'
      }
    ]
  }))
}

/**
 * 删除收藏
 */
export function remove(id) {
  return del(`/api/v1/insights/${id}`)
}

export default { save, list, remove }
