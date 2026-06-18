import { get, post, put, del } from './request'

// ── 挑战模板管理（管理端）──
export function getTemplates(params) {
  return get('/v1/challenges/admin/templates', params)
}

export function getTemplateDetail(id) {
  return get(`/v1/challenges/admin/templates/${id}`)
}

export function createTemplate(data) {
  return post('/v1/challenges/admin/templates', data)
}

export function updateTemplate(id, data) {
  return put(`/v1/challenges/admin/templates/${id}`, data)
}

export function deleteTemplate(id) {
  return del(`/v1/challenges/admin/templates/${id}`)
}

export function toggleTemplateStatus(id) {
  return put(`/v1/challenges/admin/templates/${id}/toggle`)
}

// ── 挑战记录管理（管理端）──
export function getRecords(params) {
  return get('/v1/challenges/admin/records', params)
}

export function getRecordDetail(id) {
  return get(`/v1/challenges/admin/records/${id}`)
}

export function getCheckins(recordId) {
  return get(`/v1/challenges/admin/records/${recordId}/checkins`)
}
