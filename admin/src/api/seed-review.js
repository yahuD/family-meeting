import { get, put } from './request'

/**
 * 获取种子用户申请列表
 */
export function getApplicants(params) {
  return get('/v1/profile/admin/seed/applicants', params)
}

/**
 * 审核种子用户
 * @param {number} userId
 * @param {object} data - { approved: true/false }
 */
export function reviewApplicant(userId, data) {
  return put(`/v1/profile/admin/seed/${userId}/review`, data)
}

export default { getApplicants, reviewApplicant }
