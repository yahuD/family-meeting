import { get, post, put, del } from './request'

// 挑战模板
export function getTemplates(params) {
  return get('/v1/challenges/templates', params)
}

export function getTemplateDetail(id) {
  return get(`/v1/challenges/templates/${id}`)
}

export function createTemplate(data) {
  return post('/v1/challenges/templates', data)
}

export function updateTemplate(id, data) {
  return put(`/v1/challenges/templates/${id}`, data)
}

export function deleteTemplate(id) {
  return del(`/v1/challenges/templates/${id}`)
}

// 挑战记录
export function getRecords(params) {
  return get('/v1/challenges/records', params)
}

export function getRecordDetail(id) {
  return get(`/v1/challenges/records/${id}`)
}

// 打卡记录
export function getCheckins(recordId) {
  return get(`/v1/challenges/records/${recordId}/checkins`)
}
