<script setup>
import { reactive, ref, watch, computed, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { customerLogin, adminLogin } from './api/auth'
import {
  fetchBooks,
  fetchBookDetail,
  createOrder,
  fetchOrders,
  fetchOrderDetail,
  payOrder,
  fetchDeliveries,
  createShortage,
  recharge,
} from './api/customer'
import {
  fetchAdminBooks,
  createBook,
  updateBook,
  deleteBook,
  adjustStock,
  fetchShortages,
  createPurchaseOrder,
  fetchPurchaseOrders,
  receivePurchaseOrder,
  fetchSuppliers,
  createSupplier,
  updateSupplier,
  deleteSupplier,
  fetchCustomers,
  fetchAdminOrders,
  createAdminDelivery,
} from './api/admin'
import { Reading } from '@element-plus/icons-vue'

// 登录/注册
const form = reactive({
  loginName: '',
  password: '',
  role: 'customer', // customer | admin
  address: '',
  phone: '',
})
const loading = ref(false)
const showRegisterExtra = ref(false) // 顾客未注册时再展示
const loginResult = ref(null)
const currentView = ref('login') // login | customer | admin
const currentSection = ref('menu') // menu | books | orderCreate | orders | shortage | recharge
const adminSection = ref('menu') // menu | bookManage | purchaseManage | supplierManage | customerManage | orderManage | shortageList
const sectionMenu = [
  { key: 'books', title: '图书查询', desc: '检索书籍并快速下单' },
  { key: 'orderCreate', title: '创建订单', desc: '填写收货信息并提交订单' },
  { key: 'orders', title: '订单管理', desc: '查看列表、详情与支付' },
  { key: 'shortage', title: '缺书登记', desc: '提交缺货书籍信息' },
  { key: 'recharge', title: '账户充值', desc: '为账户余额快速充值' },
]
const adminMenu = [
  { key: 'bookManage', title: '图书管理', desc: '查询、新增、更新、删除图书及库存调整' },
  { key: 'purchaseManage', title: '采购管理', desc: '创建采购单、查看列表、到货登记' },
  { key: 'supplierManage', title: '供应商管理', desc: '供应商列表、创建、编辑、删除' },
  { key: 'customerManage', title: '客户管理', desc: '后台查看客户列表' },
  { key: 'orderManage', title: '订单与发货', desc: '查看订单并进行发货登记' },
  { key: 'shortageList', title: '缺数列表', desc: '查看所有缺书记录' },
]
const customerProfile = reactive({
  token: '',
  customerId: '',
  customerName: '',
  creditLevelId: '',
  balance: null,
})
const adminProfile = reactive({
  token: '',
  adminId: '',
  realName: '',
  role: '',
})

watch(
  () => form.role,
  () => {
    showRegisterExtra.value = false
    form.address = ''
    form.phone = ''
    loginResult.value = null
  }
)

const saveToken = (key, token) => {
  if (token) localStorage.setItem(key, token)
}

const handleSubmit = async () => {
  if (!form.loginName || !form.password) {
    ElMessage.warning('请输入账号和密码')
    return
  }
  loading.value = true
  try {
    if (form.role === 'admin') {
      const res = await adminLogin({
        loginName: form.loginName,
        password: form.password,
      })
      if (res.code === 1) {
        loginResult.value = res.data
        currentView.value = 'admin'
        adminSection.value = 'menu'
        adminProfile.token = res.data?.token || ''
        adminProfile.adminId = res.data?.adminId || ''
        adminProfile.realName = res.data?.realName || ''
        adminProfile.role = res.data?.role || ''
        saveToken('adminToken', res.data?.token)
        ElMessage.success('管理员登录成功')
      } else {
        ElMessage.error(res.msg || '登录失败')
      }
      return
    }

    const payload = {
      loginName: form.loginName,
      password: form.password,
    }
    if (showRegisterExtra.value) {
      payload.register = true
      if (form.address) payload.address = form.address
      if (form.phone) payload.phone = form.phone
    }

    const res = await customerLogin(payload)
    if (res.code === 1) {
      loginResult.value = res.data
      currentView.value = 'customer'
      currentSection.value = 'books' // 默认显示图书查询
      customerProfile.token = res.data?.token || ''
      customerProfile.customerId = res.data?.customerId || ''
      customerProfile.customerName = res.data?.customerName || ''
      customerProfile.creditLevelId = res.data?.creditLevelId ?? ''
      customerProfile.balance = res.data?.balance ?? null
      saveToken('customerToken', res.data?.token)
      ElMessage.success(showRegisterExtra.value ? '注册并登录成功' : '登录成功')
      showRegisterExtra.value = false
      form.address = ''
      form.phone = ''
      // 自动加载图书列表
      await loadBooks()
    } else if (res.msg?.includes('未注册') && !showRegisterExtra.value) {
      showRegisterExtra.value = true
      ElMessage.info('检测到账号未注册，请补充手机号/地址后再次提交')
    } else {
      ElMessage.error(res.msg || '登录失败')
    }
  } catch (error) {
    ElMessage.error(error.message || '请求失败')
  } finally {
    loading.value = false
  }
}

const isCustomerLogin = computed(() => !!customerProfile.token)

// 图书查询
const bookQuery = reactive({ keyword: '', publisher: '', page: 1, size: 5 })
const bookList = ref([])
const bookTotal = ref(0)
const bookLoading = ref(false)
const bookDetail = ref(null)
const bookDetailVisible = ref(false)
const loadBooks = async () => {
  if (!isCustomerLogin.value) {
    ElMessage.warning('请先完成顾客登录')
    return
  }
  bookLoading.value = true
  try {
    const res = await fetchBooks(bookQuery)
    if (res.code === 1) {
      bookList.value = res.data?.list || []
      bookTotal.value = res.data?.total || 0
    } else {
      ElMessage.error(res.msg || '查询失败')
    }
  } catch (err) {
    ElMessage.error(err.message)
  } finally {
    bookLoading.value = false
  }
}

const handleBookDetail = async (title) => {
  if (!title) return
  if (!isCustomerLogin.value) {
    ElMessage.warning('请先完成顾客登录')
    return
  }
  try {
    const res = await fetchBookDetail(title)
    if (res.code === 1) {
      bookDetail.value = res.data
      bookDetailVisible.value = true
    } else {
      ElMessage.error(res.msg || '获取详情失败')
    }
  } catch (err) {
    ElMessage.error(err.message)
  }
}

// 创建订单
const orderForm = reactive({
  shipAddress: '',
  receiverName: '',
  receiverPhone: '',
  items: [{ bookId: '', qty: 1, price: null }],
})
const orderLoading = ref(false)
const orderResult = ref(null)

// 信用等级信息配置
const creditLevelConfig = {
  1: { discount: 0.10, name: '一级', allowOverdraft: false, overdraftLimit: null, description: '10%折扣，不能透支' },
  2: { discount: 0.15, name: '二级', allowOverdraft: false, overdraftLimit: null, description: '15%折扣，不能透支' },
  3: { discount: 0.15, name: '三级', allowOverdraft: true, overdraftLimit: '有额度限制', description: '15%折扣，可先发书再付款，透支有额度限制' },
  4: { discount: 0.20, name: '四级', allowOverdraft: true, overdraftLimit: '有额度限制', description: '20%折扣，可先发书再付款，透支有额度限制' },
  5: { discount: 0.25, name: '五级', allowOverdraft: true, overdraftLimit: '无额度限制', description: '25%折扣，可先发书再付款，透支无额度限制' },
}

// 获取当前用户的信用等级信息
const currentCreditInfo = computed(() => {
  const levelId = customerProfile.creditLevelId
  if (!levelId || !creditLevelConfig[levelId]) {
    return null
  }
  return {
    levelId,
    ...creditLevelConfig[levelId],
  }
})

// 计算订单总价（实时）
const orderTotal = computed(() => {
  let totalAmount = 0
  orderForm.items.forEach((item) => {
    if (item.price && item.qty) {
      totalAmount += item.price * item.qty
    }
  })
  
  const discountRate = currentCreditInfo.value?.discount || 0
  const discount = totalAmount * discountRate
  const netAmount = totalAmount - discount
  
  return {
    totalAmount: Number(totalAmount.toFixed(2)),
    discount: Number(discount.toFixed(2)),
    netAmount: Number(netAmount.toFixed(2)),
  }
})

const addItem = () => {
  orderForm.items.push({ bookId: '', qty: 1, price: null })
}
const removeItem = (index) => {
  if (orderForm.items.length === 1) return
  orderForm.items.splice(index, 1)
}

const handleCreateOrder = async () => {
  if (!isCustomerLogin.value) {
    ElMessage.warning('请先完成顾客登录')
    return
  }
  if (!orderForm.shipAddress || !orderForm.receiverName || !orderForm.receiverPhone) {
    ElMessage.warning('收货信息必填')
    return
  }
  if (!orderForm.items.length) {
    ElMessage.warning('请至少添加一条明细')
    return
  }
  orderLoading.value = true
  try {
    const res = await createOrder(orderForm)
    if (res.code === 1) {
      orderResult.value = res.data
      ElMessage.success('订单创建成功')
      // 更新余额显示
      await refreshBalance()
    } else {
      ElMessage.error(res.msg || '下单失败')
    }
  } catch (err) {
    ElMessage.error(err.message)
  } finally {
    orderLoading.value = false
  }
}

// 订单列表/详情/支付/发货
const ordersQuery = reactive({ status: '', page: 1, size: 5 })
const orders = ref([])
const ordersTotal = ref(0)
const ordersLoading = ref(false)
const orderDetail = ref(null)
const deliveries = ref([])

const loadOrders = async () => {
  if (!isCustomerLogin.value) {
    ElMessage.warning('请先登录')
    return
  }
  ordersLoading.value = true
  try {
    const res = await fetchOrders(ordersQuery)
    if (res.code === 1) {
      orders.value = res.data?.list || []
      ordersTotal.value = res.data?.total || 0
    } else {
      ElMessage.error(res.msg || '获取订单失败')
    }
  } catch (err) {
    ElMessage.error(err.message)
  } finally {
    ordersLoading.value = false
  }
}

const viewOrderDetail = async (orderId) => {
  if (!orderId) return
  try {
    const res = await fetchOrderDetail(orderId)
    if (res.code === 1) {
      orderDetail.value = res.data
    } else {
      ElMessage.error(res.msg || '获取订单详情失败')
    }
  } catch (err) {
    ElMessage.error(err.message)
  }
}

const viewDeliveries = async (orderId) => {
  if (!orderId) return
  try {
    const res = await fetchDeliveries(orderId)
    if (res.code === 1) {
      deliveries.value = res.data || []
    } else {
      ElMessage.error(res.msg || '获取发货记录失败')
    }
  } catch (err) {
    ElMessage.error(err.message)
  }
}

const handlePay = async (orderId) => {
  if (!orderId) return
  try {
    await ElMessageBox.confirm('确认余额/授信支付该订单吗？', '提示', { type: 'warning' })
    const res = await payOrder(orderId)
    if (res.code === 1) {
      ElMessage.success('支付成功')
      await loadOrders()
      await viewOrderDetail(orderId)
      await refreshBalance()
    } else {
      ElMessage.error(res.msg || '支付失败')
    }
  } catch (err) {
    if (err !== 'cancel') ElMessage.error(err.message || '支付失败')
  }
}

// 缺书登记
const shortageForm = reactive({ title: '', qty: 1 })
const shortageLoading = ref(false)
const shortageResult = ref(null)
const handleShortage = async () => {
  if (!isCustomerLogin.value) {
    ElMessage.warning('请先完成顾客登录')
    return
  }
  if (!shortageForm.title || !shortageForm.title.trim()) {
    ElMessage.warning('请输入缺书书名')
    return
  }
  if (!shortageForm.qty || shortageForm.qty <= 0) {
    ElMessage.warning('请输入大于0的缺书数量')
    return
  }
  shortageLoading.value = true
  try {
    const payload = { title: shortageForm.title.trim(), qty: shortageForm.qty }
    const res = await createShortage(payload)
    if (res.code === 1) {
      shortageResult.value = res.data
      ElMessage.success('缺书登记成功')
    } else {
      ElMessage.error(res.msg || '登记失败')
    }
  } catch (err) {
    ElMessage.error(err.message)
  } finally {
    shortageLoading.value = false
  }
}

// 充值
const rechargeForm = reactive({ amount: null, paymentMethod: '微信' })
const rechargeLoading = ref(false)
const rechargeResult = ref(null)
const handleRecharge = async () => {
  if (!isCustomerLogin.value) {
    ElMessage.warning('请先登录')
    return
  }
  if (!rechargeForm.amount || rechargeForm.amount <= 0) {
    ElMessage.warning('请输入大于0的金额')
    return
  }
  rechargeLoading.value = true
  try {
    const res = await recharge(rechargeForm)
    if (res.code === 1) {
      rechargeResult.value = res.data
      customerProfile.balance = res.data?.balance ?? customerProfile.balance
      ElMessage.success('充值成功')
    } else {
      ElMessage.error(res.msg || '充值失败')
    }
  } catch (err) {
    ElMessage.error(err.message)
  } finally {
    rechargeLoading.value = false
  }
}

// 小工具：刷新余额（调用订单/充值后使用）
const refreshBalance = async () => {
  if (!orders.value.length) return
  // 后端未提供单独余额接口，这里复用订单详情返回的余额字段（若后端有，建议改成 /me）
  // 为避免多余请求，这里直接返回，不做操作
}

// 从图书列表跳转到下单区并预填
const goToOrderWithBook = (book) => {
  if (!isCustomerLogin.value) {
    ElMessage.warning('请先完成顾客登录')
    return
  }
  currentSection.value = 'orderCreate'
  orderForm.items = [{ bookId: book.bookId, qty: 1, price: book.price }]
  nextTick(() => {
    const el = document.getElementById('order-section')
    if (el) el.scrollIntoView({ behavior: 'smooth', block: 'start' })
  })
}

const enterSection = async (key) => {
  currentSection.value = key
  if (key === 'orders') {
    await loadOrders()
  }
  if (key === 'books') {
    // 如果还没有加载过图书列表，则加载
    if (!bookList.value.length) {
      await loadBooks()
    }
  }
}

// 顾客端登录后默认显示图书查询
watch(() => currentView.value, (newVal) => {
  if (newVal === 'customer' && currentSection.value === 'menu') {
    currentSection.value = 'books'
    if (!bookList.value.length) {
      loadBooks()
    }
  }
})

const backToMenu = () => {
  currentSection.value = 'menu'
}

const backToAdminMenu = () => {
  adminSection.value = 'menu'
}

const backToLogin = () => {
  // 清除登录结果
  loginResult.value = null
  // 清除用户信息
  customerProfile.token = ''
  customerProfile.customerId = ''
  customerProfile.customerName = ''
  customerProfile.creditLevelId = ''
  customerProfile.balance = null
  adminProfile.token = ''
  adminProfile.adminId = ''
  adminProfile.realName = ''
  adminProfile.role = ''
  // 清除localStorage中的token
  localStorage.removeItem('customerToken')
  localStorage.removeItem('adminToken')
  // 重置视图
  currentView.value = 'login'
  currentSection.value = 'menu'
  adminSection.value = 'menu'
  // 重置表单
  form.loginName = ''
  form.password = ''
  form.address = ''
  form.phone = ''
  showRegisterExtra.value = false
}

const enterAdminSection = async (key) => {
  adminSection.value = key
  if (key === 'bookManage') {
    await loadAdminBooks()
  }
  if (key === 'purchaseManage') {
    await Promise.all([loadPurchaseOrders(), loadSuppliers(true)])
  }
  if (key === 'supplierManage') {
    await loadSuppliers()
  }
  if (key === 'customerManage') {
    await loadCustomers()
  }
  if (key === 'orderManage') {
    await loadAdminOrders()
  }
  if (key === 'shortageList') {
    await loadShortageList()
  }
}

const isAdminLogin = computed(() => !!adminProfile.token)

// 管理员端：图书管理
const adminBookQuery = reactive({ keyword: '', publisher: '', page: 1, size: 10 })
const adminBookList = ref([])
const adminBookTotal = ref(0)
const adminBookLoading = ref(false)
const bookFormVisible = ref(false)
const bookFormMode = ref('create') // create | edit
const editingBookId = ref('')
const bookForm = reactive({
  bookId: '',
  title: '',
  author1: '',
  publisher: '',
  price: null,
  seriesName: '',
  volumeNo: null,
  author2: '',
  author3: '',
  author4: '',
  keywords: '',
  coverImage: '',
  stockQty: 0,
  suppliers: '',
  locationCode: '',
})

const loadAdminBooks = async () => {
  adminBookLoading.value = true
  try {
    const res = await fetchAdminBooks(adminBookQuery)
    if (res.code === 1) {
      adminBookList.value = res.data?.list || []
      adminBookTotal.value = res.data?.total || 0
    } else {
      ElMessage.error(res.msg || '查询失败')
    }
  } catch (err) {
    ElMessage.error(err.message)
  } finally {
    adminBookLoading.value = false
  }
}

const resetBookForm = () => {
  Object.assign(bookForm, {
    bookId: '',
    title: '',
    author1: '',
    publisher: '',
    price: null,
    seriesName: '',
    volumeNo: null,
    author2: '',
    author3: '',
    author4: '',
    keywords: '',
    coverImage: '',
    stockQty: 0,
    suppliers: '',
    locationCode: '',
  })
  editingBookId.value = ''
}

const openBookForm = (mode, book = null) => {
  bookFormMode.value = mode
  resetBookForm()
  if (mode === 'edit' && book) {
    editingBookId.value = book.bookId
    Object.assign(bookForm, {
      title: book.title || '',
      author1: book.author1 || '',
      publisher: book.publisher || '',
      price: book.price || null,
      seriesName: book.seriesName || '',
      volumeNo: book.volumeNo || null,
      author2: book.author2 || '',
      author3: book.author3 || '',
      author4: book.author4 || '',
      keywords: book.keywords || '',
      coverImage: book.coverImage || '',
      suppliers: book.suppliers || '',
      locationCode: book.locationCode || '',
    })
  }
  bookFormVisible.value = true
}

const handleSaveBook = async () => {
  if (!bookForm.title || !bookForm.author1 || !bookForm.publisher || !bookForm.price) {
    ElMessage.warning('请填写必填字段（书名、主作者、出版社、定价）')
    return
  }
  if (bookFormMode.value === 'create' && !bookForm.bookId) {
    ElMessage.warning('请填写书号')
    return
  }
  try {
    let res
    if (bookFormMode.value === 'create') {
      res = await createBook(bookForm)
    } else {
      const updateData = { ...bookForm }
      delete updateData.bookId
      delete updateData.stockQty
      res = await updateBook(editingBookId.value, updateData)
    }
    if (res.code === 1) {
      ElMessage.success(bookFormMode.value === 'create' ? '新增成功' : '更新成功')
      bookFormVisible.value = false
      await loadAdminBooks()
    } else {
      ElMessage.error(res.msg || '操作失败')
    }
  } catch (err) {
    ElMessage.error(err.message)
  }
}

const handleDeleteBook = async (bookId) => {
  try {
    await ElMessageBox.confirm('确认删除该图书吗？', '提示', { type: 'warning' })
    const res = await deleteBook(bookId)
    if (res.code === 1) {
      ElMessage.success('删除成功')
      await loadAdminBooks()
    } else {
      // 处理外键约束错误，提供更友好的提示
      let errorMsg = res.msg || '删除失败'
      if (errorMsg.includes('foreign key constraint') || errorMsg.includes('外键约束') || errorMsg.includes('SQLIntegrityConstraintViolationException')) {
        errorMsg = '删除失败：该图书被其他记录引用（如缺书记录、订单记录等），无法删除。请先处理相关记录后再试。'
      }
      ElMessage.error(errorMsg)
    }
  } catch (err) {
    if (err !== 'cancel') {
      let errorMsg = err.message || '删除失败'
      // 处理外键约束错误
      if (errorMsg.includes('foreign key constraint') || errorMsg.includes('外键约束') || errorMsg.includes('SQLIntegrityConstraintViolationException')) {
        errorMsg = '删除失败：该图书被其他记录引用（如缺书记录、订单记录等），无法删除。请先处理相关记录后再试。'
      }
      ElMessage.error(errorMsg)
    }
  }
}

// 库存调整
const stockAdjustVisible = ref(false)
const stockAdjustBookId = ref('')
const stockAdjustForm = reactive({
  delta: null,
  reason: '',
})

const openStockAdjust = (book) => {
  stockAdjustBookId.value = book.bookId
  stockAdjustForm.delta = null
  stockAdjustForm.reason = ''
  stockAdjustVisible.value = true
}

const handleStockAdjust = async () => {
  if (!stockAdjustForm.delta || stockAdjustForm.delta === 0) {
    ElMessage.warning('请输入库存变化量（不能为0）')
    return
  }
  try {
    const res = await adjustStock(stockAdjustBookId.value, stockAdjustForm)
    if (res.code === 1) {
      ElMessage.success('库存调整成功')
      stockAdjustVisible.value = false
      await loadAdminBooks()
    } else {
      ElMessage.error(res.msg || '调整失败')
    }
  } catch (err) {
    ElMessage.error(err.message)
  }
}

// 管理员端：缺数列表
const adminShortageList = ref([])
const adminShortageTotal = ref(0)
const adminShortageLoading = ref(false)
const loadShortageList = async () => {
  adminShortageLoading.value = true
  try {
    const res = await fetchShortages()
    if (res.code === 1) {
      adminShortageList.value = res.data?.list || []
      adminShortageTotal.value = res.data?.total || 0
    } else {
      ElMessage.error(res.msg || '查询失败')
    }
  } catch (err) {
    ElMessage.error(err.message)
  } finally {
    adminShortageLoading.value = false
  }
}

// 从缺书列表跳转到采购单创建页面
const goToPurchaseFromShortage = async (shortage) => {
  if (!shortage || shortage.shortageStatus !== '未处理') {
    ElMessage.warning('只能为未处理的缺书记录生成采购单')
    return
  }
  
  // 切换到采购管理页面
  adminSection.value = 'purchaseManage'
  
  // 等待页面切换后，预填充采购单信息
  await nextTick()
  
  // 重置采购单表单
  purchaseCreateForm.supplierId = ''
  purchaseCreateForm.items = []
  
  // 如果书名不存在，尝试根据bookId查找书名
  let bookTitle = shortage.title || ''
  if (!bookTitle && shortage.bookId) {
    try {
      const res = await fetchAdminBooks({ keyword: shortage.bookId, page: 1, size: 1 })
      if (res.code === 1 && res.data?.list?.length > 0) {
        bookTitle = res.data.list[0].title || ''
      }
    } catch (err) {
      console.warn('查找书名失败:', err)
    }
  }
  
  // 预填充缺书信息
  purchaseCreateForm.items.push({
    bookTitle: bookTitle,
    bookId: shortage.bookId || '',
    qty: shortage.shortageQty || 1,
    price: null, // 单价需要手动填写
    shortageId: shortage.shortageId || '',
  })
  
  // 确保供应商列表已加载
  if (supplierList.value.length === 0) {
    await loadSuppliers(true)
  }
  
  ElMessage.success('已跳转到采购单创建页面，请选择供应商并填写单价')
}

// 管理员端：供应商管理
const supplierQuery = reactive({ page: 1, size: 10 })
const supplierList = ref([])
const supplierTotal = ref(0)
const supplierLoading = ref(false)
const supplierDialogVisible = ref(false)
const supplierFormMode = ref('create') // create | edit
const editingSupplierId = ref('')
const supplierForm = reactive({
  supplierId: '',
  supplierName: '',
  supplierAddress: '',
  contactPerson: '',
  contactPhone: '',
})

const resetSupplierForm = () => {
  Object.assign(supplierForm, {
    supplierId: '',
    supplierName: '',
    supplierAddress: '',
    contactPerson: '',
    contactPhone: '',
  })
  editingSupplierId.value = ''
}

const loadSuppliers = async (quiet = false) => {
  if (!quiet) supplierLoading.value = true
  try {
    const res = await fetchSuppliers(supplierQuery)
    if (res.code === 1) {
      supplierList.value = res.data?.list || []
      supplierTotal.value = res.data?.total || 0
    } else {
      ElMessage.error(res.msg || '查询供应商失败')
    }
  } catch (err) {
    ElMessage.error(err.message)
  } finally {
    if (!quiet) supplierLoading.value = false
  }
}

const openSupplierDialog = (mode, supplier = null) => {
  supplierFormMode.value = mode
  resetSupplierForm()
  if (mode === 'edit' && supplier) {
    editingSupplierId.value = supplier.supplierId
    Object.assign(supplierForm, {
      supplierName: supplier.supplierName || '',
      supplierAddress: supplier.supplierAddress || '',
      contactPerson: supplier.contactPerson || '',
      contactPhone: supplier.contactPhone || '',
    })
  }
  supplierDialogVisible.value = true
}

const handleSaveSupplier = async () => {
  if (!supplierForm.supplierName || !supplierForm.supplierAddress || !supplierForm.contactPerson || !supplierForm.contactPhone) {
    ElMessage.warning('请填写必填项：名称、地址、联系人、电话')
    return
  }
  if (supplierFormMode.value === 'create' && !supplierForm.supplierId) {
    ElMessage.warning('请填写供应商ID')
    return
  }
  try {
    let res
    if (supplierFormMode.value === 'create') {
      res = await createSupplier(supplierForm)
    } else {
      const payload = { ...supplierForm }
      delete payload.supplierId
      res = await updateSupplier(editingSupplierId.value, payload)
    }
    if (res.code === 1) {
      ElMessage.success(supplierFormMode.value === 'create' ? '创建成功' : '更新成功')
      supplierDialogVisible.value = false
      await loadSuppliers()
    } else {
      ElMessage.error(res.msg || '操作失败')
    }
  } catch (err) {
    ElMessage.error(err.message)
  }
}

const handleDeleteSupplier = async (supplierId) => {
  try {
    await ElMessageBox.confirm('确认删除该供应商吗？', '提示', { type: 'warning' })
    const res = await deleteSupplier(supplierId)
    if (res.code === 1) {
      ElMessage.success('删除成功')
      await loadSuppliers()
    } else {
      ElMessage.error(res.msg || '删除失败')
    }
  } catch (err) {
    if (err !== 'cancel') ElMessage.error(err.message || '删除失败')
  }
}

// 管理员端：采购管理
const purchaseCreateForm = reactive({
  supplierId: '',
  items: [{ bookTitle: '', bookId: '', qty: 1, price: null, shortageId: '' }],
})
const purchaseLoading = ref(false)
const addPurchaseItem = () => {
  purchaseCreateForm.items.push({ bookTitle: '', bookId: '', qty: 1, price: null, shortageId: '' })
}
const removePurchaseItem = (index) => {
  if (purchaseCreateForm.items.length === 1) return
  purchaseCreateForm.items.splice(index, 1)
}

// 书名搜索相关
const bookSearchLoading = ref({})
const bookSearchOptions = ref({})
const bookSearchQuery = ref({})

// 根据书名搜索图书
const searchBookByTitle = (query, cb, itemIndex) => {
  if (!query || !query.trim()) {
    cb([])
    return
  }
  bookSearchLoading.value[itemIndex] = true
  fetchAdminBooks({ keyword: query.trim(), page: 1, size: 10 })
    .then((res) => {
      if (res.code === 1) {
        const list = res.data?.list || []
        bookSearchOptions.value[itemIndex] = list
        cb(list)
      } else {
        bookSearchOptions.value[itemIndex] = []
        cb([])
      }
    })
    .catch((err) => {
      bookSearchOptions.value[itemIndex] = []
      cb([])
      ElMessage.error('搜索失败：' + err.message)
    })
    .finally(() => {
      bookSearchLoading.value[itemIndex] = false
    })
}

// 选择图书
const selectBook = (book, itemIndex) => {
  if (book) {
    purchaseCreateForm.items[itemIndex].bookId = book.bookId
    purchaseCreateForm.items[itemIndex].bookTitle = book.title
    // 如果单价为空，可以尝试从图书信息中获取价格（如果有的话）
    if (!purchaseCreateForm.items[itemIndex].price && book.price) {
      purchaseCreateForm.items[itemIndex].price = book.price
    }
  }
}

// 清空书名时同时清空bookId
const clearBookTitle = (itemIndex) => {
  purchaseCreateForm.items[itemIndex].bookId = ''
  purchaseCreateForm.items[itemIndex].bookTitle = ''
}

// 创建新书对话框
const newBookDialogVisible = ref(false)
const newBookItemIndex = ref(-1)
const newBookForm = reactive({
  title: '',
  author1: '',
  publisher: '',
  price: null,
})

const openNewBookDialog = (itemIndex) => {
  newBookItemIndex.value = itemIndex
  const item = purchaseCreateForm.items[itemIndex]
  newBookForm.title = item.bookTitle || ''
  newBookForm.author1 = ''
  newBookForm.publisher = ''
  newBookForm.price = item.price || null
  newBookDialogVisible.value = true
}

const handleCreateNewBook = async () => {
  if (!newBookForm.title || !newBookForm.title.trim()) {
    ElMessage.warning('请输入书名')
    return
  }
  if (!newBookForm.author1 || !newBookForm.author1.trim()) {
    ElMessage.warning('请输入主作者')
    return
  }
  if (!newBookForm.publisher || !newBookForm.publisher.trim()) {
    ElMessage.warning('请输入出版社')
    return
  }
  if (!newBookForm.price || newBookForm.price <= 0) {
    ElMessage.warning('请输入大于0的定价')
    return
  }
  try {
    // 生成一个临时书号（格式：B + 时间戳后8位）
    const tempBookId = 'B' + Date.now().toString().slice(-8)
    const bookData = {
      bookId: tempBookId,
      title: newBookForm.title.trim(),
      author1: newBookForm.author1.trim(),
      publisher: newBookForm.publisher.trim(),
      price: newBookForm.price,
      stockQty: 0,
    }
    const res = await createBook(bookData)
    if (res.code === 1) {
      // 创建成功后，更新采购单明细
      const item = purchaseCreateForm.items[newBookItemIndex.value]
      // 使用后端返回的bookId，如果没有则使用临时ID
      item.bookId = res.data?.bookId || tempBookId
      item.bookTitle = newBookForm.title.trim()
      if (!item.price) {
        item.price = newBookForm.price
      }
      newBookDialogVisible.value = false
      // 重置表单
      newBookForm.title = ''
      newBookForm.author1 = ''
      newBookForm.publisher = ''
      newBookForm.price = null
      ElMessage.success('新书创建成功，已自动填充到采购单')
    } else {
      ElMessage.error(res.msg || '创建新书失败')
    }
  } catch (err) {
    ElMessage.error(err.message || '创建新书失败')
  }
}

const handleCreatePurchase = async () => {
  if (!purchaseCreateForm.supplierId) {
    ElMessage.warning('请选择供应商')
    return
  }
  if (!purchaseCreateForm.items.length) {
    ElMessage.warning('请至少添加一条明细')
    return
  }
  // 检查是否有未选择图书的明细
  const hasInvalidItem = purchaseCreateForm.items.some((i) => !i.bookId || !i.bookTitle || !i.qty || i.qty <= 0 || !i.price)
  if (hasInvalidItem) {
    ElMessage.warning('请完善明细：选择书名、数量>0、单价必填')
    return
  }
  purchaseLoading.value = true
  try {
    // 构建请求数据，只传bookId
    const payload = {
      supplierId: purchaseCreateForm.supplierId,
      items: purchaseCreateForm.items.map(item => ({
        bookId: item.bookId,
        qty: item.qty,
        price: item.price,
        shortageId: item.shortageId || null,
      })),
    }
    const res = await createPurchaseOrder(payload)
    if (res.code === 1) {
      ElMessage.success('采购单创建成功')
      purchaseCreateForm.items = [{ bookTitle: '', bookId: '', qty: 1, price: null, shortageId: '' }]
      await loadPurchaseOrders()
    } else {
      ElMessage.error(res.msg || '创建失败')
    }
  } catch (err) {
    ElMessage.error(err.message)
  } finally {
    purchaseLoading.value = false
  }
}

const purchaseQuery = reactive({ page: 1, size: 10 })
const purchaseList = ref([])
const purchaseTotal = ref(0)
const purchaseListLoading = ref(false)
const loadPurchaseOrders = async () => {
  purchaseListLoading.value = true
  try {
    const res = await fetchPurchaseOrders(purchaseQuery)
    if (res.code === 1) {
      purchaseList.value = res.data?.list || []
      purchaseTotal.value = res.data?.total || 0
    } else {
      ElMessage.error(res.msg || '获取采购单失败')
    }
  } catch (err) {
    ElMessage.error(err.message)
  } finally {
    purchaseListLoading.value = false
  }
}

const receiveDialogVisible = ref(false)
const receiveForm = reactive({ poId: '', itemId: null, arrivedQty: null })
const openReceiveDialog = (poId, item) => {
  receiveForm.poId = poId
  receiveForm.itemId = item.itemId
  receiveForm.arrivedQty = item.qty || null
  receiveDialogVisible.value = true
}

const handleReceive = async () => {
  if (!receiveForm.arrivedQty || receiveForm.arrivedQty <= 0) {
    ElMessage.warning('请输入大于0的到货数量')
    return
  }
  try {
    const res = await receivePurchaseOrder(receiveForm.poId, {
      itemId: receiveForm.itemId,
      arrivedQty: receiveForm.arrivedQty,
    })
    if (res.code === 1) {
      ElMessage.success('到货登记成功')
      receiveDialogVisible.value = false
      await loadPurchaseOrders()
    } else {
      ElMessage.error(res.msg || '登记失败')
    }
  } catch (err) {
    ElMessage.error(err.message)
  }
}

// 管理员端：客户管理
const customerQuery = reactive({ page: 1, size: 10 })
const customerList = ref([])
const customerTotal = ref(0)
const customerLoading = ref(false)
const loadCustomers = async () => {
  customerLoading.value = true
  try {
    const res = await fetchCustomers(customerQuery)
    if (res.code === 1) {
      customerList.value = res.data?.list || []
      customerTotal.value = res.data?.total || 0
    } else {
      ElMessage.error(res.msg || '获取客户列表失败')
    }
  } catch (err) {
    ElMessage.error(err.message)
  } finally {
    customerLoading.value = false
  }
}

// 管理员端：订单与发货
const adminOrdersQuery = reactive({ page: 1, size: 10 })
const adminOrders = ref([])
const adminOrdersTotal = ref(0)
const adminOrdersLoading = ref(false)

const loadAdminOrders = async () => {
  adminOrdersLoading.value = true
  try {
    const res = await fetchAdminOrders(adminOrdersQuery)
    if (res.code === 1) {
      adminOrders.value = res.data?.list || []
      adminOrdersTotal.value = res.data?.total || 0
    } else {
      ElMessage.error(res.msg || '获取订单失败')
    }
  } catch (err) {
    ElMessage.error(err.message)
  } finally {
    adminOrdersLoading.value = false
  }
}

const deliveryDialogVisible = ref(false)
const deliveryForm = reactive({
  orderId: '',
  deliveryId: '',
  deliveryQty: null,
  logisticsInfo: '',
})
const openDeliveryDialog = (order) => {
  deliveryForm.orderId = order.orderId
  deliveryForm.deliveryId = ''
  deliveryForm.deliveryQty = null
  deliveryForm.logisticsInfo = ''
  deliveryDialogVisible.value = true
}

const handleCreateDelivery = async () => {
  if (!deliveryForm.deliveryId || !deliveryForm.deliveryQty || deliveryForm.deliveryQty <= 0) {
    ElMessage.warning('请填写发货单号和大于0的数量')
    return
  }
  try {
    const { orderId, deliveryId, deliveryQty, logisticsInfo } = deliveryForm
    const res = await createAdminDelivery(orderId, { deliveryId, deliveryQty, logisticsInfo })
    if (res.code === 1) {
      ElMessage.success('发货登记成功')
      deliveryDialogVisible.value = false
      await loadAdminOrders()
    } else {
      ElMessage.error(res.msg || '登记失败')
    }
  } catch (err) {
    ElMessage.error(err.message)
  }
}
</script>

<template>
  <el-container class="layout">
    <el-header class="topbar">
      <div class="brand">
        <div class="brand-icon">
          <el-icon><Reading /></el-icon>
        </div>
        <div class="brand-text">
          <div class="brand-title">在线书店演示台</div>
          <div class="brand-subtitle">Element Plus 驱动的前后端联调</div>
        </div>
      </div>
      <el-space alignment="center" :size="10" wrap>
        <el-tag v-if="currentView === 'customer'" type="success" effect="dark">顾客模式</el-tag>
        <el-tag v-else-if="currentView === 'admin'" type="warning" effect="dark">管理员模式</el-tag>
        <el-tag v-else type="info" effect="plain">待登录</el-tag>
        <el-button v-if="currentView !== 'login'" type="primary" plain size="small" @click="backToLogin">
          返回登录
        </el-button>
      </el-space>
    </el-header>

    <el-main class="main">
      <div class="page-shell">
        <div class="page">
          <section v-if="currentView === 'login'" class="login-section">
            <el-card class="login-card" shadow="hover">
              <div class="card-header">
                <div>
                  <p class="eyebrow">Step 1</p>
                  <h1>登录 / 注册</h1>
                </div>
              </div>

            <el-form label-position="top" class="form">
        <el-form-item label="角色">
          <el-radio-group v-model="form.role" size="large">
            <el-radio-button label="customer">顾客</el-radio-button>
            <el-radio-button label="admin">管理员</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="登录名" required>
          <el-input v-model="form.loginName" autocomplete="username" />
        </el-form-item>
        <el-form-item label="密码" required>
          <el-input
            v-model="form.password"
            type="password"
            show-password
            autocomplete="current-password"
          />
        </el-form-item>

        <template v-if="form.role === 'customer' && showRegisterExtra">
          <el-alert
            type="info"
            :closable="false"
            title="检测到账号未注册，请补充信息后再次提交"
            class="alert"
          />
          <el-form-item label="收货地址">
            <el-input v-model="form.address" placeholder="可不填，后端会默认“未填写地址”" />
          </el-form-item>
          <el-form-item label="联系电话">
            <el-input v-model="form.phone" placeholder="可不填" />
          </el-form-item>
        </template>

        <el-button type="primary" :loading="loading" @click="handleSubmit" size="large" block>
          {{ form.role === 'admin' ? '管理员登录' : showRegisterExtra ? '注册并登录' : '登录' }}
        </el-button>
      </el-form>

      <el-card v-if="loginResult" class="result" shadow="never">
        <template #header>登录结果</template>
        <div class="result-grid">
          <div><strong>token：</strong>{{ loginResult.token }}</div>
          <div v-if="form.role === 'customer'"><strong>customerId：</strong>{{ loginResult.customerId }}</div>
          <div v-if="form.role === 'customer'"><strong>customerName：</strong>{{ loginResult.customerName }}</div>
          <div v-if="form.role === 'customer'"><strong>信用等级：</strong>{{ loginResult.creditLevelId }}</div>
          <div v-if="form.role === 'customer'"><strong>账户余额：</strong>{{ loginResult.balance }}</div>
          <div v-if="form.role === 'admin'"><strong>adminId：</strong>{{ loginResult.adminId }}</div>
          <div v-if="form.role === 'admin'"><strong>姓名：</strong>{{ loginResult.realName }}</div>
          <div v-if="form.role === 'admin'"><strong>角色：</strong>{{ loginResult.role }}</div>
        </div>
      </el-card>
            </el-card>
    </section>

    <section v-else-if="currentView === 'customer'" class="customer-layout">
      <!-- 左侧功能菜单 -->
      <div class="customer-sidebar">
        <div class="sidebar-header">
          <h2>功能菜单</h2>
        </div>
        <div class="sidebar-menu">
          <el-card
            v-for="item in sectionMenu"
            :key="item.key"
            class="sidebar-menu-card"
            :class="{ active: currentSection === item.key }"
            shadow="hover"
            @click="enterSection(item.key)"
          >
            <div class="menu-item-content">
              <div class="menu-item-title">{{ item.title }}</div>
              <div class="menu-item-desc">{{ item.desc }}</div>
            </div>
          </el-card>
        </div>
      </div>

      <!-- 右侧内容区域 -->
      <div class="customer-content">
      <!-- 图书查询 -->
      <template v-if="currentSection === 'books'">
        <el-card shadow="never" class="block">
          <template #header>2.1 图书查询</template>
          <el-form inline :disabled="bookLoading">
            <el-form-item label="关键词">
              <el-input v-model="bookQuery.keyword" placeholder="书名/作者/出版社" clearable />
            </el-form-item>
            <el-form-item label="出版社">
              <el-input v-model="bookQuery.publisher" placeholder="可不填" clearable />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="bookLoading" @click="loadBooks">查询</el-button>
            </el-form-item>
          </el-form>

          <div style="overflow-x: auto;">
          <el-table
            :data="bookList"
            v-loading="bookLoading"
            size="large"
            style="width: 100%; min-width: 900px;"
            class="book-table"
          >
            <el-table-column prop="bookId" label="书号" width="140" />
            <el-table-column prop="title" label="书名" />
            <el-table-column prop="author1" label="作者" width="140" />
            <el-table-column prop="publisher" label="出版社" width="180" />
            <el-table-column prop="price" label="价格" width="120" />
            <el-table-column prop="stockQty" label="库存" width="100" />
            <el-table-column label="操作" width="200">
              <template #default="{ row }">
                <el-button type="primary" link size="large" @click="handleBookDetail(row.title)">
                  查看详情
                </el-button>
                <el-button type="success" link size="large" @click="goToOrderWithBook(row)">
                  创建订单
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          </div>
          <div class="pagination">
            <el-pagination
              layout="prev, pager, next"
              :page-size="bookQuery.size"
              :current-page="bookQuery.page"
              :total="bookTotal"
              @current-change="(p) => { bookQuery.page = p; loadBooks() }"
            />
          </div>

          <el-dialog
            v-model="bookDetailVisible"
            title="图书详情"
            width="520px"
            destroy-on-close
          >
            <el-descriptions v-if="bookDetail" column="2" border class="book-detail">
              <el-descriptions-item label="书号">{{ bookDetail.bookId }}</el-descriptions-item>
              <el-descriptions-item label="书名">{{ bookDetail.title }}</el-descriptions-item>
              <el-descriptions-item label="作者">{{ bookDetail.author1 }}</el-descriptions-item>
              <el-descriptions-item label="出版社">{{ bookDetail.publisher }}</el-descriptions-item>
              <el-descriptions-item label="定价">{{ bookDetail.price }}</el-descriptions-item>
              <el-descriptions-item label="库存">{{ bookDetail.stockQty }}</el-descriptions-item>
              <el-descriptions-item label="库位">{{ bookDetail.locationCode }}</el-descriptions-item>
            </el-descriptions>
          </el-dialog>
        </el-card>
      </template>

      <!-- 创建订单 -->
      <template v-else-if="currentSection === 'orderCreate'">
        <el-card shadow="never" class="block" id="order-section">
          <template #header>2.3 创建订单</template>
          
          <!-- 信用等级信息卡片 -->
          <el-card v-if="currentCreditInfo" shadow="never" class="mb12" style="background: #f0f9ff; border: 1px solid #bae6fd;">
            <div style="display: flex; align-items: center; gap: 16px; flex-wrap: wrap;">
              <div>
                <div style="font-size: 14px; color: #64748b; margin-bottom: 4px;">当前信用等级</div>
                <div style="font-size: 20px; font-weight: 600; color: #0ea5e9;">
                  {{ currentCreditInfo.name }}（{{ currentCreditInfo.levelId }}级）
                </div>
              </div>
              <el-divider direction="vertical" style="height: 40px; margin: 0;" />
              <div>
                <div style="font-size: 14px; color: #64748b; margin-bottom: 4px;">折扣率</div>
                <div style="font-size: 20px; font-weight: 600; color: #10b981;">
                  {{ (currentCreditInfo.discount * 100).toFixed(0) }}%
                </div>
              </div>
              <el-divider direction="vertical" style="height: 40px; margin: 0;" />
              <div style="flex: 1; min-width: 200px;">
                <div style="font-size: 14px; color: #64748b; margin-bottom: 4px;">特权说明</div>
                <div style="font-size: 13px; color: #475569;">
                  {{ currentCreditInfo.description }}
                </div>
              </div>
            </div>
          </el-card>

          <el-form label-width="90px" class="vertical">
            <el-form-item label="收货地址" required>
              <el-input v-model="orderForm.shipAddress" placeholder="请输入收货地址" />
            </el-form-item>
            <el-form-item label="收货人" required>
              <el-input v-model="orderForm.receiverName" placeholder="请输入收货人" />
            </el-form-item>
            <el-form-item label="联系电话" required>
              <el-input v-model="orderForm.receiverPhone" placeholder="请输入联系电话" />
            </el-form-item>
            <el-form-item label="订单明细" required>
              <el-alert
                type="info"
                :closable="false"
                title='单价由系统计算，需从"图书查询"选择带入，无法手动修改。'
                class="alert"
              />
              <el-table :data="orderForm.items" size="small" style="width: 100%">
                <el-table-column label="书号">
                  <template #default="{ row }">
                    <el-input v-model="row.bookId" placeholder="BookID" />
                  </template>
                </el-table-column>
                <el-table-column label="数量" width="120">
                  <template #default="{ row }">
                    <el-input-number v-model="row.qty" :min="1" />
                  </template>
                </el-table-column>
                <el-table-column label="单价" width="160">
                  <template #default="{ row }">
                    <el-input-number
                      v-model="row.price"
                      :min="0"
                      :step="1"
                      :precision="2"
                      disabled
                    />
                  </template>
                </el-table-column>
                <el-table-column label="小计" width="120">
                  <template #default="{ row }">
                    <span style="font-weight: 500;">
                      {{ row.price && row.qty ? (row.price * row.qty).toFixed(2) : '0.00' }}
                    </span>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="100">
                  <template #default="{ $index }">
                    <el-button link type="danger" size="small" @click="removeItem($index)">
                      删除
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
              <el-button type="primary" link @click="addItem" class="mt12">+ 再添一行</el-button>
            </el-form-item>
            
            <!-- 订单总价实时显示 -->
            <el-card shadow="never" class="mt12" style="background: #f8fafc; border: 1px solid #e2e8f0;">
              <div style="display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 16px;">
                <div style="display: flex; gap: 24px; flex-wrap: wrap;">
                  <div>
                    <div style="font-size: 13px; color: #64748b; margin-bottom: 4px;">商品总价</div>
                    <div style="font-size: 18px; font-weight: 600; color: #1e293b;">
                      ¥{{ orderTotal.totalAmount.toFixed(2) }}
                    </div>
                  </div>
                  <div v-if="currentCreditInfo && orderTotal.discount > 0">
                    <div style="font-size: 13px; color: #64748b; margin-bottom: 4px;">折扣优惠</div>
                    <div style="font-size: 18px; font-weight: 600; color: #10b981;">
                      -¥{{ orderTotal.discount.toFixed(2) }}
                    </div>
                  </div>
                  <div>
                    <div style="font-size: 13px; color: #64748b; margin-bottom: 4px;">应付金额</div>
                    <div style="font-size: 24px; font-weight: 700; color: #0ea5e9;">
                      ¥{{ orderTotal.netAmount.toFixed(2) }}
                    </div>
                  </div>
                </div>
              </div>
            </el-card>

            <el-form-item>
              <el-button type="primary" :loading="orderLoading" @click="handleCreateOrder" size="large">
                提交订单
              </el-button>
            </el-form-item>
          </el-form>

          <el-card v-if="orderResult" shadow="never" class="result mt12">
            <template #header>订单创建结果</template>
            <div class="result-grid">
              <div><strong>订单号：</strong>{{ orderResult.orderId }}</div>
              <div><strong>金额：</strong>{{ orderResult.orderAmount }}</div>
              <div><strong>优惠：</strong>{{ orderResult.orderDiscount }}</div>
              <div><strong>应付：</strong>{{ orderResult.orderNetAmount }}</div>
              <div><strong>状态：</strong>{{ orderResult.orderStatus }}</div>
              <div><strong>支付：</strong>{{ orderResult.payStatus }}</div>
            </div>
          </el-card>
        </el-card>
      </template>

      <!-- 订单列表、详情、支付、发货 -->
      <template v-else-if="currentSection === 'orders'">
        <el-card shadow="never" class="block">
          <template #header>2.4 / 2.5 / 2.6 / 2.7 订单管理</template>
          <el-form inline>
            <el-form-item label="状态">
              <el-input
                v-model="ordersQuery.status"
                placeholder="可填 新建/已支付 等"
                clearable
                @change="loadOrders"
                @clear="loadOrders"
              />
            </el-form-item>
          </el-form>

          <el-table :data="orders" v-loading="ordersLoading" size="large" style="width: 100%">
            <el-table-column prop="orderId" label="订单号" width="180" />
            <el-table-column prop="orderAmount" label="金额" width="120" />
            <el-table-column prop="orderStatus" label="状态" width="120" />
            <el-table-column prop="payStatus" label="支付" width="100" />
            <el-table-column prop="orderDate" label="下单时间" />
            <el-table-column label="操作" width="200">
              <template #default="{ row }">
                <el-button link size="small" @click="viewOrderDetail(row.orderId)">详情</el-button>
                <el-button link size="small" @click="viewDeliveries(row.orderId)">发货</el-button>
                <el-button
                  link
                  type="primary"
                  size="small"
                  @click="handlePay(row.orderId)"
                  :disabled="row.payStatus === '已支付'"
                >
                  支付
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination">
            <el-pagination
              layout="prev, pager, next"
              :page-size="ordersQuery.size"
              :current-page="ordersQuery.page"
              :total="ordersTotal"
              @current-change="(p) => { ordersQuery.page = p; loadOrders() }"
            />
          </div>

          <div class="two-col">
            <el-card v-if="orderDetail" shadow="never" class="subcard">
              <template #header>订单详情</template>
              <div class="result-grid">
                <div><strong>订单号：</strong>{{ orderDetail.orderId }}</div>
                <div><strong>金额：</strong>{{ orderDetail.orderAmount }}</div>
                <div><strong>应付：</strong>{{ orderDetail.orderNetAmount }}</div>
                <div><strong>状态：</strong>{{ orderDetail.orderStatus }}</div>
                <div><strong>支付：</strong>{{ orderDetail.payStatus }}</div>
                <div><strong>收货地址：</strong>{{ orderDetail.shipAddress }}</div>
              </div>
              <el-table :data="orderDetail.items || []" size="small" class="mt12">
                <el-table-column prop="itemId" label="#" width="60" />
                <el-table-column prop="bookId" label="书号" width="120" />
                <el-table-column prop="title" label="书名" />
                <el-table-column prop="qty" label="数量" width="80" />
                <el-table-column prop="price" label="单价" width="100" />
                <el-table-column prop="itemAmount" label="金额" width="100" />
              </el-table>
            </el-card>

            <el-card v-if="deliveries.length" shadow="never" class="subcard">
              <template #header>发货记录</template>
              <el-timeline>
                <el-timeline-item
                  v-for="item in deliveries"
                  :key="item.deliveryId"
                  :timestamp="item.deliveryDate"
                >
                  数量 {{ item.deliveryQty }} ，物流 {{ item.logisticsInfo || '无' }}
                </el-timeline-item>
              </el-timeline>
            </el-card>
          </div>
        </el-card>
      </template>

      <!-- 缺书登记 -->
      <template v-else-if="currentSection === 'shortage'">
        <el-card shadow="never" class="block">
          <template #header>2.8 缺书登记</template>
          <el-form label-width="90px" class="vertical">
            <el-form-item label="书名" required>
              <el-input v-model="shortageForm.title" placeholder="请输入缺书书名，可登记不存在的书" />
            </el-form-item>
            <el-form-item label="数量" required>
              <el-input-number v-model="shortageForm.qty" :min="1" />
            </el-form-item>
            <el-alert
              type="info"
              :closable="false"
              class="alert"
              title="支持登记任意书名，后端会自动匹配或创建临时书目记录。"
            />
            <el-form-item>
              <el-button type="primary" :loading="shortageLoading" @click="handleShortage">
                提交缺书
              </el-button>
            </el-form-item>
          </el-form>
          <el-card v-if="shortageResult" shadow="never" class="result mt12">
            <template #header>提交结果</template>
            <div class="result-grid">
              <div><strong>记录号：</strong>{{ shortageResult.shortageId }}</div>
              <div><strong>状态：</strong>{{ shortageResult.status }}</div>
              <div v-if="shortageResult.bookId"><strong>关联书号：</strong>{{ shortageResult.bookId }}</div>
            </div>
          </el-card>
        </el-card>
      </template>

      <!-- 充值 -->
      <template v-else-if="currentSection === 'recharge'">
        <el-card shadow="never" class="block">
          <template #header>2.9 账户充值</template>
          <el-form label-width="90px" class="vertical">
            <el-form-item label="当前余额">
              <el-tag>{{ customerProfile.balance ?? '未查询' }}</el-tag>
            </el-form-item>
            <el-form-item label="金额" required>
              <el-input-number v-model="rechargeForm.amount" :min="1" :step="50" />
            </el-form-item>
            <el-form-item label="支付方式" required>
              <el-select v-model="rechargeForm.paymentMethod">
                <el-option label="微信" value="微信" />
                <el-option label="支付宝" value="支付宝" />
                <el-option label="银行卡" value="银行卡" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="rechargeLoading" @click="handleRecharge">
                充值
              </el-button>
            </el-form-item>
          </el-form>
          <el-card v-if="rechargeResult" shadow="never" class="result mt12">
            <template #header>充值结果</template>
            <div class="result-grid">
              <div><strong>充值金额：</strong>{{ rechargeResult.rechargeAmount }}</div>
              <div><strong>方式：</strong>{{ rechargeResult.paymentMethod }}</div>
              <div><strong>余额：</strong>{{ rechargeResult.balance }}</div>
            </div>
          </el-card>
        </el-card>
      </template>
      </div>
    </section>

    <!-- 管理员端界面 -->
    <section v-else-if="currentView === 'admin'" class="card">
      <div class="card-header">
        <div>
          <p class="eyebrow">Step 2</p>
          <h1>管理员端演示区</h1>
        </div>
      </div>

      <div v-if="adminSection !== 'menu'" class="section-nav">
        <el-button link @click="backToAdminMenu">← 返回功能选项</el-button>
      </div>

      <template v-if="adminSection === 'menu'">
        <div class="menu-grid vertical">
          <el-card
            v-for="item in adminMenu"
            :key="item.key"
            class="menu-card"
            shadow="hover"
            @click="enterAdminSection(item.key)"
          >
            <h3>{{ item.title }}</h3>
            <p class="subtext">{{ item.desc }}</p>
          </el-card>
        </div>
      </template>

      <!-- 图书管理 -->
      <template v-else-if="adminSection === 'bookManage'">
        <el-card shadow="never" class="block">
          <template #header>3.1-3.5 图书管理</template>
          <el-form inline :disabled="adminBookLoading">
            <el-form-item label="关键词">
              <el-input v-model="adminBookQuery.keyword" placeholder="书名/作者/出版社" clearable />
            </el-form-item>
            <el-form-item label="出版社">
              <el-input v-model="adminBookQuery.publisher" placeholder="可不填" clearable />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="adminBookLoading" @click="loadAdminBooks">查询</el-button>
              <el-button type="success" @click="openBookForm('create')">新增图书</el-button>
            </el-form-item>
          </el-form>

          <el-table :data="adminBookList" v-loading="adminBookLoading" size="large" style="width: 100%">
            <el-table-column prop="bookId" label="书号" width="140" />
            <el-table-column prop="title" label="书名" />
            <el-table-column prop="author1" label="主作者" width="120" />
            <el-table-column prop="publisher" label="出版社" width="150" />
            <el-table-column prop="price" label="定价" width="100" />
            <el-table-column prop="stockQty" label="库存" width="100" />
            <el-table-column label="操作" width="280" fixed="right">
              <template #default="{ row }">
                <el-button link size="small" @click="openBookForm('edit', row)">编辑</el-button>
                <el-button link type="warning" size="small" @click="openStockAdjust(row)">库存调整</el-button>
                <el-button link type="danger" size="small" @click="handleDeleteBook(row.bookId)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination">
            <el-pagination
              layout="prev, pager, next"
              :page-size="adminBookQuery.size"
              :current-page="adminBookQuery.page"
              :total="adminBookTotal"
              @current-change="(p) => { adminBookQuery.page = p; loadAdminBooks() }"
            />
          </div>
        </el-card>

        <!-- 新增/编辑图书对话框 -->
        <el-dialog
          v-model="bookFormVisible"
          :title="bookFormMode === 'create' ? '新增图书' : '编辑图书'"
          width="600px"
          destroy-on-close
        >
          <el-form label-width="100px" class="vertical">
            <el-form-item label="书号" required v-if="bookFormMode === 'create'">
              <el-input v-model="bookForm.bookId" placeholder="必填，如：B0100" />
            </el-form-item>
            <el-form-item label="书名" required>
              <el-input v-model="bookForm.title" placeholder="必填" />
            </el-form-item>
            <el-form-item label="主作者" required>
              <el-input v-model="bookForm.author1" placeholder="必填" />
            </el-form-item>
            <el-form-item label="出版社" required>
              <el-input v-model="bookForm.publisher" placeholder="必填" />
            </el-form-item>
            <el-form-item label="定价" required>
              <el-input-number v-model="bookForm.price" :min="0" :precision="2" />
            </el-form-item>
            <el-form-item label="库存" v-if="bookFormMode === 'create'">
              <el-input-number v-model="bookForm.stockQty" :min="0" />
            </el-form-item>
            <el-form-item label="丛书名">
              <el-input v-model="bookForm.seriesName" />
            </el-form-item>
            <el-form-item label="卷号">
              <el-input-number v-model="bookForm.volumeNo" :min="1" />
            </el-form-item>
            <el-form-item label="作者2">
              <el-input v-model="bookForm.author2" />
            </el-form-item>
            <el-form-item label="作者3">
              <el-input v-model="bookForm.author3" />
            </el-form-item>
            <el-form-item label="作者4">
              <el-input v-model="bookForm.author4" />
            </el-form-item>
            <el-form-item label="关键词">
              <el-input v-model="bookForm.keywords" />
            </el-form-item>
            <el-form-item label="封面图片">
              <el-input v-model="bookForm.coverImage" />
            </el-form-item>
            <el-form-item label="供书商">
              <el-input v-model="bookForm.suppliers" />
            </el-form-item>
            <el-form-item label="库位编码">
              <el-input v-model="bookForm.locationCode" />
            </el-form-item>
          </el-form>
          <template #footer>
            <el-button @click="bookFormVisible = false">取消</el-button>
            <el-button type="primary" @click="handleSaveBook">保存</el-button>
          </template>
        </el-dialog>

        <!-- 库存调整对话框 -->
        <el-dialog v-model="stockAdjustVisible" title="库存调整" width="400px" destroy-on-close>
          <el-form label-width="100px" class="vertical">
            <el-form-item label="书号">
              <el-input :value="stockAdjustBookId" disabled />
            </el-form-item>
            <el-form-item label="变化量" required>
              <el-input-number
                v-model="stockAdjustForm.delta"
                :precision="0"
                placeholder="正数表示入库，负数表示出库"
              />
              <div class="subtext" style="margin-top: 4px">正数表示入库（增加），负数表示出库（减少）</div>
            </el-form-item>
            <el-form-item label="调整原因">
              <el-input v-model="stockAdjustForm.reason" placeholder="如：采购入库、盘点调整" />
            </el-form-item>
          </el-form>
          <template #footer>
            <el-button @click="stockAdjustVisible = false">取消</el-button>
            <el-button type="primary" @click="handleStockAdjust">确定</el-button>
          </template>
        </el-dialog>
      </template>

      <!-- 采购管理 -->
      <template v-else-if="adminSection === 'purchaseManage'">
        <el-card shadow="never" class="block">
          <template #header>4.1 创建采购单</template>
          <el-form label-width="100px" class="vertical">
            <el-form-item label="供应商" required>
              <el-select
                v-model="purchaseCreateForm.supplierId"
                placeholder="请选择供应商"
                filterable
                style="width: 260px"
              >
                <el-option
                  v-for="s in supplierList"
                  :key="s.supplierId"
                  :label="`${s.supplierName}（${s.supplierId}）`"
                  :value="s.supplierId"
                />
              </el-select>
              <el-button text type="primary" @click="loadSuppliers()">刷新供应商</el-button>
            </el-form-item>
            <el-form-item label="明细" required>
              <div class="purchase-items">
                <div v-for="(item, idx) in purchaseCreateForm.items" :key="idx" class="purchase-item-row">
                  <el-autocomplete
                    v-model="item.bookTitle"
                    :fetch-suggestions="(query, cb) => searchBookByTitle(query, cb, idx)"
                    placeholder="请输入书名"
                    style="width: 200px"
                    :loading="bookSearchLoading[idx]"
                    @select="(book) => selectBook(book, idx)"
                    @clear="() => clearBookTitle(idx)"
                    clearable
                    :trigger-on-focus="false"
                  >
                    <template #default="{ item: book }">
                      <div>
                        <div style="font-weight: 500">{{ book.title }}</div>
                        <div style="font-size: 12px; color: #999">
                          {{ book.bookId }} | {{ book.author1 }} | {{ book.publisher }}
                        </div>
                      </div>
                    </template>
                  </el-autocomplete>
                  <el-button 
                    text 
                    type="primary" 
                    @click="openNewBookDialog(idx)"
                    :disabled="!item.bookTitle"
                    style="margin-left: 8px"
                  >
                    创建新书
                  </el-button>
                  <el-input-number v-model="item.qty" :min="1" placeholder="数量" style="width: 120px" />
                  <el-input-number v-model="item.price" :min="0" :precision="2" placeholder="单价" style="width: 120px" />
                  <el-input v-model="item.shortageId" placeholder="缺书记录号(可选)" style="width: 160px" />
                  <el-button text type="danger" @click="removePurchaseItem(idx)" :disabled="purchaseCreateForm.items.length === 1">
                    删除
                  </el-button>
                </div>
                <el-button type="primary" link @click="addPurchaseItem">+ 添加明细</el-button>
              </div>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="purchaseLoading" @click="handleCreatePurchase">创建采购单</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <el-card shadow="never" class="block mt12">
          <template #header>4.2 采购单列表（含明细）</template>
          <el-button type="primary" :loading="purchaseListLoading" @click="loadPurchaseOrders" class="mb12">
            刷新列表
          </el-button>
          <el-table :data="purchaseList" v-loading="purchaseListLoading" style="width: 100%" size="large" row-key="poId">
            <el-table-column prop="poId" label="采购单号" width="180" />
            <el-table-column prop="supplierId" label="供应商" width="160" />
            <el-table-column prop="poStatus" label="状态" width="120">
              <template #default="{ row }">
                <el-tag :type="row.poStatus === '已到货' ? 'success' : row.poStatus === '部分到货' ? 'warning' : ''">
                  {{ row.poStatus }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="poDate" label="下单时间" width="180" />
            <el-table-column label="明细">
              <template #default="{ row }">
                <el-table :data="row.items || []" border size="small">
                  <el-table-column prop="itemId" label="行号" width="80" />
                  <el-table-column prop="bookId" label="书号" width="140" />
                  <el-table-column prop="qty" label="数量" width="100" />
                  <el-table-column prop="price" label="单价" width="100" />
                  <el-table-column prop="shortageId" label="缺书号" width="140" />
                  <el-table-column label="操作" width="140">
                    <template #default="{ row: itemRow }">
                      <el-button link size="small" type="primary" @click="openReceiveDialog(row.poId, itemRow)">
                        到货登记
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination">
            <el-pagination
              layout="prev, pager, next"
              :page-size="purchaseQuery.size"
              :current-page="purchaseQuery.page"
              :total="purchaseTotal"
              @current-change="(p) => { purchaseQuery.page = p; loadPurchaseOrders() }"
            />
          </div>
        </el-card>

        <el-dialog v-model="receiveDialogVisible" title="4.3 到货登记" width="420px" destroy-on-close>
          <el-form label-width="100px" class="vertical">
            <el-form-item label="采购单号">
              <el-input :value="receiveForm.poId" disabled />
            </el-form-item>
            <el-form-item label="明细行号">
              <el-input :value="receiveForm.itemId" disabled />
            </el-form-item>
            <el-form-item label="到货数量" required>
              <el-input-number v-model="receiveForm.arrivedQty" :min="1" />
            </el-form-item>
          </el-form>
          <template #footer>
            <el-button @click="receiveDialogVisible = false">取消</el-button>
            <el-button type="primary" @click="handleReceive">登记</el-button>
          </template>
        </el-dialog>

        <!-- 创建新书对话框 -->
        <el-dialog v-model="newBookDialogVisible" title="创建新书" width="500px" destroy-on-close>
          <el-alert
            type="info"
            :closable="false"
            title="该书不在书库中，请填写基本信息以创建新书记录"
            class="alert"
          />
          <el-form label-width="100px" class="vertical" style="margin-top: 16px">
            <el-form-item label="书名" required>
              <el-input v-model="newBookForm.title" placeholder="必填" />
            </el-form-item>
            <el-form-item label="主作者" required>
              <el-input v-model="newBookForm.author1" placeholder="必填" />
            </el-form-item>
            <el-form-item label="出版社" required>
              <el-input v-model="newBookForm.publisher" placeholder="必填" />
            </el-form-item>
            <el-form-item label="定价" required>
              <el-input-number v-model="newBookForm.price" :min="0" :precision="2" placeholder="必填" />
            </el-form-item>
          </el-form>
          <template #footer>
            <el-button @click="newBookDialogVisible = false">取消</el-button>
            <el-button type="primary" @click="handleCreateNewBook">创建并添加到采购单</el-button>
          </template>
        </el-dialog>
      </template>

      <!-- 供应商管理 -->
      <template v-else-if="adminSection === 'supplierManage'">
        <el-card shadow="never" class="block">
          <template #header>5.1 供应商列表</template>
          <div class="mb12">
            <el-button type="primary" @click="openSupplierDialog('create')">新增供应商</el-button>
            <el-button @click="loadSuppliers" :loading="supplierLoading">刷新</el-button>
          </div>
          <el-table :data="supplierList" v-loading="supplierLoading" style="width: 100%" size="large">
            <el-table-column prop="supplierId" label="ID" width="140" />
            <el-table-column prop="supplierName" label="名称" />
            <el-table-column prop="supplierAddress" label="地址" />
            <el-table-column prop="contactPerson" label="联系人" width="140" />
            <el-table-column prop="contactPhone" label="电话" width="140" />
            <el-table-column label="操作" width="180">
              <template #default="{ row }">
                <el-button link size="small" @click="openSupplierDialog('edit', row)">编辑</el-button>
                <el-button link size="small" type="danger" @click="handleDeleteSupplier(row.supplierId)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination">
            <el-pagination
              layout="prev, pager, next"
              :page-size="supplierQuery.size"
              :current-page="supplierQuery.page"
              :total="supplierTotal"
              @current-change="(p) => { supplierQuery.page = p; loadSuppliers() }"
            />
          </div>
        </el-card>

        <el-dialog
          v-model="supplierDialogVisible"
          :title="supplierFormMode === 'create' ? '新增供应商' : '编辑供应商'"
          width="520px"
          destroy-on-close
        >
          <el-form label-width="120px" class="vertical">
            <el-form-item label="供应商ID" required v-if="supplierFormMode === 'create'">
              <el-input v-model="supplierForm.supplierId" placeholder="如：SUP001" />
            </el-form-item>
            <el-form-item label="名称" required>
              <el-input v-model="supplierForm.supplierName" placeholder="供应商名称" />
            </el-form-item>
            <el-form-item label="地址" required>
              <el-input v-model="supplierForm.supplierAddress" placeholder="联系地址" />
            </el-form-item>
            <el-form-item label="联系人" required>
              <el-input v-model="supplierForm.contactPerson" placeholder="联系人姓名" />
            </el-form-item>
            <el-form-item label="联系电话" required>
              <el-input v-model="supplierForm.contactPhone" placeholder="联系电话" />
            </el-form-item>
          </el-form>
          <template #footer>
            <el-button @click="supplierDialogVisible = false">取消</el-button>
            <el-button type="primary" @click="handleSaveSupplier">保存</el-button>
          </template>
        </el-dialog>
      </template>

      <!-- 客户管理 -->
      <template v-else-if="adminSection === 'customerManage'">
        <el-card shadow="never" class="block">
          <template #header>6.1 客户列表</template>
          <el-table :data="customerList" v-loading="customerLoading" style="width: 100%" size="large">
            <el-table-column prop="customerId" label="客户ID" width="160" />
            <el-table-column prop="loginName" label="登录名" width="140" />
            <el-table-column prop="customerName" label="姓名" />
            <el-table-column prop="phone" label="电话" width="140" />
            <el-table-column prop="address" label="地址" />
            <el-table-column prop="creditLevelId" label="信用等级" width="110" />
            <el-table-column prop="balance" label="余额" width="110" />
            <el-table-column prop="registerDate" label="注册时间" width="180" />
          </el-table>
          <div class="pagination">
            <el-pagination
              layout="prev, pager, next"
              :page-size="customerQuery.size"
              :current-page="customerQuery.page"
              :total="customerTotal"
              @current-change="(p) => { customerQuery.page = p; loadCustomers() }"
            />
          </div>
        </el-card>
      </template>

      <!-- 订单与发货 -->
      <template v-else-if="adminSection === 'orderManage'">
        <el-card shadow="never" class="block">
          <template #header>7.1 管理端订单列表</template>
          <el-table :data="adminOrders" v-loading="adminOrdersLoading" style="width: 100%" size="large" row-key="orderId">
            <el-table-column prop="orderId" label="订单号" width="180" />
            <el-table-column prop="customerId" label="客户ID" width="140" />
            <el-table-column prop="orderDate" label="下单时间" width="180" />
            <el-table-column prop="orderStatus" label="订单状态" width="120" />
            <el-table-column prop="payStatus" label="支付状态" width="120" />
            <el-table-column prop="orderNetAmount" label="金额" width="110" />
            <el-table-column label="明细">
              <template #default="{ row }">
                <el-table :data="row.items || []" border size="small">
                  <el-table-column prop="itemId" label="行号" width="80" />
                  <el-table-column prop="bookId" label="书号" width="140" />
                  <el-table-column prop="title" label="书名" />
                  <el-table-column prop="qty" label="数量" width="90" />
                  <el-table-column prop="price" label="单价" width="90" />
                  <el-table-column prop="amount" label="小计" width="90" />
                </el-table>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="140">
              <template #default="{ row }">
                <el-button link size="small" type="primary" @click="openDeliveryDialog(row)">发货登记</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination">
            <el-pagination
              layout="prev, pager, next"
              :page-size="adminOrdersQuery.size"
              :current-page="adminOrdersQuery.page"
              :total="adminOrdersTotal"
              @current-change="(p) => { adminOrdersQuery.page = p; loadAdminOrders() }"
            />
          </div>
        </el-card>

        <el-dialog v-model="deliveryDialogVisible" title="7.2 发货登记" width="480px" destroy-on-close>
          <el-form label-width="120px" class="vertical">
            <el-form-item label="订单号">
              <el-input :value="deliveryForm.orderId" disabled />
            </el-form-item>
            <el-form-item label="发货单号" required>
              <el-input v-model="deliveryForm.deliveryId" placeholder="如：D202406180002" />
            </el-form-item>
            <el-form-item label="发货数量" required>
              <el-input-number v-model="deliveryForm.deliveryQty" :min="1" />
            </el-form-item>
            <el-form-item label="物流信息">
              <el-input v-model="deliveryForm.logisticsInfo" placeholder="如：顺丰 SF999999999" />
            </el-form-item>
          </el-form>
          <template #footer>
            <el-button @click="deliveryDialogVisible = false">取消</el-button>
            <el-button type="primary" @click="handleCreateDelivery">登记</el-button>
          </template>
        </el-dialog>
      </template>

      <!-- 缺数列表 -->
      <template v-else-if="adminSection === 'shortageList'">
        <el-card shadow="never" class="block">
          <template #header>3.6 缺数列表</template>
          <el-button type="primary" :loading="adminShortageLoading" @click="loadShortageList" class="mb12">
            刷新列表
          </el-button>

          <el-table :data="adminShortageList" v-loading="adminShortageLoading" size="large" style="width: 100%">
            <el-table-column prop="shortageId" label="缺书编号" width="180" />
            <el-table-column prop="bookId" label="书号" width="140" />
            <el-table-column prop="title" label="书名" />
            <el-table-column prop="shortageQty" label="缺书数量" width="100" />
            <el-table-column prop="shortageSource" label="来源" width="120" />
            <el-table-column prop="shortageStatus" label="状态" width="120">
              <template #default="{ row }">
                <el-tag :type="row.shortageStatus === '未处理' ? 'warning' : 'success'">
                  {{ row.shortageStatus }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="shortageDate" label="登记时间" width="180" />
            <el-table-column prop="customerId" label="顾客ID" width="120" />
            <el-table-column label="操作" width="140" fixed="right">
              <template #default="{ row }">
                <el-button
                  v-if="row.shortageStatus === '未处理'"
                  link
                  type="primary"
                  size="small"
                  @click="goToPurchaseFromShortage(row)"
                >
                  生成采购单
                </el-button>
                <span v-else style="color: #999; font-size: 12px;">-</span>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </template>
    </section>
        </div>
      </div>
      </el-main>

      <el-backtop :right="32" :bottom="32" />
  </el-container>
</template>

<style scoped>
:global(body) {
  margin: 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 25%, #f093fb 50%, #4facfe 75%, #00f2fe 100%);
  background-size: 400% 400%;
  animation: gradientShift 15s ease infinite;
  min-height: 100vh;
}

@keyframes gradientShift {
  0% {
    background-position: 0% 50%;
  }
  50% {
    background-position: 100% 50%;
  }
  100% {
    background-position: 0% 50%;
  }
}

.layout {
  min-height: 100vh;
}

.topbar {
  position: sticky;
  top: 0;
  z-index: 10;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 20px;
  border-bottom: 1px solid #e5e7eb;
  box-shadow: 0 10px 30px rgba(15, 23, 42, 0.08);
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
}

.brand-icon {
  width: 42px;
  height: 42px;
  border-radius: 12px;
  display: grid;
  place-items: center;
  background: linear-gradient(135deg, #e0edff, #eef4ff);
  color: var(--el-color-primary);
  box-shadow: 0 10px 20px rgba(59, 130, 246, 0.25);
}

.brand-text {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.brand-title {
  font-weight: 800;
  color: #0f172a;
  font-size: 17px;
}

.brand-subtitle {
  color: #6b7280;
  font-size: 13px;
}

.main {
  padding: 20px;
  display: flex;
  justify-content: center;
  min-height: calc(100vh - 70px);
}

.page-shell {
  width: 100%;
  max-width: 100%;
  border-radius: 0;
  border: none;
  background: transparent;
  box-shadow: none;
  padding: 0;
}

.page {
  width: 100%;
  padding: 0;
  display: grid;
  gap: 0;
  grid-template-columns: 1fr;
}

/* 登录页面样式 */
.login-section {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: calc(100vh - 200px);
}

.login-card {
  width: 100%;
  max-width: 420px;
  border-radius: 16px;
  padding: 24px;
}

/* 顾客端布局 */
.customer-layout {
  display: flex;
  gap: 16px;
  width: 100%;
  min-height: calc(100vh - 200px);
}

.customer-sidebar {
  width: 220px;
  flex-shrink: 0;
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  height: fit-content;
  position: sticky;
  top: 90px;
}

.sidebar-header {
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #e5e7eb;
}

.sidebar-header h2 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
}

.sidebar-menu {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.sidebar-menu-card {
  cursor: pointer;
  transition: all 0.2s ease;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 12px;
}

.sidebar-menu-card:hover {
  border-color: var(--el-color-primary);
  transform: translateX(4px);
}

.sidebar-menu-card.active {
  border-color: var(--el-color-primary);
  background: linear-gradient(135deg, #eff6ff, #dbeafe);
}

.menu-item-content {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.menu-item-title {
  font-size: 14px;
  font-weight: 600;
  color: #1e293b;
}

.menu-item-desc {
  font-size: 12px;
  color: #64748b;
  line-height: 1.4;
}

.customer-content {
  flex: 1;
  min-width: 0;
  overflow: visible;
}

.customer-content .block {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  width: 100%;
  overflow-x: auto;
}

.customer-content .el-table {
  width: 100%;
  min-width: fit-content;
}

.customer-content .el-table-wrapper {
  overflow-x: auto;
}

.card {
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  padding: 20px 20px 18px;
  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.05);
}

.card-header {
  margin-bottom: 14px;
}

.eyebrow {
  margin: 0 0 6px;
  font-size: 13px;
  color: var(--el-color-primary);
  font-weight: 600;
  letter-spacing: 0.3px;
}

h1 {
  margin: 0 0 6px;
  font-size: 22px;
  font-weight: 800;
  color: #0f172a;
}

.subtext {
  margin: 0;
  color: #6b7280;
  font-size: 13px;
}

.form {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.alert {
  margin-bottom: 8px;
}

.result {
  margin-top: 10px;
}

.result-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 8px;
  color: var(--color-text);
  word-break: break-all;
}

.block {
  margin-top: 10px;
}

.vertical {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.pagination {
  margin-top: 10px;
  display: flex;
  justify-content: flex-end;
}

.mt12 {
  margin-top: 12px;
}

.two-col {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 12px;
  margin-top: 12px;
}

.subcard {
  border: 1px dashed var(--color-border);
}

.section-nav {
  display: flex;
  justify-content: flex-start;
  margin-bottom: 8px;
}

.menu-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 12px;
}

.menu-grid.vertical {
  grid-template-columns: 1fr;
}

.menu-card {
  cursor: pointer;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.menu-card:hover {
  transform: translateY(-2px);
}

.book-table :deep(.el-table__cell) {
  font-size: 15px;
  padding: 14px 12px;
}

.book-table :deep(.el-table__header-wrapper th) {
  font-size: 15px;
}

.book-detail {
  font-size: 15px;
}

.mb12 {
  margin-bottom: 12px;
}

.purchase-items {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.purchase-item-row {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: #f9fafb;
  border-radius: 8px;
  border: 1px solid #e5e7eb;
}

.purchase-item-row > * {
  flex-shrink: 0;
}

@media (min-width: 520px) {
  .result-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
