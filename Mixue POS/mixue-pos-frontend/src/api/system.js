import request from '@/utils/request'

// 日志列表
export function getLogList(params) {
  return request.get('/log/list', { params })
}

// 配置列表
export function getConfigList(params) {
  return request.get('/config/list', { params })
}

// 查询配置
export function getConfig(configKey) {
  return request.get(`/config/${configKey}`)
}

// 修改配置
export function updateConfig(data) {
  return request.put('/config/update', data)
}

// 批量查询配置
export function getBatchConfigs(keys) {
  return request.get('/config/batch', { params: { keys } })
}

// 新增配置
export function createConfig(data) {
  return request.post('/config/add', data)
}

// 删除配置
export function deleteConfig(id) {
  return request.delete(`/config/${id}`)
}
