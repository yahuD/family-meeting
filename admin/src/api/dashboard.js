import { get } from './request'

export function getDashboardStats() {
  return get('/v1/dashboard/stats')
}

export default { getDashboardStats }
