package com.shixun.service;

import com.shixun.pojo.CreateOrderDTO;
import com.shixun.pojo.Order;
import com.shixun.pojo.PageResult;

/**
 * 订单服务接口
 */
public interface OrderService {
    /**
     * 创建订单
     * @param customerId 顾客ID
     * @param createOrderDTO 创建订单请求DTO
     * @return 创建的订单信息
     */
    Order createOrder(String customerId, CreateOrderDTO createOrderDTO);

    /**
     * 查询订单列表（分页）
     * @param customerId 顾客ID
     * @param status 订单状态（可选）
     * @param page 页码（从1开始）
     * @param size 每页大小
     * @return 分页结果
     */
    PageResult<Order> findOrdersByCustomerId(String customerId, String status, Integer page, Integer size);

    /**
     * 支付订单（余额/授信支付）
     * @param customerId 顾客ID
     * @param orderId 订单ID
     * @return 支付结果
     */
    boolean payOrder(String customerId, String orderId);

    /**
     * 管理员查询所有订单列表（分页，包含明细）
     * @param page 页码（从1开始）
     * @param size 每页大小
     * @return 分页结果
     */
    PageResult<Order> findAllOrders(Integer page, Integer size);

    /**
     * 查询订单详情（包含明细）
     * @param customerId 顾客ID
     * @param orderId 订单ID
     * @return 订单详情
     */
    Order findOrderDetail(String customerId, String orderId);
}

