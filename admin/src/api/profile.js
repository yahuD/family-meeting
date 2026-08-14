import request from './request'

/**
 * 管理端：指定用户成长雷达数据（7 维度调试端点）
 */
export function getAdminRadar(userId) {
  return request.get(`/v1/profile/admin/radar/${userId}`)
}
