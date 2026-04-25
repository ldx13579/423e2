import request from '@/utils/request'

export function getAllDropPoints() {
  return request({
    url: '/drop-point/list',
    method: 'get'
  })
}

export function getDropPointPage(params) {
  return request({
    url: '/drop-point/page',
    method: 'get',
    params
  })
}

export function getDropPointDetail(id) {
  return request({
    url: `/drop-point/${id}`,
    method: 'get'
  })
}

export function getDropPointStatus(id) {
  return request({
    url: `/drop-point/status/${id}`,
    method: 'get'
  })
}
