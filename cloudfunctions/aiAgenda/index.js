// cloudfunctions/aiAgenda/index.js
// 云函数：调用 DeepSeek API，根据用户描述智能生成家庭会议议程

const cloud = require('wx-server-sdk')
cloud.init()

const https = require('https')

/**
 * 发起 HTTPS POST 请求（Node.js 内置 https，无需额外依赖）
 * @param {string} url
 * @param {object} payload  请求体
 * @param {string} apiKey   Bearer Token
 * @returns {Promise<object>}
 */
function httpsPost(url, payload, apiKey) {
  return new Promise((resolve, reject) => {
    const body = JSON.stringify(payload)
    const urlObj = new URL(url)

    const options = {
      hostname: urlObj.hostname,
      path: urlObj.pathname,
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${apiKey}`,
        'Content-Length': Buffer.byteLength(body)
      },
      timeout: 15000
    }

    const req = https.request(options, res => {
      let data = ''
      res.on('data', chunk => { data += chunk })
      res.on('end', () => {
        try {
          resolve(JSON.parse(data))
        } catch (e) {
          reject(new Error('JSON 解析失败: ' + data.slice(0, 200)))
        }
      })
    })

    req.on('error', reject)
    req.on('timeout', () => {
      req.destroy()
      reject(new Error('请求超时'))
    })

    req.write(body)
    req.end()
  })
}

/**
 * 从 AI 返回的文本中解析议程数组
 * 支持两种格式：
 *   1. JSON 数组：["议程1","议程2",...]
 *   2. 编号列表：1. 议程1\n2. 议程2\n...
 */
function parseAgendas(text) {
  if (!text) return []

  // 尝试提取 JSON 数组
  const jsonMatch = text.match(/\[[\s\S]*?\]/)
  if (jsonMatch) {
    try {
      const arr = JSON.parse(jsonMatch[0])
      if (Array.isArray(arr) && arr.length > 0) {
        return arr.map(s => String(s).trim()).filter(Boolean).slice(0, 6)
      }
    } catch (e) { /* fallback */ }
  }

  // 回退：解析编号列表（1. xxx 或 - xxx 或 • xxx）
  const lines = text.split('\n')
  const items = []
  for (const line of lines) {
    const m = line.match(/^[\d\-•\*]+[\.、\s]\s*(.+)/)
    if (m && m[1].trim()) {
      items.push(m[1].trim())
      if (items.length >= 6) break
    }
  }
  return items
}

exports.main = async (event) => {
  const { topic, familyContext } = event

  if (!topic || !topic.trim()) {
    return { success: false, error: '请描述本次会议想讨论的内容' }
  }

  // 从云函数环境变量读取 API Key（在微信云开发控制台配置）
  // 环境变量名：DEEPSEEK_API_KEY
  const apiKey = process.env.DEEPSEEK_API_KEY

  // 临时方案：由于云函数超时限制（3秒），暂时直接返回模拟数据
  // 待控制台配置超时时间后，取消下面的注释启用 AI 功能

  if (!apiKey) {
    console.log('[aiAgenda] 未配置 API Key，使用模拟数据')
    return {
      success: true,
      mock: true,
      agendas: await generateMockAgendas(topic)
    }
  }

  // 临时禁用 AI 调用，避免超时
  // console.log('[aiAgenda] API Key 已配置，但临时使用模拟数据以避免超时')
  // return {
  //   success: true,
  //   mock: true,
  //   agendas: await generateMockAgendas(topic),
  //   notice: '当前使用模拟数据，AI 功能将在配置超时时间后启用'
  // }

  // 以下代码待云函数超时时间调整到 20 秒后启用
  const systemPrompt = `你是一个专业的家庭会议助手，擅长帮助家庭设计高质量的会议议程。
请根据用户描述，生成3-5条简洁、具体、可操作的会议议程。
要求：
- 每条议程不超过20个汉字
- 议程应聚焦、具体，避免空泛
- 直接返回 JSON 数组格式，例如：["议程1","议程2","议程3"]
- 不要输出任何其他内容，只返回 JSON 数组
- 请尽快响应，用户等待中`

  const userPrompt = familyContext
    ? `家庭情况：${familyContext}\n本次会议想讨论：${topic.trim()}`
    : `本次会议想讨论：${topic.trim()}`

  try {
    // 减少超时时间，加快响应
    const timeoutPromise = new Promise((_, reject) => {
      setTimeout(() => reject(new Error('AI API 请求超时')), 20000) // 20秒超时
    })

    const apiPromise = httpsPost(
      'https://api.deepseek.com/v1/chat/completions',
      {
        model: 'deepseek-chat',
        messages: [
          { role: 'system', content: systemPrompt },
          { role: 'user',   content: userPrompt }
        ],
        temperature: 0.7,
        max_tokens: 200  // 减少返回的 token 数量，加快响应
      },
      apiKey
    )

    // 使用 Promise.race 确保在 20 秒内返回
    const result = await Promise.race([apiPromise, timeoutPromise])

    if (result.error) {
      console.error('DeepSeek API 错误：', JSON.stringify(result.error))
      const errMsg = result.error.message || ''
      // 将常见英文错误码转为用户友好的中文提示
      const friendlyMsg = errMsg.toLowerCase().includes('insufficient balance')
        ? 'AI 服务余额不足，请前往 DeepSeek 平台充值后重试'
        : errMsg.toLowerCase().includes('invalid') || errMsg.toLowerCase().includes('authentication')
          ? 'AI 服务配置有误，请检查 API Key'
          : errMsg.toLowerCase().includes('rate') || errMsg.toLowerCase().includes('limit')
            ? '请求过于频繁，请稍后再试'
            : 'AI 服务暂时不可用，请稍后重试'
      return { success: false, error: friendlyMsg, shouldRetry: true }
    }

    const content = result.choices && result.choices[0] && result.choices[0].message && result.choices[0].message.content
    if (!content) {
      return { success: false, error: 'AI 返回内容为空' }
    }

    const agendas = parseAgendas(content)
    if (agendas.length === 0) {
      return { success: false, error: 'AI 生成的议程格式异常，请重试' }
    }

    // 记录 AI 调用日志
    const db = cloud.database()
    const _ = db.command
    try {
      await db.collection('ai_logs').add({
        data: {
          type: 'agenda',
          topic: topic,
          success: true,
          agendaCount: agendas.length,
          _openid: cloud.getWXContext().OPENID || 'anonymous',
          createTime: db.serverDate()
        }
      })
    } catch (logErr) {
      console.warn('AI 调用日志记录失败：', logErr)
      // 不影响主流程，继续返回
    }

    return { success: true, agendas, raw: content }

  } catch (err) {
    console.error('aiAgenda 云函数异常：', err.message)
    // 判断是否是超时错误，返回友好的提示
    const errorMsg = err.message || '网络异常，请重试'
    const isTimeout = errorMsg.includes('超时') || errorMsg.includes('timeout')
    return {
      success: false,
      error: isTimeout ? 'AI 响应较慢，请稍后重试' : errorMsg,
      shouldRetry: true
    }
  }
  
}

/**
 * 未配置 API Key 时返回的模拟数据（便于前端界面联调）
 * 根据 topic 关键词做简单匹配
 */
async function generateMockAgendas(topic) {
  const t = topic.toLowerCase()

  if (t.includes('暑假') || t.includes('假期')) {
    return ['暑假时间规划讨论', '兴趣班报名决策', '家庭旅游计划', '暑假零花钱标准', '作息时间制定']
  }
  if (t.includes('学习') || t.includes('成绩') || t.includes('考试')) {
    return ['本阶段学习情况回顾', '薄弱科目提升计划', '课外辅导班讨论', '学习目标与奖励机制', '家庭学习环境改善']
  }
  if (t.includes('旅游') || t.includes('出行')) {
    return ['目的地选择投票', '出行时间确认', '行程安排讨论', '预算分配', '个人物品清单分工']
  }
  if (t.includes('规则') || t.includes('约定') || t.includes('家规')) {
    return ['现有问题梳理', '新规则草案讨论', '奖惩机制制定', '执行监督方式', '试行周期确定']
  }

  // 通用议程
  const agendas = ['上次待办事项回顾', topic.trim().slice(0, 15) + '讨论', '行动方案制定', '责任人与截止时间确认']

  // 记录模拟数据的 AI 调用日志
  const db = cloud.database()
  try {
    await db.collection('ai_logs').add({
      data: {
        type: 'agenda',
        topic: topic,
        success: true,
        agendaCount: agendas.length,
        mock: true, // 标记为模拟数据
        _openid: cloud.getWXContext().OPENID || 'anonymous',
        createTime: db.serverDate()
      }
    })
  } catch (logErr) {
    console.warn('AI 调用日志记录失败：', logErr)
  }

  return agendas
}
