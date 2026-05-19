import request from '@/utils/request'

// 订单列表
export function getOrderList(params) {
  return request.get('/order/list', { params })
}

// 店铺订单列表
export function getStoreOrderList(params) {
  return request.get('/order/store/list', { params })
}

// 订单详情
export function getOrderDetail(id) {
  return request.get(`/order/${id}`)
}

// 创建订单
export function createOrder(data) {
  return request.post('/order/create', data)
}

// 更新订单状态
export function updateOrderStatus(id, data) {
  return request.put(`/order/status/${id}`, data)
}

// 取消订单
export function cancelOrder(id) {
  return request.put(`/order/cancel/${id}`)
}

// 订单总额统计
export function getOrderAmountStatistics(storeId) {
  return request.get('/order/statistics/amount', { params: { storeId } })
}

// 订单数统计
export function getOrderCountStatistics(storeId) {
  return request.get('/order/statistics/count', { params: { storeId } })
}
