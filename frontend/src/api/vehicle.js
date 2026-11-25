import request from '../utils/request'

export function getVehiclePage(params) {
  return request.get('/vehicle/page', { params })
}
export function getVehicleDetail(id) {
  return request.get('/vehicle/' + id)
}
export function addVehicle(data) {
  return request.post('/vehicle', data)
}
export function updateVehicle(data) {
  return request.put('/vehicle', data)
}
export function deleteVehicle(id) {
  return request.delete('/vehicle/' + id)
}
export function scrapVehicle(id, scrapReason) {
  return request.put('/vehicle/scrap/' + id, null, { params: { scrapReason } })
}
export function getIdleVehicles() {
  return request.get('/vehicle/idle')
}
