import request from '../utils/request'

export function getDriverPage(params) {
  return request.get('/driver/page', { params })
}
export function getDriverDetail(id) {
  return request.get('/driver/' + id)
}
export function addDriver(data) {
  return request.post('/driver', data)
}
export function updateDriver(data) {
  return request.put('/driver', data)
}
export function deleteDriver(id) {
  return request.delete('/driver/' + id)
}
export function getActiveDrivers() {
  return request.get('/driver/active')
}
