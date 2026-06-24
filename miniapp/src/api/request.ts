import { useUserStore } from '@/store/user'

// TODO: 替换为实际服务器地址
const BASE_URL = 'https://fm.demo-dev.cn/api/v1'

// 认证接口白名单 — 不需要预先登录
const AUTH_PATHS = ['/auth/']

interface RequestOptions {
  method?: 'GET' | 'POST' | 'PUT' | 'DELETE'
  data?: any
  header?: any
}

async function request<T = any>(path: string, options: RequestOptions = {}): Promise<T> {
  const { method = 'GET', data, header = {} } = options
  const userStore = useUserStore()

  // 认证接口不需要 token，跳过登录检查，避免死锁
  const isAuthRequest = AUTH_PATHS.some(p => path.includes(p))
  if (!isAuthRequest) {
    await userStore.ensureLogin()
  }

  return new Promise((resolve, reject) => {
    const doRequest = () => {
      uni.request({
        url: BASE_URL + path,
        method,
        data,
        header: {
          'Content-Type': 'application/json',
          'Authorization': userStore.token ? `Bearer ${userStore.token}` : '',
          ...header,
        },
        timeout: 30000,
        success: async (res: any) => {
          const body = res.data
          if (res.statusCode === 200 && body.code === 200) {
            resolve(body.data)
          } else if (res.statusCode === 401) {
            // token 失效，强制重新登录后重试一次
            await userStore.login(true)
            uni.request({
              url: BASE_URL + path,
              method,
              data,
              header: {
                'Content-Type': 'application/json',
                'Authorization': userStore.token ? `Bearer ${userStore.token}` : '',
                ...header,
              },
              timeout: 30000,
              success: (retryRes: any) => {
                const retryBody = retryRes.data
                if (retryRes.statusCode === 200 && retryBody.code === 200) {
                  resolve(retryBody.data)
                } else {
                  uni.showToast({ title: '登录过期，请重新打开小程序', icon: 'none' })
                  reject(new Error('401'))
                }
              },
              fail: (err) => {
                uni.showToast({ title: err.errMsg || '网络异常', icon: 'none' })
                reject(new Error(err.errMsg || '网络异常'))
              },
            })
          } else {
            reject(new Error(body?.message || `请求失败 (${res.statusCode})`))
          }
        },
        fail: (err) => {
          const msg = err.errMsg || '网络异常'
          uni.showToast({ title: msg, icon: 'none' })
          reject(new Error(msg))
        },
      })
    }

    doRequest()
  })
}

export const api = {
  get: <T = any>(path: string) => request<T>(path),
  post: <T = any>(path: string, data?: any) => request<T>(path, { method: 'POST', data }),
  put: <T = any>(path: string, data?: any) => request<T>(path, { method: 'PUT', data }),
  del: <T = any>(path: string) => request<T>(path, { method: 'DELETE' }),
}
