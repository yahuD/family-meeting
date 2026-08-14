/**
 * 认证 API — 微信登录、token 管理
 */
import { post } from './request'

/**
 * 微信一键登录
 * 调用 wx.login() 获取 code，发送到后端换取 token
 * 失败时自动重试（重新获取 code），不降级到开发账号
 */
const MAX_RETRIES = 3

export function wechatLogin() {
  return doWechatLogin(MAX_RETRIES)
}

function doWechatLogin(retriesLeft) {
  return new Promise((resolve, reject) => {
    uni.login({
      provider: 'weixin',
      success: (loginRes) => {
        if (!loginRes.code) {
          console.warn('[Auth] wx.login 未返回 code')
          retry(retriesLeft, resolve, reject, 'wx.login 未返回 code')
          return
        }

        post('/api/v1/auth/wechat-login', { code: loginRes.code, appSource: 'family_meeting' })
          .then((res) => {
            const data = res.data || res
            resolve({
              token: data.token,
              userInfo: data.userInfo || data.user || {
                id: data.userId,
                nickname: data.nickname,
                avatarUrl: data.avatarUrl || '',
                openid: data.openid
              }
            })
          })
          .catch((err) => {
            console.warn('[Auth] 后端登录失败:', err.message)
            retry(retriesLeft, resolve, reject, err.message || '微信登录失败')
          })
      },
      fail: (err) => {
        console.warn('[Auth] wx.login 失败:', JSON.stringify(err))
        retry(retriesLeft, resolve, reject, 'wx.login 调用失败')
      }
    })
  })
}

function retry(retriesLeft, resolve, reject, reason) {
  if (retriesLeft > 0) {
    console.warn(`[Auth] ${reason}，1 秒后重试（剩余 ${retriesLeft} 次）`)
    setTimeout(() => {
      doWechatLogin(retriesLeft - 1).then(resolve).catch(reject)
    }, 1000)
  } else {
    console.error(`[Auth] 微信登录最终失败: ${reason}`)
    reject(new Error(reason))
  }
}

/**
 * 刷新 token
 */
export function refreshToken() {
  return post('/api/v1/auth/refresh-token')
}

/**
 * 登出
 */
export function logout() {
  return post('/api/v1/auth/logout')
}

export default { wechatLogin, refreshToken, logout }
