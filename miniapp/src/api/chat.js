/**
 * AI 对话 API — 场景提示词、流式对话
 */
import { get, post } from './request'

const BASE_URL = 'http://localhost:8080'

/**
 * 获取存储的 token（与 request.js 保持一致）
 */
function getToken() {
  try {
    const userStore = uni.getStorageSync('user-store')
    if (userStore) {
      const parsed = JSON.parse(userStore)
      return parsed.token || ''
    }
  } catch (e) {
    // ignore
  }
  return ''
}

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
export function streamChat(data, onToken, onDone, onError) {
  const token = getToken()

  const conversationId = (data.conversationId && !String(data.conversationId).startsWith('conv-'))
    ? data.conversationId
    : undefined

  console.log('[ChatAPI] 发起请求:', { message: data.message?.substring(0, 30), conversationId, hasChild: !!data.childContext })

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
      'Authorization': token ? `Bearer ${token}` : ''
    },
    dataType: 'json',
    success: (res) => {
      console.log('[ChatAPI] 收到响应:', { statusCode: res.statusCode, dataType: typeof res.data, hasData: !!res.data })

      // res.data 可能是字符串（需解析）或对象（已解析）
      let resData = res.data
      if (typeof resData === 'string') {
        try {
          resData = JSON.parse(resData)
          console.log('[ChatAPI] 手动解析 JSON 成功')
        } catch (e) {
          console.error('[ChatAPI] JSON 解析失败:', resData?.substring(0, 200))
          uni.showToast({ title: '数据解析失败，请重试', icon: 'none' })
          onError(new Error('JSON 解析失败'))
          return
        }
      }

      // 429 限流
      if (res.statusCode === 429 || (resData && resData.code === 429)) {
        const msg = resData?.msg || '当日对话超出最大次数，请明日再使用'
        console.log('[ChatAPI] 触发限流:', msg)
        uni.showToast({ title: msg, icon: 'none', duration: 3000 })
        onError(new Error(msg))
        return
      }

      // 业务错误码
      if (resData && resData.code !== undefined && resData.code !== 200) {
        const errMsg = resData.msg || `服务器错误 (${resData.code})`
        console.error('[ChatAPI] 业务错误:', resData.code, errMsg)
        uni.showToast({ title: errMsg, icon: 'none', duration: 2500 })
        onError(new Error(errMsg))
        return
      }

      // HTTP 200 且业务码 200
      if (res.statusCode === 200 && resData) {
        const payload = resData.data || resData
        const content = payload.content || ''
        const convId = payload.conversationId
        const msgId = payload.messageId

        console.log('[ChatAPI] 内容提取:', { contentLen: content.length, convId, msgId })

        if (!content) {
          console.warn('[ChatAPI] 返回内容为空，payload:', JSON.stringify(payload).substring(0, 200))
        }

        simulateTyping(content, onToken, () => {
          console.log('[ChatAPI] 打字效果完成')
          onDone({ conversationId: convId, messageId: msgId })
        })
      } else {
        const errDetail = `HTTP ${res.statusCode}`
        console.error('[ChatAPI] 响应异常:', errDetail)
        uni.showToast({ title: '服务器响应异常，请重试', icon: 'none' })
        onError(new Error(errDetail))
      }
    },
    fail: (err) => {
      console.error('[ChatAPI] 网络请求失败:', JSON.stringify(err))
      uni.showToast({ title: '网络请求失败，请检查连接', icon: 'none' })
      onError(err)
    }
  })
}

/**
 * 客户端模拟打字效果
 */
function simulateTyping(fullText, onToken, onDone) {
  if (!fullText || fullText.length === 0) {
    console.warn('[ChatAPI] simulateTyping: 文本为空')
    onDone()
    return
  }

  console.log('[ChatAPI] simulateTyping: 开始打字, 长度=' + fullText.length)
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
