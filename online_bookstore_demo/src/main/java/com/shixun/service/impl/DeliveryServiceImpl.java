package com.shixun.service.impl;

import com.shixun.mapper.DeliveryMapper;
import com.shixun.mapper.OrderMapper;
import com.shixun.mapper.bookmapper;
import com.shixun.pojo.*;
import com.shixun.service.DeliveryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 发货服务实现类
 */
@Service
public class DeliveryServiceImpl implements DeliveryService {

    @Autowired
    private DeliveryMapper deliveryMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private bookmapper bookMapper;

    /**
     * 创建发货记录并更新库存
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createDelivery(String orderId, CreateDeliveryDTO createDeliveryDTO) {
        // 1. 查询订单信息
        Order order = orderMapper.findByOrderId(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        // 2. 验证订单是否已支付
        if (!Order.PAY_STATUS_PAID.equals(order.getPayStatus())) {
            throw new RuntimeException("订单未支付，无法发货");
        }

        // 3. 查询订单明细
        List<OrderItem> orderItems = orderMapper.findOrderItemsByOrderId(orderId);
        if (orderItems == null || orderItems.isEmpty()) {
            throw new RuntimeException("订单明细不存在");
        }

        // 4. 验证发货数量是否超过订单数量
        int totalOrderQty = orderItems.stream()
                .mapToInt(OrderItem::getItemQty)
                .sum();
        
        if (createDeliveryDTO.getDeliveryQty() > totalOrderQty) {
            throw new RuntimeException("发货数量不能超过订单数量（订单数量：" + totalOrderQty + "，发货数量：" + createDeliveryDTO.getDeliveryQty() + "）");
        }

        // 5. 更新库存（按比例减少每个订单明细对应的图书库存）
        // 计算发货比例
        double deliveryRatio = (double) createDeliveryDTO.getDeliveryQty() / totalOrderQty;
        int remainingDeliveryQty = createDeliveryDTO.getDeliveryQty();
        
        for (int i = 0; i < orderItems.size(); i++) {
            OrderItem orderItem = orderItems.get(i);
            
            // 计算该明细项需要发货的数量（按比例）
            int itemDeliveryQty;
            if (i == orderItems.size() - 1) {
                // 最后一个明细项，使用剩余数量，确保总数量准确
                itemDeliveryQty = remainingDeliveryQty;
            } else {
                itemDeliveryQty = (int) Math.round(orderItem.getItemQty() * deliveryRatio);
                remainingDeliveryQty -= itemDeliveryQty;
            }
            
            // 确保不超过订单数量且不为负数
            if (itemDeliveryQty > orderItem.getItemQty()) {
                itemDeliveryQty = orderItem.getItemQty();
            }
            if (itemDeliveryQty < 0) {
                itemDeliveryQty = 0;
            }
            
            // 如果该明细项不需要发货，跳过
            if (itemDeliveryQty == 0) {
                continue;
            }
            
            // 检查库存是否充足
            Book book = bookMapper.findByBookId(orderItem.getBookId());
            if (book == null) {
                throw new RuntimeException("图书不存在：书号 " + orderItem.getBookId());
            }
            
            if (book.getStockQty() < itemDeliveryQty) {
                throw new RuntimeException("库存不足：书号 " + orderItem.getBookId() + 
                    "，当前库存：" + book.getStockQty() + "，需要发货：" + itemDeliveryQty);
            }
            
            // 减少库存
            int updateResult = bookMapper.decreaseStock(orderItem.getBookId(), itemDeliveryQty);
            if (updateResult <= 0) {
                throw new RuntimeException("更新库存失败：书号 " + orderItem.getBookId() + 
                    "，可能库存不足（当前库存：" + book.getStockQty() + "，需要发货：" + itemDeliveryQty + "）");
            }
        }

        // 6. 创建发货记录
        Delivery delivery = new Delivery();
        delivery.setDeliveryId(createDeliveryDTO.getDeliveryId());
        delivery.setOrderId(orderId);
        delivery.setDeliveryDate(LocalDateTime.now());
        delivery.setDeliveryQty(createDeliveryDTO.getDeliveryQty());
        delivery.setLogisticsInfo(createDeliveryDTO.getLogisticsInfo());

        int deliveryResult = deliveryMapper.insertDelivery(delivery);
        if (deliveryResult <= 0) {
            throw new RuntimeException("创建发货记录失败");
        }

        // 7. 更新订单状态为"发货中"
        int statusResult = orderMapper.updateOrderStatus(orderId, Order.STATUS_SHIPPING);
        if (statusResult <= 0) {
            throw new RuntimeException("更新订单状态失败");
        }

        return Order.STATUS_SHIPPING;
    }

    /**
     * 根据订单ID查询发货记录列表
     */
    @Override
    public List<Delivery> findDeliveriesByOrderId(String orderId) {
        return deliveryMapper.findDeliveriesByOrderId(orderId);
    }
}

