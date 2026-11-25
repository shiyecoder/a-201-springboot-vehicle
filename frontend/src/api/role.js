import request from '../utils/request'

export function getRolePage(params) {
  return request.get('/sys/role/page', { params })
}
export function getAllRoles() {
  return request.get('/sys/role/all')
}
export function getRoleDetail(id) {
  return request.get('/sys/role/' + id)
}
export function addRole(data) {
  return request.post('/sys/role', data)
}
export function updateRole(data) {
  return request.put('/sys/role', data)
}
export function deleteRole(id) {
  return request.delete('/sys/role/' + id)
}
export function assignMenus(data) {
  return request.post('/sys/role/assignMenus', data)
}
