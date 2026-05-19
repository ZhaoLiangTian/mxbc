import request from '@/utils/request'

export function getSpecificationList(params) {
  return request.get('/specification/list', { params })
}

export function getSpecificationDetail(id) {
  return request.get(`/specification/${id}`)
}

export function createSpecification(data) {
  return request.post('/specification/add', data)
}

export function updateSpecification(id, data) {
  return request.put(`/specification/update/${id}`, data)
}

export function deleteSpecification(id) {
  return request.delete(`/specification/${id}`)
}

export function getSpecificationsByProduct(productId) {
  return request.get('/specification/by-product', { params: { productId } })
}
