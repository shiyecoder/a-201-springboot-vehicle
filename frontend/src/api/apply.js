import request from '../utils/request'

export function getApplyPage(params) {
  return request.get('/apply/page', { params })
}
export function getMyApply(params) {
  return request.get('/apply/my', { params })
}
export function getPendingList(params) {
  return request.get('/apply/pending', { params })
}
export function getApprovedList(params) {
  return request.get('/apply/approved', { params })
}
export function submitApply(data) {
  return request.post('/apply', data)
}
export function approveApply(id, data) {
  return request.put('/apply/approve/' + id, data)
}
export function rejectApply(id, data) {
  return request.put('/apply/reject/' + id, data)
}
export function cancelApply(id) {
  return request.put('/apply/cancel/' + id)
}
export function returnVehicle(id, data) {
  return request.put('/apply/return/' + id, data)
}
