import request from '@/utils/request'

export function createAppointment(data) {
  return request({
    url: '/appointment/create',
    method: 'post',
    data
  })
}

export function getUserAppointments(params) {
  return request({
    url: `/appointment/list/${params.userId}`,
    method: 'get',
    params
  })
}

export function getAppointmentDetail(id) {
  return request({
    url: `/appointment/${id}`,
    method: 'get'
  })
}

export function updateAppointmentStatus(id, status, remark) {
  return request({
    url: `/appointment/status/${id}`,
    method: 'put',
    params: { status, remark }
  })
}

export function cancelAppointment(id, reason) {
  return request({
    url: `/appointment/cancel/${id}`,
    method: 'post',
    params: { reason }
  })
}
