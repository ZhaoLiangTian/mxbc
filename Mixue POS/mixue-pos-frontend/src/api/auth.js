import request from '@/utils/request'

// 获取 RSA 公钥
export function getPublicKey() {
  return request.get('/auth/public-key')
}

// 管理员登录
export function adminLogin(data) {
  return request.post('/auth/admin/login', data)
}

// 店员登录
export function clerkLogin(data) {
  return request.post('/auth/clerk/login', data)
}
