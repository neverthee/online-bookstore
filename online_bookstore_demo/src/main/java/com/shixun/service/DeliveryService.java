package com.shixun.service;

import com.shixun.pojo.CreateDeliveryDTO;
import com.shixun.pojo.Delivery;

import java.util.List;

/**
 * 发货服务接口
 */
public interface DeliveryService {
    /**
     * 创建发货记录并更新库存
     * @param orderId 订单ID
     * @param createDeliveryDTO 创建发货记录请求DTO
     * @return 更新后的订单状态
     */
    String createDelivery(String orderId, CreateDeliveryDTO createDeliveryDTO);

    /**
     * 根据订单ID查询发货记录列表
     * @param orderId 订单ID
     * @return 发货记录列表
     */
    List<Delivery> findDeliveriesByOrderId(String orderId);
}

