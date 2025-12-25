import http from './http'

// 3.1 图书列表（后台）
export const fetchAdminBooks = (params) => http.get('/admin/books', { params })

// 3.2 新增图书
export const createBook = (payload) => http.post('/admin/books', payload)

// 3.3 更新图书
export const updateBook = (bookId, payload) => http.put(`/admin/books/${bookId}`, payload)

// 3.4 删除图书
export const deleteBook = (bookId) => http.delete(`/admin/books/${bookId}`)

// 3.5 库存调整
export const adjustStock = (bookId, payload) => http.post(`/admin/books/${bookId}/stock`, payload)

// 3.6 缺书列表
export const fetchShortages = (params) => http.get('/admin/shortages', { params })

// 4.1 创建采购单
export const createPurchaseOrder = (payload) => http.post('/admin/purchase-orders', payload)

// 4.2 采购单列表（含明细）
export const fetchPurchaseOrders = (params) => http.get('/admin/purchase-orders', { params })

// 4.3 采购到货登记
export const receivePurchaseOrder = (poId, payload) => http.post(`/admin/purchase-orders/${poId}/receive`, payload)

// 5.1 供应商列表
export const fetchSuppliers = (params) => http.get('/admin/suppliers', { params })

// 5.2 新增供应商
export const createSupplier = (payload) => http.post('/admin/suppliers', payload)

// 5.3 更新供应商
export const updateSupplier = (supplierId, payload) => http.put(`/admin/suppliers/${supplierId}`, payload)

// 5.4 删除供应商
export const deleteSupplier = (supplierId) => http.delete(`/admin/suppliers/${supplierId}`)

// 6.1 客户列表
export const fetchCustomers = (params) => http.get('/admin/customers', { params })

// 7.1 管理端订单列表
export const fetchAdminOrders = (params) => http.get('/admin/orders', { params })

// 7.2 管理端发货登记
export const createAdminDelivery = (orderId, payload) => http.post(`/admin/orders/${orderId}/deliveries`, payload)

