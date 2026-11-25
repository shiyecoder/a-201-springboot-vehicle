import request from '../utils/request'

// 字典类型
export function getDictTypePage(params) {
  return request.get('/sys/dict/type/page', { params })
}
export function addDictType(data) {
  return request.post('/sys/dict/type', data)
}
export function updateDictType(data) {
  return request.put('/sys/dict/type', data)
}
export function deleteDictType(id) {
  return request.delete('/sys/dict/type/' + id)
}

// 字典数据
export function getDictDataByType(dictType) {
  return request.get('/sys/dict/data/' + dictType)
}
export function getDictDataPage(params) {
  return request.get('/sys/dict/data/page', { params })
}
export function addDictData(data) {
  return request.post('/sys/dict/data', data)
}
export function updateDictData(data) {
  return request.put('/sys/dict/data', data)
}
export function deleteDictData(id) {
  return request.delete('/sys/dict/data/' + id)
}
