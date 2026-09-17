/**
 * AI 对话 API
 */
import { get, post, del } from './request'
import { useUserStore } from '@/store/user'

const BASE_URL = import.meta.env.VITE_BASE_URL || 'https://fm.demo-dev.cn'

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
          childContext: data.childContext,
          childAge: data.childAge,
          scenarioId: data.scenarioId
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

/**
 * 流式发送消息获取 AI 回复。
 * 使用 enableChunked 逐块接收 JSONL 格式的流式响应。
 *
 * @param {Object} data - { message, conversationId, childContext }
 * @param {Object} callbacks - { onPreInsights, onInsights, onText, onDone, onError }
 * @returns {Object} { abort() } 用于取消请求
 */
export function sendMessageStream(data, callbacks) {
  const userStore = useUserStore()
  const { onPreInsights, onInsights, onText, onDone, onError, onHeartbeat } = callbacks

  const conversationId = (data.conversationId && !String(data.conversationId).startsWith('conv-'))
    ? data.conversationId
    : undefined

  // JSONL 行缓冲区：chunk 边界不一定对齐行尾
  let lineBuffer = ''
  let aborted = false

  const requestTask = uni.request({
    url: `${BASE_URL}/api/v1/chat/stream`,
    method: 'POST',
    data: {
      message: data.message,
      conversationId,
      childContext: data.childContext,
      childAge: data.childAge,
      scenarioId: data.scenarioId
    },
    header: {
      'Content-Type': 'application/json',
      'Authorization': userStore.token ? `Bearer ${userStore.token}` : ''
    },
    enableChunked: true,
    responseType: 'text',
    timeout: 120000,
    success: (res) => {
      // 流完成后 success 也会触发，此时所有 chunk 已处理完毕
    },
    fail: (err) => {
      if (!aborted && onError) {
        onError(err)
      }
    }
  })

  // 注册 chunk 接收回调
  if (requestTask && requestTask.onChunkReceived) {
    requestTask.onChunkReceived((res) => {
      if (aborted) return
      try {
        let text = ''
        if (typeof res.data === 'string') {
          text = res.data
        } else if (res.data instanceof ArrayBuffer) {
          const uint8 = new Uint8Array(res.data)
          // 优先尝试原生 TextDecoder（基础库 2.0+ 支持）
          if (typeof TextDecoder !== 'undefined') {
            text = new TextDecoder('utf-8').decode(uint8)
          } else {
            // 降级：手动 UTF-8 → 字符串
            text = utf8Decode(uint8)
          }
        } else {
          return
        }

        lineBuffer += text

        // 按 \n 分割行，最后一段可能是不完整的行
        const lines = lineBuffer.split('\n')
        lineBuffer = lines.pop() || ''

        for (const line of lines) {
          if (!line.trim()) continue
          try {
            const msg = JSON.parse(line)

            switch (msg.type) {
              case 'pre_insights':
                if (onPreInsights) onPreInsights(msg.sections || [])
                break
              case 'insights':
                if (onInsights) onInsights(msg.data)
                break
              case 'text':
                if (onText) onText(msg.content)
                break
              case 'done':
                if (onDone) onDone(msg)
                break
              case 'heartbeat':
                if (onHeartbeat) onHeartbeat()
                break
              case 'error':
                aborted = true
                if (requestTask && requestTask.abort) requestTask.abort()
                const err = new Error(msg.msg || '内容含违规信息')
                err.code = msg.code || 0
                if (onError) onError(err)
                return
            }
          } catch (e) {
            // 非 JSON 行，跳过
          }
        }
      } catch (e) {
        // 解析异常，忽略单条数据
      }
    })
  } else {
    // 降级：环境不支持 enableChunked，使用非流式接口
    sendMessage(data).then((result) => {
      if (onInsights && result.insights) {
        onInsights(result.insights)
      }
      if (onText && result.content) {
        onText(result.content)
      }
      if (onDone) {
        onDone({
          type: 'done',
          conversationId: result.conversationId,
          messageId: result.messageId,
          insights: result.insights || null
        })
      }
    }).catch((err) => {
      if (onError) onError(err)
    })
  }

  return {
    abort() {
      aborted = true
      if (requestTask && requestTask.abort) {
        requestTask.abort()
      }
    }
  }
}

/**
 * 手动 UTF-8 解码（无 TextDecoder 时的降级方案）
 */
function utf8Decode(uint8) {
  let str = ''
  let i = 0
  while (i < uint8.length) {
    const b = uint8[i]
    let codePoint
    let bytes
    if (b < 0x80) {
      codePoint = b
      bytes = 1
    } else if (b < 0xE0) {
      codePoint = ((b & 0x1F) << 6) | (uint8[i + 1] & 0x3F)
      bytes = 2
    } else if (b < 0xF0) {
      codePoint = ((b & 0x0F) << 12) | ((uint8[i + 1] & 0x3F) << 6) | (uint8[i + 2] & 0x3F)
      bytes = 3
    } else {
      codePoint = ((b & 0x07) << 18) | ((uint8[i + 1] & 0x3F) << 12) | ((uint8[i + 2] & 0x3F) << 6) | (uint8[i + 3] & 0x3F)
      bytes = 4
    }
    if (codePoint > 0xFFFF) {
      str += String.fromCharCode(0xD800 + ((codePoint - 0x10000) >> 10))
      str += String.fromCharCode(0xDC00 + ((codePoint - 0x10000) & 0x3FF))
    } else {
      str += String.fromCharCode(codePoint)
    }
    i += bytes
  }
  return str
}

/**
 * 提交消息反馈 (PRD P0-1)
 * @param {number} messageId
 * @param {string} feedback - 'positive' | 'negative'
 * @param {string} reason - 差评原因（可选）
 */
export function submitFeedback(messageId, feedback, reason) {
  return post('/api/v1/chat/feedback', { messageId, feedback, reason })
}

/**
 * 取消消息反馈 (PRD P0-1)
 * @param {number} messageId
 */
export function deleteFeedback(messageId) {
  return del('/api/v1/chat/feedback', { messageId })
}

// ── 成长周报 (PRD P1-1) ──
export function getCurrentReport(weekStart) {
  const params = weekStart ? { weekStart } : {}
  return get('/api/v1/weekly-report/current', params)
}

export function generateReport(weekStart) {
  const data = weekStart ? { weekStart } : {}
  return post('/api/v1/weekly-report/generate', data)
}

export function getReportHistory(page, pageSize) {
  return get('/api/v1/weekly-report/history', { page, pageSize })
}

export default { sendMessage, sendMessageStream, submitFeedback, deleteFeedback, getCurrentReport, generateReport, getReportHistory }
