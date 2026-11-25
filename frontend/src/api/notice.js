import request from '../utils/request'

export function getNoticePage(params) {
  return request.get('/sys/notice/page', { params })
}
export function getNoticeDetail(id) {
  return request.get('/sys/notice/' + id)
}
export function addNotice(data) {
  return request.post('/sys/notice', data)
}
export function updateNotice(data) {
  return request.put('/sys/notice', data)
}
export function deleteNotice(id) {
  return request.delete('/sys/notice/' + id)
}
