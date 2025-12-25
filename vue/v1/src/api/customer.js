import http from './http'

// 图书列表查询
export const fetchBooks = (params) => http.get('/customer/books', { params })

// 图书详情（按书名）
export const fetchBookDetail = (title) => http.get(`/customer/books/${encodeURIComponent(title)}`)

// 创建订单
export const createOrder = (payload) => http.post('/customer/orders', payload)

// 订单列表
export const fetchOrders = (params) => http.get('/customer/orders', { params })

// 订单详情
export const fetchOrderDetail = (orderId) => http.get(`/customer/orders/${orderId}`)

// 余额/授信支付
export const payOrder = (orderId) => http.post(`/customer/orders/${orderId}/pay`)

// 发货记录查询
export const fetchDeliveries = (orderId) => http.get(`/customer/orders/${orderId}/deliveries`)

// 缺书登记
export const createShortage = (payload) => http.post('/customer/shortages', payload)

// 账户充值
export const recharge = (payload) => http.post('/customer/recharge', payload)

