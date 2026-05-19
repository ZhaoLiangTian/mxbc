import request from '@/utils/request'

// 用户列表
export function getUserList(params) {
  return request.get('/user/list', { params })
}

// 用户详情
export function getUserDetail(id) {
  return request.get(`/user/${id}`)
}

// 更新用户信息
export function updateUser(id, data) {
  return request.put(`/user/update/${id}`, data)
}

// 用户信息（当前登录用户）
export function getUserInfo() {
  return request.get('/user/info')
}

// 切换用户状态
export function toggleUserStatus(id, data) {
  return request.put(`/user/status/${id}`, data)
}
