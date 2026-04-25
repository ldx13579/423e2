import request from '@/utils/request'

export function getUserPoints(userId) {
  return request({
    url: `/points/balance/${userId}`,
    method: 'get'
  })
}

export function scanPoints(data) {
  return request({
    url: '/points/scan',
    method: 'post',
    data
  })
}

export function getUserPointsRecord(params) {
  return request({
    url: `/points/records/${params.userId}`,
    method: 'get',
    params
  })
}

export function getRecentPointsRecord(userId, limit) {
  return request({
    url: `/points/recent/${userId}`,
    method: 'get',
    params: { limit }
  })
}

export function getAvailableProducts() {
  return request({
    url: '/exchange/products',
    method: 'get'
  })
}

export function getProductPage(params) {
  return request({
    url: '/exchange/products/page',
    method: 'get',
    params
  })
}

export function getProductDetail(id) {
  return request({
    url: `/exchange/products/${id}`,
    method: 'get'
  })
}

export function exchangeProduct(data) {
  return request({
    url: '/exchange/exchange',
    method: 'post',
    data
  })
}

export function getUserExchangeRecord(params) {
  return request({
    url: `/exchange/records/${params.userId}`,
    method: 'get',
    params
  })
}

export function getExchangeDetail(id) {
  return request({
    url: `/exchange/records/detail/${id}`,
    method: 'get'
  })
}
