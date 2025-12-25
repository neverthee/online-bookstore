package com.shixun.service.impl;

import com.shixun.mapper.bookmapper;
import com.shixun.mapper.CustomerMapper;
import com.shixun.mapper.OrderMapper;
import com.shixun.pojo.*;
import com.shixun.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 订单服务实现类
 */
@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private bookmapper bookMapper;

    @Autowired
    private CustomerMapper customerMapper;

    /**
     * 创建订单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Order createOrder(String customerId, CreateOrderDTO createOrderDTO) {
        // 1. 参数校验
        if (createOrderDTO.getItems() == null || createOrderDTO.getItems().isEmpty()) {
            throw new RuntimeException("订单明细不能为空");
        }

        // 2. 查询顾客信息
        Customer customer = customerMapper.findByCustomerId(customerId);
        if (customer == null) {
            throw new RuntimeException("顾客不存在");
        }

        // 3. 查询信用等级信息
        CreditLevel creditLevel = customerMapper.findCreditLevelById(customer.getCreditLevelId());
        if (creditLevel == null) {
            throw new RuntimeException("信用等级信息不存在");
        }

        // 4. 验证书目是否存在，并查询图书信息
        List<Book> bookList = new ArrayList<>();
        List<CreateOrderDTO.OrderItemDTO> itemDTOList = createOrderDTO.getItems();
        
        for (CreateOrderDTO.OrderItemDTO itemDTO : itemDTOList) {
            // 验证参数
            if (itemDTO.getBookId() == null || itemDTO.getBookId().trim().isEmpty()) {
                throw new RuntimeException("书号不能为空");
            }
            if (itemDTO.getQty() == null || itemDTO.getQty() <= 0) {
                throw new RuntimeException("订书数量必须大于0");
            }
            if (itemDTO.getPrice() == null || itemDTO.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
                throw new RuntimeException("单价必须大于0");
            }

            // 查询图书信息
            Book book = bookMapper.findByBookId(itemDTO.getBookId());
            if (book == null) {
                // 书目不存在，抛出异常询问是否询价报价
                throw new RuntimeException("书号 " + itemDTO.getBookId() + " 在书库中不存在，是否希望做进一步的询价及报价？");
            }
            bookList.add(book);
        }

        // 5. 生成订单号：O + 日期（YYYYMMDD）+ 4位序号
        String orderId = generateOrderId();

        // 6. 创建订单明细并计算金额
        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalOrderAmount = BigDecimal.ZERO;  // 订单总金额（未折扣）
        BigDecimal totalOrderDiscount = BigDecimal.ZERO; // 订单总折扣金额

        for (int i = 0; i < itemDTOList.size(); i++) {
            CreateOrderDTO.OrderItemDTO itemDTO = itemDTOList.get(i);
            Book book = bookList.get(i);

            // 计算明细金额
            BigDecimal itemTotalPrice = itemDTO.getPrice().multiply(BigDecimal.valueOf(itemDTO.getQty()));
            
            // 根据信用等级计算折扣金额
            BigDecimal itemDiscount = itemTotalPrice.multiply(
                BigDecimal.ONE.subtract(creditLevel.getDiscountRate())
            );
            
            BigDecimal itemAmount = itemTotalPrice.subtract(itemDiscount);

            // 创建订单明细对象
            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(orderId);
            orderItem.setItemId(i + 1);  // 明细行号从1开始
            orderItem.setBookId(itemDTO.getBookId());
            orderItem.setItemQty(itemDTO.getQty());
            orderItem.setItemPrice(itemDTO.getPrice());
            orderItem.setItemDiscount(itemDiscount);
            orderItem.setItemAmount(itemAmount);
            orderItem.setBook(book);

            orderItems.add(orderItem);
            totalOrderAmount = totalOrderAmount.add(itemTotalPrice);
            totalOrderDiscount = totalOrderDiscount.add(itemDiscount);
        }

        BigDecimal orderNetAmount = totalOrderAmount.subtract(totalOrderDiscount);

        // 7. 创建订单主表对象
        Order order = new Order();
        order.setOrderId(orderId);
        order.setCustomerId(customerId);
        order.setOrderDate(LocalDateTime.now());
        order.setShipAddress(createOrderDTO.getShipAddress());
        order.setReceiverName(createOrderDTO.getReceiverName());
        order.setReceiverPhone(createOrderDTO.getReceiverPhone());
        order.setOrderAmount(totalOrderAmount);
        order.setOrderDiscount(totalOrderDiscount);
        order.setOrderNetAmount(orderNetAmount);
        order.setOrderStatus(Order.STATUS_NEW);
        order.setPayStatus(Order.PAY_STATUS_UNPAID);
        order.setCustomer(customer);
        order.setItems(orderItems);

        // 8. 保存订单主表
        int orderResult = orderMapper.insertOrder(order);
        if (orderResult <= 0) {
            throw new RuntimeException("创建订单失败");
        }

        // 9. 保存订单明细
        for (OrderItem orderItem : orderItems) {
            int itemResult = orderMapper.insertOrderItem(orderItem);
            if (itemResult <= 0) {
                throw new RuntimeException("创建订单明细失败");
            }
        }

        // 10. 查询完整的订单信息（包含明细）
        Order savedOrder = orderMapper.findByOrderId(orderId);
        List<OrderItem> savedItems = orderMapper.findOrderItemsByOrderId(orderId);
        
        // 为每个明细项设置图书信息
        for (OrderItem item : savedItems) {
            Book book = bookMapper.findByBookId(item.getBookId());
            item.setBook(book);
        }
        
        savedOrder.setItems(savedItems);
        savedOrder.setCustomer(customer);

        return savedOrder;
    }

    /**
     * 生成订单号：O + 日期（YYYYMMDD）+ 4位序号
     * 格式：O202406180001
     */
    private String generateOrderId() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        // 查询当天最大订单号，获取序号
        String prefix = "O" + dateStr;
        String maxOrderId = orderMapper.findMaxOrderIdByPrefix(prefix);
        
        int sequence = 1;
        if (maxOrderId != null && maxOrderId.startsWith(prefix)) {
            String sequenceStr = maxOrderId.substring(prefix.length());
            try {
                sequence = Integer.parseInt(sequenceStr) + 1;
            } catch (NumberFormatException e) {
                sequence = 1;
            }
        }
        
        // 格式化为4位序号
        String sequenceStr = String.format("%04d", sequence);
        return prefix + sequenceStr;
    }

    /**
     * 查询订单列表（分页）
     */
    @Override
    public PageResult<Order> findOrdersByCustomerId(String customerId, String status, Integer page, Integer size) {
        // 设置默认值
        if (page == null || page < 1) {
            page = 1;
        }
        if (size == null || size < 1) {
            size = 10;
        }
        // 限制每页最大100条
        if (size > 100) {
            size = 100;
        }

        // 计算偏移量
        Integer offset = (page - 1) * size;

        // 查询订单列表
        List<Order> orderList = orderMapper.findOrdersByCustomerId(customerId, status, offset, size);

        // 查询总数
        Long total = orderMapper.countOrdersByCustomerId(customerId, status);

        return new PageResult<>(orderList, total);
    }

    /**
     * 支付订单（余额/授信支付）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean payOrder(String customerId, String orderId) {
        // 1. 查询订单信息
        Order order = orderMapper.findByOrderId(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        // 2. 验证订单是否属于当前顾客
        if (!order.getCustomerId().equals(customerId)) {
            throw new RuntimeException("无权支付该订单");
        }

        // 3. 验证订单是否已支付
        if (Order.PAY_STATUS_PAID.equals(order.getPayStatus())) {
            throw new RuntimeException("订单已支付，无需重复支付");
        }

        // 4. 查询顾客信息
        Customer customer = customerMapper.findByCustomerId(customerId);
        if (customer == null) {
            throw new RuntimeException("顾客不存在");
        }

        // 5. 查询信用等级信息
        CreditLevel creditLevel = customerMapper.findCreditLevelById(customer.getCreditLevelId());
        if (creditLevel == null) {
            throw new RuntimeException("信用等级信息不存在");
        }

        // 6. 计算需要支付的金额（订单净额）
        BigDecimal payAmount = order.getOrderNetAmount();

        // 7. 检查余额和透支额度
        BigDecimal currentBalance = customer.getBalance();
        boolean canPay = false;

        // 检查余额是否足够
        if (currentBalance.compareTo(payAmount) >= 0) {
            // 余额充足
            canPay = true;
        } else {
            // 余额不足，检查是否可以透支
            if (creditLevel.getAllowOverdraft()) {
                BigDecimal overdraftLimit = creditLevel.getOverdraftLimit();
                if (overdraftLimit != null) {
                    // 有额度限制的透支（三级、四级信用）
                    BigDecimal availableAmount = currentBalance.add(overdraftLimit);
                    if (availableAmount.compareTo(payAmount) >= 0) {
                        canPay = true;
                    } else {
                        throw new RuntimeException("余额不足，且已超过透支额度限制（当前余额：" + 
                            currentBalance + "，透支额度：" + overdraftLimit + 
                            "，可用金额：" + availableAmount + "，需要支付：" + payAmount + "）");
                    }
                } else {
                    // 无额度限制的透支（五级信用），允许透支
                    canPay = true;
                }
            } else {
                // 不允许透支（一级、二级信用）
                throw new RuntimeException("余额不足，当前余额：" + currentBalance + "，需要支付：" + payAmount);
            }
        }

        if (!canPay) {
            throw new RuntimeException("支付失败：余额不足");
        }

        // 9. 扣除余额（可能为负数，表示透支）
        BigDecimal balanceDelta = payAmount.negate(); // 负数表示扣除
        int updateResult = customerMapper.updateBalance(customerId, balanceDelta);
        if (updateResult <= 0) {
            throw new RuntimeException("更新余额失败");
        }

        // 10. 更新订单支付状态
        int payStatusResult = orderMapper.updatePayStatus(orderId, Order.PAY_STATUS_PAID);
        if (payStatusResult <= 0) {
            throw new RuntimeException("更新支付状态失败");
        }

        return true;
    }

    /**
     * 管理员查询所有订单列表（分页，包含明细）
     */
    @Override
    public PageResult<Order> findAllOrders(Integer page, Integer size) {
        if (page == null || page < 1) {
            page = 1;
        }
        if (size == null || size < 1) {
            size = 10;
        }
        if (size > 100) {
            size = 100;
        }

        Integer offset = (page - 1) * size;
        List<Order> orderList = orderMapper.findAllOrders(offset, size);

        // 为每个订单加载明细
        if (orderList != null && !orderList.isEmpty()) {
            for (Order order : orderList) {
                List<OrderItem> items = orderMapper.findOrderItemsByOrderId(order.getOrderId());
                order.setItems(items);
            }
        }

        Long total = orderMapper.countAllOrders();
        return new PageResult<>(orderList, total);
    }

    /**
     * 查询订单详情（包含明细）
     */
    @Override
    public Order findOrderDetail(String customerId, String orderId) {
        // 查询订单
        Order order = orderMapper.findByOrderId(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        // 验证订单是否属于当前顾客
        if (!order.getCustomerId().equals(customerId)) {
            throw new RuntimeException("无权查看该订单");
        }
        
        // 查询订单明细
        List<OrderItem> items = orderMapper.findOrderItemsByOrderId(orderId);
        
        // 为每个明细项设置图书信息
        for (OrderItem item : items) {
            Book book = bookMapper.findByBookId(item.getBookId());
            item.setBook(book);
        }
        
        order.setItems(items);
        return order;
    }
}

