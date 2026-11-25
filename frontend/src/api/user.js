import request from '../utils/request'

export function getUserPage(params) {
  return request.get('/sys/user/page', { params })
}
export function getUserInfo(id) {
  return request.get('/sys/user/' + id)
}
export function addUser(data) {
  return request.post('/sys/user', data)
}
export function updateUser(data) {
  return request.put('/sys/user', data)
}
export function deleteUser(id) {
  return request.delete('/sys/user/' + id)
}
export function resetPassword(id) {
  return request.put('/sys/user/resetPassword/' + id)
}
export function getCurrentUser() {
  return request.get('/sys/user/current')
}
export function updateProfile(data) {
  return request.put('/sys/user/profile', data)
}
export function updatePassword(data) {
  return request.put('/sys/user/password', data)
}
export function updateAvatar(data) {
  return request.put('/sys/user/avatar', data)
}
