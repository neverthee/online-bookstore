import axios from 'axios'

const http = axios.create({
  baseURL: '/api',
  timeout: 15000,
})

// 在请求前自动携带本地存储的 Token（顾客优先，其次管理员）
http.interceptors.request.use((config) => {
  const customerToken = localStorage.getItem('customerToken')
  const adminToken = localStorage.getItem('adminToken')
  const token = customerToken || adminToken
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 简单的响应包装：直接返回 response.data
http.interceptors.response.use(
  (res) => res.data,
  (err) => {
    const message = err?.response?.data?.msg || err.message || '请求失败'
    return Promise.reject(new Error(message))
  }
)

export default http

