import request from '../utils/request'

export function getViolationPage(params) {
  return request.get('/violation/page', { params })
}
export function addViolation(data) {
  return request.post('/violation', data)
}
export function handleViolation(id) {
  return request.put('/violation/handle/' + id)
}
