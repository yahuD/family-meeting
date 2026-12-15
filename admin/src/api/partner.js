import request from './request'

/** 号主列表（含每号注册数/测评完成数）；params.status 可选：active/paused/ended，不传=全部 */
export function getPartnerList(params) {
  return request.get('/v1/partners/admin/list', params)
}

/** 归因总览统计 */
export function getPartnerStats() {
  return request.get('/v1/partners/admin/stats')
}

/** 新增号主：按合作形态自动分配归因短码 */
export function createPartner(data) {
  return request.post('/v1/partners/admin', data)
}

/** 更新号主名称/备注 */
export function updatePartner(id, data) {
  return request.put(`/v1/partners/admin/${id}`, data)
}

/** 启用/停用号主 */
export function updatePartnerStatus(id, status) {
  return request.post(`/v1/partners/admin/${id}/status`, { status })
}
