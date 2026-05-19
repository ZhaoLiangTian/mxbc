import request from '@/utils/request'

// 商品列表
export function getProductList(params) {
  return request.get('/product/list', { params })
}

// 商品详情
export function getProductDetail(id) {
  return request.get(`/product/${id}`)
}

// 创建商品
export function createProduct(data) {
  return request.post('/product/add', data)
}

// 更新商品
export function updateProduct(id, data) {
  return request.put(`/product/update/${id}`, data)
}

// 删除商品
export function deleteProduct(id) {
  return request.delete(`/product/${id}`)
}

// 商品统计
export function getProductCount(storeId) {
  return request.get('/product/count', { params: { storeId } })
}
