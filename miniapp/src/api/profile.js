/**
 * 用户资料 API
 */
import { get, post, put, del } from './request'

/**
 * 获取用户资料
 */
export function getProfile() {
  return get('/api/v1/profile').catch(() => ({
    code: 200,
    data: {
      id: '10001',
      nickname: '演示用户',
      avatar: '',
      phone: '138****0000',
      children: [
        { id: 'c1', name: '小明', age: 7, gender: 'boy', avatar: '👦' },
        { id: 'c2', name: '小红', age: 4, gender: 'girl', avatar: '👧' }
      ]
    }
  }))
}

/**
 * 更新用户资料
 */
export function updateProfile(data) {
  return put('/api/v1/profile', data)
}

/**
 * 添加孩子
 */
export function addChild(data) {
  return post('/api/v1/users/children', data)
}

/**
 * 更新孩子信息
 */
export function updateChild(id, data) {
  return put(`/api/v1/users/children/${id}`, data)
}

/**
 * 删除孩子
 */
export function deleteChild(id) {
  return del(`/api/v1/users/children/${id}`)
}

export default { getProfile, updateProfile, addChild, updateChild, deleteChild }
