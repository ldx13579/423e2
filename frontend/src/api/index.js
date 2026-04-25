import request from './request'

export const garbageApi = {
  getCategories: () => request.get('/garbage/categories'),
  getCategoryById: (id) => request.get(`/garbage/categories/${id}`),
  getItemsByCategory: (categoryId) => request.get(`/garbage/categories/${categoryId}/items`),
  getItemById: (id) => request.get(`/garbage/items/${id}`),
  search: (keyword) => request.get('/garbage/search', { params: { keyword } }),
  voiceSearch: (voiceText) => request.post('/garbage/voice-search', { voiceText })
}

export const disposalPointApi = {
  getAll: () => request.get('/disposal-points'),
  getById: (id) => request.get(`/disposal-points/${id}`),
  getNearby: (latitude, longitude, radius) => request.get('/disposal-points/nearby', {
    params: { latitude, longitude, radius }
  }),
  updateFillStatus: (id, status) => request.put(`/disposal-points/${id}/fill-status`, null, {
    params: { status }
  })
}

export const pointsApi = {
  getBalance: (userId) => request.get(`/points/balance/${userId}`),
  getUser: (userId) => request.get(`/points/user/${userId}`),
  getHistory: (userId) => request.get(`/points/history/${userId}`),
  earnPoints: (data) => request.post('/points/earn', data)
}

export const pointsProductApi = {
  getAll: () => request.get('/points-products'),
  getById: (id) => request.get(`/points-products/${id}`),
  getByType: (type) => request.get(`/points-products/type/${type}`),
  exchange: (data) => request.post('/points-products/exchange', data),
  getExchangeHistory: (userId) => request.get(`/points-products/exchange/history/${userId}`)
}

export const appointmentApi = {
  create: (data) => request.post('/appointments', data),
  getById: (id) => request.get(`/appointments/${id}`),
  getUserAppointments: (userId) => request.get(`/appointments/user/${userId}`),
  getPending: () => request.get('/appointments/pending'),
  assign: (id, workerId) => request.put(`/appointments/${id}/assign`, null, {
    params: { workerId }
  }),
  accept: (id, workerId) => request.put(`/appointments/${id}/accept`, null, {
    params: { workerId }
  }),
  updateStatus: (id, status) => request.put(`/appointments/${id}/status`, null, {
    params: { status }
  }),
  cancel: (id, reason) => request.put(`/appointments/${id}/cancel`, { reason })
}

export const vehicleApi = {
  getAll: () => request.get('/vehicles'),
  getById: (id) => request.get(`/vehicles/${id}`),
  getAvailable: () => request.get('/vehicles/available'),
  create: (data) => request.post('/vehicles', data),
  update: (id, data) => request.put(`/vehicles/${id}`, data),
  updateStatus: (id, status) => request.put(`/vehicles/${id}/status`, null, {
    params: { status }
  }),
  updateLocation: (id, latitude, longitude) => request.put(`/vehicles/${id}/location`, null, {
    params: { latitude, longitude }
  })
}

export const collectionTaskApi = {
  getAll: () => request.get('/collection-tasks'),
  getById: (id) => request.get(`/collection-tasks/${id}`),
  getByStatus: (status) => request.get(`/collection-tasks/status/${status}`),
  create: (data) => request.post('/collection-tasks', data),
  generateFromOverflow: () => request.post('/collection-tasks/generate-from-overflow'),
  assign: (id, vehicleId, driverId) => request.put(`/collection-tasks/${id}/assign`, null, {
    params: { vehicleId, driverId }
  }),
  start: (id) => request.put(`/collection-tasks/${id}/start`),
  complete: (id) => request.put(`/collection-tasks/${id}/complete`),
  cancel: (id, reason) => request.put(`/collection-tasks/${id}/cancel`, { reason })
}
