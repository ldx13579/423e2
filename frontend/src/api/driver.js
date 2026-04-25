import request from '@/utils/request'

export function getAvailableDrivers() {
  return request({
    url: '/driver/available',
    method: 'get'
  })
}

export function getDriverPage(params) {
  return request({
    url: '/driver/page',
    method: 'get',
    params
  })
}

export function getDriverById(id) {
  return request({
    url: `/driver/${id}`,
    method: 'get'
  })
}

export function addDriver(data) {
  return request({
    url: '/driver',
    method: 'post',
    data
  })
}

export function updateDriver(data) {
  return request({
    url: '/driver',
    method: 'put',
    data
  })
}

export function deleteDriver(id) {
  return request({
    url: `/driver/${id}`,
    method: 'delete'
  })
}

export function updateDriverStatus(id, status) {
  return request({
    url: `/driver/status/${id}`,
    method: 'put',
    params: { status }
  })
}
