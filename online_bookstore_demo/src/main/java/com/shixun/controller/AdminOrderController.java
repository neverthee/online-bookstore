package com.shixun.controller;

import com.shixun.pojo.CreateDeliveryDTO;
import com.shixun.pojo.Order;
import com.shixun.pojo.OrderItem;
import com.shixun.pojo.PageResult;
import com.shixun.pojo.Result;
import com.shixun.service.DeliveryService;
import com.shixun.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理端订单控制器
 */
@RestController
@RequestMapping("/api/admin")
public class AdminOrderController {

    @Autowired
    private DeliveryService deliveryService;

    @Autowired
    private OrderService orderService;

    /**
     * 7.1 订单查询
     * 路径：GET /api/admin/orders
     */
    @GetMapping("/orders")
    public Result getOrders(
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer size) {
        try {
            PageResult<Order> pageResult = orderService.findAllOrders(page, size);

            List<Map<String, Object>> list = new ArrayList<>();
            if (pageResult.getList() != null) {
                for (Order order : pageResult.getList()) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("orderId", order.getOrderId());
                    item.put("customerId", order.getCustomerId());
                    item.put("orderDate", order.getOrderDate());
                    item.put("shipAddress", order.getShipAddress());
                    item.put("receiverName", order.getReceiverName());
                    item.put("receiverPhone", order.getReceiverPhone());
                    item.put("orderAmount", order.getOrderAmount());
                    item.put("orderDiscount", order.getOrderDiscount());
                    item.put("orderNetAmount", order.getOrderNetAmount());
                    item.put("orderStatus", order.getOrderStatus());
                    item.put("payStatus", order.getPayStatus());
                    item.put("remark", order.getRemark());

                    List<Map<String, Object>> detailList = new ArrayList<>();
                    if (order.getItems() != null) {
                        for (OrderItem detail : order.getItems()) {
                            Map<String, Object> d = new HashMap<>();
                            d.put("itemId", detail.getItemId());
                            d.put("bookId", detail.getBookId());
                            d.put("itemQty", detail.getItemQty());
                            d.put("itemPrice", detail.getItemPrice());
                            d.put("itemDiscount", detail.getItemDiscount());
                            d.put("itemAmount", detail.getItemAmount());
                            detailList.add(d);
                        }
                    }
                    item.put("items", detailList);
                    list.add(item);
                }
            }

            Map<String, Object> data = new HashMap<>();
            data.put("list", list);
            data.put("total", pageResult.getTotal());

            return Result.success(data);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("查询订单列表失败：" + e.getMessage());
        }
    }

    /**
     * 7.2 发货
     * 路径：POST /api/admin/orders/{orderId}/deliveries
     * 描述：创建一次发货记录并更新库存
     */
    @PostMapping("/orders/{orderId}/deliveries")
    public Result createDelivery(
            @PathVariable String orderId,
            @RequestBody CreateDeliveryDTO createDeliveryDTO) {
        
        try {
            // 参数校验
            if (createDeliveryDTO.getDeliveryId() == null || createDeliveryDTO.getDeliveryId().trim().isEmpty()) {
                return Result.error("发货记录号不能为空");
            }
            if (createDeliveryDTO.getDeliveryQty() == null || createDeliveryDTO.getDeliveryQty() <= 0) {
                return Result.error("发货数量必须大于0");
            }
            if (createDeliveryDTO.getLogisticsInfo() == null || createDeliveryDTO.getLogisticsInfo().trim().isEmpty()) {
                return Result.error("物流信息不能为空");
            }

            // 调用服务创建发货记录
            String orderStatus = deliveryService.createDelivery(orderId, createDeliveryDTO);

            // 构建返回数据
            Map<String, Object> result = new HashMap<>();
            result.put("orderStatus", orderStatus);

            // 返回成功响应
            return Result.success(result);

        } catch (RuntimeException e) {
            // 业务异常，返回错误信息
            return Result.error(e.getMessage());
        } catch (Exception e) {
            // 系统异常
            e.printStackTrace();
            return Result.error("发货失败：" + e.getMessage());
        }
    }
}

