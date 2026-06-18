import { useUserStore } from '@/store/user'

// TODO: 替换为实际服务器地址
const BASE_URL = 'https://your-server.com/api/v1'

interface RequestOptions {
  method?: 'GET' | 'POST' | 'PUT' | 'DELETE'
  data?: any
  header?: any
}

function request<T = any>(path: string, options: RequestOptions = {}): Promise<T> {
  const { method = 'GET', data, header = {} } = options
  const userStore = useUserStore()

  return new Promise((resolve, reject) => {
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
      success: (res: any) => {
        const body = res.data
        if (res.statusCode === 200 && body.code === 200) {
          resolve(body.data)
        } else if (res.statusCode === 401) {
          uni.showToast({ title: '登录过期，请重新登录', icon: 'none' })
          reject(new Error('401'))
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
  })
}

export const api = {
  get: <T = any>(path: string) => request<T>(path),
  post: <T = any>(path: string, data?: any) => request<T>(path, { method: 'POST', data }),
  put: <T = any>(path: string, data?: any) => request<T>(path, { method: 'PUT', data }),
  del: <T = any>(path: string) => request<T>(path, { method: 'DELETE' }),
}
