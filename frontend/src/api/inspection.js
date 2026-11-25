import request from '../utils/request'

export function getInspectionPage(params) {
  return request.get('/inspection/page', { params })
}
export function addInspection(data) {
  return request.post('/inspection', data)
}
export function updateInspection(data) {
  return request.put('/inspection', data)
}
export function deleteInspection(id) {
  return request.delete('/inspection/' + id)
}
