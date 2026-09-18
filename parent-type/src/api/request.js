/**
 * 基础请求工具 — 封装 uni.request
 * - 确保登录后再发请求，消除启动竞态
 * - 401 (HTTP 或业务码) 自动重新登录并重试一次
 * - 统一错误处理
 */

import { getActivePinia } from 'pinia'

const BASE_URL = import.meta.env.VITE_BASE_URL || 'https://fm.demo-dev.cn'

/**
 * 获取 userStore 实例（通过 Pinia 内部引用，避免循环依赖）
 * request.js 不能直接 import { useUserStore } from '@/store/user'
 * 因为 user.js → profile.js → request.js → user.js 形成闭环
 */
function getUserStore() {
  return getActivePinia()._s.get('user')
}

// 认证接口白名单 — 不需要预先登录
const AUTH_PATHS = ['/api/v1/auth/', '/api/v1/app/']

/**
 * 判断响应是否为 401 认证失效
 */
function isAuthExpired(statusCode, data) {
  if (statusCode === 401) return true
  if (data && (data.code === 401 || data.code === 403)) return true
  return false
}

/**
 * 执行一次请求（带 token 的 uni.request 封装）
 */
function doRequest(url, method, data, headers, rest) {
  // silent: 业务码非200时不弹 toast（40901 已反馈过/埋点等静默场景，PRD action-loop §6.2）
  const { silent, ...uniRest } = rest || {}
  const userStore = getUserStore()
  const mergedHeaders = {
    'Content-Type': 'application/json',
    ...headers
  }
  if (userStore.token) {
    mergedHeaders['Authorization'] = `Bearer ${userStore.token}`
  }

  return new Promise((resolve, reject) => {
    const reqOptions = {
      url,
      method,
      header: mergedHeaders,
      timeout: 30000,
      ...uniRest
    }
    // GET/HEAD 请求不传空的 data，避免序列化为 ?{}
    const skipData = (method === 'GET' || method === 'HEAD') && (!data || Object.keys(data).length === 0)
    if (!skipData) {
      reqOptions.data = data
    }
    uni.request({
      ...reqOptions,
      success: (res) => {
        const { statusCode, data: resData } = res

        if (isAuthExpired(statusCode, resData)) {
          reject({ authExpired: true, statusCode, resData })
          return
        }

        if (resData && resData.code !== undefined && resData.code !== 200) {
          if (!silent) {
            uni.showToast({ title: resData.msg || '请求失败', icon: 'none' })
          }
          const bizErr = new Error(resData.msg || '请求失败')
          bizErr.bizCode = resData.code
          reject(bizErr)
          return
        }

        resolve(resData)
      },
      fail: (err) => {
        reject(err)
      }
    })
  })
}

/**
 * 发起 HTTP 请求 — 带 401 自动重试
 */
async function request(options) {
  const { url, method = 'GET', data = {}, header = {}, ...rest } = options
  const userStore = getUserStore()

  const isAuthRequest = AUTH_PATHS.some(p => url.includes(p))
  if (!isAuthRequest) {
    await userStore.ensureLogin()
  }

  const fullUrl = url.startsWith('http') ? url : `${BASE_URL}${url}`

  try {
    return await doRequest(fullUrl, method, data, header, rest)
  } catch (err) {
    if (err && err.authExpired) {
      // token 失效，强制重新登录后重试一次
      try {
        await userStore.login(true)
      } catch (loginErr) {
        uni.showToast({ title: '登录过期，请重新打开小程序', icon: 'none' })
        throw new Error('认证失效')
      }

      try {
        return await doRequest(fullUrl, method, data, header, rest)
      } catch (retryErr) {
        if (retryErr && retryErr.authExpired) {
          uni.showToast({ title: '登录过期，请重新打开小程序', icon: 'none' })
          throw new Error('认证失效')
        }
        throw retryErr
      }
    }
    throw err
  }
}

/**
 * GET 请求
 */
export function get(url, params = {}, options = {}) {
  const queryString = Object.keys(params)
    .filter(key => params[key] !== undefined && params[key] !== null)
    .map(key => `${encodeURIComponent(key)}=${encodeURIComponent(params[key])}`)
    .join('&')

  const fullUrl = queryString ? `${url}?${queryString}` : url
  return request({ url: fullUrl, method: 'GET', ...options })
}

/**
 * POST 请求
 */
export function post(url, data = {}, options = {}) {
  return request({ url, method: 'POST', data, ...options })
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
 * 上传文件 — 带 ensureLogin 和 401 重试
 */
export async function upload(url, filePath, formData = {}) {
  const userStore = getUserStore()

  const isAuthRequest = AUTH_PATHS.some(p => url.includes(p))
  if (!isAuthRequest) {
    await userStore.ensureLogin()
  }

  const fullUrl = url.startsWith('http') ? url : `${BASE_URL}${url}`

  const doUpload = () => {
    return new Promise((resolve, reject) => {
      uni.uploadFile({
        url: fullUrl,
        filePath,
        name: 'file',
        formData,
        header: {
          'Authorization': userStore.token ? `Bearer ${userStore.token}` : ''
        },
        success: (res) => {
          try {
            const resData = JSON.parse(res.data)
            if (res.statusCode === 401 || (resData && (resData.code === 401 || resData.code === 403))) {
              reject({ authExpired: true })
              return
            }
            if (resData.code !== undefined && resData.code !== 200) {
              reject(new Error(resData.msg || '上传失败'))
              return
            }
            resolve(resData)
          } catch (e) {
            reject(new Error('解析响应失败'))
          }
        },
        fail: reject
      })
    })
  }

  try {
    return await doUpload()
  } catch (err) {
    if (err && err.authExpired) {
      try {
        await userStore.login(true)
      } catch (loginErr) {
        uni.showToast({ title: '登录过期，请重新打开小程序', icon: 'none' })
        throw new Error('认证失效')
      }
      return doUpload()
    }
    throw err
  }
}

export default { get, post, put, del, upload }
