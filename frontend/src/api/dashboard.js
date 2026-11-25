import request from '../utils/request'

export function getStatistics() {
  return request.get('/dashboard/statistics')
}
export function getCostTrend() {
  return request.get('/dashboard/costTrend')
}
export function getVehicleStatus() {
  return request.get('/dashboard/vehicleStatus')
}
export function getCostDistribution() {
  return request.get('/dashboard/costDistribution')
}
export function getDeptUsageRank() {
  return request.get('/dashboard/deptUsageRank')
}
export function getViolationTypeStats() {
  return request.get('/dashboard/violationTypeStats')
}
export function getMonthlyUsageTrend() {
  return request.get('/dashboard/monthlyUsageTrend')
}
