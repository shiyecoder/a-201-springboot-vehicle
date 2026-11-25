import request from '../utils/request'

export function getLogPage(params) {
  return request.get('/sys/log/page', { params })
}
export function deleteLog(id) {
  return request.delete('/sys/log/' + id)
}
export function cleanLog() {
  return request.delete('/sys/log/clean')
}
