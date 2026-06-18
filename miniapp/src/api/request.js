/**
 * 基础请求工具 — 封装 uni.request
 * - 自动附加 JWT token
 * - 401 自动跳转登录
 * - 统一错误处理
 */

const BASE_URL = 'http://localhost:8080'

// 请求拦截器队列
const requestInterceptors = []
const responseInterceptors = []

/**
 * 获取存储的 token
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
 * 发起 HTTP 请求
 */
function request(options) {
  const { url, method = 'GET', data = {}, header = {}, ...rest } = options

  const token = getToken()
  const headers = {
    'Content-Type': 'application/json',
    ...header
  }
  if (token) {
    headers['Authorization'] = `Bearer ${token}`
  }

  const fullUrl = url.startsWith('http') ? url : `${BASE_URL}${url}`

  return new Promise((resolve, reject) => {
    uni.request({
      url: fullUrl,
      method,
      data,
      header: headers,
      timeout: 30000,
      ...rest,
      success: (res) => {
        const { statusCode, data: resData } = res

        // 401 未授权 → 跳转登录
        if (statusCode === 401) {
          uni.removeStorageSync('user-store')
          uni.showToast({ title: '登录已过期，请重新登录', icon: 'none' })
          uni.reLaunch({ url: '/pages/profile/profile' })
          reject(new Error('未授权'))
          return
        }

        // 业务状态码检查 (若依返回格式: { code, msg, data })
        if (resData && resData.code !== undefined && resData.code !== 200) {
          uni.showToast({ title: resData.msg || '请求失败', icon: 'none' })
          reject(new Error(resData.msg || '请求失败'))
          return
        }

        resolve(resData)
      },
      fail: (err) => {
        // 网络错误时静默回退到 mock 数据（由调用方处理）
        reject(err)
      }
    })
  })
}

/**
 * GET 请求
 */
export function get(url, params = {}) {
  const queryString = Object.keys(params)
    .filter(key => params[key] !== undefined && params[key] !== null)
    .map(key => `${encodeURIComponent(key)}=${encodeURIComponent(params[key])}`)
    .join('&')

  const fullUrl = queryString ? `${url}?${queryString}` : url
  return request({ url: fullUrl, method: 'GET' })
}

/**
 * POST 请求
 */
export function post(url, data = {}) {
  return request({ url, method: 'POST', data })
}

/**
 * PUT 请求
 */
export function put(url, data = {}) {
  return request({ url, method: 'PUT', data })
}

/**
 * DELETE 请求
 */
export function del(url, data = {}) {
  return request({ url, method: 'DELETE', data })
}

/**
 * 上传文件
 */
export function upload(url, filePath, formData = {}) {
  const token = getToken()

  return new Promise((resolve, reject) => {
    uni.uploadFile({
      url: url.startsWith('http') ? url : `${BASE_URL}${url}`,
      filePath,
      name: 'file',
      formData,
      header: {
        'Authorization': token ? `Bearer ${token}` : ''
      },
      success: (res) => {
        try {
          const data = JSON.parse(res.data)
          if (data.code !== undefined && data.code !== 200) {
            reject(new Error(data.msg || '上传失败'))
            return
          }
          resolve(data)
        } catch (e) {
          reject(new Error('解析响应失败'))
        }
      },
      fail: reject
    })
  })
}

export default { get, post, put, del, upload }
