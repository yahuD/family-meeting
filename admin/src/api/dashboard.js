import { get } from './request'

export function getDashboardStats() {
  return get('/v1/dashboard/stats')
}

export function getParentTypeDashboardStats() {
  return get('/v1/dashboard/parent-type-stats')
}

export default { getDashboardStats, getParentTypeDashboardStats }
