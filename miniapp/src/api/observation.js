/**
 * 观察记录 API
 */
import { get, post, put, del, upload } from './request'

export function create(data) {
  return post('/api/v1/observations', data)
}

export function list(date) {
  const params = date ? { date } : {}
  return get('/api/v1/observations', params)
}

export function update(id, data) {
  return put(`/api/v1/observations/${id}`, data)
}

export function remove(id) {
  return del(`/api/v1/observations/${id}`)
}

export function hasTodayRecord() {
  return get('/api/v1/observations/today-check')
}

export function uploadImage(filePath) {
  return upload('/api/v1/observations/upload-image', filePath)
}

export function getReferencedIds() {
  return get('/api/v1/observations/referenced-ids')
}

export default { create, list, update, remove, hasTodayRecord, uploadImage, getReferencedIds }
