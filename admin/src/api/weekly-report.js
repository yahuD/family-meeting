import { get } from './request'

export function getReportList(params) {
  return get('/v1/weekly-report/admin/list', params)
}

export function getReportDetail(id) {
  return get(`/v1/weekly-report/admin/${id}`)
}
