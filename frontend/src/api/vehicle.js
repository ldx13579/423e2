import request from '@/utils/request'

export function getAvailableVehicles() {
  return request({
    url: '/vehicle/available',
    method: 'get'
  })
}

export function getVehiclePage(params) {
  return request({
    url: '/vehicle/page',
    method: 'get',
    params
  })
}

export function getVehicleById(id) {
  return request({
    url: `/vehicle/${id}`,
    method: 'get'
  })
}

export function addVehicle(data) {
  return request({
    url: '/vehicle',
    method: 'post',
    data
  })
}

export function updateVehicle(data) {
  return request({
    url: '/vehicle',
    method: 'put',
    data
  })
}

export function deleteVehicle(id) {
  return request({
    url: `/vehicle/${id}`,
    method: 'delete'
  })
}

export function updateVehicleStatus(id, status) {
  return request({
    url: `/vehicle/status/${id}`,
    method: 'put',
    params: { status }
  })
}
