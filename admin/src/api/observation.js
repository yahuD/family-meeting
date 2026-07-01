import { get, del } from './request'

export function getRecords(params) {
  return get('/v1/observations/admin/list', params)
}

export function deleteRecord(id) {
  return del(`/v1/observations/admin/${id}`)
}

export function getStats() {
  return get('/v1/observations/admin/stats')
}
