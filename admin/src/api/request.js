import axios from 'axios'
import { MessagePlugin } from 'tdesign-vue-next'

const service = axios.create({
  baseURL: '/api',
  timeout: 30000
})

// Request interceptor
service.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('admin_token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// Response interceptor
service.interceptors.response.use(
  (response) => {
    const res = response.data

    // RuoYi API returns code 200 for success
    if (res.code !== undefined && res.code !== 200) {
      // 登录接口的错误由登录页自己处理，不弹 toast
      const isLoginRequest = response.config.url === '/login'
      if (!isLoginRequest) {
        MessagePlugin.error(res.msg || '请求失败')
      }
      return Promise.reject(new Error(res.msg || '请求失败'))
    }

    return res
  },
  (error) => {
    if (error.response) {
      const { status } = error.response
      if (status === 401) {
        localStorage.removeItem('admin_token')
        localStorage.removeItem('admin_user')
        MessagePlugin.error('登录已过期，请重新登录')
        window.location.href = '/admin/login'
      } else if (status === 403) {
        MessagePlugin.error('没有权限访问')
      } else if (status === 500) {
        MessagePlugin.error('服务器错误')
      } else {
        MessagePlugin.error(error.response.data?.msg || '请求失败')
      }
    } else {
      MessagePlugin.error('网络连接异常')
    }
    return Promise.reject(error)
  }
)

export function get(url, params, config) {
  return service.get(url, { ...config, params })
}

export function post(url, data, config) {
  return service.post(url, data, config)
}

export function put(url, data, config) {
  return service.put(url, data, config)
}

export function del(url, params, config) {
  return service.delete(url, { ...config, params })
}

export default service
