import request from '@/utils/request'

export function getGarbageTypes() {
  return request({
    url: '/garbage/types',
    method: 'get'
  })
}

export function getGarbageList(params) {
  return request({
    url: '/garbage/list',
    method: 'get',
    params
  })
}

export function searchGarbage(keyword) {
  return request({
    url: '/garbage/search',
    method: 'get',
    params: { keyword }
  })
}

export function voiceSearchGarbage(voiceText) {
  return request({
    url: '/garbage/voice-search',
    method: 'get',
    params: { voiceText }
  })
}

export function getGarbageDetail(id) {
  return request({
    url: `/garbage/${id}`,
    method: 'get'
  })
}
