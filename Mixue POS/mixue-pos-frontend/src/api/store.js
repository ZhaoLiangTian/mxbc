import request from '@/utils/request'

// 店铺列表
export function getStoreList(params) {
  return request.get('/store/list', { params })
}

// 店铺详情
export function getStoreDetail(id) {
  return request.get(`/store/${id}`)
}

// 创建店铺
export function createStore(data) {
  return request.post('/store/add', data)
}

// 更新店铺
export function updateStore(id, data) {
  return request.put(`/store/update/${id}`, data)
}

// 删除店铺
export function deleteStore(id) {
  return request.delete(`/store/${id}`)
}

// 切换店铺状态
export function toggleStoreStatus(id, data) {
  return request.put(`/store/status/${id}`, data)
}

// 附近店铺搜索
export function getNearbyStores(params) {
  return request.get('/store/nearby', { params })
}
