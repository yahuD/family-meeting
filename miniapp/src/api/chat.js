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
  return get('/api/v1/chat/prompts').catch(() => {
    // Mock 数据
    return {
      code: 200,
      data: [
        { id: 1, title: '孩子不听话', emoji: '😤', desc: '说了很多遍还是不改' },
        { id: 2, title: '情绪爆发', emoji: '😭', desc: '动不动就大哭大闹' },
        { id: 3, title: '手机/游戏沉迷', emoji: '📱', desc: '回家就抱着手机不放' },
        { id: 4, title: '学习动力不足', emoji: '📚', desc: '不愿写作业、拖延' },
        { id: 5, title: '兄弟姐妹冲突', emoji: '🥊', desc: '天天吵架争抢' },
        { id: 6, title: '睡眠问题', emoji: '😴', desc: '晚上不肯睡、入睡困难' },
        { id: 7, title: '社交困难', emoji: '🫣', desc: '不敢交朋友、内向' },
        { id: 8, title: '撒谎问题', emoji: '🤥', desc: '孩子开始撒谎' }
      ]
    }
  })
}

/**
 * 生成 AI 对话的 mock 回复
 * 用于后端不可用时的演示
 */
function generateMockAIResponse(userMessage, childContext) {
  const childName = childContext?.name || '孩子'
  const childAge = childContext?.age || ''

  const responses = {
    fullText: `非常感谢你的信任，愿意分享这个让你困扰的问题。

我完全理解你现在的感受。面对${childName}的这种情况，很多父母都会有类似的困惑和焦虑。这恰恰说明你是一位非常负责任的家长。

让我从专业的角度帮你分析一下：

【情绪分析】
孩子的行为背后往往隐藏着他没有表达出来的情感需求。${childAge ? `${childAge}岁的孩子正处于认知和情绪发展的关键期，` : ''}他们的行为问题常常是内在需求的信号。

【沟通脚本】
以下是我建议的具体沟通方式：

① 第一步：建立连接
先放下评判，用温和的语气对孩子说："我注意到你最近似乎不太开心，愿意和我聊聊吗？"
目标：让孩子感受到安全和被接纳

② 第二步：倾听理解
"当你不愿意做这件事情的时候，你是怎么想的？"
目标：了解孩子内心真实的想法

③ 第三步：共同解决
"我们能不能一起想个办法，让这件事变得更有趣一些？"
目标：培养孩子的合作意愿和解决问题的能力

【常见误区】
⚠️ 避免说"你怎么总是这样"
⚠️ 不要在孩子情绪激动时讲大道理
⚠️ 避免和其他孩子比较
⚠️ 不要用威胁的方式让孩子服从

【方法论基础】
这个建议基于 PET 父母效能训练中的"积极倾听"原则。核心在于：先连接情感，再纠正行为。

你觉得这些建议对你有帮助吗？如果需要，我们可以针对具体的场景做更深入的探讨。`,

    insights: {
      emotions: [
        { type: 'child', label: '孩子：需要被关注和理解', color: '#FFF0E5', textColor: '#E6732A' },
        { type: 'parent', label: '家长：焦虑和担忧是正常的', color: '#EEF0FF', textColor: '#7C5CFC' }
      ],
      scripts: [
        {
          step: 1,
          goal: '建立连接，让孩子感受到安全',
          content: `"我注意到你最近似乎不太开心，愿意和我聊聊吗？"`
        },
        {
          step: 2,
          goal: '了解孩子内心真实的想法',
          content: `"当你不愿意做这件事情的时候，你是怎么想的？"`
        },
        {
          step: 3,
          goal: '培养孩子的合作意识和解决问题能力',
          content: `"我们能不能一起想个办法，让这件事变得更有趣一些？"`
        }
      ],
      pitfalls: [
        '避免说"你怎么总是这样"——这会让孩子产生防御心理',
        '不要在孩子情绪激动时讲大道理——先处理情绪再处理问题',
        '避免和其他孩子比较——每个孩子都有独特的成长节奏',
        '不要用威胁的方式让孩子服从——这会破坏亲子信任'
      ],
      methodology: '基于 PET 父母效能训练的"积极倾听"原则：先连接情感，再纠正行为。',
      principle: '每个行为问题背后，都藏着一个未被满足的情感需求。'
    }
  }

  return responses
}

/**
 * 流式对话（兼容微信小程序 chunked transfer）
 *
 * @param {Object} data - { message, conversationId, childContext }
 * @param {Function} onToken - 接收到文本 chunk 时的回调
 * @param {Function} onDone - 流式结束时的回调（携带 insights）
 * @param {Function} onError - 错误回调
 */
export function streamChat(data, onToken, onDone, onError) {
  const token = getToken()
  let hasReceivedChunks = false
  let doneConversationId = null
  let doneMessageId = null

  // 过滤客户端生成的 mock ID（如 "conv-1766543210"），服务端只接受 Long
  const conversationId = (data.conversationId && !String(data.conversationId).startsWith('conv-'))
    ? data.conversationId
    : undefined

  const requestTask = uni.request({
    url: `${BASE_URL}/api/v1/chat/stream`,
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
    responseType: 'text',
    enableChunked: true,
    success: (res) => {
      if (res.statusCode === 200) {
        // 如果没有收到任何 chunk（onChunkReceived 不可用），用完整响应
        if (!hasReceivedChunks && res.data) {
          const doneMatch = res.data.match(/\n?{"type":"done","conversationId":(\d+),"messageId":(\d+)}/)
          if (doneMatch) {
            doneConversationId = parseInt(doneMatch[1])
            doneMessageId = parseInt(doneMatch[2])
          }
          const text = res.data.replace(/\n{"type":"done".*}/, '')
          onToken(text)
        }
        onDone({ conversationId: doneConversationId, messageId: doneMessageId })
      }
    },
    fail: (err) => {
      console.error('[ChatAPI] 流式请求失败:', err)
      simulateStreamResponse(data.message, data.childContext, onToken, onDone)
    }
  })

  // 监听 chunk 接收（微信小程序 enableChunked 机制）
  if (requestTask && requestTask.onChunkReceived) {
    requestTask.onChunkReceived((chunk) => {
      try {
        hasReceivedChunks = true
        const text = arrayBufferToString(chunk.data)
        if (text) {
          // 完成标记：提取 conversationId
          const doneMatch = text.match(/"type":"done"/)
          if (doneMatch) {
            const idMatch = text.match(/"conversationId":(\d+)/)
            const msgMatch = text.match(/"messageId":(\d+)/)
            if (idMatch) doneConversationId = parseInt(idMatch[1])
            if (msgMatch) doneMessageId = parseInt(msgMatch[1])
            return
          }
          onToken(text)
        }
      } catch (e) {
        // 解码失败，静默跳过
      }
    })
  }
}

/**
 * ArrayBuffer 转 UTF-8 字符串
 */
function arrayBufferToString(buffer) {
  if (!buffer) return ''
  // 微信小程序环境下
  if (typeof TextDecoder !== 'undefined') {
    return new TextDecoder('utf-8').decode(new Uint8Array(buffer))
  }
  // 备用方案
  let str = ''
  const bytes = new Uint8Array(buffer)
  for (let i = 0; i < bytes.length; i++) {
    str += String.fromCharCode(bytes[i])
  }
  return decodeURIComponent(escape(str))
}

/**
 * 模拟流式输出（后端不可用时的演示方案）
 */
function simulateStreamResponse(userMessage, childContext, onToken, onDone) {
  const mockResponse = generateMockAIResponse(userMessage, childContext)
  const fullText = mockResponse.fullText
  let index = 0

  const timer = setInterval(() => {
    if (index < fullText.length) {
      // 每次输出 1-3 个字符模拟打字效果
      const chunkSize = Math.floor(Math.random() * 3) + 1
      const chunk = fullText.substring(index, index + chunkSize)
      index += chunkSize
      onToken(chunk)
    } else {
      clearInterval(timer)
      // 延迟一下再返回 insights，模拟真实流程
      setTimeout(() => {
        onDone({ insights: mockResponse.insights })
      }, 400)
    }
  }, 30)
}

export default { getPrompts, streamChat }
