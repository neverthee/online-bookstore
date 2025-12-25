import http from './http'

export const customerLogin = (payload) =>
  http.post('/auth/customer/login', payload)

export const adminLogin = (payload) =>
  http.post('/auth/admin/login', payload)

