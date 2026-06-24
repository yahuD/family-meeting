/**
 * AI 对话 API — 场景提示词、流式对话
 */
import { get, post } from './request'
import { useUserStore } from '@/store/user'

const BASE_URL = 'https://fm.demo-dev.cn'

/**
 * 获取场景提示词列表
 */
export function getPrompts() {
  return get('/api/v1/chat/prompts')
}

/**
 * 发送消息获取 AI 回复（非流式，客户端模拟打字效果）
 *
 * @param {Object} data - { message, conversationId, childContext }
 * @param {Function} onToken - 接收到文本 chunk 时的回调
 * @param {Function} onDone - 结束时回调（携带 conversationId）
 * @param {Function} onError - 错误回调
 */
export async function streamChat(data, onToken, onDone, onError) {
  const userStore = useUserStore()

  // 确保已登录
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
            try {
              resData = JSON.parse(resData)
            } catch (e) {
              console.error('[ChatAPI] JSON 解析失败:', resData?.substring(0, 200))
              onError(new Error('JSON 解析失败'))
              reject(new Error('JSON 解析失败'))
              return
            }
          }

          // 401/403 认证失效
          if (res.statusCode === 401 || res.statusCode === 403 ||
              (resData && (resData.code === 401 || resData.code === 403))) {
            reject({ authExpired: true })
            return
          }

          // 429 限流
          if (res.statusCode === 429 || (resData && resData.code === 429)) {
            const msg = resData?.msg || '当日对话超出最大次数，请明日再使用'
            uni.showToast({ title: msg, icon: 'none', duration: 3000 })
            onError(new Error(msg))
            reject(new Error(msg))
            return
          }

          // 业务错误码
          if (resData && resData.code !== undefined && resData.code !== 200) {
            const errMsg = resData.msg || `服务器错误 (${resData.code})`
            uni.showToast({ title: errMsg, icon: 'none', duration: 2500 })
            onError(new Error(errMsg))
            reject(new Error(errMsg))
            return
          }

          // HTTP 200 且业务码 200
          if (res.statusCode === 200 && resData) {
            const payload = resData.data || resData
            const content = payload.content || ''
            const convId = payload.conversationId
            const msgId = payload.messageId

            if (!content) {
              console.warn('[ChatAPI] 返回内容为空')
            }

            simulateTyping(content, onToken, () => {
              onDone({ conversationId: convId, messageId: msgId })
            })
            resolve()
          } else {
            onError(new Error(`HTTP ${res.statusCode}`))
            reject(new Error(`HTTP ${res.statusCode}`))
          }
        },
        fail: (err) => {
          uni.showToast({ title: '网络请求失败，请检查连接', icon: 'none' })
          onError(err)
          reject(err)
        }
      })
    })
  }

  try {
    await doSend()
  } catch (err) {
    if (err && err.authExpired) {
      // token 失效，重新登录后重试一次
      try {
        await userStore.login(true)
      } catch (loginErr) {
        uni.showToast({ title: '登录过期，请重新打开小程序', icon: 'none' })
        onError(new Error('认证失效'))
        return
      }
      try {
        await doSend()
      } catch (retryErr) {
        if (retryErr && retryErr.authExpired) {
          uni.showToast({ title: '登录过期，请重新打开小程序', icon: 'none' })
        }
        // retryErr 已在 doSend 中通过 onError 处理
      }
    }
    // 其他错误已在 doSend 中通过 onError 处理，这里静默
  }
}

/**
 * 客户端模拟打字效果
 */
function simulateTyping(fullText, onToken, onDone) {
  if (!fullText || fullText.length === 0) {
    onDone()
    return
  }

  let index = 0
  const timer = setInterval(() => {
    if (index < fullText.length) {
      const chunkSize = Math.floor(Math.random() * 3) + 1
      const chunk = fullText.substring(index, index + chunkSize)
      index += chunkSize
      onToken(chunk)
    } else {
      clearInterval(timer)
      onDone()
    }
  }, 30)
}

export default { getPrompts, streamChat }
