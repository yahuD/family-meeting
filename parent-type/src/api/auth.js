/**
 * 认证 API — 微信登录、开发登录、token 管理
 */
import { post } from './request'

/**
 * 开发模式登录 — 不依赖微信 code，后端创建真实用户并返回 JWT
 */
function devLogin(nickname) {
  return post('/api/v1/auth/dev-login', { nickname }).then((res) => {
    const data = res.data || res
    return {
      token: data.token,
      userInfo: data.userInfo || {
        id: data.userId,
        nickname: data.nickname,
        avatar: data.avatarUrl || '',
        openid: data.openid
      }
    }
  })
}

/**
 * 微信一键登录
 * 调用 wx.login() 获取 code，发送到后端换取 token
 * 失败时自动降级到开发模式登录
 */
export function wechatLogin() {
  return new Promise((resolve) => {
    uni.login({
      provider: 'weixin',
      success: (loginRes) => {
        if (!loginRes.code) {
          console.warn('[Auth] wx.login 无 code，使用开发登录')
          devLogin('小程序用户').then(resolve)
          return
        }

        post('/api/v1/auth/wechat-login', { code: loginRes.code, appSource: 'parent_type' })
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
            console.warn('[Auth] 后端登录失败，降级开发登录:', err.message)
            devLogin('小程序用户').then(resolve)
          })
      },
      fail: (err) => {
        console.warn('[Auth] wx.login 失败，使用开发登录:', JSON.stringify(err))
        devLogin('小程序用户').then(resolve)
      }
    })
  })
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

export default { wechatLogin, refreshToken, logout, devLogin }
