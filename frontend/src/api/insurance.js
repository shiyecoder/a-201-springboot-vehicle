import request from '../utils/request'

export function getInsurancePage(params) {
  return request.get('/insurance/page', { params })
}
export function addInsurance(data) {
  return request.post('/insurance', data)
}
export function updateInsurance(data) {
  return request.put('/insurance', data)
}
export function deleteInsurance(id) {
  return request.delete('/insurance/' + id)
}
