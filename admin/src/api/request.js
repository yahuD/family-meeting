import axios from 'axios'
import { MessagePlugin } from 'tdesign-vue-next'

const service = axios.create({
  baseURL: '/api',
  timeout: 30000
})

let isRedirecting = false

function handleAuthExpired(source) {
  console.log('[Auth] handleAuthExpired 触发, 来源:', source)
  if (isRedirecting) return
  isRedirecting = true

  localStorage.removeItem('admin_token')
  localStorage.removeItem('admin_user')

  let countdown = 3
  const showCountdown = () => {
    if (countdown <= 0) {
      const currentPath = window.location.pathname + window.location.search
      window.location.href = `/login?redirect=${encodeURIComponent(currentPath)}`
      return
    }
    let toast = document.getElementById('auth-expire-toast')
    if (!toast) {
      toast = document.createElement('div')
      toast.id = 'auth-expire-toast'
      toast.style.cssText = `
        position: fixed; top: 50%; left: 50%; transform: translate(-50%, -50%);
        background: rgba(0,0,0,0.78); color: #fff; padding: 20px 32px;
        border-radius: 12px; font-size: 15px; z-index: 9999;
        text-align: center; pointer-events: none;
      `
      document.body.appendChild(toast)
    }
    toast.textContent = `登录失效，${countdown} 秒后跳转登录页`
    countdown--
    setTimeout(showCountdown, 1000)
  }
  showCountdown()
}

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

    if (res.code !== undefined && res.code !== 200) {
      // 认证失效 → 倒计时跳转
      if (res.code === 401 || res.code === 403) {
        handleAuthExpired(`业务code=${res.code}`)
        return Promise.reject(new Error(res.msg || '登录失效'))
      }

      const isLoginRequest = response.config.url === '/login' || response.config.url === '/api/login'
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
      if (status === 401 || status === 403) {
        handleAuthExpired(`HTTP状态=${status}`)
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
