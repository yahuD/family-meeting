import request from './request'

// Login via RuoYi system auth (/login outside /api)
export function login(username, password, code, uuid) {
  return request({
    url: '/login',
    method: 'post',
    data: { username, password, code, uuid },
    baseURL: ''
  })
}

export function logout() {
  return request({
    url: '/logout',
    method: 'post',
    baseURL: ''
  })
}

export function getUserInfo() {
  return request({
    url: '/system/user/profile',
    method: 'get',
    baseURL: ''
  })
}

export function getCaptcha() {
  return request({
    url: '/captchaImage',
    method: 'get',
    baseURL: ''
  })
}

export function updatePassword(data) {
  return request({
    url: '/system/user/profile/updatePwd',
    method: 'put',
    data,
    baseURL: ''
  })
}
