import request from '../utils/request'

export function exportApply(params) {
  return request.get('/export/apply', { params, responseType: 'blob' })
}
export function exportRepair() {
  return request.get('/export/repair', { responseType: 'blob' })
}
export function exportViolation() {
  return request.get('/export/violation', { responseType: 'blob' })
}
