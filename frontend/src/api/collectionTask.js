import request from '@/utils/request'

export function createTask(data) {
  return request({
    url: '/collection-task/create',
    method: 'post',
    data
  })
}

export function assignTask(data) {
  return request({
    url: '/collection-task/assign',
    method: 'post',
    data
  })
}

export function getTaskPage(params) {
  return request({
    url: '/collection-task/page',
    method: 'get',
    params
  })
}

export function getTaskDetail(id) {
  return request({
    url: `/collection-task/${id}`,
    method: 'get'
  })
}

export function startTask(id) {
  return request({
    url: `/collection-task/start/${id}`,
    method: 'post'
  })
}

export function completeTask(id, remark) {
  return request({
    url: `/collection-task/complete/${id}`,
    method: 'post',
    params: { remark }
  })
}

export function cancelTask(id, reason) {
  return request({
    url: `/collection-task/cancel/${id}`,
    method: 'post',
    params: { reason }
  })
}

export function autoGenerateTasks() {
  return request({
    url: '/collection-task/auto-generate',
    method: 'post'
  })
}
