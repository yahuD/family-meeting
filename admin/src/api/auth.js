import request from './request'

export function login(username, password, code, uuid) {
  return request({
    url: '/login',
    method: 'post',
    data: { username, password, code, uuid }
  })
}

export function logout() {
  return request({
    url: '/logout',
    method: 'post'
  })
}

export function getUserInfo() {
  return request({
    url: '/system/user/profile',
    method: 'get'
  })
}

export function getCaptcha() {
  return request({
    url: '/captchaImage',
    method: 'get'
  })
}

export function updatePassword(data) {
  return request({
    url: '/system/user/profile/updatePwd',
    method: 'put',
    data
  })
}
