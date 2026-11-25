import request from '../utils/request'

export function getMenuTree() {
  return request.get('/sys/menu/tree')
}
export function getUserMenuTree() {
  return request.get('/sys/menu/userTree')
}
export function getAllMenus() {
  return request.get('/sys/menu/all')
}
export function addMenu(data) {
  return request.post('/sys/menu', data)
}
export function updateMenu(data) {
  return request.put('/sys/menu', data)
}
export function deleteMenu(id) {
  return request.delete('/sys/menu/' + id)
}
