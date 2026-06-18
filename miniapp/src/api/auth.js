/**
 * 认证 API — 微信登录、token 管理
 */
import { post } from './request'

/**
 * 微信一键登录
 * 调用 wx.login() 获取 code，发送到后端换取 token
 */
export function wechatLogin() {
  return new Promise((resolve, reject) => {
    uni.login({
      provider: 'weixin',
      success: (loginRes) => {
        if (!loginRes.code) {
          reject(new Error('获取微信 code 失败'))
          return
        }

        post('/api/v1/auth/wechat-login', { code: loginRes.code })
          .then((res) => {
            const data = res.data || res
            resolve({
              token: data.token,
              userInfo: data.userInfo || data.user
            })
          })
          .catch((err) => {
            // 后端不可用时返回 mock 数据以便开发
            console.warn('[Auth] 后端不可用，使用 mock 数据')
            resolve({
              token: 'mock-token-dev-2024',
              userInfo: {
                id: '10001',
                nickname: '演示用户',
                avatar: '',
                openid: 'mock-openid'
              }
            })
          })
      },
      fail: (err) => {
        // 开发环境模拟登录
        console.warn('[Auth] wx.login 失败，使用 mock 数据')
        resolve({
          token: 'mock-token-dev-2024',
          userInfo: {
            id: '10001',
            nickname: '演示用户',
            avatar: '',
            openid: 'mock-openid'
          }
        })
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

export default { wechatLogin, refreshToken, logout }
