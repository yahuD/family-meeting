/**
 * AI 对话 API
 */
import { get } from './request'
import { useUserStore } from '@/store/user'

const BASE_URL = 'https://fm.demo-dev.cn'

/**
 * 获取场景提示词列表
 */
export function getPrompts() {
  return get('/api/v1/chat/prompts')
}

/**
 * 发送消息获取 AI 回复
 * @returns {Promise<{content, conversationId, messageId, insights}>}
 */
export async function sendMessage(data) {
  const userStore = useUserStore()
  await userStore.ensureLogin()

  const conversationId = (data.conversationId && !String(data.conversationId).startsWith('conv-'))
    ? data.conversationId
    : undefined

  const doSend = () => {
    return new Promise((resolve, reject) => {
      uni.request({
        url: `${BASE_URL}/api/v1/chat/send`,
        method: 'POST',
        data: {
          message: data.message,
          conversationId,
          childContext: data.childContext
        },
        header: {
          'Content-Type': 'application/json',
          'Authorization': userStore.token ? `Bearer ${userStore.token}` : ''
        },
        dataType: 'json',
        timeout: 60000,
        success: (res) => {
          let resData = res.data
          if (typeof resData === 'string') {
            try { resData = JSON.parse(resData) } catch (e) {
              reject(new Error('JSON 解析失败'))
              return
            }
          }

          if (res.statusCode === 401 || res.statusCode === 403 ||
              (resData && (resData.code === 401 || resData.code === 403))) {
            reject({ authExpired: true })
            return
          }

          if (res.statusCode === 429 || (resData && resData.code === 429)) {
            const msg = resData?.msg || '当日对话超出最大次数，请明日再使用'
            uni.showToast({ title: msg, icon: 'none', duration: 3000 })
            reject(new Error(msg))
            return
          }

          if (resData && resData.code !== undefined && resData.code !== 200) {
            const errMsg = resData.msg || `服务器错误 (${resData.code})`
            uni.showToast({ title: errMsg, icon: 'none', duration: 2500 })
            reject(new Error(errMsg))
            return
          }

          if (res.statusCode === 200 && resData) {
            const payload = resData.data || resData
            resolve({
              content: payload.content || '',
              conversationId: payload.conversationId,
              messageId: payload.messageId,
              insights: payload.insights || null
            })
          } else {
            reject(new Error(`HTTP ${res.statusCode}`))
          }
        },
        fail: (err) => {
          uni.showToast({ title: '网络请求失败，请检查连接', icon: 'none' })
          reject(err)
        }
      })
    })
  }

  try {
    return await doSend()
  } catch (err) {
    if (err && err.authExpired) {
      try { await userStore.login(true) } catch (e) {
        uni.showToast({ title: '登录过期，请重新打开小程序', icon: 'none' })
        throw new Error('认证失效')
      }
      return await doSend()
    }
    throw err
  }
}

export default { getPrompts, sendMessage }
