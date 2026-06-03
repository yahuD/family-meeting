// package-ai/utils/api.js
// AI 沟通助手 API 工具类 — 调用 Java Spring Boot 后端

const BASE_URL = 'https://your-server.com/api/v1/ai'  // TODO: 替换为实际域名
const DEBUG = true

function getBaseUrl() {
  if (DEBUG) {
    // 开发环境：使用本地服务
    return 'http://localhost:8080/api/v1/ai'
  }
  return BASE_URL
}

function buildUrl(path) {
  return getBaseUrl() + path
}

/**
 * 通用请求方法
 */
function request(method, path, data = null) {
  return new Promise((resolve, reject) => {
    const url = buildUrl(path)
    const header = { 'Content-Type': 'application/json' }

    // 附带 userId（从本地缓存获取 openid）
    const userId = wx.getStorageSync('userId')
    if (userId) {
      header['X-User-Id'] = userId
    }

    wx.request({
      url,
      method,
      header,
      data: data || undefined,
      timeout: 60000,
      success(res) {
        if (res.statusCode === 200 && res.data) {
          resolve(res.data)
        } else {
          const msg = (res.data && res.data.message) || `请求失败(${res.statusCode})`
          reject(new Error(msg))
        }
      },
      fail(err) {
        reject(new Error(err.errMsg || '网络异常'))
      }
    })
  })
}

/**
 * GET 请求
 */
function get(path, params = {}) {
  const query = Object.keys(params)
    .filter(k => params[k] !== undefined && params[k] !== null)
    .map(k => `${k}=${encodeURIComponent(params[k])}`)
    .join('&')
  const fullPath = query ? `${path}?${query}` : path
  return request('GET', fullPath)
}

/**
 * POST 请求
 */
function post(path, data) {
  return request('POST', path, data)
}

/**
 * DELETE 请求
 */
function del(path) {
  return request('DELETE', path)
}

// ==================== API 接口 ====================

/**
 * 创建议题（文字）
 */
function createTopic(content, childAge) {
  const userId = wx.getStorageSync('userId')
  return post('/topics', { content, childAge, userId })
}

/**
 * 获取议题列表
 */
function getTopics(userId, page = 1, size = 20) {
  return get('/topics', { userId: userId || wx.getStorageSync('userId'), page, size })
}

/**
 * 获取议题详情
 */
function getTopicDetail(id) {
  return get(`/topics/${id}`)
}

/**
 * 删除议题
 */
function deleteTopic(id) {
  const userId = wx.getStorageSync('userId')
  return del(`/topics/${id}?userId=${userId}`)
}

/**
 * 关联分析
 */
function getCorrelation(topicIds, childAge) {
  const userId = wx.getStorageSync('userId')
  return post('/correlation', { topicIds, userId, childAge })
}

/**
 * 获取用户订阅状态
 */
function getUserProfile() {
  const userId = wx.getStorageSync('userId')
  return get('/user/profile', { userId })
}

/**
 * 获取本月使用统计
 */
function getUserUsage() {
  const userId = wx.getStorageSync('userId')
  return get('/user/usage', { userId })
}

module.exports = {
  createTopic,
  getTopics,
  getTopicDetail,
  deleteTopic,
  getCorrelation,
  getUserProfile,
  getUserUsage
}
