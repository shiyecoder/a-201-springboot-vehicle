import request from '../utils/request'

export function getRepairPage(params) {
  return request.get('/repair/page', { params })
}
export function getRepairDetail(id) {
  return request.get('/repair/' + id)
}
export function addRepair(data) {
  return request.post('/repair', data)
}
export function completeRepair(id, data) {
  return request.put('/repair/complete/' + id, data)
}
