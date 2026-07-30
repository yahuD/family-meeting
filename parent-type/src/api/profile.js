/**
 * 用户资料 API
 */
import { get, post, put, del, upload } from './request'

/**
 * 获取用户资料
 */
export function getProfile() {
  return get('/api/v1/profile')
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

/**
 * 获取用户家庭画像
 */
export function getAiProfile() {
  return get('/api/v1/profile/ai-profile')
}

/**
 * 获取成长雷达数据（7 维度聚合）
 */
export function getRadarData() {
  return get('/api/v1/profile/radar')
}

/**
 * 上传头像
 */
export function uploadAvatar(filePath) {
  return upload('/api/common/upload', filePath)
}

export default { getProfile, updateProfile, addChild, updateChild, deleteChild, getRadarData, uploadAvatar }
