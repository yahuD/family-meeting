// cloudfunctions/aiActivity/index.js
// 云函数：AI 亲子活动推荐
// 根据用户填写的孩子状态、偏好类型、可用时间，从活动库中智能推荐 2~3 个活动

const cloud = require('wx-server-sdk')
cloud.init({ env: cloud.DYNAMIC_CURRENT_ENV })

const https = require('https')

/**
 * 发起 HTTPS POST 请求（复用 aiAgenda 的结构）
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
      timeout: 20000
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
 * 从 AI 返回文本中解析推荐结果
 * 期望格式：[{"id":"xxx","reason":"xxx"},...]
 */
function parseRecommendations(text) {
  if (!text) return []

  // 提取 JSON 数组
  const jsonMatch = text.match(/\[[\s\S]*?\]/)
  if (jsonMatch) {
    try {
      const arr = JSON.parse(jsonMatch[0])
      if (Array.isArray(arr) && arr.length > 0) {
        return arr
          .filter(item => item && item.id)
          .slice(0, 3)
      }
    } catch (e) { /* fallback */ }
  }

  return []
}

/**
 * 规则引擎兜底推荐（无 API Key 时使用）
 * @param {Array} activities  活动库
 * @param {string} state      孩子状态：精力充沛 / 普通 / 有点累
 * @param {string} duration   可用时间：30分钟内 / 1小时 / 半天
 * @param {Array} types       偏好类型数组
 * @returns {Array} 推荐结果 [{id, reason}]
 */
function ruleBasedRecommend(activities, state, duration, types) {
  if (!activities || activities.length === 0) return []

  // 根据状态映射推荐分类
  const statePreferMap = {
    '精力充沛': ['户外', '运动', '亲子'],
    '普通': ['亲子', '创意', '学习'],
    '有点累': ['室内', '创意', '学习']
  }

  // 根据时间过滤（简单映射 duration 字段关键词）
  const durationFilterMap = {
    '30分钟内': ['15分钟', '20分钟', '30分钟', '半小时'],
    '1小时': ['45分钟', '1小时', '30分钟', '60分钟'],
    '半天': [] // 半天没有限制，所有都可以
  }

  const stateCategories = statePreferMap[state] || ['亲子', '创意']
  const durationKeywords = durationFilterMap[duration] || []

  // 用户选择了偏好类型，优先匹配；否则用状态推断
  const targetCategories = (types && types.length > 0) ? types : stateCategories

  // 打分排序
  const scored = activities.map(activity => {
    let score = 0

    // 类别匹配：用户偏好 +3，状态推荐 +2
    if (types && types.length > 0 && types.includes(activity.category)) score += 3
    if (stateCategories.includes(activity.category)) score += 2

    // 时长匹配：关键词命中 +2
    if (durationKeywords.length === 0) {
      score += 1 // 半天，所有活动加分
    } else {
      const actDuration = String(activity.duration || '')
      if (durationKeywords.some(kw => actDuration.includes(kw))) score += 2
    }

    return { ...activity, _score: score }
  })

  // 取得分最高的 3 个
  scored.sort((a, b) => b._score - a._score)
  const top3 = scored.slice(0, 3)

  // 生成推荐理由
  const reasonMap = {
    '精力充沛': {
      '户外': '户外活动正好消耗旺盛精力，亲子互动效果好',
      '运动': '运动类活动让精力充沛的孩子大展身手',
      '亲子': '亲子活动增进感情，精力满满更投入',
      'default': '适合当前状态，参与度高'
    },
    '有点累': {
      '室内': '室内活动轻松愉快，不消耗太多体力',
      '创意': '创意活动放松心情，让孩子愉快恢复',
      '学习': '安静的学习活动适合休息状态',
      'default': '活动节奏轻松，适合稍作放松'
    },
    '普通': {
      'default': '这个活动状态适中，孩子参与感强'
    }
  }

  return top3.map(a => {
    const stateReasons = reasonMap[state] || {}
    const reason = stateReasons[a.category] || stateReasons['default'] || '推荐给你们家的专属活动'
    return { id: String(a.id), reason }
  })
}

exports.main = async (event) => {
  const { activities, state, duration, types } = event

  if (!activities || activities.length === 0) {
    return { success: false, error: '活动库为空，请先添加活动' }
  }

  const wxContext = cloud.getWXContext()
  const callerOpenid = (wxContext && wxContext.OPENID) || 'anonymous'

  const apiKey = process.env.DEEPSEEK_API_KEY

  // 无 API Key 时走规则引擎
  if (!apiKey) {
    console.log('[aiActivity] 未配置 API Key，使用规则引擎推荐')
    const recommendations = ruleBasedRecommend(activities, state, duration, types)
    await writeLog({ callerOpenid, state, duration, types, count: recommendations.length, mock: true })
    return { success: true, mock: true, recommendations }
  }

  // 构建 Prompt：把活动库传给 AI，让它从真实数据中挑选
  const activityList = activities.map(a => ({
    id: String(a.id),
    title: a.title,
    category: a.category,
    duration: a.duration || '',
    description: (a.description || '').slice(0, 50)
  }))

  const systemPrompt = `你是一个专业的亲子活动顾问，擅长根据孩子当前状态推荐最合适的活动。
请从提供的活动库中挑选2-3个最适合的活动，返回 JSON 数组。
格式：[{"id":"活动ID","reason":"推荐理由，不超过20个汉字"}]
只返回 JSON 数组，不要输出其他任何内容。`

  const typesDesc = (types && types.length > 0) ? types.join('、') : '不限'
  const userPrompt = `孩子现在的状态：${state}
今天可用时间：${duration}
偏好活动类型：${typesDesc}
活动库：${JSON.stringify(activityList)}
请从活动库中推荐最合适的2-3个活动。`

  try {
    const timeoutPromise = new Promise((_, reject) => {
      setTimeout(() => reject(new Error('AI API 请求超时')), 20000)
    })

    const apiPromise = httpsPost(
      'https://api.deepseek.com/v1/chat/completions',
      {
        model: 'deepseek-chat',
        messages: [
          { role: 'system', content: systemPrompt },
          { role: 'user', content: userPrompt }
        ],
        temperature: 0.5,
        max_tokens: 300
      },
      apiKey
    )

    const result = await Promise.race([apiPromise, timeoutPromise])

    if (result.error) {
      console.error('[aiActivity] API 错误：', JSON.stringify(result.error))
      const errMsg = result.error.message || ''
      const friendlyMsg = errMsg.toLowerCase().includes('insufficient balance')
        ? 'AI 服务余额不足，已为你使用智能推荐'
        : errMsg.toLowerCase().includes('invalid') || errMsg.toLowerCase().includes('authentication')
          ? 'AI 服务配置有误，已为你使用智能推荐'
          : 'AI 服务暂时不可用，已为你使用智能推荐'

      // 降级到规则引擎
      const recommendations = ruleBasedRecommend(activities, state, duration, types)
      await writeLog({ callerOpenid, state, duration, types, count: recommendations.length, mock: true })
      return { success: true, mock: true, recommendations, notice: friendlyMsg }
    }

    const content = result.choices && result.choices[0] && result.choices[0].message && result.choices[0].message.content
    if (!content) {
      const recommendations = ruleBasedRecommend(activities, state, duration, types)
      return { success: true, mock: true, recommendations }
    }

    const recommendations = parseRecommendations(content)
    if (recommendations.length === 0) {
      // AI 返回格式异常，降级到规则引擎
      const fallbackRec = ruleBasedRecommend(activities, state, duration, types)
      await writeLog({ callerOpenid, state, duration, types, count: fallbackRec.length, mock: true })
      return { success: true, mock: true, recommendations: fallbackRec }
    }

    await writeLog({ callerOpenid, state, duration, types, count: recommendations.length, mock: false })
    return { success: true, recommendations }

  } catch (err) {
    console.error('[aiActivity] 云函数异常：', err.message)
    // 超时或网络异常，降级到规则引擎
    const recommendations = ruleBasedRecommend(activities, state, duration, types)
    await writeLog({ callerOpenid, state, duration, types, count: recommendations.length, mock: true })
    return { success: true, mock: true, recommendations }
  }
}

/**
 * 写入 AI 调用日志
 */
async function writeLog({ callerOpenid, state, duration, types, count, mock }) {
  const db = cloud.database()
  try {
    await db.collection('ai_logs').add({
      data: {
        type: 'activity_recommend',
        state,
        duration,
        types,
        resultCount: count,
        mock: !!mock,
        _openid: callerOpenid,
        createTime: db.serverDate()
      }
    })
  } catch (e) {
    console.error('[aiActivity] 日志写入失败：', JSON.stringify(e))
  }
}
